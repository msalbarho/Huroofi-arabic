package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.audio.AudioPreferencesRepository
import com.example.audio.LocalVoiceRecorder
import com.example.data.local.AppDatabase
import com.example.data.local.KidProfileEntity
import com.example.data.model.ArabicCurriculum
import com.example.data.model.CharacterCompanion
import com.example.data.repository.LearningRepository
import com.example.engine.ActivityType
import com.example.engine.AttemptInput
import com.example.engine.SkillType
import com.example.game.CarColorStyle
import com.example.game.CarModelStyle
import com.example.game.CityWorldState
import com.example.game.GameChallenge
import com.example.game.GameChallengeKind
import com.example.game.GameDifficulty
import com.example.game.GameLearningTarget
import com.example.game.GameOption
import com.example.game.GamePreferencesRepository
import com.example.game.GameSessionState
import com.example.game.GameType
import com.example.game.PlacedCityItem
import com.example.game.SavedRobotSpec
import com.example.handwriting.HandwritingEvaluationResult
import com.example.handwriting.HandwritingStage
import com.example.handwriting.LetterFormType
import com.example.profile.AvatarAccessoryStyle
import com.example.profile.AvatarColorTheme
import com.example.profile.AvatarOutfitStyle
import com.example.profile.ChildAgeGroup
import com.example.profile.ChildProfileDraft
import com.example.profile.ChildStartingLevel
import com.example.profile.ParentPinCrypto
import com.example.profile.ParentSecurityRepository
import com.example.reading.ReadingPreferencesRepository
import com.example.reading.ReadingRoomId
import com.example.story.ArabicStoryCatalog
import com.example.story.StoryPreferencesRepository
import com.example.story.StoryReadingMode
import com.example.ui.components.ParentalGateDialog
import com.example.ui.screens.ProfileManagementScreen
import com.example.ui.screens.ProfileSelectionScreen
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Phase09AProfilesAndIsolationTest {

    @get:Rule
    val composeRule = createComposeRule()

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun createInMemoryRepo(): Pair<AppDatabase, LearningRepository> {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        return db to LearningRepository.createForTesting(db)
    }

    private fun createTempDataStore(scope: CoroutineScope): DataStore<Preferences> {
        val file = File(tempFolder.root, "ds_${UUID.randomUUID()}.preferences_pb")
        return PreferenceDataStoreFactory.create(scope = scope) { file }
    }

    @Test
    fun unlimitedProfilesAndMetadataEditPreserveProgressWithoutPii() = runBlocking {
        val (db, repo) = createInMemoryRepo()
        try {
            repo.seedInitialDataIfNeeded()
            val drafts = listOf(
                ChildProfileDraft(
                    nickname = "", // optional nickname
                    ageGroup = ChildAgeGroup.AGE_3_4,
                    companion = CharacterCompanion.BOY,
                    avatarColor = AvatarColorTheme.SKY_BLUE
                ),
                ChildProfileDraft(
                    nickname = "سَارَة",
                    ageGroup = ChildAgeGroup.AGE_5_6,
                    companion = CharacterCompanion.GIRL,
                    avatarColor = AvatarColorTheme.CORAL_PINK,
                    outfitStyle = AvatarOutfitStyle.SCHOLAR,
                    accessoryStyle = AvatarAccessoryStyle.STAR_CROWN,
                    startingLevel = ChildStartingLevel.LETTERS_BASIC
                ),
                ChildProfileDraft(
                    nickname = "رَامِي",
                    ageGroup = ChildAgeGroup.AGE_7_PLUS,
                    companion = CharacterCompanion.ROBOT,
                    avatarColor = AvatarColorTheme.ROYAL_PURPLE,
                    startingLevel = ChildStartingLevel.READING_READY
                ),
                ChildProfileDraft(
                    nickname = "لَيْلَى",
                    ageGroup = ChildAgeGroup.AGE_5_6,
                    companion = CharacterCompanion.GIRL,
                    avatarColor = AvatarColorTheme.MEADOW_GREEN
                )
            )
            val created = drafts.map { repo.createChildProfile(it) }
            val allProfiles = repo.getAllProfilesOnce()
            assertEquals(5, allProfiles.size) // 1 default + 4 created, unlimited and free
            assertEquals("بَطَلِي", created[0].name) // optional nickname fallback
            assertEquals(2, created[1].currentLevel)
            assertEquals(3, created[2].currentLevel)

            // Add stars, coins & attempt to Sarah before editing her metadata
            val sarahId = created[1].profileId
            repo.claimRewardOnce("sarah_reward_1", starsToAward = 15, coinsToAward = 7, profileId = sarahId)
            repo.recordLearningAttempt(
                AttemptInput(
                    attemptId = "sarah_att_1",
                    targetId = "ب",
                    skillType = SkillType.VISUAL_RECOGNITION,
                    activityType = ActivityType.LETTER_QUIZ,
                    isCorrect = true,
                    timestamp = 1_700_000_010_000L
                ),
                profileId = sarahId
            )

            // Edit Sarah's metadata (nickname, outfit, accessory) and confirm progress stays intact
            val edited = repo.updateChildProfileMetadata(
                profileId = sarahId,
                draft = ChildProfileDraft(
                    nickname = "سَارَة الْبَطَلَةُ",
                    ageGroup = ChildAgeGroup.AGE_7_PLUS,
                    companion = CharacterCompanion.ROBOT,
                    avatarColor = AvatarColorTheme.SUN_GOLD,
                    outfitStyle = AvatarOutfitStyle.ASTRONAUT,
                    accessoryStyle = AvatarAccessoryStyle.HERO_CAPE
                )
            )
            assertNotNull(edited)
            assertEquals("سَارَة الْبَطَلَةُ", edited!!.name)
            assertEquals(15, edited.stars)
            assertEquals(7, edited.coins)
            assertEquals(AvatarOutfitStyle.ASTRONAUT.id, edited.outfitStyleId)
            assertEquals(AvatarAccessoryStyle.HERO_CAPE.id, edited.avatarAccessoryId)
            assertEquals(1, repo.getParentAnalyticsOnce(profileId = sarahId).totalAttempts)
        } finally {
            db.close()
        }
    }

    @Test
    fun sevenRoomTablesStrictlyIsolatedAcrossProfilesAndAsyncSwitches() = runBlocking {
        val (db, repo) = createInMemoryRepo()
        try {
            repo.seedInitialDataIfNeeded()
            val childA = repo.createChildProfile(ChildProfileDraft(nickname = "أَحْمَدُ"), setAsActive = true)
            val childB = repo.createChildProfile(ChildProfileDraft(nickname = "نُورُ"), setAsActive = false)

            // Perform writes across all 7 tables scoped to Child A
            repo.claimRewardOnce(
                claimKey = "shared_badge_key_1",
                starsToAward = 12,
                coinsToAward = 6,
                profileId = childA.profileId
            )
            repo.recordLearningAttempt(
                AttemptInput(
                    attemptId = "same_attempt_id",
                    targetId = "أ",
                    skillType = SkillType.VISUAL_RECOGNITION,
                    activityType = ActivityType.LETTER_QUIZ,
                    isCorrect = true,
                    timestamp = 1_700_000_001_000L
                ),
                profileId = childA.profileId
            )
            repo.recordHandwritingAttempt(
                attemptId = "hw_same_id",
                evaluation = HandwritingEvaluationResult(
                    letterId = "أ",
                    formType = LetterFormType.ISOLATED,
                    stage = HandwritingStage.FREE_WRITING,
                    isAccepted = true,
                    overallScore = 94,
                    pathCoverageScore = 96,
                    directionScore = 95,
                    strokeOrderScore = 94,
                    deviationScore = 92,
                    proportionShapeScore = 93,
                    dotAccuracyScore = 96,
                    partsCompletionScore = 98,
                    startPointOk = true,
                    endPointOk = true,
                    directionOk = true,
                    orderOk = true,
                    partsComplete = true,
                    dotsOk = true,
                    feedbackMessageAr = "مُمْتَازٌ!"
                ),
                assistanceUsed = 0,
                timestamp = 1_700_000_002_000L,
                profileId = childA.profileId
            )
            repo.recordGameSession(
                gameName = "car_racing",
                score = 95,
                starsEarned = 4,
                claimKey = "game_claim_shared",
                timestamp = 1_700_000_003_000L,
                profileId = childA.profileId
            )

            // Rapidly switch active profile to Child B
            repo.switchActiveProfile(childB.profileId)

            // Child B must start completely clean across all 7 Room tables
            val bProfile = repo.profileFlow.first()!!
            assertEquals(childB.profileId, bProfile.profileId)
            assertEquals(0, bProfile.stars)
            assertEquals(0, bProfile.coins)
            assertEquals(0, repo.allSkillProgressFlow.first().size)
            assertEquals(0, repo.recentAttemptsFlow.first().size)
            assertEquals(0, repo.allHandwritingAttemptsFlow.first().size)
            assertEquals(0, repo.recentGamesFlow.first().size)
            assertTrue(repo.allLettersProgressFlow.first().all { it.masteryPercent == 0 })

            // Child B can claim the exact same reward & attempt keys independently!
            val bRewarded = repo.claimRewardOnce(
                claimKey = "shared_badge_key_1",
                starsToAward = 5,
                coinsToAward = 2,
                profileId = childB.profileId
            )
            val bAttemptRecorded = repo.recordLearningAttempt(
                AttemptInput(
                    attemptId = "same_attempt_id",
                    targetId = "ب",
                    skillType = SkillType.PHONETIC_RECOGNITION,
                    activityType = ActivityType.PHONETIC_DISCRIMINATION,
                    isCorrect = true,
                    timestamp = 1_700_000_004_000L
                ),
                profileId = childB.profileId
            )
            assertTrue(bRewarded)
            assertTrue(bAttemptRecorded)

            // Simulate a late async write from Child A arriving while Child B is active:
            // Must land on Child A only, never polluting Child B!
            repo.recordLearningAttempt(
                AttemptInput(
                    attemptId = "late_write_from_a",
                    targetId = "ت",
                    skillType = SkillType.VISUAL_RECOGNITION,
                    activityType = ActivityType.LETTER_QUIZ,
                    isCorrect = true,
                    timestamp = 1_700_000_005_000L
                ),
                profileId = childA.profileId
            )

            assertEquals(childB.profileId, repo.currentActiveProfileId)
            assertEquals(1, repo.recentAttemptsFlow.first().size)
            assertEquals("ب", repo.recentAttemptsFlow.first()[0].targetId)
            assertEquals(5, repo.profileFlow.first()!!.stars)

            // Switch back to Child A: verify all of A's records + late write remained intact
            repo.switchActiveProfile(childA.profileId)
            assertEquals(21, repo.profileFlow.first()!!.stars) // 12 + 5 (hw free) + 4 (game)
            assertEquals(3, repo.recentAttemptsFlow.first().size)
            assertEquals(1, repo.allHandwritingAttemptsFlow.first().size)
            assertEquals(1, repo.recentGamesFlow.first().size)
        } finally {
            db.close()
        }
    }

    @Test
    fun dataStoreReposAndVoiceRecorderIsolatedPerProfileAndDeleteCleanly(): Unit = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        try {
            val gameRepo = GamePreferencesRepository.createForTesting(createTempDataStore(scope))
            val readingRepo = ReadingPreferencesRepository.createForTesting(createTempDataStore(scope))
            val storyRepo = StoryPreferencesRepository.createForTesting(createTempDataStore(scope))
            val audioRepo = AudioPreferencesRepository.createForTesting(createTempDataStore(scope))

            val pA = "child_alpha"
            val pB = "child_beta"

            // Populate Child A across all 4 DataStore repos
            gameRepo.setCarModel(CarModelStyle.SKY_ROCKET, pA)
            gameRepo.setCarColor(CarColorStyle.BLUE, pA)
            gameRepo.saveCityState(
                CityWorldState(
                    placedItems = listOf(PlacedCityItem("slot_1", "house_sunny")),
                    buildTokensEarned = 9,
                    completedMissionKeys = setOf("m_1")
                ),
                pA
            )
            gameRepo.saveOrUpdateRobot(SavedRobotSpec(robotId = "rob_1", nameArabic = "بَرْقُ"), pA)
            gameRepo.incrementIceCreamOrdersServed(pA)
            gameRepo.recordRescuedAnimal("lion_1", "mission_1", pA)
            gameRepo.recordCaughtFishSpecies("gold_fish", pA)
            gameRepo.recordCollectedMemoryTreasure("crown_1", pA)
            gameRepo.saveSession(
                GameSessionState(
                    sessionId = "sess_a",
                    gameType = GameType.CITY_BUILDER,
                    difficulty = GameDifficulty.BEGINNER,
                    environmentId = "sunny",
                    challenges = listOf(
                        GameChallenge(
                            challengeId = "ch_1",
                            gameType = GameType.CITY_BUILDER,
                            kind = GameChallengeKind.CITY_LISTEN_PLACE_LOCATION,
                            difficulty = GameDifficulty.BEGINNER,
                            target = GameLearningTarget(
                                targetId = "أ",
                                skillType = SkillType.VISUAL_RECOGNITION,
                                displayArabic = "أ",
                                spokenPromptArabic = "أ",
                                spokenHintArabic = "أ"
                            ),
                            promptTitleAr = "اخْتَرْ أ",
                            promptAudioText = "أ",
                            options = listOf(GameOption("o1", "أ", isCorrect = true))
                        )
                    ),
                    score = 50
                ),
                pA
            )

            readingRepo.saveRoomSession(ReadingRoomId.WORDS_ROOM, "blend", 3, profileId = pA)
            readingRepo.recordRoomOutcome(
                roomId = ReadingRoomId.WORDS_ROOM,
                itemId = "w_1",
                isCorrect = true,
                usedHint = false,
                independentRead = true,
                completedStageKey = "stage_w_1",
                profileId = pA
            )

            val story = ArabicStoryCatalog.allStories.first()
            storyRepo.saveStoryPage(story.id, 4, profileId = pA)
            storyRepo.toggleFavorite(story.id, profileId = pA)
            storyRepo.recordStoryCompletion(
                story = story,
                correctQuestionsCount = story.questions.size,
                totalQuestionsCount = story.questions.size,
                modeUsed = StoryReadingMode.READ_MYSELF,
                hintsUsedInSession = 0,
                profileId = pA
            )

            audioRepo.setInstructionalEnabled(false, pA)
            audioRepo.setReduceMotionEnabled(true, pA)
            audioRepo.setChannelVolumes(music = 0.05f, profileId = pA)

            // Child B must observe clean defaults in every DataStore repo
            val gameB = gameRepo.customizationFlowForProfile(pB).first()
            assertEquals(CarModelStyle.SPEEDY_CLASSIC, gameB.selectedCarModel)
            assertEquals(3, gameB.cityState.placedItems.size) // default starter city items
            assertTrue(gameB.cityState.completedMissionKeys.isEmpty())
            assertEquals(0, gameB.savedRobots.size)
            assertEquals(0, gameB.iceCreamOrdersServed)
            assertTrue(gameB.rescuedAnimalIds.isEmpty())
            assertTrue(gameB.caughtFishSpeciesIds.isEmpty())
            assertTrue(gameB.collectedMemoryTreasureIds.isEmpty())
            assertNull(gameRepo.savedSessionFlow(GameType.CITY_BUILDER, pB).first())

            val readingB = readingRepo.progressFlowForProfile(pB).first()
            assertTrue(readingB.masteredWordIds.isEmpty())
            assertTrue(readingB.completedRoomStages.isEmpty())

            val storyB = storyRepo.progressFlowForProfile(pB).first()
            assertTrue(storyB.completedStoryIds.isEmpty())
            assertTrue(storyB.favoriteStoryIds.isEmpty())

            val audioB = audioRepo.settingsFlowForProfile(pB).first()
            assertTrue(audioB.instructionalEnabled)
            assertFalse(audioB.reduceMotionEnabled)

            // Put distinct state on Child B, then delete ONLY Child A's data
            gameRepo.incrementIceCreamOrdersServed(pB)
            readingRepo.recordRoomOutcome(ReadingRoomId.SYLLABLES_ROOM, "syl_1", true, false, true, profileId = pB)
            storyRepo.toggleFavorite(story.id, profileId = pB)
            audioRepo.setSfxEnabled(false, pB)

            gameRepo.deleteProfileData(pA)
            readingRepo.deleteProfileData(pA)
            storyRepo.deleteProfileData(pA)
            audioRepo.deleteProfileData(pA)

            // Child A cleared back to empty defaults
            val gameAAfter = gameRepo.customizationFlowForProfile(pA).first()
            assertEquals(3, gameAAfter.cityState.placedItems.size)
            assertTrue(gameAAfter.cityState.completedMissionKeys.isEmpty())
            assertEquals(0, gameAAfter.savedRobots.size)
            assertNull(gameRepo.savedSessionFlow(GameType.CITY_BUILDER, pA).first())
            assertTrue(readingRepo.progressFlowForProfile(pA).first().masteredWordIds.isEmpty())
            assertTrue(storyRepo.progressFlowForProfile(pA).first().completedStoryIds.isEmpty())
            assertTrue(audioRepo.settingsFlowForProfile(pA).first().instructionalEnabled)

            // Child B remains completely untouched!
            assertEquals(1, gameRepo.customizationFlowForProfile(pB).first().iceCreamOrdersServed)
            assertTrue("syl_1" in readingRepo.progressFlowForProfile(pB).first().masteredSyllableIds)
            assertTrue(story.id in storyRepo.progressFlowForProfile(pB).first().favoriteStoryIds)
            assertFalse(audioRepo.settingsFlowForProfile(pB).first().sfxEnabled)

            // Voice recorder per-profile dir isolation & deletion
            val recorder = LocalVoiceRecorder(context)
            val tempDirA = File(context.cacheDir, "voice_temp_$pA").apply { mkdirs() }
            val tempFileA = File(tempDirA, "huroofi_voice_practice_temp.m4a").apply { writeText("audio_a") }
            val savedDirA = File(File(context.filesDir, "parent_saved_voice"), pA).apply { mkdirs() }
            File(savedDirA, "clip_a.m4a").writeText("saved_a")
            val savedDirB = File(File(context.filesDir, "parent_saved_voice"), pB).apply { mkdirs() }
            File(savedDirB, "clip_b.m4a").writeText("saved_b")

            recorder.setActiveProfile(pA)
            assertEquals(1, recorder.getSavedRecordingsCountForProfile(pA))
            assertEquals(1, recorder.getSavedRecordingsCountForProfile(pB))

            // Switching profile cleans active temp recording for A
            recorder.setActiveProfile(pB)
            assertFalse(tempFileA.exists())

            // Deleting profile A recordings deletes only A's saved folder, leaving B's intact
            recorder.deleteProfileRecordings(pA)
            assertEquals(0, recorder.getSavedRecordingsCountForProfile(pA))
            assertEquals(1, recorder.getSavedRecordingsCountForProfile(pB))
            savedDirB.deleteRecursively()
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun migrationV3ToV4AndLegacyDataStorePreserveExistingUserWithoutPollutingNewChild() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "huroofi_v3_v4_test_${System.nanoTime()}.db"
        context.deleteDatabase(dbName)
        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

        try {
            // Create authentic v3 SQLite database matching pre-Phase09A schema
            val helper = object : SQLiteOpenHelper(context, dbName, null, 3) {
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
                            lastScreenRoute TEXT NOT NULL,
                            lastLetterIndex INTEGER NOT NULL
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
                            latestScore INTEGER NOT NULL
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
                            assistanceLevel INTEGER NOT NULL,
                            responseTimeMs INTEGER NOT NULL,
                            timestamp INTEGER NOT NULL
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
                            assistanceUsed INTEGER NOT NULL,
                            timestamp INTEGER NOT NULL
                        )
                        """.trimIndent()
                    )
                }

                override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}
            }

            val v3Db = helper.writableDatabase
            v3Db.execSQL(
                "INSERT INTO kid_profile VALUES (1, 'زَيْن', 'boy_zaid', 88, 42, 4, 1, 25, 1700000100000, 'reading_castle', 7)"
            )
            ArabicCurriculum.letters.forEachIndexed { idx, l ->
                val mastery = if (idx == 0) 91 else 0
                v3Db.execSQL(
                    "INSERT INTO letter_progress VALUES ('${l.char}', '${l.name}', 1, 5, 4, 80, $mastery, 0, 1700000100000)"
                )
            }
            v3Db.execSQL(
                "INSERT INTO game_records (gameName, score, starsEarned, timestamp) VALUES ('city_builder', 100, 6, 1700000100000)"
            )
            v3Db.execSQL(
                "INSERT INTO skill_progress VALUES ('VISUAL_RECOGNITION:أ', 'أ', 'VISUAL_RECOGNITION', 5, 5, 0, 'LETTER_QUIZ', 0, 91, 2, 1.4, 1700000100000, 1700500100000, 'LETTER_QUIZ', 'LETTER_QUIZ', 100)"
            )
            v3Db.execSQL(
                "INSERT INTO learning_attempts VALUES ('legacy_att_1', 'أ', 'VISUAL_RECOGNITION', 'LETTER_QUIZ', 1, 0, 1100, 1700000100000)"
            )
            v3Db.execSQL(
                "INSERT INTO reward_claims VALUES ('legacy_claim_1', 88, 42, 1700000100000)"
            )
            v3Db.execSQL(
                "INSERT INTO handwriting_attempts VALUES ('legacy_hw_1', 'أ', 'ISOLATED', 'FREE_WRITING', 1, 95, 97, 1, 1, 1, 0, 1700000100000)"
            )
            v3Db.close()
            helper.close()

            // Run Room v3 -> v4 migration
            val migratedDb = Room.databaseBuilder(context, AppDatabase::class.java, dbName)
                .allowMainThreadQueries()
                .addMigrations(*AppDatabase.ALL_MIGRATIONS)
                .build()
            val repo = LearningRepository.createForTesting(migratedDb)
            val resolvedPid = repo.ensureActiveProfileValid(KidProfileEntity.DEFAULT_PROFILE_ID)
            assertEquals(KidProfileEntity.DEFAULT_PROFILE_ID, resolvedPid)

            val legacyProfile = repo.profileFlow.first()!!
            assertEquals("زَيْن", legacyProfile.name)
            assertEquals(88, legacyProfile.stars)
            assertEquals(42, legacyProfile.coins)
            assertEquals("reading_castle", legacyProfile.lastScreenRoute)
            assertEquals(7, legacyProfile.lastLetterIndex)
            assertEquals(91, migratedDb.letterProgressDao().getProgressForLetter("أ", resolvedPid)!!.masteryPercent)
            assertEquals(1, repo.recentGamesFlow.first().size)
            assertEquals(1, repo.recentAttemptsFlow.first().size)
            assertEquals(1, repo.allHandwritingAttemptsFlow.first().size)
            assertEquals(1, repo.allSkillProgressFlow.first().size)

            // Seed pre-Phase09A global DataStore keys across all 4 DataStores
            val gameDs = createTempDataStore(scope)
            val readingDs = createTempDataStore(scope)
            val storyDs = createTempDataStore(scope)
            val audioDs = createTempDataStore(scope)

            gameDs.edit {
                it[stringPreferencesKey("selected_car_model")] = CarModelStyle.TURBO_BUGGY.id
                it[intPreferencesKey("ice_cream_orders_served")] = 11
                it[stringSetPreferencesKey("rescued_animal_ids")] = setOf("camel_1")
            }
            readingDs.edit {
                it[stringPreferencesKey("reading_current_room_id")] = ReadingRoomId.SENTENCES_ROOM.id
                it[stringSetPreferencesKey("reading_mastered_word_ids")] = setOf("legacy_word_1")
            }
            storyDs.edit {
                it[stringSetPreferencesKey("story_completed_ids")] = setOf("story_1")
                it[longPreferencesKey("story_last_session_ts")] = 1_700_000_999_000L
            }
            audioDs.edit {
                it[booleanPreferencesKey("reduce_motion_enabled")] = true
            }

            val gameRepo = GamePreferencesRepository.createForTesting(gameDs)
            val readingRepo = ReadingPreferencesRepository.createForTesting(readingDs)
            val storyRepo = StoryPreferencesRepository.createForTesting(storyDs)
            val audioRepo = AudioPreferencesRepository.createForTesting(audioDs)

            // Execute idempotent legacy migration twice — must preserve all data in DEFAULT_PROFILE_ID
            repeat(2) {
                gameRepo.migrateLegacyGlobalDataToProfileIfNeeded(KidProfileEntity.DEFAULT_PROFILE_ID)
                readingRepo.migrateLegacyGlobalDataToProfileIfNeeded(KidProfileEntity.DEFAULT_PROFILE_ID)
                storyRepo.migrateLegacyGlobalDataToProfileIfNeeded(KidProfileEntity.DEFAULT_PROFILE_ID)
                audioRepo.migrateLegacyGlobalDataToProfileIfNeeded(KidProfileEntity.DEFAULT_PROFILE_ID)
            }

            val gameDef = gameRepo.customizationFlowForProfile(KidProfileEntity.DEFAULT_PROFILE_ID).first()
            assertEquals(CarModelStyle.TURBO_BUGGY, gameDef.selectedCarModel)
            assertEquals(11, gameDef.iceCreamOrdersServed)
            assertTrue("camel_1" in gameDef.rescuedAnimalIds)

            val readDef = readingRepo.progressFlowForProfile(KidProfileEntity.DEFAULT_PROFILE_ID).first()
            assertEquals(ReadingRoomId.SENTENCES_ROOM, readDef.currentRoomId)
            assertTrue("legacy_word_1" in readDef.masteredWordIds)

            val storyDef = storyRepo.progressFlowForProfile(KidProfileEntity.DEFAULT_PROFILE_ID).first()
            assertTrue("story_1" in storyDef.completedStoryIds)
            assertEquals(1_700_000_999_000L, storyDef.lastSessionTimestamp)

            val audioDef = audioRepo.settingsFlowForProfile(KidProfileEntity.DEFAULT_PROFILE_ID).first()
            assertTrue(audioDef.reduceMotionEnabled)

            // Creating a brand new Child 2 after migration must NEVER inherit legacy Room or DataStore progress!
            val child2 = repo.createChildProfile(ChildProfileDraft(nickname = "جَنَى"), setAsActive = true)
            assertEquals(0, repo.profileFlow.first()!!.stars)
            assertEquals(0, repo.recentGamesFlow.first().size)
            assertEquals(0, gameRepo.customizationFlowForProfile(child2.profileId).first().iceCreamOrdersServed)
            assertTrue(storyRepo.progressFlowForProfile(child2.profileId).first().completedStoryIds.isEmpty())
            assertTrue(readingRepo.progressFlowForProfile(child2.profileId).first().masteredWordIds.isEmpty())

            migratedDb.close()
        } finally {
            context.deleteDatabase(dbName)
            scope.cancel()
        }
    }

    @Test
    fun parentPinUsesSaltedPbkdf2HashAndNeverPlaintext() = runBlocking {
        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        try {
            val ds = createTempDataStore(scope)
            val securityRepo = ParentSecurityRepository.createForTesting(ds)

            assertFalse(securityRepo.setParentPin("12")) // too short
            assertFalse(securityRepo.setParentPin("1234567")) // too long
            assertFalse(securityRepo.setParentPin("12ab")) // non-digits
            assertFalse(securityRepo.isPinEnabledFlow.first())

            assertTrue(securityRepo.setParentPin("4826"))
            val state = securityRepo.getStateOnce()
            assertTrue(state.isPinEnabled)
            assertTrue(state.pinSalt.isNotBlank())
            assertTrue(state.pinHash.isNotBlank())
            assertNotEquals("4826", state.pinHash)
            assertFalse(state.pinHash.contains("4826"))

            // Two salts for the same PIN yield different hashes
            val otherHash = ParentPinCrypto.hashPin("4826", ParentPinCrypto.generateSaltBase64())
            assertNotEquals(state.pinHash, otherHash)

            assertTrue(securityRepo.verifyParentPin("4826"))
            assertFalse(securityRepo.verifyParentPin("0000"))

            // Raw DataStore must never contain plaintext PIN
            val rawValues = ds.data.first().asMap().values.joinToString("|")
            assertFalse(rawValues.contains("4826"))

            securityRepo.clearParentPin()
            assertFalse(securityRepo.isPinEnabledFlow.first())
            assertFalse(securityRepo.verifyParentPin("4826"))
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun singleProfileDeletionLeavesSiblingIntactAndRejectsLateWriteToDeletedProfile() = runBlocking {
        val (db, repo) = createInMemoryRepo()
        try {
            repo.seedInitialDataIfNeeded()
            val c1 = repo.createChildProfile(ChildProfileDraft(nickname = "طِفْلٌ ١"))
            val c2 = repo.createChildProfile(ChildProfileDraft(nickname = "طِفْلٌ ٢"))
            repo.claimRewardOnce("c1_star", 10, 5, profileId = c1.profileId)
            repo.claimRewardOnce("c2_star", 20, 10, profileId = c2.profileId)

            val nextActive = repo.deleteChildProfile(c1.profileId)
            assertNotEquals(c1.profileId, nextActive)
            assertNull(db.kidProfileDao().getProfile(c1.profileId))
            assertEquals(20, db.kidProfileDao().getProfile(c2.profileId)?.stars)

            // Late write targeting deleted profile must safely return false and NOT resurrect c1
            val lateAccepted = repo.recordLearningAttempt(
                AttemptInput(
                    attemptId = "late_after_delete",
                    targetId = "أ",
                    skillType = SkillType.VISUAL_RECOGNITION,
                    activityType = ActivityType.LETTER_QUIZ,
                    isCorrect = true,
                    timestamp = 1_700_000_222_000L
                ),
                profileId = c1.profileId
            )
            assertFalse(lateAccepted)
            assertNull(db.kidProfileDao().getProfile(c1.profileId))

            // Deleting remaining profiles resets cleanly to a fresh DEFAULT_PROFILE_ID
            repo.deleteChildProfile(c2.profileId)
            val fallbackPid = repo.deleteChildProfile(KidProfileEntity.DEFAULT_PROFILE_ID)
            assertEquals(KidProfileEntity.DEFAULT_PROFILE_ID, fallbackPid)
            val recreatedDefault = db.kidProfileDao().getProfile(KidProfileEntity.DEFAULT_PROFILE_ID)
            assertNotNull(recreatedDefault)
            assertEquals(0, recreatedDefault!!.stars)
        } finally {
            db.close()
        }
    }

    @Test
    fun profileSelectionScreenSelectsChildAndRejectsWrongPin() {
        val p1 = KidProfileEntity(
            profileId = "p1",
            id = 1,
            name = "زَيْد",
            stars = 14,
            currentLevel = 2,
            completedOnboarding = true
        )
        val p2 = KidProfileEntity(
            profileId = "p2",
            id = 2,
            name = "سَارَة",
            companionId = CharacterCompanion.GIRL.id,
            stars = 9,
            currentLevel = 1,
            completedOnboarding = true
        )

        var selectedId: String? = null

        composeRule.setContent {
            ProfileSelectionScreen(
                profiles = listOf(p1, p2),
                activeProfileId = "p1",
                onSelectProfile = { selectedId = it },
                onOpenManageProfiles = {},
                onOpenParentsCorner = {},
                isParentPinEnabled = true,
                onVerifyParentPin = { pin -> pin == "1234" }
            )
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("profile_card_p2").performClick()
        assertEquals("p2", selectedId)

        // Open parent-gated manage button -> triggers PIN dialog
        composeRule.onNodeWithTag("picker_manage_profiles_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("parental_gate_dialog").assertIsDisplayed()

        // Enter wrong PIN -> error shows and does not unlock
        listOf("9", "9", "9", "9", "OK").forEach { key ->
            composeRule.onNodeWithTag("keypad_$key").performScrollTo().performClick()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("parental_gate_error").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun parentalGateDialogAcceptsValidPin() {
        var gateSuccess = false
        composeRule.setContent {
            ParentalGateDialog(
                onDismiss = {},
                onSuccess = { gateSuccess = true },
                isPinEnabled = true,
                onVerifyPin = { pin -> pin == "2468" }
            )
        }
        composeRule.waitForIdle()
        listOf("2", "4", "6", "8", "OK").forEach { key ->
            composeRule.onNodeWithTag("keypad_$key").performScrollTo().performClick()
        }
        composeRule.waitForIdle()
        assertTrue(gateSuccess)
    }

    @Test
    fun profileManagementScreenCreateAndDeleteRequireConfirmation() {
        val p1 = KidProfileEntity(
            profileId = "p1",
            id = 1,
            name = "زَيْد",
            stars = 14,
            currentLevel = 2,
            completedOnboarding = true
        )
        val p2 = KidProfileEntity(
            profileId = "p2",
            id = 2,
            name = "سَارَة",
            companionId = CharacterCompanion.GIRL.id,
            stars = 9,
            currentLevel = 1,
            completedOnboarding = true
        )

        var createdDraft: ChildProfileDraft? = null
        var deletedId: String? = null

        composeRule.setContent {
            ProfileManagementScreen(
                profiles = listOf(p1, p2),
                activeProfileId = "p1",
                onCreateProfile = { createdDraft = it },
                onUpdateProfile = { _, _ -> },
                onDeleteProfile = { deletedId = it },
                onSwitchToProfile = {},
                onNavigateBack = {}
            )
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("add_child_profile_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("profile_name_input").performScrollTo().performTextInput("عُمَر")
        composeRule.onNodeWithTag("save_child_profile_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals("عُمَر", createdDraft?.nickname)

        // Tapping delete requires explicit confirmation
        composeRule.onNodeWithTag("delete_profile_p2").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertNull(deletedId)
        composeRule.onNodeWithTag("confirm_delete_profile_p2").performClick()
        composeRule.waitForIdle()
        assertEquals("p2", deletedId)
    }
}
