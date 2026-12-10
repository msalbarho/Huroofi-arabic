package com.example.handwriting

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

internal enum class MotorScene(val instruction: String) {
    BEE("سَاعِدِ النَّحْلَةَ فِي الْوُصُولِ إِلَى الزَّهْرَةِ."),
    CAR("سَاعِدِ السَّيَّارَةَ فِي الْوُصُولِ إِلَى الْمَنْزِلِ."),
    FISH("سَاعِدِ السَّمَكَةَ فِي الْوُصُولِ إِلَى الْمَاءِ."),
    RABBIT("ارْسُمْ طَرِيقًا لِلْأَرْنَبِ نَحْوَ الْحَدِيقَةِ."),
    ROBOT("سَاعِدِ الرُّوبُوتَ فِي الْوُصُولِ إِلَى النَّجْمَةِ."),
    BUTTERFLY("سَاعِدِ الْفَرَاشَةَ فِي الْوُصُولِ إِلَى الْحَدِيقَةِ.")
}

internal enum class MotorGroup(val title: String, val scene: MotorScene? = null) {
    VERTICAL("خُطُوطٌ عَمُودِيَّةٌ", MotorScene.BEE),
    HORIZONTAL("خُطُوطٌ أُفُقِيَّةٌ", MotorScene.CAR),
    DIAGONAL("خُطُوطٌ مَائِلَةٌ", MotorScene.RABBIT),
    CURVES("مُنْحَنَيَاتٌ", MotorScene.FISH),
    CIRCLES("دَوَائِرُ"),
    WAVES("أَمْوَاجٌ", MotorScene.FISH),
    TEETH("أَسْنَانٌ"),
    LOOPS("حَلَقَاتٌ"),
    JOINS_AND_DOTS("وَصْلَاتٌ وَنِقَاطٌ", MotorScene.ROBOT)
}

internal data class MotorMovement(
    val points: List<NormalizedPoint>,
    val closes: Boolean = false,
    val dot: Boolean = false
)

internal data class MotorExercise(
    val group: MotorGroup,
    val level: Int,
    val title: String,
    val movements: List<MotorMovement>,
    val scene: MotorScene? = group.scene
) {
    val id = "${group.name.lowercase(java.util.Locale.ROOT)}-$level"
    val guides = movements.mapIndexed { index, move ->
        GuideStrokeSpec(index + 1, move.points,
            if (move.dot) StrokeDirection.TAP_DOT else StrokeDirection.RIGHT_TO_LEFT,
            "", isDotStroke = move.dot)
    }
}

internal object MotorReadiness {
    const val TARGET_PREFIX = "pre-writing:"

    val exercises: List<MotorExercise> = buildList {
        fun group(group: MotorGroup, vararg tasks: Pair<String, List<MotorMovement>>) {
            tasks.forEachIndexed { index, (title, paths) ->
                add(MotorExercise(group, index + 1, title, paths,
                    if (group == MotorGroup.CURVES && index == 2) MotorScene.BUTTERFLY else group.scene))
            }
        }
        group(MotorGroup.VERTICAL,
            "اِنْزِلْ خُطْوَةً قَصِيرَةً" to listOf(line(50, 31, 50, 68)),
            "اِنْزِلْ إِلَى الْهَدَفِ الْبَعِيدِ" to listOf(line(50, 18, 50, 82)),
            "اِرْسُمْ خَطَّيْنِ نَازِلَيْنِ" to listOf(line(70, 25, 70, 76), line(32, 26, 32, 73)),
            "اِبْدَأْ وَتَوَقَّفْ عِنْدَ الْعَلَامَةِ" to listOf(
                line(78, 20, 78, 56), line(50, 32, 50, 81), line(22, 21, 22, 71)))
        group(MotorGroup.HORIZONTAL,
            "اِذْهَبْ يَسَارًا" to listOf(line(70, 53, 31, 53)),
            "اِقْطَعِ الطَّرِيقَ الطَّوِيلَ" to listOf(line(87, 50, 13, 50)),
            "صِلْ إِلَى الْهَدَفِ" to listOf(line(78, 33, 24, 33), line(73, 64, 34, 64)),
            "تَوَقَّفْ عِنْدَ نِهَايَةِ كُلِّ خَطٍّ" to listOf(
                line(83, 25, 45, 25), line(77, 52, 17, 52), line(65, 77, 30, 77)))
        group(MotorGroup.DIAGONAL,
            "اِنْزِلْ مَائِلًا إِلَى الْيَسَارِ" to listOf(line(72, 30, 29, 70)),
            "اِنْزِلْ مَائِلًا إِلَى الْيَمِينِ" to listOf(line(25, 21, 76, 78)),
            "اِتْبَعِ الْمَيْلَ الْقَصِيرَ ثُمَّ الطَّوِيلَ" to listOf(line(83, 27, 58, 47), line(53, 25, 16, 78)),
            "صِلِ النُّقَطَ عَلَى طَرِيقٍ مَائِلٍ" to listOf(line(85, 29, 60, 61, 39, 36, 15, 74)))
        group(MotorGroup.CURVES,
            "اِتْبَعِ الْقَوْسَ" to listOf(curve(80, 63, 73, 18, 27, 18, 20, 63)),
            "اُرْسُمْ قَوْسًا مَفْتُوحًا" to listOf(curve(82, 34, 76, 80, 28, 84, 18, 45)),
            "لُفَّ ثُمَّ امْضِ يَسَارًا" to listOf(curve(77, 35, 92, 54, 48, 58, 43, 46, 30, 39, 25, 58, 17, 64)),
            "اِصْعَدْ وَانْزِلْ عَبْرَ السَّطْرِ" to listOf(curve(83, 63, 66, 20, 53, 29, 47, 62, 41, 90, 21, 76, 16, 42)))
        group(MotorGroup.CIRCLES,
            "أَغْلِقِ الدَّائِرَةَ الْكَبِيرَةَ" to listOf(oval(50, 51, 31, 31, true)),
            "أَغْلِقِ الدَّائِرَةَ الصَّغِيرَةَ" to listOf(oval(50, 51, 21, 21, true)),
            "اِتْبَعِ الشَّكْلَ الْبَيْضَاوِيَّ" to listOf(oval(50, 53, 35, 20, true)),
            "أَغْلِقْ شَكْلَيْنِ مُخْتَلِفَيْنِ" to listOf(oval(70, 48, 15, 23, true), oval(33, 55, 16, 15, true)))
        group(MotorGroup.WAVES,
            "اُرْسُمْ مَوْجَةً وَاحِدَةً" to listOf(wave(1, 18)),
            "اُرْسُمْ مَوْجَتَيْنِ" to listOf(wave(2, 15)),
            "تَابِعْ ثَلَاثَ مَوْجَاتٍ" to listOf(wave(3, 13)),
            "اِصْعَدْ قَلِيلًا ثُمَّ أَعْلَى" to listOf(curve(
                88, 55, 78, 28, 72, 28, 65, 55, 57, 77, 52, 77, 47, 55, 37, 13, 22, 17, 13, 63)))
        group(MotorGroup.TEETH,
            "اُرْسُمْ سِنًّا وَاحِدَةً" to listOf(teeth(1, 68)),
            "اُرْسُمْ سِنَّيْنِ بِحَرَكَةٍ وَاحِدَةٍ" to listOf(teeth(2, 74)),
            "اُرْسُمْ ثَلَاثَ أَسْنَانٍ" to listOf(teeth(3, 77)),
            "ثَلَاثُ أَسْنَانٍ ثُمَّ قَوْسٌ" to listOf(teeth(3, 50).let { move ->
                MotorMovement(move.points + curve(35, 61, 33, 86, 12, 82, 13, 62).points.drop(1))
            }))
        group(MotorGroup.LOOPS,
            "اِلْتَفَّ ثُمَّ اخْرُجْ مِنَ الْحَلْقَةِ" to listOf(curve(
                83, 62, 64, 62, 64, 25, 49, 27, 28, 29, 33, 65, 60, 61, 46, 63, 33, 63, 17, 66)),
            "اُرْسُمْ حَلْقَةً مَفْتُوحَةً ثُمَّ مُغْلَقَةً" to listOf(
                oval(73, 52, 15, 19, false), oval(30, 52, 16, 20, true)),
            "صِلْ بَيْنَ حَلْقَتَيْنِ" to listOf(curve(
                88, 62, 76, 61, 83, 29, 68, 32, 56, 35, 70, 66, 67, 62,
                53, 63, 53, 34, 40, 35, 27, 35, 33, 65, 43, 62, 34, 62, 22, 62, 14, 67)),
            "أَغْلِقِ الْحَلْقَةَ وَانْزِلْ" to listOf(curve(
                86, 59, 71, 60, 60, 36, 64, 35, 76, 33, 76, 61, 55, 60,
                35, 60, 30, 32, 45, 32, 56, 32, 53, 61, 36, 60, 25, 59, 29, 72, 22, 83)))
        group(MotorGroup.JOINS_AND_DOTS,
            "صِلِ الْمُنْحَنَى بِالْخَطِّ" to listOf(curve(85, 35, 79, 58, 65, 66, 49, 66, 37, 66, 23, 66, 15, 66)),
            "اِرْفَعْ إِصْبَعَكَ بَيْنَ الطَّرِيقَيْنِ" to listOf(line(84, 41, 58, 41), line(43, 63, 16, 63)),
            "اُرْسُمْ طَرِيقًا ثُمَّ ضَعْ نُقْطَةً" to listOf(curve(82, 48, 78, 69, 33, 67, 17, 55), dot(49, 82)),
            "اُرْسُمْ ثُمَّ ضَعْ نُقْطَتَيْنِ" to listOf(teeth(2, 70), dot(64, 32), dot(36, 32)))
    }

    fun suggestedLevel(group: MotorGroup, completed: Set<String>): MotorExercise =
        exercises.firstOrNull { it.group == group && it.id !in completed } ?: exercises.last { it.group == group }

    fun supportAfter(failures: Int, younger: Boolean): MotorSupport = MotorSupport(
        extraTolerance = ((if (younger) 0.009f else 0f) + failures.coerceIn(0, 4) * .006f),
        emphasizeStart = failures >= 2,
        suggestReplay = failures >= 2,
        suggestEasier = failures >= 3
    )

    fun independent(stage: HandwritingStage, usedHelp: Boolean, success: Boolean): Boolean =
        stage == HandwritingStage.FREE_WRITING && !usedHelp && success

    private fun p(x: Int, y: Int) = NormalizedPoint(x / 100f, y / 100f)
    private fun line(vararg coords: Int) = MotorMovement(coords.toList().chunked(2).map { p(it[0], it[1]) })
    private fun dot(x: Int, y: Int) = MotorMovement(listOf(p(x, y)), dot = true)

    private fun curve(vararg coords: Int): MotorMovement {
        val knots = line(*coords).points
        return MotorMovement(buildList {
            add(knots.first())
            for (index in 0 until knots.lastIndex step 3) {
                val (a, b, c, d) = knots.subList(index, index + 4)
                for (step in 1..16) {
                    val t = step / 16f
                    val u = 1f - t
                    fun blend(w: Float, x: Float, y: Float, z: Float) =
                        u*u*u*w + 3*u*u*t*x + 3*u*t*t*y + t*t*t*z
                    add(NormalizedPoint(blend(a.x,b.x,c.x,d.x), blend(a.y,b.y,c.y,d.y)))
                }
            }
        })
    }

    private fun oval(x: Int, y: Int, rx: Int, ry: Int, closed: Boolean): MotorMovement {
        val points = (0..40).map { i ->
            val angle = -PI / 2 - (if (closed) 2 * PI else 1.55 * PI) * (i / 40.0)
            NormalizedPoint((x + cos(angle) * rx).toFloat() / 100, (y + sin(angle) * ry).toFloat() / 100)
        }
        return MotorMovement(if (closed) points.dropLast(1) + points.first() else points, closes = closed)
    }

    private fun wave(count: Int, amplitude: Int) = MotorMovement((0..count * 28).map { i ->
        val f = i / (count * 28f)
        NormalizedPoint(.87f - f * .74f, .54f - amplitude / 100f * sin(2 * PI * count * f).toFloat())
    })

    private fun teeth(count: Int, width: Int): MotorMovement {
        val segment = width / count.toFloat()
        return MotorMovement(buildList {
            add(p(85, 61))
            repeat(count) { i ->
                val x = 85 - i * segment
                val move = curve(x.roundToInt(), 61, (x - segment * .25f).roundToInt(), 61,
                    (x - segment * .29f).roundToInt(), 46, (x - segment * .42f).roundToInt(), 44,
                    (x - segment * .55f).roundToInt(), 43, (x - segment * .54f).roundToInt(), 61,
                    (x - segment).roundToInt(), 61)
                addAll(move.points.drop(1))
            }
        })
    }
}

internal data class MotorSupport(
    val extraTolerance: Float, val emphasizeStart: Boolean, val suggestReplay: Boolean, val suggestEasier: Boolean
)

internal enum class MotorIssue(val hint: String) {
    START("اِبْدَأْ مِنَ النُّقْطَةِ الْخَضْرَاءِ."),
    DIRECTION("اِتَّبِعِ السَّهْمَ فِي هَذَا الِاتِّجَاهِ."),
    END("تَابِعْ حَتَّى تَصِلَ إِلَى نِهَايَةِ الطَّرِيقِ."),
    PATH("تَابِعِ الطَّرِيقَ مِنَ الْبِدَايَةِ إِلَى النِّهَايَةِ."),
    CLOSURE("لِنُغْلِقِ الْحَلْقَةَ عِنْدَ نُقْطَةِ الْبِدَايَةِ."),
    LIFT("اِرْفَعْ إِصْبَعَكَ ثُمَّ ابْدَأِ الْحَرَكَةَ التَّالِيَةَ."),
    DOT("ضَعْ نُقْطَةً فِي الْمَكَانِ الْمُحَدَّدِ."),
    EXTRA("لِنُجَرِّبْ مَرَّةً أُخْرَى بِهُدُوءٍ.")
}

internal data class MotorAssessment(val issue: MotorIssue?, val movementIndex: Int, val coverage: Int) {
    val passed get() = issue == null
}

internal object MotorAssessmentEngine {
    fun evaluate(exercise: MotorExercise, ink: List<DrawnStroke>, extraTolerance: Float = 0f): MotorAssessment {
        val tolerance = (when (exercise.level) { 1 -> .079f; 2 -> .072f; 3 -> .064f; else -> .058f }) +
            extraTolerance.coerceIn(0f, .033f)
        val paths = ink.map { it.points }.filter { it.isNotEmpty() }
        var consumed = 0
        var totalCoverage = 0
        val orderedDots = exercise.movements.takeLastWhile { it.dot }
        val bodies = exercise.movements.dropLast(orderedDots.size)
        fun reject(issue: MotorIssue, index: Int) =
            MotorAssessment(issue, index, (totalCoverage / exercise.movements.size).coerceIn(0, 99))
        for ((index, move) in bodies.withIndex()) {
            var trace = paths.getOrNull(consumed++) ?: return reject(MotorIssue.START, index)
            val guide = move.points
            val start = guide.first()
            val end = guide.last()
            val beginGap = distance(trace.first(), start)
            if (beginGap > tolerance * 1.4f) {
                return reject(if (distance(trace.first(), end) <= tolerance * 1.4f) MotorIssue.DIRECTION else MotorIssue.START, index)
            }
            // A short lift can resume the same movement. A different movement
            // still requires a new stroke, even if the ink crosses its target.
            while (distance(trace.last(), end) > tolerance * .9f || length(trace) < length(guide) * .67f) {
                val next = paths.getOrNull(consumed) ?: break
                if (next.size < 2 || distance(trace.last(), next.first()) > tolerance * .53f) break
                trace = trace + next
                consumed++
            }
            val expectedLength = length(guide)
            val actualLength = length(trace)
            if (actualLength < expectedLength * .67f) return reject(MotorIssue.PATH, index)
            if (actualLength > expectedLength * 1.75f) return reject(
                if (index < bodies.lastIndex) MotorIssue.LIFT else MotorIssue.EXTRA, index)
            if (move.closes && distance(trace.first(), trace.last()) > tolerance) return reject(MotorIssue.CLOSURE, index)
            if (distance(trace.last(), end) > tolerance * 1.23f) return reject(MotorIssue.END, index)
            val ordered = OrderedStrokeCheck.isComplete(guide, trace, tolerance * 1.48f)
            if (!ordered) return reject(
                if (OrderedStrokeCheck.isComplete(guide, trace.reversed(), tolerance * 1.48f)) MotorIssue.DIRECTION
                else MotorIssue.PATH, index)
            val checks = sample(guide, expectedLength)
            val recorded = sample(trace, actualLength)
            val inside = recorded.count { point -> checks.any { distance(point, it) <= tolerance } }
                .toFloat() / recorded.size
            if (inside < .87f) return reject(MotorIssue.PATH, index)
            totalCoverage += (inside * 100f).roundToInt()
        }
        val taps = paths.drop(consumed).toMutableList()
        for ((index, dot) in orderedDots.withIndex()) {
            val match = taps.indexOfFirst { stroke ->
                length(stroke) <= .074f && stroke.all { distance(it, dot.points.first()) <= tolerance }
            }
            if (match < 0) return reject(MotorIssue.DOT, bodies.size + index)
            taps.removeAt(match)
            totalCoverage += 100
        }
        if (taps.isNotEmpty()) return reject(MotorIssue.EXTRA, exercise.movements.lastIndex)
        return MotorAssessment(null, exercise.movements.size, totalCoverage / exercise.movements.size)
    }

    private fun sample(points: List<NormalizedPoint>, length: Float) =
        AdvancedHandwritingEngine.resamplePolyline(points, (length / .013f).roundToInt().coerceIn(3, 320))
    private fun distance(a: NormalizedPoint, b: NormalizedPoint) = hypot(a.x - b.x, a.y - b.y)
    private fun length(path: List<NormalizedPoint>) =
        path.zipWithNext().sumOf { (a, b) -> distance(a, b).toDouble() }.toFloat()
}
