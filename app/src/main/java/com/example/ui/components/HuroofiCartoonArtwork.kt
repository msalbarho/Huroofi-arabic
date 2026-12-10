package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.ui.theme.ButtonGoldShadow
import com.example.ui.theme.ButtonGoldTop
import com.example.ui.theme.ButtonPurpleBottom
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CheerfulRed
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.GoldenYellow
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.WarmOrange
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Registry of verified, dedicated vector/photo illustrations (zero emojis, zero shared mismatched art).
 */
object HuroofiArtworkRegistry {
    private val baseDedicatedWordKeys: Set<String> = setOf(
        "أَسَدٌ", "أَسَد", "بَطَّةٌ", "بَطَّة", "تُفَّاحٌ", "تُفَّاحَة", "تُفَّاحَةٌ",
        "ثَعْلَبٌ", "ثَعْلَب", "جَمَلٌ", "جَمَل", "حِصَانٌ", "حِصَان", "خَرُوفٌ", "خَرُوف",
        "دُبٌّ", "دُبّ", "رُمَّانٌ", "رُمَّان", "عِنَبٌ", "زَرَافَةٌ", "زَرَافَة",
        "سَمَكَةٌ", "سَمَكَة", "شَمْسٌ", "شَمْس", "صَقْرٌ", "صَقْر", "هُدْهُدٌ", "هُدْهُد",
        "ضِفْدَعٌ", "ضِفْدَع", "طَيَّارَةٌ", "طَيَّارَة", "ظَبْيٌ", "ظَبْي", "غَزَالٌ", "غَزَال",
        "عُصْفُورٌ", "عُصْفُور", "فَرَاشَةٌ", "فَرَاشَة", "قِطَّةٌ", "قِطَّة",
        "كِتَابٌ", "كِتَاب", "لَيْمُونٌ", "لَيْمُون", "مَوْزٌ", "مَوْز",
        "نَحْلَةٌ", "نَحْلَة", "وَرْدَةٌ", "وَرْدَة", "يَدٌ", "يَد",
        "تِمْسَاحٌ", "فِيلٌ", "بُرْتُقَالٌ", "فَرَاوْلَةٌ",
        "أَحْمَرُ", "أَزْرَقُ", "أَخْضَرُ", "أَصْفَرُ",
        "وَاحِدٌ", "وَاحِدٌ (١)", "اثْنَانِ", "اثْنَانِ (٢)", "ثَلَاثَةٌ", "ثَلَاثَةٌ (٣)", "ثَلاَثَةٌ (٣)", "أَرْبَعَةٌ", "أَرْبَعَةٌ (٤)",
        "سَيَّارَةٌ", "قِطَارٌ", "سَفِينَةٌ", "قَلَمٌ",
        "جَزَرٌ", "جَزَرَةٌ", "خِيَارٌ", "خِيَارَةٌ", "طَمَاطِمُ", "حَلِيبٌ", "خُبْزٌ", "جُبْنٌ",
        "قَمِيصٌ", "حِذَاءٌ", "قُبَّعَةٌ", "حَقِيبَةٌ", "دَفْتَرٌ",
        "بَيْتٌ", "شَجَرَةٌ", "طَرِيقٌ", "مَدْرَسَةٌ", "مَكْتَبَةٌ", "سُوقٌ", "عُشْبٌ", "بُذُورٌ"
    )

    private val vocabularyDrawables = mapOf(
        "w_eat" to R.drawable.vocab_eat,
        "w_drink" to R.drawable.vocab_drink,
        "w_sleep" to R.drawable.vocab_sleep,
        "w_run" to R.drawable.vocab_run,
        "w_read" to R.drawable.vocab_read,
        "w_write" to R.drawable.vocab_write,
        // Phase 01 (Group 06): Arabic Steps word art, visually verified per vocabulary id.
        // Numbers, shapes and colours stay code-drawn; lion keeps its professional photo.
        "w_rabbit" to R.drawable.vocab_rabbit, // أَرْنَبٌ
        "w_duck" to R.drawable.vocab_duck, // بَطَّةٌ
        "w_crocodile" to R.drawable.vocab_crocodile, // تِمْسَاحٌ
        "w_fox" to R.drawable.vocab_fox, // ثَعْلَبٌ
        "w_camel" to R.drawable.vocab_camel, // جَمَلٌ
        "w_horse" to R.drawable.vocab_horse, // حِصَانٌ
        "w_sheep" to R.drawable.vocab_sheep, // خَرُوفٌ
        "w_bear" to R.drawable.vocab_bear, // دُبٌّ
        "w_wolf" to R.drawable.vocab_wolf, // ذِئْبٌ
        "w_giraffe" to R.drawable.vocab_giraffe, // زَرَافَةٌ
        "w_fish" to R.drawable.vocab_fish, // سَمَكَةٌ
        "w_frog" to R.drawable.vocab_frog, // ضِفْدَعٌ
        "w_gazelle" to R.drawable.vocab_gazelle, // غَزَالٌ
        "w_elephant" to R.drawable.vocab_elephant, // فِيلٌ
        "w_cat" to R.drawable.vocab_cat, // قِطَّةٌ
        "w_dog" to R.drawable.vocab_dog, // كَلْبٌ
        "w_cow" to R.drawable.vocab_cow, // بَقَرَةٌ
        "w_turtle" to R.drawable.vocab_turtle, // سُلَحْفَاةٌ
        "w_whale" to R.drawable.vocab_whale, // حُوتٌ
        "w_dolphin" to R.drawable.vocab_dolphin, // دُلْفِينٌ
        "w_tiger" to R.drawable.vocab_tiger, // نِمْرٌ
        "w_hedgehog" to R.drawable.vocab_hedgehog, // قُنْفُذٌ
        "w_falcon" to R.drawable.vocab_falcon, // صَقْرٌ
        "w_sparrow" to R.drawable.vocab_sparrow, // عُصْفُورٌ
        "w_butterfly" to R.drawable.vocab_butterfly, // فَرَاشَةٌ
        "w_bee" to R.drawable.vocab_bee, // نَحْلَةٌ
        "w_pigeon" to R.drawable.vocab_pigeon, // حَمَامَةٌ
        "w_rooster" to R.drawable.vocab_rooster, // دِيكٌ
        "w_chick" to R.drawable.vocab_chick, // كَتْكُوتٌ
        "w_owl" to R.drawable.vocab_owl, // بُومَةٌ
        "w_parrot" to R.drawable.vocab_parrot, // بَبَّغَاءُ
        "w_peacock" to R.drawable.vocab_peacock, // طَاوُوسٌ
        "w_penguin" to R.drawable.vocab_penguin, // بَطْرِيقٌ
        "w_crow" to R.drawable.vocab_crow, // غُرَابٌ
        "w_ant" to R.drawable.vocab_ant, // نَمْلَةٌ
        "w_spider" to R.drawable.vocab_spider, // عَنْكَبُوتٌ
        "w_apple" to R.drawable.vocab_apple, // تُفَّاحَةٌ
        "w_orange" to R.drawable.vocab_orange, // بُرْتُقَالٌ
        "w_banana" to R.drawable.vocab_banana, // مَوْزٌ
        "w_grapes" to R.drawable.vocab_grapes, // عِنَبٌ
        "w_strawberry" to R.drawable.vocab_strawberry, // فَرَاوْلَةٌ
        "w_lemon" to R.drawable.vocab_lemon, // لَيْمُونٌ
        "w_pomegranate" to R.drawable.vocab_pomegranate, // رُمَّانٌ
        "w_watermelon" to R.drawable.vocab_watermelon, // بِطِّيخٌ
        "w_pineapple" to R.drawable.vocab_pineapple, // أَنَانَاسٌ
        "w_mango" to R.drawable.vocab_mango, // مَانْجُو
        "w_cherry" to R.drawable.vocab_cherry, // كَرَزٌ
        "w_fig" to R.drawable.vocab_fig, // تِينٌ
        "w_dates" to R.drawable.vocab_dates, // تَمْرٌ
        "w_pear" to R.drawable.vocab_pear, // كُمَّثْرَى
        "w_peach" to R.drawable.vocab_peach, // خَوْخٌ
        "w_apricot" to R.drawable.vocab_apricot, // مِشْمِشٌ
        "w_carrot" to R.drawable.vocab_carrot, // جَزَرٌ
        "w_tomato" to R.drawable.vocab_tomato, // طَمَاطِمُ
        "w_corn" to R.drawable.vocab_corn, // ذُرَةٌ
        "w_onion" to R.drawable.vocab_onion, // بَصَلٌ
        "w_potato" to R.drawable.vocab_potato, // بَطَاطِسُ
        "w_pepper" to R.drawable.vocab_pepper, // فُلْفُلٌ
        "w_eggplant" to R.drawable.vocab_eggplant, // بَاذِنْجَانٌ
        "w_garlic" to R.drawable.vocab_garlic, // ثُومٌ
        "w_lettuce" to R.drawable.vocab_lettuce, // خَسٌّ
        "w_peas" to R.drawable.vocab_peas, // بَازِلَّاءُ
        "w_spinach" to R.drawable.vocab_spinach, // سَبَانِخُ
        "w_radish" to R.drawable.vocab_radish, // فُجْلٌ
        "w_mint" to R.drawable.vocab_mint, // نَعْنَاعٌ
        "w_olive" to R.drawable.vocab_olive, // زَيْتُونٌ
        "w_milk" to R.drawable.vocab_milk, // حَلِيبٌ
        "w_bread" to R.drawable.vocab_bread, // خُبْزٌ
        "w_cheese" to R.drawable.vocab_cheese, // جُبْنٌ
        "w_honey" to R.drawable.vocab_honey, // عَسَلٌ
        "w_egg" to R.drawable.vocab_egg, // بَيْضٌ
        "w_cake" to R.drawable.vocab_cake, // كَعْكَةٌ
        "w_water" to R.drawable.vocab_water, // مَاءٌ
        "w_juice" to R.drawable.vocab_juice, // عَصِيرٌ
        "w_tea" to R.drawable.vocab_tea, // شَايٌ
        "w_soup" to R.drawable.vocab_soup, // حَسَاءٌ
        "w_salt" to R.drawable.vocab_salt, // مِلْحٌ
        "w_rice" to R.drawable.vocab_rice, // أَرُزٌّ
        "w_sugar" to R.drawable.vocab_sugar, // سُكَّرٌ
        "w_yogurt" to R.drawable.vocab_yogurt, // لَبَنٌ
        "w_jam" to R.drawable.vocab_jam, // مُرَبًّى
        "w_butter" to R.drawable.vocab_butter, // زُبْدَةٌ
        "w_father" to R.drawable.vocab_father, // أَبٌ
        "w_mother" to R.drawable.vocab_mother, // أُمٌّ
        "w_brother" to R.drawable.vocab_brother, // أَخٌ
        "w_sister" to R.drawable.vocab_sister, // أُخْتٌ
        "w_grandfather" to R.drawable.vocab_grandfather, // جَدٌّ
        "w_grandmother" to R.drawable.vocab_grandmother, // جَدَّةٌ
        "w_boy" to R.drawable.vocab_boy, // وَلَدٌ
        "w_girl" to R.drawable.vocab_girl, // بِنْتٌ
        "w_baby" to R.drawable.vocab_baby, // طِفْلٌ
        "w_infant" to R.drawable.vocab_infant, // رَضِيعٌ
        "w_uncle_p" to R.drawable.vocab_uncle_p, // عَمٌّ
        "w_aunt_p" to R.drawable.vocab_aunt_p, // عَمَّةٌ
        "w_uncle_m" to R.drawable.vocab_uncle_m, // خَالٌ
        "w_aunt_m" to R.drawable.vocab_aunt_m, // خَالَةٌ
        "w_friend" to R.drawable.vocab_friend, // صَدِيقٌ
        "w_family" to R.drawable.vocab_family, // أُسْرَةٌ
        "w_hand" to R.drawable.vocab_hand, // يَدٌ
        "w_eye" to R.drawable.vocab_eye, // عَيْنٌ
        "w_ear" to R.drawable.vocab_ear, // أُذُنٌ
        "w_nose" to R.drawable.vocab_nose, // أَنْفٌ
        "w_mouth" to R.drawable.vocab_mouth, // فَمٌ
        "w_foot" to R.drawable.vocab_foot, // قَدَمٌ
        "w_hair" to R.drawable.vocab_hair, // شَعْرٌ
        "w_head" to R.drawable.vocab_head, // رَأْسٌ
        "w_face" to R.drawable.vocab_face, // وَجْهٌ
        "w_tongue" to R.drawable.vocab_tongue, // لِسَانٌ
        "w_tooth" to R.drawable.vocab_tooth, // سِنٌّ
        "w_finger" to R.drawable.vocab_finger, // إِصْبَعٌ
        "w_arm" to R.drawable.vocab_arm, // ذِرَاعٌ
        "w_knee" to R.drawable.vocab_knee, // رُكْبَةٌ
        "w_shoulder" to R.drawable.vocab_shoulder, // كَتِفٌ
        "w_shirt" to R.drawable.vocab_shirt, // قَمِيصٌ
        "w_shoe" to R.drawable.vocab_shoe, // حِذَاءٌ
        "w_hat" to R.drawable.vocab_hat, // قُبَّعَةٌ
        "w_dress" to R.drawable.vocab_dress, // فُسْتَانٌ
        "w_pants" to R.drawable.vocab_pants, // بِنْطَالٌ
        "w_sock" to R.drawable.vocab_sock, // جَوْرَبٌ
        "w_coat" to R.drawable.vocab_coat, // مِعْطَفٌ
        "w_glasses" to R.drawable.vocab_glasses, // نَظَّارَةٌ
        "w_belt" to R.drawable.vocab_belt, // حِزَامٌ
        "w_scarf" to R.drawable.vocab_scarf, // وِشَاحٌ
        "w_gloves" to R.drawable.vocab_gloves, // قُفَّازٌ
        "w_button" to R.drawable.vocab_button, // زِرٌّ
        "w_pocket" to R.drawable.vocab_pocket, // جَيْبٌ
        "w_house" to R.drawable.vocab_house, // بَيْتٌ
        "w_door" to R.drawable.vocab_door, // بَابٌ
        "w_window" to R.drawable.vocab_window, // نَافِذَةٌ
        "w_key" to R.drawable.vocab_key, // مِفْتَاحٌ
        "w_bed" to R.drawable.vocab_bed, // سَرِيرٌ
        "w_chair" to R.drawable.vocab_chair, // كُرْسِيٌّ
        "w_table" to R.drawable.vocab_table, // طَاوِلَةٌ
        "w_lamp" to R.drawable.vocab_lamp, // مِصْبَاحٌ
        "w_clock" to R.drawable.vocab_clock, // سَاعَةٌ
        "w_pillow" to R.drawable.vocab_pillow, // وِسَادَةٌ
        "w_mirror" to R.drawable.vocab_mirror, // مِرْآةٌ
        "w_carpet" to R.drawable.vocab_carpet, // سَجَّادَةٌ
        "w_kitchen" to R.drawable.vocab_kitchen, // مَطْبَخٌ
        "w_room" to R.drawable.vocab_room, // غُرْفَةٌ
        "w_spoon" to R.drawable.vocab_spoon, // مِلْعَقَةٌ
        "w_cup" to R.drawable.vocab_cup, // كُوبٌ
        "w_book" to R.drawable.vocab_book, // كِتَابٌ
        "w_pen" to R.drawable.vocab_pen, // قَلَمٌ
        "w_bag" to R.drawable.vocab_bag, // حَقِيبَةٌ
        "w_notebook" to R.drawable.vocab_notebook, // دَفْتَرٌ
        "w_board" to R.drawable.vocab_board, // سَبُّورَةٌ
        "w_ruler" to R.drawable.vocab_ruler, // مِسْطَرَةٌ
        "w_scissors" to R.drawable.vocab_scissors, // مِقَصٌّ
        "w_eraser" to R.drawable.vocab_eraser, // مِمْحَاةٌ
        "w_bell" to R.drawable.vocab_bell, // جَرَسٌ
        "w_computer" to R.drawable.vocab_computer, // حَاسُوبٌ
        "w_classroom" to R.drawable.vocab_classroom, // فَصْلٌ
        "w_teacher" to R.drawable.vocab_teacher, // مُعَلِّمٌ
        "w_paper" to R.drawable.vocab_paper, // وَرَقٌ
        "w_ball" to R.drawable.vocab_ball, // كُرَةٌ
        "w_kite" to R.drawable.vocab_kite, // طَائِرَةٌ وَرَقِيَّةٌ
        "w_crown" to R.drawable.vocab_crown, // تَاجٌ
        "w_tent" to R.drawable.vocab_tent, // خَيْمَةٌ
        "w_drum" to R.drawable.vocab_drum, // طَبْلٌ
        "w_balloon" to R.drawable.vocab_balloon, // بَالُونٌ
        "w_swing" to R.drawable.vocab_swing, // أُرْجُوحَةٌ
        "w_whistle" to R.drawable.vocab_whistle, // صَفَّارَةٌ
        "w_car" to R.drawable.vocab_car, // سَيَّارَةٌ
        "w_airplane" to R.drawable.vocab_airplane, // طَيَّارَةٌ
        "w_train" to R.drawable.vocab_train, // قِطَارٌ
        "w_ship" to R.drawable.vocab_ship, // سَفِينَةٌ
        "w_bicycle" to R.drawable.vocab_bicycle, // دَرَّاجَةٌ
        "w_bus" to R.drawable.vocab_bus, // حَافِلَةٌ
        "w_rocket" to R.drawable.vocab_rocket, // صَارُوخٌ
        "w_boat" to R.drawable.vocab_boat, // قَارِبٌ
        "w_truck" to R.drawable.vocab_truck, // شَاحِنَةٌ
        "w_helicopter" to R.drawable.vocab_helicopter, // مِرْوَحِيَّةٌ
        "w_submarine" to R.drawable.vocab_submarine, // غَوَّاصَةٌ
        "w_ambulance" to R.drawable.vocab_ambulance, // سَيَّارَةُ إِسْعَافٍ
        "w_cart" to R.drawable.vocab_cart, // عَرَبَةٌ
        "w_motorcycle" to R.drawable.vocab_motorcycle, // دَرَّاجَةٌ نَارِيَّةٌ
        "w_wheel" to R.drawable.vocab_wheel, // عَجَلَةٌ
        "w_sun" to R.drawable.vocab_sun, // شَمْسٌ
        "w_moon" to R.drawable.vocab_moon, // قَمَرٌ
        "w_crescent" to R.drawable.vocab_crescent, // هِلَالٌ
        "w_star" to R.drawable.vocab_star, // نَجْمَةٌ
        "w_tree" to R.drawable.vocab_tree, // شَجَرَةٌ
        "w_rose" to R.drawable.vocab_rose, // وَرْدَةٌ
        "w_leaf" to R.drawable.vocab_leaf, // وَرَقَةٌ
        "w_flower" to R.drawable.vocab_flower, // زَهْرَةٌ
        "w_palm" to R.drawable.vocab_palm, // نَخْلَةٌ
        "w_sea" to R.drawable.vocab_sea, // بَحْرٌ
        "w_river" to R.drawable.vocab_river, // نَهْرٌ
        "w_mountain" to R.drawable.vocab_mountain, // جَبَلٌ
        "w_desert" to R.drawable.vocab_desert, // صَحْرَاءُ
        "w_beach" to R.drawable.vocab_beach, // شَاطِئٌ
        "w_island" to R.drawable.vocab_island, // جَزِيرَةٌ
        "w_feather" to R.drawable.vocab_feather, // رِيشَةٌ
        "w_sky" to R.drawable.vocab_sky, // سَمَاءٌ
        "w_rain" to R.drawable.vocab_rain, // مَطَرٌ
        "w_snow" to R.drawable.vocab_snow, // ثَلْجٌ
        "w_lightning" to R.drawable.vocab_lightning, // بَرْقٌ
        "w_wind" to R.drawable.vocab_wind, // رِيحٌ
        "w_rainbow" to R.drawable.vocab_rainbow, // قَوْسُ قُزَحَ
        "w_spring" to R.drawable.vocab_spring, // رَبِيعٌ
        "w_summer" to R.drawable.vocab_summer, // صَيْفٌ
        "w_autumn" to R.drawable.vocab_autumn, // خَرِيفٌ
        "w_winter" to R.drawable.vocab_winter, // شِتَاءٌ
        "w_thunder" to R.drawable.vocab_thunder, // رَعْدٌ
        "w_draw" to R.drawable.vocab_draw, // يَرْسُمُ
        "w_play" to R.drawable.vocab_play, // يَلْعَبُ
        "w_jump" to R.drawable.vocab_jump, // يَقْفِزُ
        "w_swim" to R.drawable.vocab_swim, // يَسْبَحُ
        "w_listen" to R.drawable.vocab_listen, // يَسْمَعُ
        "w_help" to R.drawable.vocab_help, // يُسَاعِدُ
        "w_open" to R.drawable.vocab_open, // يَفْتَحُ
        "w_wash" to R.drawable.vocab_wash, // يَغْسِلُ
        "w_sing" to R.drawable.vocab_sing, // يُغَنِّي
        "w_happy" to R.drawable.vocab_happy, // سَعِيدٌ
        "w_big" to R.drawable.vocab_big, // كَبِيرٌ
        "w_small" to R.drawable.vocab_small, // صَغِيرٌ
        "w_fast" to R.drawable.vocab_fast, // سَرِيعٌ
        "w_tall" to R.drawable.vocab_tall, // طَوِيلٌ
        "w_short" to R.drawable.vocab_short, // قَصِيرٌ
        "w_new" to R.drawable.vocab_new, // جَدِيدٌ
        "w_school" to R.drawable.vocab_school, // مَدْرَسَةٌ
        "w_library" to R.drawable.vocab_library, // مَكْتَبَةٌ
        "w_market" to R.drawable.vocab_market, // سُوقٌ
        "w_castle" to R.drawable.vocab_castle, // قَصْرٌ
        "w_bridge" to R.drawable.vocab_bridge, // جِسْرٌ
        "w_road" to R.drawable.vocab_road, // طَرِيقٌ
        "w_garden" to R.drawable.vocab_garden, // حَدِيقَةٌ
        "w_forest" to R.drawable.vocab_forest, // غَابَةٌ
        "w_city" to R.drawable.vocab_city, // مَدِينَةٌ
        "w_village" to R.drawable.vocab_village, // قَرْيَةٌ
        "w_farm" to R.drawable.vocab_farm, // مَزْرَعَةٌ
        "w_playground" to R.drawable.vocab_playground, // مَلْعَبٌ
        "w_museum" to R.drawable.vocab_museum, // مَتْحَفٌ
        "w_hospital" to R.drawable.vocab_hospital, // مُسْتَشْفَى
        "w_station" to R.drawable.vocab_station, // مَحَطَّةٌ
        "w_grass" to R.drawable.vocab_grass, // عُشْبٌ
        "w_nest" to R.drawable.vocab_nest, // عُشٌّ
        "w_lake" to R.drawable.vocab_lake, // بُحَيْرَةٌ
        "w_sand" to R.drawable.vocab_sand, // رَمْلٌ
        "w_mosque" to R.drawable.vocab_mosque, // مَسْجِدٌ
        "w_bakery" to R.drawable.vocab_bakery, // مَخْبَزٌ
        "w_airport" to R.drawable.vocab_airport, // مَطَارٌ
        "w_cake_piece" to R.drawable.vocab_cake_piece, // بَسْكَوِيتٌ
        "w_meat" to R.drawable.vocab_meat, // لَحْمٌ
        "w_chicken" to R.drawable.vocab_chicken, // دَجَاجٌ
        "w_ice_cream" to R.drawable.vocab_ice_cream, // مُثَلَّجَاتٌ
        "w_coffee" to R.drawable.vocab_coffee, // قَهْوَةٌ
        "w_oil" to R.drawable.vocab_oil, // زَيْتٌ
        "w_soup_pot" to R.drawable.vocab_soup_pot, // قِدْرٌ
        "w_plate" to R.drawable.vocab_plate, // صَحْنٌ
        "w_knife_safe" to R.drawable.vocab_knife_safe, // شَوْكَةٌ
        "w_blanket" to R.drawable.vocab_blanket, // بَطَّانِيَّةٌ
        "w_sofa" to R.drawable.vocab_sofa, // أَرِيكَةٌ
        "w_curtain" to R.drawable.vocab_curtain, // سِتَارٌ
        "w_teapot" to R.drawable.vocab_teapot, // إِبْرِيقٌ
        "w_bucket" to R.drawable.vocab_bucket, // دَلْوٌ
        "w_rope" to R.drawable.vocab_rope, // حَبْلٌ
        "w_map" to R.drawable.vocab_map, // خَرِيطَةٌ
        "w_night" to R.drawable.vocab_night, // لَيْلٌ
        "w_day" to R.drawable.vocab_day, // نَهَارٌ
        "w_police" to R.drawable.vocab_police, // شُرْطِيٌّ
        "w_doctor" to R.drawable.vocab_doctor, // طَبِيبٌ
        "w_engineer" to R.drawable.vocab_engineer, // مُهَنْدِسٌ
        "w_painter" to R.drawable.vocab_painter, // رَسَّامٌ
        "w_pilot" to R.drawable.vocab_pilot, // طَيَّارٌ
        // Phase 02 (Group 06): generated clay art + code-rendered IBM Plex text cards (word/sentence/number/alphabet).
        "w_antelope" to R.drawable.vocab_antelope, // ظَبْيٌ
        "w_hoopoe" to R.drawable.vocab_hoopoe, // هُدْهُدٌ
        "w_wake" to R.drawable.vocab_wake, // يَسْتَيْقِظُ
        "w_learn" to R.drawable.vocab_learn, // يَتَعَلَّمُ
        "w_think" to R.drawable.vocab_think, // يُفَكِّرُ
        "w_thank" to R.drawable.vocab_thank, // يَشْكُرُ
        "w_count" to R.drawable.vocab_count, // يَعُدُّ
        "w_smile" to R.drawable.vocab_smile, // يَبْتَسِمُ
        "w_share" to R.drawable.vocab_share, // يُشَارِكُ
        "w_honest" to R.drawable.vocab_honest, // صَادِقٌ
        "w_calm" to R.drawable.vocab_calm, // هَادِئٌ
        "w_brave" to R.drawable.vocab_brave, // شُجَاعٌ
        "w_joyful" to R.drawable.vocab_joyful, // فَرِحٌ
        "w_kind" to R.drawable.vocab_kind, // لَطِيفٌ
        "w_strong" to R.drawable.vocab_strong, // قَوِيٌّ
        "w_smart" to R.drawable.vocab_smart, // ذَكِيٌّ
        "w_beautiful" to R.drawable.vocab_beautiful, // جَمِيلٌ
        "w_clean" to R.drawable.vocab_clean, // نَظِيفٌ
        "w_lesson" to R.drawable.vocab_lesson, // دَرْسٌ
        "w_student" to R.drawable.vocab_student, // تِلْمِيذٌ
        "w_first" to R.drawable.vocab_first, // أَوَّلُ
        "w_second" to R.drawable.vocab_second, // ثَانِي
        "w_goat" to R.drawable.vocab_goat, // مَاعِزٌ
        "w_white_dove" to R.drawable.vocab_white_dove, // يَمَامَةٌ
        "w_zucchini" to R.drawable.vocab_zucchini, // كُوسَا
        "w_pajama" to R.drawable.vocab_pajama, // مَنَامَةٌ
        "w_clothes" to R.drawable.vocab_clothes, // ثِيَابٌ
        "w_envelope" to R.drawable.vocab_envelope, // ظَرْفٌ
        "w_toy" to R.drawable.vocab_toy, // لُعْبَةٌ
        "w_box" to R.drawable.vocab_box, // صُنْدُوقٌ
        "w_gift" to R.drawable.vocab_gift, // هَدِيَّةٌ
        "w_cucumber" to R.drawable.vocab_cucumber, // خِيَارٌ
        "w_puzzle" to R.drawable.vocab_puzzle, // لُغْزٌ
        "w_mask" to R.drawable.vocab_mask, // قِنَاعٌ
        "w_medal" to R.drawable.vocab_medal, // وِسَامٌ
        "w_story" to R.drawable.vocab_story, // قِصَّةٌ
        "w_light" to R.drawable.vocab_light, // ضَوْءٌ
        "w_tail" to R.drawable.vocab_tail, // ذَيْلٌ
        "w_cloud" to R.drawable.vocab_cloud, // غَيْمَةٌ
        "w_shadow" to R.drawable.vocab_shadow, // ظِلٌّ
        "w_breeze" to R.drawable.vocab_breeze, // نَسِيمٌ
        "w_harbor" to R.drawable.vocab_harbor, // مِينَاءٌ
        "w_port" to R.drawable.vocab_port, // مَرْفَأٌ
        "w_seeds" to R.drawable.vocab_seeds, // بُذُورٌ
        "w_rock" to R.drawable.vocab_rock, // صَخْرَةٌ
        "w_earth" to R.drawable.vocab_earth, // أَرْضٌ
        "w_well" to R.drawable.vocab_well, // بِئْرٌ
        "w_zoo" to R.drawable.vocab_zoo, // حَدِيقَةُ الْحَيَوَانِ
        "w_gold" to R.drawable.vocab_gold, // ذَهَبٌ
        "w_flour" to R.drawable.vocab_flour, // دَقِيقٌ
        "w_cover" to R.drawable.vocab_cover, // غِطَاءٌ
        "w_magnet" to R.drawable.vocab_magnet, // مَغْنَاطِيسٌ
        "w_paint_brush" to R.drawable.vocab_paint_brush, // فُرْشَاةٌ
        "w_colors_box" to R.drawable.vocab_colors_box, // أَلْوَانٌ
        "w_morning" to R.drawable.vocab_morning, // صَبَاحٌ
        "w_evening" to R.drawable.vocab_evening, // مَسَاءٌ
        "w_farmer" to R.drawable.vocab_farmer, // فَلَّاحٌ
        "w_word" to R.drawable.vocab_word, // كَلِمَةٌ
        "w_sentence" to R.drawable.vocab_sentence, // جُمْلَةٌ
        "w_number" to R.drawable.vocab_number, // رَقْمٌ
        "w_alphabet" to R.drawable.vocab_alphabet // حُرُوفٌ
    )

    /**
     * Phase 01 (Group 07): letter-example illustrations keyed by letter char (as the lion photo
     * already is for أ). Reuses the same vocabulary drawable files - no duplicate resources.
     * أ / ب keep huroofi_lion / huroofi_duck; ظ and هـ use vocab_antelope / vocab_hoopoe (Phase 02).
     * The letter glyph itself is always rendered as text, never inside an image.
     */
    private val letterExampleDrawables = mapOf(
        "ت" to R.drawable.vocab_apple, // w_apple
        "ث" to R.drawable.vocab_fox, // w_fox
        "ج" to R.drawable.vocab_camel, // w_camel
        "ح" to R.drawable.vocab_horse, // w_horse
        "خ" to R.drawable.vocab_sheep, // w_sheep
        "د" to R.drawable.vocab_bear, // w_bear
        "ذ" to R.drawable.vocab_corn, // w_corn
        "ر" to R.drawable.vocab_pomegranate, // w_pomegranate
        "ز" to R.drawable.vocab_giraffe, // w_giraffe
        "س" to R.drawable.vocab_fish, // w_fish
        "ش" to R.drawable.vocab_sun, // w_sun
        "ص" to R.drawable.vocab_falcon, // w_falcon
        "ض" to R.drawable.vocab_frog, // w_frog
        "ط" to R.drawable.vocab_airplane, // w_airplane
        "ظ" to R.drawable.vocab_antelope, // w_antelope (same file as the vocab entry)
        "ع" to R.drawable.vocab_sparrow, // w_sparrow
        "غ" to R.drawable.vocab_gazelle, // w_gazelle
        "ف" to R.drawable.vocab_butterfly, // w_butterfly
        "ق" to R.drawable.vocab_cat, // w_cat
        "ك" to R.drawable.vocab_book, // w_book
        "ل" to R.drawable.vocab_lemon, // w_lemon
        "م" to R.drawable.vocab_banana, // w_banana
        "ن" to R.drawable.vocab_bee, // w_bee
        "هـ" to R.drawable.vocab_hoopoe, // w_hoopoe (same file as the vocab entry)
        "و" to R.drawable.vocab_rose, // w_rose
        "ي" to R.drawable.vocab_hand // w_hand
    )

    internal fun vocabularyDrawable(key: String): Int? = vocabularyDrawables[key]

    internal fun letterExampleDrawable(key: String): Int? = letterExampleDrawables[key]

    val allDedicatedVocabularyKeys: Set<String> =
        baseDedicatedWordKeys + VocabularyVectorArtwork.supportedVocabularyVectorKeys + vocabularyDrawables.keys

    fun hasDedicatedIllustration(key: String?): Boolean {
        val norm = key?.trim() ?: return false
        return norm in allDedicatedVocabularyKeys
    }
}

/**
 * Multi-layered vector-style cartoon art for all 28 Arabic letter words,
 * vocabulary cards, achievements, and game props — zero emoji dependencies.
 */
@Composable
fun HuroofiCartoonIllustration(
    key: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    preferPhoto: Boolean = true
) {
    val norm = key.trim()

    val vocabularyArtwork = HuroofiArtworkRegistry.vocabularyDrawable(norm)
    if (vocabularyArtwork != null) {
        AsyncImage(
            model = vocabularyArtwork,
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            modifier = modifier
        )
        return
    }
    if (preferPhoto && (norm == "huroofi_lion" || norm == "أ" || norm == "أَسَد" || norm == "أَسَدٌ")) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current).data(R.drawable.huroofi_lion).crossfade(true).build(),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
        return
    }
    if (preferPhoto && (norm == "huroofi_duck" || norm == "ب" || norm == "بَطَّة" || norm == "بَطَّةٌ")) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current).data(R.drawable.huroofi_duck).crossfade(true).build(),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
        return
    }
    val letterExampleArtwork = if (preferPhoto) HuroofiArtworkRegistry.letterExampleDrawable(norm) else null
    if (letterExampleArtwork != null) {
        AsyncImage(
            model = letterExampleArtwork,
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            modifier = modifier
        )
        return
    }
    if (preferPhoto && norm == "huroofi_trophy") {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current).data(R.drawable.huroofi_trophy).crossfade(true).build(),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
        return
    }

    Box(
        modifier = modifier.then(
            if (!contentDescription.isNullOrBlank()) {
                Modifier.semantics { this.contentDescription = contentDescription }
            } else {
                Modifier
            }
        ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            when (norm) {
                "ت", "تُفَّاحَة", "تُفَّاحٌ", "🍎" -> drawAppleArt()
                "ث", "ثَعْلَب", "ثَعْلَبٌ", "🦊" -> drawFoxArt()
                "ج", "جَمَل", "جَمَلٌ", "🐪" -> drawCamelArt()
                "ح", "حِصَان", "حِصَانٌ", "🐎" -> drawHorseArt()
                "خ", "خَرُوف", "خَرُوفٌ", "🐑" -> drawSheepArt()
                "د", "دُبّ", "دُبٌّ", "🐻" -> drawBearArt()
                "ذ", "ذُرَة", "ذُرَةٌ", "🌽" -> drawCornArt()
                "ر", "رُمَّان", "رُمَّانٌ", "🍇", "عِنَبٌ" -> drawPomegranateOrGrapesArt(isGrapes = norm == "عِنَبٌ" || norm == "🍇")
                "ز", "زَرَافَة", "زَرَافَةٌ", "🦒" -> drawGiraffeArt()
                "س", "سَمَكَة", "سَمَكَةٌ", "🐟" -> drawFishArt()
                "ش", "شَمْس", "شَمْسٌ", "☀️" -> drawSunArt()
                "ص", "صَقْر", "صَقْرٌ", "🦅", "هـ", "هُدْهُد", "هُدْهُدٌ", "🕊️" -> drawBirdArt(isHoopoe = norm.startsWith("ه") || norm == "🕊️")
                "ض", "ضِفْدَع", "ضِفْدَعٌ", "🐸" -> drawFrogArt()
                "ط", "طَيَّارَة", "طَيَّارَةٌ", "✈️" -> drawAirplaneArt()
                "ظ", "ظَبْي", "ظَبْيٌ" -> drawAntelopeArt()
                "غ", "غَزَال", "غَزَالٌ", "🦌" -> drawGazelleArt()
                "ع", "عُصْفُور", "عُصْفُورٌ", "🐦" -> drawSparrowArt()
                "ف", "فَرَاشَة", "فَرَاشَةٌ", "🦋" -> drawButterflyArt()
                "ق", "قِطَّة", "قِطَّةٌ", "🐱" -> drawCatArt()
                "ك", "كِتَاب", "كِتَابٌ", "📖", "book" -> drawBookArt()
                "ل", "لَيْمُون", "لَيْمُونٌ", "🍋" -> drawLemonArt()
                "م", "مَوْز", "مَوْزٌ", "🍌" -> drawBananaArt()
                "ن", "نَحْلَة", "نَحْلَةٌ", "🐝" -> drawBeeArt()
                "و", "وَرْدَة", "وَرْدَةٌ", "🌹" -> drawRoseArt()
                "ي", "يَد", "يَدٌ", "✋" -> drawHandArt()
                "تِمْسَاحٌ", "🐊" -> drawCrocodileArt()
                "فِيلٌ", "🐘" -> drawElephantArt()
                "بُرْتُقَالٌ", "🍊" -> drawOrangeArt()
                "فَرَاوْلَةٌ", "🍓" -> drawStrawberryArt()
                "أَحْمَرُ", "🔴" -> drawColorSplash(CheerfulRed)
                "أَزْرَقُ", "🔵" -> drawColorSplash(DeepBlue)
                "أَخْضَرُ", "🟢" -> drawColorSplash(FreshGreen)
                "أَصْفَرُ", "🟡" -> drawColorSplash(GoldenYellow)
                "وَاحِدٌ", "وَاحِدٌ (١)", "1️⃣" -> drawNumberArt("١", DeepBlue)
                "اثْنَانِ", "اثْنَانِ (٢)", "2️⃣" -> drawNumberArt("٢", FreshGreen)
                "ثَلَاثَةٌ", "ثَلَاثَةٌ (٣)", "ثَلاَثَةٌ (٣)", "3️⃣" -> drawNumberArt("٣", WarmOrange)
                "أَرْبَعَةٌ", "أَرْبَعَةٌ (٤)", "4️⃣" -> drawNumberArt("٤", DeepPurple)
                "سَيَّارَةٌ", "🏎️", "car" -> drawRaceCarArt()
                "قِطَارٌ", "🚂", "train" -> drawTrainEngineArt()
                "سَفِينَةٌ", "🚢" -> drawShipArt()
                "balloon", "🎈" -> drawBalloonArt(Color(0xFFEC4899))
                "trophy", "🏆" -> drawTrophyArt()
                "medal", "🥇" -> drawMedalArt()
                "crown", "👑" -> drawCrownArt()
                "pencil", "قَلَمٌ", "✏️" -> drawPencilArt()
                "جَزَرٌ", "جَزَرَةٌ" -> drawCarrotArt()
                "خِيَارٌ", "خِيَارَةٌ" -> drawCucumberArt()
                "طَمَاطِمُ" -> drawTomatoArt()
                "حَلِيبٌ" -> drawMilkArt()
                "خُبْزٌ" -> drawBreadArt()
                "جُبْنٌ" -> drawCheeseArt()
                "قَمِيصٌ" -> drawShirtArt()
                "حِذَاءٌ" -> drawShoeArt()
                "قُبَّعَةٌ" -> drawHatArt()
                "حَقِيبَةٌ" -> drawBackpackArt()
                "دَفْتَرٌ" -> drawNotebookArt()
                "adventure" -> drawAdventurePortalIcon()
                "supermarket" -> drawSupermarketCartIcon()
                "space" -> drawSpaceRocketIcon()
                "rescue" -> drawAnimalRescueIcon()
                "memory" -> drawMagicMemoryIcon()
                "fishing" -> drawLetterFishingIcon()
                "city", "house", "بَيْتٌ" -> drawCityHouseIcon(isHubBadge = norm == "city")
                "tree", "شَجَرَةٌ" -> drawCityTreeIcon()
                "road", "طَرِيقٌ" -> drawCityRoadIcon()
                "school", "مَدْرَسَةٌ" -> drawCitySchoolIcon()
                "library", "مَكْتَبَةٌ" -> drawCityLibraryIcon()
                "shop", "سُوقٌ" -> drawCityShopIcon()
                "fountain" -> drawCityFountainIcon()
                "playground" -> drawCityPlaygroundIcon()
                "lake" -> drawCityLakeIcon()
                "station" -> drawCityStationIcon()
                "ice_cream" -> drawIceCreamConeIcon()
                "robot_lab" -> drawRobotLabIcon()
                "sprinkles" -> drawSprinklesArt()
                "caramel" -> drawCaramelSwirlArt()
                "cherry" -> drawCherryArt()
                "عُشْبٌ" -> drawGrassBundleArt()
                "بُذُورٌ" -> drawGoldenSeedsArt()
                "star", "⭐" -> drawStarArt(GoldenYellow)
                "أ", "أَسَد", "أَسَدٌ", "🦁" -> drawLionArt()
                "ب", "بَطَّة", "بَطَّةٌ", "🦆" -> drawDuckArt()
                else -> {
                    if (!VocabularyVectorArtwork.drawVocabularyVectorArt(this, norm)) {
                        drawStarArt(ButtonPurpleBottom)
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawAppleArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.55f
    val r = size.minDimension * 0.30f
    // Stem + Leaf
    drawLine(Color(0xFF78350F), Offset(cx, cy - r * 0.8f), Offset(cx + r * 0.1f, cy - r * 1.35f), strokeWidth = r * 0.16f, cap = StrokeCap.Round)
    val leaf = Path().apply {
        moveTo(cx + r * 0.08f, cy - r * 1.05f)
        quadraticTo(cx + r * 0.75f, cy - r * 1.35f, cx + r * 0.55f, cy - r * 0.75f)
        close()
    }
    drawPath(leaf, Brush.linearGradient(listOf(Color(0xFF86EFAC), FreshGreen)))
    // Shaded Apple Lobes
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFF8A80), CheerfulRed), center = Offset(cx - r * 0.35f, cy - r * 0.25f)), radius = r * 0.88f, center = Offset(cx - r * 0.26f, cy))
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFF8A80), Color(0xFFDC2626)), center = Offset(cx + r * 0.1f, cy - r * 0.25f)), radius = r * 0.88f, center = Offset(cx + r * 0.26f, cy))
    // Gloss highlight
    drawOval(Color.White.copy(alpha = 0.45f), topLeft = Offset(cx - r * 0.72f, cy - r * 0.52f), size = Size(r * 0.32f, r * 0.50f))
}

private fun DrawScope.drawLionArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.52f
    val r = size.minDimension * 0.36f
    // Scalloped Mane
    for (i in 0 until 12) {
        val a = i * (2f * PI.toFloat() / 12f)
        drawCircle(Color(0xFFD97706), radius = r * 0.34f, center = Offset(cx + cos(a) * r * 0.72f, cy + sin(a) * r * 0.72f))
    }
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFDE047), Color(0xFFF59E0B))), radius = r * 0.68f, center = Offset(cx, cy))
    // Ears
    drawCircle(Color(0xFFFBBF24), radius = r * 0.20f, center = Offset(cx - r * 0.52f, cy - r * 0.48f))
    drawCircle(Color(0xFFFBBF24), radius = r * 0.20f, center = Offset(cx + r * 0.52f, cy - r * 0.48f))
    // Eyes & Smile
    drawCircle(Color(0xFF1E293B), radius = r * 0.08f, center = Offset(cx - r * 0.24f, cy - r * 0.12f))
    drawCircle(Color(0xFF1E293B), radius = r * 0.08f, center = Offset(cx + r * 0.24f, cy - r * 0.12f))
    drawCircle(Color.White, radius = r * 0.03f, center = Offset(cx - r * 0.26f, cy - r * 0.14f))
    drawCircle(Color.White, radius = r * 0.03f, center = Offset(cx + r * 0.22f, cy - r * 0.14f))
    drawOval(Color(0xFFFEF3C7), topLeft = Offset(cx - r * 0.30f, cy + r * 0.04f), size = Size(r * 0.60f, r * 0.38f))
    drawCircle(Color(0xFFB45309), radius = r * 0.09f, center = Offset(cx, cy + r * 0.12f))
}

private fun DrawScope.drawDuckArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.55f
    val r = size.minDimension * 0.34f
    // Pond ripple
    drawOval(SkyBlue.copy(alpha = 0.45f), topLeft = Offset(cx - r * 1.15f, cy + r * 0.48f), size = Size(r * 2.3f, r * 0.55f))
    // Body + Head
    drawOval(Brush.verticalGradient(listOf(Color(0xFFFEF08A), GoldenYellow)), topLeft = Offset(cx - r * 0.75f, cy - r * 0.05f), size = Size(r * 1.45f, r * 0.90f))
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFEF08A), GoldenYellow)), radius = r * 0.48f, center = Offset(cx + r * 0.36f, cy - r * 0.42f))
    // Beak
    drawOval(WarmOrange, topLeft = Offset(cx + r * 0.68f, cy - r * 0.46f), size = Size(r * 0.48f, r * 0.24f))
    drawCircle(Color(0xFF1E293B), radius = r * 0.08f, center = Offset(cx + r * 0.48f, cy - r * 0.48f))
}

private fun DrawScope.drawFoxArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.54f
    val r = size.minDimension * 0.34f
    val leftEar = Path().apply { moveTo(cx - r * 0.65f, cy - r * 0.25f); lineTo(cx - r * 0.72f, cy - r * 0.95f); lineTo(cx - r * 0.15f, cy - r * 0.55f); close() }
    val rightEar = Path().apply { moveTo(cx + r * 0.65f, cy - r * 0.25f); lineTo(cx + r * 0.72f, cy - r * 0.95f); lineTo(cx + r * 0.15f, cy - r * 0.55f); close() }
    drawPath(leftEar, Color(0xFFEA580C))
    drawPath(rightEar, Color(0xFFEA580C))
    val head = Path().apply {
        moveTo(cx - r * 0.78f, cy - r * 0.15f)
        quadraticTo(cx, cy - r * 0.75f, cx + r * 0.78f, cy - r * 0.15f)
        quadraticTo(cx + r * 0.65f, cy + r * 0.55f, cx, cy + r * 0.72f)
        quadraticTo(cx - r * 0.65f, cy + r * 0.55f, cx - r * 0.78f, cy - r * 0.15f)
        close()
    }
    drawPath(head, Brush.verticalGradient(listOf(WarmOrange, Color(0xFFEA580C))))
    drawOval(CardWhite, topLeft = Offset(cx - r * 0.55f, cy + r * 0.05f), size = Size(r * 0.48f, r * 0.42f))
    drawOval(CardWhite, topLeft = Offset(cx + r * 0.07f, cy + r * 0.05f), size = Size(r * 0.48f, r * 0.42f))
    drawCircle(Color(0xFF1E293B), radius = r * 0.08f, center = Offset(cx - r * 0.26f, cy - r * 0.08f))
    drawCircle(Color(0xFF1E293B), radius = r * 0.08f, center = Offset(cx + r * 0.26f, cy - r * 0.08f))
    drawCircle(Color(0xFF1E293B), radius = r * 0.10f, center = Offset(cx, cy + r * 0.44f))
}

private fun DrawScope.drawCamelArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.56f
    val r = size.minDimension * 0.34f
    val sandGold = Color(0xFFD97706)
    val sandLight = Color(0xFFFBBF24)
    // Legs
    drawLine(sandGold, Offset(cx - r * 0.45f, cy + r * 0.2f), Offset(cx - r * 0.45f, cy + r * 0.88f), strokeWidth = r * 0.16f, cap = StrokeCap.Round)
    drawLine(sandGold, Offset(cx + r * 0.35f, cy + r * 0.2f), Offset(cx + r * 0.35f, cy + r * 0.88f), strokeWidth = r * 0.16f, cap = StrokeCap.Round)
    // Hump & Body
    drawCircle(Brush.verticalGradient(listOf(sandLight, sandGold)), radius = r * 0.52f, center = Offset(cx - r * 0.1f, cy - r * 0.25f))
    drawOval(Brush.verticalGradient(listOf(sandLight, sandGold)), topLeft = Offset(cx - r * 0.68f, cy - r * 0.20f), size = Size(r * 1.25f, r * 0.68f))
    // Neck & Head
    drawLine(sandGold, Offset(cx + r * 0.42f, cy), Offset(cx + r * 0.66f, cy - r * 0.62f), strokeWidth = r * 0.22f, cap = StrokeCap.Round)
    drawOval(sandLight, topLeft = Offset(cx + r * 0.45f, cy - r * 0.85f), size = Size(r * 0.48f, r * 0.32f))
    drawCircle(Color(0xFF1E293B), radius = r * 0.06f, center = Offset(cx + r * 0.72f, cy - r * 0.72f))
}

private fun DrawScope.drawHorseArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.55f
    val r = size.minDimension * 0.34f
    val brown = Color(0xFF92400E)
    val lightBrown = Color(0xFFB45309)
    drawLine(brown, Offset(cx - r * 0.48f, cy + r * 0.2f), Offset(cx - r * 0.50f, cy + r * 0.85f), strokeWidth = r * 0.16f, cap = StrokeCap.Round)
    drawLine(brown, Offset(cx + r * 0.36f, cy + r * 0.2f), Offset(cx + r * 0.40f, cy + r * 0.85f), strokeWidth = r * 0.16f, cap = StrokeCap.Round)
    drawOval(Brush.verticalGradient(listOf(lightBrown, brown)), topLeft = Offset(cx - r * 0.70f, cy - r * 0.18f), size = Size(r * 1.25f, r * 0.66f))
    drawLine(brown, Offset(cx + r * 0.36f, cy), Offset(cx + r * 0.58f, cy - r * 0.66f), strokeWidth = r * 0.26f, cap = StrokeCap.Round)
    drawOval(lightBrown, topLeft = Offset(cx + r * 0.38f, cy - r * 0.88f), size = Size(r * 0.54f, r * 0.34f))
    drawCircle(Color(0xFF1E293B), radius = r * 0.06f, center = Offset(cx + r * 0.66f, cy - r * 0.74f))
}

private fun DrawScope.drawSheepArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.54f
    val r = size.minDimension * 0.33f
    drawLine(Color(0xFF475569), Offset(cx - r * 0.35f, cy + r * 0.4f), Offset(cx - r * 0.35f, cy + r * 0.85f), strokeWidth = r * 0.14f, cap = StrokeCap.Round)
    drawLine(Color(0xFF475569), Offset(cx + r * 0.30f, cy + r * 0.4f), Offset(cx + r * 0.30f, cy + r * 0.85f), strokeWidth = r * 0.14f, cap = StrokeCap.Round)
    // Fluffy wool cloud
    for (i in 0 until 8) {
        val a = i * (2f * PI.toFloat() / 8f)
        drawCircle(CardWhite, radius = r * 0.36f, center = Offset(cx + cos(a) * r * 0.42f, cy + sin(a) * r * 0.35f))
    }
    drawCircle(Color(0xFFF1F5F9), radius = r * 0.50f, center = Offset(cx, cy))
    // Face
    drawOval(Color(0xFFFDE68A), topLeft = Offset(cx + r * 0.18f, cy - r * 0.30f), size = Size(r * 0.52f, r * 0.58f))
    drawCircle(Color(0xFF1E293B), radius = r * 0.06f, center = Offset(cx + r * 0.48f, cy - r * 0.08f))
}

private fun DrawScope.drawBearArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.54f
    val r = size.minDimension * 0.34f
    val brown = Color(0xFF92400E)
    drawCircle(brown, radius = r * 0.28f, center = Offset(cx - r * 0.62f, cy - r * 0.56f))
    drawCircle(brown, radius = r * 0.28f, center = Offset(cx + r * 0.62f, cy - r * 0.56f))
    drawCircle(Brush.radialGradient(listOf(Color(0xFFD97706), brown)), radius = r * 0.78f, center = Offset(cx, cy))
    drawOval(Color(0xFFFDE68A), topLeft = Offset(cx - r * 0.36f, cy + r * 0.02f), size = Size(r * 0.72f, r * 0.48f))
    drawCircle(Color(0xFF1E293B), radius = r * 0.08f, center = Offset(cx - r * 0.28f, cy - r * 0.14f))
    drawCircle(Color(0xFF1E293B), radius = r * 0.08f, center = Offset(cx + r * 0.28f, cy - r * 0.14f))
    drawCircle(Color(0xFF1E293B), radius = r * 0.11f, center = Offset(cx, cy + r * 0.16f))
}

private fun DrawScope.drawCornArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.52f
    val r = size.minDimension * 0.34f
    drawOval(Brush.verticalGradient(listOf(Color(0xFFFEF08A), GoldenYellow)), topLeft = Offset(cx - r * 0.32f, cy - r * 0.85f), size = Size(r * 0.64f, r * 1.40f))
    val leftHusk = Path().apply { moveTo(cx, cy + r * 0.80f); quadraticTo(cx - r * 0.85f, cy + r * 0.35f, cx - r * 0.45f, cy - r * 0.35f); lineTo(cx - r * 0.15f, cy + r * 0.65f); close() }
    val rightHusk = Path().apply { moveTo(cx, cy + r * 0.80f); quadraticTo(cx + r * 0.85f, cy + r * 0.35f, cx + r * 0.45f, cy - r * 0.35f); lineTo(cx + r * 0.15f, cy + r * 0.65f); close() }
    drawPath(leftHusk, FreshGreen)
    drawPath(rightHusk, Color(0xFF16A34A))
}

private fun DrawScope.drawPomegranateOrGrapesArt(isGrapes: Boolean) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.55f
    val r = size.minDimension * 0.34f
    if (isGrapes) {
        val grapeColor = DeepPurple
        val positions = listOf(
            Offset(-0.35f, -0.35f), Offset(0f, -0.35f), Offset(0.35f, -0.35f),
            Offset(-0.20f, 0f), Offset(0.20f, 0f), Offset(0f, 0.35f)
        )
        positions.forEach { (dx, dy) ->
            drawCircle(Brush.radialGradient(listOf(Color(0xFFC4B5FD), grapeColor)), radius = r * 0.28f, center = Offset(cx + dx * r, cy + dy * r))
        }
        drawLine(Color(0xFF16A34A), Offset(cx, cy - r * 0.55f), Offset(cx, cy - r * 0.88f), strokeWidth = r * 0.14f, cap = StrokeCap.Round)
    } else {
        // Pomegranate with crown
        val crown = Path().apply {
            moveTo(cx - r * 0.25f, cy - r * 0.60f)
            lineTo(cx - r * 0.32f, cy - r * 0.92f)
            lineTo(cx, cy - r * 0.72f)
            lineTo(cx + r * 0.32f, cy - r * 0.92f)
            lineTo(cx + r * 0.25f, cy - r * 0.60f)
            close()
        }
        drawPath(crown, Color(0xFFBE123C))
        drawCircle(Brush.radialGradient(listOf(Color(0xFFFB7185), Color(0xFFE11D48))), radius = r * 0.72f, center = Offset(cx, cy))
        drawOval(Color.White.copy(alpha = 0.4f), topLeft = Offset(cx - r * 0.48f, cy - r * 0.42f), size = Size(r * 0.26f, r * 0.40f))
    }
}

private fun DrawScope.drawGiraffeArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.56f
    val r = size.minDimension * 0.34f
    val gold = Color(0xFFFBBF24)
    val spot = Color(0xFFB45309)
    drawLine(gold, Offset(cx - r * 0.15f, cy + r * 0.4f), Offset(cx - r * 0.02f, cy - r * 0.72f), strokeWidth = r * 0.26f, cap = StrokeCap.Round)
    drawOval(gold, topLeft = Offset(cx - r * 0.16f, cy - r * 0.92f), size = Size(r * 0.56f, r * 0.36f))
    drawCircle(spot, radius = r * 0.11f, center = Offset(cx - r * 0.08f, cy - r * 0.15f))
    drawCircle(spot, radius = r * 0.09f, center = Offset(cx - r * 0.04f, cy + r * 0.20f))
    drawCircle(Color(0xFF1E293B), radius = r * 0.06f, center = Offset(cx + r * 0.20f, cy - r * 0.78f))
}

private fun DrawScope.drawFishArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.52f
    val r = size.minDimension * 0.34f
    val tail = Path().apply {
        moveTo(cx - r * 0.45f, cy)
        lineTo(cx - r * 0.95f, cy - r * 0.45f)
        lineTo(cx - r * 0.95f, cy + r * 0.45f)
        close()
    }
    drawPath(tail, WarmOrange)
    drawOval(Brush.radialGradient(listOf(SkyBlue, DeepBlue)), topLeft = Offset(cx - r * 0.55f, cy - r * 0.48f), size = Size(r * 1.45f, r * 0.96f))
    drawCircle(CardWhite, radius = r * 0.14f, center = Offset(cx + r * 0.50f, cy - r * 0.12f))
    drawCircle(Color(0xFF1E293B), radius = r * 0.07f, center = Offset(cx + r * 0.52f, cy - r * 0.12f))
}

private fun DrawScope.drawSunArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.52f
    val r = size.minDimension * 0.34f
    for (i in 0 until 10) {
        val a = i * (2f * PI.toFloat() / 10f)
        drawLine(
            color = WarmOrange,
            start = Offset(cx + cos(a) * r * 0.68f, cy + sin(a) * r * 0.68f),
            end = Offset(cx + cos(a) * r * 1.02f, cy + sin(a) * r * 1.02f),
            strokeWidth = r * 0.14f,
            cap = StrokeCap.Round
        )
    }
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFEF08A), GoldenYellow)), radius = r * 0.58f, center = Offset(cx, cy))
    drawCircle(Color(0xFF1E293B), radius = r * 0.07f, center = Offset(cx - r * 0.18f, cy - r * 0.08f))
    drawCircle(Color(0xFF1E293B), radius = r * 0.07f, center = Offset(cx + r * 0.18f, cy - r * 0.08f))
}

private fun DrawScope.drawBirdArt(isHoopoe: Boolean) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.54f
    val r = size.minDimension * 0.34f
    val bodyColor = if (isHoopoe) WarmOrange else Color(0xFF475569)
    if (isHoopoe) {
        for (i in -1..1) {
            drawLine(WarmOrange, Offset(cx + r * 0.2f, cy - r * 0.5f), Offset(cx + r * (0.1f + i * 0.18f), cy - r * 0.95f), strokeWidth = r * 0.10f, cap = StrokeCap.Round)
        }
    }
    drawOval(bodyColor, topLeft = Offset(cx - r * 0.65f, cy - r * 0.10f), size = Size(r * 1.15f, r * 0.72f))
    drawCircle(bodyColor, radius = r * 0.36f, center = Offset(cx + r * 0.34f, cy - r * 0.34f))
    drawOval(GoldenYellow, topLeft = Offset(cx + r * 0.58f, cy - r * 0.38f), size = Size(r * 0.42f, r * 0.16f))
    drawCircle(CardWhite, radius = r * 0.08f, center = Offset(cx + r * 0.42f, cy - r * 0.40f))
}

private fun DrawScope.drawFrogArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.55f
    val r = size.minDimension * 0.34f
    drawCircle(FreshGreen, radius = r * 0.24f, center = Offset(cx - r * 0.42f, cy - r * 0.44f))
    drawCircle(FreshGreen, radius = r * 0.24f, center = Offset(cx + r * 0.42f, cy - r * 0.44f))
    drawOval(FreshGreen, topLeft = Offset(cx - r * 0.72f, cy - r * 0.36f), size = Size(r * 1.44f, r * 1.02f))
    drawCircle(CardWhite, radius = r * 0.14f, center = Offset(cx - r * 0.42f, cy - r * 0.44f))
    drawCircle(CardWhite, radius = r * 0.14f, center = Offset(cx + r * 0.42f, cy - r * 0.44f))
    drawCircle(Color(0xFF1E293B), radius = r * 0.07f, center = Offset(cx - r * 0.42f, cy - r * 0.44f))
    drawCircle(Color(0xFF1E293B), radius = r * 0.07f, center = Offset(cx + r * 0.42f, cy - r * 0.44f))
}

private fun DrawScope.drawCrocodileArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.58f
    val r = size.minDimension * 0.36f
    val crocGreen = Color(0xFF15803D)
    val crocLight = Color(0xFF4ADE80)
    // Back tail & body
    drawOval(crocGreen, topLeft = Offset(cx - r * 0.92f, cy - r * 0.16f), size = Size(r * 1.36f, r * 0.62f))
    // Long snout
    drawRoundRect(crocGreen, topLeft = Offset(cx - r * 0.10f, cy - r * 0.24f), size = Size(r * 1.02f, r * 0.44f), cornerRadius = CornerRadius(r * 0.20f))
    // Belly & jagged smile teeth
    drawOval(crocLight, topLeft = Offset(cx - r * 0.68f, cy + r * 0.18f), size = Size(r * 0.92f, r * 0.22f))
    for (i in 0..3) {
        drawCircle(CardWhite, radius = r * 0.06f, center = Offset(cx + r * (0.20f + i * 0.18f), cy + r * 0.20f))
    }
    // Raised eye ridge
    drawCircle(crocGreen, radius = r * 0.18f, center = Offset(cx - r * 0.04f, cy - r * 0.32f))
    drawCircle(CardWhite, radius = r * 0.11f, center = Offset(cx - r * 0.04f, cy - r * 0.32f))
    drawCircle(Color(0xFF1E293B), radius = r * 0.055f, center = Offset(cx - r * 0.02f, cy - r * 0.32f))
}

private fun DrawScope.drawAirplaneArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.52f
    val r = size.minDimension * 0.35f
    // Wings
    val wing = Path().apply { moveTo(cx - r * 0.25f, cy); lineTo(cx + r * 0.15f, cy - r * 0.85f); lineTo(cx + r * 0.32f, cy); lineTo(cx + r * 0.15f, cy + r * 0.85f); close() }
    drawPath(wing, SkyBlue)
    // Fuselage
    drawOval(Brush.verticalGradient(listOf(CardWhite, Color(0xFFCBD5E1))), topLeft = Offset(cx - r * 0.85f, cy - r * 0.24f), size = Size(r * 1.75f, r * 0.48f))
    drawCircle(DeepBlue, radius = r * 0.10f, center = Offset(cx + r * 0.45f, cy))
}

private fun DrawScope.drawAntelopeArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.56f
    val r = size.minDimension * 0.34f
    val cream = Color(0xFFF8FAFC)
    val darkBrown = Color(0xFF78350F)
    // Tall straight Arabian oryx / antelope horns
    drawLine(darkBrown, Offset(cx + r * 0.16f, cy - r * 0.58f), Offset(cx - r * 0.12f, cy - r * 1.05f), strokeWidth = r * 0.09f, cap = StrokeCap.Round)
    drawLine(darkBrown, Offset(cx + r * 0.32f, cy - r * 0.58f), Offset(cx + r * 0.08f, cy - r * 1.05f), strokeWidth = r * 0.09f, cap = StrokeCap.Round)
    drawOval(cream, topLeft = Offset(cx - r * 0.66f, cy - r * 0.08f), size = Size(r * 1.12f, r * 0.56f))
    drawOval(cream, topLeft = Offset(cx - r * 0.66f, cy - r * 0.08f), size = Size(r * 1.12f, r * 0.56f), style = Stroke(r * 0.07f))
    drawLine(cream, Offset(cx + r * 0.28f, cy + r * 0.04f), Offset(cx + r * 0.38f, cy - r * 0.52f), strokeWidth = r * 0.20f, cap = StrokeCap.Round)
    drawOval(cream, topLeft = Offset(cx + r * 0.20f, cy - r * 0.72f), size = Size(r * 0.46f, r * 0.30f))
    drawCircle(darkBrown, radius = r * 0.07f, center = Offset(cx + r * 0.44f, cy - r * 0.58f))
}

private fun DrawScope.drawGazelleArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.56f
    val r = size.minDimension * 0.34f
    val tan = Color(0xFFF59E0B)
    drawLine(Color(0xFF78350F), Offset(cx + r * 0.10f, cy - r * 0.65f), Offset(cx - r * 0.05f, cy - r * 0.98f), strokeWidth = r * 0.08f, cap = StrokeCap.Round)
    drawLine(Color(0xFF78350F), Offset(cx + r * 0.26f, cy - r * 0.65f), Offset(cx + r * 0.20f, cy - r * 0.98f), strokeWidth = r * 0.08f, cap = StrokeCap.Round)
    drawOval(tan, topLeft = Offset(cx - r * 0.60f, cy - r * 0.08f), size = Size(r * 1.05f, r * 0.54f))
    drawLine(tan, Offset(cx + r * 0.26f, cy), Offset(cx + r * 0.38f, cy - r * 0.54f), strokeWidth = r * 0.18f, cap = StrokeCap.Round)
    drawOval(tan, topLeft = Offset(cx + r * 0.20f, cy - r * 0.72f), size = Size(r * 0.44f, r * 0.28f))
}

private fun DrawScope.drawSparrowArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.54f
    val r = size.minDimension * 0.34f
    drawOval(Brush.verticalGradient(listOf(SkyBlue, DeepBlue)), topLeft = Offset(cx - r * 0.62f, cy - r * 0.15f), size = Size(r * 1.15f, r * 0.72f))
    drawCircle(SkyBlue, radius = r * 0.36f, center = Offset(cx + r * 0.30f, cy - r * 0.34f))
    drawOval(GoldenYellow, topLeft = Offset(cx + r * 0.56f, cy - r * 0.36f), size = Size(r * 0.34f, r * 0.16f))
    drawCircle(Color(0xFF1E293B), radius = r * 0.07f, center = Offset(cx + r * 0.40f, cy - r * 0.40f))
}

private fun DrawScope.drawButterflyArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.52f
    val r = size.minDimension * 0.34f
    drawCircle(Color(0xFFA855F7), radius = r * 0.44f, center = Offset(cx - r * 0.44f, cy - r * 0.26f))
    drawCircle(Color(0xFFA855F7), radius = r * 0.44f, center = Offset(cx + r * 0.44f, cy - r * 0.26f))
    drawCircle(Color(0xFFEC4899), radius = r * 0.34f, center = Offset(cx - r * 0.34f, cy + r * 0.30f))
    drawCircle(Color(0xFFEC4899), radius = r * 0.34f, center = Offset(cx + r * 0.34f, cy + r * 0.30f))
    drawOval(Color(0xFF334155), topLeft = Offset(cx - r * 0.12f, cy - r * 0.50f), size = Size(r * 0.24f, r * 1.0f))
}

private fun DrawScope.drawCatArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.54f
    val r = size.minDimension * 0.34f
    val peach = Color(0xFFFB923C)
    val leftEar = Path().apply { moveTo(cx - r * 0.55f, cy - r * 0.25f); lineTo(cx - r * 0.62f, cy - r * 0.88f); lineTo(cx - r * 0.12f, cy - r * 0.52f); close() }
    val rightEar = Path().apply { moveTo(cx + r * 0.55f, cy - r * 0.25f); lineTo(cx + r * 0.62f, cy - r * 0.88f); lineTo(cx + r * 0.12f, cy - r * 0.52f); close() }
    drawPath(leftEar, peach)
    drawPath(rightEar, peach)
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFDBA74), peach)), radius = r * 0.68f, center = Offset(cx, cy))
    drawCircle(Color(0xFF1E293B), radius = r * 0.08f, center = Offset(cx - r * 0.24f, cy - r * 0.10f))
    drawCircle(Color(0xFF1E293B), radius = r * 0.08f, center = Offset(cx + r * 0.24f, cy - r * 0.10f))
    drawCircle(Color(0xFFEC4899), radius = r * 0.08f, center = Offset(cx, cy + r * 0.12f))
}

private fun DrawScope.drawBookArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.52f
    val r = size.minDimension * 0.36f
    drawRoundRect(DeepBlue, topLeft = Offset(cx - r * 0.85f, cy - r * 0.60f), size = Size(r * 1.70f, r * 1.20f), cornerRadius = CornerRadius(r * 0.18f))
    drawRoundRect(CardWhite, topLeft = Offset(cx - r * 0.74f, cy - r * 0.50f), size = Size(r * 0.70f, r * 1.00f), cornerRadius = CornerRadius(r * 0.10f))
    drawRoundRect(Color(0xFFF8FAFC), topLeft = Offset(cx + r * 0.04f, cy - r * 0.50f), size = Size(r * 0.70f, r * 1.00f), cornerRadius = CornerRadius(r * 0.10f))
    drawLine(SkyBlue, Offset(cx - r * 0.56f, cy - r * 0.22f), Offset(cx - r * 0.22f, cy - r * 0.22f), strokeWidth = r * 0.08f, cap = StrokeCap.Round)
    drawLine(SkyBlue, Offset(cx + r * 0.22f, cy - r * 0.22f), Offset(cx + r * 0.56f, cy - r * 0.22f), strokeWidth = r * 0.08f, cap = StrokeCap.Round)
}

private fun DrawScope.drawLemonArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.52f
    val r = size.minDimension * 0.34f
    drawOval(Brush.radialGradient(listOf(Color(0xFFFEF08A), GoldenYellow)), topLeft = Offset(cx - r * 0.80f, cy - r * 0.52f), size = Size(r * 1.60f, r * 1.04f))
    drawCircle(FreshGreen, radius = r * 0.18f, center = Offset(cx + r * 0.40f, cy - r * 0.55f))
}

private fun DrawScope.drawBananaArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.52f
    val r = size.minDimension * 0.36f
    val path = Path().apply {
        moveTo(cx - r * 0.65f, cy + r * 0.45f)
        quadraticTo(cx + r * 0.65f, cy + r * 0.40f, cx + r * 0.55f, cy - r * 0.65f)
        quadraticTo(cx + r * 0.22f, cy + r * 0.15f, cx - r * 0.65f, cy + r * 0.45f)
        close()
    }
    drawPath(path, Brush.linearGradient(listOf(GoldenYellow, Color(0xFFFEF08A))))
}

private fun DrawScope.drawBeeArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.54f
    val r = size.minDimension * 0.34f
    drawCircle(Color(0xFFE0F2FE), radius = r * 0.32f, center = Offset(cx - r * 0.20f, cy - r * 0.45f))
    drawCircle(Color(0xFFE0F2FE), radius = r * 0.32f, center = Offset(cx + r * 0.20f, cy - r * 0.45f))
    drawOval(GoldenYellow, topLeft = Offset(cx - r * 0.65f, cy - r * 0.30f), size = Size(r * 1.30f, r * 0.78f))
    drawLine(Color(0xFF1E293B), Offset(cx - r * 0.18f, cy - r * 0.26f), Offset(cx - r * 0.18f, cy + r * 0.44f), strokeWidth = r * 0.14f)
    drawLine(Color(0xFF1E293B), Offset(cx + r * 0.16f, cy - r * 0.26f), Offset(cx + r * 0.16f, cy + r * 0.44f), strokeWidth = r * 0.14f)
}

private fun DrawScope.drawRoseArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.50f
    val r = size.minDimension * 0.34f
    drawLine(FreshGreen, Offset(cx, cy + r * 0.2f), Offset(cx, cy + r * 0.95f), strokeWidth = r * 0.14f, cap = StrokeCap.Round)
    drawCircle(Color(0xFFF43F5E), radius = r * 0.48f, center = Offset(cx - r * 0.16f, cy - r * 0.14f))
    drawCircle(Color(0xFFE11D48), radius = r * 0.46f, center = Offset(cx + r * 0.16f, cy - r * 0.10f))
    drawCircle(Color(0xFFFB7185), radius = r * 0.38f, center = Offset(cx, cy - r * 0.24f))
}

private fun DrawScope.drawHandArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.55f
    val r = size.minDimension * 0.32f
    val skin = Color(0xFFFDBA74)
    for (i in -2..1) {
        drawLine(skin, Offset(cx + i * r * 0.26f, cy), Offset(cx + i * r * 0.26f, cy - r * 0.80f), strokeWidth = r * 0.20f, cap = StrokeCap.Round)
    }
    drawLine(skin, Offset(cx + r * 0.45f, cy + r * 0.2f), Offset(cx + r * 0.80f, cy - r * 0.18f), strokeWidth = r * 0.20f, cap = StrokeCap.Round)
    drawRoundRect(skin, topLeft = Offset(cx - r * 0.55f, cy - r * 0.12f), size = Size(r * 1.12f, r * 0.85f), cornerRadius = CornerRadius(r * 0.35f))
}

private fun DrawScope.drawElephantArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.54f
    val r = size.minDimension * 0.34f
    val blueGray = Color(0xFF60A5FA)
    drawCircle(Color(0xFF93C5FD), radius = r * 0.48f, center = Offset(cx - r * 0.48f, cy - r * 0.05f))
    drawCircle(blueGray, radius = r * 0.58f, center = Offset(cx, cy - r * 0.05f))
    drawLine(blueGray, Offset(cx + r * 0.35f, cy + r * 0.1f), Offset(cx + r * 0.65f, cy + r * 0.65f), strokeWidth = r * 0.22f, cap = StrokeCap.Round)
    drawCircle(Color(0xFF1E293B), radius = r * 0.08f, center = Offset(cx + r * 0.18f, cy - r * 0.18f))
}

private fun DrawScope.drawOrangeArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.54f
    val r = size.minDimension * 0.33f
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFDBA74), WarmOrange)), radius = r * 0.78f, center = Offset(cx, cy))
    drawCircle(FreshGreen, radius = r * 0.18f, center = Offset(cx + r * 0.22f, cy - r * 0.72f))
}

private fun DrawScope.drawStrawberryArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.56f
    val r = size.minDimension * 0.34f
    val berry = Path().apply {
        moveTo(cx - r * 0.60f, cy - r * 0.30f)
        quadraticTo(cx, cy - r * 0.55f, cx + r * 0.60f, cy - r * 0.30f)
        quadraticTo(cx + r * 0.48f, cy + r * 0.55f, cx, cy + r * 0.75f)
        quadraticTo(cx - r * 0.48f, cy + r * 0.55f, cx - r * 0.60f, cy - r * 0.30f)
        close()
    }
    drawPath(berry, CheerfulRed)
    drawCircle(FreshGreen, radius = r * 0.22f, center = Offset(cx, cy - r * 0.45f))
}

private fun DrawScope.drawColorSplash(color: Color) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.5f
    val r = size.minDimension * 0.36f
    drawCircle(color, radius = r * 0.76f, center = Offset(cx, cy))
    drawCircle(CardWhite.copy(alpha = 0.42f), radius = r * 0.20f, center = Offset(cx - r * 0.24f, cy - r * 0.24f))
}

private fun DrawScope.drawNumberArt(label: String, color: Color) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.5f
    val r = size.minDimension * 0.38f
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(color.copy(alpha = 0.85f), color)),
        topLeft = Offset(cx - r * 0.85f, cy - r * 0.85f),
        size = Size(r * 1.7f, r * 1.7f),
        cornerRadius = CornerRadius(r * 0.42f)
    )
    drawCircle(CardWhite.copy(alpha = 0.25f), radius = r * 0.42f, center = Offset(cx, cy))
}

private fun DrawScope.drawShipArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.54f
    val r = size.minDimension * 0.35f
    val hull = Path().apply { moveTo(cx - r * 0.85f, cy + r * 0.1f); lineTo(cx + r * 0.85f, cy + r * 0.1f); lineTo(cx + r * 0.55f, cy + r * 0.65f); lineTo(cx - r * 0.55f, cy + r * 0.65f); close() }
    drawPath(hull, DeepBlue)
    val sail = Path().apply { moveTo(cx, cy + r * 0.05f); lineTo(cx, cy - r * 0.78f); lineTo(cx + r * 0.65f, cy + r * 0.05f); close() }
    drawPath(sail, CardWhite)
}

fun DrawScope.drawRaceCarArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.54f
    val r = size.minDimension * 0.36f
    // Shadow
    drawOval(Color.Black.copy(alpha = 0.25f), topLeft = Offset(cx - r * 0.90f, cy + r * 0.40f), size = Size(r * 1.80f, r * 0.42f))
    // Car Body
    drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFFF6B6B), CheerfulRed)), topLeft = Offset(cx - r * 0.82f, cy - r * 0.12f), size = Size(r * 1.64f, r * 0.62f), cornerRadius = CornerRadius(r * 0.28f))
    // Cabin & Windshield
    drawRoundRect(SkyBlue, topLeft = Offset(cx - r * 0.44f, cy - r * 0.48f), size = Size(r * 0.88f, r * 0.46f), cornerRadius = CornerRadius(r * 0.22f))
    // Wheels
    drawCircle(Color(0xFF1E293B), radius = r * 0.24f, center = Offset(cx - r * 0.46f, cy + r * 0.48f))
    drawCircle(Color(0xFF1E293B), radius = r * 0.24f, center = Offset(cx + r * 0.46f, cy + r * 0.48f))
    drawCircle(Color(0xFFCBD5E1), radius = r * 0.11f, center = Offset(cx - r * 0.46f, cy + r * 0.48f))
    drawCircle(Color(0xFFCBD5E1), radius = r * 0.11f, center = Offset(cx + r * 0.46f, cy + r * 0.48f))
}

fun DrawScope.drawTrainEngineArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.54f
    val r = size.minDimension * 0.36f
    // Chimney
    drawRoundRect(Color(0xFF334155), topLeft = Offset(cx + r * 0.32f, cy - r * 0.72f), size = Size(r * 0.26f, r * 0.45f), cornerRadius = CornerRadius(r * 0.08f))
    // Boiler + Cabin
    drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFA78BFA), DeepPurple)), topLeft = Offset(cx - r * 0.78f, cy - r * 0.50f), size = Size(r * 0.66f, r * 0.96f), cornerRadius = CornerRadius(r * 0.16f))
    drawRoundRect(Brush.verticalGradient(listOf(Color(0xFF60A5FA), DeepBlue)), topLeft = Offset(cx - r * 0.18f, cy - r * 0.28f), size = Size(r * 0.96f, r * 0.74f), cornerRadius = CornerRadius(r * 0.20f))
    drawRoundRect(GoldenYellow, topLeft = Offset(cx - r * 0.62f, cy - r * 0.34f), size = Size(r * 0.34f, r * 0.32f), cornerRadius = CornerRadius(r * 0.06f))
    // Wheels
    drawCircle(Color(0xFF1E293B), radius = r * 0.22f, center = Offset(cx - r * 0.44f, cy + r * 0.52f))
    drawCircle(Color(0xFF1E293B), radius = r * 0.22f, center = Offset(cx + r * 0.10f, cy + r * 0.52f))
    drawCircle(Color(0xFF1E293B), radius = r * 0.18f, center = Offset(cx + r * 0.58f, cy + r * 0.56f))
}

private fun DrawScope.drawBalloonArt(color: Color) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.44f
    val r = size.minDimension * 0.34f
    drawLine(Color(0xFF64748B), Offset(cx, cy + r * 0.65f), Offset(cx, cy + r * 1.25f), strokeWidth = 3f)
    drawOval(Brush.radialGradient(listOf(CardWhite, color), center = Offset(cx - r * 0.25f, cy - r * 0.25f)), topLeft = Offset(cx - r * 0.62f, cy - r * 0.72f), size = Size(r * 1.24f, r * 1.42f))
}

private fun DrawScope.drawTrophyArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.48f
    val r = size.minDimension * 0.35f
    val cup = Path().apply {
        moveTo(cx - r * 0.62f, cy - r * 0.62f)
        lineTo(cx + r * 0.62f, cy - r * 0.62f)
        quadraticTo(cx + r * 0.48f, cy + r * 0.32f, cx, cy + r * 0.42f)
        quadraticTo(cx - r * 0.48f, cy + r * 0.32f, cx - r * 0.62f, cy - r * 0.62f)
        close()
    }
    drawPath(cup, Brush.verticalGradient(listOf(ButtonGoldTop, GoldenYellow)))
    drawLine(ButtonGoldShadow, Offset(cx, cy + r * 0.40f), Offset(cx, cy + r * 0.75f), strokeWidth = r * 0.22f)
    drawRoundRect(ButtonGoldShadow, topLeft = Offset(cx - r * 0.46f, cy + r * 0.68f), size = Size(r * 0.92f, r * 0.24f), cornerRadius = CornerRadius(r * 0.10f))
}

private fun DrawScope.drawMedalArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.58f
    val r = size.minDimension * 0.32f
    drawLine(DeepBlue, Offset(cx - r * 0.32f, cy - r * 1.05f), Offset(cx, cy - r * 0.30f), strokeWidth = r * 0.30f)
    drawLine(CheerfulRed, Offset(cx + r * 0.32f, cy - r * 1.05f), Offset(cx, cy - r * 0.30f), strokeWidth = r * 0.30f)
    drawCircle(Brush.radialGradient(listOf(ButtonGoldTop, Color(0xFFF59E0B))), radius = r * 0.66f, center = Offset(cx, cy))
    drawCircle(CardWhite.copy(alpha = 0.6f), radius = r * 0.46f, center = Offset(cx, cy), style = Stroke(width = 3f))
}

private fun DrawScope.drawCrownArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.54f
    val r = size.minDimension * 0.35f
    val path = Path().apply {
        moveTo(cx - r * 0.80f, cy + r * 0.45f)
        lineTo(cx - r * 0.85f, cy - r * 0.45f)
        lineTo(cx - r * 0.35f, cy + r * 0.05f)
        lineTo(cx, cy - r * 0.65f)
        lineTo(cx + r * 0.35f, cy + r * 0.05f)
        lineTo(cx + r * 0.85f, cy - r * 0.45f)
        lineTo(cx + r * 0.80f, cy + r * 0.45f)
        close()
    }
    drawPath(path, Brush.verticalGradient(listOf(ButtonGoldTop, Color(0xFFF59E0B))))
    drawCircle(CheerfulRed, radius = r * 0.11f, center = Offset(cx, cy - r * 0.68f))
    drawCircle(DeepBlue, radius = r * 0.09f, center = Offset(cx - r * 0.85f, cy - r * 0.48f))
    drawCircle(FreshGreen, radius = r * 0.09f, center = Offset(cx + r * 0.85f, cy - r * 0.48f))
}

private fun DrawScope.drawPencilArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.52f
    val r = size.minDimension * 0.34f
    drawLine(Color(0xFFFBBF24), Offset(cx - r * 0.55f, cy + r * 0.55f), Offset(cx + r * 0.45f, cy - r * 0.45f), strokeWidth = r * 0.36f, cap = StrokeCap.Butt)
    drawCircle(Color(0xFFF472B6), radius = r * 0.18f, center = Offset(cx + r * 0.55f, cy - r * 0.55f))
    val tip = Path().apply {
        moveTo(cx - r * 0.68f, cy + r * 0.42f)
        lineTo(cx - r * 0.42f, cy + r * 0.68f)
        lineTo(cx - r * 0.88f, cy + r * 0.88f)
        close()
    }
    drawPath(tip, Color(0xFFFDE68A))
}

private fun DrawScope.drawStarArt(color: Color) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.5f
    val rOuter = size.minDimension * 0.38f
    val rInner = rOuter * 0.46f
    val path = Path()
    for (i in 0 until 10) {
        val a = (-PI / 2.0) + i * (PI / 5.0)
        val rad = if (i % 2 == 0) rOuter else rInner
        val x = cx + (cos(a) * rad).toFloat()
        val y = cy + (sin(a) * rad).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, Brush.verticalGradient(listOf(CardWhite.copy(alpha = 0.9f), color)))
}

private fun DrawScope.drawCarrotArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.56f
    val r = size.minDimension * 0.35f
    drawLine(FreshGreen, Offset(cx, cy - r * 0.45f), Offset(cx - r * 0.25f, cy - r * 0.95f), strokeWidth = r * 0.16f, cap = StrokeCap.Round)
    drawLine(FreshGreen, Offset(cx, cy - r * 0.45f), Offset(cx + r * 0.25f, cy - r * 0.95f), strokeWidth = r * 0.16f, cap = StrokeCap.Round)
    val body = Path().apply {
        moveTo(cx - r * 0.45f, cy - r * 0.45f)
        lineTo(cx + r * 0.45f, cy - r * 0.45f)
        quadraticTo(cx + r * 0.22f, cy + r * 0.45f, cx, cy + r * 0.95f)
        quadraticTo(cx - r * 0.22f, cy + r * 0.45f, cx - r * 0.45f, cy - r * 0.45f)
        close()
    }
    drawPath(body, Brush.verticalGradient(listOf(Color(0xFFFDBA74), WarmOrange)))
}

private fun DrawScope.drawCucumberArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.54f
    val r = size.minDimension * 0.36f
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF86EFAC), Color(0xFF15803D))),
        topLeft = Offset(cx - r * 0.78f, cy - r * 0.30f),
        size = Size(r * 1.56f, r * 0.60f),
        cornerRadius = CornerRadius(r * 0.30f)
    )
    drawCircle(Color(0xFF166534), radius = r * 0.06f, center = Offset(cx - r * 0.35f, cy - r * 0.05f))
    drawCircle(Color(0xFF166534), radius = r * 0.06f, center = Offset(cx + r * 0.05f, cy + r * 0.08f))
    drawCircle(Color(0xFF166534), radius = r * 0.06f, center = Offset(cx + r * 0.42f, cy - r * 0.04f))
}

private fun DrawScope.drawTomatoArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.56f
    val r = size.minDimension * 0.35f
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFF8A80), Color(0xFFDC2626))), radius = r * 0.76f, center = Offset(cx, cy))
    drawOval(CardWhite.copy(alpha = 0.4f), topLeft = Offset(cx - r * 0.46f, cy - r * 0.44f), size = Size(r * 0.25f, r * 0.38f))
    drawRoundRect(FreshGreen, topLeft = Offset(cx - r * 0.32f, cy - r * 0.85f), size = Size(r * 0.64f, r * 0.24f), cornerRadius = CornerRadius(r * 0.12f))
}

private fun DrawScope.drawMilkArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.55f
    val r = size.minDimension * 0.35f
    drawRoundRect(Color(0xFFE0F2FE), topLeft = Offset(cx - r * 0.48f, cy - r * 0.45f), size = Size(r * 0.96f, r * 1.18f), cornerRadius = CornerRadius(r * 0.14f))
    drawRoundRect(DeepBlue, topLeft = Offset(cx - r * 0.48f, cy - r * 0.05f), size = Size(r * 0.96f, r * 0.36f), cornerRadius = CornerRadius(4f))
    drawRoundRect(DeepBlue, topLeft = Offset(cx - r * 0.26f, cy - r * 0.72f), size = Size(r * 0.52f, r * 0.28f), cornerRadius = CornerRadius(r * 0.08f))
}

private fun DrawScope.drawBreadArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.56f
    val r = size.minDimension * 0.36f
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFCD34D), Color(0xFFD97706))),
        topLeft = Offset(cx - r * 0.82f, cy - r * 0.36f),
        size = Size(r * 1.64f, r * 0.76f),
        cornerRadius = CornerRadius(r * 0.38f)
    )
    drawLine(Color(0xFF92400E), Offset(cx - r * 0.35f, cy - r * 0.25f), Offset(cx - r * 0.18f, cy + r * 0.08f), strokeWidth = r * 0.09f, cap = StrokeCap.Round)
    drawLine(Color(0xFF92400E), Offset(cx + r * 0.08f, cy - r * 0.25f), Offset(cx + r * 0.25f, cy + r * 0.08f), strokeWidth = r * 0.09f, cap = StrokeCap.Round)
}

private fun DrawScope.drawCheeseArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.56f
    val r = size.minDimension * 0.36f
    val wedge = Path().apply {
        moveTo(cx - r * 0.78f, cy + r * 0.42f)
        lineTo(cx + r * 0.78f, cy + r * 0.42f)
        lineTo(cx + r * 0.78f, cy - r * 0.38f)
        close()
    }
    drawPath(wedge, Brush.verticalGradient(listOf(Color(0xFFFEF08A), GoldenYellow)))
    drawCircle(WarmOrange.copy(alpha = 0.75f), radius = r * 0.14f, center = Offset(cx + r * 0.35f, cy + r * 0.16f))
    drawCircle(WarmOrange.copy(alpha = 0.75f), radius = r * 0.10f, center = Offset(cx + r * 0.05f, cy + r * 0.24f))
}

private fun DrawScope.drawShirtArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.55f
    val r = size.minDimension * 0.36f
    val shirt = Path().apply {
        moveTo(cx - r * 0.35f, cy - r * 0.65f)
        lineTo(cx + r * 0.35f, cy - r * 0.65f)
        lineTo(cx + r * 0.88f, cy - r * 0.22f)
        lineTo(cx + r * 0.62f, cy + r * 0.12f)
        lineTo(cx + r * 0.46f, cy - r * 0.05f)
        lineTo(cx + r * 0.46f, cy + r * 0.72f)
        lineTo(cx - r * 0.46f, cy + r * 0.72f)
        lineTo(cx - r * 0.46f, cy - r * 0.05f)
        lineTo(cx - r * 0.62f, cy + r * 0.12f)
        lineTo(cx - r * 0.88f, cy - r * 0.22f)
        close()
    }
    drawPath(shirt, Brush.verticalGradient(listOf(SkyBlue, DeepBlue)))
    drawCircle(CardWhite.copy(alpha = 0.85f), radius = r * 0.14f, center = Offset(cx, cy - r * 0.58f))
}

private fun DrawScope.drawShoeArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.58f
    val r = size.minDimension * 0.36f
    drawRoundRect(CardWhite, topLeft = Offset(cx - r * 0.80f, cy + r * 0.24f), size = Size(r * 1.62f, r * 0.26f), cornerRadius = CornerRadius(r * 0.12f))
    val upper = Path().apply {
        moveTo(cx - r * 0.72f, cy + r * 0.26f)
        lineTo(cx - r * 0.68f, cy - r * 0.42f)
        lineTo(cx - r * 0.14f, cy - r * 0.35f)
        quadraticTo(cx + r * 0.22f, cy - r * 0.02f, cx + r * 0.76f, cy + r * 0.04f)
        lineTo(cx + r * 0.76f, cy + r * 0.26f)
        close()
    }
    drawPath(upper, CheerfulRed)
}

private fun DrawScope.drawHatArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.58f
    val r = size.minDimension * 0.36f
    drawArc(
        brush = Brush.verticalGradient(listOf(ButtonGoldTop, WarmOrange)),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(cx - r * 0.62f, cy - r * 0.52f),
        size = Size(r * 1.24f, r * 1.0f)
    )
    drawRoundRect(DeepBlue, topLeft = Offset(cx - r * 0.78f, cy - r * 0.06f), size = Size(r * 1.56f, r * 0.20f), cornerRadius = CornerRadius(r * 0.10f))
}

private fun DrawScope.drawBackpackArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.55f
    val r = size.minDimension * 0.35f
    drawArc(
        color = Color(0xFF15803D),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(cx - r * 0.28f, cy - r * 0.85f),
        size = Size(r * 0.56f, r * 0.45f),
        style = Stroke(width = r * 0.14f, cap = StrokeCap.Round)
    )
    drawRoundRect(Brush.verticalGradient(listOf(FreshGreen, Color(0xFF15803D))), topLeft = Offset(cx - r * 0.62f, cy - r * 0.55f), size = Size(r * 1.24f, r * 1.28f), cornerRadius = CornerRadius(r * 0.32f))
    drawRoundRect(ButtonGoldTop, topLeft = Offset(cx - r * 0.42f, cy + r * 0.04f), size = Size(r * 0.84f, r * 0.48f), cornerRadius = CornerRadius(r * 0.18f))
}

private fun DrawScope.drawNotebookArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.54f
    val r = size.minDimension * 0.35f
    drawRoundRect(Brush.verticalGradient(listOf(ButtonPurpleBottom, DeepPurple)), topLeft = Offset(cx - r * 0.58f, cy - r * 0.74f), size = Size(r * 1.16f, r * 1.44f), cornerRadius = CornerRadius(r * 0.16f))
    drawRoundRect(CardWhite, topLeft = Offset(cx - r * 0.30f, cy - r * 0.42f), size = Size(r * 0.66f, r * 0.36f), cornerRadius = CornerRadius(r * 0.08f))
    for (i in -2..2) {
        drawCircle(GoldenYellow, radius = r * 0.07f, center = Offset(cx - r * 0.58f, cy + i * r * 0.26f))
    }
}

private fun DrawScope.drawAdventurePortalIcon() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.56f
    val r = size.minDimension * 0.38f
    drawRoundRect(FreshGreen, topLeft = Offset(cx - r * 0.88f, cy + r * 0.38f), size = Size(r * 1.76f, r * 0.40f), cornerRadius = CornerRadius(r * 0.18f))
    drawRoundRect(Color(0xFF7C3AED), topLeft = Offset(cx - r * 0.54f, cy - r * 0.65f), size = Size(r * 1.08f, r * 1.10f), cornerRadius = CornerRadius(r * 0.54f))
    drawRoundRect(SkyBlueLight, topLeft = Offset(cx - r * 0.34f, cy - r * 0.44f), size = Size(r * 0.68f, r * 0.82f), cornerRadius = CornerRadius(r * 0.34f))
    drawCircle(ButtonGoldTop, radius = r * 0.18f, center = Offset(cx + r * 0.55f, cy - r * 0.45f))
}

private fun DrawScope.drawSupermarketCartIcon() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.54f
    val r = size.minDimension * 0.36f
    drawCircle(CheerfulRed, radius = r * 0.26f, center = Offset(cx - r * 0.14f, cy - r * 0.38f))
    drawCircle(GoldenYellow, radius = r * 0.24f, center = Offset(cx + r * 0.22f, cy - r * 0.34f))
    val basket = Path().apply {
        moveTo(cx - r * 0.66f, cy - r * 0.24f)
        lineTo(cx + r * 0.68f, cy - r * 0.24f)
        lineTo(cx + r * 0.46f, cy + r * 0.38f)
        lineTo(cx - r * 0.48f, cy + r * 0.38f)
        close()
    }
    drawPath(basket, Brush.verticalGradient(listOf(SkyBlue, DeepBlue)))
    drawLine(CheerfulRed, Offset(cx - r * 0.68f, cy - r * 0.24f), Offset(cx - r * 0.86f, cy - r * 0.56f), strokeWidth = r * 0.12f, cap = StrokeCap.Round)
    drawCircle(Color(0xFF1E293B), radius = r * 0.16f, center = Offset(cx - r * 0.36f, cy + r * 0.62f))
    drawCircle(Color(0xFF1E293B), radius = r * 0.16f, center = Offset(cx + r * 0.36f, cy + r * 0.62f))
}

private fun DrawScope.drawSpaceRocketIcon() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.52f
    val r = size.minDimension * 0.36f
    drawCircle(Color(0xFF1E1B4B), radius = r * 0.94f, center = Offset(cx, cy))
    drawCircle(GoldenYellow, radius = r * 0.10f, center = Offset(cx - r * 0.55f, cy - r * 0.45f))
    drawCircle(SkyBlue, radius = r * 0.08f, center = Offset(cx + r * 0.58f, cy + r * 0.30f))
    drawOval(Brush.verticalGradient(listOf(CardWhite, SkyBlue)), topLeft = Offset(cx - r * 0.34f, cy - r * 0.72f), size = Size(r * 0.68f, r * 1.18f))
    drawCircle(DeepPurple, radius = r * 0.18f, center = Offset(cx, cy - r * 0.22f))
    drawCircle(WarmOrange, radius = r * 0.18f, center = Offset(cx, cy + r * 0.56f))
}

private fun DrawScope.drawAnimalRescueIcon() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.55f
    val r = size.minDimension * 0.36f
    // Warm meadow circle + cute bunny face + golden heart badge
    drawCircle(Brush.radialGradient(listOf(Color(0xFFDCFCE7), FreshGreen)), radius = r * 0.96f, center = Offset(cx, cy))
    // Bunny ears
    drawOval(CardWhite, topLeft = Offset(cx - r * 0.44f, cy - r * 0.88f), size = Size(r * 0.28f, r * 0.62f))
    drawOval(CardWhite, topLeft = Offset(cx + r * 0.16f, cy - r * 0.88f), size = Size(r * 0.28f, r * 0.62f))
    drawOval(Color(0xFFF9A8D4), topLeft = Offset(cx - r * 0.38f, cy - r * 0.76f), size = Size(r * 0.16f, r * 0.42f))
    drawOval(Color(0xFFF9A8D4), topLeft = Offset(cx + r * 0.22f, cy - r * 0.76f), size = Size(r * 0.16f, r * 0.42f))
    // Bunny face
    drawCircle(CardWhite, radius = r * 0.52f, center = Offset(cx, cy + r * 0.08f))
    drawCircle(Color(0xFF1E293B), radius = r * 0.07f, center = Offset(cx - r * 0.20f, cy + r * 0.02f))
    drawCircle(Color(0xFF1E293B), radius = r * 0.07f, center = Offset(cx + r * 0.20f, cy + r * 0.02f))
    drawCircle(Color(0xFFEC4899), radius = r * 0.08f, center = Offset(cx, cy + r * 0.16f))
    drawCircle(ButtonGoldTop, radius = r * 0.22f, center = Offset(cx + r * 0.52f, cy + r * 0.46f))
}

private fun DrawScope.drawMagicMemoryIcon() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.54f
    val r = size.minDimension * 0.36f
    // Back card (royal gold edge)
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(DeepPurple, Color(0xFF4338CA))),
        topLeft = Offset(cx - r * 0.74f, cy - r * 0.76f),
        size = Size(r * 1.05f, r * 1.38f),
        cornerRadius = CornerRadius(r * 0.22f)
    )
    // Front card (starry blue)
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF2563EB), Color(0xFF1E3A8A))),
        topLeft = Offset(cx - r * 0.26f, cy - r * 0.54f),
        size = Size(r * 1.05f, r * 1.38f),
        cornerRadius = CornerRadius(r * 0.22f)
    )
    drawRoundRect(
        color = ButtonGoldTop,
        topLeft = Offset(cx - r * 0.26f, cy - r * 0.54f),
        size = Size(r * 1.05f, r * 1.38f),
        cornerRadius = CornerRadius(r * 0.22f),
        style = Stroke(width = r * 0.10f)
    )
    // Magic star
    drawCircle(GoldenYellow, radius = r * 0.25f, center = Offset(cx + r * 0.26f, cy + r * 0.14f))
    drawCircle(CardWhite, radius = r * 0.10f, center = Offset(cx - r * 0.55f, cy - r * 0.45f))
}

private fun DrawScope.drawLetterFishingIcon() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.54f
    val r = size.minDimension * 0.38f
    // Water drop background
    drawCircle(Brush.radialGradient(listOf(SkyBlueLight, Color(0xFF0284C7))), radius = r * 0.94f, center = Offset(cx, cy))
    // Tail fin
    val tail = Path().apply {
        moveTo(cx - r * 0.38f, cy)
        lineTo(cx - r * 0.76f, cy - r * 0.34f)
        lineTo(cx - r * 0.76f, cy + r * 0.34f)
        close()
    }
    drawPath(tail, WarmOrange)
    // Fish body
    drawOval(
        brush = Brush.verticalGradient(listOf(GoldenYellow, WarmOrange)),
        topLeft = Offset(cx - r * 0.46f, cy - r * 0.36f),
        size = Size(r * 1.06f, r * 0.72f)
    )
    // Eye & smile
    drawCircle(CardWhite, radius = r * 0.13f, center = Offset(cx + r * 0.32f, cy - r * 0.06f))
    drawCircle(Color(0xFF0F172A), radius = r * 0.06f, center = Offset(cx + r * 0.35f, cy - r * 0.06f))
}

private fun DrawScope.drawGrassBundleArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.68f
    val r = size.minDimension * 0.36f
    val blades = listOf(-0.42f, -0.18f, 0.04f, 0.26f, 0.44f)
    blades.forEachIndexed { idx, offset ->
        val blade = Path().apply {
            moveTo(cx + offset * r * 0.6f, cy + r * 0.45f)
            quadraticTo(cx + offset * r * 1.1f, cy - r * 0.3f, cx + offset * r * 1.45f, cy - r * (0.85f + (idx % 2) * 0.18f))
            quadraticTo(cx + offset * r * 0.5f, cy - r * 0.15f, cx + offset * r * 0.2f, cy + r * 0.45f)
            close()
        }
        drawPath(blade, if (idx % 2 == 0) FreshGreen else Color(0xFF16A34A))
    }
    drawRoundRect(WarmOrange, topLeft = Offset(cx - r * 0.42f, cy + r * 0.22f), size = Size(r * 0.84f, r * 0.16f), cornerRadius = CornerRadius(r * 0.08f))
}

private fun DrawScope.drawGoldenSeedsArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.54f
    val r = size.minDimension * 0.35f
    val seeds = listOf(
        Offset(-0.36f, -0.22f),
        Offset(0.05f, -0.34f),
        Offset(0.38f, -0.12f),
        Offset(-0.22f, 0.16f),
        Offset(0.18f, 0.22f),
        Offset(-0.02f, -0.04f)
    )
    seeds.forEachIndexed { i, pos ->
        drawOval(
            color = if (i % 2 == 0) ButtonGoldTop else Color(0xFFD97706),
            topLeft = Offset(cx + pos.x * r - r * 0.14f, cy + pos.y * r - r * 0.22f),
            size = Size(r * 0.28f, r * 0.42f)
        )
        drawCircle(CardWhite.copy(alpha = 0.55f), radius = r * 0.05f, center = Offset(cx + pos.x * r - r * 0.04f, cy + pos.y * r - r * 0.08f))
    }
}

private fun DrawScope.drawCityHouseIcon(isHubBadge: Boolean) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.58f
    val r = size.minDimension * 0.36f
    if (isHubBadge) {
        drawCircle(Brush.radialGradient(listOf(Color(0xFFDCFCE7), FreshGreen)), radius = r * 0.98f, center = Offset(cx, size.height * 0.52f))
    }
    // House body
    drawRoundRect(Color(0xFFFEF3C7), topLeft = Offset(cx - r * 0.62f, cy - r * 0.20f), size = Size(r * 1.24f, r * 0.96f), cornerRadius = CornerRadius(r * 0.14f))
    // Side shadow face (2.5D feel)
    drawRoundRect(Color(0xFFFDE68A), topLeft = Offset(cx + r * 0.18f, cy - r * 0.20f), size = Size(r * 0.44f, r * 0.96f), cornerRadius = CornerRadius(r * 0.10f))
    // Roof
    val roof = Path().apply {
        moveTo(cx - r * 0.78f, cy - r * 0.18f)
        lineTo(cx, cy - r * 0.88f)
        lineTo(cx + r * 0.78f, cy - r * 0.18f)
        close()
    }
    drawPath(roof, CheerfulRed)
    // Door + windows
    drawRoundRect(WarmOrange, topLeft = Offset(cx - r * 0.18f, cy + r * 0.24f), size = Size(r * 0.34f, r * 0.52f), cornerRadius = CornerRadius(r * 0.12f))
    drawRoundRect(SkyBlue, topLeft = Offset(cx - r * 0.46f, cy - r * 0.02f), size = Size(r * 0.22f, r * 0.22f), cornerRadius = CornerRadius(r * 0.05f))
    drawRoundRect(SkyBlue, topLeft = Offset(cx + r * 0.26f, cy - r * 0.02f), size = Size(r * 0.22f, r * 0.22f), cornerRadius = CornerRadius(r * 0.05f))
}

private fun DrawScope.drawCityTreeIcon() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.56f
    val r = size.minDimension * 0.36f
    drawRoundRect(Color(0xFF92400E), topLeft = Offset(cx - r * 0.14f, cy + r * 0.15f), size = Size(r * 0.28f, r * 0.65f), cornerRadius = CornerRadius(r * 0.08f))
    drawCircle(Color(0xFF16A34A), radius = r * 0.52f, center = Offset(cx, cy - r * 0.16f))
    drawCircle(FreshGreen, radius = r * 0.40f, center = Offset(cx - r * 0.26f, cy - r * 0.02f))
    drawCircle(Color(0xFF4ADE80), radius = r * 0.36f, center = Offset(cx + r * 0.26f, cy - r * 0.02f))
    drawCircle(CheerfulRed, radius = r * 0.08f, center = Offset(cx - r * 0.16f, cy - r * 0.22f))
    drawCircle(GoldenYellow, radius = r * 0.08f, center = Offset(cx + r * 0.16f, cy - r * 0.12f))
}

private fun DrawScope.drawCityRoadIcon() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.56f
    val r = size.minDimension * 0.38f
    val road = Path().apply {
        moveTo(cx - r * 0.36f, cy - r * 0.68f)
        lineTo(cx + r * 0.36f, cy - r * 0.68f)
        lineTo(cx + r * 0.78f, cy + r * 0.68f)
        lineTo(cx - r * 0.78f, cy + r * 0.68f)
        close()
    }
    drawPath(road, Color(0xFF475569))
    drawLine(GoldenYellow, Offset(cx, cy - r * 0.52f), Offset(cx, cy - r * 0.20f), strokeWidth = r * 0.12f, cap = StrokeCap.Round)
    drawLine(GoldenYellow, Offset(cx, cy + r * 0.08f), Offset(cx, cy + r * 0.45f), strokeWidth = r * 0.14f, cap = StrokeCap.Round)
}

private fun DrawScope.drawCitySchoolIcon() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.60f
    val r = size.minDimension * 0.36f
    drawRoundRect(Color(0xFFFDE047), topLeft = Offset(cx - r * 0.75f, cy - r * 0.25f), size = Size(r * 1.50f, r * 0.90f), cornerRadius = CornerRadius(r * 0.14f))
    drawRoundRect(DeepBlue, topLeft = Offset(cx - r * 0.28f, cy - r * 0.68f), size = Size(r * 0.56f, r * 0.46f), cornerRadius = CornerRadius(r * 0.10f))
    drawCircle(CardWhite, radius = r * 0.16f, center = Offset(cx, cy - r * 0.45f))
    drawRoundRect(WarmOrange, topLeft = Offset(cx - r * 0.18f, cy + r * 0.18f), size = Size(r * 0.36f, r * 0.47f), cornerRadius = CornerRadius(r * 0.14f))
}

private fun DrawScope.drawCityLibraryIcon() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.58f
    val r = size.minDimension * 0.36f
    drawRoundRect(Color(0xFFE0E7FF), topLeft = Offset(cx - r * 0.72f, cy - r * 0.28f), size = Size(r * 1.44f, r * 0.94f), cornerRadius = CornerRadius(r * 0.14f))
    val roof = Path().apply {
        moveTo(cx - r * 0.84f, cy - r * 0.28f)
        lineTo(cx, cy - r * 0.84f)
        lineTo(cx + r * 0.84f, cy - r * 0.28f)
        close()
    }
    drawPath(roof, DeepPurple)
    drawRoundRect(ButtonGoldTop, topLeft = Offset(cx - r * 0.38f, cy - r * 0.04f), size = Size(r * 0.34f, r * 0.42f), cornerRadius = CornerRadius(r * 0.06f))
    drawRoundRect(SkyBlue, topLeft = Offset(cx + r * 0.04f, cy - r * 0.04f), size = Size(r * 0.34f, r * 0.42f), cornerRadius = CornerRadius(r * 0.06f))
}

private fun DrawScope.drawCityShopIcon() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.58f
    val r = size.minDimension * 0.36f
    drawRoundRect(Color(0xFFFFEDD5), topLeft = Offset(cx - r * 0.70f, cy - r * 0.24f), size = Size(r * 1.40f, r * 0.92f), cornerRadius = CornerRadius(r * 0.14f))
    for (i in 0 until 5) {
        drawRoundRect(
            color = if (i % 2 == 0) CheerfulRed else CardWhite,
            topLeft = Offset(cx - r * 0.74f + i * r * 0.30f, cy - r * 0.46f),
            size = Size(r * 0.30f, r * 0.28f),
            cornerRadius = CornerRadius(r * 0.08f)
        )
    }
    drawRoundRect(SkyBlueLight, topLeft = Offset(cx - r * 0.46f, cy + r * 0.06f), size = Size(r * 0.92f, r * 0.40f), cornerRadius = CornerRadius(r * 0.08f))
}

private fun DrawScope.drawCityFountainIcon() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.62f
    val r = size.minDimension * 0.36f
    drawOval(Color(0xFFCBD5E1), topLeft = Offset(cx - r * 0.85f, cy + r * 0.10f), size = Size(r * 1.70f, r * 0.56f))
    drawOval(SkyBlue, topLeft = Offset(cx - r * 0.70f, cy + r * 0.16f), size = Size(r * 1.40f, r * 0.42f))
    drawRoundRect(Color(0xFF94A3B8), topLeft = Offset(cx - r * 0.14f, cy - r * 0.32f), size = Size(r * 0.28f, r * 0.58f), cornerRadius = CornerRadius(r * 0.08f))
    drawArc(SkyBlueLight, startAngle = 190f, sweepAngle = 160f, useCenter = false, topLeft = Offset(cx - r * 0.55f, cy - r * 0.72f), size = Size(r * 0.55f, r * 0.75f), style = Stroke(width = r * 0.10f, cap = StrokeCap.Round))
    drawArc(SkyBlueLight, startAngle = 190f, sweepAngle = 160f, useCenter = false, topLeft = Offset(cx, cy - r * 0.72f), size = Size(r * 0.55f, r * 0.75f), style = Stroke(width = r * 0.10f, cap = StrokeCap.Round))
}

private fun DrawScope.drawCityPlaygroundIcon() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.60f
    val r = size.minDimension * 0.36f
    drawLine(DeepBlue, Offset(cx - r * 0.65f, cy - r * 0.52f), Offset(cx + r * 0.65f, cy - r * 0.52f), strokeWidth = r * 0.14f, cap = StrokeCap.Round)
    drawLine(DeepBlue, Offset(cx - r * 0.65f, cy - r * 0.52f), Offset(cx - r * 0.78f, cy + r * 0.58f), strokeWidth = r * 0.12f, cap = StrokeCap.Round)
    drawLine(DeepBlue, Offset(cx + r * 0.65f, cy - r * 0.52f), Offset(cx + r * 0.78f, cy + r * 0.58f), strokeWidth = r * 0.12f, cap = StrokeCap.Round)
    drawLine(WarmOrange, Offset(cx - r * 0.22f, cy - r * 0.48f), Offset(cx - r * 0.22f, cy + r * 0.28f), strokeWidth = r * 0.08f)
    drawLine(WarmOrange, Offset(cx + r * 0.22f, cy - r * 0.48f), Offset(cx + r * 0.22f, cy + r * 0.28f), strokeWidth = r * 0.08f)
    drawRoundRect(CheerfulRed, topLeft = Offset(cx - r * 0.34f, cy + r * 0.24f), size = Size(r * 0.68f, r * 0.18f), cornerRadius = CornerRadius(r * 0.08f))
}

private fun DrawScope.drawCityLakeIcon() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.56f
    val r = size.minDimension * 0.38f
    drawOval(Color(0xFF4ADE80), topLeft = Offset(cx - r * 0.92f, cy - r * 0.50f), size = Size(r * 1.84f, r * 1.12f))
    drawOval(Brush.radialGradient(listOf(SkyBlueLight, Color(0xFF0284C7))), topLeft = Offset(cx - r * 0.76f, cy - r * 0.36f), size = Size(r * 1.52f, r * 0.84f))
    drawCircle(GoldenYellow, radius = r * 0.16f, center = Offset(cx + r * 0.16f, cy))
}

private fun DrawScope.drawCityStationIcon() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.58f
    val r = size.minDimension * 0.36f
    drawRoundRect(DeepPurple, topLeft = Offset(cx - r * 0.76f, cy - r * 0.30f), size = Size(r * 1.52f, r * 0.92f), cornerRadius = CornerRadius(r * 0.16f))
    drawRoundRect(ButtonGoldTop, topLeft = Offset(cx - r * 0.84f, cy - r * 0.48f), size = Size(r * 1.68f, r * 0.26f), cornerRadius = CornerRadius(r * 0.12f))
    drawCircle(CardWhite, radius = r * 0.20f, center = Offset(cx, cy - r * 0.34f))
    drawRoundRect(SkyBlueLight, topLeft = Offset(cx - r * 0.46f, cy + r * 0.04f), size = Size(r * 0.92f, r * 0.38f), cornerRadius = CornerRadius(r * 0.10f))
}

private fun DrawScope.drawIceCreamConeIcon() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.52f
    val r = size.minDimension * 0.36f
    // Waffle cone
    val cone = Path().apply {
        moveTo(cx - r * 0.44f, cy + r * 0.02f)
        lineTo(cx + r * 0.44f, cy + r * 0.02f)
        lineTo(cx, cy + r * 0.96f)
        close()
    }
    drawPath(cone, Color(0xFFD97706))
    // 2 scoops
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFDA4AF), Color(0xFFF43F5E))), radius = r * 0.42f, center = Offset(cx, cy - r * 0.16f))
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFEF3C7), Color(0xFFFDE047))), radius = r * 0.34f, center = Offset(cx, cy - r * 0.54f))
    drawCircle(CheerfulRed, radius = r * 0.12f, center = Offset(cx, cy - r * 0.88f))
}

private fun DrawScope.drawRobotLabIcon() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.54f
    val r = size.minDimension * 0.36f
    drawCircle(Brush.radialGradient(listOf(Color(0xFFE0E7FF), DeepPurple)), radius = r * 0.96f, center = Offset(cx, cy))
    // Antenna
    drawLine(ButtonGoldTop, Offset(cx, cy - r * 0.50f), Offset(cx, cy - r * 0.82f), strokeWidth = r * 0.10f, cap = StrokeCap.Round)
    drawCircle(GoldenYellow, radius = r * 0.14f, center = Offset(cx, cy - r * 0.84f))
    // Head
    drawRoundRect(SkyBlue, topLeft = Offset(cx - r * 0.52f, cy - r * 0.50f), size = Size(r * 1.04f, r * 0.72f), cornerRadius = CornerRadius(r * 0.24f))
    // Visor + eyes
    drawRoundRect(DeepBlue, topLeft = Offset(cx - r * 0.38f, cy - r * 0.34f), size = Size(r * 0.76f, r * 0.34f), cornerRadius = CornerRadius(r * 0.14f))
    drawCircle(Color(0xFF67E8F9), radius = r * 0.10f, center = Offset(cx - r * 0.16f, cy - r * 0.17f))
    drawCircle(Color(0xFF67E8F9), radius = r * 0.10f, center = Offset(cx + r * 0.16f, cy - r * 0.17f))
    // Body
    drawRoundRect(CardWhite, topLeft = Offset(cx - r * 0.42f, cy + r * 0.24f), size = Size(r * 0.84f, r * 0.48f), cornerRadius = CornerRadius(r * 0.16f))
    drawCircle(FreshGreen, radius = r * 0.12f, center = Offset(cx, cy + r * 0.48f))
}

private fun DrawScope.drawSprinklesArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.52f
    val r = size.minDimension * 0.34f
    val colors = listOf(CheerfulRed, SkyBlue, GoldenYellow, FreshGreen, DeepPurple)
    val pts = listOf(
        Offset(-0.45f, -0.35f), Offset(0.25f, -0.42f), Offset(-0.12f, -0.05f),
        Offset(0.45f, 0.08f), Offset(-0.38f, 0.35f), Offset(0.18f, 0.38f)
    )
    pts.forEachIndexed { idx, p ->
        drawLine(
            color = colors[idx % colors.size],
            start = Offset(cx + p.x * r - r * 0.14f, cy + p.y * r - r * 0.08f),
            end = Offset(cx + p.x * r + r * 0.14f, cy + p.y * r + r * 0.08f),
            strokeWidth = r * 0.14f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawCaramelSwirlArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.54f
    val r = size.minDimension * 0.34f
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFBBF24), Color(0xFFB45309))), radius = r * 0.76f, center = Offset(cx, cy))
    drawCircle(Color(0xFFFEF3C7).copy(alpha = 0.65f), radius = r * 0.36f, center = Offset(cx - r * 0.16f, cy - r * 0.18f))
}

private fun DrawScope.drawCherryArt() {
    val cx = size.width * 0.5f
    val cy = size.height * 0.58f
    val r = size.minDimension * 0.34f
    drawLine(FreshGreen, Offset(cx, cy - r * 0.15f), Offset(cx + r * 0.32f, cy - r * 0.86f), strokeWidth = r * 0.12f, cap = StrokeCap.Round)
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFF8A80), Color(0xFFDC2626))), radius = r * 0.56f, center = Offset(cx, cy + r * 0.12f))
    drawCircle(CardWhite.copy(alpha = 0.55f), radius = r * 0.14f, center = Offset(cx - r * 0.18f, cy - r * 0.04f))
}


