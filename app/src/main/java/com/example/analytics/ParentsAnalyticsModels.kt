package com.example.analytics

import com.example.audio.AudioCatalog
import com.example.audio.TtsArabicStatus
import com.example.data.curriculum.VocabularyCategory
import com.example.data.local.KidProfileEntity
import com.example.engine.SkillType
import com.example.game.GameType
import com.example.handwriting.LetterFormType
import com.example.profile.ScreenTimeSettingsState
import com.example.reading.ReadingRoomId
import com.example.story.StoryLevel
import com.example.story.StoryReadingMode

enum class DashboardTimeRange {
    TODAY,
    LAST_7_DAYS,
    LAST_30_DAYS,
    ALL_TIME
}

enum class SkillStatus {
    NOT_STARTED,
    INSUFFICIENT_DATA,
    LEARNING,
    NEEDS_REVIEW,
    MASTERED
}

enum class HandwritingErrorCategory {
    DIRECTION,
    STROKE_ORDER,
    INCOMPLETE_PARTS,
    DOTS,
    HIGH_DEVIATION
}

data class ParentsOverviewSummary(
    val profileId: String = KidProfileEntity.DEFAULT_PROFILE_ID,
    val childName: String = "",
    val hasStartedLearning: Boolean = false,
    val stars: Int = 0,
    val coins: Int = 0,
    val currentLevel: Int = 1,
    val overallMasteryPercent: Int = 0,
    val masteredLettersCount: Int = 0,
    val inProgressLettersCount: Int = 0,
    val totalAttempts: Int = 0,
    val independentAttempts: Int = 0,
    val assistedAttempts: Int = 0,
    val totalCorrect: Int = 0,
    val totalWrong: Int = 0,
    val activeMinutesToday: Int = 0,
    val activeMinutes7Days: Int = 0,
    val activeMinutes30Days: Int = 0,
    val activeMinutesAllTime: Int = 0,
    val activeDaysCount: Int = 0,
    val completedChallengesCount: Int = 0,
    val lastPracticedTimestamp: Long = 0L
)

data class SkillDiagnosticItem(
    val skillType: SkillType,
    val status: SkillStatus,
    val masteryPercent: Int,
    val attemptsCount: Int,
    val independentAttempts: Int,
    val assistedAttempts: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val accuracyPercent: Int,
    val needsReviewTargetsCount: Int,
    val lastPracticedTimestamp: Long
)

data class LetterDiagnosticDetail(
    val char: String,
    val letterName: String,
    val status: SkillStatus,
    val masteryPercent: Int,
    val visualCount: Int,
    val soundCount: Int,
    val writingScore: Int,
    val confusedCount: Int,
    val totalAttempts: Int,
    val independentAttempts: Int,
    val assistedAttempts: Int,
    val formsPracticed: Set<LetterFormType>,
    val handwritingAttemptsCount: Int,
    val handwritingPassedFreeCount: Int,
    val dominantHandwritingError: HandwritingErrorCategory?,
    val lastPracticedTime: Long
)

data class HandwritingDiagnosticSummary(
    val totalAttempts: Int = 0,
    val freeWritingAttempts: Int = 0,
    val freeWritingPassed: Int = 0,
    val guidedAttempts: Int = 0,
    val averageOverallScore: Int = 0,
    val formsPracticed: Set<LetterFormType> = emptySet(),
    val errorBreakdown: Map<HandwritingErrorCategory, Int> = emptyMap(),
    val lettersNeedingPractice: List<String> = emptyList()
)

data class ReadingRoomAnalyticsItem(
    val roomId: ReadingRoomId,
    val masteryPercent: Int,
    val completedItemsCount: Int,
    val totalItemsCount: Int,
    val errorCount: Int,
    val hintCount: Int,
    val isRecommendedNext: Boolean
)

data class VocabularyReadingSummary(
    val totalCatalogWords: Int = 0,
    val masteredWordIdsCount: Int = 0,
    val reviewWordsCount: Int = 0,
    val categoriesExploredCount: Int = 0,
    val totalCategoriesCount: Int = VocabularyCategory.values().size,
    val roomItems: List<ReadingRoomAnalyticsItem> = emptyList(),
    val masteredSyllablesCount: Int = 0,
    val masteredSentencesCount: Int = 0,
    val masteredComprehensionCount: Int = 0
)

data class StoryReportItem(
    val storyId: String,
    val titleAr: String,
    val level: StoryLevel,
    val isCompleted: Boolean,
    val isFavorite: Boolean,
    val lastMode: StoryReadingMode?,
    val completedIndependently: Boolean,
    val bestCorrectCount: Int,
    val totalQuestionsCount: Int,
    val hintsUsed: Int
)

data class StoryAnalyticsSummary(
    val totalStories: Int = 20,
    val completedStoriesCount: Int = 0,
    val independentReadStoriesCount: Int = 0,
    val listeningOnlyCompletedCount: Int = 0,
    val guidedCompletedCount: Int = 0,
    val totalComprehensionCorrect: Int = 0,
    val totalComprehensionQuestionsAnswered: Int = 0,
    val totalHintsUsed: Int = 0,
    val unlockedBadgesCount: Int = 0,
    val unlockedDecorCount: Int = 0,
    val items: List<StoryReportItem> = emptyList()
)

data class GameAnalyticsItem(
    val gameType: GameType,
    val sessionsPlayed: Int,
    val bestScore: Int,
    val totalStarsEarned: Int,
    val attemptCount: Int,
    val correctAttempts: Int,
    val lastPlayedTimestamp: Long
)

data class GameAnalyticsSummary(
    val totalSessionsPlayed: Int = 0,
    val distinctGamesPlayedCount: Int = 0,
    val totalGameStars: Int = 0,
    val collectiblesCount: Int = 0,
    val items: List<GameAnalyticsItem> = emptyList()
)

data class DailyActivityPoint(
    val dateKey: String,
    val labelShort: String,
    val activeMinutes: Int,
    val attemptsCount: Int
)

data class ActivityTimeReport(
    val range: DashboardTimeRange = DashboardTimeRange.LAST_7_DAYS,
    val totalMinutesInRange: Int = 0,
    val totalAttemptsInRange: Int = 0,
    val averageMinutesPerActiveDay: Int = 0,
    val dailyPoints: List<DailyActivityPoint> = emptyList(),
    val timeByCategoryMinutes: Map<String, Int> = emptyMap()
)

enum class RecommendationLaunchTarget {
    LETTER_LEARNING,
    LETTER_TRACING,
    PHONETIC_EXERCISES,
    READING_CASTLE_ROOM,
    STORIES_CASTLE,
    GAMES_HUB,
    WORDS_FOREST
}

data class ParentRecommendation(
    val id: String,
    val priority: Int,
    val category: SkillType?,
    val titleKey: RecommendationTextKey,
    val bodyKey: RecommendationTextKey,
    val actionKey: RecommendationTextKey,
    val formatArgs: List<String> = emptyList(),
    val launchTarget: RecommendationLaunchTarget,
    val targetChar: String? = null,
    val targetRoomId: ReadingRoomId? = null
)

enum class RecommendationTextKey {
    START_FIRST_LETTERS_TITLE,
    START_FIRST_LETTERS_BODY,
    REVIEW_DUE_LETTERS_TITLE,
    REVIEW_DUE_LETTERS_BODY,
    HANDWRITING_DOTS_TITLE,
    HANDWRITING_DOTS_BODY,
    HANDWRITING_DIRECTION_TITLE,
    HANDWRITING_DIRECTION_BODY,
    CONFUSED_PAIR_PHONETIC_TITLE,
    CONFUSED_PAIR_PHONETIC_BODY,
    WEAK_SKILL_TITLE,
    WEAK_SKILL_BODY,
    NEXT_READING_ROOM_TITLE,
    NEXT_READING_ROOM_BODY,
    TRY_GUIDED_STORY_TITLE,
    TRY_GUIDED_STORY_BODY,
    KEEP_MOMENTUM_TITLE,
    KEEP_MOMENTUM_BODY,
    ACTION_OPEN_LETTER,
    ACTION_PRACTICE_WRITING,
    ACTION_PRACTICE_PHONETICS,
    ACTION_OPEN_READING_ROOM,
    ACTION_OPEN_STORIES,
    ACTION_OPEN_GAMES
}

data class AudioDiagnosticsInfo(
    val inventory: AudioCatalog.AudioAssetInventory = AudioCatalog.AudioAssetInventory(0, 0, 0, 0, 0),
    val ttsArabicStatus: TtsArabicStatus = TtsArabicStatus.UNINITIALIZED
)

data class ParentsDashboardSnapshot(
    val profile: KidProfileEntity? = null,
    val overview: ParentsOverviewSummary = ParentsOverviewSummary(),
    val skills: List<SkillDiagnosticItem> = emptyList(),
    val letters: List<LetterDiagnosticDetail> = emptyList(),
    val handwriting: HandwritingDiagnosticSummary = HandwritingDiagnosticSummary(),
    val vocabularyAndReading: VocabularyReadingSummary = VocabularyReadingSummary(),
    val stories: StoryAnalyticsSummary = StoryAnalyticsSummary(),
    val games: GameAnalyticsSummary = GameAnalyticsSummary(),
    val activityReport: ActivityTimeReport = ActivityTimeReport(),
    val recommendations: List<ParentRecommendation> = emptyList(),
    val screenTimeSettings: ScreenTimeSettingsState = ScreenTimeSettingsState(),
    val audioDiagnostics: AudioDiagnosticsInfo = AudioDiagnosticsInfo()
)
