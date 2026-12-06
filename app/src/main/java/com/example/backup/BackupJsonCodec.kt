package com.example.backup

import com.example.data.local.GameRecordEntity
import com.example.data.local.HandwritingAttemptEntity
import com.example.data.local.KidProfileEntity
import com.example.data.local.LearningActivitySessionEntity
import com.example.data.local.LearningAttemptEntity
import com.example.data.local.LetterProgressEntity
import com.example.data.local.RewardClaimEntity
import com.example.data.local.SkillProgressEntity
import com.example.data.repository.ProfileDatabaseBundle
import org.json.JSONArray
import org.json.JSONObject

/**
 * Serializes and strictly validates backup JSON payloads.
 * - Explicitly forbids Parent PIN hashes, salts, lockout counters, or filesystem paths
 * - Enforces schema bounds, unique profile IDs, relational profileId matching, and key whitelisting
 */
object BackupJsonCodec {

    private val ALLOWED_PREF_TYPES = setOf("b", "i", "l", "f", "s", "ss")
    private val FORBIDDEN_SECURITY_KEY_SUBSTRINGS = listOf(
        "pin_hash",
        "pin_salt",
        "parent_pin",
        "lockout",
        "failed_attempts"
    )
    private const val MAX_PROFILES_PER_BACKUP = 32
    private const val MAX_RECORDS_PER_TABLE = 100_000

    fun encodeToUtf8Json(payload: BackupPayload): ByteArray {
        val root = JSONObject().apply {
            put("formatVersion", payload.formatVersion)
            put("appVersion", payload.appVersion)
            put("dbSchemaVersion", payload.dbSchemaVersion)
            put("createdAtEpochMs", payload.createdAtEpochMs)
            put("scope", payload.scope.name)
            if (!payload.activeProfileId.isNullOrBlank()) {
                put("activeProfileId", payload.activeProfileId)
            }
            if (!payload.parentLanguageTag.isNullOrBlank()) {
                put("parentLanguageTag", payload.parentLanguageTag)
            }
            if (payload.parentTextScale != null) {
                put("parentTextScale", payload.parentTextScale.toDouble())
            }

            val profilesArr = JSONArray()
            payload.profiles.forEach { child ->
                profilesArr.put(encodeBackedUpChild(child))
            }
            put("profiles", profilesArr)
        }
        return root.toString().toByteArray(Charsets.UTF_8)
    }

    fun decodeAndValidate(utf8Json: ByteArray): BackupPayload {
        val root = try {
            JSONObject(String(utf8Json, Charsets.UTF_8))
        } catch (e: Exception) {
            throw BackupValidationException(
                BackupValidationError.INVALID_SCHEMA_OR_INTEGRITY,
                "Backup payload is not valid JSON",
                e
            )
        }

        val formatVersion = root.optInt("formatVersion", -1)
        if (formatVersion != BackupPayload.CURRENT_FORMAT_VERSION) {
            throw BackupValidationException(
                BackupValidationError.UNSUPPORTED_FORMAT_VERSION,
                "Unsupported payload schema version: $formatVersion"
            )
        }

        val dbSchemaVersion = root.optInt("dbSchemaVersion", -1)
        if (dbSchemaVersion !in 4..BackupPayload.CURRENT_DB_SCHEMA_VERSION) {
            throw BackupValidationException(
                BackupValidationError.UNSUPPORTED_FORMAT_VERSION,
                "Unsupported DB schema version: $dbSchemaVersion"
            )
        }

        val scope = runCatching { BackupScope.valueOf(root.getString("scope")) }.getOrNull()
            ?: throw BackupValidationException(
                BackupValidationError.INVALID_SCHEMA_OR_INTEGRITY,
                "Invalid backup scope"
            )

        val profilesArr = root.optJSONArray("profiles")
            ?: throw BackupValidationException(
                BackupValidationError.INVALID_SCHEMA_OR_INTEGRITY,
                "Missing profiles array"
            )

        if (profilesArr.length() == 0) {
            throw BackupValidationException(
                BackupValidationError.EMPTY_BACKUP,
                "Backup contains zero child profiles"
            )
        }
        if (profilesArr.length() > MAX_PROFILES_PER_BACKUP) {
            throw BackupValidationException(
                BackupValidationError.INVALID_SCHEMA_OR_INTEGRITY,
                "Profile count exceeds safe limit"
            )
        }
        if (scope == BackupScope.SINGLE_PROFILE && profilesArr.length() != 1) {
            throw BackupValidationException(
                BackupValidationError.INVALID_SCHEMA_OR_INTEGRITY,
                "Single-profile backup must contain exactly 1 profile"
            )
        }

        val seenProfileIds = mutableSetOf<String>()
        val decodedProfiles = mutableListOf<BackedUpChildProfile>()
        for (i in 0 until profilesArr.length()) {
            val childObj = profilesArr.optJSONObject(i)
                ?: throw BackupValidationException(
                    BackupValidationError.INVALID_SCHEMA_OR_INTEGRITY,
                    "Corrupt child entry at index $i"
                )
            val decodedChild = decodeAndValidateChild(childObj)
            val pid = decodedChild.dbBundle.profile.profileId
            if (!seenProfileIds.add(pid)) {
                throw BackupValidationException(
                    BackupValidationError.INVALID_SCHEMA_OR_INTEGRITY,
                    "Duplicate profileId inside backup: $pid"
                )
            }
            decodedProfiles.add(decodedChild)
        }

        val activePid = root.optString("activeProfileId", "").ifBlank { null }
        val parentLangTag = root.optString("parentLanguageTag", "").ifBlank { null }
        val textScale = if (root.has("parentTextScale")) {
            root.optDouble("parentTextScale", 1.0).toFloat().coerceIn(1.0f, 1.3f)
        } else null

        return BackupPayload(
            formatVersion = formatVersion,
            appVersion = root.optString("appVersion", "1.0").take(32),
            dbSchemaVersion = dbSchemaVersion,
            createdAtEpochMs = root.optLong("createdAtEpochMs", 0L).coerceAtLeast(0L),
            scope = scope,
            activeProfileId = activePid,
            parentLanguageTag = parentLangTag,
            parentTextScale = textScale,
            profiles = decodedProfiles
        )
    }

    private fun encodeBackedUpChild(child: BackedUpChildProfile): JSONObject {
        val db = child.dbBundle
        val p = db.profile
        return JSONObject().apply {
            put("profile", JSONObject().apply {
                put("profileId", p.profileId)
                put("id", p.id)
                put("name", p.name)
                put("companionId", p.companionId)
                put("stars", p.stars)
                put("coins", p.coins)
                put("currentLevel", p.currentLevel)
                put("completedOnboarding", p.completedOnboarding)
                put("dailyUsageMinutes", p.dailyUsageMinutes)
                put("lastSessionTimestamp", p.lastSessionTimestamp)
                put("lastScreenRoute", p.lastScreenRoute)
                put("lastLetterIndex", p.lastLetterIndex)
                put("ageGroupId", p.ageGroupId)
                put("avatarColorId", p.avatarColorId)
                put("outfitStyleId", p.outfitStyleId)
                put("avatarAccessoryId", p.avatarAccessoryId)
                put("startingLevelId", p.startingLevelId)
                put("createdAt", p.createdAt)
            })

            put("letters", JSONArray().apply {
                db.letters.forEach { l ->
                    put(JSONObject().apply {
                        put("char", l.char)
                        put("letterName", l.letterName)
                        put("isUnlocked", l.isUnlocked)
                        put("visualRecognizedCount", l.visualRecognizedCount)
                        put("soundRecognizedCount", l.soundRecognizedCount)
                        put("writingAccuracyScore", l.writingAccuracyScore)
                        put("masteryPercent", l.masteryPercent)
                        put("timesConfused", l.timesConfused)
                        put("lastPracticedTime", l.lastPracticedTime)
                        put("profileId", l.profileId)
                    })
                }
            })

            put("gameRecords", JSONArray().apply {
                db.gameRecords.forEach { g ->
                    put(JSONObject().apply {
                        put("gameName", g.gameName)
                        put("score", g.score)
                        put("starsEarned", g.starsEarned)
                        put("timestamp", g.timestamp)
                        put("profileId", g.profileId)
                    })
                }
            })

            put("skillProgress", JSONArray().apply {
                db.skillProgress.forEach { s ->
                    put(JSONObject().apply {
                        put("skillKey", s.skillKey)
                        put("targetId", s.targetId)
                        put("skillType", s.skillType)
                        put("attemptsCount", s.attemptsCount)
                        put("correctCount", s.correctCount)
                        put("wrongCount", s.wrongCount)
                        put("distinctActivities", s.distinctActivities)
                        put("totalAssistance", s.totalAssistance)
                        put("masteryPercent", s.masteryPercent)
                        put("reviewStage", s.reviewStage)
                        put("easeFactor", s.easeFactor.toDouble())
                        put("lastAttemptTimestamp", s.lastAttemptTimestamp)
                        put("nextReviewTimestamp", s.nextReviewTimestamp)
                        put("lastActivityType", s.lastActivityType)
                        put("recommendedActivityType", s.recommendedActivityType)
                        put("latestScore", s.latestScore)
                        put("profileId", s.profileId)
                    })
                }
            })

            put("learningAttempts", JSONArray().apply {
                db.learningAttempts.forEach { a ->
                    put(JSONObject().apply {
                        put("attemptId", a.attemptId)
                        put("targetId", a.targetId)
                        put("skillType", a.skillType)
                        put("activityType", a.activityType)
                        put("isCorrect", a.isCorrect)
                        put("assistanceLevel", a.assistanceLevel)
                        put("responseTimeMs", a.responseTimeMs)
                        put("timestamp", a.timestamp)
                        put("profileId", a.profileId)
                    })
                }
            })

            put("rewardClaims", JSONArray().apply {
                db.rewardClaims.forEach { r ->
                    put(JSONObject().apply {
                        put("claimKey", r.claimKey)
                        put("starsAwarded", r.starsAwarded)
                        put("coinsAwarded", r.coinsAwarded)
                        put("claimedAt", r.claimedAt)
                        put("profileId", r.profileId)
                    })
                }
            })

            put("handwritingAttempts", JSONArray().apply {
                db.handwritingAttempts.forEach { hw ->
                    put(JSONObject().apply {
                        put("attemptId", hw.attemptId)
                        put("letterId", hw.letterId)
                        put("letterShape", hw.letterShape)
                        put("trainingStage", hw.trainingStage)
                        put("isCorrect", hw.isCorrect)
                        put("overallScore", hw.overallScore)
                        put("pathCoverage", hw.pathCoverage)
                        put("directionValid", hw.directionValid)
                        put("partsComplete", hw.partsComplete)
                        put("dotsValid", hw.dotsValid)
                        put("assistanceUsed", hw.assistanceUsed)
                        put("timestamp", hw.timestamp)
                        put("profileId", hw.profileId)
                    })
                }
            })

            put("activitySessions", JSONArray().apply {
                db.activitySessions.forEach { sess ->
                    put(JSONObject().apply {
                        put("sessionId", sess.sessionId)
                        put("profileId", sess.profileId)
                        put("activityCategory", sess.activityCategory)
                        put("routeKey", sess.routeKey)
                        put("targetId", sess.targetId)
                        put("startedAtEpochMs", sess.startedAtEpochMs)
                        put("endedAtEpochMs", sess.endedAtEpochMs)
                        put("durationSeconds", sess.durationSeconds)
                        put("completed", sess.completed)
                        put("challengesCompleted", sess.challengesCompleted)
                    })
                }
            })

            put("prefs", JSONObject().apply {
                put("audio", child.audioPrefs)
                put("game", child.gamePrefs)
                put("reading", child.readingPrefs)
                put("story", child.storyPrefs)
                put("screenTime", child.screenTimePrefs)
            })
        }
    }

    private fun decodeAndValidateChild(obj: JSONObject): BackedUpChildProfile {
        val pObj = obj.optJSONObject("profile")
            ?: throw BackupValidationException(
                BackupValidationError.INVALID_SCHEMA_OR_INTEGRITY,
                "Child entry missing profile metadata"
            )
        val pid = sanitizeSafeId(pObj.optString("profileId", ""))
            ?: throw BackupValidationException(
                BackupValidationError.INVALID_SCHEMA_OR_INTEGRITY,
                "Invalid profileId in backup"
            )

        val profile = KidProfileEntity(
            profileId = pid,
            id = pObj.optInt("id", 1).coerceAtLeast(1),
            name = pObj.optString("name", "بَطَلِي").take(40).ifBlank { "بَطَلِي" },
            companionId = pObj.optString("companionId", "boy_zaid").take(40),
            stars = pObj.optInt("stars", 0).coerceAtLeast(0),
            coins = pObj.optInt("coins", 0).coerceAtLeast(0),
            currentLevel = pObj.optInt("currentLevel", 1).coerceIn(1, 50),
            completedOnboarding = pObj.optBoolean("completedOnboarding", false),
            dailyUsageMinutes = pObj.optInt("dailyUsageMinutes", 0).coerceAtLeast(0),
            lastSessionTimestamp = pObj.optLong("lastSessionTimestamp", 0L).coerceAtLeast(0L),
            lastScreenRoute = pObj.optString("lastScreenRoute", "letter_learning").take(64),
            lastLetterIndex = pObj.optInt("lastLetterIndex", 0).coerceIn(0, 27),
            ageGroupId = pObj.optString("ageGroupId", "age_5_6").take(32),
            avatarColorId = pObj.optString("avatarColorId", "sky_blue").take(32),
            outfitStyleId = pObj.optString("outfitStyleId", "adventurer").take(32),
            avatarAccessoryId = pObj.optString("avatarAccessoryId", "classic").take(32),
            startingLevelId = pObj.optString("startingLevelId", "beginner").take(32),
            createdAt = pObj.optLong("createdAt", 0L).coerceAtLeast(0L)
        )

        val letters = decodeBoundedArray(obj.optJSONArray("letters")) { lo ->
            assertRelationalProfileId(lo.optString("profileId", pid), pid)
            val ch = lo.getString("char")
            require(ch.isNotBlank())
            LetterProgressEntity(
                char = ch,
                letterName = lo.optString("letterName", ch),
                isUnlocked = lo.optBoolean("isUnlocked", true),
                visualRecognizedCount = lo.optInt("visualRecognizedCount", 0).coerceAtLeast(0),
                soundRecognizedCount = lo.optInt("soundRecognizedCount", 0).coerceAtLeast(0),
                writingAccuracyScore = lo.optInt("writingAccuracyScore", 0).coerceIn(0, 100),
                masteryPercent = lo.optInt("masteryPercent", 0).coerceIn(0, 100),
                timesConfused = lo.optInt("timesConfused", 0).coerceAtLeast(0),
                lastPracticedTime = lo.optLong("lastPracticedTime", 0L).coerceAtLeast(0L),
                profileId = pid
            )
        }.distinctBy { it.char }

        val games = decodeBoundedArray(obj.optJSONArray("gameRecords")) { go ->
            assertRelationalProfileId(go.optString("profileId", pid), pid)
            GameRecordEntity(
                id = 0,
                gameName = go.getString("gameName"),
                score = go.optInt("score", 0).coerceAtLeast(0),
                starsEarned = go.optInt("starsEarned", 0).coerceAtLeast(0),
                timestamp = go.optLong("timestamp", 0L).coerceAtLeast(0L),
                profileId = pid
            )
        }

        val skills = decodeBoundedArray(obj.optJSONArray("skillProgress")) { so ->
            assertRelationalProfileId(so.optString("profileId", pid), pid)
            SkillProgressEntity(
                skillKey = so.getString("skillKey"),
                targetId = so.getString("targetId"),
                skillType = so.getString("skillType"),
                attemptsCount = so.optInt("attemptsCount", 0).coerceAtLeast(0),
                correctCount = so.optInt("correctCount", 0).coerceAtLeast(0),
                wrongCount = so.optInt("wrongCount", 0).coerceAtLeast(0),
                distinctActivities = so.optString("distinctActivities", ""),
                totalAssistance = so.optInt("totalAssistance", 0).coerceAtLeast(0),
                masteryPercent = so.optInt("masteryPercent", 0).coerceIn(0, 100),
                reviewStage = so.optInt("reviewStage", 0).coerceAtLeast(0),
                easeFactor = so.optDouble("easeFactor", 1.0).toFloat().coerceIn(0.5f, 3.5f),
                lastAttemptTimestamp = so.optLong("lastAttemptTimestamp", 0L).coerceAtLeast(0L),
                nextReviewTimestamp = so.optLong("nextReviewTimestamp", 0L).coerceAtLeast(0L),
                lastActivityType = so.optString("lastActivityType", ""),
                recommendedActivityType = so.optString("recommendedActivityType", ""),
                latestScore = so.optInt("latestScore", 0).coerceIn(0, 100),
                profileId = pid
            )
        }.distinctBy { it.skillKey }

        val attempts = decodeBoundedArray(obj.optJSONArray("learningAttempts")) { ao ->
            assertRelationalProfileId(ao.optString("profileId", pid), pid)
            LearningAttemptEntity(
                attemptId = ao.getString("attemptId"),
                targetId = ao.getString("targetId"),
                skillType = ao.getString("skillType"),
                activityType = ao.getString("activityType"),
                isCorrect = ao.optBoolean("isCorrect", false),
                assistanceLevel = ao.optInt("assistanceLevel", 0).coerceAtLeast(0),
                responseTimeMs = ao.optLong("responseTimeMs", 0L).coerceAtLeast(0L),
                timestamp = ao.optLong("timestamp", 0L).coerceAtLeast(0L),
                profileId = pid
            )
        }.distinctBy { it.attemptId }

        val rewardClaims = decodeBoundedArray(obj.optJSONArray("rewardClaims")) { ro ->
            assertRelationalProfileId(ro.optString("profileId", pid), pid)
            RewardClaimEntity(
                claimKey = ro.getString("claimKey"),
                starsAwarded = ro.optInt("starsAwarded", 0).coerceAtLeast(0),
                coinsAwarded = ro.optInt("coinsAwarded", 0).coerceAtLeast(0),
                claimedAt = ro.optLong("claimedAt", 0L).coerceAtLeast(0L),
                profileId = pid
            )
        }.distinctBy { it.claimKey }

        val hwAttempts = decodeBoundedArray(obj.optJSONArray("handwritingAttempts")) { ho ->
            assertRelationalProfileId(ho.optString("profileId", pid), pid)
            HandwritingAttemptEntity(
                attemptId = ho.getString("attemptId"),
                letterId = ho.getString("letterId"),
                letterShape = ho.getString("letterShape"),
                trainingStage = ho.getString("trainingStage"),
                isCorrect = ho.optBoolean("isCorrect", false),
                overallScore = ho.optInt("overallScore", 0).coerceIn(0, 100),
                pathCoverage = ho.optInt("pathCoverage", 0).coerceIn(0, 100),
                directionValid = ho.optBoolean("directionValid", false),
                partsComplete = ho.optBoolean("partsComplete", false),
                dotsValid = ho.optBoolean("dotsValid", false),
                assistanceUsed = ho.optInt("assistanceUsed", 0).coerceAtLeast(0),
                timestamp = ho.optLong("timestamp", 0L).coerceAtLeast(0L),
                profileId = pid
            )
        }.distinctBy { it.attemptId }

        val sessions = decodeBoundedArray(obj.optJSONArray("activitySessions")) { sessObj ->
            assertRelationalProfileId(sessObj.optString("profileId", pid), pid)
            LearningActivitySessionEntity(
                sessionId = sessObj.getString("sessionId"),
                profileId = pid,
                activityCategory = sessObj.getString("activityCategory"),
                routeKey = sessObj.getString("routeKey"),
                targetId = sessObj.optString("targetId", ""),
                startedAtEpochMs = sessObj.optLong("startedAtEpochMs", 0L).coerceAtLeast(0L),
                endedAtEpochMs = sessObj.optLong("endedAtEpochMs", 0L).coerceAtLeast(0L),
                durationSeconds = sessObj.optLong("durationSeconds", 0L).coerceAtLeast(0L),
                completed = sessObj.optBoolean("completed", false),
                challengesCompleted = sessObj.optInt("challengesCompleted", 0).coerceAtLeast(0)
            )
        }.distinctBy { it.sessionId }

        val prefsObj = obj.optJSONObject("prefs") ?: JSONObject()
        val audioPrefs = validatePreferenceArray(prefsObj.optJSONArray("audio"))
        val gamePrefs = validatePreferenceArray(prefsObj.optJSONArray("game"))
        val readingPrefs = validatePreferenceArray(prefsObj.optJSONArray("reading"))
        val storyPrefs = validatePreferenceArray(prefsObj.optJSONArray("story"))
        val screenTimePrefs = validatePreferenceArray(prefsObj.optJSONArray("screenTime"))

        return BackedUpChildProfile(
            dbBundle = ProfileDatabaseBundle(
                profile = profile,
                letters = letters,
                gameRecords = games,
                skillProgress = skills,
                learningAttempts = attempts,
                rewardClaims = rewardClaims,
                handwritingAttempts = hwAttempts,
                activitySessions = sessions
            ),
            audioPrefs = audioPrefs,
            gamePrefs = gamePrefs,
            readingPrefs = readingPrefs,
            storyPrefs = storyPrefs,
            screenTimePrefs = screenTimePrefs
        )
    }

    private fun <T> decodeBoundedArray(arr: JSONArray?, mapper: (JSONObject) -> T): List<T> {
        if (arr == null) return emptyList()
        if (arr.length() > MAX_RECORDS_PER_TABLE) {
            throw BackupValidationException(
                BackupValidationError.INVALID_SCHEMA_OR_INTEGRITY,
                "Record array size exceeds safe limit"
            )
        }
        return try {
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    add(mapper(arr.getJSONObject(i)))
                }
            }
        } catch (e: BackupValidationException) {
            throw e
        } catch (e: Exception) {
            throw BackupValidationException(
                BackupValidationError.INVALID_SCHEMA_OR_INTEGRITY,
                "Malformed record entry in backup payload",
                e
            )
        }
    }

    private fun validatePreferenceArray(arr: JSONArray?): JSONArray {
        if (arr == null) return JSONArray()
        if (arr.length() > 2048) {
            throw BackupValidationException(
                BackupValidationError.INVALID_SCHEMA_OR_INTEGRITY,
                "Preferences array exceeds safe limit"
            )
        }
        val clean = JSONArray()
        for (i in 0 until arr.length()) {
            val item = arr.optJSONObject(i)
                ?: throw BackupValidationException(
                    BackupValidationError.INVALID_SCHEMA_OR_INTEGRITY,
                    "Malformed preference entry"
                )
            val key = item.optString("k", "").trim()
            val type = item.optString("t", "")
            if (key.isBlank() || key.length > 128 || type !in ALLOWED_PREF_TYPES) {
                throw BackupValidationException(
                    BackupValidationError.INVALID_SCHEMA_OR_INTEGRITY,
                    "Disallowed preference key or type: $key / $type"
                )
            }
            val lowerKey = key.lowercase()
            if (FORBIDDEN_SECURITY_KEY_SUBSTRINGS.any { it in lowerKey }) {
                throw BackupValidationException(
                    BackupValidationError.INVALID_SCHEMA_OR_INTEGRITY,
                    "Security-restricted key rejected in backup preferences"
                )
            }
            clean.put(item)
        }
        return clean
    }

    private fun assertRelationalProfileId(rowProfileId: String, expectedProfileId: String) {
        if (rowProfileId != expectedProfileId) {
            throw BackupValidationException(
                BackupValidationError.INVALID_SCHEMA_OR_INTEGRITY,
                "Relational integrity violation: row profileId '$rowProfileId' != '$expectedProfileId'"
            )
        }
    }

    private fun sanitizeSafeId(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isBlank() || trimmed.length > 64) return null
        if (".." in trimmed || "/" in trimmed || "\\" in trimmed) return null
        if (!trimmed.all { it.isLetterOrDigit() || it == '_' || it == '-' }) return null
        return trimmed
    }
}
