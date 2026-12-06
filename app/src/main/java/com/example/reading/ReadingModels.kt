package com.example.reading

import com.example.engine.SkillType

enum class ReadingRoomId(
    val id: String,
    val number: Int,
    val titleAr: String,
    val subtitleAr: String,
    val levelLabelAr: String,
    val roomAudioClipId: String,
    val accentHex: Long,
    val secondaryHex: Long,
    val primarySkillType: SkillType
) {
    HARAKAT_ROOM(
        id = "harakat_room",
        number = 1,
        titleAr = "غُرْفَةُ الْحَرَكَاتِ",
        subtitleAr = "الْفَتْحَةُ وَالضَّمَّةُ وَالْكَسْرَةُ وَالسُّكُونُ",
        levelLabelAr = "الْمَرْحَلَةُ ١",
        roomAudioClipId = "reading_room_harakat",
        accentHex = 0xFFEA580C,
        secondaryHex = 0xFFFB923C,
        primarySkillType = SkillType.HARAKAT
    ),
    MADD_ROOM(
        id = "madd_room",
        number = 2,
        titleAr = "غُرْفَةُ الْمُدُودِ",
        subtitleAr = "الْأَلِفُ وَالْوَاوُ وَالْيَاءُ وَتَمْيِيزُ الطُّولِ",
        levelLabelAr = "الْمَرْحَلَةُ ٢",
        roomAudioClipId = "reading_room_madd",
        accentHex = 0xFF0284C7,
        secondaryHex = 0xFF38BDF8,
        primarySkillType = SkillType.MADD_DISCRIMINATION
    ),
    SYLLABLES_ROOM(
        id = "syllables_room",
        number = 3,
        titleAr = "غُرْفَةُ تَرْكِيبِ الْمَقَاطِعِ",
        subtitleAr = "دَمْجُ الْمَقَاطِعِ مِنْ الْيَمِينِ لِلْيَسَارِ",
        levelLabelAr = "الْمَرْحَلَةُ ٣",
        roomAudioClipId = "reading_room_syllables",
        accentHex = 0xFF7C3AED,
        secondaryHex = 0xFFA78BFA,
        primarySkillType = SkillType.SYLLABLE_READING
    ),
    WORDS_ROOM(
        id = "words_room",
        number = 4,
        titleAr = "غُرْفَةُ الْكَلِمَاتِ",
        subtitleAr = "بِنَاءٌ وَقِرَاءَةٌ مِنْ قَامُوسِ الْكَلِمَاتِ",
        levelLabelAr = "الْمَرْحَلَةُ ٤",
        roomAudioClipId = "reading_room_words",
        accentHex = 0xFF16A34A,
        secondaryHex = 0xFF4ADE80,
        primarySkillType = SkillType.WORD_KNOWLEDGE
    ),
    SENTENCES_ROOM(
        id = "sentences_room",
        number = 5,
        titleAr = "غُرْفَةُ الْجُمَلِ",
        subtitleAr = "تَرْتِيبُ الْجُمَلِ وَإِكْمَالُهَا وَقِرَاءَتُهَا",
        levelLabelAr = "الْمَرْحَلَةُ ٥",
        roomAudioClipId = "reading_room_sentences",
        accentHex = 0xFFEC4899,
        secondaryHex = 0xFFF472B6,
        primarySkillType = SkillType.SENTENCE_READING
    ),
    COMPREHENSION_ROOM(
        id = "comprehension_room",
        number = 6,
        titleAr = "غُرْفَةُ فَهْمِ الْقِرَاءَةِ",
        subtitleAr = "مَشَاهِدُ كَرْتُونِيَّةٌ وَفَهْمُ الْمَعْنَى",
        levelLabelAr = "الْمَرْحَلَةُ ٦",
        roomAudioClipId = "reading_room_comprehension",
        accentHex = 0xFFD97706,
        secondaryHex = 0xFFFBBF24,
        primarySkillType = SkillType.READING_COMPREHENSION
    );

    companion object {
        fun fromId(id: String?): ReadingRoomId =
            values().firstOrNull { it.id == id } ?: HARAKAT_ROOM
    }
}

enum class HarakaKind(
    val id: String,
    val titleAr: String,
    val mark: String,
    val markDisplay: String,
    val ruleNoteAr: String,
    val colorHex: Long
) {
    FATHA("fatha", "الْفَتْحَةُ", "َ", "ـَ", "حَرَكَةٌ خَفِيفَةٌ تَفْتَحُ الْفَمَ فَوْقَ الْحَرْفِ", 0xFF16A34A),
    DAMMA("damma", "الضَّمَّةُ", "ُ", "ـُ", "حَرَكَةٌ تَضُمُّ الشَّفَتَيْنِ فَوْقَ الْحَرْفِ", 0xFFEA580C),
    KASRA("kasra", "الْكَسْرَةُ", "ِ", "ـِ", "حَرَكَةٌ تَخْفِضُ الصَّوْتَ تَحْتَ الْحَرْفِ", 0xFF0284C7),
    SUKUN_IN_CONTEXT(
        "sukun",
        "السُّكُونُ فِي مَقْطَعٍ",
        "ْ",
        "ـْ",
        "السُّكُونُ لَا يُنْطَقُ وَحْدَهُ أَبَدًا؛ بَلْ يُقْرَأُ دَائِمًا مَعَ حَرْفٍ مُتَحَرِّكٍ قَبْلَهُ",
        0xFF6D28D9
    )
}

enum class MaddKind(
    val id: String,
    val titleAr: String,
    val maddLetter: String,
    val precedingHaraka: HarakaKind,
    val ruleAr: String,
    val colorHex: Long
) {
    ALIF_MADD(
        id = "madd_alif",
        titleAr = "مَدٌّ بِالْأَلِفِ (ا)",
        maddLetter = "ا",
        precedingHaraka = HarakaKind.FATHA,
        ruleAr = "فَتْحَةٌ ثُمَّ أَلِفٌ سَاكِنَةٌ دُونَ هَمْزَةٍ تُطِيلُ الصَّوْتَ: بَ -> بَا",
        colorHex = 0xFFE11D48
    ),
    WAAW_MADD(
        id = "madd_waw",
        titleAr = "مَدٌّ بِالْوَاوِ (و)",
        maddLetter = "و",
        precedingHaraka = HarakaKind.DAMMA,
        ruleAr = "ضَمَّةٌ ثُمَّ وَاوٌ تُطِيلُ الصَّوْتَ: بُ -> بُو",
        colorHex = 0xFFD97706
    ),
    YAA_MADD(
        id = "madd_yaa",
        titleAr = "مَدٌّ بِالْيَاءِ (ي)",
        maddLetter = "ي",
        precedingHaraka = HarakaKind.KASRA,
        ruleAr = "كَسْرَةٌ ثُمَّ يَاءٌ تُطِيلُ الصَّوْتَ: بِ -> بِي",
        colorHex = 0xFF2563EB
    )
}

data class MaddPairSpec(
    val id: String,
    val baseLetterChar: String,
    val baseLetterName: String,
    val maddKind: MaddKind,
    val shortSyllable: String,
    val longSyllable: String,
    val exampleWord: String,
    val hasVerifiedArtwork: Boolean,
    val visualAssetKey: String?,
    val audioShortClipId: String,
    val audioLongClipId: String
)

data class SyllableLesson(
    val id: String,
    val word: String,
    val targetLetterChar: String,
    val level: Int,
    val syllablesRightToLeft: List<String>,
    val distractorSyllables: List<String>,
    val audioClipId: String,
    val visualAssetKey: String?,
    val hasVerifiedArtwork: Boolean,
    val ruleNoteAr: String,
    val includesSukun: Boolean = false,
    val includesMadd: Boolean = false,
    val includesShaddah: Boolean = false
)

data class SentenceComprehensionQuestion(
    val questionAr: String,
    val optionsAr: List<String>,
    val correctOptionIndex: Int
)

enum class CartoonSceneKind {
    CAT_ON_CHAIR,
    CAT_UNDER_CHAIR,
    BOY_READING_BOOK,
    GIRL_DRINKING_WATER,
    GIRL_WATERING_ROSE,
    BOY_PLAYING_BALL,
    THREE_BIRDS_ON_TREE,
    TWO_CATS_IN_GARDEN,
    RED_APPLE_ON_TABLE,
    YELLOW_BANANA_IN_BASKET,
    FISH_IN_SEA,
    LION_IN_FOREST,
    SUN_OVER_HOUSE,
    MOON_IN_NIGHT_SKY,
    BUS_AT_SCHOOL,
    CAR_ON_ROAD,
    DOG_NEXT_TO_HOUSE,
    DUCK_SWIMMING_LAKE,
    EVENT_WAKE_AND_SCHOOL,
    EVENT_PLANT_AND_FLOWER
}

data class CartoonSceneSpec(
    val kind: CartoonSceneKind,
    val titleAr: String,
    val descriptionAr: String
)

data class ReadingSentence(
    val id: String,
    val text: String,
    val wordsRightToLeft: List<String>,
    val level: Int,
    val vocabularyWordIds: List<String>,
    val vocabularyWords: List<String>,
    val prerequisiteLetterChars: List<String>,
    val audioClipId: String,
    val visualAssetKey: String? = null,
    val hasVerifiedArtwork: Boolean = false,
    val sceneKind: CartoonSceneKind? = null,
    val comprehensionQuestion: SentenceComprehensionQuestion? = null
)

enum class ComprehensionCategory(val titleAr: String) {
    WORD_MEANING("مَعْنَى الْكَلِمَةِ"),
    ACTION("الْفِعْلُ وَالْحَدَثُ"),
    PLACE("الْمَكَانُ"),
    COLOR("اللَّوْنُ"),
    NUMBER("الْعَدَدُ"),
    SPATIAL_RELATION("الْمَوْقِعُ وَالْمَكَانُ"),
    SIMPLE_SENTENCE("فَهْمُ الْجُمْلَةِ"),
    EVENT_ORDER("تَرْتِيبُ الْأَحْدَاثِ")
}

data class ComprehensionOption(
    val id: String,
    val labelAr: String,
    val sceneSpec: CartoonSceneSpec,
    val isCorrect: Boolean
)

data class ComprehensionSceneChallenge(
    val id: String,
    val category: ComprehensionCategory,
    val level: Int,
    val writtenTextAr: String,
    val questionAr: String,
    val audioClipId: String,
    val spokenPromptAr: String,
    val supportsListeningCheck: Boolean = true,
    val options: List<ComprehensionOption>
)

data class RoomReadinessSummary(
    val roomId: ReadingRoomId,
    val masteryPercent: Int,
    val isRecommendedNext: Boolean,
    val readinessNoteAr: String,
    val completedItemsCount: Int,
    val totalItemsCount: Int
)

data class ReadingCastleProgressState(
    val currentRoomId: ReadingRoomId = ReadingRoomId.HARAKAT_ROOM,
    val currentActivityByRoom: Map<String, String> = emptyMap(),
    val activeItemIndexByRoom: Map<String, Int> = emptyMap(),
    val masteredSyllableIds: Set<String> = emptySet(),
    val masteredWordIds: Set<String> = emptySet(),
    val masteredSentenceIds: Set<String> = emptySet(),
    val masteredComprehensionIds: Set<String> = emptySet(),
    val completedRoomStages: Set<String> = emptySet(),
    val errorsByRoom: Map<String, Int> = emptyMap(),
    val hintsByRoom: Map<String, Int> = emptyMap(),
    val lastSessionTimestamp: Long = 0L
)
