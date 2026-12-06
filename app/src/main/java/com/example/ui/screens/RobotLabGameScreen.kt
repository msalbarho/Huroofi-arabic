package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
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
import com.example.data.local.GameRecordEntity
import com.example.data.local.LearningAttemptEntity
import com.example.data.local.LetterProgressEntity
import com.example.data.local.SkillProgressEntity
import com.example.data.model.CharacterCompanion
import com.example.engine.MasteryCalculator
import com.example.engine.SkillType
import com.example.game.ArabicWordUtils
import com.example.game.EducationalGameEngine
import com.example.game.GameAttemptRecord
import com.example.game.GameChallengeKind
import com.example.game.GameCustomizationState
import com.example.game.GameOption
import com.example.game.GamePauseState
import com.example.game.GameResult
import com.example.game.GameSessionState
import com.example.game.GameType
import com.example.game.RobotAccessoryStyle
import com.example.game.RobotArmStyle
import com.example.game.RobotBodyStyle
import com.example.game.RobotColorPalette
import com.example.game.RobotDanceMove
import com.example.game.RobotEyeStyle
import com.example.game.RobotHeadStyle
import com.example.game.RobotLegStyle
import com.example.game.SavedRobotSpec
import com.example.handwriting.AdvancedHandwritingEngine
import com.example.handwriting.ArabicHandwritingCatalog
import com.example.handwriting.DrawnStroke
import com.example.handwriting.HandwritingEvaluationResult
import com.example.handwriting.HandwritingStage
import com.example.handwriting.LetterFormType
import com.example.handwriting.NormalizedPoint
import com.example.ui.components.ButtonStyle3D
import com.example.ui.components.Huroofi3DButton
import com.example.ui.components.HuroofiAnimatedBackground
import com.example.ui.components.HuroofiBackgroundVariant
import com.example.ui.components.HuroofiCartoonIllustration
import com.example.ui.components.HuroofiCelebrationOverlay
import com.example.ui.components.HuroofiGameHUD
import com.example.ui.components.HuroofiMascot
import com.example.ui.components.HuroofiPauseDialog
import com.example.ui.components.MascotMood
import com.example.ui.components.ModularRobotCanvas
import com.example.ui.components.RobotLabStageCanvas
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
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.roundToInt

private enum class RobotLabTab {
    MISSIONS,
    ASSEMBLY
}

private enum class RobotPartSlot(val id: String, val arabicLabel: String) {
    HEAD("head", "الرَّأْسُ"),
    BODY("body", "الْجِسْمُ"),
    EYES("eyes", "الْعُيُونُ"),
    ARMS("arms", "الْأَذْرُعُ"),
    LEGS("legs", "الْأَرْجُلُ"),
    ACCESSORY("accessory", "الْإِضَافَاتُ"),
    COLOR("color", "الْأَلْوَانُ")
}

@Composable
fun RobotLabGameScreen(
    stars: Int,
    onNavigateBack: () -> Unit,
    onRecordRoundAttempt: (attemptId: String, targetId: String, skillType: SkillType, isCorrect: Boolean, linkedLetterChar: String?) -> Unit,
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
    onRecordAttemptFull: ((GameAttemptRecord) -> Unit)? = null,
    onCompleteSessionResult: ((GameResult) -> Unit)? = null,
    onSaveOrUpdateRobot: (SavedRobotSpec) -> Unit = {},
    onSetActiveRobot: (SavedRobotSpec) -> Unit = {},
    onDeleteSavedRobot: (String) -> Unit = {},
    onRecordHandwritingAttempt: ((attemptId: String, evaluation: HandwritingEvaluationResult, assistanceUsed: Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val masteredCount = remember(lettersProgress) {
        lettersProgress.count { it.masteryPercent >= MasteryCalculator.MASTERY_THRESHOLD }
    }

    var session by remember {
        mutableStateOf(
            savedSession?.takeIf { !it.isCompleted && it.gameType == GameType.ROBOT_LABORATORY }
                ?.let { EducationalGameEngine.resumeSession(it) }
                ?: EducationalGameEngine.createSession(
                    gameType = GameType.ROBOT_LABORATORY,
                    lettersProgress = lettersProgress,
                    skillProgress = skillProgress,
                    recentAttempts = recentAttempts,
                    recentGames = recentGames,
                    challengeCount = 6,
                    environmentId = "robot_lab"
                )
        )
    }

    BackHandler {
        if (session.pauseState == GamePauseState.RUNNING && !session.isCompleted) {
            session = EducationalGameEngine.pauseSession(session)
            onSaveSession(session)
        } else {
            onNavigateBack()
        }
    }

    var activeTab by remember { mutableStateOf(RobotLabTab.MISSIONS) }
    var workingRobot by remember(customization.activeRobotSpec) {
        mutableStateOf(customization.activeRobotSpec)
    }
    var selectedPartSlot by remember { mutableStateOf(RobotPartSlot.HEAD) }
    var previewDanceMove by remember { mutableStateOf(workingRobot.favoriteAction) }
    var isPoweredUp by remember { mutableStateOf(false) }

    // Drag-and-drop onto holographic bay
    var draggingPartLabel by remember { mutableStateOf<String?>(null) }
    var draggingPartAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var dragRootPos by remember { mutableStateOf(Offset.Zero) }
    var bayRootPos by remember { mutableStateOf(Offset.Zero) }
    var baySize by remember { mutableStateOf(IntSize.Zero) }

    // Mission state
    var roundResolved by remember { mutableStateOf(false) }
    var feedbackBanner by remember { mutableStateOf<String?>(null) }
    var spelledRtlTokens by remember(session.currentChallengeIndex, session.sessionId) {
        mutableStateOf<List<String>>(emptyList())
    }
    var usedOptionIds by remember(session.currentChallengeIndex, session.sessionId) {
        mutableStateOf(emptySet<String>())
    }
    val drawnStrokes = remember(session.currentChallengeIndex, session.sessionId) {
        mutableStateListOf<DrawnStroke>()
    }
    var currentStrokePoints by remember(session.currentChallengeIndex, session.sessionId) {
        mutableStateOf<List<NormalizedPoint>>(emptyList())
    }
    var writingMistakes by remember(session.currentChallengeIndex, session.sessionId) {
        mutableIntStateOf(0)
    }

    var showGalleryDialog by remember { mutableStateOf(false) }
    var showSaveNameDialog by remember { mutableStateOf(false) }
    var robotNameInput by remember(workingRobot.robotId) { mutableStateOf(workingRobot.nameArabic) }
    var completionResult by remember { mutableStateOf<GameResult?>(null) }

    val activeChallenge = session.currentChallenge

    val animationsActive = LocalAnimationsActive.current
    val dancePhase = if (animationsActive && session.pauseState == GamePauseState.RUNNING) {
        val inf = rememberInfiniteTransition(label = "robot_dance")
        val p by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
            label = "robot_dance_phase"
        )
        p
    } else 0.15f

    LaunchedEffect(session.currentChallengeIndex, session.sessionId) {
        if (activeChallenge != null && session.pauseState == GamePauseState.RUNNING) {
            roundResolved = false
            isPoweredUp = false
            feedbackBanner = null
            val intro = if (session.currentChallengeIndex == 0) {
                (AudioCatalog.getClip("instruction_robot_lab")?.arabicScriptWithTashkeel ?: "") + " "
            } else ""
            onSpeak(intro + activeChallenge.target.spokenPromptArabic)
        }
    }

    DisposableEffect(Unit) {
        onDispose { onStopAudio() }
    }

    fun emitOutcome(records: List<GameAttemptRecord>) {
        records.forEach { rec ->
            if (onRecordAttemptFull != null) {
                onRecordAttemptFull(rec)
            } else {
                onRecordRoundAttempt(rec.attemptId, rec.targetId, rec.skillType, rec.isCorrect, rec.linkedLetterChar)
            }
        }
    }

    fun completeMissionRoundSuccess() {
        roundResolved = true
        isPoweredUp = true
        previewDanceMove = RobotDanceMove.DANCE
        onPlaySfx(SoundEffectType.ROBOT_POWER_UP)
        feedbackBanner = AudioCatalog.getClip("instruction_robot_power_up")?.arabicScriptWithTashkeel
            ?: "مُمْتَازٌ! شُحِنَ الرُّوبُوتُ بِنَجَاحٍ!"
        onSpeak(feedbackBanner ?: "")

        scope.launch {
            delay(1000L)
            val next = EducationalGameEngine.advanceChallenge(session)
            if (next.isCompleted) {
                val (doneState, res) = EducationalGameEngine.completeSession(next, stars, masteredCount)
                session = doneState
                completionResult = res
                if (onCompleteSessionResult != null) {
                    onCompleteSessionResult(res)
                } else {
                    onGameComplete(res.score, res.earnedStars, res.claimKey)
                }
            } else {
                session = next
                onSaveSession(next)
            }
        }
    }

    fun handleMissionOption(opt: GameOption) {
        if (roundResolved || session.pauseState != GamePauseState.RUNNING) return
        val ch = activeChallenge ?: return

        if (ch.kind == GameChallengeKind.ROBOT_SCREEN_SPELL_RTL) {
            val expected = ch.sequencePartsRightToLeft.getOrNull(spelledRtlTokens.size)
            val cleanPlaced = ArabicWordUtils.displayCarriageToken(opt.displayText)
            val cleanExpected = expected?.let { ArabicWordUtils.displayCarriageToken(it) }
            if (cleanExpected != null && cleanPlaced == cleanExpected && opt.id !in usedOptionIds) {
                onPlaySfx(SoundEffectType.ROBOT_PART_SNAP)
                usedOptionIds = usedOptionIds + opt.id
                spelledRtlTokens = spelledRtlTokens + opt.displayText
                if (spelledRtlTokens.size >= ch.sequencePartsRightToLeft.size) {
                    val outcome = EducationalGameEngine.submitAnswer(session, true)
                    session = outcome.updatedState
                    emitOutcome(outcome.attemptRecords)
                    completeMissionRoundSuccess()
                }
            } else {
                onPlaySfx(SoundEffectType.GENTLE_RETRY)
                val outcome = EducationalGameEngine.submitAnswer(session, false, confusedChar = opt.targetChar)
                session = outcome.updatedState
                emitOutcome(outcome.attemptRecords)
                feedbackBanner = ch.target.spokenHintArabic
                onSpeak(feedbackBanner ?: "")
            }
        } else {
            if (opt.isCorrect) {
                val outcome = EducationalGameEngine.submitAnswer(session, true)
                session = outcome.updatedState
                emitOutcome(outcome.attemptRecords)
                completeMissionRoundSuccess()
            } else {
                onPlaySfx(SoundEffectType.GENTLE_RETRY)
                val outcome = EducationalGameEngine.submitAnswer(session, false, confusedChar = opt.targetChar)
                session = outcome.updatedState
                emitOutcome(outcome.attemptRecords)
                feedbackBanner = ch.target.spokenHintArabic
                onSpeak(feedbackBanner ?: "")
            }
        }
    }

    fun evaluatePenWrite() {
        val ch = activeChallenge ?: return
        if (roundResolved || session.pauseState != GamePauseState.RUNNING) return
        val targetChar = ch.target.linkedLetterChar ?: "ب"
        val spec = ArabicHandwritingCatalog.getSpec(targetChar, LetterFormType.ISOLATED)
            ?: ArabicHandwritingCatalog.getSpec("ب", LetterFormType.ISOLATED)!!
        val strokesToEval = drawnStrokes.toList() +
            if (currentStrokePoints.isNotEmpty()) listOf(DrawnStroke(currentStrokePoints)) else emptyList()
        val eval = AdvancedHandwritingEngine.evaluate(
            spec = spec,
            drawnStrokes = strokesToEval,
            stage = HandwritingStage.FULL_TRACING,
            assistanceUsed = session.currentChallengeHintLevel,
            previousMistakes = writingMistakes
        )
        onRecordHandwritingAttempt?.invoke(
            "${session.sessionId}_robot_hw_${session.currentChallengeIndex}_${UUID.randomUUID().toString().take(4)}",
            eval,
            session.currentChallengeHintLevel
        )
        if (eval.isAccepted) {
            val outcome = EducationalGameEngine.submitAnswer(session, true)
            session = outcome.updatedState
            emitOutcome(outcome.attemptRecords)
            completeMissionRoundSuccess()
        } else {
            writingMistakes += 1
            onPlaySfx(SoundEffectType.GENTLE_RETRY)
            val outcome = EducationalGameEngine.submitAnswer(session, false, confusedChar = eval.detectedSimilarConfusion)
            session = outcome.updatedState
            emitOutcome(outcome.attemptRecords)
            feedbackBanner = eval.feedbackMessageAr
            onSpeak(eval.feedbackMessageAr)
        }
    }

    fun applyRobotUpdate(updated: SavedRobotSpec) {
        workingRobot = updated
        onSetActiveRobot(updated)
        onPlaySfx(SoundEffectType.ROBOT_PART_SNAP)
    }

    Box(modifier = modifier.fillMaxSize()) {
        HuroofiAnimatedBackground(variant = HuroofiBackgroundVariant.CASTLE_TWILIGHT)
        Image(
            painter = painterResource(id = R.drawable.img_robot_lab_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.22f)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HuroofiGameHUD(
                title = "مُخْتَبَرُ الرُّوبُوتِ",
                roundLabel = "مُهِمَّةٌ ${(session.currentChallengeIndex + 1).coerceAtMost(session.challenges.size)} / ${session.challenges.size}",
                score = session.score,
                stars = stars,
                onBack = {
                    if (!session.isCompleted) onSaveSession(session)
                    onNavigateBack()
                },
                onPause = {
                    session = EducationalGameEngine.pauseSession(session)
                    onSaveSession(session)
                },
                backTestTag = "robot_back",
                pauseTestTag = "robot_pause"
            )

            // Toolbar: Missions / Assembly Tabs + Gallery + Audio
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (activeTab == RobotLabTab.MISSIONS) DeepPurple else CardWhite,
                    border = BorderStroke(1.5.dp, DeepPurple),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { activeTab = RobotLabTab.MISSIONS }
                        .testTag("robot_mode_missions")
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.AutoFixHigh,
                            contentDescription = null,
                            tint = if (activeTab == RobotLabTab.MISSIONS) CardWhite else DeepPurple,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "التَّحَدِّيَاتُ",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (activeTab == RobotLabTab.MISSIONS) CardWhite else DeepPurple
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (activeTab == RobotLabTab.ASSEMBLY) SkyBlue else CardWhite,
                    border = BorderStroke(1.5.dp, SkyBlue),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { activeTab = RobotLabTab.ASSEMBLY }
                        .testTag("robot_mode_assembly")
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Build,
                            contentDescription = null,
                            tint = if (activeTab == RobotLabTab.ASSEMBLY) CardWhite else DeepBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "تَرْكِيبُ الرُّوبُوتِ",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (activeTab == RobotLabTab.ASSEMBLY) CardWhite else DeepBlue
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = MintLight,
                    border = BorderStroke(1.5.dp, FreshGreen),
                    modifier = Modifier
                        .size(48.dp)
                        .clickable { showGalleryDialog = true }
                        .testTag("robot_gallery_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.SmartToy, contentDescription = "مَعْرِضُ الرُّوبُوتَاتِ", tint = DarkGreen, modifier = Modifier.size(22.dp))
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = SkyBlueLight,
                    border = BorderStroke(1.5.dp, SkyBlue),
                    modifier = Modifier
                        .size(48.dp)
                        .clickable { activeChallenge?.let { onSpeak(it.target.spokenPromptArabic) } }
                        .testTag("robot_speak")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.VolumeUp, contentDescription = "إِعَادَةُ الصَّوْتِ", tint = DeepBlue, modifier = Modifier.size(22.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Glowing Holographic Assembly Stage + Robo Mentor
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color(0xFF0F172A),
                shadowElevation = 8.dp,
                border = BorderStroke(3.dp, GoldBevelMid),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(205.dp)
                    .onGloballyPositioned { coords ->
                        bayRootPos = coords.positionInRoot()
                        baySize = coords.size
                    }
                    .testTag("robot_stage_bay")
            ) {
                RobotLabStageCanvas(
                    ambientPhase = dancePhase,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Original Robo Mentor in corner guiding child
                        HuroofiMascot(
                            companion = CharacterCompanion.ROBOT,
                            mood = if (roundResolved || isPoweredUp) MascotMood.CELEBRATING else MascotMood.HAPPY,
                            size = 54.dp,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(10.dp)
                        )

                        // Child's custom modular robot centered on holographic pad
                        ModularRobotCanvas(
                            spec = workingRobot,
                            danceMove = previewDanceMove,
                            dancePhase = dancePhase,
                            highlightSlot = if (activeTab == RobotLabTab.ASSEMBLY) selectedPartSlot.id else null,
                            isPoweredUp = isPoweredUp || roundResolved,
                            modifier = Modifier
                                .size(170.dp)
                                .align(Alignment.Center)
                        )

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CreamCardTop.copy(alpha = 0.94f),
                            border = BorderStroke(1.5.dp, GoldBevelMid),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = workingRobot.nameArabic,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepBlue,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            if (!feedbackBanner.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (roundResolved) MintLight else ButtonGoldTop.copy(alpha = 0.24f),
                    border = BorderStroke(1.5.dp, if (roundResolved) FreshGreen else ButtonGoldTop),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = feedbackBanner!!,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (roundResolved) DarkGreen else DeepBlue,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (activeTab == RobotLabTab.ASSEMBLY) {
                // MODULAR ROBOT DESIGNER & GALLERY SAVE
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = CreamCardTop,
                    shadowElevation = 7.dp,
                    border = BorderStroke(2.5.dp, GoldBevelMid),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .background(Brush.verticalGradient(listOf(CreamCardTop, CreamCardBottom)))
                            .padding(14.dp)
                    ) {
                        Text(
                            text = "صَمِّمْ رُوبُوتَكَ (انْقُرْ أَوِ اسْحَبِ الْقِطْعَةَ لِلْمِنَصَّةِ):",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepBlue
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        // Slot Category Pills
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("robot_slot_tabs_row")
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            RobotPartSlot.values().forEach { slot ->
                                val active = slot == selectedPartSlot
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (active) DeepPurple else Color(0xFFF1F5F9),
                                    modifier = Modifier
                                        .clickable { selectedPartSlot = slot }
                                        .testTag("robot_slot_tab_${slot.id}")
                                ) {
                                    Text(
                                        text = slot.arabicLabel,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (active) CardWhite else DeepBlue,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Modular Parts Picker (Tap or Long-Press Drag onto Holographic Bay)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("robot_parts_row")
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            when (selectedPartSlot) {
                                RobotPartSlot.HEAD -> RobotHeadStyle.values().forEach { head ->
                                    val unlocked = EducationalGameEngine.isRobotHeadUnlocked(head, stars, masteredCount)
                                    ModularPartChip(
                                        label = head.arabicName,
                                        unlocked = unlocked,
                                        selected = workingRobot.headStyle == head,
                                        testTag = "robot_part_${head.id}",
                                        onApply = { applyRobotUpdate(workingRobot.copy(headStyle = head)) },
                                        onStartDrag = { pos ->
                                            draggingPartLabel = head.arabicName
                                            draggingPartAction = { applyRobotUpdate(workingRobot.copy(headStyle = head)) }
                                            dragRootPos = pos
                                        },
                                        onMoveDrag = { delta -> dragRootPos += delta },
                                        onEndDrag = {
                                            if (isInsideBay(dragRootPos, bayRootPos, baySize)) draggingPartAction?.invoke()
                                            draggingPartLabel = null
                                            draggingPartAction = null
                                        }
                                    )
                                }
                                RobotPartSlot.BODY -> RobotBodyStyle.values().forEach { body ->
                                    val unlocked = EducationalGameEngine.isRobotBodyUnlocked(body, stars, masteredCount)
                                    ModularPartChip(
                                        label = body.arabicName,
                                        unlocked = unlocked,
                                        selected = workingRobot.bodyStyle == body,
                                        testTag = "robot_part_${body.id}",
                                        onApply = { applyRobotUpdate(workingRobot.copy(bodyStyle = body)) },
                                        onStartDrag = { pos ->
                                            draggingPartLabel = body.arabicName
                                            draggingPartAction = { applyRobotUpdate(workingRobot.copy(bodyStyle = body)) }
                                            dragRootPos = pos
                                        },
                                        onMoveDrag = { delta -> dragRootPos += delta },
                                        onEndDrag = {
                                            if (isInsideBay(dragRootPos, bayRootPos, baySize)) draggingPartAction?.invoke()
                                            draggingPartLabel = null
                                            draggingPartAction = null
                                        }
                                    )
                                }
                                RobotPartSlot.EYES -> RobotEyeStyle.values().forEach { eye ->
                                    val unlocked = EducationalGameEngine.isRobotEyeUnlocked(eye, stars)
                                    ModularPartChip(
                                        label = eye.arabicName,
                                        unlocked = unlocked,
                                        selected = workingRobot.eyeStyle == eye,
                                        testTag = "robot_part_${eye.id}",
                                        onApply = { applyRobotUpdate(workingRobot.copy(eyeStyle = eye)) },
                                        onStartDrag = { pos ->
                                            draggingPartLabel = eye.arabicName
                                            draggingPartAction = { applyRobotUpdate(workingRobot.copy(eyeStyle = eye)) }
                                            dragRootPos = pos
                                        },
                                        onMoveDrag = { delta -> dragRootPos += delta },
                                        onEndDrag = {
                                            if (isInsideBay(dragRootPos, bayRootPos, baySize)) draggingPartAction?.invoke()
                                            draggingPartLabel = null
                                            draggingPartAction = null
                                        }
                                    )
                                }
                                RobotPartSlot.ARMS -> RobotArmStyle.values().forEach { arm ->
                                    val unlocked = EducationalGameEngine.isRobotArmUnlocked(arm, stars)
                                    ModularPartChip(
                                        label = arm.arabicName,
                                        unlocked = unlocked,
                                        selected = workingRobot.armStyle == arm,
                                        testTag = "robot_part_${arm.id}",
                                        onApply = { applyRobotUpdate(workingRobot.copy(armStyle = arm)) },
                                        onStartDrag = { pos ->
                                            draggingPartLabel = arm.arabicName
                                            draggingPartAction = { applyRobotUpdate(workingRobot.copy(armStyle = arm)) }
                                            dragRootPos = pos
                                        },
                                        onMoveDrag = { delta -> dragRootPos += delta },
                                        onEndDrag = {
                                            if (isInsideBay(dragRootPos, bayRootPos, baySize)) draggingPartAction?.invoke()
                                            draggingPartLabel = null
                                            draggingPartAction = null
                                        }
                                    )
                                }
                                RobotPartSlot.LEGS -> RobotLegStyle.values().forEach { leg ->
                                    val unlocked = EducationalGameEngine.isRobotLegUnlocked(leg, stars)
                                    ModularPartChip(
                                        label = leg.arabicName,
                                        unlocked = unlocked,
                                        selected = workingRobot.legStyle == leg,
                                        testTag = "robot_part_${leg.id}",
                                        onApply = { applyRobotUpdate(workingRobot.copy(legStyle = leg)) },
                                        onStartDrag = { pos ->
                                            draggingPartLabel = leg.arabicName
                                            draggingPartAction = { applyRobotUpdate(workingRobot.copy(legStyle = leg)) }
                                            dragRootPos = pos
                                        },
                                        onMoveDrag = { delta -> dragRootPos += delta },
                                        onEndDrag = {
                                            if (isInsideBay(dragRootPos, bayRootPos, baySize)) draggingPartAction?.invoke()
                                            draggingPartLabel = null
                                            draggingPartAction = null
                                        }
                                    )
                                }
                                RobotPartSlot.ACCESSORY -> RobotAccessoryStyle.values().forEach { acc ->
                                    val unlocked = EducationalGameEngine.isRobotAccessoryUnlocked(acc, stars)
                                    ModularPartChip(
                                        label = acc.arabicName,
                                        unlocked = unlocked,
                                        selected = workingRobot.accessoryStyle == acc,
                                        testTag = "robot_part_${acc.id}",
                                        onApply = { applyRobotUpdate(workingRobot.copy(accessoryStyle = acc)) },
                                        onStartDrag = { pos ->
                                            draggingPartLabel = acc.arabicName
                                            draggingPartAction = { applyRobotUpdate(workingRobot.copy(accessoryStyle = acc)) }
                                            dragRootPos = pos
                                        },
                                        onMoveDrag = { delta -> dragRootPos += delta },
                                        onEndDrag = {
                                            if (isInsideBay(dragRootPos, bayRootPos, baySize)) draggingPartAction?.invoke()
                                            draggingPartLabel = null
                                            draggingPartAction = null
                                        }
                                    )
                                }
                                RobotPartSlot.COLOR -> RobotColorPalette.values().forEach { pal ->
                                    val unlocked = EducationalGameEngine.isRobotPaletteUnlocked(pal, stars)
                                    val selected = workingRobot.colorPalette == pal
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = Color(pal.primaryHex).copy(alpha = if (unlocked) 0.22f else 0.10f),
                                        border = BorderStroke(
                                            2.dp,
                                            if (selected) Color(pal.secondaryHex) else Color(pal.primaryHex)
                                        ),
                                        modifier = Modifier
                                            .clickable(enabled = unlocked) {
                                                applyRobotUpdate(workingRobot.copy(colorPalette = pal))
                                            }
                                            .testTag("robot_part_${pal.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(20.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(pal.primaryHex))
                                            )
                                            Text(
                                                text = pal.arabicName,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (unlocked) DeepBlue else Color(0xFF94A3B8)
                                            )
                                            if (!unlocked) {
                                                Icon(Icons.Default.Lock, contentDescription = "مُقْفَلٌ", tint = Color(0xFF94A3B8), modifier = Modifier.size(14.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Dance / Walk / Wave / Jump Motion Tester
                        Text(
                            text = "جَرِّبْ حَرَكَةَ الرُّوبُوتِ:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepPurple
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            RobotDanceMove.values().forEach { move ->
                                val selected = previewDanceMove == move
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) MintLight else Color(0xFFF8FAFC),
                                    border = BorderStroke(1.5.dp, if (selected) FreshGreen else SkyBlueLight),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            previewDanceMove = move
                                            applyRobotUpdate(workingRobot.copy(favoriteAction = move))
                                            onPlaySfx(SoundEffectType.ROBOT_POWER_UP)
                                        }
                                        .testTag("robot_dance_${move.id}")
                                ) {
                                    Text(
                                        text = move.arabicLabel,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (selected) DarkGreen else DeepBlue,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Huroofi3DButton(
                            text = "حَفْظُ الرُّوبُوتِ فِي الْمَعْرِضِ",
                            icon = Icons.Default.Save,
                            onClick = {
                                robotNameInput = workingRobot.nameArabic
                                showSaveNameDialog = true
                            },
                            style = ButtonStyle3D.GREEN,
                            height = 48.dp,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "robot_save_button"
                        )
                    }
                }
            } else if (activeChallenge != null) {
                // EDUCATIONAL MISSIONS TAB (7 challenge modes)
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = CreamCardTop,
                    shadowElevation = 7.dp,
                    border = BorderStroke(2.5.dp, GoldBevelMid),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .background(Brush.verticalGradient(listOf(CreamCardTop, CreamCardBottom)))
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = activeChallenge.kind.arabicLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepPurple
                            )
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ButtonGoldTop.copy(alpha = 0.25f),
                                modifier = Modifier
                                    .clickable {
                                        session = EducationalGameEngine.requestHint(session)
                                        onPlaySfx(SoundEffectType.HINT)
                                        feedbackBanner = activeChallenge.target.spokenHintArabic
                                        onSpeak(feedbackBanner ?: "")
                                    }
                                    .testTag("robot_hint")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Lightbulb, contentDescription = "تَلْمِيحٌ", tint = AmberDark, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("تَلْمِيحٌ", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = AmberDark)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = activeChallenge.promptTitleAr,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepBlue,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = activeChallenge.target.spokenPromptArabic,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextDark,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        when (activeChallenge.kind) {
                            GameChallengeKind.ROBOT_PEN_WRITE -> {
                                val targetChar = activeChallenge.target.linkedLetterChar ?: "ب"
                                val spec = remember(targetChar) {
                                    ArabicHandwritingCatalog.getSpec(targetChar, LetterFormType.ISOLATED)
                                        ?: ArabicHandwritingCatalog.getSpec("ب", LetterFormType.ISOLATED)!!
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(190.dp)
                                        .clip(RoundedCornerShape(22.dp))
                                        .background(Color(0xFF0F172A))
                                        .border(2.dp, SkyBlue, RoundedCornerShape(22.dp))
                                        .pointerInput(activeChallenge.challengeId) {
                                            detectDragGestures(
                                                onDragStart = { start ->
                                                    val nx = (start.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                                    val ny = (start.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                                                    currentStrokePoints = listOf(NormalizedPoint(nx, ny))
                                                },
                                                onDrag = { change, _ ->
                                                    change.consume()
                                                    val nx = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                                    val ny = (change.position.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                                                    currentStrokePoints = currentStrokePoints + NormalizedPoint(nx, ny)
                                                },
                                                onDragEnd = {
                                                    if (currentStrokePoints.isNotEmpty()) {
                                                        drawnStrokes.add(DrawnStroke(currentStrokePoints))
                                                        currentStrokePoints = emptyList()
                                                    }
                                                },
                                                onDragCancel = { currentStrokePoints = emptyList() }
                                            )
                                        }
                                        .pointerInput("tap_${activeChallenge.challengeId}") {
                                            detectTapGestures { tap ->
                                                val nx = (tap.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                                val ny = (tap.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                                                drawnStrokes.add(DrawnStroke(listOf(NormalizedPoint(nx, ny))))
                                            }
                                        }
                                        .testTag("robot_hw_canvas")
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        spec.bodyStrokes.forEach { guide ->
                                            if (guide.points.size >= 2) {
                                                val p = Path().apply {
                                                    val f = guide.points.first()
                                                    moveTo(f.x * size.width, f.y * size.height)
                                                    guide.points.drop(1).forEach { pt ->
                                                        lineTo(pt.x * size.width, pt.y * size.height)
                                                    }
                                                }
                                                drawPath(
                                                    p,
                                                    Color(0xFF38BDF8).copy(alpha = 0.35f),
                                                    style = Stroke(18f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                                )
                                            }
                                            guide.points.firstOrNull()?.let { start ->
                                                drawCircle(FreshGreen, radius = 12f, center = Offset(start.x * size.width, start.y * size.height))
                                            }
                                        }
                                        spec.dots.forEach { d ->
                                            drawCircle(WarmOrange.copy(alpha = 0.55f), radius = 12f, center = Offset(d.x * size.width, d.y * size.height))
                                        }
                                        val allStrokes = drawnStrokes.toList() +
                                            if (currentStrokePoints.isNotEmpty()) listOf(DrawnStroke(currentStrokePoints)) else emptyList()
                                        allStrokes.forEach { st ->
                                            if (st.points.size == 1) {
                                                val pt = st.points.first()
                                                drawCircle(Color(0xFF67E8F9), radius = 12f, center = Offset(pt.x * size.width, pt.y * size.height))
                                            } else if (st.points.size >= 2) {
                                                val p = Path().apply {
                                                    val f = st.points.first()
                                                    moveTo(f.x * size.width, f.y * size.height)
                                                    st.points.drop(1).forEach { pt -> lineTo(pt.x * size.width, pt.y * size.height) }
                                                }
                                                drawPath(p, Color(0xFF67E8F9), style = Stroke(14f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Huroofi3DButton(
                                        text = "مَسْحٌ",
                                        icon = Icons.Default.Refresh,
                                        onClick = {
                                            drawnStrokes.clear()
                                            currentStrokePoints = emptyList()
                                        },
                                        style = ButtonStyle3D.PURPLE,
                                        height = 48.dp,
                                        modifier = Modifier.weight(0.42f),
                                        testTag = "robot_hw_clear"
                                    )
                                    Huroofi3DButton(
                                        text = "تَحَقَّقْ",
                                        icon = Icons.Default.CheckCircle,
                                        onClick = { evaluatePenWrite() },
                                        style = ButtonStyle3D.GREEN,
                                        height = 48.dp,
                                        modifier = Modifier.weight(0.58f),
                                        testTag = "robot_hw_check"
                                    )
                                }
                            }

                            GameChallengeKind.ROBOT_SCREEN_SPELL_RTL -> {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        for (slotIdx in activeChallenge.sequencePartsRightToLeft.indices) {
                                            val filled = spelledRtlTokens.getOrNull(slotIdx)
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = if (filled != null) MintLight else Color(0xFF1E293B),
                                                border = BorderStroke(2.dp, if (filled != null) FreshGreen else SkyBlue),
                                                modifier = Modifier.size(48.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = filled ?: "؟",
                                                        fontSize = 20.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = if (filled != null) DarkGreen else CardWhite
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    activeChallenge.options.forEachIndexed { idx, opt ->
                                        val isUsed = opt.id in usedOptionIds
                                        Surface(
                                            shape = RoundedCornerShape(18.dp),
                                            color = if (isUsed) MintLight else CreamCardTop,
                                            shadowElevation = if (isUsed) 2.dp else 5.dp,
                                            border = BorderStroke(2.5.dp, if (isUsed) FreshGreen else GoldBevelMid),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(68.dp)
                                                .clickable(enabled = !isUsed && !roundResolved) { handleMissionOption(opt) }
                                                .testTag("robot_opt_$idx")
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .then(
                                                        if (!isUsed) {
                                                            Modifier.background(Brush.verticalGradient(listOf(CreamCardTop, CreamCardBottom)))
                                                        } else Modifier
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = opt.displayText,
                                                    fontSize = 24.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = DeepBlue
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            else -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    activeChallenge.options.forEachIndexed { idx, opt ->
                                        val isHighlighted = session.currentChallengeHintLevel > 0 && opt.isCorrect
                                        Surface(
                                            shape = RoundedCornerShape(20.dp),
                                            color = if (isHighlighted) ButtonGoldTop.copy(alpha = 0.28f) else CreamCardTop,
                                            shadowElevation = 6.dp,
                                            border = BorderStroke(2.5.dp, if (isHighlighted) GoldBevelDark else GoldBevelMid),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(114.dp)
                                                .clickable(enabled = !roundResolved) { handleMissionOption(opt) }
                                                .testTag("robot_opt_$idx")
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .then(
                                                        if (!isHighlighted) {
                                                            Modifier.background(Brush.verticalGradient(listOf(CreamCardTop, CreamCardBottom)))
                                                        } else Modifier
                                                    )
                                                    .padding(8.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                if (!opt.illustrationKey.isNullOrBlank()) {
                                                    HuroofiCartoonIllustration(
                                                        key = opt.illustrationKey,
                                                        contentDescription = opt.displayText,
                                                        modifier = Modifier.size(44.dp),
                                                        preferPhoto = false
                                                    )
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                }
                                                Text(
                                                    text = opt.displayText,
                                                    fontSize = if (opt.displayText.length <= 3) 26.sp else 16.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = DeepBlue,
                                                    textAlign = TextAlign.Center
                                                )
                                                if (!opt.subText.isNullOrBlank()) {
                                                    Text(
                                                        text = opt.subText,
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = DeepPurple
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
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Drag Ghost
        draggingPartLabel?.let { label ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CardWhite,
                shadowElevation = 10.dp,
                border = BorderStroke(2.dp, SkyBlue),
                modifier = Modifier.offset {
                    IntOffset(
                        (dragRootPos.x - 45f).roundToInt(),
                        (dragRootPos.y - 25f).roundToInt()
                    )
                }
            ) {
                Text(
                    text = label,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepBlue,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        if (showSaveNameDialog) {
            SaveRobotDialog(
                nameValue = robotNameInput,
                onNameChange = { robotNameInput = it },
                onSaveNew = {
                    val trimmed = robotNameInput.trim().ifBlank { "رُوبُوتِي الْجَمِيلُ" }
                    val newSpec = workingRobot.copy(
                        robotId = "robot_${UUID.randomUUID().toString().take(8)}",
                        nameArabic = trimmed
                    )
                    workingRobot = newSpec
                    onSaveOrUpdateRobot(newSpec)
                    showSaveNameDialog = false
                    feedbackBanner = "تَمَّ حَفْظُ «$trimmed» فِي مَعْرِضِ الرُّوبُوتَاتِ!"
                },
                onUpdateExisting = {
                    val trimmed = robotNameInput.trim().ifBlank { "رُوبُوتِي الْجَمِيلُ" }
                    val updated = workingRobot.copy(nameArabic = trimmed)
                    workingRobot = updated
                    onSaveOrUpdateRobot(updated)
                    showSaveNameDialog = false
                    feedbackBanner = "تَمَّ تَحْدِيثُ «$trimmed» فِي الْمَعْرِضِ!"
                },
                onDismiss = { showSaveNameDialog = false }
            )
        }

        if (showGalleryDialog) {
            RobotGalleryDialog(
                robots = customization.savedRobots,
                activeRobotId = workingRobot.robotId,
                onLoadRobot = { spec ->
                    workingRobot = spec
                    previewDanceMove = spec.favoriteAction
                    onSetActiveRobot(spec)
                    activeTab = RobotLabTab.ASSEMBLY
                    showGalleryDialog = false
                },
                onDeleteRobot = onDeleteSavedRobot,
                onDismiss = { showGalleryDialog = false }
            )
        }

        HuroofiPauseDialog(
            visible = session.pauseState == GamePauseState.PAUSED && completionResult == null,
            gameTitle = "مُخْتَبَرُ الرُّوبُوتِ",
            onResume = {
                session = EducationalGameEngine.resumeSession(session)
                onSaveSession(session)
            },
            onRestart = {
                onClearSession()
                completionResult = null
                session = EducationalGameEngine.createSession(
                    gameType = GameType.ROBOT_LABORATORY,
                    lettersProgress = lettersProgress,
                    skillProgress = skillProgress,
                    recentAttempts = recentAttempts,
                    recentGames = recentGames,
                    challengeCount = 6,
                    environmentId = "robot_lab"
                )
            },
            onExit = {
                if (!session.isCompleted) onSaveSession(session)
                onNavigateBack()
            }
        )

        HuroofiCelebrationOverlay(
            visible = completionResult != null,
            title = "مُخْتَرِعُ الرُّوبُوتَاتِ الذَّكِيُّ!",
            subtitle = "بَرْمَجْتَ الرُّوبُوتَ وَأَكْمَلْتَ تَحَدِّيَاتِ الْمُخْتَبَرِ!",
            earnedStars = completionResult?.earnedStars ?: 0,
            companion = CharacterCompanion.ROBOT,
            unlockedBadges = completionResult?.rewardEvent?.unlockedCosmetics?.map { it.titleArabic } ?: emptyList(),
            onPlayAgain = {
                onClearSession()
                completionResult = null
                session = EducationalGameEngine.createSession(
                    gameType = GameType.ROBOT_LABORATORY,
                    lettersProgress = lettersProgress,
                    skillProgress = skillProgress,
                    recentAttempts = recentAttempts,
                    recentGames = recentGames,
                    challengeCount = 6,
                    environmentId = "robot_lab"
                )
            },
            onDismiss = {
                completionResult = null
                onNavigateBack()
            }
        )
    }
}

private fun isInsideBay(pos: Offset, bayPos: Offset, baySize: IntSize): Boolean {
    if (baySize.width <= 0 || baySize.height <= 0) return false
    return pos.x in bayPos.x..(bayPos.x + baySize.width) &&
        pos.y in bayPos.y..(bayPos.y + baySize.height)
}

@Composable
private fun ModularPartChip(
    label: String,
    unlocked: Boolean,
    selected: Boolean,
    testTag: String,
    onApply: () -> Unit,
    onStartDrag: (Offset) -> Unit,
    onMoveDrag: (Offset) -> Unit,
    onEndDrag: () -> Unit
) {
    var rootPos by remember { mutableStateOf(Offset.Zero) }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = when {
            !unlocked -> Color(0xFFF1F5F9)
            selected -> MintLight
            else -> CardWhite
        },
        border = BorderStroke(
            2.dp,
            if (selected) FreshGreen else if (unlocked) SkyBlue else Color(0xFFCBD5E1)
        ),
        modifier = Modifier
            .onGloballyPositioned { rootPos = it.positionInRoot() }
            .pointerInput(label, unlocked) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { start -> if (unlocked) onStartDrag(rootPos + start) },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        onMoveDrag(dragAmount)
                    },
                    onDragEnd = { onEndDrag() },
                    onDragCancel = { onEndDrag() }
                )
            }
            .clickable(enabled = unlocked, onClick = onApply)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (unlocked) DeepBlue else Color(0xFF64748B)
            )
            if (!unlocked) {
                Icon(Icons.Default.Lock, contentDescription = "مُقْفَلٌ", tint = Color(0xFF94A3B8), modifier = Modifier.size(14.dp))
            } else if (selected) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = FreshGreen, modifier = Modifier.size(15.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SaveRobotDialog(
    nameValue: String,
    onNameChange: (String) -> Unit,
    onSaveNew: () -> Unit,
    onUpdateExisting: () -> Unit,
    onDismiss: () -> Unit
) {
    val presetNames = listOf("رُوبُو النَّجْمِ", "الْبَطَلُ الْآلِيُّ", "صَدِيقُ الْحُرُوفِ")
    BasicAlertDialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("robot_save_dialog"),
            shape = RoundedCornerShape(28.dp),
            color = CardWhite,
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "احْفَظْ رُوبُوتَكَ فِي الْمَعْرِضِ",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepBlue
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = nameValue,
                    onValueChange = onNameChange,
                    label = { Text("اسْمُ الرُّوبُوتِ") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("robot_name_input")
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presetNames.forEach { preset ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SkyBlueLight,
                            modifier = Modifier.clickable { onNameChange(preset) }
                        ) {
                            Text(
                                text = preset,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepBlue,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Huroofi3DButton(
                    text = "حَفْظٌ كَرُوبُوتٍ جَدِيدٍ",
                    onClick = onSaveNew,
                    style = ButtonStyle3D.GREEN,
                    height = 48.dp,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "robot_save_confirm"
                )
                Spacer(modifier = Modifier.height(8.dp))
                Huroofi3DButton(
                    text = "تَحْدِيثُ الرُّوبُوتِ الْحَالِيِّ",
                    onClick = onUpdateExisting,
                    style = ButtonStyle3D.BLUE,
                    height = 46.dp,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "robot_update_confirm"
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RobotGalleryDialog(
    robots: List<SavedRobotSpec>,
    activeRobotId: String,
    onLoadRobot: (SavedRobotSpec) -> Unit,
    onDeleteRobot: (String) -> Unit,
    onDismiss: () -> Unit
) {
    BasicAlertDialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("robot_gallery_dialog"),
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
                Text(
                    text = "مَعْرِضُ الرُّوبُوتَاتِ (${robots.size})",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepBlue
                )
                Spacer(modifier = Modifier.height(10.dp))
                if (robots.isEmpty()) {
                    Text(
                        text = "لَمْ تَحْفَظْ أَيَّ رُوبُوتٍ بَعْدُ! ادْخُلْ إِلَى تَرْكِيبِ الرُّوبُوتِ وَصَمِّمْ أَوَّلَ رُوبُوتٍ لَكَ!",
                        fontSize = 13.sp,
                        color = TextDark,
                        textAlign = TextAlign.Center
                    )
                } else {
                    robots.forEach { spec ->
                        val isActive = spec.robotId == activeRobotId
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (isActive) MintLight else Color(0xFFF8FAFC),
                            border = BorderStroke(1.5.dp, if (isActive) FreshGreen else SkyBlueLight),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable { onLoadRobot(spec) }
                                .testTag("gallery_robot_${spec.robotId}")
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    ModularRobotCanvas(
                                        spec = spec,
                                        danceMove = spec.favoriteAction,
                                        dancePhase = 0.25f,
                                        modifier = Modifier.size(56.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(spec.nameArabic, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = DeepBlue)
                                        Text(
                                            text = "${spec.headStyle.arabicName} • ${spec.colorPalette.arabicName}",
                                            fontSize = 11.sp,
                                            color = DarkGreen
                                        )
                                    }
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFFFEE2E2),
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clickable { onDeleteRobot(spec.robotId) }
                                        .testTag("delete_robot_${spec.robotId}")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.Delete, contentDescription = "حَذْفٌ", tint = Color(0xFFDC2626), modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Huroofi3DButton(
                    text = "إِغْلَاقٌ",
                    onClick = onDismiss,
                    style = ButtonStyle3D.PURPLE,
                    height = 48.dp,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "robot_gallery_done"
                )
            }
        }
    }
}
