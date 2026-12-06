package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.LetterProgressEntity
import com.example.data.local.SkillProgressEntity
import com.example.engine.ActivityType
import com.example.engine.LearningEngine
import com.example.engine.SkillType
import com.example.game.AdaptiveChallengeGenerator
import com.example.game.CityGridSlot
import com.example.game.CityHouseColor
import com.example.game.CityItemCatalog
import com.example.game.CityWorldState
import com.example.game.CityZone
import com.example.game.CustomerOutfitStyle
import com.example.game.EducationalGameEngine
import com.example.game.GameChallenge
import com.example.game.GameChallengeKind
import com.example.game.GameCustomizationState
import com.example.game.GameDifficulty
import com.example.game.GameLearningTarget
import com.example.game.GameOption
import com.example.game.GamePreferencesRepository
import com.example.game.GameSessionState
import com.example.game.GameType
import com.example.game.IceCreamContainerStyle
import com.example.game.IceCreamFlavor
import com.example.game.IceCreamMismatchPart
import com.example.game.IceCreamShopTheme
import com.example.game.IceCreamTopping
import com.example.game.PlacedCityItem
import com.example.game.RobotAccessoryStyle
import com.example.game.RobotBodyStyle
import com.example.game.RobotColorPalette
import com.example.game.RobotDanceMove
import com.example.game.RobotHeadStyle
import com.example.game.SavedRobotSpec
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.CityBuilderGameScreen
import com.example.ui.screens.GamesHubScreen
import com.example.ui.screens.IceCreamShopGameScreen
import com.example.ui.screens.RobotLabGameScreen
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
class Phase07CGameMechanicsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun phase07CAdaptiveGeneration_coversCityBuilderIceCreamShopAndRobotLab() {
        assertEquals(12, GameType.values().size)

        val phase07CGames = listOf(
            GameType.CITY_BUILDER,
            GameType.ICE_CREAM_SHOP,
            GameType.ROBOT_LABORATORY
        )

        phase07CGames.forEach { gameType ->
            val session = EducationalGameEngine.createSession(
                gameType = gameType,
                challengeCount = 7,
                random = Random(101)
            )
            assertEquals(7, session.challenges.size)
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

        // Ice Cream Shop scoop count scales cleanly with difficulty (1, 2, 3)
        val beginnerIce = EducationalGameEngine.createSession(
            gameType = GameType.ICE_CREAM_SHOP,
            challengeCount = 6,
            forcedDifficulty = GameDifficulty.BEGINNER,
            random = Random(21)
        )
        beginnerIce.challenges.forEach { ch ->
            val recipeFlavor = ch.verificationOptions.firstOrNull { it.id == "recipe_flavor" }
            if (recipeFlavor != null && ch.kind != GameChallengeKind.ICE_CREAM_QUANTITY) {
                assertEquals(1, recipeFlavor.requiredCount)
            }
        }

        val developingIce = EducationalGameEngine.createSession(
            gameType = GameType.ICE_CREAM_SHOP,
            challengeCount = 6,
            forcedDifficulty = GameDifficulty.DEVELOPING,
            random = Random(22)
        )
        assertTrue(
            developingIce.challenges.any { ch ->
                (ch.verificationOptions.firstOrNull { it.id == "recipe_flavor" }?.requiredCount ?: 0) >= 2
            }
        )

        val advancedIce = EducationalGameEngine.createSession(
            gameType = GameType.ICE_CREAM_SHOP,
            challengeCount = 8,
            forcedDifficulty = GameDifficulty.ADVANCED,
            random = Random(23)
        )
        assertTrue(
            advancedIce.challenges.any { ch ->
                (ch.verificationOptions.firstOrNull { it.id == "recipe_flavor" }?.requiredCount ?: 0) == 3
            }
        )

        // City Builder & Robot Lab include RTL word spelling and handwriting modes
        val cityAdv = EducationalGameEngine.createSession(
            gameType = GameType.CITY_BUILDER,
            challengeCount = 10,
            forcedDifficulty = GameDifficulty.ADVANCED,
            random = Random(51)
        )
        assertTrue(cityAdv.challenges.any { it.kind == GameChallengeKind.CITY_WRITE_SCHOOL_DOOR })
        cityAdv.challenges.filter { it.kind == GameChallengeKind.CITY_SPELL_ITEM_RTL }.forEach { ch ->
            assertTrue(ch.sequencePartsRightToLeft.isNotEmpty())
        }

        val robotAdv = EducationalGameEngine.createSession(
            gameType = GameType.ROBOT_LABORATORY,
            challengeCount = 10,
            forcedDifficulty = GameDifficulty.ADVANCED,
            random = Random(52)
        )
        assertTrue(robotAdv.challenges.any { it.kind == GameChallengeKind.ROBOT_PEN_WRITE })
        robotAdv.challenges.filter { it.kind == GameChallengeKind.ROBOT_SCREEN_SPELL_RTL }.forEach { ch ->
            assertTrue(ch.sequencePartsRightToLeft.isNotEmpty())
        }
    }

    @Test
    fun phase07CRoutingAndAdaptiveRecommendations_matchNewGames() {
        assertEquals("city_builder", LearningEngine.routeForActivity(ActivityType.CITY_BUILDER))
        assertEquals("ice_cream_shop", LearningEngine.routeForActivity(ActivityType.ICE_CREAM_SHOP))
        assertEquals("robot_laboratory", LearningEngine.routeForActivity(ActivityType.ROBOT_LABORATORY))

        // Word mastery low (1..39) -> ICE_CREAM_SHOP
        val iceSnapshot = AdaptiveChallengeGenerator.buildLearnerSnapshot(
            lettersProgress = listOf(
                LetterProgressEntity("أ", "أَلِف", masteryPercent = 90, lastPracticedTime = 100L),
                LetterProgressEntity("ب", "بَاء", masteryPercent = 90, lastPracticedTime = 100L)
            ),
            skillProgress = listOf(
                SkillProgressEntity("${SkillType.VISUAL_RECOGNITION.name}:أ", "أ", SkillType.VISUAL_RECOGNITION.name, masteryPercent = 85, attemptsCount = 4, correctCount = 4, nextReviewTimestamp = Long.MAX_VALUE),
                SkillProgressEntity("${SkillType.PHONETIC_RECOGNITION.name}:أ", "أ", SkillType.PHONETIC_RECOGNITION.name, masteryPercent = 85, attemptsCount = 4, correctCount = 4, nextReviewTimestamp = Long.MAX_VALUE),
                SkillProgressEntity("${SkillType.HARAKAT.name}:أ", "أ", SkillType.HARAKAT.name, masteryPercent = 75, attemptsCount = 4, correctCount = 4, nextReviewTimestamp = Long.MAX_VALUE),
                SkillProgressEntity("${SkillType.WORD_KNOWLEDGE.name}:أَسَد", "أَسَد", SkillType.WORD_KNOWLEDGE.name, masteryPercent = 25, attemptsCount = 2, correctCount = 1, nextReviewTimestamp = Long.MAX_VALUE)
            ),
            recentAttempts = emptyList(),
            nowMillis = 10_000L
        )
        assertEquals(GameType.ICE_CREAM_SHOP, AdaptiveChallengeGenerator.recommendBestGame(iceSnapshot).gameType)

        // Strong word mastery + >= 4 mastered letters -> ROBOT_LABORATORY
        val robotSnapshot = AdaptiveChallengeGenerator.buildLearnerSnapshot(
            lettersProgress = listOf("أ", "ب", "ت", "ج").map {
                LetterProgressEntity(it, it, masteryPercent = 90, lastPracticedTime = 100L)
            },
            skillProgress = listOf(
                SkillProgressEntity("${SkillType.VISUAL_RECOGNITION.name}:أ", "أ", SkillType.VISUAL_RECOGNITION.name, masteryPercent = 88, attemptsCount = 5, correctCount = 5, nextReviewTimestamp = Long.MAX_VALUE),
                SkillProgressEntity("${SkillType.PHONETIC_RECOGNITION.name}:أ", "أ", SkillType.PHONETIC_RECOGNITION.name, masteryPercent = 88, attemptsCount = 5, correctCount = 5, nextReviewTimestamp = Long.MAX_VALUE),
                SkillProgressEntity("${SkillType.HARAKAT.name}:أ", "أ", SkillType.HARAKAT.name, masteryPercent = 80, attemptsCount = 4, correctCount = 4, nextReviewTimestamp = Long.MAX_VALUE),
                SkillProgressEntity("${SkillType.WORD_KNOWLEDGE.name}:كِتَاب", "كِتَاب", SkillType.WORD_KNOWLEDGE.name, masteryPercent = 70, attemptsCount = 4, correctCount = 4, nextReviewTimestamp = Long.MAX_VALUE)
            ),
            recentAttempts = emptyList(),
            nowMillis = 10_000L
        )
        assertEquals(GameType.ROBOT_LABORATORY, AdaptiveChallengeGenerator.recommendBestGame(robotSnapshot).gameType)

        // 3 mastered letters without word progress -> CITY_BUILDER
        val citySnapshot = AdaptiveChallengeGenerator.buildLearnerSnapshot(
            lettersProgress = listOf("أ", "ب", "ت").map {
                LetterProgressEntity(it, it, masteryPercent = 85, lastPracticedTime = 100L)
            },
            skillProgress = listOf(
                SkillProgressEntity("${SkillType.VISUAL_RECOGNITION.name}:أ", "أ", SkillType.VISUAL_RECOGNITION.name, masteryPercent = 85, attemptsCount = 4, correctCount = 4, nextReviewTimestamp = Long.MAX_VALUE),
                SkillProgressEntity("${SkillType.PHONETIC_RECOGNITION.name}:أ", "أ", SkillType.PHONETIC_RECOGNITION.name, masteryPercent = 85, attemptsCount = 4, correctCount = 4, nextReviewTimestamp = Long.MAX_VALUE),
                SkillProgressEntity("${SkillType.HARAKAT.name}:أ", "أ", SkillType.HARAKAT.name, masteryPercent = 80, attemptsCount = 4, correctCount = 4, nextReviewTimestamp = Long.MAX_VALUE)
            ),
            recentAttempts = emptyList(),
            nowMillis = 10_000L
        )
        assertEquals(GameType.CITY_BUILDER, AdaptiveChallengeGenerator.recommendBestGame(citySnapshot).gameType)
    }

    @Test
    fun cityGridRulesAndIceCreamPartialEvaluation_workCorrectly() {
        val initial = CityWorldState()
        assertEquals(3, initial.placedItems.size)

        // Cannot place into locked zone (stars = 0)
        val (_, placedLocked) = EducationalGameEngine.placeCityItem(
            state = initial,
            slotId = "slot_1_0",
            itemId = CityItemCatalog.PARK_TREE.id,
            stars = 0
        )
        assertFalse(placedLocked)

        // With 10 stars, GARDEN_DISTRICT (slot_0_3, slot_1_0) and SCHOOL are unlocked
        val (placedState, placedOk) = EducationalGameEngine.placeCityItem(
            state = initial,
            slotId = "slot_0_3",
            itemId = CityItemCatalog.SCHOOL.id,
            colorId = CityHouseColor.SKY_MINT.id,
            stars = 10
        )
        assertTrue(placedOk)
        assertEquals(4, placedState.placedItems.size)

        // Placing on occupied slot without replaceExisting = true is rejected (no overlap)
        val (blockedState, blockedOk) = EducationalGameEngine.placeCityItem(
            state = placedState,
            slotId = "slot_0_3",
            itemId = CityItemCatalog.COLORFUL_HOUSE.id,
            stars = 10,
            replaceExisting = false
        )
        assertFalse(blockedOk)
        assertEquals(CityItemCatalog.SCHOOL.id, blockedState.placedItems.first { it.slotId == "slot_0_3" }.itemId)

        // Moving to occupied slot fails; moving to empty unlocked slot succeeds
        val (_, moveToOccupiedOk) = EducationalGameEngine.moveCityItem(
            state = placedState,
            fromSlotId = "slot_0_3",
            toSlotId = "slot_0_0",
            stars = 10
        )
        assertFalse(moveToOccupiedOk)

        val (movedState, moveOk) = EducationalGameEngine.moveCityItem(
            state = placedState,
            fromSlotId = "slot_0_3",
            toSlotId = "slot_1_0",
            stars = 10
        )
        assertTrue(moveOk)
        assertNull(movedState.placedItems.firstOrNull { it.slotId == "slot_0_3" })
        assertEquals(CityItemCatalog.SCHOOL.id, movedState.placedItems.first { it.slotId == "slot_1_0" }.itemId)

        // Recolor & Remove
        val recolored = EducationalGameEngine.recolorCityItem(movedState, "slot_1_0", CityHouseColor.GOLD_BERRY.id)
        assertEquals(CityHouseColor.GOLD_BERRY.id, recolored.placedItems.first { it.slotId == "slot_1_0" }.colorId)
        val removed = EducationalGameEngine.removeCityItem(recolored, "slot_1_0")
        assertEquals(3, removed.placedItems.size)

        // Ice Cream granular partial-error evaluation
        val wrongContainer = EducationalGameEngine.evaluateIceCreamOrder(
            expectedContainerIsCup = true,
            selectedContainerIsCup = false,
            expectedFlavorId = IceCreamFlavor.STRAWBERRY.id,
            selectedFlavorIds = listOf(IceCreamFlavor.STRAWBERRY.id),
            expectedScoopCount = 1,
            expectedToppingId = null,
            selectedToppingId = null
        )
        assertFalse(wrongContainer.isExactMatch)
        assertEquals(IceCreamMismatchPart.CONTAINER, wrongContainer.mismatchPart)

        val wrongFlavor = EducationalGameEngine.evaluateIceCreamOrder(
            expectedContainerIsCup = true,
            selectedContainerIsCup = true,
            expectedFlavorId = IceCreamFlavor.MANGO.id,
            selectedFlavorIds = listOf(IceCreamFlavor.VANILLA.id),
            expectedScoopCount = 1,
            expectedToppingId = null,
            selectedToppingId = null
        )
        assertFalse(wrongFlavor.isExactMatch)
        assertEquals(IceCreamMismatchPart.FLAVOR, wrongFlavor.mismatchPart)

        val wrongScoopCount = EducationalGameEngine.evaluateIceCreamOrder(
            expectedContainerIsCup = true,
            selectedContainerIsCup = true,
            expectedFlavorId = IceCreamFlavor.CHOCOLATE.id,
            selectedFlavorIds = listOf(IceCreamFlavor.CHOCOLATE.id),
            expectedScoopCount = 2,
            expectedToppingId = null,
            selectedToppingId = null
        )
        assertFalse(wrongScoopCount.isExactMatch)
        assertEquals(IceCreamMismatchPart.SCOOP_COUNT, wrongScoopCount.mismatchPart)

        val wrongTopping = EducationalGameEngine.evaluateIceCreamOrder(
            expectedContainerIsCup = true,
            selectedContainerIsCup = true,
            expectedFlavorId = IceCreamFlavor.CHOCOLATE.id,
            selectedFlavorIds = listOf(IceCreamFlavor.CHOCOLATE.id, IceCreamFlavor.CHOCOLATE.id),
            expectedScoopCount = 2,
            expectedToppingId = IceCreamTopping.BANANA_SLICE.id,
            selectedToppingId = null
        )
        assertFalse(wrongTopping.isExactMatch)
        assertEquals(IceCreamMismatchPart.TOPPING, wrongTopping.mismatchPart)

        val exactMatch = EducationalGameEngine.evaluateIceCreamOrder(
            expectedContainerIsCup = true,
            selectedContainerIsCup = true,
            expectedFlavorId = IceCreamFlavor.CHOCOLATE.id,
            selectedFlavorIds = listOf(IceCreamFlavor.CHOCOLATE.id, IceCreamFlavor.CHOCOLATE.id),
            expectedScoopCount = 2,
            expectedToppingId = IceCreamTopping.BANANA_SLICE.id,
            selectedToppingId = IceCreamTopping.BANANA_SLICE.id
        )
        assertTrue(exactMatch.isExactMatch)
        assertNull(exactMatch.mismatchPart)
    }

    @Test
    fun phase07CDataStorePersistence_savesCityIceCreamRobotGalleryAndSessionsIdempotently(): Unit = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dsFile = File(context.filesDir, "datastore/test_phase07c_prefs.preferences_pb")
        dsFile.parentFile?.mkdirs()
        dsFile.delete()
        val dataStore = PreferenceDataStoreFactory.create(produceFile = { dsFile })
        val repo = GamePreferencesRepository.createForTesting(dataStore)

        // Idempotent city build token award (duplicate missionKey must not double-grant tokens)
        repo.awardCityBuildTokens("city_mission_1", 2)
        repo.awardCityBuildTokens("city_mission_1", 2)
        var custom = repo.customizationFlow.first()
        assertEquals(4, custom.cityState.buildTokensEarned)

        val updatedCity = custom.cityState.copy(
            placedItems = custom.cityState.placedItems + PlacedCityItem("slot_1_0", CityItemCatalog.SCHOOL.id, CityHouseColor.SKY_MINT.id)
        )
        repo.saveCityState(updatedCity)

        // Ice Cream shop decor + served count
        repo.setIceCreamShopTheme(IceCreamShopTheme.BERRY_PARLOR)
        repo.setIceCreamContainer(IceCreamContainerStyle.RAINBOW_CONE)
        repo.setCustomerOutfit(CustomerOutfitStyle.CHEF_BERRY)
        repo.incrementIceCreamOrdersServed()
        repo.incrementIceCreamOrdersServed()

        // Robot Gallery CRUD
        val bot1 = SavedRobotSpec(
            robotId = "bot_alpha",
            nameArabic = "رُوبُو الْأَبْطَالِ",
            headStyle = RobotHeadStyle.STAR_DOME,
            bodyStyle = RobotBodyStyle.HEART_PANEL,
            colorPalette = RobotColorPalette.GOLD_HERO,
            favoriteAction = RobotDanceMove.JUMP
        )
        val bot2 = SavedRobotSpec(
            robotId = "bot_beta",
            nameArabic = "نَجْمُ الْفَضَاءِ",
            accessoryStyle = RobotAccessoryStyle.CROWN_CAP
        )
        repo.saveOrUpdateRobot(bot1)
        repo.saveOrUpdateRobot(bot2)
        custom = repo.customizationFlow.first()
        assertEquals(2, custom.savedRobots.size)
        assertEquals("bot_beta", custom.activeRobotSpec.robotId)

        repo.setActiveRobot(bot1)
        repo.deleteSavedRobot("bot_beta")
        custom = repo.customizationFlow.first()
        assertEquals(1, custom.savedRobots.size)
        assertEquals("bot_alpha", custom.activeRobotSpec.robotId)
        assertEquals(IceCreamShopTheme.BERRY_PARLOR, custom.selectedIceCreamShopTheme)
        assertEquals(IceCreamContainerStyle.RAINBOW_CONE, custom.selectedIceCreamContainer)
        assertEquals(CustomerOutfitStyle.CHEF_BERRY, custom.selectedCustomerOutfit)
        assertEquals(2, custom.iceCreamOrdersServed)
        assertTrue(custom.cityState.placedItems.any { it.slotId == "slot_1_0" && it.itemId == CityItemCatalog.SCHOOL.id })

        // Session persistence for all 3 games
        listOf(GameType.CITY_BUILDER, GameType.ICE_CREAM_SHOP, GameType.ROBOT_LABORATORY).forEach { game ->
            val s = EducationalGameEngine.createSession(game, challengeCount = 5, sessionId = "p07c_${game.name}", random = Random(9))
                .copy(score = 75)
            repo.saveSession(EducationalGameEngine.pauseSession(s))
            val restored = repo.getSavedSessionOnce(game)
            assertNotNull(restored)
            assertEquals(75, restored!!.score)
            repo.clearSession(game)
            assertNull(repo.getSavedSessionOnce(game))
        }

        dsFile.delete()
    }

    @Test
    fun cityBuilderScreen_workshopPlacementMoveRecolorAndMissionFlowWork() {
        val attempts = mutableListOf<Boolean>()
        var savedCity: CityWorldState? = null
        val awardedTokens = mutableListOf<Pair<String, Int>>()

        val cityChallenge = GameChallenge(
            challengeId = "city_ui_1",
            gameType = GameType.CITY_BUILDER,
            kind = GameChallengeKind.CITY_MATCH_BUILDING_WORD,
            difficulty = GameDifficulty.BEGINNER,
            target = GameLearningTarget(
                targetId = "ب",
                skillType = SkillType.WORD_KNOWLEDGE,
                linkedLetterChar = "ب",
                displayArabic = "بَيْتٌ",
                spokenPromptArabic = "اقْرَأِ اللَّافِتَةَ: أَيْنَ كَلِمَةُ بَيْتٌ؟",
                spokenHintArabic = "ابْحَثْ عَنْ بَيْتٌ"
            ),
            promptTitleAr = "لَافِتَةُ الْمَبْنَى",
            promptAudioText = "بَيْتٌ",
            options = listOf(
                GameOption("c_ok", "بَيْتٌ", isCorrect = true, targetChar = "ب"),
                GameOption("c_no", "بَابٌ", isCorrect = false, targetChar = "ب")
            )
        )
        val session = GameSessionState(
            sessionId = "city_ui_s1",
            gameType = GameType.CITY_BUILDER,
            difficulty = GameDifficulty.BEGINNER,
            challenges = listOf(cityChallenge, cityChallenge.copy(challengeId = "city_ui_2"))
        )

        composeRule.setContent {
            HuroofiTheme(reduceMotion = true, animationsActive = false) {
                CityBuilderGameScreen(
                    stars = 15,
                    onNavigateBack = {},
                    onRecordRoundAttempt = { _, _, _, isCorrect, _ -> attempts.add(isCorrect) },
                    onGameComplete = { _, _, _ -> },
                    onSpeak = {},
                    savedSession = session,
                    customization = GameCustomizationState(
                        cityState = CityWorldState(buildTokensEarned = 3)
                    ),
                    onSaveCityState = { savedCity = it },
                    onAwardCityTokens = { key, tokens -> awardedTokens.add(key to tokens) }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("city_world_canvas").assertIsDisplayed()

        // Switch to Workshop tab and place a School on empty unlocked slot_0_3
        composeRule.onNodeWithTag("city_mode_workshop").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("city_palette_row").performScrollTo()
        composeRule.onNodeWithTag("city_palette_school").performScrollTo().performClick()
        composeRule.onNodeWithTag("city_slots_row").performScrollTo()
        composeRule.onNodeWithTag("city_slot_slot_0_3").performScrollTo().performClick()
        composeRule.waitForIdle()

        assertNotNull(savedCity)
        assertTrue(savedCity!!.placedItems.any { it.slotId == "slot_0_3" && it.itemId == CityItemCatalog.SCHOOL.id })
        assertTrue("Sandbox building must never emit educational mastery attempts", attempts.isEmpty())

        // Switch back to Missions and solve a linguistic mission -> grants attempt & build token
        composeRule.onNodeWithTag("city_mode_missions").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("city_opt_0").performScrollTo().performClick()
        composeRule.waitForIdle()

        assertEquals(listOf(true), attempts)
        assertTrue(awardedTokens.isNotEmpty())
    }

    @Test
    fun iceCreamShopScreen_customizeDialogPartialErrorAndServeWork() {
        val attempts = mutableListOf<Boolean>()
        val spoken = mutableListOf<String>()
        var chosenTheme: IceCreamShopTheme? = null
        var chosenContainer: IceCreamContainerStyle? = null
        var chosenOutfit: CustomerOutfitStyle? = null
        var servedCount = 0

        val iceChallenge = GameChallenge(
            challengeId = "ice_ui_1",
            gameType = GameType.ICE_CREAM_SHOP,
            kind = GameChallengeKind.ICE_CREAM_COMPOUND,
            difficulty = GameDifficulty.DEVELOPING,
            target = GameLearningTarget(
                targetId = "ف",
                skillType = SkillType.WORD_KNOWLEDGE,
                linkedLetterChar = "ف",
                displayArabic = "كُوبُ ٢ فَرَاوْلَةٌ + مَوْزٌ",
                spokenPromptArabic = "أُرِيدُ كُوبًا بِكُرَتَيْ فَرَاوْلَةٍ مَعَ شَرِيحَةِ مَوْزٍ.",
                spokenHintArabic = "كُوبٌ + كُرَتَا فَرَاوْلَةٍ + مَوْزٌ",
                illustrationKey = "bunny"
            ),
            promptTitleAr = "طَلَبُ الْأَرْنَبِ",
            promptAudioText = "أُرِيدُ كُوبًا بِكُرَتَيْ فَرَاوْلَةٍ مَعَ مَوْزٍ",
            options = emptyList(),
            requiredCorrectCount = 2,
            verificationOptions = listOf(
                GameOption("recipe_container", "كُوبٌ", categoryId = "cup"),
                GameOption("recipe_flavor", IceCreamFlavor.STRAWBERRY.arabicName, categoryId = IceCreamFlavor.STRAWBERRY.id, requiredCount = 2),
                GameOption("recipe_topping", IceCreamTopping.BANANA_SLICE.arabicName, categoryId = IceCreamTopping.BANANA_SLICE.id)
            )
        )
        val session = GameSessionState(
            sessionId = "ice_ui_s1",
            gameType = GameType.ICE_CREAM_SHOP,
            difficulty = GameDifficulty.DEVELOPING,
            challenges = listOf(iceChallenge, iceChallenge.copy(challengeId = "ice_ui_2"))
        )

        composeRule.setContent {
            HuroofiTheme(reduceMotion = true, animationsActive = false) {
                IceCreamShopGameScreen(
                    stars = 25,
                    onNavigateBack = {},
                    onRecordRoundAttempt = { _, _, _, isCorrect, _ -> attempts.add(isCorrect) },
                    onGameComplete = { _, _, _ -> },
                    onSpeak = { spoken.add(it) },
                    savedSession = session,
                    onSelectShopTheme = { chosenTheme = it },
                    onSelectContainerStyle = { chosenContainer = it },
                    onSelectCustomerOutfit = { chosenOutfit = it },
                    onOrderServed = { servedCount += 1 }
                )
            }
        }

        composeRule.waitForIdle()

        // Open Customize Shop Dialog
        composeRule.onNodeWithTag("ice_customize_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ice_shop_customize_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("ice_theme_berry_parlor").performScrollTo().performClick()
        composeRule.onNodeWithTag("ice_style_rainbow_cone").performScrollTo().performClick()
        composeRule.onNodeWithTag("ice_outfit_chef_berry").performScrollTo().performClick()
        assertEquals(IceCreamShopTheme.BERRY_PARLOR, chosenTheme)
        assertEquals(IceCreamContainerStyle.RAINBOW_CONE, chosenContainer)
        assertEquals(CustomerOutfitStyle.CHEF_BERRY, chosenOutfit)
        composeRule.onNodeWithTag("ice_customize_done").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Prepare cup + 1 strawberry scoop (wrong scoop count -> gentle partial hint!)
        composeRule.onNodeWithTag("ice_container_cup").performScrollTo().performClick()
        composeRule.onNodeWithTag("ice_flavors_row").performScrollTo()
        composeRule.onNodeWithTag("ice_flavor_strawberry").performScrollTo().performClick()
        composeRule.onNodeWithTag("ice_serve_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(0, servedCount)
        assertTrue(attempts.contains(false))

        // Add 2nd strawberry scoop + banana topping WITHOUT resetting cup or 1st scoop!
        composeRule.onNodeWithTag("ice_flavors_row").performScrollTo()
        composeRule.onNodeWithTag("ice_flavor_strawberry").performScrollTo().performClick()
        composeRule.onNodeWithTag("ice_toppings_row").performScrollTo()
        composeRule.onNodeWithTag("ice_topping_banana_slice").performScrollTo().performClick()
        composeRule.onNodeWithTag("ice_serve_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals("Expected servedCount=1; attempts=$attempts spoken=$spoken", 1, servedCount)
    }

    @Test
    fun robotLabScreen_assemblyDanceSaveAndGalleryDialogsWork() {
        val savedRobots = mutableListOf<SavedRobotSpec>()
        var deletedId: String? = null
        val starter = SavedRobotSpec.defaultRobot()

        val robotChallenge = GameChallenge(
            challengeId = "robot_ui_1",
            gameType = GameType.ROBOT_LABORATORY,
            kind = GameChallengeKind.ROBOT_BATTERY_AUDIO,
            difficulty = GameDifficulty.BEGINNER,
            target = GameLearningTarget(
                targetId = "أ",
                skillType = SkillType.PHONETIC_RECOGNITION,
                linkedLetterChar = "أ",
                displayArabic = "أ",
                spokenPromptArabic = "اشْحَنْ بَطَّارِيَّةَ الرُّوبُوتِ بِحَرْفِ أ",
                spokenHintArabic = "اخْتَرْ حَرْفَ أ"
            ),
            promptTitleAr = "شَحْنُ الْبَطَّارِيَّةِ",
            promptAudioText = "أ",
            options = listOf(
                GameOption("r_ok", "أ", isCorrect = true, targetChar = "أ"),
                GameOption("r_no", "ب", isCorrect = false, targetChar = "ب")
            )
        )
        val session = GameSessionState(
            sessionId = "robot_ui_s1",
            gameType = GameType.ROBOT_LABORATORY,
            difficulty = GameDifficulty.BEGINNER,
            challenges = listOf(robotChallenge, robotChallenge.copy(challengeId = "robot_ui_2"))
        )

        composeRule.setContent {
            HuroofiTheme(reduceMotion = true, animationsActive = false) {
                RobotLabGameScreen(
                    stars = 25,
                    onNavigateBack = {},
                    onRecordRoundAttempt = { _, _, _, _, _ -> },
                    onGameComplete = { _, _, _ -> },
                    onSpeak = {},
                    savedSession = session,
                    customization = GameCustomizationState(
                        savedRobots = listOf(starter),
                        activeRobotSpec = starter
                    ),
                    onSaveOrUpdateRobot = { savedRobots.add(it) },
                    onDeleteSavedRobot = { deletedId = it }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("robot_stage_bay").assertIsDisplayed()

        // Switch to Assembly tab -> customize head, body, dance move
        composeRule.onNodeWithTag("robot_mode_assembly").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("robot_parts_row").performScrollTo()
        composeRule.onNodeWithTag("robot_part_star_dome").performScrollTo().performClick()
        composeRule.onNodeWithTag("robot_slot_tabs_row").performScrollTo()
        composeRule.onNodeWithTag("robot_slot_tab_body").performScrollTo().performClick()
        composeRule.onNodeWithTag("robot_parts_row").performScrollTo()
        composeRule.onNodeWithTag("robot_part_heart_panel").performScrollTo().performClick()
        composeRule.onNodeWithTag("robot_dance_jump").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Save to Gallery with custom name
        composeRule.onNodeWithTag("robot_save_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("robot_save_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("robot_name_input").performTextReplacement("رُوبُو النَّجْمُ")
        composeRule.onNodeWithTag("robot_save_confirm").performClick()
        composeRule.waitForIdle()

        assertTrue(savedRobots.any {
            it.nameArabic == "رُوبُو النَّجْمُ" &&
                it.headStyle == RobotHeadStyle.STAR_DOME &&
                it.bodyStyle == RobotBodyStyle.HEART_PANEL &&
                it.favoriteAction == RobotDanceMove.JUMP
        })

        // Open Gallery and test delete action
        composeRule.onNodeWithTag("robot_gallery_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("robot_gallery_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("delete_robot_robot_starter").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals("robot_starter", deletedId)
        composeRule.onNodeWithTag("robot_gallery_done").performScrollTo().performClick()
    }

    @Test
    fun gamesHubAndAchievementsScreens_displayAll12GamesAndPhase07CSummaries() {
        var openedCity = false
        var openedIceCream = false
        var openedRobot = false

        val savedCity = EducationalGameEngine.createSession(
            gameType = GameType.CITY_BUILDER,
            challengeCount = 5,
            sessionId = "hub_city_1",
            random = Random(3)
        )

        composeRule.setContent {
            HuroofiTheme(reduceMotion = true, animationsActive = false) {
                GamesHubScreen(
                    stars = 25,
                    onNavigateBack = {},
                    onOpenCarRacing = {},
                    onOpenBalloonPop = {},
                    onOpenWordTrain = {},
                    onOpenCityBuilder = { openedCity = true },
                    onOpenIceCreamShop = { openedIceCream = true },
                    onOpenRobotLab = { openedRobot = true },
                    onSpeak = {},
                    savedCitySession = savedCity
                )
            }
        }

        composeRule.waitForIdle()
        assertTrue(composeRule.onAllNodesWithText("قريبًا").fetchSemanticsNodes().isEmpty())

        listOf(
            "open_car_racing",
            "open_balloon_pop",
            "open_word_train",
            "open_letter_adventure",
            "open_little_supermarket",
            "open_space_adventure",
            "open_animal_rescue",
            "open_magic_memory",
            "open_letter_fishing",
            "open_city_builder",
            "open_ice_cream_shop",
            "open_robot_lab"
        ).forEach { tag ->
            composeRule.onNodeWithTag(tag).performScrollTo().assertIsDisplayed()
        }

        composeRule.onNodeWithTag("open_city_builder").performScrollTo().performClick()
        composeRule.onNodeWithTag("open_ice_cream_shop").performScrollTo().performClick()
        composeRule.onNodeWithTag("open_robot_lab").performScrollTo().performClick()

        assertTrue(openedCity)
        assertTrue(openedIceCream)
        assertTrue(openedRobot)
    }

    @Test
    fun achievementsScreen_showsCityIceCreamAndSavedRobotGallerySeparatelyFromMastery() {
        val bot = SavedRobotSpec(
            robotId = "bot_showcase",
            nameArabic = "الْمُبْدِعُ الْآلِيُّ"
        )
        composeRule.setContent {
            HuroofiTheme(reduceMotion = true, animationsActive = false) {
                AchievementsScreen(
                    stars = 25,
                    onNavigateBack = {},
                    gameCustomization = GameCustomizationState(
                        iceCreamOrdersServed = 4,
                        savedRobots = listOf(bot),
                        activeRobotSpec = bot
                    )
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("achievements_city_summary").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("achievements_ice_cream_summary").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("achievements_robot_gallery_summary").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("achievements_saved_robot_bot_showcase").performScrollTo().assertIsDisplayed()
    }
}
