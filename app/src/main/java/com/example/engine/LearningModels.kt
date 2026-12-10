package com.example.engine

enum class SkillType(val arabicLabel: String) {
    VISUAL_RECOGNITION("التَّعَرُّفُ الْبَصَرِيُّ"),
    PHONETIC_RECOGNITION("التَّعَرُّفُ الصَّوْتِيُّ"),
    WRITING("كِتَابَةُ الْحَرْفِ"),
    SIMILAR_LETTERS_DISCRIMINATION("تَمْيِيزُ الْحُرُوفِ الْمُتَشَابِهَةِ"),
    LETTER_FORMS("أَشْكَالُ الْحَرْفِ"),
    HARAKAT("الْحَرَكَاتُ وَالتَّشْكِيلُ"),
    MADD_DISCRIMINATION("تَمْيِيزُ الْمُدُودِ"),
    SYLLABLE_READING("قِرَاءَةُ الْمَقَاطِعِ"),
    WORD_KNOWLEDGE("مَعْرِفَةُ الْكَلِمَاتِ"),
    WORD_COMPREHENSION("فَهْمُ الْكَلِمَاتِ"),
    SENTENCE_READING("قِرَاءَةُ الْجُمَلِ"),
    READING_COMPREHENSION("فَهْمُ الْقِرَاءَةِ"),
    LISTENING_COMPREHENSION("فَهْمُ الِاسْتِمَاعِ"),
    PRE_WRITING("التَّهْيِئَةُ لِلْكِتَابَةِ")
}

enum class ActivityType(val arabicName: String) {
    LETTER_QUIZ("اخْتِبَارُ الْحَرْفِ"),
    SIMILAR_LETTER_QUIZ("تَمْيِيزُ الْحُرُوفِ الْمُتَشَابِهَةِ"),
    LETTER_FORMS_QUIZ("أَشْكَالُ الْحَرْفِ"),
    TRACING_GUIDED("تَتَبُّعُ الْكِتَابَةِ الْمُوَجَّهُ"),
    TRACING_VERIFY("تَحَقُّقُ كِتَابَةِ الْحَرْفِ"),
    TRACING_FULL("التَّتَبُّعُ الْكَامِلُ"),
    TRACING_PARTIAL("الْمُسَاعَدَةُ الْجُزْئِيَّةُ"),
    FREE_WRITING("الْكِتَابَةُ الْحُرَّةُ"),
    HARAKAT_QUIZ("تَمْيِيزُ الْحَرَكَاتِ"),
    HARAKAT_WORD_QUIZ("الْحَرَكَاتُ فِي الْكَلِمَاتِ"),
    WORDS_CHALLENGE("تَحَدِّي غَابَةِ الْكَلِمَاتِ"),
    BALLOON_POP("فَرْقَعَةُ الْبَالُونَاتِ"),
    CAR_RACING("سِبَاقُ السَّيَّارَاتِ"),
    WORD_TRAIN("قِطَارُ الْكَلِمَاتِ"),
    LETTER_ADVENTURE("مُغَامَرَةُ الْحُرُوفِ"),
    LITTLE_SUPERMARKET("السُّوبَر مَارْكِت"),
    SPACE_ADVENTURE("رِحْلَةُ الْفَضَاءِ"),
    ANIMAL_RESCUE("إِنْقَاذُ الْحَيَوَانَاتِ"),
    MAGIC_MEMORY("الذَّاكِرَةُ السِّحْرِيَّةُ"),
    LETTER_FISHING("صَيْدُ الْأَسْمَاكِ"),
    CITY_BUILDER("بِنَاءُ الْمَدِينَةِ"),
    ICE_CREAM_SHOP("مَتْجَرُ الْآيْس كْرِيمِ"),
    ROBOT_LABORATORY("مُخْتَبَرُ الرُّوبُوتِ"),
    STORY_COMPREHENSION("فَهْمُ الْقِصَّةِ"),
    STORY_LISTENING("الِاسْتِمَاعُ لِلْقِصَّةِ"),
    STORY_GUIDED_READING("الْقِرَاءَةُ الْمُوَجَّهَةُ لِلْقِصَّةِ"),
    STORY_INDEPENDENT_READING("الْقِرَاءَةُ الْمُسْتَقِلَّةُ لِلْقِصَّةِ"),
    PHONETIC_DISCRIMINATION("التَّمْيِيزُ الصَّوْتِيُّ"),
    READING_HARAKAT_PRACTICE("تَدْرِيبُ الْحَرَكَاتِ فِي الْقَلْعَةِ"),
    READING_MADD_PRACTICE("تَدْرِيبُ الْمُدُودِ فِي الْقَلْعَةِ"),
    READING_SYLLABLE_BLENDING("تَرْكِيبُ الْمَقَاطِعِ الصَّوْتِيَّةِ"),
    READING_WORD_PRACTICE("قِرَاءَةُ الْكَلِمَاتِ وَبِنَاؤُهَا"),
    READING_SENTENCE_PRACTICE("قِرَاءَةُ الْجُمَلِ وَتَرْتِيبُهَا"),
    READING_COMPREHENSION_PRACTICE("فَهْمُ الْقِرَاءَةِ وَالْمَشَاهِدِ"),
    READING_LISTENING_CHECK("التَّحَقُّقُ السَّمْعِيُّ لِلْقِرَاءَةِ")
}

data class AttemptInput(
    val attemptId: String,
    val targetId: String,
    val skillType: SkillType,
    val activityType: ActivityType,
    val isCorrect: Boolean,
    val assistanceLevel: Int = 0,
    val responseTimeMs: Long = 0L,
    val timestamp: Long = System.currentTimeMillis(),
    val rawScore: Int? = null,
    val linkedLetterChar: String? = null
)

data class SpacedRepetitionUpdate(
    val reviewStage: Int,
    val easeFactor: Float,
    val nextReviewTimestamp: Long,
    val recommendedActivity: ActivityType
)

data class RecommendedNextAction(
    val destination: String,
    val letterIndex: Int = 0,
    val targetId: String? = null,
    val recommendedActivity: ActivityType? = null,
    val reason: String
)

data class ParentAnalytics(
    val hasStartedLearning: Boolean = false,
    val totalStars: Int = 0,
    val totalCoins: Int = 0,
    val currentLevel: Int = 1,
    val masteredLettersCount: Int = 0,
    val inProgressLettersCount: Int = 0,
    val totalAttempts: Int = 0,
    val totalCorrect: Int = 0,
    val totalWrong: Int = 0,
    val overallMasteryPercent: Int = 0,
    val lastReviewTimestamp: Long = 0L,
    val skillAverages: Map<SkillType, Int> = SkillType.values().associateWith { 0 },
    val dueForReviewLetters: List<String> = emptyList(),
    val confusedLetters: List<String> = emptyList()
)
