package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.audio.ActiveAudioState
import com.example.audio.AudioCatalog
import com.example.audio.AudioCategory
import com.example.audio.EducationalAudioEngine
import com.example.audio.SpeechTextContext
import com.example.data.model.ArabicCurriculum
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Phase 01 audio routing regression tests (added only; not executed in this phase).
 * Playing a clip never implies anything about the child's pronunciation.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AudioRoutingPhase01Test {

    private val letterClipsOnly: (String) -> Boolean = { it.startsWith("letter_") }

    private fun awaitState(
        engine: EducationalAudioEngine,
        timeoutMs: Long = 5_000L,
        predicate: (ActiveAudioState) -> Boolean
    ): ActiveAudioState = runBlocking { withTimeout(timeoutMs) { engine.activeState.first(predicate) } }

    @Test
    fun asadResolvesToTheRecordedAlifExampleWordClip() {
        val resolved = AudioCatalog.resolveSpeechClipForText("أَسَد", SpeechTextContext.WORD, letterClipsOnly)
        assertNotNull(resolved)
        assertEquals("letter_alif_word_1", resolved!!.clipId)
    }

    @Test
    fun all28LetterExampleWordsResolveToTheirOwnWordOneClip() {
        assertEquals(28, ArabicCurriculum.letters.size)
        ArabicCurriculum.letters.forEach { letter ->
            val bundle = AudioCatalog.getLetterBundle(letter.char)
            assertNotNull("bundle for ${letter.char}", bundle)
            val resolved = AudioCatalog.resolveSpeechClipForText(letter.word, SpeechTextContext.WORD, letterClipsOnly)
            assertNotNull("example word ${letter.word} must resolve", resolved)
            assertEquals("example word ${letter.word}", bundle!!.word1ClipId, resolved!!.clipId)
        }
    }

    @Test
    fun letterNameClipsResolveOnlyInLetterNameContext() {
        ArabicCurriculum.letters.forEach { letter ->
            val bundle = AudioCatalog.getLetterBundle(letter.char)!!
            val nameScript = AudioCatalog.getClip(bundle.nameClipId)!!.arabicScriptWithTashkeel
            assertEquals(
                bundle.nameClipId,
                AudioCatalog.resolveSpeechClipForText(nameScript, SpeechTextContext.LETTER_NAME)?.clipId
            )
            assertNull(AudioCatalog.resolveSpeechClipForText(nameScript, SpeechTextContext.HARAKA))
            assertNull(AudioCatalog.resolveSpeechClipForText(nameScript, SpeechTextContext.LETTER_SOUND))
            // A word is never answered by a letter-name clip
            assertNull(AudioCatalog.resolveSpeechClipForText(letter.word, SpeechTextContext.LETTER_NAME))
        }
    }

    @Test
    fun noFuzzyOrFullDiacriticStripping() {
        // Unvowelled text is not "provably the same word"; it must fall through (to TTS / notice).
        assertNull(AudioCatalog.resolveSpeechClipForText("اسد", SpeechTextContext.WORD, letterClipsOnly))
        assertNull(AudioCatalog.resolveSpeechClipForText("أَسَدٌ كَبِيرٌ جِدًّا جِدًّا", SpeechTextContext.ANY))
        assertNull(AudioCatalog.resolveSpeechClipForText("   ", SpeechTextContext.ANY))
    }

    @Test
    fun harmlessNormalisationStillMatchesExactly() {
        val withTatweel = "أَسَـدٌ"
        val withSpaces = "  أَسَدٌ  "
        assertEquals("letter_alif_word_1", AudioCatalog.resolveSpeechClipForText(withTatweel, SpeechTextContext.WORD, letterClipsOnly)?.clipId)
        assertEquals("letter_alif_word_1", AudioCatalog.resolveSpeechClipForText(withSpaces, SpeechTextContext.WORD, letterClipsOnly)?.clipId)
    }

    @Test
    fun everyInstructionClipScriptResolvesToAClipWithTheSameScript() {
        AudioCatalog.allClips.filter { it.category == AudioCategory.INSTRUCTION }.forEach { clip ->
            val resolved = AudioCatalog.resolveSpeechClipForText(clip.arabicScriptWithTashkeel, SpeechTextContext.ANY)
            assertNotNull("instruction ${clip.id}", resolved)
            assertEquals(
                AudioCatalog.normalizeSpeechTextExact(clip.arabicScriptWithTashkeel),
                AudioCatalog.normalizeSpeechTextExact(AudioCatalog.getClip(resolved!!.clipId)!!.arabicScriptWithTashkeel)
            )
        }
    }

    @Test
    fun speakInstructionTextUsesBundledClipInsteadOfTts() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val engine = EducationalAudioEngine(context, enableTts = false, enableAudioHardware = false)
        try {
            val wordScript = AudioCatalog.getClip("letter_alif_word_1")!!.arabicScriptWithTashkeel
            engine.speakInstructionText(wordScript, context = SpeechTextContext.WORD)
            val state = awaitState(engine) { it.isPlayingInstruction && it.currentClipId != null }
            assertFalse(state.usedTtsFallback)
            assertNotNull(state.currentClipId)
        } finally {
            engine.release()
        }
    }

    @Test
    fun explicitClipIdIsNeverOverriddenByTextResolution() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val engine = EducationalAudioEngine(context, enableTts = false, enableAudioHardware = false)
        try {
            engine.speakInstructionText("أَسَد", clipId = "letter_baa_name", context = SpeechTextContext.WORD)
            val state = awaitState(engine) { it.currentClipId == "letter_baa_name" }
            assertEquals("letter_baa_name", state.currentClipId)
        } finally {
            engine.release()
        }
    }

    @Test
    fun noClipAndNoTtsPublishesUnavailableNoticeInsteadOfFakePlaying() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val engine = EducationalAudioEngine(context, enableTts = false, enableAudioHardware = false)
        try {
            engine.speakInstructionText("جُمْلَةٌ تَجْرِيبِيَّةٌ لَيْسَ لَهَا مَقْطَعٌ مُسَجَّلٌ أَبَدًا")
            runBlocking { withTimeout(5_000L) { engine.speechUnavailableNotice.first { it != null } } }
            assertFalse(engine.activeState.value.isPlayingInstruction)
            assertFalse(engine.activeState.value.audioPlaybackVerified)
        } finally {
            engine.release()
        }
    }

    @Test
    fun outgoingScreenCannotStopAudioOwnedByIncomingScreen() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val engine = EducationalAudioEngine(context, enableTts = false, enableAudioHardware = false)
        try {
            var owner: Any = "home"
            engine.ownerTagProvider = { owner }
            owner = "letter_learning"
            engine.playClip("letter_alif_name")
            awaitState(engine) { it.isPlayingInstruction && it.currentClipId == "letter_alif_name" }

            // Crossfade: the old screen disposes after the new one started its intro.
            engine.stopInstructionalAudioIfOwnedBy("home")
            assertTrue(engine.activeState.value.isPlayingInstruction)

            // The owner itself can still stop it.
            engine.stopInstructionalAudioIfOwnedBy("letter_learning")
            assertFalse(engine.activeState.value.isPlayingInstruction)
        } finally {
            engine.release()
        }
    }
}
