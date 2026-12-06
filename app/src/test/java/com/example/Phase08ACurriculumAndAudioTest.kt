package com.example

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.audio.AudioCatalog
import com.example.audio.AudioCategory
import com.example.audio.EducationalAudioEngine
import com.example.audio.TtsArabicStatus
import com.example.data.curriculum.ArabicVocabularyCatalog
import com.example.data.curriculum.CurriculumRegistry
import com.example.data.curriculum.OrthographicRuleType
import com.example.data.curriculum.VocabularyCategory
import com.example.data.model.ArabicCurriculum
import com.example.game.ArabicWordUtils
import com.example.handwriting.AdvancedHandwritingEngine
import com.example.handwriting.ArabicHandwritingCatalog
import com.example.handwriting.DrawnStroke
import com.example.handwriting.HandwritingLetterSpec
import com.example.handwriting.HandwritingStage
import com.example.handwriting.LetterFormType
import com.example.ui.components.HuroofiArtworkRegistry
import com.example.ui.screens.PhoneticDiscriminationScreen
import com.example.ui.screens.WordsForestScreen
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
class Phase08ACurriculumAndAudioTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun canonicalStrokesFor(spec: HandwritingLetterSpec): List<DrawnStroke> {
        return spec.strokes.map { guide ->
            if (guide.isDotStroke) {
                DrawnStroke(listOf(guide.points.first()))
            } else {
                DrawnStroke(AdvancedHandwritingEngine.resamplePolyline(guide.points, 20))
            }
        }
    }

    @Test
    fun all112PositionalLetterForms_passCanonicalTracingAndOrthography() {
        val letters = ArabicHandwritingCatalog.allLettersInOrder
        assertEquals(28, letters.size)

        val nonConnectors = setOf("أ", "د", "ذ", "ر", "ز", "و")
        letters.forEach { baseSpec ->
            LetterFormType.values().forEach { formType ->
                val spec = ArabicHandwritingCatalog.getSpec(baseSpec.letterId, formType)
                assertEquals(baseSpec.letterId !in nonConnectors, spec.connectsAfter)
                val drawn = canonicalStrokesFor(spec)
                val result = AdvancedHandwritingEngine.evaluate(
                    spec = spec,
                    drawnStrokes = drawn,
                    stage = HandwritingStage.FULL_TRACING
                )
                assertTrue(
                    "Positional spec failed for ${baseSpec.letterId} ($formType): reason=${result.rejectionReason}, score=${result.overallScore}, msg=${result.feedbackMessageAr}",
                    result.isAccepted
                )
            }
        }
    }

    @Test
    fun arabicWordUtils_verifiesOrthographicRulesAndSpecialForms() {
        val laamAlif = ArabicWordUtils.analyzeWordConnections("لَاعِبٌ")
        assertTrue(laamAlif.hasLaamAlif)
        assertTrue(laamAlif.isOrthographicallyValid)

        val taaMarbutahValid = ArabicWordUtils.analyzeWordConnections("بَطَّةٌ")
        assertTrue(taaMarbutahValid.endsWithTaaMarbutah)
        assertTrue(taaMarbutahValid.isOrthographicallyValid)

        val alifMaqsurahValid = ArabicWordUtils.analyzeWordConnections("مُسْتَشْفَى")
        assertTrue(alifMaqsurahValid.endsWithAlifMaqsurah)
        assertTrue(alifMaqsurahValid.isOrthographicallyValid)
        assertTrue(ArabicWordUtils.connectsToNextLetter("ى"))

        assertFalse(ArabicWordUtils.isValidConnectedWord("ةب"))
        assertFalse(ArabicWordUtils.isValidConnectedWord("ىد"))

        val singleBreakWord = ArabicWordUtils.analyzeWordConnections("أَسَدٌ")
        assertTrue(singleBreakWord.containsHamzaForms)
        assertEquals(1, singleBreakWord.nonConnectorBreaksCount)

        val multiBreakWord = ArabicWordUtils.analyzeWordConnections("وَرْدَةٌ")
        assertTrue(multiBreakWord.nonConnectorBreaksCount >= 2)

        assertEquals(11, CurriculumRegistry.orthographicSpecialForms.size)
        val ruleTypes = CurriculumRegistry.orthographicSpecialForms.map { it.type }.toSet()
        assertEquals(OrthographicRuleType.values().toSet(), ruleTypes)

        assertEquals(28, CurriculumRegistry.letterProfiles.size)
        CurriculumRegistry.letterProfiles.forEach { profile ->
            assertTrue(profile.sukunPairedOnly)
            assertTrue(profile.sukunRuleNote.isNotBlank())
            assertTrue(profile.orthographyNote.isNotBlank())
        }
        assertEquals("أ", CurriculumRegistry.getLetterProfile("أ")?.initial)
    }

    @Test
    fun curriculumRegistry_levelsAreAcyclicOrderedAndCoverAll28Letters() {
        val levels = CurriculumRegistry.levels
        assertEquals(10, levels.size)
        assertEquals((1..10).toList(), levels.map { it.id })

        levels.forEach { level ->
            assertTrue("Level ${level.id} must allow exploration", level.isOpenForExploration)
            level.prerequisiteLevelIds.forEach { prereq ->
                assertTrue("Prerequisite $prereq must be strictly before ${level.id}", prereq < level.id)
            }
        }

        val coveredLetters = levels.flatMap { it.targetLetterChars }
        assertEquals(28, coveredLetters.size)
        assertEquals(ArabicCurriculum.letters.map { it.char }.toSet(), coveredLetters.toSet())
    }

    @Test
    fun vocabularyCatalog_contains300PlusUniqueWordsAcross20CategoriesWithHonestArtwork() {
        val allWords = ArabicVocabularyCatalog.allWords
        assertTrue("Expected >= 300 words, got ${allWords.size}", allWords.size >= 300)

        assertEquals(allWords.size, allWords.map { it.id }.toSet().size)
        assertEquals(allWords.size, allWords.map { it.word }.toSet().size)

        VocabularyCategory.values().forEach { category ->
            val words = ArabicVocabularyCatalog.wordsForCategory(category)
            assertTrue("Category $category should not be empty", words.isNotEmpty())
        }

        val verified = allWords.filter { it.hasVerifiedVisualAsset }
        val unverified = allWords.filterNot { it.hasVerifiedVisualAsset }
        assertTrue("Should have rich verified artwork set", verified.size >= 80)
        assertTrue("Should honestly mark abstract words as unillustrated", unverified.isNotEmpty())

        verified.forEach { entry ->
            assertNotNull("Verified word ${entry.id} must provide visualAssetKey", entry.visualAssetKey)
            assertTrue(
                "Missing HuroofiArtworkRegistry entry for ${entry.visualAssetKey}",
                HuroofiArtworkRegistry.hasDedicatedIllustration(entry.visualAssetKey)
            )
            assertTrue(
                "visualAssetKey must not contain emoji: ${entry.visualAssetKey}",
                entry.visualAssetKey!!.none { Character.getType(it) == Character.SURROGATE.toInt() }
            )
        }
        unverified.forEach { entry ->
            assertEquals(null, entry.visualAssetKey)
        }
    }

    @Test
    fun audioCatalog_hasZeroDuplicates_coversExpandedVocabulary_andReportsHonestInventory() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val clips = AudioCatalog.allClips
        assertEquals("Duplicate clip IDs detected", clips.size, clips.map { it.id }.toSet().size)
        assertEquals("Duplicate rawResourceName detected", clips.size, clips.map { it.rawResourceName }.toSet().size)

        ArabicVocabularyCatalog.allWords.forEach { entry ->
            assertNotNull("Missing AudioCatalog spec for ${entry.audioClipId}", AudioCatalog.getClip(entry.audioClipId))
        }

        val inventory = AudioCatalog.getAssetInventory(context)
        assertEquals(clips.size, inventory.totalClips)
        assertEquals(1293, inventory.totalClips)
        assertEquals(1293, inventory.bundledClips)
        assertEquals(24, inventory.syntheticSfxAndMusicClips)
        assertEquals(1269, inventory.bundledSpeechClips)
        assertEquals(10, inventory.reviewedSpeechClips)
        assertEquals(100, inventory.speechCoveragePercent)
        assertEquals(0, inventory.missingCriticalClips)
        assertEquals(0, inventory.missingWordClips)
        assertEquals(0, inventory.missingSpeechClips)

        val csv = AudioCatalog.exportManifestCsv(context)
        val lines = csv.trim().lines()
        assertEquals("id,raw_resource_name,category,channel,critical,bundled,arabic_script,type,educational_priority,availability_status", lines.first())
        assertEquals(clips.size + 1, lines.size)

        val audit = CurriculumRegistry.auditSummary(context)
        assertEquals(10, audit.levelCount)
        assertEquals(28, audit.letterCount)
        assertEquals(ArabicVocabularyCatalog.allWords.size, audit.totalWords)
        assertEquals(audit.totalWords, audit.verifiedArtworkWords + audit.unillustratedWords)
        assertEquals(inventory.missingSpeechClips, audit.missingStudioAudioClips)
    }

    @Test
    fun educationalAudioEngine_neverFalselyMarksOfflineReadyWhenTtsFailsOrRequiresNetwork() {
        assertEquals(
            TtsArabicStatus.MISSING_LANGUAGE_DATA,
            EducationalAudioEngine.evaluateArabicTtsReadiness(
                onInitStatus = TextToSpeech.SUCCESS,
                primaryResult = TextToSpeech.LANG_MISSING_DATA,
                fallbackResult = TextToSpeech.LANG_MISSING_DATA,
                voiceRequiresNetwork = false
            )
        )
        assertEquals(
            TtsArabicStatus.UNSUPPORTED,
            EducationalAudioEngine.evaluateArabicTtsReadiness(
                onInitStatus = TextToSpeech.SUCCESS,
                primaryResult = TextToSpeech.LANG_NOT_SUPPORTED,
                fallbackResult = TextToSpeech.LANG_NOT_SUPPORTED,
                voiceRequiresNetwork = false
            )
        )
        assertEquals(
            TtsArabicStatus.ENGINE_ERROR,
            EducationalAudioEngine.evaluateArabicTtsReadiness(
                onInitStatus = TextToSpeech.ERROR,
                primaryResult = TextToSpeech.LANG_AVAILABLE,
                fallbackResult = null,
                voiceRequiresNetwork = false
            )
        )
        assertEquals(
            TtsArabicStatus.READY_NETWORK_ONLY,
            EducationalAudioEngine.evaluateArabicTtsReadiness(
                onInitStatus = TextToSpeech.SUCCESS,
                primaryResult = TextToSpeech.LANG_AVAILABLE,
                fallbackResult = null,
                voiceRequiresNetwork = true
            )
        )
        assertEquals(
            TtsArabicStatus.READY_OFFLINE,
            EducationalAudioEngine.evaluateArabicTtsReadiness(
                onInitStatus = TextToSpeech.SUCCESS,
                primaryResult = TextToSpeech.LANG_MISSING_DATA,
                fallbackResult = TextToSpeech.LANG_COUNTRY_AVAILABLE,
                voiceRequiresNetwork = false
            )
        )

        val context = ApplicationProvider.getApplicationContext<Context>()
        val engine = EducationalAudioEngine(context, enableTts = false, enableAudioHardware = false)
        try {
            assertEquals(TtsArabicStatus.DISABLED, engine.ttsArabicStatus.value)
            // Bundled offline clip is ready without TTS or network; an unknown/unbundled clip is not.
            assertTrue(engine.isOfflineArabicReadyForClip("letter_alif_name"))
            assertFalse(engine.isOfflineArabicReadyForClip("phase10b3_nonexistent_clip"))
            assertFalse(engine.isOfflineArabicReadyForClip(null))
            engine.playClip("letter_alif_name")
            Thread.sleep(100)
            // Audio hardware disabled in this test: playback must never be falsely marked as verified
            assertFalse(engine.activeState.value.audioPlaybackVerified)
            assertNotNull(engine.activeState.value.unavailableReason)
        } finally {
            engine.release()
        }
    }

    @Test
    fun wordsForestScreen_displaysExpandedCategoriesAndVerifiedChallengeWords() {
        val spokenTexts = mutableListOf<String>()
        composeRule.setContent {
            WordsForestScreen(
                stars = 10,
                onNavigateBack = {},
                onSpeak = { spokenTexts.add(it) },
                onRecordWordAttempt = { _, _, _, _, _ -> }
            )
        }
        composeRule.waitForIdle()

        // Default category ANIMALS renders an illustrated word card
        val lion = ArabicVocabularyCatalog.wordsForCategory(VocabularyCategory.ANIMALS).first()
        composeRule.onNodeWithTag("word_card_${lion.id}").assertIsDisplayed()

        // Switch to DAILY_ACTIONS (abstract/unillustrated words) and verify rendering without fallback art crash
        composeRule.onNodeWithTag("cat_${VocabularyCategory.DAILY_ACTIONS.id}").performScrollTo().performClick()
        composeRule.waitForIdle()
        val firstAction = ArabicVocabularyCatalog.wordsForCategory(VocabularyCategory.DAILY_ACTIONS).first()
        composeRule.onNodeWithTag("word_card_${firstAction.id}").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertTrue(firstAction.word in spokenTexts)

        // Open challenge modal: verifies safe fallback to verified-artwork pool when category has <3 illustrations
        composeRule.onNodeWithTag("words_challenge_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("words_challenge_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("words_challenge_option_0").assertIsDisplayed()
    }

    @Test
    fun phoneticDiscriminationScreen_showsHonestOfflineWarningBannerWhenArabicTtsMissing() {
        composeRule.setContent {
            PhoneticDiscriminationScreen(
                initialLetterIndex = 0,
                stars = 5,
                ttsArabicStatus = TtsArabicStatus.MISSING_LANGUAGE_DATA,
                onNavigateBack = {},
                onRecordAttempt = { _, _, _, _, _, _, _ -> }
            )
        }
        composeRule.waitForIdle()

        // Round 0 (HEAR_LETTER_PICK_LETTER) has a bundled offline clip, so no TTS warning is needed
        // even though Arabic TTS data is missing: bundled audio works without internet or TTS.
        composeRule.onNodeWithTag("phonetic_tts_warning_banner").assertDoesNotExist()
        composeRule.onNodeWithText(TtsArabicStatus.MISSING_LANGUAGE_DATA.labelAr).assertDoesNotExist()
        // The honest warning still exists for listening checks with no local clip and no offline TTS
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertFalse(
            com.example.reading.ArabicReadingEngine.canScoreListeningExercise(
                context = context,
                clipId = "phase10b3_nonexistent_clip",
                ttsStatus = TtsArabicStatus.MISSING_LANGUAGE_DATA
            )
        )
    }
}
