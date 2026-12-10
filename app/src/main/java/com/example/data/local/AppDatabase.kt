package com.example.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Update
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "kid_profile")
data class KidProfileEntity(
    @PrimaryKey val profileId: String = DEFAULT_PROFILE_ID,
    val id: Int = 1,
    val name: String = "بَطَلِي",
    val companionId: String = "boy_zaid",
    val stars: Int = 0,
    val coins: Int = 0,
    val currentLevel: Int = 1,
    val completedOnboarding: Boolean = false,
    val dailyUsageMinutes: Int = 0,
    val lastSessionTimestamp: Long = 0L,
    val lastScreenRoute: String = "letter_learning",
    val lastLetterIndex: Int = 0,
    val ageGroupId: String = "age_5_6",
    val avatarColorId: String = "sky_blue",
    val outfitStyleId: String = "adventurer",
    val avatarAccessoryId: String = "classic",
    val startingLevelId: String = "beginner",
    val createdAt: Long = 0L
) {
    companion object {
        const val DEFAULT_PROFILE_ID = "default_child_1"
    }
}

@Entity(
    tableName = "letter_progress",
    primaryKeys = ["profileId", "char"]
)
data class LetterProgressEntity(
    val char: String,
    val letterName: String,
    val isUnlocked: Boolean = true,
    val visualRecognizedCount: Int = 0,
    val soundRecognizedCount: Int = 0,
    val writingAccuracyScore: Int = 0, // 0 to 100
    val masteryPercent: Int = 0, // 0 to 100
    val timesConfused: Int = 0,
    val lastPracticedTime: Long = 0L,
    val profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
)

@Entity(tableName = "game_records")
data class GameRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val gameName: String,
    val score: Int,
    val starsEarned: Int,
    val timestamp: Long = 0L,
    val profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
)

@Entity(
    tableName = "skill_progress",
    primaryKeys = ["profileId", "skillKey"]
)
data class SkillProgressEntity(
    val skillKey: String, // "${skillType}:${targetId}"
    val targetId: String,
    val skillType: String,
    val attemptsCount: Int = 0,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val distinctActivities: String = "",
    val totalAssistance: Int = 0,
    val masteryPercent: Int = 0,
    val reviewStage: Int = 0,
    val easeFactor: Float = 1.0f,
    val lastAttemptTimestamp: Long = 0L,
    val nextReviewTimestamp: Long = 0L,
    val lastActivityType: String = "",
    val recommendedActivityType: String = "",
    val latestScore: Int = 0,
    val profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
)

@Entity(
    tableName = "learning_attempts",
    primaryKeys = ["profileId", "attemptId"]
)
data class LearningAttemptEntity(
    val attemptId: String,
    val targetId: String,
    val skillType: String,
    val activityType: String,
    val isCorrect: Boolean,
    val assistanceLevel: Int = 0,
    val responseTimeMs: Long = 0L,
    val timestamp: Long = 0L,
    val profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
)

@Entity(
    tableName = "reward_claims",
    primaryKeys = ["profileId", "claimKey"]
)
data class RewardClaimEntity(
    val claimKey: String,
    val starsAwarded: Int,
    val coinsAwarded: Int,
    val claimedAt: Long,
    val profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
)

@Entity(
    tableName = "handwriting_attempts",
    primaryKeys = ["profileId", "attemptId"]
)
data class HandwritingAttemptEntity(
    val attemptId: String,
    val letterId: String,
    val letterShape: String,
    val trainingStage: String,
    val isCorrect: Boolean,
    val overallScore: Int,
    val pathCoverage: Int,
    val directionValid: Boolean,
    val partsComplete: Boolean,
    val dotsValid: Boolean,
    val assistanceUsed: Int,
    val timestamp: Long,
    val profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
)

@Entity(
    tableName = "learning_activity_sessions",
    primaryKeys = ["profileId", "sessionId"],
    indices = [Index(value = ["profileId", "startedAtEpochMs"])]
)
data class LearningActivitySessionEntity(
    val sessionId: String,
    val profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID,
    val activityCategory: String, // LETTERS, WRITING, PHONETICS, HARAKAT, READING_CASTLE, STORIES, GAMES, WORDS
    val routeKey: String,
    val targetId: String = "",
    val startedAtEpochMs: Long,
    val endedAtEpochMs: Long,
    val durationSeconds: Long,
    val completed: Boolean = false,
    val challengesCompleted: Int = 0
)

@Dao
interface KidProfileDao {
    @Query("SELECT * FROM kid_profile ORDER BY createdAt ASC, id ASC")
    fun getAllProfilesFlow(): Flow<List<KidProfileEntity>>

    @Query("SELECT * FROM kid_profile ORDER BY createdAt ASC, id ASC")
    suspend fun getAllProfilesOnce(): List<KidProfileEntity>

    @Query("SELECT * FROM kid_profile WHERE profileId = :profileId LIMIT 1")
    fun getProfileFlow(profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID): Flow<KidProfileEntity?>

    @Query("SELECT * FROM kid_profile WHERE profileId = :profileId LIMIT 1")
    suspend fun getProfile(profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID): KidProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: KidProfileEntity)

    @Query("DELETE FROM kid_profile WHERE profileId = :profileId")
    suspend fun deleteProfile(profileId: String)
}

@Dao
interface LetterProgressDao {
    @Query("SELECT * FROM letter_progress WHERE profileId = :profileId")
    fun getAllLetterProgress(profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID): Flow<List<LetterProgressEntity>>

    @Query("SELECT * FROM letter_progress WHERE profileId = :profileId")
    suspend fun getAllLetterProgressOnce(profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID): List<LetterProgressEntity>

    @Query("SELECT * FROM letter_progress WHERE profileId = :profileId AND char = :char LIMIT 1")
    suspend fun getProgressForLetter(
        char: String,
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ): LetterProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(letters: List<LetterProgressEntity>)

    @Update
    suspend fun update(letterProgress: LetterProgressEntity)

    @Query("DELETE FROM letter_progress WHERE profileId = :profileId")
    suspend fun deleteAllForProfile(profileId: String)
}

@Dao
interface GameRecordDao {
    @Query("SELECT * FROM game_records WHERE profileId = :profileId ORDER BY timestamp DESC LIMIT 20")
    fun getRecentGames(profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID): Flow<List<GameRecordEntity>>

    @Query("SELECT * FROM game_records WHERE profileId = :profileId ORDER BY timestamp DESC")
    suspend fun getAllGamesForProfileOnce(profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID): List<GameRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun recordGame(record: GameRecordEntity)

    @Query("DELETE FROM game_records WHERE profileId = :profileId")
    suspend fun deleteAllForProfile(profileId: String)
}

@Dao
interface SkillProgressDao {
    @Query("SELECT * FROM skill_progress WHERE profileId = :profileId")
    fun getAllSkillProgressFlow(profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID): Flow<List<SkillProgressEntity>>

    @Query("SELECT * FROM skill_progress WHERE profileId = :profileId")
    suspend fun getAllSkillProgressOnce(profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID): List<SkillProgressEntity>

    @Query("SELECT * FROM skill_progress WHERE profileId = :profileId AND targetId = :targetId")
    suspend fun getSkillsForTarget(
        targetId: String,
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ): List<SkillProgressEntity>

    @Query("SELECT * FROM skill_progress WHERE profileId = :profileId AND skillKey = :skillKey LIMIT 1")
    suspend fun getSkillProgress(
        skillKey: String,
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ): SkillProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSkillProgress(skillProgress: SkillProgressEntity)

    @Query("DELETE FROM skill_progress WHERE profileId = :profileId")
    suspend fun deleteAllForProfile(profileId: String)
}

@Dao
interface LearningAttemptDao {
    @Query("SELECT * FROM learning_attempts WHERE profileId = :profileId AND skillType = 'PRE_WRITING' ORDER BY timestamp DESC")
    fun getMotorAttemptsFlow(profileId: String): Flow<List<LearningAttemptEntity>>

    @Query("SELECT * FROM learning_attempts WHERE profileId = :profileId AND targetId LIKE 'word-writing:%' ORDER BY timestamp DESC")
    fun getWordWritingAttemptsFlow(profileId: String): Flow<List<LearningAttemptEntity>>

    @Query("SELECT COALESCE(MAX(timestamp) - MIN(timestamp), 0) >= :minimumInterval FROM learning_attempts WHERE profileId = :profileId AND targetId = :targetId AND isCorrect = 1 AND assistanceLevel = 0")
    suspend fun hasSpacedIndependentReviews(targetId: String, profileId: String, minimumInterval: Long): Boolean
    @Query("SELECT * FROM learning_attempts WHERE profileId = :profileId ORDER BY timestamp DESC LIMIT 200")
    fun getRecentAttemptsFlow(profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID): Flow<List<LearningAttemptEntity>>

    @Query("SELECT * FROM learning_attempts WHERE profileId = :profileId ORDER BY timestamp DESC")
    suspend fun getAllAttemptsOnce(profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID): List<LearningAttemptEntity>

    @Query("SELECT * FROM learning_attempts WHERE profileId = :profileId AND attemptId = :attemptId LIMIT 1")
    suspend fun getAttemptById(
        attemptId: String,
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ): LearningAttemptEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAttempt(attempt: LearningAttemptEntity): Long

    @Query("DELETE FROM learning_attempts WHERE profileId = :profileId")
    suspend fun deleteAllForProfile(profileId: String)
}

@Dao
interface RewardClaimDao {
    @Query("SELECT * FROM reward_claims WHERE profileId = :profileId ORDER BY claimedAt DESC")
    suspend fun getAllClaimsOnce(profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID): List<RewardClaimEntity>

    @Query("SELECT * FROM reward_claims WHERE profileId = :profileId AND claimKey = :claimKey LIMIT 1")
    suspend fun getClaim(
        claimKey: String,
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ): RewardClaimEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertClaim(claim: RewardClaimEntity): Long

    @Query("DELETE FROM reward_claims WHERE profileId = :profileId")
    suspend fun deleteAllForProfile(profileId: String)
}

@Dao
interface HandwritingAttemptDao {
    @Query("SELECT * FROM handwriting_attempts WHERE profileId = :profileId ORDER BY timestamp DESC")
    fun getAllHandwritingAttemptsFlow(profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID): Flow<List<HandwritingAttemptEntity>>

    @Query("SELECT * FROM handwriting_attempts WHERE profileId = :profileId ORDER BY timestamp DESC")
    suspend fun getAllHandwritingAttemptsOnce(profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID): List<HandwritingAttemptEntity>

    @Query("SELECT * FROM handwriting_attempts WHERE profileId = :profileId AND letterId = :letterId ORDER BY timestamp DESC")
    suspend fun getAttemptsForLetter(
        letterId: String,
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ): List<HandwritingAttemptEntity>

    @Query("SELECT COUNT(*) FROM handwriting_attempts WHERE profileId = :profileId AND letterId = :letterId AND isCorrect = 0")
    suspend fun getMistakeCountForLetter(
        letterId: String,
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertHandwritingAttempt(attempt: HandwritingAttemptEntity): Long

    @Query("DELETE FROM handwriting_attempts WHERE profileId = :profileId")
    suspend fun deleteAllForProfile(profileId: String)
}

@Dao
interface LearningActivitySessionDao {
    @Query("SELECT * FROM learning_activity_sessions WHERE profileId = :profileId ORDER BY startedAtEpochMs DESC")
    fun getSessionsForProfileFlow(profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID): Flow<List<LearningActivitySessionEntity>>

    @Query("SELECT * FROM learning_activity_sessions WHERE profileId = :profileId ORDER BY startedAtEpochMs DESC")
    suspend fun getSessionsForProfileOnce(profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID): List<LearningActivitySessionEntity>

    @Query("SELECT COALESCE(SUM(durationSeconds), 0) FROM learning_activity_sessions WHERE profileId = :profileId AND startedAtEpochMs >= :sinceEpochMs")
    suspend fun getActiveSecondsSince(
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID,
        sinceEpochMs: Long
    ): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSession(session: LearningActivitySessionEntity)

    @Query("DELETE FROM learning_activity_sessions WHERE profileId = :profileId")
    suspend fun deleteAllForProfile(profileId: String)
}

@Database(
    entities = [
        KidProfileEntity::class,
        LetterProgressEntity::class,
        GameRecordEntity::class,
        SkillProgressEntity::class,
        LearningAttemptEntity::class,
        RewardClaimEntity::class,
        HandwritingAttemptEntity::class,
        LearningActivitySessionEntity::class
    ],
    version = 5,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun kidProfileDao(): KidProfileDao
    abstract fun letterProgressDao(): LetterProgressDao
    abstract fun gameRecordDao(): GameRecordDao
    abstract fun skillProgressDao(): SkillProgressDao
    abstract fun learningAttemptDao(): LearningAttemptDao
    abstract fun rewardClaimDao(): RewardClaimDao
    abstract fun handwritingAttemptDao(): HandwritingAttemptDao
    abstract fun learningActivitySessionDao(): LearningActivitySessionDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE kid_profile ADD COLUMN lastScreenRoute TEXT NOT NULL DEFAULT 'letter_learning'")
                db.execSQL("ALTER TABLE kid_profile ADD COLUMN lastLetterIndex INTEGER NOT NULL DEFAULT 0")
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
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS handwriting_attempts (
                        attemptId TEXT NOT NULL PRIMARY KEY,
                        letterId TEXT NOT NULL,
                        letterShape TEXT NOT NULL,
                        trainingStage TEXT NOT NULL,
                        isCorrect INTEGER NOT NULL,
                        overallScore INTEGER NOT NULL,
                        pathCoverage INTEGER NOT NULL,
                        directionValid INTEGER NOT NULL,
                        partsComplete INTEGER NOT NULL,
                        dotsValid INTEGER NOT NULL,
                        assistanceUsed INTEGER NOT NULL DEFAULT 0,
                        timestamp INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val defId = KidProfileEntity.DEFAULT_PROFILE_ID

                // 1. kid_profile -> add profileId PK + profile metadata columns preserving existing rows
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS kid_profile_new (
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
                    INSERT INTO kid_profile_new (
                        profileId, id, name, companionId, stars, coins, currentLevel,
                        completedOnboarding, dailyUsageMinutes, lastSessionTimestamp,
                        lastScreenRoute, lastLetterIndex, ageGroupId, avatarColorId,
                        outfitStyleId, avatarAccessoryId, startingLevelId, createdAt
                    )
                    SELECT
                        CASE WHEN id = 1 THEN '$defId' ELSE 'legacy_' || id END,
                        id, name, companionId, stars, coins, currentLevel,
                        completedOnboarding, dailyUsageMinutes, lastSessionTimestamp,
                        lastScreenRoute, lastLetterIndex, 'age_5_6', 'sky_blue',
                        'adventurer', 'classic', 'beginner', lastSessionTimestamp
                    FROM kid_profile
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE kid_profile")
                db.execSQL("ALTER TABLE kid_profile_new RENAME TO kid_profile")

                // 2. letter_progress -> composite PK (profileId, char)
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS letter_progress_new (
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
                    INSERT INTO letter_progress_new (
                        char, letterName, isUnlocked, visualRecognizedCount,
                        soundRecognizedCount, writingAccuracyScore, masteryPercent,
                        timesConfused, lastPracticedTime, profileId
                    )
                    SELECT
                        char, letterName, isUnlocked, visualRecognizedCount,
                        soundRecognizedCount, writingAccuracyScore, masteryPercent,
                        timesConfused, lastPracticedTime, '$defId'
                    FROM letter_progress
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE letter_progress")
                db.execSQL("ALTER TABLE letter_progress_new RENAME TO letter_progress")

                // 3. game_records -> add profileId column preserving existing auto-increment ids
                db.execSQL("ALTER TABLE game_records ADD COLUMN profileId TEXT NOT NULL DEFAULT '$defId'")

                // 4. skill_progress -> composite PK (profileId, skillKey)
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS skill_progress_new (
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
                    INSERT INTO skill_progress_new (
                        skillKey, targetId, skillType, attemptsCount, correctCount,
                        wrongCount, distinctActivities, totalAssistance, masteryPercent,
                        reviewStage, easeFactor, lastAttemptTimestamp, nextReviewTimestamp,
                        lastActivityType, recommendedActivityType, latestScore, profileId
                    )
                    SELECT
                        skillKey, targetId, skillType, attemptsCount, correctCount,
                        wrongCount, distinctActivities, totalAssistance, masteryPercent,
                        reviewStage, easeFactor, lastAttemptTimestamp, nextReviewTimestamp,
                        lastActivityType, recommendedActivityType, latestScore, '$defId'
                    FROM skill_progress
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE skill_progress")
                db.execSQL("ALTER TABLE skill_progress_new RENAME TO skill_progress")

                // 5. learning_attempts -> composite PK (profileId, attemptId)
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS learning_attempts_new (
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
                    INSERT INTO learning_attempts_new (
                        attemptId, targetId, skillType, activityType, isCorrect,
                        assistanceLevel, responseTimeMs, timestamp, profileId
                    )
                    SELECT
                        attemptId, targetId, skillType, activityType, isCorrect,
                        assistanceLevel, responseTimeMs, timestamp, '$defId'
                    FROM learning_attempts
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE learning_attempts")
                db.execSQL("ALTER TABLE learning_attempts_new RENAME TO learning_attempts")

                // 6. reward_claims -> composite PK (profileId, claimKey)
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS reward_claims_new (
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
                    INSERT INTO reward_claims_new (
                        claimKey, starsAwarded, coinsAwarded, claimedAt, profileId
                    )
                    SELECT
                        claimKey, starsAwarded, coinsAwarded, claimedAt, '$defId'
                    FROM reward_claims
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE reward_claims")
                db.execSQL("ALTER TABLE reward_claims_new RENAME TO reward_claims")

                // 7. handwriting_attempts -> composite PK (profileId, attemptId)
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS handwriting_attempts_new (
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
                    """
                    INSERT INTO handwriting_attempts_new (
                        attemptId, letterId, letterShape, trainingStage, isCorrect,
                        overallScore, pathCoverage, directionValid, partsComplete,
                        dotsValid, assistanceUsed, timestamp, profileId
                    )
                    SELECT
                        attemptId, letterId, letterShape, trainingStage, isCorrect,
                        overallScore, pathCoverage, directionValid, partsComplete,
                        dotsValid, assistanceUsed, timestamp, '$defId'
                    FROM handwriting_attempts
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE handwriting_attempts")
                db.execSQL("ALTER TABLE handwriting_attempts_new RENAME TO handwriting_attempts")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS learning_activity_sessions (
                        sessionId TEXT NOT NULL,
                        profileId TEXT NOT NULL,
                        activityCategory TEXT NOT NULL,
                        routeKey TEXT NOT NULL,
                        targetId TEXT NOT NULL DEFAULT '',
                        startedAtEpochMs INTEGER NOT NULL,
                        endedAtEpochMs INTEGER NOT NULL,
                        durationSeconds INTEGER NOT NULL,
                        completed INTEGER NOT NULL DEFAULT 0,
                        challengesCompleted INTEGER NOT NULL DEFAULT 0,
                        PRIMARY KEY(profileId, sessionId)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_learning_activity_sessions_profileId_startedAtEpochMs ON learning_activity_sessions(profileId, startedAtEpochMs)"
                )
            }
        }

        val ALL_MIGRATIONS = arrayOf(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
    }
}
