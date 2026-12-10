package com.example.handwriting

enum class LetterFormType(val arabicLabel: String) {
    ISOLATED("مُنْفَصِل"),
    INITIAL("أَوَّلُ الْكَلِمَةِ"),
    MEDIAL("وَسَطُ الْكَلِمَةِ"),
    FINAL("آخِرُ الْكَلِمَةِ")
}

enum class HandwritingStage(val stepNumber: Int, val arabicTitle: String, val assistanceWeight: Int) {
    WATCH_AND_LEARN(1, "شَاهِدْ وَتَعَلَّمْ", 3),
    FULL_TRACING(2, "التَّتَبُّعُ الْكَامِلُ", 2),
    PARTIAL_ASSISTANCE(3, "الْمُسَاعَدَةُ الْجُزْئِيَّةُ", 1),
    FREE_WRITING(4, "الْكِتَابَةُ الْحُرَّةُ", 0)
}

enum class StrokeDirection(val arabicHint: String) {
    TOP_TO_BOTTOM("مِنَ الْأَعْلَى إِلَى الْأَسْفَلِ"),
    RIGHT_TO_LEFT("مِنَ الْيَمِينِ إِلَى الْيَسَارِ"),
    LEFT_TO_RIGHT("مِنَ الْيَسَارِ إِلَى الْيَمِينِ"),
    DOWN_THEN_LEFT("انْزِلْ ثُمَّ اتَّجِهْ يَسَارًا"),
    CURVE_COUNTERCLOCKWISE("ارْسُمْ نِصْفَ دَائِرَةٍ لِلْأَسْفَلِ"),
    CURVE_CLOCKWISE("ارْسُمِ الْقَوْسَ بِرِفْقٍ"),
    TAP_DOT("ضَعِ النُّقْطَةَ")
}

enum class DotPlacement {
    ABOVE,
    BELOW,
    INSIDE,
    HAMZA_ABOVE
}

data class NormalizedPoint(
    val x: Float,
    val y: Float
)

data class DrawnStroke(
    val points: List<NormalizedPoint>
)

data class GuideStrokeSpec(
    val strokeOrder: Int,
    val points: List<NormalizedPoint>,
    val direction: StrokeDirection,
    val hintText: String,
    val isDotStroke: Boolean = false,
    val isShortJoin: Boolean = false
)

data class DotSpec(
    val x: Float,
    val y: Float,
    val placement: DotPlacement
)

data class HandwritingLetterSpec(
    val letterId: String,
    val letterName: String,
    val formType: LetterFormType = LetterFormType.ISOLATED,
    val connectsAfter: Boolean = true,
    val strokes: List<GuideStrokeSpec>,
    val dots: List<DotSpec> = emptyList(),
    val alternativeStrokePlans: List<List<GuideStrokeSpec>> = emptyList(),
    val similarGroupChars: List<String> = emptyList(),
    val difficultyLevel: Int = 1,
    val toleranceRadius: Float = 0.14f,
    val supportsFreeWritingCheck: Boolean = true
) {
    val expectedDotCount: Int get() = dots.size
    val bodyStrokes: List<GuideStrokeSpec> get() = strokes.filter { !it.isDotStroke }
}

enum class HandwritingRejectionReason {
    EMPTY_CANVAS,
    RANDOM_SCRIBBLE,
    FULL_SCREEN_SCRIBBLE,
    UNRELATED_SHAPE,
    REVERSED_DIRECTION,
    INCOMPLETE_PARTS,
    MISSING_DOTS,
    WRONG_DOTS_OR_POSITION,
    WRONG_STROKE_ORDER,
    HIGH_DEVIATION
}

enum class HandwritingIssueKind {
    INCOMPLETE_BODY, MISSING_DOT, EXTRA_DOT, REPEATED_DOT, MISPLACED_DOT,
    REVERSED_DIRECTION, WRONG_ORDER, OPEN_LOOP, MISSING_JOIN, EXTRA_JOIN, MISSING_HAMZA,
    OFF_PATH, SCRIBBLE, BASELINE
}

data class HandwritingIssue(
    val kind: HandwritingIssueKind,
    val guideIndex: Int? = null,
    val inkIndex: Int? = null,
    val count: Int = 1
)

data class HandwritingAssessment(
    val issues: List<HandwritingIssue>,
    val expectedDots: Int,
    val observedDots: Int,
    val baselineOffset: Float? = null
)

data class AdaptiveCriteria(
    val minCoverageRatio: Float,
    val minDirectionCosine: Float,
    val maxMeanDeviation: Float,
    val toleranceRadius: Float,
    val minOverallPassScore: Int,
    val enforceStrictDirection: Boolean,
    val enforceStrokeOrder: Boolean
)

data class HandwritingEvaluationResult(
    val letterId: String,
    val formType: LetterFormType,
    val stage: HandwritingStage,
    val isAccepted: Boolean,
    val overallScore: Int,
    val pathCoverageScore: Int,
    val directionScore: Int,
    val strokeOrderScore: Int,
    val deviationScore: Int,
    val proportionShapeScore: Int,
    val dotAccuracyScore: Int,
    val partsCompletionScore: Int,
    val startPointOk: Boolean,
    val endPointOk: Boolean,
    val directionOk: Boolean,
    val orderOk: Boolean,
    val partsComplete: Boolean,
    val dotsOk: Boolean,
    val detectedSimilarConfusion: String? = null,
    val rejectionReason: HandwritingRejectionReason? = null,
    val strokeNeedsRetryIndices: List<Int> = emptyList(),
    val feedbackMessageAr: String,
    val assessment: HandwritingAssessment? = null
)
