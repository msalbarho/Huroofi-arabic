package com.example.ui.screens

import android.graphics.Matrix
import android.graphics.Path
import android.graphics.Region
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.PathParser
import com.example.R
import com.example.audio.ActiveAudioState
import com.example.audio.AudioCatalog
import com.example.audio.TtsArabicStatus
import com.example.data.curriculum.ArabicVocabularyCatalog
import com.example.data.curriculum.VocabularyEntry
import com.example.data.local.LearningAttemptEntity
import com.example.data.local.SkillProgressEntity
import com.example.handwriting.*
import com.example.ui.components.HuroofiCartoonIllustration
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.LocalAnimationsActive
import com.example.ui.theme.TracingPaperWarm
import java.util.UUID
import kotlin.math.roundToInt

private val WordInkSaver = listSaver<List<DrawnStroke>, FloatArray>(
    save = { packHandwritingInk(it) }, restore = ::restoreHandwritingInk
)
private val WordWritingFont = FontFamily(Font(R.font.noto_naskh_arabic))

@Composable
internal fun WordWritingScreen(
    profileId: String,
    knownLetters: Set<String>,
    attempts: List<LearningAttemptEntity>,
    reviewSkills: List<SkillProgressEntity>,
    reviewTarget: String?,
    younger: Boolean,
    audio: ActiveAudioState,
    onPlay: (String) -> Unit,
    onStop: () -> Unit,
    onBack: () -> Unit,
    onReviewLetters: () -> Unit,
    onRecord: (String, String, HandwritingStage, WordWritingResult, Boolean, Boolean) -> Unit
) {
    val context = LocalContext.current
    val models = remember(context.assets) {
        context.assets.open("word_writing_models.tsv").bufferedReader().useLines { rows ->
            rows.map(WordWritingModel::parse).mapNotNull { model ->
                ArabicVocabularyCatalog.getWord(model.id)
                    ?.takeIf { word -> WordHandwriting.spelling(word.word) == model.spelling }
                    ?.let { it to model }
            }.toList()
        }
    }
    val learned = remember(knownLetters) { knownLetters.map { it.first() }.toSet() }
    val dueTargets = reviewSkills.filter { it.nextReviewTimestamp in 1..System.currentTimeMillis() }
        .map { it.targetId }.toSet()
    val trained = attempts.asSequence().filter {
        it.profileId == profileId && it.targetId.startsWith(WordHandwriting.COPY_PREFIX) &&
            it.isCorrect && it.assistanceLevel == 0
    }.map { it.targetId.removePrefix(WordHandwriting.COPY_PREFIX) }.toSet()
    val recordings = remember(models, context) {
        models.map { it.first }.associate { word ->
            word.id to AudioCatalog.evaluateUsagePolicy(context, word.audioClipId, TtsArabicStatus.UNINITIALIZED)
        }
    }
    val copy = models.sortedWith(compareBy(
        { (_, model) -> (WordHandwriting.COPY_PREFIX + model.id) !in dueTargets },
        { (_, model) -> model.spelling.count { it !in learned } }
    ))
    val dictation = copy.filter { (entry, model) ->
        model.orderedGuide && model.spelling.length <= 4 && entry.id in trained &&
            recordings[entry.id]?.canScoreStandardListening == true
    }.sortedBy { (_, model) -> (WordHandwriting.DICTATION_PREFIX + model.id) !in dueTargets }

    val reviewWord = reviewTarget?.substringAfter(':')?.let { id -> models.firstOrNull { it.first.id == id } }
    val reviewDictation = reviewTarget?.startsWith(WordHandwriting.DICTATION_PREFIX) == true
    var level by rememberSaveable(profileId, reviewTarget) {
        mutableIntStateOf(if (reviewDictation && !younger) 5 else reviewWord?.second?.level ?: 1)
    }
    var selected by rememberSaveable(profileId, reviewTarget) { mutableStateOf(reviewWord?.first?.id) }
    var promptSequence by rememberSaveable(profileId) { mutableIntStateOf(0) }
    var showChoices by rememberSaveable(profileId, reviewTarget) { mutableStateOf(reviewWord == null) }
    val candidates = if (level == 5) dictation else copy.filter { (_, model) -> model.level == level }
    val current = candidates.firstOrNull { it.first.id == selected } ?: candidates.firstOrNull()
    val dictationAllowed = !younger && trained.size >= 2 && dictation.isNotEmpty()

    DisposableEffect(profileId) { onDispose(onStop) }
    Column(Modifier.fillMaxSize().background(TracingPaperWarm).padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onBack) { Text("رُجُوعٌ") }
            Text(if (level == 5) "إِمْلَاءُ الْكَلِمَاتِ" else "كِتَابَةُ الْكَلِمَاتِ", color = DeepPurple)
            if (!showChoices) {
                OutlinedButton(onClick = {
                    onStop()
                    if (level == 5) level = 1
                    showChoices = true
                    promptSequence++
                }) {
                    Text("اِخْتَرْ كَلِمَةً")
                }
            }
        }
        if (showChoices || current == null) Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf("وَصْلُ حَرْفَيْنِ", "كَلِمَاتٌ قَصِيرَةٌ", "كَلِمَاتٌ مُتَنَوِّعَةٌ", "كَلِمَاتٌ أَطْوَلُ", "إِمْلَاءٌ")
                .forEachIndexed { index, label ->
                    if (index < 4 || dictationAllowed || level == 5) {
                        OutlinedButton(onClick = {
                            onStop()
                            level = index + 1
                            selected = null
                            showChoices = index < 4
                            promptSequence++
                        },
                            enabled = level != index + 1) { Text(label) }
                    }
                }
        }
        if (current == null) {
            Text("لَا يُوجَدُ تَدْرِيبٌ مُتَاحٌ فِي هَذَا الْمُسْتَوَى.")
        } else if (level != 5 && showChoices) {
            if (level == 1) OutlinedButton(onClick = onReviewLetters) { Text("رَاجِعِ الْحُرُوفَ") }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                candidates.forEach { (word, _) ->
                    OutlinedButton(onClick = {
                        onStop()
                        selected = word.id
                        showChoices = false
                        promptSequence++
                    }) {
                        Text(word.word, fontFamily = WordWritingFont, fontSize = 20.sp)
                    }
                }
            }
        } else {
            val (entry, model) = current
            key(profileId, entry.id, level, promptSequence) {
                WordWritingExercise(entry, model, level == 5, younger, audio,
                    canListen = recordings[entry.id]?.isBundledValid == true,
                    onPlay = { onPlay(entry.audioClipId) },
                    onNext = {
                        onStop()
                        val index = candidates.indexOf(current)
                        selected = if (level == 5 && index == candidates.lastIndex) {
                            level = 1
                            showChoices = true
                            null
                        } else candidates[(index + 1) % candidates.size].first.id
                        promptSequence++
                    },
                    onRecord = onRecord, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun WordWritingExercise(
    word: VocabularyEntry,
    model: WordWritingModel,
    dictation: Boolean,
    younger: Boolean,
    audio: ActiveAudioState,
    canListen: Boolean,
    onPlay: () -> Unit,
    onNext: () -> Unit,
    onRecord: (String, String, HandwritingStage, WordWritingResult, Boolean, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val motion = LocalAnimationsActive.current
    var stage by rememberSaveable {
        mutableStateOf(if (dictation) HandwritingStage.FREE_WRITING else HandwritingStage.WATCH_AND_LEARN)
    }
    val glyph = remember(model) { requireNotNull(PathParser.createPathFromPathData(model.outline)) }
    val outlineInk = remember(glyph) {
        val scaled = Path()
        glyph.transform(Matrix().apply { setScale(350f, 350f) }, scaled)
        Region().apply { setPath(scaled, Region(-350, -350, 1400, 700)) }
    }
    var ink by rememberSaveable(stage, stateSaver = WordInkSaver) { mutableStateOf(emptyList<DrawnStroke>()) }
    val preview = remember(stage) { mutableStateListOf<NormalizedPoint>() }
    var inputVersion by remember { mutableIntStateOf(0) }
    var checked by rememberSaveable(stage) { mutableStateOf(false) }
    var passed by rememberSaveable(stage) { mutableStateOf(false) }
    var message by rememberSaveable(stage) { mutableStateOf<String?>(null) }
    var assistance by rememberSaveable(stage) { mutableStateOf(false) }
    var failures by rememberSaveable(stage) { mutableIntStateOf(0) }
    var focus by rememberSaveable(stage) { mutableIntStateOf(-1) }
    var repair by rememberSaveable(stage) { mutableIntStateOf(-1) }
    var replace by rememberSaveable(stage) { mutableIntStateOf(-1) }
    var attempt by rememberSaveable(stage) { mutableStateOf(UUID.randomUUID().toString()) }
    var heard by rememberSaveable { mutableStateOf(false) }
    var requested by remember { mutableStateOf(false) }
    var playingPrompt by remember { mutableStateOf(false) }
    var introduced by rememberSaveable { mutableStateOf(false) }
    var step by rememberSaveable(stage) { mutableIntStateOf(0) }
    var demoId by remember(stage) { mutableIntStateOf(0) }
    var showDemo by remember(stage) { mutableStateOf(false) }
    val progress = remember { Animatable(1f) }
    val watch = stage == HandwritingStage.WATCH_AND_LEARN
    val ordinalGuides = if (!model.orderedGuide) emptyList() else if (watch) model.movements else model.guides

    LaunchedEffect(watch, canListen) {
        if (watch && canListen && !introduced) {
            introduced = true
            onPlay()
        }
    }
    LaunchedEffect(audio, requested) {
        if (requested && audio.currentClipId == word.audioClipId && audio.isPlayingInstruction &&
            audio.audioPlaybackVerified && !audio.usedTtsFallback) {
            playingPrompt = true
        } else if (requested && playingPrompt && !audio.isPlayingInstruction && !audio.isPaused &&
            audio.currentClipId == null) {
            heard = true
            requested = false
            playingPrompt = false
        }
    }
    LaunchedEffect(stage, demoId, motion) {
        if (!motion || ordinalGuides.isEmpty() || (stage != HandwritingStage.WATCH_AND_LEARN && demoId == 0)) {
            return@LaunchedEffect
        }
        showDemo = true
        try {
            val sequence = if (stage == HandwritingStage.WATCH_AND_LEARN) ordinalGuides.indices else step..step
            for (index in sequence) {
                step = index
                progress.snapTo(0f)
                progress.animateTo(1f, tween(if (ordinalGuides[index].isDotStroke) 190 else 600))
                kotlinx.coroutines.delay(150)
            }
        } finally { showDemo = false }
    }

    val free = stage == HandwritingStage.FREE_WRITING
    val target = if (focus in ordinalGuides.indices) focus else ordinalGuides.indexOfFirst { guide ->
        val end = guide.points.last()
        ink.none { stroke -> stroke.points.any { p -> kotlin.math.hypot(p.x - end.x, p.y - end.y) < .03f } }
    }
    val replay = (watch && !motion || showDemo || (!motion && assistance)) && step in ordinalGuides.indices
    val visibleModel = !dictation && (watch || stage == HandwritingStage.FULL_TRACING)
    val retry = {
        inputVersion++
        ink = emptyList()
        checked = false
        passed = false
        repair = -1
        replace = -1
        focus = -1
        message = null
        attempt = UUID.randomUUID().toString()
    }
    val heading: @Composable () -> Unit = {
        if (!dictation) {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("شَاهِدْ", "تَتَبَّعْ", "مُسَاعَدَةٌ", "حُرٌّ").forEachIndexed { index, label ->
                    val option = HandwritingStage.entries[index]
                    OutlinedButton(onClick = { stage = option }, enabled = stage != option) { Text(label) }
                }
            }
        }
        if (visibleModel) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(word.word, color = DeepPurple, fontFamily = WordWritingFont, fontSize = 30.sp)
                if (watch && word.hasVerifiedVisualAsset && word.visualAssetKey != null) {
                    HuroofiCartoonIllustration(word.visualAssetKey, word.word, Modifier.size(38.dp), preferPhoto = true)
                }
            }
        }
    }
    val board: @Composable (Modifier) -> Unit = { boardModifier ->
        LetterTracingCanvas(
            strokes = ordinalGuides,
            glyphOutline = glyph,
            stage = stage,
            guideIndex = target,
            partialGuideFraction = if (failures >= 2) .32f else .17f,
            demoRange = if (replay) step..step else null,
            demoIndex = { step },
            demoProgress = { if (motion) progress.value else 1f },
            ink = ink,
            preview = preview,
            inputEnabled = !watch && !passed && !showDemo && (!dictation || heard),
            inputVersion = inputVersion,
            description = if (visibleModel) word.word else "لَوْحَةُ الْكِتَابَةِ",
            onBegin = {},
            onRelease = { stroke ->
                ink = if (replace >= 0) ink.toMutableList().apply { add(replace.coerceAtMost(size), stroke) }
                else ink + stroke
                replace = -1
                if (checked) attempt = UUID.randomUUID().toString()
                checked = false
                repair = -1
            },
            modifier = boardModifier.testTag("word_writing_paper"),
            paperAspect = model.aspect,
            showFullTemplateDuringReplay = false
        )
    }
    val controls: @Composable () -> Unit = {
        val feedback = message ?: when {
            dictation -> "اِسْتَمِعْ، ثُمَّ اكْتُبِ الْكَلِمَةَ."
            !model.orderedGuide -> "تَدْرِيبٌ عَلَى شَكْلِ الْكَلِمَةِ."
            watch -> "رَاقِبِ الْقَلَمَ وَمَكَانَ رَفْعِهِ."
            else -> null
        }
        if (feedback != null) Text(feedback, color = DeepPurple, fontSize = 14.sp)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            if (canListen) OutlinedButton(onClick = {
                requested = true
                playingPrompt = false
                onPlay()
            }) { Text("اِسْتَمِعْ") }
            if (watch) {
                if (ordinalGuides.isNotEmpty()) OutlinedButton(onClick = {
                    if (motion) demoId++ else step = (step + 1) % ordinalGuides.size
                }) { Text(if (motion) "أَعِدِ الْعَرْضَ" else "الْحَرَكَةُ التَّالِيَةُ") }
                Button(onClick = { stage = HandwritingStage.FULL_TRACING }) { Text("اِبْدَأِ التَّتَبُّعَ") }
            } else {
                OutlinedButton(onClick = retry, enabled = ink.isNotEmpty() || checked) { Text("أَعِدِ الْمُحَاوَلَةَ") }
                if (!dictation && ordinalGuides.isNotEmpty() && !passed) OutlinedButton(onClick = {
                    assistance = true
                    step = target.coerceIn(ordinalGuides.indices)
                    demoId++
                }) { Text("مُسَاعَدَةٌ") }
                if (!dictation && !free && repair in ink.indices && failures >= 2) OutlinedButton(onClick = {
                    replace = repair
                    ink = ink.filterIndexed { index, _ -> index != repair }
                    repair = -1
                    assistance = true
                    checked = false
                    attempt = UUID.randomUUID().toString()
                }) { Text("أَعِدْ هَذَا الْجُزْءَ") }
                if (passed) Button(onClick = {
                    if (free) onNext() else stage = HandwritingStage.entries[stage.ordinal + 1]
                }) { Text("تَابِعْ") }
                else Button(enabled = !checked && ink.isNotEmpty() && (!dictation || heard), onClick = {
                    checked = true
                    val result = WordHandwriting.evaluate(model, ink, free, younger) { point ->
                        val x = (point.x * 350).roundToInt()
                        val y = (point.y * 350).roundToInt()
                        (-18..18 step 6).any { dx ->
                            (-18..18 step 6).any { dy -> outlineInk.contains(x + dx, y + dy) }
                        }
                    }
                    passed = result.passed
                    if (!passed) failures++
                    if (!dictation && !free && failures >= 2) focus = result.issue?.guideIndex ?: -1
                    repair = result.issue?.inkIndex ?: -1
                    val independent = free && !assistance && if (dictation) {
                        WordHandwriting.canCreditDictation(heard, false, result)
                    } else result.eligibleForIndependentCredit
                    message = HandwritingFeedback.wordMessage(result, independent)
                    onRecord(attempt, word.id, stage, result, independent, dictation)
                }) { Text("تَحَقَّقْ") }
            }
        }
    }
    BoxWithConstraints(modifier.fillMaxWidth()) {
        if (maxWidth >= 510.dp && maxWidth > maxHeight * 1.2f) {
            val controlsWidth = (maxWidth * .34f).coerceAtMost(236.dp)
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                board(Modifier.weight(1f).fillMaxHeight())
                Column(
                    Modifier.width(controlsWidth)
                        .fillMaxHeight().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    heading()
                    controls()
                }
            }
        } else {
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                heading()
                board(Modifier.fillMaxWidth().weight(1f))
                controls()
            }
        }
    }
}
