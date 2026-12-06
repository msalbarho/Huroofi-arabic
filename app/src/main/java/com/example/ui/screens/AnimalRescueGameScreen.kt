package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.example.game.RescueAnimalSpecies
import com.example.game.RescueEnvironment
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
import com.example.ui.components.HuroofiPauseDialog
import com.example.ui.components.RescueAnimalCharacterCanvas
import com.example.ui.components.RescueBridgeAndBrookCanvas
import com.example.ui.components.RescueDoorCanvas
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

@Composable
fun AnimalRescueGameScreen(
    stars: Int,
    onNavigateBack: () -> Unit,
    onRecordRoundAttempt: (String, String, SkillType, Boolean, String?) -> Unit,
    onGameComplete: (Int, Int, String) -> Unit,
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
    onSelectRescueEnvironment: (RescueEnvironment) -> Unit = {},
    onRecordRescuedAnimal: (String, String) -> Unit = { _, _ -> },
    onRecordHandwritingAttempt: ((String, HandwritingEvaluationResult, Int) -> Unit)? = null,
    initialSessionOverride: GameSessionState? = null,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val masteredCount = remember(lettersProgress) {
        lettersProgress.count { it.masteryPercent >= MasteryCalculator.MASTERY_THRESHOLD }
    }

    var session by remember {
        mutableStateOf(
            initialSessionOverride
                ?: savedSession?.takeIf { !it.isCompleted && it.gameType == GameType.ANIMAL_RESCUE }
                ?: EducationalGameEngine.createSession(
                    gameType = GameType.ANIMAL_RESCUE,
                    lettersProgress = lettersProgress,
                    skillProgress = skillProgress,
                    recentAttempts = recentAttempts,
                    recentGames = recentGames,
                    challengeCount = 6,
                    environmentId = customization.selectedRescueEnvironment.id
                )
        )
    }

    var roundResolved by remember { mutableStateOf(false) }
    var feedbackBanner by remember { mutableStateOf<String?>(null) }
    var placedPlankCount by remember(session.currentChallengeIndex, session.sessionId) { mutableIntStateOf(0) }
    var usedOptionIds by remember(session.currentChallengeIndex, session.sessionId) { mutableStateOf(emptySet<String>()) }
    var nestPlacedTokens by remember(session.currentChallengeIndex, session.sessionId) { mutableStateOf(emptyList<String>()) }
    var openedDoorId by remember(session.currentChallengeIndex, session.sessionId) { mutableStateOf<String?>(null) }

    // Handwriting Task 5 state
    val drawnStrokes = remember(session.currentChallengeIndex, session.sessionId) { mutableStateListOf<DrawnStroke>() }
    var currentStrokePoints by remember(session.currentChallengeIndex, session.sessionId) { mutableStateOf<List<NormalizedPoint>>(emptyList()) }
    var canvasSize by remember { mutableStateOf(IntSize(1, 1)) }
    var writingMistakes by remember(session.currentChallengeIndex, session.sessionId) { mutableIntStateOf(0) }

    var showAlbumDialog by remember { mutableStateOf(false) }
    var completionResult by remember { mutableStateOf<GameResult?>(null) }

    val activeChallenge = session.currentChallenge
    val currentAnimal = remember(activeChallenge?.challengeId) {
        RescueAnimalSpecies.fromId(activeChallenge?.target?.illustrationKey)
    }

    val animationsActive = LocalAnimationsActive.current
    val walkPhase = if (animationsActive && session.pauseState == GamePauseState.RUNNING) {
        val inf = rememberInfiniteTransition(label = "rescue_walk")
        val p by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Restart),
            label = "rescue_walk_phase"
        )
        p
    } else 0f

    LaunchedEffect(session.currentChallengeIndex, session.sessionId) {
        if (activeChallenge != null && session.pauseState == GamePauseState.RUNNING) {
            roundResolved = false
            feedbackBanner = null
            onSpeak(
                if (session.currentChallengeIndex == 0) {
                    (AudioCatalog.getClip("instruction_animal_rescue")?.arabicScriptWithTashkeel ?: "") +
                        " " + activeChallenge.target.spokenPromptArabic
                } else {
                    activeChallenge.target.spokenPromptArabic
                }
            )
        }
    }

    DisposableEffect(Unit) {
        onDispose { onStopAudio() }
    }

    fun emitOutcome(outcomeRecords: List<GameAttemptRecord>) {
        outcomeRecords.forEach { rec ->
            if (onRecordAttemptFull != null) {
                onRecordAttemptFull(rec)
            } else {
                onRecordRoundAttempt(rec.attemptId, rec.targetId, rec.skillType, rec.isCorrect, rec.linkedLetterChar)
            }
        }
    }

    fun completeCurrentRoundSuccess() {
        val ch = activeChallenge ?: return
        roundResolved = true
        onPlaySfx(SoundEffectType.ANIMAL_HAPPY)
        onRecordRescuedAnimal(currentAnimal.id, ch.kind.name)
        feedbackBanner = "أَحْسَنْتَ! أَنْقَذْتَ ${currentAnimal.arabicName} بِسَعَادَةٍ!"
        onSpeak(AudioCatalog.getClip("instruction_help_the_animal")?.arabicScriptWithTashkeel ?: "شُكْرًا لَكَ!")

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

    fun handleOptionSelection(opt: GameOption) {
        if (roundResolved || session.pauseState != GamePauseState.RUNNING) return
        val ch = activeChallenge ?: return

        when (ch.kind) {
            GameChallengeKind.RESCUE_DUCK_BRIDGE -> {
                if (opt.id in usedOptionIds) return
                if (opt.isCorrect) {
                    onPlaySfx(SoundEffectType.WOOD_SNAP)
                    usedOptionIds = usedOptionIds + opt.id
                    placedPlankCount += 1
                    if (placedPlankCount >= ch.requiredCorrectCount) {
                        val outcome = EducationalGameEngine.submitAnswer(session, true)
                        session = outcome.updatedState
                        emitOutcome(outcome.attemptRecords)
                        completeCurrentRoundSuccess()
                    } else {
                        feedbackBanner = "مُمْتَازٌ! لَوْحٌ وَاحِدٌ آَخَرُ لِيَكْتَمِلَ الْجِسْرُ!"
                        onSpeak(feedbackBanner ?: "")
                    }
                } else {
                    onPlaySfx(SoundEffectType.GENTLE_RETRY)
                    val outcome = EducationalGameEngine.submitAnswer(session, false, confusedChar = opt.targetChar)
                    session = outcome.updatedState
                    emitOutcome(outcome.attemptRecords)
                    feedbackBanner = ch.target.spokenHintArabic
                    onSpeak(feedbackBanner ?: "")
                }
            }

            GameChallengeKind.RESCUE_BIRD_NEST_RTL -> {
                val expectedToken = ch.sequencePartsRightToLeft.getOrNull(nestPlacedTokens.size)
                val cleanPlaced = ArabicWordUtils.displayCarriageToken(opt.displayText)
                val cleanExpected = expectedToken?.let { ArabicWordUtils.displayCarriageToken(it) }
                if (cleanExpected != null && cleanPlaced == cleanExpected && opt.id !in usedOptionIds) {
                    onPlaySfx(SoundEffectType.WOOD_SNAP)
                    usedOptionIds = usedOptionIds + opt.id
                    nestPlacedTokens = nestPlacedTokens + opt.displayText
                    if (nestPlacedTokens.size >= ch.sequencePartsRightToLeft.size) {
                        val outcome = EducationalGameEngine.submitAnswer(session, true)
                        session = outcome.updatedState
                        emitOutcome(outcome.attemptRecords)
                        completeCurrentRoundSuccess()
                    }
                } else {
                    onPlaySfx(SoundEffectType.GENTLE_RETRY)
                    val outcome = EducationalGameEngine.submitAnswer(session, false, confusedChar = opt.targetChar)
                    session = outcome.updatedState
                    emitOutcome(outcome.attemptRecords)
                    feedbackBanner = ch.target.spokenHintArabic
                    onSpeak(feedbackBanner ?: "")
                }
            }

            else -> {
                if (opt.isCorrect) {
                    if (ch.kind == GameChallengeKind.RESCUE_BUNNY_DOOR) {
                        openedDoorId = opt.id
                        onPlaySfx(SoundEffectType.DOOR_OPEN)
                    } else {
                        onPlaySfx(SoundEffectType.CORRECT)
                    }
                    val outcome = EducationalGameEngine.submitAnswer(session, true)
                    session = outcome.updatedState
                    emitOutcome(outcome.attemptRecords)
                    completeCurrentRoundSuccess()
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
    }

    fun evaluateTurtlePath() {
        val ch = activeChallenge ?: return
        if (roundResolved || session.pauseState != GamePauseState.RUNNING) return
        val targetChar = ch.target.linkedLetterChar ?: "ب"
        val spec = ArabicHandwritingCatalog.getSpec(targetChar, LetterFormType.ISOLATED)
            ?: ArabicHandwritingCatalog.getSpec("ب", LetterFormType.ISOLATED)!!
        val strokesToEval = drawnStrokes.toList() + if (currentStrokePoints.isNotEmpty()) listOf(DrawnStroke(currentStrokePoints)) else emptyList()
        val eval = AdvancedHandwritingEngine.evaluate(
            spec = spec,
            drawnStrokes = strokesToEval,
            stage = HandwritingStage.FULL_TRACING,
            assistanceUsed = session.currentChallengeHintLevel,
            previousMistakes = writingMistakes
        )
        onRecordHandwritingAttempt?.invoke(
            "${session.sessionId}_hw_${session.currentChallengeIndex}_${UUID.randomUUID().toString().take(4)}",
            eval,
            session.currentChallengeHintLevel
        )
        if (eval.isAccepted) {
            val outcome = EducationalGameEngine.submitAnswer(session, true)
            session = outcome.updatedState
            emitOutcome(outcome.attemptRecords)
            completeCurrentRoundSuccess()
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

    val selectedEnv = customization.selectedRescueEnvironment

    Box(modifier = modifier.fillMaxSize()) {
        HuroofiAnimatedBackground(variant = HuroofiBackgroundVariant.MEADOW_ISLAND)
        Image(
            painter = painterResource(id = R.drawable.img_animal_rescue_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.24f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(selectedEnv.skyHex).copy(alpha = 0.22f),
                            Color(selectedEnv.grassHex).copy(alpha = 0.14f)
                        )
                    )
                )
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
                title = "إِنْقَاذُ الْحَيَوَانَاتِ",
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
                backTestTag = "animal_rescue_back",
                pauseTestTag = "animal_rescue_pause"
            )

            // Toolbar: Album + Hint + Replay audio
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MintLight,
                    border = BorderStroke(1.5.dp, FreshGreen),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showAlbumDialog = true }
                        .testTag("animal_rescue_album_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.Pets, contentDescription = null, tint = DarkGreen, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "أَلْبُومُ الْحَيَوَانَاتِ (${customization.rescuedAnimalIds.size}/8)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkGreen
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ButtonGoldTop.copy(alpha = 0.25f),
                    border = BorderStroke(1.5.dp, ButtonGoldTop),
                    modifier = Modifier
                        .clickable {
                            session = EducationalGameEngine.requestHint(session)
                            onPlaySfx(SoundEffectType.HINT)
                            val hintText = activeChallenge?.target?.spokenHintArabic ?: ""
                            feedbackBanner = hintText
                            onSpeak(hintText)
                        }
                        .testTag("animal_rescue_hint")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Lightbulb, contentDescription = "تَلْمِيحٌ", tint = AmberDark, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("تَلْمِيحٌ", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = AmberDark)
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = SkyBlueLight,
                    border = BorderStroke(1.5.dp, SkyBlue),
                    modifier = Modifier
                        .size(48.dp)
                        .clickable {
                            activeChallenge?.let { onSpeak(it.target.spokenPromptArabic) }
                        }
                        .testTag("animal_rescue_speak")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.VolumeUp, contentDescription = "إِعَادَةُ الصَّوْتِ", tint = DeepBlue, modifier = Modifier.size(22.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (activeChallenge != null) {
                // Prompt Banner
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
                        Text(
                            text = activeChallenge.promptTitleAr,
                            fontSize = 18.sp,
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
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Visual Rescue Stage Card
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = CreamCardTop.copy(alpha = 0.96f),
                    shadowElevation = 7.dp,
                    border = BorderStroke(2.5.dp, GoldBevelMid),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            RescueAnimalCharacterCanvas(
                                species = currentAnimal,
                                walkPhase = walkPhase,
                                isHappy = roundResolved,
                                modifier = Modifier.size(112.dp)
                            )

                            if (activeChallenge.kind == GameChallengeKind.RESCUE_DUCK_BRIDGE) {
                                Spacer(modifier = Modifier.width(12.dp))
                                RescueBridgeAndBrookCanvas(
                                    planksPlaced = placedPlankCount,
                                    requiredPlanks = activeChallenge.requiredCorrectCount,
                                    environment = selectedEnv,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(106.dp)
                                )
                            } else if (activeChallenge.kind == GameChallengeKind.RESCUE_BIRD_NEST_RTL) {
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "عُشُّ الْعُصْفُورِ (مِنَ الْيَمِينِ لِلْيَسَارِ):",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepPurple
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            for (slotIdx in activeChallenge.sequencePartsRightToLeft.indices) {
                                                val filled = nestPlacedTokens.getOrNull(slotIdx)
                                                Surface(
                                                    shape = RoundedCornerShape(14.dp),
                                                    color = if (filled != null) MintLight else SkyBlueLight.copy(alpha = 0.55f),
                                                    border = BorderStroke(2.dp, if (filled != null) FreshGreen else SkyBlue),
                                                    modifier = Modifier.size(48.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text(
                                                            text = filled ?: "؟",
                                                            fontSize = 20.sp,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = if (filled != null) DarkGreen else DeepBlue
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (!feedbackBanner.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (roundResolved) MintLight else ButtonGoldTop.copy(alpha = 0.22f)
                            ) {
                                Text(
                                    text = feedbackBanner!!,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (roundResolved) DarkGreen else DeepBlue,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Mission-Specific Interactive Controls
                if (activeChallenge.kind == GameChallengeKind.RESCUE_TURTLE_PATH) {
                    val targetChar = activeChallenge.target.linkedLetterChar ?: "ب"
                    val spec = remember(targetChar) {
                        ArabicHandwritingCatalog.getSpec(targetChar, LetterFormType.ISOLATED)
                            ?: ArabicHandwritingCatalog.getSpec("ب", LetterFormType.ISOLATED)!!
                    }
                    Surface(
                        shape = RoundedCornerShape(26.dp),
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
                            Text(
                                text = "تَتَبَّعْ مَسَارَ حَرْفِ ${spec.letterName} (${spec.letterId}) لِلسُّلَحْفَاةِ",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepBlue
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(210.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(Color(0xFFF0FDF4))
                                    .border(2.dp, FreshGreen.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                                    .onSizeChanged { canvasSize = it }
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
                                            onDragCancel = {
                                                currentStrokePoints = emptyList()
                                            }
                                        )
                                    }
                                    .pointerInput("tap_${activeChallenge.challengeId}") {
                                        detectTapGestures { tapOffset ->
                                            val nx = (tapOffset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                            val ny = (tapOffset.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                                            drawnStrokes.add(DrawnStroke(listOf(NormalizedPoint(nx, ny))))
                                        }
                                    }
                                    .testTag("rescue_handwriting_canvas")
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    // Guide strokes
                                    spec.bodyStrokes.forEach { guide ->
                                        if (guide.points.size >= 2) {
                                            val path = Path().apply {
                                                val p0 = guide.points.first()
                                                moveTo(p0.x * size.width, p0.y * size.height)
                                                guide.points.drop(1).forEach { pt ->
                                                    lineTo(pt.x * size.width, pt.y * size.height)
                                                }
                                            }
                                            drawPath(
                                                path = path,
                                                color = Color(0xFF94A3B8).copy(alpha = 0.45f),
                                                style = Stroke(width = 18f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                            )
                                        }
                                        guide.points.firstOrNull()?.let { start ->
                                            drawCircle(
                                                color = FreshGreen,
                                                radius = 12f,
                                                center = Offset(start.x * size.width, start.y * size.height)
                                            )
                                        }
                                    }
                                    spec.dots.forEach { d ->
                                        drawCircle(
                                            color = WarmOrange.copy(alpha = 0.45f),
                                            radius = 13f,
                                            center = Offset(d.x * size.width, d.y * size.height)
                                        )
                                    }

                                    // Child strokes
                                    val allStrokes = drawnStrokes.toList() +
                                        if (currentStrokePoints.isNotEmpty()) listOf(DrawnStroke(currentStrokePoints)) else emptyList()
                                    allStrokes.forEach { stroke ->
                                        if (stroke.points.size == 1) {
                                            val pt = stroke.points.first()
                                            drawCircle(
                                                color = DeepBlue,
                                                radius = 12f,
                                                center = Offset(pt.x * size.width, pt.y * size.height)
                                            )
                                        } else if (stroke.points.size >= 2) {
                                            val p = Path().apply {
                                                val first = stroke.points.first()
                                                moveTo(first.x * size.width, first.y * size.height)
                                                stroke.points.drop(1).forEach { pt ->
                                                    lineTo(pt.x * size.width, pt.y * size.height)
                                                }
                                            }
                                            drawPath(
                                                path = p,
                                                color = DeepBlue,
                                                style = Stroke(width = 14f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                            )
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
                                    testTag = "rescue_handwriting_clear"
                                )
                                Huroofi3DButton(
                                    text = "تَحَقَّقْ مِنَ الْمَسَارِ",
                                    icon = Icons.Default.CheckCircle,
                                    onClick = { evaluateTurtlePath() },
                                    style = ButtonStyle3D.GREEN,
                                    height = 48.dp,
                                    modifier = Modifier.weight(0.58f),
                                    testTag = "rescue_handwriting_check"
                                )
                            }
                        }
                    }
                } else {
                    // Choice Cards for Tasks 1..4
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        activeChallenge.options.forEachIndexed { idx, opt ->
                            val isUsed = opt.id in usedOptionIds
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = when {
                                    isUsed -> MintLight
                                    openedDoorId == opt.id -> ButtonGoldTop.copy(alpha = 0.25f)
                                    else -> CreamCardTop
                                },
                                shadowElevation = 7.dp,
                                border = BorderStroke(
                                    2.5.dp,
                                    if (isUsed) FreshGreen else GoldBevelMid
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(132.dp)
                                    .clickable(enabled = !isUsed && !roundResolved) {
                                        handleOptionSelection(opt)
                                    }
                                    .testTag("rescue_opt_$idx")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                if (isUsed) listOf(MintLight, FreshGreen.copy(alpha = 0.16f))
                                                else listOf(CreamCardTop, CreamCardBottom)
                                            )
                                        )
                                        .padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    when (activeChallenge.kind) {
                                        GameChallengeKind.RESCUE_BUNNY_DOOR -> {
                                            Box(contentAlignment = Alignment.Center) {
                                                RescueDoorCanvas(
                                                    label = opt.displayText,
                                                    isOpen = openedDoorId == opt.id,
                                                    isHighlighted = session.currentChallengeHintLevel > 0 && opt.isCorrect,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                                Surface(
                                                    shape = CircleShape,
                                                    color = CardWhite.copy(alpha = 0.94f),
                                                    shadowElevation = 2.dp
                                                ) {
                                                    Text(
                                                        text = opt.displayText,
                                                        fontSize = 26.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = DeepBlue,
                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                                    )
                                                }
                                            }
                                        }
                                        GameChallengeKind.RESCUE_ANIMAL_FEEDING -> {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                HuroofiCartoonIllustration(
                                                    key = opt.illustrationKey ?: opt.displayText,
                                                    contentDescription = opt.displayText,
                                                    modifier = Modifier.size(58.dp),
                                                    preferPhoto = false
                                                )
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(
                                                    text = opt.displayText,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = DeepBlue,
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }
                                        else -> {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Text(
                                                    text = opt.displayText,
                                                    fontSize = 32.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = if (isUsed) DarkGreen else DeepBlue
                                                )
                                                if (activeChallenge.kind == GameChallengeKind.RESCUE_DUCK_BRIDGE) {
                                                    Text(
                                                        text = if (isUsed) "وُضِعَ!" else "لَوْحُ جِسْرٍ",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isUsed) DarkGreen else AmberDark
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

        if (showAlbumDialog) {
            AnimalRescueAlbumAndEnvDialog(
                stars = stars,
                masteredLettersCount = masteredCount,
                customization = customization,
                onSelectEnv = onSelectRescueEnvironment,
                onDismiss = { showAlbumDialog = false }
            )
        }

        HuroofiPauseDialog(
            visible = session.pauseState == GamePauseState.PAUSED && completionResult == null,
            gameTitle = "إِنْقَاذُ الْحَيَوَانَاتِ",
            onResume = {
                session = EducationalGameEngine.resumeSession(session)
                onSaveSession(session)
            },
            onRestart = {
                onClearSession()
                completionResult = null
                session = EducationalGameEngine.createSession(
                    gameType = GameType.ANIMAL_RESCUE,
                    lettersProgress = lettersProgress,
                    skillProgress = skillProgress,
                    recentAttempts = recentAttempts,
                    recentGames = recentGames,
                    challengeCount = 6,
                    environmentId = customization.selectedRescueEnvironment.id
                )
            },
            onExit = {
                if (!session.isCompleted) onSaveSession(session)
                onNavigateBack()
            }
        )

        HuroofiCelebrationOverlay(
            visible = completionResult != null,
            title = "بَطَلُ إِنْقَاذِ الْحَيَوَانَاتِ!",
            subtitle = "أَنْقَذْتَ الْحَيَوَانَاتِ اللَّطِيفَةَ وَتَعَلَّمْتَ الْحُرُوفَ!",
            earnedStars = completionResult?.earnedStars ?: 0,
            companion = CharacterCompanion.BOY,
            unlockedBadges = completionResult?.rewardEvent?.unlockedCosmetics?.map { it.titleArabic } ?: emptyList(),
            onPlayAgain = {
                onClearSession()
                completionResult = null
                session = EducationalGameEngine.createSession(
                    gameType = GameType.ANIMAL_RESCUE,
                    lettersProgress = lettersProgress,
                    skillProgress = skillProgress,
                    recentAttempts = recentAttempts,
                    recentGames = recentGames,
                    challengeCount = 6,
                    environmentId = customization.selectedRescueEnvironment.id
                )
            },
            onDismiss = {
                onClearSession()
                completionResult = null
                onNavigateBack()
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AnimalRescueAlbumAndEnvDialog(
    stars: Int,
    masteredLettersCount: Int,
    customization: GameCustomizationState,
    onSelectEnv: (RescueEnvironment) -> Unit,
    onDismiss: () -> Unit
) {
    BasicAlertDialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = CardWhite,
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("animal_rescue_album_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "عَوَالِمُ الإِنْقَاذِ وَأَلْبُومُ الْحَيَوَانَاتِ",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepBlue,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "اخْتَرِ الْبِيئَةَ:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepPurple,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(6.dp))

                RescueEnvironment.values().forEach { env ->
                    val unlocked = EducationalGameEngine.isRescueEnvironmentUnlocked(env, stars, masteredLettersCount)
                    val selected = customization.selectedRescueEnvironment == env
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) MintLight else CardWhite,
                        border = BorderStroke(
                            2.dp,
                            if (selected) FreshGreen else if (unlocked) SkyBlue else Color.LightGray
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clickable(enabled = unlocked) { onSelectEnv(env) }
                            .testTag("rescue_env_${env.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(env.arabicName, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = DeepBlue)
                                Text(env.unlockRequirementLabel, fontSize = 10.sp, color = TextDark.copy(alpha = 0.72f))
                            }
                            if (!unlocked) {
                                Icon(Icons.Default.Lock, contentDescription = "مُقْفَلٌ", tint = Color.Gray, modifier = Modifier.size(18.dp))
                            } else if (selected) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "مُخْتَارٌ", tint = FreshGreen, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "أَصْدِقَاؤُكَ فِي الْأَلْبُومِ (${customization.rescuedAnimalIds.size}/8):",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepPurple,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(8.dp))

                val allAnimals = RescueAnimalSpecies.values().toList()
                allAnimals.chunked(2).forEach { rowAnimals ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowAnimals.forEach { animal ->
                            val rescued = animal.id in customization.rescuedAnimalIds
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (rescued) MintLight else Color(0xFFF1F5F9),
                                border = BorderStroke(1.5.dp, if (rescued) FreshGreen else Color(0xFFCBD5E1)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    RescueAnimalCharacterCanvas(
                                        species = animal,
                                        isHappy = rescued,
                                        modifier = Modifier
                                            .size(54.dp)
                                            .alpha(if (rescued) 1f else 0.35f)
                                    )
                                    Text(
                                        text = animal.arabicName,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepBlue,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = if (rescued) "تَمَّ إِنْقَاذُهُ!" else "لَمْ يُنْقَذْ بَعْدُ",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (rescued) DarkGreen else Color.Gray
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Huroofi3DButton(
                    text = "إِغْلَاقٌ",
                    onClick = onDismiss,
                    style = ButtonStyle3D.GREEN,
                    height = 48.dp,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "rescue_album_close"
                )
            }
        }
    }
}
