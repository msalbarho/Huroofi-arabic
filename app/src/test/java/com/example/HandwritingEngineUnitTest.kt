package com.example

import com.example.handwriting.AdvancedHandwritingEngine
import com.example.handwriting.ArabicHandwritingCatalog
import com.example.handwriting.DrawnStroke
import com.example.handwriting.HandwritingLetterSpec
import com.example.handwriting.HandwritingRejectionReason
import com.example.handwriting.HandwritingStage
import com.example.handwriting.LetterFormType
import com.example.handwriting.NormalizedPoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.sin

class HandwritingEngineUnitTest {

    private fun canonicalStrokesFor(spec: HandwritingLetterSpec): List<DrawnStroke> {
        return spec.strokes.map { guide ->
            if (guide.isDotStroke) {
                DrawnStroke(listOf(guide.points.first()))
            } else {
                val resampled = AdvancedHandwritingEngine.resamplePolyline(guide.points, 20)
                DrawnStroke(resampled)
            }
        }
    }

    @Test
    fun all28Letters_passAcrossGuidedPartialAndFreeWritingStages() {
        val letters = ArabicHandwritingCatalog.allLettersInOrder
        assertEquals(28, letters.size)

        // Verify non-connecting letters rule
        val nonConnectors = setOf("أ", "د", "ذ", "ر", "ز", "و")
        letters.forEach { spec ->
            assertEquals(spec.letterId !in nonConnectors, spec.connectsAfter)
            val drawn = canonicalStrokesFor(spec)

            listOf(
                HandwritingStage.FULL_TRACING,
                HandwritingStage.PARTIAL_ASSISTANCE,
                HandwritingStage.FREE_WRITING
            ).forEach { stage ->
                val result = AdvancedHandwritingEngine.evaluate(spec, drawn, stage)
                assertTrue(
                    "Letter ${spec.letterId} failed at $stage: reason=${result.rejectionReason}, score=${result.overallScore}, msg=${result.feedbackMessageAr}",
                    result.isAccepted
                )
            }
        }
    }

    @Test
    fun slightChildDeviations_andShiftedScaledFreeWriting_areAccepted() {
        val baaSpec = ArabicHandwritingCatalog.getSpec("ب")
        val bodyPoints = AdvancedHandwritingEngine.resamplePolyline(baaSpec.bodyStrokes.first().points, 20)

        // Add subtle organic child wobble (+0.025f offset & small sine jitter)
        val childBody = DrawnStroke(
            bodyPoints.mapIndexed { idx, p ->
                NormalizedPoint(
                    (p.x + 0.025f).coerceIn(0f, 1f),
                    (p.y + sin(idx * 0.6f) * 0.022f).coerceIn(0f, 1f)
                )
            }
        )
        val childDot = DrawnStroke(listOf(NormalizedPoint(0.52f, 0.88f)))

        val partialResult = AdvancedHandwritingEngine.evaluate(
            spec = baaSpec,
            drawnStrokes = listOf(childBody, childDot),
            stage = HandwritingStage.PARTIAL_ASSISTANCE,
            childAge = 5
        )
        assertTrue("Small child deviation should pass (${partialResult.overallScore})", partialResult.isAccepted)

        // Free writing shifted into top-left quadrant & scaled down cleanly
        val freeBody = DrawnStroke(
            bodyPoints.map { p ->
                NormalizedPoint(0.10f + p.x * 0.45f, 0.08f + p.y * 0.45f)
            }
        )
        val freeDot = DrawnStroke(
            listOf(NormalizedPoint(0.10f + 0.50f * 0.45f, 0.08f + 0.86f * 0.45f))
        )
        val freeResult = AdvancedHandwritingEngine.evaluate(
            spec = baaSpec,
            drawnStrokes = listOf(freeBody, freeDot),
            stage = HandwritingStage.FREE_WRITING
        )
        assertTrue(
            "Free writing scaled & shifted cleanly should pass: ${freeResult.rejectionReason} score=${freeResult.overallScore}",
            freeResult.isAccepted
        )
    }

    @Test
    fun randomScribble_andFullScreenScribble_areRejected() {
        val spec = ArabicHandwritingCatalog.getSpec("ب")

        // Random zig-zag scribble back and forth
        val zigZag = DrawnStroke(
            (0..24).map { i ->
                NormalizedPoint(
                    x = if (i % 2 == 0) 0.15f else 0.85f,
                    y = 0.15f + (i / 24f) * 0.70f
                )
            }
        )
        val randomRes = AdvancedHandwritingEngine.evaluate(spec, listOf(zigZag), HandwritingStage.FULL_TRACING)
        assertFalse(randomRes.isAccepted)
        assertTrue(
            "Expected RANDOM_SCRIBBLE or FULL_SCREEN_SCRIBBLE, got ${randomRes.rejectionReason}",
            randomRes.rejectionReason == HandwritingRejectionReason.RANDOM_SCRIBBLE ||
                randomRes.rejectionReason == HandwritingRejectionReason.FULL_SCREEN_SCRIBBLE
        )

        // Full screen huge scribble covering > 75% canvas
        val fullScreen = DrawnStroke(
            listOf(
                NormalizedPoint(0.02f, 0.02f),
                NormalizedPoint(0.98f, 0.05f),
                NormalizedPoint(0.95f, 0.96f),
                NormalizedPoint(0.04f, 0.92f),
                NormalizedPoint(0.90f, 0.40f),
                NormalizedPoint(0.10f, 0.50f)
            )
        )
        val fullRes = AdvancedHandwritingEngine.evaluate(spec, listOf(fullScreen), HandwritingStage.FULL_TRACING)
        assertFalse(fullRes.isAccepted)
        assertEquals(HandwritingRejectionReason.FULL_SCREEN_SCRIBBLE, fullRes.rejectionReason)
    }

    @Test
    fun reversedDirectionStrokes_areRejectedEvenWhenOnPath() {
        // Baa traced Left-to-Right instead of Right-to-Left
        val baaSpec = ArabicHandwritingCatalog.getSpec("ب")
        val reversedBody = DrawnStroke(
            AdvancedHandwritingEngine.resamplePolyline(baaSpec.bodyStrokes.first().points, 20).reversed()
        )
        val dot = DrawnStroke(listOf(NormalizedPoint(0.50f, 0.86f)))
        val baaRes = AdvancedHandwritingEngine.evaluate(baaSpec, listOf(reversedBody, dot), HandwritingStage.FULL_TRACING)
        assertFalse("Reversed Baa must be rejected", baaRes.isAccepted)
        assertFalse(baaRes.directionOk)
        assertEquals(HandwritingRejectionReason.REVERSED_DIRECTION, baaRes.rejectionReason)

        // Alif traced Bottom-to-Top instead of Top-to-Bottom
        val alifSpec = ArabicHandwritingCatalog.getSpec("أ")
        val reversedAlif = DrawnStroke(
            AdvancedHandwritingEngine.resamplePolyline(alifSpec.bodyStrokes[0].points, 20).reversed()
        )
        val hamza = DrawnStroke(AdvancedHandwritingEngine.resamplePolyline(alifSpec.bodyStrokes[1].points, 20))
        val alifRes = AdvancedHandwritingEngine.evaluate(alifSpec, listOf(reversedAlif, hamza), HandwritingStage.FULL_TRACING)
        assertFalse("Bottom-to-top Alif must be rejected", alifRes.isAccepted)
        assertEquals(HandwritingRejectionReason.REVERSED_DIRECTION, alifRes.rejectionReason)
    }

    @Test
    fun incompleteParts_andWrongStrokeOrder_areRejected() {
        // Incomplete Alif (Alif stick without Hamza)
        val alifSpec = ArabicHandwritingCatalog.getSpec("أ")
        val onlyStick = DrawnStroke(AdvancedHandwritingEngine.resamplePolyline(alifSpec.bodyStrokes[0].points, 20))
        val incRes = AdvancedHandwritingEngine.evaluate(alifSpec, listOf(onlyStick), HandwritingStage.FULL_TRACING)
        assertFalse(incRes.isAccepted)
        assertFalse(incRes.partsComplete)
        assertEquals(HandwritingRejectionReason.INCOMPLETE_PARTS, incRes.rejectionReason)
        assertTrue(incRes.strokeNeedsRetryIndices.contains(1))

        // Kaaf written in unsupported reversed order (inner mark drawn before outer frame)
        val kaafSpec = ArabicHandwritingCatalog.getSpec("ك")
        val frame = DrawnStroke(AdvancedHandwritingEngine.resamplePolyline(kaafSpec.bodyStrokes[0].points, 20))
        val innerMark = DrawnStroke(AdvancedHandwritingEngine.resamplePolyline(kaafSpec.bodyStrokes[1].points, 20))
        val orderRes = AdvancedHandwritingEngine.evaluate(kaafSpec, listOf(innerMark, frame), HandwritingStage.FULL_TRACING)
        assertFalse("Reversed Kaaf stroke order must be caught", orderRes.isAccepted)
        assertFalse(orderRes.orderOk)
        assertEquals(HandwritingRejectionReason.WRONG_STROKE_ORDER, orderRes.rejectionReason)
    }

    @Test
    fun alternativeStrokePlans_areAccepted() {
        // 1. Alif: Hamza before Alif
        val alifSpec = ArabicHandwritingCatalog.getSpec("أ")
        val stick = DrawnStroke(AdvancedHandwritingEngine.resamplePolyline(alifSpec.bodyStrokes[0].points, 20))
        val hamza = DrawnStroke(AdvancedHandwritingEngine.resamplePolyline(alifSpec.bodyStrokes[1].points, 20))
        val alifAlt = AdvancedHandwritingEngine.evaluate(alifSpec, listOf(hamza, stick), HandwritingStage.FULL_TRACING)
        assertTrue("Hamza-first alternative plan for أ should be accepted", alifAlt.isAccepted)

        // 2. Taa (emphatic ط): Vertical stem before loop
        val taaEmph = ArabicHandwritingCatalog.getSpec("ط")
        val loop = DrawnStroke(AdvancedHandwritingEngine.resamplePolyline(taaEmph.bodyStrokes[0].points, 20))
        val stem = DrawnStroke(AdvancedHandwritingEngine.resamplePolyline(taaEmph.bodyStrokes[1].points, 20))
        val taaAlt = AdvancedHandwritingEngine.evaluate(taaEmph, listOf(stem, loop), HandwritingStage.FULL_TRACING)
        assertTrue("Stem-first alternative plan for ط should be accepted", taaAlt.isAccepted)

        // 3. Baa: Dot placed before bowl
        val baaSpec = ArabicHandwritingCatalog.getSpec("ب")
        val baaDot = DrawnStroke(listOf(NormalizedPoint(0.50f, 0.86f)))
        val baaBowl = DrawnStroke(AdvancedHandwritingEngine.resamplePolyline(baaSpec.bodyStrokes[0].points, 20))
        val baaAlt = AdvancedHandwritingEngine.evaluate(baaSpec, listOf(baaDot, baaBowl), HandwritingStage.FULL_TRACING)
        assertTrue("Dot-first alternative plan for ب should be accepted", baaAlt.isAccepted)
    }

    @Test
    fun missingExtraAndMisplacedDots_areRejected() {
        val taaSpec = ArabicHandwritingCatalog.getSpec("ت")
        val bowl = DrawnStroke(AdvancedHandwritingEngine.resamplePolyline(taaSpec.bodyStrokes[0].points, 20))

        // Missing dots (only 1 dot instead of 2)
        val oneDot = DrawnStroke(listOf(NormalizedPoint(0.43f, 0.34f)))
        val missingRes = AdvancedHandwritingEngine.evaluate(taaSpec, listOf(bowl, oneDot), HandwritingStage.FULL_TRACING)
        assertFalse(missingRes.isAccepted)
        assertFalse(missingRes.dotsOk)
        assertEquals(HandwritingRejectionReason.MISSING_DOTS, missingRes.rejectionReason)

        // Misplaced dot for Baa (drawn above instead of below)
        val baaSpec = ArabicHandwritingCatalog.getSpec("ب")
        val baaBowl = DrawnStroke(AdvancedHandwritingEngine.resamplePolyline(baaSpec.bodyStrokes[0].points, 20))
        val dotAbove = DrawnStroke(listOf(NormalizedPoint(0.50f, 0.30f)))
        val misplacedRes = AdvancedHandwritingEngine.evaluate(baaSpec, listOf(baaBowl, dotAbove), HandwritingStage.FULL_TRACING)
        assertFalse("Dot above for ب must be rejected", misplacedRes.isAccepted)
        assertFalse(misplacedRes.dotsOk)

        // Extra dot on Ha (should have 0 dots)
        val haSpec = ArabicHandwritingCatalog.getSpec("ح")
        val haBody = DrawnStroke(AdvancedHandwritingEngine.resamplePolyline(haSpec.bodyStrokes[0].points, 20))
        val extraDot = DrawnStroke(listOf(NormalizedPoint(0.50f, 0.16f)))
        val extraRes = AdvancedHandwritingEngine.evaluate(haSpec, listOf(haBody, extraDot), HandwritingStage.FULL_TRACING)
        assertFalse("Extra dot on ح must be rejected", extraRes.isAccepted)
        assertEquals(HandwritingRejectionReason.WRONG_DOTS_OR_POSITION, extraRes.rejectionReason)
    }

    @Test
    fun allNineSimilarLetterConfusionGroups_discriminateCorrectly() {
        // Pairs of (targetChar, wrongSiblingCharWhoseDotsAreUsed)
        val confusionCases = listOf(
            "ب" to "ت", // 1 below vs 2 above
            "ت" to "ث", // 2 above vs 3 above
            "ج" to "خ", // 1 inside vs 1 above
            "ح" to "ج", // 0 vs 1 inside
            "د" to "ذ", // 0 vs 1 above
            "ر" to "ز", // 0 vs 1 above
            "س" to "ش", // 0 vs 3 above
            "ص" to "ض", // 0 vs 1 above
            "ط" to "ظ", // 0 vs 1 above
            "ع" to "غ", // 0 vs 1 above
            "ف" to "ق"  // 1 above vs 2 above
        )

        confusionCases.forEach { (targetChar, siblingChar) ->
            val targetSpec = ArabicHandwritingCatalog.getSpec(targetChar)
            val siblingSpec = ArabicHandwritingCatalog.getSpec(siblingChar)

            val targetBody = targetSpec.bodyStrokes.map {
                DrawnStroke(AdvancedHandwritingEngine.resamplePolyline(it.points, 20))
            }
            val siblingDots = siblingSpec.dots.map { d ->
                DrawnStroke(listOf(NormalizedPoint(d.x, d.y)))
            }

            val result = AdvancedHandwritingEngine.evaluate(
                spec = targetSpec,
                drawnStrokes = targetBody + siblingDots,
                stage = HandwritingStage.FULL_TRACING
            )
            assertFalse(
                "Target $targetChar with dots of $siblingChar MUST be rejected",
                result.isAccepted
            )
            assertFalse("dotsOk must be false for $targetChar vs $siblingChar", result.dotsOk)
            assertNotNull(
                "Confusion should be identified for $targetChar vs $siblingChar",
                result.detectedSimilarConfusion
            )
        }
    }

    @Test
    fun adaptiveCriteria_adaptsAcrossAgeDifficultyStageAndPreviousMistakes() {
        val easySpec = ArabicHandwritingCatalog.getSpec("أ")
        val hardSpec = ArabicHandwritingCatalog.getSpec("ش")

        val age6Full = AdvancedHandwritingEngine.computeAdaptiveCriteria(easySpec, HandwritingStage.FULL_TRACING, childAge = 6, previousMistakes = 0)
        val age5AfterMistakes = AdvancedHandwritingEngine.computeAdaptiveCriteria(hardSpec, HandwritingStage.PARTIAL_ASSISTANCE, childAge = 5, previousMistakes = 3)
        val freeWriting = AdvancedHandwritingEngine.computeAdaptiveCriteria(hardSpec, HandwritingStage.FREE_WRITING, childAge = 6, previousMistakes = 0)

        assertTrue(age5AfterMistakes.toleranceRadius > age6Full.toleranceRadius)
        assertTrue(age5AfterMistakes.minOverallPassScore < age6Full.minOverallPassScore)
        assertTrue(freeWriting.minCoverageRatio < age6Full.minCoverageRatio)
        assertFalse(freeWriting.enforceStrokeOrder)
    }
}
