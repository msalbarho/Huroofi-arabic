package com.example.analytics

import android.content.Context
import com.example.audio.AudioCatalog
import com.example.audio.TtsArabicStatus
import com.example.data.curriculum.ArabicVocabularyCatalog
import com.example.data.local.GameRecordEntity
import com.example.data.local.HandwritingAttemptEntity
import com.example.data.local.KidProfileEntity
import com.example.data.local.LearningActivitySessionEntity
import com.example.data.local.LearningAttemptEntity
import com.example.data.local.LetterProgressEntity
import com.example.data.local.SkillProgressEntity
import com.example.data.model.ArabicCurriculum
import com.example.data.repository.LearningRepository
import com.example.engine.ActivityType
import com.example.engine.MasteryCalculator
import com.example.engine.SkillType
import com.example.engine.SpacedRepetitionEngine
import com.example.game.GameCustomizationState
import com.example.game.GamePreferencesRepository
import com.example.game.GameType
import com.example.handwriting.HandwritingStage
import com.example.handwriting.LetterFormType
import com.example.profile.ScreenTimePreferencesRepository
import com.example.profile.ScreenTimeSettingsState
import com.example.reading.ArabicReadingEngine
import com.example.reading.ReadingCastleProgressState
import com.example.reading.ReadingPreferencesRepository
import com.example.reading.ReadingRoomId
import com.example.story.ArabicStoryCatalog
import com.example.story.StoryPreferencesRepository
import com.example.story.StoryProgressState
import com.example.story.StoryReadingMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

/**
 * Pure per-profile analytics aggregator for Parents Corner.
 * Allows parents to inspect ANY child profile (`dashboardProfileIdFlow`) independently
 * without changing the active play profile, running all aggregation on Dispatchers.Default.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ParentsAnalyticsRepository(
    private val appContext: Context,
    private val learningRepository: LearningRepository,
    private val readingPreferencesRepository: ReadingPreferencesRepository,
    private val storyPreferencesRepository: StoryPreferencesRepository,
    private val gamePreferencesRepository: GamePreferencesRepository,
    private val screenTimePreferencesRepository: ScreenTimePreferencesRepository,
    private val ttsArabicStatusFlow: Flow<TtsArabicStatus>
) {

    fun observeDashboardSnapshot(
        profileIdFlow: Flow<String>,
        timeRangeFlow: Flow<DashboardTimeRange>,
        nowMillisProvider: () -> Long = { System.currentTimeMillis() }
    ): Flow<ParentsDashboardSnapshot> {
        return combine(profileIdFlow, timeRangeFlow) { pid, range -> pid to range }
            .flatMapLatest { (pid, range) ->
                val roomAndPrefsFlow = combine(
                    learningRepository.profileFlowFor(pid),
                    learningRepository.lettersFlowFor(pid),
                    learningRepository.skillsFlowFor(pid),
                    learningRepository.attemptsFlowFor(pid),
                    learningRepository.handwritingFlowFor(pid),
                    learningRepository.gamesFlowFor(pid),
                    learningRepository.activitySessionsFlowFor(pid)
                ) { array ->
                    @Suppress("UNCHECKED_CAST")
                    RoomBundle(
                        profile = array[0] as KidProfileEntity?,
                        letters = array[1] as List<LetterProgressEntity>,
                        skills = array[2] as List<SkillProgressEntity>,
                        attempts = array[3] as List<LearningAttemptEntity>,
                        handwriting = array[4] as List<HandwritingAttemptEntity>,
                        games = array[5] as List<GameRecordEntity>,
                        sessions = array[6] as List<LearningActivitySessionEntity>
                    )
                }

                val featurePrefsFlow = combine(
                    readingPreferencesRepository.progressFlowForProfile(pid),
                    storyPreferencesRepository.progressFlowForProfile(pid),
                    gamePreferencesRepository.customizationFlowForProfile(pid),
                    screenTimePreferencesRepository.settingsFlowForProfile(pid),
                    ttsArabicStatusFlow
                ) { reading, story, gameCustom, screenTime, tts ->
                    PrefsBundle(reading, story, gameCustom, screenTime, tts)
                }

                combine(roomAndPrefsFlow, featurePrefsFlow) { room, prefs ->
                    buildSnapshot(
                        context = appContext,
                        profileId = pid,
                        profile = room.profile,
                        lettersProgress = room.letters,
                        skillProgress = room.skills,
                        attempts = room.attempts,
                        handwritingAttempts = room.handwriting,
                        gameRecords = room.games,
                        sessions = room.sessions,
                        readingState = prefs.reading,
                        storyState = prefs.story,
                        gameCustomization = prefs.gameCustom,
                        screenTimeSettings = prefs.screenTime,
                        ttsArabicStatus = prefs.tts,
                        timeRange = range,
                        nowMillis = nowMillisProvider()
                    )
                }
            }
            .flowOn(Dispatchers.Default)
    }

    private data class RoomBundle(
        val profile: KidProfileEntity?,
        val letters: List<LetterProgressEntity>,
        val skills: List<SkillProgressEntity>,
        val attempts: List<LearningAttemptEntity>,
        val handwriting: List<HandwritingAttemptEntity>,
        val games: List<GameRecordEntity>,
        val sessions: List<LearningActivitySessionEntity>
    )

    private data class PrefsBundle(
        val reading: ReadingCastleProgressState,
        val story: StoryProgressState,
        val gameCustom: GameCustomizationState,
        val screenTime: ScreenTimeSettingsState,
        val tts: TtsArabicStatus
    )

    companion object {

        fun buildSnapshot(
            context: Context?,
            profileId: String,
            profile: KidProfileEntity?,
            lettersProgress: List<LetterProgressEntity>,
            skillProgress: List<SkillProgressEntity>,
            attempts: List<LearningAttemptEntity>,
            handwritingAttempts: List<HandwritingAttemptEntity>,
            gameRecords: List<GameRecordEntity>,
            sessions: List<LearningActivitySessionEntity>,
            readingState: ReadingCastleProgressState,
            storyState: StoryProgressState,
            gameCustomization: GameCustomizationState,
            screenTimeSettings: ScreenTimeSettingsState,
            ttsArabicStatus: TtsArabicStatus,
            timeRange: DashboardTimeRange,
            nowMillis: Long = System.currentTimeMillis(),
            zoneId: ZoneId = ZoneId.systemDefault()
        ): ParentsDashboardSnapshot {
            val today = Instant.ofEpochMilli(nowMillis).atZone(zoneId).toLocalDate()
            val todayStartMs = today.atStartOfDay(zoneId).toInstant().toEpochMilli()
            val start7dMs = today.minusDays(6).atStartOfDay(zoneId).toInstant().toEpochMilli()
            val start30dMs = today.minusDays(29).atStartOfDay(zoneId).toInstant().toEpochMilli()

            val activeSecToday = sessions.filter { it.startedAtEpochMs >= todayStartMs }.sumOf { it.durationSeconds }
            val activeSec7d = sessions.filter { it.startedAtEpochMs >= start7dMs }.sumOf { it.durationSeconds }
            val activeSec30d = sessions.filter { it.startedAtEpochMs >= start30dMs }.sumOf { it.durationSeconds }
            val activeSecAll = sessions.sumOf { it.durationSeconds }

            val distinctActiveDays = buildSet {
                sessions.forEach { s ->
                    if (s.durationSeconds > 0L) {
                        add(Instant.ofEpochMilli(s.startedAtEpochMs).atZone(zoneId).toLocalDate())
                    }
                }
                attempts.forEach { a ->
                    if (a.timestamp > 0L) {
                        add(Instant.ofEpochMilli(a.timestamp).atZone(zoneId).toLocalDate())
                    }
                }
            }

            val totalAttempts = attempts.size.takeIf { it > 0 } ?: skillProgress.sumOf { it.attemptsCount }
            val independentAttempts = attempts.count { it.assistanceLevel == 0 && !isPassiveListeningActivity(it.activityType) }
            val assistedAttempts = (attempts.size - independentAttempts).coerceAtLeast(0)
            val totalCorrect = attempts.count { it.isCorrect }.takeIf { attempts.isNotEmpty() }
                ?: skillProgress.sumOf { it.correctCount }
            val totalWrong = attempts.count { !it.isCorrect }.takeIf { attempts.isNotEmpty() }
                ?: skillProgress.sumOf { it.wrongCount }

            val masteredLetters = lettersProgress.count { it.masteryPercent >= MasteryCalculator.MASTERY_THRESHOLD }
            val inProgressLetters = lettersProgress.count { it.masteryPercent in 1 until MasteryCalculator.MASTERY_THRESHOLD }

            val overallMastery = if (lettersProgress.isEmpty()) 0
            else lettersProgress.map { it.masteryPercent }.average().roundToInt().coerceIn(0, 100)

            val lastPracticed = maxOf(
                attempts.maxOfOrNull { it.timestamp } ?: 0L,
                skillProgress.maxOfOrNull { it.lastAttemptTimestamp } ?: 0L,
                lettersProgress.maxOfOrNull { it.lastPracticedTime } ?: 0L,
                sessions.maxOfOrNull { it.endedAtEpochMs } ?: 0L
            )

            val overview = ParentsOverviewSummary(
                profileId = profile?.profileId ?: profileId,
                childName = profile?.name ?: "بَطَلِي",
                hasStartedLearning = totalAttempts > 0 || sessions.isNotEmpty() || storyState.completedStoryIds.isNotEmpty(),
                stars = profile?.stars ?: 0,
                coins = profile?.coins ?: 0,
                currentLevel = profile?.currentLevel ?: 1,
                overallMasteryPercent = overallMastery,
                masteredLettersCount = masteredLetters,
                inProgressLettersCount = inProgressLetters,
                totalAttempts = totalAttempts,
                independentAttempts = independentAttempts,
                assistedAttempts = assistedAttempts,
                totalCorrect = totalCorrect,
                totalWrong = totalWrong,
                activeMinutesToday = (activeSecToday / 60L).toInt(),
                activeMinutes7Days = (activeSec7d / 60L).toInt(),
                activeMinutes30Days = (activeSec30d / 60L).toInt(),
                activeMinutesAllTime = (activeSecAll / 60L).toInt(),
                activeDaysCount = distinctActiveDays.size,
                completedChallengesCount = sessions.sumOf { it.challengesCompleted } + totalCorrect,
                lastPracticedTimestamp = lastPracticed
            )

            // 13 Skills diagnostics
            val skillDiagnostics = SkillType.values().map { skillType ->
                val matchingSkills = skillProgress.filter { it.skillType == skillType.name && it.attemptsCount > 0 }
                val skillAttempts = attempts.filter { it.skillType == skillType.name }

                val attemptsCount = maxOf(
                    matchingSkills.sumOf { it.attemptsCount },
                    skillAttempts.size
                )
                val correctCount = if (matchingSkills.isNotEmpty()) {
                    matchingSkills.sumOf { it.correctCount }
                } else {
                    skillAttempts.count { it.isCorrect }
                }
                val wrongCount = if (matchingSkills.isNotEmpty()) {
                    matchingSkills.sumOf { it.wrongCount }
                } else {
                    skillAttempts.count { !it.isCorrect }
                }
                val indepCount = skillAttempts.count { it.assistanceLevel == 0 && !isPassiveListeningActivity(it.activityType) }
                val assistCount = (skillAttempts.size - indepCount).coerceAtLeast(0)
                val mastery = if (matchingSkills.isEmpty()) 0 else {
                    matchingSkills.map { it.masteryPercent }.average().roundToInt().coerceIn(0, 100)
                }
                val dueCount = matchingSkills.count {
                    it.masteryPercent < MasteryCalculator.MASTERY_THRESHOLD &&
                        SpacedRepetitionEngine.isDueForReview(it.nextReviewTimestamp, it.attemptsCount, nowMillis)
                }
                val accuracy = if (attemptsCount == 0) 0 else ((correctCount * 100f) / attemptsCount).roundToInt().coerceIn(0, 100)
                val status = resolveSkillStatus(
                    attemptsCount = attemptsCount,
                    independentAttempts = indepCount,
                    masteryPercent = mastery,
                    dueOrConfused = dueCount > 0 || (wrongCount > correctCount && attemptsCount >= 2)
                )
                SkillDiagnosticItem(
                    skillType = skillType,
                    status = status,
                    masteryPercent = mastery,
                    attemptsCount = attemptsCount,
                    independentAttempts = indepCount,
                    assistedAttempts = assistCount,
                    correctCount = correctCount,
                    wrongCount = wrongCount,
                    accuracyPercent = accuracy,
                    needsReviewTargetsCount = dueCount,
                    lastPracticedTimestamp = matchingSkills.maxOfOrNull { it.lastAttemptTimestamp } ?: 0L
                )
            }

            // 28 Letters interactive map
            val progressByChar = lettersProgress.associateBy { it.char }
            val hwByLetter = handwritingAttempts.groupBy { it.letterId }
            val attemptsByChar = attempts.groupBy { it.targetId }
            val skillsByChar = skillProgress.groupBy { it.targetId }

            val letterDetails = ArabicCurriculum.letters.map { letter ->
                val lp = progressByChar[letter.char]
                val lSkills = skillsByChar[letter.char].orEmpty()
                val lAttempts = attemptsByChar[letter.char].orEmpty()
                val lHw = hwByLetter[letter.char].orEmpty()
                val totalLetterAttempts = maxOf(lAttempts.size, lSkills.sumOf { it.attemptsCount })
                val indep = lAttempts.count { it.assistanceLevel == 0 && !isPassiveListeningActivity(it.activityType) }
                val assist = (lAttempts.size - indep).coerceAtLeast(0)
                val mastery = lp?.masteryPercent ?: 0
                val isDue = lSkills.any {
                    it.attemptsCount > 0 &&
                        it.masteryPercent < MasteryCalculator.MASTERY_THRESHOLD &&
                        SpacedRepetitionEngine.isDueForReview(it.nextReviewTimestamp, it.attemptsCount, nowMillis)
                }
                val confused = lp?.timesConfused ?: lSkills.sumOf { it.wrongCount }
                val status = resolveSkillStatus(
                    attemptsCount = totalLetterAttempts,
                    independentAttempts = indep,
                    masteryPercent = mastery,
                    dueOrConfused = isDue || (confused >= 2 && mastery < MasteryCalculator.MASTERY_THRESHOLD)
                )
                val forms = lHw.mapNotNull { runCatching { LetterFormType.valueOf(it.letterShape) }.getOrNull() }.toSet()
                LetterDiagnosticDetail(
                    char = letter.char,
                    letterName = letter.name,
                    status = status,
                    masteryPercent = mastery,
                    visualCount = lp?.visualRecognizedCount ?: 0,
                    soundCount = lp?.soundRecognizedCount ?: 0,
                    writingScore = lp?.writingAccuracyScore ?: 0,
                    confusedCount = confused,
                    totalAttempts = totalLetterAttempts,
                    independentAttempts = indep,
                    assistedAttempts = assist,
                    formsPracticed = forms,
                    handwritingAttemptsCount = lHw.size,
                    handwritingPassedFreeCount = lHw.count { it.trainingStage == HandwritingStage.FREE_WRITING.name && it.isCorrect },
                    dominantHandwritingError = ParentRecommendationEngine.dominantHandwritingError(lHw),
                    lastPracticedTime = lp?.lastPracticedTime ?: 0L
                )
            }

            // Handwriting summary
            val errorCounts = mutableMapOf<HandwritingErrorCategory, Int>()
            handwritingAttempts.filter { !it.isCorrect }.forEach { hw ->
                if (!hw.dotsValid) errorCounts[HandwritingErrorCategory.DOTS] = (errorCounts[HandwritingErrorCategory.DOTS] ?: 0) + 1
                if (!hw.directionValid) errorCounts[HandwritingErrorCategory.DIRECTION] = (errorCounts[HandwritingErrorCategory.DIRECTION] ?: 0) + 1
                if (!hw.partsComplete) errorCounts[HandwritingErrorCategory.INCOMPLETE_PARTS] = (errorCounts[HandwritingErrorCategory.INCOMPLETE_PARTS] ?: 0) + 1
                if (hw.pathCoverage < 60) errorCounts[HandwritingErrorCategory.HIGH_DEVIATION] = (errorCounts[HandwritingErrorCategory.HIGH_DEVIATION] ?: 0) + 1
            }
            val freeHw = handwritingAttempts.filter { it.trainingStage == HandwritingStage.FREE_WRITING.name }
            val guidedHw = handwritingAttempts.filter { it.trainingStage != HandwritingStage.FREE_WRITING.name }
            val hwNeedingPractice = handwritingAttempts
                .filter { !it.isCorrect }
                .groupBy { it.letterId }
                .entries
                .sortedByDescending { it.value.size }
                .map { it.key }
                .take(4)

            val handwritingSummary = HandwritingDiagnosticSummary(
                totalAttempts = handwritingAttempts.size,
                freeWritingAttempts = freeHw.size,
                freeWritingPassed = freeHw.count { it.isCorrect },
                guidedAttempts = guidedHw.size,
                averageOverallScore = if (handwritingAttempts.isEmpty()) 0 else {
                    handwritingAttempts.map { it.overallScore }.average().roundToInt().coerceIn(0, 100)
                },
                formsPracticed = handwritingAttempts
                    .mapNotNull { runCatching { LetterFormType.valueOf(it.letterShape) }.getOrNull() }
                    .toSet(),
                errorBreakdown = errorCounts,
                lettersNeedingPractice = hwNeedingPractice
            )

            // Vocabulary & Reading Castle 6 rooms
            val roomSummaries = ArabicReadingEngine.computeRoomSummaries(
                lettersProgress = lettersProgress,
                skillProgress = skillProgress,
                readingState = readingState
            )
            val roomItems = roomSummaries.map { summary ->
                ReadingRoomAnalyticsItem(
                    roomId = summary.roomId,
                    masteryPercent = summary.masteryPercent,
                    completedItemsCount = summary.completedItemsCount,
                    totalItemsCount = summary.totalItemsCount,
                    errorCount = readingState.errorsByRoom[summary.roomId.id] ?: 0,
                    hintCount = readingState.hintsByRoom[summary.roomId.id] ?: 0,
                    isRecommendedNext = summary.isRecommendedNext
                )
            }
            val masteredWordsEntries = (readingState.masteredWordIds + storyState.unlockedStoryVocabIds)
                .mapNotNull { ArabicVocabularyCatalog.getWord(it) }
            val vocabReadingSummary = VocabularyReadingSummary(
                totalCatalogWords = ArabicVocabularyCatalog.allWords.size,
                masteredWordIdsCount = readingState.masteredWordIds.size,
                reviewWordsCount = storyState.wordsNeedingReview.size,
                categoriesExploredCount = masteredWordsEntries.map { it.category }.distinct().size,
                roomItems = roomItems,
                masteredSyllablesCount = readingState.masteredSyllableIds.size,
                masteredSentencesCount = readingState.masteredSentenceIds.size,
                masteredComprehensionCount = readingState.masteredComprehensionIds.size
            )

            // Stories (20) report: separate listening from reading comprehension
            val storyItems = ArabicStoryCatalog.allStories.map { spec ->
                val comp = storyState.comprehensionByStory[spec.id]
                val mode = comp?.modeUsed ?: storyState.readingModeByStory[spec.id]
                StoryReportItem(
                    storyId = spec.id,
                    titleAr = spec.titleAr,
                    level = spec.level,
                    isCompleted = spec.id in storyState.completedStoryIds,
                    isFavorite = spec.id in storyState.favoriteStoryIds,
                    lastMode = mode,
                    completedIndependently = spec.id in storyState.independentCompletedStoryIds,
                    bestCorrectCount = comp?.correctCount ?: 0,
                    totalQuestionsCount = comp?.totalCount ?: spec.questions.size,
                    hintsUsed = storyState.hintsUsedByStory[spec.id] ?: 0
                )
            }
            val storiesSummary = StoryAnalyticsSummary(
                totalStories = ArabicStoryCatalog.allStories.size,
                completedStoriesCount = storyState.completedStoryIds.size,
                independentReadStoriesCount = storyState.independentCompletedStoryIds.size,
                listeningOnlyCompletedCount = storyItems.count { it.isCompleted && it.lastMode == StoryReadingMode.READ_TO_ME },
                guidedCompletedCount = storyItems.count { it.isCompleted && it.lastMode == StoryReadingMode.READ_WITH_ME },
                totalComprehensionCorrect = storyState.comprehensionByStory.values.sumOf { it.correctCount },
                totalComprehensionQuestionsAnswered = storyState.comprehensionByStory.values.sumOf { it.totalCount },
                totalHintsUsed = storyState.hintsUsedByStory.values.sum(),
                unlockedBadgesCount = storyState.unlockedBadgeIds.size,
                unlockedDecorCount = storyState.unlockedDecorIds.size,
                items = storyItems
            )

            // Games (12) report: academic performance vs decorative collectibles cleanly separated
            val recordsByGameName = gameRecords.groupBy { it.gameName }
            val attemptsByActivity = attempts.groupBy { it.activityType }
            val gameItems = GameType.values().map { gameType ->
                val recs = recordsByGameName[gameType.arabicTitle].orEmpty()
                val gAttempts = attemptsByActivity[gameType.activityType.name].orEmpty()
                GameAnalyticsItem(
                    gameType = gameType,
                    sessionsPlayed = recs.size,
                    bestScore = recs.maxOfOrNull { it.score } ?: 0,
                    totalStarsEarned = recs.sumOf { it.starsEarned },
                    attemptCount = gAttempts.size,
                    correctAttempts = gAttempts.count { it.isCorrect },
                    lastPlayedTimestamp = maxOf(
                        recs.maxOfOrNull { it.timestamp } ?: 0L,
                        gAttempts.maxOfOrNull { it.timestamp } ?: 0L
                    )
                )
            }
            val collectiblesCount = gameCustomization.rescuedAnimalIds.size +
                gameCustomization.collectedMemoryTreasureIds.size +
                gameCustomization.caughtFishSpeciesIds.size +
                gameCustomization.savedRobots.size +
                gameCustomization.cityState.placedItems.size

            val gamesSummary = GameAnalyticsSummary(
                totalSessionsPlayed = gameRecords.size,
                distinctGamesPlayedCount = gameItems.count { it.sessionsPlayed > 0 || it.attemptCount > 0 },
                totalGameStars = gameRecords.sumOf { it.starsEarned },
                collectiblesCount = collectiblesCount,
                items = gameItems
            )

            // Time-range activity report
            val activityReport = buildActivityReport(
                sessions = sessions,
                attempts = attempts,
                timeRange = timeRange,
                today = today,
                zoneId = zoneId
            )

            val recommendations = ParentRecommendationEngine.generateRecommendations(
                overview = overview,
                skills = skillDiagnostics,
                letters = letterDetails,
                handwriting = handwritingSummary,
                vocabReading = vocabReadingSummary,
                stories = storiesSummary,
                skillProgressList = skillProgress,
                nowMillis = nowMillis
            )

            val audioInventory = if (context != null) {
                AudioCatalog.getAssetInventory(context)
            } else {
                AudioCatalog.AudioAssetInventory(0, 0, 0, 0, 0)
            }

            return ParentsDashboardSnapshot(
                profile = profile,
                overview = overview,
                skills = skillDiagnostics,
                letters = letterDetails,
                handwriting = handwritingSummary,
                vocabularyAndReading = vocabReadingSummary,
                stories = storiesSummary,
                games = gamesSummary,
                activityReport = activityReport,
                recommendations = recommendations,
                screenTimeSettings = screenTimeSettings,
                audioDiagnostics = AudioDiagnosticsInfo(
                    inventory = audioInventory,
                    ttsArabicStatus = ttsArabicStatus
                )
            )
        }

        private fun isPassiveListeningActivity(activityTypeName: String): Boolean {
            return activityTypeName == ActivityType.STORY_LISTENING.name ||
                activityTypeName == ActivityType.TRACING_GUIDED.name
        }

        private fun resolveSkillStatus(
            attemptsCount: Int,
            independentAttempts: Int,
            masteryPercent: Int,
            dueOrConfused: Boolean
        ): SkillStatus {
            return when {
                attemptsCount == 0 -> SkillStatus.NOT_STARTED
                attemptsCount < MasteryCalculator.MIN_ATTEMPTS_FOR_MASTERY -> SkillStatus.INSUFFICIENT_DATA
                masteryPercent >= MasteryCalculator.MASTERY_THRESHOLD && !dueOrConfused && independentAttempts > 0 -> SkillStatus.MASTERED
                dueOrConfused -> SkillStatus.NEEDS_REVIEW
                else -> SkillStatus.LEARNING
            }
        }

        private fun buildActivityReport(
            sessions: List<LearningActivitySessionEntity>,
            attempts: List<LearningAttemptEntity>,
            timeRange: DashboardTimeRange,
            today: LocalDate,
            zoneId: ZoneId
        ): ActivityTimeReport {
            val minDate: LocalDate? = when (timeRange) {
                DashboardTimeRange.TODAY -> today
                DashboardTimeRange.LAST_7_DAYS -> today.minusDays(6)
                DashboardTimeRange.LAST_30_DAYS -> today.minusDays(29)
                DashboardTimeRange.ALL_TIME -> null
            }
            val minEpochMs = minDate?.atStartOfDay(zoneId)?.toInstant()?.toEpochMilli() ?: 0L

            val rangeSessions = sessions.filter { it.startedAtEpochMs >= minEpochMs }
            val rangeAttempts = attempts.filter { it.timestamp >= minEpochMs }

            val dateFormatter = DateTimeFormatter.ofPattern("MM/dd")
            val sessionsByDay = rangeSessions.groupBy {
                Instant.ofEpochMilli(it.startedAtEpochMs).atZone(zoneId).toLocalDate()
            }
            val attemptsByDay = rangeAttempts.groupBy {
                Instant.ofEpochMilli(it.timestamp).atZone(zoneId).toLocalDate()
            }

            val daysToShow: List<LocalDate> = when (timeRange) {
                DashboardTimeRange.TODAY -> listOf(today)
                DashboardTimeRange.LAST_7_DAYS -> (6 downTo 0).map { today.minusDays(it.toLong()) }
                DashboardTimeRange.LAST_30_DAYS -> (29 downTo 0).map { today.minusDays(it.toLong()) }
                DashboardTimeRange.ALL_TIME -> {
                    val allDates = (sessionsByDay.keys + attemptsByDay.keys).sorted()
                    if (allDates.isEmpty()) listOf(today) else allDates.takeLast(14)
                }
            }

            val dailyPoints = daysToShow.map { d ->
                val secs = sessionsByDay[d]?.sumOf { it.durationSeconds } ?: 0L
                val attCount = attemptsByDay[d]?.size ?: 0
                DailyActivityPoint(
                    dateKey = d.toString(),
                    labelShort = d.format(dateFormatter),
                    activeMinutes = (secs / 60L).toInt(),
                    attemptsCount = attCount
                )
            }

            val totalSeconds = rangeSessions.sumOf { it.durationSeconds }
            val totalMinutes = (totalSeconds / 60L).toInt()
            val activeDays = dailyPoints.count { it.activeMinutes > 0 || it.attemptsCount > 0 }
            val avgPerActive = if (activeDays == 0) 0 else (totalMinutes / activeDays)

            val categoryMap = rangeSessions
                .groupBy { it.activityCategory }
                .mapValues { (_, list) -> (list.sumOf { it.durationSeconds } / 60L).toInt() }
                .filterValues { it > 0 }

            return ActivityTimeReport(
                range = timeRange,
                totalMinutesInRange = totalMinutes,
                totalAttemptsInRange = rangeAttempts.size,
                averageMinutesPerActiveDay = avgPerActive,
                dailyPoints = dailyPoints,
                timeByCategoryMinutes = categoryMap
            )
        }
    }
}
