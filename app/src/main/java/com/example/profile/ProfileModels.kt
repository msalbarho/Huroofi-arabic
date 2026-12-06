package com.example.profile

import com.example.data.model.CharacterCompanion

enum class ChildAgeGroup(
    val id: String,
    val arabicLabel: String,
    val badgeShort: String
) {
    AGE_3_4("age_3_4", "٣ - ٤ سَنَوَاتٍ", "٣-٤"),
    AGE_5_6("age_5_6", "٥ - ٦ سَنَوَاتٍ", "٥-٦"),
    AGE_7_PLUS("age_7_plus", "٧+ سَنَوَاتٍ", "٧+");

    companion object {
        fun fromId(id: String?): ChildAgeGroup =
            values().firstOrNull { it.id == id } ?: AGE_5_6
    }
}

enum class AvatarColorTheme(
    val id: String,
    val arabicLabel: String,
    val primaryColorHex: Long,
    val ringColorHex: Long
) {
    SKY_BLUE("sky_blue", "أَزْرَقُ السَّمَاءِ", 0xFF38BDF8L, 0xFF0284C7L),
    MEADOW_GREEN("meadow_green", "أَخْضَرُ الْمُرُوجِ", 0xFF4ADE80L, 0xFF16A34AL),
    CORAL_PINK("coral_pink", "وَرْدِيٌّ مُشْرِقٌ", 0xFFF472B6L, 0xFFDB2777L),
    SUN_GOLD("sun_gold", "ذَهَبِيُّ الشَّمْسِ", 0xFFFBBF24L, 0xFFD97706L),
    ROYAL_PURPLE("royal_purple", "بَنَفْسَجِيٌّ مَلَكِيٌّ", 0xFFA78BFAL, 0xFF7C3AEDL);

    companion object {
        fun fromId(id: String?): AvatarColorTheme =
            values().firstOrNull { it.id == id } ?: SKY_BLUE
    }
}

enum class AvatarOutfitStyle(
    val id: String,
    val arabicLabel: String
) {
    ADVENTURER("adventurer", "زِيُّ الْمُغَامِرِ"),
    EXPLORER("explorer", "زِيُّ الْمُسْتَكْشِفِ"),
    SCHOLAR("scholar", "زِيُّ الْعَالِمِ الصَّغِيرِ"),
    ASTRONAUT("astronaut", "زِيُّ رَائِدِ الْفَضَاءِ");

    companion object {
        fun fromId(id: String?): AvatarOutfitStyle =
            values().firstOrNull { it.id == id } ?: ADVENTURER
    }
}

enum class AvatarAccessoryStyle(
    val id: String,
    val arabicLabel: String
) {
    CLASSIC("classic", "إِطَارٌ بَسِيطٌ"),
    STAR_CROWN("star_crown", "تَاجُ النُّجُومِ"),
    SMART_GLASSES("smart_glasses", "نَظَّارَةُ الذَّكَاءِ"),
    HERO_CAPE("hero_cape", "شَارَةُ الْبَطَلِ");

    companion object {
        fun fromId(id: String?): AvatarAccessoryStyle =
            values().firstOrNull { it.id == id } ?: CLASSIC
    }
}

enum class ChildStartingLevel(
    val id: String,
    val arabicTitle: String,
    val arabicSubtitle: String,
    val initialLevelNumber: Int
) {
    BEGINNER(
        id = "beginner",
        arabicTitle = "مُبْتَدِئٌ تَمَامًا",
        arabicSubtitle = "نَبْدَأُ مَعًا مِنَ الْحَرْفِ الْأَوَّلِ خُطْوَةً بِخُطْوَةٍ",
        initialLevelNumber = 1
    ),
    LETTERS_BASIC(
        id = "letters_basic",
        arabicTitle = "يَعْرِفُ بَعْضَ الْحُرُوفِ",
        arabicSubtitle = "نُرَكِّزُ عَلَى الْإِتْقَانِ وَالْحَرَكَاتِ وَالتَّمْيِيزِ",
        initialLevelNumber = 2
    ),
    READING_READY(
        id = "reading_ready",
        arabicTitle = "مُسْتَعِدٌّ لِلْقِرَاءَةِ",
        arabicSubtitle = "نَنْطَلِقُ لِلْكَلِمَاتِ وَالْقَلْعَةِ وَالْقِصَصِ",
        initialLevelNumber = 3
    );

    companion object {
        fun fromId(id: String?): ChildStartingLevel =
            values().firstOrNull { it.id == id } ?: BEGINNER
    }
}

data class ChildProfileDraft(
    val nickname: String,
    val ageGroup: ChildAgeGroup = ChildAgeGroup.AGE_5_6,
    val companion: CharacterCompanion = CharacterCompanion.BOY,
    val avatarColor: AvatarColorTheme = AvatarColorTheme.SKY_BLUE,
    val outfitStyle: AvatarOutfitStyle = AvatarOutfitStyle.ADVENTURER,
    val accessoryStyle: AvatarAccessoryStyle = AvatarAccessoryStyle.CLASSIC,
    val startingLevel: ChildStartingLevel = ChildStartingLevel.BEGINNER
)
