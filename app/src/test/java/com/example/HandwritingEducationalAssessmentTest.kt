package com.example

import com.example.handwriting.AdvancedHandwritingEngine
import com.example.handwriting.ArabicHandwritingCatalog
import com.example.handwriting.DrawnStroke
import com.example.handwriting.HandwritingFeedback
import com.example.handwriting.HandwritingIssueKind
import com.example.handwriting.HandwritingLetterSpec
import com.example.handwriting.HandwritingStage
import com.example.handwriting.LetterFormType
import com.example.handwriting.NormalizedPoint
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HandwritingEducationalAssessmentTest {
    @Test
    fun freeSuccessDistinguishesIndependentPracticeFromAssistance() {
        val spec = spec("ب")
        val result = evaluate(spec, ink(spec), HandwritingStage.FREE_WRITING)
        assertTrue(result.isAccepted)
        assertTrue(HandwritingFeedback.message(result, 0).contains("بِنَفْسِكَ"))
        assertTrue(HandwritingFeedback.message(result, 1).contains("بِمُسَاعَدَةٍ"))
    }

    @Test
    fun omittedExtraRepeatedAndDisplacedDotsAreSeparate() {
        val spec = spec("ت")
        val correct = ink(spec)
        expect(spec, correct.dropLast(1), HandwritingIssueKind.MISSING_DOT)
        expect(spec, correct + correct.last(), HandwritingIssueKind.EXTRA_DOT)
        expect(spec, listOf(correct[0], correct[1], correct[1]), HandwritingIssueKind.REPEATED_DOT)
        expect(spec, correct.dropLast(1) + DrawnStroke(listOf(NormalizedPoint(0.9f, 0.91f))),
            HandwritingIssueKind.MISPLACED_DOT)
    }

    @Test
    fun missingHamzaAndJoinRemainRequired() {
        val spec = spec("أ", LetterFormType.FINAL)
        val correct = ink(spec)
        assertTrue(evaluate(spec, correct).isAccepted)
        expect(spec, correct.dropLast(1), HandwritingIssueKind.MISSING_HAMZA)
        expect(spec, correct.filterIndexed { index, _ -> index != 1 }, HandwritingIssueKind.MISSING_JOIN)
    }

    @Test
    fun crossedShortcutCannotReplaceClosedLoop() {
        val spec = spec("هـ")
        val points = spec.strokes.single().points
        val meetingPoint = NormalizedPoint(0.47f, 0.80f)
        val first = points.indexOf(meetingPoint)
        val last = points.lastIndexOf(meetingPoint)
        assertTrue(first >= 0 && last > first)
        val missingInnerLoop = points.take(first + 1) + points.drop(last + 1)
        expect(spec, listOf(DrawnStroke(missingInnerLoop)), HandwritingIssueKind.OPEN_LOOP)
    }

    @Test
    fun reversedShortenedAndScatteredInkAreRejected() {
        val spec = spec("ب")
        val correct = ink(spec)
        val body = correct.first().points
        assertFalse(evaluate(spec, listOf(DrawnStroke(body.reversed()), correct.last())).isAccepted)
        assertFalse(evaluate(spec, listOf(DrawnStroke(body.take(body.size / 2)), correct.last())).isAccepted)
        val scribble = List(10) { i -> NormalizedPoint(if (i % 2 == 0) 0.05f else 0.95f, i * 0.1f) }
        assertFalse(evaluate(spec, listOf(DrawnStroke(scribble))).isAccepted)
    }

    @Test
    fun alternativePlanAndSmallNaturalLiftPass() {
        val alif = spec("أ")
        val alternate = alif.alternativeStrokePlans.first().map { DrawnStroke(it.points) }
        assertTrue(evaluate(alif, alternate).isAccepted)
        val baa = spec("ب")
        val body = AdvancedHandwritingEngine.resamplePolyline(baa.bodyStrokes.single().points, 48)
            .map { NormalizedPoint(it.x + 0.009f, it.y - 0.008f) }
        val lifted = listOf(DrawnStroke(body.take(24)), DrawnStroke(body.drop(24)), ink(baa).last())
        assertTrue(evaluate(baa, lifted).isAccepted)
    }

    private fun expect(spec: HandwritingLetterSpec, strokes: List<DrawnStroke>, issue: HandwritingIssueKind) {
        val result = evaluate(spec, strokes)
        assertFalse(result.isAccepted)
        val detected = result.assessment?.issues?.map { it.kind }.orEmpty()
        assertTrue("Expected $issue, got $detected", issue in detected)
    }

    private fun spec(char: String, form: LetterFormType = LetterFormType.ISOLATED) =
        ArabicHandwritingCatalog.getSpec(char, form)

    private fun ink(spec: HandwritingLetterSpec) = spec.strokes.map { DrawnStroke(it.points) }

    private fun evaluate(
        spec: HandwritingLetterSpec,
        strokes: List<DrawnStroke>,
        stage: HandwritingStage = HandwritingStage.FULL_TRACING
    ) = AdvancedHandwritingEngine.evaluate(
        spec, strokes, stage,
        requireOrderedCompletion = stage != HandwritingStage.FREE_WRITING,
        requireDistinctDots = true,
        assessEducationalFeatures = true
    )
}
