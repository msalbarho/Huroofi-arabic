package com.example

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.audio.AudioCatalog
import com.example.audio.AudioCategory
import com.example.audio.TtsArabicStatus
import com.example.data.local.AppDatabase
import com.example.data.local.LetterProgressEntity
import com.example.data.local.SkillProgressEntity
import com.example.data.model.ArabicCurriculum
import com.example.data.repository.LearningRepository
import com.example.engine.ActivityType
import com.example.engine.AttemptInput
import com.example.engine.LearningEngine
import com.example.engine.MasteryCalculator
import com.example.engine.SkillType
import com.example.game.AdaptiveChallengeGenerator
import com.example.game.EducationalGameEngine
import com.example.game.GameType
import com.example.story.ArabicStoryCatalog
import com.example.story.StoryLevel
import com.example.story.StoryPreferencesRepository
import com.example.story.StoryProgressState
import com.example.story.StoryQuestionType
import com.example.story.StoryReadingMode
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.StoriesScreen
import com.example.ui.theme.HuroofiTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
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
class Phase08CStoryLibraryTest {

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
    fun storyCatalog_has20VocalizedStoriesAcross3LevelsAndAllQuestionTypes() {
        val allStories = ArabicStoryCatalog.allStories
        assertEquals(20, allStories.size)
        assertEquals(20, ArabicCurriculum.stories.size)
        assertEquals(allStories.size, allStories.map { it.id }.distinct().size)

        val level1 = ArabicStoryCatalog.byLevel(StoryLevel.LEVEL_1)
        val level2 = ArabicStoryCatalog.byLevel(StoryLevel.LEVEL_2)
        val level3 = ArabicStoryCatalog.byLevel(StoryLevel.LEVEL_3)
        assertEquals(8, level1.size)
        assertEquals(7, level2.size)
        assertEquals(5, level3.size)

        assertEquals("story_1 must keep 3 pages for legacy UI", 3, allStories.first().pages.size)
        level1.forEach { assertTrue("${it.id} page count ${it.pages.size}", it.pages.size in 3..4) }
        level2.forEach { assertTrue("${it.id} page count ${it.pages.size}", it.pages.size in 4..6) }
        level3.forEach { assertTrue("${it.id} page count ${it.pages.size}", it.pages.size in 5..8) }

        val diacriticRegex = Regex("[\u064B-\u0652]")
        allStories.forEach { story ->
            assertTrue("${story.id} must have title tashkeel", diacriticRegex.containsMatchIn(story.titleAr))
            assertTrue("${story.id} must have >= 2 questions", story.questions.size in 2..4)
            story.pages.forEach { page ->
                assertTrue("${page.id} text must be vocalized", diacriticRegex.containsMatchIn(page.textAr))
                assertEquals("${page.id} audio text must match display text", page.textAr, page.spokenAudioText)
                assertTrue("${page.id} must have tappable words", page.tappableWords.isNotEmpty())
            }
            story.questions.forEach { q ->
                assertEquals(q.promptAr, q.spokenPromptAr)
                assertTrue("${q.id} must have hint", q.hintAr.isNotBlank())
                if (q.type == StoryQuestionType.SEQUENCE_ORDER) {
                    assertTrue("${q.id} sequence needs >= 3 steps", q.sequenceExpectedIds.size >= 3)
                    val optIds = q.options.map { it.id }.toSet()
                    assertTrue(q.sequenceExpectedIds.all { it in optIds })
                } else {
                    assertTrue("${q.id} options >= 2", q.options.size >= 2)
                    assertEquals("${q.id} must have 1 correct option", 1, q.options.count { it.isCorrect })
                }
            }
        }

        val coveredQuestionTypes = allStories.flatMap { it.questions }.map { it.type }.toSet()
        assertEquals(StoryQuestionType.values().toSet(), coveredQuestionTypes)
    }

    @Test
    fun learningEngine_respectsLevel3ReadinessAndRecommendsAppropriateMode() {
        val beginnerLetters = emptyList<LetterProgressEntity>()
        val beginnerSkills = emptyList<SkillProgressEntity>()
        assertFalse(LearningEngine.isReadyForLevel3IndependentReading(beginnerLetters, beginnerSkills))

        val beginnerRec = LearningEngine.recommendStoryForLearner(
            letterProgressList = beginnerLetters,
            skillProgressList = beginnerSkills,
            storyState = StoryProgressState()
        )
        assertEquals(StoryLevel.LEVEL_1, beginnerRec.story.level)
        assertFalse(beginnerRec.isLevel3IndependentReady)
        assertEquals(StoryReadingMode.READ_TO_ME, beginnerRec.suggestedMode)

        // Learner with 12 mastered letters and strong word-reading skill unlocks Level 3 independent reading
        val advancedLetters = ArabicCurriculum.letters.take(12).map { letter ->
            LetterProgressEntity(
                char = letter.char,
                letterName = letter.name,
                masteryPercent = 88,
                lastPracticedTime = 1_000L
            )
        }
        val advancedSkills = listOf(
            SkillProgressEntity(
                skillKey = "${SkillType.WORD_KNOWLEDGE.name}:sample",
                targetId = "sample",
                skillType = SkillType.WORD_KNOWLEDGE.name,
                masteryPercent = 75,
                attemptsCount = 4,
                correctCount = 4
            )
        )
        assertTrue(LearningEngine.isReadyForLevel3IndependentReading(advancedLetters, advancedSkills))

        // Mark all Level 1 & Level 2 stories done so Level 3 is the next recommendation
        val l1AndL2Completed = ArabicStoryCatalog.allStories
            .filter { it.level != StoryLevel.LEVEL_3 }
            .map { it.id }
            .toSet()
        val advancedRec = LearningEngine.recommendStoryForLearner(
            letterProgressList = advancedLetters,
            skillProgressList = advancedSkills,
            storyState = StoryProgressState(completedStoryIds = l1AndL2Completed)
        )
        assertTrue(advancedRec.isLevel3IndependentReady)
        assertEquals(StoryLevel.LEVEL_3, advancedRec.story.level)
        assertEquals(StoryReadingMode.READ_MYSELF, advancedRec.suggestedMode)
    }

    @Test
    fun storyPreferencesRepository_persistsProgressFavoritesBadgesDecorAndVocab() = runBlocking {
        val tempFile = File.createTempFile("huroofi_story_prefs_test", ".preferences_pb").apply { deleteOnExit() }
        val dataStore = PreferenceDataStoreFactory.create(produceFile = { tempFile })
        val prefsRepo = StoryPreferencesRepository.createForTesting(dataStore)

        val story1 = ArabicStoryCatalog.allStories.first()
        prefsRepo.saveStoryPage(story1.id, 2)
        prefsRepo.setReadingMode(story1.id, StoryReadingMode.READ_MYSELF)
        prefsRepo.toggleFavorite(story1.id)
        prefsRepo.recordHintOrWordTap(story1.id, "أَسَدٌ")

        val stateBeforeComplete = prefsRepo.progressFlow.first()
        assertEquals(story1.id, stateBeforeComplete.currentStoryId)
        assertEquals(2, stateBeforeComplete.lastPageByStory[story1.id])
        assertEquals(StoryReadingMode.READ_MYSELF, stateBeforeComplete.readingModeByStory[story1.id])
        assertTrue(story1.id in stateBeforeComplete.favoriteStoryIds)
        assertTrue("أَسَدٌ" in stateBeforeComplete.wordsNeedingReview)
        assertEquals(1, stateBeforeComplete.hintsUsedByStory[story1.id])

        // Complete story cleanly with hintsUsed = 0 -> independent mastery + badge + decor + vocab
        prefsRepo.recordStoryCompletion(
            story = story1,
            correctQuestionsCount = story1.questions.size,
            totalQuestionsCount = story1.questions.size,
            modeUsed = StoryReadingMode.READ_MYSELF,
            hintsUsedInSession = 0
        )

        val completedState = prefsRepo.progressFlow.first()
        assertTrue(story1.id in completedState.completedStoryIds)
        assertTrue(story1.id in completedState.independentCompletedStoryIds)
        assertTrue("story_badge_small_reader" in completedState.unlockedBadgeIds)
        assertTrue("decor_lantern" in completedState.unlockedDecorIds)
        assertTrue(story1.targetVocabIds.all { it in completedState.unlockedStoryVocabIds })
        assertEquals(true, completedState.comprehensionByStory[story1.id]?.completedIndependently)
    }

    @Test
    fun masteryCalculator_strictlySeparatesStoryListeningGuidedAndIndependentReading() = runBlocking {
        val (db, repo) = createInMemoryRepo()
        try {
            repo.seedInitialDataIfNeeded()
            val now = 90_000L

            // 1. Listening mode ONLY -> populates LISTENING_COMPREHENSION, NEVER READING_COMPREHENSION
            repeat(5) { idx ->
                repo.recordLearningAttempt(
                    AttemptInput(
                        attemptId = "listen_$idx",
                        targetId = "story_1_q1",
                        skillType = SkillType.LISTENING_COMPREHENSION,
                        activityType = ActivityType.STORY_LISTENING,
                        isCorrect = true,
                        assistanceLevel = 0,
                        timestamp = now + idx
                    ),
                    nowMillis = now + idx
                )
            }
            val skillsAfterListening = repo.allSkillProgressFlow.first()
            assertTrue(skillsAfterListening.any { it.skillType == SkillType.LISTENING_COMPREHENSION.name && it.targetId == "story_1_q1" })
            assertFalse(skillsAfterListening.any { it.skillType == SkillType.READING_COMPREHENSION.name && it.targetId == "story_1_q1" })

            // 2. Guided story reading ONLY -> even with 0 hints and 5/5 correct, READING_COMPREHENSION MUST stay < 80
            repeat(5) { idx ->
                repo.recordLearningAttempt(
                    AttemptInput(
                        attemptId = "guided_$idx",
                        targetId = "story_2_q1",
                        skillType = SkillType.READING_COMPREHENSION,
                        activityType = ActivityType.STORY_GUIDED_READING,
                        isCorrect = true,
                        assistanceLevel = 0,
                        timestamp = now + idx
                    ),
                    nowMillis = now + idx
                )
            }
            val guidedReadSkill = repo.allSkillProgressFlow.first()
                .first { it.skillKey == "${SkillType.READING_COMPREHENSION.name}:story_2_q1" }
            assertTrue(
                "Guided reading comprehension (${guidedReadSkill.masteryPercent}) must stay below 80",
                guidedReadSkill.masteryPercent < MasteryCalculator.MASTERY_THRESHOLD
            )

            // 3. Independent story reading + second reading activity reaches >= 80%
            val independentActivities = listOf(
                ActivityType.STORY_INDEPENDENT_READING,
                ActivityType.READING_COMPREHENSION_PRACTICE
            )
            repeat(5) { idx ->
                repo.recordLearningAttempt(
                    AttemptInput(
                        attemptId = "indep_$idx",
                        targetId = "story_3_q1",
                        skillType = SkillType.READING_COMPREHENSION,
                        activityType = independentActivities[idx % 2],
                        isCorrect = true,
                        assistanceLevel = 0,
                        timestamp = now + idx
                    ),
                    nowMillis = now + idx
                )
            }
            val indepSkill = repo.allSkillProgressFlow.first()
                .first { it.skillKey == "${SkillType.READING_COMPREHENSION.name}:story_3_q1" }
            assertTrue(
                "Independent reading comprehension (${indepSkill.masteryPercent}) should reach >= 80",
                indepSkill.masteryPercent >= MasteryCalculator.MASTERY_THRESHOLD
            )

            // 4. Duplicate reward prevention for story claims
            assertTrue(repo.claimRewardOnce("story_complete_story_1", starsToAward = 5))
            assertFalse(repo.claimRewardOnce("story_complete_story_1", starsToAward = 5))
            assertEquals(5, repo.profileFlow.first()?.stars)
        } finally {
            db.close()
        }
    }

    @Test
    fun adaptiveChallengeGenerator_andAudioCatalog_integrateStoryContentCleanly() {
        val storyVocabIds = setOf("v_asad", "v_samaka", "v_qamar", "w_rabbit")
        val snapshot = AdaptiveChallengeGenerator.buildLearnerSnapshot(
            lettersProgress = emptyList(),
            skillProgress = emptyList(),
            recentAttempts = emptyList(),
            unlockedStoryVocabIds = storyVocabIds
        )
        val storyPool = AdaptiveChallengeGenerator.storyVocabWordPool(snapshot)
        assertTrue(storyPool.any { it.id == "w_fish" })
        assertTrue(storyPool.any { it.id == "w_moon" })
        assertTrue(storyPool.any { it.id == "w_rabbit" })

        val wordTrainSession = EducationalGameEngine.createSession(
            gameType = GameType.WORD_TRAIN,
            unlockedStoryVocabIds = storyVocabIds
        )
        assertTrue(wordTrainSession.challenges.isNotEmpty())

        // Audio catalog verification: unique clip IDs, all 20 story titles & pages & questions covered
        val allClips = AudioCatalog.allClips
        assertEquals(allClips.size, allClips.map { it.id }.distinct().size)

        val storyClips = allClips.filter { it.category == AudioCategory.STORY }
        assertTrue(storyClips.isNotEmpty())
        ArabicStoryCatalog.allStories.forEach { story ->
            assertNotNull(AudioCatalog.getClip(story.coverAudioClipId))
            story.pages.forEach { page ->
                assertNotNull("Missing page clip ${page.audioClipId}", AudioCatalog.getClip(page.audioClipId))
            }
            story.questions.forEach { q ->
                assertNotNull("Missing question clip ${q.audioClipId}", AudioCatalog.getClip(q.audioClipId))
            }
        }
        assertNotNull(AudioCatalog.getClip("instruction_story_read_to_me"))
        assertNotNull(AudioCatalog.getClip("instruction_story_read_with_me"))
        assertNotNull(AudioCatalog.getClip("instruction_story_read_myself"))

        val context = ApplicationProvider.getApplicationContext<Context>()
        val inventory = AudioCatalog.getAssetInventory(context)
        assertEquals(1269, inventory.bundledSpeechClips)
        assertEquals(24, inventory.syntheticSfxAndMusicClips)
        // Every story page/question clip is bundled locally
        ArabicStoryCatalog.allStories.forEach { story ->
            assertTrue(AudioCatalog.isLocalAssetBundled(context, story.coverAudioClipId))
            story.pages.forEach { page -> assertTrue("Unbundled ${page.audioClipId}", AudioCatalog.isLocalAssetBundled(context, page.audioClipId)) }
            story.questions.forEach { q -> assertTrue("Unbundled ${q.audioClipId}", AudioCatalog.isLocalAssetBundled(context, q.audioClipId)) }
        }
        val csv = AudioCatalog.exportManifestCsv(context)
        assertFalse(csv.contains("MISSING_STUDIO_ASSET"))
        assertTrue(csv.contains("BUNDLED_UNREVIEWED"))
        assertTrue(csv.contains("SYNTHESIZED_SFX"))
    }

    @Test
    fun storiesLibraryAndReaderUi_navigatesLevelsReadsPropsSolvesQuestionsAndUpdatesAchievements() {
        val progressState = mutableStateOf(StoryProgressState())
        val attemptEvents = mutableListOf<String>()
        var completedStoryId: String? = null

        composeRule.setContent {
            HuroofiTheme {
                StoriesScreen(
                    stars = 12,
                    onNavigateBack = {},
                    onSpeak = {},
                    onRecordStoryQuizAttempt = { _, _, _, _ -> },
                    startInLibrary = true,
                    storyProgress = progressState.value,
                    ttsArabicStatus = TtsArabicStatus.READY_OFFLINE,
                    onSaveStoryPage = { storyId, pageIdx ->
                        progressState.value = progressState.value.copy(
                            currentStoryId = storyId,
                            lastPageByStory = progressState.value.lastPageByStory + (storyId to pageIdx)
                        )
                    },
                    onSetReadingMode = { storyId, mode ->
                        progressState.value = progressState.value.copy(
                            readingModeByStory = progressState.value.readingModeByStory + (storyId to mode)
                        )
                    },
                    onToggleFavorite = { storyId ->
                        val nextFavs = if (storyId in progressState.value.favoriteStoryIds) {
                            progressState.value.favoriteStoryIds - storyId
                        } else {
                            progressState.value.favoriteStoryIds + storyId
                        }
                        progressState.value = progressState.value.copy(favoriteStoryIds = nextFavs)
                    },
                    onRecordStoryQuestionAttempt = { attemptId, storyId, questionId, _, _, isCorrect, _, _, _, _ ->
                        attemptEvents.add("${storyId}_${questionId}_$isCorrect")
                    },
                    onCompleteStory = { story, _, _, _, _ ->
                        completedStoryId = story.id
                    }
                )
            }
        }

        composeRule.waitForIdle()
        // 1. Library is displayed with Level 3 readiness check
        composeRule.onNodeWithTag("stories_library_root").assertIsDisplayed()
        composeRule.onNodeWithTag("story_level_tab_3").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("story_level3_readiness_notice").performScrollTo().assertIsDisplayed()

        // 2. Switch to Level 1 & open story_1
        composeRule.onNodeWithTag("story_level_tab_1").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("story_card_story_1").performScrollTo().performClick()
        composeRule.waitForIdle()

        // 3. Verify reader screen, tap non-scoring interactive prop (must NOT record attempts!)
        composeRule.onNodeWithTag("story_reader_root").assertIsDisplayed()
        val beforePropAttempts = attemptEvents.size
        composeRule.onNodeWithTag("story_scene_interact").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals("Interactive scene prop must NOT score attempts", beforePropAttempts, attemptEvents.size)

        // 4. Switch to READ_WITH_ME and tap word chip
        composeRule.onNodeWithTag("story_mode_read_with_me").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("story_word_chip_0").performScrollTo().performClick()
        composeRule.waitForIdle()

        // 5. Switch to READ_MYSELF and navigate across all 3 pages to comprehension quiz
        composeRule.onNodeWithTag("story_mode_read_myself").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("story_next_page").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("story_next_page").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Question 1 (MCQ, option 0 correct)
        composeRule.onNodeWithTag("story_comprehension_section").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("story_quiz_option_0").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("story_question_next_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Question 2 (MCQ, option 0 correct)
        composeRule.onNodeWithTag("story_quiz_option_0").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("story_question_next_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Question 3 (SEQUENCE_ORDER: s1_seq_1, s1_seq_2, s1_seq_3)
        composeRule.onNodeWithTag("story_seq_option_s1_seq_1").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("story_seq_option_s1_seq_2").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("story_seq_option_s1_seq_3").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Finish story & return to library
        composeRule.onNodeWithTag("story_question_next_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals("story_1", completedStoryId)
        composeRule.onNodeWithTag("story_completion_banner").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("story_completed_back_library").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("stories_library_root").assertIsDisplayed()
    }

    @Test
    fun achievementsScreen_displaysStoryBadgesAndTreehouseDecorSummary() {
        val storyState = StoryProgressState(
            completedStoryIds = setOf("story_1"),
            unlockedBadgeIds = setOf("story_badge_small_reader"),
            unlockedDecorIds = setOf("decor_lantern")
        )
        composeRule.setContent {
            HuroofiTheme {
                AchievementsScreen(
                    stars = 25,
                    onNavigateBack = {},
                    storyProgress = storyState
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("story_badge_story_badge_small_reader").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("achievements_story_decor_summary").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("الْقِصَصُ الْمُكْتَمِلَةُ: 1 / 20 • دِيكُورَاتُ الشَّجَرَةِ: 1 / 8")
            .performScrollTo()
            .assertIsDisplayed()
    }
}
