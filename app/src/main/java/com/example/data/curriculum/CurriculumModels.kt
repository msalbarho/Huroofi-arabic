package com.example.data.curriculum

import com.example.engine.ActivityType
import com.example.engine.SkillType

enum class OrthographicRuleType {
    ALIF_MAD,
    HAMZA_ISOLATED,
    HAMZA_ABOVE_ALIF,
    HAMZA_BELOW_ALIF,
    HAMZA_MADDA,
    HAMZA_WAW,
    HAMZA_YAA_NABRA,
    TAA_MARBUTAH,
    ALIF_MAQSURAH,
    LAAM_ALIF,
    SUKUN_RULE
}

data class OrthographicSpecialForm(
    val id: String,
    val type: OrthographicRuleType,
    val displayGlyph: String,
    val titleAr: String,
    val ruleExplanationAr: String,
    val exampleWord: String,
    val audioClipId: String,
    val connectsAfter: Boolean,
    val wordFinalOnly: Boolean = false
)

enum class VocabularyCategory(
    val id: String,
    val titleAr: String,
    val curriculumFocusAr: String
) {
    ANIMALS("animals", "الْحَيَوَانَاتُ", "تَمْيِيزُ الْحُرُوفِ فِي أَسْمَاءِ الْحَيَوَانَاتِ"),
    BIRDS("birds", "الطُّيُورُ وَالْحَشَرَاتُ", "التَّعَرُّفُ عَلَى الطُّيُورِ وَالنَّطْقِ السَّلِيمِ"),
    FRUITS("fruits", "الْفَوَاكِهُ", "الْمَدُّ وَالْحَرَكَاتُ فِي أَسْمَاءِ الْفَوَاكِهِ"),
    VEGETABLES("vegetables", "الْخَضْرَاوَاتُ", "مُفْرَدَاتُ الْمَطْبَخِ وَالتَّغْذِيَةِ"),
    FOOD("food", "الطَّعَامُ وَالشَّرَابُ", "مُفْرَدَاتُ الْوَقْتِ الْيَوْمِيِّ"),
    COLORS("colors", "الْأَلْوَانُ", "تَرْكِيبُ الصِّفَاتِ وَالْمُفْرَدَاتِ الْبَصَرِيَّةِ"),
    NUMBERS("numbers", "الْأَرْقَامُ", "الْعَدُّ مِنْ ١ إِلَى ١٠ وَأَرْقَامٌ أَسَاسِيَّةٌ"),
    FAMILY("family", "الْأُسْرَةُ", "الْكَلِمَاتُ الِاجْتِمَاعِيَّةُ الْقَرِيبَةُ لِلطِّفْلِ"),
    BODY_PARTS("body_parts", "أَعْضَاءُ الْجِسْمِ", "رَبْطُ الصَّوْتِ بِأَعْضَاءِ الْجِسْمِ"),
    CLOTHES("clothes", "الْمَلَابِسُ", "مُفْرَدَاتُ اللِّبَاسِ الْيَوْمِيِّ"),
    HOME("home", "الْبَيْتُ وَالْأَثَاثُ", "أَشْيَاءُ الْغُرْفَةِ وَالْمَنْزِلِ"),
    SCHOOL("school", "الْمَدْرَسَةُ وَالتَّعَلُّمُ", "أَدَوَاتُ التَّعَلُّمِ وَالصَّفِّ"),
    TOYS_GAMES("toys", "الْأَلْعَابُ وَالْمَرَحُ", "عَالَمُ اللَّعِبِ وَالْهَدَايَا"),
    TRANSPORT("transport", "الْمُوَاصَلَاتُ", "وَسَائِلُ النَّقْلِ الْبَرِّيَّةُ وَالْبَحْرِيَّةُ وَالْجَوِّيَّةُ"),
    NATURE("nature", "الطَّبِيعَةُ وَالْكَوْنُ", "الشَّمْسُ وَالْقَمَرُ وَالْأَشْجَارُ وَالْبِحَارُ"),
    WEATHER_SEASONS("weather", "الطَّقْسُ وَالْفُصُولُ", "الْمَطَرُ وَالثَّلْجُ وَالرِّيَاحُ وَالْفُصُولُ"),
    DAILY_ACTIONS("actions", "أَفْعَالٌ يَوْمِيَّةٌ", "أَفْعَالٌ بَسِيطَةٌ مَعَ الْحَرَكَاتِ"),
    FEELINGS("feelings", "الْمَشَاعِرُ وَالصِّفَاتُ", "التَّعْبِيرُ عَنِ الْمَشَاعِرِ وَالْأَحْوَالِ"),
    SHAPES("shapes", "الْأَشْكَالُ الْهَنْدَسِيَّةُ", "الدَّائِرَةُ وَالْمُرَبَّعُ وَالْمُثَلَّثُ"),
    PLACES("places", "الْأَمَاكِنُ", "الْمَدِينَةُ وَالْحَدِيقَةُ وَالْمَدْرَسَةُ")
}

data class VocabularyEntry(
    val id: String,
    val word: String,
    val unvocalizedWord: String,
    val englishTranslation: String,
    val category: VocabularyCategory,
    val difficultyLevel: Int,
    val curriculumLevelId: Int,
    val targetLetters: List<String>,
    val primaryLetter: String,
    val audioClipId: String,
    val visualAssetKey: String?,
    val hasVerifiedVisualAsset: Boolean,
    val linkedActivities: List<ActivityType>,
    val distractorIds: List<String> = emptyList()
)

data class ArabicLetterProfile(
    val letterChar: String,
    val name: String,
    val isolated: String,
    val initial: String,
    val medial: String,
    val finalForm: String,
    val connectsAfter: Boolean,
    val makhrajZone: String,
    val phoneticFamily: String,
    val isEmphatic: Boolean,
    val dotCount: Int,
    val dotPlacementNote: String,
    val sukunRuleNote: String,
    val orthographyNote: String,
    val curriculumLevelId: Int,
    val similarChars: List<String>,
    val prerequisiteChars: List<String> = emptyList(),
    val sukunPairedOnly: Boolean = true
)

data class CurriculumLevel(
    val id: Int,
    val titleAr: String,
    val subtitleAr: String,
    val focusSummaryAr: String,
    val prerequisiteLevelIds: List<Int>,
    val targetLetterChars: List<String>,
    val targetSkillTypes: List<SkillType>,
    val linkedActivities: List<ActivityType>,
    val masteryThresholdPercent: Int = 75,
    val isOpenForExploration: Boolean = true
)

data class CurriculumAuditSummary(
    val levelCount: Int,
    val letterCount: Int,
    val totalWords: Int,
    val verifiedArtworkWords: Int,
    val unillustratedWords: Int,
    val categoryCounts: Map<VocabularyCategory, Int>,
    val missingStudioAudioClips: Int
)
