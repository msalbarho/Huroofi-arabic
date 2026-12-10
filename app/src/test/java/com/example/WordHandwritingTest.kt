package com.example

import com.example.handwriting.*
import java.io.File
import org.junit.Assert.*
import org.junit.Test
import kotlin.math.hypot

class WordHandwritingTest {
    private val models by lazy {
        sequenceOf(File("app/src/main/assets/word_writing_models.tsv"), File("src/main/assets/word_writing_models.tsv"))
            .first { it.isFile }.readLines().map(WordWritingModel::parse)
    }

    @Test
    fun all24WordsUseProductionOutlinesAndTheirTeachingPlansCanBePractised() {
        assertEquals(24, models.map { it.id }.toSet().size)
        assertEquals(setOf(1, 2, 3, 4), models.map { it.level }.toSet())
        models.forEach { word ->
            assertTrue(word.id, word.outline.startsWith("M"))
            assertTrue(word.id, word.strokes.isNotEmpty())
            val guided = WordHandwriting.evaluate(word, sample(word), free = false)
            val free = WordHandwriting.evaluate(word, sample(word), free = true)
            assertTrue("${word.id} guided: $guided", guided.passed)
            assertTrue("${word.id} free: $free", free.passed)
            assertEquals(word.orderedGuide, free.eligibleForIndependentCredit)
        }
    }

    @Test
    fun dotCountAndPlacementAreRequiredAndDotOrderCanVary() {
        val word = model("w_sun")
        val paths = sample(word)
        val dots = word.strokes.count { it.mark == WordMark.DOT }
        val bodies = paths.dropLast(dots)
        assertEquals(HandwritingIssueKind.MISSING_DOT,
            WordHandwriting.evaluate(word, paths.dropLast(1), false).issue?.kind)
        assertEquals(HandwritingIssueKind.EXTRA_DOT,
            WordHandwriting.evaluate(word, paths + paths.last(), false).issue?.kind)
        assertTrue(WordHandwriting.evaluate(word, bodies + paths.takeLast(dots).reversed(), false).passed)
    }

    @Test
    fun missingLetterAndReversedOrderDoNotPass() {
        val word = model("w_bear")
        val paths = sample(word)
        assertFalse(WordHandwriting.evaluate(word, paths.drop(1), true).passed)
        assertEquals(HandwritingIssueKind.WRONG_ORDER,
            WordHandwriting.evaluate(word, paths.take(2).reversed() + paths.drop(2), false).issue?.kind)
    }

    @Test
    fun aBridgeCannotJoinDisconnectedLetters() {
        val word = model("w_bear")
        val paths = sample(word)
        val bridge = listOf(DrawnStroke(paths[0].points + paths[1].points)) + paths.drop(2)
        assertEquals(HandwritingIssueKind.EXTRA_JOIN,
            WordHandwriting.evaluate(word, bridge, false).issue?.kind)
    }

    @Test
    fun omittingRequiredJoinIsDetectedInAnOtherwiseCompleteWord() {
        val word = models.filter { it.orderedGuide }.maxBy { word ->
            word.strokes.filter { it.mark == WordMark.JOIN }
                .maxOfOrNull { gap(it) } ?: 0f
        }
        val join = word.strokes.filter { it.mark == WordMark.JOIN }.maxBy(::gap)
        val broken = sample(word.copy(strokes = word.strokes.filter { it !== join }))
        assertEquals(word.id, HandwritingIssueKind.MISSING_JOIN,
            WordHandwriting.evaluate(word, broken, false).issue?.kind)
    }

    @Test
    fun naturalVariationAndSmallLiftsAreAcceptedWhileScribblesAreRejected() {
        val word = model("w_dates")
        val paths = sample(word)
        val shifted = paths.map { stroke ->
            DrawnStroke(stroke.points.map { NormalizedPoint(it.x + .018f, it.y - .011f) })
        }
        assertTrue(WordHandwriting.evaluate(word, shifted, true).passed)
        val first = AdvancedHandwritingEngine.resamplePolyline(paths.first().points, 56)
        val lifted = listOf(DrawnStroke(first.take(28)), DrawnStroke(first.drop(28))) + paths.drop(1)
        assertTrue(WordHandwriting.evaluate(word, lifted, false).passed)
        val scribble = DrawnStroke(List(19) { i -> NormalizedPoint(if (i % 2 == 0) .05f else 1.2f, i * .047f) })
        assertFalse(WordHandwriting.evaluate(word, listOf(scribble), true).passed)
    }

    @Test
    fun dictationRequiresLocalPromptHiddenAnswerAndQualifiedOrder() {
        val word = model("w_bear")
        val result = WordHandwriting.evaluate(word, sample(word), true)
        assertTrue(WordHandwriting.canCreditDictation(true, false, result))
        assertFalse(WordHandwriting.canCreditDictation(true, true, result))
        assertFalse(WordHandwriting.canCreditDictation(false, false, result))
        assertFalse(WordHandwriting.canCreditDictation(true, false, result.copy(orderAssessed = false)))
    }

    @Test
    fun widePaperAndSavedInkRoundTripAcrossFourWindowShapes() {
        val word = model("w_pear")
        val original = sample(word)
        assertEquals(original, restoreHandwritingInk(packHandwritingInk(original)))
        for ((width, height) in listOf(360f to 430f, 720f to 230f, 760f to 720f, 1040f to 510f)) {
            val paper = HandwritingCanvasGeometry(width, height, word.aspect)
            original.flatMap { it.points }.forEach { p ->
                val restored = paper.pointInPaper(paper.x(p.x), paper.y(p.y))!!
                assertTrue(hypot(restored.x - p.x, restored.y - p.y) < .0001f)
            }
            assertEquals(paper.x(1f) - paper.x(0f), paper.y(1f) - paper.y(0f), .001f)
        }
    }

    private fun model(id: String) = models.first { it.id == id }

    private fun gap(stroke: WordStroke): Float = stroke.points.run {
        hypot(first().x - last().x, first().y - last().y)
    }

    private fun sample(word: WordWritingModel): List<DrawnStroke> {
        val traces = mutableListOf<DrawnStroke>()
        var attached = false
        for (stroke in word.strokes) {
            if (stroke.mark == WordMark.JOIN || attached) {
                traces[traces.lastIndex] = DrawnStroke(traces.last().points + stroke.points)
            } else traces += DrawnStroke(stroke.points)
            attached = stroke.mark == WordMark.JOIN
        }
        return traces
    }
}
