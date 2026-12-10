package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.displayGraphemeCount
import com.example.R
import com.example.audio.AudioCatalog
import com.example.audio.SoundEffectType
import com.example.audio.SpeechSegment
import com.example.data.local.GameRecordEntity
import com.example.data.local.LearningAttemptEntity
import com.example.data.local.LetterProgressEntity
import com.example.data.local.SkillProgressEntity
import com.example.data.model.CharacterCompanion
import com.example.engine.MasteryCalculator
import com.example.engine.SkillType
import com.example.game.AdventureHeroChoice
import com.example.game.AdventureWorldTheme
import com.example.game.EducationalGameEngine
import com.example.game.GameAttemptRecord
import com.example.game.GameCustomizationState
import com.example.game.GameOption
import com.example.game.GamePauseState
import com.example.game.GameResult
import com.example.game.GameSessionState
import com.example.game.GameType
import com.example.ui.components.ButtonStyle3D
import com.example.ui.components.CircularIconButton3D
import com.example.ui.components.Huroofi3DButton
import com.example.ui.components.HuroofiCelebrationOverlay
import com.example.ui.components.HuroofiGameHUD
import com.example.ui.components.HuroofiMascot
import com.example.ui.components.HuroofiPauseDialog
import com.example.ui.components.MascotMood
import com.example.ui.theme.AmberDark
import com.example.ui.theme.ButtonGoldTop
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CreamCardBottom
import com.example.ui.theme.CreamCardTop
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.GoldBevelDark
import com.example.ui.theme.GoldBevelMid
import com.example.ui.theme.LocalAnimationsActive
import com.example.ui.theme.MintLight
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark
import com.example.ui.theme.WarmOrange
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

private data class PlatformNodeLayout(
    val xFraction: Float,
    val yFraction: Float
)

private fun adventureHeroFrames(hero: AdventureHeroChoice): List<Int> = when (hero) {
    AdventureHeroChoice.SARA -> listOf(
        R.drawable.adv_sara_f1, R.drawable.adv_sara_f2, R.drawable.adv_sara_f3, R.drawable.adv_sara_f4
    )
    AdventureHeroChoice.ROBO -> listOf(
        R.drawable.adv_robo_f1, R.drawable.adv_robo_f2, R.drawable.adv_robo_f3, R.drawable.adv_robo_f4
    )
    AdventureHeroChoice.ZAID -> listOf(
        R.drawable.adv_zaid_f1, R.drawable.adv_zaid_f2, R.drawable.adv_zaid_f3, R.drawable.adv_zaid_f4
    )
}

private fun Modifier.stageSprite(
    centerX: Float,
    topY: Float,
    width: Dp,
    height: Dp,
    stageWidthPx: Float,
    stageHeightPx: Float,
    density: Density
): Modifier {
    val wPx = with(density) { width.toPx() }
    val hPx = with(density) { height.toPx() }
    return this
        .offset {
            IntOffset(
                (stageWidthPx * centerX - wPx / 2f).roundToInt(),
                (stageHeightPx * topY).roundToInt()
            )
        }
        .size(width, height)
}

private val AdventureNodePositions = listOf(
    PlatformNodeLayout(0.20f, 0.44f),
    PlatformNodeLayout(0.50f, 0.30f),
    PlatformNodeLayout(0.80f, 0.44f)
)

@Composable
fun LetterAdventureGameScreen(
    stars: Int,
    onNavigateBack: () -> Unit,
    onRecordRoundAttempt: (
        attemptId: String,
        targetId: String,
        skillType: SkillType,
        isCorrect: Boolean,
        linkedLetterChar: String?
    ) -> Unit,
    onGameComplete: (score: Int, earnedStars: Int, claimKey: String) -> Unit,
    onSpeak: (String) -> Unit,
    onPlaySfx: (SoundEffectType) -> Unit = {},
    onStopAudio: () -> Unit = {},
    onSpeakSegments: (List<SpeechSegment>) -> Unit = { segments ->
        onSpeak(segments.joinToString(" ") { it.text }.trim())
    },
    lettersProgress: List<LetterProgressEntity> = emptyList(),
    skillProgress: List<SkillProgressEntity> = emptyList(),
    recentAttempts: List<LearningAttemptEntity> = emptyList(),
    recentGames: List<GameRecordEntity> = emptyList(),
    savedSession: GameSessionState? = null,
    customization: GameCustomizationState = GameCustomizationState(),
    onSaveSession: (GameSessionState) -> Unit = {},
    onClearSession: () -> Unit = {},
    onRecordAttemptFull: (GameAttemptRecord) -> Unit = { rec ->
        onRecordRoundAttempt(rec.attemptId, rec.targetId, rec.skillType, rec.isCorrect, rec.linkedLetterChar)
    },
    onCompleteSessionResult: (GameResult) -> Unit = { res ->
        onGameComplete(res.score, res.earnedStars, res.claimKey)
    },
    onSelectAdventureWorld: (AdventureWorldTheme) -> Unit = {},
    onSelectAdventureHero: (AdventureHeroChoice) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val animationsActive = LocalAnimationsActive.current
    val masteredCount = remember(lettersProgress) {
        lettersProgress.count { it.masteryPercent >= MasteryCalculator.MASTERY_THRESHOLD }
    }

    var session by remember {
        mutableStateOf(
            if (savedSession != null && savedSession.gameType == GameType.LETTER_ADVENTURE && !savedSession.isCompleted) {
                EducationalGameEngine.resumeSession(savedSession)
            } else {
                EducationalGameEngine.createSession(
                    gameType = GameType.LETTER_ADVENTURE,
                    lettersProgress = lettersProgress,
                    skillProgress = skillProgress,
                    recentAttempts = recentAttempts,
                    recentGames = recentGames,
                    challengeCount = 6,
                    environmentId = customization.selectedAdventureWorld.id
                )
            }
        )
    }

    var heroX by remember { mutableFloatStateOf(0.16f) }
    var heroY by remember { mutableFloatStateOf(0.75f) }
    var velocityY by remember { mutableFloatStateOf(0f) }
    var facingRight by remember { mutableStateOf(true) }
    var walkCycle by remember { mutableFloatStateOf(0f) }
    var strideFrame by remember { mutableIntStateOf(0) }
    var stepTicks by remember { mutableIntStateOf(0) }
    var simplifiedAssistMode by remember { mutableStateOf(true) }
    var bridgeUnlocked by remember { mutableStateOf(false) }
    var isRoundTransitioning by remember { mutableStateOf(false) }
    var feedbackMessage by remember { mutableStateOf("") }
    var roboMood by remember { mutableStateOf(MascotMood.HAPPY) }
    var showWorldDialog by remember { mutableStateOf(false) }
    var showCelebration by remember { mutableStateOf(false) }
    var completedResult by remember { mutableStateOf<GameResult?>(null) }
    var wrongNodeIds by remember { mutableStateOf(setOf<String>()) }
    var autoTargetNode by remember { mutableStateOf<Pair<Int, GameOption>?>(null) }

    val activeWorld = customization.selectedAdventureWorld
    val activeHero = customization.selectedAdventureHero
    val currentChallenge = session.currentChallenge
    val isPaused = session.pauseState == GamePauseState.PAUSED || showWorldDialog

    fun moveHeroHorizontal(deltaX: Float) {
        if (isPaused || isRoundTransitioning || session.isCompleted) return
        heroX = (heroX + deltaX).coerceIn(0.08f, 0.92f)
        facingRight = deltaX >= 0f
        walkCycle = (walkCycle + 0.18f) % 1f
        strideFrame = (strideFrame + 1) % 4
        stepTicks = 10
    }

    fun jumpHero() {
        if (isPaused || isRoundTransitioning || session.isCompleted) return
        if (velocityY >= -0.01f) {
            velocityY = -0.056f
            stepTicks = 8
            onPlaySfx(SoundEffectType.CLICK)
        }
    }

    suspend fun evaluateCollectedOption(option: GameOption) {
        if (isRoundTransitioning || session.isCompleted) return
        val ch = session.currentChallenge ?: return
        val isCorrect = option.isCorrect
        val outcome = EducationalGameEngine.submitAnswer(
            state = session,
            isCorrect = isCorrect,
            confusedChar = option.targetChar
        )
        session = outcome.updatedState
        outcome.attemptRecords.forEach { onRecordAttemptFull(it) }

        if (isCorrect) {
            isRoundTransitioning = true
            bridgeUnlocked = true
            roboMood = MascotMood.CELEBRATING
            feedbackMessage = "أَحْسَنْتَ! فُتِحَ الْجِسْرُ بِحَرْفِ ${ch.target.displayArabic}"
            onPlaySfx(SoundEffectType.CORRECT)
            onSpeak(
                AudioCatalog.getClip("instruction_adventure_gate")?.arabicScriptWithTashkeel
                    ?: "رَائِعٌ! انْفَتَحَتِ الْبَوَّابَةُ السِّحْرِيَّةُ وَفُتِحَ الْجِسْرُ!"
            )
            delay(1000L)

            val advanced = EducationalGameEngine.advanceChallenge(session)
            session = advanced
            if (advanced.isCompleted) {
                val (finalState, result) = EducationalGameEngine.completeSession(
                    state = advanced,
                    currentTotalStars = stars,
                    masteredLettersCount = masteredCount
                )
                session = finalState
                completedResult = result
                onClearSession()
                if (!result.rewardEvent.alreadyClaimed) {
                    onCompleteSessionResult(result)
                    onPlaySfx(SoundEffectType.CELEBRATION)
                }
                showCelebration = true
            } else {
                onSaveSession(advanced)
            }
        } else {
            wrongNodeIds = wrongNodeIds + option.id
            roboMood = MascotMood.ENCOURAGING
            feedbackMessage = "اقْتَرَبْتَ! ${ch.target.spokenHintArabic}"
            onPlaySfx(SoundEffectType.GENTLE_RETRY)
            onSpeak("${ch.target.spokenHintArabic} حَاوِلْ مَرَّةً أُخْرَى!")
            onSaveSession(session)
        }
    }

    fun startFreshSession() {
        onStopAudio()
        onClearSession()
        val fresh = EducationalGameEngine.createSession(
            gameType = GameType.LETTER_ADVENTURE,
            lettersProgress = lettersProgress,
            skillProgress = skillProgress,
            recentAttempts = recentAttempts,
            recentGames = recentGames,
            challengeCount = 6,
            environmentId = activeWorld.id
        )
        session = fresh
        heroX = 0.16f
        heroY = 0.75f
        velocityY = 0f
        stepTicks = 0
        bridgeUnlocked = false
        wrongNodeIds = emptySet()
        autoTargetNode = null
        isRoundTransitioning = false
        feedbackMessage = ""
        roboMood = MascotMood.HAPPY
        showCelebration = false
        completedResult = null
        onSaveSession(fresh)
    }

    DisposableEffect(Unit) {
        onDispose {
            onStopAudio()
            if (!session.isCompleted) {
                onSaveSession(EducationalGameEngine.pauseSession(session))
            }
        }
    }

    LaunchedEffect(session.sessionId, session.currentChallengeIndex) {
        val ch = session.currentChallenge
        if (ch != null && !session.isCompleted) {
            heroX = 0.16f
            heroY = 0.75f
            velocityY = 0f
            stepTicks = 0
            bridgeUnlocked = false
            wrongNodeIds = emptySet()
            autoTargetNode = null
            isRoundTransitioning = false
            feedbackMessage = ""
            roboMood = MascotMood.HAPPY
            onSaveSession(session)
            onSpeakSegments(
                buildList {
                    if (session.currentChallengeIndex == 0) {
                        AudioCatalog.getClip("instruction_letter_adventure")?.let { add(SpeechSegment(it.arabicScriptWithTashkeel, it.id)) }
                    }
                    add(SpeechSegment(ch.target.spokenPromptArabic))
                }
            )
        }
    }

    // Platformer gravity + gentle auto-step assist physics + collision detection
    LaunchedEffect(session.sessionId, session.currentChallengeIndex, session.isCompleted) {
        while (!session.isCompleted) {
            if (isPaused || isRoundTransitioning) {
                delay(48L)
                continue
            }
            delay(36L)
            val targetPair = autoTargetNode
            if (targetPair != null) {
                val (idx, opt) = targetPair
                val nodePos = AdventureNodePositions[idx.coerceIn(0, AdventureNodePositions.lastIndex)]
                val dx = nodePos.xFraction - heroX
                val dy = nodePos.yFraction - heroY
                if (abs(dx) > 0.025f) {
                    moveHeroHorizontal(dx.coerceIn(-0.045f, 0.045f))
                }
                if (dy < -0.08f && velocityY >= -0.01f) {
                    velocityY = -0.058f
                }
                if (abs(dx) < 0.06f && abs(dy) < 0.09f) {
                    autoTargetNode = null
                    evaluateCollectedOption(opt)
                    continue
                }
            }

            val prevY = heroY
            velocityY = (velocityY + 0.0046f).coerceAtMost(0.055f)
            var nextY = heroY + velocityY

            // Check landing on 3 platforms
            val platforms = listOf(
                Triple(0.08f, 0.32f, 0.54f),
                Triple(0.38f, 0.62f, 0.40f),
                Triple(0.68f, 0.92f, 0.54f)
            )
            var landed = false
            if (velocityY >= 0f) {
                for ((leftX, rightX, surfaceY) in platforms) {
                    if (heroX in leftX..rightX && prevY <= surfaceY && nextY >= surfaceY) {
                        nextY = surfaceY
                        velocityY = 0f
                        landed = true
                        break
                    }
                }
            }
            if (!landed && nextY >= 0.75f) {
                nextY = 0.75f
                velocityY = 0f
            }
            heroY = nextY
            if (stepTicks > 0) stepTicks -= 1

            // Check proximity pickup with collectible crystals
            val ch = session.currentChallenge
            if (ch != null) {
                ch.options.take(3).forEachIndexed { idx, opt ->
                    if (opt.id !in wrongNodeIds) {
                        val pos = AdventureNodePositions[idx]
                        if (abs(heroX - pos.xFraction) < 0.075f && abs(heroY - pos.yFraction) < 0.10f) {
                            evaluateCollectedOption(opt)
                        }
                    }
                }
            }
        }
    }

    val ambientPhase = if (animationsActive && !isPaused && !session.isCompleted) {
        val inf = rememberInfiniteTransition(label = "adv_ambient")
        val v by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
            label = "adv_ambient_phase"
        )
        v
    } else 0f

    val heroFrames = adventureHeroFrames(activeHero)
    val heroArt = if (stepTicks > 0 || abs(velocityY) > 0.008f) heroFrames[strideFrame] else heroFrames[0]
    val platformArt = when (activeWorld) {
        AdventureWorldTheme.MOUNTAINS, AdventureWorldTheme.CASTLE -> R.drawable.adv_platform_stone
        else -> R.drawable.adv_platform_grass
    }

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.img_letter_adventure_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(activeWorld.skyHex).copy(alpha = 0.08f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val roundDisplay = (session.currentChallengeIndex + 1).coerceAtMost(session.challenges.size)
            HuroofiGameHUD(
                title = "مُغَامَرَةُ الْحُرُوفِ",
                roundLabel = "$roundDisplay / ${session.challenges.size}",
                score = session.score,
                stars = stars,
                onBack = {
                    onStopAudio()
                    if (!session.isCompleted) onSaveSession(EducationalGameEngine.pauseSession(session))
                    onNavigateBack()
                },
                onPause = {
                    session = EducationalGameEngine.pauseSession(session)
                    onSaveSession(session)
                },
                backTestTag = "adventure_back"
            )

            // Prompt & Robo Companion Header
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .shadow(7.dp, RoundedCornerShape(22.dp), ambientColor = GoldBevelDark.copy(alpha = 0.25f)),
                shape = RoundedCornerShape(22.dp),
                color = CreamCardTop,
                border = BorderStroke(2.5.dp, GoldBevelMid)
            ) {
                Row(
                    modifier = Modifier
                        .background(Brush.verticalGradient(listOf(CreamCardTop, CreamCardBottom)))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        HuroofiMascot(companion = CharacterCompanion.ROBOT, mood = roboMood, size = 44.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = currentChallenge?.promptTitleAr ?: "مُغَامَرَةُ الْحُرُوفِ",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepBlue
                            )
                            Text(
                                text = "${activeWorld.arabicName} • ${activeHero.arabicName} • ${session.difficulty.arabicLabel}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkGreen
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(SkyBlueLight)
                                .border(2.dp, SkyBlue, CircleShape)
                                .clickable {
                                    session = EducationalGameEngine.requestHint(session, fullHint = true)
                                    currentChallenge?.let { ch ->
                                        feedbackMessage = ch.target.spokenHintArabic
                                        onPlaySfx(SoundEffectType.HINT)
                                        onSpeak(ch.target.spokenHintArabic)
                                    }
                                }
                                .testTag("adv_hint_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Lightbulb, contentDescription = "تَلْمِيحٌ", tint = AmberDark, modifier = Modifier.size(22.dp))
                        }

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MintLight)
                                .border(2.dp, FreshGreen, CircleShape)
                                .clickable { showWorldDialog = true }
                                .testTag("adv_world_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Explore, contentDescription = "الْعَوَالِمُ وَالشَّخْصِيَّاتُ", tint = DarkGreen, modifier = Modifier.size(22.dp))
                        }

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(ButtonGoldTop)
                                .border(2.dp, CardWhite, CircleShape)
                                .clickable {
                                    currentChallenge?.let { onSpeak(it.target.spokenPromptArabic) }
                                }
                                .testTag("adv_replay_speaker"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.VolumeUp, contentDescription = "إِعَادَةُ السَّمَاعِ", tint = TextDark, modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("adventure_stage")
            ) {
                val density = LocalDensity.current
                val widthPx = with(density) { maxWidth.toPx() }
                val heightPx = with(density) { maxHeight.toPx() }
                val groundW = maxWidth * 0.96f

                Image(
                    painter = painterResource(R.drawable.adv_tree),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.stageSprite(0.10f, 0.46f, 78.dp, 108.dp, widthPx, heightPx, density)
                )
                Image(
                    painter = painterResource(R.drawable.adv_bush),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.stageSprite(0.90f, 0.62f, 64.dp, 52.dp, widthPx, heightPx, density)
                )
                Image(
                    painter = painterResource(R.drawable.adv_mushrooms),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.stageSprite(0.64f, 0.30f, 54.dp, 42.dp, widthPx, heightPx, density)
                )
                Image(
                    painter = painterResource(platformArt),
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.stageSprite(0.50f, 0.735f, groundW, 54.dp, widthPx, heightPx, density)
                )
                listOf(0.20f to 0.52f, 0.50f to 0.38f, 0.80f to 0.52f).forEach { (cx, top) ->
                    Image(
                        painter = painterResource(platformArt),
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.stageSprite(cx, top, 132.dp, 48.dp, widthPx, heightPx, density)
                    )
                }
                Image(
                    painter = painterResource(R.drawable.adv_bridge),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .stageSprite(0.66f, 0.46f, 118.dp, 42.dp, widthPx, heightPx, density)
                        .alpha(if (bridgeUnlocked) 1f else 0.45f)
                )
                Image(
                    painter = painterResource(if (bridgeUnlocked) R.drawable.adv_chest_open else R.drawable.adv_chest_closed),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.stageSprite(0.18f, 0.60f, 62.dp, 56.dp, widthPx, heightPx, density)
                )
                Image(
                    painter = painterResource(R.drawable.adv_gate),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .stageSprite(0.90f, 0.50f, 84.dp, 104.dp, widthPx, heightPx, density)
                        .alpha(if (bridgeUnlocked) 1f else 0.78f)
                )
                if (bridgeUnlocked) {
                    Image(
                        painter = painterResource(R.drawable.adv_star),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.stageSprite(0.74f, 0.18f, 46.dp, 46.dp, widthPx, heightPx, density)
                    )
                }

                val nodeSizeDp = 76.dp
                val nodeHalfPx = with(density) { (nodeSizeDp / 2).toPx() }
                currentChallenge?.options?.take(3)?.forEachIndexed { idx, opt ->
                    val pos = AdventureNodePositions[idx]
                    val isTriedWrong = opt.id in wrongNodeIds
                    val isHintTarget = session.currentChallengeHintLevel >= 2 && opt.isCorrect
                    val bob = if (animationsActive && !isPaused && !isTriedWrong) {
                        sin((ambientPhase * 2f * PI.toFloat()) + idx) * with(density) { 6.dp.toPx() }
                    } else 0f
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    (widthPx * pos.xFraction - nodeHalfPx).roundToInt(),
                                    (heightPx * pos.yFraction - nodeHalfPx + bob).roundToInt()
                                )
                            }
                            .size(nodeSizeDp)
                            .alpha(if (isTriedWrong) 0.42f else 1f)
                            .clickable(enabled = !isPaused && !isRoundTransitioning && !isTriedWrong) {
                                if (simplifiedAssistMode) {
                                    autoTargetNode = idx to opt
                                } else {
                                    heroX = pos.xFraction
                                    heroY = pos.yFraction
                                    autoTargetNode = idx to opt
                                }
                            }
                            .testTag("adv_node_$idx"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isHintTarget) {
                            Image(
                                painter = painterResource(R.drawable.adv_star),
                                contentDescription = null,
                                modifier = Modifier.size(70.dp).alpha(0.85f)
                            )
                        }
                        Image(
                            painter = painterResource(if (idx == 1) R.drawable.adv_signpost else R.drawable.adv_crystal),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                        Text(
                            text = opt.displayText,
                            fontSize = if (displayGraphemeCount(opt.displayText) > 2) 18.sp else 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isTriedWrong) TextDark.copy(alpha = 0.55f) else DeepPurple,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(bottom = if (idx == 1) 28.dp else 10.dp)
                        )
                    }
                }

                val heroW = 86.dp
                val heroH = 112.dp
                Image(
                    painter = painterResource(heroArt),
                    contentDescription = activeHero.arabicName,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .offset {
                            val wPx = with(density) { heroW.toPx() }
                            val hPx = with(density) { heroH.toPx() }
                            IntOffset(
                                (widthPx * heroX - wPx / 2f).roundToInt(),
                                (heightPx * heroY - hPx * 0.9f).roundToInt()
                            )
                        }
                        .size(heroW, heroH)
                        .graphicsLayer { scaleX = if (facingRight) 1f else -1f }
                        .testTag("adventure_hero_canvas")
                )

                if (feedbackMessage.isNotEmpty() && !showCelebration) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 4.dp, start = 12.dp, end = 12.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = CardWhite.copy(alpha = 0.94f),
                        border = BorderStroke(2.dp, if (bridgeUnlocked) FreshGreen else ButtonGoldTop),
                        shadowElevation = 4.dp
                    ) {
                        Text(
                            text = feedbackMessage,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepBlue,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
            }

            Spacer(modifier = Modifier.height(10.dp))

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CircularIconButton3D(
                        icon = Icons.Filled.ArrowBack,
                        onClick = {
                            autoTargetNode = null
                            moveHeroHorizontal(-0.10f)
                        },
                        size = 64.dp,
                        backgroundColor = DeepBlue,
                        shadowColor = Color(0xFF1E3A8A),
                        contentDescription = "تَحَرَّكْ يَسَارًا",
                        testTag = "adv_move_left"
                    )
                    CircularIconButton3D(
                        icon = Icons.Filled.ArrowForward,
                        onClick = {
                            autoTargetNode = null
                            moveHeroHorizontal(0.10f)
                        },
                        size = 64.dp,
                        backgroundColor = DeepBlue,
                        shadowColor = Color(0xFF1E3A8A),
                        contentDescription = "تَحَرَّكْ يَمِينًا",
                        testTag = "adv_move_right"
                    )
                }

                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { simplifiedAssistMode = !simplifiedAssistMode }
                        .testTag("adv_simple_control_toggle"),
                    shape = RoundedCornerShape(18.dp),
                    color = if (simplifiedAssistMode) MintLight else CardWhite,
                    border = BorderStroke(1.5.dp, if (simplifiedAssistMode) FreshGreen else SkyBlueLight)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.TouchApp,
                            contentDescription = null,
                            tint = if (simplifiedAssistMode) DarkGreen else DeepBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (simplifiedAssistMode) "الْمُسَاعِدُ الذَّكِيُّ" else "تَحَكُّمٌ يَدَوِيٌّ",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepBlue
                        )
                    }
                }

                CircularIconButton3D(
                    icon = Icons.Default.ArrowUpward,
                    onClick = { jumpHero() },
                    size = 66.dp,
                    backgroundColor = WarmOrange,
                    shadowColor = Color(0xFFC2410C),
                    contentDescription = "اقْفِزْ",
                    testTag = "adv_jump_button"
                )
            }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Spacer(modifier = Modifier.navigationBarsPadding())
        }

        AdventureCustomizationDialog(
            visible = showWorldDialog,
            stars = stars,
            masteredLettersCount = masteredCount,
            selectedWorld = activeWorld,
            selectedHero = activeHero,
            onSelectWorld = onSelectAdventureWorld,
            onSelectHero = onSelectAdventureHero,
            onDismiss = { showWorldDialog = false }
        )

        HuroofiPauseDialog(
            visible = session.pauseState == GamePauseState.PAUSED && !showWorldDialog,
            gameTitle = "مُغَامَرَةُ الْحُرُوفِ",
            onResume = {
                session = EducationalGameEngine.resumeSession(session)
                onSaveSession(session)
            },
            onRestart = { startFreshSession() },
            onExit = {
                onStopAudio()
                if (!session.isCompleted) onSaveSession(EducationalGameEngine.pauseSession(session))
                onNavigateBack()
            }
        )

        val finalRes = completedResult
        HuroofiCelebrationOverlay(
            visible = showCelebration && finalRes != null,
            title = "مُكْتَشِفُ الْحُرُوفِ!",
            subtitle = "فَتَحْتَ ${finalRes?.correctCount ?: 0} بَوَّابَاتٍ بِمَجْمُوعِ ${finalRes?.score ?: 0} نُقْطَةً",
            earnedStars = finalRes?.earnedStars ?: 0,
            companion = CharacterCompanion.BOY,
            unlockedBadges = finalRes?.rewardEvent?.unlockedCosmetics?.map { it.titleArabic } ?: emptyList(),
            primaryButtonText = "تَابِعِ الْمُغَامَرَةَ",
            onPlayAgain = { startFreshSession() },
            onDismiss = {
                showCelebration = false
                onNavigateBack()
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdventureCustomizationDialog(
    visible: Boolean,
    stars: Int,
    masteredLettersCount: Int,
    selectedWorld: AdventureWorldTheme,
    selectedHero: AdventureHeroChoice,
    onSelectWorld: (AdventureWorldTheme) -> Unit,
    onSelectHero: (AdventureHeroChoice) -> Unit,
    onDismiss: () -> Unit
) {
    if (!visible) return
    BasicAlertDialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("adv_world_dialog"),
            shape = RoundedCornerShape(28.dp),
            color = CardWhite,
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("الْعَالَمُ وَالْبَطَلُ", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = DeepBlue)
                Spacer(modifier = Modifier.height(10.dp))

                Text("اخْتَرِ الْبَطَلَ:", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = DeepPurple, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AdventureHeroChoice.values().forEach { hero ->
                        val isSel = hero == selectedHero
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onSelectHero(hero) }
                                .testTag("adv_hero_${hero.id}"),
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSel) MintLight else SkyBlueLight.copy(alpha = 0.35f),
                            border = BorderStroke(if (isSel) 2.5.dp else 1.dp, if (isSel) FreshGreen else SkyBlueLight)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Image(
                                    painter = painterResource(adventureHeroFrames(hero)[0]),
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(42.dp)
                                )
                                Text(
                                    text = hero.arabicName,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DeepBlue,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("الْعَوَالِمُ:", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = DeepPurple, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                AdventureWorldTheme.values().forEach { world ->
                    val unlocked = EducationalGameEngine.isAdventureWorldUnlocked(world, stars, masteredLettersCount)
                    val isSel = world == selectedWorld
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = unlocked) { onSelectWorld(world) }
                            .testTag("adv_world_option_${world.id}"),
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSel) FreshGreen.copy(alpha = 0.14f) else Color(0xFFF8FAFC),
                        border = BorderStroke(if (isSel) 2.dp else 1.dp, if (isSel) FreshGreen else SkyBlueLight)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(world.arabicName, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = if (unlocked) DeepBlue else Color(0xFF64748B))
                                Text(world.unlockRequirementLabel, fontSize = 11.sp, color = if (unlocked) DarkGreen else Color(0xFF94A3B8))
                            }
                            if (unlocked && isSel) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "مُخْتَارٌ", tint = FreshGreen)
                            } else if (!unlocked) {
                                Icon(Icons.Default.Lock, contentDescription = "مُقْفَلٌ", tint = Color(0xFF94A3B8))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Huroofi3DButton(
                    text = "تَمَّ",
                    onClick = onDismiss,
                    style = ButtonStyle3D.GREEN,
                    height = 48.dp,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "adv_world_done_button"
                )
            }
        }
    }
}
