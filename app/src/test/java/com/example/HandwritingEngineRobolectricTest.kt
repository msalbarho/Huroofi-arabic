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
import com.example.engine.SkillType
import com.example.engine.ActivityType
import com.example.engine.MasteryCalculator
import com.example.handwriting.AdvancedHandwritingEngine
import com.example.handwriting.ArabicHandwritingCatalog
import com.example.handwriting.DrawnStroke
import com.example.handwriting.HandwritingStage
import com.example.handwriting.MotorAssessment
import com.example.handwriting.WordHandwriting
import com.example.handwriting.WordWritingResult
import com.example.ui.screens.LetterTracingScreen
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HandwritingEngineRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun motorProgressNeverChangesLetterMasteryAndPaysOnlyOncePerChild() = runBlocking {
        val (db, repo) = createInMemoryRepo()
        try {
            repo.seedInitialDataIfNeeded()
            val child = db.kidProfileDao().getProfile()!!
            val other = child.copy(profileId = "motor-other")
            db.kidProfileDao().insertOrUpdateProfile(other)
            val letters = db.letterProgressDao().getAllLetterProgressOnce(child.profileId)
            val passed = MotorAssessment(null, 1, 100)
            val task = "vertical-1"
            assertEquals(false to false, repo.recordMotorAttempt("view", task,
                HandwritingStage.WATCH_AND_LEARN, passed, false, child.profileId))
            assertEquals(true to true, repo.recordMotorAttempt("guided", task,
                HandwritingStage.FULL_TRACING, passed, true, child.profileId))
            assertEquals(false to false, repo.recordMotorAttempt("guided", task,
                HandwritingStage.FULL_TRACING, passed, true, child.profileId))
            assertEquals(true to false, repo.recordMotorAttempt("independent", task,
                HandwritingStage.FREE_WRITING, passed, false, child.profileId))
            assertEquals(true to true, repo.recordMotorAttempt("independent", task,
                HandwritingStage.FREE_WRITING, passed, false, other.profileId))
            val own = db.learningAttemptDao().getAllAttemptsOnce(child.profileId)
            assertEquals(setOf(0, 2), own.map { it.assistanceLevel }.toSet())
            assertTrue(own.all { it.skillType == SkillType.PRE_WRITING.name })
            assertEquals(letters, db.letterProgressDao().getAllLetterProgressOnce(child.profileId))
            assertEquals(1, db.kidProfileDao().getProfile(child.profileId)!!.stars)
            assertEquals(1, db.kidProfileDao().getProfile(other.profileId)!!.stars)
            assertEquals(1, db.learningAttemptDao().getAllAttemptsOnce(other.profileId).size)
        } finally {
            db.close()
        }
    }

    @Test
    fun wordCopyDictationAndLetterEvidenceAreDistinctAndRewardsAreIdempotent() = runBlocking {
        val (db, repo) = createInMemoryRepo()
        try {
            repo.seedInitialDataIfNeeded()
            val child = db.kidProfileDao().getProfile()!!
            val other = child.copy(profileId = "word-writing-other")
            db.kidProfileDao().insertOrUpdateProfile(other)
            val passed = WordWritingResult(null, 100, 0f, true)
            val start = 1_700_000_000_000L
            val day = MasteryCalculator.DAY_MILLIS
            suspend fun record(id: String, independent: Boolean, dictation: Boolean, stamp: Long, profile: String = child.profileId) =
                repo.recordWordWriting(id, "w_bear", HandwritingStage.FREE_WRITING, passed, independent, dictation, profile, stamp)

            assertEquals(true to true, record("word-assist", false, false, start))
            assertEquals(true to true, record("word-copy", true, false, start))
            assertEquals(false to false, record("word-copy", true, false, start))
            assertEquals(true to true, record("word-copy", true, false, start, other.profileId))
            assertEquals(true to false, record("word-copy-review", true, false, start + day))
            assertEquals(true to true, record("dictation", true, true, start))
            assertEquals(true to false, record("dictation-review", true, true, start + day))
            assertEquals(true to false, record("dictation-second-review", true, true, start + 3 * day))
            val skills = db.skillProgressDao()
            val writingKey = "${SkillType.WRITING.name}:"
            assertTrue(skills.getSkillProgress(writingKey + WordHandwriting.DICTATION_PREFIX + "w_bear")!!
                .masteryPercent >= MasteryCalculator.MASTERY_THRESHOLD)
            assertTrue(skills.getSkillProgress(writingKey + WordHandwriting.COPY_PREFIX + "w_bear", other.profileId)!!
                .masteryPercent < MasteryCalculator.MASTERY_THRESHOLD)
            assertEquals(0, db.letterProgressDao().getProgressForLetter("ب")!!.writingAccuracyScore)
            assertEquals(12, db.kidProfileDao().getProfile()!!.stars)
            assertEquals(5, db.kidProfileDao().getProfile(other.profileId)!!.stars)
        } finally {
            db.close()
        }
    }

    @Test
    fun assistedFreeWritingStaysPracticeAndIndependentEvidenceIsProfileScoped() = runBlocking {
        val (db, repo) = createInMemoryRepo()
        try {
            repo.seedInitialDataIfNeeded()
            val original = db.kidProfileDao().getProfile()!!
            val other = original.copy(profileId = "writing-review-other")
            db.kidProfileDao().insertOrUpdateProfile(other)
            val now = 1_700_000_000_000L
            val spec = ArabicHandwritingCatalog.getSpec("ب")
            val result = AdvancedHandwritingEngine.evaluate(spec, buildValidStrokes("ب"), HandwritingStage.FREE_WRITING)
            assertTrue(result.isAccepted)
            repeat(4) { i -> repo.recordHandwritingAttempt("assisted-$i", result, 1, now + i) }
            val skills = db.skillProgressDao()
            val key = "${SkillType.WRITING.name}:ب"
            assertTrue(skills.getSkillProgress(key)!!.masteryPercent < MasteryCalculator.MASTERY_THRESHOLD)
            assertTrue(db.learningAttemptDao().getAllAttemptsOnce().all {
                it.activityType == ActivityType.TRACING_PARTIAL.name && it.assistanceLevel >= 2
            })
            assertEquals(3, db.kidProfileDao().getProfile()!!.stars)
            assertEquals(true to true, repo.recordHandwritingAttempt("independent", result, 0, now + 10))
            assertEquals(false to false, repo.recordHandwritingAttempt("independent", result, 0, now + 10))
            assertEquals(true to true, repo.recordHandwritingAttempt("independent", result, 0,
                now + MasteryCalculator.DAY_MILLIS, other.profileId))
            assertEquals(8, db.kidProfileDao().getProfile()!!.stars)
            assertEquals(5, db.kidProfileDao().getProfile(other.profileId)!!.stars)
            assertTrue(skills.getSkillProgress(key)!!.masteryPercent < MasteryCalculator.MASTERY_THRESHOLD)
            assertEquals(5, db.handwritingAttemptDao().getAttemptsForLetter("ب").size)
            assertEquals(1, db.handwritingAttemptDao().getAttemptsForLetter("ب", other.profileId).size)
        } finally {
            db.close()
        }
    }

    private fun createInMemoryRepo(): Pair<AppDatabase, LearningRepository> {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        return db to LearningRepository.createForTesting(db)
    }

    private fun buildValidStrokes(letterChar: String) =
        ArabicHandwritingCatalog.getSpec(letterChar).strokes.map { guide ->
            if (guide.isDotStroke) DrawnStroke(listOf(guide.points.first()))
            else DrawnStroke(AdvancedHandwritingEngine.resamplePolyline(guide.points, 20))
        }

    @Test
    fun watchAndLearnStage_neverCountsAsMasteryOrAwardsStars() = runBlocking {
        val (db, repo) = createInMemoryRepo()
        try {
            repo.seedInitialDataIfNeeded()
            val spec = ArabicHandwritingCatalog.getSpec("ب")
            val watchEval = AdvancedHandwritingEngine.evaluate(
                spec = spec,
                drawnStrokes = buildValidStrokes("ب"),
                stage = HandwritingStage.WATCH_AND_LEARN
            )
            assertFalse(watchEval.isAccepted)

            val (recorded, rewarded) = repo.recordHandwritingAttempt(
                attemptId = "watch_should_ignore",
                evaluation = watchEval,
                assistanceUsed = 0,
                timestamp = 1_700_000_000_000L
            )
            assertFalse(recorded)
            assertFalse(rewarded)

            val analytics = repo.getParentAnalyticsOnce()
            assertEquals(0, analytics.totalAttempts)
            assertEquals(0, analytics.totalStars)
            assertEquals(0, analytics.skillAverages[SkillType.WRITING])
        } finally {
            db.close()
        }
    }

    @Test
    fun handwritingSuccess_onlyAffectsWritingSkill_andUnassistedFreeWritingRanksHigher() = runBlocking {
        val (db, repo) = createInMemoryRepo()
        try {
            repo.seedInitialDataIfNeeded()
            val now = 1_700_000_000_000L
            val spec = ArabicHandwritingCatalog.getSpec("ب")
            val strokes = buildValidStrokes("ب")

            // Full tracing with assistance (3 attempts) vs Free writing without assistance (3 attempts across 2 stages)
            val guidedEval = AdvancedHandwritingEngine.evaluate(spec, strokes, HandwritingStage.FULL_TRACING)
            assertTrue(guidedEval.isAccepted)
            repeat(3) { idx ->
                repo.recordHandwritingAttempt("hw_guided_baa_$idx", guidedEval, assistanceUsed = 1, timestamp = now + idx * 1000L)
            }

            val taaSpec = ArabicHandwritingCatalog.getSpec("ت")
            val taaStrokes = buildValidStrokes("ت")
            val partialEval = AdvancedHandwritingEngine.evaluate(taaSpec, taaStrokes, HandwritingStage.PARTIAL_ASSISTANCE)
            val freeEval = AdvancedHandwritingEngine.evaluate(taaSpec, taaStrokes, HandwritingStage.FREE_WRITING)
            assertTrue(partialEval.isAccepted)
            assertTrue(freeEval.isAccepted)
            repo.recordHandwritingAttempt("hw_partial_taa_1", partialEval, assistanceUsed = 0, timestamp = now)
            repo.recordHandwritingAttempt("hw_free_taa_1", freeEval, assistanceUsed = 0, timestamp = now + 1000L)
            repo.recordHandwritingAttempt("hw_free_taa_2", freeEval, assistanceUsed = 0, timestamp = now + 2000L)

            val baaWritingSkill = db.skillProgressDao().getSkillProgress("${SkillType.WRITING.name}:ب")!!
            val taaWritingSkill = db.skillProgressDao().getSkillProgress("${SkillType.WRITING.name}:ت")!!
            assertTrue(
                "Unassisted FREE_WRITING mastery (${taaWritingSkill.masteryPercent}) must exceed assisted FULL_TRACING (${baaWritingSkill.masteryPercent})",
                taaWritingSkill.masteryPercent > baaWritingSkill.masteryPercent
            )

            // Verify VISUAL and PHONETIC remain untouched (0)
            val analytics = repo.getParentAnalyticsOnce(now + 2000L)
            assertTrue((analytics.skillAverages[SkillType.WRITING] ?: 0) > 0)
            assertEquals(0, analytics.skillAverages[SkillType.VISUAL_RECOGNITION])
            assertEquals(0, analytics.skillAverages[SkillType.PHONETIC_RECOGNITION])
        } finally {
            db.close()
        }
    }

    @Test
    fun duplicateHandwritingAttempt_andRepeatedStageCompletion_neverAwardDuplicateStars() = runBlocking {
        val (db, repo) = createInMemoryRepo()
        try {
            repo.seedInitialDataIfNeeded()
            val spec = ArabicHandwritingCatalog.getSpec("أ")
            val eval = AdvancedHandwritingEngine.evaluate(spec, buildValidStrokes("أ"), HandwritingStage.FREE_WRITING)
            assertTrue(eval.isAccepted)

            val (rec1, rew1) = repo.recordHandwritingAttempt("hw_dup_1", eval, assistanceUsed = 0, timestamp = 1_700_000_000_000L)
            val (recDup, rewDup) = repo.recordHandwritingAttempt("hw_dup_1", eval, assistanceUsed = 0, timestamp = 1_700_000_001_000L)
            val (rec2, rew2) = repo.recordHandwritingAttempt("hw_dup_2", eval, assistanceUsed = 0, timestamp = 1_700_000_002_000L)

            assertTrue(rec1)
            assertTrue(rew1)
            assertFalse("Duplicate attemptId must be ignored", recDup)
            assertFalse(rewDup)
            assertTrue("New valid practice attempt logs learning progress", rec2)
            assertFalse("Completing same stage again must NOT award duplicate stage stars", rew2)

            val stars = repo.profileFlow.first()!!.stars
            assertEquals(5, stars)
        } finally {
            db.close()
        }
    }

    @Test
    fun roomMigration_2_to_3_preservesAllPhase02DataWithoutDestructiveReset() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "huroofi_mig_2_3_test_${System.nanoTime()}.db"
        context.deleteDatabase(dbName)

        try {
            // Create genuine Room v2 schema database with Phase 02 progress
            val helper = object : SQLiteOpenHelper(context, dbName, null, 2) {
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
                            lastSessionTimestamp INTEGER NOT NULL,
                            lastScreenRoute TEXT NOT NULL DEFAULT 'letter_learning',
                            lastLetterIndex INTEGER NOT NULL DEFAULT 0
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
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS skill_progress (
                            skillKey TEXT NOT NULL PRIMARY KEY,
                            targetId TEXT NOT NULL,
                            skillType TEXT NOT NULL,
                            attemptsCount INTEGER NOT NULL DEFAULT 0,
                            correctCount INTEGER NOT NULL DEFAULT 0,
                            wrongCount INTEGER NOT NULL DEFAULT 0,
                            distinctActivities TEXT NOT NULL DEFAULT '',
                            totalAssistance INTEGER NOT NULL DEFAULT 0,
                            masteryPercent INTEGER NOT NULL DEFAULT 0,
                            reviewStage INTEGER NOT NULL DEFAULT 0,
                            easeFactor REAL NOT NULL DEFAULT 1.0,
                            lastAttemptTimestamp INTEGER NOT NULL DEFAULT 0,
                            nextReviewTimestamp INTEGER NOT NULL DEFAULT 0,
                            lastActivityType TEXT NOT NULL DEFAULT '',
                            recommendedActivityType TEXT NOT NULL DEFAULT '',
                            latestScore INTEGER NOT NULL DEFAULT 0
                        )
                        """.trimIndent()
                    )
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS learning_attempts (
                            attemptId TEXT NOT NULL PRIMARY KEY,
                            targetId TEXT NOT NULL,
                            skillType TEXT NOT NULL,
                            activityType TEXT NOT NULL,
                            isCorrect INTEGER NOT NULL,
                            assistanceLevel INTEGER NOT NULL DEFAULT 0,
                            responseTimeMs INTEGER NOT NULL DEFAULT 0,
                            timestamp INTEGER NOT NULL DEFAULT 0
                        )
                        """.trimIndent()
                    )
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS reward_claims (
                            claimKey TEXT NOT NULL PRIMARY KEY,
                            starsAwarded INTEGER NOT NULL,
                            coinsAwarded INTEGER NOT NULL,
                            claimedAt INTEGER NOT NULL
                        )
                        """.trimIndent()
                    )
                }

                override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}
            }

            val v2Db = helper.writableDatabase
            v2Db.execSQL(
                "INSERT INTO kid_profile VALUES (1, 'سَلْمَى', 'girl_salma', 24, 12, 2, 1, 10, 1700000000000, 'letter_tracing', 1)"
            )
            ArabicCurriculum.letters.forEach { l ->
                v2Db.execSQL("INSERT INTO letter_progress VALUES ('${l.char}', '${l.name}', 1, 2, 1, 0, 45, 0, 1700000000000)")
            }
            v2Db.execSQL(
                "INSERT INTO learning_attempts VALUES ('phase2_att_1', 'ب', 'VISUAL_RECOGNITION', 'LETTER_QUIZ', 1, 0, 900, 1700000000000)"
            )
            v2Db.execSQL(
                "INSERT INTO reward_claims VALUES ('phase2_claim_1', 24, 12, 1700000000000)"
            )
            v2Db.close()
            helper.close()

            val migratedDb = Room.databaseBuilder(context, AppDatabase::class.java, dbName)
                .allowMainThreadQueries()
                .addMigrations(*AppDatabase.ALL_MIGRATIONS)
                .build()
            val repo = LearningRepository.createForTesting(migratedDb)
            repo.seedInitialDataIfNeeded()

            // Verify existing Phase 02 data survived intact
            val profile = repo.profileFlow.first()!!
            assertEquals("سَلْمَى", profile.name)
            assertEquals(24, profile.stars)
            assertEquals(12, profile.coins)
            assertEquals(1, profile.lastLetterIndex)
            assertEquals(1, migratedDb.learningAttemptDao().getAllAttemptsOnce().size)

            // Verify new v3 handwriting_attempts table works and preserves existing claims
            val eval = AdvancedHandwritingEngine.evaluate(
                ArabicHandwritingCatalog.getSpec("ب"),
                buildValidStrokes("ب"),
                HandwritingStage.FREE_WRITING
            )
            val (rec, rew) = repo.recordHandwritingAttempt("hw_post_mig_1", eval, assistanceUsed = 0, timestamp = 1_700_000_050_000L)
            assertTrue(rec)
            assertTrue(rew)
            assertEquals(1, repo.getHandwritingAttemptsForLetter("ب").size)
            assertEquals(29, repo.profileFlow.first()!!.stars)

            migratedDb.close()
        } finally {
            context.deleteDatabase(dbName)
        }
    }

    @Test
    fun letterTracingScreen_watchDemoAndReplay_neverRecordAttempt() {
        var recordedAttempts = 0

        composeRule.setContent {
            LetterTracingScreen(
                letterIndex = 1,
                stars = 0,
                handwritingAttempts = emptyList(),
                onNavigateBack = {},
                onRecordHandwritingAttempt = { _, _, _ -> recordedAttempts++ },
                onSpeak = {}
            )
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tracing_demo_button").performClick()
        composeRule.waitForIdle()
        assertEquals("Replaying Stage 1 Watch animation must never record mastery attempts", 0, recordedAttempts)

        // Move to Stage 2
        composeRule.onNodeWithTag("tracing_start_stage2_button").performClick()
        composeRule.waitForIdle()
        // Empty verify must also not record attempt
        composeRule.onNodeWithTag("tracing_verify_button").performClick()
        composeRule.waitForIdle()
        assertEquals("Verifying an empty canvas must not record a persistent attempt", 0, recordedAttempts)
    }
}
