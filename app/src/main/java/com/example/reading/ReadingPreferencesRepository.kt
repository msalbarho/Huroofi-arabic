package com.example.reading

import android.content.Context
import androidx.annotation.VisibleForTesting
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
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

private val Context.huroofiReadingDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "huroofi_reading_prefs"
)

class ReadingPreferencesRepository private constructor(
    private val dataStore: DataStore<Preferences>
) {
    constructor(context: Context) : this(context.applicationContext.huroofiReadingDataStore)

    private object Keys {
        private const val LEGACY_CURRENT_ROOM_ID = "reading_current_room_id"
        private const val LEGACY_CURRENT_ACTIVITY_MAP_JSON = "reading_activity_map_json"
        private const val LEGACY_ACTIVE_ITEM_INDEX_JSON = "reading_active_item_index_json"
        private const val LEGACY_MASTERED_SYLLABLE_IDS = "reading_mastered_syllable_ids"
        private const val LEGACY_MASTERED_WORD_IDS = "reading_mastered_word_ids"
        private const val LEGACY_MASTERED_SENTENCE_IDS = "reading_mastered_sentence_ids"
        private const val LEGACY_MASTERED_COMPREHENSION_IDS = "reading_mastered_comprehension_ids"
        private const val LEGACY_COMPLETED_ROOM_STAGES = "reading_completed_room_stages"
        private const val LEGACY_ERRORS_BY_ROOM_JSON = "reading_errors_by_room_json"
        private const val LEGACY_HINTS_BY_ROOM_JSON = "reading_hints_by_room_json"
        private const val LEGACY_LAST_SESSION_TIMESTAMP = "reading_last_session_timestamp"

        val LEGACY_MIGRATED = booleanPreferencesKey("reading_prefs_legacy_migrated_v4")

        fun prefix(profileId: String): String = "p_${profileId}_"

        fun currentRoomId(pid: String) = stringPreferencesKey("${prefix(pid)}$LEGACY_CURRENT_ROOM_ID")
        fun currentActivityMapJson(pid: String) = stringPreferencesKey("${prefix(pid)}$LEGACY_CURRENT_ACTIVITY_MAP_JSON")
        fun activeItemIndexJson(pid: String) = stringPreferencesKey("${prefix(pid)}$LEGACY_ACTIVE_ITEM_INDEX_JSON")
        fun masteredSyllableIds(pid: String) = stringSetPreferencesKey("${prefix(pid)}$LEGACY_MASTERED_SYLLABLE_IDS")
        fun masteredWordIds(pid: String) = stringSetPreferencesKey("${prefix(pid)}$LEGACY_MASTERED_WORD_IDS")
        fun masteredSentenceIds(pid: String) = stringSetPreferencesKey("${prefix(pid)}$LEGACY_MASTERED_SENTENCE_IDS")
        fun masteredComprehensionIds(pid: String) = stringSetPreferencesKey("${prefix(pid)}$LEGACY_MASTERED_COMPREHENSION_IDS")
        fun completedRoomStages(pid: String) = stringSetPreferencesKey("${prefix(pid)}$LEGACY_COMPLETED_ROOM_STAGES")
        fun errorsByRoomJson(pid: String) = stringPreferencesKey("${prefix(pid)}$LEGACY_ERRORS_BY_ROOM_JSON")
        fun hintsByRoomJson(pid: String) = stringPreferencesKey("${prefix(pid)}$LEGACY_HINTS_BY_ROOM_JSON")
        fun lastSessionTimestamp(pid: String) = longPreferencesKey("${prefix(pid)}$LEGACY_LAST_SESSION_TIMESTAMP")

        val legacyStringKeys = listOf(
            LEGACY_CURRENT_ROOM_ID to ::currentRoomId,
            LEGACY_CURRENT_ACTIVITY_MAP_JSON to ::currentActivityMapJson,
            LEGACY_ACTIVE_ITEM_INDEX_JSON to ::activeItemIndexJson,
            LEGACY_ERRORS_BY_ROOM_JSON to ::errorsByRoomJson,
            LEGACY_HINTS_BY_ROOM_JSON to ::hintsByRoomJson
        )
        val legacyStringSetKeys = listOf(
            LEGACY_MASTERED_SYLLABLE_IDS to ::masteredSyllableIds,
            LEGACY_MASTERED_WORD_IDS to ::masteredWordIds,
            LEGACY_MASTERED_SENTENCE_IDS to ::masteredSentenceIds,
            LEGACY_MASTERED_COMPREHENSION_IDS to ::masteredComprehensionIds,
            LEGACY_COMPLETED_ROOM_STAGES to ::completedRoomStages
        )
        val legacyTimestampKey = longPreferencesKey(LEGACY_LAST_SESSION_TIMESTAMP)
    }

    val progressFlow: Flow<ReadingCastleProgressState> =
        progressFlowForProfile(KidProfileEntity.DEFAULT_PROFILE_ID)

    fun progressFlowForProfile(profileId: String): Flow<ReadingCastleProgressState> = dataStore.data
        .catch { err ->
            if (err is IOException) emit(emptyPreferences()) else throw err
        }
        .map { prefs ->
            ReadingCastleProgressState(
                currentRoomId = ReadingRoomId.fromId(prefs[Keys.currentRoomId(profileId)]),
                currentActivityByRoom = decodeStringMap(prefs[Keys.currentActivityMapJson(profileId)]),
                activeItemIndexByRoom = decodeIntMap(prefs[Keys.activeItemIndexJson(profileId)]),
                masteredSyllableIds = prefs[Keys.masteredSyllableIds(profileId)].orEmpty(),
                masteredWordIds = prefs[Keys.masteredWordIds(profileId)].orEmpty(),
                masteredSentenceIds = prefs[Keys.masteredSentenceIds(profileId)].orEmpty(),
                masteredComprehensionIds = prefs[Keys.masteredComprehensionIds(profileId)].orEmpty(),
                completedRoomStages = prefs[Keys.completedRoomStages(profileId)].orEmpty(),
                errorsByRoom = decodeIntMap(prefs[Keys.errorsByRoomJson(profileId)]),
                hintsByRoom = decodeIntMap(prefs[Keys.hintsByRoomJson(profileId)]),
                lastSessionTimestamp = prefs[Keys.lastSessionTimestamp(profileId)] ?: 0L
            )
        }

    suspend fun migrateLegacyGlobalDataToProfileIfNeeded(
        targetProfileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ) {
        dataStore.edit { prefs ->
            if (prefs[Keys.LEGACY_MIGRATED] == true) return@edit

            Keys.legacyStringKeys.forEach { (legacyName, targetFn) ->
                val legacyKey = stringPreferencesKey(legacyName)
                val legacyVal = prefs[legacyKey]
                if (legacyVal != null) {
                    val targetKey = targetFn(targetProfileId)
                    if (prefs[targetKey] == null) prefs[targetKey] = legacyVal
                    prefs.remove(legacyKey)
                }
            }
            Keys.legacyStringSetKeys.forEach { (legacyName, targetFn) ->
                val legacyKey = stringSetPreferencesKey(legacyName)
                val legacyVal = prefs[legacyKey]
                if (legacyVal != null) {
                    val targetKey = targetFn(targetProfileId)
                    if (prefs[targetKey] == null) prefs[targetKey] = legacyVal
                    prefs.remove(legacyKey)
                }
            }
            val legacyTs = prefs[Keys.legacyTimestampKey]
            if (legacyTs != null) {
                val targetTsKey = Keys.lastSessionTimestamp(targetProfileId)
                if (prefs[targetTsKey] == null) prefs[targetTsKey] = legacyTs
                prefs.remove(Keys.legacyTimestampKey)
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

    suspend fun saveRoomSession(
        roomId: ReadingRoomId,
        activityKey: String? = null,
        itemIndex: Int? = null,
        timestamp: Long = System.currentTimeMillis(),
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ) {
        dataStore.edit { prefs ->
            prefs[Keys.currentRoomId(profileId)] = roomId.id
            prefs[Keys.lastSessionTimestamp(profileId)] = timestamp
            if (activityKey != null) {
                val map = decodeStringMap(prefs[Keys.currentActivityMapJson(profileId)]).toMutableMap()
                map[roomId.id] = activityKey
                prefs[Keys.currentActivityMapJson(profileId)] = encodeStringMap(map)
            }
            if (itemIndex != null) {
                val idxMap = decodeIntMap(prefs[Keys.activeItemIndexJson(profileId)]).toMutableMap()
                idxMap[roomId.id] = itemIndex.coerceAtLeast(0)
                prefs[Keys.activeItemIndexJson(profileId)] = encodeIntMap(idxMap)
            }
        }
    }

    suspend fun recordRoomOutcome(
        roomId: ReadingRoomId,
        itemId: String?,
        isCorrect: Boolean,
        usedHint: Boolean,
        independentRead: Boolean,
        completedStageKey: String? = null,
        timestamp: Long = System.currentTimeMillis(),
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ) {
        dataStore.edit { prefs ->
            prefs[Keys.currentRoomId(profileId)] = roomId.id
            prefs[Keys.lastSessionTimestamp(profileId)] = timestamp

            if (!isCorrect) {
                val errors = decodeIntMap(prefs[Keys.errorsByRoomJson(profileId)]).toMutableMap()
                errors[roomId.id] = (errors[roomId.id] ?: 0) + 1
                prefs[Keys.errorsByRoomJson(profileId)] = encodeIntMap(errors)
            }

            if (usedHint) {
                val hints = decodeIntMap(prefs[Keys.hintsByRoomJson(profileId)]).toMutableMap()
                hints[roomId.id] = (hints[roomId.id] ?: 0) + 1
                prefs[Keys.hintsByRoomJson(profileId)] = encodeIntMap(hints)
            }

            if (isCorrect && independentRead && !itemId.isNullOrBlank()) {
                when (roomId) {
                    ReadingRoomId.SYLLABLES_ROOM -> {
                        val set = prefs[Keys.masteredSyllableIds(profileId)].orEmpty().toMutableSet()
                        set.add(itemId)
                        prefs[Keys.masteredSyllableIds(profileId)] = set
                    }
                    ReadingRoomId.WORDS_ROOM -> {
                        val set = prefs[Keys.masteredWordIds(profileId)].orEmpty().toMutableSet()
                        set.add(itemId)
                        prefs[Keys.masteredWordIds(profileId)] = set
                    }
                    ReadingRoomId.SENTENCES_ROOM -> {
                        val set = prefs[Keys.masteredSentenceIds(profileId)].orEmpty().toMutableSet()
                        set.add(itemId)
                        prefs[Keys.masteredSentenceIds(profileId)] = set
                    }
                    ReadingRoomId.COMPREHENSION_ROOM -> {
                        val set = prefs[Keys.masteredComprehensionIds(profileId)].orEmpty().toMutableSet()
                        set.add(itemId)
                        prefs[Keys.masteredComprehensionIds(profileId)] = set
                    }
                    else -> Unit
                }
            }

            if (isCorrect && !completedStageKey.isNullOrBlank()) {
                val stages = prefs[Keys.completedRoomStages(profileId)].orEmpty().toMutableSet()
                stages.add(completedStageKey)
                prefs[Keys.completedRoomStages(profileId)] = stages
            }
        }
    }

    private fun decodeStringMap(raw: String?): Map<String, String> {
        if (raw.isNullOrBlank()) return emptyMap()
        return try {
            val obj = JSONObject(raw)
            buildMap {
                obj.keys().forEach { k -> put(k, obj.optString(k)) }
            }
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun encodeStringMap(map: Map<String, String>): String {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }

    private fun decodeIntMap(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return try {
            val obj = JSONObject(raw)
            buildMap {
                obj.keys().forEach { k -> put(k, obj.optInt(k, 0)) }
            }
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun encodeIntMap(map: Map<String, Int>): String {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }

    companion object {
        @VisibleForTesting
        fun createForTesting(dataStore: DataStore<Preferences>): ReadingPreferencesRepository {
            return ReadingPreferencesRepository(dataStore)
        }
    }
}
