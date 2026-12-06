package com.example.backup

import android.content.Context
import com.example.audio.AudioPreferencesRepository
import com.example.audio.LocalVoiceRecorder
import com.example.data.repository.LearningRepository
import com.example.game.GamePreferencesRepository
import com.example.profile.ParentSecurityRepository
import com.example.profile.ScreenTimePreferencesRepository
import com.example.reading.ReadingPreferencesRepository
import com.example.story.StoryPreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class ProfileVoiceStorageInfo(
    val profileId: String,
    val name: String,
    val recordingsCount: Int,
    val bytes: Long
)

data class AppStorageBreakdown(
    val learningDatabaseBytes: Long = 0L,
    val preferencesBytes: Long = 0L,
    val savedVoiceBytes: Long = 0L,
    val tempFilesBytes: Long = 0L,
    val cacheBytes: Long = 0L,
    val perChildVoice: List<ProfileVoiceStorageInfo> = emptyList()
) {
    val totalLearningDataBytes: Long
        get() = learningDatabaseBytes + preferencesBytes

    val totalCleanableTempAndCacheBytes: Long
        get() = tempFilesBytes + cacheBytes

    val totalAppControlledBytes: Long
        get() = learningDatabaseBytes + preferencesBytes + savedVoiceBytes + tempFilesBytes + cacheBytes
}

/**
 * Computes real on-device storage usage and performs safe maintenance:
 * - Clean temporary & cache files without touching learning progress, rewards, customizations,
 *   or any active/unresolved restore recovery journal
 * - Delete saved local voice recordings for a single child profile
 * - Complete factory reset of all Room tables, DataStores, voice files, and temp/cache artifacts
 */
class StorageAndResetManager(
    private val context: Context,
    private val learningRepository: LearningRepository,
    private val audioPreferencesRepository: AudioPreferencesRepository,
    private val gamePreferencesRepository: GamePreferencesRepository,
    private val readingPreferencesRepository: ReadingPreferencesRepository,
    private val storyPreferencesRepository: StoryPreferencesRepository,
    private val screenTimePreferencesRepository: ScreenTimePreferencesRepository,
    private val parentSecurityRepository: ParentSecurityRepository,
    private val localVoiceRecorder: LocalVoiceRecorder,
    private val coordinator: DataOperationCoordinator = learningRepository.operationCoordinator
) {
    private val appContext = context.applicationContext

    suspend fun getAppStorageBreakdown(): AppStorageBreakdown = withContext(Dispatchers.IO) {
        val dbFile = appContext.getDatabasePath("huroofi_learning.db")
        val dbDir = dbFile.parentFile
        val dbBytes = if (dbDir != null && dbDir.exists()) {
            dbDir.listFiles()
                ?.filter { it.isFile && it.name.startsWith("huroofi_learning.db") }
                ?.sumOf { it.length() }
                ?: 0L
        } else {
            0L
        }

        val datastoreDir = File(appContext.filesDir, "datastore")
        val prefsBytes = directorySizeBytes(datastoreDir)

        val profiles = learningRepository.getAllProfilesOnce()
        val perChildVoice = profiles.map { profile ->
            ProfileVoiceStorageInfo(
                profileId = profile.profileId,
                name = profile.name,
                recordingsCount = localVoiceRecorder.getSavedRecordingsCountForProfile(profile.profileId),
                bytes = localVoiceRecorder.getSavedRecordingsSizeBytesForProfile(profile.profileId)
            )
        }
        val savedVoiceBytes = localVoiceRecorder.getAllSavedRecordingsSizeBytes()

        val tempVoiceBytes = localVoiceRecorder.getTempRecordingsSizeBytes()
        val stagingBytes = directorySizeBytes(File(appContext.cacheDir, "backup_staging"))
        val reportExportsBytes = directorySizeBytes(File(appContext.cacheDir, "report_exports"))
        // Never report an active/unresolved restore journal as cleanable temporary files
        val cleanableJournalBytes = if (LocalBackupManager.hasUnresolvedRestoreJournal(appContext.filesDir)) {
            0L
        } else {
            directorySizeBytes(File(appContext.filesDir, LocalBackupManager.JOURNAL_DIR_NAME))
        }
        val tempFilesBytes = tempVoiceBytes + stagingBytes + reportExportsBytes + cleanableJournalBytes

        val cacheDir = appContext.cacheDir
        val totalCacheAll = directorySizeBytes(cacheDir)
        val cacheTempIncluded = tempVoiceBytes + stagingBytes + reportExportsBytes
        val cacheBytes = (totalCacheAll - cacheTempIncluded).coerceAtLeast(0L)

        AppStorageBreakdown(
            learningDatabaseBytes = dbBytes,
            preferencesBytes = prefsBytes,
            savedVoiceBytes = savedVoiceBytes,
            tempFilesBytes = tempFilesBytes,
            cacheBytes = cacheBytes,
            perChildVoice = perChildVoice
        )
    }

    suspend fun cleanTemporaryAndCacheFiles(
        pauseAudioAndRecorder: suspend () -> Unit = {}
    ): Long = withContext(Dispatchers.IO) {
        coordinator.runExclusive(markMaintenance = true) {
            pauseAudioAndRecorder()
            val before = getAppStorageBreakdown().totalCleanableTempAndCacheBytes

            localVoiceRecorder.deleteTempRecording()
            appContext.cacheDir.listFiles()?.forEach { child ->
                if (child.name == "datastore") return@forEach
                runCatching { child.deleteRecursively() }
            }
            // Only remove committed/stale leftover journal files; NEVER delete unresolved journals
            if (!LocalBackupManager.hasUnresolvedRestoreJournal(appContext.filesDir)) {
                val journalDir = File(appContext.filesDir, LocalBackupManager.JOURNAL_DIR_NAME)
                if (journalDir.exists()) {
                    journalDir.listFiles()?.forEach { child ->
                        if (child.name != ".journal_local.key") {
                            runCatching { child.deleteRecursively() }
                        }
                    }
                    if (journalDir.listFiles()?.isEmpty() == true) {
                        runCatching { journalDir.delete() }
                    }
                }
            }

            val after = getAppStorageBreakdown().totalCleanableTempAndCacheBytes
            (before - after).coerceAtLeast(0L)
        }
    }

    suspend fun deleteSavedRecordingsForProfile(
        profileId: String,
        pauseAudioAndRecorder: suspend () -> Unit = {}
    ) = withContext(Dispatchers.IO) {
        coordinator.runExclusive(markMaintenance = true) {
            pauseAudioAndRecorder()
            localVoiceRecorder.deleteAllSavedParentRecordings(profileId)
        }
    }

    suspend fun executeFullFactoryReset(
        pauseActiveOperations: suspend () -> Unit = {},
        afterResetSync: suspend (defaultProfileId: String) -> Unit = {}
    ): String = withContext(Dispatchers.IO) {
        coordinator.runExclusive(markMaintenance = true) {
            pauseActiveOperations()

            localVoiceRecorder.deleteTempRecording()
            val rootSavedVoice = File(appContext.filesDir, "parent_saved_voice")
            if (rootSavedVoice.exists()) {
                runCatching { rootSavedVoice.deleteRecursively() }
            }
            File(appContext.filesDir, LocalBackupManager.JOURNAL_DIR_NAME).takeIf { it.exists() }?.let {
                runCatching { it.deleteRecursively() }
            }

            val defaultId = learningRepository.resetAllDatabaseData()

            audioPreferencesRepository.clearAllData()
            gamePreferencesRepository.clearAllData()
            readingPreferencesRepository.clearAllData()
            storyPreferencesRepository.clearAllData()
            screenTimePreferencesRepository.clearAllData()
            parentSecurityRepository.resetAllForFactoryReset()

            appContext.cacheDir.listFiles()?.forEach { child ->
                if (child.name == "datastore") return@forEach
                runCatching { child.deleteRecursively() }
            }

            afterResetSync(defaultId)
            defaultId
        }
    }

    private fun directorySizeBytes(dir: File): Long {
        if (!dir.exists()) return 0L
        if (dir.isFile) return dir.length()
        return dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }
}
