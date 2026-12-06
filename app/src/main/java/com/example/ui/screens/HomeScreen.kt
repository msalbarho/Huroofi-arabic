package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioCatalog
import com.example.data.local.KidProfileEntity
import com.example.data.local.LetterProgressEntity
import com.example.data.model.CharacterCompanion
import com.example.engine.RecommendedNextAction
import com.example.profile.AvatarAccessoryStyle
import com.example.profile.AvatarColorTheme
import com.example.profile.AvatarOutfitStyle
import com.example.ui.components.ButtonStyle3D
import com.example.ui.components.CircularIconButton3D
import com.example.ui.components.Huroofi3DButton
import com.example.ui.components.HuroofiAnimatedBackground
import com.example.ui.components.HuroofiBackgroundVariant
import com.example.ui.components.HuroofiMascot
import com.example.localization.ParentSupportedLanguage
import com.example.profile.PinVerificationResult
import com.example.ui.components.HuroofiWoodHeaderBanner
import com.example.ui.components.HuroofiWorldPortal
import com.example.ui.components.MascotMood
import com.example.ui.components.ParentalGateDialog
import com.example.ui.components.TopHuroofiBar
import com.example.ui.components.WorldLandmarkKind
import com.example.ui.theme.ButtonBlueBottom
import com.example.ui.theme.ButtonGoldShadow
import com.example.ui.theme.ButtonGoldTop
import com.example.ui.theme.ButtonOrangeBottom
import com.example.ui.theme.ButtonPinkBottom
import com.example.ui.theme.ButtonPurpleBottom
import com.example.ui.theme.ButtonPurpleTop
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.ForestCanopyGreen
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.GoldenYellow
import com.example.ui.theme.LocalAnimationsActive
import com.example.ui.theme.MeadowDeep
import com.example.ui.theme.MeadowHighlight
import com.example.ui.theme.MeadowMid
import com.example.ui.theme.RiverDeep
import com.example.ui.theme.RiverFoam
import com.example.ui.theme.RiverTop
import com.example.ui.theme.SandyPathEdge
import com.example.ui.theme.SandyPathTop
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark
import com.example.ui.theme.VibrantPink
import com.example.ui.theme.WarmOrange
import com.example.ui.theme.WoodPlaqueBottom
import com.example.ui.theme.WoodPlaqueRim
import com.example.ui.theme.WoodPlaqueShadow
import kotlin.math.sin

private data class AdventurePortalSpec(
    val kind: WorldLandmarkKind,
    val title: String,
    val subtitle: String,
    val accentColor: Color,
    val testTag: String,
    val destinationKey: String,
    val masteryLabel: String? = null,
    val onClick: () -> Unit
)

@Composable
fun HomeScreen(
    profile: KidProfileEntity?,
    lettersProgress: List<LetterProgressEntity>,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onContinueAdventure: () -> Unit,
    onOpenLetterLearning: (letterIndex: Int) -> Unit,
    onOpenLetterTracing: (letterIndex: Int) -> Unit,
    onOpenHarakat: () -> Unit,
    onOpenWordsForest: () -> Unit,
    onOpenGames: () -> Unit,
    onOpenStories: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenParents: () -> Unit,
    onSpeak: (String) -> Unit,
    onOpenPronunciation: (letterIndex: Int) -> Unit = {},
    onOpenPhoneticQuiz: (letterIndex: Int) -> Unit = {},
    onPlayClip: (String, String?) -> Unit = { _, _ -> },
    onStopAudio: () -> Unit = {},
    recommendedAction: RecommendedNextAction? = null,
    onOpenReadingCastle: () -> Unit = {},
    readingProgressLabel: String? = null,
    storiesProgressLabel: String? = null,
    profilesCount: Int = 1,
    onOpenProfileSwitcher: () -> Unit = {},
    isParentPinEnabled: Boolean = false,
    onVerifyParentPin: (suspend (String) -> Boolean)? = null,
    onVerifyPinDetailed: (suspend (String) -> PinVerificationResult)? = null,
    parentLanguage: ParentSupportedLanguage? = null,
    modifier: Modifier = Modifier
) {
    var showParentalGate by remember { mutableStateOf(false) }
    var playedHomeIntro by rememberSaveable("home_intro_spoken") { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (!playedHomeIntro) {
            playedHomeIntro = true
            onPlayClip("instruction_home", AudioCatalog.getClip("instruction_home")?.arabicScriptWithTashkeel)
        }
    }

    DisposableEffect(Unit) {
        onDispose { onStopAudio() }
    }

    val companion = CharacterCompanion.values().find { it.id == profile?.companionId } ?: CharacterCompanion.BOY
    val stars = profile?.stars ?: 0
    val kidName = profile?.name ?: "بَطَلِي"
    val nextLetterIdx = (recommendedAction?.letterIndex ?: profile?.lastLetterIndex ?: 0).coerceIn(0, 27)

    val masteredCount = remember(lettersProgress) {
        lettersProgress.count { it.masteryPercent >= 80 }
    }
    val overallProgress = remember(lettersProgress) {
        if (lettersProgress.isEmpty()) null
        else (lettersProgress.sumOf { it.masteryPercent } / (28f * 100f)).coerceIn(0f, 1f)
    }

    if (showParentalGate) {
        ParentalGateDialog(
            onDismiss = { showParentalGate = false },
            onSuccess = {
                showParentalGate = false
                onOpenParents()
            },
            isPinEnabled = isParentPinEnabled,
            onVerifyPin = onVerifyParentPin,
            onVerifyPinDetailed = onVerifyPinDetailed,
            parentLanguage = parentLanguage
        )
    }

    val portals = remember(
        masteredCount,
        stars,
        nextLetterIdx,
        onOpenLetterLearning,
        onOpenPronunciation,
        onOpenPhoneticQuiz,
        onOpenLetterTracing,
        onOpenHarakat,
        onOpenWordsForest,
        onOpenGames,
        onOpenStories,
        onOpenReadingCastle,
        readingProgressLabel,
        storiesProgressLabel,
        onOpenAchievements
    ) {
        listOf(
            AdventurePortalSpec(
                kind = WorldLandmarkKind.LETTERS_ISLAND,
                title = "تَعَلُّمُ الحُرُوفِ",
                subtitle = "٢٨ حَرْفًا بِالنُّطْقِ وَالصُّوَرِ",
                accentColor = ButtonPurpleBottom,
                testTag = "world_letters",
                destinationKey = "letter_learning",
                masteryLabel = if (masteredCount > 0) "مُتْقَنٌ: $masteredCount / ٢٨" else "ابْدَأِ التَّعَلُّمَ",
                onClick = { onOpenLetterLearning(nextLetterIdx) }
            ),
            AdventurePortalSpec(
                kind = WorldLandmarkKind.PRONUNCIATION_STUDIO,
                title = "اسْتُودْيُو النُّطْقِ",
                subtitle = "نُطْقٌ وَاضِحٌ وَتَسْجِيلٌ مَحَلِّيٌّ",
                accentColor = ButtonBlueBottom,
                testTag = "world_pronunciation",
                destinationKey = "pronunciation_studio",
                onClick = { onOpenPronunciation(nextLetterIdx) }
            ),
            AdventurePortalSpec(
                kind = WorldLandmarkKind.PHONETIC_BELL,
                title = "التَّمْيِيزُ الصَّوْتِيُّ",
                subtitle = "اسْمَعْ وَمَيِّزْ بَيْنَ الْحُرُوفِ",
                accentColor = ButtonPurpleTop,
                testTag = "world_phonetic_quiz",
                destinationKey = "phonetic_exercises",
                onClick = { onOpenPhoneticQuiz(nextLetterIdx) }
            ),
            AdventurePortalSpec(
                kind = WorldLandmarkKind.TRACING_CITY,
                title = "تَدْرِيبُ الكِتَابَةِ",
                subtitle = "تَتَبُّعُ الْحُرُوفِ بِالْإِصْبَعِ",
                accentColor = FreshGreen,
                testTag = "world_tracing",
                destinationKey = "letter_tracing",
                onClick = { onOpenLetterTracing(nextLetterIdx) }
            ),
            AdventurePortalSpec(
                kind = WorldLandmarkKind.HARAKAT_BRIDGE,
                title = "وَادِي الحَرَكَاتِ",
                subtitle = "فَتْحَة، ضَمَّة، كَسْرَة، سُكُون",
                accentColor = ButtonOrangeBottom,
                testTag = "world_harakat",
                destinationKey = "harakat_valley",
                onClick = onOpenHarakat
            ),
            AdventurePortalSpec(
                kind = WorldLandmarkKind.WORDS_FOREST,
                title = "غَابَةُ الكَلِمَاتِ",
                subtitle = "حَيَوَانَات، فَوَاكِه، أَلْوَان",
                accentColor = ForestCanopyGreen,
                testTag = "world_words",
                destinationKey = "words_forest",
                onClick = onOpenWordsForest
            ),
            AdventurePortalSpec(
                kind = WorldLandmarkKind.READING_CASTLE,
                title = "قَلْعَةُ الْقِرَاءَةِ",
                subtitle = "حَرَكَاتٌ، مُدُودٌ، مَقَاطِعُ، جُمَلٌ، فَهْمٌ",
                accentColor = DeepPurple,
                testTag = "world_reading_castle",
                destinationKey = "reading_castle",
                masteryLabel = readingProgressLabel ?: "٦ غُرَفٍ تَفَاعُلِيَّةٍ",
                onClick = onOpenReadingCastle
            ),
            AdventurePortalSpec(
                kind = WorldLandmarkKind.GAMES_PARK,
                title = "مَدِينَةُ الأَلْعَابِ",
                subtitle = "سِبَاقٌ، بَالُونَاتٌ، قِطَارُ الْكَلِمَاتِ",
                accentColor = ButtonPinkBottom,
                testTag = "world_games",
                destinationKey = "games_hub",
                onClick = onOpenGames
            ),
            AdventurePortalSpec(
                kind = WorldLandmarkKind.STORIES_CASTLE,
                title = "مَكْتَبَةُ القِصَصِ",
                subtitle = "قِصَصٌ مُصَوَّرَةٌ وَفَهْمٌ مُبَكِّرٌ",
                accentColor = SkyBlue,
                testTag = "world_stories",
                destinationKey = "stories_castle",
                masteryLabel = storiesProgressLabel ?: "٢٠ قِصَّةً سِحْرِيَّةً",
                onClick = onOpenStories
            ),
            AdventurePortalSpec(
                kind = WorldLandmarkKind.ACHIEVEMENTS_PALACE,
                title = "قَصْرُ الإِنْجَازَاتِ",
                subtitle = "كُؤُوسٌ وَأَوْسِمَةُ الْأَبْطَالِ",
                accentColor = ButtonGoldTop,
                testTag = "world_achievements",
                destinationKey = "achievements_palace",
                masteryLabel = if (stars > 0) "$stars نَجْمَةٍ" else "اكْتَشِفِ الْأَوْسِمَةَ",
                onClick = onOpenAchievements
            )
        )
    }

    val rawRecommendedDest = recommendedAction?.destination ?: "letter_learning"
    val recommendedDest = if (rawRecommendedDest.startsWith("reading_castle")) "reading_castle" else rawRecommendedDest

    Box(modifier = modifier.fillMaxSize()) {
        HuroofiAnimatedBackground(variant = HuroofiBackgroundVariant.MEADOW_ISLAND)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 780.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TopHuroofiBar(
                    kidName = kidName,
                    stars = stars,
                    companion = companion,
                    soundEnabled = soundEnabled,
                    onToggleSound = onToggleSound,
                    onOpenParents = { showParentalGate = true },
                    overallProgress = overallProgress,
                    avatarColorId = profile?.avatarColorId,
                    outfitStyleId = profile?.outfitStyleId,
                    avatarAccessoryId = profile?.avatarAccessoryId
                )

                // Companion Welcome Card
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                        .shadow(6.dp, RoundedCornerShape(24.dp))
                        .border(2.dp, CardWhite, RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    color = CardWhite.copy(alpha = 0.96f),
                    shadowElevation = 0.dp
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HuroofiMascot(
                            companion = companion,
                            mood = MascotMood.HAPPY,
                            size = 54.dp,
                            avatarColorTheme = profile?.avatarColorId?.let { AvatarColorTheme.fromId(it) },
                            avatarOutfitStyle = profile?.outfitStyleId?.let { AvatarOutfitStyle.fromId(it) },
                            avatarAccessoryStyle = profile?.avatarAccessoryId?.let { AvatarAccessoryStyle.fromId(it) },
                            onClick = { onPlayClip(AudioCatalog.companionGreetingClipId(companion.id), companion.greeting) }
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "مَرْحَبًا بِكَ يَا $kidName!",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = DeepBlue
                            )
                            Text(
                                text = "اخْتَرْ جَزِيرَةً عَلَى الْخَرِيطَةِ لِنَلْعَبَ وَنَتَعَلَّمَ مَعًا!",
                                fontSize = 12.sp,
                                color = TextDark,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 17.sp
                            )
                            if (profilesCount > 1) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable(role = Role.Button) { onOpenProfileSwitcher() }
                                        .testTag("home_switch_profile_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = SkyBlueLight.copy(alpha = 0.7f)
                                ) {
                                    Text(
                                        text = "تَبْدِيلُ الطِّفْلِ ($profilesCount)",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = DeepBlue,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }

                        CircularIconButton3D(
                            icon = Icons.Default.VolumeUp,
                            onClick = {
                                onPlayClip(
                                    "instruction_home",
                                    AudioCatalog.getClip("instruction_home")?.arabicScriptWithTashkeel
                                )
                            },
                            size = 48.dp,
                            backgroundColor = ButtonGoldTop,
                            shadowColor = ButtonGoldShadow,
                            iconTint = TextDark,
                            contentDescription = "إِعَادَةُ التَّوْجِيهِ",
                            testTag = "home_replay_instruction"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Map Header Pill (Carved Wood Plaque + Progress Badge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    HuroofiWoodHeaderBanner(
                        title = "خَرِيطَةُ عَالَمِ حُرُوفِي",
                        leadingIcon = Icons.Default.Explore,
                        fontSize = 15
                    )

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CardWhite.copy(alpha = 0.94f),
                        shadowElevation = 4.dp,
                        modifier = Modifier.border(1.5.dp, ButtonGoldTop, RoundedCornerShape(16.dp))
                    ) {
                        Text(
                            text = if (masteredCount > 0) "مُتْقَنٌ $masteredCount/٢٨" else "١٠ عَوَالِمَ",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkGreen,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                // Multi-Layered 2.5D Interactive Adventure World Map
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .shadow(10.dp, RoundedCornerShape(30.dp))
                        .border(3.dp, CardWhite, RoundedCornerShape(30.dp)),
                    shape = RoundedCornerShape(30.dp),
                    color = MeadowHighlight.copy(alpha = 0.35f)
                ) {
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val columns = if (maxWidth >= 560.dp) 3 else 2
                        val rows = portals.chunked(columns)

                        // Layered World Map Terrain Backdrop (Sky + River + Bridges + Winding Stone Path + Butterflies)
                        AdventureWorldTerrainCanvas(
                            modifier = Modifier.matchParentSize()
                        )

                        // Interactive Portals along the winding map path
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            rows.forEachIndexed { rowIdx, rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Alternate slight vertical stagger on 2-column mobile map for winding trail feel
                                    val ordered = if (rowIdx % 2 == 1 && columns == 2) rowItems.reversed() else rowItems
                                    ordered.forEach { portal ->
                                        HuroofiWorldPortal(
                                            kind = portal.kind,
                                            title = portal.title,
                                            subtitle = portal.subtitle,
                                            accentColor = portal.accentColor,
                                            onClick = portal.onClick,
                                            testTag = portal.testTag,
                                            masteryLabel = portal.masteryLabel,
                                            isRecommended = portal.destinationKey == recommendedDest,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (ordered.size < columns) {
                                        repeat(columns - ordered.size) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Main Primary Adventure Continue CTA
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Huroofi3DButton(
                        text = "رِحْلَةٌ تَعْلِيمِيَّةٌ مُمْتِعَةٌ مِنَ الْحَرْفِ إِلَى الْقِرَاءَةِ",
                        icon = Icons.Default.PlayArrow,
                        onClick = onContinueAdventure,
                        style = ButtonStyle3D.GREEN,
                        fontSize = 15,
                        height = 66.dp,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "home_continue_adventure_button"
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Bottom Safe Environment + Parents Corner Buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(22.dp))
                            .border(2.dp, CardWhite, RoundedCornerShape(22.dp)),
                        shape = RoundedCornerShape(22.dp),
                        color = ButtonPurpleBottom
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .background(FreshGreen, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VerifiedUser,
                                    contentDescription = null,
                                    tint = CardWhite,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "تَعْلِيمٌ مَضْمُونٌ\nآمنٌ لِلْأَطْفَالِ",
                                color = CardWhite,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                lineHeight = 15.sp
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(22.dp))
                            .border(2.dp, CardWhite, RoundedCornerShape(22.dp))
                            .clickable(role = Role.Button) { showParentalGate = true }
                            .testTag("home_parents_button"),
                        shape = RoundedCornerShape(22.dp),
                        color = DeepPurple
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .background(ButtonGoldTop, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FamilyRestroom,
                                    contentDescription = null,
                                    tint = TextDark,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "مُتَابَعَةُ التَّطَوُّرِ\nمِنْ قِبَلِ الْأَهْلِ",
                                color = CardWhite,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                lineHeight = 15.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                Spacer(modifier = Modifier.navigationBarsPadding())
            }
        }
    }
}

@Composable
private fun AdventureWorldTerrainCanvas(modifier: Modifier = Modifier) {
    val animationsActive = LocalAnimationsActive.current
    val wavePhase = if (animationsActive) {
        val infinite = rememberInfiniteTransition(label = "map_terrain")
        val phase by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(3600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "river_phase"
        )
        phase
    } else {
        0.25f
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // 1. Vibrant Adventure World Sky-to-Sea Gradient
        drawRect(
            brush = Brush.verticalGradient(
                listOf(
                    SkyBlueLight.copy(alpha = 0.70f),
                    RiverTop.copy(alpha = 0.30f),
                    MeadowHighlight.copy(alpha = 0.48f),
                    MeadowMid.copy(alpha = 0.38f)
                )
            )
        )

        // 2. Soft Upper-Right Rainbow Arc matching 01_Adventure_map.jpg
        val rainbowBands = listOf(
            Color(0xFFEF4444),
            Color(0xFFF59E0B),
            Color(0xFFFACC15),
            Color(0xFF22C55E),
            Color(0xFF38BDF8)
        )
        rainbowBands.forEachIndexed { idx, col ->
            val inset = idx * 8f
            drawArc(
                color = col.copy(alpha = 0.24f),
                startAngle = 195f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(w * 0.42f + inset, -h * 0.04f + inset),
                size = Size(w * 0.68f - inset * 2f, h * 0.28f - inset * 2f),
                style = Stroke(width = 7f, cap = StrokeCap.Round)
            )
        }

        // 3. Distant Snow-Capped Mountain Peaks along Upper Horizon
        fun drawPeak(cx: Float, baseY: Float, peakW: Float, peakH: Float) {
            val mountain = Path().apply {
                moveTo(cx - peakW * 0.5f, baseY)
                lineTo(cx, baseY - peakH)
                lineTo(cx + peakW * 0.5f, baseY)
                close()
            }
            drawPath(
                mountain,
                Brush.verticalGradient(listOf(Color(0xFF60A5FA).copy(alpha = 0.45f), Color(0xFF93C5FD).copy(alpha = 0.25f)))
            )
            val snowCap = Path().apply {
                moveTo(cx - peakW * 0.16f, baseY - peakH * 0.68f)
                lineTo(cx, baseY - peakH)
                lineTo(cx + peakW * 0.16f, baseY - peakH * 0.68f)
                quadraticTo(cx, baseY - peakH * 0.58f, cx - peakW * 0.16f, baseY - peakH * 0.68f)
                close()
            }
            drawPath(snowCap, CardWhite.copy(alpha = 0.68f))
        }
        drawPeak(w * 0.20f, h * 0.11f, w * 0.28f, h * 0.09f)
        drawPeak(w * 0.78f, h * 0.12f, w * 0.30f, h * 0.10f)

        // 4. Lush Meadow Island Contours
        drawCircle(
            color = MeadowHighlight.copy(alpha = 0.45f),
            radius = w * 0.46f,
            center = Offset(w * 0.2f, h * 0.18f)
        )
        drawCircle(
            color = MeadowMid.copy(alpha = 0.26f),
            radius = w * 0.48f,
            center = Offset(w * 0.85f, h * 0.64f)
        )

        // 5. Shimmering Adventure River + Waterfall Cascade
        val waterfallRectLeft = Offset(w * 0.14f, h * 0.14f)
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(RiverFoam.copy(alpha = 0.80f), RiverTop.copy(alpha = 0.72f))),
            topLeft = waterfallRectLeft,
            size = Size(w * 0.08f, h * 0.14f),
            cornerRadius = CornerRadius(12f)
        )
        drawCircle(
            color = RiverFoam.copy(alpha = 0.65f),
            radius = w * 0.06f,
            center = Offset(w * 0.18f, h * 0.28f)
        )

        val riverPath = Path().apply {
            moveTo(-w * 0.05f, h * 0.29f)
            cubicTo(w * 0.35f, h * 0.22f, w * 0.65f, h * 0.43f, w * 1.05f, h * 0.36f)
        }
        drawPath(
            path = riverPath,
            color = RiverDeep.copy(alpha = 0.58f),
            style = Stroke(width = 48f, cap = StrokeCap.Round)
        )
        drawPath(
            path = riverPath,
            brush = Brush.horizontalGradient(listOf(RiverTop, SkyBlue, RiverTop)),
            style = Stroke(width = 34f, cap = StrokeCap.Round)
        )
        val rippleDash = PathEffect.dashPathEffect(floatArrayOf(24f, 34f), wavePhase * 120f)
        drawPath(
            path = riverPath,
            color = RiverFoam.copy(alpha = 0.78f),
            style = Stroke(width = 6f, cap = StrokeCap.Round, pathEffect = rippleDash)
        )

        // 6. Second Lower Lagoon & Wooden Plank Bridge
        val lowerLagoon = Path().apply {
            moveTo(-w * 0.04f, h * 0.74f)
            cubicTo(w * 0.32f, h * 0.68f, w * 0.68f, h * 0.82f, w * 1.04f, h * 0.76f)
        }
        drawPath(
            path = lowerLagoon,
            color = RiverTop.copy(alpha = 0.32f),
            style = Stroke(width = 36f, cap = StrokeCap.Round)
        )

        // Wooden Bridge with handrails crossing river center
        drawRoundRect(
            color = WoodPlaqueShadow,
            topLeft = Offset(w * 0.43f, h * 0.28f),
            size = Size(w * 0.14f, 56f),
            cornerRadius = CornerRadius(10f)
        )
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(WoodPlaqueRim, WoodPlaqueBottom)),
            topLeft = Offset(w * 0.44f, h * 0.285f),
            size = Size(w * 0.12f, 44f),
            cornerRadius = CornerRadius(8f)
        )

        // Tiny Sailboat gliding gently on river
        val boatX = w * (0.72f + 0.04f * sin(wavePhase * 6.28f).toFloat())
        val boatY = h * 0.36f
        val hull = Path().apply {
            moveTo(boatX - 18f, boatY)
            lineTo(boatX + 18f, boatY)
            lineTo(boatX + 11f, boatY + 11f)
            lineTo(boatX - 11f, boatY + 11f)
            close()
        }
        drawPath(hull, WoodPlaqueBottom)
        val sail = Path().apply {
            moveTo(boatX, boatY - 22f)
            lineTo(boatX + 14f, boatY - 2f)
            lineTo(boatX, boatY - 2f)
            close()
        }
        drawPath(sail, CardWhite)

        // 7. Winding Sandy Golden Star Trail connecting all landmarks
        val trailPath = Path().apply {
            moveTo(w * 0.25f, h * 0.10f)
            cubicTo(w * 0.78f, h * 0.14f, w * 0.78f, h * 0.32f, w * 0.25f, h * 0.38f)
            cubicTo(w * 0.18f, h * 0.48f, w * 0.78f, h * 0.54f, w * 0.72f, h * 0.66f)
            cubicTo(w * 0.55f, h * 0.76f, w * 0.22f, h * 0.80f, w * 0.50f, h * 0.92f)
        }
        drawPath(
            path = trailPath,
            color = SandyPathEdge.copy(alpha = 0.70f),
            style = Stroke(width = 30f, cap = StrokeCap.Round)
        )
        drawPath(
            path = trailPath,
            color = SandyPathTop.copy(alpha = 0.92f),
            style = Stroke(
                width = 18f,
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(28f, 18f), 0f)
            )
        )

        // 8. Cute drifting sky butterflies (paused when !animationsActive)
        val butterflyX1 = w * (0.14f + 0.08f * sin(wavePhase * 6.28f).toFloat())
        val butterflyY1 = h * 0.18f
        drawCircle(VibrantPink.copy(alpha = 0.80f), radius = 6f, center = Offset(butterflyX1 - 5f, butterflyY1))
        drawCircle(GoldenYellow.copy(alpha = 0.88f), radius = 6f, center = Offset(butterflyX1 + 5f, butterflyY1))

        val butterflyX2 = w * (0.84f - 0.07f * sin(wavePhase * 6.28f).toFloat())
        val butterflyY2 = h * 0.56f
        drawCircle(SkyBlue.copy(alpha = 0.82f), radius = 6f, center = Offset(butterflyX2 - 5f, butterflyY2))
        drawCircle(VibrantPink.copy(alpha = 0.82f), radius = 6f, center = Offset(butterflyX2 + 5f, butterflyY2))
    }
}
