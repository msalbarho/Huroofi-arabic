package com.example

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import com.example.audio.AudioCatalog
import com.example.data.model.ArabicCurriculum
import com.example.ui.components.arabicLetterRange
import com.example.ui.components.highlightedArabicWord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ArabicTextRenderingTest {
    @Test
    fun allCurriculumLettersHaveAHighlightAndFourSoundReferences() {
        val alphabet = "أبتثجحخدذرزسشصضطظعغفقكلمنهوي"
        val letters = ArabicCurriculum.letters
        assertEquals(alphabet.map(Char::toString), letters.map { it.char.trimEnd('ـ') })

        for (letter in letters) {
            val target = letter.char
            assertNotNull(letter.word, arabicLetterRange(letter.word, target))
            with(letter.shapes) {
                for (form in listOf(isolated, initial, medial, final)) {
                    assertNotNull("$target / $form", arabicLetterRange(form, target))
                }
                if (target == "هـ") assertEquals("ه", isolated)
                if (target in listOf("أ", "د", "ذ", "ر", "ز", "و")) {
                    assertTrue("$target / $initial", !initial.endsWith('ـ'))
                    assertTrue("$target / $medial", !medial.endsWith('ـ'))
                }
            }
            val audio = checkNotNull(AudioCatalog.getLetterBundle(target)) { target }
            val vowelClips = listOf(audio.fathaClipId, audio.dammaClipId, audio.kasraClipId)
            assertEquals(4, letter.harakat.size)
            for ((index, clipId) in vowelClips.withIndex()) {
                val clip = checkNotNull(AudioCatalog.getClip(clipId))
                val phonetic = letter.harakat[index].phonetic
                assertEquals(phonetic, clip.arabicScriptWithTashkeel.substringBefore(" ... "))
                assertNotNull(phonetic, arabicLetterRange(phonetic, phonetic))
            }
            val sukun = letter.harakat.last()
            assertTrue(sukun.phonetic, 'ْ' in sukun.phonetic)
            val sukunClip = checkNotNull(AudioCatalog.getClip(audio.sukunExampleClipId))
            assertEquals(target, sukunClip.linkedLetterChar)
            assertEquals(sukun.exampleWord, sukunClip.arabicScriptWithTashkeel.substringAfter(" ... "))
            val wordClip = checkNotNull(AudioCatalog.getClip(audio.word1ClipId))
            assertEquals(target, wordClip.linkedLetterChar)
            assertTrue(wordClip.arabicScriptWithTashkeel.startsWith(letter.word))
        }
    }

    @Test
    fun highlightsTheOriginalLetterAndItsWholeSetOfMarks() {
        val samples = listOf(
            "بَطَّة" to "بَ", "تَمْر" to "تَ", "تُفَّاحَة" to "تُ",
            "ثَعْلَب" to "ثَ", "جَمَل" to "جَ", "حَلِيب" to "حَ", "خُبْز" to "خُ",
            "سَمَكَة" to "سَ", "شَجَرَة" to "شَ", "غَزَال" to "غَ",
            "فَرَاشَة" to "فَ", "قَلَم" to "قَ", "كِتَاب" to "كِ",
            "لَيْمُون" to "لَ", "مَدْرَسَة" to "مَ", "نَحْلَة" to "نَ",
            "هِلَال" to "هِ", "يَد" to "يَ", "مَدْرَسَةٌ" to "دْ",
            "بَطَّةٌ" to "طَّ", "كِتَابٌ" to "بٌ", "أَسَد" to "أَ"
        )
        for ((word, cluster) in samples) {
            val first = word.indexOf(cluster)
            val annotated = highlightedArabicWord(word, cluster, Color.Red)
            val span = annotated.spanStyles.single()
            assertEquals(word, annotated.text)
            assertEquals(first, span.start)
            assertEquals(first + cluster.length, span.end)
            assertEquals(SpanStyle(color = Color.Red), span.item)
        }
    }

    @Test
    fun compatibleWithEachVowelStackSukunAndTanween() {
        for (cluster in listOf("بَ", "بُ", "بِ", "بْ", "بّ", "بَّ", "بُّ", "بِّ", "بً", "بٌ", "بٍ", "ب\u064E\u0651")) {
            val text = "«$cluster»"
            assertEquals(1 until 1 + cluster.length, arabicLetterRange(text, "ب"))
        }
    }

    @Test
    fun preservesHamzaSeatMaddaAndDistinctFinalLetters() {
        val text = "ا أَ أُ إِ آ ؤ ئ ء ى ة ي ه"
        for (cluster in text.split(' ')) {
            val range = checkNotNull(arabicLetterRange(text, cluster, if (cluster == "أُ") 1 else 0))
            assertEquals(cluster, text.substring(range))
        }
        assertEquals(0..2, arabicLetterRange("ا\u0654\u064E", "أ"))
        assertEquals(0..2, arabicLetterRange("ا\u0650\u0655", "إ"))
        assertEquals(0..1, arabicLetterRange("ا\u0653", "آ"))
        assertNull(arabicLetterRange("آ أ إ", "ا"))
        assertNull(arabicLetterRange("ى", "ي"))
        assertNull(arabicLetterRange("ة", "ه"))
    }

    @Test
    fun handlesRepeatedLettersAndMixedTextWithoutChangingOffsets() {
        val text = "🔊 ١٢: هُدْهُدٌ!"
        val first = text.indexOf("هُ")
        val last = text.lastIndexOf("هُ")
        assertEquals(first until first + 2, arabicLetterRange(text, "هـ"))
        assertEquals(last until last + 2, arabicLetterRange(text, "هـ", occurrence = 1))
        assertNull(arabicLetterRange(text, "هـ", occurrence = 2))
        assertNull(arabicLetterRange(text, "هـ", occurrence = -1))
        assertNull(arabicLetterRange(text, ""))
        assertNull(arabicLetterRange(text, "١"))
    }
}
