package com.example.handwriting

import kotlin.math.abs
import kotlin.math.hypot

internal object HandwritingFeatures {
    fun isAlifDetail(spec: HandwritingLetterSpec, guide: GuideStrokeSpec): Boolean =
        spec.letterId == "أ" && guide.direction != StrokeDirection.TOP_TO_BOTTOM

    fun missingFeature(
        spec: HandwritingLetterSpec,
        guide: GuideStrokeSpec,
        ink: DrawnStroke?,
        tolerance: Float
    ): HandwritingIssueKind? {
        val isJoin = guide.isShortJoin ||
            (isAlifDetail(spec, guide) && guide.direction == StrokeDirection.RIGHT_TO_LEFT)
        val isHamza = isAlifDetail(spec, guide) && !isJoin
        if (ink == null) return when {
            isJoin -> HandwritingIssueKind.MISSING_JOIN
            isHamza -> HandwritingIssueKind.MISSING_HAMZA
            else -> HandwritingIssueKind.INCOMPLETE_BODY
        }
        val expected = AdvancedHandwritingEngine.resamplePolyline(guide.points, 48)
        val actual = AdvancedHandwritingEngine.resamplePolyline(ink.points, 64)
        if (expected.isEmpty() || actual.isEmpty()) return HandwritingIssueKind.INCOMPLETE_BODY
        val endpointRadius = (tolerance * 0.74f).coerceIn(0.085f, 0.13f)
        val startMiss = delta(expected.first(), actual.first()) > endpointRadius
        val endMiss = delta(expected.last(), actual.last()) > endpointRadius
        val clearlyReversed = startMiss && endMiss &&
            delta(expected.first(), actual.last()) < endpointRadius &&
            delta(expected.last(), actual.first()) < endpointRadius
        if (clearlyReversed) return null // The direction criterion supplies the diagnosis.

        if (isJoin || isHamza) {
            val limit = if (isJoin) 0.052f else 0.072f
            val missing = expected.count { point -> actual.none { delta(it, point) < limit } }
            val tooShort = length(actual) < length(expected) * 0.55f
            if (missing >= 10 || tooShort) {
                return if (isHamza) HandwritingIssueKind.MISSING_HAMZA else HandwritingIssueKind.MISSING_JOIN
            }
        }
        if (spec.letterId in loopLetters && missesLoop(guide.points, actual)) return HandwritingIssueKind.OPEN_LOOP
        if (spec.formType != LetterFormType.ISOLATED && (startMiss || endMiss)) {
            if ((startMiss && spec.formType != LetterFormType.INITIAL) ||
                (endMiss && spec.connectsAfter && spec.formType != LetterFormType.FINAL)
            ) return HandwritingIssueKind.MISSING_JOIN
        }
        if ((startMiss || endMiss) && length(actual) < length(expected) * 0.82f) {
            return HandwritingIssueKind.INCOMPLETE_BODY
        }
        return null
    }

    private val loopLetters = setOf("ص", "ض", "ط", "ظ", "ع", "غ", "ف", "ق", "م", "هـ", "و")

    private fun missesLoop(points: List<NormalizedPoint>, ink: List<NormalizedPoint>): Boolean {
        // Preserve explicitly reused guide knots, where a loop starts and ends, in
        // addition to regular samples for paths whose return is only approximate.
        val knots = points.groupingBy { it }.eachCount().filterValues { it > 1 }.keys
        if (knots.any { knot ->
                val loop = points.subList(points.indexOf(knot), points.lastIndexOf(knot) + 1)
                loopEdgeMissing(AdvancedHandwritingEngine.resamplePolyline(loop, 24), ink)
            }) return true
        val guide = AdvancedHandwritingEngine.resamplePolyline(points, 48)
        for (start in 0 until guide.size - 8) {
            for (end in start + 8 until guide.size) {
                if (delta(guide[start], guide[end]) > 0.045f) continue
                if (loopEdgeMissing(guide.subList(start, end + 1), ink)) return true
            }
        }
        return false
    }

    private fun loopEdgeMissing(loop: List<NormalizedPoint>, ink: List<NormalizedPoint>): Boolean {
        val area = abs(loop.zipWithNext().sumOf { (a, b) ->
            (a.x * b.y - a.y * b.x).toDouble()
        } + loop.last().x * loop.first().y - loop.last().y * loop.first().x) / 2
        // A retraced stem has almost no enclosed area.
        if (area < 0.003f) return false
        val edgeRadius = (hypot(
            loop.maxOf { it.x } - loop.minOf { it.x },
            loop.maxOf { it.y } - loop.minOf { it.y }
        ) * 0.22f).coerceIn(0.032f, 0.068f)
        return loop.count { point -> ink.none { delta(it, point) <= edgeRadius } } * 5 > loop.size
    }

    private fun delta(a: NormalizedPoint, b: NormalizedPoint): Float = hypot(a.x - b.x, a.y - b.y)
    private fun length(points: List<NormalizedPoint>): Float =
        points.zipWithNext().sumOf { (a, b) -> delta(a, b).toDouble() }.toFloat()
}
