package com.example.data.curriculum

import android.content.Context
import com.example.audio.AudioCatalog
import com.example.data.model.ArabicCurriculum
import com.example.engine.ActivityType
import com.example.engine.SkillType
import com.example.handwriting.ArabicHandwritingCatalog

/**
 * Single source of truth connecting the 10-level Arabic curriculum,
 * all 28 orthographically verified letter profiles, special Arabic orthographic forms,
 * and the expanded vocabulary library.
 */
object CurriculumRegistry {

    val levels: List<CurriculumLevel> = listOf(
        CurriculumLevel(
            id = 1,
            titleAr = "الْمُسْتَوَى ١: بِدَايَةُ الْحُرُوفِ",
            subtitleAr = "حَرْفُ الْأَلِفِ وَتَمْيِيزُ الْهَمْزَةِ وَالصَّوْتِ",
            focusSummaryAr = "تَعَرَّفْ عَلَى الْأَلِفِ الْمَهْمُوزَةِ (أَ، أُ، إِ) وَفَرِّقْ بَيْنَهَا وَبَيْنَ أَلِفِ الْمَدِّ (ا).",
            prerequisiteLevelIds = emptyList(),
            targetLetterChars = listOf("أ"),
            targetSkillTypes = listOf(SkillType.VISUAL_RECOGNITION, SkillType.PHONETIC_RECOGNITION, SkillType.WRITING),
            linkedActivities = listOf(ActivityType.LETTER_QUIZ, ActivityType.TRACING_FULL, ActivityType.PHONETIC_DISCRIMINATION),
            masteryThresholdPercent = 70
        ),
        CurriculumLevel(
            id = 2,
            titleAr = "الْمُسْتَوَى ٢: عَائِلَةُ الطَّبَقِ",
            subtitleAr = "حُرُوفُ الْبَاءِ وَالتَّاءِ وَالثَّاءِ",
            focusSummaryAr = "تَمْيِيزُ عَدَدِ النِّقَاطِ وَمَوْقِعِهَا تَحْتَ الْحَرْفِ أَوْ فَوْقَهُ وَمُقَارَنَةُ السِّينِ وَالثَّاءِ.",
            prerequisiteLevelIds = listOf(1),
            targetLetterChars = listOf("ب", "ت", "ث"),
            targetSkillTypes = listOf(SkillType.VISUAL_RECOGNITION, SkillType.SIMILAR_LETTERS_DISCRIMINATION, SkillType.WRITING),
            linkedActivities = listOf(ActivityType.LETTER_QUIZ, ActivityType.TRACING_FULL, ActivityType.CAR_RACING, ActivityType.BALLOON_POP),
            masteryThresholdPercent = 75
        ),
        CurriculumLevel(
            id = 3,
            titleAr = "الْمُسْتَوَى ٣: الْحُرُوفُ الْمُتَقَوِّسَةُ",
            subtitleAr = "حُرُوفُ الْجِيمِ وَالْحَاءِ وَالْخَاءِ",
            focusSummaryAr = "مُطَابَقَةُ الرَّأْسِ الْمُتَّصِلِ فِي الْبِدَايَةِ وَالْوَسَطِ مَعَ تَمْيِيزِ النُّقْطَةِ فِي الْجِيمِ وَالْخَاءِ.",
            prerequisiteLevelIds = listOf(2),
            targetLetterChars = listOf("ج", "ح", "خ"),
            targetSkillTypes = listOf(SkillType.VISUAL_RECOGNITION, SkillType.PHONETIC_RECOGNITION, SkillType.WRITING),
            linkedActivities = listOf(ActivityType.LETTER_QUIZ, ActivityType.TRACING_FULL, ActivityType.ANIMAL_RESCUE, ActivityType.MAGIC_MEMORY),
            masteryThresholdPercent = 75
        ),
        CurriculumLevel(
            id = 4,
            titleAr = "الْمُسْتَوَى ٤: الْحُرُوفُ الرَّافِسَةُ",
            subtitleAr = "الدَّالُ وَالذَّالُ وَالرَّاءُ وَالزَّايُ",
            focusSummaryAr = "حُرُوفٌ تَتَّصِلُ بِمَا قَبْلَهَا وَلَا تَتَّصِلُ بِمَا بَعْدَهَا أَبَدًا.",
            prerequisiteLevelIds = listOf(3),
            targetLetterChars = listOf("د", "ذ", "ر", "ز"),
            targetSkillTypes = listOf(SkillType.VISUAL_RECOGNITION, SkillType.SIMILAR_LETTERS_DISCRIMINATION, SkillType.SYLLABLE_READING),
            linkedActivities = listOf(ActivityType.LETTER_QUIZ, ActivityType.WORD_TRAIN, ActivityType.LETTER_FISHING),
            masteryThresholdPercent = 75
        ),
        CurriculumLevel(
            id = 5,
            titleAr = "الْمُسْتَوَى ٥: أَسْنَانُ السِّينِ وَالصَّادِ",
            subtitleAr = "السِّينُ وَالشِّينُ وَالصَّادُ",
            focusSummaryAr = "تَمْيِيزُ الصَّوْتِ الْمُرَقَّقِ فِي السِّينِ عَنِ الصَّوْتِ الْمُفَخَّمِ فِي الصَّادِ.",
            prerequisiteLevelIds = listOf(4),
            targetLetterChars = listOf("س", "ش", "ص"),
            targetSkillTypes = listOf(SkillType.PHONETIC_RECOGNITION, SkillType.SIMILAR_LETTERS_DISCRIMINATION, SkillType.WRITING),
            linkedActivities = listOf(ActivityType.PHONETIC_DISCRIMINATION, ActivityType.TRACING_FULL, ActivityType.SPACE_ADVENTURE),
            masteryThresholdPercent = 75
        ),
        CurriculumLevel(
            id = 6,
            titleAr = "الْمُسْتَوَى ٦: الْحُرُوفُ الْمُفَخَّمَةُ وَالْحَلْقِيَّةُ",
            subtitleAr = "الضَّادُ وَالطَّاءُ وَالظَّاءُ وَالْعَيْنُ",
            focusSummaryAr = "إِتْقَانُ مَخَارِجِ التَّفْخِيمِ وَمُرَاجَعَةُ الْعَيْنِ وَسَطَ الْحَلْقِ.",
            prerequisiteLevelIds = listOf(5),
            targetLetterChars = listOf("ض", "ط", "ظ", "ع"),
            targetSkillTypes = listOf(SkillType.PHONETIC_RECOGNITION, SkillType.SIMILAR_LETTERS_DISCRIMINATION, SkillType.WRITING),
            linkedActivities = listOf(ActivityType.PHONETIC_DISCRIMINATION, ActivityType.TRACING_FULL, ActivityType.LETTER_ADVENTURE),
            masteryThresholdPercent = 75
        ),
        CurriculumLevel(
            id = 7,
            titleAr = "الْمُسْتَوَى ٧: الْغَيْنُ وَالْفَاءُ وَالْقَافُ",
            subtitleAr = "الْحَلْقَاتُ الْمُتَّصِلَةُ وَالنِّقَاطُ",
            focusSummaryAr = "الْفَرْقُ بَيْنَ الْعَيْنِ وَالْغَيْنِ، وَبَيْنَ كَأْسِ الْفَاءِ الْعَرِيضِ وَالْقَافِ الْعَمِيقِ.",
            prerequisiteLevelIds = listOf(6),
            targetLetterChars = listOf("غ", "ف", "ق"),
            targetSkillTypes = listOf(SkillType.VISUAL_RECOGNITION, SkillType.SIMILAR_LETTERS_DISCRIMINATION, SkillType.WRITING),
            linkedActivities = listOf(ActivityType.LETTER_QUIZ, ActivityType.TRACING_FULL, ActivityType.LITTLE_SUPERMARKET),
            masteryThresholdPercent = 75
        ),
        CurriculumLevel(
            id = 8,
            titleAr = "الْمُسْتَوَى ٨: الْكَافُ وَاللَّامُ وَالْمِيمُ",
            subtitleAr = "أَشْكَالُ الِاتِّصَالِ فِي وَسَطِ الْكَلِمَةِ",
            focusSummaryAr = "إِتْقَانُ شَكْلِ الْكَافِ الْمُتَّصِلَةِ (كـ / ـكـ) وَاللَّامِ الْأَلِفِ (لا) وَالْمِيمِ.",
            prerequisiteLevelIds = listOf(7),
            targetLetterChars = listOf("ك", "ل", "م"),
            targetSkillTypes = listOf(SkillType.VISUAL_RECOGNITION, SkillType.LETTER_FORMS, SkillType.WRITING),
            linkedActivities = listOf(ActivityType.TRACING_FULL, ActivityType.WORD_TRAIN, ActivityType.CITY_BUILDER, ActivityType.ROBOT_LABORATORY),
            masteryThresholdPercent = 75
        ),
        CurriculumLevel(
            id = 9,
            titleAr = "الْمُسْتَوَى ٩: النُّونُ وَالْهَاءُ وَالْحَرَكَاتُ",
            subtitleAr = "النُّونُ وَالْهَاءُ الْمُتَغَيِّرَةُ (هـ ـهـ ـه)",
            focusSummaryAr = "كِتَابَةُ الْهَاءِ بِأَرْبَعَةِ مَوَاضِعَ وَالتَّمْيِيزُ السَّمْعِيُّ بَيْنَ الْحَاءِ وَالْهَاءِ.",
            prerequisiteLevelIds = listOf(8),
            targetLetterChars = listOf("ن", "هـ"),
            targetSkillTypes = listOf(SkillType.HARAKAT, SkillType.PHONETIC_RECOGNITION, SkillType.WRITING),
            linkedActivities = listOf(ActivityType.HARAKAT_QUIZ, ActivityType.PHONETIC_DISCRIMINATION, ActivityType.ICE_CREAM_SHOP),
            masteryThresholdPercent = 75
        ),
        CurriculumLevel(
            id = 10,
            titleAr = "الْمُسْتَوَى ١٠: الْوَاوُ وَالْيَاءُ وَالْقِرَاءَةُ",
            subtitleAr = "اكْتِمَالُ الْأَبْجَدِيَّةِ وَحُرُوفُ الْمَدِّ وَالتَّرْكِيبُ",
            focusSummaryAr = "حُرُوفُ الْمَدِّ (ا، و، ي) وَالتَّاءُ الْمَرْبُوطَةُ (ة) وَالْأَلِفُ الْمَقْصُورَةُ (ى) وَبِنَاءُ الْكَلِمَاتِ.",
            prerequisiteLevelIds = listOf(9),
            targetLetterChars = listOf("و", "ي"),
            targetSkillTypes = listOf(SkillType.SYLLABLE_READING, SkillType.WORD_KNOWLEDGE),
            linkedActivities = listOf(ActivityType.WORDS_CHALLENGE, ActivityType.WORD_TRAIN, ActivityType.STORY_COMPREHENSION),
            masteryThresholdPercent = 80
        )
    )

    val orthographicSpecialForms: List<OrthographicSpecialForm> = listOf(
        OrthographicSpecialForm(
            id = "orth_alif_mad",
            type = OrthographicRuleType.ALIF_MAD,
            displayGlyph = "ا",
            titleAr = "أَلِفُ الْمَدِّ (ا)",
            ruleExplanationAr = "تَأْتِي سَاكِنَةً دُونَ هَمْزَةٍ لِتُطِيلَ صَوْتَ الْفَتْحَةِ قَبْلَهَا، وَلَا تَتَّصِلُ بِمَا بَعْدَهَا.",
            exampleWord = "بَابٌ",
            audioClipId = "madd_alif_baa",
            connectsAfter = false
        ),
        OrthographicSpecialForm(
            id = "orth_hamza_isolated",
            type = OrthographicRuleType.HAMZA_ISOLATED,
            displayGlyph = "ء",
            titleAr = "الْهَمْزَةُ الْمُفْرَدَةُ (ء)",
            ruleExplanationAr = "هَمْزَةٌ مُنْفَرِدَةٌ عَلَى السَّطْرِ تَقْبَلُ الْحَرَكَاتِ وَلَا تَتَّصِلُ خَطِّيًّا بِمَا قَبْلَهَا أَوْ بَعْدَهَا.",
            exampleWord = "سَمَاءٌ",
            audioClipId = "hamzah_isolated",
            connectsAfter = false
        ),
        OrthographicSpecialForm(
            id = "orth_hamza_above_alif",
            type = OrthographicRuleType.HAMZA_ABOVE_ALIF,
            displayGlyph = "أ",
            titleAr = "الْأَلِفُ الْمَهْمُوزَةُ فَوْقًا (أَ / أُ)",
            ruleExplanationAr = "هَمْزَةُ قَطْعٍ تَقْبَلُ الْفَتْحَةَ وَالضَّمَّةَ وَالسُّكُونَ، وَلَا تَتَّصِلُ بِمَا بَعْدَهَا.",
            exampleWord = "أَسَدٌ",
            audioClipId = "letter_alif_fatha",
            connectsAfter = false
        ),
        OrthographicSpecialForm(
            id = "orth_hamza_below_alif",
            type = OrthographicRuleType.HAMZA_BELOW_ALIF,
            displayGlyph = "إ",
            titleAr = "الْأَلِفُ الْمَهْمُوزَةُ تَحْتًا (إِ)",
            ruleExplanationAr = "هَمْزَةُ قَطْعٍ مَكْسُورَةٌ تَأْتِي الْهَمْزَةُ تَحْتَهَا مَعَ الْكَسْرَةِ.",
            exampleWord = "إِبْرِيقٌ",
            audioClipId = "letter_alif_kasra",
            connectsAfter = false
        ),
        OrthographicSpecialForm(
            id = "orth_hamza_madda",
            type = OrthographicRuleType.HAMZA_MADDA,
            displayGlyph = "آ",
            titleAr = "الْأَلِفُ الْمَمْدُودَةُ (آ)",
            ruleExplanationAr = "هَمْزَةٌ مَفْتُوحَةٌ تَلِيهَا أَلِفُ مَدٍّ تُكْتَبُ بِعَلَامَةِ الْمَدِّ فَوْقَ الْأَلِفِ.",
            exampleWord = "مِرْآةٌ",
            audioClipId = "vocab_w_mirror",
            connectsAfter = false
        ),
        OrthographicSpecialForm(
            id = "orth_hamza_waw",
            type = OrthographicRuleType.HAMZA_WAW,
            displayGlyph = "ؤ",
            titleAr = "الْهَمْزَةُ عَلَى الْوَاوِ (ؤ)",
            ruleExplanationAr = "تَتَّصِلُ بِمَا قَبْلَهَا فَقَطْ وَلَا تَتَّصِلُ بِمَا بَعْدَهَا مِثْلُ الْوَاوِ.",
            exampleWord = "فُؤَادٌ",
            audioClipId = "hamzah_isolated",
            connectsAfter = false
        ),
        OrthographicSpecialForm(
            id = "orth_hamza_yaa",
            type = OrthographicRuleType.HAMZA_YAA_NABRA,
            displayGlyph = "ئ",
            titleAr = "الْهَمْزَةُ عَلَى نَبْرَةٍ (ئ)",
            ruleExplanationAr = "تَتَّصِلُ خَطِّيًّا مِنَ الْيَمِينِ وَالْيَسَارِ مِثْلَ (ذِئْبٌ) وَ(شَاطِئٌ).",
            exampleWord = "ذِئْبٌ",
            audioClipId = "vocab_w_wolf",
            connectsAfter = true
        ),
        OrthographicSpecialForm(
            id = "orth_taa_marbutah",
            type = OrthographicRuleType.TAA_MARBUTAH,
            displayGlyph = "ة / ـة",
            titleAr = "التَّاءُ الْمَرْبُوطَةُ (ة)",
            ruleExplanationAr = "تَأْتِي فِي آخِرِ الْكَلِمَةِ فَقَطْ؛ تُنْطَقُ تَاءً عِنْدَ الْوَصْلِ وَالتَّنْوِينِ وَهَاءً عِنْدَ الْوَقْفِ.",
            exampleWord = "بَطَّةٌ",
            audioClipId = "letter_baa_word_1",
            connectsAfter = false,
            wordFinalOnly = true
        ),
        OrthographicSpecialForm(
            id = "orth_alif_maqsurah",
            type = OrthographicRuleType.ALIF_MAQSURAH,
            displayGlyph = "ى / ـى",
            titleAr = "الْأَلِفُ الْمَقْصُورَةُ (ى)",
            ruleExplanationAr = "تَأْتِي فِي آخِرِ الْكَلِمَةِ فَقَطْ بِدُونِ نِقَاطٍ وَتُنْطَقُ مَدًّا بِالْأَلِفِ.",
            exampleWord = "مُسْتَشْفَى",
            audioClipId = "vocab_w_hospital",
            connectsAfter = false,
            wordFinalOnly = true
        ),
        OrthographicSpecialForm(
            id = "orth_laam_alif",
            type = OrthographicRuleType.LAAM_ALIF,
            displayGlyph = "لا",
            titleAr = "اللَّامُ أَلِفُ (لا)",
            ruleExplanationAr = "تَرْكِيبٌ خَطِّيٌّ مُتَّصِلٌ مِنَ اللَّامِ وَالْأَلِفِ، وَلَا يَتَّصِلُ مَا بَعْدَ الْأَلِفِ بِهِ.",
            exampleWord = "لَاعِبٌ",
            audioClipId = "letter_laam_fatha",
            connectsAfter = false
        ),
        OrthographicSpecialForm(
            id = "orth_sukun_rule",
            type = OrthographicRuleType.SUKUN_RULE,
            displayGlyph = "ـْ",
            titleAr = "قَاعِدَةُ السُّكُونِ (ـْ)",
            ruleExplanationAr = "الْحَرْفُ السَّاكِنُ لَا يُنْطَقُ وَحْدَهُ أَبَدًا، بَلْ يُقْرَأُ دَائِمًا مَعَ الْحَرْفِ الْمُتَحَرِّكِ قَبْلَهُ مِثْلُ: شَمْـسٌ.",
            exampleWord = "شَمْسٌ",
            audioClipId = "letter_sheen_sukun_example",
            connectsAfter = true
        )
    )

    private data class PhoneticMeta(
        val makhrajZone: String,
        val family: String,
        val isEmphatic: Boolean,
        val levelId: Int,
        val dotPlacementNote: String,
        val orthographyNote: String,
        val prerequisites: List<String>
    )

    private val phoneticMetaByChar: Map<String, PhoneticMeta> = mapOf(
        "أ" to PhoneticMeta("أَقْصَى الْحَلْقِ", "حُرُوفُ الْهَمْزِ", false, 1, "هَمْزَةٌ فَوْقَ الْأَلِفِ (أ) أَوْ تَحْتَهَا (إ) دُونَ نِقَاطٍ", "رَافِسٌ لَا يَتَّصِلُ بِمَا بَعْدَهُ؛ يَتَمَيَّزُ عَنْ أَلِفِ الْمَدِّ (ا).", emptyList()),
        "ب" to PhoneticMeta("الشَّفَتَانِ", "حُرُوفُ الشَّفَتَيْنِ", false, 2, "نُقْطَةٌ وَاحِدَةٌ تَحْتَ الطَّبَقِ", "يَتَّصِلُ مِنَ الْجَانِبَيْنِ (بـ / ـبـ / ـب).", listOf("أ")),
        "ت" to PhoneticMeta("طَرَفُ اللِّسَانِ وَأُصُولُ الثَّنَايَا", "حُرُوفٌ نِطْعِيَّةٌ مُرَقَّقَةٌ", false, 2, "نُقْطَتَانِ فَوْقَ الطَّبَقِ", "يَتَّصِلُ مِنَ الْجَانِبَيْنِ، وَيَأْتِي فِي آخِرِ بَعْضِ الْكَلِمَاتِ كَتَاءٍ مَرْبُوطَةٍ (ة).", listOf("ب")),
        "ث" to PhoneticMeta("طَرَفُ اللِّسَانِ مَعَ أَطْرَافِ الثَّنَايَا", "حُرُوفٌ لَثَوِيَّةٌ", false, 2, "ثَلَاثُ نِقَاطٍ فَوْقَ الطَّبَقِ", "يَتَّصِلُ مِنَ الْجَانِبَيْنِ، وَيُخْرَجُ فِيهِ طَرَفُ اللِّسَانِ.", listOf("ت")),
        "ج" to PhoneticMeta("وَسَطُ اللِّسَانِ", "حُرُوفٌ شَجْرِيَّةٌ", false, 3, "نُقْطَةٌ وَاحِدَةٌ تَحْتَ الرَّأْسِ أَوْ دَاخِلَ الْبَطْنِ", "يَتَّصِلُ مِنَ الْجَانِبَيْنِ مَعَ بَقَاءِ النُّقْطَةِ أَسْفَلَهُ.", listOf("ث")),
        "ح" to PhoneticMeta("وَسَطُ الْحَلْقِ", "حُرُوفُ الْحَلْقِ", false, 3, "بِدُونِ نِقَاطٍ", "يَتَّصِلُ مِنَ الْجَانِبَيْنِ وَيُشْبِهُ الْجِيمَ وَالْخَاءَ شَكْلًا بِلَا نِقَاطٍ.", listOf("ج")),
        "خ" to PhoneticMeta("أَدْنَى الْحَلْقِ", "حُرُوفُ الْحَلْقِ الْمُفَخَّمَةُ", true, 3, "نُقْطَةٌ وَاحِدَةٌ فَوْقَ الرَّأْسِ", "يَتَّصِلُ مِنَ الْجَانِبَيْنِ مَعَ نُقْطَةٍ عُلْوِيَّةٍ.", listOf("ح")),
        "د" to PhoneticMeta("طَرَفُ اللِّسَانِ", "حُرُوفٌ نِطْعِيَّةٌ مُرَقَّقَةٌ", false, 4, "بِدُونِ نِقَاطٍ", "حَرْفٌ رَافِسٌ يَتَّصِلُ بِمَا قَبْلَهُ فَقَطْ وَلَا يَتَّصِلُ بِمَا بَعْدَهُ.", listOf("خ")),
        "ذ" to PhoneticMeta("طَرَفُ اللِّسَانِ مَعَ الثَّنَايَا", "حُرُوفٌ لَثَوِيَّةٌ", false, 4, "نُقْطَةٌ وَاحِدَةٌ فَوْقَهُ", "حَرْفٌ رَافِسٌ لَا يَتَّصِلُ بِمَا بَعْدَهُ وَيُخْرَجُ فِيهِ طَرَفُ اللِّسَانِ.", listOf("د")),
        "ر" to PhoneticMeta("طَرَفُ اللِّسَانِ", "حُرُوفٌ ذَلْقِيَّةٌ", false, 4, "بِدُونِ نِقَاطٍ", "حَرْفٌ رَافِسٌ يَتَّصِلُ بِمَا قَبْلَهُ فَقَطْ وَلَا يَتَّصِلُ بِمَا بَعْدَهُ.", listOf("ذ")),
        "ز" to PhoneticMeta("طَرَفُ اللِّسَانِ وَالصَّفِيرُ", "حُرُوفُ الصَّفِيرِ", false, 4, "نُقْطَةٌ وَاحِدَةٌ فَوْقَهُ", "حَرْفٌ رَافِسٌ يَتَّصِلُ بِمَا قَبْلَهُ فَقَطْ.", listOf("ر")),
        "س" to PhoneticMeta("طَرَفُ اللِّسَانِ وَالصَّفِيرُ", "حُرُوفُ الصَّفِيرِ الْمُرَقَّقَةُ", false, 5, "بِدُونِ نِقَاطٍ وَثَلَاثُ أَسْنَانٍ", "يَتَّصِلُ مِنَ الْجَانِبَيْنِ وَيَفْقِدُ الْكَأْسَ فِي أَوَّلِ وَوَسَطِ الْكَلِمَةِ.", listOf("ز")),
        "ش" to PhoneticMeta("وَسَطُ اللِّسَانِ", "حُرُوفٌ شَجْرِيَّةٌ", false, 5, "ثَلَاثُ نِقَاطٍ فَوْقَ الْأَسْنَانِ", "يَتَّصِلُ مِنَ الْجَانِبَيْنِ مَعَ ثَلَاثِ نِقَاطٍ عُلْوِيَّةٍ.", listOf("س")),
        "ص" to PhoneticMeta("طَرَفُ اللِّسَانِ وَالصَّفِيرُ", "حُرُوفُ الِاسْتِعْلَاءِ وَالصَّفِيرِ", true, 5, "بِدُونِ نِقَاطٍ", "يَتَّصِلُ مِنَ الْجَانِبَيْنِ، وَتَبْقَى سِنُّهُ الصَّغِيرَةُ بَعْدَ الْقُبَّةِ.", listOf("ش")),
        "ض" to PhoneticMeta("حَافَّةُ اللِّسَانِ", "حُرُوفُ الِاسْتِعْلَاءِ", true, 6, "نُقْطَةٌ وَاحِدَةٌ فَوْقَ الْقُبَّةِ", "حَرْفٌ مُفَخَّمٌ قَوِيٌّ يَتَّصِلُ مِنَ الْجَانِبَيْنِ.", listOf("ص")),
        "ط" to PhoneticMeta("طَرَفُ اللِّسَانِ", "حُرُوفُ الِاسْتِعْلَاءِ", true, 6, "بِدُونِ نِقَاطٍ مَعَ عَصَا عَمُودِيَّةٍ", "يَحْتَفِظُ بِشَكْلِهِ الْأَسَاسِيِّ فِي جَمِيعِ الْمَوَاضِعِ وَيَتَّصِلُ مِنَ الْجَانِبَيْنِ.", listOf("ض")),
        "ظ" to PhoneticMeta("طَرَفُ اللِّسَانِ مَعَ الثَّنَايَا", "حُرُوفٌ لَثَوِيَّةٌ مُفَخَّمَةٌ", true, 6, "نُقْطَةٌ وَاحِدَةٌ فَوْقَ الْقُبَّةِ", "يَتَّصِلُ مِنَ الْجَانِبَيْنِ وَيُخْرَجُ فِيهِ طَرَفُ اللِّسَانِ مَعَ التَّفْخِيمِ.", listOf("ط")),
        "ع" to PhoneticMeta("وَسَطُ الْحَلْقِ", "حُرُوفُ الْحَلْقِ", false, 6, "بِدُونِ نِقَاطٍ", "يَتَحَوَّلُ رَأْسُهُ فِي الْوَسَطِ وَالْآخِرِ إِلَى عُقْدَةٍ صَغِيرَةٍ مُتَّصِلَةٍ (ـعـ / ـع).", listOf("ظ")),
        "غ" to PhoneticMeta("أَدْنَى الْحَلْقِ", "حُرُوفُ الْحَلْقِ الْمُفَخَّمَةُ", true, 7, "نُقْطَةٌ وَاحِدَةٌ فَوْقَ الرَّأْسِ", "مِثْلُ الْعَيْنِ فِي رَسْمِهِ الْمُتَّصِلِ مَعَ نُقْطَةٍ فَوْقَهُ (غـ / ـغـ / ـغ).", listOf("ع")),
        "ف" to PhoneticMeta("الشَّفَةُ السُّفْلَى وَالثَّنَايَا الْعُلْيَا", "حُرُوفُ الشَّفَتَيْنِ", false, 7, "نُقْطَةٌ وَاحِدَةٌ فَوْقَ الرَّأْسِ", "يَتَّصِلُ مِنَ الْجَانِبَيْنِ بِحَلْقَةٍ عَلَى السَّطْرِ وَطَبَقٍ عَرِيضٍ فِي الْآخِرِ.", listOf("غ")),
        "ق" to PhoneticMeta("أَقْصَى اللِّسَانِ", "حُرُوفُ اللِّسَانِ الْمُفَخَّمَةُ", true, 7, "نُقْطَتَانِ فَوْقَ الرَّأْسِ", "يَتَّصِلُ فِي الْوَسَطِ عَلَى السَّطْرِ كَالْفَاءِ، لَكِنَّ كَأْسَهُ أَعْمَقُ فِي الْآخِرِ.", listOf("ف")),
        "ك" to PhoneticMeta("أَقْصَى اللِّسَانِ", "حُرُوفٌ لَهَوِيَّةٌ مُرَقَّقَةٌ", false, 8, "بِدُونِ نِقَاطٍ؛ بِدَاخِلِهِ كَافٌ صَغِيرَةٌ مُنْفَرِدًا", "يَتَغَيَّرُ شَكْلُهُ إِلَى خَطٍّ مَائِلٍ مُتَّصِلٍ فِي أَوَّلِ وَوَسَطِ الْكَلِمَةِ (كـ / ـكـ).", listOf("ق")),
        "ل" to PhoneticMeta("أَدْنَى حَافَّةِ اللِّسَانِ", "حُرُوفٌ ذَلْقِيَّةٌ", false, 8, "بِدُونِ نِقَاطٍ", "يَتَّصِلُ مِنَ الْجَانِبَيْنِ وَيُكَوِّنُ مَعَ الْأَلِفِ تَرْكِيبَ (لا).", listOf("ك")),
        "م" to PhoneticMeta("الشَّفَتَانِ", "حُرُوفُ الشَّفَتَيْنِ", false, 8, "بِدُونِ نِقَاطٍ", "حَلْقَةٌ مُغْلَقَةٌ مُتَّصِلَةٌ مِنَ الْجَانِبَيْنِ وَذَيْلٌ نَازِلٌ فِي آخِرِ الْكَلِمَةِ.", listOf("ل")),
        "ن" to PhoneticMeta("طَرَفُ اللِّسَانِ وَالْخَيْشُومُ", "حُرُوفٌ ذَلْقِيَّةٌ", false, 9, "نُقْطَةٌ وَاحِدَةٌ فَوْقَ الْكَأْسِ", "يُشْبِهُ عَائِلَةَ الْبَاءِ فِي أَوَّلِ وَوَسَطِ الْكَلِمَةِ، لَكِنَّ كَأْسَهُ أَعْمَقُ فِي الْآخِرِ.", listOf("م")),
        "هـ" to PhoneticMeta("أَقْصَى الْحَلْقِ", "حُرُوفُ الْحَلْقِ", false, 9, "بِدُونِ نِقَاطٍ", "تَتَعَدَّدُ أَشْكَالُهُ الْمُتَّصِلَةُ: قُبَّةٌ فِي الْأَوَّلِ (هـ) وَفَرَاشَةٌ فِي الْوَسَطِ (ـهـ) وَقُبَّةٌ صَغِيرَةٌ فِي الْآخِرِ (ـه).", listOf("ن")),
        "و" to PhoneticMeta("الشَّفَتَانِ", "حُرُوفُ الشَّفَتَيْنِ وَالْمَدِّ", false, 10, "بِدُونِ نِقَاطٍ", "حَرْفٌ رَافِسٌ لَا يَتَّصِلُ بِمَا بَعْدَهُ، وَيَعْمَلُ حَرْفَ مَدٍّ لِلضَّمَّةِ أَوْ حَرْفَ لِينٍ.", listOf("هـ")),
        "ي" to PhoneticMeta("وَسَطُ اللِّسَانِ", "حُرُوفُ الشَّجْرِيَّةِ وَالْمَدِّ", false, 10, "نُقْطَتَانِ تَحْتَ الْحَرْفِ", "يَتَّصِلُ مِنَ الْجَانِبَيْنِ، وَيَعْمَلُ حَرْفَ مَدٍّ لِلْكَسْرَةِ، وَتُفْرَقُ عَنْهُ الْأَلِفُ الْمَقْصُورَةُ (ى) بِخُلُوِّهَا مِنَ النِّقَاطِ.", listOf("و"))
    )

    val letterProfiles: List<ArabicLetterProfile> = ArabicCurriculum.letters.map { item ->
        val hwSpec = ArabicHandwritingCatalog.getSpec(item.char)
        val meta = phoneticMetaByChar.getValue(item.char)
        val sukunExample = item.harakat.getOrNull(3)?.example ?: ""
        ArabicLetterProfile(
            letterChar = item.char,
            name = item.name,
            isolated = item.shapes.isolated,
            initial = item.shapes.initial,
            medial = item.shapes.medial,
            finalForm = item.shapes.final,
            connectsAfter = hwSpec.connectsAfter,
            makhrajZone = meta.makhrajZone,
            phoneticFamily = meta.family,
            isEmphatic = meta.isEmphatic,
            dotCount = hwSpec.expectedDotCount,
            dotPlacementNote = meta.dotPlacementNote,
            sukunRuleNote = "يُنْطَقُ مَسْبُوقًا بِحَرْفٍ مُتَحَرِّكٍ: $sukunExample",
            orthographyNote = meta.orthographyNote,
            curriculumLevelId = meta.levelId,
            similarChars = hwSpec.similarGroupChars,
            prerequisiteChars = meta.prerequisites,
            sukunPairedOnly = true
        )
    }

    private val levelById: Map<Int, CurriculumLevel> = levels.associateBy { it.id }
    private val profileByChar: Map<String, ArabicLetterProfile> = letterProfiles.associateBy { it.letterChar }

    fun getLevel(levelId: Int): CurriculumLevel? = levelById[levelId]

    fun getLetterProfile(char: String): ArabicLetterProfile? = profileByChar[char]

    fun wordsForCategory(category: VocabularyCategory): List<VocabularyEntry> =
        ArabicVocabularyCatalog.wordsForCategory(category)

    fun wordsForLetter(letterChar: String): List<VocabularyEntry> =
        ArabicVocabularyCatalog.wordsForLetter(letterChar)

    fun wordsForLevel(levelId: Int): List<VocabularyEntry> =
        ArabicVocabularyCatalog.wordsForLevel(levelId)

    fun auditSummary(context: Context): CurriculumAuditSummary {
        val all = ArabicVocabularyCatalog.allWords
        val verifiedCount = all.count { it.hasVerifiedVisualAsset }
        return CurriculumAuditSummary(
            levelCount = levels.size,
            letterCount = letterProfiles.size,
            totalWords = all.size,
            verifiedArtworkWords = verifiedCount,
            unillustratedWords = all.size - verifiedCount,
            categoryCounts = VocabularyCategory.values().associateWith { cat ->
                ArabicVocabularyCatalog.wordsForCategory(cat).size
            },
            missingStudioAudioClips = AudioCatalog.getAssetInventory(context).missingSpeechClips
        )
    }
}
