package com.example.story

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

private val Context.huroofiStoriesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "huroofi_stories_prefs"
)

class StoryPreferencesRepository private constructor(
    private val dataStore: DataStore<Preferences>
) {
    constructor(context: Context) : this(context.applicationContext.huroofiStoriesDataStore)

    private object Keys {
        private const val LEGACY_CURRENT_STORY_ID = "story_current_id"
        private const val LEGACY_LAST_PAGE_BY_STORY_JSON = "story_last_page_json"
        private const val LEGACY_COMPLETED_STORY_IDS = "story_completed_ids"
        private const val LEGACY_INDEPENDENT_COMPLETED_STORY_IDS = "story_independent_completed_ids"
        private const val LEGACY_FAVORITE_STORY_IDS = "story_favorite_ids"
        private const val LEGACY_READING_MODE_BY_STORY_JSON = "story_reading_mode_json"
        private const val LEGACY_COMPREHENSION_BY_STORY_JSON = "story_comprehension_json"
        private const val LEGACY_HINTS_USED_BY_STORY_JSON = "story_hints_used_json"
        private const val LEGACY_WORDS_NEEDING_REVIEW = "story_words_review"
        private const val LEGACY_UNLOCKED_BADGE_IDS = "story_unlocked_badges"
        private const val LEGACY_UNLOCKED_DECOR_IDS = "story_unlocked_decor"
        private const val LEGACY_UNLOCKED_VOCAB_IDS = "story_unlocked_vocab_ids"
        private const val LEGACY_LAST_SESSION_TIMESTAMP = "story_last_session_ts"

        val LEGACY_MIGRATED = booleanPreferencesKey("story_prefs_legacy_migrated_v4")

        fun prefix(profileId: String): String = "p_${profileId}_"

        fun currentStoryId(pid: String) = stringPreferencesKey("${prefix(pid)}$LEGACY_CURRENT_STORY_ID")
        fun lastPageByStoryJson(pid: String) = stringPreferencesKey("${prefix(pid)}$LEGACY_LAST_PAGE_BY_STORY_JSON")
        fun completedStoryIds(pid: String) = stringSetPreferencesKey("${prefix(pid)}$LEGACY_COMPLETED_STORY_IDS")
        fun independentCompletedStoryIds(pid: String) = stringSetPreferencesKey("${prefix(pid)}$LEGACY_INDEPENDENT_COMPLETED_STORY_IDS")
        fun favoriteStoryIds(pid: String) = stringSetPreferencesKey("${prefix(pid)}$LEGACY_FAVORITE_STORY_IDS")
        fun readingModeByStoryJson(pid: String) = stringPreferencesKey("${prefix(pid)}$LEGACY_READING_MODE_BY_STORY_JSON")
        fun comprehensionByStoryJson(pid: String) = stringPreferencesKey("${prefix(pid)}$LEGACY_COMPREHENSION_BY_STORY_JSON")
        fun hintsUsedByStoryJson(pid: String) = stringPreferencesKey("${prefix(pid)}$LEGACY_HINTS_USED_BY_STORY_JSON")
        fun wordsNeedingReview(pid: String) = stringSetPreferencesKey("${prefix(pid)}$LEGACY_WORDS_NEEDING_REVIEW")
        fun unlockedBadgeIds(pid: String) = stringSetPreferencesKey("${prefix(pid)}$LEGACY_UNLOCKED_BADGE_IDS")
        fun unlockedDecorIds(pid: String) = stringSetPreferencesKey("${prefix(pid)}$LEGACY_UNLOCKED_DECOR_IDS")
        fun unlockedVocabIds(pid: String) = stringSetPreferencesKey("${prefix(pid)}$LEGACY_UNLOCKED_VOCAB_IDS")
        fun lastSessionTimestamp(pid: String) = longPreferencesKey("${prefix(pid)}$LEGACY_LAST_SESSION_TIMESTAMP")

        val legacyStringKeys = listOf(
            LEGACY_CURRENT_STORY_ID to ::currentStoryId,
            LEGACY_LAST_PAGE_BY_STORY_JSON to ::lastPageByStoryJson,
            LEGACY_READING_MODE_BY_STORY_JSON to ::readingModeByStoryJson,
            LEGACY_COMPREHENSION_BY_STORY_JSON to ::comprehensionByStoryJson,
            LEGACY_HINTS_USED_BY_STORY_JSON to ::hintsUsedByStoryJson
        )
        val legacyStringSetKeys = listOf(
            LEGACY_COMPLETED_STORY_IDS to ::completedStoryIds,
            LEGACY_INDEPENDENT_COMPLETED_STORY_IDS to ::independentCompletedStoryIds,
            LEGACY_FAVORITE_STORY_IDS to ::favoriteStoryIds,
            LEGACY_WORDS_NEEDING_REVIEW to ::wordsNeedingReview,
            LEGACY_UNLOCKED_BADGE_IDS to ::unlockedBadgeIds,
            LEGACY_UNLOCKED_DECOR_IDS to ::unlockedDecorIds,
            LEGACY_UNLOCKED_VOCAB_IDS to ::unlockedVocabIds
        )
        val legacyTimestampKey = longPreferencesKey(LEGACY_LAST_SESSION_TIMESTAMP)
    }

    val progressFlow: Flow<StoryProgressState> =
        progressFlowForProfile(KidProfileEntity.DEFAULT_PROFILE_ID)

    fun progressFlowForProfile(profileId: String): Flow<StoryProgressState> = dataStore.data
        .catch { err ->
            if (err is IOException) emit(emptyPreferences()) else throw err
        }
        .map { prefs ->
            StoryProgressState(
                currentStoryId = prefs[Keys.currentStoryId(profileId)]?.takeIf { it.isNotBlank() },
                lastPageByStory = decodeIntMap(prefs[Keys.lastPageByStoryJson(profileId)]),
                completedStoryIds = prefs[Keys.completedStoryIds(profileId)].orEmpty(),
                independentCompletedStoryIds = prefs[Keys.independentCompletedStoryIds(profileId)].orEmpty(),
                favoriteStoryIds = prefs[Keys.favoriteStoryIds(profileId)].orEmpty(),
                readingModeByStory = decodeReadingModeMap(prefs[Keys.readingModeByStoryJson(profileId)]),
                comprehensionByStory = decodeComprehensionMap(prefs[Keys.comprehensionByStoryJson(profileId)]),
                hintsUsedByStory = decodeIntMap(prefs[Keys.hintsUsedByStoryJson(profileId)]),
                wordsNeedingReview = prefs[Keys.wordsNeedingReview(profileId)].orEmpty(),
                unlockedBadgeIds = prefs[Keys.unlockedBadgeIds(profileId)].orEmpty(),
                unlockedDecorIds = prefs[Keys.unlockedDecorIds(profileId)].orEmpty(),
                unlockedStoryVocabIds = prefs[Keys.unlockedVocabIds(profileId)].orEmpty(),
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

    suspend fun saveStoryPage(
        storyId: String,
        pageIndex: Int,
        timestamp: Long = System.currentTimeMillis(),
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ) {
        dataStore.edit { prefs ->
            prefs[Keys.currentStoryId(profileId)] = storyId
            prefs[Keys.lastSessionTimestamp(profileId)] = timestamp
            val pages = decodeIntMap(prefs[Keys.lastPageByStoryJson(profileId)]).toMutableMap()
            pages[storyId] = pageIndex.coerceAtLeast(0)
            prefs[Keys.lastPageByStoryJson(profileId)] = encodeIntMap(pages)
        }
    }

    suspend fun setReadingMode(
        storyId: String,
        mode: StoryReadingMode,
        timestamp: Long = System.currentTimeMillis(),
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ) {
        dataStore.edit { prefs ->
            prefs[Keys.currentStoryId(profileId)] = storyId
            prefs[Keys.lastSessionTimestamp(profileId)] = timestamp
            val map = decodeReadingModeMap(prefs[Keys.readingModeByStoryJson(profileId)]).toMutableMap()
            map[storyId] = mode
            prefs[Keys.readingModeByStoryJson(profileId)] = encodeReadingModeMap(map)
        }
    }

    suspend fun toggleFavorite(
        storyId: String,
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ) {
        dataStore.edit { prefs ->
            val current = prefs[Keys.favoriteStoryIds(profileId)].orEmpty().toMutableSet()
            if (storyId in current) {
                current.remove(storyId)
            } else {
                current.add(storyId)
            }
            prefs[Keys.favoriteStoryIds(profileId)] = current
        }
    }

    suspend fun recordHintOrWordTap(
        storyId: String,
        tappedWord: String? = null,
        countsAsHint: Boolean = true,
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ) {
        dataStore.edit { prefs ->
            if (countsAsHint) {
                val hints = decodeIntMap(prefs[Keys.hintsUsedByStoryJson(profileId)]).toMutableMap()
                hints[storyId] = (hints[storyId] ?: 0) + 1
                prefs[Keys.hintsUsedByStoryJson(profileId)] = encodeIntMap(hints)
            }
            if (!tappedWord.isNullOrBlank()) {
                val review = prefs[Keys.wordsNeedingReview(profileId)].orEmpty().toMutableSet()
                review.add(tappedWord)
                prefs[Keys.wordsNeedingReview(profileId)] = review
            }
        }
    }

    suspend fun recordStoryCompletion(
        story: StoryBookSpec,
        correctQuestionsCount: Int,
        totalQuestionsCount: Int,
        modeUsed: StoryReadingMode,
        hintsUsedInSession: Int,
        timestamp: Long = System.currentTimeMillis(),
        profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID
    ) {
        dataStore.edit { prefs ->
            prefs[Keys.currentStoryId(profileId)] = story.id
            prefs[Keys.lastSessionTimestamp(profileId)] = timestamp

            val completed = prefs[Keys.completedStoryIds(profileId)].orEmpty().toMutableSet()
            completed.add(story.id)
            prefs[Keys.completedStoryIds(profileId)] = completed

            val completedIndependently = modeUsed == StoryReadingMode.READ_MYSELF &&
                hintsUsedInSession == 0 &&
                correctQuestionsCount >= totalQuestionsCount &&
                totalQuestionsCount > 0

            val independentSet = prefs[Keys.independentCompletedStoryIds(profileId)].orEmpty().toMutableSet()
            if (completedIndependently) {
                independentSet.add(story.id)
            }
            prefs[Keys.independentCompletedStoryIds(profileId)] = independentSet

            val compMap = decodeComprehensionMap(prefs[Keys.comprehensionByStoryJson(profileId)]).toMutableMap()
            val prev = compMap[story.id]
            val bestCorrect = maxOf(prev?.correctCount ?: 0, correctQuestionsCount)
            compMap[story.id] = StoryComprehensionOutcome(
                storyId = story.id,
                correctCount = bestCorrect,
                totalCount = totalQuestionsCount,
                modeUsed = modeUsed,
                completedIndependently = (prev?.completedIndependently == true) || completedIndependently,
                timestamp = timestamp
            )
            prefs[Keys.comprehensionByStoryJson(profileId)] = encodeComprehensionMap(compMap)

            val vocab = prefs[Keys.unlockedVocabIds(profileId)].orEmpty().toMutableSet()
            vocab.addAll(story.targetVocabIds)
            prefs[Keys.unlockedVocabIds(profileId)] = vocab

            val badges = prefs[Keys.unlockedBadgeIds(profileId)].orEmpty().toMutableSet()
            val completedSpecs = ArabicStoryCatalog.allStories.filter { it.id in completed }
            ArabicStoryCatalog.storyBadges.forEach { badge ->
                val countMet = completed.size >= badge.requiredStoriesCount
                val levelMet = badge.requiredLevel == null || completedSpecs.any { it.level == badge.requiredLevel }
                if (countMet && levelMet) {
                    badges.add(badge.id)
                }
            }
            prefs[Keys.unlockedBadgeIds(profileId)] = badges

            val decor = prefs[Keys.unlockedDecorIds(profileId)].orEmpty().toMutableSet()
            if (story.decorRewardId != null) {
                decor.add(story.decorRewardId)
            }
            ArabicStoryCatalog.libraryDecorItems.forEach { item ->
                if (completed.size >= item.unlockedAtCompletedStories) {
                    decor.add(item.id)
                }
            }
            prefs[Keys.unlockedDecorIds(profileId)] = decor
        }
    }

    private fun decodeIntMap(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return try {
            val obj = JSONObject(raw)
            buildMap { obj.keys().forEach { k -> put(k, obj.optInt(k, 0)) } }
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun encodeIntMap(map: Map<String, Int>): String {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }

    private fun decodeReadingModeMap(raw: String?): Map<String, StoryReadingMode> {
        if (raw.isNullOrBlank()) return emptyMap()
        return try {
            val obj = JSONObject(raw)
            buildMap { obj.keys().forEach { k -> put(k, StoryReadingMode.fromId(obj.optString(k))) } }
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun encodeReadingModeMap(map: Map<String, StoryReadingMode>): String {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v.id) }
        return obj.toString()
    }

    private fun decodeComprehensionMap(raw: String?): Map<String, StoryComprehensionOutcome> {
        if (raw.isNullOrBlank()) return emptyMap()
        return try {
            val obj = JSONObject(raw)
            buildMap {
                obj.keys().forEach { k ->
                    val item = obj.optJSONObject(k) ?: return@forEach
                    put(
                        k,
                        StoryComprehensionOutcome(
                            storyId = k,
                            correctCount = item.optInt("c", 0),
                            totalCount = item.optInt("t", 0),
                            modeUsed = StoryReadingMode.fromId(item.optString("m")),
                            completedIndependently = item.optBoolean("i", false),
                            timestamp = item.optLong("ts", 0L)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun encodeComprehensionMap(map: Map<String, StoryComprehensionOutcome>): String {
        val obj = JSONObject()
        map.forEach { (k, v) ->
            val item = JSONObject().apply {
                put("c", v.correctCount)
                put("t", v.totalCount)
                put("m", v.modeUsed.id)
                put("i", v.completedIndependently)
                put("ts", v.timestamp)
            }
            obj.put(k, item)
        }
        return obj.toString()
    }

    companion object {
        @VisibleForTesting
        fun createForTesting(dataStore: DataStore<Preferences>): StoryPreferencesRepository =
            StoryPreferencesRepository(dataStore)
    }
}
