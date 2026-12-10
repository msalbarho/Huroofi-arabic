package com.example.data.repository

import android.content.Context
import androidx.annotation.VisibleForTesting
import androidx.room.Room
import androidx.room.withTransaction
import com.example.data.local.AppDatabase
import com.example.data.local.GameRecordEntity
import com.example.data.local.HandwritingAttemptEntity
import com.example.data.local.KidProfileEntity
import com.example.data.local.LearningActivitySessionEntity
import com.example.data.local.LearningAttemptEntity
import com.example.data.local.LetterProgressEntity
import com.example.data.local.RewardClaimEntity
import com.example.data.local.SkillProgressEntity
import com.example.data.model.ArabicCurriculum
import com.example.data.model.CharacterCompanion
import com.example.engine.ActivityType
import com.example.engine.AttemptInput
import com.example.engine.LearningEngine
import com.example.engine.MasteryCalculator
import com.example.engine.ParentAnalytics
import com.example.engine.RecommendedNextAction
import com.example.engine.SkillType
import com.example.engine.SpacedRepetitionEngine
import com.example.handwriting.HandwritingEvaluationResult
import com.example.handwriting.HandwritingStage
import com.example.handwriting.MotorAssessment
import com.example.handwriting.MotorReadiness
import com.example.handwriting.WordHandwriting
import com.example.handwriting.WordWritingResult
import com.example.profile.ChildProfileDraft
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.backup.DataOperationCoordinator
import com.example.backup.LocalBackupManager
import java.io.File
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class LearningRepository private constructor(
    private val database: AppDatabase,
    autoSeedAsync: Boolean = true,
    private val appFilesDir: File? = null,
    internal val operationCoordinator: DataOperationCoordinator = DataOperationCoordinator.shared
) {

    private val profileDao = database.kidProfileDao()
    private val letterDao = database.letterProgressDao()
    private val gameDao = database.gameRecordDao()
    private val skillDao = database.skillProgressDao()
    private val attemptDao = database.learningAttemptDao()
    private val rewardClaimDao = database.rewardClaimDao()
    private val handwritingDao = database.handwritingAttemptDao()
    private val activitySessionDao = database.learningActivitySessionDao()

    private val _activeProfileId = MutableStateFlow(KidProfileEntity.DEFAULT_PROFILE_ID)
    val activeProfileIdFlow: StateFlow<String> = _activeProfileId.asStateFlow()

    val currentActiveProfileId: String
        get() = _activeProfileId.value

    private val deletedProfileTombstones = java.util.Collections.synchronizedSet(mutableSetOf<String>())

    val allProfilesFlow: Flow<List<KidProfileEntity>> = profileDao.getAllProfilesFlow()

    val profileFlow: Flow<KidProfileEntity?> = activeProfileIdFlow.flatMapLatest { pid ->
        profileDao.getProfileFlow(pid)
    }
    val allLettersProgressFlow: Flow<List<LetterProgressEntity>> = activeProfileIdFlow.flatMapLatest { pid ->
        letterDao.getAllLetterProgress(pid)
    }
    val allSkillProgressFlow: Flow<List<SkillProgressEntity>> = activeProfileIdFlow.flatMapLatest { pid ->
        skillDao.getAllSkillProgressFlow(pid)
    }
    val recentAttemptsFlow: Flow<List<LearningAttemptEntity>> = activeProfileIdFlow.flatMapLatest { pid ->
        attemptDao.getRecentAttemptsFlow(pid)
    }
    val recentGamesFlow: Flow<List<GameRecordEntity>> = activeProfileIdFlow.flatMapLatest { pid ->
        gameDao.getRecentGames(pid)
    }
    val allHandwritingAttemptsFlow: Flow<List<HandwritingAttemptEntity>> = activeProfileIdFlow.flatMapLatest { pid ->
        handwritingDao.getAllHandwritingAttemptsFlow(pid)
    }

    fun profileFlowFor(profileId: String): Flow<KidProfileEntity?> = profileDao.getProfileFlow(profileId)
    fun lettersFlowFor(profileId: String): Flow<List<LetterProgressEntity>> = letterDao.getAllLetterProgress(profileId)
    fun skillsFlowFor(profileId: String): Flow<List<SkillProgressEntity>> = skillDao.getAllSkillProgressFlow(profileId)
    fun attemptsFlowFor(profileId: String): Flow<List<LearningAttemptEntity>> = attemptDao.getRecentAttemptsFlow(profileId)
    fun wordWritingAttemptsFor(profileId: String): Flow<List<LearningAttemptEntity>> =
        attemptDao.getWordWritingAttemptsFlow(profileId)
    fun motorAttemptsFor(profileId: String): Flow<List<LearningAttemptEntity>> =
        attemptDao.getMotorAttemptsFlow(profileId)
    fun handwritingFlowFor(profileId: String): Flow<List<HandwritingAttemptEntity>> = handwritingDao.getAllHandwritingAttemptsFlow(profileId)
    fun gamesFlowFor(profileId: String): Flow<List<GameRecordEntity>> = gameDao.getRecentGames(profileId)
    fun activitySessionsFlowFor(profileId: String): Flow<List<LearningActivitySessionEntity>> =
        activitySessionDao.getSessionsForProfileFlow(profileId)

    init {
        if (autoSeedAsync) {
            CoroutineScope(Dispatchers.IO).launch {
                operationCoordinator.runExclusive {
                    if (!LocalBackupManager.hasUnresolvedRestoreJournal(appFilesDir)) {
                        seedInitialDataIfNeeded()
                    }
                }
            }
        }
    }

    suspend fun getAllProfilesOnce(): List<KidProfileEntity> = withContext(Dispatchers.IO) {
        profileDao.getAllProfilesOnce()
    }

    suspend fun ensureActiveProfileValid(preferredProfileId: String? = null): String = withContext(Dispatchers.IO) {
        operationCoordinator.runExclusive {
            val all = profileDao.getAllProfilesOnce()
            if (all.isEmpty()) {
                seedInitialDataIfNeeded(KidProfileEntity.DEFAULT_PROFILE_ID)
                _activeProfileId.value = KidProfileEntity.DEFAULT_PROFILE_ID
                return@runExclusive KidProfileEntity.DEFAULT_PROFILE_ID
            }
            val targetId = preferredProfileId?.takeIf { pref -> all.any { it.profileId == pref } }
                ?: all.firstOrNull { it.profileId == _activeProfileId.value }?.profileId
                ?: all.first().profileId
            _activeProfileId.value = targetId
            seedLettersForProfileIfMissing(targetId)
            targetId
        }
    }

    suspend fun seedInitialDataIfNeeded(
        profileId: String = _activeProfileId.value
    ) = withContext(Dispatchers.IO) {
        operationCoordinator.runExclusive {
            if (profileId in deletedProfileTombstones) return@runExclusive
            val existingProfile = profileDao.getProfile(profileId)
            if (existingProfile == null) {
                val allExisting = profileDao.getAllProfilesOnce()
                // Avoid recreating deleted profiles when other profiles already exist
                if (allExisting.isNotEmpty()) {
                    return@runExclusive
                }
                profileDao.insertOrUpdateProfile(
                    KidProfileEntity(
                        profileId = profileId,
                        id = if (profileId == KidProfileEntity.DEFAULT_PROFILE_ID) 1 else (allExisting.maxOfOrNull { it.id } ?: 1) + 1,
                        name = "بَطَلِي",
                        companionId = CharacterCompanion.BOY.id,
                        stars = 0,
                        coins = 0,
                        currentLevel = 1,
                        completedOnboarding = false,
                        dailyUsageMinutes = 0,
                        lastSessionTimestamp = 0L,
                        lastScreenRoute = "letter_learning",
                        lastLetterIndex = 0,
                        createdAt = System.currentTimeMillis()
                    )
                )
            }
            seedLettersForProfileIfMissing(profileId)
        }
    }

    private suspend fun seedLettersForProfileIfMissing(profileId: String) {
        val firstLetter = letterDao.getProgressForLetter("أ", profileId)
        if (firstLetter == null) {
            val initialLetters = ArabicCurriculum.letters.map { letter ->
                LetterProgressEntity(
                    char = letter.char,
                    letterName = letter.name,
                    isUnlocked = true,
                    visualRecognizedCount = 0,
                    soundRecognizedCount = 0,
                    writingAccuracyScore = 0,
                    masteryPercent = 0,
                    timesConfused = 0,
                    lastPracticedTime = 0L,
                    profileId = profileId
                )
            }
            letterDao.insertAll(initialLetters)
        }
    }

    suspend fun createChildProfile(
        draft: ChildProfileDraft,
        setAsActive: Boolean = false,
        nowMillis: Long = System.currentTimeMillis()
    ): KidProfileEntity = withContext(Dispatchers.IO) {
        operationCoordinator.runExclusive {
            database.withTransaction {
                val existing = profileDao.getAllProfilesOnce()
                val newId = "child_${UUID.randomUUID()}"
                deletedProfileTombstones.remove(newId)
                val cleanName = draft.nickname.trim().ifBlank { "بَطَلِي" }
                val nextNumericId = (existing.maxOfOrNull { it.id } ?: 0) + 1
                val entity = KidProfileEntity(
                    profileId = newId,
                    id = nextNumericId,
                    name = cleanName,
                    companionId = draft.companion.id,
                    stars = 0,
                    coins = 0,
                    currentLevel = draft.startingLevel.initialLevelNumber,
                    completedOnboarding = true,
                    dailyUsageMinutes = 0,
                    lastSessionTimestamp = nowMillis,
                    lastScreenRoute = when (draft.startingLevel) {
                        com.example.profile.ChildStartingLevel.READING_READY -> "reading_castle"
                        else -> "letter_learning"
                    },
                    lastLetterIndex = 0,
                    ageGroupId = draft.ageGroup.id,
                    avatarColorId = draft.avatarColor.id,
                    outfitStyleId = draft.outfitStyle.id,
                    avatarAccessoryId = draft.accessoryStyle.id,
                    startingLevelId = draft.startingLevel.id,
                    createdAt = nowMillis
                )
                profileDao.insertOrUpdateProfile(entity)
                seedLettersForProfileIfMissing(newId)
                if (setAsActive) {
                    _activeProfileId.value = newId
                }
                entity
            }
        }
    }

    suspend fun updateChildProfileMetadata(
        profileId: String,
        draft: ChildProfileDraft
    ): KidProfileEntity? = withContext(Dispatchers.IO) {
        operationCoordinator.runExclusive {
            database.withTransaction {
                val existing = profileDao.getProfile(profileId) ?: return@withTransaction null
                val cleanName = draft.nickname.trim().ifBlank { existing.name }
                val updated = existing.copy(
                    name = cleanName,
                    companionId = draft.companion.id,
                    ageGroupId = draft.ageGroup.id,
                    avatarColorId = draft.avatarColor.id,
                    outfitStyleId = draft.outfitStyle.id,
                    avatarAccessoryId = draft.accessoryStyle.id,
                    startingLevelId = draft.startingLevel.id,
                    completedOnboarding = true
                )
                profileDao.insertOrUpdateProfile(updated)
                updated
            }
        }
    }

    suspend fun switchActiveProfile(profileId: String): KidProfileEntity? = withContext(Dispatchers.IO) {
        operationCoordinator.runExclusive {
            val target = profileDao.getProfile(profileId) ?: return@runExclusive null
            seedLettersForProfileIfMissing(profileId)
            _activeProfileId.value = profileId
            target
        }
    }

    /**
     * Deletes a single child profile and ALL associated Room records across all 8 tables.
     * Never touches any other child's rows. If the deleted profile was the only remaining profile,
     * recreates a clean default profile so the app always retains a valid state.
     * Tombstones deleted IDs so stale in-flight coroutines cannot re-insert rows.
     */
    suspend fun deleteChildProfile(profileId: String): String = withContext(Dispatchers.IO) {
        operationCoordinator.runExclusive {
            deletedProfileTombstones.add(profileId)
            database.withTransaction {
                deleteProfileRowsLocked(profileId)

                val remaining = profileDao.getAllProfilesOnce()
                val nextActiveId = if (remaining.isEmpty()) {
                    deletedProfileTombstones.remove(KidProfileEntity.DEFAULT_PROFILE_ID)
                    seedInitialDataIfNeeded(KidProfileEntity.DEFAULT_PROFILE_ID)
                    KidProfileEntity.DEFAULT_PROFILE_ID
                } else if (_activeProfileId.value == profileId || remaining.none { it.profileId == _activeProfileId.value }) {
                    remaining.first().profileId
                } else {
                    _activeProfileId.value
                }
                seedLettersForProfileIfMissing(nextActiveId)
                _activeProfileId.value = nextActiveId
                nextActiveId
            }
        }
    }

    private suspend fun deleteProfileRowsLocked(profileId: String) {
        activitySessionDao.deleteAllForProfile(profileId)
        handwritingDao.deleteAllForProfile(profileId)
        rewardClaimDao.deleteAllForProfile(profileId)
        attemptDao.deleteAllForProfile(profileId)
        skillDao.deleteAllForProfile(profileId)
        gameDao.deleteAllForProfile(profileId)
        letterDao.deleteAllForProfile(profileId)
        profileDao.deleteProfile(profileId)
    }

    private suspend fun writeProfileBundleLocked(bundle: ProfileDatabaseBundle) {
        val pid = bundle.profile.profileId
        deletedProfileTombstones.remove(pid)
        profileDao.insertOrUpdateProfile(bundle.profile)
        if (bundle.letters.isNotEmpty()) {
            letterDao.insertAll(bundle.letters.map { it.copy(profileId = pid) })
        }
        seedLettersForProfileIfMissing(pid)
        bundle.gameRecords.forEach { rec ->
            gameDao.recordGame(rec.copy(id = 0, profileId = pid))
        }
        bundle.skillProgress.forEach { sp ->
            skillDao.upsertSkillProgress(sp.copy(profileId = pid))
        }
        bundle.learningAttempts.forEach { att ->
            attemptDao.insertAttempt(att.copy(profileId = pid))
        }
        bundle.rewardClaims.forEach { claim ->
            rewardClaimDao.insertClaim(claim.copy(profileId = pid))
        }
        bundle.handwritingAttempts.forEach { hw ->
            handwritingDao.insertHandwritingAttempt(hw.copy(profileId = pid))
        }
        bundle.activitySessions.forEach { sess ->
            activitySessionDao.upsertSession(sess.copy(profileId = pid))
        }
    }

    suspend fun exportProfileBundleOnce(profileId: String): ProfileDatabaseBundle? = withContext(Dispatchers.IO) {
        operationCoordinator.runExclusive {
            val profile = profileDao.getProfile(profileId) ?: return@runExclusive null
            ProfileDatabaseBundle(
                profile = profile,
                letters = letterDao.getAllLetterProgressOnce(profileId),
                gameRecords = gameDao.getAllGamesForProfileOnce(profileId),
                skillProgress = skillDao.getAllSkillProgressOnce(profileId),
                learningAttempts = attemptDao.getAllAttemptsOnce(profileId),
                rewardClaims = rewardClaimDao.getAllClaimsOnce(profileId),
                handwritingAttempts = handwritingDao.getAllHandwritingAttemptsOnce(profileId),
                activitySessions = activitySessionDao.getSessionsForProfileOnce(profileId)
            )
        }
    }

    suspend fun exportAllDatabaseBundlesOnce(): List<ProfileDatabaseBundle> = withContext(Dispatchers.IO) {
        operationCoordinator.runExclusive {
            profileDao.getAllProfilesOnce().mapNotNull { profile ->
                exportProfileBundleOnce(profile.profileId)
            }
        }
    }

    suspend fun insertNewProfilesDatabaseBundles(
        bundles: List<ProfileDatabaseBundle>,
        beforeCommitHook: (suspend () -> Unit)? = null
    ) = withContext(Dispatchers.IO) {
        operationCoordinator.runExclusive {
            database.withTransaction {
                val existingMaxId = profileDao.getAllProfilesOnce().maxOfOrNull { it.id } ?: 0
                bundles.forEachIndexed { idx, bundle ->
                    val adjustedProfile = bundle.profile.copy(id = existingMaxId + idx + 1)
                    writeProfileBundleLocked(bundle.copy(profile = adjustedProfile))
                }
                beforeCommitHook?.invoke()
            }
        }
    }

    suspend fun replaceSingleProfileDatabaseBundle(
        targetProfileId: String,
        bundle: ProfileDatabaseBundle,
        beforeCommitHook: (suspend () -> Unit)? = null
    ) = withContext(Dispatchers.IO) {
        operationCoordinator.runExclusive {
            database.withTransaction {
                val existing = profileDao.getProfile(targetProfileId)
                val numericId = existing?.id ?: ((profileDao.getAllProfilesOnce().maxOfOrNull { it.id } ?: 0) + 1)
                deleteProfileRowsLocked(targetProfileId)
                val normalized = bundle.copy(
                    profile = bundle.profile.copy(profileId = targetProfileId, id = numericId)
                )
                writeProfileBundleLocked(normalized)
                beforeCommitHook?.invoke()
            }
        }
    }

    suspend fun replaceDatabaseForFullRestore(
        bundles: List<ProfileDatabaseBundle>,
        preferredActiveProfileId: String?,
        beforeCommitHook: (suspend () -> Unit)? = null
    ): String = withContext(Dispatchers.IO) {
        operationCoordinator.runExclusive {
            val nextActive = database.withTransaction {
                val existingProfiles = profileDao.getAllProfilesOnce()
                existingProfiles.forEach { deleteProfileRowsLocked(it.profileId) }
                // Also wipe any orphan rows matching incoming profileIds
                bundles.forEach { deleteProfileRowsLocked(it.profile.profileId) }

                bundles.forEachIndexed { idx, bundle ->
                    val normalized = bundle.copy(
                        profile = bundle.profile.copy(id = idx + 1)
                    )
                    writeProfileBundleLocked(normalized)
                }
                beforeCommitHook?.invoke()
                val resolvedActive = preferredActiveProfileId
                    ?.takeIf { pref -> bundles.any { it.profile.profileId == pref } }
                    ?: bundles.firstOrNull()?.profile?.profileId
                    ?: KidProfileEntity.DEFAULT_PROFILE_ID
                resolvedActive
            }
            deletedProfileTombstones.clear()
            _activeProfileId.value = nextActive
            nextActive
        }
    }

    suspend fun resetAllDatabaseData(): String = withContext(Dispatchers.IO) {
        operationCoordinator.runExclusive {
            database.withTransaction {
                database.clearAllTables()
                deletedProfileTombstones.clear()
                seedInitialDataIfNeeded(KidProfileEntity.DEFAULT_PROFILE_ID)
            }
            _activeProfileId.value = KidProfileEntity.DEFAULT_PROFILE_ID
            KidProfileEntity.DEFAULT_PROFILE_ID
        }
    }

    suspend fun updateKidProfile(profile: KidProfileEntity) = withContext(Dispatchers.IO) {
        operationCoordinator.runExclusive {
            if (profile.profileId in deletedProfileTombstones) return@runExclusive
            profileDao.insertOrUpdateProfile(profile)
            seedLettersForProfileIfMissing(profile.profileId)
        }
    }

    suspend fun updateNavigationProgress(
        screenRoute: String,
        letterIndex: Int? = null,
        profileId: String = _activeProfileId.value
    ) = withContext(Dispatchers.IO) {
        operationCoordinator.runExclusive {
            seedInitialDataIfNeeded(profileId)
            val profile = profileDao.getProfile(profileId) ?: return@runExclusive
            val updated = profile.copy(
                lastScreenRoute = screenRoute,
                lastLetterIndex = (letterIndex ?: profile.lastLetterIndex).coerceIn(0, ArabicCurriculum.letters.lastIndex)
            )
            profileDao.insertOrUpdateProfile(updated)
        }
    }

    suspend fun recordLearningAttempt(
        input: AttemptInput,
        nowMillis: Long = input.timestamp,
        profileId: String = _activeProfileId.value
    ): Boolean = withContext(Dispatchers.IO) {
        operationCoordinator.runExclusive {
            seedInitialDataIfNeeded(profileId)
            database.withTransaction {
            val profile = profileDao.getProfile(profileId) ?: return@withTransaction false
            val insertedRow = attemptDao.insertAttempt(
                LearningAttemptEntity(
                    attemptId = input.attemptId,
                    targetId = input.targetId,
                    skillType = input.skillType.name,
                    activityType = input.activityType.name,
                    isCorrect = input.isCorrect,
                    assistanceLevel = input.assistanceLevel.coerceAtLeast(0),
                    responseTimeMs = input.responseTimeMs.coerceAtLeast(0L),
                    timestamp = input.timestamp,
                    profileId = profileId
                )
            )
            if (insertedRow == -1L) {
                return@withTransaction false
            }

            val skillKey = "${input.skillType.name}:${input.targetId}"
            val existingSkill = skillDao.getSkillProgress(skillKey, profileId) ?: SkillProgressEntity(
                skillKey = skillKey,
                targetId = input.targetId,
                skillType = input.skillType.name,
                profileId = profileId
            )

            val newAttempts = existingSkill.attemptsCount + 1
            val newCorrect = existingSkill.correctCount + if (input.isCorrect) 1 else 0
            val newWrong = existingSkill.wrongCount + if (!input.isCorrect) 1 else 0
            val newAssistance = existingSkill.totalAssistance + input.assistanceLevel.coerceAtLeast(0)

            val activitiesSet = existingSkill.distinctActivities
                .split(",")
                .filter { it.isNotBlank() }
                .toMutableSet()
            activitiesSet.add(input.activityType.name)

            val srUpdate = SpacedRepetitionEngine.calculateNextReview(
                currentStage = existingSkill.reviewStage,
                easeFactor = existingSkill.easeFactor,
                isCorrect = input.isCorrect,
                assistanceLevel = input.assistanceLevel,
                currentActivityType = input.activityType,
                nowMillis = nowMillis
            )

            val newLatestScore = input.rawScore?.coerceIn(0, 100) ?: existingSkill.latestScore
            val calculatedMastery = MasteryCalculator.calculateSkillMastery(
                attemptsCount = newAttempts,
                correctCount = newCorrect,
                wrongCount = newWrong,
                distinctActivityCount = activitiesSet.size,
                totalAssistance = newAssistance,
                reviewStage = srUpdate.reviewStage,
                lastAttemptTimestamp = input.timestamp,
                nowMillis = nowMillis,
                latestScore = if (input.skillType == SkillType.WRITING || input.skillType == SkillType.PRE_WRITING) {
                    newLatestScore
                } else null,
                skillTypeName = input.skillType.name,
                activitiesSet = activitiesSet,
                minDistinctActivities = if (input.targetId.startsWith(WordHandwriting.DICTATION_PREFIX)) {
                    1 // The separate dictation target can only be mastered by listening and writing independently.
                } else MasteryCalculator.MIN_DISTINCT_ACTIVITIES
            )
            val newMastery = if (input.targetId.startsWith(WordHandwriting.COPY_PREFIX) ||
                input.targetId.startsWith(WordHandwriting.DICTATION_PREFIX)
            ) {
                if (attemptDao.hasSpacedIndependentReviews(input.targetId, profileId, MasteryCalculator.DAY_MILLIS)) {
                    calculatedMastery
                } else calculatedMastery.coerceAtMost(MasteryCalculator.MASTERY_THRESHOLD - 1)
            } else if (input.skillType == SkillType.WRITING) {
                val handwriting = handwritingDao.getAttemptsForLetter(input.targetId, profileId)
                if (handwriting.isNotEmpty() && !hasIndependentHandwritingReviews(handwriting)) {
                    if (existingSkill.masteryPercent >= MasteryCalculator.MASTERY_THRESHOLD) {
                        existingSkill.masteryPercent
                    } else calculatedMastery.coerceAtMost(MasteryCalculator.MASTERY_THRESHOLD - 1)
                } else calculatedMastery
            } else calculatedMastery

            val updatedSkill = existingSkill.copy(
                attemptsCount = newAttempts,
                correctCount = newCorrect,
                wrongCount = newWrong,
                distinctActivities = activitiesSet.joinToString(","),
                totalAssistance = newAssistance,
                masteryPercent = newMastery,
                reviewStage = srUpdate.reviewStage,
                easeFactor = srUpdate.easeFactor,
                lastAttemptTimestamp = input.timestamp,
                nextReviewTimestamp = srUpdate.nextReviewTimestamp,
                lastActivityType = input.activityType.name,
                recommendedActivityType = srUpdate.recommendedActivity.name,
                latestScore = newLatestScore,
                profileId = profileId
            )
            skillDao.upsertSkillProgress(updatedSkill)

            // Sync aggregate LetterProgressEntity if targetId or linkedLetterChar is an Arabic letter
            val letterChar = when {
                ArabicCurriculum.letters.any { it.char == input.targetId } -> input.targetId
                input.linkedLetterChar != null && ArabicCurriculum.letters.any { it.char == input.linkedLetterChar } -> input.linkedLetterChar
                else -> null
            }

            if (letterChar != null) {
                recomputeLetterSummary(letterChar, profileId)
            }

            // Update profile lastSessionTimestamp and derived level
            val allLetters = letterDao.getAllLetterProgressOnce(profileId)
            val masteredCount = allLetters.count { it.masteryPercent >= MasteryCalculator.MASTERY_THRESHOLD }
            profileDao.insertOrUpdateProfile(
                profile.copy(
                    currentLevel = maxOf(profile.currentLevel, 1 + (masteredCount / 4)),
                    lastSessionTimestamp = maxOf(profile.lastSessionTimestamp, input.timestamp)
                )
            )
            true
        }
        }
    }

    private suspend fun recomputeLetterSummary(char: String, profileId: String) {
        val currentLetter = letterDao.getProgressForLetter(char, profileId) ?: return
        val skills = skillDao.getSkillsForTarget(char, profileId)

        val visualSkill = skills.firstOrNull { it.skillType == SkillType.VISUAL_RECOGNITION.name }
        val phoneticSkill = skills.firstOrNull { it.skillType == SkillType.PHONETIC_RECOGNITION.name }
        val writingSkill = skills.firstOrNull { it.skillType == SkillType.WRITING.name }

        val overallMastery = MasteryCalculator.calculateLetterOverallMastery(skills)
        val totalConfused = skills.sumOf { it.wrongCount }
        val lastTimestamp = skills.maxOfOrNull { it.lastAttemptTimestamp } ?: currentLetter.lastPracticedTime

        letterDao.update(
            currentLetter.copy(
                visualRecognizedCount = visualSkill?.correctCount ?: 0,
                soundRecognizedCount = phoneticSkill?.correctCount ?: 0,
                writingAccuracyScore = writingSkill?.masteryPercent ?: 0,
                masteryPercent = overallMastery,
                timesConfused = totalConfused,
                lastPracticedTime = lastTimestamp
            )
        )
    }

    suspend fun claimRewardOnce(
        claimKey: String,
        starsToAward: Int,
        coinsToAward: Int = starsToAward / 2,
        timestamp: Long = System.currentTimeMillis(),
        profileId: String = _activeProfileId.value
    ): Boolean = withContext(Dispatchers.IO) {
        if (starsToAward <= 0 && coinsToAward <= 0) return@withContext false
        operationCoordinator.runExclusive {
            seedInitialDataIfNeeded(profileId)
            database.withTransaction {
                val profile = profileDao.getProfile(profileId) ?: return@withTransaction false
                val insertedClaim = rewardClaimDao.insertClaim(
                    RewardClaimEntity(
                        claimKey = claimKey,
                        starsAwarded = starsToAward.coerceAtLeast(0),
                        coinsAwarded = coinsToAward.coerceAtLeast(0),
                        claimedAt = timestamp,
                        profileId = profileId
                    )
                )
                if (insertedClaim == -1L) {
                    return@withTransaction false
                }
                profileDao.insertOrUpdateProfile(
                    profile.copy(
                        stars = profile.stars + starsToAward.coerceAtLeast(0),
                        coins = profile.coins + coinsToAward.coerceAtLeast(0)
                    )
                )
                true
            }
        }
    }

    suspend fun recordGameSession(
        gameName: String,
        score: Int,
        starsEarned: Int,
        claimKey: String,
        timestamp: Long = System.currentTimeMillis(),
        profileId: String = _activeProfileId.value
    ): Boolean = withContext(Dispatchers.IO) {
        operationCoordinator.runExclusive {
            seedInitialDataIfNeeded(profileId)
            profileDao.getProfile(profileId) ?: return@runExclusive false
            val awarded = claimRewardOnce(
                claimKey = claimKey,
                starsToAward = starsEarned,
                coinsToAward = (starsEarned / 2).coerceAtLeast(if (starsEarned > 0) 1 else 0),
                timestamp = timestamp,
                profileId = profileId
            )
            if (awarded || score > 0) {
                gameDao.recordGame(
                    GameRecordEntity(
                        gameName = gameName,
                        score = score,
                        starsEarned = if (awarded) starsEarned else 0,
                        timestamp = timestamp,
                        profileId = profileId
                    )
                )
            }
            awarded
        }
    }

    suspend fun getHandwritingMistakeCount(
        letterId: String,
        profileId: String = _activeProfileId.value
    ): Int = withContext(Dispatchers.IO) {
        handwritingDao.getMistakeCountForLetter(letterId, profileId)
    }

    suspend fun getHandwritingAttemptsForLetter(
        letterId: String,
        profileId: String = _activeProfileId.value
    ): List<HandwritingAttemptEntity> =
        withContext(Dispatchers.IO) {
            handwritingDao.getAttemptsForLetter(letterId, profileId)
        }

    suspend fun recordHandwritingAttempt(
        attemptId: String,
        evaluation: HandwritingEvaluationResult,
        assistanceUsed: Int,
        timestamp: Long = System.currentTimeMillis(),
        profileId: String = _activeProfileId.value
    ): Pair<Boolean, Boolean> = withContext(Dispatchers.IO) {
        // Watching stage NEVER counts as mastery or rewards
        if (evaluation.stage == HandwritingStage.WATCH_AND_LEARN) {
            return@withContext (false to false)
        }
        operationCoordinator.runExclusive {
            seedInitialDataIfNeeded(profileId)
            database.withTransaction {
                profileDao.getProfile(profileId) ?: return@withTransaction (false to false)

                val insertedHwRow = handwritingDao.insertHandwritingAttempt(
                    HandwritingAttemptEntity(
                        attemptId = attemptId,
                        letterId = evaluation.letterId,
                        letterShape = evaluation.formType.name,
                        trainingStage = evaluation.stage.name,
                        isCorrect = evaluation.isAccepted,
                        overallScore = evaluation.overallScore,
                        pathCoverage = evaluation.pathCoverageScore,
                        directionValid = evaluation.directionOk,
                        partsComplete = evaluation.partsComplete,
                        dotsValid = evaluation.dotsOk,
                        assistanceUsed = assistanceUsed.coerceAtLeast(0),
                        timestamp = timestamp,
                        profileId = profileId
                    )
                )
                if (insertedHwRow == -1L) {
                    return@withTransaction (false to false)
                }

                val effectiveStage = if (evaluation.stage == HandwritingStage.FREE_WRITING && assistanceUsed > 0) {
                    HandwritingStage.PARTIAL_ASSISTANCE
                } else evaluation.stage
                val activityType = when (effectiveStage) {
                    HandwritingStage.FULL_TRACING -> ActivityType.TRACING_FULL
                    HandwritingStage.PARTIAL_ASSISTANCE -> ActivityType.TRACING_PARTIAL
                    HandwritingStage.FREE_WRITING -> ActivityType.FREE_WRITING
                    HandwritingStage.WATCH_AND_LEARN -> ActivityType.TRACING_FULL
                }

                val totalAssistance = if (effectiveStage == HandwritingStage.FREE_WRITING) 0
                else maxOf(2, effectiveStage.assistanceWeight + assistanceUsed.coerceAtLeast(0))

                check(recordLearningAttempt(
                    input = AttemptInput(
                        attemptId = attemptId,
                        targetId = evaluation.letterId,
                        skillType = SkillType.WRITING,
                        activityType = activityType,
                        isCorrect = evaluation.isAccepted,
                        assistanceLevel = totalAssistance,
                        timestamp = timestamp,
                        rawScore = evaluation.overallScore
                    ),
                    nowMillis = timestamp,
                    profileId = profileId
                ))

                var starsAwardedNow = false
                if (evaluation.isAccepted) {
                    val stageStars = when (effectiveStage) {
                        HandwritingStage.FULL_TRACING -> 2
                        HandwritingStage.PARTIAL_ASSISTANCE -> 3
                        HandwritingStage.FREE_WRITING -> 5
                        HandwritingStage.WATCH_AND_LEARN -> 0
                    }
                    if (stageStars > 0) {
                        val claimKey = "hw_stage_${evaluation.letterId}_${evaluation.formType.name}_${effectiveStage.name}"
                        starsAwardedNow = claimRewardOnce(
                            claimKey = claimKey,
                            starsToAward = stageStars,
                            coinsToAward = (stageStars / 2).coerceAtLeast(1),
                            timestamp = timestamp,
                            profileId = profileId
                        )
                    }
                }
                true to starsAwardedNow
            }
        }
    }

    private fun hasIndependentHandwritingReviews(attempts: List<HandwritingAttemptEntity>): Boolean =
        attempts.filter {
            it.trainingStage == HandwritingStage.FREE_WRITING.name && it.assistanceUsed == 0 &&
                it.isCorrect && it.partsComplete && it.dotsValid && it.directionValid
        }.groupBy { it.letterShape }.values.any { reviews ->
            reviews.size >= 2 &&
                reviews.maxOf { it.timestamp } - reviews.minOf { it.timestamp } >= MasteryCalculator.DAY_MILLIS
        }

    internal suspend fun recordWordWriting(
        attemptId: String,
        wordId: String,
        stage: HandwritingStage,
        result: WordWritingResult,
        independent: Boolean,
        dictation: Boolean,
        profileId: String,
        timestamp: Long = System.currentTimeMillis()
    ): Pair<Boolean, Boolean> = withContext(Dispatchers.IO) {
        if (stage == HandwritingStage.WATCH_AND_LEARN) return@withContext false to false
        val unassisted = independent && stage == HandwritingStage.FREE_WRITING && result.eligibleForIndependentCredit
        val target = (if (dictation) WordHandwriting.DICTATION_PREFIX else WordHandwriting.COPY_PREFIX) + wordId
        val activity = when {
            stage == HandwritingStage.FULL_TRACING -> ActivityType.TRACING_FULL
            unassisted -> ActivityType.FREE_WRITING
            else -> ActivityType.TRACING_PARTIAL
        }
        operationCoordinator.runExclusive {
            seedInitialDataIfNeeded(profileId)
            database.withTransaction {
                val recorded = recordLearningAttempt(AttemptInput(
                    attemptId = attemptId,
                    targetId = target,
                    skillType = SkillType.WRITING,
                    activityType = activity,
                    isCorrect = result.passed && (!dictation || unassisted),
                    assistanceLevel = if (unassisted) 0 else 2,
                    timestamp = timestamp,
                    rawScore = result.coverage
                ), profileId = profileId)
                if (!recorded) return@withTransaction false to false
                val rewarded = if (result.passed && (!dictation || unassisted)) {
                    claimRewardOnce("${target}_${activity.name}", if (unassisted) 5 else 2,
                        timestamp = timestamp, profileId = profileId)
                } else false
                true to rewarded
            }
        }
    }

    internal suspend fun recordMotorAttempt(
        attemptId: String,
        exerciseId: String,
        stage: HandwritingStage,
        result: MotorAssessment,
        usedHelp: Boolean,
        profileId: String,
        timestamp: Long = System.currentTimeMillis()
    ): Pair<Boolean, Boolean> = withContext(Dispatchers.IO) {
        if (stage == HandwritingStage.WATCH_AND_LEARN ||
            MotorReadiness.exercises.none { it.id == exerciseId }
        ) return@withContext false to false
        val target = MotorReadiness.TARGET_PREFIX + exerciseId
        val unassisted = stage == HandwritingStage.FREE_WRITING && !usedHelp
        val activity = when {
            unassisted -> ActivityType.FREE_WRITING
            stage == HandwritingStage.FULL_TRACING -> ActivityType.TRACING_FULL
            else -> ActivityType.TRACING_PARTIAL
        }
        operationCoordinator.runExclusive {
            seedInitialDataIfNeeded(profileId)
            database.withTransaction {
                val recorded = recordLearningAttempt(AttemptInput(
                    attemptId = attemptId,
                    targetId = target,
                    skillType = SkillType.PRE_WRITING,
                    activityType = activity,
                    isCorrect = result.passed,
                    assistanceLevel = if (unassisted) 0 else 2,
                    timestamp = timestamp,
                    rawScore = result.coverage
                ), profileId = profileId)
                if (!recorded) return@withTransaction false to false
                val rewarded = result.passed && claimRewardOnce(target, starsToAward = 1, coinsToAward = 0,
                    timestamp = timestamp, profileId = profileId)
                true to rewarded
            }
        }
    }

    suspend fun getRecommendedNextAction(
        nowMillis: Long = System.currentTimeMillis(),
        profileId: String = _activeProfileId.value
    ): RecommendedNextAction =
        withContext(Dispatchers.IO) {
            seedInitialDataIfNeeded(profileId)
            val profile = profileDao.getProfile(profileId)
            val skills = skillDao.getAllSkillProgressOnce(profileId)
            val letters = letterDao.getAllLetterProgressOnce(profileId)
            val attempts = attemptDao.getAllAttemptsOnce(profileId)
            LearningEngine.recommendNextActivity(
                profile = profile,
                skillProgressList = skills,
                letterProgressList = letters,
                recentAttempts = attempts,
                nowMillis = nowMillis
            )
        }

    suspend fun getParentAnalyticsOnce(
        nowMillis: Long = System.currentTimeMillis(),
        profileId: String = _activeProfileId.value
    ): ParentAnalytics =
        withContext(Dispatchers.IO) {
            seedInitialDataIfNeeded(profileId)
            val profile = profileDao.getProfile(profileId)
            val skills = skillDao.getAllSkillProgressOnce(profileId)
            val letters = letterDao.getAllLetterProgressOnce(profileId)
            val attempts = attemptDao.getAllAttemptsOnce(profileId)
            LearningEngine.computeParentMetrics(
                profile = profile,
                skillProgressList = skills,
                letterProgressList = letters,
                attempts = attempts,
                nowMillis = nowMillis
            )
        }

    suspend fun upsertActivitySession(session: LearningActivitySessionEntity) = withContext(Dispatchers.IO) {
        if (session.durationSeconds <= 0L) return@withContext
        operationCoordinator.runExclusive {
            if (session.profileId in deletedProfileTombstones) return@runExclusive
            val exists = profileDao.getProfile(session.profileId) ?: return@runExclusive
            activitySessionDao.upsertSession(session)
            val todayStart = java.time.LocalDate.now().atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
            val todayMinutes = (activitySessionDao.getActiveSecondsSince(session.profileId, todayStart) / 60L).toInt()
            profileDao.insertOrUpdateProfile(
                exists.copy(
                    dailyUsageMinutes = todayMinutes,
                    lastSessionTimestamp = maxOf(exists.lastSessionTimestamp, session.endedAtEpochMs)
                )
            )
        }
    }

    suspend fun getAllAttemptsForProfileOnce(profileId: String): List<LearningAttemptEntity> =
        withContext(Dispatchers.IO) { attemptDao.getAllAttemptsOnce(profileId) }

    suspend fun getAllGamesForProfileOnce(profileId: String): List<GameRecordEntity> =
        withContext(Dispatchers.IO) { gameDao.getAllGamesForProfileOnce(profileId) }

    suspend fun getAllActivitySessionsForProfileOnce(profileId: String): List<LearningActivitySessionEntity> =
        withContext(Dispatchers.IO) { activitySessionDao.getSessionsForProfileOnce(profileId) }

    suspend fun getTodayActiveSecondsForProfile(
        profileId: String,
        todayStartEpochMs: Long
    ): Long = withContext(Dispatchers.IO) {
        activitySessionDao.getActiveSecondsSince(profileId, todayStartEpochMs)
    }

    companion object {
        @Volatile
        private var instance: LearningRepository? = null

        fun getInstance(context: Context): LearningRepository {
            return instance ?: synchronized(this) {
                instance ?: buildFromContext(context).also { instance = it }
            }
        }

        private fun buildFromContext(context: Context): LearningRepository {
            val appCtx = context.applicationContext
            val db = Room.databaseBuilder(
                appCtx,
                AppDatabase::class.java,
                "huroofi_learning.db"
            )
                .addMigrations(*AppDatabase.ALL_MIGRATIONS)
                .build()
            return LearningRepository(
                database = db,
                autoSeedAsync = true,
                appFilesDir = appCtx.filesDir,
                operationCoordinator = DataOperationCoordinator.shared
            )
        }

        @VisibleForTesting
        fun createForTesting(database: AppDatabase): LearningRepository {
            return LearningRepository(
                database = database,
                autoSeedAsync = false,
                appFilesDir = null,
                operationCoordinator = DataOperationCoordinator()
            )
        }
    }
}

data class ProfileDatabaseBundle(
    val profile: KidProfileEntity,
    val letters: List<LetterProgressEntity>,
    val gameRecords: List<GameRecordEntity>,
    val skillProgress: List<SkillProgressEntity>,
    val learningAttempts: List<LearningAttemptEntity>,
    val rewardClaims: List<RewardClaimEntity>,
    val handwritingAttempts: List<HandwritingAttemptEntity>,
    val activitySessions: List<LearningActivitySessionEntity>
)
