package com.example

import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.LayoutDirection
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.analytics.DashboardTimeRange
import com.example.analytics.ParentsAnalyticsRepository
import com.example.audio.AudioCatalog
import com.example.audio.AudioPreferencesRepository
import com.example.audio.AudioSettingsState
import com.example.audio.LocalVoiceRecorder
import com.example.audio.TtsArabicStatus
import com.example.backup.AppStorageBreakdown
import com.example.backup.BackupCrypto
import com.example.backup.BackupExportResult
import com.example.backup.BackupJsonCodec
import com.example.backup.BackupRestoreFailureInjection
import com.example.backup.BackupScope
import com.example.backup.BackupValidationError
import com.example.backup.BackupValidationException
import com.example.backup.LocalBackupManager
import com.example.backup.ProfileVoiceStorageInfo
import com.example.backup.RestoreMode
import com.example.backup.StorageAndResetManager
import com.example.data.local.AppDatabase
import com.example.data.local.KidProfileEntity
import com.example.data.local.LearningActivitySessionEntity
import com.example.data.model.ArabicCurriculum
import com.example.data.repository.LearningRepository
import com.example.engine.ActivityType
import com.example.engine.AttemptInput
import com.example.engine.SkillType
import com.example.game.CarColorStyle
import com.example.game.GameCustomizationState
import com.example.game.GamePreferencesRepository
import com.example.game.GameType
import com.example.localization.ParentSupportedLanguage
import com.example.localization.ProvideChildArabicRtl
import com.example.localization.ProvideParentLocalization
import com.example.profile.ChildAgeGroup
import com.example.profile.ChildProfileDraft
import com.example.profile.ChildStartingLevel
import com.example.profile.ParentSecurityRepository
import com.example.profile.PinVerificationResult
import com.example.profile.ScreenTimePreferencesRepository
import com.example.profile.ScreenTimeSettingsState
import com.example.reading.ReadingCastleProgressState
import com.example.reading.ReadingPreferencesRepository
import com.example.reading.ReadingRoomId
import com.example.report.EducationalReportExporter
import com.example.report.GeneratedPdfReport
import com.example.story.ArabicStoryCatalog
import com.example.story.StoryPreferencesRepository
import com.example.story.StoryProgressState
import com.example.ui.screens.parents.DataManagementCenterScreen
import com.example.ui.screens.parents.PdfReportExportScreen
import com.example.ui.screens.parents.PrivacyCenterScreen
import com.example.ui.theme.HuroofiTheme
import com.example.ui.theme.LocalReduceVisualEffects
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.pdf.PdfDocument
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.annotation.RealObject
import org.robolectric.shadow.api.Shadow
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.OutputStream
import java.util.Collections
import java.util.UUID
import java.util.WeakHashMap
import java.util.zip.GZIPOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Phase09CBackupPrivacyAndPdfTest {

    @get:Rule
    val composeRule = createComposeRule()

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun testContext(): Context = ApplicationProvider.getApplicationContext()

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
            appVersion = "1.0-test"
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

    private suspend fun seedRichChild(
        h: TestHarness,
        draft: ChildProfileDraft,
        starClaimKey: String,
        targetLetter: String,
        storyId: String,
        carColor: CarColorStyle,
        sessionMinutes: Int
    ): String {
        val created = h.learningRepo.createChildProfile(draft)
        val pid = created.profileId
        h.learningRepo.switchActiveProfile(pid)
        h.learningRepo.recordLearningAttempt(
            AttemptInput(
                attemptId = "att_${pid}_1",
                targetId = targetLetter,
                skillType = SkillType.VISUAL_RECOGNITION,
                activityType = ActivityType.LETTER_QUIZ,
                isCorrect = true,
                assistanceLevel = 0,
                rawScore = 95,
                linkedLetterChar = targetLetter
            ),
            profileId = pid
        )
        h.learningRepo.claimRewardOnce(starClaimKey, starsToAward = 18, profileId = pid)
        h.learningRepo.recordGameSession(
            gameName = GameType.CAR_RACING.arabicTitle,
            score = 85,
            starsEarned = 4,
            claimKey = "game_${pid}_1",
            profileId = pid
        )
        val nowMs = System.currentTimeMillis()
        h.learningRepo.upsertActivitySession(
            LearningActivitySessionEntity(
                sessionId = "sess_${pid}_1",
                profileId = pid,
                activityCategory = "READING_CASTLE",
                routeKey = "harakat_room",
                targetId = targetLetter,
                startedAtEpochMs = nowMs - 240_000L,
                endedAtEpochMs = nowMs,
                durationSeconds = 240L,
                completed = true,
                challengesCompleted = 4
            )
        )
        h.audioPrefs.setGentleSoundMode(true, pid)
        h.audioPrefs.setChannelVolumes(music = 0.25f, profileId = pid)
        h.gamePrefs.setCarColor(carColor, pid)
        h.readingPrefs.recordRoomOutcome(
            roomId = ReadingRoomId.HARAKAT_ROOM,
            itemId = "item_$pid",
            isCorrect = true,
            usedHint = false,
            independentRead = true,
            completedStageKey = "stage_1_$pid",
            profileId = pid
        )
        val story = ArabicStoryCatalog.allStories.first { it.id == storyId }
        h.storyPrefs.recordStoryCompletion(
            story = story,
            correctQuestionsCount = 3,
            totalQuestionsCount = 3,
            modeUsed = com.example.story.StoryReadingMode.READ_MYSELF,
            hintsUsedInSession = 0,
            profileId = pid
        )
        h.screenTimePrefs.setScreenTimeEnabled(true, pid)
        h.screenTimePrefs.setSuggestedSessionMinutes(sessionMinutes, pid)
        return pid
    }

    @Test
    fun encryptedBackup_crossDeviceRoundtripAndExcludesPinAndUsesUniqueSaltIv(): Unit = runBlocking {
        val source = createHarness()
        val targetDevice = createHarness()
        try {
            source.learningRepo.seedInitialDataIfNeeded()
            source.parentSecurity.setParentPin("2580")
            source.parentSecurity.setParentLanguage(ParentSupportedLanguage.NORWEGIAN_BOKMAL)
            source.parentSecurity.setParentTextScale(1.15f)

            val pidA = seedRichChild(
                h = source,
                draft = ChildProfileDraft(
                    nickname = "لَيْلَى",
                    ageGroup = ChildAgeGroup.AGE_5_6,
                    avatarColor = com.example.profile.AvatarColorTheme.ROYAL_PURPLE,
                    startingLevel = ChildStartingLevel.BEGINNER
                ),
                starClaimKey = "claim_layla_1",
                targetLetter = "أ",
                storyId = ArabicStoryCatalog.allStories.first().id,
                carColor = CarColorStyle.PURPLE,
                sessionMinutes = 15
            )
            val pidB = seedRichChild(
                h = source,
                draft = ChildProfileDraft(
                    nickname = "عُمَر",
                    ageGroup = ChildAgeGroup.AGE_5_6,
                    avatarColor = com.example.profile.AvatarColorTheme.SUN_GOLD,
                    startingLevel = ChildStartingLevel.BEGINNER
                ),
                starClaimKey = "claim_omar_1",
                targetLetter = "ب",
                storyId = ArabicStoryCatalog.allStories[1].id,
                carColor = CarColorStyle.GOLD,
                sessionMinutes = 20
            )

            val password = "HuroofiSecret#2026".toCharArray()
            val backupBytes1 = source.backupManager.createEncryptedBackupBytes(
                scope = BackupScope.ALL_PROFILES,
                password = password.copyOf(),
                nowMillis = 1_700_000_000_000L
            )
            val backupBytes2 = source.backupManager.createEncryptedBackupBytes(
                scope = BackupScope.ALL_PROFILES,
                password = password.copyOf(),
                nowMillis = 1_700_000_000_000L
            )

            // Random salt & IV guarantee unique ciphertext every export
            val hdr1 = BackupCrypto.inspectEnvelopeHeader(backupBytes1)
            val hdr2 = BackupCrypto.inspectEnvelopeHeader(backupBytes2)
            assertFalse(hdr1.salt.contentEquals(hdr2.salt))
            assertFalse(hdr1.iv.contentEquals(hdr2.iv))
            assertFalse(backupBytes1.contentEquals(backupBytes2))

            // Plaintext JSON never includes PIN hash/salt/lockout keys
            val plainJson = String(
                BackupCrypto.decompressUtf8JsonBounded(
                    BackupCrypto.decryptEnvelope(backupBytes1, password.copyOf())
                ),
                Charsets.UTF_8
            )
            assertFalse(plainJson.contains("2580"))
            assertFalse(plainJson.contains("pin_hash"))
            assertFalse(plainJson.contains("pin_salt"))
            assertFalse(plainJson.contains("lockout"))
            assertTrue(plainJson.contains("لَيْلَى"))

            // Inspect and restore onto a clean simulated second device
            val inspected = targetDevice.backupManager.inspectBackupBytes(backupBytes1, password.copyOf())
            assertTrue(inspected.isSuccess)
            val (summary, payload) = inspected.getOrThrow()
            assertTrue(summary.profiles.size >= 3)
            assertEquals("nb", summary.parentLanguageTag)

            val restoreRes = targetDevice.backupManager.restoreValidatedPayload(
                payload = payload,
                mode = RestoreMode.FULL_REPLACE
            )
            assertTrue(restoreRes.success)

            val restoredProfiles = targetDevice.learningRepo.getAllProfilesOnce()
            assertEquals(summary.profiles.size, restoredProfiles.size)
            val restoredLayla = restoredProfiles.first { it.name == "لَيْلَى" }
            val restoredOmar = restoredProfiles.first { it.name == "عُمَر" }
            assertEquals(pidA, restoredLayla.profileId)
            assertEquals(pidB, restoredOmar.profileId)
            assertEquals(22, restoredLayla.stars) // 18 + 4
            assertEquals(CarColorStyle.PURPLE, targetDevice.gamePrefs.customizationFlowForProfile(pidA).first().selectedCarColor)
            assertEquals(CarColorStyle.GOLD, targetDevice.gamePrefs.customizationFlowForProfile(pidB).first().selectedCarColor)
            assertTrue(targetDevice.audioPrefs.settingsFlowForProfile(pidA).first().gentleSoundMode)
            assertEquals(15, targetDevice.screenTimePrefs.settingsFlowForProfile(pidA).first().suggestedSessionMinutes)
            assertEquals(20, targetDevice.screenTimePrefs.settingsFlowForProfile(pidB).first().suggestedSessionMinutes)
            assertEquals(ParentSupportedLanguage.NORWEGIAN_BOKMAL, targetDevice.parentSecurity.parentLanguageFlow.first())
            assertEquals(1.15f, targetDevice.parentSecurity.parentTextScaleFlow.first(), 0.001f)
            // Security state was excluded and remains unconfigured on the fresh target device
            assertFalse(targetDevice.parentSecurity.isPinEnabledFlow.first())
        } finally {
            source.close()
            targetDevice.close()
        }
    }

    @Test
    fun encryptedBackup_rejectsWrongPasswordTamperingInvalidVersionZipBombAndForbiddenKeys(): Unit = runBlocking {
        val h = createHarness()
        try {
            h.learningRepo.seedInitialDataIfNeeded()
            val pw = "CorrectPass!9".toCharArray()
            val validEnvelope = h.backupManager.createEncryptedBackupBytes(
                scope = BackupScope.ALL_PROFILES,
                password = pw.copyOf()
            )

            // Wrong password
            val wrongPwResult = h.backupManager.inspectBackupBytes(validEnvelope, "WrongPass!0".toCharArray())
            assertTrue(wrongPwResult.isFailure)
            assertEquals(
                BackupValidationError.WRONG_PASSWORD_OR_TAMPERED,
                (wrongPwResult.exceptionOrNull() as BackupValidationException).error
            )

            // Tampered ciphertext byte -> GCM authentication tag failure
            val tamperedCipher = validEnvelope.copyOf()
            tamperedCipher[tamperedCipher.lastIndex - 3] = (tamperedCipher[tamperedCipher.lastIndex - 3].toInt() xor 0x55).toByte()
            val tamperedCipherResult = h.backupManager.inspectBackupBytes(tamperedCipher, pw.copyOf())
            assertEquals(
                BackupValidationError.WRONG_PASSWORD_OR_TAMPERED,
                (tamperedCipherResult.exceptionOrNull() as BackupValidationException).error
            )

            // Tampered header AAD (salt byte modified) -> GCM AAD authentication failure
            val tamperedAad = validEnvelope.copyOf()
            tamperedAad[22] = (tamperedAad[22].toInt() xor 0x22).toByte()
            val tamperedAadResult = h.backupManager.inspectBackupBytes(tamperedAad, pw.copyOf())
            assertEquals(
                BackupValidationError.WRONG_PASSWORD_OR_TAMPERED,
                (tamperedAadResult.exceptionOrNull() as BackupValidationException).error
            )

            // Unsupported future format version in binary header
            val badVersionHeader = validEnvelope.copyOf()
            badVersionHeader[10] = 0
            badVersionHeader[11] = 0
            badVersionHeader[12] = 0
            badVersionHeader[13] = 99
            val badVerRes = h.backupManager.inspectBackupBytes(badVersionHeader, pw.copyOf())
            assertEquals(
                BackupValidationError.UNSUPPORTED_FORMAT_VERSION,
                (badVerRes.exceptionOrNull() as BackupValidationException).error
            )

            // Bounded GZIP decompression protection (anti zip-bomb: 49 MB of zeros compresses to ~50 KB)
            val hugeBaos = ByteArrayOutputStream()
            GZIPOutputStream(hugeBaos).use { gz ->
                val chunk = ByteArray(1024 * 1024)
                repeat(49) { gz.write(chunk) }
            }
            val bombEnvelope = BackupCrypto.encryptEnvelope(hugeBaos.toByteArray(), pw.copyOf(), iterations = 12_000)
            val bombRes = h.backupManager.inspectBackupBytes(bombEnvelope, pw.copyOf())
            assertEquals(
                BackupValidationError.DECOMPRESSION_LIMIT_EXCEEDED,
                (bombRes.exceptionOrNull() as BackupValidationException).error
            )

            // JSON codec rejects forbidden security keys inside backup preferences
            val plainJson = String(
                BackupCrypto.decompressUtf8JsonBounded(BackupCrypto.decryptEnvelope(validEnvelope, pw.copyOf())),
                Charsets.UTF_8
            )
            val poisonedJson = if ("\"audio\":[]" in plainJson) {
                plainJson.replace(
                    "\"audio\":[]",
                    "\"audio\":[{\"k\":\"parent_pin_hash\",\"t\":\"s\",\"v\":\"evil\"}]"
                )
            } else {
                plainJson.replace(
                    "\"audio\":[",
                    "\"audio\":[{\"k\":\"parent_pin_hash\",\"t\":\"s\",\"v\":\"evil\"},"
                )
            }
            assertTrue(poisonedJson != plainJson)
            val poisonedEnvelope = BackupCrypto.encryptEnvelope(
                BackupCrypto.compressUtf8Json(poisonedJson.toByteArray(Charsets.UTF_8)),
                pw.copyOf(),
                iterations = 12_000
            )
            val poisonedRes = h.backupManager.inspectBackupBytes(poisonedEnvelope, pw.copyOf())
            assertEquals(
                BackupValidationError.INVALID_SCHEMA_OR_INTEGRITY,
                (poisonedRes.exceptionOrNull() as BackupValidationException).error
            )
        } finally {
            h.close()
        }
    }

    @Test
    fun restoreModes_andFailureRollbackProtectExistingRoomAndDataStoreDataZeroLoss(): Unit = runBlocking {
        val h = createHarness()
        val other = createHarness()
        try {
            h.learningRepo.seedInitialDataIfNeeded()
            val localPid = seedRichChild(
                h = h,
                draft = ChildProfileDraft(nickname = "سَارَة"),
                starClaimKey = "sara_original_stars",
                targetLetter = "ج",
                storyId = ArabicStoryCatalog.allStories[2].id,
                carColor = CarColorStyle.RED,
                sessionMinutes = 10
            )

            other.learningRepo.seedInitialDataIfNeeded()
            val foreignPid = seedRichChild(
                h = other,
                draft = ChildProfileDraft(nickname = "يُوسُف"),
                starClaimKey = "yusuf_stars",
                targetLetter = "د",
                storyId = ArabicStoryCatalog.allStories[3].id,
                carColor = CarColorStyle.GREEN,
                sessionMinutes = 25
            )
            val pw = "SafeBackup#1".toCharArray()
            val foreignBytes = other.backupManager.createEncryptedBackupBytes(
                scope = BackupScope.SINGLE_PROFILE,
                targetProfileId = foreignPid,
                password = pw.copyOf()
            )
            val (_, foreignPayload) = h.backupManager.inspectBackupBytes(foreignBytes, pw.copyOf()).getOrThrow()

            // 1. Mid-restore failure inside Room transaction rolls back cleanly with ZERO loss
            val roomFailRes = h.backupManager.restoreValidatedPayload(
                payload = foreignPayload,
                mode = RestoreMode.FULL_REPLACE,
                failureInjection = BackupRestoreFailureInjection.FAIL_IN_ROOM_TRANSACTION
            )
            assertFalse(roomFailRes.success)
            assertTrue(roomFailRes.rolledBackCleanly)
            assertEquals(BackupValidationError.ROLLBACK_PERFORMED_AFTER_ERROR, roomFailRes.error)

            val afterRoomFailProfiles = h.learningRepo.getAllProfilesOnce()
            assertNotNull(afterRoomFailProfiles.firstOrNull { it.profileId == localPid && it.name == "سَارَة" && it.stars == 22 })
            assertEquals(CarColorStyle.RED, h.gamePrefs.customizationFlowForProfile(localPid).first().selectedCarColor)
            assertEquals(10, h.screenTimePrefs.settingsFlowForProfile(localPid).first().suggestedSessionMinutes)

            // 2. Mid-restore failure during DataStore write rolls back BOTH Room AND DataStore cleanly
            val dsFailRes = h.backupManager.restoreValidatedPayload(
                payload = foreignPayload,
                mode = RestoreMode.REPLACE_TARGET_PROFILE,
                sourceProfileIdForSingle = foreignPid,
                targetProfileIdToReplace = localPid,
                failureInjection = BackupRestoreFailureInjection.FAIL_IN_DATASTORE_WRITE
            )
            assertFalse(dsFailRes.success)
            assertTrue(dsFailRes.rolledBackCleanly)
            val afterDsFailSara = h.learningRepo.getAllProfilesOnce().first { it.profileId == localPid }
            assertEquals("سَارَة", afterDsFailSara.name)
            assertEquals(22, afterDsFailSara.stars)
            assertEquals(CarColorStyle.RED, h.gamePrefs.customizationFlowForProfile(localPid).first().selectedCarColor)

            // 3. RESTORE_AS_NEW assigns a new isolated ID without overwriting local سَارَة
            val newRes = h.backupManager.restoreValidatedPayload(
                payload = foreignPayload,
                mode = RestoreMode.RESTORE_AS_NEW
            )
            assertTrue(newRes.success)
            assertEquals(1, newRes.restoredProfileIds.size)
            val createdYusufPid = newRes.restoredProfileIds.first()
            assertNotEquals(localPid, createdYusufPid)
            val allAfterNew = h.learningRepo.getAllProfilesOnce()
            assertTrue(allAfterNew.any { it.profileId == localPid && it.name == "سَارَة" && it.stars == 22 })
            assertTrue(allAfterNew.any { it.profileId == createdYusufPid && it.name == "يُوسُف" && it.stars == 22 })
            assertEquals(CarColorStyle.GREEN, h.gamePrefs.customizationFlowForProfile(createdYusufPid).first().selectedCarColor)
            assertEquals(CarColorStyle.RED, h.gamePrefs.customizationFlowForProfile(localPid).first().selectedCarColor)
        } finally {
            h.close()
            other.close()
        }
    }

    @Test
    fun storageManager_cleanupSingleDeleteIsolationTombstoneAndFactoryReset(): Unit = runBlocking {
        val h = createHarness()
        val context = testContext()
        try {
            h.learningRepo.seedInitialDataIfNeeded()
            h.parentSecurity.setParentPin("7391")
            val pid1 = seedRichChild(
                h = h,
                draft = ChildProfileDraft(nickname = "أَحْمَد"),
                starClaimKey = "ahmad_c",
                targetLetter = "م",
                storyId = ArabicStoryCatalog.allStories[0].id,
                carColor = CarColorStyle.RED,
                sessionMinutes = 15
            )
            val pid2 = seedRichChild(
                h = h,
                draft = ChildProfileDraft(nickname = "نُور"),
                starClaimKey = "noor_c",
                targetLetter = "س",
                storyId = ArabicStoryCatalog.allStories[4].id,
                carColor = CarColorStyle.GOLD,
                sessionMinutes = 20
            )

            // Create saved voice recordings for pid1 & pid2 and a temporary file in cache
            val savedDir1 = File(context.filesDir, "parent_saved_voice/$pid1").apply { mkdirs() }
            val savedDir2 = File(context.filesDir, "parent_saved_voice/$pid2").apply { mkdirs() }
            val clip1 = File(savedDir1, "voice_alif.wav").apply { writeBytes(ByteArray(2048) { 7 }) }
            val clip2 = File(savedDir2, "voice_seen.wav").apply { writeBytes(ByteArray(4096) { 9 }) }
            val tempCacheFile = File(context.cacheDir, "report_exports/old_preview.pdf").apply {
                parentFile?.mkdirs()
                writeBytes(ByteArray(3072) { 1 })
            }

            val beforeBreakdown = h.storageManager.getAppStorageBreakdown()
            assertTrue(beforeBreakdown.savedVoiceBytes >= 6144L)
            assertTrue(beforeBreakdown.totalCleanableTempAndCacheBytes >= 3072L)
            assertEquals(1, beforeBreakdown.perChildVoice.first { it.profileId == pid1 }.recordingsCount)
            assertEquals(1, beforeBreakdown.perChildVoice.first { it.profileId == pid2 }.recordingsCount)

            // Clean temporary files ONLY -> keeps Room progress, DataStores, and BOTH saved voice clips
            val freed = h.storageManager.cleanTemporaryAndCacheFiles()
            assertTrue(freed >= 3072L)
            assertFalse(tempCacheFile.exists())
            assertTrue(clip1.exists())
            assertTrue(clip2.exists())
            assertEquals(22, h.learningRepo.getAllProfilesOnce().first { it.profileId == pid2 }.stars)

            // Delete saved voice recordings for pid1 ONLY -> clip2 & all pid1 learning progress remain
            h.storageManager.deleteSavedRecordingsForProfile(pid1)
            assertFalse(clip1.exists())
            assertTrue(clip2.exists())
            assertEquals(22, h.learningRepo.getAllProfilesOnce().first { it.profileId == pid1 }.stars)

            // Delete single child pid2 + verify tombstone prevents stale late async re-insert
            val nextPid = h.learningRepo.deleteChildProfile(pid2)
            h.gamePrefs.deleteProfileData(pid2)
            h.readingPrefs.deleteProfileData(pid2)
            h.storyPrefs.deleteProfileData(pid2)
            h.audioPrefs.deleteProfileData(pid2)
            h.screenTimePrefs.deleteProfileData(pid2)
            h.voiceRecorder.deleteProfileRecordings(pid2)

            assertFalse(clip2.exists())
            assertTrue(h.learningRepo.getAllProfilesOnce().none { it.profileId == pid2 })
            assertTrue(h.learningRepo.getAllProfilesOnce().any { it.profileId == pid1 })
            assertNotEquals(pid2, nextPid)
            // Attempt stale async write for deleted pid2 -> silently ignored by tombstone
            val staleRecorded = h.learningRepo.recordLearningAttempt(
                AttemptInput("stale_att", "أ", SkillType.VISUAL_RECOGNITION, ActivityType.LETTER_QUIZ, true),
                profileId = pid2
            )
            assertFalse(staleRecorded)
            assertTrue(h.learningRepo.getAllProfilesOnce().none { it.profileId == pid2 })

            // Full factory reset clears everything cleanly
            val defaultResetPid = h.storageManager.executeFullFactoryReset()
            assertEquals(KidProfileEntity.DEFAULT_PROFILE_ID, defaultResetPid)
            val afterResetProfiles = h.learningRepo.getAllProfilesOnce()
            assertEquals(1, afterResetProfiles.size)
            assertEquals(0, afterResetProfiles.first().stars)
            assertFalse(afterResetProfiles.first().completedOnboarding)
            assertFalse(h.parentSecurity.isPinEnabledFlow.first())
            assertEquals(0L, h.voiceRecorder.getAllSavedRecordingsSizeBytes())
        } finally {
            h.close()
        }
    }

    @Test
    @Config(sdk = [36], shadows = [RoboPdfDocumentShadow::class, RoboPdfPageShadow::class])
    fun pdfExporter_generatesValidMultiPagePdfAcrossAll8LanguagesAndCleansCache(): Unit = runBlocking {
        val h = createHarness()
        val context = testContext()
        val exporter = EducationalReportExporter(context)
        try {
            h.learningRepo.seedInitialDataIfNeeded()
            val pid = seedRichChild(
                h = h,
                draft = ChildProfileDraft(nickname = "سَلْمَى"),
                starClaimKey = "salma_stars",
                targetLetter = "أ",
                storyId = ArabicStoryCatalog.allStories.first().id,
                carColor = CarColorStyle.PURPLE,
                sessionMinutes = 15
            )
            val bundle = h.learningRepo.exportProfileBundleOnce(pid)!!
            val snapshot = ParentsAnalyticsRepository.buildSnapshot(
                context = context,
                profileId = pid,
                profile = bundle.profile,
                lettersProgress = bundle.letters,
                skillProgress = bundle.skillProgress,
                attempts = bundle.learningAttempts,
                handwritingAttempts = bundle.handwritingAttempts,
                gameRecords = bundle.gameRecords,
                sessions = bundle.activitySessions,
                readingState = h.readingPrefs.progressFlowForProfile(pid).first(),
                storyState = h.storyPrefs.progressFlowForProfile(pid).first(),
                gameCustomization = h.gamePrefs.customizationFlowForProfile(pid).first(),
                screenTimeSettings = h.screenTimePrefs.settingsFlowForProfile(pid).first(),
                ttsArabicStatus = TtsArabicStatus.READY_OFFLINE,
                timeRange = DashboardTimeRange.ALL_TIME
            )

            ParentSupportedLanguage.values().forEach { lang ->
                val report = exporter.generateReport(
                    snapshot = snapshot,
                    language = lang,
                    timeRange = DashboardTimeRange.ALL_TIME
                )
                assertTrue(report.file.exists())
                assertTrue(report.sizeBytes > 256L)
                assertTrue(report.pageCount >= 1)
                val header = report.file.inputStream().use { ins ->
                    ByteArray(5).also { buf -> ins.read(buf) }.toString(Charsets.US_ASCII)
                }
                assertEquals("%PDF-", header)
                assertTrue(report.reportTextSummary.contains("سَلْمَى"))
            }

            exporter.cleanupExportedCache()
            val remainingCached = File(context.cacheDir, "report_exports").listFiles().orEmpty()
            assertEquals(0, remainingCached.size)
        } finally {
            exporter.cleanupExportedCache()
            h.close()
        }
    }

    @Test
    fun privacyManifestAudioInventoryAndComfortSettingsAreConsistent(): Unit = runBlocking {
        val context = testContext()
        val h = createHarness(context)
        try {
            // FileProvider registered under unique ${applicationId}.fileprovider authority
            val providerInfo = context.packageManager.resolveContentProvider(
                "${context.packageName}.fileprovider",
                PackageManager.GET_META_DATA
            )
            assertNotNull(providerInfo)

            // Comfort & audio controls persist per profile while Parent Text Scale stays global parent-only
            val pid = "default_child_1"
            h.audioPrefs.setGentleSoundMode(true, pid)
            h.audioPrefs.setReduceVisualEffectsEnabled(true, pid)
            h.audioPrefs.setChannelVolumes(sfx = 0.40f, profileId = pid)
            val loadedAudio = h.audioPrefs.settingsFlowForProfile(pid).first()
            assertTrue(loadedAudio.gentleSoundMode)
            assertTrue(loadedAudio.reduceVisualEffectsEnabled)
            assertEquals(0.40f, loadedAudio.sfxVolume, 0.001f)

            h.parentSecurity.setParentTextScale(1.30f)
            assertEquals(1.30f, h.parentSecurity.parentTextScaleFlow.first(), 0.001f)

            // Audio asset inventory accuracy
            val inventory = AudioCatalog.getAssetInventory(context)
            println("HUROOFI_AUDIO_INVENTORY total=${inventory.totalClips} bundled=${inventory.bundledClips} missingCritical=${inventory.missingCriticalClips} missingWord=${inventory.missingWordClips} missingOther=${inventory.missingOtherClips}")
            assertTrue(inventory.totalClips > 300)
            assertEquals(
                inventory.totalClips,
                inventory.bundledClips + inventory.missingCriticalClips + inventory.missingWordClips + inventory.missingOtherClips
            )

            // Curriculum & game/story/reading counts preserved intact
            assertEquals(28, ArabicCurriculum.letters.size)
            assertEquals(12, GameType.values().size)
            assertEquals(6, ReadingRoomId.values().size)
            assertEquals(20, ArabicStoryCatalog.allStories.size)
        } finally {
            h.close()
        }
    }

    @Test
    fun parentTextScaleAndReduceEffectsDoNotAffectChildArabicUi() {
        var childFontScale = 0f
        var parentFontScale = 0f
        var childLayoutDir: LayoutDirection? = null
        var parentLayoutDir: LayoutDirection? = null
        var themeReduceEffects = false

        composeRule.setContent {
            HuroofiTheme(reduceMotion = false, reduceVisualEffects = true) {
                themeReduceEffects = LocalReduceVisualEffects.current
                ProvideChildArabicRtl {
                    childFontScale = LocalDensity.current.fontScale
                    childLayoutDir = LocalLayoutDirection.current
                }
                ProvideParentLocalization(
                    language = ParentSupportedLanguage.ENGLISH,
                    parentTextScale = 1.3f
                ) {
                    parentFontScale = LocalDensity.current.fontScale
                    parentLayoutDir = LocalLayoutDirection.current
                }
            }
        }

        composeRule.waitForIdle()
        assertTrue(themeReduceEffects)
        assertEquals(LayoutDirection.Rtl, childLayoutDir)
        assertEquals(LayoutDirection.Ltr, parentLayoutDir)
        assertEquals(1.0f, childFontScale, 0.01f)
        assertEquals(1.3f, parentFontScale, 0.01f)
    }

    @Test
    fun phase09CParentScreens_renderKeyControlsInMultipleLanguages() {
        val sampleProfiles = listOf(
            KidProfileEntity(profileId = "c1", name = "مَرْيَم", stars = 12, currentLevel = 2)
        )
        val breakdown = AppStorageBreakdown(
            learningDatabaseBytes = 64_000L,
            preferencesBytes = 12_000L,
            savedVoiceBytes = 8_000L,
            tempFilesBytes = 4_000L,
            cacheBytes = 2_000L,
            perChildVoice = listOf(ProfileVoiceStorageInfo("c1", "مَرْيَم", 2, 8_000L))
        )

        composeRule.setContent {
            HuroofiTheme {
                DataManagementCenterScreen(
                    profiles = sampleProfiles,
                    activeProfileId = "c1",
                    storageBreakdown = breakdown,
                    parentLanguage = ParentSupportedLanguage.ENGLISH,
                    parentTextScale = 1.15f,
                    isParentPinEnabled = false,
                    onVerifyPinDetailed = { PinVerificationResult.Success },
                    onRefreshStorage = {},
                    onCleanTempAndCache = { it(6_000L) },
                    onDeleteChildVoiceRecordings = { _, done -> done() },
                    onDeleteSingleChildProfile = { _, done -> done("c1") },
                    onExportBackupToUri = { _, _, _, _ -> BackupExportResult(success = true, bytesWritten = 100L, profileCount = 1, verifiedDecryptable = true) },
                    onInspectBackupFromUri = { _, _ -> Result.failure(IllegalStateException("unused")) },
                    onRestoreBackupPayload = { _, _, _, _ -> com.example.backup.BackupRestoreResult(success = false) },
                    onPerformFullReset = { "default_child_1" },
                    onOpenPdfReportExport = {},
                    onOpenPrivacyCenter = {},
                    onNavigateBack = {}
                )
            }
        }
        composeRule.onNodeWithTag("data_management_center_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_clean_temp_cache").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("btn_export_backup").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("btn_pick_restore_file").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("btn_full_factory_reset").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun pdfExportScreen_rendersRequiredSections() {
        val sampleProfiles = listOf(
            KidProfileEntity(profileId = "c1", name = "مَرْيَم", stars = 12, currentLevel = 2)
        )
        composeRule.setContent {
            HuroofiTheme {
                PdfReportExportScreen(
                    profiles = sampleProfiles,
                    initialProfileId = "c1",
                    initialLanguage = ParentSupportedLanguage.FRENCH,
                    parentTextScale = 1.0f,
                    isParentPinEnabled = false,
                    onVerifyPinDetailed = { PinVerificationResult.Success },
                    onGenerateReport = { _, lang, range ->
                        GeneratedPdfReport(
                            file = File(tempFolder.root, "dummy.pdf"),
                            pageCount = 2,
                            sizeBytes = 4096L,
                            childName = "مَرْيَم",
                            language = lang,
                            timeRange = range,
                            reportTextSummary = "summary"
                        )
                    },
                    onRenderThumbnails = { emptyList() },
                    onSaveReportToUri = { _, _ -> true },
                    onBuildShareIntent = { _, _, _ -> android.content.Intent() },
                    onCleanupPreviewCache = {},
                    onNavigateBack = {}
                )
            }
        }
        composeRule.onNodeWithTag("pdf_report_export_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_generate_pdf").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun privacyCenterScreen_rendersRequiredSections() {
        composeRule.setContent {
            HuroofiTheme {
                PrivacyCenterScreen(
                    parentLanguage = ParentSupportedLanguage.ARABIC,
                    parentTextScale = 1.0f,
                    storageBreakdown = AppStorageBreakdown(),
                    audioSettings = AudioSettingsState(micRecordingParentApproved = false),
                    onRefreshStorage = {},
                    onOpenDataManagement = {},
                    onNavigateBack = {}
                )
            }
        }
        composeRule.onNodeWithTag("privacy_center_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_privacy_open_data_center").performScrollTo().assertIsDisplayed()
    }
}

internal object PdfShadowStore {
    val pageData: MutableMap<PdfDocument.Page, Pair<Canvas, PdfDocument.PageInfo>> =
        Collections.synchronizedMap(WeakHashMap())
}

@Implements(PdfDocument::class)
class RoboPdfDocumentShadow {
    private val finishedPages = mutableListOf<PdfDocument.PageInfo>()
    private var currentOpenPage: PdfDocument.Page? = null
    private var closed = false

    @Implementation
    fun __constructor__() {
        closed = false
    }

    @Implementation
    fun startPage(pageInfo: PdfDocument.PageInfo): PdfDocument.Page {
        check(!closed) { "document is closed!" }
        check(currentOpenPage == null) { "current page not finished" }
        val bmp = Bitmap.createBitmap(
            pageInfo.pageWidth.coerceAtLeast(1),
            pageInfo.pageHeight.coerceAtLeast(1),
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bmp)
        val page = Shadow.newInstanceOf(PdfDocument.Page::class.java)
        PdfShadowStore.pageData[page] = canvas to pageInfo
        currentOpenPage = page
        return page
    }

    @Implementation
    fun finishPage(page: PdfDocument.Page) {
        check(!closed) { "document is closed!" }
        val data = PdfShadowStore.pageData[page]
        if (data != null) {
            finishedPages.add(data.second)
        }
        currentOpenPage = null
    }

    @Implementation
    fun getPages(): List<PdfDocument.PageInfo> = finishedPages.toList()

    @Implementation
    fun writeTo(out: OutputStream) {
        check(!closed) { "document is closed!" }
        val content = buildString {
            append("%PDF-1.4\n")
            append("1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n")
            append("2 0 obj << /Type /Pages /Count ${finishedPages.size} /Kids [")
            finishedPages.indices.forEach { idx -> append("${3 + idx} 0 R ") }
            append("] >> endobj\n")
            finishedPages.forEachIndexed { idx, info ->
                append("${3 + idx} 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 ${info.pageWidth} ${info.pageHeight}] >> endobj\n")
            }
            append("% Huroofi educational offline PDF verification payload\n")
            append("%%EOF\n")
        }
        out.write(content.toByteArray(Charsets.US_ASCII))
    }

    @Implementation
    fun close() {
        closed = true
    }
}

@Implements(PdfDocument.Page::class)
class RoboPdfPageShadow {
    @RealObject
    private lateinit var realPage: PdfDocument.Page

    @Implementation
    fun getCanvas(): Canvas {
        return PdfShadowStore.pageData[realPage]?.first ?: Canvas()
    }

    @Implementation
    fun getInfo(): PdfDocument.PageInfo? {
        return PdfShadowStore.pageData[realPage]?.second
    }
}

