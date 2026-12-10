package com.example.handwriting

import java.text.Normalizer
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

internal enum class WordMark { BODY, JOIN, DOT, HAMZA }

internal data class WordStroke(
    val mark: WordMark,
    val run: Int,
    val points: List<NormalizedPoint>
)

internal data class WordWritingModel(
    val id: String,
    val level: Int,
    val spelling: String,
    val aspect: Float,
    val outline: String,
    val strokes: List<WordStroke>,
    val orderedGuide: Boolean
) {
    val guides = strokes.mapIndexed { index, stroke ->
        GuideStrokeSpec(index + 1, stroke.points,
            if (stroke.mark == WordMark.DOT) StrokeDirection.TAP_DOT else StrokeDirection.RIGHT_TO_LEFT,
            "", stroke.mark == WordMark.DOT)
    }
    val movements: List<GuideStrokeSpec> = buildList {
        var bridge = false
        strokes.forEachIndexed { index, stroke ->
            if (isNotEmpty() && (bridge || stroke.mark == WordMark.JOIN)) {
                val previous = removeAt(lastIndex)
                add(previous.copy(points = previous.points + stroke.points))
            } else add(guides[index].copy(strokeOrder = size + 1))
            bridge = stroke.mark == WordMark.JOIN
        }
    }

    companion object {
        fun parse(line: String): WordWritingModel {
            val fields = line.split('\t')
            val strokes = fields[6].split(';').filter(String::isNotEmpty).map { record ->
                val (mark, run, coordinates) = record.split(':')
                WordStroke(WordMark.valueOf(mark), run.toInt(), coordinates.split(' ').map { point ->
                    val (x, y) = point.split(',')
                    NormalizedPoint(x.toFloat(), y.toFloat())
                })
            }
            return WordWritingModel(fields[0], fields[1].toInt(), fields[2], fields[3].toFloat(),
                fields[5], strokes, fields[4].toBooleanStrict())
        }
    }
}

internal data class WordWritingResult(
    val issue: HandwritingIssue?,
    val coverage: Int,
    val baselineOffset: Float,
    val orderAssessed: Boolean
) {
    val passed get() = issue == null
    val eligibleForIndependentCredit get() = passed && orderAssessed
}

internal object WordHandwriting {
    const val COPY_PREFIX = "word-writing:"
    const val DICTATION_PREFIX = "word-dictation:"

    fun spelling(text: String): String =
        Normalizer.normalize(text, Normalizer.Form.NFC).filter { it in 'ء'..'ي' && it != 'ـ' }

    fun canCreditDictation(promptPlayed: Boolean, answerShown: Boolean, result: WordWritingResult): Boolean =
        promptPlayed && !answerShown && result.eligibleForIndependentCredit

    fun evaluate(
        model: WordWritingModel,
        ink: List<DrawnStroke>,
        free: Boolean,
        younger: Boolean = false,
        nearOutline: ((NormalizedPoint) -> Boolean)? = null
    ): WordWritingResult {
        val guides = model.strokes
        val expectedBody = guides.filter { it.mark != WordMark.DOT }
        if (ink.isEmpty() || expectedBody.isEmpty()) return failure(HandwritingIssueKind.INCOMPLETE_BODY)
        val pens = ink.map { it.points }
        val body = pens.indices.filter { span(pens[it]) > 0.037f || length(pens[it]) > 0.079f }.toSet()
        if (body.isEmpty()) return failure(HandwritingIssueKind.INCOMPLETE_BODY)
        val expectedBounds = bounds(expectedBody.flatMap { it.points })
        val originalBounds = bounds(body.flatMap { pens[it] })
        val offset = originalBounds.bottom - expectedBounds.bottom
        val scale = if (free) (expectedBounds.width / originalBounds.width.coerceAtLeast(0.08f)).coerceIn(0.58f, 1.75f) else 1f
        val normalized = if (free) pens.map { stroke ->
            stroke.map {
                NormalizedPoint((it.x - originalBounds.centerX) * scale + expectedBounds.centerX,
                    (it.y - originalBounds.centerY) * scale + expectedBounds.centerY)
            }
        } else pens
        val tolerance = if (younger) 0.057f else 0.047f
        val bodySamples = body.map { index -> index to samples(normalized[index]) }
        val targetSamples = expectedBody.map { it to samples(it.points) }
        val targetLength = expectedBody.sumOf { length(it.points).toDouble() }
        val inkLength = body.sumOf { length(normalized[it]).toDouble() }
        if (inkLength > targetLength * 1.95 || originalBounds.width < expectedBounds.width * 0.46f) {
            return failure(if (inkLength > targetLength * 1.95) HandwritingIssueKind.SCRIBBLE else HandwritingIssueKind.INCOMPLETE_BODY)
        }

        val allTargets = targetSamples.flatMap { it.second }
        val allInk = bodySamples.flatMap { it.second }
        val precision = allInk.count { point -> allTargets.any { distance(point, it) <= tolerance * 1.35f } }
            .toFloat() / allInk.size
        val coverage = (100f * allTargets.count { point -> allInk.any { distance(point, it) <= tolerance } }
            / allTargets.size).roundToInt()
        fun result(kind: HandwritingIssueKind, guide: Int? = null, inkIndex: Int? = null, count: Int = 1) =
            WordWritingResult(HandwritingIssue(kind, guide, inkIndex, count), coverage, offset, model.orderedGuide)

        val dotGuides = guides.withIndex().filter { it.value.mark == WordMark.DOT }
        val taps = pens.indices.filterNot(body::contains).associateWith { index ->
            val b = bounds(normalized[index])
            NormalizedPoint(b.centerX, b.centerY)
        }
        val repeated = taps.entries.firstOrNull { (index, point) ->
            taps.any { (other, earlier) -> other < index && distance(point, earlier) < .012f }
        }
        val dotMatches = mutableMapOf<Int, Int>()
        fun matchDot(guideIndex: Int, seen: MutableSet<Int>): Boolean {
            val point = guides[guideIndex].points.first()
            val separation = dotGuides.filter { it.index != guideIndex }
                .minOfOrNull { distance(it.value.points.first(), point) } ?: 0.16f
            val radius = (separation * 0.73f).coerceIn(0.021f, tolerance * 1.3f)
            return taps.keys.sortedBy { distance(taps.getValue(it), point) }.any { index ->
                if (distance(taps.getValue(index), point) > radius || !seen.add(index)) return@any false
                val previous = dotMatches[index]
                if (previous != null && !matchDot(previous, seen)) return@any false
                dotMatches[index] = guideIndex
                true
            }
        }

        // Required local segments must pass independently of the overall coverage.
        for ((guide, points) in targetSamples) {
            val footprint = points.count { p -> allInk.any { distance(p, it) <= tolerance } }.toFloat() / points.size
            if (footprint >= if (guide.mark == WordMark.JOIN) 0.9f else 0.81f) continue
            val closest = bodySamples.maxByOrNull { (_, trace) -> points.count { p -> trace.any { distance(p, it) <= tolerance } } }
            val repair = closest?.takeIf { (_, trace) ->
                trace.all { p -> points.any { distance(p, it) <= tolerance * 1.25f } }
            }?.first
            val kind = when (guide.mark) {
                WordMark.HAMZA -> HandwritingIssueKind.MISSING_HAMZA
                WordMark.JOIN -> HandwritingIssueKind.MISSING_JOIN
                else -> if (closedLoop(points)) HandwritingIssueKind.OPEN_LOOP else HandwritingIssueKind.INCOMPLETE_BODY
            }
            return result(kind, guides.indexOf(guide), repair)
        }

        for (required in dotGuides) {
            if (!matchDot(required.index, mutableSetOf())) {
                val kind = if (taps.size < dotGuides.size) HandwritingIssueKind.MISSING_DOT else HandwritingIssueKind.MISPLACED_DOT
                return result(kind, required.index, taps.keys.firstOrNull { it !in dotMatches },
                    (dotGuides.size - taps.size).coerceAtLeast(1))
            }
        }
        if (taps.size > dotMatches.size) {
            return result(HandwritingIssueKind.EXTRA_DOT, inkIndex = taps.keys.first { it !in dotMatches },
                count = taps.size - dotMatches.size)
        }
        if (repeated != null) return result(HandwritingIssueKind.REPEATED_DOT, inkIndex = repeated.key)

        val runs = targetSamples.filter { it.first.mark != WordMark.HAMZA }
            .groupBy { it.first.run }.values.map { run -> run.flatMap { it.second } }
        for ((index, trace) in bodySamples) {
            if (runs.count { run -> trace.count { p -> run.any { distance(p, it) <= tolerance * 0.8f } } >= 4 } > 1) {
                val close = trace.all { p -> allTargets.any { distance(p, it) <= tolerance * 0.9f } }
                val entersBoth = runs.count { run ->
                    trace.any { p -> run.any { q -> distance(p, q) <= tolerance * 0.55f } &&
                        runs.filter { it !== run }.none { other -> other.any { q -> distance(p, q) <= tolerance } } }
                } > 1
                if (entersBoth || !close) return result(HandwritingIssueKind.EXTRA_JOIN, inkIndex = index)
            }
        }
        if (model.orderedGuide) {
            for ((guide, points) in targetSamples.filter { it.first.mark == WordMark.JOIN }) {
                val across = bodySamples.any { (_, trace) ->
                    orderedCoverage(points, trace, 0, tolerance * 0.60f).first >= 0.90f
                }
                if (!across) {
                    val recoveredLift = bodySamples.zipWithNext().any { (a, b) ->
                        distance(a.second.last(), b.second.first()) < tolerance * 0.48f &&
                            orderedCoverage(points, a.second + b.second, 0, tolerance * 0.60f).first >= 0.90f
                    }
                    if (!recoveredLift) return result(HandwritingIssueKind.MISSING_JOIN, guides.indexOf(guide))
                }
            }
            val trail = bodySamples.flatMap { it.second }
            var after = 0
            for ((guide, points) in targetSamples) {
                if (guide.mark == WordMark.HAMZA) {
                    if (orderedCoverage(points, trail, 0, tolerance).first < 0.77f) {
                        return result(HandwritingIssueKind.REVERSED_DIRECTION, guides.indexOf(guide))
                    }
                    continue
                }
                val (ordered, end) = orderedCoverage(points, trail, after, tolerance)
                if (ordered < if (guide.mark == WordMark.JOIN) 0.8f else 0.76f) {
                    val unordered = orderedCoverage(points, trail, 0, tolerance).first
                    return result(if (unordered >= 0.76f) HandwritingIssueKind.WRONG_ORDER
                        else HandwritingIssueKind.REVERSED_DIRECTION, guides.indexOf(guide))
                }
                after = end
            }
        }
        val outlinePrecision = nearOutline?.let { allInk.count(it).toFloat() / allInk.size } ?: 1f
        if (precision < 0.82f || outlinePrecision < 0.76f || coverage < 84) {
            return result(HandwritingIssueKind.OFF_PATH)
        }
        return WordWritingResult(null, coverage, offset, model.orderedGuide)
    }

    private fun failure(kind: HandwritingIssueKind) =
        WordWritingResult(HandwritingIssue(kind), 0, 0f, false)

    private fun orderedCoverage(
        guide: List<NormalizedPoint>, trail: List<NormalizedPoint>, start: Int, tolerance: Float
    ): Pair<Float, Int> {
        var after = start
        var count = 0
        for (point in guide) {
            val next = (after until trail.size).firstOrNull { distance(trail[it], point) <= tolerance } ?: continue
            after = next
            count++
        }
        return count.toFloat() / guide.size to after
    }

    private fun samples(path: List<NormalizedPoint>) = AdvancedHandwritingEngine.resamplePolyline(
        path, (length(path) / 0.012f).roundToInt().coerceIn(2, 240)
    )

    private fun closedLoop(points: List<NormalizedPoint>): Boolean = points.indices.any { start ->
        (start + 9 until points.size).any { end ->
            if (distance(points[start], points[end]) > 0.035f) return@any false
            val loop = points.subList(start, end + 1)
            abs(loop.zipWithNext().sumOf { (a, b) ->
                (a.x * b.y - a.y * b.x).toDouble()
            } + loop.last().x * loop.first().y - loop.last().y * loop.first().x) > 0.003
        }
    }

    private data class Bounds(val left: Float, val top: Float, val right: Float, val bottom: Float) {
        val width get() = right - left
        val centerX get() = (left + right) / 2
        val centerY get() = (top + bottom) / 2
    }

    private fun bounds(points: List<NormalizedPoint>) = Bounds(
        points.minOf { it.x }, points.minOf { it.y }, points.maxOf { it.x }, points.maxOf { it.y }
    )
    private fun span(points: List<NormalizedPoint>) = bounds(points).run { hypot(width, bottom - top) }
    private fun distance(a: NormalizedPoint, b: NormalizedPoint) = hypot(a.x - b.x, a.y - b.y)
    private fun length(points: List<NormalizedPoint>) =
        points.zipWithNext().sumOf { (a, b) -> distance(a, b).toDouble() }.toFloat()
}
