package com.example

import android.content.Context
import android.content.res.Configuration
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.analytics.AudioDiagnosticsInfo
import com.example.analytics.ParentsDashboardSnapshot
import com.example.audio.AudioAvailabilityStatus
import com.example.audio.AudioCatalog
import com.example.audio.AudioPlaybackTier
import com.example.audio.AudioRecordingSource
import com.example.audio.AudioSettingsState
import com.example.audio.BundledAssetMetadataEntry
import com.example.audio.LinguisticReviewStatus
import com.example.audio.TtsArabicStatus
import com.example.data.local.KidProfileEntity
import com.example.engine.ParentAnalytics
import com.example.localization.ParentSupportedLanguage
import com.example.reading.ArabicReadingEngine
import com.example.ui.screens.ParentsCornerScreen
import com.example.ui.theme.HuroofiTheme
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Phase10B1GoogleTtsPipelineTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun findRepoRoot(): File? =
        generateSequence(File(".").canonicalFile) { it.parentFile }
            .firstOrNull { File(it, "settings.gradle.kts").exists() }

    private fun localizedContext(base: Context, lang: ParentSupportedLanguage): Context {
        val locale = Locale.forLanguageTag(lang.tag)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        return base.createConfigurationContext(config)
    }

    @Test
    fun androidApp_remainsStrictlyOffline_noInternetPermission_noCloudSdk_noSecrets() {
        val rootDir = findRepoRoot() ?: return
        val manifestText = File(rootDir, "app/src/main/AndroidManifest.xml").readText(Charsets.UTF_8)
        assertFalse(
            "AndroidManifest must NOT request INTERNET permission",
            manifestText.contains("android.permission.INTERNET")
        )

        val buildGradle = File(rootDir, "app/build.gradle.kts").readText(Charsets.UTF_8)
        assertFalse(
            "Android app dependencies must NOT include Google Cloud TTS SDK",
            buildGradle.contains("google-cloud-texttospeech") || buildGradle.contains("texttospeech")
        )

        val srcDir = File(rootDir, "app/src/main")
        val forbiddenTokens = listOf(
            "GOOGLE_APPLICATION_CREDENTIALS",
            "-----BEGIN PRIVATE KEY-----",
            "type\": \"service_account\"",
            "texttospeech.googleapis.com"
        )
        srcDir.walkTopDown()
            .filter { it.isFile && (it.extension == "kt" || it.extension == "xml" || it.extension == "json") }
            .forEach { file ->
                val txt = file.readText(Charsets.UTF_8)
                forbiddenTokens.forEach { tok ->
                    assertFalse(
                        "Forbidden credential/cloud token '$tok' found in ${file.path}",
                        txt.contains(tok)
                    )
                }
            }
    }

    @Test
    fun googleCloudProvenanceModels_neverClaimHumanStudio_andRespectPlaybackPriority() {
        val gcloudUnreviewed = AudioRecordingSource.fromCode("GOOGLE_CLOUD_TTS_UNREVIEWED")
        val gcloudReviewed = AudioRecordingSource.fromCode("GOOGLE_CLOUD_TTS_REVIEWED")
        val human = AudioRecordingSource.fromCode("HUMAN_STUDIO")

        assertEquals(AudioRecordingSource.GOOGLE_CLOUD_TTS_UNREVIEWED, gcloudUnreviewed)
        assertEquals(AudioRecordingSource.GOOGLE_CLOUD_TTS_REVIEWED, gcloudReviewed)
        assertTrue(gcloudUnreviewed.isGoogleCloudGenerated)
        assertTrue(gcloudReviewed.isGoogleCloudGenerated)
        assertFalse(human.isGoogleCloudGenerated)

        val sampleMeta = BundledAssetMetadataEntry(
            fileName = "letter_alif_name.ogg",
            availabilityStatus = AudioAvailabilityStatus.BUNDLED_UNREVIEWED,
            recordingSource = gcloudUnreviewed,
            linguisticReviewStatus = LinguisticReviewStatus.PENDING,
            license = "Google Cloud TTS",
            durationMs = 950L,
            fileSizeBytes = 12_345L,
            voiceName = "ar-XA-Chirp3-HD-Aoede"
        )
        assertEquals("ar-XA-Chirp3-HD-Aoede", sampleMeta.voiceName)

        // Phase 10B.3: all 1269 speech clips are bundled Google Cloud TTS (Sulafat); none claims human studio
        val context = ApplicationProvider.getApplicationContext<Context>()
        val inv = AudioCatalog.getAssetInventory(context)
        assertEquals(1269, inv.googleCloudGeneratedClips)
        assertEquals(0, inv.humanStudioClips)
        assertEquals(1269, inv.bundledSpeechClips)
        assertEquals(100, inv.speechCoveragePercent)
        assertEquals(24, inv.syntheticSfxAndMusicClips)
        assertEquals(10, inv.reviewedSpeechClips)

        val prodJson = JSONObject(AudioCatalog.exportProductionManifestJson(context))
        assertEquals(1269, prodJson.getInt("google_cloud_generated_clips"))
        assertEquals(0, prodJson.getInt("human_studio_clips"))

        // Playback tier chain: P3 bundled SFX -> BUNDLED_REVIEWED; bundled speech beats TTS and works offline;
        // unknown clip + offline TTS -> LOCAL_OFFLINE_TTS; unknown clip without TTS -> UNAVAILABLE
        assertEquals(
            AudioPlaybackTier.BUNDLED_REVIEWED,
            AudioCatalog.resolvePlaybackTier(context, AudioCatalog.AMBIENT_MUSIC_CLIP_ID, TtsArabicStatus.MISSING_LANGUAGE_DATA)
        )
        assertEquals(
            AudioPlaybackTier.BUNDLED_UNREVIEWED,
            AudioCatalog.resolvePlaybackTier(context, "letter_alif_name", TtsArabicStatus.READY_OFFLINE)
        )
        assertEquals(
            AudioPlaybackTier.BUNDLED_UNREVIEWED,
            AudioCatalog.resolvePlaybackTier(context, "letter_alif_name", TtsArabicStatus.MISSING_LANGUAGE_DATA)
        )
        assertEquals(
            AudioPlaybackTier.BUNDLED_REVIEWED,
            AudioCatalog.resolvePlaybackTier(context, "letter_baa_fatha", TtsArabicStatus.MISSING_LANGUAGE_DATA)
        )
        assertEquals(
            AudioPlaybackTier.LOCAL_OFFLINE_TTS,
            AudioCatalog.resolvePlaybackTier(context, "phase10b3_nonexistent_clip", TtsArabicStatus.READY_OFFLINE)
        )
        assertEquals(
            AudioPlaybackTier.UNAVAILABLE,
            AudioCatalog.resolvePlaybackTier(context, "phase10b3_nonexistent_clip", TtsArabicStatus.MISSING_LANGUAGE_DATA)
        )
        // Human-listened owner approval (letter_baa_fatha) passes the sensitive evaluation gate
        assertTrue(
            ArabicReadingEngine.canScoreListeningExercise(
                context = context,
                clipId = "letter_baa_fatha",
                ttsStatus = TtsArabicStatus.MISSING_LANGUAGE_DATA,
                requireReviewedSpeech = true
            )
        )
        // Sensitive phonetic evaluation is still gated for clips approved only in bulk (never listened to)
        assertFalse(
            ArabicReadingEngine.canScoreListeningExercise(
                context = context,
                clipId = "letter_baa_kasra",
                ttsStatus = TtsArabicStatus.READY_OFFLINE,
                requireReviewedSpeech = true
            )
        )
    }

    @Test
    fun ownerBulkApproval_neverBypassesSensitivePronunciationGate_andProvenanceStaysGoogleCloud() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val raw = context.assets.open("audio_asset_metadata.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
        val clips = JSONObject(raw).getJSONObject("clips")
        val metadata = AudioCatalog.loadBundledAssetMetadata(context)
        var listened = 0
        var bulk = 0
        val ambiguous = mutableSetOf<String>()
        clips.keys().forEach { id ->
            val obj = clips.getJSONObject(id)
            val source = obj.getString("recording_source")
            if (!source.startsWith("GOOGLE_CLOUD_TTS")) {
                assertEquals("SYNTHESIZED_ORIGINAL_SFX", source)
                return@forEach
            }
            assertEquals("ar-XA-Chirp3-HD-Sulafat", obj.getString("voice_name"))
            assertTrue(obj.getBoolean("approved_for_dev_build"))
            assertFalse(metadata.getValue(id).recordingSource == AudioRecordingSource.HUMAN_STUDIO)
            when (obj.getString("owner_approval")) {
                "OWNER_APPROVED_LISTENED" -> {
                    listened += 1
                    assertTrue(obj.getBoolean("human_listened"))
                    assertEquals("GOOGLE_CLOUD_TTS_REVIEWED", source)
                    assertTrue(AudioCatalog.isClipApprovedForEvaluation(context, id))
                }
                "OWNER_APPROVED_BULK" -> {
                    bulk += 1
                    assertFalse(obj.getBoolean("human_listened"))
                    assertEquals("GOOGLE_CLOUD_TTS_UNREVIEWED", source)
                    assertEquals("PENDING", obj.getString("linguistic_review_status"))
                    // Bulk owner approval alone must never unlock sensitive pronunciation scoring
                    assertFalse("Bulk-approved $id passed evaluation gate", AudioCatalog.isClipApprovedForEvaluation(context, id))
                    assertFalse(
                        ArabicReadingEngine.canScoreListeningExercise(
                            context = context,
                            clipId = id,
                            ttsStatus = TtsArabicStatus.READY_OFFLINE,
                            requireReviewedSpeech = true
                        )
                    )
                }
                else -> throw AssertionError("Unknown owner_approval for $id")
            }
            if (obj.optString("future_review_flag") == "ASR_MISMATCH_NEEDS_EAR") ambiguous += id
        }
        assertEquals(10, listened)
        assertEquals(1259, bulk)
        // The 8 ASR-ambiguous clips stay flagged for future listening (kept, not treated as errors)
        assertEquals(
            setOf(
                "story_word_114", "story_word_186", "story_word_195", "story_word_253",
                "vocab_w_brother", "vocab_w_count", "vocab_w_gray", "vocab_w_uncle_p"
            ),
            ambiguous
        )
        ambiguous.forEach { assertTrue(AudioCatalog.isLocalAssetBundled(context, it)) }
    }

    @Test
    fun parentsDashboardAudioCard_rendersSourcesBreakdownAcrossAllEightLanguages() {
        val baseContext = ApplicationProvider.getApplicationContext<Context>()
        val inv = AudioCatalog.getAssetInventory(baseContext)

        val localizedSources = ParentSupportedLanguage.values().map { lang ->
            val ctx = localizedContext(baseContext, lang)
            val txt = ctx.getString(
                R.string.parent_audio_sources_breakdown,
                inv.googleCloudGeneratedClips,
                inv.humanStudioClips,
                inv.missingSpeechClips
            )
            assertTrue("Blank parent_audio_sources_breakdown in ${lang.tag}", txt.isNotBlank())
            txt
        }
        assertTrue(localizedSources.distinct().size >= 7)

        val snapshot = ParentsDashboardSnapshot(
            profile = KidProfileEntity(name = "زَيْد", completedOnboarding = true),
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

        composeRule.onNodeWithTag("parent_audio_sources_breakdown_text")
            .performScrollTo()
            .assertIsDisplayed()
    }
}
