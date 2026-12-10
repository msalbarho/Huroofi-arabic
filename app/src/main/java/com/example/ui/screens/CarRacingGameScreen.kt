package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.game.CarColorStyle
import com.example.game.CarModelStyle
import com.example.game.EducationalGameEngine
import com.example.game.GameAttemptRecord
import com.example.game.GameCustomizationState
import com.example.game.GamePauseState
import com.example.game.GameResult
import com.example.game.GameSessionState
import com.example.game.GameType
import com.example.game.RacingEnvironment
import com.example.ui.components.CarGarageDialog
import com.example.ui.components.HuroofiCelebrationOverlay
import com.example.ui.components.HuroofiPauseDialog
import com.example.ui.components.HuroofiStarCounter
import com.example.ui.components.displayGraphemeCount
import com.example.ui.theme.LocalAnimationsActive
import com.example.ui.theme.LocalReduceMotion
import com.example.ui.theme.LocalReduceVisualEffects
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/*
 * G13 – Letter Racing, soft 3D rebuild.
 * Scene = Phase04 car_racing art (meadow road background, rear-view car, letter gate) + roadside
 * trees/bushes. Canvas is used only for perspective lane markings and positioning of the art.
 * The scene is forced LTR (lane 0 = left), the learning flow and engine calls are unchanged in meaning.
 */

private val RcNavy = Color(0xFF30465E)
private val RcGold = Color(0xFFF5D78E)
private val RcMint = Color(0xFF8CCBA0)
private val RcSky = Color(0xFFA8D8F0)
private val RcPeach = Color(0xFFF4BC94)
private val RcCream = Color(0xFFFFF8EB)

// background art geometry (race_bg_meadow_road.webp, 864x1152): vanishing point + road slope
private const val BG_W = 864f
private const val BG_H = 1152f
private const val BG_VP_X = 432f
private const val BG_VP_Y = 468f
private const val ROAD_SLOPE = 0.7275f // half road width per px below the vanishing point
private const val DEPTH_K = 4f
private const val GATE_ASPECT = 276f / 356f
private const val CAR_ASPECT = 279f / 291f

private enum class RacePhase { APPROACH, WAITING, DRIVING, RETURNING, PASSING }

/** screen ratio (0 = horizon, 1 = car base line) for a world depth value f (1 = at the car). */
private fun depthRatio(f: Float): Float = 1f / max(0.12f, 1f + DEPTH_K * (1f - f))
private fun depthForRatio(r: Float): Float = 1f - (1f / r - 1f) / DEPTH_K

private fun carArtFor(color: CarColorStyle): Int = when (color) {
    CarColorStyle.RED -> R.drawable.race_car_red
    CarColorStyle.GOLD -> R.drawable.race_car_gold
    CarColorStyle.BLUE -> R.drawable.race_car_blue
    CarColorStyle.GREEN -> R.drawable.race_car_green
    CarColorStyle.PURPLE -> R.drawable.race_car_purple
}

@Composable
fun CarRacingGameScreen(
    stars: Int,
    onNavigateBack: () -> Unit,
    onRecordRoundAttempt: (
        attemptId: String,
        targetChar: String,
        skillType: SkillType,
        isCorrect: Boolean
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
        onRecordRoundAttempt(rec.attemptId, rec.targetId, rec.skillType, rec.isCorrect)
    },
    onCompleteSessionResult: (GameResult) -> Unit = { res ->
        onGameComplete(res.score, res.earnedStars, res.claimKey)
    },
    onSelectCarModel: (CarModelStyle) -> Unit = {},
    onSelectCarColor: (CarColorStyle) -> Unit = {},
    onSelectRacingEnvironment: (RacingEnvironment) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val animationsActive = LocalAnimationsActive.current
    val reduceMotion = LocalReduceMotion.current || !animationsActive
    val reduceFx = LocalReduceVisualEffects.current

    val masteredCount = remember(lettersProgress) {
        lettersProgress.count { it.masteryPercent >= MasteryCalculator.MASTERY_THRESHOLD }
    }

    var session by remember {
        mutableStateOf(
            if (savedSession != null && savedSession.gameType == GameType.CAR_RACING && !savedSession.isCompleted) {
                EducationalGameEngine.resumeSession(savedSession)
            } else {
                EducationalGameEngine.createSession(
                    gameType = GameType.CAR_RACING,
                    lettersProgress = lettersProgress,
                    skillProgress = skillProgress,
                    recentAttempts = recentAttempts,
                    recentGames = recentGames,
                    challengeCount = 6,
                    environmentId = customization.selectedRacingEnvironment.id
                )
            }
        )
    }

    var playerLane by remember { mutableIntStateOf(1) }
    var phase by remember { mutableStateOf(RacePhase.APPROACH) }
    var preparedKey by remember { mutableStateOf("") }
    var committed by remember { mutableStateOf(false) }
    var interactionStamp by remember { mutableLongStateOf(0L) }
    var hintActive by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf("") }
    var zaidMood by remember { mutableIntStateOf(0) } // 0 explaining, 1 success, 2 encouraging
    var showGarageDialog by remember { mutableStateOf(false) }
    var showCelebration by remember { mutableStateOf(false) }
    var completedResult by remember { mutableStateOf<GameResult?>(null) }
    var sparkleKey by remember { mutableIntStateOf(0) }
    var holdDepth by remember { mutableStateOf(0.55f) }
    var stopDepth by remember { mutableStateOf(0.9f) }

    val gateDepth = remember { Animatable(-0.8f) }
    val carLaneAnim = remember { Animatable(1f) }
    val sparkle = remember { Animatable(0f) }

    val activeEnvironment = customization.selectedRacingEnvironment
    val currentChallenge = session.currentChallenge
    val isPaused = session.pauseState == GamePauseState.PAUSED || showGarageDialog

    fun canSteer() = !isPaused && !session.isCompleted && !showCelebration &&
        (phase == RacePhase.APPROACH || phase == RacePhase.WAITING)

    fun steerToLane(newLane: Int, commit: Boolean = true) {
        if (!canSteer()) return
        val clamped = newLane.coerceIn(0, 2)
        if (clamped != playerLane) {
            playerLane = clamped
            onPlaySfx(SoundEffectType.CAR_ENGINE)
        }
        if (commit) {
            committed = true
            interactionStamp = System.nanoTime()
        }
    }

    fun exitGame() {
        onStopAudio()
        if (!session.isCompleted) onSaveSession(EducationalGameEngine.pauseSession(session))
        onNavigateBack()
    }

    fun speakPrompt(withIntro: Boolean) {
        val ch = session.currentChallenge ?: return
        onSpeakSegments(
            buildList {
                if (withIntro) {
                    AudioCatalog.getClip("instruction_car_racing")?.let { add(SpeechSegment(it.arabicScriptWithTashkeel, it.id)) }
                }
                add(SpeechSegment(ch.target.spokenPromptArabic))
            }
        )
    }

    fun startFreshSession() {
        onStopAudio()
        onClearSession()
        val fresh = EducationalGameEngine.createSession(
            gameType = GameType.CAR_RACING,
            lettersProgress = lettersProgress,
            skillProgress = skillProgress,
            recentAttempts = recentAttempts,
            recentGames = recentGames,
            challengeCount = 6,
            environmentId = activeEnvironment.id
        )
        preparedKey = ""
        showCelebration = false
        completedResult = null
        session = fresh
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

    BackHandler(enabled = true) {
        if (showCelebration) {
            showCelebration = false
            onNavigateBack()
        } else {
            exitGame()
        }
    }

    // car follows the chosen lane smoothly (instant with reduce-motion)
    LaunchedEffect(playerLane, reduceMotion) {
        if (reduceMotion) carLaneAnim.snapTo(playerLane.toFloat())
        else carLaneAnim.animateTo(playerLane.toFloat(), spring(stiffness = 220f, dampingRatio = 0.85f))
    }

    // ---------- round driver: approach -> wait for the child -> drive -> pass / gentle retry ----------
    LaunchedEffect(session.sessionId, session.currentChallengeIndex, isPaused, interactionStamp, holdDepth) {
        val ch = session.currentChallenge ?: return@LaunchedEffect
        if (session.isCompleted) return@LaunchedEffect
        val key = "${session.sessionId}#${session.currentChallengeIndex}"
        if (preparedKey != key) {
            preparedKey = key
            phase = RacePhase.APPROACH
            committed = false
            hintActive = session.currentChallengeHintLevel >= 2
            feedback = ""
            zaidMood = 0
            gateDepth.snapTo(if (reduceMotion) holdDepth else depthForRatio(0.12f))
            onSaveSession(session)
            speakPrompt(session.currentChallengeIndex == 0)
        }
        if (isPaused) return@LaunchedEffect

        suspend fun passThroughAndAdvance() {
            sparkleKey++
            if (reduceMotion) gateDepth.snapTo(depthForRatio(1.6f))
            else gateDepth.animateTo(depthForRatio(1.6f), tween(950, easing = LinearEasing))
            delay(350L)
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
                    if (!reduceFx) onPlaySfx(SoundEffectType.CELEBRATION)
                }
                showCelebration = true
            } else {
                onSaveSession(advanced)
            }
        }

        suspend fun returnToHold() {
            if (reduceMotion) gateDepth.snapTo(holdDepth)
            else gateDepth.animateTo(holdDepth, tween(1100, easing = FastOutSlowInEasing))
            committed = false
            phase = RacePhase.WAITING
        }

        when (phase) {
            RacePhase.PASSING -> { passThroughAndAdvance(); return@LaunchedEffect }
            RacePhase.RETURNING -> { returnToHold(); return@LaunchedEffect }
            else -> Unit
        }

        if (phase == RacePhase.APPROACH) {
            val remaining = abs(holdDepth - gateDepth.value)
            if (reduceMotion) gateDepth.snapTo(holdDepth)
            else gateDepth.animateTo(holdDepth, tween((remaining * 1500f).roundToInt().coerceIn(200, 3200), easing = LinearEasing))
            phase = RacePhase.WAITING
        }
        if (phase == RacePhase.WAITING) {
            if (!committed) return@LaunchedEffect
            delay(1000L) // short settle after the child's last steering input
            phase = RacePhase.DRIVING
        }
        if (phase == RacePhase.DRIVING) {
            if (reduceMotion) gateDepth.snapTo(stopDepth)
            else gateDepth.animateTo(stopDepth, tween(1000, easing = FastOutSlowInEasing))
            val selected = ch.options.getOrNull(playerLane)
            val isCorrect = selected?.isCorrect == true
            val outcome = EducationalGameEngine.submitAnswer(
                state = session,
                isCorrect = isCorrect,
                confusedChar = selected?.targetChar
            )
            session = outcome.updatedState
            outcome.attemptRecords.forEach { onRecordAttemptFull(it) }
            if (isCorrect) {
                phase = RacePhase.PASSING
                zaidMood = 1
                hintActive = false
                feedback = "أَحْسَنْتَ! ${ch.target.displayArabic}"
                onPlaySfx(SoundEffectType.CORRECT)
                onSpeak("أَحْسَنْتَ! ${ch.target.displayArabic}")
                passThroughAndAdvance()
            } else {
                // gentle retry: no crash, no star loss; show which gate to look for
                phase = RacePhase.RETURNING
                zaidMood = 2
                hintActive = true
                feedback = ch.target.spokenHintArabic
                onPlaySfx(SoundEffectType.GENTLE_RETRY)
                onSpeak("${ch.target.spokenHintArabic} حَاوِلْ مَرَّةً أُخْرَى!")
                onSaveSession(session)
                delay(700L)
                returnToHold()
            }
        }
    }

    LaunchedEffect(sparkleKey) {
        if (sparkleKey == 0 || reduceFx || reduceMotion) return@LaunchedEffect
        sparkle.snapTo(0f)
        sparkle.animateTo(1f, tween(900, easing = LinearEasing))
    }

    val idle = if (animationsActive && !reduceMotion && !isPaused) {
        val inf = rememberInfiniteTransition(label = "race_idle")
        val v by inf.animateFloat(
            0f, 1f,
            infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "race_idle_v"
        )
        v
    } else 0f

    val bgImg = ImageBitmap.imageResource(R.drawable.race_bg_meadow_road)
    val treeImg = ImageBitmap.imageResource(R.drawable.race_tree)
    val bushAImg = ImageBitmap.imageResource(R.drawable.race_bush_a)
    val bushBImg = ImageBitmap.imageResource(R.drawable.race_bush_b)
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val density = LocalDensity.current

    Box(modifier = modifier.fillMaxSize().background(RcSky)) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val W = maxWidth.value
                val H = maxHeight.value
                val landscape = W > H * 1.05f
                val top = statusTop.value
                val bottomInset = navBottom.value

                // ---- background placement (crop, horizon kept high enough for HUD) ----
                val s = max(W / BG_W, H / BG_H)
                val bgW = BG_W * s
                val bgH = BG_H * s
                val bgX = (W - bgW) / 2f
                val desiredVp = if (landscape) H * 0.30f else H * 0.40f
                val bgY = (desiredVp - BG_VP_Y * s).coerceIn(H - bgH, 0f)
                val vpX = bgX + BG_VP_X * s
                val vpY = bgY + BG_VP_Y * s
                fun roadHalf(y: Float) = ROAD_SLOPE * (y - vpY)

                // ---- car base line + lane width (lanes fit on screen, buttons never overlap the car) ----
                val btn = if (landscape) 64f else 66f
                val carBaseY = if (landscape) H - bottomInset - 14f else H - bottomInset - btn - 30f
                val maxLaneHalf = if (landscape) (W / 2f - 12f) / 0.95f else (W / 2f - 10f) / 0.95f
                val q = min(1f, maxLaneHalf / roadHalf(carBaseY))
                fun laneHalf(y: Float) = q * roadHalf(y)
                fun laneX(lane: Float, y: Float) = vpX + (lane - 1f) * (2f / 3f) * laneHalf(y)
                fun laneW(y: Float) = (2f / 3f) * laneHalf(y)
                val carW = min(laneW(carBaseY) * 0.74f, if (landscape) 150f else 170f)
                val carH = carW * CAR_ASPECT
                val carTop = carBaseY - carH
                val span = carBaseY - vpY
                fun yForDepth(f: Float) = vpY + span * depthRatio(f)

                val newHold = depthForRatio(((carTop - 18f - vpY) / span).coerceIn(0.35f, 0.85f))
                val newStop = depthForRatio(((carTop + carH * 0.22f - vpY) / span).coerceIn(0.5f, 0.97f))
                SideEffect {
                    if (abs(newHold - holdDepth) > 0.001f) holdDepth = newHold
                    if (abs(newStop - stopDepth) > 0.001f) stopDepth = newStop
                }

                val gD = gateDepth.value
                val roundTravel = DEPTH_K * (session.currentChallengeIndex * 2.2f + gD)

                // ---- scene: background art + perspective lane markings + roadside trees (Canvas) ----
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(isPaused, session.isCompleted, phase, W, H) {
                            detectTapGestures { pos ->
                                val x = pos.x / density.density
                                val y = pos.y / density.density
                                if (y > vpY + 8f) {
                                    val dx = x - vpX
                                    val third = laneHalf(y) / 3f
                                    val lane = when {
                                        dx < -third -> 0
                                        dx > third -> 2
                                        else -> 1
                                    }
                                    steerToLane(lane)
                                }
                            }
                        }
                        .pointerInput(isPaused, session.isCompleted, phase, W, H) {
                            var acc = 0f
                            var moved = false // one lane change per drag gesture
                            detectHorizontalDragGestures(
                                onDragStart = { acc = 0f; moved = false },
                                onDragEnd = { acc = 0f; moved = false },
                                onDragCancel = { acc = 0f; moved = false }
                            ) { _, amount ->
                                if (moved) return@detectHorizontalDragGestures
                                acc += amount
                                val th = 70.dp.toPx()
                                if (acc > th) { moved = true; steerToLane(playerLane + 1) }
                                else if (acc < -th) { moved = true; steerToLane(playerLane - 1) }
                            }
                        }
                        .testTag("racing_track_canvas")
                ) {
                    val d = density.density
                    drawImage(
                        bgImg,
                        dstOffset = IntOffset((bgX * d).roundToInt(), (bgY * d).roundToInt()),
                        dstSize = IntSize((bgW * d).roundToInt(), (bgH * d).roundToInt())
                    )
                    drawLaneMarkings(d, vpX, vpY, span, roundTravel, ::laneHalf)
                    drawRoadside(d, vpX, vpY, span, H, roundTravel, ::roadHalf, treeImg, bushAImg, bushBImg)
                }

                // ---- Zaid cheering on the grass (left, near the horizon) ----
                val zaidH = if (landscape) min(H * 0.30f, 150f) else min(H * 0.17f, 170f)
                val zaidBottom = vpY + span * (if (landscape) 0.55f else 0.30f)
                Image(
                    painterResource(
                        when (zaidMood) {
                            1 -> R.drawable.img_zaid_success
                            2 -> R.drawable.img_zaid_encouraging
                            else -> R.drawable.img_zaid_explaining
                        }
                    ),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .offset(x = 4.dp, y = (zaidBottom - zaidH).dp)
                        .size((zaidH * 0.75f).dp, zaidH.dp)
                )

                // ---- letter gates (asset + code-drawn Arabic letter) ----
                val ch = currentChallenge
                val gateY = yForDepth(gD)
                val gateRatio = depthRatio(gD)
                val passing = gateRatio > 1.0f
                @Composable
                fun Gates() {
                    if (ch == null || showCelebration) return
                    val gw = laneW(gateY) * 0.94f
                    val gh = gw * GATE_ASPECT
                    val alphaG = if (gateRatio > 1.05f) ((1.6f - gateRatio) / 0.55f).coerceIn(0f, 1f)
                    else if (gateRatio < 0.2f) ((gateRatio - 0.1f) / 0.1f).coerceIn(0f, 1f) else 1f
                    ch.options.take(3).forEachIndexed { idx, opt ->
                        val cx = laneX(idx.toFloat(), gateY)
                        val glow = hintActive && opt.isCorrect
                        Box(
                            modifier = Modifier
                                .offset(x = (cx - gw / 2f).dp, y = (gateY - gh).dp)
                                .size(gw.dp, gh.dp)
                                .alpha(alphaG)
                                .clickable(enabled = canSteer()) { steerToLane(idx) }
                                .testTag("racing_gate_$idx")
                                .semantics { contentDescription = "بَوَّابَةُ ${opt.displayText}" }
                        ) {
                            if (glow) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val r = size.width * (0.36f + 0.03f * idle)
                                    drawCircle(
                                        Brush.radialGradient(
                                            listOf(RcGold.copy(alpha = 0.95f), RcGold.copy(alpha = 0f)),
                                            center = Offset(size.width * 0.505f, size.height * 0.41f),
                                            radius = r * 1.4f
                                        ),
                                        radius = r * 1.4f,
                                        center = Offset(size.width * 0.505f, size.height * 0.41f)
                                    )
                                }
                            }
                            Image(
                                painterResource(R.drawable.race_gate),
                                contentDescription = null,
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier.fillMaxSize()
                            )
                            val panel = gw * 0.44f
                            val g = displayGraphemeCount(opt.displayText)
                            val fontDp = panel * (if (g <= 1) 0.72f else if (g == 2) 0.48f else 0.34f)
                            Box(
                                modifier = Modifier
                                    .offset(x = (gw * 0.505f - panel / 2f).dp, y = (gh * 0.41f - panel / 2f).dp)
                                    .size(panel.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = opt.displayText,
                                    fontSize = with(density) { fontDp.dp.toSp() },
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (glow) Color(0xFF2E7D4F) else RcNavy,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
                if (!passing) Gates()

                // ---- the car (rear-view 3D art) ----
                val carX = laneX(carLaneAnim.value, carBaseY)
                val bob = if (phase == RacePhase.WAITING || phase == RacePhase.APPROACH) idle * 1.5f else idle * 0.6f
                val tilt = (playerLane - carLaneAnim.value).coerceIn(-1f, 1f) * 5f
                Image(
                    painterResource(carArtFor(customization.selectedCarColor)),
                    contentDescription = "سَيَّارَتِي",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .offset(x = (carX - carW / 2f).dp, y = (carTop - bob).dp)
                        .size(carW.dp, carH.dp)
                        .graphicsLayerRotate(if (reduceMotion) 0f else tilt)
                        .testTag("racing_car")
                )
                if (passing) Gates()

                // calm sparkle when passing the correct gate
                if (sparkle.value in 0.01f..0.99f) {
                    val p = sparkle.value
                    val sz = carW * (0.5f + 0.6f * p)
                    Image(
                        painterResource(R.drawable.wt_sparkle),
                        contentDescription = null,
                        modifier = Modifier
                            .offset(x = (carX - sz / 2f).dp, y = (carTop - sz * 0.6f - p * 20f).dp)
                            .size(sz.dp)
                            .alpha(1f - p)
                    )
                }

                // ---- HUD (same identity as Word Train) ----
                HuroofiStarCounter(stars = stars, modifier = Modifier.offset(x = 10.dp, y = (top + 8f).dp))
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = (top + 6f).dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .shadow(6.dp, RoundedCornerShape(26.dp))
                            .clip(RoundedCornerShape(26.dp))
                            .background(Brush.verticalGradient(listOf(Color(0xFFFFE6A3), RcGold, Color(0xFFE9B85C))))
                            .border(2.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(26.dp))
                            .padding(horizontal = 22.dp, vertical = 6.dp)
                    ) {
                        Text("سِبَاقُ الْحُرُوفِ", fontSize = if (landscape) 20.sp else 18.sp, fontWeight = FontWeight.ExtraBold, color = RcNavy)
                    }
                    val total = max(1, session.challenges.size)
                    val done = session.currentChallengeIndex + if (phase == RacePhase.PASSING) 1 else 0
                    Canvas(
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .size(width = (total * 16).dp, height = 10.dp)
                            .semantics { contentDescription = "${min(done + 1, total)} / $total" }
                    ) {
                        val step = size.width / total
                        for (i in 0 until total) {
                            val c = Offset(step * i + step / 2f, size.height / 2f)
                            drawCircle(Color.White, radius = 5.dp.toPx(), center = c)
                            drawCircle(
                                if (i < done) RcMint else if (i == done) RcGold else RcSky.copy(alpha = 0.6f),
                                radius = 3.6.dp.toPx(), center = c
                            )
                        }
                    }
                }
                RaceRoundButton(
                    res = R.drawable.wt_icon_pause, size = 54f,
                    bg = listOf(Color(0xFF7FC4EC), Color(0xFF4A9BD6)),
                    desc = "إِيقَافٌ مُؤَقَّتٌ", tag = "racing_pause_button",
                    modifier = Modifier.align(Alignment.TopEnd).padding(top = (top + 6f).dp, end = 10.dp)
                ) {
                    onStopAudio()
                    session = EducationalGameEngine.pauseSession(session)
                    onSaveSession(session)
                }
                // sound / hint / garage – right column under pause
                val colX = W - 10f - 50f
                val colY = top + 70f
                RaceRoundButton(
                    res = R.drawable.wt_icon_sound, size = 50f,
                    bg = listOf(Color(0xFFFFF1C9), RcGold),
                    desc = "إِعَادَةُ سَمَاعِ السُّؤَالِ", tag = "racing_replay_speaker",
                    modifier = Modifier.offset(x = colX.dp, y = colY.dp)
                ) { speakPrompt(false) }
                RaceRoundButton(
                    res = R.drawable.wt_icon_hint, size = 50f,
                    bg = listOf(Color(0xFFFFF1C9), RcPeach),
                    desc = "تَلْمِيحٌ", tag = "racing_hint_button",
                    modifier = Modifier.offset(x = colX.dp, y = (colY + 60f).dp)
                ) {
                    val c = session.currentChallenge
                    if (c != null && !session.isCompleted) {
                        session = EducationalGameEngine.requestHint(session, fullHint = true)
                        hintActive = true
                        feedback = c.target.spokenHintArabic
                        onPlaySfx(SoundEffectType.HINT)
                        onSpeak(c.target.spokenHintArabic)
                    }
                }
                RaceRoundButton(
                    res = carArtFor(customization.selectedCarColor), size = 50f,
                    bg = listOf(Color(0xFFE9F7EE), RcMint),
                    desc = "مَرْآبُ السَّيَّارَاتِ", tag = "racing_garage_button",
                    modifier = Modifier.offset(x = 10.dp, y = (top + 62f).dp)
                ) { showGarageDialog = true }

                // ---- status pill: short instruction / gentle hint / praise (sky area, never over gates or car) ----
                val pillText = when {
                    feedback.isNotBlank() -> feedback
                    ch != null -> ch.promptTitleAr
                    else -> ""
                }
                if (pillText.isNotBlank() && !showCelebration) {
                    val pillTop = if (landscape) top + 66f else top + 70f
                    val pillMaxW = if (landscape) W * 0.5f else W - 2f * 74f
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = pillTop.dp)
                            .widthIn(max = pillMaxW.dp)
                            .shadow(4.dp, RoundedCornerShape(20.dp))
                            .clip(RoundedCornerShape(20.dp))
                            .background(RcCream.copy(alpha = 0.96f))
                            .border(2.dp, if (zaidMood == 2) RcPeach else if (zaidMood == 1) RcMint else RcGold, RoundedCornerShape(20.dp))
                            .clickable { speakPrompt(false) }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .testTag("racing_status_pill")
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = pillText,
                                fontSize = if (landscape) 17.sp else 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = RcNavy,
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                        }
                    }
                }

                // ---- steering arrows (bottom corners) ----
                val arrowY = H - bottomInset - btn - 12f
                SteerArrow(
                    left = true, size = btn, enabled = canSteer(),
                    modifier = Modifier.offset(x = 12.dp, y = arrowY.dp)
                ) { steerToLane(playerLane - 1) }
                SteerArrow(
                    left = false, size = btn, enabled = canSteer(),
                    modifier = Modifier.offset(x = (W - 12f - btn).dp, y = arrowY.dp)
                ) { steerToLane(playerLane + 1) }
            }
        }

        CarGarageDialog(
            visible = showGarageDialog,
            stars = stars,
            masteredLettersCount = masteredCount,
            selectedCar = customization.selectedCarModel,
            selectedColor = customization.selectedCarColor,
            selectedEnvironment = activeEnvironment,
            onSelectCar = onSelectCarModel,
            onSelectColor = onSelectCarColor,
            onSelectEnvironment = onSelectRacingEnvironment,
            onDismiss = { showGarageDialog = false }
        )

        HuroofiPauseDialog(
            visible = session.pauseState == GamePauseState.PAUSED && !showGarageDialog,
            gameTitle = "سِبَاقُ سَيَّارَاتِ الْحُرُوفِ",
            onResume = {
                session = EducationalGameEngine.resumeSession(session)
                onSaveSession(session)
            },
            onRestart = { startFreshSession() },
            onExit = { exitGame() }
        )

        val finalRes = completedResult
        HuroofiCelebrationOverlay(
            visible = showCelebration && finalRes != null,
            title = "سَائِقٌ بَطَلٌ!",
            subtitle = "أَنْهَيْتَ ${finalRes?.correctCount ?: 0} بَوَّابَاتٍ بِمَجْمُوعِ ${finalRes?.score ?: 0} نُقْطَةً",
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

private fun Modifier.graphicsLayerRotate(deg: Float): Modifier =
    if (deg == 0f) this else this.rotate(deg)

/** dashed lane dividers + thin lane edges in road perspective; they scroll with the world travel. */
private fun DrawScope.drawLaneMarkings(
    d: Float,
    vpX: Float,
    vpY: Float,
    span: Float,
    travel: Float,
    laneHalf: (Float) -> Float
) {
    val period = 1.0f
    val dashLen = 0.42f
    val phase = ((travel % period) + period) % period
    val nearW = 0.55f
    val farW = 16f
    // walk dashes from near to far in world distance
    var start = nearW - ((phase) % period)
    while (start < farW) {
        val w1 = max(start, 0.3f)
        val w2 = start + dashLen
        if (w2 > 0.3f) {
            for (side in listOf(-1f, 1f)) {
                val y1 = vpY + span / w1
                val y2 = vpY + span / w2
                val x1 = vpX + side * laneHalf(y1) / 3f
                val x2 = vpX + side * laneHalf(y2) / 3f
                val t1 = max(0.4f, laneHalf(y1) * 0.028f)
                val t2 = max(0.2f, laneHalf(y2) * 0.028f)
                val a = (1f - (w1 / farW)).coerceIn(0f, 1f)
                val path = Path().apply {
                    moveTo((x1 - t1) * d, y1 * d)
                    lineTo((x1 + t1) * d, y1 * d)
                    lineTo((x2 + t2) * d, y2 * d)
                    lineTo((x2 - t2) * d, y2 * d)
                    close()
                }
                drawPath(path, Color(0xFFFFFBF0).copy(alpha = 0.88f * a))
            }
        }
        start += period
    }
    // soft lane edges (useful when the lanes are narrower than the road art, e.g. phone portrait)
    val yNear = vpY + span / 0.3f
    for (side in listOf(-1f, 1f)) {
        drawLine(
            Color(0xFFFFFBF0).copy(alpha = 0.55f),
            Offset((vpX + side * laneHalf(vpY + 2f)) * d, (vpY + 2f) * d),
            Offset((vpX + side * laneHalf(yNear)) * d, yNear * d),
            strokeWidth = 2.5f * d
        )
    }
}

/** roadside trees and bushes passing by (real art, positioned in perspective). */
private fun DrawScope.drawRoadside(
    d: Float,
    vpX: Float,
    vpY: Float,
    span: Float,
    screenH: Float,
    travel: Float,
    roadHalf: (Float) -> Float,
    tree: ImageBitmap,
    bushA: ImageBitmap,
    bushB: ImageBitmap
) {
    val period = 1.3f
    val base = floor(travel / period)
    val phase = travel - base * period
    data class Prop(val w: Float, val side: Float, val kind: Int)
    val props = ArrayList<Prop>()
    for (k in 0 until 14) {
        val w = 0.45f + k * period - phase
        if (w < 0.45f || w > 12f) continue
        val id = (base + k).toInt()
        props.add(Prop(w, -1f, ((id % 3) + 3) % 3))
        props.add(Prop(w + period * 0.5f, 1f, (((id + 1) % 3) + 3) % 3))
    }
    props.sortByDescending { it.w }
    for (p in props) {
        if (p.w > 12f) continue
        val y = vpY + span / p.w
        if (y > screenH + 400f) continue
        val img = when (p.kind) { 0 -> tree; 1 -> bushA; else -> bushB }
        val scaleH = (y - vpY) * (if (p.kind == 0) 0.62f else 0.30f)
        val hgt = max(2f, scaleH)
        val wid = hgt * img.width / img.height
        val x = vpX + p.side * (roadHalf(y) * 1.10f + wid * 0.55f)
        val alpha = ((12f - p.w) / 3f).coerceIn(0f, 1f)
        drawImage(
            img,
            dstOffset = IntOffset(((x - wid / 2f) * d).roundToInt(), ((y - hgt) * d).roundToInt()),
            dstSize = IntSize((wid * d).roundToInt().coerceAtLeast(1), (hgt * d).roundToInt().coerceAtLeast(1)),
            alpha = alpha
        )
    }
}

@Composable
private fun RaceRoundButton(
    res: Int,
    size: Float,
    bg: List<Color>,
    desc: String,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .size(size.dp)
            .shadow(5.dp, CircleShape)
            .clip(CircleShape)
            .background(Brush.verticalGradient(bg))
            .border(2.dp, Color.White, CircleShape)
            .clickable(onClick = onClick)
            .testTag(tag)
            .semantics { contentDescription = desc },
        contentAlignment = Alignment.Center
    ) {
        Image(painterResource(res), contentDescription = null, modifier = Modifier.size((size * 0.62f).dp))
    }
}

@Composable
private fun SteerArrow(
    left: Boolean,
    size: Float,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .size(size.dp)
            .alpha(if (enabled) 1f else 0.6f)
            .shadow(6.dp, CircleShape)
            .clip(CircleShape)
            .background(Brush.verticalGradient(listOf(Color(0xFFB9E4C6), Color(0xFF5FAF7C))))
            .border(3.dp, Color.White, CircleShape)
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(if (left) "steer_left" else "steer_right")
            .semantics { contentDescription = if (left) "تَحَرَّكْ يَسَارًا" else "تَحَرَّكْ يَمِينًا" },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (left) Icons.AutoMirrored.Filled.ArrowBack else Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size((size * 0.5f).dp)
        )
    }
}
