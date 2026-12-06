package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.ArabicCurriculum
import com.example.data.repository.LearningRepository
import com.example.engine.ActivityType
import com.example.engine.AttemptInput
import com.example.engine.LearningEngine
import com.example.engine.SkillType
import com.example.ui.screens.HarakatScreen
import com.example.ui.screens.LetterLearningScreen
import com.example.ui.screens.WordsForestScreen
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

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LearningEngineRobolectricTest {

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
    fun newChild_startsWithZeroStarsCoinsMasteryAttemptsAndNoFakeReviewDate() = runBlocking {
        val (db, repo) = createInMemoryRepo()
        try {
            repo.seedInitialDataIfNeeded()

            val profile = repo.profileFlow.first()
            assertNotNull(profile)
            assertEquals(0, profile!!.stars)
            assertEquals(0, profile.coins)
            assertEquals(1, profile.currentLevel)

            val letters = repo.allLettersProgressFlow.first()
            assertEquals(28, letters.size)
            letters.forEach { letter ->
                assertEquals("Mastery for ${letter.char} must start at 0", 0, letter.masteryPercent)
                assertEquals(0, letter.visualRecognizedCount)
                assertEquals(0, letter.soundRecognizedCount)
                assertEquals(0, letter.writingAccuracyScore)
                assertEquals(0, letter.timesConfused)
                assertEquals(0L, letter.lastPracticedTime)
            }

            val analytics = repo.getParentAnalyticsOnce()
            assertFalse(analytics.hasStartedLearning)
            assertEquals(0, analytics.totalStars)
            assertEquals(0, analytics.totalCoins)
            assertEquals(0, analytics.totalAttempts)
            assertEquals(0, analytics.totalCorrect)
            assertEquals(0, analytics.totalWrong)
            assertEquals(0, analytics.masteredLettersCount)
            assertEquals(0L, analytics.lastReviewTimestamp)
            SkillType.values().forEach { skill ->
                assertEquals("Skill $skill must start at 0", 0, analytics.skillAverages[skill])
            }
        } finally {
            db.close()
        }
    }

    @Test
    fun listeningAndViewingActions_neverRecordAttemptsOrAwardStars() {
        var recordedAttempts = 0

        composeRule.setContent {
            LetterLearningScreen(
                currentLetterIndex = 0,
                stars = 0,
                onNavigateBack = {},
                onNavigateHome = {},
                onNextLetter = {},
                onPreviousLetter = {},
                onSelectLetter = {},
                onOpenTracing = {},
                onSpeak = {},
                onRecordQuizAttempt = { _, _, _, _, _, _ -> recordedAttempts++ }
            )
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("letter_big_card").performClick()
        composeRule.waitForIdle()
        assertEquals("Clicking big letter card to listen must not record quiz/stars", 0, recordedAttempts)
    }

    @Test
    fun listeningInHarakat_neverAwardsStars() {
        var harakatAttempts = 0

        composeRule.setContent {
            HarakatScreen(
                stars = 0,
                onNavigateBack = {},
                onSpeak = {},
                onRecordHarakatAttempt = { _, _, _, _, _ -> harakatAttempts++ }
            )
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("harakat_btn_1").performClick()
        composeRule.waitForIdle()
        assertEquals(0, harakatAttempts)
    }

    @Test
    fun listeningInWordsForest_neverAwardsStars() {
        var wordAttempts = 0

        composeRule.setContent {
            WordsForestScreen(
                stars = 0,
                onNavigateBack = {},
                onSpeak = {},
                onRecordWordAttempt = { _, _, _, _, _ -> wordAttempts++ }
            )
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("word_card_1").performClick()
        composeRule.waitForIdle()
        assertEquals(0, wordAttempts)
    }

    @Test
    fun duplicateAttemptAndDuplicateRewardClaim_arePrevented() = runBlocking {
        val (db, repo) = createInMemoryRepo()
        try {
            repo.seedInitialDataIfNeeded()
            val now = 1_700_000_000_000L

            val firstRecord = repo.recordLearningAttempt(
                AttemptInput(
                    attemptId = "unique_attempt_1",
                    targetId = "ب",
                    skillType = SkillType.VISUAL_RECOGNITION,
                    activityType = ActivityType.LETTER_QUIZ,
                    isCorrect = true,
                    timestamp = now
                )
            )
            val duplicateRecord = repo.recordLearningAttempt(
                AttemptInput(
                    attemptId = "unique_attempt_1",
                    targetId = "ب",
                    skillType = SkillType.VISUAL_RECOGNITION,
                    activityType = ActivityType.LETTER_QUIZ,
                    isCorrect = true,
                    timestamp = now + 500L
                )
            )
            assertTrue(firstRecord)
            assertFalse("Duplicate attemptId must be ignored", duplicateRecord)
            assertEquals(1, repo.getParentAnalyticsOnce().totalAttempts)

            val firstClaim = repo.claimRewardOnce("reward_quiz_b", starsToAward = 3, timestamp = now)
            val duplicateClaim = repo.claimRewardOnce("reward_quiz_b", starsToAward = 3, timestamp = now + 500L)
            assertTrue(firstClaim)
            assertFalse("Duplicate reward claimKey must not award extra stars", duplicateClaim)
            assertEquals(3, repo.profileFlow.first()!!.stars)
        } finally {
            db.close()
        }
    }

    @Test
    fun writingSuccess_doesNotInflateVisualOrPhoneticScores() = runBlocking {
        val (db, repo) = createInMemoryRepo()
        try {
            repo.seedInitialDataIfNeeded()
            val now = 1_700_000_000_000L

            repeat(3) { idx ->
                repo.recordLearningAttempt(
                    AttemptInput(
                        attemptId = "write_alif_$idx",
                        targetId = "أ",
                        skillType = SkillType.WRITING,
                        activityType = if (idx == 0) ActivityType.TRACING_GUIDED else ActivityType.TRACING_VERIFY,
                        isCorrect = true,
                        rawScore = 92,
                        timestamp = now + idx * 1000L
                    )
                )
            }

            val letter = db.letterProgressDao().getProgressForLetter("أ")!!
            assertTrue("Writing score should increase", letter.writingAccuracyScore > 0)
            assertEquals("Visual count must remain 0 after writing", 0, letter.visualRecognizedCount)
            assertEquals("Phonetic count must remain 0 after writing", 0, letter.soundRecognizedCount)
            assertTrue("Letter overall mastery must stay < 80 when only 1 skill is practiced", letter.masteryPercent < 80)

            val analytics = repo.getParentAnalyticsOnce()
            assertTrue((analytics.skillAverages[SkillType.WRITING] ?: 0) > 0)
            assertEquals(0, analytics.skillAverages[SkillType.VISUAL_RECOGNITION])
            assertEquals(0, analytics.skillAverages[SkillType.PHONETIC_RECOGNITION])
        } finally {
            db.close()
        }
    }

    @Test
    fun wrongAnswers_areLogged_neverDeductStars_andTriggerSpacedRepetition() = runBlocking {
        val (db, repo) = createInMemoryRepo()
        try {
            repo.seedInitialDataIfNeeded()
            val now = 1_700_000_000_000L
            repo.claimRewardOnce("initial_earn", starsToAward = 5, timestamp = now)

            repo.recordLearningAttempt(
                AttemptInput(
                    attemptId = "wrong_balloon_thaa",
                    targetId = "ث",
                    skillType = SkillType.PHONETIC_RECOGNITION,
                    activityType = ActivityType.BALLOON_POP,
                    isCorrect = false,
                    timestamp = now + 1000L
                )
            )

            val profile = repo.profileFlow.first()!!
            assertEquals("Wrong answers must never deduct stars", 5, profile.stars)

            val thaa = db.letterProgressDao().getProgressForLetter("ث")!!
            assertEquals(1, thaa.timesConfused)

            val skill = db.skillProgressDao().getSkillProgress("${SkillType.PHONETIC_RECOGNITION.name}:ث")!!
            assertEquals(1, skill.wrongCount)
            assertEquals(ActivityType.LETTER_QUIZ.name, skill.recommendedActivityType)

            val analytics = repo.getParentAnalyticsOnce(now + 2000L)
            assertEquals(1, analytics.totalAttempts)
            assertEquals(0, analytics.totalCorrect)
            assertEquals(1, analytics.totalWrong)
            assertTrue(analytics.confusedLetters.contains("ث"))
            assertTrue(analytics.dueForReviewLetters.contains("ث"))

            val next = repo.getRecommendedNextAction(now + 2000L)
            assertEquals("ث", next.targetId)
            assertEquals("spaced_repetition_due", next.reason)
            assertEquals("letter_learning", next.destination)
        } finally {
            db.close()
        }
    }

    @Test
    fun progressAndLastLesson_persistAcrossDatabaseReopen() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "huroofi_restart_test_${System.nanoTime()}.db"
        context.deleteDatabase(dbName)

        try {
            val db1 = Room.databaseBuilder(context, AppDatabase::class.java, dbName)
                .allowMainThreadQueries()
                .addMigrations(*AppDatabase.ALL_MIGRATIONS)
                .build()
            val repo1 = LearningRepository.createForTesting(db1)
            repo1.seedInitialDataIfNeeded()
            repo1.updateNavigationProgress("letter_learning", 6) // "خ"
            repo1.recordLearningAttempt(
                AttemptInput(
                    attemptId = "restart_persist_1",
                    targetId = "خ",
                    skillType = SkillType.VISUAL_RECOGNITION,
                    activityType = ActivityType.LETTER_QUIZ,
                    isCorrect = true,
                    timestamp = 1_700_000_000_000L
                )
            )
            repo1.claimRewardOnce("restart_reward_1", starsToAward = 4, timestamp = 1_700_000_000_000L)
            db1.close()

            // Reopen simulating app restart
            val db2 = Room.databaseBuilder(context, AppDatabase::class.java, dbName)
                .allowMainThreadQueries()
                .addMigrations(*AppDatabase.ALL_MIGRATIONS)
                .build()
            val repo2 = LearningRepository.createForTesting(db2)
            repo2.seedInitialDataIfNeeded()

            val restoredProfile = repo2.profileFlow.first()!!
            assertEquals(4, restoredProfile.stars)
            assertEquals(6, restoredProfile.lastLetterIndex)

            val analytics = repo2.getParentAnalyticsOnce(1_700_000_001_000L)
            assertEquals(1, analytics.totalAttempts)
            assertEquals(1, analytics.totalCorrect)

            val next = repo2.getRecommendedNextAction(1_700_000_001_000L)
            assertEquals(6, next.letterIndex)
            assertEquals("خ", next.targetId)

            db2.close()
        } finally {
            context.deleteDatabase(dbName)
        }
    }

    @Test
    fun roomMigration_1_to_2_preservesExistingProgressWithoutWipingData() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "huroofi_migration_test_${System.nanoTime()}.db"
        context.deleteDatabase(dbName)

        try {
            // Create a genuine v1 SQLite database with pre-existing real user progress
            val helper = object : SQLiteOpenHelper(context, dbName, null, 1) {
                override fun onCreate(db: SQLiteDatabase) {
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS kid_profile (
                            id INTEGER NOT NULL PRIMARY KEY,
                            name TEXT NOT NULL,
                            companionId TEXT NOT NULL,
                            stars INTEGER NOT NULL,
                            coins INTEGER NOT NULL,
                            currentLevel INTEGER NOT NULL,
                            completedOnboarding INTEGER NOT NULL,
                            dailyUsageMinutes INTEGER NOT NULL,
                            lastSessionTimestamp INTEGER NOT NULL
                        )
                        """.trimIndent()
                    )
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS letter_progress (
                            char TEXT NOT NULL PRIMARY KEY,
                            letterName TEXT NOT NULL,
                            isUnlocked INTEGER NOT NULL,
                            visualRecognizedCount INTEGER NOT NULL,
                            soundRecognizedCount INTEGER NOT NULL,
                            writingAccuracyScore INTEGER NOT NULL,
                            masteryPercent INTEGER NOT NULL,
                            timesConfused INTEGER NOT NULL,
                            lastPracticedTime INTEGER NOT NULL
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
                            timestamp INTEGER NOT NULL
                        )
                        """.trimIndent()
                    )
                }

                override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}
            }

            val v1Db = helper.writableDatabase
            v1Db.execSQL(
                "INSERT INTO kid_profile VALUES (1, 'أَمِير', 'boy_zaid', 37, 18, 2, 1, 15, 1700000000000)"
            )
            ArabicCurriculum.letters.forEachIndexed { idx, l ->
                val mastery = if (idx == 1) 82 else 0
                v1Db.execSQL(
                    "INSERT INTO letter_progress VALUES ('${l.char}', '${l.name}', 1, 0, 0, 0, $mastery, 0, 0)"
                )
            }
            v1Db.execSQL(
                "INSERT INTO game_records (gameName, score, starsEarned, timestamp) VALUES ('test_game', 80, 5, 1700000000000)"
            )
            v1Db.close()
            helper.close()

            // Open with Room v3 + MIGRATION_1_2 + MIGRATION_2_3
            val migratedDb = Room.databaseBuilder(context, AppDatabase::class.java, dbName)
                .allowMainThreadQueries()
                .addMigrations(*AppDatabase.ALL_MIGRATIONS)
                .build()
            val repo = LearningRepository.createForTesting(migratedDb)
            repo.seedInitialDataIfNeeded()

            val migratedProfile = repo.profileFlow.first()!!
            assertEquals("أَمِير", migratedProfile.name)
            assertEquals(37, migratedProfile.stars)
            assertEquals(18, migratedProfile.coins)
            assertEquals(true, migratedProfile.completedOnboarding)

            val baaProgress = migratedDb.letterProgressDao().getProgressForLetter("ب")!!
            assertEquals(82, baaProgress.masteryPercent)

            val games = repo.recentGamesFlow.first()
            assertEquals(1, games.size)
            assertEquals("test_game", games[0].gameName)

            // Verify new v2 tables work seamlessly after migration
            val recorded = repo.recordLearningAttempt(
                AttemptInput(
                    attemptId = "post_migration_1",
                    targetId = "ت",
                    skillType = SkillType.VISUAL_RECOGNITION,
                    activityType = ActivityType.LETTER_QUIZ,
                    isCorrect = true,
                    timestamp = 1_700_000_050_000L
                )
            )
            assertTrue(recorded)
            assertEquals(1, repo.getParentAnalyticsOnce().totalAttempts)

            migratedDb.close()
        } finally {
            context.deleteDatabase(dbName)
        }
    }
}
