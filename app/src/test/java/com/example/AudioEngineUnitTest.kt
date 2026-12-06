package com.example

import com.example.audio.AudioCatalog
import com.example.audio.AudioCategory
import com.example.data.model.ArabicCurriculum
import com.example.engine.ActivityType
import com.example.engine.LearningEngine
import com.example.engine.SpacedRepetitionEngine
import com.example.ui.screens.PhoneticExerciseMode
import com.example.ui.screens.buildPhoneticQuestionForRound
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AudioEngineUnitTest {

    @Test
    fun all28ArabicLettersExistWithDistinctNameSoundHarakatSukunAndTwoWords() {
        assertEquals(28, ArabicCurriculum.letters.size)
        assertEquals(28, AudioCatalog.letterBundles.size)

        val seenClipIds = mutableSetOf<String>()
        ArabicCurriculum.letters.forEach { letter ->
            val bundle = AudioCatalog.getLetterBundle(letter.char)
            assertNotNull("Missing audio bundle for letter ${letter.char}", bundle)
            bundle!!

            val clipIdsForLetter = listOf(
                bundle.nameClipId,
                bundle.isolatedClipId,
                bundle.fathaClipId,
                bundle.dammaClipId,
                bundle.kasraClipId,
                bundle.sukunExampleClipId,
                bundle.word1ClipId,
                bundle.word2ClipId
            )

            // Every letter has 8 distinct clip IDs
            assertEquals(8, clipIdsForLetter.toSet().size)
            clipIdsForLetter.forEach { id ->
                assertTrue("Duplicate clipId across catalog: $id", seenClipIds.add(id))
                val spec = AudioCatalog.getClip(id)
                assertNotNull("Missing AudioClipSpec for $id", spec)
                assertTrue("Expected diacritized Arabic script for $id", spec!!.arabicScriptWithTashkeel.isNotBlank())
                assertTrue("Critical letter/word clip must be marked critical: $id", spec.isCriticalArticulation)
            }

            // Sukun must always be demonstrated inside a vowel+sukun syllable/word, never as an isolated letter with sukun alone
            val sukunClip = AudioCatalog.getClip(bundle.sukunExampleClipId)!!
            assertEquals(AudioCategory.LETTER_SUKUN_EXAMPLE, sukunClip.category)
            assertTrue(
                "Sukun script should contain syllable and full example word for ${letter.char}",
                sukunClip.arabicScriptWithTashkeel.contains("...") &&
                    sukunClip.arabicScriptWithTashkeel.trim().length > 4
            )
            assertFalse("Word 1 and Word 2 must differ for ${letter.char}", bundle.word1 == bundle.word2)
        }
    }

    @Test
    fun alifVsHamzahDistinctionIsDocumentedAndRegistered() {
        val hamzahClip = AudioCatalog.getClip("hamzah_isolated")
        assertNotNull(hamzahClip)
        assertTrue(hamzahClip!!.arabicScriptWithTashkeel.contains("ء"))

        val alifBundle = AudioCatalog.getLetterBundle("أ")
        assertNotNull(alifBundle)
        assertTrue(alifBundle!!.phoneticGuidanceNote.contains("ء"))
        assertTrue(alifBundle.phoneticGuidanceNote.contains("ا"))
    }

    @Test
    fun allNineAuditoryConfusionGroupsAreRegistered() {
        val expectedPairs = listOf(
            setOf("س", "ص"),
            setOf("ت", "ط"),
            setOf("د", "ض"),
            setOf("ذ", "ظ"),
            setOf("ح", "هـ"),
            setOf("ع", "أ"),
            setOf("ك", "ق"),
            setOf("خ", "غ"),
            setOf("ث", "س")
        )
        assertEquals(9, AudioCatalog.auditoryConfusionGroups.size)
        val actualPairs = AudioCatalog.auditoryConfusionGroups.map { it.letters.toSet() }
        expectedPairs.forEach { expected ->
            assertTrue("Missing confusion pair $expected", expected in actualPairs)
        }
    }

    @Test
    fun phoneticDiscriminationBuilderCoversAllFiveModesCleanly() {
        val modesSeen = mutableSetOf<PhoneticExerciseMode>()
        for (round in 0 until 5) {
            val q = buildPhoneticQuestionForRound(roundIndex = round, initialLetterIndex = 0)
            modesSeen.add(q.mode)
            assertEquals(3, q.options.size)
            assertEquals(1, q.options.count { it.isCorrect })
            assertTrue(q.promptTextAr.isNotBlank())
            assertTrue(q.spokenPromptText.isNotBlank())
        }
        assertEquals(PhoneticExerciseMode.values().toSet(), modesSeen)
    }

    @Test
    fun learningEngineRoutesPhoneticDiscriminationToPhoneticExercisesAndSuggestsAlternative() {
        assertEquals(
            "phonetic_exercises",
            LearningEngine.routeForActivity(ActivityType.PHONETIC_DISCRIMINATION)
        )
        val alt = SpacedRepetitionEngine.suggestAlternativeActivity(ActivityType.PHONETIC_DISCRIMINATION)
        assertTrue(alt != ActivityType.PHONETIC_DISCRIMINATION)
    }
}
