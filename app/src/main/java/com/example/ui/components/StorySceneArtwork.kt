package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.story.ArabicStoryCatalog
import com.example.story.StoryBackdropKind
import com.example.story.StoryBookSpec
import com.example.story.StoryInteractivePropKind
import com.example.story.StoryLevel
import com.example.story.StoryPageSpec
import com.example.ui.theme.AmberDark
import com.example.ui.theme.ButtonGoldShadow
import com.example.ui.theme.ButtonGoldTop
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CheerfulRed
import com.example.ui.theme.CreamCardTop
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.GoldBevelLight
import com.example.ui.theme.GoldBevelMid
import com.example.ui.theme.GoldenYellow
import com.example.ui.theme.LocalReduceMotion
import com.example.ui.theme.MintLight
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark

fun storyBackdropDrawableRes(backdrop: StoryBackdropKind): Int = when (backdrop) {
    StoryBackdropKind.FOREST_MEADOW -> R.drawable.img_story_forest_meadow
    StoryBackdropKind.COZY_HOME -> R.drawable.img_story_cozy_home
    StoryBackdropKind.LION_FOREST -> R.drawable.img_story_lion_mouse
    StoryBackdropKind.DUCK_LAKE -> R.drawable.img_story_duck_lake
    StoryBackdropKind.ANIMAL_RESCUE_WOODS -> R.drawable.img_animal_rescue_bg
    StoryBackdropKind.SEA_LAKE -> R.drawable.img_letter_fishing_bg
    StoryBackdropKind.NIGHT_SKY_SPACE -> R.drawable.img_space_adventure_bg
    StoryBackdropKind.CITY_STREET -> R.drawable.img_city_builder_bg
    StoryBackdropKind.MARKET_SHOP -> R.drawable.img_supermarket_bg
    StoryBackdropKind.ICE_CREAM_PARLOR -> R.drawable.img_ice_cream_shop_bg
    StoryBackdropKind.ROBOT_WORKSHOP -> R.drawable.img_robot_lab_bg
    StoryBackdropKind.ADVENTURE_ISLAND -> R.drawable.img_letter_adventure_bg
}

@Composable
fun StoryVisualKeyIcon(
    visualKey: String,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    val norm = visualKey.trim()
    when (norm) {
        "zaid" -> AsyncImage(
            model = ImageRequest.Builder(LocalContext.current).data(R.drawable.img_zaid_portrait).crossfade(true).build(),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.clip(CircleShape)
        )
        "sara" -> AsyncImage(
            model = ImageRequest.Builder(LocalContext.current).data(R.drawable.img_sara_portrait).crossfade(true).build(),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.clip(CircleShape)
        )
        "robo" -> AsyncImage(
            model = ImageRequest.Builder(LocalContext.current).data(R.drawable.img_robo_portrait).crossfade(true).build(),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.clip(CircleShape)
        )
        "night" -> HuroofiCartoonIllustration(
            key = "قَمَرٌ",
            contentDescription = contentDescription,
            modifier = modifier,
            preferPhoto = false
        )
        else -> HuroofiCartoonIllustration(
            key = norm,
            contentDescription = contentDescription,
            modifier = modifier,
            preferPhoto = true
        )
    }
}

/**
 * Interactive 2.5D layered scene stage for story pages.
 * All playful scene interactions are strictly for engagement & discovery —
 * they never award stars or mastery.
 */
@Composable
fun StoryPageSceneStage(
    page: StoryPageSpec,
    storyTitle: String,
    interactiveTriggered: Boolean,
    onInteractiveTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    val scene = page.sceneSpec
    val animSpec = tween<Float>(durationMillis = if (reduceMotion) 0 else 420, easing = FastOutSlowInEasing)
    val dpSpec = tween<androidx.compose.ui.unit.Dp>(durationMillis = if (reduceMotion) 0 else 420, easing = FastOutSlowInEasing)

    val propOffsetX by animateDpAsState(
        targetValue = if (interactiveTriggered) 34.dp else 0.dp,
        animationSpec = dpSpec,
        label = "story_prop_x"
    )
    val propOffsetY by animateDpAsState(
        targetValue = when {
            !interactiveTriggered -> 0.dp
            scene.interactiveProp == StoryInteractivePropKind.BIRD_FLAP ||
                scene.interactiveProp == StoryInteractivePropKind.BUTTERFLY_FLIGHT -> (-20).dp
            else -> (-4).dp
        },
        animationSpec = dpSpec,
        label = "story_prop_y"
    )
    val propScale by animateFloatAsState(
        targetValue = if (interactiveTriggered) 1.15f else 1.0f,
        animationSpec = animSpec,
        label = "story_prop_scale"
    )
    val propRotation by animateFloatAsState(
        targetValue = if (interactiveTriggered && scene.interactiveProp == StoryInteractivePropKind.OPEN_DOOR) -18f else 0f,
        animationSpec = animSpec,
        label = "story_prop_rot"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(216.dp)
                .shadow(8.dp, RoundedCornerShape(24.dp))
                .clip(RoundedCornerShape(24.dp))
                .border(
                    width = 3.dp,
                    color = if (scene.isNightScene) Color(0xFF818CF8) else GoldBevelMid,
                    shape = RoundedCornerShape(24.dp)
                )
                .clickable(role = Role.Button, onClick = onInteractiveTap)
                .testTag("story_scene_canvas")
        ) {
            // Layer 1: Backdrop illustration
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(storyBackdropDrawableRes(scene.backdrop))
                    .crossfade(!reduceMotion)
                    .build(),
                contentDescription = storyTitle,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Layer 2: Soft lighting tint & ground depth
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = if (scene.isNightScene) {
                                listOf(Color(0x550F172A), Color(0x221E1B4B), Color(0xAA0F172A))
                            } else {
                                listOf(Color.Transparent, Color.Transparent, Color(0x88FFFFFF))
                            }
                        )
                    )
            )

            // Night glowing stars overlay
            if (scene.isNightScene) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val positions = listOf(
                        Offset(size.width * 0.14f, size.height * 0.18f),
                        Offset(size.width * 0.36f, size.height * 0.12f),
                        Offset(size.width * 0.72f, size.height * 0.16f),
                        Offset(size.width * 0.88f, size.height * 0.25f)
                    )
                    positions.forEach { pt ->
                        drawCircle(
                            color = GoldenYellow.copy(alpha = if (interactiveTriggered) 1f else 0.7f),
                            radius = if (interactiveTriggered) 6f else 4f,
                            center = pt
                        )
                    }
                }
            }

            // Layer 3: Characters stage row (foreground)
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 14.dp, bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                scene.characters.take(3).forEach { charKey ->
                    Surface(
                        shape = CircleShape,
                        color = CardWhite.copy(alpha = 0.94f),
                        shadowElevation = 6.dp,
                        border = BorderStroke(2.dp, CardWhite),
                        modifier = Modifier.size(62.dp)
                    ) {
                        StoryVisualKeyIcon(
                            visualKey = charKey,
                            contentDescription = charKey,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp)
                        )
                    }
                }
            }

            // Layer 4: Interactive Animated Prop / Robo Focus Letter
            val interactiveKey = when (scene.interactiveProp) {
                StoryInteractivePropKind.BIRD_FLAP -> "عُصْفُورٌ"
                StoryInteractivePropKind.DUCK_SWIM -> "بَطَّةٌ"
                StoryInteractivePropKind.BUTTERFLY_FLIGHT -> "فَرَاشَةٌ"
                StoryInteractivePropKind.OPEN_DOOR -> "بَيْتٌ"
                StoryInteractivePropKind.ROBO_FIND_LETTER -> "robo"
                StoryInteractivePropKind.MOVABLE_PROP -> scene.propKeys.firstOrNull() ?: "كِتَابٌ"
            }

            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 26.dp)
                    .offset(x = propOffsetX, y = propOffsetY)
                    .scale(propScale)
                    .rotate(propRotation),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (interactiveTriggered) ButtonGoldTop.copy(alpha = 0.95f) else CardWhite.copy(alpha = 0.92f),
                    shadowElevation = 8.dp,
                    border = BorderStroke(2.5.dp, if (interactiveTriggered) DeepPurple else ButtonGoldTop),
                    modifier = Modifier.size(72.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        StoryVisualKeyIcon(
                            visualKey = interactiveKey,
                            contentDescription = scene.interactiveLabelAr,
                            modifier = Modifier
                                .size(54.dp)
                                .padding(4.dp)
                        )
                    }
                }

                if (scene.focusLetterChar != null && (interactiveTriggered || scene.interactiveProp == StoryInteractivePropKind.ROBO_FIND_LETTER)) {
                    Surface(
                        shape = CircleShape,
                        color = DeepPurple,
                        border = BorderStroke(2.dp, CardWhite),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset(x = (-10).dp, y = (-8).dp)
                            .size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = scene.focusLetterChar,
                                color = CardWhite,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }

            // Secondary scene props top-right pill
            if (scene.propKeys.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    scene.propKeys.take(2).forEach { prop ->
                        Surface(
                            shape = CircleShape,
                            color = CardWhite.copy(alpha = 0.88f),
                            shadowElevation = 3.dp,
                            modifier = Modifier.size(38.dp)
                        ) {
                            StoryVisualKeyIcon(
                                visualKey = prop,
                                contentDescription = prop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(4.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Dedicated accessible interactive discovery bar (>= 48dp touch target)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable(role = Role.Button, onClick = onInteractiveTap)
                .testTag("story_scene_interact"),
            shape = RoundedCornerShape(16.dp),
            color = if (interactiveTriggered) MintLight else Color(0xFFFFFBEB),
            border = BorderStroke(1.5.dp, if (interactiveTriggered) FreshGreen else ButtonGoldTop)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.TouchApp,
                    contentDescription = null,
                    tint = if (interactiveTriggered) DarkGreen else AmberDark,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (interactiveTriggered && page.soundDescriptionAr.isNotBlank()) {
                        "${scene.interactiveLabelAr} • ${page.soundDescriptionAr}"
                    } else {
                        scene.interactiveLabelAr
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (interactiveTriggered) DarkGreen else TextDark
                )
            }
        }
    }
}

/**
 * 3D cartoon-style storybook card for the Treehouse Library shelves.
 */
@Composable
fun StoryBookCover3DCard(
    story: StoryBookSpec,
    isCompleted: Boolean,
    isIndependentMastered: Boolean,
    isFavorite: Boolean,
    lastPageIndex: Int?,
    isRecommended: Boolean,
    onOpenStory: () -> Unit,
    onPlayTitleAudio: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(story.themeColorHex)
    val levelLabel = when (story.level) {
        StoryLevel.LEVEL_1 -> "مُسْتَوَى ١"
        StoryLevel.LEVEL_2 -> "مُسْتَوَى ٢"
        StoryLevel.LEVEL_3 -> "مُسْتَوَى ٣"
    }

    Box(
        modifier = modifier
            .shadow(8.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(accent.copy(alpha = 0.25f))
    ) {
        // 3D spine shadow on left edge
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onOpenStory)
                .testTag("story_card_${story.id}"),
            shape = RoundedCornerShape(24.dp),
            color = CreamCardTop,
            border = BorderStroke(
                width = if (isRecommended) 3.dp else 2.dp,
                color = if (isRecommended) GoldBevelMid else accent.copy(alpha = 0.6f)
            )
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                // Book Spine Ribbon
                Box(
                    modifier = Modifier
                        .width(14.dp)
                        .height(235.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(accent, accent.copy(alpha = 0.72f))
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(12.dp)
                ) {
                    // Top Cover Artwork Box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(104.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.5.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                    ) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(storyBackdropDrawableRes(story.coverBackdrop))
                                .crossfade(true)
                                .build(),
                            contentDescription = story.titleAr,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0x330F172A))
                        )

                        // Center Cover Medallion
                        Surface(
                            shape = CircleShape,
                            color = CardWhite.copy(alpha = 0.94f),
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(58.dp)
                        ) {
                            StoryVisualKeyIcon(
                                visualKey = story.coverBadgeKey,
                                contentDescription = story.titleAr,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(6.dp)
                            )
                        }

                        // Level & Page count pill
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = accent,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(6.dp)
                        ) {
                            Text(
                                text = "$levelLabel • ${story.pages.size} صَفَحَاتٍ",
                                color = CardWhite,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }

                        if (isCompleted) {
                            Surface(
                                shape = CircleShape,
                                color = FreshGreen,
                                border = BorderStroke(1.5.dp, CardWhite),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .size(28.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "قِصَّةٌ مُكْتَمِلَةٌ",
                                        tint = CardWhite,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = story.titleAr,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepBlue,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = story.shortDescriptionAr,
                        fontSize = 11.sp,
                        color = TextDark.copy(alpha = 0.78f),
                        maxLines = 2,
                        minLines = 2,
                        lineHeight = 15.sp,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Action row: Audio title button (48dp), Favorite button (48dp), Read status pill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(ButtonGoldTop.copy(alpha = 0.25f))
                                    .border(1.dp, ButtonGoldShadow, CircleShape)
                                    .clickable(role = Role.Button, onClick = onPlayTitleAudio)
                                    .testTag("story_title_audio_${story.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VolumeUp,
                                    contentDescription = "سَمَاعُ عُنْوَانِ الْقِصَّةِ",
                                    tint = TextDark,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(if (isFavorite) CheerfulRed.copy(alpha = 0.14f) else SkyBlueLight.copy(alpha = 0.3f))
                                    .clickable(role = Role.Button, onClick = onToggleFavorite)
                                    .testTag("story_favorite_${story.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = if (isFavorite) "فِي الْمُفَضَّلَةِ" else "أَضِفْ لِلْمُفَضَّلَةِ",
                                    tint = if (isFavorite) CheerfulRed else DeepBlue,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                isIndependentMastered -> MintLight
                                isCompleted -> Color(0xFFDCFCE7)
                                lastPageIndex != null && lastPageIndex > 0 -> Color(0xFFFEF3C7)
                                else -> accent.copy(alpha = 0.14f)
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = if (isCompleted) DarkGreen else DeepPurple,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = when {
                                        isIndependentMastered -> "قِرَاءَةٌ مُتْقَنَةٌ"
                                        isCompleted -> "مُكْتَمِلَةٌ"
                                        lastPageIndex != null && lastPageIndex > 0 -> "ص ${lastPageIndex + 1}/${story.pages.size}"
                                        else -> "اقْرَأْ"
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isCompleted) DarkGreen else DeepPurple
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MagicalTreehouseLibraryBanner(
    unlockedDecorIds: Set<String>,
    completedCount: Int,
    totalCount: Int,
    modifier: Modifier = Modifier
) {
    val unlockedDecor = ArabicStoryCatalog.libraryDecorItems.filter { it.id in unlockedDecorIds }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(28.dp))
            .border(3.dp, GoldBevelMid, RoundedCornerShape(28.dp)),
        shape = RoundedCornerShape(28.dp),
        color = CreamCardTop
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(R.drawable.img_story_library_treehouse)
                        .crossfade(true)
                        .build(),
                    contentDescription = "مَكْتَبَةُ الْقِصَصِ السِّحْرِيَّةُ",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0x22000000), Color.Transparent, Color(0xBB1E1B4B))
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                ) {
                    Text(
                        text = "مَكْتَبَةُ الشَّجَرَةِ السِّحْرِيَّةُ",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CardWhite
                    )
                    Text(
                        text = "أَكْمَلْتَ $completedCount مِنْ $totalCount قِصَّةً مُصَوَّرَةً",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = ButtonGoldTop
                    )
                }
            }

            // Library Treehouse Decorative Collectibles Shelf
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFFFBEB))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = AmberDark,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (unlockedDecor.isEmpty()) {
                            "أَكْمِلْ قِصَّتَكَ الْأُولَى لِتُضِيءَ فَانُوسَ الْمَكْتَبَةِ!"
                        } else {
                            "زِينَةُ مَكْتَبَتِكَ (${unlockedDecor.size} / ${ArabicStoryCatalog.libraryDecorItems.size}):"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextDark
                    )
                }

                if (unlockedDecor.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        unlockedDecor.forEach { decor ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = CardWhite,
                                border = BorderStroke(1.dp, ButtonGoldTop)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    StoryVisualKeyIcon(
                                        visualKey = decor.visualKey,
                                        contentDescription = decor.titleAr,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Text(
                                        text = decor.titleAr,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepBlue
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
