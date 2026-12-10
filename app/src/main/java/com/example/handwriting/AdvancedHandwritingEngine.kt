package com.example.handwriting

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

object AdvancedHandwritingEngine {

    private const val RESAMPLE_COUNT = 24

    fun computeAdaptiveCriteria(
        spec: HandwritingLetterSpec,
        stage: HandwritingStage,
        childAge: Int? = null,
        assistanceUsed: Int = 0,
        previousMistakes: Int = 0,
        useYoungerAgeCriteria: Boolean = false
    ): AdaptiveCriteria {
        val youngerChild = childAge?.let { it <= 5 } ?: useYoungerAgeCriteria
        val ageBoost = if (youngerChild) 0.02f else 0f
        val difficultyAdjust = when (spec.difficultyLevel) {
            1 -> 0f
            2 -> 0.01f
            else -> 0.02f
        }
        val mistakeBoost = (previousMistakes.coerceIn(0, 4) * 0.008f)
        val effectiveTolerance = (spec.toleranceRadius + ageBoost + difficultyAdjust + mistakeBoost)
            .coerceIn(0.13f, 0.24f)

        val mistakePassRelax = if (previousMistakes >= 2) min(previousMistakes * 2, 6) else 0
        val agePassRelax = if (youngerChild) 3 else 0

        return when (stage) {
            HandwritingStage.WATCH_AND_LEARN -> AdaptiveCriteria(
                minCoverageRatio = 0f,
                minDirectionCosine = -1f,
                maxMeanDeviation = 1f,
                toleranceRadius = effectiveTolerance,
                minOverallPassScore = 0,
                enforceStrictDirection = false,
                enforceStrokeOrder = false
            )
            HandwritingStage.FULL_TRACING -> AdaptiveCriteria(
                minCoverageRatio = (0.70f - (spec.difficultyLevel - 1) * 0.03f).coerceAtLeast(0.62f),
                minDirectionCosine = 0.20f,
                maxMeanDeviation = effectiveTolerance * 1.05f,
                toleranceRadius = effectiveTolerance,
                minOverallPassScore = (68 - mistakePassRelax - agePassRelax).coerceAtLeast(58),
                enforceStrictDirection = true,
                enforceStrokeOrder = true
            )
            HandwritingStage.PARTIAL_ASSISTANCE -> AdaptiveCriteria(
                minCoverageRatio = (0.64f - (spec.difficultyLevel - 1) * 0.03f).coerceAtLeast(0.58f),
                minDirectionCosine = 0.15f,
                maxMeanDeviation = effectiveTolerance * 1.25f,
                toleranceRadius = (effectiveTolerance + 0.025f).coerceAtMost(0.25f),
                minOverallPassScore = (64 - mistakePassRelax - agePassRelax).coerceAtLeast(55),
                enforceStrictDirection = true,
                enforceStrokeOrder = true
            )
            HandwritingStage.FREE_WRITING -> AdaptiveCriteria(
                minCoverageRatio = 0.58f,
                minDirectionCosine = 0.10f,
                maxMeanDeviation = 0.22f,
                toleranceRadius = (effectiveTolerance + 0.045f).coerceAtMost(0.26f),
                minOverallPassScore = (60 - mistakePassRelax - agePassRelax).coerceAtLeast(54),
                enforceStrictDirection = true,
                enforceStrokeOrder = false
            )
        }
    }

    fun evaluate(
        spec: HandwritingLetterSpec,
        drawnStrokes: List<DrawnStroke>,
        stage: HandwritingStage,
        childAge: Int? = null,
        assistanceUsed: Int = 0,
        previousMistakes: Int = 0,
        useYoungerAgeCriteria: Boolean = false,
        requireOrderedCompletion: Boolean = false,
        requireDistinctDots: Boolean = false,
        assessEducationalFeatures: Boolean = false
    ): HandwritingEvaluationResult {
        if (stage == HandwritingStage.WATCH_AND_LEARN) {
            return HandwritingEvaluationResult(
                letterId = spec.letterId,
                formType = spec.formType,
                stage = stage,
                isAccepted = false,
                overallScore = 0,
                pathCoverageScore = 0,
                directionScore = 0,
                strokeOrderScore = 0,
                deviationScore = 0,
                proportionShapeScore = 0,
                dotAccuracyScore = 0,
                partsCompletionScore = 0,
                startPointOk = false,
                endPointOk = false,
                directionOk = false,
                orderOk = false,
                partsComplete = false,
                dotsOk = false,
                feedbackMessageAr = "شَاهِدِ الْحَرْفَ أَوَّلًا ثُمَّ انْتَقِلْ إِلَى التَّتَبُّعِ!"
            )
        }

        val criteria = computeAdaptiveCriteria(
            spec, stage, childAge, assistanceUsed, previousMistakes, useYoungerAgeCriteria
        )
        val nonEmpty = drawnStrokes.filter { it.points.isNotEmpty() }

        if (nonEmpty.isEmpty()) {
            return rejectedResult(
                spec = spec,
                stage = stage,
                reason = HandwritingRejectionReason.EMPTY_CANVAS,
                feedback = "ابْدَأْ مِنَ النُّقْطَةِ الْخَضْرَاءِ وَاكْتُبْ حَرْفَ ${spec.letterName}!"
            )
        }

        // Partition drawn strokes into body strokes vs dot candidates
        val rawBodyStrokes = mutableListOf<DrawnStroke>()
        val rawDotPoints = mutableListOf<NormalizedPoint>()
        val rawDotIndices = mutableListOf<Int>()
        val shortJoins = spec.strokes.filter { it.isShortJoin }
        var totalDrawnPoints = 0

        drawnStrokes.forEachIndexed { index, stroke ->
            if (stroke.points.isEmpty()) return@forEachIndexed
            totalDrawnPoints += stroke.points.size
            val len = polylineLength(stroke.points)
            val box = boundingBox(stroke.points)
            val diag = hypot(box.width, box.height)
            if (isDotGesture(len, diag) && shortJoins.none { followsShortJoin(it, stroke) }) {
                rawDotPoints.add(centroid(stroke.points))
                rawDotIndices.add(index)
            } else {
                rawBodyStrokes.add(stroke)
            }
        }

        if (rawBodyStrokes.isEmpty()) {
            return if (totalDrawnPoints <= 4 && spec.bodyStrokes.isNotEmpty()) {
                rejectedResult(
                    spec = spec,
                    stage = stage,
                    reason = HandwritingRejectionReason.INCOMPLETE_PARTS,
                    feedback = "هَيَّا نَرْسُمْ جِسْمَ حَرْفِ ${spec.letterName} أَوَّلًا مِنَ النُّقْطَةِ الْخَضْرَاءِ!",
                    retryIndices = spec.strokes.indices.filter { !spec.strokes[it].isDotStroke }
                )
            } else {
                rejectedResult(
                    spec = spec,
                    stage = stage,
                    reason = HandwritingRejectionReason.EMPTY_CANVAS,
                    feedback = "ارْسُمْ حَرْفَ ${spec.letterName} بِوُضُوحٍ عَلَى اللَّوْحَةِ!"
                )
            }
        }

        // Merge tiny accidental micro-lifts if child lifted finger mid-curve (< 0.08 gap) when strokes exceed plan body count
        val mergedBodyStrokes = mergeAccidentalLifts(rawBodyStrokes, spec.bodyStrokes.size)

        // Anti-scribble & full-screen scribble checks
        val allBodyPts = mergedBodyStrokes.flatMap { it.points }
        val bodyBox = boundingBox(allBodyPts)
        val totalBodyLength = mergedBodyStrokes.sumOf { polylineLength(it.points).toDouble() }.toFloat()
        val templateBodyLength = spec.bodyStrokes.sumOf { polylineLength(it.points).toDouble() }.toFloat().coerceAtLeast(0.25f)
        val scribbleTurns = mergedBodyStrokes.sumOf { countSharpDirectionReversals(it.points) }

        if (bodyBox.area > 0.62f || (bodyBox.width > 0.78f && bodyBox.height > 0.78f && totalBodyLength > templateBodyLength * 1.95f)) {
            return rejectedResult(
                spec = spec,
                stage = stage,
                reason = HandwritingRejectionReason.FULL_SCREEN_SCRIBBLE,
                feedback = "لِنُجَرِّبْ بِهُدُوءٍ! ارْسُمِ الْحَرْفَ فَقَطْ دَاخِلَ الْمِسَاحَةِ الْمُنَاسِبَةِ."
            )
        }

        if (totalBodyLength > templateBodyLength * 2.4f ||
            (scribbleTurns >= 7 && totalBodyLength > templateBodyLength * 1.55f) ||
            mergedBodyStrokes.size > spec.bodyStrokes.size + 3
        ) {
            return rejectedResult(
                spec = spec,
                stage = stage,
                reason = HandwritingRejectionReason.RANDOM_SCRIBBLE,
                feedback = "مُحَاوَلَةٌ لَطِيفَةٌ! هَيَّا نَمْشِي بِبُطْءٍ عَلَى شَكْلِ الْحَرْفِ."
            )
        }

        // Reject degenerate too-short line if body is substantial
        if (totalBodyLength < templateBodyLength * 0.25f) {
            return rejectedResult(
                spec = spec,
                stage = stage,
                reason = HandwritingRejectionReason.INCOMPLETE_PARTS,
                feedback = "أَكْمِلْ رَسْمَ الْحَرْفِ حَتَّى النِّهَايَةِ يَا بَطَل!",
                retryIndices = spec.strokes.indices.filter { !spec.strokes[it].isDotStroke }
            )
        }

        // Normalize drawn body strokes for FREE_WRITING (or proportion scoring in all stages)
        val templateBodyPts = spec.bodyStrokes.flatMap { it.points }
        val templateBox = boundingBox(templateBodyPts)
        val templateScale = max(templateBox.width, templateBox.height).coerceAtLeast(0.20f)
        val drawnScale = max(bodyBox.width, bodyBox.height).coerceAtLeast(0.18f)

        val evaluationBodyStrokes: List<DrawnStroke>
        val evaluationDots: List<NormalizedPoint>

        if (stage == HandwritingStage.FREE_WRITING) {
            val scaleFactor = templateScale / drawnScale
            evaluationBodyStrokes = mergedBodyStrokes.map { stroke ->
                DrawnStroke(
                    stroke.points.map { pt ->
                        NormalizedPoint(
                            x = (pt.x - bodyBox.centerX) * scaleFactor + templateBox.centerX,
                            y = (pt.y - bodyBox.centerY) * scaleFactor + templateBox.centerY
                        )
                    }
                )
            }
            evaluationDots = rawDotPoints.map { pt ->
                NormalizedPoint(
                    x = (pt.x - bodyBox.centerX) * scaleFactor + templateBox.centerX,
                    y = (pt.y - bodyBox.centerY) * scaleFactor + templateBox.centerY
                )
            }
        } else {
            evaluationBodyStrokes = mergedBodyStrokes
            evaluationDots = rawDotPoints
        }

        // Evaluate against primary plan + alternative stroke plans
        val candidatePlans = listOf(spec.strokes) + spec.alternativeStrokePlans
        var bestPlanResult: PlanEvaluation? = null
        var selectedBody = spec.bodyStrokes

        for (plan in candidatePlans) {
            val planBody = plan.filter { !it.isDotStroke }
            val eval = evaluatePlan(
                planBody = planBody,
                drawnBody = evaluationBodyStrokes,
                rawBody = mergedBodyStrokes,
                templateBox = templateBox,
                bodyBox = bodyBox,
                criteria = criteria,
                stage = stage,
                requireOrderedCompletion = requireOrderedCompletion,
                featureCheck = if (assessEducationalFeatures) { guide, ink ->
                    // Recognize the hamza and join independently even if a missing
                    // earlier stroke shifted the sequential body assignment.
                    val candidate = if (HandwritingFeatures.isAlifDetail(spec, guide)) {
                        evaluationBodyStrokes.minByOrNull {
                            dist(it.points.first(), guide.points.first()) + dist(it.points.last(), guide.points.last())
                        }
                    } else ink
                    HandwritingFeatures.missingFeature(spec, guide, candidate, criteria.toleranceRadius)
                } else null
            )
            if (bestPlanResult == null || eval.compositeRank > bestPlanResult.compositeRank) {
                bestPlanResult = eval
                selectedBody = planBody
            }
        }

        val planResult = bestPlanResult!!

        // Evaluate Dots & Similar Letter Confusion
        val dotEval = evaluateDots(
            spec = spec,
            rawBodyBox = bodyBox,
            rawDots = rawDotPoints,
            evalDots = evaluationDots,
            stage = stage,
            tolerance = criteria.toleranceRadius,
            requireDistinctDots = requireDistinctDots
        )

        // Compute normalized proportion & shape score (always in normalized template space)
        val proportionShapeScore = computeNormalizedProportionScore(
            templateBody = spec.bodyStrokes,
            drawnBody = mergedBodyStrokes,
            templateBox = templateBox,
            drawnBox = bodyBox
        )

        val partsScore = ((planResult.matchedBodyStrokes.toFloat() / spec.bodyStrokes.size.coerceAtLeast(1)) * 75f +
            (if (dotEval.dotsOk) 25f else 0f)).roundToInt().coerceIn(0, 100)

        var overallScore = (
            planResult.coverageScore * 0.28f +
                planResult.deviationScore * 0.20f +
                planResult.directionScore * 0.18f +
                planResult.orderScore * 0.10f +
                proportionShapeScore * 0.14f +
                dotEval.dotScore * 0.10f
            ).roundToInt().coerceIn(0, 100)

        // Determine gating conditions & explicit rejection reason
        val retryIndices = mutableListOf<Int>()
        planResult.failedTemplateBodyIndices.forEach { bodyIdx ->
            val targetGuide = selectedBody.getOrNull(bodyIdx)
            val originalIdx = if (targetGuide == null) -1 else canonicalIndex(spec, targetGuide)
            if (originalIdx >= 0) retryIndices.add(originalIdx)
        }
        if (!dotEval.dotsOk) {
            spec.strokes.forEachIndexed { idx, s ->
                if (s.isDotStroke) retryIndices.add(idx)
            }
        }

        val shapeTooFar = proportionShapeScore < 42 ||
            (planResult.coverageScore < 42 && planResult.deviationScore < 45)

        val rejectionReason: HandwritingRejectionReason? = when {
            (criteria.enforceStrokeOrder || assessEducationalFeatures) && !planResult.orderOk ->
                HandwritingRejectionReason.WRONG_STROKE_ORDER
            !planResult.partsComplete -> HandwritingRejectionReason.INCOMPLETE_PARTS
            criteria.enforceStrictDirection && !planResult.directionOk -> HandwritingRejectionReason.REVERSED_DIRECTION
            !dotEval.dotsOk -> {
                if (rawDotPoints.size < spec.expectedDotCount) HandwritingRejectionReason.MISSING_DOTS
                else HandwritingRejectionReason.WRONG_DOTS_OR_POSITION
            }
            shapeTooFar -> HandwritingRejectionReason.UNRELATED_SHAPE
            planResult.deviationScore < 48 -> HandwritingRejectionReason.HIGH_DEVIATION
            planResult.coverageScore < (criteria.minCoverageRatio * 100f).roundToInt() -> HandwritingRejectionReason.INCOMPLETE_PARTS
            overallScore < criteria.minOverallPassScore -> HandwritingRejectionReason.HIGH_DEVIATION
            else -> null
        }

        if (rejectionReason != null) {
            overallScore = overallScore.coerceAtMost(criteria.minOverallPassScore - 3)
        }

        val accepted = rejectionReason == null && overallScore >= criteria.minOverallPassScore
        val assessment = if (assessEducationalFeatures) {
            val baselineOffset = bodyBox.maxY - templateBox.maxY
            val issues = buildList {
                for ((index, kind) in planResult.featureIssues) {
                    val guideIndex = canonicalIndex(spec, selectedBody[index])
                    val actual = mergedBodyStrokes.getOrNull(index)
                    val rawIndex = drawnStrokes.indexOfFirst { it == actual }.takeIf { it >= 0 }
                    add(HandwritingIssue(kind, guideIndex, rawIndex))
                }
                if (!dotEval.dotsOk) {
                    val difference = rawDotPoints.size - spec.expectedDotCount
                    val kind = when {
                        difference < 0 -> HandwritingIssueKind.MISSING_DOT
                        difference > 0 -> HandwritingIssueKind.EXTRA_DOT
                        dotEval.repeated -> HandwritingIssueKind.REPEATED_DOT
                        else -> HandwritingIssueKind.MISPLACED_DOT
                    }
                    val positions = spec.strokes.withIndex().filter { it.value.isDotStroke }
                    val occupied = mutableSetOf<Int>()
                    var repairIndex: Int? = null
                    for ((index, tap) in evaluationDots.withIndex()) {
                        val nearest = positions.minByOrNull { dist(it.value.points.first(), tap) }
                        if (nearest == null || !occupied.add(nearest.index) ||
                            dist(nearest.value.points.first(), tap) > 0.10f
                        ) repairIndex = rawDotIndices[index]
                    }
                    val firstMissing = positions.firstOrNull { it.index !in occupied }?.index
                    add(HandwritingIssue(kind, firstMissing ?: positions.firstOrNull()?.index,
                        if (kind == HandwritingIssueKind.MISSING_DOT) null else repairIndex ?: rawDotIndices.lastOrNull(),
                        abs(difference).coerceAtLeast(1)))
                }
                if (!planResult.orderOk) add(HandwritingIssue(HandwritingIssueKind.WRONG_ORDER, retryIndices.firstOrNull() ?: 0))
                if (!planResult.directionOk) add(HandwritingIssue(HandwritingIssueKind.REVERSED_DIRECTION, retryIndices.firstOrNull()))
                if (!planResult.partsComplete && planResult.featureIssues.isEmpty()) {
                    add(HandwritingIssue(HandwritingIssueKind.INCOMPLETE_BODY, retryIndices.firstOrNull()))
                }
                if (shapeTooFar || planResult.deviationScore < 48 || rejectionReason == HandwritingRejectionReason.HIGH_DEVIATION) {
                    add(HandwritingIssue(HandwritingIssueKind.OFF_PATH, retryIndices.firstOrNull()))
                }
                if (abs(baselineOffset) > criteria.toleranceRadius) add(HandwritingIssue(HandwritingIssueKind.BASELINE))
            }
            HandwritingAssessment(issues, spec.expectedDotCount, rawDotPoints.size, baselineOffset)
        } else null

        val feedback = buildArabicFeedback(
            spec = spec,
            accepted = accepted,
            overallScore = overallScore,
            reason = rejectionReason,
            dotEval = dotEval,
            planResult = planResult
        )

        return HandwritingEvaluationResult(
            letterId = spec.letterId,
            formType = spec.formType,
            stage = stage,
            isAccepted = accepted,
            overallScore = overallScore,
            pathCoverageScore = planResult.coverageScore,
            directionScore = planResult.directionScore,
            strokeOrderScore = planResult.orderScore,
            deviationScore = planResult.deviationScore,
            proportionShapeScore = proportionShapeScore,
            dotAccuracyScore = dotEval.dotScore,
            partsCompletionScore = partsScore,
            startPointOk = planResult.startPointOk,
            endPointOk = planResult.endPointOk,
            directionOk = planResult.directionOk,
            orderOk = planResult.orderOk,
            partsComplete = planResult.partsComplete && dotEval.dotsOk,
            dotsOk = dotEval.dotsOk,
            detectedSimilarConfusion = dotEval.confusedWithChar,
            rejectionReason = rejectionReason,
            strokeNeedsRetryIndices = retryIndices.distinct(),
            feedbackMessageAr = feedback,
            assessment = assessment
        )
    }

    private data class PlanEvaluation(
        val coverageScore: Int,
        val directionScore: Int,
        val orderScore: Int,
        val deviationScore: Int,
        val startPointOk: Boolean,
        val endPointOk: Boolean,
        val directionOk: Boolean,
        val orderOk: Boolean,
        val partsComplete: Boolean,
        val matchedBodyStrokes: Int,
        val failedTemplateBodyIndices: List<Int>,
        val compositeRank: Float,
        val featureIssues: List<Pair<Int, HandwritingIssueKind>> = emptyList()
    )

    private fun evaluatePlan(
        planBody: List<GuideStrokeSpec>,
        drawnBody: List<DrawnStroke>,
        rawBody: List<DrawnStroke>,
        templateBox: BoundingBox,
        bodyBox: BoundingBox,
        criteria: AdaptiveCriteria,
        stage: HandwritingStage,
        requireOrderedCompletion: Boolean,
        featureCheck: ((GuideStrokeSpec, DrawnStroke?) -> HandwritingIssueKind?)?
    ): PlanEvaluation {
        if (planBody.isEmpty()) {
            return PlanEvaluation(100, 100, 100, 100, true, true, true, true, true, 0, emptyList(), 100f)
        }

        val failedIndices = mutableListOf<Int>()
        val featureIssues = mutableListOf<Pair<Int, HandwritingIssueKind>>()
        val strokeCoverages = mutableListOf<Float>()
        val strokeDeviations = mutableListOf<Float>()
        val strokeDirections = mutableListOf<Float>()
        var allStartOk = true
        var allEndOk = true
        var allDirOk = true
        var matchedCount = 0
        var uncoveredGeometryCount = 0

        // Check sequential match
        val pairCount = min(planBody.size, drawnBody.size)
        for (i in 0 until pairCount) {
            val metrics = compareSingleStroke(
                guide = planBody[i],
                drawn = drawnBody[i],
                tolerance = criteria.toleranceRadius,
                requireOrderedCompletion = requireOrderedCompletion
            )
            strokeCoverages.add(metrics.coverageRatio)
            strokeDeviations.add(metrics.meanDeviation)
            strokeDirections.add(metrics.directionCosine)

            if (!metrics.startOk) allStartOk = false
            if (!metrics.endOk) allEndOk = false

            val dirPassed = metrics.directionCosine >= criteria.minDirectionCosine &&
                metrics.progressionForward
            if (!dirPassed) allDirOk = false

            val missing = featureCheck?.invoke(planBody[i], drawnBody[i])
            if (missing != null) featureIssues.add(i to missing)
            val strokeGeometryOk = missing == null && metrics.orderedCompletion &&
                metrics.coverageRatio >= (criteria.minCoverageRatio * 0.85f) &&
                metrics.meanDeviation <= criteria.maxMeanDeviation * 1.15f
            if (!strokeGeometryOk) uncoveredGeometryCount++

            if (strokeGeometryOk && dirPassed) {
                matchedCount++
            } else {
                failedIndices.add(i)
            }
        }

        // Missing strokes if drawn fewer body strokes than plan requires
        if (drawnBody.size < planBody.size) {
            for (missingIdx in drawnBody.size until planBody.size) {
                uncoveredGeometryCount++
                failedIndices.add(missingIdx)
                featureCheck?.invoke(planBody[missingIdx], null)?.let { featureIssues.add(missingIdx to it) }
                strokeCoverages.add(0f)
                strokeDeviations.add(0.4f)
                strokeDirections.add(0f)
            }
        }

        // Detect stroke order violation on multi-stroke bodies:
        // If sequential matching scored poorly, check if swapping drawn strokes matches much better!
        var orderOk = true
        var orderScore = 100
        if (planBody.size >= 2 && drawnBody.size >= planBody.size && (criteria.enforceStrokeOrder || featureCheck != null)) {
            val seqAvgCov = strokeCoverages.average().toFloat()
            val seqAvgDev = strokeDeviations.average().toFloat()
            val bestUnordered = findBestUnorderedAlignment(planBody, drawnBody, criteria.toleranceRadius)
            // If unordered alignment matches significantly better than sequential alignment, order was swapped
            if (bestUnordered.avgCoverage > seqAvgCov + 0.18f ||
                (bestUnordered.avgDeviation + 0.05f < seqAvgDev && seqAvgCov < 0.65f)
            ) {
                orderOk = false
                orderScore = 40
            }
        }

        // In FREE_WRITING if bodyStrokes > 1 and drawnStrokes happen to match out of order, still prefer aligned score
        if (stage == HandwritingStage.FREE_WRITING && planBody.size >= 2 && drawnBody.size >= planBody.size) {
            val seqAvgCov = strokeCoverages.average().toFloat()
            val bestUnordered = findBestUnorderedAlignment(planBody, drawnBody, criteria.toleranceRadius)
            if (bestUnordered.avgCoverage > seqAvgCov + 0.15f) {
                // Use unordered metrics for shape in FREE_WRITING, mild order deduction
                orderScore = 82
            }
        }

        // Extra strokes beyond plan penalty
        val extraStrokeCount = (drawnBody.size - planBody.size).coerceAtLeast(0)
        val extraDeviationPenalty = extraStrokeCount * 0.05f

        val avgCoverage = if (strokeCoverages.isEmpty()) 0f else strokeCoverages.average().toFloat()
        val avgDeviation = (if (strokeDeviations.isEmpty()) 0.4f else strokeDeviations.average().toFloat()) + extraDeviationPenalty
        val avgDirCosine = if (strokeDirections.isEmpty()) 0f else strokeDirections.average().toFloat()

        val coverageScore = (avgCoverage * 100f).roundToInt().coerceIn(0, 100)
        val deviationScore = ((1f - (avgDeviation / (criteria.toleranceRadius * 2.1f))).coerceIn(0f, 1f) * 100f).roundToInt()
        val directionScore = (((avgDirCosine + 1f) / 2f) * 100f).roundToInt().coerceIn(0, 100)

        val partsComplete = drawnBody.size >= planBody.size && uncoveredGeometryCount == 0

        // Slight edge case: if single stroke, ensure overall coverage covers the full stroke
        val rank = (coverageScore * 0.40f) + (directionScore * 0.25f) + (deviationScore * 0.25f) +
            (if (orderOk) 10f else 0f) + (if (partsComplete) 12f else 0f)

        return PlanEvaluation(
            coverageScore = coverageScore,
            directionScore = directionScore,
            orderScore = orderScore,
            deviationScore = deviationScore,
            startPointOk = allStartOk,
            endPointOk = allEndOk,
            directionOk = allDirOk,
            orderOk = orderOk,
            partsComplete = partsComplete,
            matchedBodyStrokes = matchedCount,
            failedTemplateBodyIndices = failedIndices,
            compositeRank = rank - featureIssues.size * 9f,
            featureIssues = featureIssues
        )
    }

    private fun canonicalIndex(spec: HandwritingLetterSpec, guide: GuideStrokeSpec): Int {
        val candidates = spec.strokes.withIndex().filterNot { it.value.isDotStroke }
        return candidates.firstOrNull { it.value.points == guide.points }?.index
            ?: candidates.minByOrNull {
                min(dist(it.value.points.first(), guide.points.first()), dist(it.value.points.last(), guide.points.last()))
            }?.index ?: -1
    }

    private data class UnorderedMatch(val avgCoverage: Float, val avgDeviation: Float)

    private fun findBestUnorderedAlignment(
        planBody: List<GuideStrokeSpec>,
        drawnBody: List<DrawnStroke>,
        tolerance: Float
    ): UnorderedMatch {
        if (planBody.size == 2 && drawnBody.size >= 2) {
            val m01 = compareSingleStroke(planBody[0], drawnBody[1], tolerance)
            val m10 = compareSingleStroke(planBody[1], drawnBody[0], tolerance)
            return UnorderedMatch(
                avgCoverage = (m01.coverageRatio + m10.coverageRatio) / 2f,
                avgDeviation = (m01.meanDeviation + m10.meanDeviation) / 2f
            )
        }
        val covs = planBody.map { guide ->
            drawnBody.maxOf { compareSingleStroke(guide, it, tolerance).coverageRatio }
        }
        val devs = planBody.map { guide ->
            drawnBody.minOf { compareSingleStroke(guide, it, tolerance).meanDeviation }
        }
        return UnorderedMatch(covs.average().toFloat(), devs.average().toFloat())
    }

    private data class SingleStrokeMetrics(
        val coverageRatio: Float,
        val meanDeviation: Float,
        val directionCosine: Float,
        val startOk: Boolean,
        val endOk: Boolean,
        val progressionForward: Boolean,
        val orderedCompletion: Boolean = true
    )

    /**
     * Recognizes a canonical body stroke for the visual guide. Alternate plans, lifts
     * and dot placement are still handled by the whole-letter evaluation.
     */
    internal fun confirmedGuidedBodyPrefix(
        guides: List<GuideStrokeSpec>,
        ink: List<DrawnStroke>,
        criteria: AdaptiveCriteria,
        requireOrderedCompletion: Boolean = false
    ): Int {
        var confirmed = 0
        for (stroke in ink) {
            val guide = guides.getOrNull(confirmed) ?: break
            if (guide.isDotStroke) break
            if (confirmsGuidedBodyStroke(guide, stroke, criteria, requireOrderedCompletion)) confirmed++
        }
        return confirmed
    }

    internal fun guidedStrokeIndex(
        guides: List<GuideStrokeSpec>,
        ink: List<DrawnStroke>,
        criteria: AdaptiveCriteria
    ): Int {
        val shortJoins = guides.filter { it.isShortJoin }
        val (taps, bodies) = ink.filter { it.points.isNotEmpty() }.partition {
            val box = boundingBox(it.points)
            isDotGesture(polylineLength(it.points), hypot(box.width, box.height)) &&
                shortJoins.none { guide -> followsShortJoin(guide, it) }
        }
        val bodyCount = guides.count { !it.isDotStroke }
        val merged = mergeAccidentalLifts(bodies, bodyCount)
        val confirmed = confirmedGuidedBodyPrefix(guides, merged, criteria, requireOrderedCompletion = true)
        if (confirmed < bodyCount) return confirmed

        val dotIndices = guides.indices.filter { guides[it].isDotStroke }
        val remaining = dotIndices.toMutableList()
        val dotRadius = (criteria.toleranceRadius * 0.55f).coerceIn(0.07f, 0.10f)
        for (tap in taps) {
            val point = centroid(tap.points)
            val nearest = dotIndices.minByOrNull { dist(guides[it].points.first(), point) } ?: break
            if (dist(guides[nearest].points.first(), point) <= dotRadius) remaining.remove(nearest)
        }
        return remaining.firstOrNull() ?: guides.size
    }

    private fun confirmsGuidedBodyStroke(
        guide: GuideStrokeSpec,
        drawn: DrawnStroke,
        criteria: AdaptiveCriteria,
        requireOrderedCompletion: Boolean
    ): Boolean {
        if (guide.isDotStroke || drawn.points.size < 2) return false
        val length = polylineLength(drawn.points)
        val box = boundingBox(drawn.points)
        if (isDotGesture(length, hypot(box.width, box.height)) && !followsShortJoin(guide, drawn)) return false
        if (length < polylineLength(guide.points) * criteria.minCoverageRatio) return false

        val metrics = compareSingleStroke(guide, drawn, criteria.toleranceRadius, requireOrderedCompletion)
        return metrics.orderedCompletion && metrics.startOk && metrics.endOk && metrics.progressionForward &&
            metrics.coverageRatio >= criteria.minCoverageRatio &&
            metrics.meanDeviation <= criteria.maxMeanDeviation &&
            metrics.directionCosine >= criteria.minDirectionCosine
    }

    private fun isDotGesture(length: Float, diagonal: Float): Boolean =
        length <= 0.13f && diagonal <= 0.12f

    private fun followsShortJoin(guide: GuideStrokeSpec, drawn: DrawnStroke): Boolean {
        if (!guide.isShortJoin || drawn.points.size < 2) return false
        val from = drawn.points.first()
        val to = drawn.points.last()
        val progress = from.x - to.x
        return progress >= (dist(guide.points.first(), guide.points.last()) * 0.4f).coerceAtLeast(0.018f) &&
            abs(to.y - from.y) <= progress
    }

    private fun compareSingleStroke(
        guide: GuideStrokeSpec,
        drawn: DrawnStroke,
        tolerance: Float,
        requireOrderedCompletion: Boolean = false
    ): SingleStrokeMetrics {
        val gResampled = resamplePolyline(guide.points, RESAMPLE_COUNT)
        val dResampled = resamplePolyline(drawn.points, RESAMPLE_COUNT)

        if (gResampled.isEmpty() || dResampled.isEmpty()) {
            return SingleStrokeMetrics(0f, 0.5f, 0f, false, false, false)
        }

        // Coverage: fraction of guide points within tolerance of at least one drawn point
        var coveredCount = 0
        for (gp in gResampled) {
            val minDist = dResampled.minOf { dist(gp, it) }
            if (minDist <= tolerance) coveredCount++
        }
        val coverageRatio = coveredCount.toFloat() / gResampled.size.toFloat()

        // Deviation: average distance from drawn points to nearest guide point
        val deviationList = dResampled.map { dp -> gResampled.minOf { dist(dp, it) } }
        val meanDeviation = deviationList.average().toFloat()

        // Start & End proximity
        val startDist = dist(dResampled.first(), gResampled.first())
        val endDist = dist(dResampled.last(), gResampled.last())
        val startOk = startDist <= tolerance * 1.45f
        val endOk = endDist <= tolerance * 1.55f

        // Check if drawn start is closer to guide END and drawn end is closer to guide START -> reversed!
        val swappedStartDist = dist(dResampled.first(), gResampled.last())
        val swappedEndDist = dist(dResampled.last(), gResampled.first())

        // Direction cosine by matching each drawn segment against the nearest guide segment
        var cosineSum = 0f
        var segCount = 0
        val projectedIndices = IntArray(dResampled.size)

        for (i in dResampled.indices) {
            var bestGIdx = 0
            var bestGDist = Float.MAX_VALUE
            for (j in gResampled.indices) {
                val d = dist(dResampled[i], gResampled[j])
                if (d < bestGDist) {
                    bestGDist = d
                    bestGIdx = j
                }
            }
            projectedIndices[i] = bestGIdx

            if (i < dResampled.size - 1) {
                val dx = dResampled[i + 1].x - dResampled[i].x
                val dy = dResampled[i + 1].y - dResampled[i].y
                val dLen = hypot(dx, dy)
                val gIdxNext = (bestGIdx + 1).coerceAtMost(gResampled.lastIndex)
                val gIdxPrev = (bestGIdx - 1).coerceAtLeast(0)
                val gx = gResampled[gIdxNext].x - gResampled[gIdxPrev].x
                val gy = gResampled[gIdxNext].y - gResampled[gIdxPrev].y
                val gLen = hypot(gx, gy)
                if (dLen > 1e-4f && gLen > 1e-4f) {
                    cosineSum += ((dx * gx) + (dy * gy)) / (dLen * gLen)
                    segCount++
                }
            }
        }

        val avgCosine = if (segCount > 0) cosineSum / segCount else 0f

        // Check progression: count forward steps vs backward steps along guide index
        var forwardDelta = 0
        for (i in 0 until projectedIndices.size - 1) {
            forwardDelta += (projectedIndices[i + 1] - projectedIndices[i])
        }
        val clearlyReversedEndpoints = guide.points.size >= 2 &&
            dist(gResampled.first(), gResampled.last()) > 0.14f &&
            swappedStartDist + 0.08f < startDist &&
            swappedEndDist + 0.08f < endDist &&
            avgCosine < 0.15f

        val progressionForward = !clearlyReversedEndpoints &&
            (forwardDelta >= -3 || avgCosine >= 0.15f)

        val completedInOrder = requireOrderedCompletion &&
            OrderedStrokeCheck.isComplete(guide.points, drawn.points, tolerance)
        return SingleStrokeMetrics(
            coverageRatio = coverageRatio,
            meanDeviation = meanDeviation,
            directionCosine = when {
                clearlyReversedEndpoints -> min(avgCosine, -0.5f)
                completedInOrder -> max(avgCosine, 0.45f)
                else -> avgCosine
            },
            startOk = startOk,
            endOk = endOk,
            progressionForward = progressionForward || (completedInOrder && !clearlyReversedEndpoints),
            orderedCompletion = !requireOrderedCompletion || completedInOrder
        )
    }

    private data class DotEvaluation(
        val dotsOk: Boolean,
        val dotScore: Int,
        val confusedWithChar: String?,
        val repeated: Boolean = false
    )

    private fun evaluateDots(
        spec: HandwritingLetterSpec,
        rawBodyBox: BoundingBox,
        rawDots: List<NormalizedPoint>,
        evalDots: List<NormalizedPoint>,
        stage: HandwritingStage,
        tolerance: Float,
        requireDistinctDots: Boolean
    ): DotEvaluation {
        val expected = spec.dots
        if (expected.isEmpty() && rawDots.isEmpty()) {
            return DotEvaluation(dotsOk = true, dotScore = 100, confusedWithChar = null)
        }

        val dotsAreDistinct = !requireDistinctDots || expected.size < 2 || run {
            val centers = expected.map { NormalizedPoint(it.x, it.y) }
            val separation = centers.indices.minOf { i ->
                (i + 1 until centers.size).minOfOrNull { j -> dist(centers[i], centers[j]) } ?: Float.MAX_VALUE
            } * 0.32f
            evalDots.indices.none { i -> (i + 1 until evalDots.size).any { j -> dist(evalDots[i], evalDots[j]) < separation } }
        }
        val countMatches = rawDots.size == expected.size && dotsAreDistinct
        if (!countMatches) {
            val confusion = detectSimilarConfusionByDots(spec, rawBodyBox, rawDots)
            val score = if (expected.isEmpty()) {
                (100 - rawDots.size * 45).coerceIn(0, 60)
            } else {
                val ratio = min(rawDots.size, expected.size).toFloat() / max(rawDots.size, expected.size).toFloat()
                (ratio * 55f).roundToInt()
            }
            return DotEvaluation(dotsOk = false, dotScore = score, confusedWithChar = confusion, repeated = !dotsAreDistinct)
        }

        // Exact count matches (> 0): verify position AND placement relative to body!
        val matched = BooleanArray(evalDots.size)
        var positionMatchedCount = 0
        val dotTol = (tolerance * 1.65f).coerceAtLeast(0.22f)

        for (expDot in expected) {
            var bestIdx = -1
            var bestDist = Float.MAX_VALUE
            for (j in evalDots.indices) {
                if (!matched[j]) {
                    val d = dist(NormalizedPoint(expDot.x, expDot.y), evalDots[j])
                    if (d < bestDist) {
                        bestDist = d
                        bestIdx = j
                    }
                }
            }
            if (bestIdx >= 0) {
                val rawDot = rawDots[bestIdx]
                val placementOk = verifyDotPlacement(expDot.placement, rawDot, rawBodyBox)
                val expectedPosition = NormalizedPoint(expDot.x, expDot.y)
                val neighbourDistance = expected.filter { it != expDot }.minOfOrNull {
                    dist(expectedPosition, NormalizedPoint(it.x, it.y))
                }
                val positionTolerance = if (requireDistinctDots) {
                    neighbourDistance?.let { (it * 0.70f).coerceIn(0.065f, 0.13f) }
                        ?: (tolerance * 0.8f).coerceIn(0.095f, 0.15f)
                } else if (stage == HandwritingStage.FREE_WRITING) dotTol * 1.35f else dotTol
                val posOk = placementOk && bestDist <= positionTolerance
                if (posOk) {
                    matched[bestIdx] = true
                    positionMatchedCount++
                }
            }
        }

        val allDotsValid = positionMatchedCount == expected.size
        val confusion = if (!allDotsValid) detectSimilarConfusionByDots(spec, rawBodyBox, rawDots) else null
        val score = ((positionMatchedCount.toFloat() / expected.size.coerceAtLeast(1)) * 100f).roundToInt()
        return DotEvaluation(dotsOk = allDotsValid, dotScore = score, confusedWithChar = confusion)
    }

    private fun verifyDotPlacement(
        placement: DotPlacement,
        dot: NormalizedPoint,
        bodyBox: BoundingBox
    ): Boolean {
        val midY = bodyBox.centerY
        return when (placement) {
            DotPlacement.ABOVE -> dot.y < bodyBox.maxY - (bodyBox.height * 0.25f)
            DotPlacement.BELOW -> dot.y > bodyBox.minY + (bodyBox.height * 0.65f) || dot.y > midY + 0.04f
            DotPlacement.INSIDE -> {
                dot.x in (bodyBox.minX - 0.05f)..(bodyBox.maxX + 0.05f) &&
                    dot.y in (bodyBox.minY + 0.04f)..(bodyBox.maxY - 0.02f)
            }
            DotPlacement.HAMZA_ABOVE -> dot.y <= bodyBox.minY + (bodyBox.height * 0.35f)
        }
    }

    private fun classifyDrawnDotPlacement(dot: NormalizedPoint, bodyBox: BoundingBox): DotPlacement {
        return when {
            dot.y > bodyBox.maxY - (bodyBox.height * 0.15f) -> DotPlacement.BELOW
            dot.y < bodyBox.minY + (bodyBox.height * 0.28f) -> DotPlacement.ABOVE
            dot.x in (bodyBox.minX - 0.04f)..(bodyBox.maxX + 0.04f) &&
                dot.y in (bodyBox.minY..bodyBox.maxY) -> DotPlacement.INSIDE
            dot.y <= bodyBox.centerY -> DotPlacement.ABOVE
            else -> DotPlacement.BELOW
        }
    }

    private fun detectSimilarConfusionByDots(
        spec: HandwritingLetterSpec,
        bodyBox: BoundingBox,
        drawnDots: List<NormalizedPoint>
    ): String? {
        if (spec.similarGroupChars.isEmpty()) return null
        val drawnPlacements = drawnDots.map { classifyDrawnDotPlacement(it, bodyBox) }

        for (siblingChar in spec.similarGroupChars) {
            val siblingSpec = ArabicHandwritingCatalog.getSpec(siblingChar, spec.formType)
            if (siblingSpec.expectedDotCount == drawnDots.size) {
                if (drawnDots.isEmpty()) return siblingChar
                val expectedPlacements = siblingSpec.dots.map { it.placement }
                if (drawnPlacements.all { it in expectedPlacements } ||
                    expectedPlacements.firstOrNull() == drawnPlacements.firstOrNull()
                ) {
                    return siblingChar
                }
            }
        }
        return null
    }

    private fun computeNormalizedProportionScore(
        templateBody: List<GuideStrokeSpec>,
        drawnBody: List<DrawnStroke>,
        templateBox: BoundingBox,
        drawnBox: BoundingBox
    ): Int {
        val tPts = templateBody.flatMap { resamplePolyline(it.points, 16) }
        val dPts = drawnBody.flatMap { resamplePolyline(it.points, 16) }
        if (tPts.isEmpty() || dPts.isEmpty()) return 0

        val tScale = max(templateBox.width, templateBox.height).coerceAtLeast(0.18f)
        val dScale = max(drawnBox.width, drawnBox.height).coerceAtLeast(0.18f)

        val normT = tPts.map { NormalizedPoint((it.x - templateBox.centerX) / tScale, (it.y - templateBox.centerY) / tScale) }
        val normD = dPts.map { NormalizedPoint((it.x - drawnBox.centerX) / dScale, (it.y - drawnBox.centerY) / dScale) }

        val tToD = normT.map { tp -> normD.minOf { dist(tp, it) } }.average().toFloat()
        val dToT = normD.map { dp -> normT.minOf { dist(dp, it) } }.average().toFloat()
        val symmetricChamfer = (tToD + dToT) / 2f

        val tAspect = templateBox.width / templateBox.height.coerceAtLeast(0.14f)
        val dAspect = drawnBox.width / drawnBox.height.coerceAtLeast(0.14f)
        val aspectRatioError = abs(tAspect - dAspect) / max(tAspect, dAspect).coerceAtLeast(1f)

        val chamferScore = ((1f - (symmetricChamfer / 0.38f)).coerceIn(0f, 1f)) * 100f
        val aspectScore = ((1f - aspectRatioError.coerceIn(0f, 1f)) * 100f)

        return (chamferScore * 0.72f + aspectScore * 0.28f).roundToInt().coerceIn(0, 100)
    }

    private fun buildArabicFeedback(
        spec: HandwritingLetterSpec,
        accepted: Boolean,
        overallScore: Int,
        reason: HandwritingRejectionReason?,
        dotEval: DotEvaluation,
        planResult: PlanEvaluation
    ): String {
        if (accepted) {
            return when {
                overallScore >= 88 -> "مُمْتَازٌ، لَقَدْ كَتَبْتَ الْحَرْفَ بِإِتْقَانٍ!"
                overallScore >= 76 -> "أَحْسَنْتَ! كِتَابَةٌ جَمِيلَةٌ يَا بَطَل!"
                else -> "مُحَاوَلَةٌ جَمِيلَةٌ وَمَقْبُولَةٌ!"
            }
        }

        dotEval.confusedWithChar?.let { sibling ->
            return "انْتَبِهْ يَا بَطَل! هَذَا يُشْبِهُ حَرْفَ ($sibling)، لِنُرَاجِعْ مَوْقِعَ وَعَدَدَ النِّقَاطِ لِحَرْفِ ${spec.letterName}!"
        }

        return when (reason) {
            HandwritingRejectionReason.EMPTY_CANVAS ->
                "ابْدَأْ مِنَ النُّقْطَةِ الْخَضْرَاءِ وَاكْتُبِ الْحَرْفَ!"
            HandwritingRejectionReason.FULL_SCREEN_SCRIBBLE,
            HandwritingRejectionReason.RANDOM_SCRIBBLE ->
                "هَيَّا نُجَرِّبْ مَرَّةً أُخْرَى بِهُدُوءٍ وَعَلَى الْمَسَارِ!"
            HandwritingRejectionReason.REVERSED_DIRECTION ->
                "انْتَبِهْ لِلِاتِّجَاهِ! ابْدَأْ مِنَ النُّقْطَةِ الْخَضْرَاءِ وَاتْبَعِ السَّهْمَ."
            HandwritingRejectionReason.WRONG_STROKE_ORDER ->
                "مُحَاوَلَةٌ جَمِيلَةٌ! لِنَكْتُبْ أَجْزَاءَ الْحَرْفِ بِالتَّرْتِيبِ الصَّحِيحِ."
            HandwritingRejectionReason.MISSING_DOTS ->
                if (planResult.partsComplete) "رَائِعٌ، بَقِيَتِ النُّقْطَةُ!"
                else "جَمِيلٌ! لَا تَنْسَ نِقَاطَ حَرْفِ ${spec.letterName}."
            HandwritingRejectionReason.WRONG_DOTS_OR_POSITION ->
                if (spec.expectedDotCount == 0) "حَرْفُ ${spec.letterName} لَا يَحْتَوِي عَلَى نِقَاطٍ!"
                else "رَائِعٌ، تَأَكَّدْ مِنْ عَدَدِ النِّقَاطِ وَمَكَانِهَا!"
            HandwritingRejectionReason.INCOMPLETE_PARTS ->
                "أَحْسَنْتَ! بَقِيَ جُزْءٌ صَغِيرٌ لِيَكْتَمِلَ حَرْفُ ${spec.letterName}."
            HandwritingRejectionReason.UNRELATED_SHAPE,
            HandwritingRejectionReason.HIGH_DEVIATION,
            null ->
                "مُحَاوَلَةٌ جَمِيلَةٌ! هَيَّا نُجَرِّبْ مَرَّةً أُخْرَى!"
        }
    }

    private fun rejectedResult(
        spec: HandwritingLetterSpec,
        stage: HandwritingStage,
        reason: HandwritingRejectionReason,
        feedback: String,
        retryIndices: List<Int> = emptyList()
    ): HandwritingEvaluationResult {
        return HandwritingEvaluationResult(
            letterId = spec.letterId,
            formType = spec.formType,
            stage = stage,
            isAccepted = false,
            overallScore = 0,
            pathCoverageScore = 0,
            directionScore = 0,
            strokeOrderScore = 0,
            deviationScore = 0,
            proportionShapeScore = 0,
            dotAccuracyScore = 0,
            partsCompletionScore = 0,
            startPointOk = false,
            endPointOk = false,
            directionOk = false,
            orderOk = false,
            partsComplete = false,
            dotsOk = false,
            rejectionReason = reason,
            strokeNeedsRetryIndices = retryIndices,
            feedbackMessageAr = feedback,
            assessment = if (reason == HandwritingRejectionReason.FULL_SCREEN_SCRIBBLE ||
                reason == HandwritingRejectionReason.RANDOM_SCRIBBLE
            ) HandwritingAssessment(listOf(HandwritingIssue(HandwritingIssueKind.SCRIBBLE)), spec.expectedDotCount, 0)
            else null
        )
    }

    // --- Geometry Helpers ---

    private fun mergeAccidentalLifts(strokes: List<DrawnStroke>, targetBodyCount: Int): List<DrawnStroke> {
        if (strokes.size <= targetBodyCount) return strokes
        val result = mutableListOf(strokes.first())
        for (i in 1 until strokes.size) {
            val prev = result.last()
            val curr = strokes[i]
            val gap = dist(prev.points.last(), curr.points.first())
            if (result.size + (strokes.size - i) > targetBodyCount && gap < 0.08f) {
                result[result.lastIndex] = DrawnStroke(prev.points + curr.points)
            } else {
                result.add(curr)
            }
        }
        return result
    }

    private fun countSharpDirectionReversals(points: List<NormalizedPoint>): Int {
        if (points.size < 4) return 0
        val sampled = resamplePolyline(points, 20)
        var reversals = 0
        for (i in 1 until sampled.size - 1) {
            val v1x = sampled[i].x - sampled[i - 1].x
            val v1y = sampled[i].y - sampled[i - 1].y
            val v2x = sampled[i + 1].x - sampled[i].x
            val v2y = sampled[i + 1].y - sampled[i].y
            val l1 = hypot(v1x, v1y)
            val l2 = hypot(v2x, v2y)
            if (l1 > 0.005f && l2 > 0.005f) {
                val cosTheta = ((v1x * v2x) + (v1y * v2y)) / (l1 * l2)
                if (cosTheta < -0.55f) reversals++
            }
        }
        return reversals
    }

    private data class BoundingBox(
        val minX: Float,
        val maxX: Float,
        val minY: Float,
        val maxY: Float
    ) {
        val width: Float get() = (maxX - minX).coerceAtLeast(0f)
        val height: Float get() = (maxY - minY).coerceAtLeast(0f)
        val area: Float get() = width * height
        val centerX: Float get() = (minX + maxX) / 2f
        val centerY: Float get() = (minY + maxY) / 2f
    }

    private fun boundingBox(points: List<NormalizedPoint>): BoundingBox {
        if (points.isEmpty()) return BoundingBox(0f, 0f, 0f, 0f)
        var minX = Float.MAX_VALUE
        var maxX = -Float.MAX_VALUE
        var minY = Float.MAX_VALUE
        var maxY = -Float.MAX_VALUE
        for (p in points) {
            if (p.x < minX) minX = p.x
            if (p.x > maxX) maxX = p.x
            if (p.y < minY) minY = p.y
            if (p.y > maxY) maxY = p.y
        }
        return BoundingBox(minX, maxX, minY, maxY)
    }

    private fun centroid(points: List<NormalizedPoint>): NormalizedPoint {
        if (points.isEmpty()) return NormalizedPoint(0f, 0f)
        val sx = points.sumOf { it.x.toDouble() }.toFloat() / points.size
        val sy = points.sumOf { it.y.toDouble() }.toFloat() / points.size
        return NormalizedPoint(sx, sy)
    }

    private fun polylineLength(points: List<NormalizedPoint>): Float {
        var total = 0f
        for (i in 0 until points.size - 1) {
            total += dist(points[i], points[i + 1])
        }
        return total
    }

    private fun dist(a: NormalizedPoint, b: NormalizedPoint): Float = hypot(a.x - b.x, a.y - b.y)

    fun resamplePolyline(points: List<NormalizedPoint>, count: Int): List<NormalizedPoint> {
        if (points.isEmpty() || count <= 0) return emptyList()
        if (count == 1) return listOf(points.first())
        if (points.size == 1) return List(count) { points.first() }

        val totalLength = polylineLength(points)
        if (totalLength < 1e-5f) return List(count) { points.first() }

        val result = ArrayList<NormalizedPoint>(count)
        result.add(points.first())
        var segment = 1
        var traversed = 0f
        var segmentLength = dist(points[0], points[1])
        for (sample in 1 until count - 1) {
            val target = totalLength * (sample.toFloat() / (count - 1))
            while (segment < points.lastIndex && traversed + segmentLength < target) {
                traversed += segmentLength
                segment++
                segmentLength = dist(points[segment - 1], points[segment])
            }
            val start = points[segment - 1]
            val end = points[segment]
            val fraction = if (segmentLength > 0f) ((target - traversed) / segmentLength).coerceIn(0f, 1f) else 0f
            result.add(NormalizedPoint(
                start.x + fraction * (end.x - start.x),
                start.y + fraction * (end.y - start.y)
            ))
        }
        result.add(points.last())
        return result
    }
}
