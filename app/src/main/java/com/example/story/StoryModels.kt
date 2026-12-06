package com.example.story

enum class StoryLevel(
    val levelNumber: Int,
    val titleAr: String,
    val subtitleAr: String,
    val requiredLettersMasteredForIndependentSuggestion: Int
) {
    LEVEL_1(
        levelNumber = 1,
        titleAr = "الْقَارِئُ الصَّغِيرُ",
        subtitleAr = "جُمَلٌ قَصِيرَةٌ وَسَهْلَةٌ (٣ - ٤ صَفَحَاتٍ)",
        requiredLettersMasteredForIndependentSuggestion = 0
    ),
    LEVEL_2(
        levelNumber = 2,
        titleAr = "الْقَارِئُ الْمُغَامِرُ",
        subtitleAr = "أَحْدَاثٌ مُتَنَوِّعَةٌ (٤ - ٦ صَفَحَاتٍ)",
        requiredLettersMasteredForIndependentSuggestion = 4
    ),
    LEVEL_3(
        levelNumber = 3,
        titleAr = "الْقَارِئُ الْبَطَلُ",
        subtitleAr = "قِصَصٌ مُتَسَلْسِلَةٌ غَنِيَّةٌ (٥ - ٨ صَفَحَاتٍ)",
        requiredLettersMasteredForIndependentSuggestion = 10
    );

    companion object {
        fun fromNumber(num: Int): StoryLevel =
            values().firstOrNull { it.levelNumber == num } ?: LEVEL_1
    }
}

enum class StoryReadingMode(
    val id: String,
    val titleAr: String,
    val subtitleAr: String
) {
    READ_TO_ME(
        id = "read_to_me",
        titleAr = "اقْرَأْ لِي",
        subtitleAr = "اسْتِمَاعٌ وَفَهْمٌ"
    ),
    READ_WITH_ME(
        id = "read_with_me",
        titleAr = "اقْرَأْ مَعِي",
        subtitleAr = "قِرَاءَةٌ مُوَجَّهَةٌ"
    ),
    READ_MYSELF(
        id = "read_myself",
        titleAr = "أَقْرَأُ بِنَفْسِي",
        subtitleAr = "قِرَاءَةٌ مُسْتَقِلَّةٌ"
    );

    companion object {
        fun fromId(id: String?): StoryReadingMode =
            values().firstOrNull { it.id == id } ?: READ_TO_ME
    }
}

enum class StoryBackdropKind {
    FOREST_MEADOW,
    COZY_HOME,
    LION_FOREST,
    DUCK_LAKE,
    ANIMAL_RESCUE_WOODS,
    SEA_LAKE,
    NIGHT_SKY_SPACE,
    CITY_STREET,
    MARKET_SHOP,
    ICE_CREAM_PARLOR,
    ROBOT_WORKSHOP,
    ADVENTURE_ISLAND
}

enum class StoryInteractivePropKind(val actionLabelAr: String) {
    BIRD_FLAP("رَفْرِفْ يَا عُصْفُورُ"),
    DUCK_SWIM("اسْبَحِي يَا بَطَّةُ"),
    BUTTERFLY_FLIGHT("طِيرِي يَا فَرَاشَةُ"),
    OPEN_DOOR("افْتَحِ الْبَابَ"),
    ROBO_FIND_LETTER("ابْحَثْ مَعَ رُوبُو"),
    MOVABLE_PROP("حَرِّكِ الْغَرَضَ")
}

data class StorySceneLayerSpec(
    val backdrop: StoryBackdropKind,
    val characters: List<String> = emptyList(),
    val propKeys: List<String> = emptyList(),
    val interactiveProp: StoryInteractivePropKind = StoryInteractivePropKind.BUTTERFLY_FLIGHT,
    val interactiveLabelAr: String = interactiveProp.actionLabelAr,
    val focusLetterChar: String? = null,
    val isNightScene: Boolean = false
)

data class StoryPageSpec(
    val id: String,
    val pageNumber: Int,
    val textAr: String,
    val spokenAudioText: String,
    val audioClipId: String,
    val tappableWords: List<String>,
    val highlightVocabIds: List<String> = emptyList(),
    val sceneSpec: StorySceneLayerSpec,
    val soundDescriptionAr: String = ""
)

enum class StoryQuestionType(val labelAr: String) {
    CHARACTER("الشَّخْصِيَّةُ"),
    SETTING("الْمَكَانُ"),
    OBJECT("الْغَرَضُ"),
    EVENT("الْحَدَثُ"),
    SEQUENCE_ORDER("تَرْتِيبُ الْأَحْدَاثِ"),
    WORD_IMAGE_MATCH("مُطَابَقَةُ الْكَلِمَةِ"),
    SENTENCE_COMPLETION("إِكْمَالُ الْجُمْلَةِ"),
    SENTENCE_MEANING("مَعْنَى الْجُمْلَةِ")
}

data class StoryQuizOption(
    val id: String,
    val labelAr: String,
    val visualKey: String,
    val isCorrect: Boolean = false
)

data class StoryComprehensionQuestion(
    val id: String,
    val storyId: String,
    val type: StoryQuestionType,
    val promptAr: String,
    val audioClipId: String,
    val spokenPromptAr: String,
    val options: List<StoryQuizOption>,
    val sequenceExpectedIds: List<String> = emptyList(),
    val hintAr: String,
    val linkedVocabWordId: String? = null,
    val requiresAudioVerification: Boolean = false
)

data class StoryRewardBadge(
    val id: String,
    val titleAr: String,
    val descriptionAr: String,
    val iconKey: String,
    val requiredLevel: StoryLevel? = null,
    val requiredStoriesCount: Int = 1
)

data class LibraryDecorItem(
    val id: String,
    val titleAr: String,
    val visualKey: String,
    val unlockedAtCompletedStories: Int
)

data class StoryBookSpec(
    val id: String,
    val titleAr: String,
    val shortDescriptionAr: String,
    val level: StoryLevel,
    val themeColorHex: Long,
    val coverBadgeKey: String,
    val coverBackdrop: StoryBackdropKind,
    val coverAudioClipId: String,
    val pages: List<StoryPageSpec>,
    val questions: List<StoryComprehensionQuestion>,
    val prerequisiteLettersCount: Int,
    val prerequisiteLetters: List<String>,
    val targetVocabIds: List<String>,
    val badgeId: String,
    val decorRewardId: String? = null
)

data class StoryComprehensionOutcome(
    val storyId: String,
    val correctCount: Int,
    val totalCount: Int,
    val modeUsed: StoryReadingMode,
    val completedIndependently: Boolean,
    val timestamp: Long
)

data class StoryProgressState(
    val currentStoryId: String? = null,
    val lastPageByStory: Map<String, Int> = emptyMap(),
    val completedStoryIds: Set<String> = emptySet(),
    val independentCompletedStoryIds: Set<String> = emptySet(),
    val favoriteStoryIds: Set<String> = emptySet(),
    val readingModeByStory: Map<String, StoryReadingMode> = emptyMap(),
    val comprehensionByStory: Map<String, StoryComprehensionOutcome> = emptyMap(),
    val hintsUsedByStory: Map<String, Int> = emptyMap(),
    val wordsNeedingReview: Set<String> = emptySet(),
    val unlockedBadgeIds: Set<String> = emptySet(),
    val unlockedDecorIds: Set<String> = emptySet(),
    val unlockedStoryVocabIds: Set<String> = emptySet(),
    val lastSessionTimestamp: Long = 0L
)
