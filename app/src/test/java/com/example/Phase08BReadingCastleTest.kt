package com.example

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.audio.AudioCatalog
import com.example.audio.TtsArabicStatus
import com.example.data.curriculum.ArabicVocabularyCatalog
import com.example.data.local.AppDatabase
import com.example.data.local.KidProfileEntity
import com.example.data.local.LetterProgressEntity
import com.example.data.model.ArabicCurriculum
import com.example.data.repository.LearningRepository
import com.example.engine.ActivityType
import com.example.engine.AttemptInput
import com.example.engine.LearningEngine
import com.example.engine.MasteryCalculator
import com.example.engine.SkillType
import com.example.game.AdaptiveChallengeGenerator
import com.example.game.EducationalGameEngine
import com.example.game.GameDifficulty
import com.example.game.GameType
import com.example.reading.ArabicReadingEngine
import com.example.reading.ArabicSentenceCatalog
import com.example.reading.ArabicSyllableCatalog
import com.example.reading.ComprehensionCategory
import com.example.reading.HarakaKind
import com.example.reading.MaddKind
import com.example.reading.ReadingCastleProgressState
import com.example.reading.ReadingComprehensionCatalog
import com.example.reading.ReadingInteractionMode
import com.example.reading.ReadingPreferencesRepository
import com.example.reading.ReadingRoomId
import com.example.reading.SentenceExerciseMode
import com.example.reading.WordExerciseMode
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.reading.ReadingCastleHostScreen
import com.example.ui.theme.HuroofiTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import kotlin.random.Random

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Phase08BReadingCastleTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun createInMemoryRepo(): Pair<AppDatabase, LearningRepository> {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        return db to LearningRepository.createForTesting(db)
    }

    @Test
    fun sentenceCatalog_containsAtLeast100UniqueVocalizedSentencesAcrossLevels1To3() {
        val all = ArabicSentenceCatalog.allSentences
        assertTrue("Expected >= 100 sentences, found ${all.size}", all.size >= 100)
        assertEquals(all.size, all.map { it.id }.distinct().size)
        assertEquals(all.size, all.map { it.text }.distinct().size)

        listOf(1, 2, 3).forEach { lvl ->
            val levelSentences = ArabicSentenceCatalog.sentencesForLevel(lvl)
            assertTrue("Level $lvl should have >= 30 sentences", levelSentences.size >= 30)
        }

        val diacriticRegex = Regex("[\u064B-\u0652]")
        all.forEach { sentence ->
            assertTrue("Sentence ${sentence.id} should be vocalized", diacriticRegex.containsMatchIn(sentence.text))
            assertTrue("Sentence ${sentence.id} must have >= 2 words", sentence.wordsRightToLeft.size >= 2)
            assertTrue("Sentence ${sentence.id} must link prerequisite letters", sentence.prerequisiteLetterChars.isNotEmpty())
        }
    }

    @Test
    fun readingEngine_phonologicalSyllabification_keepsSukunAndMaddWithPrecedingConsonant() {
        // Sukun words: never isolate a Sukun consonant alone
        assertEquals(listOf("مَكْ", "تَ", "بٌ"), ArabicReadingEngine.segmentWordPhonologically("مَكْتَبٌ"))
        assertEquals(listOf("شَمْ", "سٌ"), ArabicReadingEngine.segmentWordPhonologically("شَمْسٌ"))
        assertEquals(listOf("مَوْ", "زٌ"), ArabicReadingEngine.segmentWordPhonologically("مَوْزٌ"))

        // Madd words: Madd ا / و / ي stay attached to preceding consonant
        assertEquals(listOf("بَا", "بٌ"), ArabicReadingEngine.segmentWordPhonologically("بَابٌ"))
        assertEquals(listOf("فِي", "لٌ"), ArabicReadingEngine.segmentWordPhonologically("فِيلٌ"))
        assertEquals(listOf("حُو", "تٌ"), ArabicReadingEngine.segmentWordPhonologically("حُوتٌ"))
        assertEquals(listOf("كِ", "تَا", "بٌ"), ArabicReadingEngine.segmentWordPhonologically("كِتَابٌ"))

        // Unlisted word fallback phonological segmentation
        assertEquals(listOf("بَيْ", "تٌ"), ArabicReadingEngine.segmentWordPhonologically("بَيْتٌ"))

        // Sukun rules & Alif/Hamza orthography
        assertFalse(ArabicReadingEngine.isValidContextualSukunSyllable("بْ"))
        assertTrue(ArabicReadingEngine.isValidContextualSukunSyllable("أَبْ"))
        assertNull(ArabicReadingEngine.applyHarakaToLetter("ب", HarakaKind.SUKUN_IN_CONTEXT))
        assertEquals("أَ", ArabicReadingEngine.applyHarakaToLetter("أ", HarakaKind.FATHA))
        assertEquals("أُ", ArabicReadingEngine.applyHarakaToLetter("أ", HarakaKind.DAMMA))
        assertEquals("إِ", ArabicReadingEngine.applyHarakaToLetter("أ", HarakaKind.KASRA))
    }

    @Test
    fun readingEngine_rtlJoiningAndMaddDetection_enforceArabicPhonology() {
        val rtlWord = ArabicReadingEngine.assembleRtlSegments(listOf("مَكْ", "تَ", "بٌ"), isSentence = false)
        assertTrue(rtlWord.startsWith("م"))
        assertTrue(
            ArabicReadingEngine.matchesRtlOrder(
                listOf("كِ", "تَا", "بٌ"),
                listOf("كِ", "تَا", "بٌ")
            )
        )
        assertFalse(
            ArabicReadingEngine.matchesRtlOrder(
                listOf("بٌ", "تَا", "كِ"),
                listOf("كِ", "تَا", "بٌ")
            )
        )

        assertTrue(ArabicReadingEngine.wordContainsMaddKind("بَابٌ", MaddKind.ALIF_MADD))
        assertTrue(ArabicReadingEngine.wordContainsMaddKind("بُومَةٌ", MaddKind.WAAW_MADD))
        assertTrue(ArabicReadingEngine.wordContainsMaddKind("فِيلٌ", MaddKind.YAA_MADD))
        assertFalse(ArabicReadingEngine.wordContainsMaddKind("أَسَدٌ", MaddKind.ALIF_MADD))
        assertFalse(ArabicReadingEngine.wordContainsMaddKind("يَدٌ", MaddKind.YAA_MADD))
        assertEquals(MaddKind.WAAW_MADD, ArabicReadingEngine.detectMaddInSyllable("بُو"))
        assertNull(ArabicReadingEngine.detectMaddInSyllable("بُ"))
    }

    @Test
    fun wordsChallenges_strictlyRestrictPictureModesToVerifiedArtwork() {
        val unverifiedWord = ArabicVocabularyCatalog.wordsWithoutArtwork().first()
        val matchImageQ = ArabicReadingEngine.buildWordChallenge(
            entry = unverifiedWord,
            mode = WordExerciseMode.MATCH_WORD_TO_IMAGE
        )
        assertTrue(matchImageQ.entry.hasVerifiedVisualAsset)
        assertTrue(matchImageQ.optionEntries.isNotEmpty())
        assertTrue(matchImageQ.optionEntries.all { it.hasVerifiedVisualAsset && !it.visualAssetKey.isNullOrBlank() })

        val verifiedWord = ArabicVocabularyCatalog.wordsWithVerifiedArtwork().first()
        val imageToWordQ = ArabicReadingEngine.buildWordChallenge(
            entry = verifiedWord,
            mode = WordExerciseMode.MATCH_IMAGE_TO_WORD
        )
        assertTrue(imageToWordQ.entry.hasVerifiedVisualAsset)
        assertEquals(3, imageToWordQ.optionEntries.size)
        assertTrue(imageToWordQ.optionEntries.all { it.hasVerifiedVisualAsset })
    }

    @Test
    fun comprehensionCatalog_coversAll8CategoriesWith3DistinctOptions() {
        val all = ReadingComprehensionCatalog.allChallenges
        val coveredCategories = all.map { it.category }.toSet()
        assertEquals(ComprehensionCategory.values().toSet(), coveredCategories)

        all.forEach { challenge ->
            assertEquals("Challenge ${challenge.id} must have 3 options", 3, challenge.options.size)
            assertEquals("Challenge ${challenge.id} must have exactly 1 correct option", 1, challenge.options.count { it.isCorrect })
            assertEquals(3, challenge.options.map { it.sceneSpec.kind }.distinct().size)
        }
    }

    @Test
    fun masteryCalculatorAndRewards_preventAssistedMasteryAndDuplicateStars() = runBlocking {
        val (db, repo) = createInMemoryRepo()
        try {
            repo.seedInitialDataIfNeeded()
            val now = 50_000L

            // Repeatedly answering with heavy Robo hints (assistanceLevel = 2) MUST NEVER reach 80% mastery
            repeat(5) { idx ->
                repo.recordLearningAttempt(
                    AttemptInput(
                        attemptId = "assisted_$idx",
                        targetId = "syl_assisted",
                        skillType = SkillType.SYLLABLE_READING,
                        activityType = ActivityType.READING_SYLLABLE_BLENDING,
                        isCorrect = true,
                        assistanceLevel = 2,
                        timestamp = now + idx
                    ),
                    nowMillis = now + idx
                )
            }
            val assistedSkill = repo.allSkillProgressFlow.first()
                .first { it.skillKey == "${SkillType.SYLLABLE_READING.name}:syl_assisted" }
            assertTrue(
                "Assisted mastery (${assistedSkill.masteryPercent}) must stay below 80",
                assistedSkill.masteryPercent < MasteryCalculator.MASTERY_THRESHOLD
            )

            // Unassisted independent attempts with multi-activity evidence can reach >= 80%
            val activities = listOf(
                ActivityType.READING_WORD_PRACTICE,
                ActivityType.READING_COMPREHENSION_PRACTICE
            )
            repeat(5) { idx ->
                repo.recordLearningAttempt(
                    AttemptInput(
                        attemptId = "unassisted_$idx",
                        targetId = "word_independent",
                        skillType = SkillType.WORD_COMPREHENSION,
                        activityType = activities[idx % activities.size],
                        isCorrect = true,
                        assistanceLevel = 0,
                        timestamp = now + idx
                    ),
                    nowMillis = now + idx
                )
            }
            val independentSkill = repo.allSkillProgressFlow.first()
                .first { it.skillKey == "${SkillType.WORD_COMPREHENSION.name}:word_independent" }
            assertTrue(
                "Independent multi-activity mastery (${independentSkill.masteryPercent}) should reach >= 80",
                independentSkill.masteryPercent >= MasteryCalculator.MASTERY_THRESHOLD
            )

            // Non-duplicate star claims
            val firstClaim = repo.claimRewardOnce("rc_test_claim_1", starsToAward = 3)
            val duplicateClaim = repo.claimRewardOnce("rc_test_claim_1", starsToAward = 3)
            assertTrue(firstClaim)
            assertFalse(duplicateClaim)
            assertEquals(3, repo.profileFlow.first()?.stars)
        } finally {
            db.close()
        }
    }

    @Test
    fun offlineAudioGuard_blocksListeningScoringWhenArabicTtsMissingAndNoLocalClip() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        // No local clip + no offline TTS -> listening scoring stays blocked
        assertFalse(AudioCatalog.isLocalAssetBundled(context, "phase10b3_nonexistent_clip"))
        assertFalse(
            ArabicReadingEngine.canScoreListeningExercise(
                context = context,
                clipId = "phase10b3_nonexistent_clip",
                ttsStatus = TtsArabicStatus.MISSING_LANGUAGE_DATA
            )
        )
        assertFalse(
            ArabicReadingEngine.canScoreListeningExercise(
                context = context,
                clipId = null,
                ttsStatus = TtsArabicStatus.UNSUPPORTED
            )
        )
        // reading_s_001 is now a bundled local clip (Phase 10B.3), so it works offline without TTS
        assertTrue(AudioCatalog.isLocalAssetBundled(context, "reading_s_001"))
        assertTrue(
            ArabicReadingEngine.canScoreListeningExercise(
                context = context,
                clipId = "reading_s_001",
                ttsStatus = TtsArabicStatus.MISSING_LANGUAGE_DATA
            )
        )
        assertTrue(
            ArabicReadingEngine.canScoreListeningExercise(
                context = context,
                clipId = "reading_s_001",
                ttsStatus = TtsArabicStatus.UNSUPPORTED
            )
        )
        assertTrue(
            ArabicReadingEngine.canScoreListeningExercise(
                context = context,
                clipId = "reading_s_001",
                ttsStatus = TtsArabicStatus.READY_OFFLINE
            )
        )
    }

    @Test
    fun readingPreferencesAndRoomRouting_persistAcrossReopenAndRecommendCastleRooms(): Unit = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dsFile = File(context.filesDir, "datastore/test_phase08b_reading_prefs.preferences_pb")
        dsFile.parentFile?.mkdirs()
        dsFile.delete()

        val ds1 = PreferenceDataStoreFactory.create(produceFile = { dsFile })
        val repo1 = ReadingPreferencesRepository.createForTesting(ds1)
        repo1.recordRoomOutcome(
            roomId = ReadingRoomId.MADD_ROOM,
            itemId = "madd_baa_alif",
            isCorrect = false,
            usedHint = true,
            independentRead = false,
            completedStageKey = null
        )
        repo1.saveRoomSession(ReadingRoomId.SENTENCES_ROOM, SentenceExerciseMode.ORDER_WORDS_RTL.name, 7)
        repo1.recordRoomOutcome(
            roomId = ReadingRoomId.SENTENCES_ROOM,
            itemId = "s_001",
            isCorrect = true,
            usedHint = false,
            independentRead = true,
            completedStageKey = "sent_lvl_1"
        )

        val savedState = repo1.progressFlow.first()
        assertEquals(ReadingRoomId.SENTENCES_ROOM, savedState.currentRoomId)
        assertEquals(7, savedState.activeItemIndexByRoom[ReadingRoomId.SENTENCES_ROOM.id])
        assertTrue("s_001" in savedState.masteredSentenceIds)
        assertTrue("sent_lvl_1" in savedState.completedRoomStages)
        assertEquals(1, savedState.errorsByRoom[ReadingRoomId.MADD_ROOM.id])
        assertEquals(1, savedState.hintsByRoom[ReadingRoomId.MADD_ROOM.id])

        // LearningEngine routing for Reading Castle activities & step 4 continuation
        assertEquals("reading_castle:harakat_room", LearningEngine.routeForActivity(ActivityType.READING_HARAKAT_PRACTICE))
        assertEquals("reading_castle:madd_room", LearningEngine.routeForActivity(ActivityType.READING_MADD_PRACTICE))
        assertEquals("reading_castle:syllables_room", LearningEngine.routeForActivity(ActivityType.READING_SYLLABLE_BLENDING))
        assertEquals("reading_castle:words_room", LearningEngine.routeForActivity(ActivityType.READING_WORD_PRACTICE))
        assertEquals("reading_castle:sentences_room", LearningEngine.routeForActivity(ActivityType.READING_SENTENCE_PRACTICE))
        assertEquals("reading_castle:comprehension_room", LearningEngine.routeForActivity(ActivityType.READING_COMPREHENSION_PRACTICE))
        assertEquals("reading_castle:comprehension_room", LearningEngine.routeForActivity(ActivityType.READING_LISTENING_CHECK))

        val masteredLetters = ArabicCurriculum.letters.map {
            LetterProgressEntity(it.char, it.name, masteryPercent = 90)
        }
        val masteredSkills = ArabicCurriculum.letters.flatMap { letter ->
            listOf(
                com.example.data.local.SkillProgressEntity("${SkillType.VISUAL_RECOGNITION.name}:${letter.char}", letter.char, SkillType.VISUAL_RECOGNITION.name, masteryPercent = 90, attemptsCount = 3, correctCount = 3, nextReviewTimestamp = Long.MAX_VALUE),
                com.example.data.local.SkillProgressEntity("${SkillType.PHONETIC_RECOGNITION.name}:${letter.char}", letter.char, SkillType.PHONETIC_RECOGNITION.name, masteryPercent = 90, attemptsCount = 3, correctCount = 3, nextReviewTimestamp = Long.MAX_VALUE),
                com.example.data.local.SkillProgressEntity("${SkillType.WRITING.name}:${letter.char}", letter.char, SkillType.WRITING.name, masteryPercent = 90, attemptsCount = 3, correctCount = 3, nextReviewTimestamp = Long.MAX_VALUE)
            )
        }
        val nextAction = LearningEngine.recommendNextActivity(
            profile = KidProfileEntity(lastScreenRoute = "harakat"),
            skillProgressList = masteredSkills,
            letterProgressList = masteredLetters,
            recentAttempts = emptyList(),
            nowMillis = 10_000L
        )
        assertEquals("reading_castle:madd_room", nextAction.destination)
        dsFile.delete()
    }

    @Test
    fun audioCatalog_registersAllReadingCastleClipsWithValidManifestColumns() {
        val clips = AudioCatalog.allClips
        assertEquals(clips.size, clips.map { it.id }.distinct().size)
        assertNotNull(AudioCatalog.getClip("instruction_reading_castle"))
        assertNotNull(AudioCatalog.getClip("reading_room_harakat"))
        assertNotNull(AudioCatalog.getClip("reading_room_comprehension"))
        assertNotNull(AudioCatalog.getClip("reading_s_001"))
        assertNotNull(AudioCatalog.getClip("reading_s_108"))
        assertNotNull(AudioCatalog.getClip("comp_word_meaning_fish"))

        val context = ApplicationProvider.getApplicationContext<Context>()
        val csv = AudioCatalog.exportManifestCsv(context)
        val lines = csv.lines().filter { it.isNotBlank() }
        assertTrue(lines.first().contains("availability_status"))
        assertTrue(lines.first().contains("educational_priority"))
        assertEquals(clips.size + 1, lines.size)
    }

    @Test
    fun adaptiveChallengeGenerator_supportsAll12GamesForBeginnerAndAdvancedReadingProfiles() {
        GameType.values().forEach { gameType ->
            val beginner = EducationalGameEngine.createSession(
                gameType = gameType,
                challengeCount = 6,
                forcedDifficulty = GameDifficulty.BEGINNER,
                random = Random(42)
            )
            assertEquals(6, beginner.challenges.size)

            val advanced = EducationalGameEngine.createSession(
                gameType = gameType,
                challengeCount = 6,
                forcedDifficulty = GameDifficulty.ADVANCED,
                random = Random(99)
            )
            assertEquals(6, advanced.challenges.size)
        }
    }

    @Test
    fun composeUi_homePortalOpensReadingCastleAndAllSixRoomsWorkCleanly() {
        var openedCastleFromHome = false
        val showCastle = mutableStateOf(false)
        val recordedOutcomes = mutableListOf<Triple<ReadingRoomId, SkillType, Boolean>>()

        val profile = KidProfileEntity(name = "نُور", stars = 10, coins = 5, completedOnboarding = true)

        composeRule.setContent {
            HuroofiTheme(reduceMotion = true, animationsActive = false) {
                if (!showCastle.value) {
                    HomeScreen(
                        profile = profile,
                        lettersProgress = emptyList(),
                        soundEnabled = true,
                        onToggleSound = {},
                        onContinueAdventure = {},
                        onOpenLetterLearning = {},
                        onOpenLetterTracing = {},
                        onOpenHarakat = {},
                        onOpenWordsForest = {},
                        onOpenGames = {},
                        onOpenStories = {},
                        onOpenAchievements = {},
                        onOpenParents = {},
                        onSpeak = {},
                        onOpenReadingCastle = {
                            openedCastleFromHome = true
                            showCastle.value = true
                        },
                        readingProgressLabel = "تَقَدُّمٌ 25%"
                    )
                } else {
                    ReadingCastleHostScreen(
                        stars = 10,
                        initialRoomId = null,
                        lettersProgress = emptyList(),
                        skillProgress = emptyList(),
                        readingProgress = ReadingCastleProgressState(),
                        ttsArabicStatus = TtsArabicStatus.MISSING_LANGUAGE_DATA,
                        onNavigateBack = { showCastle.value = false },
                        onNavigateHome = { showCastle.value = false },
                        onPlayClip = { _, _ -> },
                        onSpeakText = {},
                        onStopAudio = {},
                        onSaveRoomSession = { _, _, _ -> },
                        onRecordOutcome = { roomId, _, skillType, _, isCorrect, _, _, _, _, _, _ ->
                            recordedOutcomes.add(Triple(roomId, skillType, isCorrect))
                        }
                    )
                }
            }
        }

        composeRule.waitForIdle()
        // 1. Tap 10th portal on HomeScreen
        composeRule.onNodeWithTag("world_reading_castle").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(openedCastleFromHome)

        // 2. Hub displays offline audio notice, recommended CTA, and all 6 room doors
        composeRule.onNodeWithTag("reading_hub_audio_status_notice").assertIsDisplayed()
        composeRule.onNodeWithTag("reading_hub_recommended_cta").performScrollTo().assertIsDisplayed()
        ReadingRoomId.values().forEach { room ->
            composeRule.onNodeWithTag("reading_room_${room.id}").performScrollTo().assertIsDisplayed()
        }

        // 3. Room 1: Harakat Room -> Hint button -> Discriminate -> Answer
        composeRule.onNodeWithTag("reading_room_harakat_room").performScrollTo().performClick()
        composeRule.waitForIdle()
        // Room intro clip is bundled locally, so no offline-audio warning is shown in the room
        composeRule.onNodeWithTag("reading_audio_offline_notice").assertDoesNotExist()
        composeRule.onNodeWithTag("reading_room_hint_button").performClick()
        composeRule.onNodeWithTag("harakat_room_mode_DISCRIMINATE_MARK").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("harakat_option_fatha").performScrollTo().performClick()
        composeRule.onNodeWithTag("reading_room_back").performClick()
        composeRule.waitForIdle()

        // 4. Room 2: Madd Room
        composeRule.onNodeWithTag("reading_room_madd_room").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("madd_room_mode_SPOT_MADD_IN_WORD").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("madd_kind_option_madd_alif").performScrollTo().performClick()
        composeRule.onNodeWithTag("reading_room_back").performClick()
        composeRule.waitForIdle()

        // 5. Room 3: Syllables Room -> pick chips & verify
        composeRule.onNodeWithTag("reading_room_syllables_room").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("syllables_pool_chip_0").performScrollTo().performClick()
        composeRule.onNodeWithTag("syllables_check_btn").performScrollTo().performClick()
        composeRule.onNodeWithTag("reading_room_back").performClick()
        composeRule.waitForIdle()

        // 6. Room 4: Words Room -> Match Word to Image
        composeRule.onNodeWithTag("reading_room_words_room").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("words_mode_MATCH_WORD_TO_IMAGE").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("words_option_0").performScrollTo().performClick()
        composeRule.onNodeWithTag("reading_room_back").performClick()
        composeRule.waitForIdle()

        // 7. Room 5: Sentences Room -> Tappable word chip & answer option
        composeRule.onNodeWithTag("reading_room_sentences_room").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sentences_word_chip_0").performScrollTo().performClick()
        composeRule.onNodeWithTag("sentences_option_0").performScrollTo().performClick()
        composeRule.onNodeWithTag("reading_room_back").performClick()
        composeRule.waitForIdle()

        // 8. Room 6: Comprehension Room -> Written & Listening notice + select cartoon scene
        composeRule.onNodeWithTag("reading_room_comprehension_room").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("comp_cat_SPATIAL_RELATION").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("comp_mode_${ReadingInteractionMode.SPOKEN_LISTENING.name}").performScrollTo().performClick()
        composeRule.waitForIdle()
        // Listening item clip is bundled locally, so the offline-listening notice is not needed
        composeRule.onNodeWithTag("comp_listen_offline_notice").assertDoesNotExist()
        composeRule.onNodeWithTag("comp_mode_${ReadingInteractionMode.WRITTEN_READING.name}").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("comp_option_0").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Confirm outcomes were recorded from real interactive rooms
        assertTrue(recordedOutcomes.any { it.first == ReadingRoomId.HARAKAT_ROOM && it.second == SkillType.HARAKAT })
        assertTrue(recordedOutcomes.any { it.first == ReadingRoomId.MADD_ROOM && it.second == SkillType.MADD_DISCRIMINATION })
        assertTrue(recordedOutcomes.any { it.first == ReadingRoomId.SYLLABLES_ROOM && it.second == SkillType.SYLLABLE_READING })
        assertTrue(recordedOutcomes.any { it.first == ReadingRoomId.WORDS_ROOM && it.second == SkillType.WORD_COMPREHENSION })
        assertTrue(recordedOutcomes.any { it.first == ReadingRoomId.SENTENCES_ROOM && it.second == SkillType.SENTENCE_READING })
        assertTrue(recordedOutcomes.any { it.first == ReadingRoomId.COMPREHENSION_ROOM && it.second == SkillType.READING_COMPREHENSION })
    }
}
