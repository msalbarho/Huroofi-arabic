package com.example.engine

object SpacedRepetitionEngine {

    val REVIEW_INTERVALS_DAYS = listOf(1, 3, 7, 14)
    private const val DAY_MILLIS = 24L * 60L * 60L * 1000L

    fun calculateNextReview(
        currentStage: Int,
        easeFactor: Float,
        isCorrect: Boolean,
        assistanceLevel: Int,
        currentActivityType: ActivityType,
        nowMillis: Long = System.currentTimeMillis()
    ): SpacedRepetitionUpdate {
        return if (isCorrect) {
            val nextStage = if (assistanceLevel >= 2) {
                currentStage.coerceAtLeast(1)
            } else {
                (currentStage + 1).coerceAtMost(REVIEW_INTERVALS_DAYS.size)
            }
            val baseDays = REVIEW_INTERVALS_DAYS[(nextStage - 1).coerceIn(0, REVIEW_INTERVALS_DAYS.lastIndex)]
            val newEase = when {
                assistanceLevel == 0 -> (easeFactor + 0.05f).coerceIn(0.8f, 1.4f)
                assistanceLevel == 1 -> easeFactor.coerceIn(0.8f, 1.4f)
                else -> (easeFactor - 0.1f).coerceIn(0.8f, 1.4f)
            }
            // Adjust interval gently if the child needed assistance
            val effectiveIntervalMs = if (assistanceLevel == 0) {
                baseDays * DAY_MILLIS
            } else {
                (baseDays * DAY_MILLIS * 0.75f).toLong()
            }
            SpacedRepetitionUpdate(
                reviewStage = nextStage,
                easeFactor = newEase,
                nextReviewTimestamp = nowMillis + effectiveIntervalMs,
                recommendedActivity = currentActivityType
            )
        } else {
            val steppedBackStage = (currentStage - 1).coerceAtLeast(0)
            val newEase = (easeFactor - 0.15f).coerceIn(0.6f, 1.4f)
            SpacedRepetitionUpdate(
                reviewStage = steppedBackStage,
                easeFactor = newEase,
                // Schedule immediately for gentle review with a different activity
                nextReviewTimestamp = nowMillis,
                recommendedActivity = suggestAlternativeActivity(currentActivityType)
            )
        }
    }

    fun suggestAlternativeActivity(lastActivity: ActivityType): ActivityType {
        return when (lastActivity) {
            ActivityType.LETTER_QUIZ -> ActivityType.BALLOON_POP
            ActivityType.SIMILAR_LETTER_QUIZ -> ActivityType.CAR_RACING
            ActivityType.LETTER_FORMS_QUIZ -> ActivityType.LETTER_QUIZ
            ActivityType.BALLOON_POP -> ActivityType.LETTER_QUIZ
            ActivityType.CAR_RACING -> ActivityType.BALLOON_POP
            ActivityType.TRACING_GUIDED -> ActivityType.TRACING_VERIFY
            ActivityType.TRACING_VERIFY -> ActivityType.LETTER_QUIZ
            ActivityType.TRACING_FULL -> ActivityType.TRACING_PARTIAL
            ActivityType.TRACING_PARTIAL -> ActivityType.TRACING_FULL
            ActivityType.FREE_WRITING -> ActivityType.TRACING_PARTIAL
            ActivityType.HARAKAT_QUIZ -> ActivityType.HARAKAT_WORD_QUIZ
            ActivityType.HARAKAT_WORD_QUIZ -> ActivityType.WORD_TRAIN
            ActivityType.WORDS_CHALLENGE -> ActivityType.WORD_TRAIN
            ActivityType.WORD_TRAIN -> ActivityType.WORDS_CHALLENGE
            ActivityType.LETTER_ADVENTURE -> ActivityType.CAR_RACING
            ActivityType.LITTLE_SUPERMARKET -> ActivityType.WORDS_CHALLENGE
            ActivityType.SPACE_ADVENTURE -> ActivityType.BALLOON_POP
            ActivityType.ANIMAL_RESCUE -> ActivityType.MAGIC_MEMORY
            ActivityType.MAGIC_MEMORY -> ActivityType.LETTER_FISHING
            ActivityType.LETTER_FISHING -> ActivityType.ANIMAL_RESCUE
            ActivityType.CITY_BUILDER -> ActivityType.WORD_TRAIN
            ActivityType.ICE_CREAM_SHOP -> ActivityType.LITTLE_SUPERMARKET
            ActivityType.ROBOT_LABORATORY -> ActivityType.LETTER_ADVENTURE
            ActivityType.STORY_COMPREHENSION -> ActivityType.READING_COMPREHENSION_PRACTICE
            ActivityType.STORY_LISTENING -> ActivityType.STORY_GUIDED_READING
            ActivityType.STORY_GUIDED_READING -> ActivityType.READING_COMPREHENSION_PRACTICE
            ActivityType.STORY_INDEPENDENT_READING -> ActivityType.READING_SENTENCE_PRACTICE
            ActivityType.PHONETIC_DISCRIMINATION -> ActivityType.BALLOON_POP
            ActivityType.READING_HARAKAT_PRACTICE -> ActivityType.HARAKAT_WORD_QUIZ
            ActivityType.READING_MADD_PRACTICE -> ActivityType.READING_SYLLABLE_BLENDING
            ActivityType.READING_SYLLABLE_BLENDING -> ActivityType.WORD_TRAIN
            ActivityType.READING_WORD_PRACTICE -> ActivityType.WORDS_CHALLENGE
            ActivityType.READING_SENTENCE_PRACTICE -> ActivityType.READING_COMPREHENSION_PRACTICE
            ActivityType.READING_COMPREHENSION_PRACTICE -> ActivityType.READING_SENTENCE_PRACTICE
            ActivityType.READING_LISTENING_CHECK -> ActivityType.READING_COMPREHENSION_PRACTICE
        }
    }

    fun isDueForReview(
        nextReviewTimestamp: Long,
        attemptsCount: Int,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        if (attemptsCount <= 0) return false
        return nextReviewTimestamp in 1L..nowMillis
    }
}
