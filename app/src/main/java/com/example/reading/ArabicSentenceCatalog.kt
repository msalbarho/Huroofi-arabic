package com.example.reading

import com.example.data.curriculum.ArabicVocabularyCatalog
import com.example.ui.components.HuroofiArtworkRegistry

/**
 * Fully vocalized, graded Arabic reading sentence bank for Reading Castle Room 5 (Sentences)
 * and adaptive sentence challenges across games.
 * Contains 108 unique kid-friendly sentences across Levels 1, 2, and 3.
 */
object ArabicSentenceCatalog {

    private data class SeedSentence(
        val id: String,
        val text: String,
        val level: Int,
        val vocabIds: List<String>,
        val prereqLetters: List<String>,
        val visualWord: String? = null,
        val sceneKind: CartoonSceneKind? = null,
        val questionAr: String? = null,
        val optionsAr: List<String> = emptyList(),
        val correctIndex: Int = 0
    )

    private val rawSentences: List<SeedSentence> = listOf(
        // ==================== LEVEL 1 (36 short 2-word sentences) ====================
        SeedSentence("s_001", "أَسَدٌ قَوِيٌّ", 1, listOf("1", "w_strong"), listOf("أ", "ق"), "أَسَدٌ", CartoonSceneKind.LION_IN_FOREST, "مَا صِفَةُ الْأَسَدِ؟", listOf("قَوِيٌّ", "صَغِيرٌ", "أَزْرَقُ"), 0),
        SeedSentence("s_002", "أَرْنَبٌ سَرِيعٌ", 1, listOf("w_rabbit", "w_fast"), listOf("أ", "س"), "أَرْنَبٌ", null, "كَيْفَ يَجْرِي الْأَرْنَبُ؟", listOf("بَطِيئًا", "سَرِيعًا", "كَسُولًا"), 1),
        SeedSentence("s_003", "بَطَّةٌ تَسْبَحُ", 1, listOf("w_duck", "w_swim"), listOf("ب", "س"), "بَطَّةٌ", CartoonSceneKind.DUCK_SWIMMING_LAKE, "مَاذَا تَفْعَلُ الْبَطَّةُ؟", listOf("تَنَامُ", "تَكْتُبُ", "تَسْبَحُ"), 2),
        SeedSentence("s_004", "قِطَّةٌ نَظِيفَةٌ", 1, listOf("w_cat", "w_clean"), listOf("ق", "ن"), "قِطَّةٌ", CartoonSceneKind.CAT_ON_CHAIR),
        SeedSentence("s_005", "كَلْبٌ لَطِيفٌ", 1, listOf("w_dog", "w_kind"), listOf("ك", "ل"), "كَلْبٌ", CartoonSceneKind.DOG_NEXT_TO_HOUSE),
        SeedSentence("s_006", "جَمَلٌ صَبُورٌ", 1, listOf("w_camel"), listOf("ج", "ص"), "جَمَلٌ"),
        SeedSentence("s_007", "حِصَانٌ سَرِيعٌ", 1, listOf("w_horse", "w_fast"), listOf("ح", "س"), "حِصَانٌ"),
        SeedSentence("s_008", "فِيلٌ كَبِيرٌ", 1, listOf("w_elephant", "w_big"), listOf("ف", "ك"), "فِيلٌ"),
        SeedSentence("s_009", "نَمْلَةٌ صَغِيرَةٌ", 1, listOf("w_ant", "w_small"), listOf("ن", "ص"), "نَمْلَةٌ"),
        SeedSentence("s_010", "شَمْسٌ مُشْرِقَةٌ", 1, listOf("w_sun"), listOf("ش", "م"), "شَمْسٌ", CartoonSceneKind.SUN_OVER_HOUSE),
        SeedSentence("s_011", "قَمَرٌ مُنِيرٌ", 1, listOf("w_moon"), listOf("ق", "م"), "قَمَرٌ", CartoonSceneKind.MOON_IN_NIGHT_SKY),
        SeedSentence("s_012", "بَيْتٌ جَمِيلٌ", 1, listOf("w_house", "w_beautiful"), listOf("ب", "ج"), "بَيْتٌ"),
        SeedSentence("s_013", "بَابٌ كَبِيرٌ", 1, listOf("w_door", "w_big"), listOf("ب", "ك"), "بَابٌ"),
        SeedSentence("s_014", "كِتَابٌ جَدِيدٌ", 1, listOf("w_book", "w_new"), listOf("ك", "ج"), "كِتَابٌ", CartoonSceneKind.BOY_READING_BOOK),
        SeedSentence("s_015", "قَلَمٌ أَزْرَقُ", 1, listOf("w_pen", "w_blue"), listOf("ق", "أ"), "قَلَمٌ"),
        SeedSentence("s_016", "وَرْدَةٌ حَمْرَاءُ", 1, listOf("w_rose", "w_red"), listOf("و", "ح"), "وَرْدَةٌ", CartoonSceneKind.GIRL_WATERING_ROSE),
        SeedSentence("s_017", "مَوْزٌ أَصْفَرُ", 1, listOf("w_banana", "w_yellow"), listOf("م", "ص"), "مَوْزٌ", CartoonSceneKind.YELLOW_BANANA_IN_BASKET),
        SeedSentence("s_018", "تُفَّاحٌ أَحْمَرُ", 1, listOf("w_apple", "w_red"), listOf("ت", "أ"), "تُفَّاحَةٌ", CartoonSceneKind.RED_APPLE_ON_TABLE),
        SeedSentence("s_019", "عُشْبٌ أَخْضَرُ", 1, listOf("w_grass", "w_green"), listOf("ع", "خ"), "عُشْبٌ"),
        SeedSentence("s_020", "سَمَكَةٌ صَغِيرَةٌ", 1, listOf("w_fish", "w_small"), listOf("س", "ص"), "سَمَكَةٌ", CartoonSceneKind.FISH_IN_SEA),
        SeedSentence("s_021", "طِفْلٌ سَعِيدٌ", 1, listOf("w_baby", "w_happy"), listOf("ط", "س"), null, CartoonSceneKind.BOY_PLAYING_BALL),
        SeedSentence("s_022", "وَلَدٌ ذَكِيٌّ", 1, listOf("w_boy", "w_smart"), listOf("و", "ذ")),
        SeedSentence("s_023", "بِنْتٌ لَطِيفَةٌ", 1, listOf("w_girl", "w_kind"), listOf("ب", "ل")),
        SeedSentence("s_024", "أَبٌ حَنُونٌ", 1, listOf("w_father"), listOf("أ", "ح")),
        SeedSentence("s_025", "أُمٌّ طَيِّبَةٌ", 1, listOf("w_mother"), listOf("أ", "ط")),
        SeedSentence("s_026", "حَلِيبٌ طَازَجٌ", 1, listOf("w_milk"), listOf("ح", "ط"), "حَلِيبٌ"),
        SeedSentence("s_027", "عَسَلٌ لَذِيذٌ", 1, listOf("w_honey"), listOf("ع", "ل"), "عَسَلٌ"),
        SeedSentence("s_028", "خُبْزٌ دَافِئٌ", 1, listOf("w_bread"), listOf("خ", "د"), "خُبْزٌ"),
        SeedSentence("s_029", "قِطَارٌ طَوِيلٌ", 1, listOf("w_train", "w_tall"), listOf("ق", "ط"), "قِطَارٌ"),
        SeedSentence("s_030", "سَيَّارَةٌ حَمْرَاءُ", 1, listOf("w_car", "w_red"), listOf("س", "ح"), "سَيَّارَةٌ", CartoonSceneKind.CAR_ON_ROAD),
        SeedSentence("s_031", "طَيَّارَةٌ بَيْضَاءُ", 1, listOf("w_airplane", "w_white"), listOf("ط", "ب"), "طَيَّارَةٌ"),
        SeedSentence("s_032", "نَجْمَةٌ ذَهَبِيَّةٌ", 1, listOf("w_star", "w_golden"), listOf("ن", "ذ"), "نَجْمَةٌ"),
        SeedSentence("s_033", "سَحَابٌ أَبْيَضُ", 1, listOf("w_cloud", "w_white"), listOf("س", "ب"), "غَيْمَةٌ"),
        SeedSentence("s_034", "ثَلْجٌ بَارِدٌ", 1, listOf("w_snow"), listOf("ث", "ب"), "ثَلْجٌ"),
        SeedSentence("s_035", "مَطَرٌ نَافِعٌ", 1, listOf("w_rain"), listOf("م", "ن")),
        SeedSentence("s_036", "دَرْسٌ سَهْلٌ", 1, listOf("w_lesson"), listOf("د", "س")),

        // ==================== LEVEL 2 (36 short 3-word action & descriptive sentences) ====================
        SeedSentence("s_037", "يَقْرَأُ الْوَلَدُ كِتَابًا", 2, listOf("w_read", "w_boy", "w_book"), listOf("ي", "ك"), "كِتَابٌ", CartoonSceneKind.BOY_READING_BOOK, "مَاذَا يَقْرَأُ الْوَلَدُ؟", listOf("كِتَابًا", "كُرَةً", "قَلَمًا"), 0),
        SeedSentence("s_038", "تَشْرَبُ الْبِنْتُ مَاءً", 2, listOf("w_drink", "w_girl", "w_water"), listOf("ت", "م"), null, CartoonSceneKind.GIRL_DRINKING_WATER, "مَاذَا تَشْرَبُ الْبِنْتُ؟", listOf("خُبْزًا", "مَاءً", "تُفَّاحًا"), 1),
        SeedSentence("s_039", "يَلْعَبُ الطِّفْلُ بِالْكُرَةِ", 2, listOf("w_play", "w_baby", "w_ball"), listOf("ي", "ك"), "كُرَةٌ", CartoonSceneKind.BOY_PLAYING_BALL, "بِمَاذَا يَلْعَبُ الطِّفْلُ؟", listOf("بِالْقَلَمِ", "بِالسَّاعَةِ", "بِالْكُرَةِ"), 2),
        SeedSentence("s_040", "تَسْقِي الْبِنْتُ وَرْدَةً", 2, listOf("w_girl", "w_rose"), listOf("س", "و"), "وَرْدَةٌ", CartoonSceneKind.GIRL_WATERING_ROSE, "مَاذَا تَسْقِي الْبِنْتُ؟", listOf("وَرْدَةً", "كُرْسِيًّا", "قِطَارًا"), 0),
        SeedSentence("s_041", "الْقِطَّةُ فَوْقَ الْكُرْسِيِّ", 2, listOf("w_cat", "w_chair"), listOf("ق", "ك"), "قِطَّةٌ", CartoonSceneKind.CAT_ON_CHAIR, "أَيْنَ الْقِطَّةُ؟", listOf("تَحْتَ الْكُرْسِيِّ", "فَوْقَ الْكُرْسِيِّ", "فِي الْبَحْرِ"), 1),
        SeedSentence("s_042", "الْقِطَّةُ تَحْتَ الْكُرْسِيِّ", 2, listOf("w_cat", "w_chair"), listOf("ق", "ت"), "قِطَّةٌ", CartoonSceneKind.CAT_UNDER_CHAIR, "أَيْنَ تَجْلِسُ الْقِطَّةُ؟", listOf("فَوْقَ الْكُرْسِيِّ", "عَلَى الشَّجَرَةِ", "تَحْتَ الْكُرْسِيِّ"), 2),
        SeedSentence("s_043", "التُّفَّاحَةُ عَلَى الطَّاوِلَةِ", 2, listOf("w_apple", "w_table"), listOf("ت", "ط"), "تُفَّاحَةٌ", CartoonSceneKind.RED_APPLE_ON_TABLE, "أَيْنَ التُّفَّاحَةُ الْحَمْرَاءُ؟", listOf("عَلَى الطَّاوِلَةِ", "فِي السَّمَاءِ", "فِي الْبَحْرِ"), 0),
        SeedSentence("s_044", "الْمَوْزُ فِي السَّلَّةِ", 2, listOf("w_banana"), listOf("م", "س"), "مَوْزٌ", CartoonSceneKind.YELLOW_BANANA_IN_BASKET, "مَا لَوْنُ الْمَوْزِ؟", listOf("أَزْرَقُ", "أَصْفَرُ", "بَنَفْسَجِيٌّ"), 1),
        SeedSentence("s_045", "السَّمَكَةُ فِي الْبَحْرِ", 2, listOf("w_fish", "w_sea"), listOf("س", "ب"), "سَمَكَةٌ", CartoonSceneKind.FISH_IN_SEA, "أَيْنَ تَسْبَحُ السَّمَكَةُ؟", listOf("عَلَى الطَّاوِلَةِ", "فَوْقَ الشَّجَرَةِ", "فِي الْبَحْرِ"), 2),
        SeedSentence("s_046", "الْأَسَدُ فِي الْغَابَةِ", 2, listOf("1", "w_forest"), listOf("أ", "غ"), "أَسَدٌ", CartoonSceneKind.LION_IN_FOREST, "أَيْنَ يَعِيشُ الْأَسَدُ؟", listOf("فِي الْغَابَةِ", "فِي الْكُوبِ", "فِي الْحَقِيبَةِ"), 0),
        SeedSentence("s_047", "يَكْتُبُ التِّلْمِيذُ بِالْقَلَمِ", 2, listOf("w_write", "w_student", "w_pen"), listOf("ك", "ق"), "قَلَمٌ"),
        SeedSentence("s_048", "يَرْسُمُ أَحْمَدُ شَمْسًا", 2, listOf("w_draw", "w_sun"), listOf("ر", "ش"), "شَمْسٌ"),
        SeedSentence("s_049", "يَجْرِي الْأَرْنَبُ فِي الْحَدِيقَةِ", 2, listOf("w_run", "w_rabbit", "w_garden"), listOf("ر", "ح"), "أَرْنَبٌ"),
        SeedSentence("s_050", "يَقْفِزُ الضِّفْدَعُ فَوْقَ الْعُشْبِ", 2, listOf("w_jump", "w_frog", "w_grass"), listOf("ض", "ع"), "ضِفْدَعٌ"),
        SeedSentence("s_051", "تَطِيرُ الْفَرَاشَةُ بَيْنَ الْأَزْهَارِ", 2, listOf("w_butterfly", "w_flower"), listOf("ف", "ز"), "فَرَاشَةٌ"),
        SeedSentence("s_052", "تَصْنَعُ النَّحْلَةُ عَسَلًا", 2, listOf("w_bee", "w_honey"), listOf("ن", "ع"), "نَحْلَةٌ"),
        SeedSentence("s_053", "يَأْكُلُ الدُّبُّ عَسَلًا", 2, listOf("w_eat", "w_bear", "w_honey"), listOf("د", "ع"), "دُبٌّ"),
        SeedSentence("s_054", "يَأْكُلُ الْأَرْنَبُ جَزَرًا", 2, listOf("w_eat", "w_rabbit", "w_carrot"), listOf("أ", "ج"), "جَزَرٌ"),
        SeedSentence("s_055", "يَشْرَبُ الْقِطُّ حَلِيبًا", 2, listOf("w_drink", "w_cat", "w_milk"), listOf("ق", "ح"), "حَلِيبٌ"),
        SeedSentence("s_056", "يَلْبَسُ الْوَلَدُ قَمِيصًا", 2, listOf("w_boy", "w_shirt"), listOf("ل", "ق"), "قَمِيصٌ"),
        SeedSentence("s_057", "يَفْتَحُ أَبِي الْبَابَ", 2, listOf("w_open", "w_father", "w_door"), listOf("ف", "ب"), "بَابٌ"),
        SeedSentence("s_058", "يَغْسِلُ الطِّفْلُ يَدَهُ", 2, listOf("w_wash", "w_baby", "w_hand"), listOf("غ", "ي"), "يَدٌ"),
        SeedSentence("s_059", "يَبْتَسِمُ الصَّدِيقُ اللَّطِيفُ", 2, listOf("w_smile", "w_friend", "w_kind"), listOf("ب", "ص")),
        SeedSentence("s_060", "يَسْمَعُ السَّامِعُ الصَّوْتَ", 2, listOf("w_listen"), listOf("س", "ص")),
        SeedSentence("s_061", "يُسَاعِدُ أَخِي أُمِّي", 2, listOf("w_help", "w_brother", "w_mother"), listOf("س", "أ")),
        SeedSentence("s_062", "يَتَعَلَّمُ الطِّفْلُ حُرُوفًا", 2, listOf("w_learn", "w_baby", "w_alphabet"), listOf("ع", "ح")),
        SeedSentence("s_063", "تُغَنِّي الطُّيُورُ صَبَاحًا", 2, listOf("w_sing", "w_morning"), listOf("غ", "ص"), "عُصْفُورٌ"),
        SeedSentence("s_064", "الْبَطَّةُ تَمْشِي بِهُدُوءٍ", 2, listOf("w_duck"), listOf("ب", "هـ"), "بَطَّةٌ", CartoonSceneKind.DUCK_SWIMMING_LAKE),
        SeedSentence("s_065", "الْخَرُوفُ يَأْكُلُ الْعُشْبَ", 2, listOf("w_sheep", "w_eat", "w_grass"), listOf("خ", "ع"), "خَرُوفٌ"),
        SeedSentence("s_066", "الْجَمَلُ يَمْشِي فِي الصَّحْرَاءِ", 2, listOf("w_camel", "w_desert"), listOf("ج", "ص"), "جَمَلٌ"),
        SeedSentence("s_067", "الْفِيلُ يَشْرَبُ الْمَاءَ", 2, listOf("w_elephant", "w_drink", "w_water"), listOf("ف", "م"), "فِيلٌ"),
        SeedSentence("s_068", "الزَّرَافَةُ تَأْكُلُ الْوَرَقَ", 2, listOf("w_giraffe", "w_eat", "w_leaf"), listOf("ز", "و"), "زَرَافَةٌ"),
        SeedSentence("s_069", "الْقَمَرُ يَظْهَرُ لَيْلًا", 2, listOf("w_moon", "w_night"), listOf("ق", "ل"), "قَمَرٌ", CartoonSceneKind.MOON_IN_NIGHT_SKY),
        SeedSentence("s_070", "الشَّمْسُ تُنِيرُ النَّهَارَ", 2, listOf("w_sun", "w_day"), listOf("ش", "ن"), "شَمْسٌ", CartoonSceneKind.SUN_OVER_HOUSE),
        SeedSentence("s_071", "السَّيَّارَةُ تَسِيرُ عَلَى الطَّرِيقِ", 2, listOf("w_car", "w_road"), listOf("س", "ط"), "سَيَّارَةٌ", CartoonSceneKind.CAR_ON_ROAD),
        SeedSentence("s_072", "الْكَلْبُ بِجَانِبِ الْبَيْتِ", 2, listOf("w_dog", "w_house"), listOf("ك", "ب"), "كَلْبٌ", CartoonSceneKind.DOG_NEXT_TO_HOUSE),

        // ==================== LEVEL 3 (36 richer sentences with meaning & reasoning) ====================
        SeedSentence("s_073", "ثَلَاثَةُ عَصَافِيرَ فَوْقَ الشَّجَرَةِ", 3, listOf("w_three", "w_sparrow", "w_tree"), listOf("ث", "ع", "ش"), "عُصْفُورٌ", CartoonSceneKind.THREE_BIRDS_ON_TREE, "كَمْ عُصْفُورًا فَوْقَ الشَّجَرَةِ؟", listOf("وَاحِدٌ", "ثَلَاثَةٌ", "خَمْسَةٌ"), 1),
        SeedSentence("s_074", "قِطَّتَانِ تَلْعَبَانِ فِي الْحَدِيقَةِ", 3, listOf("w_two", "w_cat", "w_garden"), listOf("ق", "ح"), "قِطَّةٌ", CartoonSceneKind.TWO_CATS_IN_GARDEN, "كَمْ قِطَّةً فِي الْحَدِيقَةِ؟", listOf("أَرْبَعٌ", "وَاحِدَةٌ", "اثْنَتَانِ"), 2),
        SeedSentence("s_075", "تَقِفُ الْحَافِلَةُ أَمَامَ الْمَدْرَسَةِ", 3, listOf("w_bus", "w_school"), listOf("ح", "م"), "مَدْرَسَةٌ", CartoonSceneKind.BUS_AT_SCHOOL, "أَيْنَ تَقِفُ الْحَافِلَةُ؟", listOf("أَمَامَ الْمَدْرَسَةِ", "فِي الْبَحْرِ", "دَاخِلَ الْمَطْبَخِ"), 0),
        SeedSentence("s_076", "يَضَعُ الطِّفْلُ الْكِتَابَ فِي الْحَقِيبَةِ", 3, listOf("w_baby", "w_book", "w_bag"), listOf("ط", "ك", "ح"), "حَقِيبَةٌ", null, "أَيْنَ وَضَعَ الطِّفْلُ الْكِتَابَ؟", listOf("تَحْتَ السَّرِيرِ", "فِي الْحَقِيبَةِ", "فِي السَّيَّارَةِ"), 1),
        SeedSentence("s_077", "يَسْتَيْقِظُ سَامِي مُبَكِّرًا وَيَذْهَبُ لِلْمَدْرَسَةِ", 3, listOf("w_wake", "w_school"), listOf("س", "م"), "مَدْرَسَةٌ", CartoonSceneKind.EVENT_WAKE_AND_SCHOOL, "مَاذَا يَفْعَلُ سَامِي بَعْدَ الِاسْتِيقَاظِ؟", listOf("يَنَامُ فَوْرًا", "يَصْطَادُ السَّمَكَ", "يَذْهَبُ لِلْمَدْرَسَةِ"), 2),
        SeedSentence("s_078", "نَزْرَعُ الْبُذُورَ ثُمَّ تَنْمُو الزَّهْرَةُ", 3, listOf("w_seeds", "w_flower"), listOf("ز", "ب"), "بُذُورٌ", CartoonSceneKind.EVENT_PLANT_AND_FLOWER, "مَاذَا نَزْرَعُ أَوَّلًا؟", listOf("الْبُذُورَ", "الْأَحْجَارَ", "الْأَقْلَامَ"), 0),
        SeedSentence("s_079", "ذَهَبَتْ سَلْمَى إِلَى الْمَكْتَبَةِ لِتَقْرَأَ", 3, listOf("w_library", "w_read"), listOf("ذ", "م", "ق"), "مَكْتَبَةٌ", null, "لِمَاذَا ذَهَبَتْ سَلْمَى إِلَى الْمَكْتَبَةِ؟", listOf("لِتَسْبَحَ", "لِتَقْرَأَ", "لِتَنَامَ"), 1),
        SeedSentence("s_080", "اشْتَرَى أَبِي فَوَاكِهَ مِنَ السُّوقِ", 3, listOf("w_father", "w_market"), listOf("ش", "أ", "س"), "سُوقٌ", null, "مِنْ أَيْنَ اشْتَرَى الْأَبُ الْفَوَاكِهَ؟", listOf("مِنَ الْبَحْرِ", "مِنَ الْغَابَةِ", "مِنَ السُّوقِ"), 2),
        SeedSentence("s_081", "تَشْرُقُ الشَّمْسُ الصَّافِيَةُ فَوْقَ الْبَيْتِ", 3, listOf("w_sun", "w_house"), listOf("ش", "ف", "ب"), "بَيْتٌ", CartoonSceneKind.SUN_OVER_HOUSE, "أَيْنَ تَشْرُقُ الشَّمْسُ؟", listOf("فَوْقَ الْبَيْتِ", "تَحْتَ الطَّاوِلَةِ", "فِي الصُّنْدُوقِ"), 0),
        SeedSentence("s_082", "يُحِبُّ الصَّدِيقُ مُسَاعَدَةَ أَصْحَابِهِ دَائِمًا", 3, listOf("w_friend", "w_help"), listOf("ح", "ص"), null, null, "مَاذَا يُحِبُّ الصَّدِيقُ؟", listOf("إِضَاعَةَ الْكُتُبِ", "مُسَاعَدَةَ أَصْحَابِهِ", "إِغْلَاقَ النُّورِ"), 1),
        SeedSentence("s_083", "رَكِبَتِ الْأُسْرَةُ الْقِطَارَ فِي الصَّبَاحِ", 3, listOf("w_family", "w_train", "w_morning"), listOf("ر", "ق", "ص"), "قِطَارٌ"),
        SeedSentence("s_084", "تَزْهُو الْحَدِيقَةُ بِالْوَرْدِ الْأَحْمَرِ وَالْأَصْفَرِ", 3, listOf("w_garden", "w_rose", "w_red", "w_yellow"), listOf("ز", "ح", "و"), "وَرْدَةٌ"),
        SeedSentence("s_085", "يَعُدُّ الطِّفْلُ التُّفَّاحَاتِ: وَاحِدٌ اثْنَانِ ثَلَاثَةٌ", 3, listOf("w_count", "w_baby", "w_apple", "w_one", "w_two", "w_three"), listOf("ع", "ت"), "تُفَّاحَةٌ"),
        SeedSentence("s_086", "حَمَلَتِ النَّمْلَةُ النَّشِيطَةُ حَبَّةَ قَمْحٍ", 3, listOf("w_ant"), listOf("ح", "ن"), "نَمْلَةٌ"),
        SeedSentence("s_087", "بَنَى الْعُصْفُورُ عُشًّا فَوْقَ الشَّجَرَةِ", 3, listOf("w_sparrow", "w_nest", "w_tree"), listOf("ب", "ع", "ش"), "شَجَرَةٌ"),
        SeedSentence("s_088", "سَبَحَتِ الْبَطَّةُ الصَّغِيرَةُ فِي الْبُحَيْرَةِ", 3, listOf("w_swim", "w_duck", "w_small", "w_lake"), listOf("س", "ب"), "بَطَّةٌ", CartoonSceneKind.DUCK_SWIMMING_LAKE),
        SeedSentence("s_089", "تَطِيرُ الطَّائِرَةُ الْعَالِيَةُ فَوْقَ الْغُيُومِ", 3, listOf("w_airplane", "w_cloud"), listOf("ط", "غ"), "طَيَّارَةٌ"),
        SeedSentence("s_090", "أَكَلَ الْوَلَدُ تُفَّاحَةً حَمْرَاءَ وَمَوْزَةً", 3, listOf("w_eat", "w_boy", "w_apple", "w_red", "w_banana"), listOf("أ", "ت", "م"), "تُفَّاحَةٌ"),
        SeedSentence("s_091", "فَتَحَتْ أُمِّي النَّافِذَةَ لِيَدْخُلَ النَّسِيمُ", 3, listOf("w_open", "w_mother", "w_window", "w_breeze"), listOf("ف", "ن")),
        SeedSentence("s_092", "كَتَبَتْ مَرْيَمُ جُمْلَةً جَمِيلَةً فِي الدَّفْتَرِ", 3, listOf("w_write", "w_sentence", "w_beautiful", "w_notebook"), listOf("ك", "ج", "د"), "دَفْتَرٌ"),
        SeedSentence("s_093", "جَلَسَ الْجَدُّ فِي الْحَدِيقَةِ مَعَ الْأَحْفَادِ", 3, listOf("w_grandfather", "w_garden"), listOf("ج", "ح")),
        SeedSentence("s_094", "عَصِيرُ الْبُرْتُقَالِ الطَّازَجُ لَذِيذٌ وَمُفِيدٌ", 3, listOf("w_juice", "w_orange"), listOf("ع", "ب"), "بُرْتُقَالٌ"),
        SeedSentence("s_095", "غَسَلَ الطِّفْلُ وَجْهَهُ قَبْلَ الْفَطُورِ", 3, listOf("w_wash", "w_baby", "w_face"), listOf("غ", "و")),
        SeedSentence("s_096", "رَسَمَ الرَّسَّامُ بَحْرًا أَزْرَقَ وَسَفِينَةً", 3, listOf("w_draw", "w_painter", "w_sea", "w_blue", "w_ship"), listOf("ر", "ب", "س"), "سَفِينَةٌ"),
        SeedSentence("s_097", "تُلَوِّنُ الْبِنْتُ الصُّورَةَ بِالْأَلْوَانِ الزَّاهِيَةِ", 3, listOf("w_girl", "w_colors_box"), listOf("ل", "ص")),
        SeedSentence("s_098", "تَلْمَعُ النُّجُومُ فِي السَّمَاءِ لَيْلًا", 3, listOf("w_star", "w_sky", "w_night"), listOf("ل", "ن", "س"), "نَجْمَةٌ", CartoonSceneKind.MOON_IN_NIGHT_SKY),
        SeedSentence("s_099", "سَاعَدَ الطَّبِيبُ الطِّفْلَ حَتَّى شُفِيَ", 3, listOf("w_help", "w_doctor", "w_baby"), listOf("س", "ط")),
        SeedSentence("s_100", "الْعِلْمُ نُورٌ يَهْدِي الطِّفْلَ الذَّكِيَّ", 3, listOf("w_baby", "w_smart"), listOf("ع", "ن", "ذ")),
        SeedSentence("s_101", "رَتَّبَ أَحْمَدُ أَلْعَابَهُ فِي الصُّنْدُوقِ", 3, listOf("w_toy", "w_box"), listOf("ر", "ص")),
        SeedSentence("s_102", "يَنْظُرُ التِّلْمِيذُ إِلَى السَّبُّورَةِ بِانْتِبَاهٍ", 3, listOf("w_student", "w_board"), listOf("ن", "ت", "س")),
        SeedSentence("s_103", "يُفَكِّرُ الطِّفْلُ قَبْلَ اخْتِيَارِ الْإِجَابَةِ", 3, listOf("w_think", "w_baby"), listOf("ف", "ط")),
        SeedSentence("s_104", "يُشَارِكُ الْأَخُ أُخْتَهُ فِي اللَّعِبِ", 3, listOf("w_share", "w_brother", "w_sister"), listOf("ش", "أ")),
        SeedSentence("s_105", "أَحْضَرَتْ أُمِّي كَعْكَةً لَذِيذَةً لِلْأُسْرَةِ", 3, listOf("w_mother", "w_cake", "w_family"), listOf("ح", "ك", "أ")),
        SeedSentence("s_106", "نَزَلَ الْمَطَرُ فَأَزْهَرَتِ الْأَرْضُ الْخَضْرَاءُ", 3, listOf("w_rain", "w_earth", "w_green"), listOf("ن", "م", "خ")),
        SeedSentence("s_107", "حَافَظَ التِّلْمِيذُ عَلَى نَظَافَةِ الْفَصْلِ", 3, listOf("w_student", "w_classroom"), listOf("ح", "ن", "ف")),
        SeedSentence("s_108", "فَرِحَ الطِّفْلُ عِنْدَمَا قَرَأَ الْجُمْلَةَ", 3, listOf("w_joyful", "w_baby", "w_sentence"), listOf("ف", "ق", "ج"), null, null, "لِمَاذَا فَرِحَ الطِّفْلُ؟", listOf("لِأَنَّهُ أَضَاعَ قَلَمَهُ", "لِأَنَّهُ جَائِعٌ", "لِأَنَّهُ قَرَأَ الْجُمْلَةَ"), 2)
    )

    val allSentences: List<ReadingSentence> = rawSentences.map { seed ->
        val words = seed.text.split(Regex("\\s+")).filter { it.isNotBlank() }
        val vocabObjects = seed.vocabIds.mapNotNull { ArabicVocabularyCatalog.getWord(it)?.word }
        val artKey = seed.visualWord?.takeIf { HuroofiArtworkRegistry.hasDedicatedIllustration(it) }
        val compQ = if (seed.questionAr != null && seed.optionsAr.isNotEmpty()) {
            SentenceComprehensionQuestion(
                questionAr = seed.questionAr,
                optionsAr = seed.optionsAr,
                correctOptionIndex = seed.correctIndex
            )
        } else {
            null
        }
        ReadingSentence(
            id = seed.id,
            text = seed.text,
            wordsRightToLeft = words,
            level = seed.level,
            vocabularyWordIds = seed.vocabIds,
            vocabularyWords = vocabObjects,
            prerequisiteLetterChars = seed.prereqLetters,
            audioClipId = "reading_${seed.id}",
            visualAssetKey = artKey,
            hasVerifiedArtwork = artKey != null,
            sceneKind = seed.sceneKind,
            comprehensionQuestion = compQ
        )
    }

    fun sentencesForLevel(level: Int): List<ReadingSentence> = allSentences.filter { it.level == level }

    fun getSentence(id: String): ReadingSentence? = allSentences.firstOrNull { it.id == id }
}
