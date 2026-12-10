package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.LearningAttemptEntity
import com.example.handwriting.*
import com.example.ui.components.HuroofiCartoonIllustration
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.LocalAnimationsActive
import com.example.ui.theme.TracingPaperWarm
import java.util.UUID
import kotlinx.coroutines.delay
import kotlin.math.hypot

private val MotorInkSaver = listSaver<List<DrawnStroke>, FloatArray>(
    save = { packHandwritingInk(it) }, restore = ::restoreHandwritingInk
)

@Composable
internal fun MotorReadinessScreen(
    profileId: String,
    history: List<LearningAttemptEntity>,
    younger: Boolean,
    onBack: () -> Unit,
    playStartInstruction: () -> Unit,
    onStop: () -> Unit,
    onAttempt: (String, String, HandwritingStage, MotorAssessment, Boolean) -> Unit
) {
    var selected by rememberSaveable(profileId) { mutableStateOf<String?>(null) }
    val exercise = MotorReadiness.exercises.firstOrNull { it.id == selected }
    val successes = remember(profileId, history) {
        history.filter { it.profileId == profileId && it.isCorrect }
            .map { it.targetId.removePrefix(MotorReadiness.TARGET_PREFIX) }.toSet()
    }
    val independent = remember(profileId, history) {
        history.filter { it.profileId == profileId && it.isCorrect && it.assistanceLevel == 0 }
            .map { it.targetId.removePrefix(MotorReadiness.TARGET_PREFIX) }.toSet()
    }
    val readyForLetters = independent.size >= 6 &&
        MotorReadiness.exercises.filter { it.id in independent }.distinctBy { it.group }.size >= 3

    DisposableEffect(profileId) { onDispose(onStop) }
    Column(Modifier.fillMaxSize().background(TracingPaperWarm).padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = {
                if (exercise == null) onBack() else { onStop(); selected = null }
            }) { Text("رُجُوعٌ") }
            Text("هَيَّا نَرْسُمُ", Modifier.weight(1f), color = DeepPurple, fontSize = 22.sp)
            OutlinedButton(onClick = onBack) { Text("كِتَابَةُ الْحُرُوفِ") }
        }
        if (exercise == null) {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (readyForLetters) Text("أَحْسَنْتَ التَّدْرِيبَ! يُمْكِنُكَ الآنَ تَجْرِبَةُ كِتَابَةِ الْحُرُوفِ.")
                MotorGroup.entries.forEach { group ->
                    val suggested = MotorReadiness.suggestedLevel(group, successes)
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { selected = suggested.id }, modifier = Modifier.weight(1f)) {
                            Text(group.title)
                        }
                        Text("${MotorReadiness.exercises.count { it.group == group && it.id in successes }} / ٤")
                    }
                }
            }
        } else {
            val family = MotorReadiness.exercises.filter { it.group == exercise.group }
            key(profileId, exercise.id) {
                MotorExercisePanel(
                    exercise = exercise,
                    initialStage = when {
                        exercise.id in independent -> HandwritingStage.FREE_WRITING
                        exercise.id in successes || (exercise.level > 1 && family[exercise.level - 2].id in independent) ->
                            HandwritingStage.PARTIAL_ASSISTANCE
                        else -> HandwritingStage.WATCH_AND_LEARN
                    },
                    younger = younger, playStartInstruction = playStartInstruction,
                    onNext = {
                        onStop()
                        selected = family.getOrNull(exercise.level)?.id
                    },
                    onEasier = {
                        onStop()
                        selected = family[exercise.level - 2].id
                    }.takeIf { exercise.level > 1 },
                    onChooseLevel = { level -> onStop(); selected = family[level - 1].id },
                    onAttempt = onAttempt, modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MotorExercisePanel(
    exercise: MotorExercise,
    initialStage: HandwritingStage,
    younger: Boolean,
    playStartInstruction: () -> Unit,
    onNext: () -> Unit,
    onEasier: (() -> Unit)?,
    onChooseLevel: (Int) -> Unit,
    onAttempt: (String, String, HandwritingStage, MotorAssessment, Boolean) -> Unit,
    modifier: Modifier
) {
    val motion = LocalAnimationsActive.current
    var stage by rememberSaveable { mutableStateOf(initialStage) }
    var ink by rememberSaveable(stage, stateSaver = MotorInkSaver) { mutableStateOf(emptyList<DrawnStroke>()) }
    val preview = remember(stage) { mutableStateListOf<NormalizedPoint>() }
    var inputVersion by remember { mutableIntStateOf(0) }
    var failures by rememberSaveable { mutableIntStateOf(0) }
    var highlighted by rememberSaveable(stage) { mutableIntStateOf(-1) }
    var checked by rememberSaveable(stage) { mutableStateOf(false) }
    var success by rememberSaveable(stage) { mutableStateOf(false) }
    var usedHelp by rememberSaveable(stage) { mutableStateOf(false) }
    var message by rememberSaveable(stage) { mutableStateOf<String?>(null) }
    var attemptId by rememberSaveable(stage) { mutableStateOf(UUID.randomUUID().toString()) }
    var demoStep by rememberSaveable(stage) { mutableIntStateOf(0) }
    var replay by remember(stage) { mutableIntStateOf(0) }
    var animating by remember(stage) { mutableStateOf(false) }
    var staticHelp by rememberSaveable(stage) { mutableStateOf(false) }
    val demoProgress = remember { Animatable(1f) }
    val support = MotorReadiness.supportAfter(failures, younger)
    val watch = stage == HandwritingStage.WATCH_AND_LEARN
    val free = stage == HandwritingStage.FREE_WRITING

    LaunchedEffect(stage, replay, motion) {
        if (!motion || (!watch && replay == 0)) return@LaunchedEffect
        val sequence = if (watch) exercise.guides.indices else demoStep..demoStep
        animating = true
        try {
            for (index in sequence) {
                demoStep = index
                demoProgress.snapTo(0f)
                demoProgress.animateTo(1f, tween(if (exercise.movements[index].dot) 330 else 1150))
                delay(220)
            }
        } finally { animating = false }
    }

    val target = highlighted.takeIf { it in exercise.guides.indices } ?: exercise.guides.indexOfFirst { guide ->
        val end = guide.points.last()
        ink.none { stroke ->
            val last = stroke.points.last()
            hypot(last.x - end.x, last.y - end.y) < .042f
        }
    }
    val shown = if (animating || (watch && !motion) || staticHelp) demoStep..demoStep else null

    val heading: @Composable () -> Unit = {
        Text(exercise.title, color = DeepPurple, fontSize = 19.sp)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            (1..4).forEach { level ->
                OutlinedButton(onClick = { onChooseLevel(level) }, enabled = exercise.level != level) {
                    Text("الْمَسَارُ " + "١٢٣٤"[level - 1])
                }
            }
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf("شَاهِدْ", "تَتَبَّعْ", "مُسَاعَدَةٌ", "حُرٌّ").forEachIndexed { index, label ->
                val option = HandwritingStage.entries[index]
                OutlinedButton(onClick = { stage = option }, enabled = stage != option) { Text(label) }
            }
        }
    }
    val paper: @Composable (Modifier) -> Unit = { paperModifier ->
        LetterTracingCanvas(
            strokes = exercise.guides,
            glyphOutline = null,
            stage = stage,
            guideIndex = if (success) exercise.guides.size else target,
            partialGuideFraction = if (support.emphasizeStart) .37f else .20f,
            demoRange = shown,
            demoIndex = { demoStep },
            demoProgress = { if (motion) demoProgress.value else 1f },
            ink = ink,
            preview = preview,
            inputEnabled = !watch && !animating && !success,
            inputVersion = inputVersion,
            description = exercise.title,
            onBegin = { staticHelp = false },
            onRelease = {
                ink = ink + it
                if (checked) attemptId = UUID.randomUUID().toString()
                checked = false
                highlighted = -1
            },
            modifier = paperModifier.testTag("motor_readiness_paper"),
            showMovementPaths = true,
            emphasizeStart = !free && support.emphasizeStart
        )
    }
    val controls: @Composable () -> Unit = {
        val scene = exercise.scene
        if (scene != null && !free) MotorScenePrompt(scene)
        val tip = message ?: if (watch) "رَاقِبِ الْقَلَمَ مِنَ الْبِدَايَةِ إِلَى النِّهَايَةِ." else null
        if (tip != null) Text(tip, color = DeepPurple, fontSize = 14.sp, modifier = Modifier.testTag("motor_feedback"))
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            if (watch) {
                OutlinedButton(onClick = {
                    if (motion) replay++ else demoStep = (demoStep + 1) % exercise.guides.size
                }) { Text(if (motion) "أَعِدِ الْعَرْضَ" else "الْحَرَكَةُ التَّالِيَةُ") }
                Button(onClick = { stage = HandwritingStage.FULL_TRACING }) { Text("اِبْدَأْ") }
            } else {
                if (stage == HandwritingStage.FULL_TRACING) {
                    OutlinedButton(onClick = playStartInstruction) { Text("اِسْتَمِعْ") }
                }
                OutlinedButton(onClick = {
                    inputVersion++
                    ink = emptyList()
                    checked = false
                    success = false
                    highlighted = -1
                    message = null
                    attemptId = UUID.randomUUID().toString()
                }, enabled = ink.isNotEmpty()) { Text("أَعِدِ الْمُحَاوَلَةَ") }
                if (!success && (support.suggestReplay || stage != HandwritingStage.FULL_TRACING)) {
                    OutlinedButton(onClick = {
                        usedHelp = true
                        demoStep = target.coerceIn(exercise.guides.indices)
                        if (motion) replay++ else staticHelp = true
                    }) { Text("أَرِنِي الْحَرَكَةَ") }
                }
                if (support.suggestEasier && !success && onEasier != null) {
                    OutlinedButton(onClick = onEasier) { Text("مَسَارٌ أَسْهَلُ") }
                }
                if (success) {
                    Button(onClick = onNext) { Text("تَابِعْ") }
                } else Button(
                    enabled = !checked && ink.isNotEmpty() && !animating,
                    modifier = Modifier.testTag("motor_check"),
                    onClick = {
                        checked = true
                        val result = MotorAssessmentEngine.evaluate(exercise, ink, support.extraTolerance)
                        success = result.passed
                        if (!result.passed) failures++
                        highlighted = result.movementIndex
                        message = result.issue?.hint ?: if (MotorReadiness.independent(stage, usedHelp, true)) {
                            "رَائِعٌ! أَكْمَلْتَ الطَّرِيقَ بِنَفْسِكَ."
                        } else "أَحْسَنْتَ! وَصَلْتَ إِلَى النِّهَايَةِ."
                        onAttempt(attemptId, exercise.id, stage, result, usedHelp)
                    }
                ) { Text("تَحَقَّقْ") }
            }
        }
    }

    BoxWithConstraints(modifier.fillMaxWidth()) {
        if (maxWidth >= 515.dp && maxWidth > maxHeight * 1.25f) {
            val sidebar = (maxWidth * .36f).coerceAtMost(270.dp)
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                paper(Modifier.weight(1f).fillMaxHeight())
                Column(Modifier.width(sidebar).fillMaxHeight().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    heading()
                    controls()
                }
            }
        } else {
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                heading()
                paper(Modifier.weight(1f).fillMaxWidth())
                controls()
            }
        }
    }
}

@Composable
private fun MotorScenePrompt(scene: MotorScene) {
    val (actor, goal) = when (scene) {
        MotorScene.BEE -> "w_bee" to "w_flower"
        MotorScene.CAR -> "w_car" to "w_house"
        MotorScene.FISH -> "w_fish" to "w_water"
        MotorScene.RABBIT -> "w_rabbit" to "w_garden"
        MotorScene.ROBOT -> null to "w_star"
        MotorScene.BUTTERFLY -> "w_butterfly" to "w_garden"
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        if (actor == null) {
            androidx.compose.foundation.Image(
                androidx.compose.ui.res.painterResource(R.drawable.img_robo_portrait),
                contentDescription = null, modifier = Modifier.size(34.dp)
            )
        } else {
            HuroofiCartoonIllustration(actor, null, Modifier.size(34.dp), preferPhoto = true)
        }
        Text(scene.instruction, Modifier.weight(1f), fontSize = 13.sp)
        HuroofiCartoonIllustration(goal, null, Modifier.size(34.dp), preferPhoto = true)
    }
}
