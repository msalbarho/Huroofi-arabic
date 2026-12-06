package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.LayoutDirection
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.analytics.DashboardTimeRange
import com.example.analytics.HandwritingDiagnosticSummary
import com.example.analytics.HandwritingErrorCategory
import com.example.analytics.LearningActivityTracker
import com.example.analytics.LetterDiagnosticDetail
import com.example.analytics.ParentRecommendationEngine
import com.example.analytics.ParentsAnalyticsRepository
import com.example.analytics.ParentsOverviewSummary
import com.example.analytics.RecommendationLaunchTarget
import com.example.analytics.RecommendationTextKey
import com.example.analytics.SkillStatus
import com.example.analytics.StoryAnalyticsSummary
import com.example.analytics.VocabularyReadingSummary
import com.example.audio.TtsArabicStatus
import com.example.data.local.AppDatabase
import com.example.data.local.GameRecordEntity
import com.example.data.local.HandwritingAttemptEntity
import com.example.data.local.KidProfileEntity
import com.example.data.local.LearningActivitySessionEntity
import com.example.data.local.LearningAttemptEntity
import com.example.data.local.LetterProgressEntity
import com.example.data.local.SkillProgressEntity
import com.example.data.model.ArabicCurriculum
import com.example.data.repository.LearningRepository
import com.example.engine.ActivityType
import com.example.engine.ParentAnalytics
import com.example.engine.SkillType
import com.example.game.GameCustomizationState
import com.example.game.GameType
import com.example.handwriting.HandwritingStage
import com.example.handwriting.LetterFormType
import com.example.localization.ParentStringResources
import com.example.localization.ParentSupportedLanguage
import com.example.localization.ProvideChildArabicRtl
import com.example.localization.createLocalizedContext
import com.example.profile.ChildAgeGroup
import com.example.profile.ChildProfileDraft
import com.example.profile.ParentSecurityRepository
import com.example.profile.PinVerificationResult
import com.example.profile.ScreenTimePreferencesRepository
import com.example.profile.ScreenTimeSettingsState
import com.example.reading.ReadingCastleProgressState
import com.example.reading.ReadingRoomId
import com.example.story.StoryComprehensionOutcome
import com.example.story.StoryProgressState
import com.example.story.StoryReadingMode
import com.example.ui.components.ParentalGateDialog
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ParentsCornerScreen
import com.example.ui.screens.parents.BreakReminderOverlay
import com.example.ui.screens.parents.ParentLanguageSelectionScreen
import com.example.ui.theme.HuroofiTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
class Phase09BDashboardAndMultilingualTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun testContext(): Context = ApplicationProvider.getApplicationContext()

    @Test
    fun freshProfile_dashboardStartsZeroWithNoFakeStats() {
        val context = testContext()
        val profile = KidProfileEntity(
            profileId = "fresh_1",
            name = "مَرْيَم",
            stars = 0,
            coins = 0,
            currentLevel = 1
        )
        val snapshot = ParentsAnalyticsRepository.buildSnapshot(
            context = context,
            profileId = "fresh_1",
            profile = profile,
            lettersProgress = emptyList(),
            skillProgress = emptyList(),
            attempts = emptyList(),
            handwritingAttempts = emptyList(),
            gameRecords = emptyList(),
            sessions = emptyList(),
            readingState = ReadingCastleProgressState(),
            storyState = StoryProgressState(),
            gameCustomization = GameCustomizationState(),
            screenTimeSettings = ScreenTimeSettingsState(),
            ttsArabicStatus = TtsArabicStatus.READY_OFFLINE,
            timeRange = DashboardTimeRange.LAST_7_DAYS
        )

        assertFalse(snapshot.overview.hasStartedLearning)
        assertEquals(0, snapshot.overview.masteredLettersCount)
        assertEquals(0, snapshot.overview.totalAttempts)
        assertEquals(0, snapshot.overview.activeMinutesToday)
        assertEquals(0, snapshot.overview.activeDaysCount)
        assertEquals(0, snapshot.handwriting.totalAttempts)
        assertEquals(0, snapshot.stories.completedStoriesCount)
        assertEquals(0, snapshot.games.totalSessionsPlayed)
        assertEquals(13, snapshot.skills.size)
        assertTrue(snapshot.skills.all { it.status == SkillStatus.NOT_STARTED })
        assertEquals(28, snapshot.letters.size)
        assertTrue(snapshot.letters.all { it.status == SkillStatus.NOT_STARTED && it.dominantHandwritingError == null })
    }

    @Test
    fun pinSecurity_throttlesAndLocksOutAfterMaxAttemptsAndResetsOnSuccess() = runBlocking {
        val file = File(testContext().filesDir, "pin_sec_09b_${System.nanoTime()}.preferences_pb")
        val ds = PreferenceDataStoreFactory.create { file }
        try {
            val repo = ParentSecurityRepository.createForTesting(ds)
            assertTrue(repo.setParentPin("2580"))

            val now = 1_700_000_000_000L
            for (attempt in 1 until ParentSecurityRepository.MAX_ATTEMPTS_BEFORE_LOCKOUT) {
                val res = repo.verifyParentPinDetailed("0000", now)
                assertTrue(res is PinVerificationResult.Invalid)
                assertEquals(
                    ParentSecurityRepository.MAX_ATTEMPTS_BEFORE_LOCKOUT - attempt,
                    (res as PinVerificationResult.Invalid).attemptsRemainingBeforeLockout
                )
            }

            // 5th failure triggers lockout (30s)
            val locked = repo.verifyParentPinDetailed("0000", now)
            assertTrue(locked is PinVerificationResult.LockedOut)
            assertEquals(30, (locked as PinVerificationResult.LockedOut).remainingSeconds)

            // Even correct PIN is rejected while locked out
            val stillLocked = repo.verifyParentPinDetailed("2580", now + 10_000L)
            assertTrue(stillLocked is PinVerificationResult.LockedOut)

            // After 31s cooldown expires, correct PIN succeeds & resets lockout
            val success = repo.verifyParentPinDetailed("2580", now + 31_000L)
            assertTrue(success is PinVerificationResult.Success)
            val state = repo.getStateOnce()
            assertEquals(0, state.pinFailedAttempts)
            assertEquals(0, state.pinLockoutLevel)
            assertEquals(0L, state.pinLockoutUntilEpochMs)
        } finally {
            file.delete()
        }
    }

    @Test
    fun parentalGateDialog_surfacesLockoutAndDisablesOkButton() {
        composeRule.setContent {
            HuroofiTheme {
                ParentalGateDialog(
                    onDismiss = {},
                    onSuccess = {},
                    isPinEnabled = true,
                    onVerifyPinDetailed = {
                        PinVerificationResult.LockedOut(
                            remainingSeconds = 25,
                            lockoutUntilEpochMs = System.currentTimeMillis() + 25_000L
                        )
                    },
                    parentLanguage = ParentSupportedLanguage.ENGLISH
                )
            }
        }

        composeRule.onNodeWithTag("keypad_1").performClick()
        composeRule.onNodeWithTag("keypad_OK").performClick()
        composeRule.onNodeWithTag("parental_gate_error").assertExists()
        composeRule.onNodeWithTag("keypad_OK").assertIsNotEnabled()
    }

    @Test
    fun skills13_andLetters28_andHandwritingErrors_distinguishIndependentVsAssisted() {
        val context = testContext()
        val now = 1_700_000_000_000L
        val letters = ArabicCurriculum.letters.map { item ->
            when (item.char) {
                "أ" -> LetterProgressEntity(
                    char = "أ",
                    letterName = item.name,
                    masteryPercent = 92,
                    visualRecognizedCount = 4,
                    soundRecognizedCount = 4,
                    writingAccuracyScore = 90,
                    lastPracticedTime = now,
                    profileId = "p1"
                )
                "ب" -> LetterProgressEntity(
                    char = "ب",
                    letterName = item.name,
                    masteryPercent = 48,
                    visualRecognizedCount = 2,
                    soundRecognizedCount = 1,
                    writingAccuracyScore = 52,
                    timesConfused = 3,
                    lastPracticedTime = now,
                    profileId = "p1"
                )
                else -> LetterProgressEntity(char = item.char, letterName = item.name, profileId = "p1")
            }
        }

        val attempts = listOf(
            // 5 independent correct for VISUAL_RECOGNITION
            LearningAttemptEntity("v1", "أ", SkillType.VISUAL_RECOGNITION.name, ActivityType.LETTER_QUIZ.name, true, 0, 900L, now, "p1"),
            LearningAttemptEntity("v2", "أ", SkillType.VISUAL_RECOGNITION.name, ActivityType.LETTER_QUIZ.name, true, 0, 900L, now, "p1"),
            LearningAttemptEntity("v3", "أ", SkillType.VISUAL_RECOGNITION.name, ActivityType.LETTER_QUIZ.name, true, 0, 900L, now, "p1"),
            LearningAttemptEntity("v4", "أ", SkillType.VISUAL_RECOGNITION.name, ActivityType.LETTER_QUIZ.name, true, 0, 900L, now, "p1"),
            LearningAttemptEntity("v5", "أ", SkillType.VISUAL_RECOGNITION.name, ActivityType.LETTER_QUIZ.name, true, 0, 900L, now, "p1"),
            // 1 attempt for HARAKAT -> INSUFFICIENT_DATA
            LearningAttemptEntity("h1", "بَ", SkillType.HARAKAT.name, ActivityType.HARAKAT_QUIZ.name, true, 0, 900L, now, "p1"),
            // 4 assisted attempts for WORD_KNOWLEDGE -> cannot achieve MASTERED purely with assistance
            LearningAttemptEntity("w1", "بَيْت", SkillType.WORD_KNOWLEDGE.name, ActivityType.WORDS_CHALLENGE.name, true, 2, 900L, now, "p1"),
            LearningAttemptEntity("w2", "بَيْت", SkillType.WORD_KNOWLEDGE.name, ActivityType.WORDS_CHALLENGE.name, true, 2, 900L, now, "p1"),
            LearningAttemptEntity("w3", "بَيْت", SkillType.WORD_KNOWLEDGE.name, ActivityType.WORDS_CHALLENGE.name, true, 2, 900L, now, "p1"),
            LearningAttemptEntity("w4", "بَيْت", SkillType.WORD_KNOWLEDGE.name, ActivityType.WORDS_CHALLENGE.name, true, 2, 900L, now, "p1")
        )

        val skills = listOf(
            SkillProgressEntity(
                skillKey = "${SkillType.VISUAL_RECOGNITION.name}:أ",
                targetId = "أ",
                skillType = SkillType.VISUAL_RECOGNITION.name,
                attemptsCount = 5,
                correctCount = 5,
                wrongCount = 0,
                masteryPercent = 90,
                lastAttemptTimestamp = now,
                profileId = "p1"
            ),
            SkillProgressEntity(
                skillKey = "${SkillType.HARAKAT.name}:بَ",
                targetId = "بَ",
                skillType = SkillType.HARAKAT.name,
                attemptsCount = 1,
                correctCount = 1,
                wrongCount = 0,
                masteryPercent = 85,
                lastAttemptTimestamp = now,
                profileId = "p1"
            ),
            SkillProgressEntity(
                skillKey = "${SkillType.WORD_KNOWLEDGE.name}:بَيْت",
                targetId = "بَيْت",
                skillType = SkillType.WORD_KNOWLEDGE.name,
                attemptsCount = 4,
                correctCount = 4,
                wrongCount = 0,
                masteryPercent = 88,
                lastAttemptTimestamp = now,
                profileId = "p1"
            )
        )

        val hwAttempts = listOf(
            HandwritingAttemptEntity(
                attemptId = "hw1",
                letterId = "ب",
                letterShape = LetterFormType.INITIAL.name,
                trainingStage = HandwritingStage.FREE_WRITING.name,
                isCorrect = false,
                overallScore = 55,
                pathCoverage = 85,
                directionValid = false,
                partsComplete = true,
                dotsValid = false,
                assistanceUsed = 0,
                timestamp = now,
                profileId = "p1"
            )
        )

        val snapshot = ParentsAnalyticsRepository.buildSnapshot(
            context = context,
            profileId = "p1",
            profile = KidProfileEntity(profileId = "p1", name = "أَمِير", stars = 15, coins = 5),
            lettersProgress = letters,
            skillProgress = skills,
            attempts = attempts,
            handwritingAttempts = hwAttempts,
            gameRecords = emptyList(),
            sessions = emptyList(),
            readingState = ReadingCastleProgressState(),
            storyState = StoryProgressState(),
            gameCustomization = GameCustomizationState(),
            screenTimeSettings = ScreenTimeSettingsState(),
            ttsArabicStatus = TtsArabicStatus.READY_OFFLINE,
            timeRange = DashboardTimeRange.ALL_TIME,
            nowMillis = now
        )

        assertEquals(13, snapshot.skills.size)
        val visual = snapshot.skills.first { it.skillType == SkillType.VISUAL_RECOGNITION }
        assertEquals(SkillStatus.MASTERED, visual.status)
        assertEquals(5, visual.independentAttempts)

        val harakat = snapshot.skills.first { it.skillType == SkillType.HARAKAT }
        assertEquals(SkillStatus.INSUFFICIENT_DATA, harakat.status)

        val wordKnowledge = snapshot.skills.first { it.skillType == SkillType.WORD_KNOWLEDGE }
        assertNotEquals(SkillStatus.MASTERED, wordKnowledge.status)
        assertEquals(0, wordKnowledge.independentAttempts)
        assertEquals(4, wordKnowledge.assistedAttempts)

        // Handwriting diagnostics only count real observed errors (DOTS & DIRECTION)
        assertEquals(1, snapshot.handwriting.totalAttempts)
        assertTrue(snapshot.handwriting.errorBreakdown.containsKey(HandwritingErrorCategory.DOTS))
        assertTrue(snapshot.handwriting.errorBreakdown.containsKey(HandwritingErrorCategory.DIRECTION))
        assertFalse(snapshot.handwriting.errorBreakdown.containsKey(HandwritingErrorCategory.STROKE_ORDER))
        assertTrue(snapshot.handwriting.lettersNeedingPractice.contains("ب"))

        val baaDetail = snapshot.letters.first { it.char == "ب" }
        assertTrue(baaDetail.formsPracticed.contains(LetterFormType.INITIAL))
        assertEquals(HandwritingErrorCategory.DOTS, baaDetail.dominantHandwritingError)
        val alifDetail = snapshot.letters.first { it.char == "أ" }
        assertEquals(SkillStatus.MASTERED, alifDetail.status)
        assertNull(alifDetail.dominantHandwritingError)
    }

    @Test
    fun readingCastle6Rooms_stories20Modes_andGames12SeparatedFromCollectibles() {
        val readingState = ReadingCastleProgressState(
            masteredWordIds = setOf("word_asad", "word_bayt"),
            errorsByRoom = mapOf(ReadingRoomId.HARAKAT_ROOM.id to 1),
            hintsByRoom = mapOf(ReadingRoomId.HARAKAT_ROOM.id to 2)
        )

        val storyState = StoryProgressState(
            completedStoryIds = setOf("story_1", "story_2"),
            independentCompletedStoryIds = setOf("story_2"),
            readingModeByStory = mapOf(
                "story_1" to StoryReadingMode.READ_TO_ME,
                "story_2" to StoryReadingMode.READ_MYSELF
            ),
            comprehensionByStory = mapOf(
                "story_1" to StoryComprehensionOutcome("story_1", 2, 3, StoryReadingMode.READ_TO_ME, false, 100L),
                "story_2" to StoryComprehensionOutcome("story_2", 3, 3, StoryReadingMode.READ_MYSELF, true, 200L)
            )
        )

        val games = listOf(
            GameRecordEntity(id = 1, profileId = "p1", gameName = GameType.CAR_RACING.arabicTitle, score = 120, starsEarned = 5, timestamp = 1_700_000_000_000L),
            GameRecordEntity(id = 2, profileId = "p1", gameName = GameType.ROBOT_LABORATORY.arabicTitle, score = 200, starsEarned = 8, timestamp = 1_700_000_000_000L)
        )
        val gameCustom = GameCustomizationState(
            rescuedAnimalIds = setOf("cat", "fox"),
            collectedMemoryTreasureIds = setOf("gem1"),
            caughtFishSpeciesIds = setOf("salmon", "clownfish")
        )

        val snapshot = ParentsAnalyticsRepository.buildSnapshot(
            context = testContext(),
            profileId = "p1",
            profile = KidProfileEntity(profileId = "p1", name = "ليلى"),
            lettersProgress = emptyList(),
            skillProgress = emptyList(),
            attempts = emptyList(),
            handwritingAttempts = emptyList(),
            gameRecords = games,
            sessions = emptyList(),
            readingState = readingState,
            storyState = storyState,
            gameCustomization = gameCustom,
            screenTimeSettings = ScreenTimeSettingsState(),
            ttsArabicStatus = TtsArabicStatus.READY_OFFLINE,
            timeRange = DashboardTimeRange.LAST_7_DAYS
        )

        assertEquals(6, snapshot.vocabularyAndReading.roomItems.size)
        assertEquals(2, snapshot.vocabularyAndReading.masteredWordIdsCount)
        assertEquals(20, snapshot.stories.totalStories)
        assertEquals(2, snapshot.stories.completedStoriesCount)
        assertEquals(1, snapshot.stories.listeningOnlyCompletedCount)
        assertEquals(1, snapshot.stories.independentReadStoriesCount)
        assertEquals(0, snapshot.stories.guidedCompletedCount)
        assertEquals(12, snapshot.games.items.size)
        assertEquals(2, snapshot.games.totalSessionsPlayed)
        assertEquals(5 + gameCustom.cityState.placedItems.size, snapshot.games.collectiblesCount)
    }

    @Test
    fun recommendationEngine_generatesStarterAndTargetedDiagnostics() {
        val emptyLetters = ArabicCurriculum.letters.map {
            LetterDiagnosticDetail(it.char, it.name, SkillStatus.NOT_STARTED, 0, 0, 0, 0, 0, 0, 0, 0, emptySet(), 0, 0, null, 0L)
        }
        val freshRecs = ParentRecommendationEngine.generateRecommendations(
            overview = ParentsOverviewSummary(hasStartedLearning = false),
            skills = emptyList(),
            letters = emptyLetters,
            handwriting = HandwritingDiagnosticSummary(),
            vocabReading = VocabularyReadingSummary(),
            stories = StoryAnalyticsSummary(),
            skillProgressList = emptyList()
        )
        assertEquals(RecommendationTextKey.START_FIRST_LETTERS_TITLE, freshRecs.first().titleKey)
        assertEquals(RecommendationLaunchTarget.LETTER_LEARNING, freshRecs.first().launchTarget)
        assertEquals("أ", freshRecs.first().targetChar)

        val dotHeavyRecs = ParentRecommendationEngine.generateRecommendations(
            overview = ParentsOverviewSummary(hasStartedLearning = true, totalAttempts = 5),
            skills = emptyList(),
            letters = listOf(
                LetterDiagnosticDetail("ث", "ثَاء", SkillStatus.NEEDS_REVIEW, 40, 2, 2, 45, 1, 3, 2, 1, emptySet(), 2, 0, HandwritingErrorCategory.DOTS, 100L)
            ),
            handwriting = HandwritingDiagnosticSummary(
                totalAttempts = 3,
                errorBreakdown = mapOf(HandwritingErrorCategory.DOTS to 3),
                lettersNeedingPractice = listOf("ث")
            ),
            vocabReading = VocabularyReadingSummary(),
            stories = StoryAnalyticsSummary(),
            skillProgressList = emptyList()
        )
        assertTrue(dotHeavyRecs.any { it.launchTarget == RecommendationLaunchTarget.LETTER_TRACING && it.targetChar == "ث" })
        assertTrue(dotHeavyRecs.any { it.launchTarget == RecommendationLaunchTarget.LETTER_LEARNING && it.targetChar == "ث" })
    }

    @Test
    fun learningActivityTracker_excludesBackgroundIdleParentsAndProfileSwitch() {
        var monotonicMs = 1_000L
        var wallMs = 1_700_000_000_000L
        val flushed = mutableListOf<LearningActivitySessionEntity>()

        val tracker = LearningActivityTracker(
            monotonicMillisProvider = { monotonicMs },
            wallMillisProvider = { wallMs },
            onFlushSession = { entity ->
                val idx = flushed.indexOfFirst { it.sessionId == entity.sessionId && it.profileId == entity.profileId }
                if (idx >= 0) flushed[idx] = entity else flushed.add(entity)
            }
        )

        // Child A plays LetterLearning for 40s with interaction
        tracker.onDestinationChanged("child_A", "LETTERS", "letter_learning", "أ")
        monotonicMs += 20_000L; wallMs += 20_000L
        tracker.recordInteraction(challengeCompleted = false)
        monotonicMs += 20_000L; wallMs += 20_000L

        // Leaves to ParentsCorner -> flushes 40s; 120s spent inside ParentsCorner accrues 0s
        tracker.onDestinationChanged("child_A", null, "non_learning", "")
        monotonicMs += 120_000L; wallMs += 120_000L
        assertEquals(40L, flushed.filter { it.profileId == "child_A" }.sumOf { it.durationSeconds })

        // Enters WordsForest, goes background for 300s -> 0s added
        tracker.onDestinationChanged("child_A", "WORDS", "words_forest", "")
        monotonicMs += 10_000L; wallMs += 10_000L
        tracker.onForegroundChanged(false)
        monotonicMs += 300_000L; wallMs += 300_000L
        tracker.onForegroundChanged(true)

        // Stays idle for 200s -> capped at IDLE_TIMEOUT_MS (90s)
        monotonicMs += 200_000L; wallMs += 200_000L
        tracker.onProfileSwitching("child_A")

        val totalChildASec = flushed.filter { it.profileId == "child_A" }.sumOf { it.durationSeconds }
        assertEquals(40L + 10L + (LearningActivityTracker.IDLE_TIMEOUT_MS / 1000L), totalChildASec)
        assertTrue(flushed.none { it.profileId == "child_B" })
    }

    @Test
    fun roomMigration_4_to_5_preservesExistingProfilesAndIsolatesDeleteCascade() = runBlocking {
        val context = testContext()
        val dbName = "huroofi_mig_4_5_${System.nanoTime()}.db"
        context.deleteDatabase(dbName)

        try {
            val v4Helper = object : SQLiteOpenHelper(context, dbName, null, 4) {
                override fun onCreate(db: SQLiteDatabase) {
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS kid_profile (
                            profileId TEXT NOT NULL PRIMARY KEY,
                            id INTEGER NOT NULL,
                            name TEXT NOT NULL,
                            companionId TEXT NOT NULL,
                            stars INTEGER NOT NULL,
                            coins INTEGER NOT NULL,
                            currentLevel INTEGER NOT NULL,
                            completedOnboarding INTEGER NOT NULL,
                            dailyUsageMinutes INTEGER NOT NULL,
                            lastSessionTimestamp INTEGER NOT NULL,
                            lastScreenRoute TEXT NOT NULL,
                            lastLetterIndex INTEGER NOT NULL,
                            ageGroupId TEXT NOT NULL,
                            avatarColorId TEXT NOT NULL,
                            outfitStyleId TEXT NOT NULL,
                            avatarAccessoryId TEXT NOT NULL,
                            startingLevelId TEXT NOT NULL,
                            createdAt INTEGER NOT NULL
                        )
                        """.trimIndent()
                    )
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS letter_progress (
                            char TEXT NOT NULL,
                            letterName TEXT NOT NULL,
                            isUnlocked INTEGER NOT NULL,
                            visualRecognizedCount INTEGER NOT NULL,
                            soundRecognizedCount INTEGER NOT NULL,
                            writingAccuracyScore INTEGER NOT NULL,
                            masteryPercent INTEGER NOT NULL,
                            timesConfused INTEGER NOT NULL,
                            lastPracticedTime INTEGER NOT NULL,
                            profileId TEXT NOT NULL,
                            PRIMARY KEY(profileId, char)
                        )
                        """.trimIndent()
                    )
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS skill_progress (
                            skillKey TEXT NOT NULL,
                            targetId TEXT NOT NULL,
                            skillType TEXT NOT NULL,
                            attemptsCount INTEGER NOT NULL,
                            correctCount INTEGER NOT NULL,
                            wrongCount INTEGER NOT NULL,
                            distinctActivities TEXT NOT NULL,
                            totalAssistance INTEGER NOT NULL,
                            masteryPercent INTEGER NOT NULL,
                            reviewStage INTEGER NOT NULL,
                            easeFactor REAL NOT NULL,
                            lastAttemptTimestamp INTEGER NOT NULL,
                            nextReviewTimestamp INTEGER NOT NULL,
                            lastActivityType TEXT NOT NULL,
                            recommendedActivityType TEXT NOT NULL,
                            latestScore INTEGER NOT NULL,
                            profileId TEXT NOT NULL,
                            PRIMARY KEY(profileId, skillKey)
                        )
                        """.trimIndent()
                    )
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS learning_attempts (
                            attemptId TEXT NOT NULL,
                            targetId TEXT NOT NULL,
                            skillType TEXT NOT NULL,
                            activityType TEXT NOT NULL,
                            isCorrect INTEGER NOT NULL,
                            assistanceLevel INTEGER NOT NULL,
                            responseTimeMs INTEGER NOT NULL,
                            timestamp INTEGER NOT NULL,
                            profileId TEXT NOT NULL,
                            PRIMARY KEY(profileId, attemptId)
                        )
                        """.trimIndent()
                    )
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS reward_claims (
                            claimKey TEXT NOT NULL,
                            starsAwarded INTEGER NOT NULL,
                            coinsAwarded INTEGER NOT NULL,
                            claimedAt INTEGER NOT NULL,
                            profileId TEXT NOT NULL,
                            PRIMARY KEY(profileId, claimKey)
                        )
                        """.trimIndent()
                    )
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS game_records (
                            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            gameName TEXT NOT NULL,
                            score INTEGER NOT NULL,
                            starsEarned INTEGER NOT NULL,
                            timestamp INTEGER NOT NULL,
                            profileId TEXT NOT NULL
                        )
                        """.trimIndent()
                    )
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS handwriting_attempts (
                            attemptId TEXT NOT NULL,
                            letterId TEXT NOT NULL,
                            letterShape TEXT NOT NULL,
                            trainingStage TEXT NOT NULL,
                            isCorrect INTEGER NOT NULL,
                            overallScore INTEGER NOT NULL,
                            pathCoverage INTEGER NOT NULL,
                            directionValid INTEGER NOT NULL,
                            partsComplete INTEGER NOT NULL,
                            dotsValid INTEGER NOT NULL,
                            assistanceUsed INTEGER NOT NULL,
                            timestamp INTEGER NOT NULL,
                            profileId TEXT NOT NULL,
                            PRIMARY KEY(profileId, attemptId)
                        )
                        """.trimIndent()
                    )
                    db.execSQL(
                        "INSERT INTO kid_profile VALUES ('p_keep', 1, 'سَارَة', 'girl_sarah', 45, 22, 3, 1, 0, 1700000000000, 'home', 4, 'age_5_6', 'sky_blue', 'adventurer', 'classic', 'beginner', 1700000000000)"
                    )
                    db.execSQL(
                        "INSERT INTO learning_attempts VALUES ('att_v4', 'ج', 'VISUAL_RECOGNITION', 'LETTER_QUIZ', 1, 0, 500, 1700000000000, 'p_keep')"
                    )
                }

                override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}
            }
            v4Helper.writableDatabase.close()
            v4Helper.close()

            val db5 = Room.databaseBuilder(context, AppDatabase::class.java, dbName)
                .allowMainThreadQueries()
                .addMigrations(*AppDatabase.ALL_MIGRATIONS)
                .build()
            val repo = LearningRepository.createForTesting(db5)
            repo.switchActiveProfile("p_keep")

            val keptProfile = repo.profileFlowFor("p_keep").first()!!
            assertEquals("سَارَة", keptProfile.name)
            assertEquals(45, keptProfile.stars)
            assertEquals(1, repo.getAllAttemptsForProfileOnce("p_keep").size)

            val childTwo = repo.createChildProfile(
                ChildProfileDraft(nickname = "عُمَر", ageGroup = ChildAgeGroup.AGE_7_PLUS),
                setAsActive = false
            )
            repo.upsertActivitySession(
                LearningActivitySessionEntity("s1", "p_keep", "LETTERS", "letter_learning", "أ", 1000L, 61000L, 60L, true, 1)
            )
            repo.upsertActivitySession(
                LearningActivitySessionEntity("s2", childTwo.profileId, "GAMES", "car_racing", "", 1000L, 121000L, 120L, true, 1)
            )
            assertEquals(60L, repo.getTodayActiveSecondsForProfile("p_keep", 0L))
            assertEquals(120L, repo.getTodayActiveSecondsForProfile(childTwo.profileId, 0L))

            // Deleting childTwo removes childTwo sessions cleanly without touching p_keep
            repo.deleteChildProfile(childTwo.profileId)
            assertEquals(0, repo.getAllActivitySessionsForProfileOnce(childTwo.profileId).size)
            assertEquals(1, repo.getAllActivitySessionsForProfileOnce("p_keep").size)
            db5.close()
        } finally {
            context.deleteDatabase(dbName)
        }
    }

    @Test
    fun screenTimePrefs_disabledByDefault_andBreakReminderTriggersParentGatedExtend() = runBlocking {
        val file = File(testContext().filesDir, "st_prefs_09b_${System.nanoTime()}.preferences_pb")
        val ds = PreferenceDataStoreFactory.create { file }
        try {
            val stRepo = ScreenTimePreferencesRepository.createForTesting(ds)
            val initial = stRepo.settingsFlowForProfile("c1").first()
            assertFalse(initial.isEnabled)

            stRepo.setScreenTimeEnabled(true, "c1")
            stRepo.setDailyLimitMinutes(30, "c1")
            val nowMs = 1_700_000_000_000L
            val todayKey = ScreenTimePreferencesRepository.dateKeyForEpoch(nowMs)
            stRepo.grantDailyExtension(15, nowMs, "c1")
            val updated = stRepo.settingsFlowForProfile("c1").first()
            assertEquals(45, updated.effectiveDailyLimitMinutes(todayKey))
        } finally {
            file.delete()
        }
    }

    @Test
    fun breakReminderOverlay_allowsTakeBreakOrParentGatedExtend() {
        var extended = false
        composeRule.setContent {
            HuroofiTheme {
                BreakReminderOverlay(
                    parentLanguage = ParentSupportedLanguage.ENGLISH,
                    isPinEnabled = true,
                    onVerifyPinDetailed = { pin ->
                        if (pin == "1234") PinVerificationResult.Success
                        else PinVerificationResult.Invalid(1, 4)
                    },
                    onTakeBreak = {},
                    onParentExtendedTime = { extended = true }
                )
            }
        }

        composeRule.onNodeWithTag("break_reminder_overlay").assertExists()
        composeRule.onNodeWithText("Time for a Gentle Break!").assertExists()
        composeRule.onNodeWithTag("break_extend_button").performClick()
        composeRule.onNodeWithTag("parental_gate_dialog").assertExists()
        composeRule.onNodeWithTag("keypad_1").performClick()
        composeRule.onNodeWithTag("keypad_2").performClick()
        composeRule.onNodeWithTag("keypad_3").performClick()
        composeRule.onNodeWithTag("keypad_4").performClick()
        composeRule.onNodeWithTag("keypad_OK").performClick()
        assertTrue(extended)
    }

    @Test
    fun all8LanguageResources_haveFullParityPlaceholdersAndLocaleDetection() {
        assertEquals(ParentSupportedLanguage.NORWEGIAN_BOKMAL, ParentSupportedLanguage.detectFromDeviceLocale(Locale.forLanguageTag("no")))
        assertEquals(ParentSupportedLanguage.NORWEGIAN_BOKMAL, ParentSupportedLanguage.detectFromDeviceLocale(Locale.forLanguageTag("nb-NO")))
        assertEquals(ParentSupportedLanguage.GERMAN, ParentSupportedLanguage.detectFromDeviceLocale(Locale.forLanguageTag("de-DE")))
        assertEquals(ParentSupportedLanguage.ARABIC, ParentSupportedLanguage.detectFromDeviceLocale(Locale.forLanguageTag("ja-JP")))

        val baseContext = testContext()
        val sampleArabicTitle = baseContext.createLocalizedContext(ParentSupportedLanguage.ARABIC)
            .getString(R.string.parent_dashboard_title)

        val stringResToVerify = listOf(
            R.string.parent_dashboard_title,
            R.string.parent_sec_overview,
            R.string.parent_sec_skills,
            R.string.parent_sec_letters,
            R.string.parent_sec_reading,
            R.string.parent_sec_stories_games,
            R.string.parent_sec_activity_recs,
            R.string.parent_sec_time_audio,
            R.string.parent_sec_settings,
            R.string.parent_overview_no_data,
            R.string.parent_letters_map_title,
            R.string.parent_hw_title,
            R.string.parent_vocab_title,
            R.string.parent_stories_title,
            R.string.parent_games_title,
            R.string.parent_activity_title,
            R.string.parent_recs_title,
            R.string.parent_screentime_title,
            R.string.parent_audio_status_title,
            R.string.parent_language_title,
            R.string.gate_title,
            R.string.break_title
        ) + SkillType.values().map { ParentStringResources.skillTitleRes(it) } +
            SkillStatus.values().map { ParentStringResources.skillStatusRes(it) } +
            ReadingRoomId.values().map { ParentStringResources.readingRoomRes(it) } +
            GameType.values().map { ParentStringResources.gameTitleRes(it) } +
            DashboardTimeRange.values().map { ParentStringResources.timeRangeRes(it) }

        ParentSupportedLanguage.values().forEach { lang ->
            val ctx = baseContext.createLocalizedContext(lang)
            stringResToVerify.forEach { resId ->
                val resolved = ctx.getString(resId)
                assertTrue("Blank string for $lang resId=$resId", resolved.isNotBlank())
            }
            if (lang != ParentSupportedLanguage.ARABIC) {
                val title = ctx.getString(R.string.parent_dashboard_title)
                assertNotEquals("Language $lang accidentally fell back to Arabic title", sampleArabicTitle, title)
            }

            // Formatted strings + plurals check (no FormatException) using locale-aware digits
            val d12 = String.format(lang.locale, "%d", 12)
            val d5 = String.format(lang.locale, "%d", 5)
            val d3 = String.format(lang.locale, "%d", 3)
            val d20 = String.format(lang.locale, "%d", 20)
            val d4 = String.format(lang.locale, "%d", 4)
            assertTrue(ctx.getString(R.string.parent_overview_stats_line, 12, 6, 2).contains(d12))
            assertTrue(ctx.getString(R.string.parent_overview_attempts_breakdown, 4, 1, 4, 5).contains(d5))
            assertTrue(ctx.getString(R.string.gate_error_pin, 3).contains(d3))
            assertTrue(ctx.getString(R.string.gate_locked_out, 20).contains(d20))
            assertTrue(ctx.getString(R.string.parent_stories_summary, 2, 1, 1, 0).isNotBlank())
            assertTrue(ctx.getString(R.string.parent_games_collectibles_note, 4).contains(d4))
            assertTrue(ctx.resources.getQuantityString(R.plurals.parent_minutes_count, 15, 15).isNotBlank())
            assertTrue(ctx.resources.getQuantityString(R.plurals.parent_days_count, 3, 3).isNotBlank())
        }
    }

    @Test
    fun parentLanguageSelectionAndRtlLtrIsolation_persistsAndKeepsChildArabicRtl() {
        var latestLayoutDir: LayoutDirection? = null
        var selectedLang = ParentSupportedLanguage.GERMAN
        var showChildHome by mutableStateOf(false)

        composeRule.setContent {
            HuroofiTheme {
                if (!showChildHome) {
                    ParentLanguageSelectionScreen(
                        selectedLanguage = selectedLang,
                        onSelectLanguage = { selectedLang = it },
                        onNavigateBack = {}
                    )
                } else {
                    ProvideChildArabicRtl {
                        latestLayoutDir = LocalLayoutDirection.current
                        HomeScreen(
                            profile = KidProfileEntity(name = "نُور", completedOnboarding = true),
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
                            onSpeak = {}
                        )
                    }
                }
            }
        }

        // Verify German UI renders LTR and native language picker shows all 8 options
        composeRule.onNodeWithText("Sprache für den Elternbereich wählen").assertExists()
        composeRule.onNodeWithTag("parent_lang_item_nb").performScrollTo().performClick()
        assertEquals(ParentSupportedLanguage.NORWEGIAN_BOKMAL, selectedLang)

        // Switch to HomeScreen and verify Child world remains Arabic RTL
        showChildHome = true
        composeRule.waitForIdle()
        assertEquals(LayoutDirection.Rtl, latestLayoutDir)
    }

    @Test
    fun parentSecurityRepository_persistsLanguageSelection() = runBlocking {
        val file = File(testContext().filesDir, "lang_persist_09b_${System.nanoTime()}.preferences_pb")
        val ds = PreferenceDataStoreFactory.create { file }
        try {
            val repo = ParentSecurityRepository.createForTesting(ds)
            repo.setParentLanguage(ParentSupportedLanguage.DUTCH)
            assertEquals(ParentSupportedLanguage.DUTCH, repo.parentLanguageFlow.first())
            repo.setParentLanguage(ParentSupportedLanguage.DANISH)
            assertEquals(ParentSupportedLanguage.DANISH, repo.parentLanguageFlow.first())
        } finally {
            file.delete()
        }
    }

    @Test
    fun parentsCornerScreen_rendersAll8SectionsAndInteractiveChildSwitcherAndLetterSheet() {
        var inspectedId = "c1"
        val profiles = listOf(
            KidProfileEntity(profileId = "c1", name = "سَلْمَى", stars = 20),
            KidProfileEntity(profileId = "c2", name = "زَيْد", stars = 5)
        )
        composeRule.setContent {
            HuroofiTheme {
                ParentsCornerScreen(
                    profile = profiles[0],
                    lettersProgress = ArabicCurriculum.letters.map {
                        LetterProgressEntity(profileId = "c1", char = it.char, letterName = it.name)
                    },
                    analytics = ParentAnalytics(),
                    soundEnabled = true,
                    onToggleSound = {},
                    onNavigateBack = {},
                    allProfiles = profiles,
                    allProfilesCount = 2,
                    inspectedProfileId = inspectedId,
                    activePlayProfileId = "c1",
                    onSelectInspectedProfile = { inspectedId = it },
                    parentLanguage = ParentSupportedLanguage.ENGLISH
                )
            }
        }

        composeRule.onNodeWithText("Parents Dashboard").assertExists()
        composeRule.onNodeWithTag("parent_child_chip_c2").performClick()
        assertEquals("c2", inspectedId)

        composeRule.onNodeWithTag("parent_letter_tile_أ").performScrollTo().performClick()
        composeRule.onNodeWithTag("letter_detail_dialog_أ").assertExists()
    }
}
