package com.example.backup

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.audio.AudioPreferencesRepository
import com.example.data.local.KidProfileEntity
import com.example.data.repository.LearningRepository
import com.example.data.repository.ProfileDatabaseBundle
import com.example.engine.MasteryCalculator
import com.example.game.GamePreferencesRepository
import com.example.profile.ParentSecurityRepository
import com.example.profile.ScreenTimePreferencesRepository
import com.example.reading.ReadingPreferencesRepository
import com.example.story.StoryPreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.Arrays
import java.util.UUID

/**
 * Manages encrypted `.huroofi` local backups, untrusted input inspection,
 * conflict-safe profile restoration, and durable atomic 2-file journaled rollback
 * protection across failures and unexpected process termination.
 */
class LocalBackupManager(
    private val context: Context,
    private val learningRepository: LearningRepository,
    private val audioPreferencesRepository: AudioPreferencesRepository,
    private val gamePreferencesRepository: GamePreferencesRepository,
    private val readingPreferencesRepository: ReadingPreferencesRepository,
    private val storyPreferencesRepository: StoryPreferencesRepository,
    private val screenTimePreferencesRepository: ScreenTimePreferencesRepository,
    private val parentSecurityRepository: ParentSecurityRepository,
    private val appVersion: String = resolveAppVersion(context),
    private val coordinator: DataOperationCoordinator = learningRepository.operationCoordinator
) {
    private val appContext = context.applicationContext

    private fun stagingDir(): File = File(appContext.cacheDir, "backup_staging").apply { mkdirs() }
    private fun journalDir(): File = File(appContext.filesDir, JOURNAL_DIR_NAME).apply { mkdirs() }
    private fun journalSnapshotFile(): File = File(journalDir(), JOURNAL_SNAPSHOT_FILE)
    private fun journalStateFile(): File = File(journalDir(), JOURNAL_STATE_FILE)

    suspend fun createEncryptedBackupBytes(
        scope: BackupScope,
        targetProfileId: String? = null,
        password: CharArray,
        nowMillis: Long = System.currentTimeMillis()
    ): ByteArray = withContext(Dispatchers.IO) {
        if (password.isEmpty() || password.all { it.isWhitespace() }) {
            throw BackupValidationException(BackupValidationError.EMPTY_PASSWORD, "Password is blank")
        }
        coordinator.runExclusive(markMaintenance = false) {
            val payload = capturePayloadLocked(scope, targetProfileId, nowMillis)
            val jsonBytes = BackupJsonCodec.encodeToUtf8Json(payload)
            val compressed = BackupCrypto.compressUtf8Json(jsonBytes)
            BackupCrypto.encryptEnvelope(compressed, password)
        }
    }

    suspend fun exportBackupToUri(
        destinationUri: Uri,
        scope: BackupScope,
        targetProfileId: String? = null,
        password: CharArray,
        nowMillis: Long = System.currentTimeMillis()
    ): BackupExportResult = withContext(Dispatchers.IO) {
        val tempFile = File(stagingDir(), "export_${System.nanoTime()}.huroofi")
        val exportPwCopy = password.copyOf()
        val verifyPwCopy = password.copyOf()
        try {
            val encrypted = createEncryptedBackupBytes(
                scope = scope,
                targetProfileId = targetProfileId,
                password = exportPwCopy,
                nowMillis = nowMillis
            )
            tempFile.writeBytes(encrypted)

            val os = appContext.contentResolver.openOutputStream(destinationUri, "wt")
                ?: throw BackupValidationException(
                    BackupValidationError.IO_ERROR,
                    "Unable to open destination output stream"
                )
            os.use { out ->
                out.write(encrypted)
                out.flush()
            }

            // Verify written SAF file can be reopened and authenticated with the password
            val verifiedBytes = appContext.contentResolver.openInputStream(destinationUri)?.use { ins ->
                BackupCrypto.readBoundedBackupStream(ins)
            } ?: throw BackupValidationException(
                BackupValidationError.STORAGE_WRITE_VERIFICATION_FAILED,
                "Could not re-read backup after write"
            )
            val verifiedDecrypted = BackupCrypto.decryptEnvelope(verifiedBytes, verifyPwCopy)
            val verifiedPayload = BackupJsonCodec.decodeAndValidate(
                BackupCrypto.decompressUtf8JsonBounded(verifiedDecrypted)
            )
            BackupExportResult(
                success = true,
                bytesWritten = verifiedBytes.size.toLong(),
                profileCount = verifiedPayload.profiles.size,
                verifiedDecryptable = true
            )
        } catch (e: BackupValidationException) {
            Log.w("LocalBackupManager", "Backup export validation error: ${e.error}")
            BackupExportResult(success = false, error = e.error)
        } catch (e: Exception) {
            Log.w("LocalBackupManager", "Backup export failed", e)
            BackupExportResult(success = false, error = BackupValidationError.IO_ERROR)
        } finally {
            Arrays.fill(exportPwCopy, '\u0000')
            Arrays.fill(verifyPwCopy, '\u0000')
            tempFile.delete()
            cleanupTempDirs()
        }
    }

    suspend fun inspectBackupFromUri(
        sourceUri: Uri,
        password: CharArray
    ): Result<Pair<BackupInspectionSummary, BackupPayload>> = withContext(Dispatchers.IO) {
        try {
            val rawBytes = appContext.contentResolver.openInputStream(sourceUri)?.use { ins ->
                BackupCrypto.readBoundedBackupStream(ins)
            } ?: throw BackupValidationException(
                BackupValidationError.IO_ERROR,
                "Unable to open selected backup file"
            )
            inspectBackupBytes(rawBytes, password)
        } catch (e: BackupValidationException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(
                BackupValidationException(BackupValidationError.IO_ERROR, "Failed reading backup file", e)
            )
        }
    }

    suspend fun inspectBackupBytes(
        rawBytes: ByteArray,
        password: CharArray
    ): Result<Pair<BackupInspectionSummary, BackupPayload>> = withContext(Dispatchers.IO) {
        try {
            val decrypted = BackupCrypto.decryptEnvelope(rawBytes, password)
            val jsonBytes = BackupCrypto.decompressUtf8JsonBounded(decrypted)
            val payload = BackupJsonCodec.decodeAndValidate(jsonBytes)
            val previews = payload.profiles.map { child ->
                val storyState = decodeStoryCompletedCountHint(child.storyPrefs)
                BackupProfilePreview(
                    originalProfileId = child.dbBundle.profile.profileId,
                    name = child.dbBundle.profile.name,
                    currentLevel = child.dbBundle.profile.currentLevel,
                    stars = child.dbBundle.profile.stars,
                    attemptsCount = child.dbBundle.learningAttempts.size,
                    masteredLettersCount = child.dbBundle.letters.count {
                        it.masteryPercent >= MasteryCalculator.MASTERY_THRESHOLD
                    },
                    completedStoriesCount = storyState,
                    gameSessionsCount = child.dbBundle.gameRecords.size
                )
            }
            val summary = BackupInspectionSummary(
                formatVersion = payload.formatVersion,
                appVersion = payload.appVersion,
                dbSchemaVersion = payload.dbSchemaVersion,
                createdAtEpochMs = payload.createdAtEpochMs,
                scope = payload.scope,
                parentLanguageTag = payload.parentLanguageTag,
                profiles = previews,
                totalSizeBytes = rawBytes.size.toLong()
            )
            Result.success(summary to payload)
        } catch (e: BackupValidationException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(
                BackupValidationException(
                    BackupValidationError.INVALID_SCHEMA_OR_INTEGRITY,
                    "Unexpected failure inspecting backup",
                    e
                )
            )
        }
    }

    suspend fun restoreFromUri(
        sourceUri: Uri,
        password: CharArray,
        mode: RestoreMode,
        sourceProfileIdForSingle: String? = null,
        targetProfileIdToReplace: String? = null,
        beforeRestorePause: suspend () -> Unit = {},
        afterRestoreSync: suspend (activeProfileId: String) -> Unit = {},
        failureInjection: BackupRestoreFailureInjection = BackupRestoreFailureInjection.NONE
    ): BackupRestoreResult = withContext(Dispatchers.IO) {
        val inspected = inspectBackupFromUri(sourceUri, password)
        val (_, payload) = inspected.getOrElse { err ->
            val mapped = (err as? BackupValidationException)?.error ?: BackupValidationError.IO_ERROR
            return@withContext BackupRestoreResult(success = false, error = mapped)
        }
        restoreValidatedPayload(
            payload = payload,
            mode = mode,
            sourceProfileIdForSingle = sourceProfileIdForSingle,
            targetProfileIdToReplace = targetProfileIdToReplace,
            beforeRestorePause = beforeRestorePause,
            afterRestoreSync = afterRestoreSync,
            failureInjection = failureInjection
        )
    }

    suspend fun restoreValidatedPayload(
        payload: BackupPayload,
        mode: RestoreMode,
        sourceProfileIdForSingle: String? = null,
        targetProfileIdToReplace: String? = null,
        beforeRestorePause: suspend () -> Unit = {},
        afterRestoreSync: suspend (activeProfileId: String) -> Unit = {},
        failureInjection: BackupRestoreFailureInjection = BackupRestoreFailureInjection.NONE
    ): BackupRestoreResult = withContext(Dispatchers.IO) {
        coordinator.runExclusive(markMaintenance = true) {
            beforeRestorePause()

            // Recover any earlier interrupted restore BEFORE capturing a new pre-restore snapshot
            if (hasUnresolvedRestoreJournal(appContext.filesDir)) {
                val recovery = recoverPendingRestoreJournalLocked(afterRestoreSync)
                if (recovery.status == RestoreJournalRecoveryStatus.RECOVERY_FAILED) {
                    return@runExclusive BackupRestoreResult(
                        success = false,
                        error = BackupValidationError.IO_ERROR,
                        rolledBackCleanly = false
                    )
                }
            }

            val journalId = UUID.randomUUID().toString()
            val preRestoreSnapshot: BackupPayload? = if (learningRepository.getAllProfilesOnce().isNotEmpty()) {
                capturePayloadLocked(BackupScope.ALL_PROFILES, null, System.currentTimeMillis())
            } else {
                null
            }

            try {
                // Step 1: Write durable encrypted snapshot + PREPARED state atomically BEFORE any live mutation
                if (preRestoreSnapshot != null) {
                    val plainCompressed = BackupCrypto.compressUtf8Json(
                        BackupJsonCodec.encodeToUtf8Json(preRestoreSnapshot)
                    )
                    val encryptedJournal = InternalKeystoreCipher.encrypt(plainCompressed, appContext.filesDir)
                    writeBytesAtomically(journalSnapshotFile(), encryptedJournal)
                } else {
                    journalSnapshotFile().delete()
                }
                writeJournalStateAtomically(
                    journalId = journalId,
                    phase = RestoreJournalPhase.PREPARED,
                    mode = mode,
                    hasPreRestoreSnapshot = preRestoreSnapshot != null
                )

                // Step 2: Transition to APPLYING atomically BEFORE mutating Room/DataStores
                writeJournalStateAtomically(
                    journalId = journalId,
                    phase = RestoreJournalPhase.APPLYING,
                    mode = mode,
                    hasPreRestoreSnapshot = preRestoreSnapshot != null
                )

                // Step 3: Execute restore mode
                val result = when (mode) {
                    RestoreMode.RESTORE_AS_NEW -> executeRestoreAsNew(
                        payload = payload,
                        failureInjection = failureInjection
                    )
                    RestoreMode.REPLACE_TARGET_PROFILE -> executeReplaceTargetProfile(
                        payload = payload,
                        sourceProfileId = sourceProfileIdForSingle,
                        targetProfileId = targetProfileIdToReplace,
                        failureInjection = failureInjection
                    )
                    RestoreMode.FULL_REPLACE -> executeFullRestore(
                        payload = payload,
                        failureInjection = failureInjection
                    )
                }

                result.resultingActiveProfileId?.let { activePid ->
                    afterRestoreSync(activePid)
                }

                // Step 4: Mark COMMITTED atomically, then clean up journal files
                writeJournalStateAtomically(
                    journalId = journalId,
                    phase = RestoreJournalPhase.COMMITTED,
                    mode = mode,
                    hasPreRestoreSnapshot = preRestoreSnapshot != null
                )
                cleanupCommittedJournalFiles()
                result
            } catch (e: Exception) {
                Log.w("LocalBackupManager", "Restore interrupted/failed; executing durable rollback", e)
                val rolledBack = withContext(NonCancellable) {
                    runCatching {
                        writeJournalStateAtomically(
                            journalId = journalId,
                            phase = RestoreJournalPhase.ROLLBACK_REQUIRED,
                            mode = mode,
                            hasPreRestoreSnapshot = preRestoreSnapshot != null
                        )
                        val snapshotToApply = preRestoreSnapshot ?: readPersistedJournalSnapshotIfExists()
                        val restoredActive = applyRollbackSnapshotLocked(snapshotToApply)
                        if (restoredActive != null) {
                            afterRestoreSync(restoredActive)
                        }
                        writeJournalStateAtomically(
                            journalId = journalId,
                            phase = RestoreJournalPhase.COMMITTED,
                            mode = mode,
                            hasPreRestoreSnapshot = snapshotToApply != null
                        )
                        cleanupCommittedJournalFiles()
                        true
                    }.onFailure { rbErr ->
                        // Keep unresolved journal files on disk so startup recovery retries on next boot
                        Log.e("LocalBackupManager", "Rollback failed; keeping journal on disk for startup recovery", rbErr)
                    }.getOrDefault(false)
                }

                val errorCode = (e as? BackupValidationException)?.error
                    ?: BackupValidationError.ROLLBACK_PERFORMED_AFTER_ERROR
                BackupRestoreResult(
                    success = false,
                    error = errorCode,
                    rolledBackCleanly = rolledBack
                )
            } finally {
                cleanupTempDirs()
            }
        }
    }

    /**
     * Checks `filesDir/restore_journal/` at app startup before profile migration/seeding.
     * - If `APPLYING`, `ROLLBACK_REQUIRED`, or an orphaned `journal_snapshot.enc` exists, rolls back Room & DataStores cleanly.
     * - If `PREPARED` (crashed before live writes) or `COMMITTED`, cleans stale journal files safely.
     * - Leaves unresolved journal intact if recovery itself fails so a subsequent boot can retry.
     */
    suspend fun recoverPendingRestoreJournalIfNeeded(
        afterRecoverSync: suspend (activeProfileId: String) -> Unit = {}
    ): RestoreJournalRecoveryResult = withContext(Dispatchers.IO) {
        coordinator.runExclusive(markMaintenance = true) {
            recoverPendingRestoreJournalLocked(afterRecoverSync)
        }
    }

    private suspend fun recoverPendingRestoreJournalLocked(
        afterRecoverSync: suspend (activeProfileId: String) -> Unit
    ): RestoreJournalRecoveryResult {
        val dir = File(appContext.filesDir, JOURNAL_DIR_NAME)
        if (!dir.exists()) {
            return RestoreJournalRecoveryResult(RestoreJournalRecoveryStatus.NO_PENDING_JOURNAL)
        }
        val stateFile = File(dir, JOURNAL_STATE_FILE)
        val snapshotFile = File(dir, JOURNAL_SNAPSHOT_FILE)

        if (!stateFile.exists() && !snapshotFile.exists()) {
            cleanupTempJournalFiles(dir)
            return RestoreJournalRecoveryResult(RestoreJournalRecoveryStatus.NO_PENDING_JOURNAL)
        }

        val parsedPhase = parseJournalPhase(stateFile)
        val hasSnapshot = snapshotFile.exists()

        // Live state was either never mutated (PREPARED) or already completed (COMMITTED)
        if (parsedPhase == RestoreJournalPhase.COMMITTED || parsedPhase == RestoreJournalPhase.PREPARED) {
            cleanupCommittedJournalFiles()
            return RestoreJournalRecoveryResult(RestoreJournalRecoveryStatus.CLEANED_STALE_JOURNAL)
        }

        // Otherwise: APPLYING, ROLLBACK_REQUIRED, or corrupt/missing state with an existing snapshot -> rollback!
        return runCatching {
            val snapshot = readPersistedJournalSnapshotIfExists()
            if (snapshot == null && hasSnapshot) {
                throw IllegalStateException("Snapshot file exists but could not be decoded")
            }
            val restoredActive = applyRollbackSnapshotLocked(snapshot)
            if (restoredActive != null) {
                afterRecoverSync(restoredActive)
            }
            writeJournalStateAtomically(
                journalId = readJournalId(stateFile) ?: UUID.randomUUID().toString(),
                phase = RestoreJournalPhase.COMMITTED,
                mode = RestoreMode.FULL_REPLACE,
                hasPreRestoreSnapshot = snapshot != null
            )
            cleanupCommittedJournalFiles()
            RestoreJournalRecoveryResult(
                status = RestoreJournalRecoveryStatus.ROLLED_BACK_FROM_JOURNAL,
                restoredActiveProfileId = restoredActive
            )
        }.getOrElse { err ->
            Log.e("LocalBackupManager", "Startup restore journal recovery failed; keeping journal intact", err)
            RestoreJournalRecoveryResult(RestoreJournalRecoveryStatus.RECOVERY_FAILED)
        }
    }

    private suspend fun applyRollbackSnapshotLocked(preRestoreSnapshot: BackupPayload?): String? {
        val existing = learningRepository.getAllProfilesOnce()
        existing.forEach { clearProfilePrefs(it.profileId) }
        audioPreferencesRepository.clearAllData()
        gamePreferencesRepository.clearAllData()
        readingPreferencesRepository.clearAllData()
        storyPreferencesRepository.clearAllData()
        screenTimePreferencesRepository.clearAllData()

        return if (preRestoreSnapshot != null) {
            val activePid = learningRepository.replaceDatabaseForFullRestore(
                bundles = preRestoreSnapshot.profiles.map { it.dbBundle },
                preferredActiveProfileId = preRestoreSnapshot.activeProfileId
            )
            preRestoreSnapshot.profiles.forEach { child ->
                writeProfilePrefs(child.dbBundle.profile.profileId, child)
            }
            parentSecurityRepository.restoreNonSecretParentSettings(
                parentLanguageTag = preRestoreSnapshot.parentLanguageTag,
                parentTextScale = preRestoreSnapshot.parentTextScale,
                activeProfileId = preRestoreSnapshot.activeProfileId ?: activePid
            )
            preRestoreSnapshot.activeProfileId ?: activePid
        } else {
            learningRepository.resetAllDatabaseData()
        }
    }

    private fun readPersistedJournalSnapshotIfExists(): BackupPayload? {
        val snapshotFile = journalSnapshotFile()
        if (!snapshotFile.exists()) return null
        val encrypted = snapshotFile.readBytes()
        val compressed = InternalKeystoreCipher.decrypt(encrypted, appContext.filesDir)
        val jsonBytes = BackupCrypto.decompressUtf8JsonBounded(compressed)
        return BackupJsonCodec.decodeAndValidate(jsonBytes)
    }

    private fun writeJournalStateAtomically(
        journalId: String,
        phase: RestoreJournalPhase,
        mode: RestoreMode,
        hasPreRestoreSnapshot: Boolean
    ) {
        val json = JSONObject().apply {
            put("journalId", journalId)
            put("phase", phase.name)
            put("mode", mode.name)
            put("hasPreRestoreSnapshot", hasPreRestoreSnapshot)
            put("updatedAtEpochMs", System.currentTimeMillis())
        }.toString().toByteArray(Charsets.UTF_8)
        writeBytesAtomically(journalStateFile(), json)
    }

    private fun writeBytesAtomically(target: File, bytes: ByteArray) {
        val parent = target.parentFile ?: journalDir()
        if (!parent.exists()) parent.mkdirs()
        val tmp = File(parent, "${target.name}.tmp")
        FileOutputStream(tmp).use { fos ->
            fos.write(bytes)
            fos.flush()
            runCatching { fos.fd.sync() }
        }
        if (target.exists() && !tmp.renameTo(target)) {
            target.delete()
            if (!tmp.renameTo(target)) {
                target.writeBytes(bytes)
                tmp.delete()
            }
        } else if (!tmp.renameTo(target) && !target.exists()) {
            target.writeBytes(bytes)
            tmp.delete()
        }
    }

    private fun cleanupCommittedJournalFiles() {
        val dir = File(appContext.filesDir, JOURNAL_DIR_NAME)
        if (!dir.exists()) return
        File(dir, JOURNAL_STATE_FILE).delete()
        File(dir, JOURNAL_SNAPSHOT_FILE).delete()
        cleanupTempJournalFiles(dir)
        if (dir.listFiles()?.isEmpty() == true) {
            dir.delete()
        }
    }

    private fun cleanupTempJournalFiles(dir: File) {
        dir.listFiles()?.forEach { f ->
            if (f.name.endsWith(".tmp")) {
                runCatching { f.delete() }
            }
        }
    }

    private fun parseJournalPhase(stateFile: File): RestoreJournalPhase? {
        if (!stateFile.exists()) return null
        return runCatching {
            val obj = JSONObject(stateFile.readText(Charsets.UTF_8))
            RestoreJournalPhase.valueOf(obj.optString("phase", ""))
        }.getOrNull()
    }

    private fun readJournalId(stateFile: File): String? {
        if (!stateFile.exists()) return null
        return runCatching {
            JSONObject(stateFile.readText(Charsets.UTF_8)).optString("journalId", "").ifBlank { null }
        }.getOrNull()
    }

    private suspend fun executeRestoreAsNew(
        payload: BackupPayload,
        failureInjection: BackupRestoreFailureInjection
    ): BackupRestoreResult {
        val existingIds = learningRepository.getAllProfilesOnce().map { it.profileId }.toMutableSet()
        val remappedChildren = payload.profiles.map { child ->
            val originalId = child.dbBundle.profile.profileId
            val targetId = if (originalId in existingIds || originalId == KidProfileEntity.DEFAULT_PROFILE_ID) {
                "child_${UUID.randomUUID()}".also { existingIds.add(it) }
            } else {
                originalId.also { existingIds.add(it) }
            }
            remapChildBundle(child, targetId)
        }

        val roomHook: (suspend () -> Unit)? = if (failureInjection == BackupRestoreFailureInjection.FAIL_IN_ROOM_TRANSACTION) {
            { throw IllegalStateException("Injected Room restore failure") }
        } else null

        learningRepository.insertNewProfilesDatabaseBundles(
            bundles = remappedChildren.map { it.dbBundle },
            beforeCommitHook = roomHook
        )

        remappedChildren.forEachIndexed { index, child ->
            if (failureInjection == BackupRestoreFailureInjection.FAIL_IN_DATASTORE_WRITE && index == 0) {
                throw IllegalStateException("Injected DataStore restore failure")
            }
            writeProfilePrefs(child.dbBundle.profile.profileId, child)
        }

        val currentActive = parentSecurityRepository.getStateOnce().activeProfileId
        return BackupRestoreResult(
            success = true,
            restoredProfileIds = remappedChildren.map { it.dbBundle.profile.profileId },
            resultingActiveProfileId = currentActive
        )
    }

    private suspend fun executeReplaceTargetProfile(
        payload: BackupPayload,
        sourceProfileId: String?,
        targetProfileId: String?,
        failureInjection: BackupRestoreFailureInjection
    ): BackupRestoreResult {
        val targetPid = targetProfileId?.takeIf { it.isNotBlank() }
            ?: throw BackupValidationException(
                BackupValidationError.MISSING_TARGET_PROFILE,
                "No target profile specified for replacement"
            )
        learningRepository.exportProfileBundleOnce(targetPid)
            ?: throw BackupValidationException(
                BackupValidationError.MISSING_TARGET_PROFILE,
                "Target profile $targetPid does not exist"
            )

        val chosenSource = if (sourceProfileId != null) {
            payload.profiles.firstOrNull { it.dbBundle.profile.profileId == sourceProfileId }
        } else {
            payload.profiles.firstOrNull()
        } ?: throw BackupValidationException(
            BackupValidationError.MISSING_TARGET_PROFILE,
            "Source profile not found in backup"
        )

        val remapped = remapChildBundle(chosenSource, targetPid)
        val roomHook: (suspend () -> Unit)? = if (failureInjection == BackupRestoreFailureInjection.FAIL_IN_ROOM_TRANSACTION) {
            { throw IllegalStateException("Injected Room replace failure") }
        } else null

        learningRepository.replaceSingleProfileDatabaseBundle(
            targetProfileId = targetPid,
            bundle = remapped.dbBundle,
            beforeCommitHook = roomHook
        )

        if (failureInjection == BackupRestoreFailureInjection.FAIL_IN_DATASTORE_WRITE) {
            throw IllegalStateException("Injected DataStore replace failure")
        }
        writeProfilePrefs(targetPid, remapped)

        val currentActive = parentSecurityRepository.getStateOnce().activeProfileId
        return BackupRestoreResult(
            success = true,
            restoredProfileIds = listOf(targetPid),
            resultingActiveProfileId = currentActive
        )
    }

    private suspend fun executeFullRestore(
        payload: BackupPayload,
        failureInjection: BackupRestoreFailureInjection
    ): BackupRestoreResult {
        val roomHook: (suspend () -> Unit)? = if (failureInjection == BackupRestoreFailureInjection.FAIL_IN_ROOM_TRANSACTION) {
            { throw IllegalStateException("Injected Room full restore failure") }
        } else null

        val previousProfiles = learningRepository.getAllProfilesOnce().map { it.profileId }

        val activePid = learningRepository.replaceDatabaseForFullRestore(
            bundles = payload.profiles.map { it.dbBundle },
            preferredActiveProfileId = payload.activeProfileId,
            beforeCommitHook = roomHook
        )

        if (failureInjection == BackupRestoreFailureInjection.FAIL_IN_DATASTORE_WRITE) {
            throw IllegalStateException("Injected DataStore full restore failure")
        }

        // Clear all per-profile keys cleanly and write exact backed up entries
        audioPreferencesRepository.clearAllData()
        gamePreferencesRepository.clearAllData()
        readingPreferencesRepository.clearAllData()
        storyPreferencesRepository.clearAllData()
        screenTimePreferencesRepository.clearAllData()

        previousProfiles.forEach { clearProfilePrefs(it) }
        payload.profiles.forEach { child ->
            writeProfilePrefs(child.dbBundle.profile.profileId, child)
        }
        parentSecurityRepository.restoreNonSecretParentSettings(
            parentLanguageTag = payload.parentLanguageTag,
            parentTextScale = payload.parentTextScale,
            activeProfileId = activePid
        )

        return BackupRestoreResult(
            success = true,
            restoredProfileIds = payload.profiles.map { it.dbBundle.profile.profileId },
            resultingActiveProfileId = activePid
        )
    }

    private suspend fun capturePayloadLocked(
        scope: BackupScope,
        targetProfileId: String?,
        nowMillis: Long
    ): BackupPayload {
        val dbBundles: List<ProfileDatabaseBundle> = when (scope) {
            BackupScope.ALL_PROFILES -> learningRepository.exportAllDatabaseBundlesOnce()
            BackupScope.SINGLE_PROFILE -> {
                val pid = targetProfileId?.takeIf { it.isNotBlank() }
                    ?: parentSecurityRepository.getStateOnce().activeProfileId
                listOfNotNull(learningRepository.exportProfileBundleOnce(pid))
            }
        }
        if (dbBundles.isEmpty()) {
            throw BackupValidationException(BackupValidationError.EMPTY_BACKUP, "No profiles found to export")
        }

        val children = dbBundles.map { bundle ->
            val pid = bundle.profile.profileId
            BackedUpChildProfile(
                dbBundle = bundle,
                audioPrefs = audioPreferencesRepository.exportProfilePreferencesSnapshot(pid),
                gamePrefs = gamePreferencesRepository.exportProfilePreferencesSnapshot(pid),
                readingPrefs = readingPreferencesRepository.exportProfilePreferencesSnapshot(pid),
                storyPrefs = storyPreferencesRepository.exportProfilePreferencesSnapshot(pid),
                screenTimePrefs = screenTimePreferencesRepository.exportProfilePreferencesSnapshot(pid)
            )
        }

        val (langTag, textScale) = if (scope == BackupScope.ALL_PROFILES) {
            parentSecurityRepository.exportNonSecretParentSettings()
        } else {
            null to null
        }
        val activePid = if (scope == BackupScope.ALL_PROFILES) {
            parentSecurityRepository.getStateOnce().activeProfileId
        } else {
            children.first().dbBundle.profile.profileId
        }

        return BackupPayload(
            formatVersion = BackupPayload.CURRENT_FORMAT_VERSION,
            appVersion = appVersion,
            dbSchemaVersion = BackupPayload.CURRENT_DB_SCHEMA_VERSION,
            createdAtEpochMs = nowMillis,
            scope = scope,
            activeProfileId = activePid,
            parentLanguageTag = langTag,
            parentTextScale = textScale,
            profiles = children
        )
    }

    private fun remapChildBundle(child: BackedUpChildProfile, newPid: String): BackedUpChildProfile {
        val oldDb = child.dbBundle
        val newDb = ProfileDatabaseBundle(
            profile = oldDb.profile.copy(profileId = newPid),
            letters = oldDb.letters.map { it.copy(profileId = newPid) },
            gameRecords = oldDb.gameRecords.map { it.copy(id = 0, profileId = newPid) },
            skillProgress = oldDb.skillProgress.map { it.copy(profileId = newPid) },
            learningAttempts = oldDb.learningAttempts.map { it.copy(profileId = newPid) },
            rewardClaims = oldDb.rewardClaims.map { it.copy(profileId = newPid) },
            handwritingAttempts = oldDb.handwritingAttempts.map { it.copy(profileId = newPid) },
            activitySessions = oldDb.activitySessions.map { it.copy(profileId = newPid) }
        )
        return child.copy(dbBundle = newDb)
    }

    private suspend fun writeProfilePrefs(pid: String, child: BackedUpChildProfile) {
        audioPreferencesRepository.replaceProfilePreferencesSnapshot(pid, child.audioPrefs)
        gamePreferencesRepository.replaceProfilePreferencesSnapshot(pid, child.gamePrefs)
        readingPreferencesRepository.replaceProfilePreferencesSnapshot(pid, child.readingPrefs)
        storyPreferencesRepository.replaceProfilePreferencesSnapshot(pid, child.storyPrefs)
        screenTimePreferencesRepository.replaceProfilePreferencesSnapshot(pid, child.screenTimePrefs)
    }

    private suspend fun clearProfilePrefs(pid: String) {
        audioPreferencesRepository.deleteProfileData(pid)
        gamePreferencesRepository.deleteProfileData(pid)
        readingPreferencesRepository.deleteProfileData(pid)
        storyPreferencesRepository.deleteProfileData(pid)
        screenTimePreferencesRepository.deleteProfileData(pid)
    }

    private fun decodeStoryCompletedCountHint(storyPrefs: org.json.JSONArray): Int {
        for (i in 0 until storyPrefs.length()) {
            val item = storyPrefs.optJSONObject(i) ?: continue
            if (item.optString("k") == "story_completed_ids") {
                return item.optJSONArray("v")?.length() ?: 0
            }
        }
        return 0
    }

    private fun cleanupTempDirs() {
        runCatching {
            stagingDir().listFiles()?.forEach { it.deleteRecursively() }
        }
    }

    companion object {
        const val JOURNAL_DIR_NAME = "restore_journal"
        const val JOURNAL_SNAPSHOT_FILE = "journal_snapshot.enc"
        const val JOURNAL_STATE_FILE = "journal_state.json"

        fun hasUnresolvedRestoreJournal(filesDir: File?): Boolean {
            if (filesDir == null) return false
            val dir = File(filesDir, JOURNAL_DIR_NAME)
            if (!dir.exists()) return false
            val snapshotFile = File(dir, JOURNAL_SNAPSHOT_FILE)
            val stateFile = File(dir, JOURNAL_STATE_FILE)
            if (!snapshotFile.exists() && !stateFile.exists()) return false

            if (stateFile.exists()) {
                val phase = runCatching {
                    val obj = JSONObject(stateFile.readText(Charsets.UTF_8))
                    RestoreJournalPhase.valueOf(obj.optString("phase", ""))
                }.getOrNull()
                return when (phase) {
                    RestoreJournalPhase.COMMITTED -> false
                    RestoreJournalPhase.PREPARED,
                    RestoreJournalPhase.APPLYING,
                    RestoreJournalPhase.ROLLBACK_REQUIRED,
                    null -> true
                }
            }
            return snapshotFile.exists()
        }

        private fun resolveAppVersion(context: Context): String {
            return runCatching {
                val info = context.packageManager.getPackageInfo(context.packageName, 0)
                info.versionName ?: "1.0"
            }.getOrDefault("1.0")
        }
    }
}
