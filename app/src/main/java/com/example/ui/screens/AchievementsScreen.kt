package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.LetterProgressEntity
import com.example.data.model.ArabicCurriculum
import com.example.engine.MasteryCalculator
import com.example.game.EducationalGameEngine
import com.example.game.GameCustomizationState
import com.example.story.ArabicStoryCatalog
import com.example.story.StoryProgressState
import com.example.ui.components.CircularIconButton3D
import com.example.ui.components.HuroofiCartoonIllustration
import com.example.ui.components.HuroofiGlossyStarRow
import com.example.ui.components.HuroofiProgressBar
import com.example.ui.components.HuroofiRewardChestGraphic
import com.example.ui.components.HuroofiStarCounter
import com.example.ui.components.HuroofiWoodHeaderBanner
import com.example.ui.components.ModularRobotCanvas
import com.example.ui.theme.AmberDark
import com.example.ui.theme.ButtonGoldTop
import com.example.ui.theme.ButtonPurpleBottom
import com.example.ui.theme.ButtonPurpleShadow
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CreamCardBottom
import com.example.ui.theme.CreamCardTop
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.GoldBevelLight
import com.example.ui.theme.GoldBevelMid
import com.example.ui.theme.GoldenYellow
import com.example.ui.theme.MintLight
import com.example.ui.theme.TextDark

@Composable
fun AchievementsScreen(
    stars: Int,
    onNavigateBack: () -> Unit,
    lettersProgress: List<LetterProgressEntity> = emptyList(),
    gameCustomization: GameCustomizationState = GameCustomizationState(),
    storyProgress: StoryProgressState = StoryProgressState(),
    modifier: Modifier = Modifier
) {
    val achievements = ArabicCurriculum.achievements
    val unlockedCount = achievements.count { stars >= it.requiredStars }
    val progressRatio = if (achievements.isEmpty()) 0f else unlockedCount.toFloat() / achievements.size.toFloat()
    val masteredLettersCount = lettersProgress.count { it.masteryPercent >= MasteryCalculator.MASTERY_THRESHOLD }
    val unlockedGameCosmetics = EducationalGameEngine.unlockedCosmeticsFor(stars, masteredLettersCount)

    val screen = LocalConfiguration.current
    val widePalace = screen.screenWidthDp >= 600 || screen.screenWidthDp > screen.screenHeightDp
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(
                if (widePalace) R.drawable.reward_palace_bg_tablet else R.drawable.reward_palace_bg_phone
            ),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                CircularIconButton3D(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    onClick = onNavigateBack,
                    size = 48.dp,
                    backgroundColor = ButtonPurpleBottom,
                    shadowColor = ButtonPurpleShadow,
                    contentDescription = "رُجُوعٌ",
                    testTag = "achievements_back"
                )

                HuroofiWoodHeaderBanner(
                    title = "قَصْرُ الْإِنْجَازَاتِ",
                    leadingIcon = Icons.Default.EmojiEvents,
                    fontSize = 15
                )

                HuroofiStarCounter(stars = stars)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Trophy & Treasure Hero Banner (06_Rewards_sheet.jpg aesthetic)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(10.dp, RoundedCornerShape(30.dp))
                    .clip(RoundedCornerShape(30.dp))
                    .border(2.5.dp, GoldBevelMid, RoundedCornerShape(30.dp)),
                shape = RoundedCornerShape(30.dp),
                color = CreamCardTop
            ) {
                Row(
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(
                                listOf(CreamCardTop, CreamCardBottom, GoldBevelLight.copy(alpha = 0.24f))
                            )
                        )
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(contentAlignment = Alignment.BottomCenter) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Image(
                                painter = painterResource(R.drawable.reward_hero_trophy_cutout),
                                contentDescription = "كَأْسُ الْإِنْجَازَاتِ",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(108.dp)
                            )
                            Image(
                                painter = painterResource(R.drawable.reward_pedestal),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .width(108.dp)
                                    .height(36.dp)
                            )
                        }
                        HuroofiRewardChestGraphic(
                            isOpen = unlockedCount > 0,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(54.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        HuroofiGlossyStarRow(
                            earnedCount = when {
                                unlockedCount >= 3 -> 3
                                unlockedCount >= 1 -> 2
                                stars > 0 -> 1
                                else -> 0
                            },
                            totalCount = 3,
                            starSize = 22.dp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "بَطَلُ حُرُوفِي!",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepPurple
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "لَدَيْكَ الْآنَ $stars نَجْمَةً ذَهَبِيَّةً!",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkGreen
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "فَتَحْتَ $unlockedCount مِنْ أَصْلِ ${achievements.size} وِسَامٍ",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextDark
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        HuroofiProgressBar(
                            progress = progressRatio,
                            fillColor = ButtonGoldTop,
                            trackColor = MintLight,
                            height = 10.dp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.MilitaryTech,
                    contentDescription = null,
                    tint = AmberDark,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "قَائِمَةُ الْأَوْسِمَةِ وَالشَّهَادَاتِ:",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepBlue
                )
            }

            val nextAchievement = achievements.firstOrNull { stars < it.requiredStars }
            if (nextAchievement != null) {
                Text(
                    text = "الْإِنْجَازُ التَّالِي: ${nextAchievement.title} — $stars / ${nextAchievement.requiredStars} نَجْمَةً",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepBlue,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            achievements.forEach { ach ->
                val isUnlocked = stars >= ach.requiredStars
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    shape = RoundedCornerShape(22.dp),
                    color = if (isUnlocked) CreamCardTop else CardWhite.copy(alpha = 0.80f),
                    shadowElevation = if (isUnlocked) 5.dp else 2.dp,
                    border = BorderStroke(
                        width = if (isUnlocked) 2.dp else 1.dp,
                        color = if (isUnlocked) GoldBevelMid else Color(0xFFCBD5E1)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(achievementRewardArt(ach.id)),
                            contentDescription = ach.title,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(72.dp),
                            alpha = if (isUnlocked) 1f else 0.38f
                        )

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ach.title,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isUnlocked) DeepBlue else Color(0xFF64748B)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = ach.description,
                                fontSize = 12.sp,
                                color = TextDark.copy(alpha = 0.85f)
                            )
                        }

                        if (isUnlocked) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "وِسَامٌ مَفْتُوحٌ",
                                tint = FreshGreen,
                                modifier = Modifier.size(28.dp)
                            )
                        } else {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFF1F5F9)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "مُقْفَلٌ",
                                        tint = Color(0xFF64748B),
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${ach.requiredStars}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF475569)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = GoldenYellow,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = DeepPurple,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "مُكَافَآتُ الْأَلْعَابِ الْمَفْتُوحَةُ (${unlockedGameCosmetics.size}):",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepBlue
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            unlockedGameCosmetics.forEach { cosmetic ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .testTag("unlocked_cosmetic_${cosmetic.id}"),
                    shape = RoundedCornerShape(18.dp),
                    color = CardWhite,
                    shadowElevation = 3.dp,
                    border = BorderStroke(1.5.dp, FreshGreen.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${cosmetic.category}: ${cosmetic.titleArabic}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepBlue
                            )
                            Text(
                                text = cosmetic.subtitleArabic,
                                fontSize = 11.sp,
                                color = DarkGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "مَفْتُوحٌ",
                            tint = FreshGreen,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = FreshGreen,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "عَوَالِمُكَ وَإِبْدَاعَاتُكَ:",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepBlue
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // City Builder Collectibles Summary
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .testTag("achievements_city_summary"),
                shape = RoundedCornerShape(18.dp),
                color = CardWhite,
                shadowElevation = 3.dp,
                border = BorderStroke(1.5.dp, FreshGreen.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HuroofiCartoonIllustration(
                        key = "city",
                        contentDescription = "بِنَاءُ الْمَدِينَةِ",
                        modifier = Modifier.size(46.dp),
                        preferPhoto = false
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "مَدِينَتُكَ الصَّغِيرَةُ",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepBlue
                        )
                        Text(
                            text = "الْمَبَانِي: ${gameCustomization.cityState.placedItems.size} / 12 • الْمَنَاطِقُ: ${gameCustomization.cityState.unlockedZoneIds.size} / 4 • رُمُوزُ الْبِنَاءِ: ${gameCustomization.cityState.buildTokensEarned}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DarkGreen
                        )
                    }
                }
            }

            // Ice Cream Shop Collectibles Summary
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .testTag("achievements_ice_cream_summary"),
                shape = RoundedCornerShape(18.dp),
                color = CardWhite,
                shadowElevation = 3.dp,
                border = BorderStroke(1.5.dp, Color(0xFFEC4899).copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HuroofiCartoonIllustration(
                        key = "ice_cream",
                        contentDescription = "مَتْجَرُ الْآيْس كْرِيمِ",
                        modifier = Modifier.size(46.dp),
                        preferPhoto = false
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "مَتْجَرُ الْآيْس كْرِيمِ",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepBlue
                        )
                        Text(
                            text = "الطَّلَبَاتُ الْمُقَدَّمَةُ: ${gameCustomization.iceCreamOrdersServed} • الدِّيكُورُ: ${gameCustomization.selectedIceCreamShopTheme.arabicName}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF9D174D)
                        )
                    }
                }
            }

            // Saved Robot Gallery Collectibles
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .testTag("achievements_robot_gallery_summary"),
                shape = RoundedCornerShape(18.dp),
                color = CardWhite,
                shadowElevation = 3.dp,
                border = BorderStroke(1.5.dp, DeepPurple.copy(alpha = 0.55f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HuroofiCartoonIllustration(
                            key = "robot_lab",
                            contentDescription = "مَعْرِضُ الرُّوبُوتَاتِ",
                            modifier = Modifier.size(44.dp),
                            preferPhoto = false
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "مَعْرِضُ الرُّوبُوتَاتِ (${gameCustomization.savedRobots.size})",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepBlue
                            )
                            Text(
                                text = "الرُّوبُوتُ النَّشِطُ: ${gameCustomization.activeRobotSpec.nameArabic}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DeepPurple
                            )
                        }
                    }
                    if (gameCustomization.savedRobots.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        gameCustomization.savedRobots.forEach { robot ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .testTag("achievements_saved_robot_${robot.robotId}"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ModularRobotCanvas(
                                    spec = robot,
                                    danceMove = robot.favoriteAction,
                                    dancePhase = 0.25f,
                                    modifier = Modifier.size(44.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(robot.nameArabic, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = DeepBlue)
                                    Text("${robot.headStyle.arabicName} • ${robot.colorPalette.arabicName}", fontSize = 11.sp, color = TextDark)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Story Library Badges & Treehouse Decor Summary
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.MilitaryTech,
                    contentDescription = null,
                    tint = DeepPurple,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "أَوْسِمَةُ مَكْتَبَةِ الْقِصَصِ (${storyProgress.unlockedBadgeIds.size} / ${ArabicStoryCatalog.storyBadges.size}):",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepBlue
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            ArabicStoryCatalog.storyBadges.forEach { badge ->
                val isBadgeUnlocked = badge.id in storyProgress.unlockedBadgeIds
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .testTag("story_badge_${badge.id}"),
                    shape = RoundedCornerShape(18.dp),
                    color = if (isBadgeUnlocked) CreamCardTop else CardWhite.copy(alpha = 0.78f),
                    shadowElevation = if (isBadgeUnlocked) 4.dp else 1.dp,
                    border = BorderStroke(
                        width = if (isBadgeUnlocked) 1.5.dp else 1.dp,
                        color = if (isBadgeUnlocked) GoldBevelMid else Color(0xFFCBD5E1)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(storyBadgeRewardArt(badge.id)),
                            contentDescription = badge.titleAr,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(64.dp),
                            alpha = if (isBadgeUnlocked) 1f else 0.38f
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = badge.titleAr,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isBadgeUnlocked) DeepBlue else Color(0xFF64748B)
                            )
                            Text(
                                text = badge.descriptionAr,
                                fontSize = 11.sp,
                                color = TextDark.copy(alpha = 0.85f)
                            )
                        }
                        Icon(
                            imageVector = if (isBadgeUnlocked) Icons.Default.CheckCircle else Icons.Default.Lock,
                            contentDescription = if (isBadgeUnlocked) "وِسَامٌ مَفْتُوحٌ" else "مُقْفَلٌ",
                            tint = if (isBadgeUnlocked) FreshGreen else Color(0xFF94A3B8),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .testTag("achievements_story_decor_summary"),
                shape = RoundedCornerShape(18.dp),
                color = CardWhite,
                shadowElevation = 3.dp,
                border = BorderStroke(1.5.dp, FreshGreen.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(R.drawable.reward_decor_book_stack),
                        contentDescription = "دِيكُورَاتُ مَكْتَبَةِ الشَّجَرَةِ",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "مَكْتَبَةُ الشَّجَرَةِ السِّحْرِيَّةُ",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepBlue
                        )
                        Text(
                            text = "الْقِصَصُ الْمُكْتَمِلَةُ: ${storyProgress.completedStoryIds.size} / ${ArabicStoryCatalog.allStories.size} • دِيكُورَاتُ الشَّجَرَةِ: ${storyProgress.unlockedDecorIds.size} / ${ArabicStoryCatalog.libraryDecorItems.size}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DarkGreen
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Spacer(modifier = Modifier.navigationBarsPadding())
        }
    }
}

private fun achievementRewardArt(id: String): Int = when (id) {
    "ach_first_letter" -> R.drawable.reward_ach_first_letter
    "ach_five_letters" -> R.drawable.reward_ach_five_letters
    "ach_tracing_pro" -> R.drawable.reward_ach_tracing_pro
    "ach_game_champion" -> R.drawable.reward_ach_game_champion
    "ach_balloon_master" -> R.drawable.reward_ach_balloon_master
    "ach_reading_star" -> R.drawable.reward_ach_reading_star
    "ach_super_huroofi" -> R.drawable.reward_ach_super_huroofi
    else -> R.drawable.reward_ach_first_letter
}

private fun storyBadgeRewardArt(id: String): Int = when (id) {
    "story_badge_small_reader" -> R.drawable.reward_story_badge_small_reader
    "story_badge_adventurer" -> R.drawable.reward_story_badge_adventurer
    "story_badge_hero" -> R.drawable.reward_story_badge_hero
    "story_badge_comprehension_star" -> R.drawable.reward_story_badge_comprehension_star
    "story_badge_master_collector" -> R.drawable.reward_story_badge_master_collector
    else -> R.drawable.reward_story_badge_small_reader
}
