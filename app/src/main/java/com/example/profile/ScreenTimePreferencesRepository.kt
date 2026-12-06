package com.example.profile

import android.content.Context
import androidx.annotation.VisibleForTesting
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.local.KidProfileEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import java.io.IOException
import java.time.Instant
import java.time.ZoneId

data class ScreenTimeSettingsState(
    val isEnabled: Boolean = false,
    val suggestedSessionMinutes: Int = 15, // 0 = unlimited
    val dailyLimitMinutes: Int = 30,       // 0 = unlimited
    val breakReminderEnabled: Boolean = true,
    val extensionDateKey: String = "",
    val dailyExtensionMinutes: Int = 0
) {
    fun effectiveDailyLimitMinutes(todayDateKey: String): Int {
        if (!isEnabled || dailyLimitMinutes <= 0) return 0
        val ext = if (extensionDateKey == todayDateKey) dailyExtensionMinutes.coerceAtLeast(0) else 0
        return dailyLimitMinutes + ext
    }
}

private val Context.huroofiScreenTimeDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "huroofi_screen_time_prefs"
)

class ScreenTimePreferencesRepository private constructor(
    private val dataStore: DataStore<Preferences>
) {
    constructor(context: Context) : this(context.applicationContext.huroofiScreenTimeDataStore)

    private object Keys {
        fun prefix(profileId: String) = "p_${profileId}_"
        fun enabled(pid: String) = booleanPreferencesKey("${prefix(pid)}st_enabled")
        fun sessionLimitMin(pid: String) = intPreferencesKey("${prefix(pid)}st_session_min")
        fun dailyLimitMin(pid: String) = intPreferencesKey("${prefix(pid)}st_daily_min")
        fun breakReminder(pid: String) = booleanPreferencesKey("${prefix(pid)}st_break_reminder")
        fun extensionDateKey(pid: String) = stringPreferencesKey("${prefix(pid)}st_ext_date")
        fun dailyExtensionMin(pid: String) = intPreferencesKey("${prefix(pid)}st_ext_min")
    }

    fun settingsFlowForProfile(profileId: String): Flow<ScreenTimeSettingsState> = dataStore.data
        .catch { err ->
            if (err is IOException) emit(emptyPreferences()) else throw err
        }
        .map { prefs ->
            ScreenTimeSettingsState(
                isEnabled = prefs[Keys.enabled(profileId)] ?: false,
                suggestedSessionMinutes = (prefs[Keys.sessionLimitMin(profileId)] ?: 15).coerceAtLeast(0),
                dailyLimitMinutes = (prefs[Keys.dailyLimitMin(profileId)] ?: 30).coerceAtLeast(0),
                breakReminderEnabled = prefs[Keys.breakReminder(profileId)] ?: true,
                extensionDateKey = prefs[Keys.extensionDateKey(profileId)].orEmpty(),
                dailyExtensionMinutes = (prefs[Keys.dailyExtensionMin(profileId)] ?: 0).coerceAtLeast(0)
            )
        }

    suspend fun setScreenTimeEnabled(enabled: Boolean, profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID) {
        dataStore.edit { it[Keys.enabled(profileId)] = enabled }
    }

    suspend fun setSuggestedSessionMinutes(minutes: Int, profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID) {
        dataStore.edit { it[Keys.sessionLimitMin(profileId)] = minutes.coerceIn(0, 120) }
    }

    suspend fun setDailyLimitMinutes(minutes: Int, profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID) {
        dataStore.edit { it[Keys.dailyLimitMin(profileId)] = minutes.coerceIn(0, 240) }
    }

    suspend fun setBreakReminderEnabled(enabled: Boolean, profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID) {
        dataStore.edit { it[Keys.breakReminder(profileId)] = enabled }
    }

    suspend fun grantDailyExtension(
        extraMinutes: Int,
        nowMillis: Long = System.currentTimeMillis(),
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ) {
        if (extraMinutes <= 0) return
        val todayKey = dateKeyForEpoch(nowMillis)
        dataStore.edit { prefs ->
            val currentDate = prefs[Keys.extensionDateKey(profileId)].orEmpty()
            val prevExt = if (currentDate == todayKey) (prefs[Keys.dailyExtensionMin(profileId)] ?: 0) else 0
            prefs[Keys.extensionDateKey(profileId)] = todayKey
            prefs[Keys.dailyExtensionMin(profileId)] = (prevExt + extraMinutes).coerceAtMost(240)
        }
    }

    suspend fun deleteProfileData(profileId: String) {
        val prefix = Keys.prefix(profileId)
        dataStore.edit { prefs: MutablePreferences ->
            prefs.asMap().keys.filter { it.name.startsWith(prefix) }.forEach { prefs.remove(it) }
        }
    }

    suspend fun clearAllData() {
        dataStore.edit { prefs -> prefs.clear() }
    }

    suspend fun exportProfilePreferencesSnapshot(profileId: String): JSONArray {
        val prefs = dataStore.data.catch { err ->
            if (err is IOException) emit(emptyPreferences()) else throw err
        }.first()
        return com.example.audio.AudioPreferencesRepository.encodePrefixedPreferencesSnapshot(
            prefs = prefs,
            prefix = Keys.prefix(profileId)
        )
    }

    suspend fun replaceProfilePreferencesSnapshot(profileId: String, entries: JSONArray) {
        val prefix = Keys.prefix(profileId)
        dataStore.edit { prefs ->
            prefs.asMap().keys.filter { it.name.startsWith(prefix) }.forEach { prefs.remove(it) }
            com.example.audio.AudioPreferencesRepository.applyPrefixedPreferencesSnapshot(prefs, prefix, entries)
        }
    }

    companion object {
        fun dateKeyForEpoch(epochMs: Long): String {
            return Instant.ofEpochMilli(epochMs)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
                .toString()
        }

        @VisibleForTesting
        fun createForTesting(dataStore: DataStore<Preferences>): ScreenTimePreferencesRepository {
            return ScreenTimePreferencesRepository(dataStore)
        }
    }
}
