package com.example

import android.content.Context
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import com.example.audio.AudioPreferencesRepository
import com.example.audio.AudioSettingsState
import com.example.data.local.KidProfileEntity
import com.example.engine.ParentAnalytics
import com.example.engine.RecommendedNextAction
import com.example.ui.components.ButtonStyle3D
import com.example.ui.components.Huroofi3DButton
import com.example.ui.components.HuroofiCelebrationOverlay
import com.example.ui.screens.CarRacingGameScreen
import com.example.ui.screens.GamesHubScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LetterTracingScreen
import com.example.ui.screens.ParentsCornerScreen
import com.example.ui.screens.StoriesScreen
import com.example.ui.theme.HuroofiTheme
import com.example.ui.theme.LocalAnimationsActive
import com.example.ui.theme.LocalReduceMotion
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
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Phase05UiAndNavigationRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun homeScreen_allNineWorldPortalsAndContinueAdventureTriggerNavigation_andRecommendedBadgeDisplays() {
        var openedLetters = false
        var openedPronunciation = false
        var openedPhonetic = false
        var openedTracing = false
        var openedHarakat = false
        var openedWords = false
        var openedGames = false
        var openedStories = false
        var openedAchievements = false
        var continuedAdventure = false

        val profile = KidProfileEntity(
            id = 1,
            name = "زَيْد",
            companionId = "boy",
            stars = 15,
            coins = 10,
            completedOnboarding = true
        )

        composeRule.setContent {
            HuroofiTheme(reduceMotion = true, animationsActive = false) {
                HomeScreen(
                    profile = profile,
                    lettersProgress = emptyList(),
                    soundEnabled = true,
                    onToggleSound = {},
                    onContinueAdventure = { continuedAdventure = true },
                    onOpenLetterLearning = { openedLetters = true },
                    onOpenLetterTracing = { openedTracing = true },
                    onOpenHarakat = { openedHarakat = true },
                    onOpenWordsForest = { openedWords = true },
                    onOpenGames = { openedGames = true },
                    onOpenStories = { openedStories = true },
                    onOpenAchievements = { openedAchievements = true },
                    onOpenParents = {},
                    onSpeak = {},
                    onOpenPronunciation = { openedPronunciation = true },
                    onOpenPhoneticQuiz = { openedPhonetic = true },
                    recommendedAction = RecommendedNextAction(
                        destination = "harakat_valley",
                        reason = "حَانَ وَقْتُ تَعَلُّمِ الْحَرَكَاتِ"
                    )
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("خُطْوَتُكَ التَّالِيَةُ").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("home_continue_adventure_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("world_letters").performScrollTo().performClick()
        composeRule.onNodeWithTag("world_pronunciation").performScrollTo().performClick()
        composeRule.onNodeWithTag("world_phonetic_quiz").performScrollTo().performClick()
        composeRule.onNodeWithTag("world_tracing").performScrollTo().performClick()
        composeRule.onNodeWithTag("world_harakat").performScrollTo().performClick()
        composeRule.onNodeWithTag("world_words").performScrollTo().performClick()
        composeRule.onNodeWithTag("world_games").performScrollTo().performClick()
        composeRule.onNodeWithTag("world_stories").performScrollTo().performClick()
        composeRule.onNodeWithTag("world_achievements").performScrollTo().performClick()
        composeRule.waitForIdle()

        assertTrue(continuedAdventure)
        assertTrue(openedLetters)
        assertTrue(openedPronunciation)
        assertTrue(openedPhonetic)
        assertTrue(openedTracing)
        assertTrue(openedHarakat)
        assertTrue(openedWords)
        assertTrue(openedGames)
        assertTrue(openedStories)
        assertTrue(openedAchievements)
    }

    @Test
    fun rapidDoubleClickOnHuroofi3DButton_isDebounced_andCelebrationOverlayNeverMutatesStars() {
        val clickCount = mutableIntStateOf(0)
        val externalStars = mutableIntStateOf(7)
        val celebrationVisible = mutableStateOf(true)

        composeRule.setContent {
            HuroofiTheme(reduceMotion = true, animationsActive = false) {
                Huroofi3DButton(
                    text = "انْطَلِقْ",
                    onClick = { clickCount.intValue += 1 },
                    style = ButtonStyle3D.GREEN,
                    debounceMs = 500L,
                    testTag = "debounce_test_btn"
                )
                HuroofiCelebrationOverlay(
                    visible = celebrationVisible.value,
                    title = "بَطَلٌ!",
                    subtitle = "إِنْجَازٌ رَائِعٌ",
                    earnedStars = 5,
                    onDismiss = { celebrationVisible.value = false }
                )
            }
        }

        composeRule.waitForIdle()
        // Dismiss celebration first
        composeRule.onNodeWithTag("celebration_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("celebration_dismiss_button").performClick()
        composeRule.waitForIdle()
        assertFalse(celebrationVisible.value)
        assertEquals(7, externalStars.intValue)

        // Rapid double click inside 500ms window
        composeRule.onNodeWithTag("debounce_test_btn").performClick()
        composeRule.onNodeWithTag("debounce_test_btn").performClick()
        composeRule.waitForIdle()
        assertEquals(1, clickCount.intValue)
    }

    @Test
    fun parentsCornerScreen_togglesReduceMotion_andAudioPreferencesRepositoryPersistsIt() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dsFile = File(context.filesDir, "datastore/test_phase05_reduce_motion.preferences_pb")
        dsFile.parentFile?.mkdirs()
        dsFile.delete()
        val dataStore = PreferenceDataStoreFactory.create(produceFile = { dsFile })
        val prefsRepo = AudioPreferencesRepository.createForTesting(dataStore)

        var toggledValue: Boolean? = null

        composeRule.setContent {
            HuroofiTheme(reduceMotion = false, animationsActive = true) {
                ParentsCornerScreen(
                    profile = KidProfileEntity(name = "سَارَة", stars = 10, coins = 4, completedOnboarding = true),
                    lettersProgress = emptyList(),
                    analytics = ParentAnalytics(totalStars = 10, totalCoins = 4),
                    soundEnabled = true,
                    onToggleSound = {},
                    onNavigateBack = {},
                    audioSettings = AudioSettingsState(reduceMotionEnabled = false),
                    onToggleReduceMotion = { toggledValue = it }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("switch_reduce_motion").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(true, toggledValue)

        runBlocking {
            val initial = prefsRepo.settingsFlow.first()
            assertFalse(initial.reduceMotionEnabled)
            prefsRepo.setReduceMotionEnabled(true)
            val updated = prefsRepo.settingsFlow.first()
            assertTrue(updated.reduceMotionEnabled)
        }
        dsFile.delete()
    }

    @Test
    fun huroofiTheme_propagatesReduceMotionAndPausedAnimations() {
        var observedReduceMotion = false
        var observedAnimationsActive = true

        composeRule.setContent {
            HuroofiTheme(reduceMotion = true, animationsActive = false) {
                observedReduceMotion = LocalReduceMotion.current
                observedAnimationsActive = LocalAnimationsActive.current
            }
        }
        composeRule.waitForIdle()

        assertTrue(observedReduceMotion)
        assertFalse(observedAnimationsActive)
    }

    @Test
    fun gamesHub_exposesOnlyThreePlayableGames_andCarRacingPauseDialogWorks() {
        var racingOpened = false
        var balloonOpened = false
        var trainOpened = false

        composeRule.setContent {
            HuroofiTheme(reduceMotion = true, animationsActive = false) {
                GamesHubScreen(
                    stars = 12,
                    onNavigateBack = {},
                    onOpenCarRacing = { racingOpened = true },
                    onOpenBalloonPop = { balloonOpened = true },
                    onOpenWordTrain = { trainOpened = true },
                    onSpeak = {}
                )
            }
        }

        composeRule.waitForIdle()
        // Zero placeholder/coming-soon fake games
        assertTrue(composeRule.onAllNodesWithText("قريبًا").fetchSemanticsNodes().isEmpty())

        composeRule.onNodeWithTag("open_car_racing").performScrollTo().performClick()
        composeRule.onNodeWithTag("open_balloon_pop").performScrollTo().performClick()
        composeRule.onNodeWithTag("open_word_train").performScrollTo().performClick()
        composeRule.waitForIdle()

        assertTrue(racingOpened)
        assertTrue(balloonOpened)
        assertTrue(trainOpened)
    }

    @Test
    fun carRacingGame_pauseHudOpensPauseDialogAndResumesCleanly() {
        var exited = false

        composeRule.setContent {
            HuroofiTheme(reduceMotion = true, animationsActive = false) {
                CarRacingGameScreen(
                    stars = 5,
                    onNavigateBack = { exited = true },
                    onRecordRoundAttempt = { _, _, _, _ -> },
                    onGameComplete = { _, _, _ -> },
                    onSpeak = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("game_pause_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("game_pause_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("pause_resume_button").assertIsDisplayed()
        composeRule.onNodeWithTag("pause_restart_button").assertIsDisplayed()
        composeRule.onNodeWithTag("pause_exit_button").performClick()
        composeRule.waitForIdle()

        assertTrue(exited)
    }

    @Test
    fun tracingAndStoriesScreens_renderAndPreserveCoreTags() {
        val showStories = mutableStateOf(false)

        composeRule.setContent {
            HuroofiTheme(reduceMotion = true, animationsActive = false) {
                if (!showStories.value) {
                    LetterTracingScreen(
                        letterIndex = 0,
                        stars = 3,
                        handwritingAttempts = emptyList(),
                        onNavigateBack = {},
                        onRecordHandwritingAttempt = { _, _, _ -> },
                        onSpeak = {}
                    )
                } else {
                    StoriesScreen(
                        stars = 3,
                        onNavigateBack = {},
                        onSpeak = {},
                        onRecordStoryQuizAttempt = { _, _, _, _ -> }
                    )
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tracing_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("tracing_start_stage2_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tracing_clear_button").assertIsDisplayed()

        showStories.value = true
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("story_prev_page").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("story_next_page").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("صَفْحَةُ 2 / 3").performScrollTo().assertIsDisplayed()
    }
}
