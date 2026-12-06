package com.example

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import com.example.analytics.AudioDiagnosticsInfo
import com.example.analytics.ParentsDashboardSnapshot
import com.example.audio.ActiveAudioState
import com.example.audio.AudioAvailabilityStatus
import com.example.audio.AudioCatalog
import com.example.audio.AudioCategory
import com.example.audio.AudioPlaybackTier
import com.example.audio.AudioPreferencesRepository
import com.example.audio.AudioRecordingSource
import com.example.audio.AudioSettingsState
import com.example.audio.EducationalAudioEngine
import com.example.audio.LinguisticReviewStatus
import com.example.audio.LocalVoiceRecorder
import com.example.audio.SoundEffectType
import com.example.audio.TtsArabicStatus
import com.example.data.local.KidProfileEntity
import com.example.data.model.ArabicCurriculum
import com.example.engine.ParentAnalytics
import com.example.localization.ParentSupportedLanguage
import com.example.reading.ArabicReadingEngine
import com.example.reading.ReadingCastleProgressState
import com.example.reading.ReadingRoomId
import com.example.story.ArabicStoryCatalog
import com.example.story.StoryReadingMode
import com.example.ui.screens.ParentsCornerScreen
import com.example.ui.screens.PhoneticDiscriminationScreen
import com.example.ui.screens.reading.ReadingCastleHostScreen
import com.example.ui.screens.stories.StoryReaderScreen
import com.example.ui.theme.HuroofiTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.Locale
import java.util.concurrent.atomic.AtomicInteger

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Phase10BAudioSystemTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun localizedContext(base: Context, lang: ParentSupportedLanguage): Context {
        val locale = Locale.forLanguageTag(lang.tag)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        return base.createConfigurationContext(config)
    }

    @Test
    fun audioCatalog_zeroDuplicates_fullStoryWordCoverage_andProductionManifestSchema() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val clips = AudioCatalog.allClips

        assertEquals(clips.size, clips.map { it.id }.distinct().size)
        assertEquals(clips.size, clips.map { it.rawResourceName }.distinct().size)

        // Ensure zero duplicate (arabicScriptWithTashkeel, category, channel) triples across the catalog
        val semanticTriples = clips.map { Triple(it.arabicScriptWithTashkeel, it.category, it.channel) }
        val dupTriples = clips.groupBy { Triple(it.arabicScriptWithTashkeel, it.category, it.channel) }
            .filter { it.value.size > 1 }
            .map { (k, v) -> "$k -> ${v.map { it.id }}" }
        assertEquals(
            "Duplicate (arabicScriptWithTashkeel, category, channel) detected: $dupTriples",
            clips.size,
            semanticTriples.distinct().size
        )

        // Every story tappable word resolves to a real catalog clip ID (zero unknown fallbacks)
        val allTappableWords = ArabicStoryCatalog.allStories.flatMap { s -> s.pages.flatMap { it.tappableWords } }
        assertTrue(allTappableWords.isNotEmpty())
        allTappableWords.forEach { word ->
            val resolvedId = AudioCatalog.resolveWordClipId(word)
            assertTrue("Unmapped story tappable word '$word' -> $resolvedId", resolvedId != "story_word_unknown")
            assertNotNull("Missing AudioClipSpec for '$resolvedId'", AudioCatalog.getClip(resolvedId))
        }

        // Honest inventory (Phase 10B.3): 1269 Google Cloud TTS speech clips + 24 P3 original SFX & ambient music.
        // Only the 10 owner-listened clips count as reviewed; 1259 bulk-approved clips stay unreviewed.
        val inventory = AudioCatalog.getAssetInventory(context)
        assertEquals(1269, inventory.speechClips)
        assertEquals(1269, inventory.bundledSpeechClips)
        assertEquals(10, inventory.reviewedSpeechClips)
        assertEquals(1259, inventory.unreviewedBundledClips)
        assertEquals(100, inventory.speechCoveragePercent)
        assertEquals(24, inventory.syntheticSfxAndMusicClips)
        assertEquals(1293, inventory.bundledClips)
        assertEquals(0, inventory.missingSpeechClips)
        assertEquals(0, inventory.missingCriticalP0Clips)
        assertEquals(1269, inventory.googleCloudGeneratedClips)
        assertEquals(0, inventory.humanStudioClips)
        assertTrue(inventory.totalBundledSizeBytes > 20_000_000L)

        // Verify 14-column production CSV and JSON manifest consistency
        val prodCsv = AudioCatalog.exportProductionManifestCsv(context)
        val prodLines = prodCsv.trim().lines()
        assertEquals(clips.size + 1, prodLines.size)
        assertEquals(
            "audio_id,file_name,arabic_script_tashkeel,category,priority,voice_type,pronunciation_style,reading_speed,availability_status,recording_source,linguistic_review_status,license,duration_ms,file_size_bytes",
            prodLines.first()
        )

        val prodJsonStr = AudioCatalog.exportProductionManifestJson(context)
        val prodJson = JSONObject(prodJsonStr)
        assertEquals(1, prodJson.getInt("schema_version"))
        assertEquals("com.aistudio.huroofi.kidapp", prodJson.getString("app_id"))
        assertEquals(inventory.totalClips, prodJson.getInt("total_clips"))
        assertEquals(1269, prodJson.getInt("bundled_speech_clips"))
        assertEquals(10, prodJson.getInt("reviewed_speech_clips"))
        assertEquals(1259, prodJson.getInt("unreviewed_bundled_clips"))
        assertEquals(0, prodJson.getInt("missing_speech_clips"))
        assertEquals(24, prodJson.getInt("synthetic_sfx_and_music_clips"))
        assertFalse(prodCsv.contains("MISSING_STUDIO_ASSET"))
        assertFalse(prodCsv.contains("HUMAN_STUDIO"))
        assertEquals(inventory.totalClips, prodJson.getJSONArray("clips").length())

        val rootDir = generateSequence(File(".").canonicalFile) { it.parentFile }
            .firstOrNull { File(it, "settings.gradle.kts").exists() }
        if (rootDir != null) {
            val csvFile = File(rootDir, "audio_production/huroofi_audio_manifest.csv")
            val jsonFile = File(rootDir, "audio_production/huroofi_audio_manifest.json")
            assertTrue("Missing audio_production/huroofi_audio_manifest.csv", csvFile.exists())
            assertTrue("Missing audio_production/huroofi_audio_manifest.json", jsonFile.exists())
            assertEquals(
                prodCsv.replace("\r\n", "\n").trimEnd(),
                csvFile.readText(Charsets.UTF_8).replace("\r\n", "\n").trimEnd()
            )
            assertEquals(
                prodJsonStr.trimEnd(),
                jsonFile.readText(Charsets.UTF_8).trimEnd()
            )
        }
    }

    @Test
    fun p3SfxAndAmbientLoop_existInResRaw_andMatchAssetMetadata() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val metadata = AudioCatalog.loadBundledAssetMetadata(context)
        assertEquals(1293, metadata.size)
        assertEquals(24, metadata.values.count { it.recordingSource == AudioRecordingSource.SYNTHESIZED_ORIGINAL_SFX })

        val p3Ids = SoundEffectType.values().map { AudioCatalog.rawNameForSfx(it) } +
            AudioCatalog.AMBIENT_MUSIC_CLIP_ID
        assertEquals(24, p3Ids.size)

        p3Ids.forEach { clipId ->
            val rawId = AudioCatalog.resolveRawResourceId(context, clipId)
            assertTrue("Missing res/raw resource for $clipId", rawId != 0)
            val bytes = context.resources.openRawResource(rawId).use { it.readBytes() }
            assertTrue("Empty audio stream for $clipId", bytes.size > 500)
            // Ogg container magic header "OggS"
            assertEquals('O'.code.toByte(), bytes[0])
            assertEquals('g'.code.toByte(), bytes[1])
            assertEquals('g'.code.toByte(), bytes[2])
            assertEquals('S'.code.toByte(), bytes[3])

            assertEquals(AudioAvailabilityStatus.SYNTHESIZED_SFX, AudioCatalog.getClipAvailability(context, clipId))
            val meta = metadata[clipId]
            assertNotNull("Missing metadata entry for $clipId", meta)
            assertEquals(AudioRecordingSource.SYNTHESIZED_ORIGINAL_SFX, meta!!.recordingSource)
            assertEquals(LinguisticReviewStatus.NOT_APPLICABLE_SFX, meta.linguisticReviewStatus)
            assertEquals(bytes.size.toLong(), meta.fileSizeBytes)
        }

        // Phase 10B.3: every one of the 1269 speech clips is a real, valid, bundled Ogg file matching metadata
        val speechClips = AudioCatalog.allClips.filter { it.isSpeechAsset }
        assertEquals(1269, speechClips.size)
        speechClips.forEach { clip ->
            val rawId = AudioCatalog.resolveRawResourceId(context, clip.rawResourceName)
            assertTrue("Missing res/raw speech resource for ${clip.id}", rawId != 0)
            val bytes = context.resources.openRawResource(rawId).use { it.readBytes() }
            assertTrue("Suspiciously small speech clip ${clip.id}", bytes.size > 2_000)
            assertEquals('O'.code.toByte(), bytes[0])
            assertEquals('g'.code.toByte(), bytes[1])
            assertEquals('g'.code.toByte(), bytes[2])
            assertEquals('S'.code.toByte(), bytes[3])
            val meta = metadata[clip.id]
            assertNotNull("Missing metadata entry for ${clip.id}", meta)
            assertTrue(meta!!.recordingSource.isGoogleCloudGenerated)
            assertEquals("ar-XA-Chirp3-HD-Sulafat", meta.voiceName)
            assertEquals("${clip.rawResourceName}.ogg", meta.fileName)
            assertEquals(bytes.size.toLong(), meta.fileSizeBytes)
            assertTrue("Implausible duration for ${clip.id}", meta.durationMs in 300L..60_000L)
            assertTrue(
                AudioCatalog.getClipAvailability(context, clip.id) in
                    setOf(AudioAvailabilityStatus.BUNDLED_REVIEWED, AudioAvailabilityStatus.BUNDLED_UNREVIEWED)
            )
        }
    }

    @Test
    fun educationalAudioEngine_resolvesPlaybackTiers_supportsPauseResume_andStopsOnBackground() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        assertEquals(
            AudioPlaybackTier.BUNDLED_REVIEWED,
            AudioCatalog.resolvePlaybackTier(context, AudioCatalog.AMBIENT_MUSIC_CLIP_ID, TtsArabicStatus.MISSING_LANGUAGE_DATA)
        )
        // Bundled speech clip is preferred over TTS and plays offline even without Arabic TTS data
        assertEquals(
            AudioPlaybackTier.BUNDLED_UNREVIEWED,
            AudioCatalog.resolvePlaybackTier(context, "letter_alif_name", TtsArabicStatus.READY_OFFLINE)
        )
        assertEquals(
            AudioPlaybackTier.BUNDLED_UNREVIEWED,
            AudioCatalog.resolvePlaybackTier(context, "letter_alif_name", TtsArabicStatus.MISSING_LANGUAGE_DATA)
        )
        // Fallback chain still honest for a clip with no bundled file
        assertEquals(
            AudioPlaybackTier.LOCAL_OFFLINE_TTS,
            AudioCatalog.resolvePlaybackTier(context, "phase10b3_nonexistent_clip", TtsArabicStatus.READY_OFFLINE)
        )
        assertEquals(
            AudioPlaybackTier.UNAVAILABLE,
            AudioCatalog.resolvePlaybackTier(context, "phase10b3_nonexistent_clip", TtsArabicStatus.MISSING_LANGUAGE_DATA)
        )

        val engine = EducationalAudioEngine(context, enableTts = false, enableAudioHardware = false)
        try {
            engine.playClip("letter_alif_name")
            val started = runBlocking {
                withTimeout(5_000L) {
                    engine.activeState.first { it.isPlayingInstruction && it.currentClipId == "letter_alif_name" }
                }
            }
            assertTrue(started.isPlayingInstruction)
            assertFalse(started.isPaused)
            assertEquals(AudioPlaybackTier.BUNDLED_UNREVIEWED, started.playbackTier)
            assertFalse(started.usedTtsFallback)

            engine.pauseInstructionalAudio()
            assertFalse(engine.activeState.value.isPlayingInstruction)
            assertTrue(engine.activeState.value.isPaused)
            assertEquals("letter_alif_name", engine.activeState.value.currentClipId)

            engine.resumeInstructionalAudio()
            val resumed = runBlocking {
                withTimeout(5_000L) {
                    engine.activeState.first { it.isPlayingInstruction && !it.isPaused && it.currentClipId == "letter_alif_name" }
                }
            }
            assertTrue(resumed.isPlayingInstruction)
            assertFalse(resumed.isPaused)
            assertEquals("letter_alif_name", resumed.currentClipId)

            engine.onAppBackgrounded()
            assertFalse(engine.activeState.value.isPlayingInstruction)
            assertFalse(engine.activeState.value.isPaused)
            assertEquals(null, engine.activeState.value.currentClipId)
        } finally {
            engine.release()
        }
    }

    @Test
    fun sensitivePhoneticContrasts_blockTtsOnlyScoringUntilReviewedStudioSpeechExists() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // Standard listening check allows offline TTS
        assertTrue(
            ArabicReadingEngine.canScoreListeningExercise(
                context = context,
                clipId = "letter_alif_name",
                ttsStatus = TtsArabicStatus.READY_OFFLINE,
                requireReviewedSpeech = false
            )
        )
        // Sensitive phonetic contrast strictly requires BUNDLED_REVIEWED + APPROVED speech:
        // a bulk owner-approved clip (never individually listened to) must NOT unlock scoring
        assertFalse(
            ArabicReadingEngine.canScoreListeningExercise(
                context = context,
                clipId = "letter_baa_kasra",
                ttsStatus = TtsArabicStatus.READY_OFFLINE,
                requireReviewedSpeech = true
            )
        )
        // ...while a clip the owner actually listened to and approved does pass the gate
        assertTrue(
            ArabicReadingEngine.canScoreListeningExercise(
                context = context,
                clipId = "letter_baa_fatha",
                ttsStatus = TtsArabicStatus.READY_OFFLINE,
                requireReviewedSpeech = true
            )
        )

        val readingOutcomes = AtomicInteger(0)
        composeRule.setContent {
            HuroofiTheme(reduceMotion = true, animationsActive = false) {
                ReadingCastleHostScreen(
                    stars = 10,
                    initialRoomId = ReadingRoomId.HARAKAT_ROOM,
                    lettersProgress = emptyList(),
                    skillProgress = emptyList(),
                    readingProgress = ReadingCastleProgressState(),
                    ttsArabicStatus = TtsArabicStatus.READY_OFFLINE,
                    onNavigateBack = {},
                    onNavigateHome = {},
                    onPlayClip = { _, _ -> },
                    onSpeakText = {},
                    onStopAudio = {},
                    onSaveRoomSession = { _, _, _ -> },
                    onRecordOutcome = { _, _, _, _, _, _, _, _, _, _, _ ->
                        readingOutcomes.incrementAndGet()
                    }
                )
            }
        }
        composeRule.waitForIdle()

        // Harakat Room LISTEN_MATCH stays un-scored even when TTS is READY_OFFLINE (free practice only)
        composeRule.onNodeWithTag("harakat_room_mode_LISTEN_MATCH").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("harakat_option_fatha").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(0, readingOutcomes.get())

        // Madd Room HEAR_AND_COMPARE also stays un-scored without reviewed speech
        composeRule.onNodeWithTag("reading_room_back").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("reading_room_madd_room").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("madd_room_mode_HEAR_AND_COMPARE").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("madd_compare_long").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(0, readingOutcomes.get())
    }

    @Test
    fun phoneticDiscriminationScreen_confusablePairBlocksScoringWhenNoReviewedSpeech() {
        val scoredCount = AtomicInteger(0)
        val bundleIdx0 = AudioCatalog.getLetterBundle(ArabicCurriculum.letters[0].char)!!
        val word1Round1 = ArabicCurriculum.letters[3].let { AudioCatalog.getLetterBundle(it.char)!! }

        composeRule.setContent {
            HuroofiTheme {
                PhoneticDiscriminationScreen(
                    initialLetterIndex = 0,
                    stars = 0,
                    ttsArabicStatus = TtsArabicStatus.READY_OFFLINE,
                    onNavigateBack = {},
                    onRecordAttempt = { _, _, _, _, _, _, _ -> scoredCount.incrementAndGet() }
                )
            }
        }
        composeRule.waitForIdle()

        // Round 0 (HEAR_LETTER_PICK_LETTER) scores with READY_OFFLINE TTS
        composeRule.onNodeWithText(ArabicCurriculum.letters[0].char).performClick()
        composeRule.waitForIdle()
        assertEquals(1, scoredCount.get())
        composeRule.onNodeWithTag("phonetic_next_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Round 1 (HEAR_WORD_PICK_IMAGE) scores with READY_OFFLINE TTS
        composeRule.onNodeWithContentDescription(word1Round1.word1).performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(2, scoredCount.get())
        composeRule.onNodeWithTag("phonetic_next_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Round 2 (CONFUSABLE_PAIR) MUST display warning banner and MUST NOT score with TTS-only
        composeRule.onNodeWithTag("phonetic_tts_warning_banner").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("phonetic_choice_0").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(2, scoredCount.get())
        assertTrue(bundleIdx0.letterChar.isNotEmpty())
    }

    @Test
    fun storyReaderScreen_guidedAndIndependentDoNotAutoPlay_andWordChipsRouteToCatalogClipIds() {
        val story = ArabicStoryCatalog.allStories.first()
        val firstWord = story.pages.first().tappableWords.first()
        val expectedWordClipId = AudioCatalog.resolveWordClipId(firstWord)

        val playedClipIds = mutableListOf<String>()
        val tappedHints = mutableListOf<Boolean>()
        val pauseClicked = AtomicInteger(0)
        val resumeClicked = AtomicInteger(0)
        val audioState = mutableStateOf(
            ActiveAudioState(
                currentClipId = story.pages.first().audioClipId,
                isPlayingInstruction = true,
                isPaused = false
            )
        )

        composeRule.setContent {
            HuroofiTheme(reduceMotion = true, animationsActive = false) {
                StoryReaderScreen(
                    story = story,
                    initialPageIndex = 0,
                    initialReadingMode = StoryReadingMode.READ_WITH_ME,
                    isFavorite = false,
                    stars = 5,
                    ttsArabicStatus = TtsArabicStatus.READY_OFFLINE,
                    canReturnToLibrary = false,
                    onBackToLibrary = {},
                    onNavigateBack = {},
                    onToggleFavorite = {},
                    onReadingModeChanged = { _, _ -> },
                    onPageChanged = { _, _ -> },
                    onWordTapped = { _, _, countsAsHint -> tappedHints.add(countsAsHint) },
                    onPlayClip = { clipId, _ -> playedClipIds.add(clipId) },
                    onSpeakText = {},
                    onStopAudio = {},
                    onRecordQuestionAttempt = { _, _, _, _, _, _, _, _, _, _ -> },
                    onCompleteStory = { _, _, _, _, _ -> },
                    activeAudioState = audioState.value,
                    onPauseAudio = {
                        pauseClicked.incrementAndGet()
                        audioState.value = audioState.value.copy(isPlayingInstruction = false, isPaused = true)
                    },
                    onResumeAudio = {
                        resumeClicked.incrementAndGet()
                        audioState.value = audioState.value.copy(isPlayingInstruction = true, isPaused = false)
                    }
                )
            }
        }
        composeRule.waitForIdle()

        // READ_WITH_ME must NOT auto-play full page audio on open
        assertFalse(story.pages.first().audioClipId in playedClipIds)

        // Word tap must resolve through AudioCatalog.resolveWordClipId(...) with countsAsHint = false
        composeRule.onNodeWithTag("story_word_chip_0").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(expectedWordClipId in playedClipIds)
        assertEquals(listOf(false), tappedHints)

        // Pause/Resume control toggles cleanly alongside story_replay_audio
        composeRule.onNodeWithTag("story_replay_audio").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("story_pause_resume_audio").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(1, pauseClicked.get())
        composeRule.onNodeWithTag("story_pause_resume_audio").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(1, resumeClicked.get())

        // Switching to READ_MYSELF sets countsAsHint = true on word tap
        composeRule.onNodeWithTag("story_mode_read_myself").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("story_word_chip_0").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(listOf(false, true), tappedHints)
    }

    @Test
    fun localVoiceRecorder_andMultiProfileAudioSettings_enforceConsentAndProfileIsolation() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val recorder = LocalVoiceRecorder(context)
        try {
            assertFalse(recorder.startRecordingIfApproved(parentApproved = false))
            assertFalse(recorder.hasRecording.value)
        } finally {
            recorder.dispose()
        }

        val tempFile = File.createTempFile("huroofi_phase10b_audio_iso_", ".preferences_pb")
        tempFile.deleteOnExit()
        val ds = PreferenceDataStoreFactory.create(produceFile = { tempFile })
        val repo = AudioPreferencesRepository.createForTesting(ds)

        repo.setMicRecordingParentApproved(true, profileId = "child_a")
        repo.setGentleSoundMode(true, profileId = "child_a")

        val stateA = repo.settingsFlowForProfile("child_a").first()
        val stateB = repo.settingsFlowForProfile("child_b").first()
        assertTrue(stateA.micRecordingParentApproved)
        assertTrue(stateA.gentleSoundMode)
        assertFalse(stateB.micRecordingParentApproved)
        assertFalse(stateB.gentleSoundMode)
    }

    @Test
    fun parentsAudioStatusCard_displaysHonestInventoryAndLocalizesAcrossAllEightLanguages() {
        val baseContext = ApplicationProvider.getApplicationContext<Context>()
        val inv = AudioCatalog.getAssetInventory(baseContext)

        val keys = listOf(
            R.string.parent_audio_inventory,
            R.string.parent_audio_speech_coverage,
            R.string.parent_audio_review_breakdown,
            R.string.parent_audio_p0_storage_detail,
            R.string.parent_audio_mic_status_enabled,
            R.string.parent_audio_mic_status_locked
        )
        val localizedLabels = ParentSupportedLanguage.values().map { lang ->
            val ctx = localizedContext(baseContext, lang)
            keys.forEach { key ->
                assertTrue("Blank string for $key in ${lang.tag}", ctx.getString(key).isNotBlank())
            }
            ctx.getString(R.string.parent_audio_speech_coverage, 0, inv.speechClips, 0)
        }
        assertTrue(localizedLabels.distinct().size >= 7)

        val snapshot = ParentsDashboardSnapshot(
            profile = KidProfileEntity(name = "سَلْمَى", completedOnboarding = true),
            audioDiagnostics = AudioDiagnosticsInfo(
                inventory = inv,
                ttsArabicStatus = TtsArabicStatus.READY_OFFLINE
            )
        )
        composeRule.setContent {
            HuroofiTheme {
                ParentsCornerScreen(
                    profile = snapshot.profile,
                    lettersProgress = emptyList(),
                    analytics = ParentAnalytics(),
                    soundEnabled = true,
                    onToggleSound = {},
                    onNavigateBack = {},
                    audioSettings = AudioSettingsState(micRecordingParentApproved = false),
                    dashboardSnapshot = snapshot
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("parent_audio_speech_coverage_text")
            .performScrollTo()
            .assertIsDisplayed()
    }
}
