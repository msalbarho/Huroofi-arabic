package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.runtime.snapshotFlow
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
import com.example.ui.components.HuroofiMascot
import com.example.ui.components.ChildProfileAvatar
import com.example.ui.components.HuroofiProfileSwitcherDialog
import com.example.ui.components.WorldMapLandscape
import com.example.ui.components.WorldMapLandscapeControls
import com.example.ui.components.selectWorldMapMode
import com.example.ui.components.WorldMapDevice
import com.example.ui.components.CircularIconButton3D
import com.example.ui.components.Huroofi3DButton
import com.example.ui.components.HuroofiAdventureWorldMap
import com.example.ui.components.WorldMapCanvasCream
import com.example.ui.components.WorldMapNode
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
import kotlin.math.roundToInt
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
    allProfiles: List<KidProfileEntity> = emptyList(),
    activeProfileId: String? = null,
    onSelectProfile: (String) -> Unit = {},
    onOpenManageProfiles: () -> Unit = {},
    isParentPinEnabled: Boolean = false,
    onVerifyParentPin: (suspend (String) -> Boolean)? = null,
    onVerifyPinDetailed: (suspend (String) -> PinVerificationResult)? = null,
    parentLanguage: ParentSupportedLanguage? = null,
    modifier: Modifier = Modifier
) {
    var showParentalGate by remember { mutableStateOf(false) }
    var showProfileSwitcher by remember { mutableStateOf(false) }
    var showManageGate by remember { mutableStateOf(false) }
    val canSwitchProfile = profilesCount > 1
    val openProfileSwitcher: () -> Unit = {
        if (allProfiles.size > 1) showProfileSwitcher = true else onOpenProfileSwitcher()
    }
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

    if (showProfileSwitcher) {
        HuroofiProfileSwitcherDialog(
            profiles = allProfiles,
            activeProfileId = activeProfileId ?: profile?.profileId,
            onSelectProfile = { id ->
                showProfileSwitcher = false
                if (id != (activeProfileId ?: profile?.profileId)) onSelectProfile(id)
            },
            onDismiss = { showProfileSwitcher = false },
            onManageProfiles = {
                showProfileSwitcher = false
                showManageGate = true
            }
        )
    }
    if (showManageGate) {
        ParentalGateDialog(
            onDismiss = { showManageGate = false },
            onSuccess = {
                showManageGate = false
                onOpenManageProfiles()
            },
            isPinEnabled = isParentPinEnabled,
            onVerifyPin = onVerifyParentPin,
            onVerifyPinDetailed = onVerifyPinDetailed,
            parentLanguage = parentLanguage
        )
    }

    val rawRecommendedDest = recommendedAction?.destination ?: "letter_learning"
    val recommendedDest = if (rawRecommendedDest.startsWith("reading_castle")) "reading_castle" else rawRecommendedDest

    val mapScroll = rememberScrollState()
    var lastScrollRange by rememberSaveable { mutableStateOf(-1) }
    var mapScrollFraction by rememberSaveable { mutableStateOf(0f) }
    LaunchedEffect(mapScroll) {
        snapshotFlow { mapScroll.value to mapScroll.maxValue }.collect { (offset, range) ->
            if (range != Int.MAX_VALUE) {
                if (lastScrollRange >= 0 && range != lastScrollRange) {
                    mapScroll.scrollTo((mapScrollFraction * range).roundToInt())
                } else if (range > 0) {
                    mapScrollFraction = offset.toFloat() / range
                }
                lastScrollRange = range
            }
        }
    }
    val mapNodes = remember(portals) {
        portals.map { portal ->
            WorldMapNode(portal.kind, portal.title, portal.subtitle, portal.testTag,
                portal.destinationKey, portal.masteryLabel, portal.onClick)
        }
    }
    val greetCompanion = {
        onPlayClip(AudioCatalog.companionGreetingClipId(companion.id), companion.greeting)
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val mode = selectWorldMapMode(maxWidth.value, maxHeight.value)
        if (mode.landscape) {
            WorldMapLandscape(
                scrollState = mapScroll,
                modifier = Modifier.safeDrawingPadding(),
                controls = {
                    WorldMapLandscapeControls(
                        kidName = kidName,
                        stars = stars,
                        progress = overallProgress ?: 0f,
                        soundEnabled = soundEnabled,
                        onToggleSound = onToggleSound,
                        onOpenParents = { showParentalGate = true },
                        onContinueAdventure = onContinueAdventure,
                        avatar = {
                            val avatarClick = if (canSwitchProfile) openProfileSwitcher else greetCompanion
                            if (profile != null) {
                                ChildProfileAvatar(profile, size = 56.dp, onClick = avatarClick)
                            } else {
                                HuroofiMascot(companion, size = 56.dp, onClick = avatarClick)
                            }
                        },
                        onIdentityClick = if (canSwitchProfile) openProfileSwitcher else null
                    )
                }
            ) { mapSlot ->
                HuroofiAdventureWorldMap(mapNodes, companion, recommendedDest, mode, mapSlot)
            }
            return@BoxWithConstraints
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(WorldMapCanvasCream)
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 920.dp)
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
                    avatarAccessoryId = profile?.avatarAccessoryId,
                    adventureChrome = true,
                    includeStatusPadding = false,
                    onMascotClick = greetCompanion,
                    onIdentityClick = if (canSwitchProfile) openProfileSwitcher else null
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(WorldMapCanvasCream)
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    val mapSlot = maxHeight
                    Column(
                        modifier = Modifier.fillMaxSize().verticalScroll(mapScroll),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        HuroofiAdventureWorldMap(mapNodes, companion, recommendedDest, mode, mapSlot)
                    }
                }

                Spacer(modifier = Modifier.height(if (mode.device == WorldMapDevice.PHONE) 4.dp else 8.dp))

                // Main Primary Adventure Continue CTA
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Huroofi3DButton(
                        text = "تَابِعِ الْمُغَامَرَةَ",
                        icon = Icons.Default.PlayArrow,
                        onClick = onContinueAdventure,
                        style = ButtonStyle3D.GREEN,
                        fontSize = 15,
                        height = 66.dp,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "home_continue_adventure_button"
                    )
                }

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
