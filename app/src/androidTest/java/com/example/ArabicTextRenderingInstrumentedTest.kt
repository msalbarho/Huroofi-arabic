package com.example

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import com.example.ui.components.arabicDisplayTextStyle
import com.example.ui.components.displayGraphemeCount
import com.example.ui.components.highlightedArabicWord
import com.example.ui.components.measureArabicExampleWord
import com.example.data.model.ArabicCurriculum
import com.example.ui.theme.Typography
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@SdkSuppress(minSdkVersion = 26)
class ArabicTextRenderingInstrumentedTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun colorSpanPreservesInkAndDrawsTheTargetInRed() {
        val word = "بَطَّة"
        assertEquals(3, displayGraphemeCount(word))
        assertEquals(4, displayGraphemeCount("👩‍👧 ٢:"))
        compose.setContent {
            MaterialTheme(typography = Typography) {
                Column {
                    for ((tag, text) in listOf(
                        "plain" to AnnotatedString(word),
                        "accent" to highlightedArabicWord(word, "ط", Color.Red)
                    )) {
                        Text(
                            text = text,
                            modifier = Modifier.fillMaxWidth().background(Color.White).testTag(tag),
                            style = arabicDisplayTextStyle(),
                            fontSize = 58.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.Black,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        val plain = compose.onNodeWithTag("plain").captureToImage()
        val accent = compose.onNodeWithTag("accent").captureToImage()
        assertEquals(plain.width, accent.width)
        assertEquals(plain.height, accent.height)
        val plainPixels = plain.toPixelMap()
        val accentPixels = accent.toPixelMap()
        var ink = 0
        var changedInk = 0
        var red = 0
        for (y in 0 until plain.height) {
            for (x in 0 until plain.width) {
                val baseInk = plainPixels[x, y].blue < 0.5f
                val color = accentPixels[x, y]
                val accentInk = color.blue < 0.5f
                if (baseInk || accentInk) ink++
                if (baseInk != accentInk) changedInk++
                if (color.red > 0.9f && color.blue < 0.2f) red++
            }
        }
        assertTrue(red > 0)
        assertTrue("Accent changed the shape of the word", ink > 0 && changedInk < ink * 0.03f)
    }

    @Test
    fun largeFathaDammaAndSukunFitInsideTheTextBounds() {
        val samples = listOf("غ", "غَ", "غُ", "غْ", "أَ", "أُ", "إِ", "بَّ", "بُّ", "بِّ", "بً", "بٌ", "بٍ")
        compose.setContent {
            MaterialTheme(typography = Typography) {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for ((index, sample) in samples.withIndex()) {
                        Text(
                            text = sample,
                            modifier = Modifier.background(Color.White).testTag("sample_$index"),
                            style = arabicDisplayTextStyle(),
                            fontSize = 58.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }
                }
            }
        }
        val bare = inkRows(compose.onNodeWithTag("sample_0").captureToImage())
        for (index in 1 until samples.size) {
            val bitmap = compose.onNodeWithTag("sample_$index").performScrollTo().captureToImage()
            val rows = inkRows(bitmap)
            assertTrue("${samples[index]}: ink rows ${rows.first()}..${rows.last()}, height ${bitmap.height}",
                rows.first() > 0 && rows.last() < bitmap.height - 1)
            if (index in 1..3) {
                assertTrue(samples[index], rows.last() - rows.first() > bare.last() - bare.first())
            }
        }
    }

    @Test
    fun allLetterExamplesFitAndTheLastGraphemeIsInTheLayout() {
        val letters = ArabicCurriculum.letters
        assertEquals(28, letters.size)
        val results = mutableListOf<Pair<String, TextLayoutResult>>()
        compose.setContent {
            MaterialTheme(typography = Typography) {
                val measurer = rememberTextMeasurer(cacheSize = 0)
                val style = arabicDisplayTextStyle().copy(
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    textDirection = TextDirection.Rtl
                )
                val widths = with(LocalDensity.current) { listOf(115.dp.roundToPx(), 320.dp.roundToPx()) }
                SideEffect {
                    results.clear()
                    for (letter in letters) {
                        val word = highlightedArabicWord(letter.word, letter.char, Color.Red)
                        for (width in widths) {
                            results += letter.word to measureArabicExampleWord(measurer, word, style, width)
                        }
                    }
                }
            }
        }
        compose.runOnIdle {
            assertEquals(56, results.size)
            for ((word, layout) in results) {
                assertEquals(word, layout.layoutInput.text.text)
                assertEquals(word, 1, layout.lineCount)
                assertFalse(word, layout.hasVisualOverflow)
                assertEquals(word, word.length, layout.getLineEnd(0, visibleEnd = true))
                assertTrue(word, layout.getBoundingBox(word.indexOfLast { it.isLetter() }).width > 0f)
            }
            val giraffe = results.first { (word, _) -> word == "زَرَافَة" }.second
            val tint = giraffe.layoutInput.text.spanStyles.single()
            assertEquals("زَ", giraffe.layoutInput.text.text.substring(tint.start, tint.end))
        }
    }

    private fun inkRows(bitmap: ImageBitmap): List<Int> {
        val pixels = bitmap.toPixelMap()
        return (0 until bitmap.height).filter { y ->
            (0 until bitmap.width).any { x -> pixels[x, y].blue < 0.5f }
        }
    }
}
