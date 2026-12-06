package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundEffectType
import com.example.data.local.GameRecordEntity
import com.example.data.local.LearningAttemptEntity
import com.example.data.local.LetterProgressEntity
import com.example.data.local.SkillProgressEntity
import com.example.data.model.ArabicCurriculum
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
import com.example.ui.components.ButtonStyle3D
import com.example.ui.components.CarGarageDialog
import com.example.ui.components.CircularIconButton3D
import com.example.ui.components.Huroofi3DButton
import com.example.ui.components.HuroofiAnimatedBackground
import com.example.ui.components.HuroofiBackgroundVariant
import com.example.ui.components.HuroofiCartoonIllustration
import com.example.ui.components.HuroofiCelebrationOverlay
import com.example.ui.components.HuroofiGameHUD
import com.example.ui.components.HuroofiMascot
import com.example.ui.components.HuroofiPauseDialog
import com.example.ui.components.MascotMood
import com.example.ui.components.drawCustomRaceCarArt
import com.example.ui.components.drawPerspectiveRacingTrack
import com.example.ui.components.racingLaneCenterXFraction
import com.example.ui.theme.AmberDark
import com.example.ui.theme.ButtonGoldTop
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CheerfulRed
import com.example.ui.theme.CreamCardBottom
import com.example.ui.theme.CreamCardTop
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.GoldBevelDark
import com.example.ui.theme.GoldBevelLight
import com.example.ui.theme.GoldBevelMid
import com.example.ui.theme.LocalAnimationsActive
import com.example.ui.theme.LocalReduceMotion
import com.example.ui.theme.MintLight
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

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
    val reduceMotion = LocalReduceMotion.current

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
    var gateProgressY by remember { mutableFloatStateOf(0.05f) }
    var isRoundTransitioning by remember { mutableStateOf(false) }
    var gentleSlowDownActive by remember { mutableStateOf(false) }
    var feedbackMessage by remember { mutableStateOf("") }
    var roboMood by remember { mutableStateOf(MascotMood.HAPPY) }
    var showGarageDialog by remember { mutableStateOf(false) }
    var showCelebration by remember { mutableStateOf(false) }
    var completedResult by remember { mutableStateOf<GameResult?>(null) }
    var dragAccumulatedPx by remember { mutableFloatStateOf(0f) }

    val activeEnvironment = customization.selectedRacingEnvironment
    val currentChallenge = session.currentChallenge
    val isPaused = session.pauseState == GamePauseState.PAUSED || showGarageDialog

    fun steerToLane(newLane: Int) {
        val clamped = newLane.coerceIn(0, 2)
        if (!isPaused && !session.isCompleted && clamped != playerLane) {
            playerLane = clamped
            onPlaySfx(SoundEffectType.CAR_ENGINE)
        }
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
        session = fresh
        playerLane = 1
        gateProgressY = 0.05f
        isRoundTransitioning = false
        gentleSlowDownActive = false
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
            gateProgressY = 0.05f
            isRoundTransitioning = false
            gentleSlowDownActive = false
            feedbackMessage = ""
            roboMood = MascotMood.HAPPY
            onSaveSession(session)
            onSpeak(ch.target.spokenPromptArabic)
        }
    }

    // Smooth perspective driving progression loop
    LaunchedEffect(session.sessionId, session.currentChallengeIndex, isPaused, isRoundTransitioning, session.isCompleted) {
        while (!isPaused && !isRoundTransitioning && !session.isCompleted) {
            delay(40L)
            val baseStep = 0.017f * session.difficulty.speedMultiplier
            val step = if (gentleSlowDownActive) baseStep * 0.65f else baseStep
            gateProgressY += step

            if (gateProgressY >= 0.80f) {
                val ch = session.currentChallenge ?: break
                val selectedOption = ch.options.getOrNull(playerLane)
                val isCorrect = selectedOption?.isCorrect == true
                val confusedChar = selectedOption?.targetChar

                val outcome = EducationalGameEngine.submitAnswer(
                    state = session,
                    isCorrect = isCorrect,
                    confusedChar = confusedChar
                )
                session = outcome.updatedState
                outcome.attemptRecords.forEach { onRecordAttemptFull(it) }

                if (isCorrect) {
                    isRoundTransitioning = true
                    gentleSlowDownActive = false
                    roboMood = MascotMood.CELEBRATING
                    feedbackMessage = "أَحْسَنْتَ! ${ch.target.displayArabic}"
                    onPlaySfx(SoundEffectType.CORRECT)
                    onSpeak("أَحْسَنْتَ! ${ch.target.displayArabic}")
                    delay(1050L)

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
                    // Gentle recovery: never crash, never Game Over, never deduct stars!
                    gentleSlowDownActive = true
                    roboMood = MascotMood.ENCOURAGING
                    feedbackMessage = "تَمَهَّلْ! ${ch.target.spokenHintArabic}"
                    onPlaySfx(SoundEffectType.GENTLE_RETRY)
                    onSpeak("${ch.target.spokenHintArabic} حَاوِلْ مَرَّةً أُخْرَى!")
                    onSaveSession(session)
                    // Send gates back softly to give a clear second steering pass
                    gateProgressY = 0.22f
                    delay(650L)
                }
            }
        }
    }

    val roadPhase = if (animationsActive && !isPaused && !session.isCompleted) {
        val inf = rememberInfiniteTransition(label = "perspective_road_scroll")
        val v by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(550, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "perspective_road_phase"
        )
        v
    } else {
        0f
    }

    val animatedCarLaneX by animateFloatAsState(
        targetValue = racingLaneCenterXFraction(playerLane, 0.88f),
        animationSpec = if (reduceMotion) tween(0) else spring(stiffness = 460f, dampingRatio = 0.78f),
        label = "car_lane_x"
    )

    Box(modifier = modifier.fillMaxSize()) {
        HuroofiAnimatedBackground(variant = HuroofiBackgroundVariant.MEADOW_ISLAND)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val roundDisplay = (session.currentChallengeIndex + 1).coerceAtMost(session.challenges.size)
            HuroofiGameHUD(
                title = "سِبَاقُ الْحُرُوفِ",
                roundLabel = "$roundDisplay / ${session.challenges.size}",
                score = session.score,
                stars = stars,
                onBack = {
                    onStopAudio()
                    if (!session.isCompleted) {
                        onSaveSession(EducationalGameEngine.pauseSession(session))
                    }
                    onNavigateBack()
                },
                onPause = {
                    session = EducationalGameEngine.pauseSession(session)
                    onSaveSession(session)
                },
                backTestTag = "racing_back"
            )

            // Prompt & Robo Companion Banner + Hint + Garage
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        HuroofiMascot(
                            companion = CharacterCompanion.ROBOT,
                            mood = roboMood,
                            size = 46.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = currentChallenge?.promptTitleAr ?: "سِبَاقُ الْحُرُوفِ",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepBlue
                            )
                            Text(
                                text = "${activeEnvironment.arabicName} • ${session.difficulty.arabicLabel}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AmberDark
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
                                    val ch = session.currentChallenge
                                    if (ch != null) {
                                        feedbackMessage = ch.target.spokenHintArabic
                                        onPlaySfx(SoundEffectType.HINT)
                                        onSpeak(ch.target.spokenHintArabic)
                                    }
                                }
                                .testTag("racing_hint_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = "تَلْمِيحٌ",
                                tint = AmberDark,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MintLight)
                                .border(2.dp, FreshGreen, CircleShape)
                                .clickable { showGarageDialog = true }
                                .testTag("racing_garage_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.DirectionsCar,
                                contentDescription = "مَرْآبُ السَّيَّارَاتِ وَالْعَوَالِمِ",
                                tint = DarkGreen,
                                modifier = Modifier.size(22.dp)
                            )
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
                                .testTag("racing_replay_speaker"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = "إِعَادَةُ سَمَاعِ السُّؤَالِ",
                                tint = TextDark,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Semi-3D Perspective Race Track Stage
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .shadow(10.dp, RoundedCornerShape(30.dp))
                    .clip(RoundedCornerShape(30.dp))
                    .border(3.5.dp, GoldBevelMid, RoundedCornerShape(30.dp)),
                shape = RoundedCornerShape(30.dp),
                color = Color(0xFF1E293B)
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(isPaused, session.isCompleted) {
                            detectHorizontalDragGestures(
                                onDragEnd = { dragAccumulatedPx = 0f },
                                onDragCancel = { dragAccumulatedPx = 0f }
                            ) { _, dragAmount ->
                                if (isPaused || session.isCompleted) return@detectHorizontalDragGestures
                                dragAccumulatedPx += dragAmount
                                val threshold = 48f
                                if (dragAccumulatedPx > threshold) {
                                    dragAccumulatedPx = 0f
                                    steerToLane(playerLane + 1)
                                } else if (dragAccumulatedPx < -threshold) {
                                    dragAccumulatedPx = 0f
                                    steerToLane(playerLane - 1)
                                }
                            }
                        }
                        .testTag("racing_track_canvas")
                ) {
                    val widthPx = with(LocalDensity.current) { maxWidth.toPx() }
                    val heightPx = with(LocalDensity.current) { maxHeight.toPx() }
                    val checkpointRatio = if (session.challenges.isEmpty()) 0f
                    else session.currentChallengeIndex.toFloat() / session.challenges.size.toFloat()

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawPerspectiveRacingTrack(
                            environment = activeEnvironment,
                            roadPhase = roadPhase,
                            showFinishLine = session.currentChallengeIndex == session.challenges.lastIndex,
                            checkpointProgress = checkpointRatio
                        )
                    }

                    // Approaching Educational Arch Gates along the 3 perspective lanes
                    val horizonPx = heightPx * 0.16f
                    val travelRangePx = (heightPx * 0.76f) - horizonPx
                    val gateCenterY = horizonPx + (travelRangePx * gateProgressY.coerceIn(0f, 1f))
                    val gateScale = 0.68f + gateProgressY.coerceIn(0f, 1f) * 0.36f
                    val gateSizeDp = 76.dp
                    val gateHalfPx = with(LocalDensity.current) { (gateSizeDp / 2).toPx() }

                    currentChallenge?.options?.take(3)?.forEachIndexed { laneIdx, option ->
                        val laneX = widthPx * racingLaneCenterXFraction(laneIdx, gateProgressY)
                        val isHintHighlight = session.currentChallengeHintLevel >= 2 && option.isCorrect
                        val borderColor = if (isHintHighlight) FreshGreen else GoldBevelMid

                        Surface(
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        (laneX - gateHalfPx).roundToInt(),
                                        (gateCenterY - gateHalfPx).roundToInt()
                                    )
                                }
                                .scale(gateScale)
                                .size(gateSizeDp)
                                .shadow(8.dp, RoundedCornerShape(22.dp))
                                .clickable(enabled = !isPaused && !session.isCompleted) {
                                    steerToLane(laneIdx)
                                }
                                .testTag("racing_gate_$laneIdx"),
                            shape = RoundedCornerShape(22.dp),
                            color = if (isHintHighlight) MintLight else CreamCardTop,
                            border = BorderStroke(if (isHintHighlight) 3.5.dp else 2.5.dp, borderColor)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            if (isHintHighlight) listOf(MintLight, FreshGreen.copy(alpha = 0.25f))
                                            else listOf(CreamCardTop, CreamCardBottom)
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!option.illustrationKey.isNullOrBlank()) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        HuroofiCartoonIllustration(
                                            key = option.illustrationKey,
                                            contentDescription = option.displayText,
                                            modifier = Modifier.size(38.dp),
                                            preferPhoto = true
                                        )
                                        Text(
                                            text = option.displayText,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = DeepPurple,
                                            maxLines = 1
                                        )
                                    }
                                } else {
                                    Text(
                                        text = option.displayText,
                                        fontSize = if (option.displayText.length > 2) 22.sp else 32.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = DeepPurple,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    // Tappable Lane Hit Areas at Bottom for Direct Tap Control
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        for (laneIdx in 0..2) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(92.dp)
                                    .clickable(enabled = !isPaused && !session.isCompleted) {
                                        steerToLane(laneIdx)
                                    }
                                    .testTag("lane_$laneIdx")
                            )
                        }
                    }

                    // Smooth Animated Customizable Vector Race Car
                    val carSizeDp = 82.dp
                    val carHalfPx = with(LocalDensity.current) { (carSizeDp / 2).toPx() }
                    val carBottomOffsetPx = with(LocalDensity.current) { 18.dp.toPx() }
                    Canvas(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    (widthPx * animatedCarLaneX - carHalfPx).roundToInt(),
                                    (heightPx - carHalfPx * 2f - carBottomOffsetPx).roundToInt()
                                )
                            }
                            .size(carSizeDp)
                    ) {
                        drawCustomRaceCarArt(
                            model = customization.selectedCarModel,
                            colorStyle = customization.selectedCarColor,
                            tiltDeg = if (gentleSlowDownActive) -4f else 0f
                        )
                    }

                    // Gentle Feedback Bubble inside Track
                    if (feedbackMessage.isNotEmpty() && !showCelebration) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(horizontal = 20.dp),
                            shape = RoundedCornerShape(22.dp),
                            color = CardWhite.copy(alpha = 0.96f),
                            border = BorderStroke(2.dp, if (gentleSlowDownActive) ButtonGoldTop else FreshGreen),
                            shadowElevation = 8.dp
                        ) {
                            Text(
                                text = feedbackMessage,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepBlue,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Big Child-Friendly Steering Controls (Tap buttons OR Swipe on track)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularIconButton3D(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    onClick = { steerToLane(playerLane - 1) },
                    size = 58.dp,
                    backgroundColor = FreshGreen,
                    shadowColor = Color(0xFF15803D),
                    contentDescription = "تَحَرَّكْ يَسَارًا",
                    testTag = "steer_left"
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "اسْحَبْ أَوِ اضْغَطْ لِلتَّوْجِيهِ",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepBlue
                    )
                    Text(
                        text = "الصَّحِيحَةُ: ${session.firstTryCorrectCount} / ${session.challenges.size}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreen
                    )
                }

                CircularIconButton3D(
                    icon = Icons.AutoMirrored.Filled.ArrowForward,
                    onClick = { steerToLane(playerLane + 1) },
                    size = 58.dp,
                    backgroundColor = FreshGreen,
                    shadowColor = Color(0xFF15803D),
                    contentDescription = "تَحَرَّكْ يَمِينًا",
                    testTag = "steer_right"
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Spacer(modifier = Modifier.navigationBarsPadding())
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
            gameTitle = "سِبَاقُ سَيَّارَاتِ الْحُرُوفِ",
            onResume = {
                session = EducationalGameEngine.resumeSession(session)
                onSaveSession(session)
            },
            onRestart = { startFreshSession() },
            onExit = {
                onStopAudio()
                if (!session.isCompleted) {
                    onSaveSession(EducationalGameEngine.pauseSession(session))
                }
                onNavigateBack()
            }
        )

        val finalRes = completedResult
        HuroofiCelebrationOverlay(
            visible = showCelebration && finalRes != null,
            title = "سَائِقٌ بَطَلٌ!",
            subtitle = "أَنْهَيْتَ ${finalRes?.correctCount ?: 0} بَوَّابَاتٍ بِمَجْمُوعِ ${finalRes?.score ?: 0} نُقْطَةً",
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
