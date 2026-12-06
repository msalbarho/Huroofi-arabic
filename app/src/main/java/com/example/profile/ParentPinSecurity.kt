package com.example.profile

import android.content.Context
import androidx.annotation.VisibleForTesting
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.backup.BackupCrypto
import com.example.data.local.KidProfileEntity
import com.example.localization.ParentSupportedLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import android.util.Base64
import java.io.IOException
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Arrays

/**
 * Cryptographic helper for optional local Parent PIN protection.
 * Uses per-device random 16-byte salt + PBKDF2WithHmacSHA256 (120,000 iterations by default,
 * with RFC 8018 HmacSHA256 fallback on API 24-25) and constant-time comparison.
 * Continues verifying legacy unprefixed 12,000-iteration PBKDF2 hashes so existing parents
 * are seamlessly upgraded on login. Never stores or exposes a plaintext PIN.
 */
object ParentPinCrypto {
    private const val SALT_BYTES = 16
    const val CURRENT_VERSION_PREFIX = "v2"
    const val CURRENT_ITERATIONS = 120_000
    const val LEGACY_ITERATIONS = 12_000
    private const val MIN_ITERATIONS = 10_000
    private const val MAX_ITERATIONS = 250_000
    private const val KEY_LENGTH_BITS = 256
    private val secureRandom = SecureRandom()

    fun isValidPinFormat(pin: String): Boolean {
        return pin.length in 4..6 && pin.all { it in '0'..'9' }
    }

    fun generateSaltBase64(): String {
        val bytes = ByteArray(SALT_BYTES)
        secureRandom.nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    fun hashPin(pin: String, saltBase64: String): String {
        return hashPinWithIterations(pin, saltBase64, CURRENT_ITERATIONS, versioned = true)
    }

    @VisibleForTesting
    internal fun hashPinLegacy(pin: String, saltBase64: String): String {
        return hashPinWithIterations(pin, saltBase64, LEGACY_ITERATIONS, versioned = false)
    }

    private fun hashPinWithIterations(
        pin: String,
        saltBase64: String,
        iterations: Int,
        versioned: Boolean
    ): String {
        val salt = Base64.decode(saltBase64, Base64.NO_WRAP)
        val pinChars = pin.toCharArray()
        val derived = try {
            BackupCrypto.derivePbkdf2HmacSha256(pinChars, salt, iterations, KEY_LENGTH_BITS)
        } finally {
            Arrays.fill(pinChars, '\u0000')
            Arrays.fill(salt, 0.toByte())
        }
        val hashB64 = try {
            Base64.encodeToString(derived, Base64.NO_WRAP)
        } finally {
            Arrays.fill(derived, 0.toByte())
        }
        return if (versioned) {
            "$CURRENT_VERSION_PREFIX:$iterations:$hashB64"
        } else {
            hashB64
        }
    }

    fun needsRehash(storedHash: String): Boolean {
        if (!storedHash.startsWith("$CURRENT_VERSION_PREFIX:")) return true
        val parts = storedHash.split(":")
        if (parts.size != 3) return true
        val iterations = parts[1].toIntOrNull() ?: return true
        return iterations < CURRENT_ITERATIONS
    }

    fun verifyPin(candidatePin: String, expectedHash: String, saltBase64: String): Boolean {
        if (!isValidPinFormat(candidatePin)) return false
        if (expectedHash.isBlank() || saltBase64.isBlank()) return false
        val pinChars = candidatePin.toCharArray()
        val salt = runCatching { Base64.decode(saltBase64, Base64.NO_WRAP) }.getOrNull() ?: return false
        return try {
            val (iterations, expectedBytes) = if (expectedHash.startsWith("$CURRENT_VERSION_PREFIX:")) {
                val parts = expectedHash.split(":")
                if (parts.size != 3) return false
                val parsedIter = parts[1].toIntOrNull() ?: return false
                if (parsedIter !in MIN_ITERATIONS..MAX_ITERATIONS) return false
                parsedIter to Base64.decode(parts[2], Base64.NO_WRAP)
            } else {
                LEGACY_ITERATIONS to Base64.decode(expectedHash, Base64.NO_WRAP)
            }
            val computed = BackupCrypto.derivePbkdf2HmacSha256(pinChars, salt, iterations, KEY_LENGTH_BITS)
            try {
                MessageDigest.isEqual(computed, expectedBytes)
            } finally {
                Arrays.fill(computed, 0.toByte())
                Arrays.fill(expectedBytes, 0.toByte())
            }
        } catch (_: Exception) {
            false
        } finally {
            Arrays.fill(pinChars, '\u0000')
            Arrays.fill(salt, 0.toByte())
        }
    }
}

sealed class PinVerificationResult {
    object Success : PinVerificationResult()
    data class Invalid(
        val failedAttempts: Int,
        val attemptsRemainingBeforeLockout: Int
    ) : PinVerificationResult()
    data class LockedOut(
        val remainingSeconds: Int,
        val lockoutUntilEpochMs: Long
    ) : PinVerificationResult()
}

data class ParentSecurityState(
    val activeProfileId: String = KidProfileEntity.DEFAULT_PROFILE_ID,
    val isPinEnabled: Boolean = false,
    val pinHash: String = "",
    val pinSalt: String = "",
    val legacyMigrationDone: Boolean = false,
    val pinFailedAttempts: Int = 0,
    val pinLockoutUntilEpochMs: Long = 0L,
    val pinLockoutLevel: Int = 0,
    val parentLanguageTag: String? = null,
    val parentTextScale: Float = 1.0f
) {
    val resolvedParentLanguage: ParentSupportedLanguage
        get() = ParentSupportedLanguage.fromTagOrNull(parentLanguageTag)
            ?: ParentSupportedLanguage.detectFromDeviceLocale()
}

private val Context.huroofiParentSecurityDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "huroofi_parent_security_prefs"
)

class ParentSecurityRepository private constructor(
    private val dataStore: DataStore<Preferences>
) {
    constructor(context: Context) : this(context.applicationContext.huroofiParentSecurityDataStore)

    private object Keys {
        val ACTIVE_PROFILE_ID = stringPreferencesKey("active_child_profile_id")
        val PIN_ENABLED = booleanPreferencesKey("parent_pin_enabled")
        val PIN_HASH = stringPreferencesKey("parent_pin_hash")
        val PIN_SALT = stringPreferencesKey("parent_pin_salt")
        val LEGACY_MIGRATION_DONE = booleanPreferencesKey("legacy_phase09_migration_done")
        val PIN_FAILED_ATTEMPTS = intPreferencesKey("parent_pin_failed_attempts")
        val PIN_LOCKOUT_UNTIL_EPOCH_MS = longPreferencesKey("parent_pin_lockout_until_epoch_ms")
        val PIN_LOCKOUT_LEVEL = intPreferencesKey("parent_pin_lockout_level")
        val PARENT_LANGUAGE_TAG = stringPreferencesKey("parent_dashboard_language_tag")
        val PARENT_TEXT_SCALE = floatPreferencesKey("parent_dashboard_text_scale")
    }

    val securityStateFlow: Flow<ParentSecurityState> = dataStore.data
        .catch { err ->
            if (err is IOException) emit(emptyPreferences()) else throw err
        }
        .map { prefs ->
            val enabled = prefs[Keys.PIN_ENABLED] ?: false
            val hash = prefs[Keys.PIN_HASH].orEmpty()
            val salt = prefs[Keys.PIN_SALT].orEmpty()
            ParentSecurityState(
                activeProfileId = prefs[Keys.ACTIVE_PROFILE_ID]
                    ?.takeIf { it.isNotBlank() }
                    ?: KidProfileEntity.DEFAULT_PROFILE_ID,
                isPinEnabled = enabled && hash.isNotBlank() && salt.isNotBlank(),
                pinHash = hash,
                pinSalt = salt,
                legacyMigrationDone = prefs[Keys.LEGACY_MIGRATION_DONE] ?: false,
                pinFailedAttempts = (prefs[Keys.PIN_FAILED_ATTEMPTS] ?: 0).coerceAtLeast(0),
                pinLockoutUntilEpochMs = (prefs[Keys.PIN_LOCKOUT_UNTIL_EPOCH_MS] ?: 0L).coerceAtLeast(0L),
                pinLockoutLevel = (prefs[Keys.PIN_LOCKOUT_LEVEL] ?: 0).coerceAtLeast(0),
                parentLanguageTag = prefs[Keys.PARENT_LANGUAGE_TAG]?.takeIf { it.isNotBlank() },
                parentTextScale = (prefs[Keys.PARENT_TEXT_SCALE] ?: 1.0f).coerceIn(1.0f, 1.3f)
            )
        }

    val activeProfileIdFlow: Flow<String> = securityStateFlow.map { it.activeProfileId }
    val isPinEnabledFlow: Flow<Boolean> = securityStateFlow.map { it.isPinEnabled }
    val parentLanguageFlow: Flow<ParentSupportedLanguage> = securityStateFlow.map { it.resolvedParentLanguage }
    val parentTextScaleFlow: Flow<Float> = securityStateFlow.map { it.parentTextScale }

    suspend fun getStateOnce(): ParentSecurityState = securityStateFlow.first()

    suspend fun setActiveProfileId(profileId: String) {
        if (profileId.isBlank()) return
        dataStore.edit { prefs ->
            prefs[Keys.ACTIVE_PROFILE_ID] = profileId
        }
    }

    suspend fun setParentLanguage(language: ParentSupportedLanguage) {
        dataStore.edit { prefs ->
            prefs[Keys.PARENT_LANGUAGE_TAG] = language.tag
        }
    }

    suspend fun setParentTextScale(scale: Float) {
        dataStore.edit { prefs ->
            prefs[Keys.PARENT_TEXT_SCALE] = scale.coerceIn(1.0f, 1.3f)
        }
    }

    suspend fun ensureDefaultLanguageDetected(detected: ParentSupportedLanguage = ParentSupportedLanguage.detectFromDeviceLocale()) {
        dataStore.edit { prefs ->
            if (prefs[Keys.PARENT_LANGUAGE_TAG].isNullOrBlank()) {
                prefs[Keys.PARENT_LANGUAGE_TAG] = detected.tag
            }
        }
    }

    suspend fun setParentPin(pin: String): Boolean {
        if (!ParentPinCrypto.isValidPinFormat(pin)) return false
        val salt = ParentPinCrypto.generateSaltBase64()
        val hash = ParentPinCrypto.hashPin(pin, salt)
        dataStore.edit { prefs ->
            prefs[Keys.PIN_SALT] = salt
            prefs[Keys.PIN_HASH] = hash
            prefs[Keys.PIN_ENABLED] = true
            prefs[Keys.PIN_FAILED_ATTEMPTS] = 0
            prefs[Keys.PIN_LOCKOUT_UNTIL_EPOCH_MS] = 0L
            prefs[Keys.PIN_LOCKOUT_LEVEL] = 0
        }
        return true
    }

    suspend fun verifyParentPin(
        candidatePin: String,
        nowEpochMs: Long = System.currentTimeMillis()
    ): Boolean {
        return verifyParentPinDetailed(candidatePin, nowEpochMs) is PinVerificationResult.Success
    }

    suspend fun verifyParentPinDetailed(
        candidatePin: String,
        nowEpochMs: Long = System.currentTimeMillis()
    ): PinVerificationResult {
        val state = getStateOnce()
        if (!state.isPinEnabled) {
            return PinVerificationResult.Invalid(failedAttempts = 0, attemptsRemainingBeforeLockout = MAX_ATTEMPTS_BEFORE_LOCKOUT)
        }

        // Guard against clock skew or future lockout beyond max window (5 min)
        val effectiveLockoutUntil = state.pinLockoutUntilEpochMs.coerceAtMost(nowEpochMs + MAX_LOCKOUT_DURATION_MS)
        if (effectiveLockoutUntil > nowEpochMs) {
            val remainingSec = (((effectiveLockoutUntil - nowEpochMs) + 999L) / 1000L).toInt().coerceAtLeast(1)
            return PinVerificationResult.LockedOut(
                remainingSeconds = remainingSec,
                lockoutUntilEpochMs = effectiveLockoutUntil
            )
        }

        val isMatch = ParentPinCrypto.verifyPin(candidatePin, state.pinHash, state.pinSalt)
        if (isMatch) {
            val upgradedCredentials = if (ParentPinCrypto.needsRehash(state.pinHash)) {
                val newSalt = ParentPinCrypto.generateSaltBase64()
                val newHash = ParentPinCrypto.hashPin(candidatePin, newSalt)
                newSalt to newHash
            } else null

            dataStore.edit { prefs ->
                prefs[Keys.PIN_FAILED_ATTEMPTS] = 0
                prefs[Keys.PIN_LOCKOUT_UNTIL_EPOCH_MS] = 0L
                prefs[Keys.PIN_LOCKOUT_LEVEL] = 0
                if (upgradedCredentials != null) {
                    prefs[Keys.PIN_SALT] = upgradedCredentials.first
                    prefs[Keys.PIN_HASH] = upgradedCredentials.second
                }
            }
            return PinVerificationResult.Success
        }

        val nextFailed = state.pinFailedAttempts + 1
        return if (nextFailed >= MAX_ATTEMPTS_BEFORE_LOCKOUT) {
            val nextLevel = (state.pinLockoutLevel + 1).coerceAtMost(4)
            val lockoutDurationMs = (BASE_LOCKOUT_DURATION_MS * (1L shl (nextLevel - 1)))
                .coerceAtMost(MAX_LOCKOUT_DURATION_MS)
            val lockoutUntil = nowEpochMs + lockoutDurationMs
            dataStore.edit { prefs ->
                prefs[Keys.PIN_FAILED_ATTEMPTS] = 0
                prefs[Keys.PIN_LOCKOUT_LEVEL] = nextLevel
                prefs[Keys.PIN_LOCKOUT_UNTIL_EPOCH_MS] = lockoutUntil
            }
            val remainingSec = ((lockoutDurationMs + 999L) / 1000L).toInt().coerceAtLeast(1)
            PinVerificationResult.LockedOut(
                remainingSeconds = remainingSec,
                lockoutUntilEpochMs = lockoutUntil
            )
        } else {
            dataStore.edit { prefs ->
                prefs[Keys.PIN_FAILED_ATTEMPTS] = nextFailed
                prefs[Keys.PIN_LOCKOUT_UNTIL_EPOCH_MS] = 0L
            }
            PinVerificationResult.Invalid(
                failedAttempts = nextFailed,
                attemptsRemainingBeforeLockout = (MAX_ATTEMPTS_BEFORE_LOCKOUT - nextFailed).coerceAtLeast(1)
            )
        }
    }

    suspend fun clearParentPin() {
        dataStore.edit { prefs ->
            prefs[Keys.PIN_ENABLED] = false
            prefs.remove(Keys.PIN_HASH)
            prefs.remove(Keys.PIN_SALT)
            prefs[Keys.PIN_FAILED_ATTEMPTS] = 0
            prefs[Keys.PIN_LOCKOUT_UNTIL_EPOCH_MS] = 0L
            prefs[Keys.PIN_LOCKOUT_LEVEL] = 0
        }
    }

    suspend fun isLegacyMigrationDone(): Boolean = getStateOnce().legacyMigrationDone

    suspend fun markLegacyMigrationDone() {
        dataStore.edit { prefs ->
            prefs[Keys.LEGACY_MIGRATION_DONE] = true
        }
    }

    /**
     * Non-secret settings safe to include in full encrypted user backups.
     * NEVER exports PIN hashes, salts, lockout counters, or internal migration flags.
     */
    suspend fun exportNonSecretParentSettings(): Pair<String?, Float> {
        val state = getStateOnce()
        return state.parentLanguageTag to state.parentTextScale
    }

    suspend fun restoreNonSecretParentSettings(
        parentLanguageTag: String?,
        parentTextScale: Float?,
        activeProfileId: String? = null
    ) {
        dataStore.edit { prefs ->
            val validLang = ParentSupportedLanguage.fromTagOrNull(parentLanguageTag)
            if (validLang != null) {
                prefs[Keys.PARENT_LANGUAGE_TAG] = validLang.tag
            }
            if (parentTextScale != null) {
                prefs[Keys.PARENT_TEXT_SCALE] = parentTextScale.coerceIn(1.0f, 1.3f)
            }
            if (!activeProfileId.isNullOrBlank()) {
                prefs[Keys.ACTIVE_PROFILE_ID] = activeProfileId
            }
        }
    }

    suspend fun resetAllForFactoryReset() {
        dataStore.edit { prefs ->
            prefs.clear()
            prefs[Keys.LEGACY_MIGRATION_DONE] = true
            prefs[Keys.ACTIVE_PROFILE_ID] = KidProfileEntity.DEFAULT_PROFILE_ID
        }
    }

    companion object {
        const val MAX_ATTEMPTS_BEFORE_LOCKOUT = 5
        const val BASE_LOCKOUT_DURATION_MS = 30_000L
        const val MAX_LOCKOUT_DURATION_MS = 240_000L

        @VisibleForTesting
        fun createForTesting(dataStore: DataStore<Preferences>): ParentSecurityRepository {
            return ParentSecurityRepository(dataStore)
        }
    }
}
