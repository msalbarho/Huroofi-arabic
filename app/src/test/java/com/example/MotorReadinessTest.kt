package com.example

import com.example.handwriting.*
import kotlin.math.hypot
import org.junit.Assert.*
import org.junit.Test

class MotorReadinessTest {
    private val exercises = MotorReadiness.exercises

    @Test
    fun everyGroupHasFourUniqueValidCoursesWithDirectionAndBounds() {
        assertEquals(36, exercises.map { it.id }.toSet().size)
        assertEquals(9, exercises.groupBy { it.group }.size)
        for ((_, group) in exercises.groupBy { it.group }) {
            assertEquals(listOf(1, 2, 3, 4), group.map { it.level })
        }
        for (exercise in exercises) {
            assertTrue(exercise.id, exercise.movements.isNotEmpty())
            assertTrue(exercise.id, exercise.movements.all { movement ->
                movement.points.all { it.x in .08f.. .92f && it.y in .08f.. .92f } &&
                    if (movement.dot) movement.points.size == 1
                    else movement.points.size >= 2 &&
                        (movement.closes == (movement.points.first() == movement.points.last()))
            })
            if (exercise.group == MotorGroup.VERTICAL) assertTrue(exercise.movements.all { it.points.first().y < it.points.last().y })
            if (exercise.group == MotorGroup.HORIZONTAL) assertTrue(exercise.movements.all { it.points.first().x > it.points.last().x })
        }
    }

    @Test
    fun canonicalAndNaturallyOffsetInkPassInAll36Exercises() {
        for (exercise in exercises) {
            val reference = modelInk(exercise)
            val variation = reference.map { stroke ->
                DrawnStroke(stroke.points.map { NormalizedPoint(it.x + .017f, it.y - .012f) })
            }
            val normal = MotorAssessmentEngine.evaluate(exercise, reference)
            val shifted = MotorAssessmentEngine.evaluate(exercise, variation)
            assertTrue("${exercise.id}: $normal", normal.passed)
            assertTrue("${exercise.id}: $shifted", shifted.passed)
        }
    }

    @Test
    fun omissionReversalTapsAndScribblesAreRejectedInEveryExercise() {
        val scribble = DrawnStroke(List(17) { NormalizedPoint(if (it % 2 == 0) .09f else .91f, .10f + it * .047f) })
        for (exercise in exercises) {
            val path = modelInk(exercise)
            val first = path.first().points
            val truncated = DrawnStroke(AdvancedHandwritingEngine.resamplePolyline(first, 40).take(20))
            assertFalse(exercise.id, MotorAssessmentEngine.evaluate(exercise, listOf(truncated) + path.drop(1)).passed)
            assertFalse(exercise.id, MotorAssessmentEngine.evaluate(exercise, listOf(DrawnStroke(first.reversed())) + path.drop(1)).passed)
            assertFalse(exercise.id, MotorAssessmentEngine.evaluate(exercise, listOf(DrawnStroke(listOf(first.first())))).passed)
            assertFalse(exercise.id, MotorAssessmentEngine.evaluate(exercise, listOf(scribble)).passed)
        }
    }

    @Test
    fun naturalLiftIsAllowedButRequiredSeparationClosureAndDotsAreChecked() {
        val line = exercises.first { it.group == MotorGroup.HORIZONTAL && it.level == 2 }
        val samples = AdvancedHandwritingEngine.resamplePolyline(line.movements.first().points, 50)
        val lifted = listOf(DrawnStroke(samples.take(25)), DrawnStroke(samples.drop(25)))
        assertTrue(MotorAssessmentEngine.evaluate(line, lifted).passed)
        val separated = exercises.first { it.group == MotorGroup.JOINS_AND_DOTS && it.level == 2 }
        val flattened = DrawnStroke(separated.movements.flatMap { it.points })
        assertFalse(MotorAssessmentEngine.evaluate(separated, listOf(flattened)).passed)
        val circle = exercises.first { it.group == MotorGroup.CIRCLES }
        assertEquals(MotorIssue.CLOSURE, MotorAssessmentEngine.evaluate(circle,
            listOf(DrawnStroke(circle.movements.single().points.dropLast(6)))).issue)
        val dots = exercises.last()
        val correct = modelInk(dots)
        assertEquals(MotorIssue.DOT, MotorAssessmentEngine.evaluate(dots, correct.dropLast(1)).issue)
        assertEquals(MotorIssue.DOT, MotorAssessmentEngine.evaluate(dots, correct.dropLast(1) + correct[1]).issue)
        assertTrue(MotorAssessmentEngine.evaluate(dots, listOf(correct[0], correct[2], correct[1])).passed)
    }

    @Test
    fun independentSuccessAndAdaptiveRecommendationsRemainSeparate() {
        assertTrue(MotorReadiness.independent(HandwritingStage.FREE_WRITING, usedHelp = false, success = true))
        assertFalse(MotorReadiness.independent(HandwritingStage.FREE_WRITING, usedHelp = true, success = true))
        assertFalse(MotorReadiness.independent(HandwritingStage.FREE_WRITING, usedHelp = false, success = false))
        assertFalse(MotorReadiness.independent(HandwritingStage.FULL_TRACING, usedHelp = false, success = true))
        val group = MotorGroup.VERTICAL
        val first = MotorReadiness.suggestedLevel(group, emptySet())
        assertEquals(1, first.level)
        assertEquals(2, MotorReadiness.suggestedLevel(group, setOf(first.id)).level)
        val initial = MotorReadiness.supportAfter(0, false)
        val repeated = MotorReadiness.supportAfter(3, false)
        assertTrue(repeated.extraTolerance > initial.extraTolerance && repeated.emphasizeStart)
        assertTrue(repeated.suggestReplay && repeated.suggestEasier)
        assertTrue(MotorReadiness.supportAfter(999, true).extraTolerance <= .0331f)
    }

    @Test
    fun paperGeometryAndSavedInkWorkAtFourWindowSizes() {
        val samples = exercises.flatMap(::modelInk)
        assertEquals(samples, restoreHandwritingInk(packHandwritingInk(samples)))
        for ((width, height) in listOf(335f to 470f, 740f to 245f, 740f to 800f, 1080f to 570f)) {
            val paper = HandwritingCanvasGeometry(width, height)
            for (stroke in samples) for (point in stroke.points) {
                val restored = paper.pointInPaper(paper.x(point.x), paper.y(point.y))!!
                assertTrue(hypot(restored.x - point.x, restored.y - point.y) < .0001f)
            }
            assertEquals(paper.x(1f) - paper.x(0f), paper.y(1f) - paper.y(0f), .001f)
        }
    }

    private fun modelInk(exercise: MotorExercise) = exercise.movements.map { DrawnStroke(it.points) }
}
