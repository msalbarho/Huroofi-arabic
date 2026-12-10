package com.example.engine

import com.example.data.local.KidProfileEntity
import com.example.data.local.LearningAttemptEntity
import com.example.data.local.LetterProgressEntity
import com.example.data.local.SkillProgressEntity
import com.example.data.model.ArabicCurriculum
import com.example.handwriting.WordHandwriting
import kotlin.math.roundToInt

object LearningEngine {

    val similarLetterGroups: List<List<String>> = listOf(
        listOf("ب", "ت", "ث"),
        listOf("ج", "ح", "خ"),
        listOf("د", "ذ"),
        listOf("ر", "ز"),
        listOf("س", "ش"),
        listOf("ص", "ض"),
        listOf("ط", "ظ"),
        listOf("ع", "غ"),
        listOf("ف", "ق")
    )

    fun getSimilarLettersFor(char: String): List<String> {
        val group = similarLetterGroups.firstOrNull { it.contains(char) } ?: return emptyList()
        return group.filter { it != char }
    }

    fun routeForActivity(activityType: ActivityType?): String {
        return when (activityType) {
            ActivityType.TRACING_GUIDED,
            ActivityType.TRACING_VERIFY,
            ActivityType.TRACING_FULL,
            ActivityType.TRACING_PARTIAL,
            ActivityType.FREE_WRITING -> "letter_tracing"
            ActivityType.HARAKAT_QUIZ, ActivityType.HARAKAT_WORD_QUIZ -> "harakat"
            ActivityType.WORDS_CHALLENGE -> "words_forest"
            ActivityType.BALLOON_POP -> "balloon_pop"
            ActivityType.CAR_RACING -> "car_racing"
            ActivityType.WORD_TRAIN -> "word_train"
            ActivityType.LETTER_ADVENTURE -> "letter_adventure"
            ActivityType.LITTLE_SUPERMARKET -> "little_supermarket"
            ActivityType.SPACE_ADVENTURE -> "space_adventure"
            ActivityType.ANIMAL_RESCUE -> "animal_rescue"
            ActivityType.MAGIC_MEMORY -> "magic_memory"
            ActivityType.LETTER_FISHING -> "letter_fishing"
            ActivityType.CITY_BUILDER -> "city_builder"
            ActivityType.ICE_CREAM_SHOP -> "ice_cream_shop"
            ActivityType.ROBOT_LABORATORY -> "robot_laboratory"
            ActivityType.STORY_COMPREHENSION,
            ActivityType.STORY_LISTENING,
            ActivityType.STORY_GUIDED_READING,
            ActivityType.STORY_INDEPENDENT_READING -> "stories"
            ActivityType.PHONETIC_DISCRIMINATION -> "phonetic_exercises"
            ActivityType.READING_HARAKAT_PRACTICE -> "reading_castle:harakat_room"
            ActivityType.READING_MADD_PRACTICE -> "reading_castle:madd_room"
            ActivityType.READING_SYLLABLE_BLENDING -> "reading_castle:syllables_room"
            ActivityType.READING_WORD_PRACTICE -> "reading_castle:words_room"
            ActivityType.READING_SENTENCE_PRACTICE -> "reading_castle:sentences_room"
            ActivityType.READING_COMPREHENSION_PRACTICE -> "reading_castle:comprehension_room"
            ActivityType.READING_LISTENING_CHECK -> "reading_castle:comprehension_room"
            else -> "letter_learning"
        }
    }

    data class StoryRecommendation(
        val story: com.example.story.StoryBookSpec,
        val suggestedMode: com.example.story.StoryReadingMode,
        val isLevel3IndependentReady: Boolean,
        val reasonAr: String
    )

    fun isReadyForLevel3IndependentReading(
        letterProgressList: List<LetterProgressEntity>,
        skillProgressList: List<SkillProgressEntity>
    ): Boolean {
        val masteredLettersCount = letterProgressList.count { it.masteryPercent >= MasteryCalculator.MASTERY_THRESHOLD }
        val wordOrSentenceMastery = skillProgressList
            .filter {
                it.skillType == SkillType.WORD_KNOWLEDGE.name ||
                    it.skillType == SkillType.SENTENCE_READING.name ||
                    it.skillType == SkillType.READING_COMPREHENSION.name
            }
            .maxOfOrNull { it.masteryPercent } ?: 0
        return masteredLettersCount >= 10 && wordOrSentenceMastery >= 40
    }

    fun recommendStoryForLearner(
        letterProgressList: List<LetterProgressEntity>,
        skillProgressList: List<SkillProgressEntity>,
        storyState: com.example.story.StoryProgressState
    ): StoryRecommendation {
        val masteredLetters = letterProgressList.count { it.masteryPercent >= MasteryCalculator.MASTERY_THRESHOLD }
        val level3Ready = isReadyForLevel3IndependentReading(letterProgressList, skillProgressList)
        val completed = storyState.completedStoryIds

        val allowedLevel = when {
            level3Ready && completed.count { it in com.example.story.ArabicStoryCatalog.byLevel(com.example.story.StoryLevel.LEVEL_2).map { s -> s.id } } >= 2 ->
                com.example.story.StoryLevel.LEVEL_3
            masteredLetters >= 4 || completed.count { it in com.example.story.ArabicStoryCatalog.byLevel(com.example.story.StoryLevel.LEVEL_1).map { s -> s.id } } >= 3 ->
                com.example.story.StoryLevel.LEVEL_2
            else -> com.example.story.StoryLevel.LEVEL_1
        }

        val candidatePool = com.example.story.ArabicStoryCatalog.allStories.filter { story ->
            when (allowedLevel) {
                com.example.story.StoryLevel.LEVEL_1 -> story.level == com.example.story.StoryLevel.LEVEL_1
                com.example.story.StoryLevel.LEVEL_2 -> story.level != com.example.story.StoryLevel.LEVEL_3
                com.example.story.StoryLevel.LEVEL_3 -> true
            }
        }

        val chosen = candidatePool.firstOrNull { it.id !in completed && it.level == allowedLevel }
            ?: candidatePool.firstOrNull { it.id !in completed }
            ?: com.example.story.ArabicStoryCatalog.allStories.first()

        val suggestedMode = when {
            chosen.level == com.example.story.StoryLevel.LEVEL_3 && level3Ready ->
                com.example.story.StoryReadingMode.READ_MYSELF
            masteredLetters >= 4 -> com.example.story.StoryReadingMode.READ_WITH_ME
            else -> com.example.story.StoryReadingMode.READ_TO_ME
        }

        val reasonAr = when (allowedLevel) {
            com.example.story.StoryLevel.LEVEL_1 -> "بِدَايَةٌ دَافِئَةٌ بِجُمَلٍ قَصِيرَةٍ وَوَاضِحَةٍ!"
            com.example.story.StoryLevel.LEVEL_2 -> "مُغَامَرَةٌ جَدِيدَةٌ تَنَاسِبُ تَقَدُّمَكَ فِي الْقِرَاءَةِ!"
            com.example.story.StoryLevel.LEVEL_3 -> "أَنْتَ جَاهِزٌ لِقِصَصِ الْأَبْطَالِ الطَّوِيلَةِ وَالْفَهْمِ الْمُسْتَقِلِّ!"
        }

        return StoryRecommendation(
            story = chosen,
            suggestedMode = suggestedMode,
            isLevel3IndependentReady = level3Ready,
            reasonAr = reasonAr
        )
    }

    fun recommendNextActivity(
        profile: KidProfileEntity?,
        skillProgressList: List<SkillProgressEntity>,
        letterProgressList: List<LetterProgressEntity>,
        recentAttempts: List<LearningAttemptEntity>,
        nowMillis: Long = System.currentTimeMillis()
    ): RecommendedNextAction {
        val letterChars = ArabicCurriculum.letters.map { it.char }

        // 1. Check due spaced-repetition items (prioritizing mistakes/confused targets first)
        val dueSkills = skillProgressList
            .filter {
                it.skillType != SkillType.PRE_WRITING.name && it.attemptsCount > 0 &&
                    it.masteryPercent < MasteryCalculator.MASTERY_THRESHOLD &&
                    SpacedRepetitionEngine.isDueForReview(it.nextReviewTimestamp, it.attemptsCount, nowMillis)
            }
            .sortedWith(
                compareByDescending<SkillProgressEntity> { it.wrongCount }
                    .thenBy { it.nextReviewTimestamp }
            )

        val priorityDue = dueSkills.firstOrNull()
        if (priorityDue != null) {
            val letterIndex = letterChars.indexOf(priorityDue.targetId).takeIf { it >= 0 }
                ?: (profile?.lastLetterIndex ?: 0).coerceIn(0, letterChars.lastIndex)
            val suggestedActivity = ActivityType.values()
                .firstOrNull { it.name == priorityDue.recommendedActivityType }
                ?: SpacedRepetitionEngine.suggestAlternativeActivity(
                    ActivityType.values().firstOrNull { it.name == priorityDue.lastActivityType }
                        ?: ActivityType.LETTER_QUIZ
                )
            return RecommendedNextAction(
                destination = if (priorityDue.targetId.startsWith(WordHandwriting.COPY_PREFIX) ||
                    priorityDue.targetId.startsWith(WordHandwriting.DICTATION_PREFIX)) "word_writing"
                    else routeForActivity(suggestedActivity),
                letterIndex = letterIndex,
                targetId = priorityDue.targetId,
                recommendedActivity = suggestedActivity,
                reason = "spaced_repetition_due"
            )
        }

        // 2. Check if child has an in-progress last visited letter that is not yet mastered
        val lastIdx = (profile?.lastLetterIndex ?: 0).coerceIn(0, letterChars.lastIndex)
        val lastChar = letterChars[lastIdx]
        val lastLetterProgress = letterProgressList.firstOrNull { it.char == lastChar }
        val lastLetterSkills = skillProgressList.filter { it.targetId == lastChar }
        val lastHasActivity = (lastLetterProgress?.masteryPercent ?: 0) in 1 until MasteryCalculator.MASTERY_THRESHOLD

        if (lastHasActivity) {
            val writingMastery = lastLetterSkills
                .firstOrNull { it.skillType == SkillType.WRITING.name }?.masteryPercent ?: 0
            val visualMastery = lastLetterSkills
                .firstOrNull { it.skillType == SkillType.VISUAL_RECOGNITION.name }?.masteryPercent ?: 0
            val dest = if (visualMastery >= 70 && writingMastery < 70) "letter_tracing" else "letter_learning"
            return RecommendedNextAction(
                destination = dest,
                letterIndex = lastIdx,
                targetId = lastChar,
                recommendedActivity = if (dest == "letter_tracing") ActivityType.TRACING_VERIFY else ActivityType.LETTER_QUIZ,
                reason = "resume_in_progress_letter"
            )
        }

        // 3. Find first unmastered letter in curriculum order
        val progressByChar = letterProgressList.associateBy { it.char }
        val firstUnmasteredIndex = letterChars.indexOfFirst { ch ->
            val mastery = progressByChar[ch]?.masteryPercent ?: 0
            mastery < MasteryCalculator.MASTERY_THRESHOLD
        }

        if (firstUnmasteredIndex >= 0) {
            val targetChar = letterChars[firstUnmasteredIndex]
            val targetSkills = skillProgressList.filter { it.targetId == targetChar }
            val visualDone = (targetSkills.firstOrNull { it.skillType == SkillType.VISUAL_RECOGNITION.name }?.masteryPercent ?: 0) >= 70
            val writingDone = (targetSkills.firstOrNull { it.skillType == SkillType.WRITING.name }?.masteryPercent ?: 0) >= 70

            val dest = when {
                visualDone && !writingDone -> "letter_tracing"
                else -> "letter_learning"
            }
            return RecommendedNextAction(
                destination = dest,
                letterIndex = firstUnmasteredIndex,
                targetId = targetChar,
                recommendedActivity = if (dest == "letter_tracing") ActivityType.TRACING_GUIDED else ActivityType.LETTER_QUIZ,
                reason = "next_unmastered_letter"
            )
        }

        // 4. All 28 letters mastered: advance into Harakat / Reading Castle / Words / Stories
        val lastRoute = profile?.lastScreenRoute
        val nextDest = when (lastRoute) {
            "harakat" -> "reading_castle:madd_room"
            "reading_castle", "reading_castle:harakat_room", "reading_castle:madd_room" -> "reading_castle:syllables_room"
            "reading_castle:syllables_room" -> "words_forest"
            "words_forest" -> "word_train"
            "word_train" -> "reading_castle:sentences_room"
            "reading_castle:sentences_room" -> "reading_castle:comprehension_room"
            "reading_castle:comprehension_room" -> "stories"
            else -> "reading_castle"
        }
        return RecommendedNextAction(
            destination = nextDest,
            letterIndex = 0,
            reason = "curriculum_extension"
        )
    }

    fun computeParentMetrics(
        profile: KidProfileEntity?,
        skillProgressList: List<SkillProgressEntity>,
        letterProgressList: List<LetterProgressEntity>,
        attempts: List<LearningAttemptEntity>,
        nowMillis: Long = System.currentTimeMillis()
    ): ParentAnalytics {
        val totalAttempts = attempts.size.takeIf { it > 0 } ?: skillProgressList.sumOf { it.attemptsCount }
        val totalCorrect = attempts.count { it.isCorrect }.takeIf { attempts.isNotEmpty() }
            ?: skillProgressList.sumOf { it.correctCount }
        val totalWrong = attempts.count { !it.isCorrect }.takeIf { attempts.isNotEmpty() }
            ?: skillProgressList.sumOf { it.wrongCount }

        val masteredLetters = letterProgressList.count { it.masteryPercent >= MasteryCalculator.MASTERY_THRESHOLD }
        val inProgressLetters = letterProgressList.count {
            it.masteryPercent in 1 until MasteryCalculator.MASTERY_THRESHOLD
        }

        val skillAverages = SkillType.values().associateWith { skillType ->
            val matching = skillProgressList.filter { it.skillType == skillType.name && it.attemptsCount > 0 }
            if (matching.isEmpty()) 0
            else matching.map { it.masteryPercent }.average().roundToInt().coerceIn(0, 100)
        }

        val overallMastery = if (letterProgressList.isEmpty()) {
            0
        } else {
            letterProgressList.map { it.masteryPercent }.average().roundToInt().coerceIn(0, 100)
        }

        val lastReview = maxOf(
            attempts.maxOfOrNull { it.timestamp } ?: 0L,
            skillProgressList.maxOfOrNull { it.lastAttemptTimestamp } ?: 0L,
            letterProgressList.maxOfOrNull { it.lastPracticedTime } ?: 0L
        )

        val letterCharSet = ArabicCurriculum.letters.map { it.char }.toSet()

        val dueLetters = skillProgressList
            .filter {
                it.targetId in letterCharSet &&
                    it.attemptsCount > 0 &&
                    it.masteryPercent < MasteryCalculator.MASTERY_THRESHOLD &&
                    SpacedRepetitionEngine.isDueForReview(it.nextReviewTimestamp, it.attemptsCount, nowMillis)
            }
            .map { it.targetId }
            .distinct()

        val confusedLetters = letterProgressList
            .filter { it.timesConfused > 0 && it.masteryPercent < MasteryCalculator.MASTERY_THRESHOLD }
            .sortedByDescending { it.timesConfused }
            .map { it.char }

        return ParentAnalytics(
            hasStartedLearning = totalAttempts > 0,
            totalStars = profile?.stars ?: 0,
            totalCoins = profile?.coins ?: 0,
            currentLevel = profile?.currentLevel ?: 1,
            masteredLettersCount = masteredLetters,
            inProgressLettersCount = inProgressLetters,
            totalAttempts = totalAttempts,
            totalCorrect = totalCorrect,
            totalWrong = totalWrong,
            overallMasteryPercent = overallMastery,
            lastReviewTimestamp = lastReview,
            skillAverages = skillAverages,
            dueForReviewLetters = dueLetters,
            confusedLetters = confusedLetters
        )
    }
}
