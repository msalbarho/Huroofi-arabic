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

        // With 0 bundled speech assets currently in res/raw/, inventory accurately reports 0 Google Cloud & 0 Human
        val context = ApplicationProvider.getApplicationContext<Context>()
        val inv = AudioCatalog.getAssetInventory(context)
        assertEquals(0, inv.googleCloudGeneratedClips)
        assertEquals(0, inv.humanStudioClips)
        assertEquals(0, inv.bundledSpeechClips)
        assertEquals(0, inv.speechCoveragePercent)
        assertEquals(24, inv.syntheticSfxAndMusicClips)

        val prodJson = JSONObject(AudioCatalog.exportProductionManifestJson(context))
        assertEquals(0, prodJson.getInt("google_cloud_generated_clips"))
        assertEquals(0, prodJson.getInt("human_studio_clips"))

        // Playback tier chain: P3 bundled SFX -> BUNDLED_REVIEWED; missing speech + offline TTS -> LOCAL_OFFLINE_TTS; missing both -> UNAVAILABLE
        assertEquals(
            AudioPlaybackTier.BUNDLED_REVIEWED,
            AudioCatalog.resolvePlaybackTier(context, AudioCatalog.AMBIENT_MUSIC_CLIP_ID, TtsArabicStatus.MISSING_LANGUAGE_DATA)
        )
        assertEquals(
            AudioPlaybackTier.LOCAL_OFFLINE_TTS,
            AudioCatalog.resolvePlaybackTier(context, "letter_alif_name", TtsArabicStatus.READY_OFFLINE)
        )
        assertEquals(
            AudioPlaybackTier.UNAVAILABLE,
            AudioCatalog.resolvePlaybackTier(context, "letter_alif_name", TtsArabicStatus.MISSING_LANGUAGE_DATA)
        )
        // Sensitive phonetic evaluation still gated when no reviewed studio speech exists
        assertFalse(
            ArabicReadingEngine.canScoreListeningExercise(
                context = context,
                clipId = "letter_baa_fatha",
                ttsStatus = TtsArabicStatus.READY_OFFLINE,
                requireReviewedSpeech = true
            )
        )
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
