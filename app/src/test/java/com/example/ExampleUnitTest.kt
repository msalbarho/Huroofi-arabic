package com.example

import com.example.data.model.ArabicCurriculum
import com.example.data.model.CharacterCompanion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun testArabicCurriculumHas28Letters() {
        assertEquals("Arabic curriculum must contain all 28 letters", 28, ArabicCurriculum.letters.size)
        assertEquals("First letter is Alif", "أ", ArabicCurriculum.letters[0].char)
        assertEquals("Last letter is Yaa", "ي", ArabicCurriculum.letters[27].char)
    }

    @Test
    fun testEveryLetterHasHarakatAndStrokes() {
        ArabicCurriculum.letters.forEach { letter ->
            assertTrue("Letter ${letter.char} must have harakat phonemes", letter.harakat.isNotEmpty())
            assertTrue("Letter ${letter.char} must have tracing strokes", letter.tracingStrokes.isNotEmpty())
            assertNotNull("Letter ${letter.char} must have word example", letter.word)
        }
    }

    @Test
    fun testCharacterCompanions() {
        assertEquals(3, CharacterCompanion.values().size)
        assertNotNull(CharacterCompanion.BOY)
        assertNotNull(CharacterCompanion.GIRL)
        assertNotNull(CharacterCompanion.ROBOT)
    }
}
