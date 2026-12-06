package com.example.game

import com.example.engine.ActivityType
import com.example.engine.SkillType

enum class GameType(
    val arabicTitle: String,
    val activityType: ActivityType
) {
    CAR_RACING("سِبَاقُ سَيَّارَاتِ الْحُرُوفِ", ActivityType.CAR_RACING),
    BALLOON_POP("فَرْقَعَةُ بَالُونَاتِ الْحُرُوفِ", ActivityType.BALLOON_POP),
    WORD_TRAIN("قِطَارُ تَرْكِيبِ الْكَلِمَاتِ", ActivityType.WORD_TRAIN),
    LETTER_ADVENTURE("مُغَامَرَةُ الْحُرُوفِ", ActivityType.LETTER_ADVENTURE),
    LITTLE_SUPERMARKET("السُّوبَر مَارْكِت", ActivityType.LITTLE_SUPERMARKET),
    SPACE_ADVENTURE("رِحْلَةُ الْفَضَاءِ", ActivityType.SPACE_ADVENTURE),
    ANIMAL_RESCUE("إِنْقَاذُ الْحَيَوَانَاتِ", ActivityType.ANIMAL_RESCUE),
    MAGIC_MEMORY("الذَّاكِرَةُ السِّحْرِيَّةُ", ActivityType.MAGIC_MEMORY),
    LETTER_FISHING("صَيْدُ الْأَسْمَاكِ", ActivityType.LETTER_FISHING),
    CITY_BUILDER("بِنَاءُ الْمَدِينَةِ", ActivityType.CITY_BUILDER),
    ICE_CREAM_SHOP("مَتْجَرُ الْآيْس كْرِيمِ", ActivityType.ICE_CREAM_SHOP),
    ROBOT_LABORATORY("مُخْتَبَرُ الرُّوبُوتِ", ActivityType.ROBOT_LABORATORY)
}

enum class GameDifficulty(
    val arabicLabel: String,
    val speedMultiplier: Float
) {
    BEGINNER("مُبْتَدِئٌ", 0.72f),
    DEVELOPING("مُتَدَرِّجٌ", 1.0f),
    ADVANCED("مُتَقَدِّمٌ", 1.22f)
}

enum class GameChallengeKind(
    val arabicLabel: String,
    val skillType: SkillType
) {
    // Car Racing
    VISUAL_LETTER_MATCH("التَّعَرُّفُ الْبَصَرِيُّ", SkillType.VISUAL_RECOGNITION),
    PHONETIC_LETTER_MATCH("التَّعَرُّفُ الصَّوْتِيُّ", SkillType.PHONETIC_RECOGNITION),
    SIMILAR_LETTER_DISCRIMINATION("تَمْيِيزُ الْمُتَشَابِهَاتِ", SkillType.SIMILAR_LETTERS_DISCRIMINATION),
    INITIAL_LETTER_OF_WORD("حَرْفُ بِدَايَةِ الْكَلِمَةِ", SkillType.PHONETIC_RECOGNITION),
    HARAKAT_MATCH("مُطَابَقَةُ الْحَرَكَةِ", SkillType.HARAKAT),
    SYLLABLE_MATCH("الْمَقْطَعُ الصَّوْتِيُّ", SkillType.SYLLABLE_READING),
    WORD_MATCH("اخْتِيَارُ الْكَلِمَةِ", SkillType.WORD_KNOWLEDGE),

    // Balloon Pop
    BALLOON_LISTEN_POP("اسْمَعْ وَفَرْقِعْ", SkillType.PHONETIC_RECOGNITION),
    BALLOON_FIND_ALL("ابْحَثْ عَنْ جَمِيعِ الْبَالُونَاتِ", SkillType.VISUAL_RECOGNITION),
    BALLOON_SIMILAR_LETTERS("تَمْيِيزُ الْحُرُوفِ الْمُتَشَابِهَةِ", SkillType.SIMILAR_LETTERS_DISCRIMINATION),
    BALLOON_PICTURE_START_LETTER("الصُّورَةُ وَالْحَرْفُ", SkillType.PHONETIC_RECOGNITION),
    BALLOON_HARAKAT_POP("بَالُونُ الْحَرَكَاتِ", SkillType.HARAKAT),
    BALLOON_SPELL_WORD("رَتِّبْ بَالُونَاتِ الْكَلِمَةِ", SkillType.WORD_KNOWLEDGE),

    // Word Train
    TRAIN_ORDER_LETTERS("تَرْتِيبُ الْحُرُوفِ", SkillType.SYLLABLE_READING),
    TRAIN_MATCH_LETTERS("مُطَابَقَةُ الْحُرُوفِ", SkillType.LETTER_FORMS),
    TRAIN_BUILD_SYLLABLE("بِنَاءُ مَقْطَعٍ صَوْتِيٍّ", SkillType.SYLLABLE_READING),
    TRAIN_SHORT_WORD("تَكْوِينُ كَلِمَةٍ قَصِيرَةٍ", SkillType.WORD_KNOWLEDGE),
    TRAIN_LONGER_WORD("تَكْوِينُ كَلِمَةٍ أَطْوَلَ", SkillType.WORD_KNOWLEDGE),
    TRAIN_MISSING_LETTER("إِكْمَالُ الْحَرْفِ النَّاقِصِ", SkillType.WORD_KNOWLEDGE),
    TRAIN_ORDER_SENTENCE("تَرْتِيبُ جُمْلَةٍ قَصِيرَةٍ", SkillType.WORD_KNOWLEDGE),

    // Letter Adventure (Platformer)
    ADVENTURE_COLLECT_LETTER("جَمْعُ الْحُرُوفِ فِي الْعَالَمِ", SkillType.VISUAL_RECOGNITION),
    ADVENTURE_SOUND_GATE("بَوَّابَةُ الصَّوْتِ", SkillType.PHONETIC_RECOGNITION),
    ADVENTURE_SIMILAR_BRIDGE("جِسْرُ الْمُتَشَابِهَاتِ", SkillType.SIMILAR_LETTERS_DISCRIMINATION),
    ADVENTURE_HARAKAT_KEY("مِفْتَاحُ الْحَرَكَةِ", SkillType.HARAKAT),

    // Little Supermarket
    MARKET_COUNT_SINGLE("مُفْرَدٌ مِنَ الْمَتْجَرِ", SkillType.WORD_KNOWLEDGE),
    MARKET_COUNT_MULTI("الْعَدُّ وَالْجَمْعُ", SkillType.WORD_KNOWLEDGE),
    MARKET_COLOR_ITEM("الْأَلْوَانُ وَالْمُنْتَجَاتُ", SkillType.WORD_KNOWLEDGE),
    MARKET_FIRST_LETTER("الْحَرْفُ الْأَوَّلُ لِلْمُنْتَجِ", SkillType.PHONETIC_RECOGNITION),
    MARKET_LISTEN_WORD("اسْمَعْ وَأَحْضِرِ الْمُنْتَجَ", SkillType.PHONETIC_RECOGNITION),

    // Space Adventure
    SPACE_COLLECT_LETTER("نُجُومُ الْحُرُوفِ", SkillType.VISUAL_RECOGNITION),
    SPACE_PHONETIC_STAR("نَجْمَةُ الصَّوْتِ", SkillType.PHONETIC_RECOGNITION),
    SPACE_SYLLABLE_DOCK("مَحَطَّةُ الْمَقَاطِعِ", SkillType.SYLLABLE_READING),
    SPACE_HARAKAT_PORTAL("بَوَّابَةُ الْحَرَكَاتِ وَالْمُدُودِ", SkillType.HARAKAT),
    SPACE_WORD_PLANET("كَوْكَبُ الْكَلِمَاتِ", SkillType.WORD_KNOWLEDGE),

    // Animal Rescue (Phase 07B)
    RESCUE_DUCK_BRIDGE("بِنَاءُ جِسْرِ الْبَطَّةِ", SkillType.VISUAL_RECOGNITION),
    RESCUE_BUNNY_DOOR("فَتْحُ بَابِ الْأَرْنَبِ", SkillType.PHONETIC_RECOGNITION),
    RESCUE_ANIMAL_FEEDING("إِطْعَامُ الْحَيَوَانَاتِ", SkillType.WORD_KNOWLEDGE),
    RESCUE_BIRD_NEST_RTL("إِرْجَاعُ الْعُصْفُورِ لِعُشِّهِ", SkillType.SYLLABLE_READING),
    RESCUE_TURTLE_PATH("مَسَارُ كِتَابَةِ السُّلَحْفَاةِ", SkillType.WRITING),

    // Magic Memory (Phase 07B)
    MEMORY_IDENTICAL_LETTERS("تَطَابُقُ الْحُرُوفِ الْمُتَمَاثِلَةِ", SkillType.VISUAL_RECOGNITION),
    MEMORY_LETTER_PICTURE("الْحَرْفُ وَالصُّورَةُ", SkillType.VISUAL_RECOGNITION),
    MEMORY_LETTER_AUDIO("الْحَرْفُ وَالسَّمَّاعَةُ", SkillType.PHONETIC_RECOGNITION),
    MEMORY_WORD_PICTURE("الْكَلِمَةُ وَالصُّورَةُ", SkillType.WORD_KNOWLEDGE),
    MEMORY_LETTER_FORMS("الْمُنْفَصِلُ وَالْمُتَّصِلُ", SkillType.LETTER_FORMS),
    MEMORY_HARAKAT_SOUND("الْحَرْفُ بِالْحَرَكَةِ", SkillType.HARAKAT),
    MEMORY_SIMILAR_LETTERS("تَمْيِيزُ الْمُتَشَابِهَاتِ", SkillType.SIMILAR_LETTERS_DISCRIMINATION),

    // Letter Fishing (Phase 07B)
    FISHING_HEAR_LETTER("اسْمَعْ وَاصْطَدِ الْحَرْفَ", SkillType.PHONETIC_RECOGNITION),
    FISHING_MATCH_LETTER("اصْطَدِ الْحَرْفَ الْمُطَابِقَ", SkillType.VISUAL_RECOGNITION),
    FISHING_SIMILAR_DISCRIMINATION("اصْطَدْ وَمَيِّزِ الْمُتَشَابِهَاتِ", SkillType.SIMILAR_LETTERS_DISCRIMINATION),
    FISHING_PICTURE_START_LETTER("سَمَكَةُ حَرْفِ الصُّورَةِ", SkillType.PHONETIC_RECOGNITION),
    FISHING_HARAKAT("سَمَكَةُ الْحَرَكَةِ", SkillType.HARAKAT),
    FISHING_LISTEN_WORD("اصْطَدْ كَلِمَةَ الصُّورَةِ", SkillType.WORD_KNOWLEDGE),
    FISHING_SPELL_WORD_RTL("صَيْدُ حُرُوفِ الْكَلِمَةِ", SkillType.SYLLABLE_READING),

    // City Builder (Phase 07C)
    CITY_WRITE_SCHOOL_DOOR("كِتَابَةُ حَرْفِ بَابِ الْمَدْرَسَةِ", SkillType.WRITING),
    CITY_MATCH_BUILDING_WORD("قِرَاءَةُ لَافِتَةِ الْمَبْنَى", SkillType.WORD_KNOWLEDGE),
    CITY_COMPLETE_BRIDGE_LETTER("إِكْمَالُ حَرْفِ الْجِسْرِ", SkillType.SIMILAR_LETTERS_DISCRIMINATION),
    CITY_SPELL_ITEM_RTL("تَكْوِينُ اسْمِ الْمَبْنَى", SkillType.SYLLABLE_READING),
    CITY_LISTEN_PLACE_LOCATION("اسْمَعْ وَضَعْ فِي الْمَكَانِ الصَّحِيحِ", SkillType.PHONETIC_RECOGNITION),

    // Ice Cream Shop (Phase 07C)
    ICE_CREAM_COLOR("نَكْهَةُ اللَّوْنِ", SkillType.WORD_KNOWLEDGE),
    ICE_CREAM_FLAVOR("فَاكِهَةُ النَّكْهَةِ", SkillType.WORD_KNOWLEDGE),
    ICE_CREAM_QUANTITY("عَدَدُ الْكُرَاتِ", SkillType.WORD_KNOWLEDGE),
    ICE_CREAM_COMPOUND("طَلَبٌ مُرَكَّبٌ", SkillType.WORD_KNOWLEDGE),
    ICE_CREAM_FIRST_LETTER("الْحَرْفُ الْأَوَّلُ لِلْفَاكِهَةِ", SkillType.PHONETIC_RECOGNITION),
    ICE_CREAM_LISTEN_WORD("اسْمَعْ وَحَضِّرِ الطَّلَبَ", SkillType.PHONETIC_RECOGNITION),
    ICE_CREAM_ORDER_STEPS("تَرْتِيبُ الْإِضَافَاتِ", SkillType.SYLLABLE_READING),
    ICE_CREAM_READ_ORDER("اقْرَأِ الطَّلَبَ بِالتَّشْكِيلِ", SkillType.WORD_KNOWLEDGE),

    // Robot Lab (Phase 07C)
    ROBOT_BATTERY_AUDIO("شَحْنُ بَطَّارِيَّةِ الْحُرُوفِ", SkillType.PHONETIC_RECOGNITION),
    ROBOT_WIRE_MATCH("تَوْصِيلُ أَسْلَاكِ الْحَرْفِ", SkillType.LETTER_FORMS),
    ROBOT_SCREEN_SPELL_RTL("شَاشَةُ الرُّوبُوتِ لِتَكْوِينِ الْكَلِمَةِ", SkillType.SYLLABLE_READING),
    ROBOT_PEN_WRITE("الْقَلَمُ الْإِلِكْتْرُونِيُّ", SkillType.WRITING),
    ROBOT_SIMILAR_FIX("إِصْلَاحُ ذَاكِرَةِ الْمُتَشَابِهَاتِ", SkillType.SIMILAR_LETTERS_DISCRIMINATION),
    ROBOT_SOUND_ENGINE("مُحَرِّكُ الْحَرَكَاتِ وَالْمُدُودِ", SkillType.HARAKAT),
    ROBOT_TEACH_WORD("تَعْلِيمُ الرُّوبُوتِ الْكَلِمَاتِ", SkillType.WORD_KNOWLEDGE)
}

enum class GamePauseState {
    RUNNING,
    PAUSED,
    COMPLETED
}

data class GameLearningTarget(
    val targetId: String,
    val skillType: SkillType,
    val linkedLetterChar: String? = null,
    val displayArabic: String,
    val spokenPromptArabic: String,
    val spokenHintArabic: String,
    val illustrationKey: String? = null
)

data class GameOption(
    val id: String,
    val displayText: String,
    val subText: String? = null,
    val illustrationKey: String? = null,
    val isCorrect: Boolean = false,
    val targetChar: String? = null,
    val requiredCount: Int = 1,
    val categoryId: String? = null,
    val pairKey: String? = null,
    val isAudioOnly: Boolean = false,
    val animalId: String? = null
)

data class GameChallenge(
    val challengeId: String,
    val gameType: GameType,
    val kind: GameChallengeKind,
    val difficulty: GameDifficulty,
    val target: GameLearningTarget,
    val promptTitleAr: String,
    val promptAudioText: String,
    val options: List<GameOption>,
    val sequencePartsRightToLeft: List<String> = emptyList(),
    val missingSlotIndex: Int? = null,
    val requiredCorrectCount: Int = 1,
    val verificationOptions: List<GameOption> = emptyList()
)

data class GameAttemptRecord(
    val attemptId: String,
    val targetId: String,
    val skillType: SkillType,
    val activityType: ActivityType,
    val isCorrect: Boolean,
    val assistanceLevel: Int,
    val linkedLetterChar: String? = null
)

enum class RacingEnvironment(
    val id: String,
    val arabicName: String,
    val unlockRequirementLabel: String,
    val requiredStars: Int,
    val requiredMasteredLetters: Int
) {
    MEADOW("meadow", "الْحَدِيقَةُ الْخَضْرَاءُ", "مَفْتُوحٌ مِنَ الْبِدَايَةِ", 0, 0),
    DESERT("desert", "الصَّحْرَاءُ الْكَرْتُونِيَّةُ", "يُفْتَحُ عِنْدَ ٥ نَجْمَاتٍ أَوْ حَرْفٍ مُتْقَنٍ", 5, 1),
    CITY("city", "الْمَدِينَةُ الْمُلَوَّنَةُ", "يُفْتَحُ عِنْدَ ١٥ نَجْمَةً أَوْ حَرْفَيْنِ مُتْقَنَيْنِ", 15, 2),
    SNOW("snow", "الْعَالَمُ الثَّلْجِيُّ", "يُفْتَحُ عِنْدَ ٣٠ نَجْمَةً أَوْ ٤ حُرُوفٍ مُتْقَنَةٍ", 30, 4);

    companion object {
        fun fromId(id: String?): RacingEnvironment =
            values().firstOrNull { it.id == id } ?: MEADOW
    }
}

enum class CarModelStyle(
    val id: String,
    val arabicName: String,
    val unlockRequirementLabel: String,
    val requiredStars: Int,
    val requiredMasteredLetters: Int
) {
    SPEEDY_CLASSIC("speedy_classic", "سَيَّارَةُ الْمُغَامَرَةِ", "مَفْتُوحَةٌ مِنَ الْبِدَايَةِ", 0, 0),
    SUNNY_RACER("sunny_racer", "سَيَّارَةُ النَّجْمَةِ", "تُفْتَحُ عِنْدَ ١٠ نَجْمَاتٍ أَوْ إِتْقَانِ حَرْفٍ", 10, 1),
    TURBO_BUGGY("turbo_buggy", "سَيَّارَةُ الرَّحَّالَةِ", "تُفْتَحُ عِنْدَ ٢٠ نَجْمَةً أَوْ ٣ حُرُوفٍ مُتْقَنَةٍ", 20, 3),
    SKY_ROCKET("sky_rocket", "صَارُوخُ الْحُرُوفِ", "تُفْتَحُ عِنْدَ ٤٠ نَجْمَةً أَوْ ٥ حُرُوفٍ مُتْقَنَةٍ", 40, 5);

    companion object {
        fun fromId(id: String?): CarModelStyle =
            values().firstOrNull { it.id == id } ?: SPEEDY_CLASSIC
    }
}

enum class CarColorStyle(
    val id: String,
    val arabicName: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val requiredStars: Int
) {
    RED("red", "أَحْمَرُ نَارِيٌّ", 0xFFEF4444, 0xFFFF6B6B, 0),
    GOLD("gold", "ذَهَبِيٌّ مَلَكِيٌّ", 0xFFF59E0B, 0xFFFDE047, 5),
    BLUE("blue", "أَزْرَقُ سَمَاوِيٌّ", 0xFF0284C7, 0xFF38BDF8, 12),
    GREEN("green", "أَخْضَرُ زُمُرُّدِيٌّ", 0xFF16A34A, 0xFF4ADE80, 20),
    PURPLE("purple", "بَنَفْسَجِيٌّ مُشْرِقٌ", 0xFF7C3AED, 0xFFA78BFA, 30);

    companion object {
        fun fromId(id: String?): CarColorStyle =
            values().firstOrNull { it.id == id } ?: RED
    }
}

enum class BalloonShapeStyle(
    val id: String,
    val arabicName: String,
    val unlockRequirementLabel: String,
    val requiredStars: Int,
    val requiredMasteredLetters: Int
) {
    ROUND("round", "الْبَالُونُ الدَّائِرِيُّ", "مَفْتُوحٌ مِنَ الْبِدَايَةِ", 0, 0),
    STAR("star", "بَالُونُ النَّجْمَةِ", "يُفْتَحُ عِنْدَ ٨ نَجْمَاتٍ أَوْ حَرْفٍ مُتْقَنٍ", 8, 1),
    HEART("heart", "بَالُونُ الْقَلْبِ", "يُفْتَحُ عِنْدَ ١٨ نَجْمَةً أَوْ ٢ حَرْفٍ مُتْقَنٍ", 18, 2),
    CLOUD("cloud", "بَالُونُ السَّحَابَةِ", "يُفْتَحُ عِنْدَ ٣٢ نَجْمَةً أَوْ ٤ حُرُوفٍ مُتْقَنَةٍ", 32, 4);

    companion object {
        fun fromId(id: String?): BalloonShapeStyle =
            values().firstOrNull { it.id == id } ?: ROUND
    }
}

enum class TrainThemeStyle(
    val id: String,
    val arabicName: String,
    val primaryHex: Long,
    val accentHex: Long,
    val unlockRequirementLabel: String,
    val requiredStars: Int,
    val requiredMasteredLetters: Int
) {
    CLASSIC("classic", "الْقِطَارُ الْكِلَاسِيكِيُّ", 0xFF7C3AED, 0xFF2563EB, "مَفْتُوحٌ مِنَ الْبِدَايَةِ", 0, 0),
    DESERT_EXPRESS("desert_express", "قِطَارُ الصَّحْرَاءِ", 0xFFD97706, 0xFFF59E0B, "يُفْتَحُ عِنْدَ ١٠ نَجْمَاتٍ أَوْ حَرْفٍ مُتْقَنٍ", 10, 1),
    MEADOW_EXPRESS("meadow_express", "قِطَارُ الْغَابَةِ", 0xFF15803D, 0xFF4ADE80, "يُفْتَحُ عِنْدَ ٢٢ نَجْمَةً أَوْ ٣ حُرُوفٍ مُتْقَنَةٍ", 22, 3),
    ROYAL_EXPRESS("royal_express", "الْقِطَارُ الْمَلَكِيُّ", 0xFFDB2777, 0xFFFBBF24, "يُفْتَحُ عِنْدَ ٤٠ نَجْمَةً أَوْ ٥ حُرُوفٍ مُتْقَنَةٍ", 40, 5);

    companion object {
        fun fromId(id: String?): TrainThemeStyle =
            values().firstOrNull { it.id == id } ?: CLASSIC
    }
}

enum class AdventureWorldTheme(
    val id: String,
    val arabicName: String,
    val unlockRequirementLabel: String,
    val requiredStars: Int,
    val requiredMasteredLetters: Int,
    val skyHex: Long,
    val groundHex: Long,
    val accentHex: Long
) {
    FOREST("forest", "عَالَمُ الْغَابَةِ", "مَفْتُوحٌ مِنَ الْبِدَايَةِ", 0, 0, 0xFFBAE6FD, 0xFF22C55E, 0xFF15803D),
    ISLAND("island", "عَالَمُ الْجَزِيرَةِ", "يُفْتَحُ عِنْدَ ٨ نَجْمَاتٍ أَوْ حَرْفٍ مُتْقَنٍ", 8, 1, 0xFF67E8F9, 0xFFFDE68A, 0xFF0284C7),
    MOUNTAINS("mountains", "عَالَمُ الْجِبَالِ", "يُفْتَحُ عِنْدَ ١٨ نَجْمَةً أَوْ ٣ حُرُوفٍ مُتْقَنَةٍ", 18, 3, 0xFFE0E7FF, 0xFF94A3B8, 0xFF6366F1),
    CASTLE("castle", "عَالَمُ الْقَلْعَةِ", "يُفْتَحُ عِنْدَ ٣٠ نَجْمَةً أَوْ ٥ حُرُوفٍ مُتْقَنَةٍ", 30, 5, 0xFFFCE7F3, 0xFFD8B4FE, 0xFF7C3AED);

    companion object {
        fun fromId(id: String?): AdventureWorldTheme =
            values().firstOrNull { it.id == id } ?: FOREST
    }
}

enum class AdventureHeroChoice(val id: String, val arabicName: String) {
    ZAID("zaid", "زَيْدٌ"),
    SARA("sara", "سَارَةُ"),
    ROBO("robo", "رُوبُو");

    companion object {
        fun fromId(id: String?): AdventureHeroChoice =
            values().firstOrNull { it.id == id } ?: ZAID
    }
}

enum class SpaceshipStyle(
    val id: String,
    val arabicName: String,
    val unlockRequirementLabel: String,
    val requiredStars: Int,
    val requiredMasteredLetters: Int
) {
    STAR_SHUTTLE("star_shuttle", "مَكُّوكُ النُّجُومِ", "مَفْتُوحٌ مِنَ الْبِدَايَةِ", 0, 0),
    CRESCENT_CRUISER("crescent_cruiser", "طَرَّادُ الْهِلَالِ", "يُفْتَحُ عِنْدَ ١٠ نَجْمَاتٍ أَوْ حَرْفٍ مُتْقَنٍ", 10, 1),
    GALAXY_EXPLORER("galaxy_explorer", "مُسْتَكْشِفُ الْمَجَرَّةِ", "يُفْتَحُ عِنْدَ ٢٢ نَجْمَةً أَوْ ٣ حُرُوفٍ مُتْقَنَةٍ", 22, 3),
    GOLDEN_ROCKET("golden_rocket", "الصَّارُوخُ الذَّهَبِيُّ", "يُفْتَحُ عِنْدَ ٣٨ نَجْمَةً أَوْ ٥ حُرُوفٍ مُتْقَنَةٍ", 38, 5);

    companion object {
        fun fromId(id: String?): SpaceshipStyle =
            values().firstOrNull { it.id == id } ?: STAR_SHUTTLE
    }
}

enum class SpaceshipColorStyle(
    val id: String,
    val arabicName: String,
    val primaryHex: Long,
    val glowHex: Long,
    val requiredStars: Int
) {
    CYAN("cyan", "أَزْرَقُ فَضَائِيٌّ", 0xFF0284C7, 0xFF38BDF8, 0),
    VIOLET("violet", "بَنَفْسَجِيٌّ كَوْنِيٌّ", 0xFF7C3AED, 0xFFC084FC, 8),
    CORAL("coral", "مَرْجَانِيٌّ مُشْرِقٌ", 0xFFEA580C, 0xFFFDBA74, 16),
    EMERALD("emerald", "أَخْضَرُ نَجْمِيٌّ", 0xFF16A34A, 0xFF86EFAC, 26),
    GOLD("gold", "ذَهَبِيٌّ مَلَكِيٌّ", 0xFFD97706, 0xFFFDE047, 36);

    companion object {
        fun fromId(id: String?): SpaceshipColorStyle =
            values().firstOrNull { it.id == id } ?: CYAN
    }
}

enum class SupermarketDepartment(val id: String, val arabicName: String) {
    ALL("all", "الْكُلُّ"),
    FRUITS("fruits", "الْفَوَاكِهُ"),
    VEGETABLES("vegetables", "الْخَضْرَوَاتُ"),
    CLOTHES("clothes", "الْمَلَابِسُ"),
    SCHOOL("school", "الْمَدْرَسَةُ")
}

// Phase 07B: Animal Rescue models
enum class RescueEnvironment(
    val id: String,
    val arabicName: String,
    val unlockRequirementLabel: String,
    val requiredStars: Int,
    val requiredMasteredLetters: Int,
    val skyHex: Long,
    val grassHex: Long,
    val accentHex: Long
) {
    MEADOW("meadow", "الْمَرْجُ الْمُشْرِقُ", "مَفْتُوحٌ مِنَ الْبِدَايَةِ", 0, 0, 0xFFBAE6FD, 0xFF4ADE80, 0xFF16A34A),
    RIVER("river", "ضِفَّةُ النَّهْرِ", "يُفْتَحُ عِنْدَ ٨ نَجْمَاتٍ أَوْ حَرْفٍ مُتْقَنٍ", 8, 1, 0xFF7DD3FC, 0xFF34D399, 0xFF0284C7),
    FOREST("forest", "الْغَابَةُ السَّعِيدَةُ", "يُفْتَحُ عِنْدَ ١٨ نَجْمَةً أَوْ ٣ حُرُوفٍ مُتْقَنَةٍ", 18, 3, 0xFFA7F3D0, 0xFF22C55E, 0xFF15803D),
    FARM("farm", "الْمَزْرَعَةُ الدَّافِئَةُ", "يُفْتَحُ عِنْدَ ٣٠ نَجْمَةً أَوْ ٥ حُرُوفٍ مُتْقَنَةٍ", 30, 5, 0xFFFDE68A, 0xFF84CC16, 0xFFD97706);

    companion object {
        fun fromId(id: String?): RescueEnvironment =
            values().firstOrNull { it.id == id } ?: MEADOW
    }
}

enum class RescueAnimalSpecies(
    val id: String,
    val arabicName: String,
    val favoriteFoodArabic: String,
    val foodKey: String,
    val primaryHex: Long,
    val accentHex: Long
) {
    DUCK("duck", "الْبَطَّةُ اللَّطِيفَةُ", "بُذُورٌ طَازَجَةٌ", "بُذُورٌ", 0xFFFACC15, 0xFFF97316),
    BUNNY("bunny", "الْأَرْنَبُ السَّرِيعُ", "جَزَرٌ طَازَجٌ", "جَزَرٌ", 0xFFF8FAFC, 0xFFF472B6),
    CAT("cat", "الْقِطَّةُ النَّشِيطَةُ", "حَلِيبٌ دَافِئٌ", "حَلِيبٌ", 0xFFFB923C, 0xFFFED7AA),
    BIRD("bird", "الْعُصْفُورُ الْمُغَرِّدُ", "بُذُورٌ ذَهَبِيَّةٌ", "بُذُورٌ", 0xFF38BDF8, 0xFFFACC15),
    TURTLE("turtle", "السُّلَحْفَاةُ الْحَكِيمَةُ", "عُشْبٌ أَخْضَرُ", "عُشْبٌ", 0xFF22C55E, 0xFF15803D),
    ELEPHANT("elephant", "الْفِيلُ الْوَدُودُ", "تُفَّاحَةٌ حَمْرَاءُ", "تُفَّاحَة", 0xFF60A5FA, 0xFF93C5FD),
    SHEEP("sheep", "الْخَرُوفُ الصَّغِيرُ", "عُشْبٌ طَرِيٌّ", "عُشْبٌ", 0xFFF1F5F9, 0xFFCBD5E1),
    MONKEY("monkey", "الْقِرْدُ الْمَرِحُ", "مَوْزٌ لَذِيذٌ", "مَوْز", 0xFFB45309, 0xFFFDE68A);

    companion object {
        fun fromId(id: String?): RescueAnimalSpecies =
            values().firstOrNull { it.id == id } ?: BUNNY
    }
}

// Phase 07B: Magic Memory models
enum class MemoryTheme(
    val id: String,
    val arabicName: String,
    val unlockRequirementLabel: String,
    val requiredStars: Int,
    val requiredMasteredLetters: Int,
    val primaryHex: Long,
    val secondaryHex: Long
) {
    MAGIC_GARDEN("magic_garden", "الْحَدِيقَةُ السِّحْرِيَّةُ", "مَفْتُوحَةٌ مِنَ الْبِدَايَةِ", 0, 0, 0xFF1E3A8A, 0xFF059669),
    FAIRY_CASTLE("fairy_castle", "قَلْعَةُ الْحِكَايَاتِ", "تُفْتَحُ عِنْدَ ١٠ نَجْمَاتٍ أَوْ حَرْفٍ مُتْقَنٍ", 10, 1, 0xFF5B21B6, 0xFFEC4899),
    STARRY_NIGHT("starry_night", "سَمَاءُ النُّجُومِ", "تُفْتَحُ عِنْدَ ٢٤ نَجْمَةً أَوْ ٣ حُرُوفٍ مُتْقَنَةٍ", 24, 3, 0xFF0F172A, 0xFF0284C7);

    companion object {
        fun fromId(id: String?): MemoryTheme =
            values().firstOrNull { it.id == id } ?: MAGIC_GARDEN
    }
}

enum class MemoryCardBackStyle(
    val id: String,
    val arabicName: String,
    val unlockRequirementLabel: String,
    val requiredStars: Int,
    val requiredMasteredLetters: Int,
    val primaryHex: Long,
    val accentHex: Long
) {
    STARRY_BLUE("starry_blue", "نُجُومُ السَّمَاءِ", "مَفْتُوحٌ مِنَ الْبِدَايَةِ", 0, 0, 0xFF1D4ED8, 0xFFFACC15),
    ROYAL_GARDEN("royal_garden", "زُهُورُ الرَّبِيعِ", "يُفْتَحُ عِنْدَ ٨ نَجْمَاتٍ أَوْ حَرْفٍ مُتْقَنٍ", 8, 1, 0xFF15803D, 0xFFF472B6),
    ANIMAL_PAWS("animal_paws", "آثَارُ الْأَصْدِقَاءِ", "يُفْتَحُ عِنْدَ ١٦ نَجْمَةً أَوْ ٢ حَرْفٍ مُتْقَنٍ", 16, 2, 0xFF7C3AED, 0xFFFDE047),
    GOLDEN_CROWN("golden_crown", "التَّاجُ الذَّهَبِيُّ", "يُفْتَحُ عِنْدَ ٢٨ نَجْمَةً أَوْ ٤ حُرُوفٍ مُتْقَنَةٍ", 28, 4, 0xFFD97706, 0xFFFEF08A);

    companion object {
        fun fromId(id: String?): MemoryCardBackStyle =
            values().firstOrNull { it.id == id } ?: STARRY_BLUE
    }
}

enum class MemoryTreasure(val id: String, val arabicName: String, val iconKey: String) {
    CRYSTAL_STAR("crystal_star", "نَجْمَةُ الْبِلَّوْرِ", "star"),
    GOLDEN_BOOK("golden_book", "كِتَابُ الْأَسْرَارِ", "book"),
    ROYAL_CROWN_TREASURE("royal_crown_treasure", "تَاجُ الذَّاكِرَةِ", "crown"),
    MEDAL_OF_WORDS("medal_of_words", "وِسَامُ الْكَلِمَاتِ", "medal")
}

// Phase 07B: Letter Fishing models
enum class FishingLakeTheme(
    val id: String,
    val arabicName: String,
    val unlockRequirementLabel: String,
    val requiredStars: Int,
    val requiredMasteredLetters: Int,
    val surfaceHex: Long,
    val deepHex: Long
) {
    SUNNY_LAKE("sunny_lake", "الْبُحَيْرَةُ الْمُشْمِسَةُ", "مَفْتُوحَةٌ مِنَ الْبِدَايَةِ", 0, 0, 0xFF38BDF8, 0xFF0369A1),
    AZURE_SEA("azure_sea", "الْبَحْرُ الصَّافِي", "يُفْتَحُ عِنْدَ ١٠ نَجْمَاتٍ أَوْ حَرْفٍ مُتْقَنٍ", 10, 1, 0xFF22D3EE, 0xFF0E7490),
    CRYSTAL_RIVER("crystal_river", "نَهْرُ الْمَرْجَانِ", "يُفْتَحُ عِنْدَ ٢٢ نَجْمَةً أَوْ ٣ حُرُوفٍ مُتْقَنَةٍ", 22, 3, 0xFF2DD4BF, 0xFF0F766E),
    LAGOON_NIGHT("lagoon_night", "خَلِيجُ النُّجُومِ", "يُفْتَحُ عِنْدَ ٣٦ نَجْمَةً أَوْ ٥ حُرُوفٍ مُتْقَنَةٍ", 36, 5, 0xFF60A5FA, 0xFF1E3A8A);

    companion object {
        fun fromId(id: String?): FishingLakeTheme =
            values().firstOrNull { it.id == id } ?: SUNNY_LAKE
    }
}

enum class FishingBoatStyle(
    val id: String,
    val arabicName: String,
    val unlockRequirementLabel: String,
    val requiredStars: Int,
    val requiredMasteredLetters: Int,
    val hullHex: Long,
    val trimHex: Long
) {
    WOODEN_SAIL("wooden_sail", "قَارِبُ الْمُغَامِرِ", "مَفْتُوحٌ مِنَ الْبِدَايَةِ", 0, 0, 0xFFD97706, 0xFFFEF3C7),
    PANDA_BOAT("panda_boat", "زَوْرَقُ الْأَصْدِقَاءِ", "يُفْتَحُ عِنْدَ ١٢ نَجْمَةً أَوْ ٢ حَرْفٍ مُتْقَنٍ", 12, 2, 0xFFF8FAFC, 0xFFEF4444),
    GOLDEN_SHIP("golden_ship", "الْقَارِبُ الذَّهَبِيُّ", "يُفْتَحُ عِنْدَ ٢٤ نَجْمَةً أَوْ ٣ حُرُوفٍ مُتْقَنَةٍ", 24, 3, 0xFFF59E0B, 0xFFFDE047),
    SUBMARINE_BOAT("submarine_boat", "غَوَّاصَةُ الْحُرُوفِ", "يُفْتَحُ عِنْدَ ٣٨ نَجْمَةً أَوْ ٥ حُرُوفٍ مُتْقَنَةٍ", 38, 5, 0xFF0284C7, 0xFFFACC15);

    companion object {
        fun fromId(id: String?): FishingBoatStyle =
            values().firstOrNull { it.id == id } ?: WOODEN_SAIL
    }
}

enum class FishingRodStyle(
    val id: String,
    val arabicName: String,
    val unlockRequirementLabel: String,
    val requiredStars: Int,
    val rodHex: Long,
    val lureHex: Long
) {
    CLASSIC_BAMBOO("classic_bamboo", "صَنَّارَةُ الْخَيْزُرَانِ", "مَفْتُوحَةٌ مِنَ الْبِدَايَةِ", 0, 0xFF16A34A, 0xFFEF4444),
    STARLIGHT_ROD("starlight_rod", "صَنَّارَةُ النَّجْمَةِ", "تُفْتَحُ عِنْدَ ١٤ نَجْمَةً", 14, 0xFFF59E0B, 0xFFFDE047),
    RAINBOW_NET("rainbow_net", "شَبَكَةُ قَوْسِ قُزَحَ", "تُفْتَحُ عِنْدَ ٢٨ نَجْمَةً", 28, 0xFF7C3AED, 0xFFEC4899);

    companion object {
        fun fromId(id: String?): FishingRodStyle =
            values().firstOrNull { it.id == id } ?: CLASSIC_BAMBOO
    }
}

enum class FishingFishSpecies(
    val id: String,
    val arabicName: String,
    val bodyHex: Long,
    val finHex: Long,
    val bellyHex: Long
) {
    SUNFISH("sunfish", "سَمَكَةُ الشَّمْسِ", 0xFFF97316, 0xFFFACC15, 0xFFFFEDD5),
    CORAL_FIN("coral_fin", "سَمَكَةُ الْمَرْجَانِ", 0xFFEC4899, 0xFFF9A8D4, 0xFFFCE7F3),
    AZURE_SWIMMER("azure_swimmer", "السَّمَكَةُ السَّمَاوِيَّةُ", 0xFF3B82F6, 0xFF38BDF8, 0xFFE0F2FE),
    EMERALD_KOI("emerald_koi", "سَمَكَةُ الزُّمُرُّدِ", 0xFF10B981, 0xFF6EE7B7, 0xFFD1FAE5),
    GOLDEN_STARFISH_FIN("golden_fin", "السَّمَكَةُ الذَّهَبِيَّةُ", 0xFFEAB308, 0xFFF59E0B, 0xFFFEF9C3);

    companion object {
        fun fromId(id: String?): FishingFishSpecies =
            values().firstOrNull { it.id == id } ?: SUNFISH
    }
}

// Phase 07C: City Builder models
enum class CityZone(
    val id: String,
    val arabicName: String,
    val unlockRequirementLabel: String,
    val requiredStars: Int,
    val requiredMasteredLetters: Int,
    val groundHex: Long,
    val accentHex: Long
) {
    SUNNY_SQUARE("sunny_square", "سَاحَةُ الشَّمْسِ", "مَفْتُوحَةٌ مِنَ الْبِدَايَةِ", 0, 0, 0xFF86EFAC, 0xFF22C55E),
    GARDEN_DISTRICT("garden_district", "حَيُّ الْحَدَائِقِ", "يُفْتَحُ عِنْدَ ٨ نَجْمَاتٍ أَوْ حَرْفٍ مُتْقَنٍ", 8, 1, 0xFF4ADE80, 0xFF16A34A),
    KNOWLEDGE_TOWN("knowledge_town", "حَيُّ الْمَعْرِفَةِ", "يُفْتَحُ عِنْدَ ١٨ نَجْمَةً أَوْ ٣ حُرُوفٍ مُتْقَنَةٍ", 18, 3, 0xFFBAE6FD, 0xFF0284C7),
    LAKE_PARK("lake_park", "ضِفَّةُ الْبُحَيْرَةِ", "يُفْتَحُ عِنْدَ ٣٠ نَجْمَةً أَوْ ٥ حُرُوفٍ مُتْقَنَةٍ", 30, 5, 0xFFA7F3D0, 0xFF0EA5E9);

    companion object {
        fun fromId(id: String?): CityZone =
            values().firstOrNull { it.id == id } ?: SUNNY_SQUARE
    }
}

enum class CityItemCategory(val arabicName: String) {
    BUILDING("مَبْنًى"),
    DECORATION("تَزْيِينٌ وَحَدَائِقُ"),
    ROAD("طَرِيقٌ وَجِسْرٌ"),
    WATER("بُحَيْرَةٌ")
}

enum class CityItemCatalog(
    val id: String,
    val arabicName: String,
    val category: CityItemCategory,
    val unlockRequirementLabel: String,
    val requiredStars: Int,
    val requiredMasteredLetters: Int
) {
    COLORFUL_HOUSE("house", "بَيْتٌ مُلَوَّنٌ", CityItemCategory.BUILDING, "مَفْتُوحٌ مِنَ الْبِدَايَةِ", 0, 0),
    PARK_TREE("tree", "شَجَرَةٌ وَزُهُورٌ", CityItemCategory.DECORATION, "مَفْتُوحٌ مِنَ الْبِدَايَةِ", 0, 0),
    STONE_ROAD("road", "طَرِيقٌ وَجِسْرٌ", CityItemCategory.ROAD, "مَفْتُوحٌ مِنَ الْبِدَايَةِ", 0, 0),
    SCHOOL("school", "الْمَدْرَسَةُ", CityItemCategory.BUILDING, "تُفْتَحُ عِنْدَ ٤ نَجْمَاتٍ أَوْ حَرْفٍ مُتْقَنٍ", 4, 1),
    LIBRARY("library", "الْمَكْتَبَةُ", CityItemCategory.BUILDING, "تُفْتَحُ عِنْدَ ٨ نَجْمَاتٍ أَوْ حَرْفٍ مُتْقَنٍ", 8, 1),
    SHOP("shop", "الدُّكَّانُ السَّعِيدُ", CityItemCategory.BUILDING, "يُفْتَحُ عِنْدَ ١٢ نَجْمَةً أَوْ حَرْفَيْنِ مُتْقَنَيْنِ", 12, 2),
    FOUNTAIN("fountain", "النَّافُورَةُ", CityItemCategory.DECORATION, "تُفْتَحُ عِنْدَ ١٥ نَجْمَةً أَوْ حَرْفَيْنِ مُتْقَنَيْنِ", 15, 2),
    PLAYGROUND("playground", "سَاحَةُ اللَّعِبِ", CityItemCategory.BUILDING, "تُفْتَحُ عِنْدَ ٢٠ نَجْمَةً أَوْ ٣ حُرُوفٍ مُتْقَنَةٍ", 20, 3),
    SMALL_LAKE("lake", "بُحَيْرَةٌ صَغِيرَةٌ", CityItemCategory.WATER, "تُفْتَحُ عِنْدَ ٢٤ نَجْمَةً أَوْ ٤ حُرُوفٍ مُتْقَنَةٍ", 24, 4),
    TRAIN_STATION("station", "مَحَطَّةُ الْقِطَارِ", CityItemCategory.BUILDING, "تُفْتَحُ عِنْدَ ٣٠ نَجْمَةً أَوْ ٥ حُرُوفٍ مُتْقَنَةٍ", 30, 5);

    companion object {
        fun fromId(id: String?): CityItemCatalog =
            values().firstOrNull { it.id == id } ?: COLORFUL_HOUSE
    }
}

enum class CityHouseColor(
    val id: String,
    val arabicName: String,
    val roofHex: Long,
    val wallHex: Long
) {
    CORAL_SUN("coral_sun", "مَرْجَانِيٌّ دَافِئٌ", 0xFFEF4444, 0xFFFEF3C7),
    SKY_MINT("sky_mint", "أَزْرَقُ سَمَاوِيٌّ", 0xFF0284C7, 0xFFE0F2FE),
    VIOLET_CREAM("violet_cream", "بَنَفْسَجِيٌّ مُشْرِقٌ", 0xFF7C3AED, 0xFFF5F3FF),
    GOLD_BERRY("gold_berry", "ذَهَبِيٌّ وَرْدِيٌّ", 0xFFF59E0B, 0xFFFCE7F3),
    EMERALD_PEACH("emerald_peach", "أَخْضَرُ زُمُرُّدِيٌّ", 0xFF16A34A, 0xFFDCFCE7);

    companion object {
        fun fromId(id: String?): CityHouseColor =
            values().firstOrNull { it.id == id } ?: CORAL_SUN
    }
}

data class CityGridSlot(
    val slotId: String,
    val row: Int,
    val col: Int,
    val zone: CityZone
) {
    companion object {
        val allSlots: List<CityGridSlot> = listOf(
            CityGridSlot("slot_0_0", 0, 0, CityZone.SUNNY_SQUARE),
            CityGridSlot("slot_0_1", 0, 1, CityZone.SUNNY_SQUARE),
            CityGridSlot("slot_0_2", 0, 2, CityZone.SUNNY_SQUARE),
            CityGridSlot("slot_0_3", 0, 3, CityZone.GARDEN_DISTRICT),
            CityGridSlot("slot_1_0", 1, 0, CityZone.GARDEN_DISTRICT),
            CityGridSlot("slot_1_1", 1, 1, CityZone.GARDEN_DISTRICT),
            CityGridSlot("slot_1_2", 1, 2, CityZone.KNOWLEDGE_TOWN),
            CityGridSlot("slot_1_3", 1, 3, CityZone.KNOWLEDGE_TOWN),
            CityGridSlot("slot_2_0", 2, 0, CityZone.KNOWLEDGE_TOWN),
            CityGridSlot("slot_2_1", 2, 1, CityZone.LAKE_PARK),
            CityGridSlot("slot_2_2", 2, 2, CityZone.LAKE_PARK),
            CityGridSlot("slot_2_3", 2, 3, CityZone.LAKE_PARK)
        )
    }
}

data class PlacedCityItem(
    val slotId: String,
    val itemId: String,
    val colorId: String = CityHouseColor.CORAL_SUN.id
)

data class CityWorldState(
    val placedItems: List<PlacedCityItem> = listOf(
        PlacedCityItem("slot_0_0", CityItemCatalog.COLORFUL_HOUSE.id, CityHouseColor.CORAL_SUN.id),
        PlacedCityItem("slot_0_1", CityItemCatalog.STONE_ROAD.id, CityHouseColor.SKY_MINT.id),
        PlacedCityItem("slot_0_2", CityItemCatalog.PARK_TREE.id, CityHouseColor.EMERALD_PEACH.id)
    ),
    val unlockedZoneIds: Set<String> = setOf(CityZone.SUNNY_SQUARE.id),
    val buildTokensEarned: Int = 2,
    val completedMissionKeys: Set<String> = emptySet()
)

// Phase 07C: Ice Cream Shop models
enum class IceCreamShopTheme(
    val id: String,
    val arabicName: String,
    val unlockRequirementLabel: String,
    val requiredStars: Int,
    val requiredMasteredLetters: Int,
    val awningHex: Long,
    val wallHex: Long,
    val counterHex: Long
) {
    SUNNY_PASTEL("sunny_pastel", "مَتْجَرُ الصَّبَاحِ الْمُشْرِقِ", "مَفْتُوحٌ مِنَ الْبِدَايَةِ", 0, 0, 0xFFF43F5E, 0xFFFFF1F2, 0xFFFDE68A),
    BERRY_PARLOR("berry_parlor", "صَالُونُ التُّوتِ الْوَرْدِيِّ", "يُفْتَحُ عِنْدَ ١٠ نَجْمَاتٍ أَوْ حَرْفٍ مُتْقَنٍ", 10, 1, 0xFFEC4899, 0xFFFDF2F8, 0xFFFBCFE8),
    BEACH_GELATO("beach_gelato", "جِيلَاتُو الشَّاطِئِ", "يُفْتَحُ عِنْدَ ٢٠ نَجْمَةً أَوْ ٣ حُرُوفٍ مُتْقَنَةٍ", 20, 3, 0xFF0284C7, 0xFFE0F2FE, 0xFFBAE6FD),
    ROYAL_SWEET("royal_sweet", "الْقَصْرُ الْمُثَلَّجُ الذَّهَبِيُّ", "يُفْتَحُ عِنْدَ ٣٤ نَجْمَةً أَوْ ٥ حُرُوفٍ مُتْقَنَةٍ", 34, 5, 0xFF7C3AED, 0xFFF5F3FF, 0xFFFDE047);

    companion object {
        fun fromId(id: String?): IceCreamShopTheme =
            values().firstOrNull { it.id == id } ?: SUNNY_PASTEL
    }
}

enum class IceCreamContainerStyle(
    val id: String,
    val arabicName: String,
    val unlockRequirementLabel: String,
    val requiredStars: Int,
    val isCup: Boolean
) {
    WAFFLE_CONE("waffle_cone", "بَسْكُوتٌ مَقْرَمِشٌ", "مَفْتُوحٌ مِنَ الْبِدَايَةِ", 0, false),
    PASTEL_CUP("pastel_cup", "كُوبٌ مُلَوَّنٌ", "مَفْتُوحٌ مِنَ الْبِدَايَةِ", 0, true),
    RAINBOW_CONE("rainbow_cone", "بَسْكُوتُ قَوْسِ قُزَحَ", "يُفْتَحُ عِنْدَ ١٢ نَجْمَةً", 12, false),
    STAR_BOWL("star_bowl", "كُوبُ النَّجْمَةِ", "يُفْتَحُ عِنْدَ ٢٤ نَجْمَةً", 24, true);

    companion object {
        fun fromId(id: String?): IceCreamContainerStyle =
            values().firstOrNull { it.id == id } ?: WAFFLE_CONE
    }
}

enum class IceCreamFlavor(
    val id: String,
    val arabicName: String,
    val colorArabic: String,
    val firstLetterChar: String,
    val colorHex: Long,
    val accentHex: Long,
    val requiredStars: Int
) {
    STRAWBERRY("strawberry", "فَرَاوْلَةٌ", "أَحْمَرُ", "ف", 0xFFF43F5E, 0xFFFDA4AF, 0),
    VANILLA("vanilla", "فَانِيلَا", "أَبْيَضُ", "ف", 0xFFFEF3C7, 0xFFFDE68A, 0),
    CHOCOLATE("chocolate", "شُوكُولَاتَةٌ", "بُنِّيٌّ", "ش", 0xFF78350F, 0xFFB45309, 0),
    PISTACHIO("pistachio", "فُسْتُقٌ", "أَخْضَرُ", "ف", 0xFF22C55E, 0xFF86EFAC, 0),
    BLUEBERRY("blueberry", "تُوتٌ أَزْرَقُ", "أَزْرَقُ", "ت", 0xFF3B82F6, 0xFF93C5FD, 8),
    MANGO("mango", "مَانْجُو", "أَصْفَرُ", "م", 0xFFF59E0B, 0xFFFDE047, 14);

    companion object {
        fun fromId(id: String?): IceCreamFlavor =
            values().firstOrNull { it.id == id } ?: STRAWBERRY
    }
}

enum class IceCreamTopping(
    val id: String,
    val arabicName: String,
    val illustrationKey: String,
    val accentHex: Long,
    val requiredStars: Int
) {
    STRAWBERRY_SLICE("strawberry_slice", "فَرَاوْلَةٌ", "فَرَاوْلَةٌ", 0xFFF43F5E, 0),
    BANANA_SLICE("banana_slice", "مَوْزٌ", "مَوْز", 0xFFFACC15, 0),
    APPLE_BITS("apple_bits", "تُفَّاحٌ", "تُفَّاحَة", 0xFFEF4444, 0),
    RAINBOW_SPRINKLES("rainbow_sprinkles", "حَبَّاتٌ مُلَوَّنَةٌ", "sprinkles", 0xFFEC4899, 6),
    CARAMEL_SWIRL("caramel_swirl", "كَرَامِيلُ", "caramel", 0xFFD97706, 12),
    CHERRY_TOP("cherry_top", "كَرَزَةٌ", "cherry", 0xFFDC2626, 20);

    companion object {
        fun fromId(id: String?): IceCreamTopping =
            values().firstOrNull { it.id == id } ?: STRAWBERRY_SLICE
    }
}

enum class CustomerOutfitStyle(
    val id: String,
    val arabicName: String,
    val requiredStars: Int,
    val hatHex: Long,
    val apronHex: Long
) {
    CLASSIC("classic", "زِيُّ الْحَفْلَةِ", 0, 0xFFF43F5E, 0xFF38BDF8),
    CHEF_BERRY("chef_berry", "قُبَّعَةُ الطَّاهِي", 8, 0xFFFFFFFF, 0xFFEC4899),
    SUNNY_BEACH("sunny_beach", "نَظَّارَةُ الشَّاطِئِ", 16, 0xFFFACC15, 0xFF22C55E),
    PARTY_STAR("party_star", "تَاجُ النُّجُومِ", 28, 0xFF7C3AED, 0xFFF59E0B);

    companion object {
        fun fromId(id: String?): CustomerOutfitStyle =
            values().firstOrNull { it.id == id } ?: CLASSIC
    }
}

enum class IceCreamMismatchPart {
    CONTAINER,
    SCOOP_COUNT,
    FLAVOR,
    TOPPING,
    STEP_ORDER
}

data class IceCreamOrderEvaluation(
    val isExactMatch: Boolean,
    val mismatchPart: IceCreamMismatchPart? = null,
    val feedbackArabic: String = ""
)

// Phase 07C: Robot Laboratory models
enum class RobotHeadStyle(
    val id: String,
    val arabicName: String,
    val requiredStars: Int,
    val requiredMasteredLetters: Int
) {
    ROUND_BOT("round_bot", "رَأْسٌ دَائِرِيٌّ", 0, 0),
    CUBE_VISOR("cube_visor", "رَأْسٌ مُرَبَّعٌ", 0, 0),
    STAR_DOME("star_dome", "قُبَّةُ النَّجْمَةِ", 10, 1),
    CAT_BOT("cat_bot", "رَأْسُ الْقِطِّ الْآلِيِّ", 22, 3);

    companion object {
        fun fromId(id: String?): RobotHeadStyle =
            values().firstOrNull { it.id == id } ?: ROUND_BOT
    }
}

enum class RobotBodyStyle(
    val id: String,
    val arabicName: String,
    val requiredStars: Int,
    val requiredMasteredLetters: Int
) {
    COMPACT_CORE("compact_core", "جِسْمٌ كِلَاسِيكِيٌّ", 0, 0),
    HEART_PANEL("heart_panel", "شَاشَةُ الْقَلْبِ", 0, 0),
    ROCKET_CHEST("rocket_chest", "دِرْعُ الصَّارُوخِ", 12, 2),
    ARMOR_BOT("armor_bot", "جِسْمُ الْبَطَلِ", 26, 4);

    companion object {
        fun fromId(id: String?): RobotBodyStyle =
            values().firstOrNull { it.id == id } ?: COMPACT_CORE
    }
}

enum class RobotEyeStyle(val id: String, val arabicName: String, val requiredStars: Int) {
    HAPPY_DOTS("happy_dots", "عُيُونٌ سَعِيدَةٌ", 0),
    STAR_EYES("star_eyes", "عُيُونُ النُّجُومِ", 0),
    HEART_VISOR("heart_visor", "نَظَّارَةُ الضَّوْءِ", 8),
    CYCLOPS_GLOW("cyclops_glow", "عَيْنٌ ذَكِيَّةٌ", 18);

    companion object {
        fun fromId(id: String?): RobotEyeStyle =
            values().firstOrNull { it.id == id } ?: HAPPY_DOTS
    }
}

enum class RobotArmStyle(val id: String, val arabicName: String, val requiredStars: Int) {
    CLAW_ARMS("claw_arms", "أَذْرُعٌ مُسَاعِدَةٌ", 0),
    SPRING_HANDS("spring_hands", "أَذْرُعٌ مَرِنَةٌ", 0),
    ROCKET_FINS("rocket_fins", "أَذْرُعٌ نَفَّاثَةٌ", 10),
    PAINT_ARMS("paint_arms", "أَذْرُعُ الرَّسَّامِ", 20);

    companion object {
        fun fromId(id: String?): RobotArmStyle =
            values().firstOrNull { it.id == id } ?: CLAW_ARMS
    }
}

enum class RobotLegStyle(val id: String, val arabicName: String, val requiredStars: Int) {
    BOOTS("boots", "أَقْدَامٌ ثَابِتَةٌ", 0),
    TURBO_WHEELS("turbo_wheels", "عَجَلَاتٌ سَرِيعَةٌ", 0),
    SPRING_FEET("spring_feet", "أَقْدَامٌ قَافِزَةٌ", 12),
    HOVER_JETS("hover_jets", "أَحْذِيَةُ الطَّيَرَانِ", 24);

    companion object {
        fun fromId(id: String?): RobotLegStyle =
            values().firstOrNull { it.id == id } ?: BOOTS
    }
}

enum class RobotAccessoryStyle(val id: String, val arabicName: String, val requiredStars: Int) {
    ANTENNA_STAR("antenna_star", "هَوَائِيُّ النَّجْمَةِ", 0),
    NONE("none", "بِدُونِ إِضَافَةٍ", 0),
    JET_WINGS("jet_wings", "أَجْنِحَةُ الطَّيَرَانِ", 8),
    CROWN_CAP("crown_cap", "تَاجُ الْعَبْقَرِيِّ", 16),
    CAPE("cape", "وِشَاحُ الْبَطَلِ", 28);

    companion object {
        fun fromId(id: String?): RobotAccessoryStyle =
            values().firstOrNull { it.id == id } ?: ANTENNA_STAR
    }
}

enum class RobotColorPalette(
    val id: String,
    val arabicName: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val glowHex: Long,
    val requiredStars: Int
) {
    SKY_CYAN("sky_cyan", "أَزْرَقُ سَمَاوِيٌّ", 0xFF38BDF8, 0xFF0284C7, 0xFF67E8F9, 0),
    VIOLET_SPARK("violet_spark", "بَنَفْسَجِيٌّ ذَكِيٌّ", 0xFFA78BFA, 0xFF7C3AED, 0xFFE9D5FF, 0),
    MINT_TURBO("mint_turbo", "أَخْضَرُ نَعْنَاعِيٌّ", 0xFF4ADE80, 0xFF16A34A, 0xFFBBF7D0, 8),
    GOLD_HERO("gold_hero", "ذَهَبِيٌّ مَلَكِيٌّ", 0xFFFACC15, 0xFFD97706, 0xFFFEF08A, 16),
    CORAL_NOVA("coral_nova", "وَرْدِيٌّ مُشْرِقٌ", 0xFFFB7185, 0xFFE11D48, 0xFFFECDD3, 24);

    companion object {
        fun fromId(id: String?): RobotColorPalette =
            values().firstOrNull { it.id == id } ?: SKY_CYAN
    }
}

enum class RobotDanceMove(val id: String, val arabicLabel: String) {
    WAVE("wave", "تَحِيَّةٌ"),
    WALK("walk", "مَشْيٌ"),
    DANCE("dance", "رَقْصٌ"),
    JUMP("jump", "قَفْزٌ");

    companion object {
        fun fromId(id: String?): RobotDanceMove =
            values().firstOrNull { it.id == id } ?: WAVE
    }
}

data class SavedRobotSpec(
    val robotId: String,
    val nameArabic: String,
    val headStyle: RobotHeadStyle = RobotHeadStyle.ROUND_BOT,
    val bodyStyle: RobotBodyStyle = RobotBodyStyle.COMPACT_CORE,
    val eyeStyle: RobotEyeStyle = RobotEyeStyle.HAPPY_DOTS,
    val armStyle: RobotArmStyle = RobotArmStyle.CLAW_ARMS,
    val legStyle: RobotLegStyle = RobotLegStyle.BOOTS,
    val accessoryStyle: RobotAccessoryStyle = RobotAccessoryStyle.ANTENNA_STAR,
    val colorPalette: RobotColorPalette = RobotColorPalette.SKY_CYAN,
    val favoriteAction: RobotDanceMove = RobotDanceMove.DANCE
) {
    companion object {
        fun defaultRobot(): SavedRobotSpec = SavedRobotSpec(
            robotId = "robot_starter",
            nameArabic = "صَدِيقِي الْآلِيُّ"
        )
    }
}

data class GameCosmeticItem(
    val id: String,
    val category: String,
    val titleArabic: String,
    val subtitleArabic: String
)

data class GameCustomizationState(
    val selectedCarModel: CarModelStyle = CarModelStyle.SPEEDY_CLASSIC,
    val selectedCarColor: CarColorStyle = CarColorStyle.RED,
    val selectedRacingEnvironment: RacingEnvironment = RacingEnvironment.MEADOW,
    val selectedBalloonShape: BalloonShapeStyle = BalloonShapeStyle.ROUND,
    val selectedTrainTheme: TrainThemeStyle = TrainThemeStyle.CLASSIC,
    val selectedAdventureWorld: AdventureWorldTheme = AdventureWorldTheme.FOREST,
    val selectedAdventureHero: AdventureHeroChoice = AdventureHeroChoice.ZAID,
    val selectedSpaceshipStyle: SpaceshipStyle = SpaceshipStyle.STAR_SHUTTLE,
    val selectedSpaceshipColor: SpaceshipColorStyle = SpaceshipColorStyle.CYAN,
    val selectedRescueEnvironment: RescueEnvironment = RescueEnvironment.MEADOW,
    val selectedMemoryTheme: MemoryTheme = MemoryTheme.MAGIC_GARDEN,
    val selectedMemoryCardBack: MemoryCardBackStyle = MemoryCardBackStyle.STARRY_BLUE,
    val selectedFishingLake: FishingLakeTheme = FishingLakeTheme.SUNNY_LAKE,
    val selectedFishingBoat: FishingBoatStyle = FishingBoatStyle.WOODEN_SAIL,
    val selectedFishingRod: FishingRodStyle = FishingRodStyle.CLASSIC_BAMBOO,
    val rescuedAnimalIds: Set<String> = emptySet(),
    val completedRescueMissionIds: Set<String> = emptySet(),
    val collectedMemoryTreasureIds: Set<String> = emptySet(),
    val caughtFishSpeciesIds: Set<String> = emptySet(),
    // Phase 07C
    val cityState: CityWorldState = CityWorldState(),
    val selectedIceCreamShopTheme: IceCreamShopTheme = IceCreamShopTheme.SUNNY_PASTEL,
    val selectedIceCreamContainer: IceCreamContainerStyle = IceCreamContainerStyle.WAFFLE_CONE,
    val selectedCustomerOutfit: CustomerOutfitStyle = CustomerOutfitStyle.CLASSIC,
    val iceCreamOrdersServed: Int = 0,
    val savedRobots: List<SavedRobotSpec> = emptyList(),
    val activeRobotSpec: SavedRobotSpec = SavedRobotSpec.defaultRobot()
)

data class GameRewardEvent(
    val rewardKey: String,
    val starsEarned: Int,
    val coinsEarned: Int,
    val unlockedCosmetics: List<GameCosmeticItem> = emptyList(),
    val alreadyClaimed: Boolean = false
)

data class GameResult(
    val sessionId: String,
    val gameType: GameType,
    val score: Int,
    val totalChallenges: Int,
    val firstTryCorrectCount: Int,
    val correctCount: Int,
    val wrongAttemptsCount: Int,
    val hintsUsedCount: Int,
    val earnedStars: Int,
    val claimKey: String,
    val rewardEvent: GameRewardEvent
)

data class GameSessionState(
    val sessionId: String,
    val gameType: GameType,
    val difficulty: GameDifficulty,
    val environmentId: String = RacingEnvironment.MEADOW.id,
    val challenges: List<GameChallenge>,
    val currentChallengeIndex: Int = 0,
    val score: Int = 0,
    val firstTryCorrectCount: Int = 0,
    val correctCount: Int = 0,
    val wrongAttemptsCount: Int = 0,
    val hintsUsedCount: Int = 0,
    val currentChallengeHadMistake: Boolean = false,
    val currentChallengeHintLevel: Int = 0,
    val recordedChallengeKeys: Set<String> = emptySet(),
    val rewardClaimed: Boolean = false,
    val pauseState: GamePauseState = GamePauseState.RUNNING,
    val startedAtMillis: Long = System.currentTimeMillis(),
    val gameSpecificProgress: Map<String, String> = emptyMap()
) {
    val currentChallenge: GameChallenge?
        get() = challenges.getOrNull(currentChallengeIndex)

    val isCompleted: Boolean
        get() = pauseState == GamePauseState.COMPLETED || currentChallengeIndex >= challenges.size
}
