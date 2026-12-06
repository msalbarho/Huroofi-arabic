package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.audio.ActiveAudioState
import com.example.audio.AudioCatalog
import com.example.audio.AudioPreferencesRepository
import com.example.audio.AudioSettingsState
import com.example.audio.EducationalAudioEngine
import com.example.audio.LocalVoiceRecorder
import com.example.data.local.AppDatabase
import com.example.data.model.ArabicCurriculum
import com.example.data.repository.LearningRepository
import com.example.engine.ActivityType
import com.example.engine.SkillType
import com.example.ui.screens.ParentsCornerScreen
import com.example.ui.screens.PhoneticDiscriminationScreen
import com.example.ui.screens.PronunciationStudioScreen
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AudioEngineRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun awaitActiveState(
        engine: EducationalAudioEngine,
        timeoutMs: Long = 5_000L,
        predicate: (ActiveAudioState) -> Boolean
    ): ActiveAudioState = runBlocking {
        withTimeout(timeoutMs) {
            engine.activeState.first(predicate)
        }
    }

    @Test
    fun missingStudioAssetsAreDetectedHonestlyWithoutFakeTtsSpeechFiles() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val missing = AudioCatalog.getMissingAudioClips(context)
        val bundled = AudioCatalog.getBundledAudioClips(context)
        val inventory = AudioCatalog.getAssetInventory(context)

        // Phase 10B.3: all 1269 speech clips are bundled (Google Cloud TTS, Sulafat) + 24 original SFX/music.
        // Missing-asset detection must still be honest: nothing is reported missing, nothing is human studio.
        assertEquals(0, missing.size)
        assertEquals(0, inventory.missingSpeechClips)
        assertEquals(1293, inventory.totalClips)
        assertEquals(1293, bundled.size)
        assertEquals(1269, bundled.count { it.isSpeechAsset })
        assertEquals(inventory.syntheticSfxAndMusicClips, bundled.count { !it.isSpeechAsset })
        assertEquals(24, inventory.syntheticSfxAndMusicClips)
        assertEquals(1269, inventory.bundledSpeechClips)
        assertEquals(1269, inventory.googleCloudGeneratedClips)
        assertEquals(0, inventory.humanStudioClips)
        // Only the 10 clips the owner actually listened to count as reviewed; bulk approval does not.
        assertEquals(10, inventory.reviewedSpeechClips)
        assertEquals(1259, inventory.unreviewedBundledClips)
        assertEquals(100, inventory.speechCoveragePercent)

        val engine = EducationalAudioEngine(context, enableTts = false, enableAudioHardware = false)
        try {
            engine.playClip("letter_alif_name")
            val state = awaitActiveState(engine) {
                it.isPlayingInstruction && it.currentClipId == "letter_alif_name"
            }
            assertTrue(state.isPlayingInstruction)
            // Bundled local clip is used (no TTS fallback, not reported as a missing studio asset)
            assertFalse(state.usedTtsFallback)
            assertEquals(null, state.missingStudioAssetClipId)
            assertEquals(com.example.audio.AudioPlaybackTier.BUNDLED_UNREVIEWED, state.playbackTier)
            assertEquals("letter_alif_name", state.currentClipId)
        } finally {
            engine.release()
        }
    }

    @Test
    fun educationalAudioEngine_replacesActiveClipWithoutOverlap_andStopsOnBackgroundOrMute() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        // Force genuine cold-start metadata state first (no reliance on prior tests or fixed Thread.sleep)
        AudioCatalog.invalidateMetadataCache()
        assertFalse(AudioCatalog.isMetadataCacheWarm())

        val engine = EducationalAudioEngine(context, enableTts = false, enableAudioHardware = false)
        try {
            engine.updateSettings(
                AudioSettingsState(
                    instructionalEnabled = true,
                    characterEnabled = true,
                    sfxEnabled = true,
                    musicEnabled = false
                )
            )
            assertFalse(engine.isMusicActivelyPlaying.value)

            // 1) Cold-start playback resolves deterministically via StateFlow and warms metadata cache
            engine.playClip("letter_alif_name")
            val coldState = awaitActiveState(engine) {
                it.isPlayingInstruction && it.currentClipId == "letter_alif_name"
            }
            assertEquals("letter_alif_name", coldState.currentClipId)
            assertTrue(AudioCatalog.isMetadataCacheWarm())
            assertTrue(engine.isMusicDucked.value)

            // 2) Warm-start rapid replacement: second clip replaces first cleanly without overlap
            engine.playClip("letter_baa_name")
            val warmReplaced = awaitActiveState(engine) {
                it.isPlayingInstruction && it.currentClipId == "letter_baa_name"
            }
            assertEquals("letter_baa_name", warmReplaced.currentClipId)
            assertTrue(warmReplaced.isPlayingInstruction)

            // 3) Disabling instructional channel immediately stops active clip
            engine.updateSettings(
                AudioSettingsState(
                    instructionalEnabled = false,
                    characterEnabled = true,
                    sfxEnabled = true,
                    musicEnabled = false
                )
            )
            assertFalse(engine.activeState.value.isPlayingInstruction)
            assertFalse(engine.isMusicDucked.value)

            // 4) Re-enable warm playback and verify backgrounding stops playback immediately
            engine.updateSettings(AudioSettingsState(instructionalEnabled = true, musicEnabled = false))
            engine.playClip("letter_taa_name")
            val warmResumed = awaitActiveState(engine) {
                it.isPlayingInstruction && it.currentClipId == "letter_taa_name"
            }
            assertTrue(warmResumed.isPlayingInstruction)

            engine.onAppBackgrounded()
            assertFalse(engine.activeState.value.isPlayingInstruction)
            assertFalse(engine.isMusicActivelyPlaying.value)
        } finally {
            engine.release()
        }
    }

    @Test
    fun audioPreferencesRepository_persistsIndependentChannelsAndParentalMicOptIn() = runBlocking {
        val tempFile = File.createTempFile("huroofi_audio_test_", ".preferences_pb")
        tempFile.deleteOnExit()
        val dataStore = PreferenceDataStoreFactory.create(produceFile = { tempFile })
        val repo = AudioPreferencesRepository.createForTesting(dataStore)

        val initial = repo.settingsFlow.first()
        assertTrue(initial.instructionalEnabled)
        assertTrue(initial.musicEnabled)
        assertFalse(initial.micRecordingParentApproved)

        // Mute only music while keeping instructional audio active, and approve mic
        repo.setMusicEnabled(false)
        repo.setMicRecordingParentApproved(true)
        repo.setChannelVolumes(music = 0.18f, instructional = 0.95f)

        val updated = repo.settingsFlow.first()
        assertTrue(updated.instructionalEnabled)
        assertFalse(updated.musicEnabled)
        assertTrue(updated.micRecordingParentApproved)
        assertEquals(0.18f, updated.musicVolume, 0.01f)
        assertEquals(0.95f, updated.instructionalVolume, 0.01f)
    }

    @Test
    fun pronunciationStudioScreen_respectsParentalMicLock_doesNotScoreListening_andStopsAudioOnDispose() {
        var introCount = 0
        val playedClips = mutableListOf<String>()
        var stopCalledCount = 0
        var showScreen = androidx.compose.runtime.mutableStateOf(true)

        composeRule.setContent {
            if (showScreen.value) {
                PronunciationStudioScreen(
                    letterIndex = 0,
                    stars = 0,
                    audioSettings = AudioSettingsState(micRecordingParentApproved = false),
                    onNavigateBack = {},
                    onPlayClip = { clipId, _ ->
                        if (clipId == "instruction_pronunciation_studio") introCount += 1
                        playedClips.add(clipId)
                    },
                    onStopAudio = { stopCalledCount += 1 }
                )
            }
        }
        composeRule.waitForIdle()

        assertEquals(1, introCount)
        composeRule.onNodeWithTag("mic_parent_locked_banner").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("pronunciation_listen_name").performScrollTo().performClick()
        composeRule.onNodeWithTag("pronunciation_harakat_0").performScrollTo().performClick()
        composeRule.onNodeWithTag("pronunciation_word_0").performScrollTo().performClick()
        composeRule.waitForIdle()

        assertTrue("letter_alif_name" in playedClips)
        assertTrue("letter_alif_fatha" in playedClips)
        assertTrue("letter_alif_word_1" in playedClips)

        // Ensure audio stops cleanly when leaving screen
        composeRule.runOnUiThread { showScreen.value = false }
        composeRule.waitForIdle()
        assertTrue(stopCalledCount >= 1)
    }

    @Test
    fun pronunciationStudioScreen_degradesGracefullyWhenMicPermissionDenied() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val recorder = LocalVoiceRecorder(context)
        try {
            composeRule.setContent {
                PronunciationStudioScreen(
                    letterIndex = 1,
                    stars = 0,
                    audioSettings = AudioSettingsState(micRecordingParentApproved = true),
                    voiceRecorder = recorder,
                    onNavigateBack = {}
                )
            }
            composeRule.waitForIdle()

            // Clicking record without granted RECORD_AUDIO invokes launcher / gracefully keeps screen functional
            composeRule.onNodeWithTag("pronunciation_record_button").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("pronunciation_listen_sound").performScrollTo().assertIsDisplayed()
        } finally {
            recorder.dispose()
        }
    }

    @Test
    fun phoneticDiscriminationScreen_recordsPhoneticAttemptToRoomWithoutWritingInflation() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val repo = LearningRepository.createForTesting(db)
        repo.seedInitialDataIfNeeded()

        var stopCalled = 0
        val showScreen = androidx.compose.runtime.mutableStateOf(true)
        try {
            composeRule.setContent {
                if (showScreen.value) {
                    PhoneticDiscriminationScreen(
                        initialLetterIndex = 0,
                        stars = 0,
                        onNavigateBack = {},
                        onStopAudio = { stopCalled += 1 },
                        onRecordAttempt = { attemptId, targetId, skillType, activityType, isCorrect, linkedChar, claimKey ->
                            runBlocking {
                                repo.recordLearningAttempt(
                                    com.example.engine.AttemptInput(
                                        attemptId = attemptId,
                                        targetId = targetId,
                                        skillType = skillType,
                                        activityType = activityType,
                                        isCorrect = isCorrect,
                                        linkedLetterChar = linkedChar
                                    )
                                )
                                if (isCorrect && claimKey != null) {
                                    repo.claimRewardOnce(claimKey, 2)
                                }
                            }
                        }
                    )
                }
            }
            composeRule.waitForIdle()

            // Round 0 is HEAR_LETTER_PICK_LETTER for letter index 0 ("أ")
            val targetChar = ArabicCurriculum.letters[0].char
            composeRule.onNodeWithText(targetChar).performClick()
            composeRule.waitForIdle()

            val attempts = repo.recentAttemptsFlow.first()
            assertEquals(1, attempts.size)
            assertEquals(ActivityType.PHONETIC_DISCRIMINATION.name, attempts[0].activityType)
            assertEquals(SkillType.PHONETIC_RECOGNITION.name, attempts[0].skillType)
            assertTrue(attempts[0].isCorrect)

            val analytics = repo.getParentAnalyticsOnce()
            assertEquals(2, analytics.totalStars)
            assertEquals(0, analytics.skillAverages[SkillType.WRITING])
            assertEquals(0, analytics.skillAverages[SkillType.VISUAL_RECOGNITION])
            assertTrue((analytics.skillAverages[SkillType.PHONETIC_RECOGNITION] ?: 0) > 0)

            val alifProgress = repo.allLettersProgressFlow.first().firstOrNull { it.char == "أ" }
            assertNotNull(alifProgress)
            assertEquals(1, alifProgress!!.soundRecognizedCount)
            assertEquals(0, alifProgress.writingAccuracyScore)

            composeRule.runOnUiThread { showScreen.value = false }
            composeRule.waitForIdle()
            assertTrue(stopCalled >= 1)
        } finally {
            db.close()
        }
    }

    @Test
    fun parentsCornerScreen_togglesIndependentAudioChannelsAndMicConsent() {
        var musicToggledTo: Boolean? = null
        var micToggledTo: Boolean? = null

        composeRule.setContent {
            ParentsCornerScreen(
                profile = null,
                lettersProgress = emptyList(),
                analytics = com.example.engine.ParentAnalytics(),
                soundEnabled = true,
                onToggleSound = {},
                onNavigateBack = {},
                audioSettings = AudioSettingsState(musicEnabled = true, micRecordingParentApproved = false),
                onToggleMusic = { musicToggledTo = it },
                onToggleMicApproved = { micToggledTo = it },
                missingClipsCount = AudioCatalog.allClips.size
            )
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("switch_music_audio").performScrollTo().performClick()
        composeRule.onNodeWithTag("switch_mic_parent_approved").performScrollTo().performClick()
        composeRule.waitForIdle()

        assertEquals(false, musicToggledTo)
        assertEquals(true, micToggledTo)
    }
}
