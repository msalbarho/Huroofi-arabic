package com.example.handwriting

/** Contextual glyph selection and educational registration for Noto Naskh Arabic. */
internal object NotoArabicTracing {
    private const val EM = 0.84f
    const val BASELINE = 0.65f
    const val FONT_UNITS = 1000f
    const val MASK_SIDE = 144

    fun shapingText(spec: HandwritingLetterSpec): String = buildString {
        if (spec.formType == LetterFormType.MEDIAL || spec.formType == LetterFormType.FINAL) append('\u200D')
        append(spec.letterId.removeSuffix("ـ"))
        if (spec.connectsAfter &&
            (spec.formType == LetterFormType.INITIAL || spec.formType == LetterFormType.MEDIAL)
        ) append('\u200D')
    }

    fun placement(bounds: GlyphBounds): ArabicGlyphPlacement {
        val scale = minOf(
            EM / FONT_UNITS,
            0.91f / bounds.width.coerceAtLeast(1f),
            (BASELINE - 0.04f) / (-bounds.top).coerceAtLeast(1f),
            (0.96f - BASELINE) / bounds.bottom.coerceAtLeast(1f)
        )
        return ArabicGlyphPlacement(scale, 0.5f - bounds.centerX * scale, BASELINE)
    }

    fun registeredSpec(base: HandwritingLetterSpec, mask: GlyphInkMask): HandwritingLetterSpec =
        ArabicContextualPenGuides.refine(mask.register(ArabicStepsStrokeSeeds.applyTo(base)))
}
