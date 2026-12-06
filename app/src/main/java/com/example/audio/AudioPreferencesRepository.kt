package com.example.audio

import android.content.Context
import androidx.annotation.VisibleForTesting
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.local.KidProfileEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

private val Context.huroofiAudioDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "huroofi_audio_prefs"
)

class AudioPreferencesRepository private constructor(
    private val dataStore: DataStore<Preferences>
) {

    constructor(context: Context) : this(context.applicationContext.huroofiAudioDataStore)

    private object Keys {
        private const val LEGACY_INSTRUCTIONAL_ENABLED = "instructional_enabled"
        private const val LEGACY_CHARACTER_ENABLED = "character_enabled"
        private const val LEGACY_SFX_ENABLED = "sfx_enabled"
        private const val LEGACY_MUSIC_ENABLED = "music_enabled"
        private const val LEGACY_INSTRUCTIONAL_VOLUME = "instructional_volume"
        private const val LEGACY_CHARACTER_VOLUME = "character_volume"
        private const val LEGACY_SFX_VOLUME = "sfx_volume"
        private const val LEGACY_MUSIC_VOLUME = "music_volume"
        private const val LEGACY_MIC_RECORDING_PARENT_APPROVED = "mic_recording_parent_approved"
        private const val LEGACY_REDUCE_MOTION_ENABLED = "reduce_motion_enabled"
        private const val KEY_GENTLE_SOUND_MODE = "gentle_sound_mode"
        private const val KEY_REDUCE_VISUAL_EFFECTS = "reduce_visual_effects_enabled"

        val LEGACY_MIGRATED = booleanPreferencesKey("audio_prefs_legacy_migrated_v4")

        fun prefix(profileId: String): String = "p_${profileId}_"

        fun instructionalEnabled(pid: String) = booleanPreferencesKey("${prefix(pid)}$LEGACY_INSTRUCTIONAL_ENABLED")
        fun characterEnabled(pid: String) = booleanPreferencesKey("${prefix(pid)}$LEGACY_CHARACTER_ENABLED")
        fun sfxEnabled(pid: String) = booleanPreferencesKey("${prefix(pid)}$LEGACY_SFX_ENABLED")
        fun musicEnabled(pid: String) = booleanPreferencesKey("${prefix(pid)}$LEGACY_MUSIC_ENABLED")
        fun instructionalVolume(pid: String) = floatPreferencesKey("${prefix(pid)}$LEGACY_INSTRUCTIONAL_VOLUME")
        fun characterVolume(pid: String) = floatPreferencesKey("${prefix(pid)}$LEGACY_CHARACTER_VOLUME")
        fun sfxVolume(pid: String) = floatPreferencesKey("${prefix(pid)}$LEGACY_SFX_VOLUME")
        fun musicVolume(pid: String) = floatPreferencesKey("${prefix(pid)}$LEGACY_MUSIC_VOLUME")
        fun micRecordingParentApproved(pid: String) = booleanPreferencesKey("${prefix(pid)}$LEGACY_MIC_RECORDING_PARENT_APPROVED")
        fun reduceMotionEnabled(pid: String) = booleanPreferencesKey("${prefix(pid)}$LEGACY_REDUCE_MOTION_ENABLED")
        fun gentleSoundMode(pid: String) = booleanPreferencesKey("${prefix(pid)}$KEY_GENTLE_SOUND_MODE")
        fun reduceVisualEffects(pid: String) = booleanPreferencesKey("${prefix(pid)}$KEY_REDUCE_VISUAL_EFFECTS")

        val legacyBoolKeys = listOf(
            LEGACY_INSTRUCTIONAL_ENABLED to ::instructionalEnabled,
            LEGACY_CHARACTER_ENABLED to ::characterEnabled,
            LEGACY_SFX_ENABLED to ::sfxEnabled,
            LEGACY_MUSIC_ENABLED to ::musicEnabled,
            LEGACY_MIC_RECORDING_PARENT_APPROVED to ::micRecordingParentApproved,
            LEGACY_REDUCE_MOTION_ENABLED to ::reduceMotionEnabled
        )
        val legacyFloatKeys = listOf(
            LEGACY_INSTRUCTIONAL_VOLUME to ::instructionalVolume,
            LEGACY_CHARACTER_VOLUME to ::characterVolume,
            LEGACY_SFX_VOLUME to ::sfxVolume,
            LEGACY_MUSIC_VOLUME to ::musicVolume
        )
    }

    val settingsFlow: Flow<AudioSettingsState> =
        settingsFlowForProfile(KidProfileEntity.DEFAULT_PROFILE_ID)

    fun settingsFlowForProfile(profileId: String): Flow<AudioSettingsState> = dataStore.data
        .catch { err ->
            if (err is IOException) emit(emptyPreferences()) else throw err
        }
        .map { prefs ->
            AudioSettingsState(
                instructionalEnabled = prefs[Keys.instructionalEnabled(profileId)] ?: true,
                characterEnabled = prefs[Keys.characterEnabled(profileId)] ?: true,
                sfxEnabled = prefs[Keys.sfxEnabled(profileId)] ?: true,
                musicEnabled = prefs[Keys.musicEnabled(profileId)] ?: true,
                instructionalVolume = (prefs[Keys.instructionalVolume(profileId)] ?: 1.0f).coerceIn(0f, 1f),
                characterVolume = (prefs[Keys.characterVolume(profileId)] ?: 0.9f).coerceIn(0f, 1f),
                sfxVolume = (prefs[Keys.sfxVolume(profileId)] ?: 0.7f).coerceIn(0f, 1f),
                musicVolume = (prefs[Keys.musicVolume(profileId)] ?: 0.22f).coerceIn(0f, 1f),
                micRecordingParentApproved = prefs[Keys.micRecordingParentApproved(profileId)] ?: false,
                reduceMotionEnabled = prefs[Keys.reduceMotionEnabled(profileId)] ?: false,
                gentleSoundMode = prefs[Keys.gentleSoundMode(profileId)] ?: false,
                reduceVisualEffectsEnabled = prefs[Keys.reduceVisualEffects(profileId)] ?: false
            )
        }

    suspend fun migrateLegacyGlobalDataToProfileIfNeeded(
        targetProfileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ) {
        dataStore.edit { prefs ->
            if (prefs[Keys.LEGACY_MIGRATED] == true) return@edit
            Keys.legacyBoolKeys.forEach { (legacyName, targetFn) ->
                val legacyKey = booleanPreferencesKey(legacyName)
                val legacyVal = prefs[legacyKey]
                if (legacyVal != null) {
                    val targetKey = targetFn(targetProfileId)
                    if (prefs[targetKey] == null) prefs[targetKey] = legacyVal
                    prefs.remove(legacyKey)
                }
            }
            Keys.legacyFloatKeys.forEach { (legacyName, targetFn) ->
                val legacyKey = floatPreferencesKey(legacyName)
                val legacyVal = prefs[legacyKey]
                if (legacyVal != null) {
                    val targetKey = targetFn(targetProfileId)
                    if (prefs[targetKey] == null) prefs[targetKey] = legacyVal
                    prefs.remove(legacyKey)
                }
            }
            prefs[Keys.LEGACY_MIGRATED] = true
        }
    }

    suspend fun deleteProfileData(profileId: String) {
        val prefix = Keys.prefix(profileId)
        dataStore.edit { prefs: MutablePreferences ->
            val keysToRemove = prefs.asMap().keys.filter { it.name.startsWith(prefix) }
            keysToRemove.forEach { prefs.remove(it) }
        }
    }

    suspend fun clearAllData() {
        dataStore.edit { prefs ->
            prefs.clear()
            prefs[Keys.LEGACY_MIGRATED] = true
        }
    }

    suspend fun exportProfilePreferencesSnapshot(profileId: String): JSONArray {
        val prefs = dataStore.data.catch { err ->
            if (err is IOException) emit(emptyPreferences()) else throw err
        }.first()
        return encodePrefixedPreferencesSnapshot(prefs, Keys.prefix(profileId))
    }

    suspend fun replaceProfilePreferencesSnapshot(profileId: String, entries: JSONArray) {
        val prefix = Keys.prefix(profileId)
        dataStore.edit { prefs ->
            prefs.asMap().keys.filter { it.name.startsWith(prefix) }.forEach { prefs.remove(it) }
            applyPrefixedPreferencesSnapshot(prefs, prefix, entries)
        }
    }

    suspend fun setInstructionalEnabled(
        enabled: Boolean,
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ) {
        dataStore.edit { it[Keys.instructionalEnabled(profileId)] = enabled }
    }

    suspend fun setCharacterEnabled(
        enabled: Boolean,
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ) {
        dataStore.edit { it[Keys.characterEnabled(profileId)] = enabled }
    }

    suspend fun setSfxEnabled(
        enabled: Boolean,
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ) {
        dataStore.edit { it[Keys.sfxEnabled(profileId)] = enabled }
    }

    suspend fun setMusicEnabled(
        enabled: Boolean,
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ) {
        dataStore.edit { it[Keys.musicEnabled(profileId)] = enabled }
    }

    suspend fun setMicRecordingParentApproved(
        approved: Boolean,
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ) {
        dataStore.edit { it[Keys.micRecordingParentApproved(profileId)] = approved }
    }

    suspend fun setReduceMotionEnabled(
        enabled: Boolean,
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ) {
        dataStore.edit { it[Keys.reduceMotionEnabled(profileId)] = enabled }
    }

    suspend fun setGentleSoundMode(
        enabled: Boolean,
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ) {
        dataStore.edit { it[Keys.gentleSoundMode(profileId)] = enabled }
    }

    suspend fun setReduceVisualEffectsEnabled(
        enabled: Boolean,
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ) {
        dataStore.edit { it[Keys.reduceVisualEffects(profileId)] = enabled }
    }

    suspend fun setChannelVolumes(
        instructional: Float? = null,
        character: Float? = null,
        sfx: Float? = null,
        music: Float? = null,
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ) {
        dataStore.edit { prefs ->
            instructional?.let { prefs[Keys.instructionalVolume(profileId)] = it.coerceIn(0f, 1f) }
            character?.let { prefs[Keys.characterVolume(profileId)] = it.coerceIn(0f, 1f) }
            sfx?.let { prefs[Keys.sfxVolume(profileId)] = it.coerceIn(0f, 1f) }
            music?.let { prefs[Keys.musicVolume(profileId)] = it.coerceIn(0f, 1f) }
        }
    }

    suspend fun setQuickMuteToggle(
        enabled: Boolean,
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ) {
        dataStore.edit { prefs ->
            prefs[Keys.instructionalEnabled(profileId)] = enabled
            prefs[Keys.characterEnabled(profileId)] = enabled
            prefs[Keys.sfxEnabled(profileId)] = enabled
        }
    }

    companion object {
        @VisibleForTesting
        fun createForTesting(dataStore: DataStore<Preferences>): AudioPreferencesRepository {
            return AudioPreferencesRepository(dataStore)
        }

        internal fun encodePrefixedPreferencesSnapshot(prefs: Preferences, prefix: String): JSONArray {
            val arr = JSONArray()
            prefs.asMap().entries
                .filter { it.key.name.startsWith(prefix) }
                .sortedBy { it.key.name }
                .forEach { (key, value) ->
                    val suffix = key.name.removePrefix(prefix)
                    if (suffix.isBlank()) return@forEach
                    val obj = JSONObject()
                    obj.put("k", suffix)
                    when (value) {
                        is Boolean -> {
                            obj.put("t", "b")
                            obj.put("v", value)
                        }
                        is Int -> {
                            obj.put("t", "i")
                            obj.put("v", value)
                        }
                        is Long -> {
                            obj.put("t", "l")
                            obj.put("v", value)
                        }
                        is Float -> {
                            obj.put("t", "f")
                            obj.put("v", value.toDouble())
                        }
                        is String -> {
                            obj.put("t", "s")
                            obj.put("v", value)
                        }
                        is Set<*> -> {
                            obj.put("t", "ss")
                            val setArr = JSONArray()
                            value.filterIsInstance<String>().sorted().forEach { setArr.put(it) }
                            obj.put("v", setArr)
                        }
                        else -> return@forEach
                    }
                    arr.put(obj)
                }
            return arr
        }

        internal fun applyPrefixedPreferencesSnapshot(
            prefs: MutablePreferences,
            prefix: String,
            entries: JSONArray
        ) {
            for (i in 0 until entries.length()) {
                val obj = entries.optJSONObject(i) ?: continue
                val suffix = obj.optString("k", "").trim()
                if (suffix.isBlank() || suffix.length > 128) continue
                val fullName = "$prefix$suffix"
                when (obj.optString("t", "")) {
                    "b" -> prefs[booleanPreferencesKey(fullName)] = obj.optBoolean("v", false)
                    "i" -> prefs[intPreferencesKey(fullName)] = obj.optInt("v", 0)
                    "l" -> prefs[longPreferencesKey(fullName)] = obj.optLong("v", 0L)
                    "f" -> prefs[floatPreferencesKey(fullName)] = obj.optDouble("v", 0.0).toFloat()
                    "s" -> prefs[stringPreferencesKey(fullName)] = obj.optString("v", "")
                    "ss" -> {
                        val rawArr = obj.optJSONArray("v") ?: JSONArray()
                        val set = buildSet {
                            for (j in 0 until rawArr.length()) {
                                val item = rawArr.optString(j, "")
                                if (item.isNotBlank()) add(item)
                            }
                        }
                        prefs[stringSetPreferencesKey(fullName)] = set
                    }
                }
            }
        }
    }
}
