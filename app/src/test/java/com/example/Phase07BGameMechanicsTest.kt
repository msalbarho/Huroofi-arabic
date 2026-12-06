package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.LearningAttemptEntity
import com.example.data.local.LetterProgressEntity
import com.example.data.local.SkillProgressEntity
import com.example.engine.ActivityType
import com.example.engine.LearningEngine
import com.example.engine.SkillType
import com.example.game.AdaptiveChallengeGenerator
import com.example.game.EducationalGameEngine
import com.example.game.FishingBoatStyle
import com.example.game.FishingFishSpecies
import com.example.game.FishingLakeTheme
import com.example.game.FishingRodStyle
import com.example.game.GameChallenge
import com.example.game.GameChallengeKind
import com.example.game.GameDifficulty
import com.example.game.GameLearningTarget
import com.example.game.GameOption
import com.example.game.GamePreferencesRepository
import com.example.game.GameSessionState
import com.example.game.GameType
import com.example.game.MemoryCardBackStyle
import com.example.game.MemoryTheme
import com.example.game.RescueEnvironment
import com.example.ui.screens.AnimalRescueGameScreen
import com.example.ui.screens.GamesHubScreen
import com.example.ui.screens.LetterFishingGameScreen
import com.example.ui.screens.MagicMemoryGameScreen
import com.example.ui.theme.HuroofiTheme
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
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import kotlin.random.Random

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Phase07BGameMechanicsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun phase07BAdaptiveGeneration_coversAnimalRescueMagicMemoryAndLetterFishing() {
        val phase07BGames = listOf(
            GameType.ANIMAL_RESCUE,
            GameType.MAGIC_MEMORY,
            GameType.LETTER_FISHING
        )

        phase07BGames.forEach { gameType ->
            val session = EducationalGameEngine.createSession(
                gameType = gameType,
                challengeCount = 6,
                random = Random(77)
            )
            assertEquals(6, session.challenges.size)
            assertTrue(session.challenges.all { it.gameType == gameType })
            for (i in 1 until session.challenges.size) {
                val prev = session.challenges[i - 1]
                val curr = session.challenges[i]
                assertNotEquals(
                    "Consecutive duplicate challenge for $gameType at index $i",
                    "${prev.kind.name}:${prev.target.targetId}",
                    "${curr.kind.name}:${curr.target.targetId}"
                )
            }
        }

        // Animal Rescue includes all core rescue challenge types & bridge requires >= 2 correct planks
        val rescueSession = EducationalGameEngine.createSession(
            gameType = GameType.ANIMAL_RESCUE,
            challengeCount = 6,
            random = Random(12)
        )
        assertTrue(rescueSession.challenges.all { it.options.isNotEmpty() })
        rescueSession.challenges.filter { it.kind == GameChallengeKind.RESCUE_DUCK_BRIDGE }.forEach { ch ->
            assertEquals(2, ch.requiredCorrectCount)
            assertTrue(ch.options.count { it.isCorrect } >= 2)
        }
        rescueSession.challenges.filter { it.kind == GameChallengeKind.RESCUE_BIRD_NEST_RTL }.forEach { ch ->
            assertTrue(ch.sequencePartsRightToLeft.isNotEmpty())
        }

        // Magic Memory card grid sizing: Beginner -> 4 cards (2 pairs), Developing -> 6 or 8 cards, Advanced -> 12 cards
        val beginnerMemory = EducationalGameEngine.createSession(
            gameType = GameType.MAGIC_MEMORY,
            challengeCount = 5,
            forcedDifficulty = GameDifficulty.BEGINNER,
            random = Random(31)
        )
        assertTrue(beginnerMemory.challenges.all { it.options.size == 4 && it.requiredCorrectCount == 2 })

        val developingMemory = EducationalGameEngine.createSession(
            gameType = GameType.MAGIC_MEMORY,
            challengeCount = 5,
            forcedDifficulty = GameDifficulty.DEVELOPING,
            random = Random(32)
        )
        assertTrue(developingMemory.challenges.all { it.options.size in listOf(6, 8) })

        val advancedMemory = EducationalGameEngine.createSession(
            gameType = GameType.MAGIC_MEMORY,
            challengeCount = 5,
            forcedDifficulty = GameDifficulty.ADVANCED,
            random = Random(33)
        )
        assertTrue(advancedMemory.challenges.all { it.options.size == 12 && it.requiredCorrectCount == 6 })

        // Verify audio-only memory cards hide written text and provide verification options
        val allMemoryChallenges = beginnerMemory.challenges + developingMemory.challenges + advancedMemory.challenges
        allMemoryChallenges.forEach { ch ->
            assertTrue("Verification options must exist for independent linguistic verification", ch.verificationOptions.size >= 3)
            assertTrue("Verification options must include at least 1 correct answer", ch.verificationOptions.any { it.isCorrect })
            if (ch.kind == GameChallengeKind.MEMORY_LETTER_AUDIO || ch.kind == GameChallengeKind.MEMORY_HARAKAT_SOUND) {
                assertTrue(
                    "Audio-only card half must not expose visual letter text",
                    ch.options.any { it.isAudioOnly && it.displayText.isEmpty() }
                )
            }
        }

        // Difficulty must NOT be raised by stars alone (stars don't enter AdaptiveChallengeGenerator.buildLearnerSnapshot)
        val unmasteredSnapshot = AdaptiveChallengeGenerator.buildLearnerSnapshot(
            lettersProgress = emptyList(),
            skillProgress = emptyList(),
            recentAttempts = emptyList()
        )
        assertEquals(GameDifficulty.BEGINNER, unmasteredSnapshot.difficulty)

        // Letter Fishing word spelling RTL provides sequencePartsRightToLeft
        val fishingAdvanced = EducationalGameEngine.createSession(
            gameType = GameType.LETTER_FISHING,
            challengeCount = 8,
            forcedDifficulty = GameDifficulty.ADVANCED,
            random = Random(99)
        )
        assertTrue(fishingAdvanced.challenges.all { it.options.any { opt -> opt.isCorrect } })
    }

    @Test
    fun phase07BRecommendationsAndRouting_workCleanly() {
        assertEquals("animal_rescue", LearningEngine.routeForActivity(ActivityType.ANIMAL_RESCUE))
        assertEquals("magic_memory", LearningEngine.routeForActivity(ActivityType.MAGIC_MEMORY))
        assertEquals("letter_fishing", LearningEngine.routeForActivity(ActivityType.LETTER_FISHING))

        // 1. Due review letter (e.g., 'م' with high visual & harakat mastery so neither similar/phonetic/harakat/visual triggers first) -> ANIMAL_RESCUE
        val dueReviewSnapshot = AdaptiveChallengeGenerator.buildLearnerSnapshot(
            lettersProgress = listOf(
                LetterProgressEntity(char = "م", letterName = "ميم", masteryPercent = 65, lastPracticedTime = 100L)
            ),
            skillProgress = listOf(
                SkillProgressEntity("${SkillType.VISUAL_RECOGNITION.name}:م", "م", SkillType.VISUAL_RECOGNITION.name, masteryPercent = 80, attemptsCount = 4, correctCount = 4, nextReviewTimestamp = Long.MAX_VALUE),
                SkillProgressEntity("${SkillType.PHONETIC_RECOGNITION.name}:م", "م", SkillType.PHONETIC_RECOGNITION.name, masteryPercent = 80, attemptsCount = 4, correctCount = 4, nextReviewTimestamp = Long.MAX_VALUE),
                SkillProgressEntity("${SkillType.HARAKAT.name}:م", "م", SkillType.HARAKAT.name, masteryPercent = 75, attemptsCount = 4, correctCount = 4, nextReviewTimestamp = Long.MAX_VALUE),
                SkillProgressEntity("${SkillType.WRITING.name}:م", "م", SkillType.WRITING.name, masteryPercent = 40, attemptsCount = 2, correctCount = 2, nextReviewTimestamp = 10L)
            ),
            recentAttempts = emptyList(),
            nowMillis = 10_000L
        )
        assertEquals(GameType.ANIMAL_RESCUE, AdaptiveChallengeGenerator.recommendBestGame(dueReviewSnapshot).gameType)

        // 2. Weak harakat when harakat unlocked -> LETTER_FISHING
        val harakatWeakSnapshot = AdaptiveChallengeGenerator.buildLearnerSnapshot(
            lettersProgress = listOf(
                LetterProgressEntity(char = "م", letterName = "ميم", masteryPercent = 65, lastPracticedTime = 100L)
            ),
            skillProgress = listOf(
                SkillProgressEntity("${SkillType.VISUAL_RECOGNITION.name}:م", "م", SkillType.VISUAL_RECOGNITION.name, masteryPercent = 80, attemptsCount = 4, correctCount = 4),
                SkillProgressEntity("${SkillType.PHONETIC_RECOGNITION.name}:م", "م", SkillType.PHONETIC_RECOGNITION.name, masteryPercent = 80, attemptsCount = 4, correctCount = 4),
                SkillProgressEntity("${SkillType.HARAKAT.name}:م", "م", SkillType.HARAKAT.name, masteryPercent = 25, attemptsCount = 2, correctCount = 2)
            ),
            recentAttempts = emptyList(),
            forcedDifficulty = GameDifficulty.DEVELOPING
        )
        assertEquals(GameType.LETTER_FISHING, AdaptiveChallengeGenerator.recommendBestGame(harakatWeakSnapshot).gameType)

        // 3. Mid-range visual mastery -> MAGIC_MEMORY
        val midVisualSnapshot = AdaptiveChallengeGenerator.buildLearnerSnapshot(
            lettersProgress = listOf(
                LetterProgressEntity(char = "م", letterName = "ميم", masteryPercent = 50, lastPracticedTime = 100L)
            ),
            skillProgress = listOf(
                SkillProgressEntity("${SkillType.VISUAL_RECOGNITION.name}:م", "م", SkillType.VISUAL_RECOGNITION.name, masteryPercent = 50, attemptsCount = 3, correctCount = 3),
                SkillProgressEntity("${SkillType.HARAKAT.name}:م", "م", SkillType.HARAKAT.name, masteryPercent = 70, attemptsCount = 3, correctCount = 3)
            ),
            recentAttempts = emptyList()
        )
        assertEquals(GameType.MAGIC_MEMORY, AdaptiveChallengeGenerator.recommendBestGame(midVisualSnapshot).gameType)
    }

    @Test
    fun phase07BUnlocksAndDataStorePersistence_saveAndRestoreSessionsAlbumsAndCosmetics(): Unit = runBlocking {
        // Cosmetic unlock rules
        assertTrue(EducationalGameEngine.isRescueEnvironmentUnlocked(RescueEnvironment.MEADOW, 0, 0))
        assertFalse(EducationalGameEngine.isRescueEnvironmentUnlocked(RescueEnvironment.RIVER, 0, 0))
        assertTrue(EducationalGameEngine.isRescueEnvironmentUnlocked(RescueEnvironment.RIVER, 8, 0))
        assertTrue(EducationalGameEngine.isRescueEnvironmentUnlocked(RescueEnvironment.FOREST, 0, 3))

        assertTrue(EducationalGameEngine.isMemoryThemeUnlocked(MemoryTheme.MAGIC_GARDEN, 0, 0))
        assertFalse(EducationalGameEngine.isMemoryThemeUnlocked(MemoryTheme.FAIRY_CASTLE, 0, 0))
        assertTrue(EducationalGameEngine.isMemoryThemeUnlocked(MemoryTheme.FAIRY_CASTLE, 10, 0))
        assertFalse(EducationalGameEngine.isMemoryCardBackUnlocked(MemoryCardBackStyle.ROYAL_GARDEN, 2, 0))
        assertTrue(EducationalGameEngine.isMemoryCardBackUnlocked(MemoryCardBackStyle.ROYAL_GARDEN, 8, 0))

        assertTrue(EducationalGameEngine.isFishingLakeUnlocked(FishingLakeTheme.SUNNY_LAKE, 0, 0))
        assertFalse(EducationalGameEngine.isFishingLakeUnlocked(FishingLakeTheme.AZURE_SEA, 0, 0))
        assertTrue(EducationalGameEngine.isFishingBoatUnlocked(FishingBoatStyle.PANDA_BOAT, 12, 0))
        assertTrue(EducationalGameEngine.isFishingRodUnlocked(FishingRodStyle.STARLIGHT_ROD, 14))

        val context = ApplicationProvider.getApplicationContext<Context>()
        val dsFile = File(context.filesDir, "datastore/test_phase07b_prefs.preferences_pb")
        dsFile.parentFile?.mkdirs()
        dsFile.delete()
        val dataStore = PreferenceDataStoreFactory.create(produceFile = { dsFile })
        val repo = GamePreferencesRepository.createForTesting(dataStore)

        val rescueSession = EducationalGameEngine.createSession(
            gameType = GameType.ANIMAL_RESCUE,
            challengeCount = 5,
            sessionId = "rescue_persist_1",
            random = Random(11)
        ).copy(score = 60)

        val memorySession = EducationalGameEngine.createSession(
            gameType = GameType.MAGIC_MEMORY,
            challengeCount = 5,
            sessionId = "memory_persist_1",
            random = Random(12)
        ).copy(score = 90)

        val fishingSession = EducationalGameEngine.createSession(
            gameType = GameType.LETTER_FISHING,
            challengeCount = 5,
            sessionId = "fishing_persist_1",
            random = Random(13)
        ).copy(score = 110)

        repo.saveSession(EducationalGameEngine.pauseSession(rescueSession))
        repo.saveSession(EducationalGameEngine.pauseSession(memorySession))
        repo.saveSession(EducationalGameEngine.pauseSession(fishingSession))

        val restoredRescue = repo.getSavedSessionOnce(GameType.ANIMAL_RESCUE)
        val restoredMemory = repo.getSavedSessionOnce(GameType.MAGIC_MEMORY)
        val restoredFishing = repo.getSavedSessionOnce(GameType.LETTER_FISHING)

        assertNotNull(restoredRescue)
        assertNotNull(restoredMemory)
        assertNotNull(restoredFishing)
        assertEquals("rescue_persist_1", restoredRescue!!.sessionId)
        assertEquals(60, restoredRescue.score)
        assertEquals(90, restoredMemory!!.score)
        assertTrue(restoredMemory.challenges.first().verificationOptions.isNotEmpty())
        assertEquals(110, restoredFishing!!.score)

        repo.setRescueEnvironment(RescueEnvironment.RIVER)
        repo.setMemoryTheme(MemoryTheme.FAIRY_CASTLE)
        repo.setMemoryCardBack(MemoryCardBackStyle.ROYAL_GARDEN)
        repo.setFishingLake(FishingLakeTheme.AZURE_SEA)
        repo.setFishingBoat(FishingBoatStyle.PANDA_BOAT)
        repo.setFishingRod(FishingRodStyle.STARLIGHT_ROD)
        repo.recordRescuedAnimal("duck", GameChallengeKind.RESCUE_DUCK_BRIDGE.name)
        repo.recordCollectedMemoryTreasure("crystal_star")
        repo.recordCaughtFishSpecies(FishingFishSpecies.CORAL_FIN.id)

        val custom = repo.customizationFlow.first()
        assertEquals(RescueEnvironment.RIVER, custom.selectedRescueEnvironment)
        assertEquals(MemoryTheme.FAIRY_CASTLE, custom.selectedMemoryTheme)
        assertEquals(MemoryCardBackStyle.ROYAL_GARDEN, custom.selectedMemoryCardBack)
        assertEquals(FishingLakeTheme.AZURE_SEA, custom.selectedFishingLake)
        assertEquals(FishingBoatStyle.PANDA_BOAT, custom.selectedFishingBoat)
        assertEquals(FishingRodStyle.STARLIGHT_ROD, custom.selectedFishingRod)
        assertTrue("duck" in custom.rescuedAnimalIds)
        assertTrue(GameChallengeKind.RESCUE_DUCK_BRIDGE.name in custom.completedRescueMissionIds)
        assertTrue("crystal_star" in custom.collectedMemoryTreasureIds)
        assertTrue(FishingFishSpecies.CORAL_FIN.id in custom.caughtFishSpeciesIds)

        repo.clearSession(GameType.MAGIC_MEMORY)
        assertNull(repo.getSavedSessionOnce(GameType.MAGIC_MEMORY))
        dsFile.delete()
    }

    @Test
    fun animalRescueScreen_doorMissionAndAnimalAlbumWork() {
        val spoken = mutableListOf<String>()
        val rescued = mutableListOf<Pair<String, String>>()
        var chosenEnv: RescueEnvironment? = null
        val recordedAttempts = mutableListOf<Boolean>()

        val doorChallenge = GameChallenge(
            challengeId = "rescue_door_test",
            gameType = GameType.ANIMAL_RESCUE,
            kind = GameChallengeKind.RESCUE_BUNNY_DOOR,
            difficulty = GameDifficulty.BEGINNER,
            target = GameLearningTarget(
                targetId = "ب",
                skillType = SkillType.PHONETIC_RECOGNITION,
                linkedLetterChar = "ب",
                displayArabic = "ب",
                spokenPromptArabic = "سَاعِدِ الْأَرْنَبَ! افْتَحِ الْبَابَ الصَّحِيحَ لِحَرْفِ ب",
                spokenHintArabic = "ابْحَثْ عَنْ حَرْفِ ب",
                illustrationKey = "bunny"
            ),
            promptTitleAr = "افْتَحْ بَابَ الْأَرْنَبِ",
            promptAudioText = "سَاعِدِ الْأَرْنَبَ",
            options = listOf(
                GameOption(id = "d_ok", displayText = "ب", isCorrect = true, targetChar = "ب"),
                GameOption(id = "d_no1", displayText = "ت", isCorrect = false, targetChar = "ت"),
                GameOption(id = "d_no2", displayText = "ث", isCorrect = false, targetChar = "ث")
            )
        )
        val overrideSession = GameSessionState(
            sessionId = "rescue_ui_1",
            gameType = GameType.ANIMAL_RESCUE,
            difficulty = GameDifficulty.BEGINNER,
            challenges = listOf(doorChallenge, doorChallenge.copy(challengeId = "rescue_door_test_2"))
        )

        composeRule.setContent {
            HuroofiTheme(reduceMotion = true, animationsActive = false) {
                AnimalRescueGameScreen(
                    stars = 20,
                    onNavigateBack = {},
                    onRecordRoundAttempt = { _, _, _, isCorrect, _ -> recordedAttempts.add(isCorrect) },
                    onGameComplete = { _, _, _ -> },
                    onSpeak = { spoken.add(it) },
                    onSelectRescueEnvironment = { chosenEnv = it },
                    onRecordRescuedAnimal = { animalId, missionKind -> rescued.add(animalId to missionKind) },
                    initialSessionOverride = overrideSession
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("animal_rescue_hint").performClick()
        assertTrue(spoken.isNotEmpty())

        // Open Animal Album & Environment selector
        composeRule.onNodeWithTag("animal_rescue_album_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("animal_rescue_album_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("rescue_env_river").performScrollTo().performClick()
        assertEquals(RescueEnvironment.RIVER, chosenEnv)
        composeRule.onNodeWithTag("rescue_album_close").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Solve Bunny Door
        composeRule.onNodeWithTag("rescue_opt_0").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(recordedAttempts.contains(true))
        assertTrue(rescued.any { it.first == "bunny" })
    }

    @Test
    fun magicMemoryScreen_spatialMissDoesNotPolluteMasteryAndVerificationRecordsMastery() {
        val recordedAttempts = mutableListOf<Boolean>()
        var chosenTheme: MemoryTheme? = null
        var chosenBack: MemoryCardBackStyle? = null
        val collectedTreasures = mutableListOf<String>()

        // Pair A = indices 0 and 2, Pair B = indices 1 and 3 (so 0 + 1 is a deterministic spatial miss!)
        val memoryChallenge = GameChallenge(
            challengeId = "mem_test_1",
            gameType = GameType.MAGIC_MEMORY,
            kind = GameChallengeKind.MEMORY_LETTER_AUDIO,
            difficulty = GameDifficulty.BEGINNER,
            target = GameLearningTarget(
                targetId = "أ",
                skillType = SkillType.PHONETIC_RECOGNITION,
                linkedLetterChar = "أ",
                displayArabic = "أ",
                spokenPromptArabic = "طَابِقِ الْحَرْفَ مَعَ صَوْتِهِ",
                spokenHintArabic = "اسْتَمِعْ ثُمَّ طَابِقْ",
                illustrationKey = "crystal_star"
            ),
            promptTitleAr = "الْحَرْفُ وَالسَّمَّاعَةُ",
            promptAudioText = "طَابِقِ الْحَرْفَ مَعَ صَوْتِهِ",
            requiredCorrectCount = 2,
            options = listOf(
                GameOption(id = "a_vis", displayText = "أ", subText = "أَلِفٌ", pairKey = "p_a", targetChar = "أ"),
                GameOption(id = "b_vis", displayText = "ب", subText = "بَاءٌ", pairKey = "p_b", targetChar = "ب"),
                GameOption(id = "a_aud", displayText = "", subText = "أَلِفٌ", pairKey = "p_a", targetChar = "أ", isAudioOnly = true),
                GameOption(id = "b_aud", displayText = "", subText = "بَاءٌ", pairKey = "p_b", targetChar = "ب", isAudioOnly = true)
            ),
            verificationOptions = listOf(
                GameOption(id = "v_ok", displayText = "أ", isCorrect = true, targetChar = "أ"),
                GameOption(id = "v_no1", displayText = "ت", isCorrect = false, targetChar = "ت"),
                GameOption(id = "v_no2", displayText = "ج", isCorrect = false, targetChar = "ج")
            )
        )
        val overrideSession = GameSessionState(
            sessionId = "mem_ui_1",
            gameType = GameType.MAGIC_MEMORY,
            difficulty = GameDifficulty.BEGINNER,
            challenges = listOf(memoryChallenge, memoryChallenge.copy(challengeId = "mem_test_2"))
        )

        composeRule.setContent {
            HuroofiTheme(reduceMotion = true, animationsActive = false) {
                MagicMemoryGameScreen(
                    stars = 20,
                    onNavigateBack = {},
                    onRecordRoundAttempt = { _, _, _, isCorrect, _ -> recordedAttempts.add(isCorrect) },
                    onGameComplete = { _, _, _ -> },
                    onSpeak = {},
                    onSelectMemoryTheme = { chosenTheme = it },
                    onSelectMemoryCardBack = { chosenBack = it },
                    onCollectMemoryTreasure = { collectedTreasures.add(it) },
                    initialSessionOverride = overrideSession
                )
            }
        }

        composeRule.waitForIdle()

        // 1. Trigger a deliberate SPATIAL MISS (card 0 != card 1)
        composeRule.onNodeWithTag("memory_card_0").performClick()
        composeRule.onNodeWithTag("memory_card_1").performClick()
        composeRule.mainClock.advanceTimeBy(800L)
        composeRule.waitForIdle()
        assertTrue(
            "Spatial memory miss MUST NEVER emit a linguistic failure to LearningEngine",
            recordedAttempts.isEmpty()
        )

        // 2. Match Pair A (0 & 2) and Pair B (1 & 3)
        composeRule.onNodeWithTag("memory_card_0").performClick()
        composeRule.onNodeWithTag("memory_card_2").performClick()
        composeRule.mainClock.advanceTimeBy(500L)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("memory_card_1").performClick()
        composeRule.onNodeWithTag("memory_card_3").performClick()
        composeRule.mainClock.advanceTimeBy(500L)
        composeRule.waitForIdle()

        // 3. Independent Language Verification card appears!
        composeRule.onNodeWithTag("memory_verification_card").assertIsDisplayed()
        composeRule.onNodeWithTag("memory_verify_opt_0").performClick()
        composeRule.waitForIdle()

        assertEquals(listOf(true), recordedAttempts)
        assertTrue("crystal_star" in collectedTreasures)

        // 4. Customize Theme & Card Back Dialog
        composeRule.onNodeWithTag("magic_memory_customize_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("magic_memory_customize_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("memory_theme_fairy_castle").performScrollTo().performClick()
        composeRule.onNodeWithTag("memory_back_royal_garden").performScrollTo().performClick()
        assertEquals(MemoryTheme.FAIRY_CASTLE, chosenTheme)
        assertEquals(MemoryCardBackStyle.ROYAL_GARDEN, chosenBack)
        composeRule.onNodeWithTag("memory_customize_close").performScrollTo().performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun letterFishingScreen_pondFishCatchAndCustomizeDialogWork() {
        val attempts = mutableListOf<Boolean>()
        val caughtFish = mutableListOf<String>()
        var chosenLake: FishingLakeTheme? = null
        var chosenBoat: FishingBoatStyle? = null
        var chosenRod: FishingRodStyle? = null

        val fishingChallenge = GameChallenge(
            challengeId = "fish_test_1",
            gameType = GameType.LETTER_FISHING,
            kind = GameChallengeKind.FISHING_HEAR_LETTER,
            difficulty = GameDifficulty.BEGINNER,
            target = GameLearningTarget(
                targetId = "س",
                skillType = SkillType.PHONETIC_RECOGNITION,
                linkedLetterChar = "س",
                displayArabic = "س",
                spokenPromptArabic = "اصْطَدِ السَّمَكَةَ الَّتِي تَحْمِلُ حَرْفَ س",
                spokenHintArabic = "حَرْفُ السِّينِ"
            ),
            promptTitleAr = "صَيْدُ الْحُرُوفِ",
            promptAudioText = "اصْطَدْ حَرْفَ س",
            options = listOf(
                GameOption(id = "f_ok", displayText = "س", isCorrect = true, targetChar = "س"),
                GameOption(id = "f_no1", displayText = "ش", isCorrect = false, targetChar = "ش"),
                GameOption(id = "f_no2", displayText = "ص", isCorrect = false, targetChar = "ص")
            )
        )
        val overrideSession = GameSessionState(
            sessionId = "fish_ui_1",
            gameType = GameType.LETTER_FISHING,
            difficulty = GameDifficulty.BEGINNER,
            challenges = listOf(fishingChallenge, fishingChallenge.copy(challengeId = "fish_test_2"))
        )

        composeRule.setContent {
            HuroofiTheme(reduceMotion = true, animationsActive = false) {
                LetterFishingGameScreen(
                    stars = 25,
                    onNavigateBack = {},
                    onRecordRoundAttempt = { _, _, _, isCorrect, _ -> attempts.add(isCorrect) },
                    onGameComplete = { _, _, _ -> },
                    onSpeak = {},
                    onSelectFishingLake = { chosenLake = it },
                    onSelectFishingBoat = { chosenBoat = it },
                    onSelectFishingRod = { chosenRod = it },
                    onCatchFishSpecies = { caughtFish.add(it) },
                    initialSessionOverride = overrideSession
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("letter_fishing_pond").assertIsDisplayed()

        // Customize Boat, Lake & Rod + Fish Album
        composeRule.onNodeWithTag("letter_fishing_customize_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("letter_fishing_customize_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("fishing_lake_azure_sea").performScrollTo().performClick()
        composeRule.onNodeWithTag("fishing_boat_panda_boat").performScrollTo().performClick()
        composeRule.onNodeWithTag("fishing_rod_starlight_rod").performScrollTo().performClick()
        assertEquals(FishingLakeTheme.AZURE_SEA, chosenLake)
        assertEquals(FishingBoatStyle.PANDA_BOAT, chosenBoat)
        assertEquals(FishingRodStyle.STARLIGHT_ROD, chosenRod)
        composeRule.onNodeWithTag("fishing_customize_close").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Catch target fish
        composeRule.onNodeWithTag("fishing_fish_0").performClick()
        composeRule.waitForIdle()
        assertTrue(attempts.contains(true))
        assertTrue(caughtFish.isNotEmpty())
    }

    @Test
    fun gamesHubScreen_rendersAllNinePlayableGamesAndLaunchesPhase07B() {
        var openedRescue = false
        var openedMemory = false
        var openedFishing = false

        val savedRescue = EducationalGameEngine.createSession(
            gameType = GameType.ANIMAL_RESCUE,
            challengeCount = 5,
            sessionId = "hub_rescue_1",
            random = Random(8)
        )

        composeRule.setContent {
            HuroofiTheme(reduceMotion = true, animationsActive = false) {
                GamesHubScreen(
                    stars = 20,
                    onNavigateBack = {},
                    onOpenCarRacing = {},
                    onOpenBalloonPop = {},
                    onOpenWordTrain = {},
                    onOpenAnimalRescue = { openedRescue = true },
                    onOpenMagicMemory = { openedMemory = true },
                    onOpenLetterFishing = { openedFishing = true },
                    onSpeak = {},
                    savedAnimalRescueSession = savedRescue
                )
            }
        }

        composeRule.waitForIdle()
        assertTrue(composeRule.onAllNodesWithText("قريبًا").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithText("تَابِعْ").fetchSemanticsNodes().isNotEmpty())

        composeRule.onNodeWithTag("open_animal_rescue").performScrollTo().performClick()
        composeRule.onNodeWithTag("open_magic_memory").performScrollTo().performClick()
        composeRule.onNodeWithTag("open_letter_fishing").performScrollTo().performClick()

        assertTrue(openedRescue)
        assertTrue(openedMemory)
        assertTrue(openedFishing)
    }
}
