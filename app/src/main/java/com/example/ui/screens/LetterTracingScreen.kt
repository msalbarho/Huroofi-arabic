package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.HandwritingAttemptEntity
import com.example.data.model.ArabicCurriculum
import com.example.data.model.CharacterCompanion
import com.example.data.model.LetterItem
import com.example.handwriting.AdvancedHandwritingEngine
import com.example.handwriting.ArabicHandwritingCatalog
import com.example.handwriting.DrawnStroke
import com.example.handwriting.GuideStrokeSpec
import com.example.handwriting.HandwritingEvaluationResult
import com.example.handwriting.HandwritingStage
import com.example.handwriting.LetterFormType
import com.example.handwriting.NormalizedPoint
import com.example.ui.components.ButtonStyle3D
import com.example.ui.components.CircularIconButton3D
import com.example.ui.components.Huroofi3DButton
import com.example.ui.components.HuroofiAnimatedBackground
import com.example.ui.components.HuroofiBackgroundVariant
import com.example.ui.components.HuroofiMascot
import com.example.ui.components.HuroofiStarCounter
import com.example.ui.components.MascotMood
import com.example.ui.theme.AmberDark
import com.example.ui.theme.ButtonGoldTop
import com.example.ui.theme.ButtonPurpleBottom
import com.example.ui.theme.ButtonPurpleShadow
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.GoldenYellow
import com.example.ui.theme.LilacLight
import com.example.ui.theme.LocalAnimationsActive
import com.example.ui.theme.MintLight
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TracingPaperWarm
import com.example.ui.theme.TracingRuleBlue
import com.example.ui.theme.WarmOrange
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private data class TrailSparkle(
    val x: Float,
    val y: Float,
    val alpha: Float = 0.85f
)

@Composable
fun LetterTracingScreen(
    letterIndex: Int,
    stars: Int,
    handwritingAttempts: List<HandwritingAttemptEntity> = emptyList(),
    onNavigateBack: () -> Unit,
    onRecordHandwritingAttempt: (
        attemptId: String,
        evaluation: HandwritingEvaluationResult,
        assistanceUsed: Int
    ) -> Unit,
    onSpeak: (String) -> Unit,
    onPlayClip: (String, String?) -> Unit = { _, fallback -> if (fallback != null) onSpeak(fallback) },
    onStopAudio: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val letter: LetterItem = ArabicCurriculum.letters[letterIndex.coerceIn(0, ArabicCurriculum.letters.size - 1)]
    val animationsActive = LocalAnimationsActive.current

    var currentStageName by rememberSaveable(letter.char) { mutableStateOf(HandwritingStage.WATCH_AND_LEARN.name) }
    var selectedFormName by rememberSaveable(letter.char) { mutableStateOf(LetterFormType.ISOLATED.name) }

    val currentStage = HandwritingStage.valueOf(currentStageName)
    val selectedForm = LetterFormType.valueOf(selectedFormName)
    val spec = remember(letter.char, selectedForm) {
        ArabicHandwritingCatalog.getSpec(letter.char, selectedForm)
    }

    val letterAttempts = remember(handwritingAttempts, letter.char, selectedForm) {
        handwritingAttempts.filter { it.letterId == letter.char && it.letterShape == selectedForm.name }
    }
    val completedStages = remember(letterAttempts) {
        letterAttempts.filter { it.isCorrect }.map { it.trainingStage }.toSet()
    }
    val previousMistakeCount = remember(letterAttempts) {
        letterAttempts.count { !it.isCorrect }
    }

    val stateKey = "${letter.char}_${selectedForm.name}_${currentStage.name}"
    val completedStrokes = remember(stateKey) { mutableStateListOf<List<NormalizedPoint>>() }
    val activeStrokePoints = remember(stateKey) { mutableStateListOf<NormalizedPoint>() }
    val sparkles = remember(stateKey) { mutableStateListOf<TrailSparkle>() }

    var assistanceUsed by remember(stateKey) { mutableIntStateOf(0) }
    var stageFailures by remember(stateKey) { mutableIntStateOf(0) }
    var attemptNonce by remember(stateKey) { mutableStateOf(UUID.randomUUID().toString()) }
    var lastEvaluation by remember(stateKey) { mutableStateOf<HandwritingEvaluationResult?>(null) }

    var demoStrokeIndex by remember(stateKey) { mutableIntStateOf(0) }
    var demoStrokeProgress by remember(stateKey) { mutableFloatStateOf(0f) }
    var isPlayingDemo by remember(stateKey) { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()
    val pulseAnim = remember { Animatable(1f) }

    LaunchedEffect(animationsActive) {
        if (animationsActive) {
            pulseAnim.animateTo(
                targetValue = 1.24f,
                animationSpec = infiniteRepeatable(
                    animation = tween(850, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                )
            )
        } else {
            pulseAnim.snapTo(1f)
        }
    }

    LaunchedEffect(sparkles.size) {
        if (sparkles.isNotEmpty()) {
            delay(45)
            for (i in sparkles.lastIndex downTo 0) {
                val nextAlpha = sparkles[i].alpha - 0.14f
                if (nextAlpha <= 0f) {
                    sparkles.removeAt(i)
                } else {
                    sparkles[i] = sparkles[i].copy(alpha = nextAlpha)
                }
            }
        }
    }

    suspend fun playStrokeAnimation(singleStrokeIdx: Int? = null) {
        if (isPlayingDemo) return
        val guideStrokes = spec.strokes
        if (guideStrokes.isEmpty()) return
        isPlayingDemo = true
        try {
            val range = if (singleStrokeIdx != null && singleStrokeIdx in guideStrokes.indices) {
                singleStrokeIdx..singleStrokeIdx
            } else {
                guideStrokes.indices
            }
            for (sIdx in range) {
                demoStrokeIndex = sIdx
                val stepDelay = if (guideStrokes[sIdx].isDotStroke) 18L else 22L
                for (step in 0..45) {
                    demoStrokeProgress = step / 45f
                    delay(stepDelay)
                }
                delay(180)
            }
        } finally {
            isPlayingDemo = false
        }
    }

    var stageSpokenOnce by rememberSaveable(stateKey) { mutableStateOf(false) }

    LaunchedEffect(stateKey) {
        if (currentStage == HandwritingStage.WATCH_AND_LEARN) {
            if (!stageSpokenOnce) {
                stageSpokenOnce = true
                onPlayClip("instruction_start_tracing", "شَاهِدْ كَيْفَ نَكْتُبُ حَرْفَ ${letter.name}!")
            }
            delay(250)
            playStrokeAnimation()
        } else if (!stageSpokenOnce) {
            stageSpokenOnce = true
            val (clipId, intro) = when (currentStage) {
                HandwritingStage.FULL_TRACING -> "tracing_stage_full" to "تَتَبَّعِ الْمَسَارَ مِنَ النُّقْطَةِ الْخَضْرَاءِ!"
                HandwritingStage.PARTIAL_ASSISTANCE -> "tracing_stage_partial" to "أَنْتَ تَتَقَدَّمُ! اكْتُبِ الْحَرْفَ بِمُسَاعَدَةٍ خَفِيفَةٍ."
                HandwritingStage.FREE_WRITING -> "tracing_stage_free" to "الْآنَ اكْتُبْ حَرْفَ ${letter.name} بِنَفْسِكَ عَلَى اللَّوْحَةِ!"
                HandwritingStage.WATCH_AND_LEARN -> "" to ""
            }
            if (clipId.isNotEmpty()) {
                onPlayClip(clipId, intro)
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { onStopAudio() }
    }

    val activeGuideIdx = completedStrokes.size.coerceIn(0, (spec.strokes.size - 1).coerceAtLeast(0))
    val roboMessage = when {
        lastEvaluation != null -> lastEvaluation!!.feedbackMessageAr
        currentStage == HandwritingStage.WATCH_AND_LEARN ->
            "شَاهِدِ السَّهْمَ الذَّهَبِيَّ، ثُمَّ ابْدَأِ التَّتَبُّعَ!"
        currentStage == HandwritingStage.FREE_WRITING ->
            "اكْتُبْ حَرْفَ ${letter.name} بِنَفْسِكَ وَلَا تَنْسَ النِّقَاطَ!"
        else -> spec.strokes.getOrNull(activeGuideIdx)?.hintText
            ?: "ابْدَأْ مِنَ النُّقْطَةِ الْخَضْرَاءِ!"
    }

    val isAccepted = lastEvaluation?.isAccepted == true

    fun evaluateCurrentDrawing() {
        if (currentStage == HandwritingStage.WATCH_AND_LEARN) return
        val allStrokes = (completedStrokes.toList() +
            if (activeStrokePoints.size >= 2) listOf(activeStrokePoints.toList()) else emptyList())
            .map { DrawnStroke(it) }

        val eval = AdvancedHandwritingEngine.evaluate(
            spec = spec,
            drawnStrokes = allStrokes,
            stage = currentStage,
            childAge = 6,
            assistanceUsed = assistanceUsed,
            previousMistakes = previousMistakeCount + stageFailures
        )
        lastEvaluation = eval
        if (!eval.isAccepted) {
            stageFailures += 1
        }
        onSpeak(eval.feedbackMessageAr)

        if (allStrokes.isNotEmpty()) {
            val id = "${attemptNonce}_${if (eval.isAccepted) "ok" else "try_$stageFailures"}"
            onRecordHandwritingAttempt(id, eval, assistanceUsed)
        }
    }

    fun advanceToNextStage() {
        val next = when (currentStage) {
            HandwritingStage.WATCH_AND_LEARN -> HandwritingStage.FULL_TRACING
            HandwritingStage.FULL_TRACING -> HandwritingStage.PARTIAL_ASSISTANCE
            HandwritingStage.PARTIAL_ASSISTANCE -> HandwritingStage.FREE_WRITING
            HandwritingStage.FREE_WRITING -> {
                onNavigateBack()
                return
            }
        }
        currentStageName = next.name
    }

    Box(modifier = modifier.fillMaxSize()) {
        HuroofiAnimatedBackground(variant = HuroofiBackgroundVariant.DEFAULT_SKY)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CircularIconButton3D(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        onClick = onNavigateBack,
                        size = 48.dp,
                        backgroundColor = ButtonPurpleBottom,
                        shadowColor = ButtonPurpleShadow,
                        contentDescription = "رُجُوعٌ",
                        testTag = "tracing_back_button"
                    )

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = CardWhite,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .height(48.dp)
                            .border(2.dp, SkyBlueLight, RoundedCornerShape(22.dp))
                            .clickable { onSpeak("${letter.name}... ${letter.char}") }
                            .testTag("tracing_audio_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = "نُطْقُ الْحَرْفِ",
                                tint = DeepBlue,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "${letter.name} (${displayCharForForm(letter, selectedForm)})",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepBlue
                            )
                        }
                    }

                    HuroofiStarCounter(stars = stars)
                }

                // 4-Stage Visual Stepper
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HandwritingStage.values().forEach { stage ->
                        val isSelected = stage == currentStage
                        val isDone = completedStages.contains(stage.name)
                        val bgColor = when {
                            isSelected -> DeepBlue
                            isDone -> MintLight
                            else -> CardWhite.copy(alpha = 0.90f)
                        }
                        val textColor = when {
                            isSelected -> Color.White
                            isDone -> DarkGreen
                            else -> TextDark
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = bgColor,
                            shadowElevation = if (isSelected) 4.dp else 1.dp,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) ButtonGoldTop else if (isDone) FreshGreen else CardWhite,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { currentStageName = stage.name }
                                .testTag("tracing_stage_${stage.stepNumber}")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    if (isDone && !isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = textColor,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                    Text(
                                        text = "${stage.stepNumber}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = textColor
                                    )
                                }
                                Text(
                                    text = shortStageTitle(stage),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Letter Form Selector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LetterFormType.values().forEach { form ->
                        val active = form == selectedForm
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) LilacLight else CardWhite.copy(alpha = 0.85f),
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .border(
                                    width = if (active) 2.dp else 1.dp,
                                    color = if (active) DeepPurple else CardWhite,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { selectedFormName = form.name }
                                .testTag("tracing_form_${form.name.lowercase()}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${displayCharForForm(letter, form)} ${shortFormLabel(form)}",
                                    fontSize = 12.sp,
                                    fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    color = if (active) DeepPurple else TextMuted
                                )
                            }
                        }
                    }
                }

                // Robo Guide Strip (using HuroofiMascot, zero emoji)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isAccepted) MintLight else CardWhite.copy(alpha = 0.96f),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, if (isAccepted) FreshGreen else SkyBlueLight, RoundedCornerShape(20.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HuroofiMascot(
                            companion = CharacterCompanion.ROBOT,
                            mood = if (isAccepted) MascotMood.CELEBRATING else MascotMood.HINTING,
                            size = 44.dp
                        )
                        Text(
                            text = roboMessage,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isAccepted) DarkGreen else TextDark,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(ButtonGoldTop)
                                .border(1.5.dp, CardWhite, CircleShape)
                                .clickable { onSpeak(roboMessage) }
                                .testTag("tracing_robo_replay"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = "إِعَادَةُ التَّوْجِيهِ",
                                tint = TextDark,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Sunlit Adventure Notebook Canvas
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .shadow(10.dp, RoundedCornerShape(30.dp))
                        .clip(RoundedCornerShape(30.dp))
                        .border(4.dp, CardWhite, RoundedCornerShape(30.dp))
                        .border(2.dp, SkyBlueLight, RoundedCornerShape(30.dp)),
                    shape = RoundedCornerShape(30.dp),
                    color = TracingPaperWarm
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        val interactiveModifier = if (currentStage != HandwritingStage.WATCH_AND_LEARN && !isAccepted) {
                            Modifier.pointerInput(stateKey) {
                                awaitEachGesture {
                                    val down = awaitFirstDown(requireUnconsumed = false)
                                    down.consume()
                                    val w = size.width.toFloat().coerceAtLeast(1f)
                                    val h = size.height.toFloat().coerceAtLeast(1f)
                                    activeStrokePoints.clear()
                                    val startPt = NormalizedPoint(
                                        (down.position.x / w).coerceIn(0f, 1f),
                                        (down.position.y / h).coerceIn(0f, 1f)
                                    )
                                    activeStrokePoints.add(startPt)
                                    if (animationsActive) {
                                        sparkles.add(TrailSparkle(startPt.x, startPt.y))
                                    }

                                    val pointerId = down.id
                                    while (true) {
                                        val event = awaitPointerEvent()
                                        val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                                        if (!change.pressed) {
                                            change.consume()
                                            break
                                        }
                                        change.consume()
                                        val pt = NormalizedPoint(
                                            (change.position.x / w).coerceIn(0f, 1f),
                                            (change.position.y / h).coerceIn(0f, 1f)
                                        )
                                        val prev = activeStrokePoints.lastOrNull()
                                        if (prev == null || hypot(pt.x - prev.x, pt.y - prev.y) > 0.005f) {
                                            activeStrokePoints.add(pt)
                                            if (animationsActive && sparkles.size < 45) {
                                                sparkles.add(TrailSparkle(pt.x, pt.y))
                                            }
                                        }
                                    }
                                    if (activeStrokePoints.isNotEmpty()) {
                                        completedStrokes.add(activeStrokePoints.toList())
                                        activeStrokePoints.clear()
                                        lastEvaluation = null
                                    }
                                }
                            }
                        } else {
                            Modifier
                        }

                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .then(interactiveModifier)
                                .testTag("tracing_canvas")
                                .semantics {
                                    contentDescription = "لَوْحَةُ كِتَابَةِ حَرْفِ ${letter.name}"
                                }
                        ) {
                            val canvasW = size.width
                            val canvasH = size.height

                            // Warm adventure notebook horizontal guide rules
                            drawLine(
                                color = TracingRuleBlue.copy(alpha = 0.25f),
                                start = Offset(canvasW * 0.06f, canvasH * 0.34f),
                                end = Offset(canvasW * 0.94f, canvasH * 0.34f),
                                strokeWidth = 2f
                            )
                            drawLine(
                                color = TracingRuleBlue.copy(alpha = 0.65f),
                                start = Offset(canvasW * 0.06f, canvasH * 0.68f),
                                end = Offset(canvasW * 0.94f, canvasH * 0.68f),
                                strokeWidth = 3.5f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f), 0f)
                            )

                            when (currentStage) {
                                HandwritingStage.WATCH_AND_LEARN -> {
                                    drawFullLetterGuides(
                                        strokes = spec.strokes,
                                        accentColor = Color(letter.accentColor),
                                        completedCount = demoStrokeIndex,
                                        retryIndices = emptySet(),
                                        pulseScale = pulseAnim.value,
                                        activeIndex = demoStrokeIndex
                                    )
                                    drawDemoCursor(
                                        strokes = spec.strokes,
                                        strokeIdx = demoStrokeIndex,
                                        progress = demoStrokeProgress,
                                        isPlaying = isPlayingDemo
                                    )
                                }

                                HandwritingStage.FULL_TRACING -> {
                                    val retrySet = lastEvaluation?.strokeNeedsRetryIndices?.toSet() ?: emptySet()
                                    drawFullLetterGuides(
                                        strokes = spec.strokes,
                                        accentColor = Color(letter.accentColor),
                                        completedCount = completedStrokes.size,
                                        retryIndices = retrySet,
                                        pulseScale = pulseAnim.value,
                                        activeIndex = activeGuideIdx
                                    )
                                    if (isPlayingDemo) {
                                        drawDemoCursor(spec.strokes, demoStrokeIndex, demoStrokeProgress, true)
                                    }
                                }

                                HandwritingStage.PARTIAL_ASSISTANCE -> {
                                    val retrySet = lastEvaluation?.strokeNeedsRetryIndices?.toSet() ?: emptySet()
                                    val showExtraHelp = assistanceUsed > 0 || stageFailures >= 2
                                    drawPartialAssistanceGuides(
                                        strokes = spec.strokes,
                                        accentColor = Color(letter.accentColor),
                                        activeIndex = activeGuideIdx,
                                        retryIndices = retrySet,
                                        showFaintDash = showExtraHelp,
                                        pulseScale = pulseAnim.value
                                    )
                                    if (isPlayingDemo) {
                                        drawDemoCursor(spec.strokes, demoStrokeIndex, demoStrokeProgress, true)
                                    }
                                }

                                HandwritingStage.FREE_WRITING -> {
                                    if (isPlayingDemo) {
                                        drawDemoCursor(spec.strokes, demoStrokeIndex, demoStrokeProgress, true)
                                    }
                                }
                            }

                            val strokeColor = if (isAccepted) FreshGreen else DeepBlue
                            completedStrokes.forEach { strokePts ->
                                drawUserNormalizedStroke(strokePts, strokeColor, canvasW, canvasH)
                            }
                            if (activeStrokePoints.isNotEmpty()) {
                                drawUserNormalizedStroke(activeStrokePoints, Color(letter.accentColor), canvasW, canvasH)
                            }

                            if (animationsActive) {
                                sparkles.forEach { sp ->
                                    drawCircle(
                                        color = GoldenYellow.copy(alpha = sp.alpha * 0.78f),
                                        radius = 10f * sp.alpha + 3f,
                                        center = Offset(sp.x * canvasW, sp.y * canvasH)
                                    )
                                }
                            }
                        }

                        if (currentStage == HandwritingStage.FREE_WRITING) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = LilacLight,
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = displayCharForForm(letter, selectedForm),
                                        fontSize = 30.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = DeepPurple
                                    )
                                    Text(
                                        text = "نَمُوذَجٌ",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepPurple
                                    )
                                }
                            }
                        }

                        androidx.compose.animation.AnimatedVisibility(
                            visible = isAccepted,
                            enter = fadeIn(),
                            exit = fadeOut(),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = CardWhite.copy(alpha = 0.97f),
                                shadowElevation = 8.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(2.dp, FreshGreen, RoundedCornerShape(22.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = null,
                                            tint = GoldenYellow,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Column {
                                            Text(
                                                text = lastEvaluation?.feedbackMessageAr ?: "أَحْسَنْتَ!",
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = DarkGreen
                                            )
                                            Text(
                                                text = "الدِّقَّةُ: ${lastEvaluation?.overallScore ?: 0}%",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TextMuted
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Huroofi3DButton(
                                        text = if (currentStage == HandwritingStage.FREE_WRITING) "إِنْهَاءٌ" else "الْمَرْحَلَةُ التَّالِيَةُ",
                                        onClick = { advanceToNextStage() },
                                        style = ButtonStyle3D.GREEN,
                                        fontSize = 14,
                                        height = 48.dp,
                                        testTag = "tracing_continue_button"
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Action Controls
                if (currentStage == HandwritingStage.WATCH_AND_LEARN) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Huroofi3DButton(
                            text = "شَاهِدْ مَرَّةً أُخْرَى",
                            icon = Icons.Default.PlayArrow,
                            onClick = {
                                coroutineScope.launch { playStrokeAnimation() }
                            },
                            style = ButtonStyle3D.BLUE,
                            fontSize = 15,
                            height = 54.dp,
                            modifier = Modifier.weight(1f),
                            testTag = "tracing_demo_button"
                        )
                        Huroofi3DButton(
                            text = "ابْدَأِ التَّتَبُّعَ!",
                            icon = Icons.Default.AutoAwesome,
                            onClick = { currentStageName = HandwritingStage.FULL_TRACING.name },
                            style = ButtonStyle3D.GREEN,
                            fontSize = 15,
                            height = 54.dp,
                            modifier = Modifier.weight(1f),
                            testTag = "tracing_start_stage2_button"
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Huroofi3DButton(
                            text = "تَرَاجُعٌ",
                            icon = Icons.Default.Refresh,
                            onClick = {
                                if (completedStrokes.isNotEmpty() && !isAccepted) {
                                    completedStrokes.removeAt(completedStrokes.lastIndex)
                                    lastEvaluation = null
                                }
                            },
                            style = ButtonStyle3D.PURPLE,
                            fontSize = 13,
                            height = 54.dp,
                            modifier = Modifier.weight(0.95f),
                            testTag = "tracing_undo_button"
                        )

                        Huroofi3DButton(
                            text = "امْسَحْ",
                            icon = Icons.Default.Delete,
                            onClick = {
                                completedStrokes.clear()
                                activeStrokePoints.clear()
                                lastEvaluation = null
                                attemptNonce = UUID.randomUUID().toString()
                            },
                            style = ButtonStyle3D.ORANGE,
                            fontSize = 13,
                            height = 54.dp,
                            modifier = Modifier.weight(0.95f),
                            testTag = "tracing_clear_button"
                        )

                        Huroofi3DButton(
                            text = "مُسَاعَدَةٌ",
                            icon = Icons.Default.PlayArrow,
                            onClick = {
                                assistanceUsed += 1
                                val targetIdx = lastEvaluation?.strokeNeedsRetryIndices?.firstOrNull()
                                    ?: activeGuideIdx
                                coroutineScope.launch { playStrokeAnimation(targetIdx) }
                            },
                            style = ButtonStyle3D.BLUE,
                            fontSize = 13,
                            height = 54.dp,
                            modifier = Modifier.weight(1f),
                            testTag = "tracing_demo_button"
                        )

                        Huroofi3DButton(
                            text = "تَحَقَّقْ",
                            icon = Icons.Default.Check,
                            onClick = {
                                if (!isAccepted) {
                                    evaluateCurrentDrawing()
                                }
                            },
                            style = ButtonStyle3D.GREEN,
                            fontSize = 14,
                            height = 54.dp,
                            modifier = Modifier.weight(1.1f),
                            testTag = "tracing_verify_button"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Spacer(modifier = Modifier.navigationBarsPadding())
            }
        }
    }
}

private fun DrawScope.drawFullLetterGuides(
    strokes: List<GuideStrokeSpec>,
    accentColor: Color,
    completedCount: Int,
    retryIndices: Set<Int>,
    pulseScale: Float,
    activeIndex: Int
) {
    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 16f), 0f)
    val w = size.width
    val h = size.height

    strokes.forEachIndexed { idx, stroke ->
        if (stroke.points.isEmpty()) return@forEachIndexed
        val isRetryHighlight = retryIndices.contains(idx)
        val isCompleted = idx < completedCount && !isRetryHighlight
        val color = when {
            isRetryHighlight -> WarmOrange.copy(alpha = 0.72f)
            isCompleted -> FreshGreen.copy(alpha = 0.55f)
            else -> accentColor.copy(alpha = 0.34f)
        }

        if (stroke.isDotStroke) {
            val pt = stroke.points.first()
            val center = Offset(pt.x * w, pt.y * h)
            drawCircle(
                color = color,
                radius = if (isRetryHighlight) 24f * pulseScale else 20f,
                center = center,
                style = Stroke(width = 5f, pathEffect = dashEffect)
            )
            drawCircle(
                color = if (isRetryHighlight) WarmOrange else color,
                radius = 9f,
                center = center
            )
        } else {
            val path = Path().apply {
                val first = stroke.points.first()
                moveTo(first.x * w, first.y * h)
                for (i in 1 until stroke.points.size) {
                    lineTo(stroke.points[i].x * w, stroke.points[i].y * h)
                }
            }
            drawPath(
                path = path,
                color = color,
                style = Stroke(
                    width = 30f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                    pathEffect = dashEffect
                )
            )
            val start = Offset(stroke.points.first().x * w, stroke.points.first().y * h)
            val startRadius = if (idx == activeIndex || isRetryHighlight) 20f * pulseScale else 14f
            drawCircle(color = FreshGreen, radius = startRadius, center = start)
            drawCircle(color = CardWhite, radius = 8f, center = start)

            if (stroke.points.size >= 2) {
                val p1 = stroke.points[0]
                val p2 = stroke.points[1]
                drawDirectionArrow(
                    from = Offset(p1.x * w, p1.y * h),
                    to = Offset(p2.x * w, p2.y * h),
                    color = DeepBlue.copy(alpha = 0.75f)
                )
            }
        }
    }
}

private fun DrawScope.drawPartialAssistanceGuides(
    strokes: List<GuideStrokeSpec>,
    accentColor: Color,
    activeIndex: Int,
    retryIndices: Set<Int>,
    showFaintDash: Boolean,
    pulseScale: Float
) {
    val w = size.width
    val h = size.height
    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 20f), 0f)

    strokes.forEachIndexed { idx, stroke ->
        if (stroke.points.isEmpty()) return@forEachIndexed
        val isRetry = retryIndices.contains(idx)
        val isActive = idx == activeIndex || isRetry

        if (showFaintDash || isRetry) {
            if (stroke.isDotStroke) {
                val c = Offset(stroke.points.first().x * w, stroke.points.first().y * h)
                drawCircle(
                    color = (if (isRetry) WarmOrange else accentColor).copy(alpha = 0.45f),
                    radius = 16f,
                    center = c,
                    style = Stroke(width = 4f, pathEffect = dashEffect)
                )
            } else {
                val path = Path().apply {
                    moveTo(stroke.points.first().x * w, stroke.points.first().y * h)
                    for (i in 1 until stroke.points.size) {
                        lineTo(stroke.points[i].x * w, stroke.points[i].y * h)
                    }
                }
                drawPath(
                    path = path,
                    color = (if (isRetry) WarmOrange else accentColor).copy(alpha = 0.22f),
                    style = Stroke(width = 22f, cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = dashEffect)
                )
            }
        }

        val start = Offset(stroke.points.first().x * w, stroke.points.first().y * h)
        if (stroke.isDotStroke) {
            drawCircle(
                color = if (isRetry) WarmOrange else accentColor.copy(alpha = 0.35f),
                radius = 10f,
                center = start
            )
        } else {
            drawCircle(
                color = FreshGreen.copy(alpha = if (isActive) 0.95f else 0.45f),
                radius = if (isActive) 18f * pulseScale else 11f,
                center = start
            )
            if (isActive && stroke.points.size >= 2) {
                drawDirectionArrow(
                    from = start,
                    to = Offset(stroke.points[1].x * w, stroke.points[1].y * h),
                    color = DeepBlue.copy(alpha = 0.65f)
                )
            }
            val end = Offset(stroke.points.last().x * w, stroke.points.last().y * h)
            drawCircle(color = AmberDark.copy(alpha = 0.35f), radius = 8f, center = end)
        }
    }
}

private fun DrawScope.drawDemoCursor(
    strokes: List<GuideStrokeSpec>,
    strokeIdx: Int,
    progress: Float,
    isPlaying: Boolean
) {
    if (!isPlaying) return
    val stroke = strokes.getOrNull(strokeIdx) ?: return
    if (stroke.points.isEmpty()) return
    val w = size.width
    val h = size.height

    if (stroke.isDotStroke) {
        val pt = stroke.points.first()
        drawCircle(
            color = GoldenYellow,
            radius = 24f * (0.7f + progress * 0.4f),
            center = Offset(pt.x * w, pt.y * h)
        )
        return
    }

    val pts = stroke.points
    val scaled = progress * (pts.size - 1).coerceAtLeast(1)
    val idx = scaled.toInt().coerceIn(0, (pts.size - 2).coerceAtLeast(0))
    val frac = (scaled - idx).coerceIn(0f, 1f)
    val p0 = pts[idx]
    val p1 = pts[(idx + 1).coerceAtMost(pts.lastIndex)]
    val cx = (p0.x + (p1.x - p0.x) * frac) * w
    val cy = (p0.y + (p1.y - p0.y) * frac) * h

    val animPath = Path().apply {
        moveTo(pts.first().x * w, pts.first().y * h)
        for (i in 1..idx) {
            lineTo(pts[i].x * w, pts[i].y * h)
        }
        lineTo(cx, cy)
    }
    drawPath(
        path = animPath,
        color = WarmOrange.copy(alpha = 0.78f),
        style = Stroke(width = 24f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    drawCircle(
        color = ButtonGoldTop,
        radius = 22f,
        center = Offset(cx, cy)
    )
    drawCircle(
        color = CardWhite,
        radius = 9f,
        center = Offset(cx, cy)
    )
}

private fun DrawScope.drawDirectionArrow(from: Offset, to: Offset, color: Color) {
    val dx = to.x - from.x
    val dy = to.y - from.y
    val len = hypot(dx, dy)
    if (len < 12f) return
    val ux = dx / len
    val uy = dy / len
    val tip = Offset(from.x + ux * 46f, from.y + uy * 46f)
    val angle = atan2(uy, ux)
    val headLen = 16f
    val left = Offset(
        tip.x - headLen * cos(angle - 0.55f),
        tip.y - headLen * sin(angle - 0.55f)
    )
    val right = Offset(
        tip.x - headLen * cos(angle + 0.55f),
        tip.y - headLen * sin(angle + 0.55f)
    )
    drawLine(color = color, start = from, end = tip, strokeWidth = 5f, cap = StrokeCap.Round)
    drawLine(color = color, start = tip, end = left, strokeWidth = 5f, cap = StrokeCap.Round)
    drawLine(color = color, start = tip, end = right, strokeWidth = 5f, cap = StrokeCap.Round)
}

private fun DrawScope.drawUserNormalizedStroke(
    points: List<NormalizedPoint>,
    color: Color,
    canvasW: Float,
    canvasH: Float
) {
    if (points.isEmpty()) return
    if (points.size == 1) {
        drawCircle(
            color = color,
            radius = 14f,
            center = Offset(points.first().x * canvasW, points.first().y * canvasH)
        )
        return
    }
    val userPath = Path().apply {
        moveTo(points.first().x * canvasW, points.first().y * canvasH)
        for (i in 1 until points.size) {
            lineTo(points[i].x * canvasW, points[i].y * canvasH)
        }
    }
    drawPath(
        path = userPath,
        color = color,
        style = Stroke(width = 22f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun displayCharForForm(letter: LetterItem, form: LetterFormType): String {
    return when (form) {
        LetterFormType.ISOLATED -> letter.shapes.isolated
        LetterFormType.INITIAL -> letter.shapes.initial
        LetterFormType.MEDIAL -> letter.shapes.medial
        LetterFormType.FINAL -> letter.shapes.final
    }
}

private fun shortFormLabel(form: LetterFormType): String {
    return when (form) {
        LetterFormType.ISOLATED -> "مُنْفَصِل"
        LetterFormType.INITIAL -> "أَوَّل"
        LetterFormType.MEDIAL -> "وَسَط"
        LetterFormType.FINAL -> "آخِر"
    }
}

private fun shortStageTitle(stage: HandwritingStage): String {
    return when (stage) {
        HandwritingStage.WATCH_AND_LEARN -> "شَاهِدْ"
        HandwritingStage.FULL_TRACING -> "تَتَبُّعٌ"
        HandwritingStage.PARTIAL_ASSISTANCE -> "مُسَاعَدَةٌ"
        HandwritingStage.FREE_WRITING -> "حُرٌّ"
    }
}
