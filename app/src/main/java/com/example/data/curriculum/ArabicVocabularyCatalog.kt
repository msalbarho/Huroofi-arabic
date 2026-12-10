package com.example.data.curriculum

import com.example.data.model.VocabularyCard
import com.example.engine.ActivityType
import com.example.game.ArabicWordUtils
import com.example.ui.components.HuroofiArtworkRegistry

/**
 * Central vocabulary bank for Phase 08A (320+ kid-friendly fully vocalized Arabic words across 20 categories).
 * Maintains strict visual honesty: `hasVerifiedVisualAsset` is true ONLY when a dedicated unique
 * vector/photo illustration exists in `HuroofiArtworkRegistry`.
 */
object ArabicVocabularyCatalog {

    private data class RawWordSeed(
        val id: String,
        val word: String,
        val english: String,
        val category: VocabularyCategory,
        val difficulty: Int,
        val curriculumLevel: Int,
        val primaryLetter: String,
        val existingAudioClipId: String? = null
    )

    private val defaultActivities = listOf(
        ActivityType.WORDS_CHALLENGE,
        ActivityType.PHONETIC_DISCRIMINATION,
        ActivityType.WORD_TRAIN
    )

    private val rawSeeds: List<RawWordSeed> = listOf(
        // 1. ANIMALS (الْحَيَوَانَاتُ) - 18 words
        RawWordSeed("1", "أَسَدٌ", "Lion", VocabularyCategory.ANIMALS, 1, 1, "أ", "letter_alif_word_1"),
        RawWordSeed("w_rabbit", "أَرْنَبٌ", "Rabbit", VocabularyCategory.ANIMALS, 1, 1, "أ", "letter_alif_word_2"),
        RawWordSeed("w_duck", "بَطَّةٌ", "Duck", VocabularyCategory.ANIMALS, 1, 1, "ب", "letter_baa_word_1"),
        RawWordSeed("w_crocodile", "تِمْسَاحٌ", "Crocodile", VocabularyCategory.ANIMALS, 2, 2, "ت"),
        RawWordSeed("w_fox", "ثَعْلَبٌ", "Fox", VocabularyCategory.ANIMALS, 2, 2, "ث", "letter_thaa_word_1"),
        RawWordSeed("w_camel", "جَمَلٌ", "Camel", VocabularyCategory.ANIMALS, 1, 3, "ج", "letter_jeem_word_1"),
        RawWordSeed("w_horse", "حِصَانٌ", "Horse", VocabularyCategory.ANIMALS, 1, 3, "ح", "letter_haa_word_1"),
        RawWordSeed("w_sheep", "خَرُوفٌ", "Sheep", VocabularyCategory.ANIMALS, 1, 3, "خ", "letter_khaa_word_1"),
        RawWordSeed("w_bear", "دُبٌّ", "Bear", VocabularyCategory.ANIMALS, 1, 4, "د", "letter_daal_word_1"),
        RawWordSeed("w_wolf", "ذِئْبٌ", "Wolf", VocabularyCategory.ANIMALS, 2, 4, "ذ"),
        RawWordSeed("w_giraffe", "زَرَافَةٌ", "Giraffe", VocabularyCategory.ANIMALS, 2, 4, "ز", "letter_zaay_word_1"),
        RawWordSeed("w_fish", "سَمَكَةٌ", "Fish", VocabularyCategory.ANIMALS, 1, 5, "س", "letter_seen_word_1"),
        RawWordSeed("w_frog", "ضِفْدَعٌ", "Frog", VocabularyCategory.ANIMALS, 2, 6, "ض", "letter_daad_word_1"),
        RawWordSeed("w_antelope", "ظَبْيٌ", "Antelope", VocabularyCategory.ANIMALS, 3, 6, "ظ", "letter_dhaa_heavy_word_1"),
        RawWordSeed("w_gazelle", "غَزَالٌ", "Gazelle", VocabularyCategory.ANIMALS, 2, 7, "غ", "letter_ghayn_word_1"),
        RawWordSeed("w_elephant", "فِيلٌ", "Elephant", VocabularyCategory.ANIMALS, 1, 7, "ف", "letter_faa_word_2"),
        RawWordSeed("w_cat", "قِطَّةٌ", "Cat", VocabularyCategory.ANIMALS, 1, 7, "ق", "letter_qaaf_word_1"),
        RawWordSeed("w_dog", "كَلْبٌ", "Dog", VocabularyCategory.ANIMALS, 1, 8, "ك"),
        RawWordSeed("w_cow", "بَقَرَةٌ", "Cow", VocabularyCategory.ANIMALS, 1, 2, "ب"),
        RawWordSeed("w_goat", "مَاعِزٌ", "Goat", VocabularyCategory.ANIMALS, 2, 8, "م"),
        RawWordSeed("w_turtle", "سُلَحْفَاةٌ", "Turtle", VocabularyCategory.ANIMALS, 2, 5, "س"),
        RawWordSeed("w_whale", "حُوتٌ", "Whale", VocabularyCategory.ANIMALS, 1, 3, "ح"),
        RawWordSeed("w_dolphin", "دُلْفِينٌ", "Dolphin", VocabularyCategory.ANIMALS, 2, 4, "د"),
        RawWordSeed("w_tiger", "نِمْرٌ", "Tiger", VocabularyCategory.ANIMALS, 1, 9, "ن"),
        RawWordSeed("w_hedgehog", "قُنْفُذٌ", "Hedgehog", VocabularyCategory.ANIMALS, 3, 7, "ق"),

        // 2. BIRDS & INSECTS (الطُّيُورُ وَالْحَشَرَاتُ) - 16 words
        RawWordSeed("w_falcon", "صَقْرٌ", "Falcon", VocabularyCategory.BIRDS, 2, 5, "ص", "letter_saad_word_1"),
        RawWordSeed("w_sparrow", "عُصْفُورٌ", "Sparrow", VocabularyCategory.BIRDS, 2, 6, "ع", "letter_ayn_word_1"),
        RawWordSeed("w_butterfly", "فَرَاشَةٌ", "Butterfly", VocabularyCategory.BIRDS, 2, 7, "ف", "letter_faa_word_1"),
        RawWordSeed("w_bee", "نَحْلَةٌ", "Bee", VocabularyCategory.BIRDS, 1, 9, "ن", "letter_noon_word_1"),
        RawWordSeed("w_hoopoe", "هُدْهُدٌ", "Hoopoe", VocabularyCategory.BIRDS, 2, 9, "هـ", "letter_haa_light_word_1"),
        RawWordSeed("w_white_dove", "يَمَامَةٌ", "Dove", VocabularyCategory.BIRDS, 2, 10, "ي", "letter_yaa_word_2"),
        RawWordSeed("w_pigeon", "حَمَامَةٌ", "Pigeon", VocabularyCategory.BIRDS, 2, 3, "ح"),
        RawWordSeed("w_rooster", "دِيكٌ", "Rooster", VocabularyCategory.BIRDS, 1, 4, "د", "letter_daal_word_2"),
        RawWordSeed("w_chick", "كَتْكُوتٌ", "Chick", VocabularyCategory.BIRDS, 2, 8, "ك"),
        RawWordSeed("w_owl", "بُومَةٌ", "Owl", VocabularyCategory.BIRDS, 1, 2, "ب"),
        RawWordSeed("w_parrot", "بَبَّغَاءُ", "Parrot", VocabularyCategory.BIRDS, 3, 7, "ب"),
        RawWordSeed("w_peacock", "طَاوُوسٌ", "Peacock", VocabularyCategory.BIRDS, 3, 6, "ط"),
        RawWordSeed("w_penguin", "بَطْرِيقٌ", "Penguin", VocabularyCategory.BIRDS, 2, 6, "ب"),
        RawWordSeed("w_crow", "غُرَابٌ", "Crow", VocabularyCategory.BIRDS, 2, 7, "غ"),
        RawWordSeed("w_ant", "نَمْلَةٌ", "Ant", VocabularyCategory.BIRDS, 1, 9, "ن"),
        RawWordSeed("w_spider", "عَنْكَبُوتٌ", "Spider", VocabularyCategory.BIRDS, 3, 6, "ع"),

        // 3. FRUITS (الْفَوَاكِهُ) - 16 words
        RawWordSeed("w_apple", "تُفَّاحَةٌ", "Apple", VocabularyCategory.FRUITS, 1, 2, "ت", "letter_taa_word_1"),
        RawWordSeed("w_orange", "بُرْتُقَالٌ", "Orange", VocabularyCategory.FRUITS, 2, 2, "ب"),
        RawWordSeed("w_banana", "مَوْزٌ", "Banana", VocabularyCategory.FRUITS, 1, 8, "م", "letter_meem_word_1"),
        RawWordSeed("w_grapes", "عِنَبٌ", "Grapes", VocabularyCategory.FRUITS, 1, 6, "ع"),
        RawWordSeed("w_strawberry", "فَرَاوْلَةٌ", "Strawberry", VocabularyCategory.FRUITS, 2, 7, "ف"),
        RawWordSeed("w_lemon", "لَيْمُونٌ", "Lemon", VocabularyCategory.FRUITS, 2, 8, "ل", "letter_laam_word_1"),
        RawWordSeed("w_pomegranate", "رُمَّانٌ", "Pomegranate", VocabularyCategory.FRUITS, 2, 4, "ر", "letter_raa_word_1"),
        RawWordSeed("w_watermelon", "بِطِّيخٌ", "Watermelon", VocabularyCategory.FRUITS, 2, 2, "ب"),
        RawWordSeed("w_pineapple", "أَنَانَاسٌ", "Pineapple", VocabularyCategory.FRUITS, 2, 1, "أ"),
        RawWordSeed("w_mango", "مَانْجُو", "Mango", VocabularyCategory.FRUITS, 2, 8, "م"),
        RawWordSeed("w_cherry", "كَرَزٌ", "Cherry", VocabularyCategory.FRUITS, 1, 8, "ك"),
        RawWordSeed("w_fig", "تِينٌ", "Fig", VocabularyCategory.FRUITS, 1, 2, "ت"),
        RawWordSeed("w_dates", "تَمْرٌ", "Dates", VocabularyCategory.FRUITS, 1, 2, "ت"),
        RawWordSeed("w_pear", "كُمَّثْرَى", "Pear", VocabularyCategory.FRUITS, 3, 8, "ك"),
        RawWordSeed("w_peach", "خَوْخٌ", "Peach", VocabularyCategory.FRUITS, 1, 3, "خ"),
        RawWordSeed("w_apricot", "مِشْمِشٌ", "Apricot", VocabularyCategory.FRUITS, 2, 8, "م"),

        // 4. VEGETABLES (الْخَضْرَاوَاتُ) - 16 words
        RawWordSeed("w_carrot", "جَزَرٌ", "Carrot", VocabularyCategory.VEGETABLES, 1, 3, "ج", "letter_jeem_word_2"),
        RawWordSeed("w_cucumber", "خِيَارٌ", "Cucumber", VocabularyCategory.VEGETABLES, 2, 3, "خ"),
        RawWordSeed("w_tomato", "طَمَاطِمُ", "Tomato", VocabularyCategory.VEGETABLES, 2, 6, "ط"),
        RawWordSeed("w_corn", "ذُرَةٌ", "Corn", VocabularyCategory.VEGETABLES, 1, 4, "ذ", "letter_dhaal_word_1"),
        RawWordSeed("w_onion", "بَصَلٌ", "Onion", VocabularyCategory.VEGETABLES, 1, 2, "ب"),
        RawWordSeed("w_potato", "بَطَاطِسُ", "Potato", VocabularyCategory.VEGETABLES, 2, 2, "ب"),
        RawWordSeed("w_pepper", "فُلْفُلٌ", "Pepper", VocabularyCategory.VEGETABLES, 1, 7, "ف"),
        RawWordSeed("w_eggplant", "بَاذِنْجَانٌ", "Eggplant", VocabularyCategory.VEGETABLES, 3, 2, "ب"),
        RawWordSeed("w_garlic", "ثُومٌ", "Garlic", VocabularyCategory.VEGETABLES, 1, 2, "ث"),
        RawWordSeed("w_lettuce", "خَسٌّ", "Lettuce", VocabularyCategory.VEGETABLES, 1, 3, "خ"),
        RawWordSeed("w_peas", "بَازِلَّاءُ", "Peas", VocabularyCategory.VEGETABLES, 3, 2, "ب"),
        RawWordSeed("w_spinach", "سَبَانِخُ", "Spinach", VocabularyCategory.VEGETABLES, 3, 5, "س"),
        RawWordSeed("w_zucchini", "كُوسَا", "Zucchini", VocabularyCategory.VEGETABLES, 2, 8, "ك"),
        RawWordSeed("w_radish", "فُجْلٌ", "Radish", VocabularyCategory.VEGETABLES, 2, 7, "ف"),
        RawWordSeed("w_mint", "نَعْنَاعٌ", "Mint", VocabularyCategory.VEGETABLES, 2, 9, "ن"),
        RawWordSeed("w_olive", "زَيْتُونٌ", "Olive", VocabularyCategory.VEGETABLES, 2, 4, "ز"),

        // 5. FOOD & DRINK (الطَّعَامُ وَالشَّرَابُ) - 16 words
        RawWordSeed("w_milk", "حَلِيبٌ", "Milk", VocabularyCategory.FOOD, 1, 3, "ح", "letter_haa_word_2"),
        RawWordSeed("w_bread", "خُبْزٌ", "Bread", VocabularyCategory.FOOD, 1, 3, "خ"),
        RawWordSeed("w_cheese", "جُبْنٌ", "Cheese", VocabularyCategory.FOOD, 1, 3, "ج"),
        RawWordSeed("w_honey", "عَسَلٌ", "Honey", VocabularyCategory.FOOD, 1, 6, "ع", "letter_ayn_word_2"),
        RawWordSeed("w_egg", "بَيْضٌ", "Eggs", VocabularyCategory.FOOD, 1, 2, "ب"),
        RawWordSeed("w_cake", "كَعْكَةٌ", "Cake", VocabularyCategory.FOOD, 2, 8, "ك"),
        RawWordSeed("w_water", "مَاءٌ", "Water", VocabularyCategory.FOOD, 1, 8, "م"),
        RawWordSeed("w_juice", "عَصِيرٌ", "Juice", VocabularyCategory.FOOD, 2, 6, "ع"),
        RawWordSeed("w_tea", "شَايٌ", "Tea", VocabularyCategory.FOOD, 1, 5, "ش"),
        RawWordSeed("w_soup", "حَسَاءٌ", "Soup", VocabularyCategory.FOOD, 2, 3, "ح"),
        RawWordSeed("w_salt", "مِلْحٌ", "Salt", VocabularyCategory.FOOD, 1, 8, "م"),
        RawWordSeed("w_rice", "أَرُزٌّ", "Rice", VocabularyCategory.FOOD, 1, 1, "أ"),
        RawWordSeed("w_sugar", "سُكَّرٌ", "Sugar", VocabularyCategory.FOOD, 1, 5, "س"),
        RawWordSeed("w_yogurt", "لَبَنٌ", "Yogurt", VocabularyCategory.FOOD, 1, 8, "ل"),
        RawWordSeed("w_jam", "مُرَبًّى", "Jam", VocabularyCategory.FOOD, 2, 8, "م"),
        RawWordSeed("w_butter", "زُبْدَةٌ", "Butter", VocabularyCategory.FOOD, 2, 4, "ز"),

        // 6. COLORS (الْأَلْوَانُ) - 14 words
        RawWordSeed("w_red", "أَحْمَرُ", "Red", VocabularyCategory.COLORS, 1, 1, "أ"),
        RawWordSeed("w_blue", "أَزْرَقُ", "Blue", VocabularyCategory.COLORS, 1, 1, "أ"),
        RawWordSeed("w_green", "أَخْضَرُ", "Green", VocabularyCategory.COLORS, 1, 1, "أ"),
        RawWordSeed("w_yellow", "أَصْفَرُ", "Yellow", VocabularyCategory.COLORS, 1, 1, "أ"),
        RawWordSeed("w_orange_color", "بُرْتُقَالِيٌّ", "Orange Color", VocabularyCategory.COLORS, 2, 2, "ب"),
        RawWordSeed("w_purple", "بَنَفْسَجِيٌّ", "Purple", VocabularyCategory.COLORS, 3, 2, "ب"),
        RawWordSeed("w_pink", "وَرْدِيٌّ", "Pink", VocabularyCategory.COLORS, 2, 10, "و"),
        RawWordSeed("w_brown", "بُنِّيٌّ", "Brown", VocabularyCategory.COLORS, 1, 2, "ب"),
        RawWordSeed("w_white", "أَبْيَضُ", "White", VocabularyCategory.COLORS, 1, 1, "أ"),
        RawWordSeed("w_black", "أَسْوَدُ", "Black", VocabularyCategory.COLORS, 1, 1, "أ"),
        RawWordSeed("w_gray", "رَمَادِيٌّ", "Gray", VocabularyCategory.COLORS, 2, 4, "ر"),
        RawWordSeed("w_golden", "ذَهَبِيٌّ", "Golden", VocabularyCategory.COLORS, 2, 4, "ذ"),
        RawWordSeed("w_silver", "فِضِّيٌّ", "Silver", VocabularyCategory.COLORS, 2, 7, "ف"),
        RawWordSeed("w_sky_color", "سَمَاوِيٌّ", "Sky Blue", VocabularyCategory.COLORS, 2, 5, "س"),

        // 7. NUMBERS (الْأَرْقَامُ) - 15 words
        RawWordSeed("w_one", "وَاحِدٌ", "One", VocabularyCategory.NUMBERS, 1, 10, "و"),
        RawWordSeed("w_two", "اثْنَانِ", "Two", VocabularyCategory.NUMBERS, 1, 1, "أ"),
        RawWordSeed("w_three", "ثَلَاثَةٌ", "Three", VocabularyCategory.NUMBERS, 1, 2, "ث"),
        RawWordSeed("w_four", "أَرْبَعَةٌ", "Four", VocabularyCategory.NUMBERS, 1, 1, "أ"),
        RawWordSeed("w_five", "خَمْسَةٌ", "Five", VocabularyCategory.NUMBERS, 1, 3, "خ"),
        RawWordSeed("w_six", "سِتَّةٌ", "Six", VocabularyCategory.NUMBERS, 1, 5, "س"),
        RawWordSeed("w_seven", "سَبْعَةٌ", "Seven", VocabularyCategory.NUMBERS, 2, 5, "س"),
        RawWordSeed("w_eight", "ثَمَانِيَةٌ", "Eight", VocabularyCategory.NUMBERS, 2, 2, "ث"),
        RawWordSeed("w_nine", "تِسْعَةٌ", "Nine", VocabularyCategory.NUMBERS, 2, 2, "ت"),
        RawWordSeed("w_ten", "عَشَرَةٌ", "Ten", VocabularyCategory.NUMBERS, 1, 6, "ع"),
        RawWordSeed("w_zero", "صِفْرٌ", "Zero", VocabularyCategory.NUMBERS, 1, 5, "ص"),
        RawWordSeed("w_first", "أَوَّلُ", "First", VocabularyCategory.NUMBERS, 2, 1, "أ"),
        RawWordSeed("w_second", "ثَانِي", "Second", VocabularyCategory.NUMBERS, 2, 2, "ث"),
        RawWordSeed("w_half", "نِصْفٌ", "Half", VocabularyCategory.NUMBERS, 2, 9, "ن"),
        RawWordSeed("w_hundred", "مِائَةٌ", "Hundred", VocabularyCategory.NUMBERS, 3, 8, "م"),

        // 8. FAMILY (الْأُسْرَةُ) - 16 words
        RawWordSeed("w_father", "أَبٌ", "Father", VocabularyCategory.FAMILY, 1, 1, "أ"),
        RawWordSeed("w_mother", "أُمٌّ", "Mother", VocabularyCategory.FAMILY, 1, 1, "أ"),
        RawWordSeed("w_brother", "أَخٌ", "Brother", VocabularyCategory.FAMILY, 1, 1, "أ"),
        RawWordSeed("w_sister", "أُخْتٌ", "Sister", VocabularyCategory.FAMILY, 1, 1, "أ"),
        RawWordSeed("w_grandfather", "جَدٌّ", "Grandfather", VocabularyCategory.FAMILY, 1, 3, "ج"),
        RawWordSeed("w_grandmother", "جَدَّةٌ", "Grandmother", VocabularyCategory.FAMILY, 1, 3, "ج"),
        RawWordSeed("w_boy", "وَلَدٌ", "Boy", VocabularyCategory.FAMILY, 1, 10, "و"),
        RawWordSeed("w_girl", "بِنْتٌ", "Girl", VocabularyCategory.FAMILY, 1, 2, "ب"),
        RawWordSeed("w_baby", "طِفْلٌ", "Child", VocabularyCategory.FAMILY, 1, 6, "ط"),
        RawWordSeed("w_infant", "رَضِيعٌ", "Baby", VocabularyCategory.FAMILY, 2, 4, "ر"),
        RawWordSeed("w_uncle_p", "عَمٌّ", "Uncle", VocabularyCategory.FAMILY, 1, 6, "ع"),
        RawWordSeed("w_aunt_p", "عَمَّةٌ", "Aunt", VocabularyCategory.FAMILY, 1, 6, "ع"),
        RawWordSeed("w_uncle_m", "خَالٌ", "Maternal Uncle", VocabularyCategory.FAMILY, 1, 3, "خ"),
        RawWordSeed("w_aunt_m", "خَالَةٌ", "Maternal Aunt", VocabularyCategory.FAMILY, 1, 3, "خ"),
        RawWordSeed("w_friend", "صَدِيقٌ", "Friend", VocabularyCategory.FAMILY, 2, 5, "ص"),
        RawWordSeed("w_family", "أُسْرَةٌ", "Family", VocabularyCategory.FAMILY, 2, 1, "أ"),

        // 9. BODY PARTS (أَعْضَاءُ الْجِسْمِ) - 15 words
        RawWordSeed("w_hand", "يَدٌ", "Hand", VocabularyCategory.BODY_PARTS, 1, 10, "ي", "letter_yaa_word_1"),
        RawWordSeed("w_eye", "عَيْنٌ", "Eye", VocabularyCategory.BODY_PARTS, 1, 6, "ع"),
        RawWordSeed("w_ear", "أُذُنٌ", "Ear", VocabularyCategory.BODY_PARTS, 1, 1, "أ"),
        RawWordSeed("w_nose", "أَنْفٌ", "Nose", VocabularyCategory.BODY_PARTS, 1, 1, "أ"),
        RawWordSeed("w_mouth", "فَمٌ", "Mouth", VocabularyCategory.BODY_PARTS, 1, 7, "ف"),
        RawWordSeed("w_foot", "قَدَمٌ", "Foot", VocabularyCategory.BODY_PARTS, 1, 7, "ق"),
        RawWordSeed("w_hair", "شَعْرٌ", "Hair", VocabularyCategory.BODY_PARTS, 1, 5, "ش"),
        RawWordSeed("w_head", "رَأْسٌ", "Head", VocabularyCategory.BODY_PARTS, 1, 4, "ر"),
        RawWordSeed("w_face", "وَجْهٌ", "Face", VocabularyCategory.BODY_PARTS, 1, 10, "و"),
        RawWordSeed("w_tongue", "لِسَانٌ", "Tongue", VocabularyCategory.BODY_PARTS, 2, 8, "ل"),
        RawWordSeed("w_tooth", "سِنٌّ", "Tooth", VocabularyCategory.BODY_PARTS, 1, 5, "س"),
        RawWordSeed("w_finger", "إِصْبَعٌ", "Finger", VocabularyCategory.BODY_PARTS, 2, 1, "أ"),
        RawWordSeed("w_arm", "ذِرَاعٌ", "Arm", VocabularyCategory.BODY_PARTS, 2, 4, "ذ"),
        RawWordSeed("w_knee", "رُكْبَةٌ", "Knee", VocabularyCategory.BODY_PARTS, 2, 4, "ر"),
        RawWordSeed("w_shoulder", "كَتِفٌ", "Shoulder", VocabularyCategory.BODY_PARTS, 2, 8, "ك"),

        // 10. CLOTHES (الْمَلَابِسُ) - 15 words
        RawWordSeed("w_shirt", "قَمِيصٌ", "Shirt", VocabularyCategory.CLOTHES, 2, 7, "ق"),
        RawWordSeed("w_shoe", "حِذَاءٌ", "Shoe", VocabularyCategory.CLOTHES, 2, 3, "ح"),
        RawWordSeed("w_hat", "قُبَّعَةٌ", "Hat", VocabularyCategory.CLOTHES, 2, 7, "ق"),
        RawWordSeed("w_dress", "فُسْتَانٌ", "Dress", VocabularyCategory.CLOTHES, 2, 7, "ف"),
        RawWordSeed("w_pants", "بِنْطَالٌ", "Pants", VocabularyCategory.CLOTHES, 2, 2, "ب"),
        RawWordSeed("w_sock", "جَوْرَبٌ", "Sock", VocabularyCategory.CLOTHES, 2, 3, "ج"),
        RawWordSeed("w_coat", "مِعْطَفٌ", "Coat", VocabularyCategory.CLOTHES, 2, 8, "م"),
        RawWordSeed("w_glasses", "نَظَّارَةٌ", "Glasses", VocabularyCategory.CLOTHES, 2, 9, "ن"),
        RawWordSeed("w_belt", "حِزَامٌ", "Belt", VocabularyCategory.CLOTHES, 2, 3, "ح"),
        RawWordSeed("w_scarf", "وِشَاحٌ", "Scarf", VocabularyCategory.CLOTHES, 2, 10, "و"),
        RawWordSeed("w_gloves", "قُفَّازٌ", "Gloves", VocabularyCategory.CLOTHES, 2, 7, "ق"),
        RawWordSeed("w_pajama", "مَنَامَةٌ", "Pajamas", VocabularyCategory.CLOTHES, 2, 8, "م"),
        RawWordSeed("w_button", "زِرٌّ", "Button", VocabularyCategory.CLOTHES, 1, 4, "ز"),
        RawWordSeed("w_pocket", "جَيْبٌ", "Pocket", VocabularyCategory.CLOTHES, 1, 3, "ج"),
        RawWordSeed("w_clothes", "ثِيَابٌ", "Clothes", VocabularyCategory.CLOTHES, 2, 2, "ث"),

        // 11. HOME & FURNITURE (الْبَيْتُ وَالْأَثَاثُ) - 16 words
        RawWordSeed("w_house", "بَيْتٌ", "House", VocabularyCategory.HOME, 1, 2, "ب"),
        RawWordSeed("w_door", "بَابٌ", "Door", VocabularyCategory.HOME, 1, 2, "ب", "letter_baa_word_2"),
        RawWordSeed("w_window", "نَافِذَةٌ", "Window", VocabularyCategory.HOME, 2, 9, "ن"),
        RawWordSeed("w_key", "مِفْتَاحٌ", "Key", VocabularyCategory.HOME, 2, 8, "م", "letter_meem_word_2"),
        RawWordSeed("w_bed", "سَرِيرٌ", "Bed", VocabularyCategory.HOME, 1, 5, "س"),
        RawWordSeed("w_chair", "كُرْسِيٌّ", "Chair", VocabularyCategory.HOME, 2, 8, "ك"),
        RawWordSeed("w_table", "طَاوِلَةٌ", "Table", VocabularyCategory.HOME, 2, 6, "ط"),
        RawWordSeed("w_lamp", "مِصْبَاحٌ", "Lamp", VocabularyCategory.HOME, 2, 8, "م"),
        RawWordSeed("w_clock", "سَاعَةٌ", "Clock", VocabularyCategory.HOME, 1, 5, "س"),
        RawWordSeed("w_pillow", "وِسَادَةٌ", "Pillow", VocabularyCategory.HOME, 2, 10, "و"),
        RawWordSeed("w_mirror", "مِرْآةٌ", "Mirror", VocabularyCategory.HOME, 2, 8, "م"),
        RawWordSeed("w_carpet", "سَجَّادَةٌ", "Carpet", VocabularyCategory.HOME, 2, 5, "س"),
        RawWordSeed("w_kitchen", "مَطْبَخٌ", "Kitchen", VocabularyCategory.HOME, 2, 8, "م"),
        RawWordSeed("w_room", "غُرْفَةٌ", "Room", VocabularyCategory.HOME, 2, 7, "غ"),
        RawWordSeed("w_spoon", "مِلْعَقَةٌ", "Spoon", VocabularyCategory.HOME, 2, 8, "م"),
        RawWordSeed("w_cup", "كُوبٌ", "Cup", VocabularyCategory.HOME, 1, 8, "ك"),

        // 12. SCHOOL & LEARNING (الْمَدْرَسَةُ وَالتَّعَلُّمُ) - 16 words
        RawWordSeed("w_book", "كِتَابٌ", "Book", VocabularyCategory.SCHOOL, 1, 8, "ك", "letter_kaaf_word_1"),
        RawWordSeed("w_pen", "قَلَمٌ", "Pen", VocabularyCategory.SCHOOL, 1, 7, "ق"),
        RawWordSeed("w_bag", "حَقِيبَةٌ", "School Bag", VocabularyCategory.SCHOOL, 2, 3, "ح"),
        RawWordSeed("w_notebook", "دَفْتَرٌ", "Notebook", VocabularyCategory.SCHOOL, 2, 4, "د"),
        RawWordSeed("w_board", "سَبُّورَةٌ", "Board", VocabularyCategory.SCHOOL, 2, 5, "س"),
        RawWordSeed("w_ruler", "مِسْطَرَةٌ", "Ruler", VocabularyCategory.SCHOOL, 2, 8, "م"),
        RawWordSeed("w_scissors", "مِقَصٌّ", "Scissors", VocabularyCategory.SCHOOL, 2, 8, "م"),
        RawWordSeed("w_eraser", "مِمْحَاةٌ", "Eraser", VocabularyCategory.SCHOOL, 2, 8, "م"),
        RawWordSeed("w_bell", "جَرَسٌ", "Bell", VocabularyCategory.SCHOOL, 1, 3, "ج"),
        RawWordSeed("w_computer", "حَاسُوبٌ", "Computer", VocabularyCategory.SCHOOL, 2, 3, "ح"),
        RawWordSeed("w_envelope", "ظَرْفٌ", "Envelope", VocabularyCategory.SCHOOL, 2, 6, "ظ", "letter_dhaa_heavy_word_2"),
        RawWordSeed("w_classroom", "فَصْلٌ", "Classroom", VocabularyCategory.SCHOOL, 1, 7, "ف"),
        RawWordSeed("w_lesson", "دَرْسٌ", "Lesson", VocabularyCategory.SCHOOL, 1, 4, "د"),
        RawWordSeed("w_teacher", "مُعَلِّمٌ", "Teacher", VocabularyCategory.SCHOOL, 2, 8, "م"),
        RawWordSeed("w_student", "تِلْمِيذٌ", "Student", VocabularyCategory.SCHOOL, 2, 2, "ت"),
        RawWordSeed("w_paper", "وَرَقٌ", "Paper", VocabularyCategory.SCHOOL, 1, 10, "و"),

        // 13. TOYS & FUN (الْأَلْعَابُ وَالْمَرَحُ) - 15 words
        RawWordSeed("w_ball", "كُرَةٌ", "Ball", VocabularyCategory.TOYS_GAMES, 1, 8, "ك", "letter_kaaf_word_2"),
        RawWordSeed("w_toy", "لُعْبَةٌ", "Toy", VocabularyCategory.TOYS_GAMES, 1, 8, "ل", "letter_laam_word_2"),
        RawWordSeed("w_kite", "طَائِرَةٌ وَرَقِيَّةٌ", "Kite", VocabularyCategory.TOYS_GAMES, 3, 6, "ط"),
        RawWordSeed("w_crown", "تَاجٌ", "Crown", VocabularyCategory.TOYS_GAMES, 1, 2, "ت", "letter_taa_word_2"),
        RawWordSeed("w_tent", "خَيْمَةٌ", "Tent", VocabularyCategory.TOYS_GAMES, 2, 3, "خ", "letter_khaa_word_2"),
        RawWordSeed("w_drum", "طَبْلٌ", "Drum", VocabularyCategory.TOYS_GAMES, 1, 6, "ط", "letter_taa_heavy_word_2"),
        RawWordSeed("w_box", "صُنْدُوقٌ", "Treasure Box", VocabularyCategory.TOYS_GAMES, 2, 5, "ص"),
        RawWordSeed("w_balloon", "بَالُونٌ", "Balloon", VocabularyCategory.TOYS_GAMES, 2, 2, "ب"),
        RawWordSeed("w_gift", "هَدِيَّةٌ", "Gift", VocabularyCategory.TOYS_GAMES, 2, 9, "هـ"),
        RawWordSeed("w_puzzle", "لُغْزٌ", "Puzzle", VocabularyCategory.TOYS_GAMES, 2, 8, "ل"),
        RawWordSeed("w_swing", "أُرْجُوحَةٌ", "Swing", VocabularyCategory.TOYS_GAMES, 3, 1, "أ"),
        RawWordSeed("w_whistle", "صَفَّارَةٌ", "Whistle", VocabularyCategory.TOYS_GAMES, 2, 5, "ص"),
        RawWordSeed("w_mask", "قِنَاعٌ", "Mask", VocabularyCategory.TOYS_GAMES, 2, 7, "ق"),
        RawWordSeed("w_medal", "وِسَامٌ", "Medal", VocabularyCategory.TOYS_GAMES, 2, 10, "و"),
        RawWordSeed("w_story", "قِصَّةٌ", "Story", VocabularyCategory.TOYS_GAMES, 1, 7, "ق"),

        // 14. TRANSPORT (الْمُوَاصَلَاتُ) - 15 words
        RawWordSeed("w_car", "سَيَّارَةٌ", "Car", VocabularyCategory.TRANSPORT, 1, 5, "س", "letter_seen_word_2"),
        RawWordSeed("w_airplane", "طَيَّارَةٌ", "Airplane", VocabularyCategory.TRANSPORT, 1, 6, "ط", "letter_taa_heavy_word_1"),
        RawWordSeed("w_train", "قِطَارٌ", "Train", VocabularyCategory.TRANSPORT, 1, 7, "ق"),
        RawWordSeed("w_ship", "سَفِينَةٌ", "Ship", VocabularyCategory.TRANSPORT, 2, 5, "س"),
        RawWordSeed("w_bicycle", "دَرَّاجَةٌ", "Bicycle", VocabularyCategory.TRANSPORT, 2, 4, "د"),
        RawWordSeed("w_bus", "حَافِلَةٌ", "Bus", VocabularyCategory.TRANSPORT, 2, 3, "ح"),
        RawWordSeed("w_rocket", "صَارُوخٌ", "Rocket", VocabularyCategory.TRANSPORT, 2, 5, "ص", "letter_saad_word_2"),
        RawWordSeed("w_boat", "قَارِبٌ", "Boat", VocabularyCategory.TRANSPORT, 1, 7, "ق"),
        RawWordSeed("w_truck", "شَاحِنَةٌ", "Truck", VocabularyCategory.TRANSPORT, 2, 5, "ش"),
        RawWordSeed("w_helicopter", "مِرْوَحِيَّةٌ", "Helicopter", VocabularyCategory.TRANSPORT, 3, 8, "م"),
        RawWordSeed("w_submarine", "غَوَّاصَةٌ", "Submarine", VocabularyCategory.TRANSPORT, 3, 7, "غ"),
        RawWordSeed("w_ambulance", "سَيَّارَةُ إِسْعَافٍ", "Ambulance", VocabularyCategory.TRANSPORT, 3, 5, "س"),
        RawWordSeed("w_cart", "عَرَبَةٌ", "Cart", VocabularyCategory.TRANSPORT, 2, 6, "ع"),
        RawWordSeed("w_motorcycle", "دَرَّاجَةٌ نَارِيَّةٌ", "Motorcycle", VocabularyCategory.TRANSPORT, 3, 4, "د"),
        RawWordSeed("w_wheel", "عَجَلَةٌ", "Wheel", VocabularyCategory.TRANSPORT, 2, 6, "ع"),

        // 15. NATURE & UNIVERSE (الطَّبِيعَةُ وَالْكَوْنُ) - 18 words
        RawWordSeed("w_sun", "شَمْسٌ", "Sun", VocabularyCategory.NATURE, 1, 5, "ش", "letter_sheen_word_1"),
        RawWordSeed("w_moon", "قَمَرٌ", "Moon", VocabularyCategory.NATURE, 1, 7, "ق", "letter_qaaf_word_2"),
        RawWordSeed("w_crescent", "هِلَالٌ", "Crescent", VocabularyCategory.NATURE, 2, 9, "هـ", "letter_haa_light_word_2"),
        RawWordSeed("w_star", "نَجْمَةٌ", "Star", VocabularyCategory.NATURE, 1, 9, "ن", "letter_noon_word_2"),
        RawWordSeed("w_tree", "شَجَرَةٌ", "Tree", VocabularyCategory.NATURE, 1, 5, "ش", "letter_sheen_word_2"),
        RawWordSeed("w_rose", "وَرْدَةٌ", "Rose", VocabularyCategory.NATURE, 1, 10, "و", "letter_waaw_word_1"),
        RawWordSeed("w_leaf", "وَرَقَةٌ", "Leaf", VocabularyCategory.NATURE, 1, 10, "و", "letter_waaw_word_2"),
        RawWordSeed("w_flower", "زَهْرَةٌ", "Flower", VocabularyCategory.NATURE, 1, 4, "ز", "letter_zaay_word_2"),
        RawWordSeed("w_palm", "نَخْلَةٌ", "Palm Tree", VocabularyCategory.NATURE, 2, 9, "ن"),
        RawWordSeed("w_sea", "بَحْرٌ", "Sea", VocabularyCategory.NATURE, 1, 2, "ب"),
        RawWordSeed("w_river", "نَهْرٌ", "River", VocabularyCategory.NATURE, 1, 9, "ن"),
        RawWordSeed("w_mountain", "جَبَلٌ", "Mountain", VocabularyCategory.NATURE, 1, 3, "ج"),
        RawWordSeed("w_desert", "صَحْرَاءُ", "Desert", VocabularyCategory.NATURE, 2, 5, "ص"),
        RawWordSeed("w_beach", "شَاطِئٌ", "Beach", VocabularyCategory.NATURE, 2, 5, "ش"),
        RawWordSeed("w_island", "جَزِيرَةٌ", "Island", VocabularyCategory.NATURE, 2, 3, "ج"),
        RawWordSeed("w_feather", "رِيشَةٌ", "Feather", VocabularyCategory.NATURE, 2, 4, "ر", "letter_raa_word_2"),
        RawWordSeed("w_tail", "ذَيْلٌ", "Tail", VocabularyCategory.NATURE, 1, 4, "ذ", "letter_dhaal_word_2"),
        RawWordSeed("w_sky", "سَمَاءٌ", "Sky", VocabularyCategory.NATURE, 1, 5, "س"),

        // 16. WEATHER & SEASONS (الطَّقْسُ وَالْفُصُولُ) - 14 words
        RawWordSeed("w_cloud", "غَيْمَةٌ", "Cloud", VocabularyCategory.WEATHER_SEASONS, 2, 7, "غ", "letter_ghayn_word_2"),
        RawWordSeed("w_rain", "مَطَرٌ", "Rain", VocabularyCategory.WEATHER_SEASONS, 1, 8, "م"),
        RawWordSeed("w_snow", "ثَلْجٌ", "Snow", VocabularyCategory.WEATHER_SEASONS, 1, 2, "ث", "letter_thaa_word_2"),
        RawWordSeed("w_lightning", "بَرْقٌ", "Lightning", VocabularyCategory.WEATHER_SEASONS, 1, 2, "ب"),
        RawWordSeed("w_wind", "رِيحٌ", "Wind", VocabularyCategory.WEATHER_SEASONS, 1, 4, "ر"),
        RawWordSeed("w_rainbow", "قَوْسُ قُزَحَ", "Rainbow", VocabularyCategory.WEATHER_SEASONS, 3, 7, "ق"),
        RawWordSeed("w_light", "ضَوْءٌ", "Light", VocabularyCategory.WEATHER_SEASONS, 1, 6, "ض", "letter_daad_word_2"),
        RawWordSeed("w_spring", "رَبِيعٌ", "Spring", VocabularyCategory.WEATHER_SEASONS, 2, 4, "ر"),
        RawWordSeed("w_summer", "صَيْفٌ", "Summer", VocabularyCategory.WEATHER_SEASONS, 1, 5, "ص"),
        RawWordSeed("w_autumn", "خَرِيفٌ", "Autumn", VocabularyCategory.WEATHER_SEASONS, 2, 3, "خ"),
        RawWordSeed("w_winter", "شِتَاءٌ", "Winter", VocabularyCategory.WEATHER_SEASONS, 2, 5, "ش"),
        RawWordSeed("w_thunder", "رَعْدٌ", "Thunder", VocabularyCategory.WEATHER_SEASONS, 1, 4, "ر"),
        RawWordSeed("w_shadow", "ظِلٌّ", "Shadow", VocabularyCategory.WEATHER_SEASONS, 1, 6, "ظ"),
        RawWordSeed("w_breeze", "نَسِيمٌ", "Breeze", VocabularyCategory.WEATHER_SEASONS, 2, 9, "ن"),

        // 17. DAILY ACTIONS (أَفْعَالٌ يَوْمِيَّةٌ) - 18 words (intentionally unillustrated abstract verbs)
        RawWordSeed("w_read", "يَقْرَأُ", "Reads", VocabularyCategory.DAILY_ACTIONS, 2, 10, "ي"),
        RawWordSeed("w_write", "يَكْتُبُ", "Writes", VocabularyCategory.DAILY_ACTIONS, 2, 10, "ي"),
        RawWordSeed("w_draw", "يَرْسُمُ", "Draws", VocabularyCategory.DAILY_ACTIONS, 2, 10, "ي"),
        RawWordSeed("w_play", "يَلْعَبُ", "Plays", VocabularyCategory.DAILY_ACTIONS, 2, 10, "ي"),
        RawWordSeed("w_eat", "يَأْكُلُ", "Eats", VocabularyCategory.DAILY_ACTIONS, 2, 10, "ي"),
        RawWordSeed("w_drink", "يَشْرَبُ", "Drinks", VocabularyCategory.DAILY_ACTIONS, 2, 10, "ي"),
        RawWordSeed("w_sleep", "يَنَامُ", "Sleeps", VocabularyCategory.DAILY_ACTIONS, 2, 10, "ي"),
        RawWordSeed("w_wake", "يَسْتَيْقِظُ", "Wakes up", VocabularyCategory.DAILY_ACTIONS, 3, 10, "ي"),
        RawWordSeed("w_run", "يَجْرِي", "Runs", VocabularyCategory.DAILY_ACTIONS, 2, 10, "ي"),
        RawWordSeed("w_jump", "يَقْفِزُ", "Jumps", VocabularyCategory.DAILY_ACTIONS, 2, 10, "ي"),
        RawWordSeed("w_swim", "يَسْبَحُ", "Swims", VocabularyCategory.DAILY_ACTIONS, 2, 10, "ي"),
        RawWordSeed("w_listen", "يَسْمَعُ", "Listens", VocabularyCategory.DAILY_ACTIONS, 2, 10, "ي"),
        RawWordSeed("w_smile", "يَبْتَسِمُ", "Smiles", VocabularyCategory.DAILY_ACTIONS, 2, 10, "ي"),
        RawWordSeed("w_help", "يُسَاعِدُ", "Helps", VocabularyCategory.DAILY_ACTIONS, 2, 10, "ي"),
        RawWordSeed("w_open", "يَفْتَحُ", "Opens", VocabularyCategory.DAILY_ACTIONS, 2, 10, "ي"),
        RawWordSeed("w_wash", "يَغْسِلُ", "Washes", VocabularyCategory.DAILY_ACTIONS, 2, 10, "ي"),
        RawWordSeed("w_learn", "يَتَعَلَّمُ", "Learns", VocabularyCategory.DAILY_ACTIONS, 2, 10, "ي"),
        RawWordSeed("w_sing", "يُغَنِّي", "Sings", VocabularyCategory.DAILY_ACTIONS, 2, 10, "ي"),

        // 18. FEELINGS & ADJECTIVES (الْمَشَاعِرُ وَالصِّفَاتُ) - 16 words
        RawWordSeed("w_happy", "سَعِيدٌ", "Happy", VocabularyCategory.FEELINGS, 2, 5, "س"),
        RawWordSeed("w_joyful", "فَرِحٌ", "Joyful", VocabularyCategory.FEELINGS, 1, 7, "ف"),
        RawWordSeed("w_calm", "هَادِئٌ", "Calm", VocabularyCategory.FEELINGS, 2, 9, "هـ"),
        RawWordSeed("w_brave", "شُجَاعٌ", "Brave", VocabularyCategory.FEELINGS, 2, 5, "ش"),
        RawWordSeed("w_smart", "ذَكِيٌّ", "Smart", VocabularyCategory.FEELINGS, 1, 4, "ذ"),
        RawWordSeed("w_kind", "لَطِيفٌ", "Kind", VocabularyCategory.FEELINGS, 2, 8, "ل"),
        RawWordSeed("w_strong", "قَوِيٌّ", "Strong", VocabularyCategory.FEELINGS, 1, 7, "ق"),
        RawWordSeed("w_beautiful", "جَمِيلٌ", "Beautiful", VocabularyCategory.FEELINGS, 2, 3, "ج"),
        RawWordSeed("w_big", "كَبِيرٌ", "Big", VocabularyCategory.FEELINGS, 1, 8, "ك"),
        RawWordSeed("w_small", "صَغِيرٌ", "Small", VocabularyCategory.FEELINGS, 1, 5, "ص"),
        RawWordSeed("w_fast", "سَرِيعٌ", "Fast", VocabularyCategory.FEELINGS, 2, 5, "س"),
        RawWordSeed("w_clean", "نَظِيفٌ", "Clean", VocabularyCategory.FEELINGS, 2, 9, "ن"),
        RawWordSeed("w_tall", "طَوِيلٌ", "Tall", VocabularyCategory.FEELINGS, 2, 6, "ط"),
        RawWordSeed("w_short", "قَصِيرٌ", "Short", VocabularyCategory.FEELINGS, 2, 7, "ق"),
        RawWordSeed("w_new", "جَدِيدٌ", "New", VocabularyCategory.FEELINGS, 1, 3, "ج"),
        RawWordSeed("w_honest", "صَادِقٌ", "Honest", VocabularyCategory.FEELINGS, 2, 5, "ص"),

        // 19. SHAPES (الْأَشْكَالُ الْهَنْدَسِيَّةُ) - 10 words
        RawWordSeed("w_circle", "دَائِرَةٌ", "Circle", VocabularyCategory.SHAPES, 2, 4, "د"),
        RawWordSeed("w_square", "مُرَبَّعٌ", "Square", VocabularyCategory.SHAPES, 2, 8, "م"),
        RawWordSeed("w_triangle", "مُثَلَّثٌ", "Triangle", VocabularyCategory.SHAPES, 2, 8, "م"),
        RawWordSeed("w_rectangle", "مُسْتَطِيلٌ", "Rectangle", VocabularyCategory.SHAPES, 3, 8, "م"),
        RawWordSeed("w_heart", "قَلْبٌ", "Heart", VocabularyCategory.SHAPES, 1, 7, "ق"),
        RawWordSeed("w_oval", "بَيْضَاوِيٌّ", "Oval", VocabularyCategory.SHAPES, 3, 2, "ب"),
        RawWordSeed("w_diamond", "مُعَيَّنٌ", "Diamond", VocabularyCategory.SHAPES, 2, 8, "م"),
        RawWordSeed("w_cube", "مُكَعَّبٌ", "Cube", VocabularyCategory.SHAPES, 2, 8, "م"),
        RawWordSeed("w_line", "خَطٌّ", "Line", VocabularyCategory.SHAPES, 1, 3, "خ"),
        RawWordSeed("w_dot", "نُقْطَةٌ", "Dot", VocabularyCategory.SHAPES, 1, 9, "ن"),

        // 20. PLACES (الْأَمَاكِنُ) - 16 words
        RawWordSeed("w_school", "مَدْرَسَةٌ", "School", VocabularyCategory.PLACES, 2, 8, "م"),
        RawWordSeed("w_library", "مَكْتَبَةٌ", "Library", VocabularyCategory.PLACES, 2, 8, "م"),
        RawWordSeed("w_market", "سُوقٌ", "Market", VocabularyCategory.PLACES, 1, 5, "س"),
        RawWordSeed("w_castle", "قَصْرٌ", "Castle", VocabularyCategory.PLACES, 1, 7, "ق"),
        RawWordSeed("w_bridge", "جِسْرٌ", "Bridge", VocabularyCategory.PLACES, 1, 3, "ج"),
        RawWordSeed("w_road", "طَرِيقٌ", "Road", VocabularyCategory.PLACES, 2, 6, "ط"),
        RawWordSeed("w_garden", "حَدِيقَةٌ", "Garden", VocabularyCategory.PLACES, 2, 3, "ح"),
        RawWordSeed("w_forest", "غَابَةٌ", "Forest", VocabularyCategory.PLACES, 2, 7, "غ"),
        RawWordSeed("w_city", "مَدِينَةٌ", "City", VocabularyCategory.PLACES, 2, 8, "م"),
        RawWordSeed("w_village", "قَرْيَةٌ", "Village", VocabularyCategory.PLACES, 2, 7, "ق"),
        RawWordSeed("w_farm", "مَزْرَعَةٌ", "Farm", VocabularyCategory.PLACES, 2, 8, "م"),
        RawWordSeed("w_playground", "مَلْعَبٌ", "Playground", VocabularyCategory.PLACES, 2, 8, "م"),
        RawWordSeed("w_museum", "مَتْحَفٌ", "Museum", VocabularyCategory.PLACES, 2, 8, "م"),
        RawWordSeed("w_hospital", "مُسْتَشْفَى", "Hospital", VocabularyCategory.PLACES, 3, 8, "م"),
        RawWordSeed("w_station", "مَحَطَّةٌ", "Station", VocabularyCategory.PLACES, 2, 8, "م"),
        RawWordSeed("w_harbor", "مِينَاءٌ", "Harbor", VocabularyCategory.PLACES, 2, 8, "م")
    )

    // Additional rich vocalized words to guarantee > 320 unique words across the curriculum
    private val extraSeeds: List<RawWordSeed> = listOf(
        RawWordSeed("w_gold", "ذَهَبٌ", "Gold", VocabularyCategory.NATURE, 1, 4, "ذ"),
        RawWordSeed("w_grass", "عُشْبٌ", "Grass", VocabularyCategory.NATURE, 1, 6, "ع"),
        RawWordSeed("w_seeds", "بُذُورٌ", "Seeds", VocabularyCategory.NATURE, 2, 2, "ب"),
        RawWordSeed("w_nest", "عُشٌّ", "Nest", VocabularyCategory.NATURE, 1, 6, "ع"),
        RawWordSeed("w_lake", "بُحَيْرَةٌ", "Lake", VocabularyCategory.NATURE, 2, 2, "ب"),
        RawWordSeed("w_rock", "صَخْرَةٌ", "Rock", VocabularyCategory.NATURE, 2, 5, "ص"),
        RawWordSeed("w_sand", "رَمْلٌ", "Sand", VocabularyCategory.NATURE, 1, 4, "ر"),
        RawWordSeed("w_earth", "أَرْضٌ", "Earth", VocabularyCategory.NATURE, 1, 1, "أ"),
        RawWordSeed("w_well", "بِئْرٌ", "Well", VocabularyCategory.NATURE, 2, 2, "ب"),
        RawWordSeed("w_mosque", "مَسْجِدٌ", "Mosque", VocabularyCategory.PLACES, 2, 8, "م"),
        RawWordSeed("w_bakery", "مَخْبَزٌ", "Bakery", VocabularyCategory.PLACES, 2, 8, "م"),
        RawWordSeed("w_airport", "مَطَارٌ", "Airport", VocabularyCategory.PLACES, 2, 8, "م"),
        RawWordSeed("w_zoo", "حَدِيقَةُ الْحَيَوَانِ", "Zoo", VocabularyCategory.PLACES, 3, 3, "ح"),
        RawWordSeed("w_port", "مَرْفَأٌ", "Port", VocabularyCategory.PLACES, 3, 8, "م"),
        RawWordSeed("w_cake_piece", "بَسْكَوِيتٌ", "Biscuit", VocabularyCategory.FOOD, 2, 2, "ب"),
        RawWordSeed("w_meat", "لَحْمٌ", "Meat", VocabularyCategory.FOOD, 1, 8, "ل"),
        RawWordSeed("w_chicken", "دَجَاجٌ", "Chicken", VocabularyCategory.FOOD, 2, 4, "د"),
        RawWordSeed("w_ice_cream", "مُثَلَّجَاتٌ", "Ice Cream", VocabularyCategory.FOOD, 3, 8, "م"),
        RawWordSeed("w_coffee", "قَهْوَةٌ", "Coffee", VocabularyCategory.FOOD, 2, 7, "ق"),
        RawWordSeed("w_oil", "زَيْتٌ", "Oil", VocabularyCategory.FOOD, 1, 4, "ز"),
        RawWordSeed("w_flour", "دَقِيقٌ", "Flour", VocabularyCategory.FOOD, 2, 4, "د"),
        RawWordSeed("w_soup_pot", "قِدْرٌ", "Cooking Pot", VocabularyCategory.HOME, 1, 7, "ق"),
        RawWordSeed("w_plate", "صَحْنٌ", "Plate", VocabularyCategory.HOME, 1, 5, "ص"),
        RawWordSeed("w_knife_safe", "شَوْكَةٌ", "Fork", VocabularyCategory.HOME, 2, 5, "ش"),
        RawWordSeed("w_blanket", "بَطَّانِيَّةٌ", "Blanket", VocabularyCategory.HOME, 3, 2, "ب"),
        RawWordSeed("w_sofa", "أَرِيكَةٌ", "Sofa", VocabularyCategory.HOME, 2, 1, "أ"),
        RawWordSeed("w_curtain", "سِتَارٌ", "Curtain", VocabularyCategory.HOME, 1, 5, "س"),
        RawWordSeed("w_teapot", "إِبْرِيقٌ", "Pitcher", VocabularyCategory.HOME, 2, 1, "أ"),
        RawWordSeed("w_bucket", "دَلْوٌ", "Bucket", VocabularyCategory.HOME, 1, 4, "د"),
        RawWordSeed("w_rope", "حَبْلٌ", "Rope", VocabularyCategory.HOME, 1, 3, "ح"),
        RawWordSeed("w_cover", "غِطَاءٌ", "Cover", VocabularyCategory.HOME, 2, 7, "غ"),
        RawWordSeed("w_magnet", "مَغْنَاطِيسٌ", "Magnet", VocabularyCategory.SCHOOL, 3, 8, "م"),
        RawWordSeed("w_paint_brush", "فُرْشَاةٌ", "Brush", VocabularyCategory.SCHOOL, 2, 7, "ف"),
        RawWordSeed("w_colors_box", "أَلْوَانٌ", "Colors", VocabularyCategory.SCHOOL, 2, 1, "أ"),
        RawWordSeed("w_map", "خَرِيطَةٌ", "Map", VocabularyCategory.SCHOOL, 2, 3, "خ"),
        RawWordSeed("w_alphabet", "حُرُوفٌ", "Letters", VocabularyCategory.SCHOOL, 2, 3, "ح"),
        RawWordSeed("w_word", "كَلِمَةٌ", "Word", VocabularyCategory.SCHOOL, 2, 8, "ك"),
        RawWordSeed("w_sentence", "جُمْلَةٌ", "Sentence", VocabularyCategory.SCHOOL, 2, 3, "ج"),
        RawWordSeed("w_number", "رَقْمٌ", "Number", VocabularyCategory.NUMBERS, 1, 4, "ر"),
        RawWordSeed("w_morning", "صَبَاحٌ", "Morning", VocabularyCategory.WEATHER_SEASONS, 2, 5, "ص"),
        RawWordSeed("w_evening", "مَسَاءٌ", "Evening", VocabularyCategory.WEATHER_SEASONS, 2, 8, "م"),
        RawWordSeed("w_night", "لَيْلٌ", "Night", VocabularyCategory.WEATHER_SEASONS, 1, 8, "ل"),
        RawWordSeed("w_day", "نَهَارٌ", "Daytime", VocabularyCategory.WEATHER_SEASONS, 2, 9, "ن"),
        RawWordSeed("w_police", "شُرْطِيٌّ", "Police Officer", VocabularyCategory.FAMILY, 2, 5, "ش"),
        RawWordSeed("w_doctor", "طَبِيبٌ", "Doctor", VocabularyCategory.FAMILY, 2, 6, "ط"),
        RawWordSeed("w_engineer", "مُهَنْدِسٌ", "Engineer", VocabularyCategory.FAMILY, 3, 8, "م"),
        RawWordSeed("w_painter", "رَسَّامٌ", "Painter", VocabularyCategory.FAMILY, 2, 4, "ر"),
        RawWordSeed("w_pilot", "طَيَّارٌ", "Pilot", VocabularyCategory.FAMILY, 2, 6, "ط"),
        RawWordSeed("w_farmer", "فَلَّاحٌ", "Farmer", VocabularyCategory.FAMILY, 2, 7, "ف"),
        RawWordSeed("w_thank", "يَشْكُرُ", "Thanks", VocabularyCategory.DAILY_ACTIONS, 2, 10, "ي"),
        RawWordSeed("w_think", "يُفَكِّرُ", "Thinks", VocabularyCategory.DAILY_ACTIONS, 2, 10, "ي"),
        RawWordSeed("w_share", "يُشَارِكُ", "Shares", VocabularyCategory.DAILY_ACTIONS, 2, 10, "ي"),
        RawWordSeed("w_count", "يَعُدُّ", "Counts", VocabularyCategory.DAILY_ACTIONS, 2, 10, "ي")
    )

    val allWords: List<VocabularyEntry> = run {
        val combined = rawSeeds + extraSeeds
        val idsByCategory = combined.groupBy { it.category }.mapValues { (_, list) -> list.map { it.id } }
        combined.map { seed ->
            val unvoc = ArabicWordUtils.stripDiacriticsAndTatweel(seed.word)
            val letters = unvoc.map { ch ->
                when (ch) {
                    'ا', 'أ', 'إ', 'آ' -> "أ"
                    'ه', 'ة' -> "هـ"
                    'ى' -> "ي"
                    else -> ch.toString()
                }
            }.distinct()
            val clipId = seed.existingAudioClipId ?: "vocab_${seed.id}"
            val artworkKey = seed.id.takeIf { HuroofiArtworkRegistry.vocabularyDrawable(it) != null }
                ?: seed.word.takeIf(HuroofiArtworkRegistry::hasDedicatedIllustration)
            val distractors = idsByCategory[seed.category]
                .orEmpty()
                .filter { it != seed.id }
                .take(3)
            VocabularyEntry(
                id = seed.id,
                word = seed.word,
                unvocalizedWord = unvoc,
                englishTranslation = seed.english,
                category = seed.category,
                difficultyLevel = seed.difficulty,
                curriculumLevelId = seed.curriculumLevel,
                targetLetters = letters,
                primaryLetter = seed.primaryLetter,
                audioClipId = clipId,
                visualAssetKey = artworkKey,
                hasVerifiedVisualAsset = artworkKey != null,
                linkedActivities = defaultActivities,
                distractorIds = distractors
            )
        }
    }

    private val wordsById: Map<String, VocabularyEntry> = allWords.associateBy { it.id }
    private val wordsByCategory: Map<VocabularyCategory, List<VocabularyEntry>> = allWords.groupBy { it.category }

    fun getWord(id: String): VocabularyEntry? = wordsById[id]

    fun wordsForCategory(category: VocabularyCategory): List<VocabularyEntry> =
        wordsByCategory[category].orEmpty()

    fun wordsWithVerifiedArtwork(): List<VocabularyEntry> =
        allWords.filter { it.hasVerifiedVisualAsset }

    fun wordsWithoutArtwork(): List<VocabularyEntry> =
        allWords.filter { !it.hasVerifiedVisualAsset }

    fun wordsForLetter(letterChar: String): List<VocabularyEntry> =
        allWords.filter { it.primaryLetter == letterChar || letterChar in it.targetLetters }

    fun wordsForLevel(levelId: Int): List<VocabularyEntry> =
        allWords.filter { it.curriculumLevelId == levelId }

    fun toVocabularyCards(entries: List<VocabularyEntry> = allWords): List<VocabularyCard> {
        return entries.map { entry ->
            VocabularyCard(
                id = entry.id,
                word = entry.word,
                letter = entry.primaryLetter,
                category = entry.category.titleAr,
                translation = entry.englishTranslation,
                emojiOrIcon = entry.visualAssetKey ?: ""
            )
        }
    }
}
