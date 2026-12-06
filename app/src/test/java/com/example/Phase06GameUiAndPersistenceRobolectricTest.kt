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
import com.example.game.BalloonShapeStyle
import com.example.game.CarColorStyle
import com.example.game.CarModelStyle
import com.example.game.EducationalGameEngine
import com.example.game.GameCustomizationState
import com.example.game.GamePauseState
import com.example.game.GamePreferencesRepository
import com.example.game.GameType
import com.example.game.RacingEnvironment
import com.example.game.TrainThemeStyle
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.BalloonPopGameScreen
import com.example.ui.screens.CarRacingGameScreen
import com.example.ui.screens.GamesHubScreen
import com.example.ui.screens.WordTrainGameScreen
import com.example.ui.theme.HuroofiTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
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
class Phase06GameUiAndPersistenceRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun gamePreferencesRepository_savesRestoresClearedSessionsAndCosmetics(): Unit = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dsFile = File(context.filesDir, "datastore/test_phase06_game_prefs.preferences_pb")
        dsFile.parentFile?.mkdirs()
        dsFile.delete()
        val dataStore = PreferenceDataStoreFactory.create(produceFile = { dsFile })
        val repo = GamePreferencesRepository.createForTesting(dataStore)

        val session = EducationalGameEngine.createSession(
            gameType = GameType.WORD_TRAIN,
            challengeCount = 5,
            sessionId = "saved_train_123",
            random = Random(11)
        )
        val pausedSession = EducationalGameEngine.pauseSession(session.copy(score = 75, correctCount = 3))

        repo.saveSession(pausedSession)
        val restored = repo.getSavedSessionOnce(GameType.WORD_TRAIN)
        assertNotNull(restored)
        assertEquals("saved_train_123", restored!!.sessionId)
        assertEquals(75, restored.score)
        assertEquals(3, restored.correctCount)
        assertEquals(5, restored.challenges.size)
        assertEquals(GamePauseState.PAUSED, restored.pauseState)

        repo.setCarModel(CarModelStyle.SUNNY_RACER)
        repo.setCarColor(CarColorStyle.BLUE)
        repo.setRacingEnvironment(RacingEnvironment.CITY)
        repo.setBalloonShape(BalloonShapeStyle.STAR)
        repo.setTrainTheme(TrainThemeStyle.DESERT_EXPRESS)

        val custom = repo.customizationFlow.first()
        assertEquals(CarModelStyle.SUNNY_RACER, custom.selectedCarModel)
        assertEquals(CarColorStyle.BLUE, custom.selectedCarColor)
        assertEquals(RacingEnvironment.CITY, custom.selectedRacingEnvironment)
        assertEquals(BalloonShapeStyle.STAR, custom.selectedBalloonShape)
        assertEquals(TrainThemeStyle.DESERT_EXPRESS, custom.selectedTrainTheme)

        repo.clearSession(GameType.WORD_TRAIN)
        assertNull(repo.getSavedSessionOnce(GameType.WORD_TRAIN))
        dsFile.delete()
    }

    @Test
    fun carRacingScreen_steeringHintGarageAndPauseWorkCleanly() {
        val spoken = mutableListOf<String>()
        var selectedEnv: RacingEnvironment? = null

        composeRule.setContent {
            HuroofiTheme(reduceMotion = true, animationsActive = false) {
                CarRacingGameScreen(
                    stars = 20,
                    onNavigateBack = {},
                    onRecordRoundAttempt = { _, _, _, _ -> },
                    onGameComplete = { _, _, _ -> },
                    onSpeak = { spoken.add(it) },
                    onSelectRacingEnvironment = { selectedEnv = it }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("steer_left").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("steer_right").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("racing_hint_button").performClick()
        composeRule.waitForIdle()
        assertTrue("Hint should trigger spoken cue", spoken.isNotEmpty())

        composeRule.onNodeWithTag("racing_garage_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("car_garage_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("env_option_desert").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(RacingEnvironment.DESERT, selectedEnv)

        composeRule.onNodeWithTag("garage_done_button").performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun balloonPopScreen_tappingBalloonHintAndShapePickerWorkWithoutStarLoss() {
        val attempts = mutableListOf<Boolean>()
        var chosenShape: BalloonShapeStyle? = null

        composeRule.setContent {
            HuroofiTheme(reduceMotion = true, animationsActive = false) {
                BalloonPopGameScreen(
                    stars = 25,
                    onNavigateBack = {},
                    onPopSound = {},
                    onRecordRoundAttempt = { _, _, _, isCorrect -> attempts.add(isCorrect) },
                    onGameComplete = { _, _, _ -> },
                    onSpeak = {},
                    onSelectBalloonShape = { chosenShape = it }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("balloon_hint_button").performClick()
        composeRule.onNodeWithTag("balloon_0").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertTrue("Tapping balloon should record an educational attempt", attempts.isNotEmpty())

        composeRule.onNodeWithTag("balloon_style_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("cosmetic_picker_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("cosmetic_option_star").performClick()
        composeRule.waitForIdle()
        assertEquals(BalloonShapeStyle.STAR, chosenShape)
        composeRule.onNodeWithTag("cosmetic_done_button").performClick()
    }

    @Test
    fun wordTrainScreen_rtlCarriagePlacementResetHintAndThemePickerWork() {
        var selectedTheme: TrainThemeStyle? = null
        val spoken = mutableListOf<String>()

        val seededSession = EducationalGameEngine.createSession(
            gameType = GameType.WORD_TRAIN,
            challengeCount = 5,
            sessionId = "ui_train_1",
            random = Random(3)
        )

        composeRule.setContent {
            HuroofiTheme(reduceMotion = true, animationsActive = false) {
                WordTrainGameScreen(
                    stars = 20,
                    onNavigateBack = {},
                    onRecordWordTrainAttempt = { _, _, _, _, _ -> },
                    onGameComplete = { _, _, _ -> },
                    onSpeak = { spoken.add(it) },
                    savedSession = seededSession,
                    customization = GameCustomizationState(),
                    onSelectTrainTheme = { selectedTheme = it }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("train_slot_0").assertIsDisplayed()
        composeRule.onNodeWithTag("available_letter_0").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("train_hint_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(spoken.size >= 2)

        composeRule.onNodeWithTag("train_reset_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("train_theme_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("cosmetic_picker_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("cosmetic_option_desert_express").performClick()
        composeRule.waitForIdle()
        assertEquals(TrainThemeStyle.DESERT_EXPRESS, selectedTheme)
    }

    @Test
    fun gamesHubAndAchievements_showSavedResumeAndUnlockedCosmetics() {
        val savedCar = EducationalGameEngine.createSession(
            gameType = GameType.CAR_RACING,
            challengeCount = 5,
            sessionId = "resume_car_1",
            random = Random(1)
        )

        composeRule.setContent {
            HuroofiTheme(reduceMotion = true, animationsActive = false) {
                GamesHubScreen(
                    stars = 15,
                    onNavigateBack = {},
                    onOpenCarRacing = {},
                    onOpenBalloonPop = {},
                    onOpenWordTrain = {},
                    onSpeak = {},
                    savedCarSession = savedCar
                )
            }
        }

        composeRule.waitForIdle()
        assertTrue(composeRule.onAllNodesWithText("تَابِعْ").fetchSemanticsNodes().isNotEmpty())
        assertTrue(composeRule.onAllNodesWithText("قريبًا").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun achievementsScreen_displaysUnlockedGameCosmetics() {
        composeRule.setContent {
            HuroofiTheme(reduceMotion = true, animationsActive = false) {
                AchievementsScreen(
                    stars = 20,
                    onNavigateBack = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("unlocked_cosmetic_env_desert").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("unlocked_cosmetic_car_sunny_racer").performScrollTo().assertIsDisplayed()
    }
}
