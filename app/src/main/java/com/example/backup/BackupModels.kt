package com.example.backup

import com.example.data.repository.ProfileDatabaseBundle
import org.json.JSONArray

enum class BackupScope {
    ALL_PROFILES,
    SINGLE_PROFILE
}

enum class RestoreMode {
    RESTORE_AS_NEW,
    REPLACE_TARGET_PROFILE,
    FULL_REPLACE
}

enum class BackupValidationError {
    EMPTY_PASSWORD,
    CORRUPT_HEADER,
    UNSUPPORTED_FORMAT_VERSION,
    FILE_TOO_LARGE,
    WRONG_PASSWORD_OR_TAMPERED,
    DECOMPRESSION_LIMIT_EXCEEDED,
    INVALID_SCHEMA_OR_INTEGRITY,
    EMPTY_BACKUP,
    MISSING_TARGET_PROFILE,
    STORAGE_WRITE_VERIFICATION_FAILED,
    ROLLBACK_PERFORMED_AFTER_ERROR,
    IO_ERROR
}

class BackupValidationException(
    val error: BackupValidationError,
    message: String,
    cause: Throwable? = null
) : Exception(message, cause)

data class BackedUpChildProfile(
    val dbBundle: ProfileDatabaseBundle,
    val audioPrefs: JSONArray,
    val gamePrefs: JSONArray,
    val readingPrefs: JSONArray,
    val storyPrefs: JSONArray,
    val screenTimePrefs: JSONArray
)

data class BackupPayload(
    val formatVersion: Int = CURRENT_FORMAT_VERSION,
    val appVersion: String,
    val dbSchemaVersion: Int = CURRENT_DB_SCHEMA_VERSION,
    val createdAtEpochMs: Long,
    val scope: BackupScope,
    val activeProfileId: String?,
    val parentLanguageTag: String?,
    val parentTextScale: Float?,
    val profiles: List<BackedUpChildProfile>
) {
    companion object {
        const val CURRENT_FORMAT_VERSION = 1
        const val CURRENT_DB_SCHEMA_VERSION = 5
    }
}

data class BackupProfilePreview(
    val originalProfileId: String,
    val name: String,
    val currentLevel: Int,
    val stars: Int,
    val attemptsCount: Int,
    val masteredLettersCount: Int,
    val completedStoriesCount: Int,
    val gameSessionsCount: Int
)

data class BackupInspectionSummary(
    val formatVersion: Int,
    val appVersion: String,
    val dbSchemaVersion: Int,
    val createdAtEpochMs: Long,
    val scope: BackupScope,
    val parentLanguageTag: String?,
    val profiles: List<BackupProfilePreview>,
    val totalSizeBytes: Long
)

data class BackupExportResult(
    val success: Boolean,
    val error: BackupValidationError? = null,
    val bytesWritten: Long = 0L,
    val profileCount: Int = 0,
    val verifiedDecryptable: Boolean = false
)

data class BackupRestoreResult(
    val success: Boolean,
    val error: BackupValidationError? = null,
    val restoredProfileIds: List<String> = emptyList(),
    val resultingActiveProfileId: String? = null,
    val rolledBackCleanly: Boolean = false
)

enum class BackupRestoreFailureInjection {
    NONE,
    FAIL_IN_ROOM_TRANSACTION,
    FAIL_IN_DATASTORE_WRITE
}

enum class RestoreJournalPhase {
    PREPARED,
    APPLYING,
    ROLLBACK_REQUIRED,
    COMMITTED
}

enum class RestoreJournalRecoveryStatus {
    NO_PENDING_JOURNAL,
    CLEANED_STALE_JOURNAL,
    ROLLED_BACK_FROM_JOURNAL,
    RECOVERY_FAILED
}

data class RestoreJournalRecoveryResult(
    val status: RestoreJournalRecoveryStatus,
    val restoredActiveProfileId: String? = null
)
