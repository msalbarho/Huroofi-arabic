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
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RocketLaunch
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.example.game.EducationalGameEngine
import com.example.game.GameAttemptRecord
import com.example.game.GameCustomizationState
import com.example.game.GameOption
import com.example.game.GamePauseState
import com.example.game.GameResult
import com.example.game.GameSessionState
import com.example.game.GameType
import com.example.game.SpaceshipColorStyle
import com.example.game.SpaceshipStyle
import com.example.ui.components.ButtonStyle3D
import com.example.ui.components.CircularIconButton3D
import com.example.ui.components.Huroofi3DButton
import com.example.ui.components.HuroofiCelebrationOverlay
import com.example.ui.components.HuroofiGameHUD
import com.example.ui.components.HuroofiMascot
import com.example.ui.components.HuroofiPauseDialog
import com.example.ui.components.LocalSelectedCompanion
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

private fun Modifier.spaceAt(
    centerX: Float,
    topY: Float,
    width: androidx.compose.ui.unit.Dp,
    height: androidx.compose.ui.unit.Dp,
    stageWidthPx: Float,
    stageHeightPx: Float,
    density: androidx.compose.ui.unit.Density
): Modifier {
    val wPx = with(density) { width.toPx() }
    val hPx = with(density) { height.toPx() }
    return this.offset {
        IntOffset(
            (stageWidthPx * centerX - wPx / 2f).roundToInt(),
            (stageHeightPx * topY).roundToInt()
        )
    }.size(width, height)
}

private data class SpaceNodeMotion(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float
)

@Composable
fun SpaceAdventureGameScreen(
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
    onSelectSpaceshipStyle: (SpaceshipStyle) -> Unit = {},
    onSelectSpaceshipColor: (SpaceshipColorStyle) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val animationsActive = LocalAnimationsActive.current
    val companion = LocalSelectedCompanion.current
    val scope = rememberCoroutineScope()
    val masteredCount = remember(lettersProgress) {
        lettersProgress.count { it.masteryPercent >= MasteryCalculator.MASTERY_THRESHOLD }
    }

    var session by remember {
        mutableStateOf(
            if (savedSession != null && savedSession.gameType == GameType.SPACE_ADVENTURE && !savedSession.isCompleted) {
                EducationalGameEngine.resumeSession(savedSession)
            } else {
                EducationalGameEngine.createSession(
                    gameType = GameType.SPACE_ADVENTURE,
                    lettersProgress = lettersProgress,
                    skillProgress = skillProgress,
                    recentAttempts = recentAttempts,
                    recentGames = recentGames,
                    challengeCount = 6
                )
            }
        )
    }

    var shipX by remember { mutableFloatStateOf(0.50f) }
    var shipY by remember { mutableFloatStateOf(0.80f) }
    var autopilotTargetIdx by remember { mutableStateOf<Int?>(null) }
    var portalUnlocked by remember { mutableStateOf(false) }
    var isRoundTransitioning by remember { mutableStateOf(false) }
    var feedbackMessage by remember { mutableStateOf("") }
    var roboMood by remember { mutableStateOf(MascotMood.HAPPY) }
    var showHangarDialog by remember { mutableStateOf(false) }
    var showCelebration by remember { mutableStateOf(false) }
    var completedResult by remember { mutableStateOf<GameResult?>(null) }
    var wrongCapsuleIds by remember { mutableStateOf(setOf<String>()) }

    var nodeMotions by remember {
        mutableStateOf(
            listOf(
                SpaceNodeMotion(0.22f, 0.34f, 0.0028f, 0.0018f),
                SpaceNodeMotion(0.52f, 0.26f, -0.0024f, 0.0020f),
                SpaceNodeMotion(0.78f, 0.38f, 0.0022f, -0.0022f)
            )
        )
    }
    var meteorPos by remember { mutableStateOf(SpaceNodeMotion(0.32f, 0.54f, 0.0042f, 0.0012f)) }

    val currentChallenge = session.currentChallenge
    val isPaused = session.pauseState == GamePauseState.PAUSED || showHangarDialog

    fun steerShip(dx: Float, dy: Float) {
        if (isPaused || isRoundTransitioning || session.isCompleted) return
        autopilotTargetIdx = null
        shipX = (shipX + dx).coerceIn(0.10f, 0.90f)
        shipY = (shipY + dy).coerceIn(0.16f, 0.86f)
    }

    suspend fun evaluateCapsuleCollision(opt: GameOption) {
        if (isRoundTransitioning || session.isCompleted) return
        val ch = session.currentChallenge ?: return
        val isCorrect = opt.isCorrect
        val outcome = EducationalGameEngine.submitAnswer(
            state = session,
            isCorrect = isCorrect,
            confusedChar = opt.targetChar
        )
        session = outcome.updatedState
        outcome.attemptRecords.forEach { onRecordAttemptFull(it) }

        if (isCorrect) {
            isRoundTransitioning = true
            portalUnlocked = true
            roboMood = MascotMood.CELEBRATING
            feedbackMessage = "انْطَلَقْتَ لِلْبَوَّابَةِ! ${ch.target.displayArabic}"
            onPlaySfx(SoundEffectType.CORRECT)
            onSpeak(
                AudioCatalog.getClip("instruction_space_portal")?.arabicScriptWithTashkeel
                    ?: "أَحْسَنْتَ! الْبَوَّابَةُ الْفَضَائِيَّةُ مَفْتُوحَةٌ الْآنَ!"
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
            wrongCapsuleIds = wrongCapsuleIds + opt.id
            shipY = (shipY + 0.14f).coerceAtMost(0.84f)
            roboMood = MascotMood.ENCOURAGING
            feedbackMessage = "تَمَهَّلْ! ${ch.target.spokenHintArabic}"
            onPlaySfx(SoundEffectType.GENTLE_RETRY)
            onSpeak("${ch.target.spokenHintArabic} حَاوِلْ مَرَّةً أُخْرَى!")
            onSaveSession(session)
        }
    }

    fun startFreshSession() {
        onStopAudio()
        onClearSession()
        val fresh = EducationalGameEngine.createSession(
            gameType = GameType.SPACE_ADVENTURE,
            lettersProgress = lettersProgress,
            skillProgress = skillProgress,
            recentAttempts = recentAttempts,
            recentGames = recentGames,
            challengeCount = 6
        )
        session = fresh
        shipX = 0.50f
        shipY = 0.80f
        autopilotTargetIdx = null
        portalUnlocked = false
        wrongCapsuleIds = emptySet()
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
            if (!session.isCompleted) onSaveSession(EducationalGameEngine.pauseSession(session))
        }
    }

    LaunchedEffect(session.sessionId, session.currentChallengeIndex) {
        val ch = session.currentChallenge
        if (ch != null && !session.isCompleted) {
            shipX = 0.50f
            shipY = 0.80f
            autopilotTargetIdx = null
            portalUnlocked = false
            wrongCapsuleIds = emptySet()
            isRoundTransitioning = false
            feedbackMessage = ""
            roboMood = MascotMood.HAPPY
            nodeMotions = listOf(
                SpaceNodeMotion(0.22f, 0.34f, 0.0026f, 0.0016f),
                SpaceNodeMotion(0.52f, 0.24f, -0.0022f, 0.0018f),
                SpaceNodeMotion(0.78f, 0.38f, 0.0020f, -0.0020f)
            )
            onSaveSession(session)
            onSpeakSegments(
                buildList {
                    if (session.currentChallengeIndex == 0) {
                        AudioCatalog.getClip("instruction_space_adventure")?.let { add(SpeechSegment(it.arabicScriptWithTashkeel, it.id)) }
                    }
                    add(SpeechSegment(ch.target.spokenPromptArabic))
                }
            )
        }
    }

    // Gentle floating capsules + cartoon meteor nudge (ZERO health loss / ZERO speed penalty)
    LaunchedEffect(session.sessionId, session.currentChallengeIndex, session.isCompleted) {
        while (!session.isCompleted) {
            if (isPaused || isRoundTransitioning) {
                delay(48L)
                continue
            }
            delay(42L)
            val updated = nodeMotions.map { m ->
                var nx = m.x + m.vx
                var ny = m.y + m.vy
                var nvx = m.vx
                var nvy = m.vy
                if (nx !in 0.16f..0.84f) {
                    nvx = -nvx
                    nx = nx.coerceIn(0.16f, 0.84f)
                }
                if (ny !in 0.20f..0.52f) {
                    nvy = -nvy
                    ny = ny.coerceIn(0.20f, 0.52f)
                }
                SpaceNodeMotion(nx, ny, nvx, nvy)
            }
            nodeMotions = updated

            // Friendly cartoon meteor drift
            var mx = meteorPos.x + meteorPos.vx
            var my = meteorPos.y + meteorPos.vy
            var mvx = meteorPos.vx
            var mvy = meteorPos.vy
            if (mx !in 0.14f..0.86f) { mvx = -mvx; mx = mx.coerceIn(0.14f, 0.86f) }
            if (my !in 0.48f..0.68f) { mvy = -mvy; my = my.coerceIn(0.48f, 0.68f) }
            meteorPos = SpaceNodeMotion(mx, my, mvx, mvy)

            // Gentle meteor bump nudge (never damages or ends game)
            if (abs(shipX - mx) < 0.07f && abs(shipY - my) < 0.07f) {
                shipY = (shipY + 0.06f).coerceAtMost(0.84f)
                feedbackMessage = "تَجَاوَزْنَا النَّيْزَكَ بِأَمَانٍ!"
            }

            // Optional autopilot steering when child taps a floating capsule directly
            val autoIdx = autopilotTargetIdx
            if (autoIdx != null && autoIdx in updated.indices) {
                val target = updated[autoIdx]
                val dx = target.x - shipX
                val dy = target.y - shipY
                shipX = (shipX + dx.coerceIn(-0.04f, 0.04f)).coerceIn(0.10f, 0.90f)
                shipY = (shipY + dy.coerceIn(-0.04f, 0.04f)).coerceIn(0.16f, 0.86f)
            }

            val ch = session.currentChallenge
            if (ch != null) {
                ch.options.take(3).forEachIndexed { idx, opt ->
                    if (opt.id !in wrongCapsuleIds && idx in updated.indices) {
                        val pos = updated[idx]
                        if (abs(shipX - pos.x) < 0.085f && abs(shipY - pos.y) < 0.095f) {
                            autopilotTargetIdx = null
                            evaluateCapsuleCollision(opt)
                        }
                    }
                }
            }
        }
    }

    val twinklePhase = if (animationsActive && !isPaused && !session.isCompleted) {
        val inf = rememberInfiniteTransition(label = "space_twinkle")
        val v by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
            label = "space_twinkle_val"
        )
        v
    } else 0.5f

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.sp_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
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
                title = "رِحْلَةُ الْفَضَاءِ",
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
                backTestTag = "space_back"
            )

            // Space Mission Prompt Banner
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
                        HuroofiMascot(companion = companion, mood = roboMood, size = 44.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = currentChallenge?.promptTitleAr ?: "رِحْلَةُ الْفَضَاءِ",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepBlue
                            )
                            Text(
                                text = "${customization.selectedSpaceshipStyle.arabicName} • ${session.difficulty.arabicLabel}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepPurple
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
                                .testTag("space_hint_button"),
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
                                .clickable { showHangarDialog = true }
                                .testTag("space_garage_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.RocketLaunch, contentDescription = "مَحَطَّةُ الْمَرْكَبَاتِ", tint = DarkGreen, modifier = Modifier.size(22.dp))
                        }

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(ButtonGoldTop)
                                .border(2.dp, CardWhite, CircleShape)
                                .clickable { currentChallenge?.let { onSpeak(it.target.spokenPromptArabic) } }
                                .testTag("space_replay_speaker"),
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
                    .testTag("space_stage")
            ) {
                    val density = LocalDensity.current
                    val widthPx = with(density) { maxWidth.toPx() }
                    val heightPx = with(density) { maxHeight.toPx() }
                    val screen = LocalConfiguration.current
                    val shipSize = when {
                        screen.screenWidthDp >= 840 -> 118.dp
                        screen.screenWidthDp >= 600 -> 100.dp
                        screen.screenWidthDp > screen.screenHeightDp -> 68.dp
                        else -> 86.dp
                    }
                    val shipArt = if (customization.selectedSpaceshipStyle == SpaceshipStyle.CRESCENT_CRUISER) {
                        R.drawable.sp_saucer
                    } else {
                        R.drawable.sp_rocket
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(isPaused, isRoundTransitioning, widthPx, heightPx) {
                                detectDragGestures { _, dragAmount ->
                                    if (isPaused || isRoundTransitioning || widthPx <= 0f || heightPx <= 0f) return@detectDragGestures
                                    steerShip(dragAmount.x / widthPx, dragAmount.y / heightPx)
                                }
                            }
                    ) {
                        Image(
                            painter = painterResource(R.drawable.sp_moon),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.spaceAt(0.16f, 0.02f, 72.dp, 72.dp, widthPx, heightPx, density)
                        )
                        Image(
                            painter = painterResource(R.drawable.sp_planet_ring),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.spaceAt(0.82f, 0.08f, 92.dp, 64.dp, widthPx, heightPx, density)
                        )
                        Image(
                            painter = painterResource(R.drawable.sp_planet_pink),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.spaceAt(0.12f, 0.58f, 70.dp, 70.dp, widthPx, heightPx, density)
                        )
                        Image(
                            painter = painterResource(R.drawable.sp_star),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .spaceAt(0.70f, 0.16f, 36.dp, 36.dp, widthPx, heightPx, density)
                                .alpha(0.72f + twinklePhase * 0.18f)
                        )
                        Image(
                            painter = painterResource(R.drawable.sp_station),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .spaceAt(0.86f, 0.46f, 78.dp, 78.dp, widthPx, heightPx, density)
                                .alpha(if (portalUnlocked) 1f else 0.72f)
                        )
                        Image(
                            painter = painterResource(R.drawable.sp_asteroid),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.spaceAt(meteorPos.x, meteorPos.y, 54.dp, 54.dp, widthPx, heightPx, density)
                        )

                        // Floating Educational Space Capsules
                        val nodeSizeDp = 74.dp
                        val nodeHalfPx = with(LocalDensity.current) { (nodeSizeDp / 2).toPx() }
                        currentChallenge?.options?.take(3)?.forEachIndexed { idx, opt ->
                            val motion = nodeMotions.getOrNull(idx) ?: return@forEachIndexed
                            val isWrong = opt.id in wrongCapsuleIds
                            val isHintHighlight = session.currentChallengeHintLevel >= 2 && opt.isCorrect
                            Box(
                                modifier = Modifier
                                    .offset {
                                        IntOffset(
                                            (widthPx * motion.x - nodeHalfPx).roundToInt(),
                                            (heightPx * motion.y - nodeHalfPx).roundToInt()
                                        )
                                    }
                                    .size(nodeSizeDp)
                                    .alpha(if (isWrong) 0.4f else 1f)
                                    .clickable(enabled = !isPaused && !isRoundTransitioning && !isWrong) {
                                        autopilotTargetIdx = idx
                                        scope.launch { evaluateCapsuleCollision(opt) }
                                    }
                                    .testTag("space_node_$idx"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isHintHighlight) {
                                    Image(
                                        painter = painterResource(R.drawable.sp_star),
                                        contentDescription = null,
                                        modifier = Modifier.size(nodeSizeDp).alpha(0.9f)
                                    )
                                }
                                Image(
                                    painter = painterResource(R.drawable.sp_capsule),
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Text(
                                    text = opt.displayText,
                                    fontSize = if (displayGraphemeCount(opt.displayText) > 2) 16.sp else 26.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DeepPurple,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1
                                )
                            }
                        }

                        // Customizable Animated Spaceship
                        val shipHalfPx = with(density) { (shipSize / 2).toPx() }
                        Image(
                            painter = painterResource(shipArt),
                            contentDescription = customization.selectedSpaceshipStyle.arabicName,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        (widthPx * shipX - shipHalfPx).roundToInt(),
                                        (heightPx * shipY - shipHalfPx).roundToInt()
                                    )
                                }
                                .size(shipSize)
                                .graphicsLayer { rotationZ = ((shipX - 0.5f) * 18f).coerceIn(-12f, 12f) }
                                .testTag("space_ship_canvas")
                        )

                        if (feedbackMessage.isNotEmpty() && !showCelebration) {
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 12.dp, start = 16.dp, end = 16.dp),
                                shape = RoundedCornerShape(20.dp),
                                color = CardWhite.copy(alpha = 0.96f),
                                border = BorderStroke(2.dp, if (portalUnlocked) FreshGreen else ButtonGoldTop)
                            ) {
                                Text(
                                    text = feedbackMessage,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DeepBlue,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                )
                            }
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
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularIconButton3D(
                    icon = Icons.Filled.ArrowBack,
                    onClick = { steerShip(-0.10f, 0f) },
                    size = 64.dp,
                    backgroundColor = DeepBlue,
                    shadowColor = Color(0xFF1E3A8A),
                    contentDescription = "تَحَرَّكْ يَسَارًا",
                    testTag = "space_left"
                )
                CircularIconButton3D(
                    icon = Icons.Default.ArrowUpward,
                    onClick = { steerShip(0f, -0.10f) },
                    size = 64.dp,
                    backgroundColor = FreshGreen,
                    shadowColor = Color(0xFF15803D),
                    contentDescription = "تَحَرَّكْ لِلْأَعْلَى",
                    testTag = "space_up"
                )
                CircularIconButton3D(
                    icon = Icons.Default.ArrowDownward,
                    onClick = { steerShip(0f, 0.10f) },
                    size = 64.dp,
                    backgroundColor = DeepPurple,
                    shadowColor = Color(0xFF5B21B6),
                    contentDescription = "تَحَرَّكْ لِلْأَسْفَلِ",
                    testTag = "space_down"
                )
                CircularIconButton3D(
                    icon = Icons.Filled.ArrowForward,
                    onClick = { steerShip(0.10f, 0f) },
                    size = 64.dp,
                    backgroundColor = DeepBlue,
                    shadowColor = Color(0xFF1E3A8A),
                    contentDescription = "تَحَرَّكْ يَمِينًا",
                    testTag = "space_right"
                )
            }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Spacer(modifier = Modifier.navigationBarsPadding())
        }

        SpaceHangarDialog(
            visible = showHangarDialog,
            stars = stars,
            masteredLettersCount = masteredCount,
            selectedStyle = customization.selectedSpaceshipStyle,
            selectedColor = customization.selectedSpaceshipColor,
            onSelectStyle = onSelectSpaceshipStyle,
            onSelectColor = onSelectSpaceshipColor,
            onDismiss = { showHangarDialog = false }
        )

        HuroofiPauseDialog(
            visible = session.pauseState == GamePauseState.PAUSED && !showHangarDialog,
            gameTitle = "رِحْلَةُ الْفَضَاءِ",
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
            title = "رَائِدُ فَضَاءٍ بَطَلٌ!",
            subtitle = "اسْتَكْشَفْتَ ${finalRes?.correctCount ?: 0} كَوَاكِبَ بِمَجْمُوعِ ${finalRes?.score ?: 0} نُقْطَةً",
            earnedStars = finalRes?.earnedStars ?: 0,
            companion = companion,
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
private fun SpaceHangarDialog(
    visible: Boolean,
    stars: Int,
    masteredLettersCount: Int,
    selectedStyle: SpaceshipStyle,
    selectedColor: SpaceshipColorStyle,
    onSelectStyle: (SpaceshipStyle) -> Unit,
    onSelectColor: (SpaceshipColorStyle) -> Unit,
    onDismiss: () -> Unit
) {
    if (!visible) return
    BasicAlertDialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("space_garage_dialog"),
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
                Text("مَحَطَّةُ الْمَرْكَبَاتِ", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = DeepBlue)
                Spacer(modifier = Modifier.height(10.dp))

                Text("الْمَرْكَبَاتُ:", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = DeepPurple, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                SpaceshipStyle.values().forEach { ship ->
                    val unlocked = EducationalGameEngine.isSpaceshipStyleUnlocked(ship, stars, masteredLettersCount)
                    val isSel = ship == selectedStyle
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = unlocked) { onSelectStyle(ship) }
                            .testTag("ship_option_${ship.id}"),
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSel) SkyBlueLight.copy(alpha = 0.5f) else Color(0xFFF8FAFC),
                        border = BorderStroke(if (isSel) 2.dp else 1.dp, if (isSel) DeepBlue else SkyBlueLight)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ship.arabicName, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = if (unlocked) DeepBlue else Color(0xFF64748B))
                                Text(ship.unlockRequirementLabel, fontSize = 11.sp, color = if (unlocked) DarkGreen else Color(0xFF94A3B8))
                            }
                            if (unlocked && isSel) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "مُخْتَارٌ", tint = DeepBlue)
                            } else if (!unlocked) {
                                Icon(Icons.Default.Lock, contentDescription = "مُقْفَلٌ", tint = Color(0xFF94A3B8))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text("أَلْوَانُ الْمَرْكَبَةِ:", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = DeepPurple, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    SpaceshipColorStyle.values().forEach { col ->
                        val unlocked = EducationalGameEngine.isSpaceshipColorUnlocked(col, stars)
                        val isSel = col == selectedColor
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(col.primaryHex).copy(alpha = if (unlocked) 1f else 0.35f))
                                .border(if (isSel) 3.5.dp else 2.dp, if (isSel) ButtonGoldTop else CardWhite, CircleShape)
                                .clickable(enabled = unlocked) { onSelectColor(col) }
                                .testTag("ship_color_${col.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!unlocked) {
                                Icon(Icons.Default.Lock, contentDescription = col.arabicName, tint = CardWhite, modifier = Modifier.size(18.dp))
                            } else if (isSel) {
                                Icon(Icons.Default.CheckCircle, contentDescription = col.arabicName, tint = CardWhite, modifier = Modifier.size(20.dp))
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
                    testTag = "space_garage_done_button"
                )
            }
        }
    }
}
