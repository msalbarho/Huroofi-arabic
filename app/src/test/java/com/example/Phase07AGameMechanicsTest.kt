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
import com.example.game.AdventureHeroChoice
import com.example.game.AdventureWorldTheme
import com.example.game.ArabicWordUtils
import com.example.game.EducationalGameEngine
import com.example.game.GameChallengeKind
import com.example.game.GameCustomizationState
import com.example.game.GamePauseState
import com.example.game.GamePreferencesRepository
import com.example.game.GameRecommendation
import com.example.game.GameType
import com.example.game.SpaceshipColorStyle
import com.example.game.SpaceshipStyle
import com.example.game.SupermarketCatalog
import com.example.ui.screens.GamesHubScreen
import com.example.ui.screens.LetterAdventureGameScreen
import com.example.ui.screens.LittleSupermarketGameScreen
import com.example.ui.screens.SpaceAdventureGameScreen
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
class Phase07AGameMechanicsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun arabicWordUtils_distinguishesLinearJoiningFromWordFinalOrthographyAndHamza() {
        // Non-connecting-after letters (raafisah + hamza on alif/waw + isolated hamza)
        assertTrue(ArabicWordUtils.isLinearlyNonConnectingAfter('أ'))
        assertTrue(ArabicWordUtils.isLinearlyNonConnectingAfter('د'))
        assertTrue(ArabicWordUtils.isLinearlyNonConnectingAfter('ر'))
        assertTrue(ArabicWordUtils.isLinearlyNonConnectingAfter('و'))
        assertTrue(ArabicWordUtils.isLinearlyNonConnectingAfter('ؤ'))
        assertTrue(ArabicWordUtils.isLinearlyNonConnectingAfter('ء'))

        // Ta Marbuta joins only from right (connectsFromPreviousLetter = true, connectsToNext = false, word-final orthography = true)
        assertTrue(ArabicWordUtils.isLinearlyNonConnectingAfter('ة'))
        assertTrue(ArabicWordUtils.isWordFinalOnlyOrthography('ة'))
        assertTrue(ArabicWordUtils.connectsFromPreviousLetter("ةٌ"))
        assertFalse(ArabicWordUtils.connectsToNextLetter("ةٌ"))

        // Alif Maqsurah ('ى') is word-final orthographically, NOT linearly non-connecting
        assertTrue(ArabicWordUtils.isWordFinalOnlyOrthography('ى'))
        assertFalse(ArabicWordUtils.isLinearlyNonConnectingAfter('ى'))
        assertTrue(ArabicWordUtils.connectsToNextLetter("ى"))

        // Hamza on ya ('ئ') is dual-joining
        assertTrue('ئ' in ArabicWordUtils.DUAL_JOINING_HAMZA_FORMS)
        assertTrue(ArabicWordUtils.connectsFromPreviousLetter("ئ"))
        assertTrue(ArabicWordUtils.connectsToNextLetter("ئ"))

        // Isolated hamza ('ء') neither connects from previous nor to next
        assertTrue('ء' in ArabicWordUtils.ISOLATED_ONLY_LETTERS)
        assertFalse(ArabicWordUtils.connectsFromPreviousLetter("ء"))
        assertFalse(ArabicWordUtils.connectsToNextLetter("ء"))
    }

    @Test
    fun adaptiveChallengesAndRecommendations_coverAllThreePhase07AGamesWithoutDuplicates() {
        // 1. Confused similar letters -> recommends LETTER_ADVENTURE
        val similarWeakSnapshot = AdaptiveChallengeGenerator.buildLearnerSnapshot(
            lettersProgress = listOf(
                LetterProgressEntity(char = "ب", letterName = "باء", masteryPercent = 40, timesConfused = 3, lastPracticedTime = 100L)
            ),
            skillProgress = listOf(
                SkillProgressEntity(
                    skillKey = "${SkillType.SIMILAR_LETTERS_DISCRIMINATION.name}:ب",
                    targetId = "ب",
                    skillType = SkillType.SIMILAR_LETTERS_DISCRIMINATION.name,
                    masteryPercent = 30,
                    attemptsCount = 3,
                    wrongCount = 2
                )
            ),
            recentAttempts = emptyList()
        )
        assertEquals(GameType.LETTER_ADVENTURE, AdaptiveChallengeGenerator.recommendBestGame(similarWeakSnapshot).gameType)

        // 2. Weak phonetic recognition (with strong visual) -> recommends SPACE_ADVENTURE
        val phoneticWeakSnapshot = AdaptiveChallengeGenerator.buildLearnerSnapshot(
            lettersProgress = listOf(
                LetterProgressEntity(char = "أ", letterName = "ألف", masteryPercent = 70, lastPracticedTime = 100L)
            ),
            skillProgress = listOf(
                SkillProgressEntity("${SkillType.VISUAL_RECOGNITION.name}:أ", "أ", SkillType.VISUAL_RECOGNITION.name, masteryPercent = 85, attemptsCount = 4, correctCount = 4),
                SkillProgressEntity("${SkillType.PHONETIC_RECOGNITION.name}:أ", "أ", SkillType.PHONETIC_RECOGNITION.name, masteryPercent = 35, attemptsCount = 4, correctCount = 1, wrongCount = 3)
            ),
            recentAttempts = emptyList()
        )
        assertEquals(GameType.SPACE_ADVENTURE, AdaptiveChallengeGenerator.recommendBestGame(phoneticWeakSnapshot).gameType)

        // 3. Generate sessions for all 3 Phase 07A games
        val games = listOf(GameType.LETTER_ADVENTURE, GameType.LITTLE_SUPERMARKET, GameType.SPACE_ADVENTURE)
        games.forEach { gameType ->
            val session = EducationalGameEngine.createSession(
                gameType = gameType,
                challengeCount = 6,
                random = Random(42)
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

        // Verify Supermarket catalog & quantity challenges
        assertTrue(SupermarketCatalog.products.size >= 16)
        val marketSession = EducationalGameEngine.createSession(
            gameType = GameType.LITTLE_SUPERMARKET,
            challengeCount = 6,
            random = Random(9)
        )
        assertTrue(marketSession.challenges.all { ch -> ch.options.any { it.isCorrect } && ch.options.size >= 4 })
        assertTrue(marketSession.challenges.any { it.requiredCorrectCount >= 1 })
        assertTrue(marketSession.challenges.all { ch -> ch.options.all { !it.categoryId.isNullOrBlank() } })
    }

    @Test
    fun phase07ACosmeticsUnlocksAndDataStoreSessions_workAndPersist(): Unit = runBlocking {
        // Adventure world unlocks
        assertTrue(EducationalGameEngine.isAdventureWorldUnlocked(AdventureWorldTheme.FOREST, 0, 0))
        assertFalse(EducationalGameEngine.isAdventureWorldUnlocked(AdventureWorldTheme.ISLAND, 0, 0))
        assertTrue(EducationalGameEngine.isAdventureWorldUnlocked(AdventureWorldTheme.ISLAND, 8, 0))
        assertTrue(EducationalGameEngine.isAdventureWorldUnlocked(AdventureWorldTheme.MOUNTAINS, 0, 3))

        // Spaceship style & color unlocks
        assertTrue(EducationalGameEngine.isSpaceshipStyleUnlocked(SpaceshipStyle.STAR_SHUTTLE, 0, 0))
        assertFalse(EducationalGameEngine.isSpaceshipStyleUnlocked(SpaceshipStyle.CRESCENT_CRUISER, 0, 0))
        assertTrue(EducationalGameEngine.isSpaceshipStyleUnlocked(SpaceshipStyle.CRESCENT_CRUISER, 10, 0))
        assertFalse(EducationalGameEngine.isSpaceshipColorUnlocked(SpaceshipColorStyle.VIOLET, 3))
        assertTrue(EducationalGameEngine.isSpaceshipColorUnlocked(SpaceshipColorStyle.VIOLET, 8))

        // Routing integration check
        assertEquals("letter_adventure", LearningEngine.routeForActivity(ActivityType.LETTER_ADVENTURE))
        assertEquals("little_supermarket", LearningEngine.routeForActivity(ActivityType.LITTLE_SUPERMARKET))
        assertEquals("space_adventure", LearningEngine.routeForActivity(ActivityType.SPACE_ADVENTURE))

        // DataStore save/restore/clear for Phase 07A games & customizations
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dsFile = File(context.filesDir, "datastore/test_phase07a_prefs.preferences_pb")
        dsFile.parentFile?.mkdirs()
        dsFile.delete()
        val dataStore = PreferenceDataStoreFactory.create(produceFile = { dsFile })
        val repo = GamePreferencesRepository.createForTesting(dataStore)

        val advSession = EducationalGameEngine.createSession(
            gameType = GameType.LETTER_ADVENTURE,
            challengeCount = 5,
            sessionId = "adv_persist_1",
            random = Random(3)
        ).copy(score = 50, correctCount = 2)
        val mktSession = EducationalGameEngine.createSession(
            gameType = GameType.LITTLE_SUPERMARKET,
            challengeCount = 5,
            sessionId = "mkt_persist_1",
            random = Random(4)
        ).copy(score = 75, correctCount = 3)
        val spcSession = EducationalGameEngine.createSession(
            gameType = GameType.SPACE_ADVENTURE,
            challengeCount = 5,
            sessionId = "spc_persist_1",
            random = Random(5)
        ).copy(score = 100, correctCount = 4)

        repo.saveSession(EducationalGameEngine.pauseSession(advSession))
        repo.saveSession(EducationalGameEngine.pauseSession(mktSession))
        repo.saveSession(EducationalGameEngine.pauseSession(spcSession))

        val restoredAdv = repo.getSavedSessionOnce(GameType.LETTER_ADVENTURE)
        val restoredMkt = repo.getSavedSessionOnce(GameType.LITTLE_SUPERMARKET)
        val restoredSpc = repo.getSavedSessionOnce(GameType.SPACE_ADVENTURE)
        assertNotNull(restoredAdv)
        assertNotNull(restoredMkt)
        assertNotNull(restoredSpc)
        assertEquals("adv_persist_1", restoredAdv!!.sessionId)
        assertEquals(75, restoredMkt!!.score)
        assertEquals(4, restoredSpc!!.correctCount)
        assertTrue(restoredMkt.challenges.first().options.any { !it.categoryId.isNullOrBlank() })

        repo.setAdventureWorld(AdventureWorldTheme.ISLAND)
        repo.setAdventureHero(AdventureHeroChoice.SARA)
        repo.setSpaceshipStyle(SpaceshipStyle.CRESCENT_CRUISER)
        repo.setSpaceshipColor(SpaceshipColorStyle.VIOLET)

        val custom = repo.customizationFlow.first()
        assertEquals(AdventureWorldTheme.ISLAND, custom.selectedAdventureWorld)
        assertEquals(AdventureHeroChoice.SARA, custom.selectedAdventureHero)
        assertEquals(SpaceshipStyle.CRESCENT_CRUISER, custom.selectedSpaceshipStyle)
        assertEquals(SpaceshipColorStyle.VIOLET, custom.selectedSpaceshipColor)

        repo.clearSession(GameType.LITTLE_SUPERMARKET)
        assertNull(repo.getSavedSessionOnce(GameType.LITTLE_SUPERMARKET))
        dsFile.delete()
    }

    @Test
    fun letterAdventureScreen_controlsWorldDialogHeroAndNodeCollectionWork() {
        var selectedWorld: AdventureWorldTheme? = null
        var selectedHero: AdventureHeroChoice? = null
        val spoken = mutableListOf<String>()
        val recordedAttempts = mutableListOf<Boolean>()

        composeRule.setContent {
            HuroofiTheme(reduceMotion = true, animationsActive = false) {
                LetterAdventureGameScreen(
                    stars = 20,
                    onNavigateBack = {},
                    onRecordRoundAttempt = { _, _, _, isCorrect, _ -> recordedAttempts.add(isCorrect) },
                    onGameComplete = { _, _, _ -> },
                    onSpeak = { spoken.add(it) },
                    onSelectAdventureWorld = { selectedWorld = it },
                    onSelectAdventureHero = { selectedHero = it }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("adventure_stage").assertIsDisplayed()
        composeRule.onNodeWithTag("adv_move_left").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("adv_move_right").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("adv_jump_button").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("adv_hint_button").performClick()
        composeRule.waitForIdle()
        assertTrue("Hint should speak clue", spoken.isNotEmpty())

        // Switch off simplified assist so tapping a node snaps hero cleanly for fast deterministic evaluation
        composeRule.onNodeWithTag("adv_simple_control_toggle").performClick()
        composeRule.onNodeWithTag("adv_node_0").performClick()
        composeRule.waitForIdle()

        // World & Hero customization dialog
        composeRule.onNodeWithTag("adv_world_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("adv_world_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("adv_hero_sara").performClick()
        composeRule.onNodeWithTag("adv_world_option_island").performClick()
        composeRule.waitForIdle()
        assertEquals(AdventureHeroChoice.SARA, selectedHero)
        assertEquals(AdventureWorldTheme.ISLAND, selectedWorld)
        composeRule.onNodeWithTag("adv_world_done_button").performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun littleSupermarketScreen_departmentFiltersCartAndCheckoutEvaluateCleanly() {
        val attempts = mutableListOf<Boolean>()
        val spoken = mutableListOf<String>()

        composeRule.setContent {
            HuroofiTheme(reduceMotion = true, animationsActive = false) {
                LittleSupermarketGameScreen(
                    stars = 15,
                    onNavigateBack = {},
                    onRecordRoundAttempt = { _, _, _, isCorrect, _ -> attempts.add(isCorrect) },
                    onGameComplete = { _, _, _ -> },
                    onSpeak = { spoken.add(it) }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("market_dept_fruits").performClick()
        composeRule.onNodeWithTag("market_dept_all").performClick()
        composeRule.waitForIdle()

        // Adding an item speaks item name but does NOT record an attempt until checkout
        composeRule.onNodeWithTag("market_item_0").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(attempts.isEmpty())
        assertTrue(spoken.size >= 2)

        composeRule.onNodeWithTag("market_hint_button").performClick()
        composeRule.onNodeWithTag("market_checkout_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertTrue("Checkout should evaluate cart and record attempt", attempts.isNotEmpty())
    }

    @Test
    fun spaceAdventureScreen_steeringCapsuleTapAndHangarDialogWork() {
        val attempts = mutableListOf<Boolean>()
        var chosenShip: SpaceshipStyle? = null
        var chosenColor: SpaceshipColorStyle? = null

        composeRule.setContent {
            HuroofiTheme(reduceMotion = true, animationsActive = false) {
                SpaceAdventureGameScreen(
                    stars = 25,
                    onNavigateBack = {},
                    onRecordRoundAttempt = { _, _, _, isCorrect, _ -> attempts.add(isCorrect) },
                    onGameComplete = { _, _, _ -> },
                    onSpeak = {},
                    onSelectSpaceshipStyle = { chosenShip = it },
                    onSelectSpaceshipColor = { chosenColor = it }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("space_stage").assertIsDisplayed()
        composeRule.onNodeWithTag("space_left").performClick()
        composeRule.onNodeWithTag("space_up").performClick()
        composeRule.onNodeWithTag("space_down").performClick()
        composeRule.onNodeWithTag("space_right").performClick()
        composeRule.onNodeWithTag("space_hint_button").performClick()
        composeRule.onNodeWithTag("space_node_0").performClick()
        composeRule.waitForIdle()
        assertTrue("Tapping space capsule should record attempt", attempts.isNotEmpty())

        composeRule.onNodeWithTag("space_garage_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("space_garage_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("ship_option_crescent_cruiser").performScrollTo().performClick()
        composeRule.onNodeWithTag("ship_color_violet").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(SpaceshipStyle.CRESCENT_CRUISER, chosenShip)
        assertEquals(SpaceshipColorStyle.VIOLET, chosenColor)
        composeRule.onNodeWithTag("space_garage_done_button").performScrollTo().performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun gamesHubScreen_rendersAllSixGamesRecommendationSpeakerButtonsAndResumeBadges() {
        val spoken = mutableListOf<String>()
        var openedAdventure = false
        var openedMarket = false
        var openedSpace = false

        val savedMarket = EducationalGameEngine.createSession(
            gameType = GameType.LITTLE_SUPERMARKET,
            challengeCount = 5,
            sessionId = "resume_mkt_1",
            random = Random(2)
        )

        composeRule.setContent {
            HuroofiTheme(reduceMotion = true, animationsActive = false) {
                GamesHubScreen(
                    stars = 20,
                    onNavigateBack = {},
                    onOpenCarRacing = {},
                    onOpenBalloonPop = {},
                    onOpenWordTrain = {},
                    onOpenLetterAdventure = { openedAdventure = true },
                    onOpenLittleSupermarket = { openedMarket = true },
                    onOpenSpaceAdventure = { openedSpace = true },
                    onSpeak = { spoken.add(it) },
                    savedMarketSession = savedMarket,
                    recommendedGame = GameRecommendation(
                        gameType = GameType.LETTER_ADVENTURE,
                        reasonArabic = "مُنَاسِبَةٌ لِتَمْيِيزِ الْحُرُوفِ!"
                    )
                )
            }
        }

        composeRule.waitForIdle()
        // Zero "قريبًا" placeholders anywhere
        assertTrue(composeRule.onAllNodesWithText("قريبًا").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithText("تَابِعْ").fetchSemanticsNodes().isNotEmpty())

        // Recommended banner opens recommended game
        composeRule.onNodeWithTag("recommended_game_card").performScrollTo().performClick()
        assertTrue(openedAdventure)

        // All 6 games present & playable
        composeRule.onNodeWithTag("open_car_racing").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("open_balloon_pop").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("open_word_train").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("speak_open_letter_adventure").performScrollTo().performClick()
        assertTrue(spoken.size >= 2)

        composeRule.onNodeWithTag("open_little_supermarket").performScrollTo().performClick()
        assertTrue(openedMarket)

        composeRule.onNodeWithTag("open_space_adventure").performScrollTo().performClick()
        assertTrue(openedSpace)
    }
}
