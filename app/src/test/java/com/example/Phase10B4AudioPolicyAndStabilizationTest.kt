package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.audio.AudioApprovalTier
import com.example.audio.AudioAvailabilityStatus
import com.example.audio.AudioCatalog
import com.example.audio.AudioRecordingSource
import com.example.audio.AudioSettingsState
import com.example.audio.BundledAssetMetadataEntry
import com.example.audio.EducationalAudioEngine
import com.example.audio.LinguisticReviewStatus
import com.example.audio.LocalVoiceRecorder
import com.example.audio.TtsArabicStatus
import com.example.data.curriculum.ArabicVocabularyCatalog
import com.example.data.local.AppDatabase
import com.example.data.model.ArabicCurriculum
import com.example.data.repository.LearningRepository
import com.example.engine.ActivityType
import com.example.engine.AttemptInput
import com.example.engine.SkillType
import com.example.reading.ArabicReadingEngine
import com.example.reading.ReadingCastleProgressState
import com.example.reading.ReadingRoomId
import com.example.ui.screens.PhoneticDiscriminationScreen
import com.example.ui.screens.PronunciationStudioScreen
import com.example.ui.screens.reading.ReadingCastleHostScreen
import com.example.ui.theme.HuroofiTheme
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
import java.util.concurrent.atomic.AtomicInteger

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Phase10B4AudioPolicyAndStabilizationTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val eightAsrFlaggedClipIds = setOf(
        "story_word_114",
        "story_word_186",
        "story_word_195",
        "story_word_253",
        "vocab_w_brother",
        "vocab_w_count",
        "vocab_w_gray",
        "vocab_w_uncle_p"
    )

    private val tenListenedReviewedClipIds = setOf(
        "letter_alif_damma",
        "letter_ayn_fatha",
        "letter_ayn_kasra",
        "letter_baa_fatha",
        "letter_daad_kasra",
        "letter_dhaa_heavy_damma",
        "letter_ghayn_damma",
        "letter_ghayn_fatha",
        "reading_room_harakat",
        "reading_room_madd"
    )

    @Test
    fun coldAndWarmPlayback_preloadAsync_andNonOverlapStopBehaviorAreDeterministic() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()

        AudioCatalog.invalidateMetadataCache()
        assertFalse(AudioCatalog.isMetadataCacheWarm())

        val coldEngine = EducationalAudioEngine(context, enableTts = false, enableAudioHardware = false)
        try {
            coldEngine.playClip("letter_alif_name")
            val firstCold = withTimeout(5_000L) {
                coldEngine.activeState.first { it.isPlayingInstruction && it.currentClipId == "letter_alif_name" }
            }
            assertEquals("letter_alif_name", firstCold.currentClipId)
            assertFalse(firstCold.usedTtsFallback)
            assertTrue(AudioCatalog.isMetadataCacheWarm())

            // Rapidly replace without overlap on warm cache
            coldEngine.playClip("letter_baa_fatha")
            val replaced = withTimeout(5_000L) {
                coldEngine.activeState.first { it.isPlayingInstruction && it.currentClipId == "letter_baa_fatha" }
            }
            assertEquals("letter_baa_fatha", replaced.currentClipId)

            // Mute stops immediately
            coldEngine.updateSettings(AudioSettingsState(instructionalEnabled = false))
            assertFalse(coldEngine.activeState.value.isPlayingInstruction)

            // Warm playback and background stop
            coldEngine.updateSettings(AudioSettingsState(instructionalEnabled = true))
            coldEngine.playClip("letter_jeem_name")
            withTimeout(5_000L) {
                coldEngine.activeState.first { it.isPlayingInstruction && it.currentClipId == "letter_jeem_name" }
            }
            coldEngine.onAppBackgrounded()
            assertFalse(coldEngine.activeState.value.isPlayingInstruction)
        } finally {
            coldEngine.release()
        }

        // Async preload warms cache cleanly from cold state without blocking caller
        AudioCatalog.invalidateMetadataCache()
        assertFalse(AudioCatalog.isMetadataCacheWarm())
        AudioCatalog.preloadMetadataAsync(context)
        val startMs = System.currentTimeMillis()
        while (!AudioCatalog.isMetadataCacheWarm() && (System.currentTimeMillis() - startMs) < 5_000L) {
            kotlinx.coroutines.delay(15)
        }
        assertTrue(AudioCatalog.isMetadataCacheWarm())
    }

    @Test
    fun fiveLevelAudioPolicy_differentiatesListened_bulk_asrFlagged_andCorruptClips() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val metadata = AudioCatalog.loadBundledAssetMetadata(context)

        // 1) Owner-listened clips (10): pass playback, practice, standard scoring, sensitive scoring;
        //    keep GOOGLE_CLOUD_TTS_REVIEWED (never HUMAN_STUDIO), and never infer child pronunciation.
        tenListenedReviewedClipIds.forEach { clipId ->
            val decision = AudioCatalog.evaluateUsagePolicy(context, clipId, TtsArabicStatus.MISSING_LANGUAGE_DATA)
            assertTrue("$clipId should play", decision.canPlayAudio)
            assertTrue("$clipId should allow practice", decision.canUseInPractice)
            assertTrue("$clipId should allow standard scoring", decision.canScoreStandardListening)
            assertTrue("$clipId should allow sensitive scoring", decision.canScoreSensitivePhonetics)
            assertFalse(decision.canInferChildPronunciation)
            assertTrue(decision.isBundledValid)
            assertEquals(AudioApprovalTier.OWNER_APPROVED_LISTENED, decision.approvalTier)
            assertEquals(AudioRecordingSource.GOOGLE_CLOUD_TTS_REVIEWED, metadata.getValue(clipId).recordingSource)
            assertTrue(ArabicReadingEngine.canScoreListeningExercise(context, clipId, TtsArabicStatus.MISSING_LANGUAGE_DATA, true))
            assertTrue(ArabicReadingEngine.canScoreListeningExercise(context, clipId, TtsArabicStatus.MISSING_LANGUAGE_DATA, false))
        }

        // 2) Owner bulk-approved clips (not flagged): keep BUNDLED_UNREVIEWED + OWNER_APPROVED_BULK,
        //    unlock standard listening offline, remain blocked for sensitive phonetics.
        val bulkUnflaggedSamples = listOf("letter_alif_name", "letter_baa_kasra", "madd_alif_baa", "reading_s_001", "story_1_page_1")
        bulkUnflaggedSamples.forEach { clipId ->
            val decision = AudioCatalog.evaluateUsagePolicy(context, clipId, TtsArabicStatus.MISSING_LANGUAGE_DATA)
            assertTrue("$clipId should play", decision.canPlayAudio)
            assertTrue("$clipId should allow practice", decision.canUseInPractice)
            assertTrue("$clipId should allow standard scoring", decision.canScoreStandardListening)
            assertFalse("$clipId bulk clip must NOT unlock sensitive scoring", decision.canScoreSensitivePhonetics)
            assertFalse(decision.canInferChildPronunciation)
            assertEquals(AudioApprovalTier.OWNER_APPROVED_BULK, decision.approvalTier)
            assertEquals(AudioAvailabilityStatus.BUNDLED_UNREVIEWED, AudioCatalog.getClipAvailability(context, clipId))
            assertEquals(AudioRecordingSource.GOOGLE_CLOUD_TTS_UNREVIEWED, metadata.getValue(clipId).recordingSource)
            assertTrue(ArabicReadingEngine.canScoreListeningExercise(context, clipId, TtsArabicStatus.MISSING_LANGUAGE_DATA, false))
            assertFalse(ArabicReadingEngine.canScoreListeningExercise(context, clipId, TtsArabicStatus.READY_OFFLINE, true))
        }

        // 3) All 8 ASR_MISMATCH_NEEDS_EAR clips: can play, kept in repo, BLOCKED from both sensitive & standard scoring
        //    even if Android TTS is READY_OFFLINE.
        eightAsrFlaggedClipIds.forEach { clipId ->
            val decisionOffline = AudioCatalog.evaluateUsagePolicy(context, clipId, TtsArabicStatus.MISSING_LANGUAGE_DATA)
            val decisionTts = AudioCatalog.evaluateUsagePolicy(context, clipId, TtsArabicStatus.READY_OFFLINE)
            assertTrue("$clipId must stay playable", decisionOffline.canPlayAudio)
            assertTrue("$clipId must allow free practice", decisionOffline.canUseInPractice)
            assertTrue(decisionOffline.hasUnresolvedReviewFlag)
            assertFalse("$clipId must NOT score standard listening", decisionOffline.canScoreStandardListening)
            assertFalse("$clipId must NOT bypass flag via TTS", decisionTts.canScoreStandardListening)
            assertFalse("$clipId must NOT score sensitive phonetics", decisionTts.canScoreSensitivePhonetics)
            assertFalse(decisionTts.canInferChildPronunciation)
            assertFalse(ArabicReadingEngine.canScoreListeningExercise(context, clipId, TtsArabicStatus.READY_OFFLINE, false))
            assertFalse(ArabicReadingEngine.canScoreListeningExercise(context, clipId, TtsArabicStatus.READY_OFFLINE, true))
        }

        // 4) Non-flagged words in catalog pass standard listening offline cleanly; check count across all 1269 speech clips
        val allSpeech = AudioCatalog.allClips.filter { it.isSpeechAsset }
        assertEquals(1269, allSpeech.size)
        val standardEligibleCount = allSpeech.count {
            ArabicReadingEngine.canScoreListeningExercise(context, it.id, TtsArabicStatus.MISSING_LANGUAGE_DATA, requireReviewedSpeech = false)
        }
        val sensitiveEligibleCount = allSpeech.count {
            ArabicReadingEngine.canScoreListeningExercise(context, it.id, TtsArabicStatus.MISSING_LANGUAGE_DATA, requireReviewedSpeech = true)
        }
        assertEquals(1261, standardEligibleCount) // 1269 - 8 ASR_MISMATCH_NEEDS_EAR
        assertEquals(10, sensitiveEligibleCount)   // 10 OWNER_APPROVED_LISTENED

        // 5) Missing clip and corrupt/mismatched metadata fail integrity and block scoring even with READY_OFFLINE TTS
        val missingDecision = AudioCatalog.evaluateUsagePolicy(context, "missing_clip_xyz", TtsArabicStatus.MISSING_LANGUAGE_DATA)
        assertFalse(missingDecision.canPlayAudio)
        assertFalse(missingDecision.canScoreStandardListening)
        assertFalse(missingDecision.canScoreSensitivePhonetics)

        val corruptedMetadata = metadata.toMutableMap().apply {
            val orig = getValue("letter_alif_name")
            put(
                "letter_alif_name",
                BundledAssetMetadataEntry(
                    fileName = orig.fileName,
                    availabilityStatus = orig.availabilityStatus,
                    recordingSource = orig.recordingSource,
                    linguisticReviewStatus = orig.linguisticReviewStatus,
                    license = orig.license,
                    durationMs = orig.durationMs,
                    fileSizeBytes = 999_999L, // mismatched byte count simulates corrupted/tampered asset
                    voiceName = orig.voiceName,
                    ownerApproval = orig.ownerApproval,
                    humanListened = orig.humanListened,
                    approvedForDevBuild = orig.approvedForDevBuild,
                    futureReviewFlag = orig.futureReviewFlag
                )
            )
        }
        val corruptDecision = AudioCatalog.evaluateUsagePolicy(
            context = context,
            clipId = "letter_alif_name",
            ttsStatus = TtsArabicStatus.READY_OFFLINE,
            metadataOverride = corruptedMetadata
        )
        assertFalse(corruptDecision.isBundledValid)
        assertFalse(corruptDecision.canScoreStandardListening)
        assertFalse(corruptDecision.canScoreSensitivePhonetics)
        assertEquals(AudioApprovalTier.UNAPPROVED_OR_MISSING, corruptDecision.approvalTier)
    }

    @Test
    fun childPronunciationRecording_neverInfersSpeechAccuracyOrAwardsMastery() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertFalse(AudioCatalog.canInferChildPronunciationAccuracy("letter_baa_fatha"))
        assertFalse(AudioCatalog.canInferChildPronunciationAccuracy("letter_alif_name"))
        assertFalse(AudioCatalog.canInferChildPronunciationAccuracy(null))

        val recorder = LocalVoiceRecorder(context)
        try {
            composeRule.setContent {
                HuroofiTheme {
                    PronunciationStudioScreen(
                        letterIndex = 1,
                        stars = 3,
                        audioSettings = AudioSettingsState(micRecordingParentApproved = true),
                        voiceRecorder = recorder,
                        onNavigateBack = {}
                    )
                }
            }
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("pronunciation_record_button").performScrollTo().assertIsDisplayed()
            assertFalse(recorder.hasRecording.value)
        } finally {
            recorder.dispose()
        }
    }

    @Test
    fun phoneticScreen_removesMisleadingVoicePackPrompt_andVisualAlternativeEarnsVisualProgressOnly() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val repo = LearningRepository.createForTesting(db)
        repo.seedInitialDataIfNeeded()

        val targetChar = ArabicCurriculum.letters[0].char // round 0
        val word1Round1 = ArabicCurriculum.letters[3].let { AudioCatalog.getLetterBundle(it.char)!! }

        try {
            composeRule.setContent {
                HuroofiTheme {
                    PhoneticDiscriminationScreen(
                        initialLetterIndex = 0,
                        stars = 0,
                        ttsArabicStatus = TtsArabicStatus.MISSING_LANGUAGE_DATA,
                        onNavigateBack = {},
                        onRecordAttempt = { attemptId, targetId, skillType, activityType, isCorrect, linkedChar, claimKey ->
                            runBlocking {
                                repo.recordLearningAttempt(
                                    AttemptInput(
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

            // Round 0 & 1 work offline even with MISSING_LANGUAGE_DATA without warning banners
            composeRule.onNodeWithTag("phonetic_tts_warning_banner").assertDoesNotExist()
            composeRule.onNodeWithText(targetChar).performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("phonetic_next_button").performScrollTo().performClick()
            composeRule.waitForIdle()

            composeRule.onNodeWithTag("phonetic_tts_warning_banner").assertDoesNotExist()
            composeRule.onNodeWithTag("phonetic_choice_0").performScrollTo().performClick()
            composeRule.waitForIdle()
            // Ensure round 1 advances cleanly
            val nextNodes = composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("phonetic_next_button")).fetchSemanticsNodes()
            if (nextNodes.isEmpty()) {
                // Click remaining choices until correct option found
                for (i in 1..2) {
                    val stillMissingNext = composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("phonetic_next_button")).fetchSemanticsNodes().isEmpty()
                    if (stillMissingNext) {
                        composeRule.onNodeWithTag("phonetic_choice_$i").performScrollTo().performClick()
                        composeRule.waitForIdle()
                    }
                }
            }
            composeRule.onNodeWithTag("phonetic_next_button").performScrollTo().performClick()
            composeRule.waitForIdle()

            // Round 2 (CONFUSABLE_PAIR) shows accurate banner (NO voice pack download prompt!)
            composeRule.onNodeWithTag("phonetic_tts_warning_banner").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithText("حِزْمَةِ الصَّوْتِ الْعَرَبِيَّةِ", substring = true).assertDoesNotExist()
            composeRule.onNodeWithText("بَشَرِيٍّ", substring = true).assertDoesNotExist()

            // Direct listening guess MUST NOT grant listening mastery for unreviewed confusable pair
            val attemptsBeforeGuess = repo.recentAttemptsFlow.first().size
            composeRule.onNodeWithTag("phonetic_choice_0").performScrollTo().performClick()
            composeRule.waitForIdle()
            assertEquals(attemptsBeforeGuess, repo.recentAttemptsFlow.first().size)

            // If we guessed right in direct mode it already moved to Next; check if banner still visible -> if wrong, switch to visual alternative!
            val hasVisualSwitch = composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("phonetic_switch_visual_alternative")).fetchSemanticsNodes().isNotEmpty()
            if (hasVisualSwitch) {
                composeRule.onNodeWithTag("phonetic_switch_visual_alternative").performScrollTo().performClick()
                composeRule.waitForIdle()
                composeRule.onNodeWithTag("phonetic_visual_clue_box").performScrollTo().assertIsDisplayed()

                // Solve via visual alternative path -> records SIMILAR_LETTER_QUIZ (NOT PHONETIC_DISCRIMINATION!)
                val countBeforeVisual = repo.recentAttemptsFlow.first().size
                for (i in 0..2) {
                    val stillNotAnswered = composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("phonetic_next_button")).fetchSemanticsNodes().isEmpty()
                    if (stillNotAnswered) {
                        composeRule.onNodeWithTag("phonetic_choice_$i").performScrollTo().performClick()
                        composeRule.waitForIdle()
                    }
                }
                val afterVisual = repo.recentAttemptsFlow.first()
                assertTrue(afterVisual.size > countBeforeVisual)
                val latestCorrect = afterVisual.first { it.isCorrect && it.activityType == ActivityType.SIMILAR_LETTER_QUIZ.name }
                assertEquals(SkillType.SIMILAR_LETTERS_DISCRIMINATION.name, latestCorrect.skillType)
                assertNotNull(word1Round1.word1)
            }
        } finally {
            db.close()
        }
    }

    @Test
    fun readingCastleSensitiveRooms_offerVisualAlternativeThatAdvancesProgressWithoutFakeListeningMastery() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val repo = LearningRepository.createForTesting(db)
        repo.seedInitialDataIfNeeded()

        try {
            composeRule.setContent {
                HuroofiTheme(reduceMotion = true, animationsActive = false) {
                    ReadingCastleHostScreen(
                        stars = 0,
                        initialRoomId = ReadingRoomId.HARAKAT_ROOM,
                        lettersProgress = emptyList(),
                        skillProgress = emptyList(),
                        readingProgress = ReadingCastleProgressState(),
                        ttsArabicStatus = TtsArabicStatus.MISSING_LANGUAGE_DATA,
                        onNavigateBack = {},
                        onNavigateHome = {},
                        onPlayClip = { _, _ -> },
                        onSpeakText = {},
                        onStopAudio = {},
                        onSaveRoomSession = { _, _, _ -> },
                        onRecordOutcome = { _, targetId, skillType, activityType, isCorrect, _, _, linkedChar, rewardClaimKey, starsToAward, _ ->
                            runBlocking {
                                repo.recordLearningAttempt(
                                    AttemptInput(
                                        attemptId = "${activityType.name}_${targetId}_${System.nanoTime()}",
                                        targetId = targetId,
                                        skillType = skillType,
                                        activityType = activityType,
                                        isCorrect = isCorrect,
                                        linkedLetterChar = linkedChar
                                    )
                                )
                                if (isCorrect && rewardClaimKey != null && starsToAward > 0) {
                                    repo.claimRewardOnce(rewardClaimKey, starsToAward)
                                }
                            }
                        }
                    )
                }
            }
            composeRule.waitForIdle()

            // Room banner does not ask to install TTS voice pack
            composeRule.onNodeWithText(TtsArabicStatus.MISSING_LANGUAGE_DATA.labelAr, substring = true).assertDoesNotExist()

            // Harakat LISTEN_MATCH blocks unearned listening score, but offers one-tap switch to visual mode
            composeRule.onNodeWithTag("harakat_room_mode_LISTEN_MATCH").performScrollTo().performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("harakat_option_fatha").performScrollTo().performClick()
            composeRule.waitForIdle()
            assertEquals(0, repo.recentAttemptsFlow.first().size)

            // Switch to visual alternative -> itemIdx advanced from 0 to 1 (DAMMA), earns HARAKAT progress & stars cleanly
            composeRule.onNodeWithTag("harakat_switch_visual_mode").performScrollTo().performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("harakat_option_damma").performScrollTo().performClick()
            composeRule.waitForIdle()

            val attemptsAfterHarakat = repo.recentAttemptsFlow.first()
            assertEquals(1, attemptsAfterHarakat.size)
            assertEquals(SkillType.HARAKAT.name, attemptsAfterHarakat[0].skillType)
            assertTrue(attemptsAfterHarakat[0].isCorrect)
            assertEquals(2, repo.profileFlow.first()?.stars)

            // Duplicate claim check on Madd room alternative path (pairIdx advanced from 0 to 1 -> WAAW_MADD)
            composeRule.onNodeWithTag("reading_room_back").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("reading_room_madd_room").performScrollTo().performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("madd_room_mode_HEAR_AND_COMPARE").performScrollTo().performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("madd_compare_long").performScrollTo().performClick()
            composeRule.waitForIdle()
            assertEquals(1, repo.recentAttemptsFlow.first().size) // still 1, not incremented

            composeRule.onNodeWithTag("madd_switch_visual_mode").performScrollTo().performClick()
            composeRule.waitForIdle()
            val nextMaddKindId = com.example.reading.ArabicSyllableCatalog.maddPairs[1].maddKind.id
            composeRule.onNodeWithTag("madd_kind_option_$nextMaddKindId").performScrollTo().performClick()
            composeRule.waitForIdle()
            assertTrue(repo.recentAttemptsFlow.first().any { it.skillType == SkillType.MADD_DISCRIMINATION.name && it.isCorrect })
            assertEquals(5, repo.profileFlow.first()?.stars)
        } finally {
            db.close()
        }
    }

    @Test
    fun wordsRoom_differentiatesFlaggedWordsFromValidOfflineWords() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val flaggedBrother = ArabicVocabularyCatalog.allWords.firstOrNull { it.audioClipId == "vocab_w_brother" }
        assertNotNull(flaggedBrother)

        // Flagged word must be blocked from standard listening evaluation even when bundled & offline
        val flaggedDecision = AudioCatalog.evaluateUsagePolicy(context, "vocab_w_brother", TtsArabicStatus.READY_OFFLINE)
        assertTrue(flaggedDecision.isBundledValid)
        assertTrue(flaggedDecision.hasUnresolvedReviewFlag)
        assertFalse(flaggedDecision.canScoreStandardListening)

        // Clean sibling word in same catalog is eligible offline
        val validWord = ArabicVocabularyCatalog.allWords.first { it.audioClipId !in eightAsrFlaggedClipIds }
        val validDecision = AudioCatalog.evaluateUsagePolicy(context, validWord.audioClipId, TtsArabicStatus.MISSING_LANGUAGE_DATA)
        assertTrue(validDecision.isBundledValid)
        assertFalse(validDecision.hasUnresolvedReviewFlag)
        assertTrue(validDecision.canScoreStandardListening)
    }
}
