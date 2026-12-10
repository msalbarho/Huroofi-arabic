package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.HandwritingAttemptEntity
import com.example.data.model.ArabicCurriculum
import com.example.handwriting.AdvancedHandwritingEngine
import com.example.handwriting.ArabicHandwritingCatalog
import com.example.handwriting.DrawnStroke
import com.example.handwriting.HandwritingEvaluationResult
import com.example.handwriting.HandwritingFeedback
import com.example.handwriting.HandwritingIssueKind
import com.example.handwriting.HandwritingStage
import com.example.handwriting.LetterFormType
import com.example.handwriting.NotoArabicTracing
import com.example.handwriting.packHandwritingInk
import com.example.handwriting.restoreHandwritingInk
import com.example.handwriting.NormalizedPoint
import com.example.ui.components.ButtonStyle3D
import com.example.ui.components.Huroofi3DButton
import com.example.ui.components.HuroofiAnimatedBackground
import com.example.ui.components.HuroofiBackgroundVariant
import com.example.ui.components.HuroofiPoseFigure
import com.example.ui.components.HuroofiStarCounter
import com.example.ui.components.LearningMoment
import com.example.ui.components.MascotMood
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.LilacLight
import com.example.ui.theme.LocalAnimationsActive
import com.example.ui.theme.MintLight
import com.example.ui.theme.TextDark
import java.util.UUID
import kotlinx.coroutines.delay

private val NotoWritingFont = FontFamily(Font(R.font.noto_naskh_arabic))

private val InkSaver = listSaver<List<DrawnStroke>, FloatArray>(
    save = { packHandwritingInk(it) },
    restore = ::restoreHandwritingInk
)

@Composable
fun LetterTracingScreen(
    letterIndex: Int,
    stars: Int,
    handwritingAttempts: List<HandwritingAttemptEntity> = emptyList(),
    onNavigateBack: () -> Unit,
    onRecordHandwritingAttempt: (String, HandwritingEvaluationResult, Int) -> Unit,
    onSpeak: (String) -> Unit,
    onPlayClip: (String, String?) -> Unit = { _, fallback -> if (fallback != null) onSpeak(fallback) },
    onStopAudio: () -> Unit = {},
    modifier: Modifier = Modifier,
    useYoungerAgeCriteria: Boolean = false,
    onOpenWordWriting: (() -> Unit)? = null,
    onOpenMotorReadiness: (() -> Unit)? = null
) {
    val letter = ArabicCurriculum.letters[letterIndex.coerceIn(ArabicCurriculum.letters.indices)]
    val motion = LocalAnimationsActive.current

    var stage by rememberSaveable(letter.char) { mutableStateOf(HandwritingStage.WATCH_AND_LEARN) }
    var form by rememberSaveable(letter.char) { mutableStateOf(LetterFormType.ISOLATED) }
    val catalogSpec = remember(letter.char, form) { ArabicHandwritingCatalog.getSpec(letter.char, form) }
    val context = LocalContext.current
    val glyph = remember(context, catalogSpec) { NotoTracingGlyphs.get(context, catalogSpec) }
    val spec = glyph?.spec ?: catalogSpec
    val attempts = remember(handwritingAttempts, letter.char, form) {
        handwritingAttempts.filter { it.letterId == letter.char && it.letterShape == form.name }
    }
    val completedStages = remember(attempts) {
        attempts.filter {
            it.isCorrect && (it.trainingStage != HandwritingStage.FREE_WRITING.name || it.assistanceUsed == 0)
        }.map { it.trainingStage }.toSet()
    }

    val stateKey = "${letter.char}_${form.name}_${stage.name}"
    var ink by rememberSaveable(stateKey, stateSaver = InkSaver) { mutableStateOf(emptyList<DrawnStroke>()) }
    val preview = remember(stateKey) { mutableStateListOf<NormalizedPoint>() }
    var inputVersion by remember(stateKey) { mutableIntStateOf(0) }
    var assistanceUsed by rememberSaveable(stateKey) { mutableIntStateOf(0) }
    var failures by rememberSaveable(stateKey) { mutableIntStateOf(0) }
    var attemptNonce by rememberSaveable(stateKey) { mutableStateOf(UUID.randomUUID().toString()) }
    var accepted by rememberSaveable(stateKey) { mutableStateOf(false) }
    var feedback by rememberSaveable(stateKey) { mutableStateOf<String?>(null) }
    var retryGuide by rememberSaveable(stateKey) { mutableStateOf<Int?>(null) }
    var repairInkIndex by rememberSaveable(stateKey) { mutableStateOf<Int?>(null) }
    var replacementIndex by rememberSaveable(stateKey) { mutableStateOf<Int?>(null) }
    var checkedInk by rememberSaveable(stateKey) { mutableStateOf(false) }
    var feedbackClip by rememberSaveable(stateKey) { mutableStateOf<String?>(null) }

    val mistakes = attempts.count {
        !it.isCorrect && !it.attemptId.startsWith("${attemptNonce}_")
    } + failures
    val priorStageSetbacks = attempts.asSequence()
        .filter { it.trainingStage == stage.name && !it.attemptId.startsWith("${attemptNonce}_") }
        .takeWhile { !it.isCorrect }.count().coerceAtMost(3)
    val setbacks = priorStageSetbacks + failures
    val independentPractice = HandwritingStage.FREE_WRITING.name in completedStages
    val partialGuideFraction = when {
        setbacks >= 3 -> 0.25f
        independentPractice -> 0f
        useYoungerAgeCriteria -> 0.19f
        else -> 0.12f
    }
    val criteria = remember(spec, stage, mistakes, useYoungerAgeCriteria) {
        AdvancedHandwritingEngine.computeAdaptiveCriteria(
            spec, stage, previousMistakes = mistakes, useYoungerAgeCriteria = useYoungerAgeCriteria
        )
    }
    val currentGuidedStroke = remember(spec, ink, criteria, stage) {
        if (stage == HandwritingStage.FULL_TRACING || stage == HandwritingStage.PARTIAL_ASSISTANCE) {
            AdvancedHandwritingEngine.guidedStrokeIndex(spec.strokes, ink, criteria)
        } else {
            0
        }
    }

    val progress = remember(stateKey) { Animatable(0f) }
    var demoRange by remember(stateKey) {
        mutableStateOf<IntRange?>(if (stage == HandwritingStage.WATCH_AND_LEARN) spec.strokes.indices else null)
    }
    var demoIndex by remember(stateKey) { mutableIntStateOf(0) }
    var staticStep by rememberSaveable(stateKey) { mutableIntStateOf(0) }
    var demoRequest by remember(stateKey) { mutableIntStateOf(0) }
    val activeGuide = when {
        accepted -> spec.strokes.size
        stage == HandwritingStage.WATCH_AND_LEARN -> staticStep
        else -> retryGuide ?: currentGuidedStroke
    }

    LaunchedEffect(stateKey, motion, demoRequest) {
        if (!motion) return@LaunchedEffect
        val range = demoRange ?: return@LaunchedEffect
        for (index in range) {
            demoIndex = index
            progress.snapTo(0f)
            progress.animateTo(
                1f,
                tween(if (spec.strokes[index].isDotStroke) 300 else 900, easing = LinearEasing)
            )
            delay(180)
        }
        demoRange = null
    }

    var stageSpokenOnce by rememberSaveable(stateKey) { mutableStateOf(false) }
    LaunchedEffect(stateKey) {
        if (stageSpokenOnce) return@LaunchedEffect
        stageSpokenOnce = true
        val (clipId, intro) = when (stage) {
            HandwritingStage.WATCH_AND_LEARN ->
                "instruction_start_tracing" to "شَاهِدْ كَيْفَ نَكْتُبُ حَرْفَ ${letter.name}!"
            HandwritingStage.FULL_TRACING ->
                "tracing_stage_full" to "تَتَبَّعِ الْمَسَارَ مِنَ النُّقْطَةِ الْخَضْرَاءِ!"
            HandwritingStage.PARTIAL_ASSISTANCE ->
                "tracing_stage_partial" to "أَنْتَ تَتَقَدَّمُ! اكْتُبِ الْحَرْفَ بِمُسَاعَدَةٍ خَفِيفَةٍ."
            HandwritingStage.FREE_WRITING ->
                "tracing_stage_free" to "الْآنَ اكْتُبْ حَرْفَ ${letter.name} بِنَفْسِكَ عَلَى اللَّوْحَةِ!"
        }
        onPlayClip(clipId, intro)
    }
    val stopAudio = rememberUpdatedState(onStopAudio)
    DisposableEffect(Unit) { onDispose { stopAudio.value() } }

    fun replay(range: IntRange) {
        if (range.isEmpty()) return
        inputVersion++
        if (stage != HandwritingStage.WATCH_AND_LEARN && !accepted) assistanceUsed++
        demoIndex = range.first
        staticStep = range.first
        demoRange = range
        demoRequest++
    }

    fun evaluate() {
        if (preview.isNotEmpty() || accepted || checkedInk) return
        if (ink.isEmpty()) {
            val prompt = "ارْسُمْ حَرْفَ ${letter.name} أَوَّلًا."
            feedback = prompt
            return
        }
        checkedInk = true
        val assistanceAtCheck = assistanceUsed
        val result = AdvancedHandwritingEngine.evaluate(
            spec = spec,
            drawnStrokes = ink,
            stage = stage,
            assistanceUsed = assistanceAtCheck,
            previousMistakes = mistakes,
            useYoungerAgeCriteria = useYoungerAgeCriteria,
            requireOrderedCompletion = stage == HandwritingStage.FULL_TRACING ||
                stage == HandwritingStage.PARTIAL_ASSISTANCE,
            requireDistinctDots = true,
            assessEducationalFeatures = true
        )
        accepted = result.isAccepted
        if (!accepted) failures++
        val issue = HandwritingFeedback.focus(result)
        val canRepair = stage == HandwritingStage.FULL_TRACING || stage == HandwritingStage.PARTIAL_ASSISTANCE
        retryGuide = if (canRepair && setbacks + 1 >= 2 && !accepted) {
            issue?.guideIndex ?: result.strokeNeedsRetryIndices.firstOrNull()
        } else null
        if (retryGuide != null && setbacks + 1 == 2) assistanceUsed++
        repairInkIndex = if (canRepair && !accepted) issue?.inkIndex else null
        feedback = HandwritingFeedback.message(result, assistanceAtCheck)
        feedbackClip = if (canRepair && issue?.kind == HandwritingIssueKind.REVERSED_DIRECTION) {
            "instruction_start_tracing"
        } else null
        feedbackClip?.let { onPlayClip(it, null) }
        val suffix = if (accepted) "ok" else "try_$failures"
        onRecordHandwritingAttempt("${attemptNonce}_$suffix", result, assistanceAtCheck)
    }

    val message = feedback ?: when {
        stage == HandwritingStage.FREE_WRITING -> "اكْتُبْ حَرْفَ ${letter.name} بِنَفْسِكَ."
        stage == HandwritingStage.WATCH_AND_LEARN && motion ->
            "شَاهِدْ كَيْفَ نَكْتُبُ حَرْفَ ${letter.name}."
        else -> spec.strokes.getOrNull(activeGuide)?.hintText ?: "تَحَقَّقْ مِنْ كِتَابَتِكَ."
    }
    val numberedGuide = when {
        demoRange != null && motion -> demoIndex
        demoRange != null && stage != HandwritingStage.WATCH_AND_LEARN -> staticStep
        stage != HandwritingStage.FREE_WRITING -> activeGuide
        else -> spec.strokes.size
    }

    val header: @Composable () -> Unit = {
        TracingHeader(NotoArabicTracing.shapingText(catalogSpec), stars, onNavigateBack, onOpenWordWriting,
            onOpenMotorReadiness) {
            onSpeak("${letter.name}... ${letter.char}")
        }
    }
    val choices: @Composable () -> Unit = {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            for (option in HandwritingStage.entries) {
                TracingChoice(
                    label = shortStageTitle(option),
                    description = option.arabicTitle,
                    active = stage == option,
                    done = option.name in completedStages,
                    onClick = { stage = option },
                    modifier = Modifier.weight(1f).testTag("tracing_stage_${option.stepNumber}")
                )
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            for (option in LetterFormType.entries) {
                TracingChoice(
                    label = NotoArabicTracing.shapingText(ArabicHandwritingCatalog.getSpec(letter.char, option)),
                    description = option.arabicLabel,
                    active = form == option,
                    onClick = { form = option },
                    glyph = true,
                    modifier = Modifier.weight(1f).testTag("tracing_form_${option.name.lowercase()}")
                )
            }
        }
    }
    val board: @Composable (Modifier) -> Unit = { boardModifier ->
        key(stateKey) {
            LetterTracingCanvas(
                strokes = spec.strokes,
                glyphOutline = glyph?.outline,
                stage = stage,
                guideIndex = activeGuide,
                partialGuideFraction = partialGuideFraction,
                demoRange = demoRange?.takeIf { motion || stage != HandwritingStage.WATCH_AND_LEARN },
                demoIndex = { if (motion) demoIndex else staticStep },
                demoProgress = { if (motion) progress.value else 1f },
                ink = ink,
                preview = preview,
                inputEnabled = stage != HandwritingStage.WATCH_AND_LEARN && !accepted &&
                    (!motion || demoRange == null),
                inputVersion = inputVersion,
                description = "لَوْحَةُ كِتَابَةِ حَرْفِ ${letter.name}. ${form.arabicLabel}",
                onBegin = {
                    if (!motion) demoRange = null
                    feedback = null
                    feedbackClip = null
                },
                onRelease = { stroke ->
                    val slot = replacementIndex
                    ink = if (slot != null) ink.toMutableList().apply { add(slot.coerceIn(0, size), stroke) }
                    else ink + stroke
                    replacementIndex = null
                    checkedInk = false
                    repairInkIndex = null
                    retryGuide = null
                },
                modifier = boardModifier
            )
        }
    }
    val tools: @Composable () -> Unit = {
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
            TraceIconButton(Icons.Default.PlayArrow, "عَرْضُ الْحَرْفِ كَامِلًا", "tracing_demo_button") {
                replay(spec.strokes.indices)
            }
            if (!motion && (stage == HandwritingStage.WATCH_AND_LEARN || demoRange?.let { it.first < it.last } == true)) {
                TraceIconButton(
                    Icons.AutoMirrored.Filled.ArrowForward, "الْحَرَكَةُ التَّالِيَةُ", "tracing_next_guide"
                ) {
                    staticStep = if (staticStep < spec.strokes.lastIndex) staticStep + 1 else 0
                }
            } else if (stage != HandwritingStage.WATCH_AND_LEARN) {
                TraceIconButton(
                    Icons.Default.Replay, "أَعِدْ عَرْضَ الْحَرَكَةِ", "tracing_hint_button",
                    enabled = !accepted && activeGuide in spec.strokes.indices,
                    tint = DeepPurple
                ) { replay(activeGuide..activeGuide) }
            }
            if (stage != HandwritingStage.WATCH_AND_LEARN) {
                TraceIconButton(
                    Icons.Default.Refresh, "تَرَاجُعٌ", "tracing_undo_button", ink.isNotEmpty() && !accepted
                ) {
                    inputVersion++
                    ink = ink.dropLast(1)
                    replacementIndex = null
                    checkedInk = false
                    repairInkIndex = null
                    retryGuide = null
                    feedback = null
                }
                TraceIconButton(
                    Icons.Default.Delete, "امْسَحْ", "tracing_clear_button", ink.isNotEmpty() || accepted
                ) {
                    inputVersion++
                    ink = emptyList()
                    demoRange = null
                    accepted = false
                    replacementIndex = null
                    checkedInk = false
                    repairInkIndex = null
                    feedbackClip = null
                    retryGuide = null
                    feedback = null
                    failures = 0
                    attemptNonce = UUID.randomUUID().toString()
                }
            }
        }
    }
    val primary: @Composable (Modifier) -> Unit = { buttonModifier ->
        val watching = stage == HandwritingStage.WATCH_AND_LEARN
        Huroofi3DButton(
            text = when {
                watching -> "ابْدَأْ"
                accepted && stage == HandwritingStage.FREE_WRITING -> "إِنْهَاءٌ"
                accepted -> "التَّالِيَةُ"
                else -> "تَحَقَّقْ"
            },
            onClick = {
                when {
                    watching -> stage = HandwritingStage.FULL_TRACING
                    accepted && stage == HandwritingStage.FREE_WRITING -> onNavigateBack()
                    accepted -> stage = HandwritingStage.entries[stage.ordinal + 1]
                    else -> evaluate()
                }
            },
            style = ButtonStyle3D.GREEN,
            fontSize = 15,
            height = 48.dp,
            enabled = watching || accepted || preview.isEmpty(),
            modifier = buttonModifier,
            testTag = when {
                watching -> "tracing_start_stage2_button"
                accepted -> "tracing_continue_button"
                else -> "tracing_verify_button"
            }
        )
    }

    Box(modifier.fillMaxSize()) {
        HuroofiAnimatedBackground(variant = HuroofiBackgroundVariant.DEFAULT_SKY)
        BoxWithConstraints(
            Modifier.fillMaxSize().safeDrawingPadding()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            val windowWidth = maxWidth
            val windowHeight = maxHeight
            val wide = windowWidth >= 408.dp && windowWidth > windowHeight
            val spacious = windowWidth >= 720.dp && windowHeight >= 480.dp
            val hint: @Composable () -> Unit = {
                val easier = if (checkedInk && !accepted && setbacks >= 4) when (stage) {
                    HandwritingStage.FREE_WRITING -> HandwritingStage.PARTIAL_ASSISTANCE
                    HandwritingStage.PARTIAL_ASSISTANCE -> HandwritingStage.FULL_TRACING
                    HandwritingStage.FULL_TRACING -> HandwritingStage.WATCH_AND_LEARN
                    else -> null
                } else null
                val repair = repairInkIndex?.takeIf { it in ink.indices }
                TracingHint(
                    message, accepted, numberedGuide, spec.strokes.size, spacious,
                    onReplay = feedbackClip?.let { clip -> { onPlayClip(clip, null) } },
                    onRepair = repair?.let { index -> {
                        ink = ink.filterIndexed { i, _ -> i != index }
                        replacementIndex = index
                        checkedInk = false
                        repairInkIndex = null
                        feedbackClip = null
                        assistanceUsed++
                    } },
                    onReplayMotion = retryGuide?.takeIf { checkedInk && setbacks >= 3 && it in spec.strokes.indices }
                        ?.let { index -> { replay(index..index) } },
                    onEasier = easier?.let { target -> { stage = target } }
                )
            }
            if (wide) {
                Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(
                        Modifier.width((windowWidth * 0.34f).coerceIn(216.dp, 360.dp))
                            .fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Column(
                            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            header()
                            hint()
                            choices()
                        }
                        tools()
                        primary(Modifier.fillMaxWidth())
                    }
                    board(Modifier.weight(1f).fillMaxSize())
                }
            } else {
                val short = windowHeight < 460.dp || windowWidth < 300.dp
                Column(
                    Modifier.widthIn(max = 720.dp).fillMaxSize()
                        .then(if (short) Modifier.verticalScroll(rememberScrollState()) else Modifier),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    header()
                    choices()
                    board(
                        if (short) Modifier.fillMaxWidth().height(windowWidth.coerceAtMost(400.dp))
                        else Modifier.fillMaxWidth().weight(1f)
                    )
                    hint()
                    if (windowWidth >= 308.dp) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            tools()
                            primary(Modifier.weight(1f))
                        }
                    } else {
                        tools()
                        primary(Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}

@Composable
private fun TracingHeader(
    glyph: String,
    stars: Int,
    onBack: () -> Unit,
    onOpenWordWriting: (() -> Unit)?,
    onOpenMotorReadiness: (() -> Unit)?,
    onSpeak: () -> Unit
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        TraceIconButton(Icons.AutoMirrored.Filled.ArrowBack, "رُجُوعٌ", "tracing_back_button", onClick = onBack)
        Row(
            Modifier.weight(1f).height(48.dp)
                .clickable(role = Role.Button, onClick = onSpeak)
                .testTag("tracing_audio_button"),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.VolumeUp, "نُطْقُ الْحَرْفِ", tint = DeepBlue, modifier = Modifier.size(18.dp))
            Text(
                glyph,
                modifier = Modifier.padding(horizontal = 4.dp),
                fontFamily = NotoWritingFont,
                fontSize = 26.sp,
                fontWeight = FontWeight.Normal,
                color = DeepPurple,
                maxLines = 1
            )
        }
        if (onOpenWordWriting != null) {
            androidx.compose.material3.TextButton(onClick = onOpenWordWriting) { Text("كِتَابَةُ الْكَلِمَاتِ") }
        }
        if (onOpenMotorReadiness != null) {
            androidx.compose.material3.TextButton(
                onClick = onOpenMotorReadiness,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp),
                modifier = Modifier.testTag("open_motor_readiness")
            ) { Text("هَيَّا نَرْسُمُ", fontSize = 12.sp) }
        }
        HuroofiStarCounter(stars = stars)
    }
}

@Composable
private fun TracingChoice(
    label: String,
    description: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    done: Boolean = false,
    glyph: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (active) DeepBlue else if (done) MintLight else CardWhite,
        modifier = modifier.height(48.dp).semantics {
            selected = active
            contentDescription = description
        }.clickable(role = Role.Button, onClick = onClick)
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (done && !active) {
                Icon(Icons.Default.Check, null, tint = DarkGreen, modifier = Modifier.size(12.dp))
            }
            Text(
                label,
                fontSize = if (glyph) 20.sp else 13.sp,
                fontWeight = if (glyph) FontWeight.Normal else FontWeight.Bold,
                fontFamily = if (glyph) NotoWritingFont else null,
                color = if (active) Color.White else TextDark, maxLines = 1
            )
        }
    }
}

@Composable
private fun TracingHint(
    message: String,
    accepted: Boolean,
    guideIndex: Int,
    guideCount: Int,
    showCharacter: Boolean,
    onReplay: (() -> Unit)?,
    onRepair: (() -> Unit)?,
    onReplayMotion: (() -> Unit)?,
    onEasier: (() -> Unit)?
) {
    Surface(shape = RoundedCornerShape(18.dp), color = if (accepted) MintLight else CardWhite) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showCharacter) {
                HuroofiPoseFigure(
                    moment = LearningMoment.WRITING,
                    mood = if (accepted) MascotMood.CELEBRATING else MascotMood.HINTING,
                    height = 56.dp
                )
            }
            if (guideIndex in 0 until guideCount && guideCount > 1) {
                Surface(shape = CircleShape, color = MintLight) {
                    Box(
                        Modifier.size(28.dp)
                            .semantics { contentDescription = "الْحَرَكَةُ ${guideIndex + 1} مِنْ $guideCount" }
                            .testTag("tracing_guide_${guideIndex + 1}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${guideIndex + 1}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkGreen)
                    }
                }
            }
            Column(Modifier.weight(1f).padding(vertical = 4.dp)) {
                Text(message, fontSize = 13.sp, lineHeight = 20.sp, color = if (accepted) DarkGreen else TextDark)
                if (onRepair != null) {
                    androidx.compose.material3.TextButton(onClick = onRepair, modifier = Modifier.testTag("tracing_repair")) {
                        Text("أَعِدْ هَذَا الْجُزْءَ")
                    }
                }
                if (onEasier != null) {
                    androidx.compose.material3.TextButton(onClick = onEasier, modifier = Modifier.testTag("tracing_easier_stage")) {
                        Text("لِنُجَرِّبْ خُطْوَةً أَسْهَلَ")
                    }
                }
                if (onReplayMotion != null) {
                    androidx.compose.material3.TextButton(onClick = onReplayMotion, modifier = Modifier.testTag("tracing_replay_part")) {
                        Text("شَاهِدِ الْحَرَكَةَ مَرَّةً أُخْرَى")
                    }
                }
            }
            if (onReplay != null) {
                TraceIconButton(Icons.Default.VolumeUp, "إِعَادَةُ التَّوْجِيهِ", "tracing_robo_replay", onClick = onReplay)
            }
        }
    }
}

@Composable
private fun TraceIconButton(
    icon: ImageVector,
    label: String,
    tag: String,
    enabled: Boolean = true,
    tint: Color = DeepBlue,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        color = LilacLight,
        modifier = Modifier.size(48.dp).testTag(tag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, label, tint = if (enabled) tint else tint.copy(alpha = 0.35f), modifier = Modifier.size(23.dp))
        }
    }
}

private fun shortStageTitle(stage: HandwritingStage): String = when (stage) {
    HandwritingStage.WATCH_AND_LEARN -> "شَاهِدْ"
    HandwritingStage.FULL_TRACING -> "تَتَبُّعٌ"
    HandwritingStage.PARTIAL_ASSISTANCE -> "مُسَاعَدَةٌ"
    HandwritingStage.FREE_WRITING -> "حُرٌّ"
}
