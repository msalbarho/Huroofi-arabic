package com.example.handwriting

/**
 * Contextual Noto landmarks for structures whose placement cannot be fixed by
 * an affine fit. The isolated lesson data and the catalogue's stroke plans
 * remain responsible for the taught movements and accepted alternatives.
 */
internal object ArabicContextualPenGuides {
    fun refine(spec: HandwritingLetterSpec): HandwritingLetterSpec {
        val form = spec.formType
        if (form == LetterFormType.ISOLATED) return spec

        return when (spec.letterId) {
            "أ" -> if (form == LetterFormType.MEDIAL || form == LetterFormType.FINAL) alifJoin(spec) else spec
            "د", "ذ" -> if (form == LetterFormType.MEDIAL || form == LetterFormType.FINAL) {
                replaceBody(spec, points(
                    67 to 62, 62 to 61, 58 to 58, 56 to 53, 54 to 47, 52 to 42, 51 to 36,
                    51 to 40, 53 to 46, 55 to 51, 58 to 57, 55 to 60, 48 to 62, 41 to 63, 34 to 61
                ))
            } else spec
            "ر", "ز" -> rightJoiningCurve(spec)
            "س", "ش" -> connectedSeen(spec)
            "ص", "ض" -> connectedSad(spec)
            "ف", "ق" -> connectedFa(spec)
            "ي" -> if (form == LetterFormType.FINAL) replaceBody(spec, points(
                70 to 62, 64 to 62, 57 to 61, 58 to 63, 62 to 66, 65 to 70,
                64 to 74, 59 to 77, 52 to 80, 44 to 81, 37 to 80, 32 to 77, 29 to 72, 29 to 64
            )) else spec
            "ط", "ظ" -> emphatic(spec)
            "ع", "غ" -> if (form == LetterFormType.INITIAL) replaceBody(spec, points(
                59 to 39, 54 to 37, 48 to 37, 43 to 40, 40 to 45, 41 to 51, 46 to 55, 53 to 57,
                61 to 55, 67 to 54, 60 to 58, 51 to 60, 42 to 62, 33 to 62
            )) else spec
            "ج", "ح", "خ" -> if (form == LetterFormType.FINAL) replaceBody(spec, points(
                73 to 61, 66 to 60, 61 to 55, 58 to 49, 57 to 42, 52 to 40, 44 to 38,
                36 to 36, 30 to 37, 27 to 41, 31 to 37, 38 to 37, 47 to 40, 56 to 43,
                51 to 47, 43 to 51, 35 to 57, 30 to 65, 29 to 73, 34 to 80, 43 to 84,
                54 to 85, 65 to 82
            )) else spec
            "ك" -> connectedKaf(spec)
            "م" -> connectedMeem(spec)
            "هـ" -> connectedHaa(spec)
            "و" -> if (form == LetterFormType.MEDIAL || form == LetterFormType.FINAL) {
                replaceBody(spec, points(
                    66 to 62, 58 to 62, 49 to 62, 43 to 59, 40 to 54, 40 to 49, 42 to 43, 47 to 39,
                    53 to 39, 57 to 43, 60 to 50, 61 to 57, 61 to 63, 59 to 69, 55 to 75,
                    48 to 78, 41 to 79, 35 to 77
                ))
            } else spec
            else -> spec
        }
    }

    private fun alifJoin(spec: HandwritingLetterSpec): HandwritingLetterSpec {
        fun plan(strokes: List<GuideStrokeSpec>): List<GuideStrokeSpec> {
            val foot = strokes.first { it.direction == StrokeDirection.TOP_TO_BOTTOM }.points.last()
            return strokes.map { stroke ->
                if (stroke.direction != StrokeDirection.RIGHT_TO_LEFT) stroke else stroke.copy(
                    points = listOf(NormalizedPoint(0.55f, 0.62f), NormalizedPoint(0.52f, 0.618f), foot),
                    isShortJoin = true
                )
            }
        }
        return spec.copy(strokes = plan(spec.strokes), alternativeStrokePlans = spec.alternativeStrokePlans.map(::plan))
    }

    private fun rightJoiningCurve(spec: HandwritingLetterSpec): HandwritingLetterSpec {
        if (spec.formType == LetterFormType.INITIAL) return spec
        return replaceBody(spec, points(
            66 to 62, 62 to 61, 59 to 58, 57 to 52,
            55 to 46, 53 to 40, 54 to 45, 56 to 51, 59 to 58,
            58 to 65, 55 to 72, 49 to 77, 42 to 79, 34 to 77
        ))
    }

    private fun connectedSeen(spec: HandwritingLetterSpec): HandwritingLetterSpec {
        if (spec.formType == LetterFormType.INITIAL) return spec
        val medial = spec.formType == LetterFormType.MEDIAL
        val teeth = if (medial) listOf(
            75 to 63, 72 to 63, 69 to 60, 68 to 55, 70 to 48, 68 to 51, 65 to 58,
            62 to 62, 57 to 63, 53 to 61, 53 to 56, 55 to 49, 53 to 52, 50 to 58,
            47 to 62, 41 to 64, 36 to 63, 32 to 60, 34 to 55, 31 to 58, 28 to 62, 23 to 64, 22 to 64
        ) else listOf(
            87 to 63, 84 to 64, 81 to 62, 79 to 57, 80 to 47, 78 to 50, 75 to 58,
            72 to 62, 67 to 63, 64 to 61, 64 to 55, 66 to 48, 64 to 51, 61 to 58,
            58 to 62, 53 to 63, 49 to 61, 45 to 55, 44 to 50, 45 to 55, 47 to 62,
            46 to 71, 42 to 78, 36 to 83, 29 to 86, 22 to 85, 16 to 82, 13 to 77, 12 to 70, 12 to 64
        )
        return replaceBody(spec, smooth(teeth))
    }

    private fun connectedSad(spec: HandwritingLetterSpec): HandwritingLetterSpec {
        val medial = spec.formType == LetterFormType.MEDIAL
        if (!medial && spec.formType != LetterFormType.INITIAL) return spec
        val shift = if (medial) -3 else 0
        val loop = listOf(
            44 to 58, 47 to 51, 52 to 45, 58 to 41, 64 to 38, 70 to 39, 75 to 44,
            78 to 49, 76 to 54, 71 to 58, 63 to 61, 53 to 62, 45 to 61, 40 to 59,
            36 to 57, 33 to 51, 32 to 56, 28 to 60, 22 to 62
        ).map { (x, y) -> (x + shift) to y }
        val lead = if (medial) listOf(81 to 62, 74 to 61, 64 to 60, 54 to 62, 46 to 61) else emptyList()
        return replaceBody(spec, smooth(lead + loop))
    }

    private fun connectedFa(spec: HandwritingLetterSpec): HandwritingLetterSpec =
        if (spec.formType == LetterFormType.MEDIAL) replaceBody(spec, points(
            66 to 63, 61 to 62, 57 to 61, 55 to 58, 58 to 53, 59 to 48, 57 to 43,
            52 to 39, 47 to 39, 42 to 42, 40 to 47, 40 to 52, 44 to 56,
            50 to 59, 48 to 61, 41 to 62, 34 to 62
        )) else spec

    private fun emphatic(spec: HandwritingLetterSpec): HandwritingLetterSpec {
        val initial = spec.formType == LetterFormType.INITIAL
        val final = spec.formType == LetterFormType.FINAL
        val stem = points(35 to 14, 35 to 22, 36 to 31, 38 to 41, 39 to 50)
        val loop = buildList {
            if (!initial) addAll(listOf(75 to 62, 68 to 59, 56 to 61, 42 to 62, 34 to 61))
            addAll(listOf(
                34 to 61, 39 to 55, 45 to 48, 52 to 42, 60 to 38, 66 to 38, 71 to 42,
                73 to 48, 72 to 54, 67 to 58, 59 to 60, 50 to 61, 42 to 62, 32 to 62,
                (if (final) 26 else 25) to (if (final) 60 else 62)
            ))
        }
        val bowl = smooth(loop)
        return replace(spec) { stroke -> if (stroke.direction == StrokeDirection.TOP_TO_BOTTOM) stem else bowl }
    }

    private fun connectedKaf(spec: HandwritingLetterSpec): HandwritingLetterSpec = when (spec.formType) {
        LetterFormType.INITIAL -> replaceBody(spec, points(
            64 to 15, 56 to 19, 47 to 24, 40 to 28, 39 to 32, 44 to 36, 51 to 41,
            56 to 48, 57 to 54, 53 to 58, 45 to 61, 35 to 62
        ))
        LetterFormType.MEDIAL -> replaceBody(spec, points(
            67 to 61, 60 to 60, 55 to 56, 52 to 50, 48 to 42, 43 to 36, 38 to 31,
            35 to 27, 40 to 23, 50 to 18, 63 to 12, 52 to 17, 42 to 22, 36 to 26,
            38 to 31, 45 to 38, 50 to 44, 53 to 52, 51 to 57, 45 to 60, 36 to 62
        ))
        else -> spec
    }

    private fun connectedMeem(spec: HandwritingLetterSpec): HandwritingLetterSpec = when (spec.formType) {
        LetterFormType.INITIAL -> replaceBody(spec, points(
            44 to 55, 48 to 47, 53 to 40, 59 to 38, 64 to 43, 66 to 51, 65 to 57,
            62 to 61, 55 to 60, 47 to 58, 40 to 60, 34 to 62
        ))
        LetterFormType.MEDIAL -> replaceBody(spec, points(
            68 to 61, 63 to 60, 60 to 54, 57 to 46, 54 to 40, 51 to 40,
            46 to 44, 42 to 49, 39 to 54, 40 to 58, 45 to 62, 51 to 61,
            43 to 61, 37 to 61, 31 to 62
        ))
        LetterFormType.FINAL -> replaceBody(spec, points(
            67 to 61, 62 to 60, 58 to 55, 57 to 49, 56 to 44, 53 to 41, 47 to 44,
            42 to 48, 40 to 53, 42 to 58, 48 to 61, 55 to 62, 47 to 61,
            40 to 58, 35 to 58, 31 to 62, 30 to 69, 31 to 78, 34 to 88
        ))
        else -> spec
    }

    private fun connectedHaa(spec: HandwritingLetterSpec): HandwritingLetterSpec = when (spec.formType) {
        LetterFormType.INITIAL -> replaceBody(spec, points(
            47 to 31, 53 to 34, 59 to 38, 63 to 44, 66 to 50, 67 to 55, 66 to 60,
            61 to 63, 56 to 62, 51 to 59, 50 to 55, 53 to 50, 54 to 44, 52 to 39,
            47 to 35, 42 to 37, 39 to 41, 37 to 46, 38 to 51, 43 to 55, 49 to 56,
            48 to 59, 42 to 61, 34 to 62
        ))
        LetterFormType.MEDIAL -> replaceBody(spec, points(
            66 to 61, 60 to 61, 55 to 64, 59 to 68, 59 to 73, 55 to 78, 48 to 79,
            44 to 75, 42 to 69, 42 to 63, 44 to 56, 47 to 47, 51 to 39, 55 to 34,
            56 to 40, 57 to 46, 56 to 51, 52 to 55, 46 to 58, 39 to 61, 33 to 62
        ))
        else -> spec
    }

    private fun replaceBody(spec: HandwritingLetterSpec, points: List<NormalizedPoint>): HandwritingLetterSpec =
        replace(spec) { points }

    private fun replace(
        spec: HandwritingLetterSpec,
        body: (GuideStrokeSpec) -> List<NormalizedPoint>
    ): HandwritingLetterSpec {
        fun plan(strokes: List<GuideStrokeSpec>) =
            strokes.map { if (it.isDotStroke) it else it.copy(points = body(it)) }
        return spec.copy(
            strokes = plan(spec.strokes),
            alternativeStrokePlans = spec.alternativeStrokePlans.map(::plan)
        )
    }

    private fun points(vararg coordinates: Pair<Int, Int>) = smooth(coordinates.asList())

    private fun smooth(coordinates: List<Pair<Int, Int>>) =
        ArabicPenPaths.roundJoins(coordinates.map { (x, y) -> NormalizedPoint(x / 100f, y / 100f) })
}
