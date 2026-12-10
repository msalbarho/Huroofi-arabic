package com.example

import com.example.handwriting.AdvancedHandwritingEngine
import com.example.handwriting.ArabicHandwritingCatalog
import com.example.handwriting.DrawnStroke
import com.example.handwriting.HandwritingCanvasGeometry
import com.example.handwriting.HandwritingGesture
import com.example.handwriting.HandwritingStage
import com.example.handwriting.LetterFormType
import com.example.handwriting.NormalizedPoint
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HandwritingCanvasGeometryTest {
    @Test
    fun canvasCentersPaperAndUsesTheSameScaleForBothAxes() {
        for ((width, height) in listOf(340f to 620f, 760f to 300f, 760f to 980f, 1150f to 680f)) {
            val geometry = HandwritingCanvasGeometry(width, height)
            assertEquals(width / 2, geometry.x(0.5f), 0.001f)
            assertEquals(height / 2, geometry.y(0.5f), 0.001f)
            assertEquals(geometry.x(1f) - geometry.x(0f), geometry.y(1f) - geometry.y(0f), 0.001f)
            assertEquals(0.76f * geometry.side, geometry.scale, 0.001f)
        }
    }

    @Test
    fun catalogBodiesAndDotsStayInsidePaperAndMapBackToTheSameInkAfterResize() {
        val portrait = HandwritingCanvasGeometry(320f, 515f)
        val landscape = HandwritingCanvasGeometry(680f, 305f)
        for (letter in "أبتثجحخدذرزسشصضطظعغفقكلمنهوي") {
            val id = if (letter == 'ه') "هـ" else letter.toString()
            for (form in LetterFormType.entries) {
                val spec = ArabicHandwritingCatalog.getSpec(id, form)
                for (point in spec.strokes.flatMap { it.points } + spec.dots.map { NormalizedPoint(it.x, it.y) }) {
                    val ink = checkNotNull(portrait.pointInPaper(portrait.x(point.x), portrait.y(point.y)))
                    assertEquals(point.x, ink.x, 0.0001f)
                    assertEquals(point.y, ink.y, 0.0001f)
                    val x = landscape.x(ink.x)
                    val y = landscape.y(ink.y)
                    assertTrue(abs(x - 340f) < landscape.side / 2)
                    assertTrue(abs(y - 152.5f) < landscape.side / 2)
                    val resized = checkNotNull(landscape.pointInPaper(x, y))
                    assertEquals(ink.x, resized.x, 0.0001f)
                    assertEquals(ink.y, resized.y, 0.0001f)
                }
            }
        }
        assertNull(landscape.pointInPaper(0f, 152.5f))
        assertNotNull(landscape.pointInPaper(landscape.x(0f), landscape.y(0f)))
    }

    @Test
    fun primaryPointerKeepsItsFinalSampleAndIgnoresOtherFingers() {
        val start = NormalizedPoint(0.2f, 0.3f)
        val middle = NormalizedPoint(0.3f, 0.4f)
        val end = NormalizedPoint(0.3001f, 0.4002f)
        val preview = mutableListOf<NormalizedPoint>()
        val gesture = HandwritingGesture(5, start, preview)
        gesture.move(9, NormalizedPoint(0.9f, 0.9f))
        gesture.move(5, middle)
        assertNull(gesture.release(9, end))
        assertEquals(DrawnStroke(listOf(start, middle, end)), gesture.release(5, end))
        assertTrue(preview.isEmpty())
    }

    @Test
    fun cancelDiscardsThePreviewAndCannotCommitInk() {
        val start = NormalizedPoint(0.2f, 0.3f)
        val end = NormalizedPoint(0.3f, 0.4f)
        val preview = mutableListOf<NormalizedPoint>()
        val gesture = HandwritingGesture(5, start, preview)
        gesture.move(5, end)
        gesture.cancel()
        assertTrue(preview.isEmpty())
        assertNull(gesture.release(5, end))
    }

    @Test
    fun guideConfirmsTheBodyOnlyAfterAMatchingMovement() {
        val spec = ArabicHandwritingCatalog.getSpec("ب")
        val criteria = AdvancedHandwritingEngine.computeAdaptiveCriteria(spec, HandwritingStage.FULL_TRACING)
        val body = spec.strokes.first().points
        val tap = DrawnStroke(listOf(body.first()))
        val reversed = DrawnStroke(body.reversed())
        val correct = DrawnStroke(body)
        assertEquals(0, AdvancedHandwritingEngine.confirmedGuidedBodyPrefix(spec.strokes, listOf(tap), criteria))
        assertEquals(0, AdvancedHandwritingEngine.confirmedGuidedBodyPrefix(spec.strokes, listOf(reversed), criteria))
        assertEquals(1, AdvancedHandwritingEngine.confirmedGuidedBodyPrefix(spec.strokes, listOf(tap, correct), criteria))
    }

    @Test
    fun youngerProfileGroupUsesExistingYoungerCriteriaWithoutRequiringAnExactAge() {
        val spec = ArabicHandwritingCatalog.getSpec("ب")
        val stage = HandwritingStage.FULL_TRACING
        val younger = AdvancedHandwritingEngine.computeAdaptiveCriteria(spec, stage, useYoungerAgeCriteria = true)
        val baseline = AdvancedHandwritingEngine.computeAdaptiveCriteria(spec, stage)
        assertEquals(AdvancedHandwritingEngine.computeAdaptiveCriteria(spec, stage, childAge = 4), younger)
        assertTrue(younger.toleranceRadius > baseline.toleranceRadius)
    }
}
