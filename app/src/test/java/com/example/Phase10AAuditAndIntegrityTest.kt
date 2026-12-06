package com.example

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.audio.AudioPreferencesRepository
import com.example.audio.EducationalAudioEngine
import com.example.audio.LocalVoiceRecorder
import com.example.audio.TtsArabicStatus
import com.example.backup.BackupCrypto
import com.example.backup.BackupRestoreFailureInjection
import com.example.backup.BackupScope
import com.example.backup.BackupValidationError
import com.example.backup.DataOperationCoordinator
import com.example.backup.LocalBackupManager
import com.example.backup.RestoreJournalPhase
import com.example.backup.RestoreJournalRecoveryStatus
import com.example.backup.RestoreMode
import com.example.backup.StorageAndResetManager
import com.example.data.curriculum.ArabicVocabularyCatalog
import com.example.data.local.AppDatabase
import com.example.data.local.KidProfileEntity
import com.example.data.repository.LearningRepository
import com.example.engine.ActivityType
import com.example.engine.AttemptInput
import com.example.engine.SkillType
import com.example.game.CarColorStyle
import com.example.game.GamePreferencesRepository
import com.example.localization.ParentSupportedLanguage
import com.example.localization.ProvideParentLocalization
import com.example.localization.createLocalizedContext
import com.example.profile.ChildAgeGroup
import com.example.profile.ChildProfileDraft
import com.example.profile.ParentPinCrypto
import com.example.profile.ParentSecurityRepository
import com.example.profile.PinVerificationResult
import com.example.profile.ScreenTimePreferencesRepository
import com.example.reading.ArabicSentenceCatalog
import com.example.reading.ReadingComprehensionCatalog
import com.example.reading.ReadingPreferencesRepository
import com.example.story.ArabicStoryCatalog
import com.example.story.StoryPreferencesRepository
import com.example.story.StoryQuestionType
import com.example.ui.components.HuroofiArtworkRegistry
import com.example.ui.screens.PhoneticDiscriminationScreen
import com.example.ui.screens.ProfileManagementScreen
import com.example.ui.theme.HuroofiTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.Locale
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Phase10AAuditAndIntegrityTest {

    @get:Rule
    val composeRule = createComposeRule()

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun testContext(): Context = ApplicationProvider.getApplicationContext()

    @After
    fun cleanupRestoreJournalDir() {
        File(testContext().filesDir, LocalBackupManager.JOURNAL_DIR_NAME).deleteRecursively()
    }

    private class TestHarness(
        val db: AppDatabase,
        val dsScope: CoroutineScope,
        val learningRepo: LearningRepository,
        val audioPrefs: AudioPreferencesRepository,
        val gamePrefs: GamePreferencesRepository,
        val readingPrefs: ReadingPreferencesRepository,
        val storyPrefs: StoryPreferencesRepository,
        val screenTimePrefs: ScreenTimePreferencesRepository,
        val parentSecurity: ParentSecurityRepository,
        val voiceRecorder: LocalVoiceRecorder,
        val backupManager: LocalBackupManager,
        val storageManager: StorageAndResetManager
    ) {
        fun close() {
            db.close()
            dsScope.cancel()
        }
    }

    private fun createTempDataStore(scope: CoroutineScope): DataStore<Preferences> {
        val file = File(tempFolder.root, "ds_${UUID.randomUUID()}.preferences_pb")
        return PreferenceDataStoreFactory.create(scope = scope) { file }
    }

    private fun createHarness(context: Context = testContext()): TestHarness {
        val dsScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val learningRepo = LearningRepository.createForTesting(db)
        val audioPrefs = AudioPreferencesRepository.createForTesting(createTempDataStore(dsScope))
        val gamePrefs = GamePreferencesRepository.createForTesting(createTempDataStore(dsScope))
        val readingPrefs = ReadingPreferencesRepository.createForTesting(createTempDataStore(dsScope))
        val storyPrefs = StoryPreferencesRepository.createForTesting(createTempDataStore(dsScope))
        val screenTimePrefs = ScreenTimePreferencesRepository.createForTesting(createTempDataStore(dsScope))
        val parentSecurity = ParentSecurityRepository.createForTesting(createTempDataStore(dsScope))
        val voiceRecorder = LocalVoiceRecorder(context)

        val backupManager = LocalBackupManager(
            context = context,
            learningRepository = learningRepo,
            audioPreferencesRepository = audioPrefs,
            gamePreferencesRepository = gamePrefs,
            readingPreferencesRepository = readingPrefs,
            storyPreferencesRepository = storyPrefs,
            screenTimePreferencesRepository = screenTimePrefs,
            parentSecurityRepository = parentSecurity,
            appVersion = "1.0-phase10a-test"
        )
        val storageManager = StorageAndResetManager(
            context = context,
            learningRepository = learningRepo,
            audioPreferencesRepository = audioPrefs,
            gamePreferencesRepository = gamePrefs,
            readingPreferencesRepository = readingPrefs,
            storyPreferencesRepository = storyPrefs,
            screenTimePreferencesRepository = screenTimePrefs,
            parentSecurityRepository = parentSecurity,
            localVoiceRecorder = voiceRecorder
        )
        return TestHarness(
            db = db,
            dsScope = dsScope,
            learningRepo = learningRepo,
            audioPrefs = audioPrefs,
            gamePrefs = gamePrefs,
            readingPrefs = readingPrefs,
            storyPrefs = storyPrefs,
            screenTimePrefs = screenTimePrefs,
            parentSecurity = parentSecurity,
            voiceRecorder = voiceRecorder,
            backupManager = backupManager,
            storageManager = storageManager
        )
    }

    @Test
    fun purePbkdf2MatchesJcaAndDefaultIterationsUpgradedWithLegacyCompat() {
        assertEquals(120_000, BackupCrypto.DEFAULT_PBKDF2_ITERATIONS)

        val password = "عَرَبِي-StrongPass!2026".toCharArray()
        val salt = ByteArray(16) { (it * 7 + 3).toByte() }
        val pureDerived = BackupCrypto.derivePbkdf2HmacSha256Pure(
            password = password,
            salt = salt,
            iterations = 2048,
            keyLenBytes = 32
        )

        val spec = PBEKeySpec(password, salt, 2048, 256)
        val jcaDerived = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        assertArrayEquals(jcaDerived, pureDerived)

        // Legacy 65,536-iteration backups still decrypt cleanly
        val sampleJson = "{\"check\":\"huroofi_legacy\"}".toByteArray(Charsets.UTF_8)
        val compressed = BackupCrypto.compressUtf8Json(sampleJson)
        val legacyEnvelope = BackupCrypto.encryptEnvelope(
            compressedPayload = compressed,
            password = "secret123".toCharArray(),
            iterations = 65_536
        )
        assertEquals(65_536, BackupCrypto.inspectEnvelopeHeader(legacyEnvelope).iterations)
        val decrypted = BackupCrypto.decryptEnvelope(legacyEnvelope, "secret123".toCharArray())
        assertArrayEquals(sampleJson, BackupCrypto.decompressUtf8JsonBounded(decrypted))
    }

    @Test
    fun parentPinUsesV2_120kAndAutoUpgradesLegacy12kHashOnVerification() = runBlocking {
        val dataStore = createTempDataStore(CoroutineScope(SupervisorJob() + Dispatchers.IO))
        val salt = ParentPinCrypto.generateSaltBase64()
        val legacyHash = ParentPinCrypto.hashPinLegacy("2468", salt)
        assertFalse(legacyHash.startsWith("v2:"))
        assertTrue(ParentPinCrypto.needsRehash(legacyHash))

        dataStore.edit { prefs ->
            prefs[booleanPreferencesKey("parent_pin_enabled")] = true
            prefs[stringPreferencesKey("parent_pin_hash")] = legacyHash
            prefs[stringPreferencesKey("parent_pin_salt")] = salt
        }

        val repo = ParentSecurityRepository.createForTesting(dataStore)
        val verifyRes = repo.verifyParentPinDetailed("2468")
        assertTrue(verifyRes is PinVerificationResult.Success)

        val upgradedState = repo.getStateOnce()
        assertTrue(upgradedState.pinHash.startsWith("${ParentPinCrypto.CURRENT_VERSION_PREFIX}:${ParentPinCrypto.CURRENT_ITERATIONS}:"))
        assertFalse(ParentPinCrypto.needsRehash(upgradedState.pinHash))
        assertNotEquals(legacyHash, upgradedState.pinHash)
        assertTrue(repo.verifyParentPin("2468"))
    }

    @Test
    fun coordinatorSerializesAndAllowsNestedReentry(): Unit = runBlocking {
        val coordinator = DataOperationCoordinator()
        val activeConcurrency = AtomicInteger(0)
        val maxObserved = AtomicInteger(0)

        val jobs = (1..6).map { idx ->
            async<Int>(Dispatchers.Default) {
                coordinator.runExclusive(markMaintenance = idx % 2 == 0) {
                    val now = activeConcurrency.incrementAndGet()
                    maxObserved.updateAndGet { prev -> maxOf(prev, now) }
                    val nestedResult = coordinator.runExclusive(markMaintenance = false) {
                        delay(10)
                        idx * 10
                    }
                    activeConcurrency.decrementAndGet()
                    nestedResult
                }
            }
        }
        val results = jobs.awaitAll()
        assertEquals(listOf(10, 20, 30, 40, 50, 60), results)
        assertEquals(1, maxObserved.get())
        assertFalse(coordinator.isMaintenanceActive.value)
    }

    @Test
    fun restoreRollbackAndCrashRecoveryPreserveRoomAndDataStores(): Unit = runBlocking {
        val h = createHarness()
        try {
            val alice = h.learningRepo.createChildProfile(
                ChildProfileDraft(nickname = "سَلْمَى", ageGroup = ChildAgeGroup.AGE_5_6)
            )
            h.learningRepo.switchActiveProfile(alice.profileId)
            h.learningRepo.recordLearningAttempt(
                AttemptInput(
                    attemptId = "att_alice_1",
                    targetId = "أ",
                    skillType = SkillType.VISUAL_RECOGNITION,
                    activityType = ActivityType.LETTER_QUIZ,
                    isCorrect = true,
                    linkedLetterChar = "أ"
                ),
                profileId = alice.profileId
            )
            h.gamePrefs.setCarColor(CarColorStyle.PURPLE, alice.profileId)
            val story1Spec = ArabicStoryCatalog.allStories.first { it.id == "story_1" }
            h.storyPrefs.recordStoryCompletion(
                story = story1Spec,
                correctQuestionsCount = 3,
                totalQuestionsCount = 3,
                modeUsed = com.example.story.StoryReadingMode.READ_MYSELF,
                hintsUsedInSession = 0,
                profileId = alice.profileId
            )

            val bobBackupBytes = createHarness().let { donor ->
                try {
                    val bob = donor.learningRepo.createChildProfile(
                        ChildProfileDraft(nickname = "بَاسِم", ageGroup = ChildAgeGroup.AGE_7_PLUS)
                    )
                    donor.learningRepo.switchActiveProfile(bob.profileId)
                    val story2Spec = ArabicStoryCatalog.allStories.first { it.id == "story_2" }
                    donor.storyPrefs.recordStoryCompletion(
                        story = story2Spec,
                        correctQuestionsCount = 3,
                        totalQuestionsCount = 3,
                        modeUsed = com.example.story.StoryReadingMode.READ_WITH_ME,
                        hintsUsedInSession = 0,
                        profileId = bob.profileId
                    )
                    donor.backupManager.createEncryptedBackupBytes(
                        scope = BackupScope.ALL_PROFILES,
                        password = "backup-pw-1".toCharArray()
                    )
                } finally {
                    donor.close()
                }
            }
            val (_, bobPayload) = h.backupManager.inspectBackupBytes(bobBackupBytes, "backup-pw-1".toCharArray()).getOrThrow()

            // Inject failure AFTER Room mutation (during DataStore write) -> must roll back Room AND DataStore cleanly
            val failResult = h.backupManager.restoreValidatedPayload(
                payload = bobPayload,
                mode = RestoreMode.FULL_REPLACE,
                failureInjection = BackupRestoreFailureInjection.FAIL_IN_DATASTORE_WRITE
            )
            assertFalse(failResult.success)
            assertTrue(failResult.rolledBackCleanly)
            assertEquals(BackupValidationError.ROLLBACK_PERFORMED_AFTER_ERROR, failResult.error)
            assertFalse(LocalBackupManager.hasUnresolvedRestoreJournal(testContext().filesDir))

            val profilesAfterRollback = h.learningRepo.getAllProfilesOnce()
            assertEquals(1, profilesAfterRollback.size)
            assertEquals("سَلْمَى", profilesAfterRollback.first().name)
            assertEquals(CarColorStyle.PURPLE, h.gamePrefs.customizationFlowForProfile(alice.profileId).first().selectedCarColor)
            assertTrue("story_1" in h.storyPrefs.progressFlowForProfile(alice.profileId).first().completedStoryIds)

            // Simulate process death mid-APPLYING with live DB wiped -> startup recovery must restore snapshot from journal
            val aliceSnapshotBytes = h.backupManager.createEncryptedBackupBytes(
                scope = BackupScope.ALL_PROFILES,
                password = "snapshot-pw".toCharArray()
            )
            val (_, aliceSnapshot) = h.backupManager.inspectBackupBytes(aliceSnapshotBytes, "snapshot-pw".toCharArray()).getOrThrow()
            val plainCompressed = BackupCrypto.compressUtf8Json(com.example.backup.BackupJsonCodec.encodeToUtf8Json(aliceSnapshot))
            val journalDir = File(testContext().filesDir, LocalBackupManager.JOURNAL_DIR_NAME).apply { mkdirs() }
            File(journalDir, LocalBackupManager.JOURNAL_SNAPSHOT_FILE).writeBytes(
                com.example.backup.InternalKeystoreCipher.encrypt(plainCompressed, testContext().filesDir)
            )
            File(journalDir, LocalBackupManager.JOURNAL_STATE_FILE).writeText(
                JSONObject()
                    .put("journalId", "crash-test-1")
                    .put("phase", RestoreJournalPhase.APPLYING.name)
                    .put("mode", RestoreMode.FULL_REPLACE.name)
                    .put("hasPreRestoreSnapshot", true)
                    .toString(),
                Charsets.UTF_8
            )
            assertTrue(LocalBackupManager.hasUnresolvedRestoreJournal(testContext().filesDir))

            // Corrupt/clear live data to simulate interrupted write
            h.learningRepo.resetAllDatabaseData()
            h.gamePrefs.clearAllData()

            // Temp cleanup MUST NOT destroy the unresolved recovery journal
            h.storageManager.cleanTemporaryAndCacheFiles()
            assertTrue(LocalBackupManager.hasUnresolvedRestoreJournal(testContext().filesDir))

            val recovery = h.backupManager.recoverPendingRestoreJournalIfNeeded()
            assertEquals(RestoreJournalRecoveryStatus.ROLLED_BACK_FROM_JOURNAL, recovery.status)
            assertFalse(LocalBackupManager.hasUnresolvedRestoreJournal(testContext().filesDir))
            assertEquals("سَلْمَى", h.learningRepo.getAllProfilesOnce().first().name)
            assertEquals(CarColorStyle.PURPLE, h.gamePrefs.customizationFlowForProfile(alice.profileId).first().selectedCarColor)
        } finally {
            h.close()
        }
    }

    @Test
    fun educationalContentAuditsFixCrocodileMouseAntAndAnswerBalances() {
        val crocodile = ArabicVocabularyCatalog.getWord("w_crocodile")
        assertNotNull(crocodile)
        assertEquals("vocab_w_crocodile", crocodile!!.audioClipId)

        assertTrue(HuroofiArtworkRegistry.hasDedicatedIllustration("فَأْرٌ"))
        val story1 = ArabicStoryCatalog.allStories.first { it.id == "story_1" }
        assertTrue("فَأْرٌ" in story1.pages[1].sceneSpec.characters)
        assertEquals("فَأْرٌ", story1.questions[0].options[0].visualKey)
        assertEquals("فَأْرٌ", story1.questions[2].options[1].visualKey)

        // Check story MCQ balance across all 20 stories (15/15/15 across indices 0,1,2)
        val storyMcqs = ArabicStoryCatalog.allStories
            .flatMap { it.questions }
            .filter { it.type != StoryQuestionType.SEQUENCE_ORDER }
        val storyCounts = storyMcqs.groupingBy { q -> q.options.indexOfFirst { it.isCorrect } }.eachCount()
        assertEquals(15, storyCounts[0])
        assertEquals(15, storyCounts[1])
        assertEquals(15, storyCounts[2])

        // Check Reading Castle Sentence fixes & comprehension balance (24 seeds -> 8/8/8)
        val s2 = ArabicSentenceCatalog.getSentence("s_002")!!
        val s2Q = s2.comprehensionQuestion!!
        val s2CorrectText = s2Q.optionsAr[s2Q.correctOptionIndex]
        assertEquals("سَرِيعًا", s2CorrectText)
        assertEquals("نَمْلَةٌ", ArabicSentenceCatalog.getSentence("s_009")!!.visualAssetKey)
        assertEquals("نَمْلَةٌ", ArabicSentenceCatalog.getSentence("s_086")!!.visualAssetKey)

        val sentenceMcqCounts = ArabicSentenceCatalog.allSentences
            .mapNotNull { it.comprehensionQuestion }
            .groupingBy { it.correctOptionIndex }
            .eachCount()
        assertEquals(8, sentenceMcqCounts[0])
        assertEquals(8, sentenceMcqCounts[1])
        assertEquals(8, sentenceMcqCounts[2])

        // Check ReadingComprehensionCatalog balance (16 challenges -> >=5 at each of 0,1,2)
        val compCounts = ReadingComprehensionCatalog.allChallenges
            .groupingBy { ch -> ch.options.indexOfFirst { it.isCorrect } }
            .eachCount()
        assertEquals(6, compCounts[0])
        assertEquals(5, compCounts[1])
        assertEquals(5, compCounts[2])
    }

    @Test
    fun offlineArabicVoiceSelectorPrefersInstalledOfflineArabicVoice() {
        val networkOnlyArabic = Voice(
            "ar-xa-x-arc-network",
            Locale.forLanguageTag("ar-SA"),
            Voice.QUALITY_VERY_HIGH,
            Voice.LATENCY_NORMAL,
            true,
            emptySet()
        )
        val notInstalledArabic = Voice(
            "ar-xa-x-not-installed",
            Locale.forLanguageTag("ar-SA"),
            Voice.QUALITY_HIGH,
            Voice.LATENCY_LOW,
            false,
            setOf(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)
        )
        val offlineEgypt = Voice(
            "ar-eg-x-local",
            Locale.forLanguageTag("ar-EG"),
            Voice.QUALITY_NORMAL,
            Voice.LATENCY_NORMAL,
            false,
            emptySet()
        )
        val offlineSaudi = Voice(
            "ar-sa-x-local",
            Locale.forLanguageTag("ar-SA"),
            Voice.QUALITY_HIGH,
            Voice.LATENCY_LOW,
            false,
            emptySet()
        )
        val englishLocal = Voice(
            "en-us-x-local",
            Locale.US,
            Voice.QUALITY_VERY_HIGH,
            Voice.LATENCY_VERY_LOW,
            false,
            emptySet()
        )

        val picked = EducationalAudioEngine.selectBestOfflineArabicVoice(
            listOf(englishLocal, networkOnlyArabic, notInstalledArabic, offlineEgypt, offlineSaudi)
        )
        assertEquals("ar-sa-x-local", picked?.name)

        // If only network/uninstalled Arabic voices exist, selector must return null
        val pickedNone = EducationalAudioEngine.selectBestOfflineArabicVoice(
            listOf(englishLocal, networkOnlyArabic, notInstalledArabic)
        )
        assertEquals(null, pickedNone)
    }

    @Test
    fun phoneticScreenDoesNotScoreWhenOfflineAudioUnavailable() {
        val recordedWhenMissing = AtomicInteger(0)

        composeRule.setContent {
            HuroofiTheme {
                PhoneticDiscriminationScreen(
                    initialLetterIndex = 10,
                    stars = 0,
                    ttsArabicStatus = TtsArabicStatus.MISSING_LANGUAGE_DATA,
                    onNavigateBack = {},
                    onRecordAttempt = { _, _, _, _, _, _, _ -> recordedWhenMissing.incrementAndGet() }
                )
            }
        }
        composeRule.waitForIdle()
        // Phase 10B.3: round-0 letter clip is bundled locally, so it is playable and scorable offline
        // even with Arabic TTS missing; no misleading warning banner is shown.
        val context = testContext()
        composeRule.onNodeWithTag("phonetic_tts_warning_banner").assertDoesNotExist()
        composeRule.onNodeWithTag("phonetic_choice_0").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(1, recordedWhenMissing.get())

        // When offline audio is genuinely unavailable (no bundled clip, no offline TTS) scoring stays blocked
        assertFalse(
            com.example.reading.ArabicReadingEngine.canScoreListeningExercise(
                context = context,
                clipId = "phase10b3_nonexistent_clip",
                ttsStatus = TtsArabicStatus.MISSING_LANGUAGE_DATA
            )
        )
        assertFalse(
            com.example.reading.ArabicReadingEngine.canScoreListeningExercise(
                context = null,
                clipId = "letter_alif_name",
                ttsStatus = TtsArabicStatus.MISSING_LANGUAGE_DATA
            )
        )
    }

    @Test
    fun phoneticScreenScoresWhenOfflineTtsReady() {
        val recordedWhenReady = AtomicInteger(0)

        composeRule.setContent {
            HuroofiTheme {
                PhoneticDiscriminationScreen(
                    initialLetterIndex = 10,
                    stars = 0,
                    ttsArabicStatus = TtsArabicStatus.READY_OFFLINE,
                    onNavigateBack = {},
                    onRecordAttempt = { _, _, _, _, _, _, _ -> recordedWhenReady.incrementAndGet() }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("phonetic_choice_0").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(1, recordedWhenReady.get())
    }

    @Test
    fun profileManagementScreenLocalizesAcrossAllEightLanguages() {
        val baseContext = testContext()
        val expectedKeys = listOf(
            R.string.parent_profile_mgmt_title,
            R.string.parent_profile_add_btn,
            R.string.parent_profile_privacy_banner,
            R.string.parent_profile_active_badge,
            R.string.parent_profile_delete_confirm_btn,
            R.string.profile_age_5_6,
            R.string.profile_companion_robot,
            R.string.profile_color_purple,
            R.string.profile_outfit_astronaut,
            R.string.profile_acc_crown,
            R.string.profile_level_ready_title
        )

        val localizedTitles = ParentSupportedLanguage.values().map { lang ->
            val localizedCtx = baseContext.createLocalizedContext(lang)
            expectedKeys.forEach { key ->
                assertTrue("Blank string for $key in ${lang.tag}", localizedCtx.getString(key).isNotBlank())
            }
            localizedCtx.getString(R.string.parent_profile_mgmt_title)
        }
        // Every non-Arabic language should translate away from Arabic header
        assertTrue(localizedTitles.distinct().size >= 7)

        val sampleProfile = KidProfileEntity(
            profileId = "p1",
            id = 1,
            name = "Zaid",
            stars = 12,
            currentLevel = 2,
            completedOnboarding = true
        )
        composeRule.setContent {
            HuroofiTheme {
                ProvideParentLocalization(language = ParentSupportedLanguage.ENGLISH) {
                    ProfileManagementScreen(
                        profiles = listOf(sampleProfile),
                        activeProfileId = "p1",
                        onCreateProfile = {},
                        onUpdateProfile = { _, _ -> },
                        onDeleteProfile = {},
                        onSwitchToProfile = {},
                        onNavigateBack = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Manage Child Profiles").assertIsDisplayed()
        composeRule.onNodeWithText("Add New Child Profile").assertIsDisplayed()
        composeRule.onNodeWithText("Active").assertIsDisplayed()
    }
}
