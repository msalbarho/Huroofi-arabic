package com.example.handwriting

object ArabicHandwritingCatalog {

    private fun p(x: Float, y: Float) = NormalizedPoint(x, y)

    private fun dotStroke(order: Int, dot: DotSpec, hint: String = "ضَعِ النُّقْطَةَ"): GuideStrokeSpec {
        return GuideStrokeSpec(
            strokeOrder = order,
            points = listOf(p(dot.x, dot.y)),
            direction = StrokeDirection.TAP_DOT,
            hintText = hint,
            isDotStroke = true
        )
    }

    private fun buildWithDots(
        baseOrderStart: Int,
        dots: List<DotSpec>,
        hint: String = "ضَعِ النُّقْطَةَ"
    ): List<GuideStrokeSpec> {
        return dots.mapIndexed { idx, d ->
            dotStroke(baseOrderStart + idx, d, hint)
        }
    }

    private fun dotsFirstAlternative(
        bodyStrokes: List<GuideStrokeSpec>,
        dots: List<DotSpec>
    ): List<List<GuideStrokeSpec>> {
        if (dots.isEmpty()) return emptyList()
        val reorderedDots = dots.mapIndexed { i, d -> dotStroke(i + 1, d) }
        val reorderedBody = bodyStrokes.mapIndexed { i, s -> s.copy(strokeOrder = dots.size + i + 1) }
        return listOf(reorderedDots + reorderedBody)
    }

    val isolatedSpecs: Map<String, HandwritingLetterSpec> = run {
        val list = listOf(
            // 1. أ - Alif
            run {
                val alif = GuideStrokeSpec(
                    strokeOrder = 1,
                    points = listOf(p(0.50f, 0.30f), p(0.50f, 0.44f), p(0.50f, 0.58f), p(0.50f, 0.72f), p(0.50f, 0.85f)),
                    direction = StrokeDirection.TOP_TO_BOTTOM,
                    hintText = "انْزِلْ بِخَطٍّ مُسْتَقِيمٍ مِنَ الْأَعْلَى إِلَى الْأَسْفَلِ"
                )
                val hamza = GuideStrokeSpec(
                    strokeOrder = 2,
                    points = listOf(p(0.58f, 0.12f), p(0.49f, 0.10f), p(0.41f, 0.16f), p(0.56f, 0.19f), p(0.41f, 0.24f)),
                    direction = StrokeDirection.CURVE_COUNTERCLOCKWISE,
                    hintText = "ارْسُمِ الْهَمْزَةَ اللَّطِيفَةَ فَوْقَ الْأَلِفِ"
                )
                HandwritingLetterSpec(
                    letterId = "أ",
                    letterName = "أَلِف",
                    formType = LetterFormType.ISOLATED,
                    connectsAfter = false,
                    strokes = listOf(alif, hamza),
                    dots = emptyList(),
                    alternativeStrokePlans = listOf(
                        listOf(hamza.copy(strokeOrder = 1), alif.copy(strokeOrder = 2))
                    ),
                    similarGroupChars = emptyList(),
                    difficultyLevel = 1,
                    toleranceRadius = 0.15f
                )
            },
            // 2. ب - Baa
            run {
                val body = GuideStrokeSpec(
                    strokeOrder = 1,
                    points = listOf(p(0.80f, 0.44f), p(0.77f, 0.62f), p(0.64f, 0.72f), p(0.50f, 0.73f), p(0.36f, 0.72f), p(0.23f, 0.62f), p(0.20f, 0.44f)),
                    direction = StrokeDirection.RIGHT_TO_LEFT,
                    hintText = "ابْدَأْ مِنَ الْيَمِينِ وَامْشِ فِي طَبَقٍ نَحْوَ الْيَسَارِ"
                )
                val dots = listOf(DotSpec(0.50f, 0.86f, DotPlacement.BELOW))
                HandwritingLetterSpec(
                    letterId = "ب",
                    letterName = "بَاء",
                    strokes = listOf(body) + buildWithDots(2, dots, "ضَعْ نُقْطَةً وَاحِدَةً تَحْتَ الطَّبَقِ"),
                    dots = dots,
                    alternativeStrokePlans = dotsFirstAlternative(listOf(body), dots),
                    similarGroupChars = listOf("ت", "ث"),
                    difficultyLevel = 1,
                    toleranceRadius = 0.15f
                )
            },
            // 3. ت - Taa
            run {
                val body = GuideStrokeSpec(
                    strokeOrder = 1,
                    points = listOf(p(0.80f, 0.46f), p(0.77f, 0.64f), p(0.64f, 0.74f), p(0.50f, 0.75f), p(0.36f, 0.74f), p(0.23f, 0.64f), p(0.20f, 0.46f)),
                    direction = StrokeDirection.RIGHT_TO_LEFT,
                    hintText = "ارْسُمِ الطَّبَقَ مِنَ الْيَمِينِ إِلَى الْيَسَارِ"
                )
                val dots = listOf(
                    DotSpec(0.43f, 0.34f, DotPlacement.ABOVE),
                    DotSpec(0.57f, 0.34f, DotPlacement.ABOVE)
                )
                HandwritingLetterSpec(
                    letterId = "ت",
                    letterName = "تَاء",
                    strokes = listOf(body) + buildWithDots(2, dots, "ضَعْ نُقْطَتَيْنِ فَوْقَ الطَّبَقِ"),
                    dots = dots,
                    alternativeStrokePlans = dotsFirstAlternative(listOf(body), dots),
                    similarGroupChars = listOf("ب", "ث"),
                    difficultyLevel = 1,
                    toleranceRadius = 0.15f
                )
            },
            // 4. ث - Thaa
            run {
                val body = GuideStrokeSpec(
                    strokeOrder = 1,
                    points = listOf(p(0.80f, 0.48f), p(0.77f, 0.66f), p(0.64f, 0.76f), p(0.50f, 0.77f), p(0.36f, 0.76f), p(0.23f, 0.66f), p(0.20f, 0.48f)),
                    direction = StrokeDirection.RIGHT_TO_LEFT,
                    hintText = "ارْسُمِ الطَّبَقَ مِنَ الْيَمِينِ إِلَى الْيَسَارِ"
                )
                val dots = listOf(
                    DotSpec(0.42f, 0.36f, DotPlacement.ABOVE),
                    DotSpec(0.58f, 0.36f, DotPlacement.ABOVE),
                    DotSpec(0.50f, 0.24f, DotPlacement.ABOVE)
                )
                HandwritingLetterSpec(
                    letterId = "ث",
                    letterName = "ثَاء",
                    strokes = listOf(body) + buildWithDots(2, dots, "ضَعْ ثَلَاثَ نِقَاطٍ فَوْقَ الطَّبَقِ"),
                    dots = dots,
                    alternativeStrokePlans = dotsFirstAlternative(listOf(body), dots),
                    similarGroupChars = listOf("ب", "ت"),
                    difficultyLevel = 2,
                    toleranceRadius = 0.15f
                )
            },
            // 5. ج - Jeem
            run {
                val head = GuideStrokeSpec(
                    strokeOrder = 1,
                    points = listOf(p(0.34f, 0.30f), p(0.52f, 0.26f), p(0.72f, 0.31f)),
                    direction = StrokeDirection.LEFT_TO_RIGHT,
                    hintText = "ابْدَأْ بِرَسْمِ الرَّأْسِ مِنَ الْيَسَارِ إِلَى الْيَمِينِ"
                )
                val belly = GuideStrokeSpec(
                    strokeOrder = 2,
                    points = listOf(p(0.72f, 0.31f), p(0.54f, 0.44f), p(0.70f, 0.62f), p(0.56f, 0.78f), p(0.36f, 0.80f), p(0.24f, 0.65f)),
                    direction = StrokeDirection.CURVE_COUNTERCLOCKWISE,
                    hintText = "انْزِلْ بِقَوْسٍ كَبِيرٍ لِتَكْوِينِ الْبَطْنِ"
                )
                val continuous = GuideStrokeSpec(
                    strokeOrder = 1,
                    points = head.points + belly.points.drop(1),
                    direction = StrokeDirection.CURVE_COUNTERCLOCKWISE,
                    hintText = "ارْسُمِ الرَّأْسَ ثُمَّ انْزِلْ بِبَطْنٍ كَبِيرٍ"
                )
                val dots = listOf(DotSpec(0.49f, 0.58f, DotPlacement.INSIDE))
                HandwritingLetterSpec(
                    letterId = "ج",
                    letterName = "جِيم",
                    strokes = listOf(continuous) + buildWithDots(2, dots, "ضَعْ نُقْطَةً دَاخِلَ الْبَطْنِ"),
                    dots = dots,
                    alternativeStrokePlans = listOf(
                        listOf(head, belly) + buildWithDots(3, dots)
                    ) + dotsFirstAlternative(listOf(continuous), dots),
                    similarGroupChars = listOf("ح", "خ"),
                    difficultyLevel = 2,
                    toleranceRadius = 0.15f
                )
            },
            // 6. ح - Haa
            run {
                val head = GuideStrokeSpec(
                    strokeOrder = 1,
                    points = listOf(p(0.34f, 0.30f), p(0.52f, 0.26f), p(0.72f, 0.31f)),
                    direction = StrokeDirection.LEFT_TO_RIGHT,
                    hintText = "ابْدَأْ بِالرَّأْسِ مِنَ الْيَسَارِ إِلَى الْيَمِينِ"
                )
                val belly = GuideStrokeSpec(
                    strokeOrder = 2,
                    points = listOf(p(0.72f, 0.31f), p(0.54f, 0.44f), p(0.70f, 0.62f), p(0.56f, 0.78f), p(0.36f, 0.80f), p(0.24f, 0.65f)),
                    direction = StrokeDirection.CURVE_COUNTERCLOCKWISE,
                    hintText = "انْزِلْ بِقَوْسٍ كَبِيرٍ دُونَ نِقَاطٍ"
                )
                val continuous = GuideStrokeSpec(
                    strokeOrder = 1,
                    points = head.points + belly.points.drop(1),
                    direction = StrokeDirection.CURVE_COUNTERCLOCKWISE,
                    hintText = "ارْسُمِ الْحَاءَ دُونَ أَيِّ نُقْطَةٍ"
                )
                HandwritingLetterSpec(
                    letterId = "ح",
                    letterName = "حَاء",
                    strokes = listOf(continuous),
                    dots = emptyList(),
                    alternativeStrokePlans = listOf(listOf(head, belly)),
                    similarGroupChars = listOf("ج", "خ"),
                    difficultyLevel = 2,
                    toleranceRadius = 0.15f
                )
            },
            // 7. خ - Khaa
            run {
                val head = GuideStrokeSpec(
                    strokeOrder = 1,
                    points = listOf(p(0.34f, 0.32f), p(0.52f, 0.28f), p(0.72f, 0.33f)),
                    direction = StrokeDirection.LEFT_TO_RIGHT,
                    hintText = "ابْدَأْ بِالرَّأْسِ مِنَ الْيَسَارِ إِلَى الْيَمِينِ"
                )
                val belly = GuideStrokeSpec(
                    strokeOrder = 2,
                    points = listOf(p(0.72f, 0.33f), p(0.54f, 0.46f), p(0.70f, 0.64f), p(0.56f, 0.80f), p(0.36f, 0.82f), p(0.24f, 0.66f)),
                    direction = StrokeDirection.CURVE_COUNTERCLOCKWISE,
                    hintText = "انْزِلْ بِالْقَوْسِ الْكَبِيرِ"
                )
                val continuous = GuideStrokeSpec(
                    strokeOrder = 1,
                    points = head.points + belly.points.drop(1),
                    direction = StrokeDirection.CURVE_COUNTERCLOCKWISE,
                    hintText = "ارْسُمِ الْخَاءَ ثُمَّ ضَعِ النُّقْطَةَ فَوْقَ رَأْسِهَا"
                )
                val dots = listOf(DotSpec(0.50f, 0.16f, DotPlacement.ABOVE))
                HandwritingLetterSpec(
                    letterId = "خ",
                    letterName = "خَاء",
                    strokes = listOf(continuous) + buildWithDots(2, dots, "ضَعْ نُقْطَةً فَوْقَ الرَّأْسِ"),
                    dots = dots,
                    alternativeStrokePlans = listOf(
                        listOf(head, belly) + buildWithDots(3, dots)
                    ) + dotsFirstAlternative(listOf(continuous), dots),
                    similarGroupChars = listOf("ج", "ح"),
                    difficultyLevel = 2,
                    toleranceRadius = 0.15f
                )
            },
            // 8. د - Daal
            run {
                val body = GuideStrokeSpec(
                    strokeOrder = 1,
                    points = listOf(p(0.56f, 0.34f), p(0.66f, 0.48f), p(0.65f, 0.64f), p(0.46f, 0.68f), p(0.28f, 0.65f)),
                    direction = StrokeDirection.DOWN_THEN_LEFT,
                    hintText = "انْحَنِ لِلْأَسْفَلِ ثُمَّ اتَّجِهْ يَسَارًا"
                )
                HandwritingLetterSpec(
                    letterId = "د",
                    letterName = "دَال",
                    connectsAfter = false,
                    strokes = listOf(body),
                    dots = emptyList(),
                    similarGroupChars = listOf("ذ"),
                    difficultyLevel = 1,
                    toleranceRadius = 0.15f
                )
            },
            // 9. ذ - Dhaal
            run {
                val body = GuideStrokeSpec(
                    strokeOrder = 1,
                    points = listOf(p(0.56f, 0.38f), p(0.66f, 0.52f), p(0.65f, 0.68f), p(0.46f, 0.72f), p(0.28f, 0.69f)),
                    direction = StrokeDirection.DOWN_THEN_LEFT,
                    hintText = "انْحَنِ لِلْأَسْفَلِ ثُمَّ اتَّجِهْ يَسَارًا"
                )
                val dots = listOf(DotSpec(0.52f, 0.22f, DotPlacement.ABOVE))
                HandwritingLetterSpec(
                    letterId = "ذ",
                    letterName = "ذَال",
                    connectsAfter = false,
                    strokes = listOf(body) + buildWithDots(2, dots, "ضَعِ النُّقْطَةَ فَوْقَ الذَّالِ"),
                    dots = dots,
                    alternativeStrokePlans = dotsFirstAlternative(listOf(body), dots),
                    similarGroupChars = listOf("د"),
                    difficultyLevel = 1,
                    toleranceRadius = 0.15f
                )
            },
            // 10. ر - Raa
            run {
                val body = GuideStrokeSpec(
                    strokeOrder = 1,
                    points = listOf(p(0.64f, 0.36f), p(0.61f, 0.52f), p(0.50f, 0.66f), p(0.36f, 0.76f), p(0.24f, 0.80f)),
                    direction = StrokeDirection.DOWN_THEN_LEFT,
                    hintText = "تَزَحْلَقْ بِمَيْلٍ نَحْوَ الْأَسْفَلِ وَالْيَسَارِ"
                )
                HandwritingLetterSpec(
                    letterId = "ر",
                    letterName = "رَاء",
                    connectsAfter = false,
                    strokes = listOf(body),
                    dots = emptyList(),
                    similarGroupChars = listOf("ز"),
                    difficultyLevel = 1,
                    toleranceRadius = 0.15f
                )
            },
            // 11. ز - Zaay
            run {
                val body = GuideStrokeSpec(
                    strokeOrder = 1,
                    points = listOf(p(0.64f, 0.40f), p(0.61f, 0.56f), p(0.50f, 0.70f), p(0.36f, 0.80f), p(0.24f, 0.84f)),
                    direction = StrokeDirection.DOWN_THEN_LEFT,
                    hintText = "تَزَحْلَقْ بِمَيْلٍ ثُمَّ ضَعِ النُّقْطَةَ فَوْقَهُ"
                )
                val dots = listOf(DotSpec(0.56f, 0.24f, DotPlacement.ABOVE))
                HandwritingLetterSpec(
                    letterId = "ز",
                    letterName = "زَاي",
                    connectsAfter = false,
                    strokes = listOf(body) + buildWithDots(2, dots, "ضَعِ النُّقْطَةَ فَوْقَ الزَّايِ"),
                    dots = dots,
                    alternativeStrokePlans = dotsFirstAlternative(listOf(body), dots),
                    similarGroupChars = listOf("ر"),
                    difficultyLevel = 1,
                    toleranceRadius = 0.15f
                )
            },
            // 12. س - Seen
            run {
                val body = GuideStrokeSpec(
                    strokeOrder = 1,
                    points = listOf(
                        p(0.84f, 0.44f), p(0.78f, 0.57f), p(0.71f, 0.44f),
                        p(0.64f, 0.57f), p(0.57f, 0.44f), p(0.52f, 0.66f),
                        p(0.40f, 0.78f), p(0.26f, 0.74f), p(0.18f, 0.54f)
                    ),
                    direction = StrokeDirection.RIGHT_TO_LEFT,
                    hintText = "ارْسُمْ ثَلَاثَ أَسْنَانٍ ثُمَّ انْزِلْ بِكَأْسٍ عَمِيقٍ"
                )
                HandwritingLetterSpec(
                    letterId = "س",
                    letterName = "سِين",
                    strokes = listOf(body),
                    dots = emptyList(),
                    similarGroupChars = listOf("ش"),
                    difficultyLevel = 3,
                    toleranceRadius = 0.15f
                )
            },
            // 13. ش - Sheen
            run {
                val body = GuideStrokeSpec(
                    strokeOrder = 1,
                    points = listOf(
                        p(0.84f, 0.48f), p(0.78f, 0.60f), p(0.71f, 0.48f),
                        p(0.64f, 0.60f), p(0.57f, 0.48f), p(0.52f, 0.68f),
                        p(0.40f, 0.80f), p(0.26f, 0.76f), p(0.18f, 0.56f)
                    ),
                    direction = StrokeDirection.RIGHT_TO_LEFT,
                    hintText = "ارْسُمِ الْأَسْنَانَ وَالْكَأْسَ ثُمَّ ثَلَاثَ نِقَاطٍ"
                )
                val dots = listOf(
                    DotSpec(0.62f, 0.33f, DotPlacement.ABOVE),
                    DotSpec(0.78f, 0.33f, DotPlacement.ABOVE),
                    DotSpec(0.70f, 0.21f, DotPlacement.ABOVE)
                )
                HandwritingLetterSpec(
                    letterId = "ش",
                    letterName = "شِين",
                    strokes = listOf(body) + buildWithDots(2, dots, "ضَعْ ثَلَاثَ نِقَاطٍ فَوْقَ الشِّينِ"),
                    dots = dots,
                    alternativeStrokePlans = dotsFirstAlternative(listOf(body), dots),
                    similarGroupChars = listOf("س"),
                    difficultyLevel = 3,
                    toleranceRadius = 0.15f
                )
            },
            // 14. ص - Saad
            run {
                val body = GuideStrokeSpec(
                    strokeOrder = 1,
                    points = listOf(
                        p(0.52f, 0.56f), p(0.68f, 0.40f), p(0.84f, 0.45f),
                        p(0.80f, 0.59f), p(0.54f, 0.58f), p(0.46f, 0.72f),
                        p(0.32f, 0.78f), p(0.20f, 0.68f), p(0.18f, 0.48f)
                    ),
                    direction = StrokeDirection.CURVE_CLOCKWISE,
                    hintText = "ارْسُمِ الْبَيْضَاوِيَّ لِلْيَمِينِ ثُمَّ الْكَأْسَ لِلْيَسَارِ"
                )
                HandwritingLetterSpec(
                    letterId = "ص",
                    letterName = "صَاد",
                    strokes = listOf(body),
                    dots = emptyList(),
                    similarGroupChars = listOf("ض"),
                    difficultyLevel = 3,
                    toleranceRadius = 0.15f
                )
            },
            // 15. ض - Daad
            run {
                val body = GuideStrokeSpec(
                    strokeOrder = 1,
                    points = listOf(
                        p(0.52f, 0.58f), p(0.68f, 0.42f), p(0.84f, 0.47f),
                        p(0.80f, 0.61f), p(0.54f, 0.60f), p(0.46f, 0.74f),
                        p(0.32f, 0.80f), p(0.20f, 0.70f), p(0.18f, 0.50f)
                    ),
                    direction = StrokeDirection.CURVE_CLOCKWISE,
                    hintText = "ارْسُمِ الصَّادَ ثُمَّ ضَعْ نُقْطَةً فَوْقَهَا"
                )
                val dots = listOf(DotSpec(0.68f, 0.25f, DotPlacement.ABOVE))
                HandwritingLetterSpec(
                    letterId = "ض",
                    letterName = "ضَاد",
                    strokes = listOf(body) + buildWithDots(2, dots, "ضَعْ نُقْطَةً فَوْقَ الضَّادِ"),
                    dots = dots,
                    alternativeStrokePlans = dotsFirstAlternative(listOf(body), dots),
                    similarGroupChars = listOf("ص"),
                    difficultyLevel = 3,
                    toleranceRadius = 0.15f
                )
            },
            // 16. ط - Taa (emphatic)
            run {
                val loop = GuideStrokeSpec(
                    strokeOrder = 1,
                    points = listOf(p(0.44f, 0.66f), p(0.58f, 0.46f), p(0.76f, 0.50f), p(0.74f, 0.65f), p(0.50f, 0.67f), p(0.24f, 0.67f)),
                    direction = StrokeDirection.CURVE_CLOCKWISE,
                    hintText = "ارْسُمِ الْقُبَّةَ ثُمَّ اسْحَبِ الْخَطَّ يَسَارًا"
                )
                val stem = GuideStrokeSpec(
                    strokeOrder = 2,
                    points = listOf(p(0.48f, 0.20f), p(0.48f, 0.36f), p(0.48f, 0.52f), p(0.48f, 0.66f)),
                    direction = StrokeDirection.TOP_TO_BOTTOM,
                    hintText = "انْزِلْ بِالْعَصَا مِنَ الْأَعْلَى فَوْقَ الْقُبَّةِ"
                )
                HandwritingLetterSpec(
                    letterId = "ط",
                    letterName = "طَاء",
                    strokes = listOf(loop, stem),
                    dots = emptyList(),
                    alternativeStrokePlans = listOf(
                        listOf(stem.copy(strokeOrder = 1), loop.copy(strokeOrder = 2))
                    ),
                    similarGroupChars = listOf("ظ"),
                    difficultyLevel = 3,
                    toleranceRadius = 0.15f
                )
            },
            // 17. ظ - Dhaa (emphatic)
            run {
                val loop = GuideStrokeSpec(
                    strokeOrder = 1,
                    points = listOf(p(0.44f, 0.68f), p(0.58f, 0.48f), p(0.76f, 0.52f), p(0.74f, 0.67f), p(0.50f, 0.69f), p(0.24f, 0.69f)),
                    direction = StrokeDirection.CURVE_CLOCKWISE,
                    hintText = "ارْسُمِ الْقُبَّةَ وَالْخَطَّ"
                )
                val stem = GuideStrokeSpec(
                    strokeOrder = 2,
                    points = listOf(p(0.48f, 0.22f), p(0.48f, 0.38f), p(0.48f, 0.54f), p(0.48f, 0.68f)),
                    direction = StrokeDirection.TOP_TO_BOTTOM,
                    hintText = "انْزِلْ بِالْعَصَا مِنَ الْأَعْلَى"
                )
                val dots = listOf(DotSpec(0.68f, 0.28f, DotPlacement.ABOVE))
                HandwritingLetterSpec(
                    letterId = "ظ",
                    letterName = "ظَاء",
                    strokes = listOf(loop, stem) + buildWithDots(3, dots, "ضَعِ النُّقْطَةَ فَوْقَ الظَّاءِ"),
                    dots = dots,
                    alternativeStrokePlans = listOf(
                        listOf(stem.copy(strokeOrder = 1), loop.copy(strokeOrder = 2)) + buildWithDots(3, dots)
                    ) + dotsFirstAlternative(listOf(loop, stem), dots),
                    similarGroupChars = listOf("ط"),
                    difficultyLevel = 3,
                    toleranceRadius = 0.15f
                )
            },
            // 18. ع - Ayn
            run {
                val topArc = GuideStrokeSpec(
                    strokeOrder = 1,
                    points = listOf(p(0.64f, 0.26f), p(0.50f, 0.22f), p(0.40f, 0.32f), p(0.48f, 0.44f), p(0.66f, 0.44f)),
                    direction = StrokeDirection.CURVE_COUNTERCLOCKWISE,
                    hintText = "ارْسُمْ قَوْسًا صَغِيرًا لِلْأَعْلَى"
                )
                val lowerArc = GuideStrokeSpec(
                    strokeOrder = 2,
                    points = listOf(p(0.66f, 0.44f), p(0.42f, 0.54f), p(0.32f, 0.70f), p(0.46f, 0.82f), p(0.68f, 0.78f)),
                    direction = StrokeDirection.CURVE_COUNTERCLOCKWISE,
                    hintText = "انْزِلْ بِقَوْسٍ كَبِيرٍ نَحْوَ الْأَسْفَلِ"
                )
                val continuous = GuideStrokeSpec(
                    strokeOrder = 1,
                    points = topArc.points + lowerArc.points.drop(1),
                    direction = StrokeDirection.CURVE_COUNTERCLOCKWISE,
                    hintText = "قَوْسٌ صَغِيرٌ فَوْقَ قَوْسٍ كَبِيرٍ"
                )
                HandwritingLetterSpec(
                    letterId = "ع",
                    letterName = "عَيْن",
                    strokes = listOf(continuous),
                    dots = emptyList(),
                    alternativeStrokePlans = listOf(listOf(topArc, lowerArc)),
                    similarGroupChars = listOf("غ"),
                    difficultyLevel = 2,
                    toleranceRadius = 0.15f
                )
            },
            // 19. غ - Ghayn
            run {
                val topArc = GuideStrokeSpec(
                    strokeOrder = 1,
                    points = listOf(p(0.64f, 0.30f), p(0.50f, 0.26f), p(0.40f, 0.36f), p(0.48f, 0.48f), p(0.66f, 0.48f)),
                    direction = StrokeDirection.CURVE_COUNTERCLOCKWISE,
                    hintText = "ارْسُمِ الْقَوْسَ الصَّغِيرَ"
                )
                val lowerArc = GuideStrokeSpec(
                    strokeOrder = 2,
                    points = listOf(p(0.66f, 0.48f), p(0.42f, 0.58f), p(0.32f, 0.74f), p(0.46f, 0.85f), p(0.68f, 0.81f)),
                    direction = StrokeDirection.CURVE_COUNTERCLOCKWISE,
                    hintText = "انْزِلْ بِالْقَوْسِ الْكَبِيرِ"
                )
                val continuous = GuideStrokeSpec(
                    strokeOrder = 1,
                    points = topArc.points + lowerArc.points.drop(1),
                    direction = StrokeDirection.CURVE_COUNTERCLOCKWISE,
                    hintText = "ارْسُمِ الْغَيْنَ ثُمَّ النُّقْطَةَ فَوْقَهَا"
                )
                val dots = listOf(DotSpec(0.52f, 0.14f, DotPlacement.ABOVE))
                HandwritingLetterSpec(
                    letterId = "غ",
                    letterName = "غَيْن",
                    strokes = listOf(continuous) + buildWithDots(2, dots, "ضَعْ نُقْطَةً فَوْقَ الْغَيْنِ"),
                    dots = dots,
                    alternativeStrokePlans = listOf(
                        listOf(topArc, lowerArc) + buildWithDots(3, dots)
                    ) + dotsFirstAlternative(listOf(continuous), dots),
                    similarGroupChars = listOf("ع"),
                    difficultyLevel = 2,
                    toleranceRadius = 0.15f
                )
            },
            // 20. ف - Faa
            run {
                val body = GuideStrokeSpec(
                    strokeOrder = 1,
                    points = listOf(
                        p(0.76f, 0.48f), p(0.64f, 0.40f), p(0.72f, 0.30f),
                        p(0.82f, 0.40f), p(0.78f, 0.62f), p(0.56f, 0.68f),
                        p(0.34f, 0.68f), p(0.20f, 0.55f)
                    ),
                    direction = StrokeDirection.RIGHT_TO_LEFT,
                    hintText = "دَوِّرْ رَأْسَ الْفَاءِ ثُمَّ امْشِ فِي طَبَقٍ عَرِيضٍ"
                )
                val dots = listOf(DotSpec(0.73f, 0.18f, DotPlacement.ABOVE))
                HandwritingLetterSpec(
                    letterId = "ف",
                    letterName = "فَاء",
                    strokes = listOf(body) + buildWithDots(2, dots, "ضَعْ نُقْطَةً وَاحِدَةً فَوْقَ الرَّأْسِ"),
                    dots = dots,
                    alternativeStrokePlans = dotsFirstAlternative(listOf(body), dots),
                    similarGroupChars = listOf("ق"),
                    difficultyLevel = 2,
                    toleranceRadius = 0.15f
                )
            },
            // 21. ق - Qaaf
            run {
                val body = GuideStrokeSpec(
                    strokeOrder = 1,
                    points = listOf(
                        p(0.74f, 0.46f), p(0.62f, 0.38f), p(0.70f, 0.28f),
                        p(0.80f, 0.40f), p(0.74f, 0.66f), p(0.54f, 0.80f),
                        p(0.34f, 0.74f), p(0.24f, 0.54f)
                    ),
                    direction = StrokeDirection.RIGHT_TO_LEFT,
                    hintText = "دَوِّرْ رَأْسَ الْقَافِ وَانْزِلْ بِكَأْسٍ عَمِيقٍ"
                )
                val dots = listOf(
                    DotSpec(0.64f, 0.16f, DotPlacement.ABOVE),
                    DotSpec(0.78f, 0.16f, DotPlacement.ABOVE)
                )
                HandwritingLetterSpec(
                    letterId = "ق",
                    letterName = "قَاف",
                    strokes = listOf(body) + buildWithDots(2, dots, "ضَعْ نُقْطَتَيْنِ فَوْقَ الْقَافِ"),
                    dots = dots,
                    alternativeStrokePlans = dotsFirstAlternative(listOf(body), dots),
                    similarGroupChars = listOf("ف"),
                    difficultyLevel = 2,
                    toleranceRadius = 0.15f
                )
            },
            // 22. ك - Kaaf
            run {
                val frame = GuideStrokeSpec(
                    strokeOrder = 1,
                    points = listOf(p(0.68f, 0.22f), p(0.68f, 0.45f), p(0.66f, 0.68f), p(0.46f, 0.72f), p(0.26f, 0.66f), p(0.24f, 0.52f)),
                    direction = StrokeDirection.DOWN_THEN_LEFT,
                    hintText = "انْزِلْ مِنَ الْأَعْلَى ثُمَّ اتَّجِهْ يَسَارًا"
                )
                val innerMark = GuideStrokeSpec(
                    strokeOrder = 2,
                    points = listOf(p(0.52f, 0.38f), p(0.43f, 0.38f), p(0.38f, 0.46f), p(0.50f, 0.49f), p(0.38f, 0.56f)),
                    direction = StrokeDirection.CURVE_COUNTERCLOCKWISE,
                    hintText = "ارْسُمِ الْإِشَارَةَ الصَّغِيرَةَ دَاخِلَ الْكَافِ"
                )
                HandwritingLetterSpec(
                    letterId = "ك",
                    letterName = "كَاف",
                    strokes = listOf(frame, innerMark),
                    dots = emptyList(),
                    alternativeStrokePlans = emptyList(),
                    similarGroupChars = listOf("ل"),
                    difficultyLevel = 2,
                    toleranceRadius = 0.15f
                )
            },
            // 23. ل - Laam
            run {
                val body = GuideStrokeSpec(
                    strokeOrder = 1,
                    points = listOf(p(0.66f, 0.20f), p(0.66f, 0.44f), p(0.64f, 0.68f), p(0.50f, 0.80f), p(0.34f, 0.76f), p(0.26f, 0.58f)),
                    direction = StrokeDirection.DOWN_THEN_LEFT,
                    hintText = "انْزِلْ كَالْعَصَا ثُمَّ دُرْ لِلْيَسَارِ وَالْأَعْلَى"
                )
                HandwritingLetterSpec(
                    letterId = "ل",
                    letterName = "لَام",
                    strokes = listOf(body),
                    dots = emptyList(),
                    similarGroupChars = listOf("ك", "أ"),
                    difficultyLevel = 1,
                    toleranceRadius = 0.15f
                )
            },
            // 24. م - Meem
            run {
                val body = GuideStrokeSpec(
                    strokeOrder = 1,
                    points = listOf(
                        p(0.58f, 0.46f), p(0.72f, 0.34f), p(0.80f, 0.46f),
                        p(0.66f, 0.54f), p(0.42f, 0.52f), p(0.32f, 0.66f), p(0.32f, 0.84f)
                    ),
                    direction = StrokeDirection.CURVE_CLOCKWISE,
                    hintText = "ارْسُمْ دَائِرَةً صَغِيرَةً ثُمَّ انْزِلْ بِذَيْلٍ طَوِيلٍ"
                )
                HandwritingLetterSpec(
                    letterId = "م",
                    letterName = "مِيم",
                    strokes = listOf(body),
                    dots = emptyList(),
                    similarGroupChars = emptyList(),
                    difficultyLevel = 2,
                    toleranceRadius = 0.15f
                )
            },
            // 25. ن - Noon
            run {
                val body = GuideStrokeSpec(
                    strokeOrder = 1,
                    points = listOf(p(0.76f, 0.42f), p(0.72f, 0.66f), p(0.52f, 0.78f), p(0.32f, 0.72f), p(0.24f, 0.44f)),
                    direction = StrokeDirection.RIGHT_TO_LEFT,
                    hintText = "ارْسُمِ الْكَأْسَ الْعَمِيقَ مِنَ الْيَمِينِ لِلْيَسَارِ"
                )
                val dots = listOf(DotSpec(0.50f, 0.40f, DotPlacement.ABOVE))
                HandwritingLetterSpec(
                    letterId = "ن",
                    letterName = "نُون",
                    strokes = listOf(body) + buildWithDots(2, dots, "ضَعْ نُقْطَةً فِي وَسَطِ الْأَعْلَى"),
                    dots = dots,
                    alternativeStrokePlans = dotsFirstAlternative(listOf(body), dots),
                    similarGroupChars = listOf("ب", "ت"),
                    difficultyLevel = 1,
                    toleranceRadius = 0.15f
                )
            },
            // 26. هـ - Haa (round)
            run {
                val body = GuideStrokeSpec(
                    strokeOrder = 1,
                    points = listOf(
                        p(0.44f, 0.32f), p(0.64f, 0.36f), p(0.74f, 0.54f),
                        p(0.62f, 0.72f), p(0.40f, 0.72f), p(0.28f, 0.58f),
                        p(0.42f, 0.44f), p(0.58f, 0.56f), p(0.42f, 0.68f)
                    ),
                    direction = StrokeDirection.CURVE_CLOCKWISE,
                    hintText = "ارْسُمِ الْقُبَّةَ الْكَبِيرَةَ ثُمَّ الدَّائِرَةَ الصَّغِيرَةَ"
                )
                HandwritingLetterSpec(
                    letterId = "هـ",
                    letterName = "هَاء",
                    strokes = listOf(body),
                    dots = emptyList(),
                    similarGroupChars = emptyList(),
                    difficultyLevel = 3,
                    toleranceRadius = 0.16f
                )
            },
            // 27. و - Waaw
            run {
                val body = GuideStrokeSpec(
                    strokeOrder = 1,
                    points = listOf(
                        p(0.58f, 0.48f), p(0.50f, 0.34f), p(0.64f, 0.28f),
                        p(0.72f, 0.42f), p(0.64f, 0.60f), p(0.48f, 0.74f), p(0.30f, 0.78f)
                    ),
                    direction = StrokeDirection.CURVE_CLOCKWISE,
                    hintText = "دَوِّرِ الرَّأْسَ الصَّغِيرَ ثُمَّ تَزَحْلَقْ لِلْيَسَارِ"
                )
                HandwritingLetterSpec(
                    letterId = "و",
                    letterName = "وَاو",
                    connectsAfter = false,
                    strokes = listOf(body),
                    dots = emptyList(),
                    similarGroupChars = listOf("ر", "ف"),
                    difficultyLevel = 2,
                    toleranceRadius = 0.15f
                )
            },
            // 28. ي - Yaa
            run {
                val body = GuideStrokeSpec(
                    strokeOrder = 1,
                    points = listOf(
                        p(0.68f, 0.34f), p(0.52f, 0.32f), p(0.44f, 0.44f),
                        p(0.62f, 0.50f), p(0.74f, 0.62f), p(0.56f, 0.78f),
                        p(0.34f, 0.74f), p(0.24f, 0.54f)
                    ),
                    direction = StrokeDirection.RIGHT_TO_LEFT,
                    hintText = "انْحَنِ كَالْبَطَّةِ ثُمَّ ارْسُمِ الْكَأْسَ"
                )
                val dots = listOf(
                    DotSpec(0.43f, 0.89f, DotPlacement.BELOW),
                    DotSpec(0.57f, 0.89f, DotPlacement.BELOW)
                )
                HandwritingLetterSpec(
                    letterId = "ي",
                    letterName = "يَاء",
                    strokes = listOf(body) + buildWithDots(2, dots, "ضَعْ نُقْطَتَيْنِ تَحْتَ الْيَاءِ"),
                    dots = dots,
                    alternativeStrokePlans = dotsFirstAlternative(listOf(body), dots),
                    similarGroupChars = listOf("ب", "ت"),
                    difficultyLevel = 3,
                    toleranceRadius = 0.15f
                )
            }
        )
        list.associateBy { it.letterId }
    }

    val allLettersInOrder: List<HandwritingLetterSpec> = listOf(
        "أ", "ب", "ت", "ث", "ج", "ح", "خ", "د", "ذ", "ر", "ز", "س", "ش", "ص",
        "ض", "ط", "ظ", "ع", "غ", "ف", "ق", "ك", "ل", "م", "ن", "هـ", "و", "ي"
    ).map { isolatedSpecs.getValue(it) }

    // Custom positional forms for foundational/distinctive connected forms;
    // non-connectors (أ، د، ذ، ر، ز، و) keep ISOLATED for INITIAL and use right-connecting tail for MEDIAL/FINAL.
    private val customConnectedSpecs: Map<Pair<String, LetterFormType>, HandwritingLetterSpec> = buildConnectedSpecs()

    fun getSpec(letterId: String, formType: LetterFormType = LetterFormType.ISOLATED): HandwritingLetterSpec {
        val isolated = isolatedSpecs[letterId] ?: isolatedSpecs.getValue("أ")
        if (formType == LetterFormType.ISOLATED) return isolated
        customConnectedSpecs[letterId to formType]?.let { return it }
        return deriveConnectedSpec(isolated, formType)
    }

    private fun buildConnectedSpecs(): Map<Pair<String, LetterFormType>, HandwritingLetterSpec> {
        val result = mutableMapOf<Pair<String, LetterFormType>, HandwritingLetterSpec>()

        fun putForm(
            letterId: String,
            form: LetterFormType,
            bodyPoints: List<NormalizedPoint>,
            direction: StrokeDirection,
            hint: String,
            dots: List<DotSpec>,
            connectsAfter: Boolean = true
        ) {
            val base = isolatedSpecs.getValue(letterId)
            val bodyStroke = GuideStrokeSpec(1, bodyPoints, direction, hint)
            result[letterId to form] = base.copy(
                formType = form,
                connectsAfter = connectsAfter,
                strokes = listOf(bodyStroke) + buildWithDots(2, dots),
                dots = dots,
                alternativeStrokePlans = dotsFirstAlternative(listOf(bodyStroke), dots)
            )
        }

        fun putBodyAndDots(
            letterId: String,
            form: LetterFormType,
            bodyStrokes: List<GuideStrokeSpec>,
            dots: List<DotSpec>,
            connectsAfter: Boolean = true
        ) {
            val base = isolatedSpecs.getValue(letterId)
            val reindexedBody = bodyStrokes.mapIndexed { idx, s -> s.copy(strokeOrder = idx + 1) }
            val reindexedDots = buildWithDots(reindexedBody.size + 1, dots)
            result[letterId to form] = base.copy(
                formType = form,
                connectsAfter = connectsAfter,
                strokes = reindexedBody + reindexedDots,
                dots = dots,
                alternativeStrokePlans = dotsFirstAlternative(reindexedBody, dots)
            )
        }

        // 1) Boat family initial, medial & final (ب، ت، ث، ن، ي)
        val boatInitialPoints = listOf(p(0.76f, 0.42f), p(0.74f, 0.64f), p(0.56f, 0.66f), p(0.36f, 0.66f), p(0.20f, 0.66f))
        val boatMedialPoints = listOf(p(0.84f, 0.66f), p(0.62f, 0.66f), p(0.52f, 0.44f), p(0.46f, 0.66f), p(0.18f, 0.66f))
        val shallowBoatFinalPoints = listOf(p(0.86f, 0.64f), p(0.74f, 0.64f), p(0.68f, 0.48f), p(0.64f, 0.70f), p(0.44f, 0.72f), p(0.24f, 0.66f), p(0.20f, 0.46f))
        val deepNoonFinalPoints = listOf(p(0.86f, 0.54f), p(0.74f, 0.50f), p(0.70f, 0.70f), p(0.52f, 0.80f), p(0.32f, 0.72f), p(0.24f, 0.46f))
        val duckYaaFinalPoints = listOf(p(0.86f, 0.58f), p(0.72f, 0.58f), p(0.58f, 0.48f), p(0.46f, 0.58f), p(0.64f, 0.68f), p(0.52f, 0.80f), p(0.32f, 0.74f), p(0.24f, 0.54f))

        listOf(
            "ب" to listOf(DotSpec(0.68f, 0.80f, DotPlacement.BELOW)),
            "ت" to listOf(DotSpec(0.62f, 0.34f, DotPlacement.ABOVE), DotSpec(0.74f, 0.34f, DotPlacement.ABOVE)),
            "ث" to listOf(DotSpec(0.60f, 0.36f, DotPlacement.ABOVE), DotSpec(0.74f, 0.36f, DotPlacement.ABOVE), DotSpec(0.67f, 0.24f, DotPlacement.ABOVE)),
            "ن" to listOf(DotSpec(0.68f, 0.32f, DotPlacement.ABOVE)),
            "ي" to listOf(DotSpec(0.62f, 0.80f, DotPlacement.BELOW), DotSpec(0.74f, 0.80f, DotPlacement.BELOW))
        ).forEach { (id, initDots) ->
            putForm(
                letterId = id,
                form = LetterFormType.INITIAL,
                bodyPoints = boatInitialPoints,
                direction = StrokeDirection.DOWN_THEN_LEFT,
                hint = "انْزِلْ بِسِنٍّ قَصِيرَةٍ ثُمَّ مُدَّ الْخَطَّ يَسَارًا",
                dots = initDots
            )
            val medialDots = initDots.map { d ->
                d.copy(x = 0.52f + (d.x - 0.68f))
            }
            putForm(
                letterId = id,
                form = LetterFormType.MEDIAL,
                bodyPoints = boatMedialPoints,
                direction = StrokeDirection.RIGHT_TO_LEFT,
                hint = "خَطٌّ مِنَ الْيَمِينِ، سِنٌّ لِلْأَعْلَى، ثُمَّ خَطٌّ لِلْيَسَارِ",
                dots = medialDots
            )
            val finalPts = when (id) {
                "ن" -> deepNoonFinalPoints
                "ي" -> duckYaaFinalPoints
                else -> shallowBoatFinalPoints
            }
            val finalDots = when (id) {
                "ب" -> listOf(DotSpec(0.46f, 0.84f, DotPlacement.BELOW))
                "ت" -> listOf(DotSpec(0.40f, 0.36f, DotPlacement.ABOVE), DotSpec(0.52f, 0.36f, DotPlacement.ABOVE))
                "ث" -> listOf(DotSpec(0.38f, 0.38f, DotPlacement.ABOVE), DotSpec(0.52f, 0.38f, DotPlacement.ABOVE), DotSpec(0.45f, 0.26f, DotPlacement.ABOVE))
                "ن" -> listOf(DotSpec(0.48f, 0.42f, DotPlacement.ABOVE))
                else -> listOf(DotSpec(0.40f, 0.88f, DotPlacement.BELOW), DotSpec(0.54f, 0.88f, DotPlacement.BELOW))
            }
            putForm(
                letterId = id,
                form = LetterFormType.FINAL,
                bodyPoints = finalPts,
                direction = StrokeDirection.RIGHT_TO_LEFT,
                hint = "اتَّصِلْ مِنَ الْيَمِينِ ثُمَّ اخْتِمْ بِشَكْلِ الْحَرْفِ الْكَامِلِ",
                dots = finalDots
            )
        }

        // 2) Jeem/Haa/Khaa initial, medial & final
        val jeemInitialPoints = listOf(p(0.38f, 0.38f), p(0.58f, 0.34f), p(0.78f, 0.44f), p(0.56f, 0.66f), p(0.22f, 0.66f))
        val jeemMedialPoints = listOf(p(0.86f, 0.66f), p(0.68f, 0.66f), p(0.58f, 0.44f), p(0.42f, 0.44f), p(0.56f, 0.66f), p(0.20f, 0.66f))
        val jeemFinalPoints = listOf(p(0.86f, 0.50f), p(0.72f, 0.46f), p(0.56f, 0.34f), p(0.38f, 0.38f), p(0.62f, 0.48f), p(0.42f, 0.62f), p(0.34f, 0.78f), p(0.54f, 0.86f), p(0.72f, 0.82f))
        listOf(
            "ج" to listOf(DotSpec(0.56f, 0.80f, DotPlacement.BELOW)),
            "ح" to emptyList(),
            "خ" to listOf(DotSpec(0.56f, 0.22f, DotPlacement.ABOVE))
        ).forEach { (id, initDots) ->
            putForm(
                letterId = id,
                form = LetterFormType.INITIAL,
                bodyPoints = jeemInitialPoints,
                direction = StrokeDirection.RIGHT_TO_LEFT,
                hint = "ارْسُمِ الرَّأْسَ ثُمَّ مُدَّ الْخَطَّ عَلَى السَّطْرِ يَسَارًا",
                dots = initDots
            )
            val medialDots = when (id) {
                "ج" -> listOf(DotSpec(0.50f, 0.80f, DotPlacement.BELOW))
                "خ" -> listOf(DotSpec(0.50f, 0.24f, DotPlacement.ABOVE))
                else -> emptyList()
            }
            putForm(
                letterId = id,
                form = LetterFormType.MEDIAL,
                bodyPoints = jeemMedialPoints,
                direction = StrokeDirection.RIGHT_TO_LEFT,
                hint = "اتَّصِلْ مِنَ الْيَمِينِ ثُمَّ ارْسُمِ الرَّأْسَ وَمُدَّهُ يَسَارًا",
                dots = medialDots
            )
            val finalDots = when (id) {
                "ج" -> listOf(DotSpec(0.52f, 0.68f, DotPlacement.INSIDE))
                "خ" -> listOf(DotSpec(0.52f, 0.20f, DotPlacement.ABOVE))
                else -> emptyList()
            }
            putForm(
                letterId = id,
                form = LetterFormType.FINAL,
                bodyPoints = jeemFinalPoints,
                direction = StrokeDirection.CURVE_COUNTERCLOCKWISE,
                hint = "اتَّصِلْ مِنَ الْيَمِينِ ثُمَّ انْزِلْ بِالْبَطْنِ السُّفْلِيِّ",
                dots = finalDots
            )
        }

        // 3) Seen / Sheen initial, medial & final
        val seenInitPoints = listOf(
            p(0.82f, 0.46f), p(0.76f, 0.62f), p(0.68f, 0.46f),
            p(0.60f, 0.62f), p(0.52f, 0.46f), p(0.46f, 0.64f), p(0.20f, 0.64f)
        )
        val seenMedialPoints = listOf(
            p(0.88f, 0.64f), p(0.76f, 0.64f), p(0.72f, 0.46f), p(0.64f, 0.62f),
            p(0.56f, 0.46f), p(0.48f, 0.62f), p(0.40f, 0.46f), p(0.36f, 0.64f), p(0.18f, 0.64f)
        )
        val seenFinalPoints = listOf(
            p(0.88f, 0.62f), p(0.78f, 0.62f), p(0.74f, 0.46f), p(0.66f, 0.60f),
            p(0.58f, 0.46f), p(0.50f, 0.60f), p(0.44f, 0.74f), p(0.30f, 0.80f), p(0.20f, 0.68f), p(0.20f, 0.50f)
        )
        listOf(
            "س" to emptyList(),
            "ش" to listOf(
                DotSpec(0.58f, 0.32f, DotPlacement.ABOVE),
                DotSpec(0.74f, 0.32f, DotPlacement.ABOVE),
                DotSpec(0.66f, 0.21f, DotPlacement.ABOVE)
            )
        ).forEach { (id, initDots) ->
            putForm(id, LetterFormType.INITIAL, seenInitPoints, StrokeDirection.RIGHT_TO_LEFT, "ثَلَاثُ أَسْنَانٍ ثُمَّ ذِرَاعٌ مَمْدُودَةٌ يَسَارًا", initDots)
            val medialDots = if (id == "ش") listOf(
                DotSpec(0.48f, 0.32f, DotPlacement.ABOVE),
                DotSpec(0.64f, 0.32f, DotPlacement.ABOVE),
                DotSpec(0.56f, 0.21f, DotPlacement.ABOVE)
            ) else emptyList()
            putForm(id, LetterFormType.MEDIAL, seenMedialPoints, StrokeDirection.RIGHT_TO_LEFT, "مُدَّ مِنَ الْيَمِينِ ثُمَّ ثَلَاثُ أَسْنَانٍ وَذِرَاعٌ يَسَارًا", medialDots)
            val finalDots = if (id == "ش") listOf(
                DotSpec(0.52f, 0.32f, DotPlacement.ABOVE),
                DotSpec(0.68f, 0.32f, DotPlacement.ABOVE),
                DotSpec(0.60f, 0.21f, DotPlacement.ABOVE)
            ) else emptyList()
            putForm(id, LetterFormType.FINAL, seenFinalPoints, StrokeDirection.RIGHT_TO_LEFT, "ثَلَاثُ أَسْنَانٍ ثُمَّ الْكَأْسُ النِّهَائِيُّ", finalDots)
        }

        // 4) Saad / Daad initial, medial & final
        val saadInitPoints = listOf(p(0.54f, 0.58f), p(0.68f, 0.42f), p(0.82f, 0.48f), p(0.78f, 0.62f), p(0.54f, 0.62f), p(0.48f, 0.52f), p(0.44f, 0.64f), p(0.20f, 0.64f))
        val saadMedialPoints = listOf(p(0.88f, 0.62f), p(0.76f, 0.62f), p(0.62f, 0.44f), p(0.74f, 0.48f), p(0.72f, 0.62f), p(0.50f, 0.62f), p(0.44f, 0.52f), p(0.40f, 0.64f), p(0.18f, 0.64f))
        val saadFinalPoints = listOf(p(0.88f, 0.60f), p(0.78f, 0.60f), p(0.66f, 0.44f), p(0.78f, 0.48f), p(0.74f, 0.62f), p(0.52f, 0.60f), p(0.44f, 0.74f), p(0.30f, 0.80f), p(0.20f, 0.68f), p(0.18f, 0.48f))
        listOf(
            "ص" to emptyList(),
            "ض" to listOf(DotSpec(0.66f, 0.26f, DotPlacement.ABOVE))
        ).forEach { (id, dots) ->
            putForm(id, LetterFormType.INITIAL, saadInitPoints, StrokeDirection.CURVE_CLOCKWISE, "ارْسُمِ الْقُبَّةَ مَعَ سِنٍّ صَغِيرَةٍ وَمُدَّ الْخَطَّ يَسَارًا", dots)
            putForm(id, LetterFormType.MEDIAL, saadMedialPoints, StrokeDirection.CURVE_CLOCKWISE, "اتَّصِلْ مِنَ الْيَمِينِ ثُمَّ الْقُبَّةُ وَذِرَاعٌ يَسَارًا", dots)
            putForm(id, LetterFormType.FINAL, saadFinalPoints, StrokeDirection.CURVE_CLOCKWISE, "اتَّصِلْ مِنَ الْيَمِينِ ثُمَّ الْقُبَّةُ وَالْكَأْسُ", dots)
        }

        // 5) Taa (emphatic) / Dhaa (emphatic) initial, medial & final (2 strokes: loop + stem)
        val taaStem = GuideStrokeSpec(2, listOf(p(0.52f, 0.22f), p(0.52f, 0.38f), p(0.52f, 0.54f), p(0.52f, 0.66f)), StrokeDirection.TOP_TO_BOTTOM, "انْزِلْ بِالْعَصَا فَوْقَ الْقُبَّةِ")
        val taaInitLoop = GuideStrokeSpec(1, listOf(p(0.48f, 0.64f), p(0.62f, 0.44f), p(0.78f, 0.48f), p(0.76f, 0.64f), p(0.52f, 0.66f), p(0.20f, 0.66f)), StrokeDirection.CURVE_CLOCKWISE, "ارْسُمِ الْقُبَّةَ ثُمَّ مُدَّ يَسَارًا")
        val taaMedialLoop = GuideStrokeSpec(1, listOf(p(0.88f, 0.66f), p(0.74f, 0.66f), p(0.60f, 0.44f), p(0.74f, 0.48f), p(0.72f, 0.66f), p(0.48f, 0.66f), p(0.18f, 0.66f)), StrokeDirection.CURVE_CLOCKWISE, "اتَّصِلْ مِنَ الْيَمِينِ ثُمَّ الْقُبَّةُ وَمُدَّ يَسَارًا")
        val taaFinalLoop = GuideStrokeSpec(1, listOf(p(0.88f, 0.66f), p(0.76f, 0.66f), p(0.60f, 0.46f), p(0.74f, 0.50f), p(0.72f, 0.66f), p(0.48f, 0.68f), p(0.24f, 0.68f)), StrokeDirection.CURVE_CLOCKWISE, "اتَّصِلْ مِنَ الْيَمِينِ ثُمَّ اخْتِمْ بِالطَّاءِ")
        listOf(
            "ط" to emptyList(),
            "ظ" to listOf(DotSpec(0.68f, 0.28f, DotPlacement.ABOVE))
        ).forEach { (id, dots) ->
            putBodyAndDots(id, LetterFormType.INITIAL, listOf(taaInitLoop, taaStem), dots)
            putBodyAndDots(id, LetterFormType.MEDIAL, listOf(taaMedialLoop, taaStem.copy(points = listOf(p(0.58f, 0.22f), p(0.58f, 0.38f), p(0.58f, 0.54f), p(0.58f, 0.66f)))), dots)
            putBodyAndDots(id, LetterFormType.FINAL, listOf(taaFinalLoop, taaStem.copy(points = listOf(p(0.58f, 0.22f), p(0.58f, 0.38f), p(0.58f, 0.54f), p(0.58f, 0.66f)))), dots)
        }

        // 6) Ayn / Ghayn initial, medial & final
        val aynInitial = listOf(p(0.74f, 0.40f), p(0.58f, 0.36f), p(0.48f, 0.46f), p(0.66f, 0.60f), p(0.48f, 0.64f), p(0.20f, 0.64f))
        val aynMedial = listOf(p(0.86f, 0.64f), p(0.64f, 0.64f), p(0.54f, 0.42f), p(0.42f, 0.42f), p(0.50f, 0.64f), p(0.18f, 0.64f))
        val aynFinal = listOf(p(0.86f, 0.60f), p(0.64f, 0.58f), p(0.56f, 0.40f), p(0.42f, 0.42f), p(0.56f, 0.56f), p(0.36f, 0.70f), p(0.42f, 0.84f), p(0.66f, 0.80f))
        listOf(
            "ع" to emptyList(),
            "غ" to listOf(DotSpec(0.54f, 0.22f, DotPlacement.ABOVE))
        ).forEach { (id, dots) ->
            putForm(id, LetterFormType.INITIAL, aynInitial, StrokeDirection.CURVE_COUNTERCLOCKWISE, "قَوْسٌ صَغِيرٌ ثُمَّ خَطٌّ عَلَى السَّطْرِ يَسَارًا", dots)
            putForm(id, LetterFormType.MEDIAL, aynMedial, StrokeDirection.RIGHT_TO_LEFT, "عُقْدَةٌ صَغِيرَةٌ مُتَّصِلَةٌ مِنَ الْجَانِبَيْنِ", dots)
            putForm(id, LetterFormType.FINAL, aynFinal, StrokeDirection.CURVE_COUNTERCLOCKWISE, "عُقْدَةٌ مُتَّصِلَةٌ ثُمَّ قَوْسٌ كَبِيرٌ لِلْأَسْفَلِ", dots)
        }

        // 7) Faa / Qaaf initial, medial & final
        val faaInitial = listOf(p(0.72f, 0.48f), p(0.60f, 0.40f), p(0.68f, 0.30f), p(0.78f, 0.42f), p(0.74f, 0.64f), p(0.48f, 0.66f), p(0.20f, 0.66f))
        val faaMedial = listOf(p(0.86f, 0.64f), p(0.66f, 0.64f), p(0.54f, 0.44f), p(0.44f, 0.52f), p(0.56f, 0.64f), p(0.18f, 0.64f))
        val faaFinal = listOf(p(0.88f, 0.62f), p(0.74f, 0.62f), p(0.64f, 0.44f), p(0.74f, 0.34f), p(0.80f, 0.48f), p(0.72f, 0.66f), p(0.48f, 0.68f), p(0.24f, 0.62f), p(0.20f, 0.50f))
        val qaafFinal = listOf(p(0.88f, 0.58f), p(0.74f, 0.58f), p(0.64f, 0.40f), p(0.74f, 0.30f), p(0.80f, 0.46f), p(0.72f, 0.70f), p(0.52f, 0.82f), p(0.32f, 0.74f), p(0.24f, 0.54f))

        putForm("ف", LetterFormType.INITIAL, faaInitial, StrokeDirection.RIGHT_TO_LEFT, "رَأْسٌ مُدَوَّرٌ ثُمَّ ذِرَاعٌ يَسَارًا", listOf(DotSpec(0.68f, 0.18f, DotPlacement.ABOVE)))
        putForm("ف", LetterFormType.MEDIAL, faaMedial, StrokeDirection.RIGHT_TO_LEFT, "حَلْقَةٌ صَغِيرَةٌ عَلَى السَّطْرِ وَنُقْطَةٌ", listOf(DotSpec(0.52f, 0.28f, DotPlacement.ABOVE)))
        putForm("ف", LetterFormType.FINAL, faaFinal, StrokeDirection.RIGHT_TO_LEFT, "اتَّصِلْ مِنَ الْيَمِينِ ثُمَّ طَبَقُ الْفَاءِ", listOf(DotSpec(0.70f, 0.22f, DotPlacement.ABOVE)))

        putForm("ق", LetterFormType.INITIAL, faaInitial, StrokeDirection.RIGHT_TO_LEFT, "رَأْسٌ مُدَوَّرٌ ثُمَّ ذِرَاعٌ يَسَارًا مَعَ نُقْطَتَيْنِ", listOf(DotSpec(0.62f, 0.18f, DotPlacement.ABOVE), DotSpec(0.75f, 0.18f, DotPlacement.ABOVE)))
        putForm("ق", LetterFormType.MEDIAL, faaMedial, StrokeDirection.RIGHT_TO_LEFT, "حَلْقَةٌ عَلَى السَّطْرِ بِدُونِ كَأْسٍ مَعَ نُقْطَتَيْنِ", listOf(DotSpec(0.46f, 0.28f, DotPlacement.ABOVE), DotSpec(0.59f, 0.28f, DotPlacement.ABOVE)))
        putForm("ق", LetterFormType.FINAL, qaafFinal, StrokeDirection.RIGHT_TO_LEFT, "اتَّصِلْ مِنَ الْيَمِينِ ثُمَّ الْكَأْسُ الْعَمِيقُ لِلْقَافِ", listOf(DotSpec(0.64f, 0.18f, DotPlacement.ABOVE), DotSpec(0.77f, 0.18f, DotPlacement.ABOVE)))

        // 8) Kaaf initial, medial & final (slanted S-stroke in initial/medial)
        val kaafInitial = listOf(p(0.76f, 0.24f), p(0.54f, 0.38f), p(0.70f, 0.56f), p(0.56f, 0.66f), p(0.20f, 0.66f))
        val kaafMedial = listOf(p(0.88f, 0.66f), p(0.68f, 0.66f), p(0.56f, 0.44f), p(0.72f, 0.24f), p(0.50f, 0.40f), p(0.58f, 0.66f), p(0.18f, 0.66f))
        val kaafFinalFrame = GuideStrokeSpec(1, listOf(p(0.88f, 0.66f), p(0.74f, 0.66f), p(0.74f, 0.24f), p(0.72f, 0.68f), p(0.46f, 0.72f), p(0.24f, 0.66f), p(0.22f, 0.52f)), StrokeDirection.DOWN_THEN_LEFT, "اتَّصِلْ مِنَ الْيَمِينِ ثُمَّ عَصَا الْكَافِ")
        val kaafFinalInner = GuideStrokeSpec(2, listOf(p(0.54f, 0.40f), p(0.45f, 0.40f), p(0.40f, 0.48f), p(0.52f, 0.51f), p(0.40f, 0.58f)), StrokeDirection.CURVE_COUNTERCLOCKWISE, "ارْسُمِ الْإِشَارَةَ الصَّغِيرَةَ دَاخِلَ الْكَافِ")
        putForm("ك", LetterFormType.INITIAL, kaafInitial, StrokeDirection.DOWN_THEN_LEFT, "خَطٌّ مَائِلٌ ثُمَّ خَطٌّ عَلَى السَّطْرِ يَسَارًا", emptyList())
        putForm("ك", LetterFormType.MEDIAL, kaafMedial, StrokeDirection.RIGHT_TO_LEFT, "ارْتَفِعْ بِالْمَائِلِ ثُمَّ عُدْ لِلسَّطْرِ يَسَارًا", emptyList())
        putBodyAndDots("ك", LetterFormType.FINAL, listOf(kaafFinalFrame, kaafFinalInner), emptyList())

        // 9) Laam initial, medial & final
        putForm(
            "ل",
            LetterFormType.INITIAL,
            listOf(p(0.72f, 0.22f), p(0.72f, 0.48f), p(0.70f, 0.68f), p(0.46f, 0.68f), p(0.22f, 0.68f)),
            StrokeDirection.DOWN_THEN_LEFT,
            "انْزِلْ بِعَصَا اللَّامِ ثُمَّ مُدَّ ذِرَاعَهَا يَسَارًا",
            emptyList()
        )
        putForm(
            "ل",
            LetterFormType.MEDIAL,
            listOf(p(0.88f, 0.66f), p(0.56f, 0.66f), p(0.56f, 0.22f), p(0.56f, 0.66f), p(0.18f, 0.66f)),
            StrokeDirection.RIGHT_TO_LEFT,
            "اتَّصِلْ مِنَ الْيَمِينِ وَاصْعَدْ لِلْأَعْلَى ثُمَّ انْزِلْ يَسَارًا",
            emptyList()
        )
        putForm(
            "ل",
            LetterFormType.FINAL,
            listOf(p(0.88f, 0.64f), p(0.68f, 0.64f), p(0.68f, 0.20f), p(0.66f, 0.68f), p(0.48f, 0.80f), p(0.32f, 0.74f), p(0.24f, 0.56f)),
            StrokeDirection.DOWN_THEN_LEFT,
            "اتَّصِلْ مِنَ الْيَمِينِ ثُمَّ عَصَا اللَّامِ وَكَأْسُهَا",
            emptyList()
        )

        // 10) Meem initial, medial & final
        putForm(
            "م",
            LetterFormType.INITIAL,
            listOf(p(0.64f, 0.50f), p(0.76f, 0.42f), p(0.78f, 0.58f), p(0.62f, 0.64f), p(0.20f, 0.64f)),
            StrokeDirection.RIGHT_TO_LEFT,
            "دَوِّرْ رَأْسَ الْمِيمِ الصَّغِيرَ ثُمَّ مُدَّهُ يَسَارًا",
            emptyList()
        )
        putForm(
            "م",
            LetterFormType.MEDIAL,
            listOf(p(0.88f, 0.64f), p(0.64f, 0.64f), p(0.54f, 0.46f), p(0.44f, 0.60f), p(0.58f, 0.64f), p(0.18f, 0.64f)),
            StrokeDirection.RIGHT_TO_LEFT,
            "اتَّصِلْ مِنَ الْيَمِينِ بِدَائِرَةٍ صَغِيرَةٍ وَاسْتَمِرَّ يَسَارًا",
            emptyList()
        )
        putForm(
            "م",
            LetterFormType.FINAL,
            listOf(p(0.88f, 0.56f), p(0.66f, 0.56f), p(0.56f, 0.42f), p(0.46f, 0.56f), p(0.36f, 0.68f), p(0.36f, 0.86f)),
            StrokeDirection.CURVE_CLOCKWISE,
            "دَائِرَةٌ صَغِيرَةٌ ثُمَّ ذَيْلٌ نَازِلٌ لِلْأَسْفَلِ",
            emptyList()
        )

        // 11) Haa (هـ) initial, medial & final
        putForm(
            "هـ",
            LetterFormType.INITIAL,
            listOf(p(0.52f, 0.34f), p(0.74f, 0.44f), p(0.74f, 0.64f), p(0.52f, 0.64f), p(0.56f, 0.48f), p(0.66f, 0.64f), p(0.20f, 0.64f)),
            StrokeDirection.CURVE_CLOCKWISE,
            "قُبَّةُ الْهَاءِ مَعَ عُقْدَةٍ صَغِيرَةٍ وَذِرَاعٍ يَسَارًا",
            emptyList()
        )
        putForm(
            "هـ",
            LetterFormType.MEDIAL,
            listOf(p(0.88f, 0.62f), p(0.64f, 0.62f), p(0.52f, 0.38f), p(0.44f, 0.60f), p(0.52f, 0.82f), p(0.62f, 0.62f), p(0.18f, 0.62f)),
            StrokeDirection.RIGHT_TO_LEFT,
            "فَرَاشَةُ الْهَاءِ الْوُسْطَى بِحَلْقَتَيْنِ ثُمَّ يَسَارًا",
            emptyList()
        )
        putForm(
            "هـ",
            LetterFormType.FINAL,
            listOf(p(0.88f, 0.66f), p(0.60f, 0.66f), p(0.56f, 0.34f), p(0.36f, 0.42f), p(0.36f, 0.62f), p(0.56f, 0.64f)),
            StrokeDirection.RIGHT_TO_LEFT,
            "اتَّصِلْ مِنَ الْيَمِينِ وَاصْعَدْ لِقُبَّةِ الْهَاءِ النِّهَائِيَّةِ",
            emptyList()
        )

        return result
    }

    private fun deriveConnectedSpec(
        isolated: HandwritingLetterSpec,
        formType: LetterFormType
    ): HandwritingLetterSpec {
        // Non-connectors keep ISOLATED when INITIAL; MEDIAL behaves like FINAL (connects only from right).
        if (!isolated.connectsAfter && formType == LetterFormType.INITIAL) {
            return isolated.copy(formType = LetterFormType.INITIAL, connectsAfter = false)
        }
        val effectiveForm = if (!isolated.connectsAfter && formType == LetterFormType.MEDIAL) {
            LetterFormType.FINAL
        } else {
            formType
        }

        val firstBody = isolated.bodyStrokes.firstOrNull() ?: return isolated.copy(formType = effectiveForm)
        val adjustedBody = when (effectiveForm) {
            LetterFormType.FINAL -> {
                // Lead-in connector from the right baseline into the start of the letter
                val leadIn = p(0.90f, firstBody.points.first().y.coerceIn(0.48f, 0.68f))
                val updatedPts = if (leadIn.x - firstBody.points.first().x > 0.08f) {
                    listOf(leadIn) + firstBody.points
                } else {
                    firstBody.points
                }
                isolated.bodyStrokes.mapIndexed { idx, s ->
                    if (idx == 0) s.copy(points = updatedPts) else s
                }
            }
            LetterFormType.INITIAL -> {
                // Extend leftward along baseline at end
                val lastPt = firstBody.points.last()
                val exitY = lastPt.y.coerceIn(0.56f, 0.70f)
                val updatedPts = firstBody.points.dropLast(1) + listOf(p(lastPt.x.coerceAtLeast(0.30f), exitY), p(0.18f, exitY))
                isolated.bodyStrokes.mapIndexed { idx, s ->
                    if (idx == 0) s.copy(points = updatedPts) else s
                }
            }
            LetterFormType.MEDIAL -> {
                val leadIn = p(0.90f, 0.64f)
                val exitPt = p(0.16f, 0.64f)
                val core = firstBody.points.map { p(0.32f + it.x * 0.42f, it.y) }
                isolated.bodyStrokes.mapIndexed { idx, s ->
                    if (idx == 0) s.copy(points = listOf(leadIn) + core + listOf(exitPt)) else s
                }
            }
            LetterFormType.ISOLATED -> isolated.bodyStrokes
        }

        val reindexedDots = buildWithDots(adjustedBody.size + 1, isolated.dots)
        return isolated.copy(
            formType = formType,
            strokes = adjustedBody + reindexedDots,
            alternativeStrokePlans = dotsFirstAlternative(adjustedBody, isolated.dots)
        )
    }
}
