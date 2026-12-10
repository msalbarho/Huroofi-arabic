package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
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
import com.example.handwriting.AdvancedHandwritingEngine
import com.example.handwriting.ArabicHandwritingCatalog
import com.example.handwriting.DrawnStroke
import com.example.handwriting.HandwritingEvaluationResult
import com.example.handwriting.HandwritingStage
import com.example.handwriting.LetterFormType
import com.example.handwriting.NormalizedPoint
import com.example.ui.components.ButtonStyle3D
import com.example.ui.components.Huroofi3DButton
import com.example.ui.components.HuroofiCelebrationOverlay
import com.example.ui.components.HuroofiPauseDialog
import com.example.ui.components.HuroofiStarCounter
import com.example.ui.components.displayGraphemeCount
import com.example.ui.theme.LocalAnimationsActive
import com.example.ui.theme.LocalReduceMotion
import com.example.ui.theme.LocalReduceVisualEffects
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import com.example.game.RobotAccessoryStyle
import com.example.game.RobotArmStyle
import com.example.game.RobotBodyStyle
import com.example.game.RobotColorPalette
import com.example.game.RobotDanceMove
import com.example.game.RobotEyeStyle
import com.example.game.RobotHeadStyle
import com.example.game.RobotLegStyle
import com.example.game.SavedRobotSpec
import com.example.ui.components.HuroofiCartoonIllustration
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.MintLight
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark
import kotlin.math.PI
import kotlin.math.sin

// G15 – Robot Lab rebuilt as a soft-lit 3D cartoon lab (Phase04 robot parts, Robo sprites, Word Train HUD identity).
// All game logic (missions, battery charging, assembly, saving robots, rewards) is kept; only the presentation changed.

private val RlNavy = Color(0xFF30465E)
private val RlCream = Color(0xFFFFF8EB)
private val RlGold = Color(0xFFF5D78E)
private val RlSky = Color(0xFFA8D8F0)
private val RlMint = Color(0xFF8CCBA0)
private val RlPink = Color(0xFFF3BDD1)
private val RlPeach = Color(0xFFF4BC94)
private val RlLav = Color(0xFFC6B5E8)
private val RlBlue = Color(0xFF4A9BD6)
private val RlGreen = Color(0xFF3FA66B)
private val RlOrange = Color(0xFFF08A3C)

private enum class RobotLabTab {
    MISSIONS,
    ASSEMBLY
}

private enum class RobotPartSlot(val id: String, val arabicLabel: String) {
    HEAD("head", "الرَّأْسُ"),
    BODY("body", "الْجِسْمُ"),
    EYES("eyes", "الْعُيُونُ"),
    ARMS("arms", "الْأَذْرُعُ"),
    LEGS("legs", "الْأَرْجُلُ"),
    ACCESSORY("accessory", "الْإِضَافَاتُ"),
    COLOR("color", "الْأَلْوَانُ")
}

/** Part order used when the robot is (re)built during missions. */
private const val PART_LEGS = 0
private const val PART_BODY = 1
private const val PART_ARM_L = 2
private const val PART_ARM_R = 3
private const val PART_HEAD = 4
private const val PART_ACC = 5

private fun headArt(h: RobotHeadStyle): Int = when (h) {
    RobotHeadStyle.ROUND_BOT -> R.drawable.robot_head_round
    RobotHeadStyle.CUBE_VISOR -> R.drawable.robot_head_cube
    RobotHeadStyle.STAR_DOME -> R.drawable.robot_head_star
    RobotHeadStyle.CAT_BOT -> R.drawable.robot_head_cat
}

/** face screen centre-y, width, height as fractions of the head image */
private fun headFace(h: RobotHeadStyle): FloatArray = when (h) {
    RobotHeadStyle.ROUND_BOT -> floatArrayOf(0.655f, 0.66f, 0.36f)
    RobotHeadStyle.CUBE_VISOR -> floatArrayOf(0.50f, 0.64f, 0.34f)
    RobotHeadStyle.STAR_DOME -> floatArrayOf(0.69f, 0.68f, 0.36f)
    RobotHeadStyle.CAT_BOT -> floatArrayOf(0.625f, 0.68f, 0.40f)
}

private fun bodyArt(b: RobotBodyStyle): Int = when (b) {
    RobotBodyStyle.COMPACT_CORE -> R.drawable.robot_body_box
    RobotBodyStyle.HEART_PANEL -> R.drawable.robot_body_heart
    RobotBodyStyle.ROCKET_CHEST -> R.drawable.robot_body_capsule
    RobotBodyStyle.ARMOR_BOT -> R.drawable.robot_body_barrel
}

private fun armArt(a: RobotArmStyle): Int = when (a) {
    RobotArmStyle.CLAW_ARMS, RobotArmStyle.ROCKET_FINS -> R.drawable.robot_arm_claw
    RobotArmStyle.SPRING_HANDS, RobotArmStyle.PAINT_ARMS -> R.drawable.robot_arm_mitten
}

private fun armTint(a: RobotArmStyle): Color? = when (a) {
    RobotArmStyle.ROCKET_FINS -> Color(0xFFF08A3C)
    RobotArmStyle.PAINT_ARMS -> Color(0xFFE879A9)
    else -> null
}

private fun legArt(l: RobotLegStyle): Int = when (l) {
    RobotLegStyle.BOOTS, RobotLegStyle.SPRING_FEET -> R.drawable.robot_legs_walker
    RobotLegStyle.TURBO_WHEELS, RobotLegStyle.HOVER_JETS -> R.drawable.robot_legs_wheels
}

private fun legTint(l: RobotLegStyle): Color? = when (l) {
    RobotLegStyle.SPRING_FEET -> Color(0xFF3FA66B)
    RobotLegStyle.HOVER_JETS -> Color(0xFF8B7FD6)
    else -> null
}

private fun accArt(a: RobotAccessoryStyle): Int? = when (a) {
    RobotAccessoryStyle.ANTENNA_STAR, RobotAccessoryStyle.CROWN_CAP -> R.drawable.robot_acc_antenna
    RobotAccessoryStyle.JET_WINGS -> R.drawable.robot_module
    RobotAccessoryStyle.CAPE -> R.drawable.robot_acc_bowtie
    RobotAccessoryStyle.NONE -> null
}

private fun Color.lerpTo(o: Color, t: Float) = Color(
    red + (o.red - red) * t, green + (o.green - green) * t, blue + (o.blue - blue) * t, 1f
)

@Composable
fun RobotLabGameScreen(
    stars: Int,
    onNavigateBack: () -> Unit,
    onRecordRoundAttempt: (attemptId: String, targetId: String, skillType: SkillType, isCorrect: Boolean, linkedLetterChar: String?) -> Unit,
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
    // G15: robot / Robo reaction – 0 idle, 1 success, 2 try again (no penalty)
    var robotMood by remember { mutableIntStateOf(0) }

    // System back always works: leave the lab (progress is kept), or close an open dialog / celebration.
    BackHandler(enabled = true) {
        when {
            showSaveNameDialog -> showSaveNameDialog = false
            showGalleryDialog -> showGalleryDialog = false
            completionResult != null -> { completionResult = null; onNavigateBack() }
            else -> {
                onStopAudio()
                if (!session.isCompleted) onSaveSession(session)
                onNavigateBack()
            }
        }
    }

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
            onSpeakSegments(
                buildList {
                    if (session.currentChallengeIndex == 0) {
                        AudioCatalog.getClip("instruction_robot_lab")?.let { add(SpeechSegment(it.arabicScriptWithTashkeel, it.id)) }
                    }
                    add(SpeechSegment(activeChallenge.target.spokenPromptArabic))
                }
            )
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
        robotMood = 1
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
                robotMood = 2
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
                robotMood = 2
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
                robotMood = 2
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

    // ---------------- G15 presentation ----------------
    val reduceMotion = LocalReduceMotion.current || !animationsActive
    val reduceFx = LocalReduceVisualEffects.current
    val sceneMotion = !reduceMotion && session.pauseState == GamePauseState.RUNNING

    LaunchedEffect(robotMood) {
        if (robotMood != 0) {
            delay(2400L)
            robotMood = 0
        }
    }
    LaunchedEffect(feedbackBanner) {
        if (feedbackBanner != null) {
            delay(4200L)
            feedbackBanner = null
        }
    }

    // how much of the robot is built in this session (2 base parts + one per solved mission)
    val totalCh = max(1, session.challenges.size)
    val solved = min(totalCh, session.currentChallengeIndex + if (roundResolved) 1 else 0)
    val attached = if (activeTab == RobotLabTab.ASSEMBLY || session.isCompleted) 6 else min(6, 2 + solved)
    val energyTarget = if (session.isCompleted) 1f else solved / totalCh.toFloat()
    val energy by animateFloatAsState(
        targetValue = energyTarget,
        animationSpec = if (reduceMotion) tween(0) else tween(900),
        label = "robot_energy"
    )

    // soft snap animation of the newest / changed part (instant with reduce-motion)
    var snapPart by remember { mutableIntStateOf(-1) }
    val snap = remember { Animatable(1f) }
    var snapTick by remember { mutableIntStateOf(0) }
    var lastAttached by remember { mutableIntStateOf(attached) }
    LaunchedEffect(attached) {
        if (attached > lastAttached && activeTab == RobotLabTab.MISSIONS) {
            snapPart = attached - 1
            snapTick++
        }
        lastAttached = attached
    }
    LaunchedEffect(snapTick) {
        if (snapTick > 0) {
            if (reduceMotion) snap.snapTo(1f) else {
                snap.snapTo(0f)
                snap.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 280f))
            }
        }
    }
    fun snapSlot(slot: RobotPartSlot) {
        snapPart = when (slot) {
            RobotPartSlot.HEAD, RobotPartSlot.EYES -> PART_HEAD
            RobotPartSlot.BODY, RobotPartSlot.COLOR -> PART_BODY
            RobotPartSlot.ARMS -> PART_ARM_L
            RobotPartSlot.LEGS -> PART_LEGS
            RobotPartSlot.ACCESSORY -> PART_ACC
        }
        snapTick++
    }
    fun applyPart(slot: RobotPartSlot, updated: SavedRobotSpec) {
        applyRobotUpdate(updated)
        snapSlot(slot)
    }

    fun speakPrompt() {
        activeChallenge?.let { onSpeak(it.target.spokenPromptArabic) }
    }

    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding().value
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding().value

    // ---------- mission panel ----------
    val missionContent: @Composable () -> Unit = {
        val ch = activeChallenge
        if (ch == null) {
            Text("أَحْسَنْتَ! الرُّوبُوتُ جَاهِزٌ", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = RlNavy)
        } else {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = ch.promptTitleAr,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = RlNavy,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { speakPrompt() }
                        .padding(vertical = 2.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            when (ch.kind) {
                GameChallengeKind.ROBOT_PEN_WRITE -> {
                    val targetChar = ch.target.linkedLetterChar ?: "ب"
                    val spec = remember(targetChar) {
                        ArabicHandwritingCatalog.getSpec(targetChar, LetterFormType.ISOLATED)
                            ?: ArabicHandwritingCatalog.getSpec("ب", LetterFormType.ISOLATED)!!
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color(0xFFF0F9FF))
                            .border(2.dp, RlSky, RoundedCornerShape(22.dp))
                            .pointerInput(ch.challengeId) {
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
                            .pointerInput("tap_${ch.challengeId}") {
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
                                        guide.points.drop(1).forEach { pt -> lineTo(pt.x * size.width, pt.y * size.height) }
                                    }
                                    drawPath(p, Color(0xFF94A3B8).copy(alpha = 0.45f), style = Stroke(18f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                                }
                                guide.points.firstOrNull()?.let { start ->
                                    drawCircle(RlGreen, radius = 12f, center = Offset(start.x * size.width, start.y * size.height))
                                }
                            }
                            spec.dots.forEach { d ->
                                drawCircle(RlOrange.copy(alpha = 0.45f), radius = 12f, center = Offset(d.x * size.width, d.y * size.height))
                            }
                            val allStrokes = drawnStrokes.toList() +
                                if (currentStrokePoints.isNotEmpty()) listOf(DrawnStroke(currentStrokePoints)) else emptyList()
                            allStrokes.forEach { st ->
                                if (st.points.size == 1) {
                                    val pt = st.points.first()
                                    drawCircle(RlNavy, radius = 12f, center = Offset(pt.x * size.width, pt.y * size.height))
                                } else if (st.points.size >= 2) {
                                    val p = Path().apply {
                                        val f = st.points.first()
                                        moveTo(f.x * size.width, f.y * size.height)
                                        st.points.drop(1).forEach { pt -> lineTo(pt.x * size.width, pt.y * size.height) }
                                    }
                                    drawPath(p, RlNavy, style = Stroke(14f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Huroofi3DButton(
                            text = "مَسْحٌ",
                            icon = Icons.Default.Refresh,
                            onClick = { drawnStrokes.clear(); currentStrokePoints = emptyList() },
                            style = ButtonStyle3D.PURPLE,
                            height = 52.dp,
                            modifier = Modifier.weight(0.42f),
                            testTag = "robot_hw_clear"
                        )
                        Huroofi3DButton(
                            text = "تَحَقَّقْ",
                            icon = Icons.Default.CheckCircle,
                            onClick = { evaluatePenWrite() },
                            style = ButtonStyle3D.GREEN,
                            height = 52.dp,
                            modifier = Modifier.weight(0.58f),
                            testTag = "robot_hw_check"
                        )
                    }
                }

                GameChallengeKind.ROBOT_SCREEN_SPELL_RTL -> {
                    // the robot's screen being programmed, right to left
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .background(Brush.verticalGradient(listOf(Color(0xFF2A3B5C), Color(0xFF1E2A44))))
                                .border(3.dp, Color.White, RoundedCornerShape(18.dp))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for (slotIdx in ch.sequencePartsRightToLeft.indices) {
                                val filled = spelledRtlTokens.getOrNull(slotIdx)
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (filled != null) Color(0xFFE9F7EE) else Color.White.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(filled ?: "", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = RlNavy)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ch.options.forEachIndexed { idx, opt ->
                            val isUsed = opt.id in usedOptionIds
                            RobotTile(
                                selected = isUsed,
                                highlight = false,
                                enabled = !isUsed && !roundResolved,
                                tag = "robot_opt_$idx",
                                desc = opt.displayText,
                                onClick = { handleMissionOption(opt) },
                                modifier = Modifier.weight(1f).height(72.dp)
                            ) {
                                Text(opt.displayText, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = if (isUsed) RlGreen else RlNavy)
                            }
                        }
                    }
                }

                else -> {
                    val isBattery = ch.kind == GameChallengeKind.ROBOT_BATTERY_AUDIO
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ch.options.forEachIndexed { idx, opt ->
                            val isHighlighted = session.currentChallengeHintLevel > 0 && opt.isCorrect
                            val word = !opt.illustrationKey.isNullOrBlank()
                            RobotTile(
                                selected = false,
                                highlight = isHighlighted,
                                enabled = !roundResolved,
                                tag = "robot_opt_$idx",
                                desc = opt.displayText,
                                onClick = { handleMissionOption(opt) },
                                modifier = Modifier.weight(1f).height(126.dp)
                            ) {
                                if (word) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        HuroofiCartoonIllustration(
                                            key = opt.illustrationKey ?: "",
                                            contentDescription = null,
                                            modifier = Modifier.size(66.dp).clip(RoundedCornerShape(14.dp)),
                                            preferPhoto = true
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            opt.displayText,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = RlNavy,
                                            maxLines = 1,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                } else {
                                    // letter / sound drawn by code on a real power part (battery or power core)
                                    Box(contentAlignment = Alignment.Center) {
                                        Image(
                                            painterResource(if (isBattery) R.drawable.robot_battery else R.drawable.robot_module),
                                            contentDescription = null,
                                            modifier = Modifier.size(if (isBattery) 104.dp else 98.dp)
                                        )
                                        val big = displayGraphemeCount(opt.displayText) <= 2
                                        Box(
                                            modifier = Modifier
                                                .size(if (big) 54.dp else 64.dp, 50.dp)
                                                .clip(RoundedCornerShape(18.dp))
                                                .background(Color.White.copy(alpha = 0.92f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                opt.displayText,
                                                fontSize = if (big) 32.sp else 18.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = RlNavy,
                                                maxLines = 1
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

    // ---------- assembly panel ----------
    var dragArt by remember { mutableStateOf<Int?>(null) }
    var stageRootPos by remember { mutableStateOf(Offset.Zero) }
    var stageSize by remember { mutableStateOf(IntSize.Zero) }

    val assemblyContent: @Composable () -> Unit = {
        // part categories as picture chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("robot_slot_tabs_row")
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            RobotPartSlot.values().forEach { slot ->
                val sel = slot == selectedPartSlot
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .shadow(if (sel) 4.dp else 1.dp, CircleShape)
                        .clip(CircleShape)
                        .background(
                            if (sel) Brush.verticalGradient(listOf(Color(0xFFFFE6A3), RlGold, Color(0xFFE9B85C)))
                            else Brush.verticalGradient(listOf(Color.White, Color(0xFFF4EEE2)))
                        )
                        .border(2.dp, Color.White, CircleShape)
                        .clickable { selectedPartSlot = slot }
                        .testTag("robot_slot_tab_${slot.id}")
                        .semantics { contentDescription = slot.arabicLabel },
                    contentAlignment = Alignment.Center
                ) {
                    when (slot) {
                        RobotPartSlot.HEAD -> Image(painterResource(headArt(workingRobot.headStyle)), null, Modifier.size(34.dp))
                        RobotPartSlot.BODY -> Image(painterResource(bodyArt(workingRobot.bodyStyle)), null, Modifier.size(34.dp))
                        RobotPartSlot.EYES -> RobotFaceIcon(workingRobot.eyeStyle, Modifier.size(34.dp, 24.dp))
                        RobotPartSlot.ARMS -> Image(painterResource(armArt(workingRobot.armStyle)), null, Modifier.size(34.dp))
                        RobotPartSlot.LEGS -> Image(painterResource(legArt(workingRobot.legStyle)), null, Modifier.size(34.dp))
                        RobotPartSlot.ACCESSORY -> Image(painterResource(R.drawable.robot_acc_antenna), null, Modifier.size(30.dp))
                        RobotPartSlot.COLOR -> Box(
                            Modifier.size(28.dp).clip(CircleShape)
                                .background(Brush.sweepGradient(listOf(RlSky, RlLav, RlPink, RlGold, RlMint, RlSky)))
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        // parts of the selected category: big picture tiles (tap, or long-press and drag onto the robot)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("robot_parts_row")
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            when (selectedPartSlot) {
                RobotPartSlot.HEAD -> RobotHeadStyle.values().forEach { head ->
                    RobotPartTile(
                        name = head.arabicName, art = headArt(head),
                        unlocked = EducationalGameEngine.isRobotHeadUnlocked(head, stars, masteredCount),
                        selected = workingRobot.headStyle == head, tag = "robot_part_${head.id}",
                        onApply = { applyPart(RobotPartSlot.HEAD, workingRobot.copy(headStyle = head)) },
                        onDragStart = { pos -> dragArt = headArt(head); dragRootPos = pos; draggingPartAction = { applyPart(RobotPartSlot.HEAD, workingRobot.copy(headStyle = head)) } },
                        onDragMove = { d -> dragRootPos += d },
                        onDragEnd = {
                            if (isInsideBay(dragRootPos, stageRootPos, stageSize)) draggingPartAction?.invoke()
                            dragArt = null; draggingPartAction = null
                        }
                    )
                }
                RobotPartSlot.BODY -> RobotBodyStyle.values().forEach { body ->
                    RobotPartTile(
                        name = body.arabicName, art = bodyArt(body),
                        unlocked = EducationalGameEngine.isRobotBodyUnlocked(body, stars, masteredCount),
                        selected = workingRobot.bodyStyle == body, tag = "robot_part_${body.id}",
                        onApply = { applyPart(RobotPartSlot.BODY, workingRobot.copy(bodyStyle = body)) },
                        onDragStart = { pos -> dragArt = bodyArt(body); dragRootPos = pos; draggingPartAction = { applyPart(RobotPartSlot.BODY, workingRobot.copy(bodyStyle = body)) } },
                        onDragMove = { d -> dragRootPos += d },
                        onDragEnd = {
                            if (isInsideBay(dragRootPos, stageRootPos, stageSize)) draggingPartAction?.invoke()
                            dragArt = null; draggingPartAction = null
                        }
                    )
                }
                RobotPartSlot.EYES -> RobotEyeStyle.values().forEach { eye ->
                    val unlocked = EducationalGameEngine.isRobotEyeUnlocked(eye, stars)
                    RobotPartTile(
                        name = eye.arabicName, art = null, eyeStyle = eye,
                        unlocked = unlocked,
                        selected = workingRobot.eyeStyle == eye, tag = "robot_part_${eye.id}",
                        onApply = { applyPart(RobotPartSlot.EYES, workingRobot.copy(eyeStyle = eye)) },
                        onDragStart = { _ -> }, onDragMove = { _ -> }, onDragEnd = { }
                    )
                }
                RobotPartSlot.ARMS -> RobotArmStyle.values().forEach { arm ->
                    RobotPartTile(
                        name = arm.arabicName, art = armArt(arm), tint = armTint(arm),
                        unlocked = EducationalGameEngine.isRobotArmUnlocked(arm, stars),
                        selected = workingRobot.armStyle == arm, tag = "robot_part_${arm.id}",
                        onApply = { applyPart(RobotPartSlot.ARMS, workingRobot.copy(armStyle = arm)) },
                        onDragStart = { pos -> dragArt = armArt(arm); dragRootPos = pos; draggingPartAction = { applyPart(RobotPartSlot.ARMS, workingRobot.copy(armStyle = arm)) } },
                        onDragMove = { d -> dragRootPos += d },
                        onDragEnd = {
                            if (isInsideBay(dragRootPos, stageRootPos, stageSize)) draggingPartAction?.invoke()
                            dragArt = null; draggingPartAction = null
                        }
                    )
                }
                RobotPartSlot.LEGS -> RobotLegStyle.values().forEach { leg ->
                    RobotPartTile(
                        name = leg.arabicName, art = legArt(leg), tint = legTint(leg),
                        unlocked = EducationalGameEngine.isRobotLegUnlocked(leg, stars),
                        selected = workingRobot.legStyle == leg, tag = "robot_part_${leg.id}",
                        onApply = { applyPart(RobotPartSlot.LEGS, workingRobot.copy(legStyle = leg)) },
                        onDragStart = { pos -> dragArt = legArt(leg); dragRootPos = pos; draggingPartAction = { applyPart(RobotPartSlot.LEGS, workingRobot.copy(legStyle = leg)) } },
                        onDragMove = { d -> dragRootPos += d },
                        onDragEnd = {
                            if (isInsideBay(dragRootPos, stageRootPos, stageSize)) draggingPartAction?.invoke()
                            dragArt = null; draggingPartAction = null
                        }
                    )
                }
                RobotPartSlot.ACCESSORY -> RobotAccessoryStyle.values().forEach { acc ->
                    RobotPartTile(
                        name = acc.arabicName, art = accArt(acc),
                        tint = if (acc == RobotAccessoryStyle.CROWN_CAP) Color(0xFFF5B83D) else null,
                        unlocked = EducationalGameEngine.isRobotAccessoryUnlocked(acc, stars),
                        selected = workingRobot.accessoryStyle == acc, tag = "robot_part_${acc.id}",
                        onApply = { applyPart(RobotPartSlot.ACCESSORY, workingRobot.copy(accessoryStyle = acc)) },
                        onDragStart = { _ -> }, onDragMove = { _ -> }, onDragEnd = { }
                    )
                }
                RobotPartSlot.COLOR -> RobotColorPalette.values().forEach { pal ->
                    val unlocked = EducationalGameEngine.isRobotPaletteUnlocked(pal, stars)
                    val sel = workingRobot.colorPalette == pal
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .shadow(if (sel) 5.dp else 2.dp, CircleShape)
                            .clip(CircleShape)
                            .background(Brush.verticalGradient(listOf(Color(pal.glowHex), Color(pal.primaryHex), Color(pal.secondaryHex))))
                            .border(if (sel) 4.dp else 2.dp, if (sel) RlNavy else Color.White, CircleShape)
                            .clickable(enabled = unlocked) { applyPart(RobotPartSlot.COLOR, workingRobot.copy(colorPalette = pal)) }
                            .testTag("robot_part_${pal.id}")
                            .semantics { contentDescription = pal.arabicName },
                        contentAlignment = Alignment.Center
                    ) {
                        if (!unlocked) Icon(Icons.Default.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        // moves + save + gallery
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RobotDanceMove.values().forEach { move ->
                val sel = previewDanceMove == move
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (sel) Brush.verticalGradient(listOf(Color(0xFFE9F7EE), RlMint)) else Brush.verticalGradient(listOf(Color.White, Color(0xFFF4EEE2))))
                        .border(2.dp, Color.White, RoundedCornerShape(16.dp))
                        .clickable {
                            previewDanceMove = move
                            applyRobotUpdate(workingRobot.copy(favoriteAction = move))
                            onPlaySfx(SoundEffectType.ROBOT_POWER_UP)
                        }
                        .testTag("robot_dance_${move.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(move.arabicLabel, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = RlNavy, maxLines = 1)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Huroofi3DButton(
                text = "الْمَعْرِضُ",
                icon = Icons.Default.PhotoLibrary,
                onClick = { showGalleryDialog = true },
                style = ButtonStyle3D.BLUE,
                height = 50.dp,
                modifier = Modifier.weight(0.45f),
                testTag = "robot_gallery_button"
            )
            Huroofi3DButton(
                text = "حِفْظٌ",
                icon = Icons.Default.Save,
                onClick = {
                    robotNameInput = workingRobot.nameArabic
                    showSaveNameDialog = true
                },
                style = ButtonStyle3D.GREEN,
                height = 50.dp,
                modifier = Modifier.weight(0.55f),
                testTag = "robot_save_button"
            )
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(modifier = modifier.fillMaxSize().background(Color(0xFFF6EBDD))) {
            val W = maxWidth.value
            val H = maxHeight.value
            val landscape = W > H * 1.05f
            val top = statusTop

            val idle = if (sceneMotion) {
                val inf = rememberInfiniteTransition(label = "lab_life")
                val p by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart), label = "lab_idle")
                p
            } else 0f

            val panelShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = if (landscape) 28.dp else 0.dp, bottomEnd = if (landscape) 28.dp else 0.dp)
            val panel: @Composable (Modifier) -> Unit = { m ->
                Column(
                    modifier = m
                        .shadow(10.dp, panelShape)
                        .clip(panelShape)
                        .background(Brush.verticalGradient(listOf(RlCream, Color(0xFFFDF1DC))))
                        .border(2.dp, Color.White, panelShape)
                        .verticalScroll(rememberScrollState())
                        .padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = if (landscape) 12.dp else (navBottom + 12f).dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        RobotModeChip(
                            art = R.drawable.robot_wrench,
                            label = "تَرْكِيبُ الرُّوبُوتِ",
                            selected = activeTab == RobotLabTab.ASSEMBLY,
                            tag = "robot_mode_assembly",
                            modifier = Modifier.weight(1f)
                        ) { activeTab = RobotLabTab.ASSEMBLY }
                        RobotModeChip(
                            art = R.drawable.robot_battery,
                            label = "التَّحَدِّيَاتُ",
                            selected = activeTab == RobotLabTab.MISSIONS,
                            tag = "robot_mode_missions",
                            modifier = Modifier.weight(1f)
                        ) { activeTab = RobotLabTab.MISSIONS }
                    }
                    Spacer(Modifier.height(10.dp))
                    if (activeTab == RobotLabTab.MISSIONS) missionContent() else assemblyContent()
                }
            }

            val hudReserve = 64f
            val stage: @Composable (Modifier) -> Unit = { m ->
                RobotLabStage(
                    modifier = m
                        .onGloballyPositioned { stageRootPos = it.positionInRoot(); stageSize = it.size }
                        .testTag("robot_stage_bay"),
                    spec = workingRobot,
                    attached = attached,
                    snapPart = snapPart,
                    snap = snap.value,
                    mood = robotMood,
                    danceMove = if (activeTab == RobotLabTab.ASSEMBLY) previewDanceMove else if (robotMood == 1) RobotDanceMove.DANCE else null,
                    idle = idle,
                    moving = sceneMotion,
                    showSparkles = !reduceFx && !reduceMotion,
                    energy = energy,
                    topReserve = top + hudReserve
                )
            }

            if (landscape) {
                Row(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.weight(0.6f).fillMaxHeight()) { stage(Modifier.fillMaxSize()) }
                    panel(
                        Modifier
                            .weight(0.4f)
                            .fillMaxHeight()
                            .padding(top = (top + 8f).dp, bottom = (navBottom + 8f).dp, end = 8.dp)
                    )
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) { stage(Modifier.fillMaxSize()) }
                    panel(Modifier.fillMaxWidth())
                }
            }

            val sceneW = if (landscape) W * 0.6f else W

            // ---- HUD (Word Train / Racing / City identity) ----
            HuroofiStarCounter(stars = stars, modifier = Modifier.offset(x = 10.dp, y = (top + 8f).dp))
            Column(
                modifier = Modifier
                    .offset(x = 0.dp, y = (top + 6f).dp)
                    .width(sceneW.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .shadow(6.dp, RoundedCornerShape(26.dp))
                        .clip(RoundedCornerShape(26.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFFFFE6A3), RlGold, Color(0xFFE9B85C))))
                        .border(2.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(26.dp))
                        .padding(horizontal = 22.dp, vertical = 6.dp)
                ) {
                    Text("مُخْتَبَرُ الرُّوبُوتِ", fontSize = if (landscape) 20.sp else 18.sp, fontWeight = FontWeight.ExtraBold, color = RlNavy)
                }
                Canvas(
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .size(width = (totalCh * 16).dp, height = 10.dp)
                        .semantics { contentDescription = "${min(solved + 1, totalCh)} / $totalCh" }
                ) {
                    val step = size.width / totalCh
                    for (i in 0 until totalCh) {
                        val c = Offset(step * i + step / 2f, size.height / 2f)
                        drawCircle(Color.White, radius = 5.dp.toPx(), center = c)
                        drawCircle(
                            if (i < solved) RlMint else if (i == solved) RlGold else RlSky.copy(alpha = 0.6f),
                            radius = 3.6.dp.toPx(), center = c
                        )
                    }
                }
            }
            val rightX = sceneW - 10f
            RobotRoundButton(
                res = R.drawable.wt_icon_pause, size = 54f,
                bg = listOf(Color(0xFF7FC4EC), RlBlue),
                desc = "إِيقَافٌ مُؤَقَّتٌ", tag = "robot_pause",
                modifier = Modifier.offset(x = (rightX - 54f).dp, y = (top + 6f).dp)
            ) {
                onStopAudio()
                session = EducationalGameEngine.pauseSession(session)
                onSaveSession(session)
            }
            RobotRoundButton(
                res = R.drawable.wt_icon_sound, size = 50f,
                bg = listOf(Color(0xFFFFF1C9), RlGold),
                desc = "إِعَادَةُ سَمَاعِ السُّؤَالِ", tag = "robot_speak",
                modifier = Modifier.offset(x = (rightX - 52f).dp, y = (top + 70f).dp)
            ) { speakPrompt() }
            if (activeTab == RobotLabTab.MISSIONS && activeChallenge != null) {
                RobotRoundButton(
                    res = R.drawable.wt_icon_hint, size = 50f,
                    bg = listOf(Color(0xFFFFF1C9), RlPeach),
                    desc = "تَلْمِيحٌ", tag = "robot_hint",
                    modifier = Modifier.offset(x = (rightX - 52f).dp, y = (top + 130f).dp)
                ) {
                    session = EducationalGameEngine.requestHint(session)
                    onPlaySfx(SoundEffectType.HINT)
                    feedbackBanner = activeChallenge.target.spokenHintArabic
                    onSpeak(feedbackBanner ?: "")
                }
            }

            // ---- short feedback pill ----
            val fb = feedbackBanner
            if (!fb.isNullOrBlank() && completionResult == null) {
                Box(
                    modifier = Modifier
                        .offset(x = 0.dp, y = (top + 70f).dp)
                        .width(sceneW.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = (sceneW - 2f * 76f).coerceAtLeast(160f).dp)
                            .shadow(4.dp, RoundedCornerShape(20.dp))
                            .clip(RoundedCornerShape(20.dp))
                            .background(RlCream.copy(alpha = 0.97f))
                            .border(2.dp, if (robotMood == 2) RlPeach else if (roundResolved) RlMint else RlGold, RoundedCornerShape(20.dp))
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("robot_feedback")
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(fb, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = RlNavy, textAlign = TextAlign.Center, maxLines = 3)
                        }
                    }
                }
            }

            // ---- drag ghost (real part art) ----
            dragArt?.let { art ->
                Image(
                    painterResource(art),
                    contentDescription = null,
                    modifier = Modifier
                        .offset { IntOffset((dragRootPos.x - 44.dp.toPx()).roundToInt(), (dragRootPos.y - 70.dp.toPx()).roundToInt()) }
                        .size(88.dp)
                        .alpha(0.92f)
                )
            }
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
                feedbackBanner = "تَمَّ حَفْظُ «$trimmed» فِي مَعْرِضِ الرُّوبُوتَاتِ!"
            },
            onUpdateExisting = {
                val trimmed = robotNameInput.trim().ifBlank { "رُوبُوتِي الْجَمِيلُ" }
                val updated = workingRobot.copy(nameArabic = trimmed)
                workingRobot = updated
                onSaveOrUpdateRobot(updated)
                showSaveNameDialog = false
                feedbackBanner = "تَمَّ تَحْدِيثُ «$trimmed» فِي الْمَعْرِضِ!"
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
        gameTitle = "مُخْتَبَرُ الرُّوبُوتِ",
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
        title = "مُخْتَرِعُ الرُّوبُوتَاتِ الذَّكِيُّ!",
        subtitle = "بَرْمَجْتَ الرُّوبُوتَ وَأَكْمَلْتَ تَحَدِّيَاتِ الْمُخْتَبَرِ!",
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

private fun isInsideBay(pos: Offset, bayPos: Offset, baySize: IntSize): Boolean {
    if (baySize.width <= 0 || baySize.height <= 0) return false
    return pos.x in bayPos.x..(bayPos.x + baySize.width) &&
        pos.y in bayPos.y..(bayPos.y + baySize.height)
}

private class RobotArts(
    val heads: Map<RobotHeadStyle, ImageBitmap>,
    val bodies: Map<RobotBodyStyle, ImageBitmap>,
    val claw: ImageBitmap,
    val mitten: ImageBitmap,
    val walker: ImageBitmap,
    val wheels: ImageBitmap,
    val antenna: ImageBitmap,
    val bowtie: ImageBitmap,
    val module: ImageBitmap,
    val sparkle: ImageBitmap
)

@Composable
private fun rememberRobotArts(): RobotArts = RobotArts(
    heads = RobotHeadStyle.values().associateWith { ImageBitmap.imageResource(headArt(it)) },
    bodies = RobotBodyStyle.values().associateWith { ImageBitmap.imageResource(bodyArt(it)) },
    claw = ImageBitmap.imageResource(R.drawable.robot_arm_claw),
    mitten = ImageBitmap.imageResource(R.drawable.robot_arm_mitten),
    walker = ImageBitmap.imageResource(R.drawable.robot_legs_walker),
    wheels = ImageBitmap.imageResource(R.drawable.robot_legs_wheels),
    antenna = ImageBitmap.imageResource(R.drawable.robot_acc_antenna),
    bowtie = ImageBitmap.imageResource(R.drawable.robot_acc_bowtie),
    module = ImageBitmap.imageResource(R.drawable.robot_module),
    sparkle = ImageBitmap.imageResource(R.drawable.wt_sparkle)
)

private fun DrawScope.art(img: ImageBitmap, left: Float, top: Float, w: Float, alpha: Float = 1f, filter: ColorFilter? = null): Float {
    val h = w * img.height / img.width.toFloat()
    drawImage(
        image = img,
        srcOffset = IntOffset.Zero,
        srcSize = IntSize(img.width, img.height),
        dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
        dstSize = IntSize(w.roundToInt().coerceAtLeast(1), h.roundToInt().coerceAtLeast(1)),
        alpha = alpha.coerceIn(0f, 1f),
        colorFilter = filter
    )
    return h
}

private val GhostFilter = ColorFilter.tint(Color(0xFF8CC3E6), BlendMode.SrcIn)

/**
 * Draws the child's robot from real 3D part art. Parts with index >= [attached] are shown as soft
 * "missing part" silhouettes so the child sees what is still to be fixed.
 */
private fun DrawScope.drawAssetRobot(
    arts: RobotArts,
    spec: SavedRobotSpec,
    cx: Float,
    floorY: Float,
    B: Float,
    attached: Int = 6,
    snapPart: Int = -1,
    snap: Float = 1f,
    mood: Int = 0,
    danceMove: RobotDanceMove? = null,
    t: Float = 0f,
    moving: Boolean = false,
    sparkles: Boolean = false
) {
    val pal = Color(spec.colorPalette.primaryHex)
    val palFilter = ColorFilter.tint(Color.White.lerpTo(pal, 0.33f), BlendMode.Modulate)
    fun filterFor(idx: Int, variant: Color?): ColorFilter? = when {
        idx >= attached -> GhostFilter
        variant != null -> ColorFilter.tint(variant.copy(alpha = 0.45f), BlendMode.SrcAtop)
        else -> palFilter
    }
    fun alphaFor(idx: Int) = if (idx >= attached) 0.32f else 1f
    fun drop(idx: Int): Float {
        val hit = idx == snapPart || (snapPart == PART_ARM_L && idx == PART_ARM_R)
        return if (hit && idx < attached) -(1f - snap) * 0.7f * B else 0f
    }

    // whole-body motion
    val tau = (2 * PI).toFloat()
    var dx = 0f; var dy = 0f; var tilt = 0f; var waveArm = 0f
    if (moving) {
        when (danceMove) {
            RobotDanceMove.DANCE -> { dy = -abs(sin(tau * t * 3f)) * 0.08f * B; tilt = sin(tau * t * 3f) * 5f }
            RobotDanceMove.JUMP -> { dy = -max(0f, sin(tau * t * 2f)) * 0.26f * B }
            RobotDanceMove.WALK -> { dx = sin(tau * t * 1.5f) * 0.14f * B; tilt = sin(tau * t * 3f) * 3f }
            RobotDanceMove.WAVE -> { waveArm = -35f + sin(tau * t * 4f) * 22f }
            null -> { dy = sin(tau * t) * 0.015f * B }
        }
    }
    val headTilt = if (mood == 2) 9f else 0f

    val legs = if (spec.legStyle == RobotLegStyle.TURBO_WHEELS || spec.legStyle == RobotLegStyle.HOVER_JETS) arts.wheels else arts.walker
    val body = arts.bodies[spec.bodyStyle] ?: return
    val head = arts.heads[spec.headStyle] ?: return
    val arm = if (armArt(spec.armStyle) == R.drawable.robot_arm_claw) arts.claw else arts.mitten

    val lw = B * 0.78f
    val lh = lw * legs.height / legs.width
    val legTop = floorY - lh
    val bh = B * body.height / body.width
    val bodyTop = legTop - bh * 0.80f
    val aw = B * 0.36f
    val ah = aw * arm.height / arm.width
    val hw = B * 0.95f
    val hh = hw * head.height / head.width
    val headTop = bodyTop - hh * 0.86f

    // soft contact shadow
    drawOval(Color.Black.copy(alpha = 0.16f), topLeft = Offset(cx - B * 0.55f, floorY - B * 0.09f), size = Size(B * 1.1f, B * 0.2f))

    withTransform({
        translate(dx, dy)
        rotate(tilt, Offset(cx, floorY))
    }) {
        // accessory behind the head (antenna / crown)
        val accImg = when (spec.accessoryStyle) {
            RobotAccessoryStyle.ANTENNA_STAR, RobotAccessoryStyle.CROWN_CAP -> arts.antenna
            RobotAccessoryStyle.JET_WINGS -> arts.module
            RobotAccessoryStyle.CAPE -> arts.bowtie
            RobotAccessoryStyle.NONE -> null
        }
        val accOnTop = spec.accessoryStyle == RobotAccessoryStyle.ANTENNA_STAR || spec.accessoryStyle == RobotAccessoryStyle.CROWN_CAP
        if (accImg != null && accOnTop) {
            val w = B * (if (spec.accessoryStyle == RobotAccessoryStyle.CROWN_CAP) 0.28f else 0.22f)
            val h = w * accImg.height / accImg.width
            val f = if (PART_ACC >= attached) GhostFilter else if (spec.accessoryStyle == RobotAccessoryStyle.CROWN_CAP) ColorFilter.tint(Color(0xFFF5B83D).copy(alpha = 0.5f), BlendMode.SrcAtop) else null
            withTransform({ rotate(headTilt, Offset(cx, bodyTop + bh * 0.1f)) }) {
                art(accImg, cx - w / 2f, headTop - h * 0.72f + drop(PART_ACC), w, alphaFor(PART_ACC), f)
            }
        }
        // left arm
        art(arm, cx - B * 0.56f - aw / 2f, bodyTop + bh * 0.12f + drop(PART_ARM_L), aw, alphaFor(PART_ARM_L), filterFor(PART_ARM_L, armTint(spec.armStyle)))
        // right arm (mirrored, can wave)
        val shoulder = Offset(cx + B * 0.56f, bodyTop + bh * 0.16f)
        withTransform({
            rotate(waveArm, shoulder)
            scale(-1f, 1f, shoulder)
        }) {
            art(arm, shoulder.x - aw / 2f, bodyTop + bh * 0.12f + drop(PART_ARM_R), aw, alphaFor(PART_ARM_R), filterFor(PART_ARM_R, armTint(spec.armStyle)))
        }
        // legs and body
        art(legs, cx - lw / 2f, legTop + drop(PART_LEGS), lw, alphaFor(PART_LEGS), filterFor(PART_LEGS, legTint(spec.legStyle)))
        art(body, cx - B / 2f, bodyTop + drop(PART_BODY), B, alphaFor(PART_BODY), filterFor(PART_BODY, null))
        // chest core / bow tie
        if (accImg != null && !accOnTop) {
            val w = if (spec.accessoryStyle == RobotAccessoryStyle.JET_WINGS) B * 0.34f else B * 0.42f
            val h = w * accImg.height / accImg.width
            val y = if (spec.accessoryStyle == RobotAccessoryStyle.JET_WINGS) bodyTop + bh * 0.45f - h / 2f else bodyTop - h * 0.2f
            art(accImg, cx - w / 2f, y + drop(PART_ACC), w, alphaFor(PART_ACC), if (PART_ACC >= attached) GhostFilter else null)
        }
        // head with a friendly face screen
        val hDrop = drop(PART_HEAD)
        withTransform({ rotate(headTilt, Offset(cx, headTop + hh)) }) {
            art(head, cx - hw / 2f, headTop + hDrop, hw, alphaFor(PART_HEAD), filterFor(PART_HEAD, null))
            if (PART_HEAD < attached) {
                val face = headFace(spec.headStyle)
                val fw = face[1] * hw
                val fh = face[2] * hh
                val fc = Offset(cx, headTop + hDrop + face[0] * hh)
                drawRobotFace(fc, fw, fh, spec.eyeStyle, mood)
            }
        }
        if (sparkles && snapPart in 0 until attached && snap < 0.98f) {
            val sa = (1f - snap).coerceIn(0f, 1f)
            val sy = when (snapPart) {
                PART_HEAD, PART_ACC -> headTop + hh * 0.4f
                PART_LEGS -> legTop + lh * 0.5f
                else -> bodyTop + bh * 0.4f
            }
            listOf(Offset(-0.75f, -0.2f), Offset(0.8f, 0.05f), Offset(0.1f, -0.6f)).forEach { o ->
                val sz = 0.36f * B
                art(arts.sparkle, cx + o.x * B - sz / 2f, sy + o.y * B - sz / 2f, sz, sa)
            }
        }
    }
}

/** Robo-style dark face screen with soft cyan expressions (not neon). */
private fun DrawScope.drawRobotFace(c: Offset, fw: Float, fh: Float, eye: RobotEyeStyle, mood: Int) {
    val screen = Size(fw * 0.92f, fh * 0.9f)
    val tl = Offset(c.x - screen.width / 2f, c.y - screen.height / 2f)
    drawRoundRect(Brush.verticalGradient(listOf(Color(0xFF2B3B5E), Color(0xFF1B2640)), tl.y, tl.y + screen.height), tl, screen, CornerRadius(screen.height * 0.38f))
    drawRoundRect(Color.White.copy(alpha = 0.12f), tl + Offset(screen.width * 0.12f, screen.height * 0.08f), Size(screen.width * 0.5f, screen.height * 0.14f), CornerRadius(screen.height * 0.07f))
    val eyeC = Color(0xFF9EE7FF)
    val r = screen.height * 0.16f
    val ex = screen.width * 0.22f
    val ey = c.y - screen.height * 0.06f
    val sw = r * 0.55f
    val mouthY = c.y + screen.height * 0.22f
    when {
        mood == 1 -> {
            // big happy arcs + open smile + blush
            listOf(-ex, ex).forEach { o ->
                drawArc(eyeC, 200f, 140f, false, Offset(c.x + o - r, ey - r * 0.6f), Size(r * 2f, r * 1.8f), style = Stroke(sw, cap = StrokeCap.Round))
                drawCircle(Color(0xFFFF9DBB).copy(alpha = 0.45f), radius = r * 0.55f, center = Offset(c.x + o * 1.45f, mouthY - r * 0.2f))
            }
            drawArc(eyeC, 0f, 180f, true, Offset(c.x - r * 1.1f, mouthY - r * 0.7f), Size(r * 2.2f, r * 1.5f))
        }
        mood == 2 -> {
            // gentle "let's try again": round eyes looking up + small o mouth
            listOf(-ex, ex).forEach { o -> drawCircle(eyeC, radius = r * 0.7f, center = Offset(c.x + o, ey - r * 0.1f)) }
            drawCircle(eyeC, radius = r * 0.38f, center = Offset(c.x, mouthY), style = Stroke(sw * 0.7f))
        }
        else -> {
            when (eye) {
                RobotEyeStyle.HAPPY_DOTS -> listOf(-ex, ex).forEach { o ->
                    drawArc(eyeC, 200f, 140f, false, Offset(c.x + o - r, ey - r * 0.5f), Size(r * 2f, r * 1.7f), style = Stroke(sw, cap = StrokeCap.Round))
                }
                RobotEyeStyle.STAR_EYES -> listOf(-ex, ex).forEach { o -> drawPath(starPath(Offset(c.x + o, ey), r * 1.05f), Color(0xFFFFE08A)) }
                RobotEyeStyle.HEART_VISOR -> listOf(-ex, ex).forEach { o -> drawPath(heartPath(Offset(c.x + o, ey), r * 1.05f), Color(0xFFFFA8C5)) }
                RobotEyeStyle.CYCLOPS_GLOW -> {
                    drawCircle(eyeC, radius = r * 1.25f, center = Offset(c.x, ey))
                    drawCircle(Color(0xFF1B2640), radius = r * 0.6f, center = Offset(c.x, ey))
                    drawCircle(Color.White, radius = r * 0.22f, center = Offset(c.x + r * 0.25f, ey - r * 0.25f))
                }
            }
            drawArc(eyeC, 20f, 140f, false, Offset(c.x - r * 0.9f, mouthY - r * 0.9f), Size(r * 1.8f, r * 1.2f), style = Stroke(sw * 0.8f, cap = StrokeCap.Round))
        }
    }
}

private fun starPath(c: Offset, r: Float) = Path().apply {
    for (i in 0 until 10) {
        val a = (-PI / 2 + i * PI / 5).toFloat()
        val rr = if (i % 2 == 0) r else r * 0.45f
        val p = Offset(c.x + rr * kotlin.math.cos(a), c.y + rr * kotlin.math.sin(a))
        if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
    }
    close()
}

private fun heartPath(c: Offset, r: Float) = Path().apply {
    moveTo(c.x, c.y + r * 0.85f)
    cubicTo(c.x - r * 1.3f, c.y + r * 0.1f, c.x - r * 0.75f, c.y - r * 1.0f, c.x, c.y - r * 0.35f)
    cubicTo(c.x + r * 0.75f, c.y - r * 1.0f, c.x + r * 1.3f, c.y + r * 0.1f, c.x, c.y + r * 0.85f)
    close()
}

@Composable
private fun RobotLabStage(
    modifier: Modifier,
    spec: SavedRobotSpec,
    attached: Int,
    snapPart: Int,
    snap: Float,
    mood: Int,
    danceMove: RobotDanceMove?,
    idle: Float,
    moving: Boolean,
    showSparkles: Boolean,
    energy: Float,
    topReserve: Float
) {
    val arts = rememberRobotArts()
    val bg = ImageBitmap.imageResource(R.drawable.robot_bg_lab)
    val platform = ImageBitmap.imageResource(R.drawable.robot_platform)
    val gear = ImageBitmap.imageResource(R.drawable.robot_gear)
    val battery = ImageBitmap.imageResource(R.drawable.robot_battery)
    val wrench = ImageBitmap.imageResource(R.drawable.robot_wrench)
    val screwdriver = ImageBitmap.imageResource(R.drawable.robot_screwdriver)
    val roboFrames = listOf(
        ImageBitmap.imageResource(R.drawable.robot_robo_wave_f1),
        ImageBitmap.imageResource(R.drawable.robot_robo_wave_f2),
        ImageBitmap.imageResource(R.drawable.robot_robo_wave_f3),
        ImageBitmap.imageResource(R.drawable.robot_robo_wave_f4)
    )
    val roboHappy = ImageBitmap.imageResource(R.drawable.img_robo_success)
    val roboCheer = ImageBitmap.imageResource(R.drawable.img_robo_encouraging)

    BoxWithConstraints(modifier = modifier.semantics { contentDescription = "الطَّاقَةُ ${(energy * 100).roundToInt()}%" }) {
        val dens = LocalDensity.current.density
        val sw = constraints.maxWidth.toFloat()
        val sh = constraints.maxHeight.toFloat()
        val landscape = sw > sh * 1.05f
        Canvas(modifier = Modifier.fillMaxSize()) {
            // ---- lab backdrop ----
            val s = max(sw / bg.width, sh / bg.height)
            val bw = bg.width * s
            val bh = bg.height * s
            val by = if (bh > sh + 1f) (sh * 0.72f - 0.705f * bh).coerceIn(sh - bh, 0f) else 0f
            art(bg, (sw - bw) / 2f, by, bw)
            val counterY = by + 0.705f * bh

            // ---- sizes ----
            val reserve = topReserve * dens
            val B = min(sw * (if (landscape) 0.17f else 0.24f), (counterY - reserve - 8f * dens) / 2.75f).coerceAtLeast(30f * dens)
            val cx = sw * (if (landscape) 0.45f else 0.44f)
            val P = B * 2.3f
            val ph = P * platform.height / platform.width
            val platTop = counterY - ph * 0.42f
            val floorY = platTop + ph * 0.34f

            // ---- Robo, the lab helper (reacts to answers) ----
            val roboImg = when (mood) {
                1 -> roboHappy
                2 -> roboCheer
                else -> {
                    val f = if (moving && idle < 0.32f) {
                        val k = (idle / 0.32f * 6f).toInt()
                        intArrayOf(1, 2, 3, 2, 1, 0).getOrElse(k) { 0 }
                    } else 0
                    roboFrames[f]
                }
            }
            val rH = min(sh * 0.36f, B * 2.3f)
            val rW = rH * roboImg.width / roboImg.height
            val rCx = min(sw - rW * 0.42f, cx + P * 0.5f + rW * 0.38f)
            val rBottom = counterY + B * 0.06f
            drawOval(Color.Black.copy(alpha = 0.12f), topLeft = Offset(rCx - rW * 0.32f, rBottom - B * 0.07f), size = Size(rW * 0.64f, B * 0.16f))
            art(roboImg, rCx - rW / 2f, rBottom - rH, rW)

            // ---- tools and spare parts on the bench ----
            val gs = B * 0.5f
            val gearRot = if (moving) idle * 360f else 0f
            val gearC = Offset(cx - P * 0.5f - gs * 0.05f, counterY - gs * 0.42f)
            withTransform({ rotate(gearRot, gearC) }) { art(gear, gearC.x - gs / 2f, gearC.y - gs / 2f, gs) }
            val ws = B * 0.3f
            art(wrench, cx - P * 0.5f + gs * 0.42f, counterY - ws * 1.55f, ws)
            art(screwdriver, cx - P * 0.5f + gs * 0.78f, counterY - ws * 1.55f, ws)
            val bs = B * 0.36f
            art(battery, cx + P * 0.43f - bs / 2f, counterY - bs * 1.25f, bs)

            // ---- assembly platform + robot ----
            art(platform, cx - P / 2f, platTop, P)
            if (energy > 0f) {
                // soft charge glow on the pad, grows with energy (no flashing)
                drawOval(Color(0xFFFFE6A3).copy(alpha = 0.35f * energy), topLeft = Offset(cx - P * 0.33f, floorY - ph * 0.17f), size = Size(P * 0.66f, ph * 0.32f))
            }
            drawAssetRobot(
                arts = arts, spec = spec, cx = cx, floorY = floorY, B = B,
                attached = attached, snapPart = snapPart, snap = snap, mood = mood,
                danceMove = danceMove, t = idle, moving = moving, sparkles = showSparkles
            )

            // ---- energy gauge (big, clear, no text) ----
            val gw = 34f * dens
            val gh = min(160f * dens, (counterY - reserve) * 0.62f).coerceAtLeast(70f * dens)
            val gx = 12f * dens
            val gy = reserve + 6f * dens
            drawRoundRect(Color.Black.copy(alpha = 0.12f), Offset(gx + 2f * dens, gy + 4f * dens), Size(gw, gh), CornerRadius(gw * 0.45f))
            drawRoundRect(Color.White, Offset(gx, gy), Size(gw, gh), CornerRadius(gw * 0.45f))
            drawRoundRect(Color.White, Offset(gx + gw * 0.3f, gy - 6f * dens), Size(gw * 0.4f, 8f * dens), CornerRadius(3f * dens))
            val inX = gx + 5f * dens; val inY = gy + 5f * dens; val inW = gw - 10f * dens; val inH = gh - 10f * dens
            drawRoundRect(Color(0xFFDDE9F3), Offset(inX, inY), Size(inW, inH), CornerRadius(inW * 0.4f))
            val fillH = inH * energy.coerceIn(0f, 1f)
            if (fillH > 1f) {
                drawRoundRect(
                    Brush.verticalGradient(listOf(Color(0xFFFFD66B), Color(0xFF7FD69B)), inY + inH - fillH, inY + inH),
                    Offset(inX, inY + inH - fillH), Size(inW, fillH), CornerRadius(inW * 0.4f)
                )
            }
            for (i in 1 until 6) {
                val yy = inY + inH * i / 6f
                drawLine(Color.White.copy(alpha = 0.9f), Offset(inX + 2f, yy), Offset(inX + inW - 2f, yy), strokeWidth = 2f * dens)
            }
            // lightning badge
            val bc = Offset(gx + gw / 2f, gy + gh + 16f * dens)
            drawCircle(Color.White, radius = 15f * dens, center = bc)
            drawCircle(if (energy >= 0.999f) Color(0xFF7FD69B) else Color(0xFFFFD66B), radius = 12f * dens, center = bc)
            drawPath(Path().apply {
                moveTo(bc.x + 2f * dens, bc.y - 8f * dens); lineTo(bc.x - 5f * dens, bc.y + 1f * dens); lineTo(bc.x, bc.y + 1f * dens)
                lineTo(bc.x - 2f * dens, bc.y + 8f * dens); lineTo(bc.x + 5f * dens, bc.y - 1f * dens); lineTo(bc.x, bc.y - 1f * dens); close()
            }, Color.White)
        }
    }
}

@Composable
private fun RobotThumb(spec: SavedRobotSpec, modifier: Modifier = Modifier) {
    val arts = rememberRobotArts()
    Canvas(modifier = modifier) {
        val B = size.minDimension * 0.33f
        drawAssetRobot(arts, spec, size.width / 2f, size.height * 0.97f, B)
    }
}

@Composable
private fun RobotFaceIcon(eye: RobotEyeStyle, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawRobotFace(Offset(size.width / 2f, size.height / 2f), size.width / 0.92f, size.height / 0.9f, eye, 0)
    }
}

@Composable
private fun RobotPartTile(
    name: String,
    art: Int?,
    unlocked: Boolean,
    selected: Boolean,
    tag: String,
    onApply: () -> Unit,
    onDragStart: (Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    tint: Color? = null,
    eyeStyle: RobotEyeStyle? = null
) {
    var rootPos by remember { mutableStateOf(Offset.Zero) }
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = Modifier
            .size(width = 80.dp, height = 84.dp)
            .shadow(if (selected) 6.dp else 3.dp, shape)
            .clip(shape)
            .background(
                if (selected) Brush.verticalGradient(listOf(Color(0xFFFFF1C9), RlGold))
                else Brush.verticalGradient(listOf(Color.White, RlCream))
            )
            .border(if (selected) 3.dp else 2.dp, if (selected) Color(0xFFE9A93C) else Color.White, shape)
            .onGloballyPositioned { rootPos = it.positionInRoot() }
            .pointerInput(tag, unlocked) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { start -> if (unlocked) onDragStart(rootPos + start) },
                    onDrag = { change, d -> change.consume(); onDragMove(d) },
                    onDragEnd = { onDragEnd() },
                    onDragCancel = { onDragEnd() }
                )
            }
            .clickable(enabled = unlocked, onClick = onApply)
            .testTag(tag)
            .semantics { contentDescription = name },
        contentAlignment = Alignment.Center
    ) {
        when {
            art != null -> Image(
                painterResource(art),
                contentDescription = null,
                colorFilter = tint?.let { ColorFilter.tint(it.copy(alpha = 0.45f), BlendMode.SrcAtop) },
                modifier = Modifier.size(64.dp).alpha(if (unlocked) 1f else 0.45f)
            )
            eyeStyle != null -> RobotFaceIcon(eyeStyle, Modifier.size(62.dp, 42.dp).alpha(if (unlocked) 1f else 0.45f))
            else -> Box(
                Modifier.size(44.dp).clip(CircleShape).border(3.dp, RlNavy.copy(alpha = 0.35f), CircleShape)
            )
        }
        if (!unlocked) {
            Box(
                modifier = Modifier.size(30.dp).clip(CircleShape).background(RlNavy.copy(alpha = 0.75f)),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Default.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp)) }
        }
    }
}

@Composable
private fun RobotTile(
    selected: Boolean,
    highlight: Boolean,
    enabled: Boolean,
    tag: String,
    desc: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = modifier
            .shadow(if (selected) 2.dp else 5.dp, shape)
            .clip(shape)
            .background(
                when {
                    highlight -> Brush.verticalGradient(listOf(Color(0xFFFFF1C9), RlGold))
                    selected -> Brush.verticalGradient(listOf(Color(0xFFE9F7EE), Color(0xFFCDEBD7)))
                    else -> Brush.verticalGradient(listOf(Color.White, RlCream))
                }
            )
            .border(if (highlight) 3.5.dp else 2.dp, if (highlight) Color(0xFFE9A93C) else if (selected) RlMint else Color.White, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(tag)
            .semantics { contentDescription = desc },
        contentAlignment = Alignment.Center
    ) { content() }
}

@Composable
private fun RobotModeChip(
    art: Int,
    label: String,
    selected: Boolean,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    Row(
        modifier = modifier
            .height(50.dp)
            .shadow(if (selected) 4.dp else 1.dp, shape)
            .clip(shape)
            .background(
                if (selected) Brush.verticalGradient(listOf(Color(0xFFFFE6A3), RlGold, Color(0xFFE9B85C)))
                else Brush.verticalGradient(listOf(Color.White, Color(0xFFF4EEE2)))
            )
            .border(2.dp, Color.White, shape)
            .clickable(onClick = onClick)
            .testTag(tag)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(label, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = RlNavy.copy(alpha = if (selected) 1f else 0.7f), maxLines = 1)
        Spacer(Modifier.width(6.dp))
        Image(painterResource(art), contentDescription = null, modifier = Modifier.size(34.dp))
    }
}

@Composable
private fun RobotRoundButton(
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
                                    RobotThumb(spec = spec, modifier = Modifier.size(56.dp))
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
