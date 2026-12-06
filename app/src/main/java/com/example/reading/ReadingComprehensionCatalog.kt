package com.example.reading

/**
 * Graded interactive cartoon-scene comprehension challenges for Reading Castle Room 6.
 * Covers all 8 ComprehensionCategory kinds with 3 distinct CartoonSceneSpec choices each,
 * supporting both written reading comprehension and verified offline spoken listening checks.
 */
object ReadingComprehensionCatalog {

    val allChallenges: List<ComprehensionSceneChallenge> = listOf(
        // 1. WORD_MEANING
        ComprehensionSceneChallenge(
            id = "comp_word_meaning_fish",
            category = ComprehensionCategory.WORD_MEANING,
            level = 1,
            writtenTextAr = "سَمَكَةٌ فِي الْبَحْرِ",
            questionAr = "اخْتَرِ الصُّورَةَ الَّتِي تُطَابِقُ مَعْنَى: سَمَكَةٌ",
            audioClipId = "comp_word_meaning_fish",
            spokenPromptAr = "اسْمَعْ وَاخْتَرِ: سَمَكَةٌ فِي الْبَحْرِ",
            options = listOf(
                ComprehensionOption("o1", "سَمَكَةٌ فِي الْبَحْرِ", CartoonSceneSpec(CartoonSceneKind.FISH_IN_SEA, "سَمَكَةٌ", "سَمَكَةٌ تَسْبَحُ فِي الْبَحْرِ"), true),
                ComprehensionOption("o2", "أَسَدٌ فِي الْغَابَةِ", CartoonSceneSpec(CartoonSceneKind.LION_IN_FOREST, "أَسَدٌ", "أَسَدٌ فِي الْغَابَةِ"), false),
                ComprehensionOption("o3", "تُفَّاحَةٌ حَمْرَاءُ", CartoonSceneSpec(CartoonSceneKind.RED_APPLE_ON_TABLE, "تُفَّاحَةٌ", "تُفَّاحَةٌ عَلَى الطَّاوِلَةِ"), false)
            )
        ),
        ComprehensionSceneChallenge(
            id = "comp_word_meaning_lion",
            category = ComprehensionCategory.WORD_MEANING,
            level = 1,
            writtenTextAr = "أَسَدٌ قَوِيٌّ",
            questionAr = "أَيُّ مَشْهَدٍ يُظْهِرُ: أَسَدٌ قَوِيٌّ؟",
            audioClipId = "comp_word_meaning_lion",
            spokenPromptAr = "اسْمَعْ وَاخْتَرِ: أَسَدٌ قَوِيٌّ",
            options = listOf(
                ComprehensionOption("o1", "بَطَّةٌ تَسْبَحُ", CartoonSceneSpec(CartoonSceneKind.DUCK_SWIMMING_LAKE, "بَطَّةٌ", "بَطَّةٌ فِي الْبُحَيْرَةِ"), false),
                ComprehensionOption("o2", "أَسَدٌ فِي الْغَابَةِ", CartoonSceneSpec(CartoonSceneKind.LION_IN_FOREST, "أَسَدٌ", "أَسَدٌ قَوِيٌّ"), true),
                ComprehensionOption("o3", "قَمَرٌ لَيْلًا", CartoonSceneSpec(CartoonSceneKind.MOON_IN_NIGHT_SKY, "قَمَرٌ", "قَمَرٌ فِي السَّمَاءِ"), false)
            )
        ),

        // 2. ACTION
        ComprehensionSceneChallenge(
            id = "comp_action_read",
            category = ComprehensionCategory.ACTION,
            level = 1,
            writtenTextAr = "يَقْرَأُ الْوَلَدُ كِتَابًا",
            questionAr = "اخْتَرِ الْمَشْهَدَ الَّذِي يَقْرَأُ فِيهِ الْوَلَدُ كِتَابًا:",
            audioClipId = "comp_action_read",
            spokenPromptAr = "اسْمَعْ وَاخْتَرِ: يَقْرَأُ الْوَلَدُ كِتَابًا",
            options = listOf(
                ComprehensionOption("o1", "يَلْعَبُ بِالْكُرَةِ", CartoonSceneSpec(CartoonSceneKind.BOY_PLAYING_BALL, "يَلْعَبُ", "وَلَدٌ يَلْعَبُ بِالْكُرَةِ"), false),
                ComprehensionOption("o2", "تَشْرَبُ مَاءً", CartoonSceneSpec(CartoonSceneKind.GIRL_DRINKING_WATER, "تَشْرَبُ", "بِنْتٌ تَشْرَبُ الْمَاءَ"), false),
                ComprehensionOption("o3", "يَقْرَأُ كِتَابًا", CartoonSceneSpec(CartoonSceneKind.BOY_READING_BOOK, "يَقْرَأُ", "وَلَدٌ يَقْرَأُ كِتَابًا"), true)
            )
        ),
        ComprehensionSceneChallenge(
            id = "comp_action_drink_water",
            category = ComprehensionCategory.ACTION,
            level = 2,
            writtenTextAr = "تَشْرَبُ الْبِنْتُ مَاءً صَافِيًا",
            questionAr = "أَيُّ صُورَةٍ تَدُلُّ عَلَى: تَشْرَبُ الْبِنْتُ مَاءً؟",
            audioClipId = "comp_action_drink_water",
            spokenPromptAr = "اسْمَعْ وَاخْتَرِ: تَشْرَبُ الْبِنْتُ مَاءً صَافِيًا",
            options = listOf(
                ComprehensionOption("o1", "تَشْرَبُ مَاءً", CartoonSceneSpec(CartoonSceneKind.GIRL_DRINKING_WATER, "تَشْرَبُ", "بِنْتٌ تَشْرَبُ مَاءً"), true),
                ComprehensionOption("o2", "تَسْقِي وَرْدَةً", CartoonSceneSpec(CartoonSceneKind.GIRL_WATERING_ROSE, "تَسْقِي", "بِنْتٌ تَسْقِي وَرْدَةً"), false),
                ComprehensionOption("o3", "بَطَّةٌ تَسْبَحُ", CartoonSceneSpec(CartoonSceneKind.DUCK_SWIMMING_LAKE, "تَسْبَحُ", "بَطَّةٌ تَسْبَحُ"), false)
            )
        ),

        // 3. PLACE
        ComprehensionSceneChallenge(
            id = "comp_place_school",
            category = ComprehensionCategory.PLACE,
            level = 2,
            writtenTextAr = "حَافِلَةٌ أَمَامَ الْمَدْرَسَةِ",
            questionAr = "اخْتَرِ الصُّورَةَ الَّتِي تَدُلُّ عَلَى الْمَكَانِ: الْمَدْرَسَةُ",
            audioClipId = "comp_place_school",
            spokenPromptAr = "اسْمَعْ وَاخْتَرِ: حَافِلَةٌ أَمَامَ الْمَدْرَسَةِ",
            options = listOf(
                ComprehensionOption("o1", "الْبَحْرُ", CartoonSceneSpec(CartoonSceneKind.FISH_IN_SEA, "الْبَحْرُ", "سَمَكَةٌ فِي الْبَحْرِ"), false),
                ComprehensionOption("o2", "الْمَدْرَسَةُ", CartoonSceneSpec(CartoonSceneKind.BUS_AT_SCHOOL, "الْمَدْرَسَةُ", "حَافِلَةٌ عِنْدَ الْمَدْرَسَةِ"), true),
                ComprehensionOption("o3", "الْغَابَةُ", CartoonSceneSpec(CartoonSceneKind.LION_IN_FOREST, "الْغَابَةُ", "أَسَدٌ فِي الْغَابَةِ"), false)
            )
        ),
        ComprehensionSceneChallenge(
            id = "comp_place_road",
            category = ComprehensionCategory.PLACE,
            level = 2,
            writtenTextAr = "سَيَّارَةٌ عَلَى الطَّرِيقِ",
            questionAr = "أَيْنَ تَسِيرُ السَّيَّارَةُ؟ اخْتَرِ الْمَشْهَدَ الصَّحِيحَ:",
            audioClipId = "comp_place_road",
            spokenPromptAr = "اسْمَعْ وَاخْتَرِ: سَيَّارَةٌ عَلَى الطَّرِيقِ",
            options = listOf(
                ComprehensionOption("o1", "بُحَيْرَةٌ", CartoonSceneSpec(CartoonSceneKind.DUCK_SWIMMING_LAKE, "الْبُحَيْرَةُ", "بَطَّةٌ فِي الْبُحَيْرَةِ"), false),
                ComprehensionOption("o2", "الْحَدِيقَةُ", CartoonSceneSpec(CartoonSceneKind.TWO_CATS_IN_GARDEN, "الْحَدِيقَةُ", "قِطَّتَانِ فِي الْحَدِيقَةِ"), false),
                ComprehensionOption("o3", "الطَّرِيقُ", CartoonSceneSpec(CartoonSceneKind.CAR_ON_ROAD, "الطَّرِيقُ", "سَيَّارَةٌ عَلَى الطَّرِيقِ"), true)
            )
        ),

        // 4. COLOR
        ComprehensionSceneChallenge(
            id = "comp_color_red_apple",
            category = ComprehensionCategory.COLOR,
            level = 1,
            writtenTextAr = "تُفَّاحَةٌ حَمْرَاءُ",
            questionAr = "اخْتَرِ الْفَاكِهَةَ الَّتِي لَوْنُهَا أَحْمَرُ:",
            audioClipId = "comp_color_red_apple",
            spokenPromptAr = "اسْمَعْ وَاخْتَرِ: تُفَّاحَةٌ حَمْرَاءُ",
            options = listOf(
                ComprehensionOption("o1", "تُفَّاحَةٌ حَمْرَاءُ", CartoonSceneSpec(CartoonSceneKind.RED_APPLE_ON_TABLE, "أَحْمَرُ", "تُفَّاحَةٌ حَمْرَاءُ"), true),
                ComprehensionOption("o2", "مَوْزٌ أَصْفَرُ", CartoonSceneSpec(CartoonSceneKind.YELLOW_BANANA_IN_BASKET, "أَصْفَرُ", "مَوْزٌ أَصْفَرُ"), false),
                ComprehensionOption("o3", "سَمَاءٌ لَيْلِيَّةٌ", CartoonSceneSpec(CartoonSceneKind.MOON_IN_NIGHT_SKY, "أَزْرَقُ غَامِقٌ", "سَمَاءُ اللَّيْلِ"), false)
            )
        ),
        ComprehensionSceneChallenge(
            id = "comp_color_yellow_banana",
            category = ComprehensionCategory.COLOR,
            level = 1,
            writtenTextAr = "مَوْزٌ أَصْفَرُ فِي السَّلَّةِ",
            questionAr = "اخْتَرِ الصُّورَةَ الَّتِي تَحْتَوِي عَلَى اللَّوْنِ الْأَصْفَرِ:",
            audioClipId = "comp_color_yellow_banana",
            spokenPromptAr = "اسْمَعْ وَاخْتَرِ: مَوْزٌ أَصْفَرُ فِي السَّلَّةِ",
            options = listOf(
                ComprehensionOption("o1", "تُفَّاحَةٌ حَمْرَاءُ", CartoonSceneSpec(CartoonSceneKind.RED_APPLE_ON_TABLE, "أَحْمَرُ", "تُفَّاحَةٌ حَمْرَاءُ"), false),
                ComprehensionOption("o2", "مَوْزٌ أَصْفَرُ", CartoonSceneSpec(CartoonSceneKind.YELLOW_BANANA_IN_BASKET, "أَصْفَرُ", "مَوْزٌ أَصْفَرُ"), true),
                ComprehensionOption("o3", "قَمَرٌ فِي اللَّيْلِ", CartoonSceneSpec(CartoonSceneKind.MOON_IN_NIGHT_SKY, "لَيْلٌ", "قَمَرٌ"), false)
            )
        ),

        // 5. NUMBER
        ComprehensionSceneChallenge(
            id = "comp_number_three_birds",
            category = ComprehensionCategory.NUMBER,
            level = 2,
            writtenTextAr = "ثَلَاثَةُ عَصَافِيرَ فَوْقَ الشَّجَرَةِ",
            questionAr = "عُدَّ جَيِّدًا وَاخْتَرِ الصُّورَةَ الَّتِي فِيهَا ثَلَاثَةُ عَصَافِيرَ:",
            audioClipId = "comp_number_three_birds",
            spokenPromptAr = "اسْمَعْ وَاخْتَرِ: ثَلَاثَةُ عَصَافِيرَ فَوْقَ الشَّجَرَةِ",
            options = listOf(
                ComprehensionOption("o1", "قِطَّتَانِ", CartoonSceneSpec(CartoonSceneKind.TWO_CATS_IN_GARDEN, "قِطَّتَانِ", "قِطَّتَانِ فِي الْحَدِيقَةِ"), false),
                ComprehensionOption("o2", "بَطَّةٌ وَاحِدَةٌ", CartoonSceneSpec(CartoonSceneKind.DUCK_SWIMMING_LAKE, "١ بَطَّةٌ", "بَطَّةٌ وَاحِدَةٌ"), false),
                ComprehensionOption("o3", "ثَلَاثَةُ عَصَافِيرَ", CartoonSceneSpec(CartoonSceneKind.THREE_BIRDS_ON_TREE, "٣ عَصَافِيرَ", "ثَلَاثَةُ عَصَافِيرَ"), true)
            )
        ),
        ComprehensionSceneChallenge(
            id = "comp_number_two_cats",
            category = ComprehensionCategory.NUMBER,
            level = 2,
            writtenTextAr = "قِطَّتَانِ فِي الْحَدِيقَةِ",
            questionAr = "اخْتَرِ الصُّورَةَ الَّتِي تَضُمُّ قِطَّتَيْنِ اثْنَتَيْنِ:",
            audioClipId = "comp_number_two_cats",
            spokenPromptAr = "اسْمَعْ وَاخْتَرِ: قِطَّتَانِ فِي الْحَدِيقَةِ",
            options = listOf(
                ComprehensionOption("o1", "قِطَّتَانِ", CartoonSceneSpec(CartoonSceneKind.TWO_CATS_IN_GARDEN, "٢ قِطَّتَانِ", "قِطَّتَانِ فِي الْحَدِيقَةِ"), true),
                ComprehensionOption("o2", "قِطَّةٌ وَاحِدَةٌ", CartoonSceneSpec(CartoonSceneKind.CAT_ON_CHAIR, "١ قِطَّةٌ", "قِطَّةٌ وَاحِدَةٌ"), false),
                ComprehensionOption("o3", "ثَلَاثَةُ عَصَافِيرَ", CartoonSceneSpec(CartoonSceneKind.THREE_BIRDS_ON_TREE, "٣ عَصَافِيرَ", "ثَلَاثَةُ عَصَافِيرَ"), false)
            )
        ),

        // 6. SPATIAL_RELATION
        ComprehensionSceneChallenge(
            id = "comp_spatial_cat_on",
            category = ComprehensionCategory.SPATIAL_RELATION,
            level = 2,
            writtenTextAr = "الْقِطَّةُ فَوْقَ الْكُرْسِيِّ",
            questionAr = "انْظُرْ إِلَى الْمَوْقِعِ وَاخْتَرْ: الْقِطَّةُ فَوْقَ الْكُرْسِيِّ",
            audioClipId = "comp_spatial_cat_on",
            spokenPromptAr = "اسْمَعْ وَاخْتَرِ: الْقِطَّةُ فَوْقَ الْكُرْسِيِّ",
            options = listOf(
                ComprehensionOption("o1", "تَحْتَ الْكُرْسِيِّ", CartoonSceneSpec(CartoonSceneKind.CAT_UNDER_CHAIR, "تَحْتَ", "الْقِطَّةُ تَحْتَ الْكُرْسِيِّ"), false),
                ComprehensionOption("o2", "فَوْقَ الْكُرْسِيِّ", CartoonSceneSpec(CartoonSceneKind.CAT_ON_CHAIR, "فَوْقَ", "الْقِطَّةُ فَوْقَ الْكُرْسِيِّ"), true),
                ComprehensionOption("o3", "بِجَانِبِ الْبَيْتِ", CartoonSceneSpec(CartoonSceneKind.DOG_NEXT_TO_HOUSE, "بِجَانِبِ", "كَلْبٌ بِجَانِبِ الْبَيْتِ"), false)
            )
        ),
        ComprehensionSceneChallenge(
            id = "comp_spatial_cat_under",
            category = ComprehensionCategory.SPATIAL_RELATION,
            level = 2,
            writtenTextAr = "الْقِطَّةُ تَحْتَ الْكُرْسِيِّ",
            questionAr = "اخْتَرِ الصُّورَةَ الَّتِي فِيهَا الْقِطَّةُ تَحْتَ الْكُرْسِيِّ:",
            audioClipId = "comp_spatial_cat_under",
            spokenPromptAr = "اسْمَعْ وَاخْتَرِ: الْقِطَّةُ تَحْتَ الْكُرْسِيِّ",
            options = listOf(
                ComprehensionOption("o1", "فَوْقَ الْكُرْسِيِّ", CartoonSceneSpec(CartoonSceneKind.CAT_ON_CHAIR, "فَوْقَ", "فَوْقَ الْكُرْسِيِّ"), false),
                ComprehensionOption("o2", "فَوْقَ الْبَيْتِ", CartoonSceneSpec(CartoonSceneKind.SUN_OVER_HOUSE, "فَوْقَ الْبَيْتِ", "شَمْسٌ فَوْقَ الْبَيْتِ"), false),
                ComprehensionOption("o3", "تَحْتَ الْكُرْسِيِّ", CartoonSceneSpec(CartoonSceneKind.CAT_UNDER_CHAIR, "تَحْتَ", "الْقِطَّةُ تَحْتَ الْكُرْسِيِّ"), true)
            )
        ),

        // 7. SIMPLE_SENTENCE
        ComprehensionSceneChallenge(
            id = "comp_sentence_sun_house",
            category = ComprehensionCategory.SIMPLE_SENTENCE,
            level = 2,
            writtenTextAr = "تَشْرُقُ الشَّمْسُ فَوْقَ الْبَيْتِ",
            questionAr = "اقْرَأِ الْجُمْلَةَ وَاخْتَرِ الْمَشْهَدَ الصَّحِيحَ:",
            audioClipId = "comp_sentence_sun_house",
            spokenPromptAr = "اسْمَعْ وَاخْتَرِ: تَشْرُقُ الشَّمْسُ فَوْقَ الْبَيْتِ",
            options = listOf(
                ComprehensionOption("o1", "شَمْسٌ فَوْقَ الْبَيْتِ", CartoonSceneSpec(CartoonSceneKind.SUN_OVER_HOUSE, "النَّهَارُ", "شَمْسٌ مُشْرِقَةٌ فَوْقَ الْبَيْتِ"), true),
                ComprehensionOption("o2", "قَمَرٌ لَيْلًا", CartoonSceneSpec(CartoonSceneKind.MOON_IN_NIGHT_SKY, "اللَّيْلُ", "قَمَرٌ فِي اللَّيْلِ"), false),
                ComprehensionOption("o3", "حَافِلَةُ الْمَدْرَسَةِ", CartoonSceneSpec(CartoonSceneKind.BUS_AT_SCHOOL, "الْمَدْرَسَةُ", "حَافِلَةٌ عِنْدَ الْمَدْرَسَةِ"), false)
            )
        ),
        ComprehensionSceneChallenge(
            id = "comp_sentence_watering_rose",
            category = ComprehensionCategory.SIMPLE_SENTENCE,
            level = 3,
            writtenTextAr = "تَسْقِي الْبِنْتُ وَرْدَةً جَمِيلَةً",
            questionAr = "مَا الْمَشْهَدُ الَّذِي يُعَبِّرُ عَنِ الْجُمْلَةِ؟",
            audioClipId = "comp_sentence_watering_rose",
            spokenPromptAr = "اسْمَعْ وَاخْتَرِ: تَسْقِي الْبِنْتُ وَرْدَةً جَمِيلَةً",
            options = listOf(
                ComprehensionOption("o1", "تَشْرَبُ مَاءً", CartoonSceneSpec(CartoonSceneKind.GIRL_DRINKING_WATER, "تَشْرَبُ", "بِنْتٌ تَشْرَبُ مَاءً"), false),
                ComprehensionOption("o2", "تَسْقِي وَرْدَةً", CartoonSceneSpec(CartoonSceneKind.GIRL_WATERING_ROSE, "تَسْقِي", "بِنْتٌ تَسْقِي وَرْدَةً"), true),
                ComprehensionOption("o3", "يَقْرَأُ كِتَابًا", CartoonSceneSpec(CartoonSceneKind.BOY_READING_BOOK, "يَقْرَأُ", "وَلَدٌ يَقْرَأُ كِتَابًا"), false)
            )
        ),

        // 8. EVENT_ORDER
        ComprehensionSceneChallenge(
            id = "comp_event_wake_school",
            category = ComprehensionCategory.EVENT_ORDER,
            level = 3,
            writtenTextAr = "يَسْتَيْقِظُ سَامِي صَبَاحًا ثُمَّ يَذْهَبُ إِلَى الْمَدْرَسَةِ",
            questionAr = "أَيُّ مَشْهَدٍ يُرَتِّبُ الْحَدَثَيْنِ بِالشَّكْلِ الصَّحِيحِ؟",
            audioClipId = "comp_event_wake_school",
            spokenPromptAr = "اسْمَعْ وَاخْتَرِ: يَسْتَيْقِظُ سَامِي صَبَاحًا ثُمَّ يَذْهَبُ إِلَى الْمَدْرَسَةِ",
            options = listOf(
                ComprehensionOption("o1", "قَمَرٌ فِي اللَّيْلِ", CartoonSceneSpec(CartoonSceneKind.MOON_IN_NIGHT_SKY, "اللَّيْلُ", "وَقْتُ النَّوْمِ"), false),
                ComprehensionOption("o2", "زَرْعُ بُذُورٍ", CartoonSceneSpec(CartoonSceneKind.EVENT_PLANT_AND_FLOWER, "زِرَاعَةٌ", "بَذْرَةٌ ثُمَّ زَهْرَةٌ"), false),
                ComprehensionOption("o3", "اسْتَيْقَظَ ثُمَّ ذَهَبَ لِلْمَدْرَسَةِ", CartoonSceneSpec(CartoonSceneKind.EVENT_WAKE_AND_SCHOOL, "تَرْتِيبٌ صَحِيحٌ", "١ اسْتِيقَاظٌ -> ٢ مَدْرَسَةٌ"), true)
            )
        ),
        ComprehensionSceneChallenge(
            id = "comp_event_plant_flower",
            category = ComprehensionCategory.EVENT_ORDER,
            level = 3,
            writtenTextAr = "نَضَعُ الْبَذْرَةَ فِي التُّرَابِ ثُمَّ تَنْمُو الزَّهْرَةُ",
            questionAr = "اخْتَرِ التَّرْتِيبَ الصَّحِيحَ لِنُمُوِّ الزَّهْرَةِ:",
            audioClipId = "comp_event_plant_flower",
            spokenPromptAr = "اسْمَعْ وَاخْتَرِ: نَضَعُ الْبَذْرَةَ فِي التُّرَابِ ثُمَّ تَنْمُو الزَّهْرَةُ",
            options = listOf(
                ComprehensionOption("o1", "الْبَذْرَةُ ثُمَّ الزَّهْرَةُ", CartoonSceneSpec(CartoonSceneKind.EVENT_PLANT_AND_FLOWER, "نُمُوٌّ صَحِيحٌ", "١ بَذْرَةٌ -> ٢ زَهْرَةٌ"), true),
                ComprehensionOption("o2", "حَافِلَةُ الْمَدْرَسَةِ", CartoonSceneSpec(CartoonSceneKind.BUS_AT_SCHOOL, "الْمَدْرَسَةُ", "حَافِلَةٌ"), false),
                ComprehensionOption("o3", "تُفَّاحَةٌ عَلَى الطَّاوِلَةِ", CartoonSceneSpec(CartoonSceneKind.RED_APPLE_ON_TABLE, "تُفَّاحَةٌ", "فَاكِهَةٌ"), false)
            )
        )
    )

    fun challengesForCategory(category: ComprehensionCategory): List<ComprehensionSceneChallenge> =
        allChallenges.filter { it.category == category }
}
