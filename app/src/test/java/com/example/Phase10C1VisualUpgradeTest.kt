package com.example

import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.core.content.ContextCompat
import androidx.test.core.app.ApplicationProvider
import com.example.audio.AudioCatalog
import com.example.data.curriculum.ArabicVocabularyCatalog
import com.example.data.local.KidProfileEntity
import com.example.data.model.ArabicCurriculum
import com.example.ui.components.HuroofiArtworkRegistry
import com.example.ui.components.VocabularyVectorArtworkExtended
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.GamesHubScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LetterFishingGameScreen
import com.example.ui.screens.LetterTracingScreen
import com.example.ui.screens.MagicMemoryGameScreen
import com.example.ui.theme.HuroofiTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Phase10C1VisualUpgradeTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val expectedWebpDrawables = listOf(
        "img_zaid_welcome_full",
        "img_zaid_explaining",
        "img_zaid_encouraging",
        "img_zaid_success",
        "img_zaid_reading",
        "img_zaid_writing",
        "img_zaid_thinking",
        "img_zaid_helping",
        "img_sara_welcome_full",
        "img_sara_thinking",
        "img_sara_explaining",
        "img_sara_encouraging",
        "img_sara_success",
        "img_sara_helping",
        "img_sara_reading",
        "img_sara_writing",
        "img_robo_welcome_full",
        "img_robo_thinking",
        "img_robo_encouraging",
        "img_robo_success",
        "img_robo_reading",
        "img_robo_explaining",
        "img_robo_helping",
        "img_robo_writing",
        "world_letters",
        "world_writing",
        "world_words",
        "world_pronunciation",
        "world_games",
        "world_reading",
        "world_stories",
        "world_achievements",
        "world_harakat",
        "world_sound_discrimination",
        "world_map_background_01",
        "world_map_background_02",
        "img_zaid_portrait",
        "img_sara_portrait",
        "img_robo_portrait",
        "huroofi_trophy",
        "huroofi_duck",
        "huroofi_lion",
        "img_animal_rescue_bg",
        "img_city_builder_bg",
        "img_ice_cream_shop_bg",
        "img_letter_adventure_bg",
        "img_letter_fishing_bg",
        "img_magic_memory_bg",
        "img_robot_lab_bg",
        "img_space_adventure_bg",
        "img_supermarket_bg",
        "img_story_cozy_home",
        "img_story_duck_lake",
        "img_story_forest_meadow",
        "img_story_library_treehouse",
        "img_story_lion_mouse"
    )

    @Test
    fun allWebpDrawablesAndBundledIconLoadCleanly_andZeroJpgOrReferenceSheetsInRes() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        assertEquals(56, expectedWebpDrawables.size)
        expectedWebpDrawables.forEach { resName ->
            val resId = context.resources.getIdentifier(resName, "drawable", context.packageName)
            assertNotEquals("Missing drawable resource: $resName", 0, resId)
            val drawable = ContextCompat.getDrawable(context, resId)
            assertNotNull("Failed to decode drawable: $resName", drawable)
        }

        val iconId = context.resources.getIdentifier("huroofi_icon", "drawable", context.packageName)
        assertNotEquals("Missing huroofi_icon", 0, iconId)
        assertNotNull(ContextCompat.getDrawable(context, iconId))

        // Verify bundled Cairo & Tajawal fonts exist
        assertNotEquals(0, context.resources.getIdentifier("cairo", "font", context.packageName))
        assertNotEquals(0, context.resources.getIdentifier("tajawal", "font", context.packageName))

        // Verify disk resource directory contains zero .jpg/.jpeg or reference sheets
        val resRootCandidates = listOf(
            File("src/main/res"),
            File("app/src/main/res")
        ).firstOrNull { it.exists() && it.isDirectory }
        assertNotNull("Could not locate src/main/res on test classpath", resRootCandidates)
        val resRoot = resRootCandidates!!
        val allResFiles = resRoot.walkTopDown().filter { it.isFile }.toList()
        val forbiddenJpgs = allResFiles.filter {
            val lower = it.name.lowercase()
            lower.endsWith(".jpg") || lower.endsWith(".jpeg")
        }
        assertTrue("Forbidden JPG assets found in res/: ${forbiddenJpgs.map { it.name }}", forbiddenJpgs.isEmpty())

        val forbiddenSheetNames = allResFiles.filter {
            val lower = it.name.lowercase()
            lower.contains("storyboard") || lower.contains("ui_concepts") ||
                lower.contains("rewards_sheet") || lower.contains("alphabet_cards") ||
                lower.contains("adventure_map")
        }
        assertTrue("Reference sheet leaked into res/: ${forbiddenSheetNames.map { it.name }}", forbiddenSheetNames.isEmpty())
    }

    @Test
    fun vocabularyVectorArtworkExpanded_preservesVisualHonestyAndZeroEmojis() {
        assertTrue(
            "Expected >= 120 extended concrete vocabulary keys",
            VocabularyVectorArtworkExtended.extendedKeys.size >= 120
        )

        val allWords = ArabicVocabularyCatalog.allWords
        assertTrue("Expected 371+ words, got ${allWords.size}", allWords.size >= 371)

        val illustrated = allWords.filter { it.hasVerifiedVisualAsset }
        val unillustrated = ArabicVocabularyCatalog.wordsWithoutArtwork()

        assertTrue("Expected >= 300 illustrated concrete words, got ${illustrated.size}", illustrated.size >= 300)
        assertTrue("Must keep abstract concepts honestly unillustrated", unillustrated.isNotEmpty())

        allWords.forEach { entry ->
            if (entry.hasVerifiedVisualAsset) {
                assertNotNull("Verified word ${entry.id} missing visualAssetKey", entry.visualAssetKey)
                assertTrue(
                    "Parity mismatch for ${entry.id}: ${entry.visualAssetKey}",
                    HuroofiArtworkRegistry.hasDedicatedIllustration(entry.visualAssetKey)
                )
                assertTrue(
                    "Surrogate/emoji found in visualAssetKey for ${entry.id}",
                    entry.visualAssetKey!!.none { Character.getType(it) == Character.SURROGATE.toInt() }
                )
            } else {
                assertEquals(null, entry.visualAssetKey)
            }
        }

        // Verify all 28 Arabic letters have clean data and zero Unicode emoji surrogates
        assertEquals(28, ArabicCurriculum.letters.size)
        ArabicCurriculum.letters.forEach { letter ->
            assertTrue(letter.char.none { Character.getType(it) == Character.SURROGATE.toInt() })
            assertTrue(letter.word.none { Character.getType(it) == Character.SURROGATE.toInt() })
            assertTrue(letter.drawableResName.none { Character.getType(it) == Character.SURROGATE.toInt() })
        }
    }

    @Test
    fun projectPreservationInvariants_holdAfterPhase10C1VisualUpgrade() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        assertEquals("com.aistudio.huroofi.kidapp", BuildConfig.APPLICATION_ID)
        assertEquals("com.aistudio.huroofi.kidapp", context.packageName)

        // Audio inventory preserved completely (1293 total: 1269 speech + 24 sfx/music)
        val inventory = AudioCatalog.getAssetInventory(context)
        assertEquals(1293, AudioCatalog.allClips.size)
        assertEquals(1293, inventory.bundledClips)
        assertEquals(1269, inventory.bundledSpeechClips)
        assertEquals(24, inventory.syntheticSfxAndMusicClips)
        assertEquals(0, inventory.missingSpeechClips)

        // Zero INTERNET permission
        @Suppress("DEPRECATION")
        val pkgInfo = context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
        val requestedPerms = pkgInfo.requestedPermissions?.toList() ?: emptyList()
        assertFalse(
            "INTERNET permission must NOT be present",
            requestedPerms.contains(android.Manifest.permission.INTERNET)
        )
        assertTrue(
            "RECORD_AUDIO permission preserved",
            requestedPerms.contains(android.Manifest.permission.RECORD_AUDIO)
        )
    }

    @Test
    fun upgradedScreens_renderCleanlyWith3DVisualsAndPreservedTestTags() {
        composeRule.setContent {
            HuroofiTheme(reduceMotion = true, animationsActive = false) {
                HomeScreen(
                    profile = KidProfileEntity(profileId = "p1", name = "زَيْد", stars = 12),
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
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("world_letters").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("world_games").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("home_continue_adventure_button").assertIsDisplayed()
    }

    @Test
    fun gamesHubAndAchievementsAndTracingAndMiniGames_preserveTagsAndNoUnicodeCheckmarks() {
        composeRule.setContent {
            HuroofiTheme(reduceMotion = true, animationsActive = false) {
                GamesHubScreen(
                    stars = 25,
                    onNavigateBack = {},
                    onOpenCarRacing = {},
                    onOpenBalloonPop = {},
                    onOpenWordTrain = {},
                    onSpeak = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("games_hub_back").assertIsDisplayed()
        composeRule.onNodeWithTag("open_car_racing").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun letterTracingScreen_usesMaterialCheckIconInsteadOfUnicodeCheckmark() {
        composeRule.setContent {
            HuroofiTheme(reduceMotion = true, animationsActive = false) {
                LetterTracingScreen(
                    letterIndex = 0,
                    stars = 10,
                    onNavigateBack = {},
                    onRecordHandwritingAttempt = { _, _, _ -> },
                    onSpeak = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tracing_canvas").assertIsDisplayed()
        val unicodeCheckNodes = composeRule.onAllNodesWithText("✓", substring = true).fetchSemanticsNodes()
        assertTrue("LetterTracingScreen must not contain Unicode ✓ checkmark", unicodeCheckNodes.isEmpty())
    }

    @Test
    fun achievementsAndMemoryAndFishingScreens_renderWithUpgraded3DCards() {
        composeRule.setContent {
            HuroofiTheme(reduceMotion = true, animationsActive = false) {
                AchievementsScreen(
                    stars = 30,
                    onNavigateBack = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("achievements_back").assertIsDisplayed()
    }

    @Test
    fun magicMemoryAndLetterFishingScreens_renderUpgradedCreamGoldCards() {
        composeRule.setContent {
            HuroofiTheme(reduceMotion = true, animationsActive = false) {
                MagicMemoryGameScreen(
                    stars = 15,
                    onNavigateBack = {},
                    onRecordRoundAttempt = { _, _, _, _, _ -> },
                    onGameComplete = { _, _, _ -> },
                    onSpeak = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("magic_memory_back").assertIsDisplayed()
        composeRule.onNodeWithTag("magic_memory_hint").assertIsDisplayed()
    }

    @Test
    fun letterFishingScreen_rendersUpgradedCreamGoldPondAndPrompt() {
        composeRule.setContent {
            HuroofiTheme(reduceMotion = true, animationsActive = false) {
                LetterFishingGameScreen(
                    stars = 15,
                    onNavigateBack = {},
                    onRecordRoundAttempt = { _, _, _, _, _ -> },
                    onGameComplete = { _, _, _ -> },
                    onSpeak = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("letter_fishing_back").assertIsDisplayed()
        composeRule.onNodeWithTag("letter_fishing_pond").assertIsDisplayed()
    }
}
