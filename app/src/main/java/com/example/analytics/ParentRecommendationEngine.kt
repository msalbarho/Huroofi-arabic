package com.example.analytics

import com.example.data.local.HandwritingAttemptEntity
import com.example.data.local.LetterProgressEntity
import com.example.data.local.SkillProgressEntity
import com.example.engine.LearningEngine
import com.example.engine.MasteryCalculator
import com.example.engine.SkillType
import com.example.reading.ReadingRoomId

/**
 * Pure local rule-based recommendation generator for Parents Dashboard.
 * Generates honest, evidence-backed next steps strictly from real child data,
 * never medical claims or fabricated issues.
 */
object ParentRecommendationEngine {

    fun generateRecommendations(
        overview: ParentsOverviewSummary,
        skills: List<SkillDiagnosticItem>,
        letters: List<LetterDiagnosticDetail>,
        handwriting: HandwritingDiagnosticSummary,
        vocabReading: VocabularyReadingSummary,
        stories: StoryAnalyticsSummary,
        skillProgressList: List<SkillProgressEntity>,
        nowMillis: Long = System.currentTimeMillis()
    ): List<ParentRecommendation> {
        val result = mutableListOf<ParentRecommendation>()

        if (!overview.hasStartedLearning) {
            result += ParentRecommendation(
                id = "rec_start_first_letter",
                priority = 100,
                category = SkillType.VISUAL_RECOGNITION,
                titleKey = RecommendationTextKey.START_FIRST_LETTERS_TITLE,
                bodyKey = RecommendationTextKey.START_FIRST_LETTERS_BODY,
                actionKey = RecommendationTextKey.ACTION_OPEN_LETTER,
                formatArgs = listOf("أ"),
                launchTarget = RecommendationLaunchTarget.LETTER_LEARNING,
                targetChar = "أ"
            )
            return result
        }

        // 1. Due / confused letters from Spaced Repetition + LetterProgress
        val dueOrConfusedLetters = letters
            .filter { it.status == SkillStatus.NEEDS_REVIEW || it.confusedCount > 0 }
            .sortedWith(compareByDescending<LetterDiagnosticDetail> { it.confusedCount }.thenBy { it.masteryPercent })
            .take(3)

        if (dueOrConfusedLetters.isNotEmpty()) {
            val topChar = dueOrConfusedLetters.first().char
            val joined = dueOrConfusedLetters.joinToString("، ") { it.char }
            result += ParentRecommendation(
                id = "rec_review_letters",
                priority = 95,
                category = SkillType.VISUAL_RECOGNITION,
                titleKey = RecommendationTextKey.REVIEW_DUE_LETTERS_TITLE,
                bodyKey = RecommendationTextKey.REVIEW_DUE_LETTERS_BODY,
                actionKey = RecommendationTextKey.ACTION_OPEN_LETTER,
                formatArgs = listOf(joined),
                launchTarget = RecommendationLaunchTarget.LETTER_LEARNING,
                targetChar = topChar
            )
        }

        // 2. Confused auditory/visual pairs (e.g., س/ص or د/ض) backed by wrong attempts
        val mostConfusedLetter = letters
            .filter { it.confusedCount >= 2 }
            .maxByOrNull { it.confusedCount }
        if (mostConfusedLetter != null) {
            val similarGroup = LearningEngine.getSimilarLettersFor(mostConfusedLetter.char)
            if (similarGroup.isNotEmpty()) {
                val pairDisplay = "${mostConfusedLetter.char} / ${similarGroup.first()}"
                result += ParentRecommendation(
                    id = "rec_confused_pair_${mostConfusedLetter.char}",
                    priority = 90,
                    category = SkillType.PHONETIC_RECOGNITION,
                    titleKey = RecommendationTextKey.CONFUSED_PAIR_PHONETIC_TITLE,
                    bodyKey = RecommendationTextKey.CONFUSED_PAIR_PHONETIC_BODY,
                    actionKey = RecommendationTextKey.ACTION_PRACTICE_PHONETICS,
                    formatArgs = listOf(pairDisplay),
                    launchTarget = RecommendationLaunchTarget.PHONETIC_EXERCISES,
                    targetChar = mostConfusedLetter.char
                )
            }
        }

        // 3. Specific observed handwriting errors (only when real attempts failed for that reason)
        if (handwriting.totalAttempts >= 2) {
            val dotErrors = handwriting.errorBreakdown[HandwritingErrorCategory.DOTS] ?: 0
            val dirErrors = handwriting.errorBreakdown[HandwritingErrorCategory.DIRECTION] ?: 0
            val targetLetter = handwriting.lettersNeedingPractice.firstOrNull() ?: "ب"
            if (dotErrors >= 2) {
                result += ParentRecommendation(
                    id = "rec_hw_dots",
                    priority = 85,
                    category = SkillType.WRITING,
                    titleKey = RecommendationTextKey.HANDWRITING_DOTS_TITLE,
                    bodyKey = RecommendationTextKey.HANDWRITING_DOTS_BODY,
                    actionKey = RecommendationTextKey.ACTION_PRACTICE_WRITING,
                    formatArgs = listOf(targetLetter, dotErrors.toString()),
                    launchTarget = RecommendationLaunchTarget.LETTER_TRACING,
                    targetChar = targetLetter
                )
            } else if (dirErrors >= 2) {
                result += ParentRecommendation(
                    id = "rec_hw_dir",
                    priority = 84,
                    category = SkillType.WRITING,
                    titleKey = RecommendationTextKey.HANDWRITING_DIRECTION_TITLE,
                    bodyKey = RecommendationTextKey.HANDWRITING_DIRECTION_BODY,
                    actionKey = RecommendationTextKey.ACTION_PRACTICE_WRITING,
                    formatArgs = listOf(targetLetter, dirErrors.toString()),
                    launchTarget = RecommendationLaunchTarget.LETTER_TRACING,
                    targetChar = targetLetter
                )
            }
        }

        // 4. Weakest practiced skill below threshold
        val weakSkill = skills
            .filter {
                it.skillType != SkillType.PRE_WRITING &&
                    it.attemptsCount >= MasteryCalculator.MIN_ATTEMPTS_FOR_MASTERY &&
                    (it.status == SkillStatus.NEEDS_REVIEW || it.masteryPercent < 65)
            }
            .minByOrNull { it.masteryPercent }

        if (weakSkill != null) {
            val target = when (weakSkill.skillType) {
                SkillType.WRITING -> RecommendationLaunchTarget.LETTER_TRACING
                SkillType.PHONETIC_RECOGNITION, SkillType.LISTENING_COMPREHENSION -> RecommendationLaunchTarget.PHONETIC_EXERCISES
                SkillType.HARAKAT -> RecommendationLaunchTarget.READING_CASTLE_ROOM
                SkillType.MADD_DISCRIMINATION -> RecommendationLaunchTarget.READING_CASTLE_ROOM
                SkillType.SYLLABLE_READING -> RecommendationLaunchTarget.READING_CASTLE_ROOM
                SkillType.SENTENCE_READING -> RecommendationLaunchTarget.READING_CASTLE_ROOM
                SkillType.READING_COMPREHENSION -> RecommendationLaunchTarget.READING_CASTLE_ROOM
                SkillType.WORD_KNOWLEDGE, SkillType.WORD_COMPREHENSION -> RecommendationLaunchTarget.WORDS_FOREST
                else -> RecommendationLaunchTarget.LETTER_LEARNING
            }
            val room = when (weakSkill.skillType) {
                SkillType.HARAKAT -> ReadingRoomId.HARAKAT_ROOM
                SkillType.MADD_DISCRIMINATION -> ReadingRoomId.MADD_ROOM
                SkillType.SYLLABLE_READING -> ReadingRoomId.SYLLABLES_ROOM
                SkillType.SENTENCE_READING -> ReadingRoomId.SENTENCES_ROOM
                SkillType.READING_COMPREHENSION -> ReadingRoomId.COMPREHENSION_ROOM
                else -> null
            }
            result += ParentRecommendation(
                id = "rec_weak_skill_${weakSkill.skillType.name}",
                priority = 80,
                category = weakSkill.skillType,
                titleKey = RecommendationTextKey.WEAK_SKILL_TITLE,
                bodyKey = RecommendationTextKey.WEAK_SKILL_BODY,
                actionKey = if (room != null) RecommendationTextKey.ACTION_OPEN_READING_ROOM else RecommendationTextKey.ACTION_OPEN_GAMES,
                formatArgs = listOf(weakSkill.skillType.name, weakSkill.masteryPercent.toString()),
                launchTarget = target,
                targetRoomId = room
            )
        }

        // 5. Next recommended Reading Castle room once basic letters started
        val nextRoom = vocabReading.roomItems.firstOrNull { it.isRecommendedNext }
        if (nextRoom != null && overview.masteredLettersCount >= 3 && nextRoom.masteryPercent < 80) {
            result += ParentRecommendation(
                id = "rec_next_room_${nextRoom.roomId.id}",
                priority = 70,
                category = nextRoom.roomId.primarySkillType,
                titleKey = RecommendationTextKey.NEXT_READING_ROOM_TITLE,
                bodyKey = RecommendationTextKey.NEXT_READING_ROOM_BODY,
                actionKey = RecommendationTextKey.ACTION_OPEN_READING_ROOM,
                formatArgs = listOf(nextRoom.roomId.id, nextRoom.masteryPercent.toString()),
                launchTarget = RecommendationLaunchTarget.READING_CASTLE_ROOM,
                targetRoomId = nextRoom.roomId
            )
        }

        // 6. Story recommendation if few stories completed independently
        if (stories.completedStoriesCount < stories.totalStories && overview.masteredLettersCount >= 2) {
            result += ParentRecommendation(
                id = "rec_story_next",
                priority = 60,
                category = SkillType.READING_COMPREHENSION,
                titleKey = RecommendationTextKey.TRY_GUIDED_STORY_TITLE,
                bodyKey = RecommendationTextKey.TRY_GUIDED_STORY_BODY,
                actionKey = RecommendationTextKey.ACTION_OPEN_STORIES,
                formatArgs = listOf(stories.completedStoriesCount.toString(), stories.totalStories.toString()),
                launchTarget = RecommendationLaunchTarget.STORIES_CASTLE
            )
        }

        if (result.isEmpty()) {
            result += ParentRecommendation(
                id = "rec_keep_momentum",
                priority = 50,
                category = null,
                titleKey = RecommendationTextKey.KEEP_MOMENTUM_TITLE,
                bodyKey = RecommendationTextKey.KEEP_MOMENTUM_BODY,
                actionKey = RecommendationTextKey.ACTION_OPEN_GAMES,
                formatArgs = listOf(overview.masteredLettersCount.toString()),
                launchTarget = RecommendationLaunchTarget.GAMES_HUB
            )
        }

        return result.sortedByDescending { it.priority }.take(5)
    }

    internal fun dominantHandwritingError(attempts: List<HandwritingAttemptEntity>): HandwritingErrorCategory? {
        val counts = mutableMapOf<HandwritingErrorCategory, Int>()
        attempts.filter { !it.isCorrect }.forEach { hw ->
            if (!hw.dotsValid) counts[HandwritingErrorCategory.DOTS] = (counts[HandwritingErrorCategory.DOTS] ?: 0) + 1
            if (!hw.directionValid) counts[HandwritingErrorCategory.DIRECTION] = (counts[HandwritingErrorCategory.DIRECTION] ?: 0) + 1
            if (!hw.partsComplete) counts[HandwritingErrorCategory.INCOMPLETE_PARTS] = (counts[HandwritingErrorCategory.INCOMPLETE_PARTS] ?: 0) + 1
            if (hw.pathCoverage < 60) counts[HandwritingErrorCategory.HIGH_DEVIATION] = (counts[HandwritingErrorCategory.HIGH_DEVIATION] ?: 0) + 1
        }
        return counts.maxByOrNull { it.value }?.key
    }
}
