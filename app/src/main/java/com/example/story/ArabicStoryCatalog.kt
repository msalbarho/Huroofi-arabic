package com.example.story

object ArabicStoryCatalog {

    val storyBadges: List<StoryRewardBadge> = listOf(
        StoryRewardBadge(
            id = "story_badge_small_reader",
            titleAr = "وِسَامُ الْقَارِئِ الصَّغِيرِ",
            descriptionAr = "أَكْمَلْتَ قِصَّةً مِنْ مُسْتَوَى الْقَارِئِ الصَّغِيرِ بِفَهْمٍ وَمَرَحٍ!",
            iconKey = "medal",
            requiredLevel = StoryLevel.LEVEL_1,
            requiredStoriesCount = 1
        ),
        StoryRewardBadge(
            id = "story_badge_adventurer",
            titleAr = "وِسَامُ الْقَارِئِ الْمُغَامِرِ",
            descriptionAr = "قَرَأْتَ ٣ قِصَصٍ وَأَكْمَلْتَ قِصَّةً فِي الْمُسْتَوَى الثَّانِي!",
            iconKey = "trophy",
            requiredLevel = StoryLevel.LEVEL_2,
            requiredStoriesCount = 3
        ),
        StoryRewardBadge(
            id = "story_badge_hero",
            titleAr = "وِسَامُ الْقَارِئِ الْبَطَلِ",
            descriptionAr = "أَتْمَمْتَ ٦ قِصَصٍ وَقِصَّةً مِنَ الْمُسْتَوَى الثَّالِثِ بِإِتْقَانٍ!",
            iconKey = "crown",
            requiredLevel = StoryLevel.LEVEL_3,
            requiredStoriesCount = 6
        ),
        StoryRewardBadge(
            id = "story_badge_comprehension_star",
            titleAr = "وِسَامُ نَجْمِ الْفَهْمِ",
            descriptionAr = "أَجَبْتَ عَنْ أَسْئِلَةِ فَهْمِ الْقِصَصِ بِثِقَةٍ وَتَأَمُّلٍ!",
            iconKey = "book",
            requiredLevel = null,
            requiredStoriesCount = 5
        ),
        StoryRewardBadge(
            id = "story_badge_master_collector",
            titleAr = "وِسَامُ صَدِيقِ الْمَكْتَبَةِ",
            descriptionAr = "أَنْهَيْتَ ١٠ قِصَصٍ مُمْتِعَةٍ فِي مَكْتَبَةِ الشَّجَرَةِ السِّحْرِيَّةِ!",
            iconKey = "huroofi_trophy",
            requiredLevel = null,
            requiredStoriesCount = 10
        )
    )

    val libraryDecorItems: List<LibraryDecorItem> = listOf(
        LibraryDecorItem("decor_lantern", "فَانُوسُ الْقِرَاءَةِ الدَّافِئُ", "ضَوْءٌ", unlockedAtCompletedStories = 1),
        LibraryDecorItem("decor_cushion", "وِسَادَةُ الْغَابَةِ الْمُرِيحَةُ", "وِسَادَةٌ", unlockedAtCompletedStories = 2),
        LibraryDecorItem("decor_plant", "زَهْرَةُ الْمَكْتَبَةِ السَّعِيدَةُ", "وَرْدَةٌ", unlockedAtCompletedStories = 3),
        LibraryDecorItem("decor_butterfly", "زِينَةُ الْفَرَاشَاتِ الْمُلَوَّنَةِ", "فَرَاشَةٌ", unlockedAtCompletedStories = 5),
        LibraryDecorItem("decor_robo_lamp", "مِصْبَاحُ رُوبُو السِّحْرِيُّ", "robot_lab", unlockedAtCompletedStories = 7),
        LibraryDecorItem("decor_book_stack", "رَفُّ الْكُتُبِ الذَّهَبِيُّ", "كِتَابٌ", unlockedAtCompletedStories = 9),
        LibraryDecorItem("decor_star_garland", "عِقْدُ النُّجُومِ السِّحْرِيُّ", "شَمْسٌ", unlockedAtCompletedStories = 12),
        LibraryDecorItem("decor_crown_pillow", "تَاجُ بَطَلِ الْمَكْتَبَةِ", "crown", unlockedAtCompletedStories = 15)
    )

    private fun page(
        storyId: String,
        num: Int,
        textAr: String,
        words: List<String>,
        vocabIds: List<String> = emptyList(),
        scene: StorySceneLayerSpec,
        soundDesc: String = ""
    ): StoryPageSpec = StoryPageSpec(
        id = "${storyId}_p$num",
        pageNumber = num,
        textAr = textAr,
        spokenAudioText = textAr,
        audioClipId = "${storyId}_page_$num",
        tappableWords = words,
        highlightVocabIds = vocabIds,
        sceneSpec = scene,
        soundDescriptionAr = soundDesc
    )

    private fun mcq(
        storyId: String,
        idx: Int,
        type: StoryQuestionType,
        promptAr: String,
        hintAr: String,
        options: List<StoryQuizOption>,
        linkedVocabId: String? = null
    ): StoryComprehensionQuestion = StoryComprehensionQuestion(
        id = "${storyId}_q$idx",
        storyId = storyId,
        type = type,
        promptAr = promptAr,
        audioClipId = "${storyId}_q$idx",
        spokenPromptAr = promptAr,
        options = options,
        hintAr = hintAr,
        linkedVocabWordId = linkedVocabId
    )

    private fun seqQuestion(
        storyId: String,
        idx: Int,
        promptAr: String,
        hintAr: String,
        orderedSteps: List<StoryQuizOption>
    ): StoryComprehensionQuestion = StoryComprehensionQuestion(
        id = "${storyId}_q$idx",
        storyId = storyId,
        type = StoryQuestionType.SEQUENCE_ORDER,
        promptAr = promptAr,
        audioClipId = "${storyId}_q$idx",
        spokenPromptAr = promptAr,
        options = orderedSteps,
        sequenceExpectedIds = orderedSteps.map { it.id },
        hintAr = hintAr
    )

    val allStories: List<StoryBookSpec> = listOf(
        // ==================== LEVEL 1 (8 Stories, 3-4 pages) ====================
        // story_1 MUST keep 3 pages so legacy Phase05 test expectations hold cleanly.
        StoryBookSpec(
            id = "story_1",
            titleAr = "الْأَسَدُ وَالْفَأْرُ الصَّغِيرُ",
            shortDescriptionAr = "قِصَّةٌ دَافِئَةٌ عَنِ الصَّدَاقَةِ وَالْمُسَاعَدَةِ",
            level = StoryLevel.LEVEL_1,
            themeColorHex = 0xFFF59E0B,
            coverBadgeKey = "أَسَدٌ",
            coverBackdrop = StoryBackdropKind.LION_FOREST,
            coverAudioClipId = "story_1_title",
            prerequisiteLettersCount = 0,
            prerequisiteLetters = listOf("أ", "ب", "ف"),
            targetVocabIds = listOf("v_asad", "v_faar", "v_shajara"),
            badgeId = "story_badge_small_reader",
            decorRewardId = "decor_lantern",
            pages = listOf(
                page(
                    "story_1", 1,
                    "فِي غَابَةٍ خَضْرَاءَ جَمِيلَةٍ، كَانَ الْأَسَدُ نَائِمًا تَحْتَ الشَّجَرَةِ.",
                    listOf("فِي", "غَابَةٍ", "خَضْرَاءَ", "كَانَ", "الْأَسَدُ", "نَائِمًا", "تَحْتَ", "الشَّجَرَةِ"),
                    listOf("v_asad", "v_shajara"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.LION_FOREST,
                        characters = listOf("أَسَدٌ"),
                        propKeys = listOf("شَجَرَةٌ", "وَرْدَةٌ"),
                        interactiveProp = StoryInteractivePropKind.BUTTERFLY_FLIGHT,
                        interactiveLabelAr = "اضْغَطْ لِتَطِيرَ الْفَرَاشَةُ فَوْقَ الشَّجَرَةِ"
                    ),
                    "حَفِيفُ أَوْرَاقِ الشَّجَرِ الْخَضْرَاءِ"
                ),
                page(
                    "story_1", 2,
                    "جَاءَ فَأْرٌ صَغِيرٌ يَلْعَبُ فَرِحًا، فَاسْتَيْقَظَ الْأَسَدُ الْقَوِيُّ.",
                    listOf("جَاءَ", "فَأْرٌ", "صَغِيرٌ", "يَلْعَبُ", "فَرِحًا", "الْأَسَدُ"),
                    listOf("v_asad", "v_faar"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.FOREST_MEADOW,
                        characters = listOf("أَسَدٌ", "فَأْرٌ"),
                        propKeys = listOf("عُشْبٌ"),
                        interactiveProp = StoryInteractivePropKind.MOVABLE_PROP,
                        interactiveLabelAr = "حَرِّكِ الْفَأْرَ الصَّغِيرَ عَلَى الْعُشْبِ"
                    ),
                    "خُطُوَاتٌ خَفِيفَةٌ عَلَى الْعُشْبِ"
                ),
                page(
                    "story_1", 3,
                    "سَاعَدَ الْفَأْرُ الْأَسَدَ وَفَكَّ الشَّبَكَةَ، وَأَصْبَحَا صَدِيقَيْنِ رَائِعَيْنِ!",
                    listOf("سَاعَدَ", "الْفَأْرُ", "الْأَسَدَ", "وَتَعَاوَنَا", "صَدِيقَيْنِ"),
                    listOf("v_asad", "v_faar"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.LION_FOREST,
                        characters = listOf("أَسَدٌ", "zaid"),
                        propKeys = listOf("شَجَرَةٌ", "وَرْدَةٌ"),
                        interactiveProp = StoryInteractivePropKind.BIRD_FLAP,
                        interactiveLabelAr = "رَفْرِفْ يَا عُصْفُورَ الْغَابَةِ فَرَحًا"
                    ),
                    "زَقْزَقَةُ الصَّدَاقَةِ السَّعِيدَةِ"
                )
            ),
            questions = listOf(
                mcq(
                    "story_1", 1, StoryQuestionType.CHARACTER,
                    "مَنْ سَاعَدَ الْأَسَدَ فِي الْغَابَةِ؟",
                    "تَذَكَّرْ: كَانَ حَيَوَانًا صَغِيرًا يَلْعَبُ ثُمَّ فَكَّ الشَّبَكَةَ!",
                    listOf(
                        StoryQuizOption("s1_q1_a", "الْفَأْرُ الصَّغِيرُ", "فَأْرٌ", isCorrect = true),
                        StoryQuizOption("s1_q1_b", "الْفِيلُ الْكَبِيرُ", "فِيلٌ", isCorrect = false),
                        StoryQuizOption("s1_q1_c", "الْقِطَّةُ اللَّطِيفَةُ", "قِطَّةٌ", isCorrect = false)
                    ),
                    linkedVocabId = "v_faar"
                ),
                mcq(
                    "story_1", 2, StoryQuestionType.SETTING,
                    "أَيْنَ كَانَ الْأَسَدُ نَائِمًا؟",
                    "انْظُرْ إِلَى الصَّفْحَةِ الْأُولَى: نَامَ الْأَسَدُ تَحْتَ ظِلٍّ أَخْضَرَ!",
                    listOf(
                        StoryQuizOption("s1_q2_a", "تَحْتَ الشَّجَرَةِ", "شَجَرَةٌ", isCorrect = true),
                        StoryQuizOption("s1_q2_b", "فِي السُّوقِ", "سُوقٌ", isCorrect = false),
                        StoryQuizOption("s1_q2_c", "دَاخِلَ السَّيَّارَةِ", "سَيَّارَةٌ", isCorrect = false)
                    ),
                    linkedVocabId = "v_shajara"
                ),
                seqQuestion(
                    "story_1", 3,
                    "رَتِّبْ أَحْدَاثَ الْقِصَّةِ مِنَ الْبِدَايَةِ إِلَى النِّهَايَةِ:",
                    "فِي الْبِدَايَةِ نَامَ الْأَسَدُ، ثُمَّ جَاءَ الْفَأْرُ، ثُمَّ أَصْبَحَا صَدِيقَيْنِ!",
                    listOf(
                        StoryQuizOption("s1_seq_1", "نَامَ الْأَسَدُ تَحْتَ الشَّجَرَةِ", "أَسَدٌ", isCorrect = true),
                        StoryQuizOption("s1_seq_2", "جَاءَ فَأْرٌ صَغِيرٌ يَلْعَبُ", "فَأْرٌ", isCorrect = true),
                        StoryQuizOption("s1_seq_3", "أَصْبَحَا صَدِيقَيْنِ سَعِيدَيْنِ", "وَرْدَةٌ", isCorrect = true)
                    )
                )
            )
        ),

        StoryBookSpec(
            id = "story_2",
            titleAr = "بَطَّةُ الْبُحَيْرَةِ السَّعِيدَةِ",
            shortDescriptionAr = "مُغَامَرَةُ الْبَطَّةِ بَيْنَ الْمَاءِ وَالتُّفَّاحِ",
            level = StoryLevel.LEVEL_1,
            themeColorHex = 0xFF38BDF8,
            coverBadgeKey = "بَطَّةٌ",
            coverBackdrop = StoryBackdropKind.DUCK_LAKE,
            coverAudioClipId = "story_2_title",
            prerequisiteLettersCount = 0,
            prerequisiteLetters = listOf("ب", "ت", "ح"),
            targetVocabIds = listOf("v_batta", "v_tuffaha", "v_shajara"),
            badgeId = "story_badge_small_reader",
            decorRewardId = "decor_cushion",
            pages = listOf(
                page(
                    "story_2", 1,
                    "تَسْبَحُ الْبَطَّةُ فِي مَاءِ الْبُحَيْرَةِ الصَّافِيَةِ بِكُلِّ فَرَحٍ.",
                    listOf("تَسْبَحُ", "الْبَطَّةُ", "فِي", "الْبُحَيْرَةِ", "بِفَرَحٍ"),
                    listOf("v_batta"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.DUCK_LAKE,
                        characters = listOf("بَطَّةٌ"),
                        propKeys = listOf("سَمَكَةٌ", "وَرْدَةٌ"),
                        interactiveProp = StoryInteractivePropKind.DUCK_SWIM,
                        interactiveLabelAr = "اسْبَحِي يَا بَطَّةُ فِي الْبُحَيْرَةِ"
                    )
                ),
                page(
                    "story_2", 2,
                    "شَاهَدَتِ الْبَطَّةُ تُفَّاحَةً حَمْرَاءَ شَهِيَّةً سَقَطَتْ مِنَ الشَّجَرَةِ.",
                    listOf("شَاهَدَتِ", "الْبَطَّةُ", "تُفَّاحَةً", "حَمْرَاءَ", "الشَّجَرَةِ"),
                    listOf("v_batta", "v_tuffaha"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.FOREST_MEADOW,
                        characters = listOf("بَطَّةٌ"),
                        propKeys = listOf("تُفَّاحَةٌ", "شَجَرَةٌ"),
                        interactiveProp = StoryInteractivePropKind.MOVABLE_PROP,
                        interactiveLabelAr = "حَرِّكِ التُّفَّاحَةَ الْحَمْرَاءَ لِلْبَطَّةِ"
                    )
                ),
                page(
                    "story_2", 3,
                    "شَارَكَتِ الْبَطَّةُ التُّفَّاحَةَ مَعَ أَصْدِقَائِهَا وَغَنَّتْ أُغْنِيَةً جَمِيلَةً!",
                    listOf("شَارَكَتِ", "التُّفَّاحَةَ", "مَعَ", "أَصْدِقَائِهَا", "وَغَنَّتْ"),
                    listOf("v_tuffaha"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.DUCK_LAKE,
                        characters = listOf("بَطَّةٌ", "عُصْفُورٌ"),
                        propKeys = listOf("تُفَّاحَةٌ", "فَرَاشَةٌ"),
                        interactiveProp = StoryInteractivePropKind.BIRD_FLAP,
                        interactiveLabelAr = "اضْغَطْ لِيُغَنِّيَ الْعُصْفُورُ مَعَ الْبَطَّةِ"
                    )
                )
            ),
            questions = listOf(
                mcq(
                    "story_2", 1, StoryQuestionType.OBJECT,
                    "مَاذَا شَاهَدَتِ الْبَطَّةُ فِي الْبُحَيْرَةِ؟",
                    "كَانَتْ فَاكِهَةً حَمْرَاءَ سَقَطَتْ مِنَ الشَّجَرَةِ!",
                    listOf(
                        StoryQuizOption("s2_q1_b", "حِصَانًا سَرِيعًا", "حِصَانٌ", isCorrect = false),
                        StoryQuizOption("s2_q1_a", "تُفَّاحَةً حَمْرَاءَ", "تُفَّاحَةٌ", isCorrect = true),
                        StoryQuizOption("s2_q1_c", "كِتَابًا صَغِيرًا", "كِتَابٌ", isCorrect = false)
                    ),
                    linkedVocabId = "v_tuffaha"
                ),
                mcq(
                    "story_2", 2, StoryQuestionType.WORD_IMAGE_MATCH,
                    "اخْتَرِ الصُّورَةَ الَّتِي تَدُلُّ عَلَى كَلِمَةِ: بَطَّةٌ",
                    "ابْحَثْ عَنِ الْبَطَّةِ الَّتِي تَسْبَحُ فِي الْمَاءِ!",
                    listOf(
                        StoryQuizOption("s2_q2_b", "زَرَافَةٌ", "زَرَافَةٌ", isCorrect = false),
                        StoryQuizOption("s2_q2_c", "قَلَمٌ", "قَلَمٌ", isCorrect = false),
                        StoryQuizOption("s2_q2_a", "بَطَّةٌ", "بَطَّةٌ", isCorrect = true)
                    ),
                    linkedVocabId = "v_batta"
                )
            )
        ),

        StoryBookSpec(
            id = "story_3",
            titleAr = "زَيْدٌ وَالْقِطُّ الصَّغِيرُ",
            shortDescriptionAr = "حِكَايَةُ رَعَايَةِ قِطٍّ أَبْيَضَ ظَرِيفٍ فِي الْبَيْتِ",
            level = StoryLevel.LEVEL_1,
            themeColorHex = 0xFF10B981,
            coverBadgeKey = "قِطَّةٌ",
            coverBackdrop = StoryBackdropKind.COZY_HOME,
            coverAudioClipId = "story_3_title",
            prerequisiteLettersCount = 0,
            prerequisiteLetters = listOf("ز", "ق", "ح"),
            targetVocabIds = listOf("v_qitta", "v_haleeb", "v_bayt"),
            badgeId = "story_badge_small_reader",
            decorRewardId = "decor_plant",
            pages = listOf(
                page(
                    "story_3", 1,
                    "فَتَحَ زَيْدٌ بَابَ الْبَيْتِ، فَوَجَدَ قِطًّا صَغِيرًا أَمَامَ الْبَابِ.",
                    listOf("فَتَحَ", "زَيْدٌ", "بَابَ", "الْبَيْتِ", "قِطًّا", "صَغِيرًا"),
                    listOf("v_bayt", "v_qitta"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.COZY_HOME,
                        characters = listOf("zaid", "قِطَّةٌ"),
                        propKeys = listOf("بَيْتٌ"),
                        interactiveProp = StoryInteractivePropKind.OPEN_DOOR,
                        interactiveLabelAr = "افْتَحِ الْبَابَ لِتَرَى الْقِطَّ"
                    )
                ),
                page(
                    "story_3", 2,
                    "كَانَ الْقِطُّ يَشْعُرُ بِالْجُوعِ وَيَقُولُ: مِيَاو!",
                    listOf("كَانَ", "الْقِطُّ", "يَقُولُ", "مِيَاو"),
                    listOf("v_qitta"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.COZY_HOME,
                        characters = listOf("قِطَّةٌ", "zaid"),
                        propKeys = listOf("حَلِيبٌ"),
                        interactiveProp = StoryInteractivePropKind.MOVABLE_PROP,
                        interactiveLabelAr = "قَرِّبْ طَبَقَ الْحَلِيبِ لِلْقِطِّ"
                    )
                ),
                page(
                    "story_3", 3,
                    "قَدَّمَ زَيْدٌ كُوبَ حَلِيبٍ دَافِئٍ لِلْقِطِّ الصَّغِيرِ.",
                    listOf("قَدَّمَ", "زَيْدٌ", "حَلِيبٍ", "لِلْقِطِّ", "الصَّغِيرِ"),
                    listOf("v_haleeb", "v_qitta"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.COZY_HOME,
                        characters = listOf("zaid", "قِطَّةٌ"),
                        propKeys = listOf("حَلِيبٌ", "كِتَابٌ"),
                        interactiveProp = StoryInteractivePropKind.BUTTERFLY_FLIGHT,
                        interactiveLabelAr = "فَرَاشَةُ النَّافِذَةِ تَرْقُصُ فَرَحًا"
                    )
                ),
                page(
                    "story_3", 4,
                    "شَرِبَ الْقِطُّ الْحَلِيبَ وَنَامَ سَعِيدًا بِجَانِبِ زَيْدٍ!",
                    listOf("شَرِبَ", "الْقِطُّ", "الْحَلِيبَ", "وَنَامَ", "سَعِيدًا"),
                    listOf("v_qitta", "v_haleeb"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.COZY_HOME,
                        characters = listOf("قِطَّةٌ", "zaid"),
                        propKeys = listOf("بَيْتٌ"),
                        interactiveProp = StoryInteractivePropKind.OPEN_DOOR,
                        interactiveLabelAr = "تَفَقَّدْ بَيْتَ زَيْدٍ الدَّافِئَ"
                    )
                )
            ),
            questions = listOf(
                mcq(
                    "story_3", 1, StoryQuestionType.OBJECT,
                    "مَاذَا قَدَّمَ زَيْدٌ لِلْقِطِّ الصَّغِيرِ؟",
                    "قَدَّمَ لَهُ شَرَابًا أَبْيَضَ مُفِيدًا!",
                    listOf(
                        StoryQuizOption("s3_q1_a", "كُوبَ حَلِيبٍ", "حَلِيبٌ", isCorrect = true),
                        StoryQuizOption("s3_q1_b", "قَلَمًا أَصْفَرَ", "قَلَمٌ", isCorrect = false),
                        StoryQuizOption("s3_q1_c", "سَيَّارَةً سَرِيعَةً", "سَيَّارَةٌ", isCorrect = false)
                    ),
                    linkedVocabId = "v_haleeb"
                ),
                mcq(
                    "story_3", 2, StoryQuestionType.SENTENCE_COMPLETION,
                    "أَكْمِلِ الْجُمْلَةَ: وَجَدَ زَيْدٌ قِطًّا صَغِيرًا أَمَامَ ____.",
                    "فَتَحَ زَيْدٌ بَابَ مَنْزِلِهِ الدَّافِئِ!",
                    listOf(
                        StoryQuizOption("s3_q2_b", "الصَّارُوخِ", "space", isCorrect = false),
                        StoryQuizOption("s3_q2_a", "الْبَابِ", "بَيْتٌ", isCorrect = true),
                        StoryQuizOption("s3_q2_c", "الْبَحْرِ", "سَفِينَةٌ", isCorrect = false)
                    ),
                    linkedVocabId = "v_bayt"
                )
            )
        ),

        StoryBookSpec(
            id = "story_4",
            titleAr = "سَارَةُ وَالتُّفَّاحَةُ الْحَمْرَاءُ",
            shortDescriptionAr = "قِصَّةُ سَارَةَ فِي الْحَدِيقَةِ مَعَ فَوَاكِهَ لَذِيذَةٍ",
            level = StoryLevel.LEVEL_1,
            themeColorHex = 0xFFEF4444,
            coverBadgeKey = "تُفَّاحَةٌ",
            coverBackdrop = StoryBackdropKind.FOREST_MEADOW,
            coverAudioClipId = "story_4_title",
            prerequisiteLettersCount = 0,
            prerequisiteLetters = listOf("س", "ت", "ش"),
            targetVocabIds = listOf("v_tuffaha", "v_mawz", "v_shajara"),
            badgeId = "story_badge_small_reader",
            pages = listOf(
                page(
                    "story_4", 1,
                    "ذَهَبَتْ سَارَةُ إِلَى الْحَدِيقَةِ فِي صَبَاحٍ جَمِيلٍ.",
                    listOf("ذَهَبَتْ", "سَارَةُ", "إِلَى", "الْحَدِيقَةِ", "جَمِيلٍ"),
                    listOf("v_shajara"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.FOREST_MEADOW,
                        characters = listOf("sara"),
                        propKeys = listOf("شَمْسٌ", "شَجَرَةٌ"),
                        interactiveProp = StoryInteractivePropKind.BUTTERFLY_FLIGHT,
                        interactiveLabelAr = "تَطِيرُ الْفَرَاشَةُ حَوْلَ سَارَةَ"
                    )
                ),
                page(
                    "story_4", 2,
                    "رَأَتْ سَارَةُ شَجَرَةَ تُفَّاحٍ عَالِيَةً تَحْمِلُ ثِمَارًا حَمْرَاءَ.",
                    listOf("رَأَتْ", "سَارَةُ", "شَجَرَةَ", "تُفَّاحٍ", "حَمْرَاءَ"),
                    listOf("v_shajara", "v_tuffaha"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.FOREST_MEADOW,
                        characters = listOf("sara"),
                        propKeys = listOf("شَجَرَةٌ", "تُفَّاحَةٌ"),
                        interactiveProp = StoryInteractivePropKind.MOVABLE_PROP,
                        interactiveLabelAr = "اقْطِفِ التُّفَّاحَةَ اللَّذِيذَةَ"
                    )
                ),
                page(
                    "story_4", 3,
                    "غَسَلَتْ سَارَةُ التُّفَّاحَةَ بِالْمَاءِ النَّظِيفِ قَبْلَ أَكْلِهَا.",
                    listOf("غَسَلَتْ", "سَارَةُ", "التُّفَّاحَةَ", "بِالْمَاءِ", "النَّظِيفِ"),
                    listOf("v_tuffaha"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.DUCK_LAKE,
                        characters = listOf("sara"),
                        propKeys = listOf("تُفَّاحَةٌ"),
                        interactiveProp = StoryInteractivePropKind.DUCK_SWIM,
                        interactiveLabelAr = "تَمْرَحُ الْبَطَّةُ قُرْبَ الْمَاءِ"
                    )
                ),
                page(
                    "story_4", 4,
                    "قَسَمَتْ سَارَةُ التُّفَّاحَةَ مَعَ أَخِيهَا زَيْدٍ بِابْتِسَامَةٍ!",
                    listOf("قَسَمَتْ", "سَارَةُ", "التُّفَّاحَةَ", "مَعَ", "زَيْدٍ"),
                    listOf("v_tuffaha"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.COZY_HOME,
                        characters = listOf("sara", "zaid"),
                        propKeys = listOf("تُفَّاحَةٌ", "وَرْدَةٌ"),
                        interactiveProp = StoryInteractivePropKind.OPEN_DOOR,
                        interactiveLabelAr = "افْتَحْ بَابَ الْحَدِيقَةِ"
                    )
                )
            ),
            questions = listOf(
                mcq(
                    "story_4", 1, StoryQuestionType.EVENT,
                    "مَاذَا فَعَلَتْ سَارَةُ بِالتُّفَّاحَةِ قَبْلَ أَكْلِهَا؟",
                    "الْفَوَاكِهُ تُغْسَلُ جَيِّدًا لِنَحْفَظَ صِحَّتَنَا!",
                    listOf(
                        StoryQuizOption("s4_q1_b", "رَمَتْهَا فِي الرَّمْلِ", "طَرِيقٌ", isCorrect = false),
                        StoryQuizOption("s4_q1_c", "وَضَعَتْهَا فِي الْحَقِيبَةِ", "حَقِيبَةٌ", isCorrect = false),
                        StoryQuizOption("s4_q1_a", "غَسَلَتْهَا بِالْمَاءِ النَّظِيفِ", "تُفَّاحَةٌ", isCorrect = true)
                    ),
                    linkedVocabId = "v_tuffaha"
                ),
                mcq(
                    "story_4", 2, StoryQuestionType.WORD_IMAGE_MATCH,
                    "اخْتَرْ صُورَةَ التُّفَّاحَةِ الْحَمْرَاءِ:",
                    "لَوْنُهَا أَحْمَرُ وَلَذِيذَةٌ!",
                    listOf(
                        StoryQuizOption("s4_q2_a", "تُفَّاحَةٌ", "تُفَّاحَةٌ", isCorrect = true),
                        StoryQuizOption("s4_q2_b", "لَيْمُونٌ", "لَيْمُونٌ", isCorrect = false),
                        StoryQuizOption("s4_q2_c", "جَزَرٌ", "جَزَرٌ", isCorrect = false)
                    ),
                    linkedVocabId = "v_tuffaha"
                )
            )
        ),

        StoryBookSpec(
            id = "story_5",
            titleAr = "رُوبُو وَالْحَرْفُ الضَّائِعُ",
            shortDescriptionAr = "بَحْثُ رُوبُو عَنْ حَرْفِ الْبَاءِ بَيْنَ الْأَلْعَابِ",
            level = StoryLevel.LEVEL_1,
            themeColorHex = 0xFF8B5CF6,
            coverBadgeKey = "robot_lab",
            coverBackdrop = StoryBackdropKind.ROBOT_WORKSHOP,
            coverAudioClipId = "story_5_title",
            prerequisiteLettersCount = 0,
            prerequisiteLetters = listOf("ر", "ب", "ك"),
            targetVocabIds = listOf("v_kitab", "v_bayt", "v_batta"),
            badgeId = "story_badge_small_reader",
            pages = listOf(
                page(
                    "story_5", 1,
                    "دَخَلَ رُوبُو غُرْفَةَ الْأَلْعَابِ يَبْحَثُ عَنْ حَرْفِ الْبَاءِ (ب).",
                    listOf("دَخَلَ", "رُوبُو", "غُرْفَةَ", "يَبْحَثُ", "حَرْفِ", "الْبَاءِ"),
                    listOf("v_kitab"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.ROBOT_WORKSHOP,
                        characters = listOf("robo"),
                        propKeys = listOf("بَيْتٌ", "كِتَابٌ"),
                        interactiveProp = StoryInteractivePropKind.ROBO_FIND_LETTER,
                        interactiveLabelAr = "سَاعِدْ رُوبُو فِي الْبَحْثِ عَنْ حَرْفِ (ب)",
                        focusLetterChar = "ب"
                    )
                ),
                page(
                    "story_5", 2,
                    "نَظَرَ رُوبُو تَحْتَ الْكِتَابِ، فَوَجَدَ كَلِمَةَ (بَيْتٌ) تَبْدَأُ بِالْبَاءِ!",
                    listOf("نَظَرَ", "رُوبُو", "الْكِتَابِ", "بَيْتٌ", "تَبْدَأُ", "بِالْبَاءِ"),
                    listOf("v_kitab", "v_bayt"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.COZY_HOME,
                        characters = listOf("robo"),
                        propKeys = listOf("بَيْتٌ", "كِتَابٌ"),
                        interactiveProp = StoryInteractivePropKind.OPEN_DOOR,
                        interactiveLabelAr = "افْتَحْ بَابَ الْبَيْتِ لِرُوبُو",
                        focusLetterChar = "ب"
                    )
                ),
                page(
                    "story_5", 3,
                    "وَجَدَ رُوبُو بِجَانِبِ الْبُحَيْرَةِ لُعْبَةَ (بَطَّةٍ) جَمِيلَةٍ!",
                    listOf("وَجَدَ", "رُوبُو", "بَطَّةٍ", "جَمِيلَةٍ"),
                    listOf("v_batta"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.DUCK_LAKE,
                        characters = listOf("robo", "بَطَّةٌ"),
                        propKeys = listOf("بَطَّةٌ"),
                        interactiveProp = StoryInteractivePropKind.DUCK_SWIM,
                        interactiveLabelAr = "تَتَحَرَّكُ الْبَطَّةُ مَعَ رُوبُو",
                        focusLetterChar = "ب"
                    )
                ),
                page(
                    "story_5", 4,
                    "فَرِحَ رُوبُو وَأَضَاءَ شَاشَتَهُ بِحَرْفِ الْبَاءِ السَّعِيدِ!",
                    listOf("فَرِحَ", "رُوبُو", "وَأَضَاءَ", "شَاشَتَهُ", "بِحَرْفِ", "الْبَاءِ"),
                    listOf("v_batta", "v_bayt"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.ROBOT_WORKSHOP,
                        characters = listOf("robo", "zaid"),
                        propKeys = listOf("كِتَابٌ", "بَيْتٌ"),
                        interactiveProp = StoryInteractivePropKind.ROBO_FIND_LETTER,
                        interactiveLabelAr = "أَضِئْ شَاشَةَ رُوبُو بِحَرْفِ (ب)",
                        focusLetterChar = "ب"
                    )
                )
            ),
            questions = listOf(
                mcq(
                    "story_5", 1, StoryQuestionType.OBJECT,
                    "عَنْ أَيِّ حَرْفٍ كَانَ رُوبُو يَبْحَثُ؟",
                    "الْكَلِمَاتُ كَانَتْ: بَيْتٌ وَ بَطَّةٌ!",
                    listOf(
                        StoryQuizOption("s5_q1_b", "حَرْفُ السِّينِ (س)", "سَمَكَةٌ", isCorrect = false),
                        StoryQuizOption("s5_q1_a", "حَرْفُ الْبَاءِ (ب)", "بَطَّةٌ", isCorrect = true),
                        StoryQuizOption("s5_q1_c", "حَرْفُ الْمِيمِ (م)", "مَوْزٌ", isCorrect = false)
                    )
                ),
                mcq(
                    "story_5", 2, StoryQuestionType.SETTING,
                    "أَيْنَ وَجَدَ رُوبُو كَلِمَةَ (بَيْتٌ)؟",
                    "نَظَرَ رُوبُو تَحْتَ شَيْءٍ نَقْرَأُ فِيهِ!",
                    listOf(
                        StoryQuizOption("s5_q2_b", "فِي الْقَصْرِ الْفَضَائِيِّ", "space", isCorrect = false),
                        StoryQuizOption("s5_q2_c", "فَوْقَ الْقِطَارِ", "قِطَارٌ", isCorrect = false),
                        StoryQuizOption("s5_q2_a", "تَحْتَ الْكِتَابِ", "كِتَابٌ", isCorrect = true)
                    ),
                    linkedVocabId = "v_kitab"
                )
            )
        ),

        StoryBookSpec(
            id = "story_6",
            titleAr = "النَّحْلَةُ وَالزَّهْرَةُ الصَّفْرَاءُ",
            shortDescriptionAr = "رِحْلَةُ نَحْلَةٍ نَشِيطَةٍ تَصْنَعُ الْعَسَلَ اللَّذِيذَ",
            level = StoryLevel.LEVEL_1,
            themeColorHex = 0xFFEAB308,
            coverBadgeKey = "نَحْلَةٌ",
            coverBackdrop = StoryBackdropKind.FOREST_MEADOW,
            coverAudioClipId = "story_6_title",
            prerequisiteLettersCount = 0,
            prerequisiteLetters = listOf("ن", "و", "ش"),
            targetVocabIds = listOf("v_nahla", "v_warda", "v_shams"),
            badgeId = "story_badge_small_reader",
            pages = listOf(
                page(
                    "story_6", 1,
                    "أَشْرَقَتِ الشَّمْسُ الدَّافِئَةُ عَلَى بُسْتَانِ الْأَزْهَارِ.",
                    listOf("أَشْرَقَتِ", "الشَّمْسُ", "الدَّافِئَةُ", "الْأَزْهَارِ"),
                    listOf("v_shams", "v_warda"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.FOREST_MEADOW,
                        characters = listOf("نَحْلَةٌ"),
                        propKeys = listOf("شَمْسٌ", "وَرْدَةٌ"),
                        interactiveProp = StoryInteractivePropKind.BUTTERFLY_FLIGHT,
                        interactiveLabelAr = "فَرَاشَةُ الصَّبَاحِ تُرَحِّبُ بِالنَّحْلَةِ"
                    )
                ),
                page(
                    "story_6", 2,
                    "طَارَتِ النَّحْلَةُ النَّشِيطَةُ إِلَى زَهْرَةٍ صَفْرَاءَ جَمِيلَةٍ.",
                    listOf("طَارَتِ", "النَّحْلَةُ", "إِلَى", "زَهْرَةٍ", "صَفْرَاءَ"),
                    listOf("v_nahla", "v_warda"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.FOREST_MEADOW,
                        characters = listOf("نَحْلَةٌ"),
                        propKeys = listOf("وَرْدَةٌ", "أَصْفَرُ"),
                        interactiveProp = StoryInteractivePropKind.MOVABLE_PROP,
                        interactiveLabelAr = "قَرِّبِ النَّحْلَةَ مِنَ الزَّهْرَةِ الصَّفْرَاءِ"
                    )
                ),
                page(
                    "story_6", 3,
                    "جَمَعَتِ النَّحْلَةُ الرَّحِيقَ اللَّطِيفَ لِتَصْنَعَ عَسَلًا حُلْوًا.",
                    listOf("جَمَعَتِ", "النَّحْلَةُ", "الرَّحِيقَ", "عَسَلًا"),
                    listOf("v_nahla"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.FOREST_MEADOW,
                        characters = listOf("نَحْلَةٌ", "فَرَاشَةٌ"),
                        propKeys = listOf("وَرْدَةٌ"),
                        interactiveProp = StoryInteractivePropKind.BIRD_FLAP,
                        interactiveLabelAr = "رَفْرِفْ يَا عُصْفُورَ الْبُسْتَانِ"
                    )
                ),
                page(
                    "story_6", 4,
                    "شَكَرَتْ سَارَةُ النَّحْلَةَ عَلَى الْعَسَلِ الصَّافِي الْمُفِيدِ!",
                    listOf("شَكَرَتْ", "سَارَةُ", "النَّحْلَةَ", "الْعَسَلِ", "الْمُفِيدِ"),
                    listOf("v_nahla"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.COZY_HOME,
                        characters = listOf("sara", "نَحْلَةٌ"),
                        propKeys = listOf("وَرْدَةٌ", "خُبْزٌ"),
                        interactiveProp = StoryInteractivePropKind.OPEN_DOOR,
                        interactiveLabelAr = "افْتَحْ نَافِذَةَ الْبَيْتِ لِلنَّحْلَةِ"
                    )
                )
            ),
            questions = listOf(
                mcq(
                    "story_6", 1, StoryQuestionType.CHARACTER,
                    "مَنْ جَمَعَتِ الرَّحِيقَ لِتَصْنَعَ الْعَسَلَ؟",
                    "إِنَّهَا حَشَرَةٌ نَشِيطَةٌ تُحِبُّ الْأَزْهَارَ!",
                    listOf(
                        StoryQuizOption("s6_q1_a", "النَّحْلَةُ النَّشِيطَةُ", "نَحْلَةٌ", isCorrect = true),
                        StoryQuizOption("s6_q1_b", "السَّمَكَةُ السَّرِيعَةُ", "سَمَكَةٌ", isCorrect = false),
                        StoryQuizOption("s6_q1_c", "الدُّبُّ الْكَبِيرُ", "دُبٌّ", isCorrect = false)
                    ),
                    linkedVocabId = "v_nahla"
                ),
                mcq(
                    "story_6", 2, StoryQuestionType.SENTENCE_MEANING,
                    "مَا مَعْنَى جُمْلَةِ (أَشْرَقَتِ الشَّمْسُ الدَّافِئَةُ)؟",
                    "الشَّمْسُ تَظْهَرُ فِي النَّهَارِ وَتَنْشُرُ الضَّوْءَ وَالدِّفْءَ!",
                    listOf(
                        StoryQuizOption("s6_q2_b", "جَاءَ اللَّيْلُ وَنَامَ الْجَمِيعُ", "night", isCorrect = false),
                        StoryQuizOption("s6_q2_a", "طَلَعَتِ الشَّمْسُ وَنَشَرَتِ النُّورَ", "شَمْسٌ", isCorrect = true),
                        StoryQuizOption("s6_q2_c", "سَقَطَ الثَّلْجُ الْبَارِدُ", "أَزْرَقُ", isCorrect = false)
                    ),
                    linkedVocabId = "v_shams"
                )
            )
        ),

        StoryBookSpec(
            id = "story_7",
            titleAr = "يَوْمُ السُّوقِ الْجَمِيلِ",
            shortDescriptionAr = "تَسَوُّقُ زَيْدٍ مَعَ وَالِدِهِ لِشِرَاءِ الْفَوَاكِهِ",
            level = StoryLevel.LEVEL_1,
            themeColorHex = 0xFFFB923C,
            coverBadgeKey = "supermarket",
            coverBackdrop = StoryBackdropKind.MARKET_SHOP,
            coverAudioClipId = "story_7_title",
            prerequisiteLettersCount = 0,
            prerequisiteLetters = listOf("س", "م", "ج"),
            targetVocabIds = listOf("v_suq", "v_mawz", "v_jazar"),
            badgeId = "story_badge_small_reader",
            decorRewardId = "decor_butterfly",
            pages = listOf(
                page(
                    "story_7", 1,
                    "ذَهَبَ زَيْدٌ إِلَى السُّوقِ الْقَرِيبِ يَحْمِلُ سَلَّةً زَرْقَاءَ.",
                    listOf("ذَهَبَ", "زَيْدٌ", "السُّوقِ", "سَلَّةً", "زَرْقَاءَ"),
                    listOf("v_suq"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.MARKET_SHOP,
                        characters = listOf("zaid"),
                        propKeys = listOf("سُوقٌ", "أَزْرَقُ"),
                        interactiveProp = StoryInteractivePropKind.MOVABLE_PROP,
                        interactiveLabelAr = "حَرِّكْ عَرَبَةَ التَّسَوُّقِ"
                    )
                ),
                page(
                    "story_7", 2,
                    "اخْتَارَ زَيْدٌ مَوْزًا أَصْفَرَ وَجَزَرًا طَازَجًا.",
                    listOf("اخْتَارَ", "زَيْدٌ", "مَوْزًا", "أَصْفَرَ", "وَجَزَرًا"),
                    listOf("v_mawz", "v_jazar"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.MARKET_SHOP,
                        characters = listOf("zaid"),
                        propKeys = listOf("مَوْزٌ", "جَزَرٌ"),
                        interactiveProp = StoryInteractivePropKind.ROBO_FIND_LETTER,
                        interactiveLabelAr = "رُوبُو يُسَاعِدُ زَيْدًا فِي السُّوقِ",
                        focusLetterChar = "م"
                    )
                ),
                page(
                    "story_7", 3,
                    "أَضَافَ زَيْدٌ خُبْزًا دَافِئًا وَحَلِيبًا مُفِيدًا لِلْعَائِلَةِ.",
                    listOf("أَضَافَ", "خُبْزًا", "دَافِئًا", "وَحَلِيبًا", "مُفِيدًا"),
                    listOf("v_khubz", "v_haleeb"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.MARKET_SHOP,
                        characters = listOf("zaid"),
                        propKeys = listOf("خُبْزٌ", "حَلِيبٌ"),
                        interactiveProp = StoryInteractivePropKind.MOVABLE_PROP,
                        interactiveLabelAr = "ضَعِ الْخُبْزَ وَالْحَلِيبَ فِي السَّلَّةِ"
                    )
                ),
                page(
                    "story_7", 4,
                    "عَادَ زَيْدٌ إِلَى الْبَيْتِ مَسْرُورًا بِطَعَامٍ صِحِّيٍّ!",
                    listOf("عَادَ", "زَيْدٌ", "الْبَيْتِ", "مَسْرُورًا", "صِحِّيٍّ"),
                    listOf("v_bayt"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.COZY_HOME,
                        characters = listOf("zaid", "sara"),
                        propKeys = listOf("بَيْتٌ", "مَوْزٌ"),
                        interactiveProp = StoryInteractivePropKind.OPEN_DOOR,
                        interactiveLabelAr = "افْتَحْ بَابَ الْبَيْتِ بِفَرَحٍ"
                    )
                )
            ),
            questions = listOf(
                mcq(
                    "story_7", 1, StoryQuestionType.SETTING,
                    "إِلَى أَيْنَ ذَهَبَ زَيْدٌ لِيَشْتَرِيَ الْمَوْزَ وَالْجَزَرَ؟",
                    "الْمَكَانُ الَّذِي نَشْتَرِي مِنْهُ الطَّعَامَ الطَّازَجَ!",
                    listOf(
                        StoryQuizOption("s7_q1_b", "إِلَى الْقَمَرِ", "space", isCorrect = false),
                        StoryQuizOption("s7_q1_c", "إِلَى الْبُحَيْرَةِ", "بَطَّةٌ", isCorrect = false),
                        StoryQuizOption("s7_q1_a", "إِلَى السُّوقِ", "سُوقٌ", isCorrect = true)
                    ),
                    linkedVocabId = "v_suq"
                ),
                mcq(
                    "story_7", 2, StoryQuestionType.WORD_IMAGE_MATCH,
                    "طَابِقِ الْكَلِمَةَ بِالصُّورَةِ: جَزَرٌ",
                    "لَوْنُهُ بُرْتُقَالِيٌّ وَيُحِبُّهُ الْأَرْنَبُ!",
                    listOf(
                        StoryQuizOption("s7_q2_a", "جَزَرٌ", "جَزَرٌ", isCorrect = true),
                        StoryQuizOption("s7_q2_b", "خِيَارٌ", "خِيَارٌ", isCorrect = false),
                        StoryQuizOption("s7_q2_c", "كُرَةٌ", "كُرَةٌ", isCorrect = false)
                    ),
                    linkedVocabId = "v_jazar"
                )
            )
        ),

        StoryBookSpec(
            id = "story_8",
            titleAr = "الْبَيْتُ الدَّافِئُ",
            shortDescriptionAr = "تَعَاوُنُ سَارَةَ وَزَيْدٍ فِي تَرْتِيبِ غُرْفَتِهِمَا",
            level = StoryLevel.LEVEL_1,
            themeColorHex = 0xFF6366F1,
            coverBadgeKey = "بَيْتٌ",
            coverBackdrop = StoryBackdropKind.COZY_HOME,
            coverAudioClipId = "story_8_title",
            prerequisiteLettersCount = 0,
            prerequisiteLetters = listOf("ب", "د", "ك"),
            targetVocabIds = listOf("v_bayt", "v_daftar", "v_qalam"),
            badgeId = "story_badge_small_reader",
            pages = listOf(
                page(
                    "story_8", 1,
                    "فِي الصَّبَاحِ، رَتَّبَ زَيْدٌ السَّرِيرَ وَفَتَحَ السَّتَائِرَ.",
                    listOf("الصَّبَاحِ", "رَتَّبَ", "زَيْدٌ", "وَفَتَحَ"),
                    listOf("v_bayt"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.COZY_HOME,
                        characters = listOf("zaid"),
                        propKeys = listOf("بَيْتٌ", "شَمْسٌ"),
                        interactiveProp = StoryInteractivePropKind.OPEN_DOOR,
                        interactiveLabelAr = "افْتَحْ نَافِذَةَ الصَّبَاحِ"
                    )
                ),
                page(
                    "story_8", 2,
                    "وَضَعَتْ سَارَةُ الدَّفْتَرَ وَالْقَلَمَ عَلَى الطَّاوِلَةِ بِنِظَامٍ.",
                    listOf("وَضَعَتْ", "سَارَةُ", "الدَّفْتَرَ", "وَالْقَلَمَ", "بِنِظَامٍ"),
                    listOf("v_daftar", "v_qalam"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.COZY_HOME,
                        characters = listOf("sara"),
                        propKeys = listOf("دَفْتَرٌ", "قَلَمٌ"),
                        interactiveProp = StoryInteractivePropKind.MOVABLE_PROP,
                        interactiveLabelAr = "ضَعِ الدَّفْتَرَ وَالْقَلَمَ فِي مَكَانِهِمَا"
                    )
                ),
                page(
                    "story_8", 3,
                    "سَقَتْ سَارَةُ الزَّهْرَةَ الصَّغِيرَةَ عِنْدَ الشُّبَّاكِ.",
                    listOf("سَقَتْ", "سَارَةُ", "الزَّهْرَةَ", "عِنْدَ", "الشُّبَّاكِ"),
                    listOf("v_warda"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.COZY_HOME,
                        characters = listOf("sara"),
                        propKeys = listOf("وَرْدَةٌ"),
                        interactiveProp = StoryInteractivePropKind.BUTTERFLY_FLIGHT,
                        interactiveLabelAr = "فَرَاشَةٌ جَمِيلَةٌ تَزُورُ الشُّبَّاكَ"
                    )
                ),
                page(
                    "story_8", 4,
                    "أَصْبَحَ الْبَيْتُ نَظِيفًا وَدَافِئًا، وَشَعَرَ الْجَمِيعُ بِالْفَخْرِ!",
                    listOf("أَصْبَحَ", "الْبَيْتُ", "نَظِيفًا", "وَدَافِئًا", "بِالْفَخْرِ"),
                    listOf("v_bayt"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.COZY_HOME,
                        characters = listOf("zaid", "sara", "robo"),
                        propKeys = listOf("بَيْتٌ", "كِتَابٌ"),
                        interactiveProp = StoryInteractivePropKind.BIRD_FLAP,
                        interactiveLabelAr = "يُغَرِّدُ الْعُصْفُورُ لِلْبَيْتِ النَّظِيفِ"
                    )
                )
            ),
            questions = listOf(
                mcq(
                    "story_8", 1, StoryQuestionType.EVENT,
                    "مَاذَا وَضَعَتْ سَارَةُ عَلَى الطَّاوِلَةِ؟",
                    "تَذَكَّرْ أَدَوَاتِ الْكِتَابَةِ الَّتِي نَسْتَخْدِمُهَا فِي الدَّرْسِ!",
                    listOf(
                        StoryQuizOption("s8_q1_b", "السَّفِينَةَ وَالسَّمَكَةَ", "سَفِينَةٌ", isCorrect = false),
                        StoryQuizOption("s8_q1_a", "الدَّفْتَرَ وَالْقَلَمَ", "دَفْتَرٌ", isCorrect = true),
                        StoryQuizOption("s8_q1_c", "الْبَالُونَ وَالطَّبْلَ", "balloon", isCorrect = false)
                    ),
                    linkedVocabId = "v_daftar"
                ),
                mcq(
                    "story_8", 2, StoryQuestionType.CHARACTER,
                    "مَنْ رَتَّبَ السَّرِيرَ فِي الصَّبَاحِ؟",
                    "هُوَ أَخُو سَارَةَ الَّذِي اسْتَيْقَظَ نَشِيطًا!",
                    listOf(
                        StoryQuizOption("s8_q2_b", "الْجَمَلُ", "جَمَلٌ", isCorrect = false),
                        StoryQuizOption("s8_q2_c", "الصَّقْرُ", "صَقْرٌ", isCorrect = false),
                        StoryQuizOption("s8_q2_a", "زَيْدٌ", "zaid", isCorrect = true)
                    )
                )
            )
        ),

        // ==================== LEVEL 2 (7 Stories, 4-6 pages) ====================
        StoryBookSpec(
            id = "story_9",
            titleAr = "رِحْلَةُ سَارَةَ إِلَى حَدِيقَةِ الْحَيَوَانِ",
            shortDescriptionAr = "تَعَرَّفْ مَعَ سَارَةَ عَلَى الزَّرَافَةِ وَالْجَمَلِ وَالْفِيلِ",
            level = StoryLevel.LEVEL_2,
            themeColorHex = 0xFF16A34A,
            coverBadgeKey = "زَرَافَةٌ",
            coverBackdrop = StoryBackdropKind.ANIMAL_RESCUE_WOODS,
            coverAudioClipId = "story_9_title",
            prerequisiteLettersCount = 4,
            prerequisiteLetters = listOf("ز", "ج", "ف", "أ"),
            targetVocabIds = listOf("v_zarafa", "v_jamal", "v_feel"),
            badgeId = "story_badge_adventurer",
            decorRewardId = "decor_robo_lamp",
            pages = listOf(
                page(
                    "story_9", 1,
                    "انْطَلَقَتْ سَارَةُ مَعَ أُسْرَتِهَا فِي رِحْلَةٍ مُمْتِعَةٍ إِلَى حَدِيقَةِ الْحَيَوَانِ.",
                    listOf("انْطَلَقَتْ", "سَارَةُ", "رِحْلَةٍ", "حَدِيقَةِ", "الْحَيَوَانِ"),
                    listOf("v_zarafa"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.ANIMAL_RESCUE_WOODS,
                        characters = listOf("sara"),
                        propKeys = listOf("شَجَرَةٌ", "سَيَّارَةٌ"),
                        interactiveProp = StoryInteractivePropKind.OPEN_DOOR,
                        interactiveLabelAr = "افْتَحْ بَوَّابَةَ حَدِيقَةِ الْحَيَوَانِ"
                    )
                ),
                page(
                    "story_9", 2,
                    "شَاهَدَتْ سَارَةُ زَرَافَةً طَوِيلَةً تَأْكُلُ أَوْرَاقَ الشَّجَرِ الْخَضْرَاءَ.",
                    listOf("شَاهَدَتْ", "زَرَافَةً", "طَوِيلَةً", "تَأْكُلُ", "الشَّجَرِ"),
                    listOf("v_zarafa", "v_shajara"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.FOREST_MEADOW,
                        characters = listOf("sara", "زَرَافَةٌ"),
                        propKeys = listOf("شَجَرَةٌ"),
                        interactiveProp = StoryInteractivePropKind.MOVABLE_PROP,
                        interactiveLabelAr = "قَدِّمْ أَوْرَاقَ الشَّجَرِ لِلزَّرَافَةِ"
                    )
                ),
                page(
                    "story_9", 3,
                    "ثُمَّ رَأَتْ فِيلًا كَبِيرًا يَرُشُّ الْمَاءَ بِخُرْطُومِهِ الطَّوِيلِ بِلُطْفٍ.",
                    listOf("رَأَتْ", "فِيلًا", "كَبِيرًا", "يَرُشُّ", "الْمَاءَ"),
                    listOf("v_feel"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.DUCK_LAKE,
                        characters = listOf("فِيلٌ", "sara"),
                        propKeys = listOf("بَطَّةٌ"),
                        interactiveProp = StoryInteractivePropKind.DUCK_SWIM,
                        interactiveLabelAr = "مَرَحٌ فِي الْمَاءِ مَعَ الْفِيلِ"
                    )
                ),
                page(
                    "story_9", 4,
                    "وَقَفَتْ سَارَةُ أَمَامَ الْجَمَلِ الصَّبُورِ وَقَالَتْ: مَا أَجْمَلَ حَرْفَ الْجِيمِ!",
                    listOf("وَقَفَتْ", "أَمَامَ", "الْجَمَلِ", "حَرْفَ", "الْجِيمِ"),
                    listOf("v_jamal"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.ANIMAL_RESCUE_WOODS,
                        characters = listOf("sara", "جَمَلٌ"),
                        propKeys = listOf("جَمَلٌ"),
                        interactiveProp = StoryInteractivePropKind.ROBO_FIND_LETTER,
                        interactiveLabelAr = "اكْتَشِفْ حَرْفَ (ج) مَعَ الْجَمَلِ",
                        focusLetterChar = "ج"
                    )
                ),
                page(
                    "story_9", 5,
                    "دَوَّنَتْ سَارَةُ أَسْمَاءَ الْحَيَوَانَاتِ فِي دَفْتَرِهَا وَعَادَتْ سَعِيدَةً!",
                    listOf("دَوَّنَتْ", "سَارَةُ", "الْحَيَوَانَاتِ", "دَفْتَرِهَا", "سَعِيدَةً"),
                    listOf("v_daftar"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.COZY_HOME,
                        characters = listOf("sara", "robo"),
                        propKeys = listOf("دَفْتَرٌ", "قَلَمٌ"),
                        interactiveProp = StoryInteractivePropKind.BUTTERFLY_FLIGHT,
                        interactiveLabelAr = "فَرَاشَةُ الذِّكْرَيَاتِ السَّعِيدَةِ"
                    )
                )
            ),
            questions = listOf(
                mcq(
                    "story_9", 1, StoryQuestionType.CHARACTER,
                    "مَنِ الْحَيَوَانُ الطَّوِيلُ الَّذِي أَكَلَ أَوْرَاقَ الشَّجَرِ؟",
                    "عُنُقُهَا طَوِيلٌ جِدًّا وَتَصِلُ إِلَى أَعْلَى الشَّجَرِ!",
                    listOf(
                        StoryQuizOption("s9_q1_a", "الزَّرَافَةُ", "زَرَافَةٌ", isCorrect = true),
                        StoryQuizOption("s9_q1_b", "السَّمَكَةُ", "سَمَكَةٌ", isCorrect = false),
                        StoryQuizOption("s9_q1_c", "الضِّفْدَعُ", "ضِفْدَعٌ", isCorrect = false)
                    ),
                    linkedVocabId = "v_zarafa"
                ),
                mcq(
                    "story_9", 2, StoryQuestionType.OBJECT,
                    "أَيْنَ كَتَبَتْ سَارَةُ أَسْمَاءَ الْحَيَوَانَاتِ؟",
                    "اسْتَخْدَمَتْهُ لِلتَّدْوِينِ وَالْكِتَابَةِ!",
                    listOf(
                        StoryQuizOption("s9_q2_b", "فِي الطَّبَقِ", "خُبْزٌ", isCorrect = false),
                        StoryQuizOption("s9_q2_a", "فِي دَفْتَرِهَا", "دَفْتَرٌ", isCorrect = true),
                        StoryQuizOption("s9_q2_c", "فَوْقَ السَّمَاءِ", "شَمْسٌ", isCorrect = false)
                    ),
                    linkedVocabId = "v_daftar"
                ),
                seqQuestion(
                    "story_9", 3,
                    "رَتِّبِ الْحَيَوَانَاتِ كَمَا شَاهَدَتْهَا سَارَةُ فِي الرِّحْلَةِ:",
                    "زَارَتِ الزَّرَافَةَ أَوَّلًا، ثُمَّ الْفِيلَ، ثُمَّ الْجَمَلَ!",
                    listOf(
                        StoryQuizOption("s9_seq_1", "الزَّرَافَةُ الطَّوِيلَةُ", "زَرَافَةٌ", isCorrect = true),
                        StoryQuizOption("s9_seq_2", "الْفِيلُ مَعَ الْمَاءِ", "فِيلٌ", isCorrect = true),
                        StoryQuizOption("s9_seq_3", "الْجَمَلُ الصَّبُورُ", "جَمَلٌ", isCorrect = true)
                    )
                )
            )
        ),

        StoryBookSpec(
            id = "story_10",
            titleAr = "سِبَاقُ السَّيَّارَاتِ الْمُلَوَّنَةِ",
            shortDescriptionAr = "سِبَاقٌ وَدِّيٌّ بَيْنَ السَّيَّارَاتِ بِالتَّعَاوُنِ وَالْحُرُوفِ",
            level = StoryLevel.LEVEL_2,
            themeColorHex = 0xFF2563EB,
            coverBadgeKey = "سَيَّارَةٌ",
            coverBackdrop = StoryBackdropKind.CITY_STREET,
            coverAudioClipId = "story_10_title",
            prerequisiteLettersCount = 4,
            prerequisiteLetters = listOf("س", "ط", "ق", "خ"),
            targetVocabIds = listOf("v_sayyara", "v_tareeq", "v_ahmar", "v_azraq"),
            badgeId = "story_badge_adventurer",
            pages = listOf(
                page(
                    "story_10", 1,
                    "تَجَمَّعَتْ ثَلَاثُ سَيَّارَاتٍ مُلَوَّنَةٍ فِي مَضْمَارِ الْمَدِينَةِ الْكَبِيرِ.",
                    listOf("ثَلَاثُ", "سَيَّارَاتٍ", "مُلَوَّنَةٍ", "الْمَدِينَةِ"),
                    listOf("v_sayyara", "v_thalatha"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.CITY_STREET,
                        characters = listOf("zaid"),
                        propKeys = listOf("سَيَّارَةٌ", "طَرِيقٌ"),
                        interactiveProp = StoryInteractivePropKind.MOVABLE_PROP,
                        interactiveLabelAr = "حَرِّكِ السَّيَّارَةَ عَلَى خَطِّ الْبِدَايَةِ"
                    )
                ),
                page(
                    "story_10", 2,
                    "انْطَلَقَتِ السَّيَّارَةُ الْحَمْرَاءُ تَقْرَأُ لَافِتَةَ الطَّرِيقِ: حَرْفُ السِّينِ (س).",
                    listOf("انْطَلَقَتِ", "السَّيَّارَةُ", "الْحَمْرَاءُ", "الطَّرِيقِ", "السِّينِ"),
                    listOf("v_sayyara", "v_ahmar", "v_tareeq"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.CITY_STREET,
                        characters = listOf("robo"),
                        propKeys = listOf("سَيَّارَةٌ", "أَحْمَرُ"),
                        interactiveProp = StoryInteractivePropKind.ROBO_FIND_LETTER,
                        interactiveLabelAr = "اضْغَطْ لِتُضِيءَ إِشَارَةُ السِّينِ (س)",
                        focusLetterChar = "س"
                    )
                ),
                page(
                    "story_10", 3,
                    "تَوَقَّفَتِ السَّيَّارَةُ الزَّرْقَاءُ لِتَسْمَحَ لِسُلَحْفَاةٍ صَغِيرَةٍ بِالْعُبُورِ.",
                    listOf("تَوَقَّفَتِ", "الزَّرْقَاءُ", "لِسُلَحْفَاةٍ", "بِالْعُبُورِ"),
                    listOf("v_azraq"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.CITY_STREET,
                        characters = listOf("zaid", "بَطَّةٌ"),
                        propKeys = listOf("سَيَّارَةٌ", "أَزْرَقُ"),
                        interactiveProp = StoryInteractivePropKind.BUTTERFLY_FLIGHT,
                        interactiveLabelAr = "تَطِيرُ الْفَرَاشَةُ فَوْقَ مَعْبَرِ الْأَمَانِ"
                    )
                ),
                page(
                    "story_10", 4,
                    "وَصَلَتِ السَّيَّارَاتُ كُلُّهَا إِلَى خَطِّ النِّهَايَةِ بِسَلَامٍ وَفَرَحٍ!",
                    listOf("وَصَلَتِ", "السَّيَّارَاتُ", "خَطِّ", "النِّهَايَةِ", "بِسَلَامٍ"),
                    listOf("v_sayyara", "v_tareeq"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.CITY_STREET,
                        characters = listOf("zaid", "sara"),
                        propKeys = listOf("سَيَّارَةٌ", "trophy"),
                        interactiveProp = StoryInteractivePropKind.BIRD_FLAP,
                        interactiveLabelAr = "احْتَفِلْ مَعَ الطُّيُورِ عِنْدَ خَطِّ النِّهَايَةِ"
                    )
                )
            ),
            questions = listOf(
                mcq(
                    "story_10", 1, StoryQuestionType.EVENT,
                    "لِمَاذَا تَوَقَّفَتِ السَّيَّارَةُ الزَّرْقَاءُ فِي الطَّرِيقِ؟",
                    "كُلُّ بَطَلٍ يُسَاعِدُ الْكَائِنَاتِ الصَّغِيرَةَ عِنْدَ الْعُبُورِ!",
                    listOf(
                        StoryQuizOption("s10_q1_b", "لِتَشْتَرِيَ الْحَلِيبَ", "حَلِيبٌ", isCorrect = false),
                        StoryQuizOption("s10_q1_c", "لِتَنَامَ فِي الْمَدْرَسَةِ", "مَدْرَسَةٌ", isCorrect = false),
                        StoryQuizOption("s10_q1_a", "لِتَعْبُرَ السُّلَحْفَاةُ الصَّغِيرَةُ", "سَيَّارَةٌ", isCorrect = true)
                    )
                ),
                mcq(
                    "story_10", 2, StoryQuestionType.SENTENCE_COMPLETION,
                    "أَكْمِلِ الْجُمْلَةَ: تَجَمَّعَتْ ثَلَاثُ سَيَّارَاتٍ مُلَوَّنَةٍ فِي مَضْمَارِ ____.",
                    "أَيْنَ أُقِيمَ السِّبَاقُ؟",
                    listOf(
                        StoryQuizOption("s10_q2_a", "الْمَدِينَةِ", "city", isCorrect = true),
                        StoryQuizOption("s10_q2_b", "الْبُحَيْرَةِ", "بَطَّةٌ", isCorrect = false),
                        StoryQuizOption("s10_q2_c", "الْفَضَاءِ", "space", isCorrect = false)
                    )
                ),
                mcq(
                    "story_10", 3, StoryQuestionType.WORD_IMAGE_MATCH,
                    "اخْتَرْ صُورَةَ: سَيَّارَةٌ",
                    "لَهَا عَجَلَاتٌ وَتَسِيرُ عَلَى الطَّرِيقِ!",
                    listOf(
                        StoryQuizOption("s10_q3_b", "قِطَارٌ", "قِطَارٌ", isCorrect = false),
                        StoryQuizOption("s10_q3_a", "سَيَّارَةٌ", "سَيَّارَةٌ", isCorrect = true),
                        StoryQuizOption("s10_q3_c", "طَيَّارَةٌ", "طَيَّارَةٌ", isCorrect = false)
                    ),
                    linkedVocabId = "v_sayyara"
                )
            )
        ),

        StoryBookSpec(
            id = "story_11",
            titleAr = "قِطَارُ الْمَدِينَةِ السَّرِيعُ",
            shortDescriptionAr = "يَجْمَعُ الْقِطَارُ كَلِمَاتِ الْحُرُوفِ بَيْنَ الْمَحَطَّاتِ",
            level = StoryLevel.LEVEL_2,
            themeColorHex = 0xFFDC2626,
            coverBadgeKey = "قِطَارٌ",
            coverBackdrop = StoryBackdropKind.CITY_STREET,
            coverAudioClipId = "story_11_title",
            prerequisiteLettersCount = 4,
            prerequisiteLetters = listOf("ق", "ط", "م", "ك"),
            targetVocabIds = listOf("v_qitar", "v_madrasa", "v_maktaba"),
            badgeId = "story_badge_adventurer",
            pages = listOf(
                page(
                    "story_11", 1,
                    "أَطْلَقَ قِطَارُ الْمَدِينَةِ صَافِرَتَهُ اللَّطِيفَةَ: تُوتْ تُوتْ!",
                    listOf("قِطَارُ", "الْمَدِينَةِ", "صَافِرَتَهُ", "تُوتْ"),
                    listOf("v_qitar"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.CITY_STREET,
                        characters = listOf("zaid"),
                        propKeys = listOf("قِطَارٌ", "طَرِيقٌ"),
                        interactiveProp = StoryInteractivePropKind.MOVABLE_PROP,
                        interactiveLabelAr = "حَرِّكِ الْقِطَارَ عَلَى السِّكَّةِ"
                    )
                ),
                page(
                    "story_11", 2,
                    "تَوَقَّفَ الْقِطَارُ عِنْدَ مَحَطَّةِ الْمَدْرَسَةِ وَصَعِدَ الْأَطْفَالُ بِنِظَامٍ.",
                    listOf("تَوَقَّفَ", "الْقِطَارُ", "الْمَدْرَسَةِ", "الْأَطْفَالُ"),
                    listOf("v_qitar", "v_madrasa"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.CITY_STREET,
                        characters = listOf("zaid", "sara"),
                        propKeys = listOf("مَدْرَسَةٌ", "حَقِيبَةٌ"),
                        interactiveProp = StoryInteractivePropKind.OPEN_DOOR,
                        interactiveLabelAr = "افْتَحْ بَابَ عَرَبَةِ الْقِطَارِ"
                    )
                ),
                page(
                    "story_11", 3,
                    "قَرَأَ الْأَصْدِقَاءُ كَلِمَةَ (قَلَمٌ) وَكَلِمَةَ (كِتَابٌ) عَلَى الْعَرَبَاتِ.",
                    listOf("قَرَأَ", "قَلَمٌ", "كِتَابٌ", "الْعَرَبَاتِ"),
                    listOf("v_qalam", "v_kitab"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.COZY_HOME,
                        characters = listOf("sara", "robo"),
                        propKeys = listOf("قَلَمٌ", "كِتَابٌ"),
                        interactiveProp = StoryInteractivePropKind.ROBO_FIND_LETTER,
                        interactiveLabelAr = "رُوبُو يُشِيرُ إِلَى الْكَلِمَاتِ",
                        focusLetterChar = "ق"
                    )
                ),
                page(
                    "story_11", 4,
                    "وَصَلَ الْقِطَارُ إِلَى مَحَطَّةِ الْمَكْتَبَةِ الْكَبِيرَةِ فِي السَّاحَةِ.",
                    listOf("وَصَلَ", "الْقِطَارُ", "الْمَكْتَبَةِ", "السَّاحَةِ"),
                    listOf("v_qitar", "v_maktaba"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.CITY_STREET,
                        characters = listOf("zaid", "sara"),
                        propKeys = listOf("مَكْتَبَةٌ", "كِتَابٌ"),
                        interactiveProp = StoryInteractivePropKind.BIRD_FLAP,
                        interactiveLabelAr = "طَائِرٌ يَسْتَقْبِلُ الْقِطَارَ فِي الْمَحَطَّةِ"
                    )
                )
            ),
            questions = listOf(
                mcq(
                    "story_11", 1, StoryQuestionType.SETTING,
                    "إِلَى أَيْنَ وَصَلَ الْقِطَارُ فِي نِهَايَةِ الرِّحْلَةِ؟",
                    "إِنَّهُ الْمَكَانُ الَّذِي نَقْرَأُ فِيهِ الْكُتُبَ وَالْقِصَصَ!",
                    listOf(
                        StoryQuizOption("s11_q1_b", "بُحَيْرَةُ الْبَطِّ", "بَطَّةٌ", isCorrect = false),
                        StoryQuizOption("s11_q1_c", "مُخْتَبَرُ الْفَضَاءِ", "space", isCorrect = false),
                        StoryQuizOption("s11_q1_a", "مَحَطَّةُ الْمَكْتَبَةِ", "مَكْتَبَةٌ", isCorrect = true)
                    ),
                    linkedVocabId = "v_maktaba"
                ),
                mcq(
                    "story_11", 2, StoryQuestionType.OBJECT,
                    "أَيُّ كَلِمَتَيْنِ قَرَأَهُمَا الْأَصْدِقَاءُ عَلَى الْعَرَبَاتِ؟",
                    "نَسْتَخْدِمُهُمَا لِلْكِتَابَةِ وَالْقِرَاءَةِ!",
                    listOf(
                        StoryQuizOption("s11_q2_a", "قَلَمٌ وَكِتَابٌ", "قَلَمٌ", isCorrect = true),
                        StoryQuizOption("s11_q2_b", "مَوْزٌ وَعِنَبٌ", "مَوْزٌ", isCorrect = false),
                        StoryQuizOption("s11_q2_c", "ضِفْدَعٌ وَنَحْلَةٌ", "نَحْلَةٌ", isCorrect = false)
                    ),
                    linkedVocabId = "v_qalam"
                ),
                mcq(
                    "story_11", 3, StoryQuestionType.SENTENCE_MEANING,
                    "لِمَاذَا صَعِدَ الْأَطْفَالُ بِنِظَامٍ إِلَى الْقِطَارِ؟",
                    "التَّرْتِيبُ وَالنِّظَامُ يَجْعَلَانِ الرِّحْلَةَ آمِنَةً لِلْجَمِيعِ!",
                    listOf(
                        StoryQuizOption("s11_q3_b", "لِأَنَّ الْقِطَارَ كَانَ مُغْلَقًا", "قِطَارٌ", isCorrect = false),
                        StoryQuizOption("s11_q3_a", "لِكَيْ يَرْكَبُوا بِأَمَانٍ وَهُدُوءٍ", "مَدْرَسَةٌ", isCorrect = true),
                        StoryQuizOption("s11_q3_c", "لِأَنَّ السَّمَاءَ تُمْطِرُ ثَلْجًا", "أَزْرَقُ", isCorrect = false)
                    )
                )
            )
        ),

        StoryBookSpec(
            id = "story_12",
            titleAr = "إِنْقَاذُ الْعُصْفُورِ الصَّغِيرِ",
            shortDescriptionAr = "يُعِيدُ زَيْدٌ وَسَارَةُ عُصْفُورًا تَائِهًا إِلَى عُشِّهِ الدَّافِئِ",
            level = StoryLevel.LEVEL_2,
            themeColorHex = 0xFF0EA5E9,
            coverBadgeKey = "عُصْفُورٌ",
            coverBackdrop = StoryBackdropKind.ANIMAL_RESCUE_WOODS,
            coverAudioClipId = "story_12_title",
            prerequisiteLettersCount = 4,
            prerequisiteLetters = listOf("ع", "ص", "ش", "ط"),
            targetVocabIds = listOf("v_usfur", "v_shajara", "v_ushb"),
            badgeId = "story_badge_adventurer",
            pages = listOf(
                page(
                    "story_12", 1,
                    "سَمِعَتْ سَارَةُ صَوْتَ زَقْزَقَةٍ حَزِينَةٍ قُرْبَ الشَّجَرَةِ الْكَبِيرَةِ.",
                    listOf("سَمِعَتْ", "سَارَةُ", "زَقْزَقَةٍ", "الشَّجَرَةِ"),
                    listOf("v_shajara"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.ANIMAL_RESCUE_WOODS,
                        characters = listOf("sara", "عُصْفُورٌ"),
                        propKeys = listOf("شَجَرَةٌ", "عُشْبٌ"),
                        interactiveProp = StoryInteractivePropKind.BIRD_FLAP,
                        interactiveLabelAr = "اسْتَمِعْ وَاضْغَطْ عَلَى الْعُصْفُورِ الصَّغِيرِ"
                    )
                ),
                page(
                    "story_12", 2,
                    "كَانَ هُنَاكَ عُصْفُورٌ صَغِيرٌ قَدْ ضَلَّ طَرِيقَهُ عَنْ عُشِّهِ.",
                    listOf("عُصْفُورٌ", "صَغِيرٌ", "طَرِيقَهُ", "عُشِّهِ"),
                    listOf("v_usfur"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.FOREST_MEADOW,
                        characters = listOf("عُصْفُورٌ", "zaid"),
                        propKeys = listOf("عُشْبٌ", "وَرْدَةٌ"),
                        interactiveProp = StoryInteractivePropKind.MOVABLE_PROP,
                        interactiveLabelAr = "سَاعِدِ الْعُصْفُورَ بِحَنَانٍ"
                    )
                ),
                page(
                    "story_12", 3,
                    "بَحَثَ زَيْدٌ وَرُوبُو بَيْنَ الْأَغْصَانِ عَنِ الْعُشِّ، فَوَجَدَا حَرْفَ الْعَيْنِ (ع).",
                    listOf("بَحَثَ", "زَيْدٌ", "رُوبُو", "الْعُشِّ", "الْعَيْنِ"),
                    listOf("v_usfur", "v_shajara"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.ANIMAL_RESCUE_WOODS,
                        characters = listOf("zaid", "robo"),
                        propKeys = listOf("شَجَرَةٌ"),
                        interactiveProp = StoryInteractivePropKind.ROBO_FIND_LETTER,
                        interactiveLabelAr = "رُوبُو يَجِدُ حَرْفَ الْعَيْنِ (ع)",
                        focusLetterChar = "ع"
                    )
                ),
                page(
                    "story_12", 4,
                    "أَعَادَ الْأَصْدِقَاءُ الْعُصْفُورَ بِلُطْفٍ إِلَى عُشِّهِ فَوْقَ الْغُصْنِ.",
                    listOf("أَعَادَ", "الْأَصْدِقَاءُ", "الْعُصْفُورَ", "عُشِّهِ", "الْغُصْنِ"),
                    listOf("v_usfur"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.FOREST_MEADOW,
                        characters = listOf("sara", "zaid", "عُصْفُورٌ"),
                        propKeys = listOf("شَجَرَةٌ", "وَرْدَةٌ"),
                        interactiveProp = StoryInteractivePropKind.BIRD_FLAP,
                        interactiveLabelAr = "يَطِيرُ الْعُصْفُورُ فَرِحًا إِلَى عُشِّهِ"
                    )
                ),
                page(
                    "story_12", 5,
                    "غَنَّى الْعُصْفُورُ وَأُمُّهُ أَجْمَلَ الْأَلْحَانِ شُكْرًا لِزَيْدٍ وَسَارَةَ!",
                    listOf("غَنَّى", "الْعُصْفُورُ", "وَأُمُّهُ", "شُكْرًا", "لِزَيْدٍ"),
                    listOf("v_usfur"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.FOREST_MEADOW,
                        characters = listOf("عُصْفُورٌ", "sara", "zaid"),
                        propKeys = listOf("فَرَاشَةٌ", "شَمْسٌ"),
                        interactiveProp = StoryInteractivePropKind.BUTTERFLY_FLIGHT,
                        interactiveLabelAr = "تَتَرَاقَصُ الْفَرَاشَاتُ حَوْلَ الشَّجَرَةِ"
                    )
                )
            ),
            questions = listOf(
                mcq(
                    "story_12", 1, StoryQuestionType.CHARACTER,
                    "مَنِ الَّذِي ضَلَّ طَرِيقَهُ عَنْ عُشِّهِ؟",
                    "طَائِرٌ صَغِيرٌ يُزَقْزِقُ فَوْقَ الْأَشْجَارِ!",
                    listOf(
                        StoryQuizOption("s12_q1_b", "الْحِصَانُ السَّرِيعُ", "حِصَانٌ", isCorrect = false),
                        StoryQuizOption("s12_q1_c", "التِّمْسَاحُ الْأَخْضَرُ", "تِمْسَاحٌ", isCorrect = false),
                        StoryQuizOption("s12_q1_a", "الْعُصْفُورُ الصَّغِيرُ", "عُصْفُورٌ", isCorrect = true)
                    ),
                    linkedVocabId = "v_usfur"
                ),
                mcq(
                    "story_12", 2, StoryQuestionType.SETTING,
                    "أَيْنَ عَادَ الْعُصْفُورُ فِي النِّهَايَةِ؟",
                    "بَيْتُ الطُّيُورِ الدَّافِئُ فَوْقَ الشَّجَرَةِ!",
                    listOf(
                        StoryQuizOption("s12_q2_a", "إِلَى عُشِّهِ فَوْقَ الْغُصْنِ", "شَجَرَةٌ", isCorrect = true),
                        StoryQuizOption("s12_q2_b", "دَاخِلَ الثَّلَّاجَةِ", "ice_cream", isCorrect = false),
                        StoryQuizOption("s12_q2_c", "فِي مَحَطَّةِ الْقِطَارِ", "قِطَارٌ", isCorrect = false)
                    )
                ),
                seqQuestion(
                    "story_12", 3,
                    "رَتِّبْ خُطُوَاتِ إِنْقَاذِ الْعُصْفُورِ:",
                    "أَوَّلًا سَمِعُوا صَوْتَهُ، ثُمَّ بَحَثُوا عَنِ الْعُشِّ، ثُمَّ أَعَادُوهُ فَرِحًا!",
                    listOf(
                        StoryQuizOption("s12_seq_1", "سَمِعَتْ سَارَةُ زَقْزَقَةً حَزِينَةً", "عُصْفُورٌ", isCorrect = true),
                        StoryQuizOption("s12_seq_2", "بَحَثَ زَيْدٌ وَرُوبُو عَنِ الْعُشِّ", "robot_lab", isCorrect = true),
                        StoryQuizOption("s12_seq_3", "عَادَ الْعُصْفُورُ إِلَى أُمِّهِ سَعِيدًا", "شَجَرَةٌ", isCorrect = true)
                    )
                )
            )
        ),

        StoryBookSpec(
            id = "story_13",
            titleAr = "مَتْجَرُ الْآيْس كْرِيمِ السَّعِيدُ",
            shortDescriptionAr = "حِكَايَةُ خِدْمَةِ الزَّبَائِنِ بِالْأَلْوَانِ وَالنَّكَهَاتِ",
            level = StoryLevel.LEVEL_2,
            themeColorHex = 0xFFEC4899,
            coverBadgeKey = "ice_cream",
            coverBackdrop = StoryBackdropKind.ICE_CREAM_PARLOR,
            coverAudioClipId = "story_13_title",
            prerequisiteLettersCount = 4,
            prerequisiteLetters = listOf("ف", "م", "ب", "أ"),
            targetVocabIds = listOf("v_farawla", "v_mawz", "v_burtuqal"),
            badgeId = "story_badge_adventurer",
            decorRewardId = "decor_book_stack",
            pages = listOf(
                page(
                    "story_13", 1,
                    "فَتَحَتْ سَارَةُ مَتْجَرَ الْآيْس كْرِيمِ فِي يَوْمٍ صَيْفِيٍّ مُشْرِقٍ.",
                    listOf("فَتَحَتْ", "سَارَةُ", "مَتْجَرَ", "الْآيْس", "مُشْرِقٍ"),
                    listOf("v_shams"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.ICE_CREAM_PARLOR,
                        characters = listOf("sara"),
                        propKeys = listOf("ice_cream", "شَمْسٌ"),
                        interactiveProp = StoryInteractivePropKind.OPEN_DOOR,
                        interactiveLabelAr = "افْتَحْ بَابَ مَتْجَرِ الْآيْس كْرِيمِ"
                    )
                ),
                page(
                    "story_13", 2,
                    "جَاءَ الدُّبُّ اللَّطِيفُ وَطَلَبَ نَكْهَةَ الْفَرَاوْلَةِ الْحَمْرَاءِ.",
                    listOf("جَاءَ", "الدُّبُّ", "طَلَبَ", "الْفَرَاوْلَةِ", "الْحَمْرَاءِ"),
                    listOf("v_dubb", "v_farawla", "v_ahmar"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.ICE_CREAM_PARLOR,
                        characters = listOf("دُبٌّ", "sara"),
                        propKeys = listOf("فَرَاوْلَةٌ", "أَحْمَرُ"),
                        interactiveProp = StoryInteractivePropKind.MOVABLE_PROP,
                        interactiveLabelAr = "ضَعْ كُرَةَ الْفَرَاوْلَةِ فِي الْكُوبِ"
                    )
                ),
                page(
                    "story_13", 3,
                    "طَلَبَتِ الْبَطَّةُ كُوبًا بِنَكْهَةِ الْمَوْزِ الْأَصْفَرِ وَالْبُرْتُقَالِ.",
                    listOf("طَلَبَتِ", "الْبَطَّةُ", "الْمَوْزِ", "الْأَصْفَرِ", "وَالْبُرْتُقَالِ"),
                    listOf("v_batta", "v_mawz", "v_burtuqal"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.ICE_CREAM_PARLOR,
                        characters = listOf("بَطَّةٌ", "sara"),
                        propKeys = listOf("مَوْزٌ", "بُرْتُقَالٌ"),
                        interactiveProp = StoryInteractivePropKind.DUCK_SWIM,
                        interactiveLabelAr = "تَفْرَحُ الْبَطَّةُ بِالْآيْس كْرِيمِ"
                    )
                ),
                page(
                    "story_13", 4,
                    "قَدَّمَتْ سَارَةُ الطَّلَبَاتِ الصَّحِيحَةَ وَقَالَتْ: بِالْهَنَاءِ وَالشِّفَاءِ!",
                    listOf("قَدَّمَتْ", "سَارَةُ", "الطَّلَبَاتِ", "الصَّحِيحَةَ", "بِالْهَنَاءِ"),
                    listOf("v_farawla", "v_mawz"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.ICE_CREAM_PARLOR,
                        characters = listOf("sara", "دُبٌّ", "بَطَّةٌ"),
                        propKeys = listOf("ice_cream", "فَرَاوْلَةٌ"),
                        interactiveProp = StoryInteractivePropKind.BUTTERFLY_FLIGHT,
                        interactiveLabelAr = "زِينَةٌ جَمِيلَةٌ فِي الْمَتْجَرِ"
                    )
                )
            ),
            questions = listOf(
                mcq(
                    "story_13", 1, StoryQuestionType.OBJECT,
                    "مَا النَّكْهَةُ الَّتِي طَلَبَهَا الدُّبُّ اللَّطِيفُ؟",
                    "لَوْنُهَا أَحْمَرُ وَلَذِيذَةٌ!",
                    listOf(
                        StoryQuizOption("s13_q1_b", "الْخِيَارُ الْأَخْضَرُ", "خِيَارٌ", isCorrect = false),
                        StoryQuizOption("s13_q1_a", "الْفَرَاوْلَةُ الْحَمْرَاءُ", "فَرَاوْلَةٌ", isCorrect = true),
                        StoryQuizOption("s13_q1_c", "الدَّفْتَرُ الْأَزْرَقُ", "دَفْتَرٌ", isCorrect = false)
                    ),
                    linkedVocabId = "v_farawla"
                ),
                mcq(
                    "story_13", 2, StoryQuestionType.CHARACTER,
                    "مَنْ طَلَبَ آيْس كْرِيمَ الْمَوْزِ وَالْبُرْتُقَالِ؟",
                    "تَسْبَحُ فِي الْبُحَيْرَةِ عَادَةً!",
                    listOf(
                        StoryQuizOption("s13_q2_b", "الْأَسَدُ", "أَسَدٌ", isCorrect = false),
                        StoryQuizOption("s13_q2_c", "التِّمْسَاحُ", "تِمْسَاحٌ", isCorrect = false),
                        StoryQuizOption("s13_q2_a", "الْبَطَّةُ", "بَطَّةٌ", isCorrect = true)
                    ),
                    linkedVocabId = "v_batta"
                )
            )
        ),

        StoryBookSpec(
            id = "story_14",
            titleAr = "أَلْوَانُ الطَّبِيعَةِ الْجَمِيلَةِ",
            shortDescriptionAr = "اسْتِكْشَافُ الْأَحْمَرِ وَالْأَزْرَقِ وَالْأَخْضَرِ وَالْأَصْفَرِ",
            level = StoryLevel.LEVEL_2,
            themeColorHex = 0xFF14B8A6,
            coverBadgeKey = "وَرْدَةٌ",
            coverBackdrop = StoryBackdropKind.FOREST_MEADOW,
            coverAudioClipId = "story_14_title",
            prerequisiteLettersCount = 4,
            prerequisiteLetters = listOf("أ", "خ", "ز", "ش"),
            targetVocabIds = listOf("v_ahmar", "v_azraq", "v_akhdar", "v_asfar"),
            badgeId = "story_badge_adventurer",
            pages = listOf(
                page(
                    "story_14", 1,
                    "حَمَلَ زَيْدٌ عُلْبَةَ أَلْوَانٍ لِيَرْسُمَ لَوْحَةً عَنِ الطَّبِيعَةِ.",
                    listOf("حَمَلَ", "زَيْدٌ", "أَلْوَانٍ", "لَوْحَةً", "الطَّبِيعَةِ"),
                    listOf("v_qalam"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.FOREST_MEADOW,
                        characters = listOf("zaid"),
                        propKeys = listOf("قَلَمٌ", "دَفْتَرٌ"),
                        interactiveProp = StoryInteractivePropKind.MOVABLE_PROP,
                        interactiveLabelAr = "حَرِّكْ قَلَمَ الرَّسْمِ اللَّطِيفَ"
                    )
                ),
                page(
                    "story_14", 2,
                    "لَوَّنَ الْعُشْبَ وَأَوْرَاقَ الشَّجَرِ بِاللَّوْنِ الْأَخْضَرِ الزَّاهِي.",
                    listOf("لَوَّنَ", "الْعُشْبَ", "الشَّجَرِ", "الْأَخْضَرِ"),
                    listOf("v_ushb", "v_akhdar"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.FOREST_MEADOW,
                        characters = listOf("zaid"),
                        propKeys = listOf("أَخْضَرُ", "شَجَرَةٌ"),
                        interactiveProp = StoryInteractivePropKind.BUTTERFLY_FLIGHT,
                        interactiveLabelAr = "فَرَاشَةٌ فَوْقَ الْعُشْبِ الْأَخْضَرِ"
                    )
                ),
                page(
                    "story_14", 3,
                    "رَسَمَ سَمَاءً صَافِيَةً وَبُحَيْرَةً بِاللَّوْنِ الْأَزْرَقِ، وَشَمْسًا صَفْرَاءَ.",
                    listOf("سَمَاءً", "الْأَزْرَقِ", "شَمْسًا", "صَفْرَاءَ"),
                    listOf("v_azraq", "v_shams", "v_asfar"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.DUCK_LAKE,
                        characters = listOf("zaid", "بَطَّةٌ"),
                        propKeys = listOf("أَزْرَقُ", "شَمْسٌ"),
                        interactiveProp = StoryInteractivePropKind.DUCK_SWIM,
                        interactiveLabelAr = "تَسْبَحُ الْبَطَّةُ فِي الْمَاءِ الْأَزْرَقِ"
                    )
                ),
                page(
                    "story_14", 4,
                    "أَضَافَ زَهْرَةً حَمْرَاءَ وَفَرَاشَةً مُلَوَّنَةً فِي وَسَطِ اللَّوْحَةِ!",
                    listOf("زَهْرَةً", "حَمْرَاءَ", "فَرَاشَةً", "اللَّوْحَةِ"),
                    listOf("v_ahmar", "v_warda", "v_farasha"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.FOREST_MEADOW,
                        characters = listOf("zaid", "sara"),
                        propKeys = listOf("أَحْمَرُ", "وَرْدَةٌ", "فَرَاشَةٌ"),
                        interactiveProp = StoryInteractivePropKind.BIRD_FLAP,
                        interactiveLabelAr = "عُصْفُورٌ يُحَيِّي اللَّوْحَةَ الْجَمِيلَةَ"
                    )
                )
            ),
            questions = listOf(
                mcq(
                    "story_14", 1, StoryQuestionType.WORD_IMAGE_MATCH,
                    "اخْتَرِ اللَّوْنَ الْأَخْضَرَ الَّذِي لَوَّنَ بِهِ زَيْدٌ الْعُشْبَ:",
                    "مِثْلُ لَوْنِ الشَّجَرِ وَالْأَوْرَاقِ!",
                    listOf(
                        StoryQuizOption("s14_q1_a", "أَخْضَرُ", "أَخْضَرُ", isCorrect = true),
                        StoryQuizOption("s14_q1_b", "أَحْمَرُ", "أَحْمَرُ", isCorrect = false),
                        StoryQuizOption("s14_q1_c", "أَصْفَرُ", "أَصْفَرُ", isCorrect = false)
                    ),
                    linkedVocabId = "v_akhdar"
                ),
                mcq(
                    "story_14", 2, StoryQuestionType.SENTENCE_COMPLETION,
                    "أَكْمِلْ: رَسَمَ زَيْدٌ بُحَيْرَةً بِاللَّوْنِ ____.",
                    "مَا لَوْنُ الْمَاءِ وَالسَّمَاءِ الصَّافِيَةِ؟",
                    listOf(
                        StoryQuizOption("s14_q2_b", "الْأَحْمَرِ", "أَحْمَرُ", isCorrect = false),
                        StoryQuizOption("s14_q2_a", "الْأَزْرَقِ", "أَزْرَقُ", isCorrect = true),
                        StoryQuizOption("s14_q2_c", "الْأَصْفَرِ", "أَصْفَرُ", isCorrect = false)
                    ),
                    linkedVocabId = "v_azraq"
                )
            )
        ),

        StoryBookSpec(
            id = "story_15",
            titleAr = "هَدِيَّةُ زَيْدٍ لِأُمِّهِ",
            shortDescriptionAr = "يُعِدُّ زَيْدٌ وَسَارَةُ هَدِيَّةَ شُكْرٍ وَحُبٍّ لِأُمِّهِمَا",
            level = StoryLevel.LEVEL_2,
            themeColorHex = 0xFFF43F5E,
            coverBadgeKey = "وَرْدَةٌ",
            coverBackdrop = StoryBackdropKind.COZY_HOME,
            coverAudioClipId = "story_15_title",
            prerequisiteLettersCount = 4,
            prerequisiteLetters = listOf("هـ", "و", "ق", "ب"),
            targetVocabIds = listOf("v_warda", "v_daftar", "v_qalam", "v_bayt"),
            badgeId = "story_badge_adventurer",
            pages = listOf(
                page(
                    "story_15", 1,
                    "أَرَادَ زَيْدٌ أَنْ يُقَدِّمَ هَدِيَّةً جَمِيلَةً لِأُمِّهِ الْحَنُونِ.",
                    listOf("زَيْدٌ", "هَدِيَّةً", "جَمِيلَةً", "لِأُمِّهِ"),
                    listOf("v_bayt"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.COZY_HOME,
                        characters = listOf("zaid", "sara"),
                        propKeys = listOf("بَيْتٌ"),
                        interactiveProp = StoryInteractivePropKind.OPEN_DOOR,
                        interactiveLabelAr = "افْتَحْ غُرْفَةَ الْمُفَاجَأَةِ"
                    )
                ),
                page(
                    "story_15", 2,
                    "رَسَمَ زَيْدٌ بِطَاقَةً مَكْتُوبًا عَلَيْهَا: أُحِبُّكِ يَا أُمِّي!",
                    listOf("رَسَمَ", "بِطَاقَةً", "أُحِبُّكِ", "يَا أُمِّي"),
                    listOf("v_daftar", "v_qalam"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.COZY_HOME,
                        characters = listOf("zaid"),
                        propKeys = listOf("دَفْتَرٌ", "قَلَمٌ"),
                        interactiveProp = StoryInteractivePropKind.ROBO_FIND_LETTER,
                        interactiveLabelAr = "رُوبُو يُسَاعِدُ فِي كِتَابَةِ الْبِطَاقَةِ",
                        focusLetterChar = "أ"
                    )
                ),
                page(
                    "story_15", 3,
                    "قَطَفَتْ سَارَةُ ثَلَاثَ وَرْدَاتٍ عَطِرَةٍ مِنَ الْحَدِيقَةِ.",
                    listOf("قَطَفَتْ", "سَارَةُ", "ثَلَاثَ", "وَرْدَاتٍ"),
                    listOf("v_warda", "v_thalatha"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.FOREST_MEADOW,
                        characters = listOf("sara"),
                        propKeys = listOf("وَرْدَةٌ"),
                        interactiveProp = StoryInteractivePropKind.MOVABLE_PROP,
                        interactiveLabelAr = "اجْمَعِ الْوَرْدَةَ الْجَمِيلَةَ لِلْأُمِّ"
                    )
                ),
                page(
                    "story_15", 4,
                    "قَدَّمَ الْأَخَوَانِ الْبِطَاقَةَ وَالْوَرْدَ، فَفَرِحَتِ الْأُمُّ كَثِيرًا وَشَكَرَتْهُمَا!",
                    listOf("قَدَّمَ", "الْبِطَاقَةَ", "وَالْوَرْدَ", "فَفَرِحَتِ", "الْأُمُّ"),
                    listOf("v_warda", "v_bayt"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.COZY_HOME,
                        characters = listOf("zaid", "sara"),
                        propKeys = listOf("وَرْدَةٌ", "دَفْتَرٌ"),
                        interactiveProp = StoryInteractivePropKind.BUTTERFLY_FLIGHT,
                        interactiveLabelAr = "قُلُوبُ السَّعَادَةِ تَتَلَأْلَأُ"
                    )
                )
            ),
            questions = listOf(
                mcq(
                    "story_15", 1, StoryQuestionType.OBJECT,
                    "كَمْ وَرْدَةً جَمَعَتْ سَارَةُ مِنَ الْحَدِيقَةِ؟",
                    "الْعَدَدُ بَعْدَ اثْنَيْنِ وَقَبْلَ أَرْبَعَةٍ!",
                    listOf(
                        StoryQuizOption("s15_q1_b", "وَرْدَةٌ وَاحِدَةٌ (١)", "وَاحِدٌ (١)", isCorrect = false),
                        StoryQuizOption("s15_q1_c", "أَرْبَعُ وَرْدَاتٍ (٤)", "أَرْبَعَةٌ (٤)", isCorrect = false),
                        StoryQuizOption("s15_q1_a", "ثَلَاثُ وَرْدَاتٍ (٣)", "ثَلَاثَةٌ (٣)", isCorrect = true)
                    ),
                    linkedVocabId = "v_thalatha"
                ),
                mcq(
                    "story_15", 2, StoryQuestionType.EVENT,
                    "مَاذَا كَتَبَ زَيْدٌ عَلَى الْبِطَاقَةِ؟",
                    "عِبَارَةٌ دَافِئَةٌ تُعَبِّرُ عَنْ حُبِّهِ لِأُمِّهِ!",
                    listOf(
                        StoryQuizOption("s15_q2_a", "أُحِبُّكِ يَا أُمِّي", "وَرْدَةٌ", isCorrect = true),
                        StoryQuizOption("s15_q2_b", "هَيَّا نَسْبَحُ فِي الْبَحْرِ", "سَمَكَةٌ", isCorrect = false),
                        StoryQuizOption("s15_q2_c", "سِبَاقُ السَّيَّارَاتِ", "سَيَّارَةٌ", isCorrect = false)
                    )
                )
            )
        ),

        // ==================== LEVEL 3 (5 Stories, 5-8 pages) ====================
        StoryBookSpec(
            id = "story_16",
            titleAr = "مُغَامَرَةُ الْفَضَاءِ وَالْكَوَاكِبِ",
            shortDescriptionAr = "رِحْلَةٌ خَيَالِيَّةٌ مَعَ رُوبُو بَيْنَ النُّجُومِ وَالْقَمَرِ",
            level = StoryLevel.LEVEL_3,
            themeColorHex = 0xFF4F46E5,
            coverBadgeKey = "space",
            coverBackdrop = StoryBackdropKind.NIGHT_SKY_SPACE,
            coverAudioClipId = "story_16_title",
            prerequisiteLettersCount = 10,
            prerequisiteLetters = listOf("ف", "ق", "ن", "ش", "ص"),
            targetVocabIds = listOf("v_shams", "v_kitab", "v_azraq"),
            badgeId = "story_badge_hero",
            decorRewardId = "decor_star_garland",
            pages = listOf(
                page(
                    "story_16", 1,
                    "ارْتَدَى زَيْدٌ وَسَارَةُ خُوذَةَ الْفَضَاءِ وَصَعِدَا إِلَى الْمَرْكَبَةِ الذَّهَبِيَّةِ.",
                    listOf("زَيْدٌ", "سَارَةُ", "الْفَضَاءِ", "الْمَرْكَبَةِ"),
                    listOf("v_asfar"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.NIGHT_SKY_SPACE,
                        characters = listOf("zaid", "sara"),
                        propKeys = listOf("space"),
                        interactiveProp = StoryInteractivePropKind.OPEN_DOOR,
                        interactiveLabelAr = "افْتَحْ بَابَ الْمَرْكَبَةِ الْفَضَائِيَّةِ",
                        isNightScene = true
                    )
                ),
                page(
                    "story_16", 2,
                    "انْطَلَقَ الصَّارُوخُ نَحْوَ السَّمَاءِ: وَاحِدٌ، اثْنَانِ، ثَلَاثَةٌ، هَيَّا بِنَا!",
                    listOf("الصَّارُوخُ", "السَّمَاءِ", "وَاحِدٌ", "اثْنَانِ", "ثَلَاثَةٌ"),
                    listOf("v_wahid", "v_ithnan", "v_thalatha"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.NIGHT_SKY_SPACE,
                        characters = listOf("robo"),
                        propKeys = listOf("space", "وَاحِدٌ (١)"),
                        interactiveProp = StoryInteractivePropKind.MOVABLE_PROP,
                        interactiveLabelAr = "حَرِّكِ الصَّارُوخَ نَحْوَ النُّجُومِ",
                        isNightScene = true
                    )
                ),
                page(
                    "story_16", 3,
                    "رَأَى الْأَصْدِقَاءُ الْقَمَرَ الْمُضِيءَ وَحَوْلَهُ نُجُومٌ تَتَلَأْلَأُ فِي الظَّلَامِ.",
                    listOf("الْقَمَرَ", "الْمُضِيءَ", "نُجُومٌ", "تَتَلَأْلَأُ"),
                    listOf("v_qamar"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.NIGHT_SKY_SPACE,
                        characters = listOf("zaid", "sara"),
                        propKeys = listOf("قَمَرٌ", "space"),
                        interactiveProp = StoryInteractivePropKind.ROBO_FIND_LETTER,
                        interactiveLabelAr = "رُوبُو يُشِيرُ إِلَى حَرْفِ الْقَافِ (ق - قَمَرٌ)",
                        focusLetterChar = "ق",
                        isNightScene = true
                    )
                ),
                page(
                    "story_16", 4,
                    "عَلَى الْكَوْكَبِ الْأَزْرَقِ، قَرَأَ رُوبُو حُرُوفَ كَلِمَةِ (نَجْمٌ) وَ(سَمَاءٌ).",
                    listOf("الْكَوْكَبِ", "الْأَزْرَقِ", "نَجْمٌ", "سَمَاءٌ"),
                    listOf("v_azraq"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.NIGHT_SKY_SPACE,
                        characters = listOf("robo"),
                        propKeys = listOf("أَزْرَقُ", "كِتَابٌ"),
                        interactiveProp = StoryInteractivePropKind.ROBO_FIND_LETTER,
                        interactiveLabelAr = "أَضِئْ حَرْفَ النُّونِ (ن) مَعَ رُوبُو",
                        focusLetterChar = "ن",
                        isNightScene = true
                    )
                ),
                page(
                    "story_16", 5,
                    "نَظَرَتْ سَارَةُ مِنَ النَّافِذَةِ إِلَى كَوْكَبِ الْأَرْضِ الْجَمِيلِ بِحُبٍّ.",
                    listOf("نَظَرَتْ", "سَارَةُ", "الْأَرْضِ", "الْجَمِيلِ"),
                    listOf("v_shams"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.NIGHT_SKY_SPACE,
                        characters = listOf("sara", "zaid"),
                        propKeys = listOf("شَمْسٌ", "space"),
                        interactiveProp = StoryInteractivePropKind.BUTTERFLY_FLIGHT,
                        interactiveLabelAr = "نُجُومٌ مُضِيئَةٌ تَتَحَرَّكُ بِلُطْفٍ",
                        isNightScene = true
                    )
                ),
                page(
                    "story_16", 6,
                    "هَبَطَتِ الْمَرْكَبَةُ بِسَلَامٍ فِي حَدِيقَةِ الْمَدْرَسَةِ وَحَكَى الْأَطْفَالُ قِصَّتَهُمْ!",
                    listOf("هَبَطَتِ", "الْمَرْكَبَةُ", "بِسَلَامٍ", "الْمَدْرَسَةِ", "قِصَّتَهُمْ"),
                    listOf("v_madrasa"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.CITY_STREET,
                        characters = listOf("zaid", "sara", "robo"),
                        propKeys = listOf("مَدْرَسَةٌ", "space"),
                        interactiveProp = StoryInteractivePropKind.BIRD_FLAP,
                        interactiveLabelAr = "طُيُورُ الصَّبَاحِ تَسْتَقْبِلُ الْأَبْطَالَ"
                    )
                )
            ),
            questions = listOf(
                mcq(
                    "story_16", 1, StoryQuestionType.SETTING,
                    "أَيْنَ هَبَطَتِ الْمَرْكَبَةُ فِي نِهَايَةِ الْمُغَامَرَةِ؟",
                    "هُوَ الْمَكَانُ الَّذِي نَتَعَلَّمُ فِيهِ مَعَ الْمُعَلِّمَةِ وَالْأَصْدِقَاءِ!",
                    listOf(
                        StoryQuizOption("s16_q1_b", "تَحْتَ مَاءِ الْبُحَيْرَةِ", "بَطَّةٌ", isCorrect = false),
                        StoryQuizOption("s16_q1_a", "فِي حَدِيقَةِ الْمَدْرَسَةِ", "مَدْرَسَةٌ", isCorrect = true),
                        StoryQuizOption("s16_q1_c", "فِي مَتْجَرِ الْخُضَارِ", "جَزَرٌ", isCorrect = false)
                    ),
                    linkedVocabId = "v_madrasa"
                ),
                mcq(
                    "story_16", 2, StoryQuestionType.OBJECT,
                    "أَيُّ كَلِمَةٍ تَبْدَأُ بِحَرْفِ الْقَافِ قَرَأَهَا رُوبُو فِي الْفَضَاءِ؟",
                    "يُضِيءُ السَّمَاءَ لَيْلًا بِشَكْلٍ هِلَالِيٍّ أَوْ دَائِرِيٍّ!",
                    listOf(
                        StoryQuizOption("s16_q2_b", "مَوْزٌ", "مَوْزٌ", isCorrect = false),
                        StoryQuizOption("s16_q2_c", "جَمَلٌ", "جَمَلٌ", isCorrect = false),
                        StoryQuizOption("s16_q2_a", "قَمَرٌ", "قَمَرٌ", isCorrect = true)
                    )
                ),
                seqQuestion(
                    "story_16", 3,
                    "رَتِّبْ أَحْدَاثَ رِحْلَةِ الْفَضَاءِ:",
                    "أَوَّلًا انْطَلَقَ الصَّارُوخُ، ثُمَّ زَارُوا الْكَوْكَبَ الْأَزْرَقَ، ثُمَّ عَادُوا لِلْمَدْرَسَةِ!",
                    listOf(
                        StoryQuizOption("s16_seq_1", "انْطَلَقَ الصَّارُوخُ نَحْوَ السَّمَاءِ", "space", isCorrect = true),
                        StoryQuizOption("s16_seq_2", "قَرَأَ رُوبُو الْحُرُوفَ عَلَى الْكَوْكَبِ الْأَزْرَقِ", "robot_lab", isCorrect = true),
                        StoryQuizOption("s16_seq_3", "هَبَطُوا بِسَلَامٍ فِي حَدِيقَةِ الْمَدْرَسَةِ", "مَدْرَسَةٌ", isCorrect = true)
                    )
                )
            )
        ),

        StoryBookSpec(
            id = "story_17",
            titleAr = "مَدِينَةُ الْحُرُوفِ الَّتِي بَنَيْنَاهَا",
            shortDescriptionAr = "بِنَاءُ مَدِينَةٍ مُتَعَاوِنَةٍ تَضُمُّ الْمَدْرَسَةَ وَالْمَكْتَبَةَ وَالْحَدِيقَةَ",
            level = StoryLevel.LEVEL_3,
            themeColorHex = 0xFF10B981,
            coverBadgeKey = "city",
            coverBackdrop = StoryBackdropKind.CITY_STREET,
            coverAudioClipId = "story_17_title",
            prerequisiteLettersCount = 10,
            prerequisiteLetters = listOf("ب", "م", "ش", "ط"),
            targetVocabIds = listOf("v_bayt", "v_madrasa", "v_maktaba", "v_shajara"),
            badgeId = "story_badge_hero",
            decorRewardId = "decor_crown_pillow",
            pages = listOf(
                page(
                    "story_17", 1,
                    "فَكَّرَ زَيْدٌ وَسَارَةُ فِي تَصْمِيمِ مَدِينَةٍ صَغِيرَةٍ تَجْمَعُ كُلَّ الْحُرُوفِ.",
                    listOf("فَكَّرَ", "زَيْدٌ", "سَارَةُ", "مَدِينَةٍ", "الْحُرُوفِ"),
                    listOf("v_bayt"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.CITY_STREET,
                        characters = listOf("zaid", "sara"),
                        propKeys = listOf("city", "دَفْتَرٌ"),
                        interactiveProp = StoryInteractivePropKind.MOVABLE_PROP,
                        interactiveLabelAr = "حَرِّكْ مُخَطَّطَ الْمَدِينَةِ"
                    )
                ),
                page(
                    "story_17", 2,
                    "بَنَيَا أَوَّلًا بُيُوتًا دَافِئَةً وَرَتَّبَا الطُّرُقَ الْمُمَهَّدَةَ.",
                    listOf("بَنَيَا", "بُيُوتًا", "دَافِئَةً", "الطُّرُقَ"),
                    listOf("v_bayt", "v_tareeq"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.CITY_STREET,
                        characters = listOf("zaid"),
                        propKeys = listOf("بَيْتٌ", "طَرِيقٌ"),
                        interactiveProp = StoryInteractivePropKind.OPEN_DOOR,
                        interactiveLabelAr = "افْتَحْ أَبْوَابَ الْبُيُوتِ الْجَدِيدَةِ"
                    )
                ),
                page(
                    "story_17", 3,
                    "غَرَسَا الْأَشْجَارَ وَالْأَزْهَارَ عَلَى جَانِبَيِ الطَّرِيقِ لِتُصْبِحَ الْمَدِينَةُ خَضْرَاءَ.",
                    listOf("غَرَسَا", "الْأَشْجَارَ", "الطَّرِيقِ", "خَضْرَاءَ"),
                    listOf("v_shajara", "v_warda", "v_akhdar"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.FOREST_MEADOW,
                        characters = listOf("sara"),
                        propKeys = listOf("شَجَرَةٌ", "وَرْدَةٌ"),
                        interactiveProp = StoryInteractivePropKind.BUTTERFLY_FLIGHT,
                        interactiveLabelAr = "تَطِيرُ الْفَرَاشَاتُ بَيْنَ الْأَشْجَارِ"
                    )
                ),
                page(
                    "story_17", 4,
                    "بَنَى رُوبُو مَدْرَسَةً مُشْرِقَةً وَمَكْتَبَةً مَلِيئَةً بِالْقِصَصِ الْعَرَبِيَّةِ.",
                    listOf("بَنَى", "رُوبُو", "مَدْرَسَةً", "وَمَكْتَبَةً", "الْقِصَصِ"),
                    listOf("v_madrasa", "v_maktaba", "v_kitab"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.CITY_STREET,
                        characters = listOf("robo"),
                        propKeys = listOf("مَدْرَسَةٌ", "مَكْتَبَةٌ"),
                        interactiveProp = StoryInteractivePropKind.ROBO_FIND_LETTER,
                        interactiveLabelAr = "رُوبُو يَضَعُ لَافِتَةَ (م - مَكْتَبَةٌ)",
                        focusLetterChar = "م"
                    )
                ),
                page(
                    "story_17", 5,
                    "زَارَ الْأَصْدِقَاءُ كُلَّ مَبْنًى وَقَرَأُوا اسْمَهُ بِالْحَرَكَاتِ الصَّحِيحَةِ!",
                    listOf("زَارَ", "الْأَصْدِقَاءُ", "مَبْنًى", "بِالْحَرَكَاتِ"),
                    listOf("v_madrasa", "v_bayt"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.CITY_STREET,
                        characters = listOf("zaid", "sara", "robo"),
                        propKeys = listOf("city", "كِتَابٌ"),
                        interactiveProp = StoryInteractivePropKind.BIRD_FLAP,
                        interactiveLabelAr = "عُصْفُورٌ يُغَرِّدُ فَوْقَ سَقْفِ الْمَدْرَسَةِ"
                    )
                )
            ),
            questions = listOf(
                mcq(
                    "story_17", 1, StoryQuestionType.EVENT,
                    "لِمَاذَا غَرَسَ الْأَصْدِقَاءُ الْأَشْجَارَ وَالْأَزْهَارَ فِي الْمَدِينَةِ؟",
                    "الْأَشْجَارُ تَجْعَلُ الْهَوَاءَ نَقِيًّا وَالْمَكَانَ جَمِيلًا وَأَخْضَرَ!",
                    listOf(
                        StoryQuizOption("s17_q1_a", "لِتُصْبِحَ الْمَدِينَةُ خَضْرَاءَ وَجَمِيلَةً", "شَجَرَةٌ", isCorrect = true),
                        StoryQuizOption("s17_q1_b", "لِإِغْلَاقِ الطُّرُقِ", "طَرِيقٌ", isCorrect = false),
                        StoryQuizOption("s17_q1_c", "لِإِخْفَاءِ الْكُتُبِ", "كِتَابٌ", isCorrect = false)
                    ),
                    linkedVocabId = "v_shajara"
                ),
                mcq(
                    "story_17", 2, StoryQuestionType.OBJECT,
                    "أَيْنَ تَجْمَعُ الْمَدِينَةُ الْقِصَصَ الْعَرَبِيَّةَ؟",
                    "إِنَّهَا دَارُ الْكُتُبِ وَالْمَعْرِفَةِ!",
                    listOf(
                        StoryQuizOption("s17_q2_b", "فِي الْبَحْرِ", "سَفِينَةٌ", isCorrect = false),
                        StoryQuizOption("s17_q2_a", "فِي الْمَكْتَبَةِ", "مَكْتَبَةٌ", isCorrect = true),
                        StoryQuizOption("s17_q2_c", "فِي سَلَّةِ التَّسَوُّقِ", "سُوقٌ", isCorrect = false)
                    ),
                    linkedVocabId = "v_maktaba"
                ),
                mcq(
                    "story_17", 3, StoryQuestionType.SENTENCE_COMPLETION,
                    "أَكْمِلْ: بَنَى رُوبُو مَدْرَسَةً مُشْرِقَةً وَ____ مَلِيئَةً بِالْقِصَصِ.",
                    "كَلِمَةٌ تَبْدَأُ بِحَرْفِ الْمِيمِ وَفِيهَا كُتُبٌ كَثِيرَةٌ!",
                    listOf(
                        StoryQuizOption("s17_q3_b", "سَيَّارَةً", "سَيَّارَةٌ", isCorrect = false),
                        StoryQuizOption("s17_q3_c", "مَوْزَةً", "مَوْزٌ", isCorrect = false),
                        StoryQuizOption("s17_q3_a", "مَكْتَبَةً", "مَكْتَبَةٌ", isCorrect = true)
                    ),
                    linkedVocabId = "v_maktaba"
                )
            )
        ),

        StoryBookSpec(
            id = "story_18",
            titleAr = "مُخْتَبَرُ رُوبُو السِّحْرِيُّ",
            shortDescriptionAr = "بِنَاءُ صَدِيقٍ آلِيٍّ جَدِيدٍ يَتَكَلَّمُ الْحُرُوفَ الْعَرَبِيَّةَ",
            level = StoryLevel.LEVEL_3,
            themeColorHex = 0xFF7C3AED,
            coverBadgeKey = "robot_lab",
            coverBackdrop = StoryBackdropKind.ROBOT_WORKSHOP,
            coverAudioClipId = "story_18_title",
            prerequisiteLettersCount = 10,
            prerequisiteLetters = listOf("ر", "أ", "ل", "م"),
            targetVocabIds = listOf("v_kitab", "v_azraq", "v_asfar", "v_ahmar"),
            badgeId = "story_badge_hero",
            pages = listOf(
                page(
                    "story_18", 1,
                    "فِي مُخْتَبَرِ رُوبُو الْمُضِيءِ، جَمَعَ زَيْدٌ أَجْزَاءَ رُوبُوتٍ صَغِيرٍ جَدِيدٍ.",
                    listOf("مُخْتَبَرِ", "رُوبُو", "زَيْدٌ", "أَجْزَاءَ", "رُوبُوتٍ"),
                    listOf("v_kitab"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.ROBOT_WORKSHOP,
                        characters = listOf("zaid", "robo"),
                        propKeys = listOf("robot_lab"),
                        interactiveProp = StoryInteractivePropKind.MOVABLE_PROP,
                        interactiveLabelAr = "رَكِّبْ قِطَعَ الرُّوبُوتِ عَلَى الطَّاوِلَةِ"
                    )
                ),
                page(
                    "story_18", 2,
                    "اخْتَارَتْ سَارَةُ رَأْسًا أَزْرَقَ جَمِيلًا وَعَيْنَيْنِ مُبْتَسِمَتَيْنِ.",
                    listOf("سَارَةُ", "رَأْسًا", "أَزْرَقَ", "مُبْتَسِمَتَيْنِ"),
                    listOf("v_azraq"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.ROBOT_WORKSHOP,
                        characters = listOf("sara", "robo"),
                        propKeys = listOf("أَزْرَقُ", "robot_lab"),
                        interactiveProp = StoryInteractivePropKind.ROBO_FIND_LETTER,
                        interactiveLabelAr = "اخْتَبِرْ صَوْتَ الرُّوبُوتِ لِحَرْفِ (ر)",
                        focusLetterChar = "ر"
                    )
                ),
                page(
                    "story_18", 3,
                    "لِكَيْ يَعْمَلَ الرُّوبُوتُ، كَتَبَ الْأَصْدِقَاءُ كَلِمَتَيْ (قَلَمٌ) وَ(شَمْسٌ) عَلَى الشَّاشَةِ.",
                    listOf("يَعْمَلَ", "الرُّوبُوتُ", "قَلَمٌ", "شَمْسٌ", "الشَّاشَةِ"),
                    listOf("v_qalam", "v_shams"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.ROBOT_WORKSHOP,
                        characters = listOf("robo", "zaid"),
                        propKeys = listOf("قَلَمٌ", "شَمْسٌ"),
                        interactiveProp = StoryInteractivePropKind.ROBO_FIND_LETTER,
                        interactiveLabelAr = "أَضِئْ شَاشَةَ الْمُخْتَبَرِ",
                        focusLetterChar = "ش"
                    )
                ),
                page(
                    "story_18", 4,
                    "فَجْأَةً، اهْتَزَّ الْهَوَائِيُّ الصَّغِيرُ وَقَالَ الرُّوبُوتُ: مَرْحَبًا يَا أَصْدِقَائِي!",
                    listOf("الْهَوَائِيُّ", "الرُّوبُوتُ", "مَرْحَبًا", "أَصْدِقَائِي"),
                    listOf("v_asfar"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.ROBOT_WORKSHOP,
                        characters = listOf("robo", "sara", "zaid"),
                        propKeys = listOf("robot_lab"),
                        interactiveProp = StoryInteractivePropKind.OPEN_DOOR,
                        interactiveLabelAr = "افْتَحْ بَابَ الْمُخْتَبَرِ لِلِاحْتِفَالِ"
                    )
                ),
                page(
                    "story_18", 5,
                    "رَقَصَ الرُّوبُوتَانِ مَعًا وَسَاعَدَا زَيْدًا فِي تَرْتِيبِ الْمَكْتَبَةِ.",
                    listOf("رَقَصَ", "الرُّوبُوتَانِ", "زَيْدًا", "تَرْتِيبِ", "الْمَكْتَبَةِ"),
                    listOf("v_maktaba"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.COZY_HOME,
                        characters = listOf("robo", "zaid"),
                        propKeys = listOf("مَكْتَبَةٌ", "كِتَابٌ"),
                        interactiveProp = StoryInteractivePropKind.BUTTERFLY_FLIGHT,
                        interactiveLabelAr = "شَرَارَاتُ الْفَرَحِ تَدُورُ فِي الْغُرْفَةِ"
                    )
                )
            ),
            questions = listOf(
                mcq(
                    "story_18", 1, StoryQuestionType.EVENT,
                    "كَيْفَ شَغَّلَ الْأَصْدِقَاءُ الرُّوبُوتَ الْجَدِيدَ؟",
                    "اسْتَخْدَمَا ذَكَاءَهُمَا فِي قِرَاءَةِ الْكَلِمَاتِ وَكِتَابَتِهَا!",
                    listOf(
                        StoryQuizOption("s18_q1_a", "كَتَبَا كَلِمَتَيْ قَلَمٌ وَشَمْسٌ عَلَى الشَّاشَةِ", "قَلَمٌ", isCorrect = true),
                        StoryQuizOption("s18_q1_b", "وَضَعَاهُ فِي الثَّلْجِ", "أَزْرَقُ", isCorrect = false),
                        StoryQuizOption("s18_q1_c", "أَطْفَآ أَنْوَارَ الْمُخْتَبَرِ", "night", isCorrect = false)
                    )
                ),
                mcq(
                    "story_18", 2, StoryQuestionType.SENTENCE_MEANING,
                    "مَاذَا فَعَلَ الرُّوبُوتَانِ بَعْدَ أَنْ عَمِلَ الرُّوبُوتُ الْجَدِيدُ؟",
                    "تَعَاوَنَا مَعَ زَيْدٍ فِي عَمَلٍ مُفِيدٍ وَجَمِيلٍ!",
                    listOf(
                        StoryQuizOption("s18_q2_b", "سَافَرَا إِلَى الْبُحَيْرَةِ وَنَامَا", "بَطَّةٌ", isCorrect = false),
                        StoryQuizOption("s18_q2_a", "رَقَصَا وَسَاعَدَا فِي تَرْتِيبِ الْمَكْتَبَةِ", "مَكْتَبَةٌ", isCorrect = true),
                        StoryQuizOption("s18_q2_c", "تَرَكَا الْمُخْتَبَرَ غَاضِبَيْنِ", "robot_lab", isCorrect = false)
                    )
                ),
                seqQuestion(
                    "story_18", 3,
                    "رَتِّبْ خُطُوَاتِ صُنْعِ الرُّوبُوتِ:",
                    "جَمَعُوا الْأَجْزَاءَ، ثُمَّ كَتَبُوا الْكَلِمَاتِ، ثُمَّ تَكَلَّمَ الرُّوبُوتُ!",
                    listOf(
                        StoryQuizOption("s18_seq_1", "جَمَعَ زَيْدٌ وَسَارَةُ أَجْزَاءَ الرُّوبُوتِ", "robot_lab", isCorrect = true),
                        StoryQuizOption("s18_seq_2", "كَتَبَا قَلَمٌ وَشَمْسٌ عَلَى الشَّاشَةِ", "شَمْسٌ", isCorrect = true),
                        StoryQuizOption("s18_seq_3", "قَالَ الرُّوبُوتُ مَرْحَبًا وَرَقَصَ فَرِحًا", "trophy", isCorrect = true)
                    )
                )
            )
        ),

        StoryBookSpec(
            id = "story_19",
            titleAr = "الْفِيلُ الصَّغِيرُ يَبْحَثُ عَنِ الْمَاءِ",
            shortDescriptionAr = "حِكَايَةٌ دَافِئَةٌ عَنْ مُسَاعَدَةِ الْحَيَوَانَاتِ وَتَشَارُكِ الْخَيْرِ",
            level = StoryLevel.LEVEL_3,
            themeColorHex = 0xFF0284C7,
            coverBadgeKey = "فِيلٌ",
            coverBackdrop = StoryBackdropKind.DUCK_LAKE,
            coverAudioClipId = "story_19_title",
            prerequisiteLettersCount = 10,
            prerequisiteLetters = listOf("ف", "ض", "غ", "ب"),
            targetVocabIds = listOf("v_feel", "v_difda", "v_ghazal", "v_batta"),
            badgeId = "story_badge_hero",
            pages = listOf(
                page(
                    "story_19", 1,
                    "فِي ظَهِيرَةٍ حَارَّةٍ، شَعَرَ الْفِيلُ الصَّغِيرُ بِالْعَطَشِ وَانْطَلَقَ يَبْحَثُ عَنِ الْمَاءِ.",
                    listOf("حَارَّةٍ", "الْفِيلُ", "بِالْعَطَشِ", "يَبْحَثُ", "الْمَاءِ"),
                    listOf("v_feel", "v_shams"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.FOREST_MEADOW,
                        characters = listOf("فِيلٌ"),
                        propKeys = listOf("شَمْسٌ", "شَجَرَةٌ"),
                        interactiveProp = StoryInteractivePropKind.MOVABLE_PROP,
                        interactiveLabelAr = "حَرِّكِ الْفِيلَ الصَّغِيرَ عَلَى الدَّرْبِ"
                    )
                ),
                page(
                    "story_19", 2,
                    "قَابَلَ الْفِيلُ الْغَزَالَ السَّرِيعَ، فَأَرْشَدَهُ إِلَى طَرِيقِ الْوَادِي الْأَخْضَرِ.",
                    listOf("قَابَلَ", "الْغَزَالَ", "طَرِيقِ", "الْوَادِي", "الْأَخْضَرِ"),
                    listOf("v_ghazal", "v_akhdar"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.ANIMAL_RESCUE_WOODS,
                        characters = listOf("فِيلٌ", "غَزَالٌ"),
                        propKeys = listOf("شَجَرَةٌ", "عُشْبٌ"),
                        interactiveProp = StoryInteractivePropKind.ROBO_FIND_LETTER,
                        interactiveLabelAr = "اكْتَشِفْ حَرْفَ الْغَيْنِ (غ - غَزَالٌ)",
                        focusLetterChar = "غ"
                    )
                ),
                page(
                    "story_19", 3,
                    "قَفَزَ الضِّفْدَعُ الْأَخْضَرُ فَوْقَ الصَّخْرَةِ قَائِلًا: الْبُحَيْرَةُ قَرِيبَةٌ جِدًّا!",
                    listOf("قَفَزَ", "الضِّفْدَعُ", "الْأَخْضَرُ", "الْبُحَيْرَةُ", "قَرِيبَةٌ"),
                    listOf("v_difda", "v_akhdar"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.DUCK_LAKE,
                        characters = listOf("ضِفْدَعٌ", "فِيلٌ"),
                        propKeys = listOf("بَطَّةٌ"),
                        interactiveProp = StoryInteractivePropKind.DUCK_SWIM,
                        interactiveLabelAr = "يَقْفِزُ الضِّفْدَعُ وَتَسْبَحُ الْبَطَّةُ"
                    )
                ),
                page(
                    "story_19", 4,
                    "رَحَّبَتِ الْبَطَّةُ بِالْفِيلِ، فَشَرِبَ الْمَاءَ الْعَذْبَ وَشَعَرَ بِالِانْتِعَاشِ.",
                    listOf("رَحَّبَتِ", "الْبَطَّةُ", "بِالْفِيلِ", "فَشَرِبَ", "الْمَاءَ"),
                    listOf("v_batta", "v_feel"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.DUCK_LAKE,
                        characters = listOf("فِيلٌ", "بَطَّةٌ", "ضِفْدَعٌ"),
                        propKeys = listOf("سَمَكَةٌ"),
                        interactiveProp = StoryInteractivePropKind.DUCK_SWIM,
                        interactiveLabelAr = "تَتَحَرَّكُ أَمْوَاجُ الْبُحَيْرَةِ الصَّافِيَةِ"
                    )
                ),
                page(
                    "story_19", 5,
                    "رَشَّ الْفِيلُ قَطَرَاتِ مَاءٍ خَفِيفَةٍ عَلَى الْوُرُودِ لِتَنْمُوَ وَتَزْدَهِرَ.",
                    listOf("رَشَّ", "الْفِيلُ", "قَطَرَاتِ", "الْوُرُودِ", "تَزْدَهِرَ"),
                    listOf("v_feel", "v_warda"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.FOREST_MEADOW,
                        characters = listOf("فِيلٌ", "غَزَالٌ"),
                        propKeys = listOf("وَرْدَةٌ", "شَجَرَةٌ"),
                        interactiveProp = StoryInteractivePropKind.BUTTERFLY_FLIGHT,
                        interactiveLabelAr = "تَزْدَهِرُ الْوُرُودُ وَتَطِيرُ الْفَرَاشَاتُ"
                    )
                ),
                page(
                    "story_19", 6,
                    "شَكَرَتِ الْغَابَةُ كُلُّهَا الْفِيلَ اللَّطِيفَ عَلَى كَرَمِهِ وَعَطْفِهِ!",
                    listOf("شَكَرَتِ", "الْغَابَةُ", "الْفِيلَ", "كَرَمِهِ", "وَعَطْفِهِ"),
                    listOf("v_feel"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.ANIMAL_RESCUE_WOODS,
                        characters = listOf("فِيلٌ", "غَزَالٌ", "بَطَّةٌ"),
                        propKeys = listOf("وَرْدَةٌ", "شَجَرَةٌ"),
                        interactiveProp = StoryInteractivePropKind.BIRD_FLAP,
                        interactiveLabelAr = "تُغَرِّدُ طُيُورُ الْغَابَةِ شُكْرًا لِلْفِيلِ"
                    )
                )
            ),
            questions = listOf(
                mcq(
                    "story_19", 1, StoryQuestionType.CHARACTER,
                    "مَنْ أَرْشَدَ الْفِيلَ إِلَى طَرِيقِ الْوَادِي الْأَخْضَرِ؟",
                    "قَابَلَهُ أَوَّلًا وَهُوَ حَيَوَانٌ رَشِيقٌ وَسَرِيعٌ!",
                    listOf(
                        StoryQuizOption("s19_q1_b", "السَّيَّارَةُ الْحَمْرَاءُ", "سَيَّارَةٌ", isCorrect = false),
                        StoryQuizOption("s19_q1_c", "النَّحْلَةُ", "نَحْلَةٌ", isCorrect = false),
                        StoryQuizOption("s19_q1_a", "الْغَزَالُ السَّرِيعُ", "غَزَالٌ", isCorrect = true)
                    ),
                    linkedVocabId = "v_ghazal"
                ),
                mcq(
                    "story_19", 2, StoryQuestionType.EVENT,
                    "مَاذَا فَعَلَ الْفِيلُ بَعْدَ أَنْ شَرِبَ الْمَاءَ؟",
                    "سَاعَدَ النَّبَاتَاتِ فِي الْغَابَةِ أَيْضًا!",
                    listOf(
                        StoryQuizOption("s19_q2_a", "رَشَّ الْمَاءَ عَلَى الْوُرُودِ لِتَنْفَتِحَ", "وَرْدَةٌ", isCorrect = true),
                        StoryQuizOption("s19_q2_b", "سَافَرَ بِالطَّائِرَةِ", "طَيَّارَةٌ", isCorrect = false),
                        StoryQuizOption("s19_q2_c", "قَفَزَ فَوْقَ الْقِطَارِ", "قِطَارٌ", isCorrect = false)
                    ),
                    linkedVocabId = "v_warda"
                ),
                mcq(
                    "story_19", 3, StoryQuestionType.WORD_IMAGE_MATCH,
                    "طَابِقِ الْكَلِمَةَ بِالصُّورَةِ: ضِفْدَعٌ",
                    "يَعِيشُ قُرْبَ الْمَاءِ وَيَقْفِزُ بِسُرْعَةٍ!",
                    listOf(
                        StoryQuizOption("s19_q3_b", "فِيلٌ", "فِيلٌ", isCorrect = false),
                        StoryQuizOption("s19_q3_a", "ضِفْدَعٌ", "ضِفْدَعٌ", isCorrect = true),
                        StoryQuizOption("s19_q3_c", "خَرُوفٌ", "خَرُوفٌ", isCorrect = false)
                    ),
                    linkedVocabId = "v_difda"
                )
            )
        ),

        StoryBookSpec(
            id = "story_20",
            titleAr = "مِهْرَجَانُ الرَّبِيعِ وَأَصْدِقَاءُ الْغَابَةِ",
            shortDescriptionAr = "حَفْلُ تَخَرُّجِ الْحُرُوفِ وَاحْتِفَالُ جَمِيعِ أَصْدِقَاءِ حُرُوفِي",
            level = StoryLevel.LEVEL_3,
            themeColorHex = 0xFFD97706,
            coverBadgeKey = "trophy",
            coverBackdrop = StoryBackdropKind.ADVENTURE_ISLAND,
            coverAudioClipId = "story_20_title",
            prerequisiteLettersCount = 12,
            prerequisiteLetters = listOf("أ", "ح", "ص", "ي", "ن"),
            targetVocabIds = listOf("v_asad", "v_hisab", "v_hudhud", "v_warda"),
            badgeId = "story_badge_hero",
            pages = listOf(
                page(
                    "story_20", 1,
                    "أَعْلَنَ الْهُدْهُدُ السَّعِيدُ عَنْ إِقَامَةِ مِهْرَجَانِ الرَّبِيعِ فِي جَزِيرَةِ حُرُوفِي!",
                    listOf("الْهُدْهُدُ", "مِهْرَجَانِ", "الرَّبِيعِ", "جَزِيرَةِ"),
                    listOf("v_hudhud"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.ADVENTURE_ISLAND,
                        characters = listOf("هُدْهُدٌ", "zaid", "sara"),
                        propKeys = listOf("شَجَرَةٌ", "وَرْدَةٌ"),
                        interactiveProp = StoryInteractivePropKind.BIRD_FLAP,
                        interactiveLabelAr = "يُحَلِّقُ الْهُدْهُدُ بِدَعْوَةِ الْمِهْرَجَانِ"
                    )
                ),
                page(
                    "story_20", 2,
                    "عَلَّقَ الْأَرْنَبُ وَالسِّنْجَابُ بَالُونَاتٍ مُلَوَّنَةً وَزِينَةَ النُّجُومِ بَيْنَ الْأَشْجَارِ.",
                    listOf("عَلَّقَ", "بَالُونَاتٍ", "مُلَوَّنَةً", "الْأَشْجَارِ"),
                    listOf("v_arnab", "v_shajara"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.FOREST_MEADOW,
                        characters = listOf("أَرْنَبٌ", "zaid"),
                        propKeys = listOf("balloon", "شَجَرَةٌ"),
                        interactiveProp = StoryInteractivePropKind.MOVABLE_PROP,
                        interactiveLabelAr = "ارْفَعِ الْبَالُونَاتِ الْمُلَوَّنَةَ"
                    )
                ),
                page(
                    "story_20", 3,
                    "حَضَرَ الْأَسَدُ وَالْحِصَانُ وَالْغَزَالُ يَحْمِلُونَ سِلَالَ الْفَوَاكِهِ الطَّازَجَةِ.",
                    listOf("حَضَرَ", "الْأَسَدُ", "وَالْحِصَانُ", "وَالْغَزَالُ", "الْفَوَاكِهِ"),
                    listOf("v_asad", "v_hisan", "v_ghazal"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.ANIMAL_RESCUE_WOODS,
                        characters = listOf("أَسَدٌ", "حِصَانٌ", "غَزَالٌ"),
                        propKeys = listOf("تُفَّاحَةٌ", "عِنَبٌ"),
                        interactiveProp = StoryInteractivePropKind.ROBO_FIND_LETTER,
                        interactiveLabelAr = "رُوبُو يَقْرَأُ أَسْمَاءَ الْأَصْدِقَاءِ",
                        focusLetterChar = "ح"
                    )
                ),
                page(
                    "story_20", 4,
                    "عَرَضَتْ سَارَةُ لَوْحَةَ الْحُرُوفِ الثَّمَانِيَةِ وَالْعِشْرِينَ، وَقَرَأَهَا الْجَمِيعُ بِثِقَةٍ!",
                    listOf("سَارَةُ", "لَوْحَةَ", "الْحُرُوفِ", "قَرَأَهَا", "بِثِقَةٍ"),
                    listOf("v_kitab"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.ADVENTURE_ISLAND,
                        characters = listOf("sara", "robo"),
                        propKeys = listOf("كِتَابٌ", "trophy"),
                        interactiveProp = StoryInteractivePropKind.ROBO_FIND_LETTER,
                        interactiveLabelAr = "اخْتَبِرْ حَرْفَ الْيَاءِ (ي) فِي اللَّوْحَةِ",
                        focusLetterChar = "ي"
                    )
                ),
                page(
                    "story_20", 5,
                    "قَدَّمَ رُوبُو أُنْشُودَةَ الْحَرَكَاتِ: فَتْحَةٌ، ضَمَّةٌ، كَسْرَةٌ، وَسُكُونٌ!",
                    listOf("رُوبُو", "فَتْحَةٌ", "ضَمَّةٌ", "كَسْرَةٌ", "وَسُكُونٌ"),
                    listOf("v_hudhud"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.ROBOT_WORKSHOP,
                        characters = listOf("robo", "zaid"),
                        propKeys = listOf("balloon", "trophy"),
                        interactiveProp = StoryInteractivePropKind.OPEN_DOOR,
                        interactiveLabelAr = "افْتَحْ صُنْدُوقَ جَوَائِزِ الْمِهْرَجَانِ"
                    )
                ),
                page(
                    "story_20", 6,
                    "تَسَلَّمَ كُلُّ قَارِئٍ صَغِيرٍ كَأْسَ الْإِنْجَازِ وَابْتَسَمَ لِرِحْلَةِ التَّعَلُّمِ!",
                    listOf("تَسَلَّمَ", "قَارِئٍ", "كَأْسَ", "الْإِنْجَازِ", "التَّعَلُّمِ"),
                    listOf("v_tuffaha", "v_warda"),
                    StorySceneLayerSpec(
                        backdrop = StoryBackdropKind.ADVENTURE_ISLAND,
                        characters = listOf("zaid", "sara", "robo"),
                        propKeys = listOf("trophy", "crown", "وَرْدَةٌ"),
                        interactiveProp = StoryInteractivePropKind.BUTTERFLY_FLIGHT,
                        interactiveLabelAr = "فَرَاشَاتٌ وَأَزْهَارٌ تَحْتَفِلُ مَعَكَ"
                    )
                )
            ),
            questions = listOf(
                mcq(
                    "story_20", 1, StoryQuestionType.CHARACTER,
                    "مَنْ أَعْلَنَ عَنْ إِقَامَةِ مِهْرَجَانِ الرَّبِيعِ؟",
                    "طَائِرٌ جَمِيلٌ ذُو تَاجٍ صَغِيرٍ عَلَى رَأْسِهِ!",
                    listOf(
                        StoryQuizOption("s20_q1_b", "التِّمْسَاحُ", "تِمْسَاحٌ", isCorrect = false),
                        StoryQuizOption("s20_q1_c", "السَّمَكَةُ", "سَمَكَةٌ", isCorrect = false),
                        StoryQuizOption("s20_q1_a", "الْهُدْهُدُ السَّعِيدُ", "هُدْهُدٌ", isCorrect = true)
                    ),
                    linkedVocabId = "v_hudhud"
                ),
                mcq(
                    "story_20", 2, StoryQuestionType.SENTENCE_COMPLETION,
                    "أَكْمِلْ: عَرَضَتْ سَارَةُ لَوْحَةَ ____ الثَّمَانِيَةِ وَالْعِشْرِينَ.",
                    "نَتَعَلَّمُهَا مُنْذُ أَوَّلِ يَوْمٍ فِي حُرُوفِي!",
                    listOf(
                        StoryQuizOption("s20_q2_b", "الْقِطَارَاتِ", "قِطَارٌ", isCorrect = false),
                        StoryQuizOption("s20_q2_c", "السَّفِينَةِ", "سَفِينَةٌ", isCorrect = false),
                        StoryQuizOption("s20_q2_a", "الْحُرُوفِ", "كِتَابٌ", isCorrect = true)
                    )
                ),
                mcq(
                    "story_20", 3, StoryQuestionType.OBJECT,
                    "مَاذَا تَسَلَّمَ كُلُّ قَارِئٍ صَغِيرٍ فِي خِتَامِ الْمِهْرَجَانِ؟",
                    "جَائِزَةٌ ذَهَبِيَّةٌ تَلْمَعُ لِلْأَبْطَالِ!",
                    listOf(
                        StoryQuizOption("s20_q3_b", "خُبْزًا وَجُبْنًا", "خُبْزٌ", isCorrect = false),
                        StoryQuizOption("s20_q3_a", "كَأْسَ الْإِنْجَازِ", "trophy", isCorrect = true),
                        StoryQuizOption("s20_q3_c", "حِذَاءً أَحْمَرَ", "حِذَاءٌ", isCorrect = false)
                    )
                ),
                seqQuestion(
                    "story_20", 4,
                    "رَتِّبْ أَحْدَاثَ مِهْرَجَانِ الرَّبِيعِ:",
                    "أَعْلَنَ الْهُدْهُدُ، ثُمَّ زَيَّنُوا الْأَشْجَارَ، ثُمَّ تَسَلَّمُوا كَأْسَ الْإِنْجَازِ!",
                    listOf(
                        StoryQuizOption("s20_seq_1", "أَعْلَنَ الْهُدْهُدُ عَنِ الْمِهْرَجَانِ", "هُدْهُدٌ", isCorrect = true),
                        StoryQuizOption("s20_seq_2", "عَلَّقُوا الْبَالُونَاتِ وَالزِّينَةَ", "balloon", isCorrect = true),
                        StoryQuizOption("s20_seq_3", "تَسَلَّمُوا كَأْسَ الْإِنْجَازِ الذَّهَبِيَّ", "trophy", isCorrect = true)
                    )
                )
            )
        )
    )

    fun byLevel(level: StoryLevel): List<StoryBookSpec> =
        allStories.filter { it.level == level }

    fun findStory(storyId: String?): StoryBookSpec? =
        allStories.firstOrNull { it.id == storyId }
}
