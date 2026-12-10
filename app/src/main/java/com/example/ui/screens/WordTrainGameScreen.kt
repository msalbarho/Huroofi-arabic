package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.EaseInCubic
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.AudioCatalog
import com.example.audio.SoundEffectType
import com.example.audio.SpeechSegment
import com.example.audio.SpeechTextContext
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
import com.example.game.GamePauseState
import com.example.game.GameResult
import com.example.game.GameSessionState
import com.example.game.GameType
import com.example.game.TrainThemeStyle
import com.example.ui.components.HuroofiCelebrationOverlay
import com.example.ui.components.HuroofiPauseDialog
import com.example.ui.components.HuroofiStarCounter
import com.example.ui.theme.LocalAnimationsActive
import com.example.ui.theme.LocalReduceMotion
import com.example.ui.theme.LocalReduceVisualEffects
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/*
 * G12 Word Train: a 2.5D scene built from transparent illustrated assets
 * (res/drawable-nodpi/wt_*). The scene is laid out explicitly LTR so the
 * locomotive (facing right) and the landscape are never mirrored; the Arabic
 * right-to-left order is handled in code: slot 0 (first letter) is the wagon
 * coupled directly behind the locomotive and later letters extend to the left.
 * Canvas is used only for functional cues (target highlight / arrow / progress).
 */

private data class TrainAvailableToken(
    val id: String,
    val displayText: String
)

private enum class TrainPhase { ARRIVING, PLAYING, REVEAL, DEPARTING }

private val WtNavy = Color(0xFF30465E)
private val WtCream = Color(0xFFFFF8EB)
private val WtGold = Color(0xFFF5D78E)
private val WtPeach = Color(0xFFF4BC94)
private val WtSky = Color(0xFFA8D8F0)
private val WtMint = Color(0xFF8CCBA0)
private val WtLavender = Color(0xFFC6B5E8)
private val WtPink = Color(0xFFF3BDD1)

private val wagonArt = intArrayOf(
    R.drawable.wt_wagon_gold,
    R.drawable.wt_wagon_green,
    R.drawable.wt_wagon_lavender,
    R.drawable.wt_wagon_pink
)

// Asset geometry (fractions of the source images).
private const val WAGON_ASPECT = 291f / 497f
private const val LOCO_ASPECT = 556f / 768f
private const val LOCO_TO_WAGON_W = 1.22f
private const val COUPLING_GAP = 0.10f // fraction of wagon width
private const val TRACK_ASPECT = 130f / 984f

private fun normToken(s: String) = s.replace("\u0640", "").trim()

private fun stripHarakat(s: String): String =
    s.replace(Regex("[\u064B-\u065F\u0670\u0640]"), "").trim()

/*
 * G12: every Word Train target picture is a real Soft-3D vocab image (res/drawable-nodpi),
 * mapped by the bare word (no harakat). Syllable rounds show the linked letter's example word.
 * There is deliberately no Canvas/icon/emoji fallback.
 */
private val wordTrainPictures: Map<String, Int> = mapOf(
    "اسد" to R.drawable.huroofi_lion,
    "أسد" to R.drawable.huroofi_lion,
    "بطة" to R.drawable.vocab_duck,
    "جمل" to R.drawable.vocab_camel,
    "شمس" to R.drawable.vocab_sun,
    "موز" to R.drawable.vocab_banana,
    "قطة" to R.drawable.vocab_cat,
    "دب" to R.drawable.vocab_bear,
    "يد" to R.drawable.vocab_hand,
    "فيل" to R.drawable.vocab_elephant,
    "كتاب" to R.drawable.vocab_book,
    "حصان" to R.drawable.vocab_horse,
    "خروف" to R.drawable.vocab_sheep,
    "وردة" to R.drawable.vocab_rose,
    "سمكة" to R.drawable.vocab_fish,
    // linked letters for syllable rounds (letter example words)
    "ب" to R.drawable.vocab_duck,
    "ت" to R.drawable.vocab_apple,
    "ف" to R.drawable.vocab_elephant
)

private fun wordTrainPictureFor(displayArabic: String, illustrationKey: String?, linkedLetter: String?): Int? {
    val candidates = buildList {
        add(displayArabic)
        stripHarakat(displayArabic).split(" ").firstOrNull()?.let { add(it) }
        illustrationKey?.let { add(it) }
        linkedLetter?.let { add(it) }
    }
    for (c in candidates) {
        wordTrainPictures[stripHarakat(c)]?.let { return it }
    }
    return null
}

@Composable
fun WordTrainGameScreen(
    stars: Int,
    onNavigateBack: () -> Unit,
    onRecordWordTrainAttempt: (
        attemptId: String,
        targetWord: String,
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
        onRecordWordTrainAttempt(
            rec.attemptId,
            rec.targetId,
            rec.skillType,
            rec.isCorrect,
            rec.linkedLetterChar
        )
    },
    onCompleteSessionResult: (GameResult) -> Unit = { res ->
        onGameComplete(res.score, res.earnedStars, res.claimKey)
    },
    @Suppress("UNUSED_PARAMETER") onSelectTrainTheme: (TrainThemeStyle) -> Unit = {},
    unlockedStoryVocabIds: Set<String> = emptySet(),
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    val reduceFx = LocalReduceVisualEffects.current
    val animationsActive = LocalAnimationsActive.current
    val scope = rememberCoroutineScope()
    val masteredCount = remember(lettersProgress) {
        lettersProgress.count { it.masteryPercent >= MasteryCalculator.MASTERY_THRESHOLD }
    }

    var session by remember {
        mutableStateOf(
            if (savedSession != null && savedSession.gameType == GameType.WORD_TRAIN && !savedSession.isCompleted) {
                EducationalGameEngine.resumeSession(savedSession)
            } else {
                EducationalGameEngine.createSession(
                    gameType = GameType.WORD_TRAIN,
                    lettersProgress = lettersProgress,
                    skillProgress = skillProgress,
                    recentAttempts = recentAttempts,
                    recentGames = recentGames,
                    challengeCount = 6,
                    unlockedStoryVocabIds = unlockedStoryVocabIds
                )
            }
        )
    }

    val currentChallenge = session.currentChallenge
    val isPaused = session.pauseState == GamePauseState.PAUSED
    var showCelebration by remember { mutableStateOf(false) }
    var completedResult by remember { mutableStateOf<GameResult?>(null) }

    val slotValues = remember { mutableStateListOf<String?>() }
    val fixedSlots = remember { mutableStateListOf<Boolean>() }
    val availableTokens = remember { mutableStateListOf<TrainAvailableToken>() }
    val slotEntry = remember { mutableStateMapOf<Int, Animatable<Float, AnimationVector1D>>() }
    val slotFromLeft = remember { mutableStateMapOf<Int, Boolean>() }

    var phase by remember { mutableStateOf(TrainPhase.PLAYING) }
    var feedback by remember { mutableStateOf("") }
    var feedbackPositive by remember { mutableStateOf(true) }
    var hintTokenId by remember { mutableStateOf<String?>(null) }
    var wrongTokenId by remember { mutableStateOf<String?>(null) }
    var zaidPose by remember { mutableIntStateOf(0) } // 0 idle, 1 happy, 2 encouraging
    var draggingId by remember { mutableStateOf<String?>(null) }
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    var sceneWidthDp by remember { mutableFloatStateOf(1000f) }
    var trainDropTopPx by remember { mutableFloatStateOf(0f) }
    var trainDropBottomPx by remember { mutableFloatStateOf(0f) }
    var departPuffs by remember { mutableIntStateOf(0) }

    val trainDX = remember { Animatable(0f) }      // dp, whole-train translation
    val cameraShift = remember { Animatable(0f) }  // dp, keeps the active wagon visible on narrow screens
    val wobble = remember { Animatable(0f) }

    fun nextEmptySlot(): Int = slotValues.indexOfFirst { it == null }

    fun populateCurrentChallenge() {
        val ch = session.currentChallenge ?: return
        val expected = ch.sequencePartsRightToLeft
        val missingIdx = ch.missingSlotIndex
        slotValues.clear(); fixedSlots.clear(); availableTokens.clear()
        slotEntry.clear(); slotFromLeft.clear()
        feedback = ""; hintTokenId = null; wrongTokenId = null; zaidPose = 0
        expected.forEachIndexed { idx, token ->
            val pre = missingIdx != null && idx != missingIdx
            slotValues.add(if (pre) token else null)
            fixedSlots.add(pre)
        }
        ch.options.forEach { availableTokens.add(TrainAvailableToken(it.id, it.displayText)) }
    }

    fun speakPrompt(includeIntro: Boolean) {
        val ch = session.currentChallenge ?: return
        onSpeakSegments(
            buildList {
                if (includeIntro) {
                    AudioCatalog.getClip("instruction_word_train")?.let { add(SpeechSegment(it.arabicScriptWithTashkeel, it.id)) }
                }
                add(SpeechSegment(ch.promptAudioText))
            }
        )
    }

    fun startFreshSession() {
        onStopAudio()
        onClearSession()
        session = EducationalGameEngine.createSession(
            gameType = GameType.WORD_TRAIN,
            lettersProgress = lettersProgress,
            skillProgress = skillProgress,
            recentAttempts = recentAttempts,
            recentGames = recentGames,
            challengeCount = 6,
            unlockedStoryVocabIds = unlockedStoryVocabIds
        )
        showCelebration = false
        completedResult = null
    }

    fun exitGame() {
        onStopAudio()
        if (!session.isCompleted) onSaveSession(session)
        onNavigateBack()
    }

    DisposableEffect(Unit) {
        onDispose {
            onStopAudio()
            if (!session.isCompleted) onSaveSession(session)
        }
    }

    // Hardware / gesture back always leaves Word Train cleanly (B8).
    BackHandler(enabled = true) {
        if (showCelebration) {
            showCelebration = false
            onNavigateBack()
        } else {
            exitGame()
        }
    }

    LaunchedEffect(session.sessionId, session.currentChallengeIndex) {
        if (session.isCompleted) return@LaunchedEffect
        populateCurrentChallenge()
        cameraShift.snapTo(0f)
        if (reduceMotion) {
            trainDX.snapTo(0f)
            phase = TrainPhase.PLAYING
            speakPrompt(session.currentChallengeIndex == 0)
        } else {
            phase = TrainPhase.ARRIVING
            trainDX.snapTo(-max(sceneWidthDp, 1400f))
            speakPrompt(session.currentChallengeIndex == 0)
            onPlaySfx(SoundEffectType.TRAIN_CHUG)
            trainDX.animateTo(0f, tween(1400, easing = FastOutSlowInEasing))
            phase = TrainPhase.PLAYING
        }
    }

    fun finishWordAndDepart() {
        val ch = session.currentChallenge ?: return
        val outcome = EducationalGameEngine.submitAnswer(state = session, isCorrect = true)
        session = outcome.updatedState
        outcome.attemptRecords.forEach(onRecordAttemptFull)
        onSaveSession(session)
        phase = TrainPhase.REVEAL
        zaidPose = 1
        hintTokenId = null
        feedbackPositive = true
        feedback = ch.target.displayArabic
        onSpeakSegments(
            listOf(
                SpeechSegment("أَحْسَنْتَ!"),
                SpeechSegment(ch.target.displayArabic, context = if (ch.kind == GameChallengeKind.TRAIN_ORDER_SENTENCE) SpeechTextContext.SENTENCE else SpeechTextContext.WORD)
            )
        )
        scope.launch {
            delay(if (reduceMotion) 1800 else 2200)
            while (session.pauseState == GamePauseState.PAUSED) delay(150)
            phase = TrainPhase.DEPARTING
            onPlaySfx(SoundEffectType.TRAIN_CHUG)
            if (reduceMotion) {
                delay(500)
            } else {
                departPuffs++
                trainDX.animateTo(sceneWidthDp * 1.6f, tween(1900, easing = EaseInCubic))
            }
            while (session.pauseState == GamePauseState.PAUSED) delay(150)
            val hasMore = session.currentChallengeIndex < session.challenges.lastIndex
            if (hasMore) {
                session = EducationalGameEngine.advanceChallenge(session)
                onSaveSession(session)
            } else {
                val (finalState, result) = EducationalGameEngine.completeSession(
                    state = session,
                    currentTotalStars = stars,
                    masteredLettersCount = masteredCount
                )
                session = finalState
                completedResult = result
                onClearSession()
                onPlaySfx(SoundEffectType.CELEBRATION)
                onCompleteSessionResult(result)
                showCelebration = true
            }
        }
    }

    fun chooseToken(token: TrainAvailableToken) {
        val ch = session.currentChallenge ?: return
        if (isPaused || session.isCompleted || phase != TrainPhase.PLAYING) return
        val slot = nextEmptySlot()
        if (slot < 0) return
        val expected = ch.sequencePartsRightToLeft.getOrNull(slot) ?: return
        if (normToken(token.displayText) == normToken(expected)) {
            availableTokens.removeAll { it.id == token.id }
            slotFromLeft[slot] = (slot + 1 until slotValues.size).none { slotValues[it] != null }
            slotValues[slot] = token.displayText
            hintTokenId = null
            wrongTokenId = null
            zaidPose = 1
            onPlaySfx(SoundEffectType.CLICK)
            val anim = Animatable(if (reduceMotion) 1f else 0f)
            slotEntry[slot] = anim
            val done = slotValues.none { it == null }
            if (!done) {
                feedbackPositive = true
                feedback = "أَحْسَنْتَ"
                onSpeak(ArabicWordUtils.displayCarriageToken(token.displayText))
            }
            scope.launch {
                if (!reduceMotion) anim.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
                if (done) finishWordAndDepart()
            }
        } else {
            val outcome = EducationalGameEngine.submitAnswer(state = session, isCorrect = false)
            session = outcome.updatedState
            outcome.attemptRecords.forEach(onRecordAttemptFull)
            onSaveSession(session)
            zaidPose = 2
            feedbackPositive = false
            feedback = "نَبْحَثُ عَنْ: ${ArabicWordUtils.displayCarriageToken(expected)}"
            hintTokenId = availableTokens.firstOrNull { normToken(it.displayText) == normToken(expected) }?.id
            wrongTokenId = token.id
            onPlaySfx(SoundEffectType.GENTLE_RETRY)
            onSpeak("حَاوِلْ مَرَّةً أُخْرَى! نَبْحَثُ عَنْ ${ArabicWordUtils.displayCarriageToken(expected)}")
            if (!reduceMotion) {
                scope.launch {
                    wobble.snapTo(0f)
                    wobble.animateTo(1f, tween(520, easing = LinearEasing))
                    wobble.snapTo(0f)
                }
            }
        }
    }

    fun triggerHint() {
        val ch = session.currentChallenge ?: return
        if (isPaused || session.isCompleted || phase != TrainPhase.PLAYING) return
        val slot = nextEmptySlot()
        if (slot < 0) return
        val fullHint = session.currentChallengeHintLevel >= 1
        session = EducationalGameEngine.requestHint(session, fullHint = fullHint)
        val expected = ch.sequencePartsRightToLeft[slot]
        val token = availableTokens.firstOrNull { normToken(it.displayText) == normToken(expected) }
        hintTokenId = token?.id
        feedbackPositive = true
        feedback = "نَبْحَثُ عَنْ: ${ArabicWordUtils.displayCarriageToken(expected)}"
        onSpeak(ch.target.spokenHintArabic)
        onSaveSession(session)
        if (fullHint && token != null) chooseToken(token)
    }

    val density = LocalDensity.current
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val infinite = rememberInfiniteTransition(label = "wt_idle")
    val idlePhase by if (animationsActive && !reduceMotion) {
        infinite.animateFloat(0f, 1f, infiniteRepeatable(tween(2600, easing = LinearEasing)), label = "wt_idle_phase")
    } else remember { mutableFloatStateOf(0.35f) }
    val arrowBob by if (animationsActive && !reduceMotion) {
        infinite.animateFloat(0f, 1f, infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "wt_arrow")
    } else remember { mutableFloatStateOf(0.5f) }

    Box(modifier = modifier.fillMaxSize().testTag("word_train_scene")) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val W = maxWidth.value
                val H = maxHeight.value
                LaunchedEffect(W) { sceneWidthDp = W }
                val landscape = W > H * 1.05f
                val top = statusTop.value
                val bottomSafe = navBottom.value

                // ---------- geometry (dp) ----------
                val ch = currentChallenge
                val n = max(1, slotValues.size)
                val margin = 10f
                val zaidH = if (landscape) H * 0.36f else H * 0.19f
                val zaidW = zaidH * 0.62f
                val railY = if (landscape) H * 0.66f else H * 0.60f
                val maxWagon = if (landscape) min(H * 0.34f, 240f) else min(W * 0.30f, 230f)
                val minWagon = if (landscape) 80f else W * 0.21f
                val availTrain = W - 2 * margin
                val fitWagon = availTrain / (n * (1f + COUPLING_GAP) + LOCO_TO_WAGON_W)
                val wagonW = fitWagon.coerceIn(minWagon, maxWagon)
                val wagonH = wagonW * WAGON_ASPECT
                val gap = wagonW * COUPLING_GAP
                val locoW = wagonW * LOCO_TO_WAGON_W
                val locoH = locoW * LOCO_ASPECT
                val trainTotal = locoW + n * (wagonW + gap)
                val overflow = max(0f, trainTotal - availTrain)
                val baseRight = if (overflow > 0f) W - margin else (W + trainTotal) / 2f + min(W * 0.06f, (W - trainTotal) / 2f - margin).coerceAtLeast(0f)

                // Keep the next empty wagon slot on screen when the train is wider than the phone.
                // When the word is complete the camera returns so the locomotive is fully visible.
                val focusSlot = slotValues.indexOfFirst { it == null }.let { if (it < 0) -1 else it }
                LaunchedEffect(focusSlot, overflow, W) {
                    val slotLeftAt0 = baseRight - locoW - (focusSlot + 1) * (wagonW + gap)
                    val need = if (focusSlot < 0) 0f else (margin + 4f - slotLeftAt0).coerceIn(0f, overflow)
                    if (reduceMotion) cameraShift.snapTo(need) else cameraShift.animateTo(need, tween(600, easing = FastOutSlowInEasing))
                }

                val trainRight = baseRight + cameraShift.value + trainDX.value
                val locoX = trainRight - locoW
                fun wagonLeft(i: Int) = locoX - gap - i * (wagonW + gap) - wagonW
                val trackH = wagonW * 0.36f
                val trackTileW = trackH / TRACK_ASPECT
                val trackTop = railY - trackH * 0.60f
                with(density) {
                    trainDropTopPx = (railY - locoH - 50f).dp.toPx()
                    trainDropBottomPx = (railY + trackH * 0.6f).dp.toPx()
                }

                // ---------- background ----------
                Image(
                    painter = painterResource(R.drawable.wt_bg_countryside),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                )

                // station + lamp on the far side of the track
                val stationH = if (landscape) H * 0.40f else H * 0.20f
                val stationW = stationH * 703f / 615f
                Image(
                    painter = painterResource(R.drawable.wt_station),
                    contentDescription = null,
                    modifier = Modifier
                        .offset(x = (W * 0.03f).dp, y = (trackTop - stationH + trackH * 0.08f).dp)
                        .size(stationW.dp, stationH.dp)
                )
                val lampH = stationH * 0.62f
                Image(
                    painter = painterResource(R.drawable.wt_lamp),
                    contentDescription = null,
                    modifier = Modifier
                        .offset(x = (W * 0.03f + stationW + 6f).dp, y = (trackTop - lampH + trackH * 0.1f).dp)
                        .size((lampH * 96f / 233f).dp, lampH.dp)
                )

                // track (tiled transparent segment)
                val tiles = (W / trackTileW).toInt() + 2
                for (t in 0 until tiles) {
                    Image(
                        painter = painterResource(R.drawable.wt_track),
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier
                            .offset(x = (t * (trackTileW - 6f) - 3f).dp, y = trackTop.dp)
                            .size(trackTileW.dp, trackH.dp)
                    )
                }

                // functional cue: highlight where the next wagon will couple
                val nextSlot = slotValues.indexOfFirst { it == null }
                if (nextSlot >= 0 && phase == TrainPhase.PLAYING && !isPaused) {
                    val gx = wagonLeft(nextSlot)
                    val bob = arrowBob * 8f
                    Canvas(
                        modifier = Modifier
                            .offset(x = gx.dp, y = (railY - wagonH - 46f).dp)
                            .size(wagonW.dp, (wagonH + 52f).dp)
                            .testTag("train_next_slot_cue")
                    ) {
                        val w = size.width
                        val h = size.height
                        // soft glow pad on the rails
                        drawOval(
                            brush = Brush.radialGradient(
                                listOf(WtGold.copy(alpha = 0.75f), WtGold.copy(alpha = 0f)),
                                center = Offset(w / 2f, h - 6.dp.toPx()),
                                radius = w * 0.55f
                            ),
                            topLeft = Offset(-w * 0.05f, h - 22.dp.toPx()),
                            size = Size(w * 1.1f, 28.dp.toPx())
                        )
                        // bouncing arrow pointing down at the empty slot
                        val ax = w / 2f
                        val ay = 6.dp.toPx() + bob.dp.toPx()
                        val p = Path().apply {
                            moveTo(ax - 16.dp.toPx(), ay)
                            lineTo(ax + 16.dp.toPx(), ay)
                            lineTo(ax, ay + 20.dp.toPx())
                            close()
                        }
                        drawPath(p, WtPeach)
                        drawPath(p, Color.White, style = Stroke(width = 3.dp.toPx()))
                    }
                }

                // ---------- train ----------
                val chug = if (phase == TrainPhase.DEPARTING || phase == TrainPhase.ARRIVING) (kotlin.math.sin(idlePhase * 40f) * 1.2f) else 0f
                // couplings first (behind bodies)
                for (i in 0 until n) {
                    val present = slotValues.getOrNull(i) != null
                    val prevPresent = i == 0 || slotValues.getOrNull(i - 1) != null
                    if (!present || !prevPresent) continue
                    val entry = slotEntry[i]?.value ?: 1f
                    if (entry < 0.92f) continue
                    val rightEdge = if (i == 0) locoX + locoW * 0.04f else wagonLeft(i - 1) + wagonW * 0.03f
                    val leftEdge = wagonLeft(i) + wagonW * 0.97f
                    val cw = (rightEdge - leftEdge) + wagonW * 0.10f
                    val chH = cw * 66f / 279f
                    Image(
                        painter = painterResource(R.drawable.wt_coupling),
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier
                            .offset(x = (leftEdge - wagonW * 0.05f).dp, y = (railY - wagonH * 0.30f - chH / 2f + chug).dp)
                            .size(cw.dp, chH.coerceAtLeast(6f).dp)
                    )
                }

                for (i in 0 until n) {
                    val text = slotValues.getOrNull(i) ?: continue
                    val entry = slotEntry[i]?.value ?: 1f
                    val fromLeft = slotFromLeft[i] ?: false
                    val finalX = wagonLeft(i)
                    val x = if (fromLeft) finalX + (1f - entry) * (-(finalX + wagonW + 20f)) else finalX
                    val y = railY - wagonH + chug - (if (!fromLeft) (1f - entry) * 70f else 0f)
                    // a soft "clunk" nudge toward the locomotive when coupling finishes
                    val nudge = if (entry in 0.85f..0.999f) (1f - entry) * 20f else 0f
                    Box(
                        modifier = Modifier
                            .offset(x = (x + nudge).dp, y = y.dp)
                            .size(wagonW.dp, wagonH.dp)
                            .alpha(if (fromLeft) 1f else (0.25f + 0.75f * entry))
                            .testTag("train_wagon_$i")
                            .semantics { contentDescription = "عَرَبَةٌ ${i + 1}: $text" }
                    ) {
                        Image(
                            painter = painterResource(wagonArt[i % wagonArt.size]),
                            contentDescription = null,
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier.fillMaxSize()
                        )
                        val tokenLen = normToken(text).length
                        val panelW = wagonW * 0.74f
                        val maxBySize = wagonW * 0.34f
                        val byWidth = if (tokenLen > 2) panelW / (tokenLen * 0.55f) else maxBySize
                        val fontDp = min(maxBySize, byWidth)
                        Text(
                            text = ArabicWordUtils.displayCarriageToken(text),
                            fontSize = with(density) { fontDp.dp.toSp() },
                            fontWeight = FontWeight.ExtraBold,
                            color = WtNavy,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            softWrap = false,
                            style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = true)),
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .offset(y = (wagonH * 0.40f - fontDp * 0.80f).dp)
                        )
                    }
                }

                // locomotive (native art faces right; never mirrored)
                Image(
                    painter = painterResource(R.drawable.wt_locomotive),
                    contentDescription = "قَاطِرَةُ الْقِطَارِ",
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier
                        .offset(x = locoX.dp, y = (railY - locoH * 0.995f + chug).dp)
                        .size(locoW.dp, locoH.dp)
                        .testTag("train_locomotive")
                )

                // soft steam puffs from the chimney
                if (!reduceFx && animationsActive) {
                    val puffCount = if (phase == TrainPhase.DEPARTING) 4 else 2
                    for (k in 0 until puffCount) {
                        val t = ((idlePhase + k.toFloat() / puffCount) % 1f)
                        val ps = locoW * (0.16f + 0.22f * t)
                        val px = locoX + locoW * 0.74f - ps / 2f - t * locoW * (if (phase == TrainPhase.DEPARTING) 0.55f else 0.12f)
                        val py = railY - locoH * 1.0f - t * locoH * 0.55f
                        Image(
                            painter = painterResource(R.drawable.wt_smoke_puff),
                            contentDescription = null,
                            modifier = Modifier
                                .offset(x = px.dp, y = py.dp)
                                .size(ps.dp, (ps * 207f / 222f).dp)
                                .alpha((1f - t) * 0.75f)
                        )
                    }
                }

                // ---------- Zaid (cheer / encourage), bottom-left on the grass ----------
                val zaidRes = when (zaidPose) {
                    1 -> R.drawable.img_zaid_success
                    2 -> R.drawable.img_zaid_encouraging
                    else -> R.drawable.img_zaid_explaining
                }
                val zaidTop = H - bottomSafe - zaidH - 4f
                Image(
                    painter = painterResource(zaidRes),
                    contentDescription = "آدَم",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .offset(x = 2f.dp, y = zaidTop.dp)
                        .size(zaidW.dp, zaidH.dp)
                        .testTag("train_zaid")
                )

                // ---------- letter crates on the platform ----------
                // Crates keep their original platform spot when one is loaded (no reshuffling).
                val allOptions = ch?.options?.map { TrainAvailableToken(it.id, it.displayText) } ?: emptyList()
                val availableIds = availableTokens.map { it.id }.toSet()
                val tokens = allOptions
                val k = max(1, tokens.size)
                val crateAreaLeft = zaidW + 8f
                val crateAreaRight = W - margin
                val crateAreaW = crateAreaRight - crateAreaLeft
                val crateAreaTop = railY + trackH * 0.55f + 10f
                val crateAreaBottom = H - bottomSafe - 8f
                val perRow = if (landscape) k else min(k, 3)
                val rows = (k + perRow - 1) / perRow
                val rowH = (crateAreaBottom - crateAreaTop) / rows
                val sentence = ch?.kind == GameChallengeKind.TRAIN_ORDER_SENTENCE
                val crateS = min(min(crateAreaW / perRow - 10f, rowH - 8f), if (landscape) 118f else 104f).coerceAtLeast(52f)
                tokens.forEachIndexed { idx, token ->
                    if (token.id !in availableIds) return@forEachIndexed
                    val row = idx / perRow
                    val inRow = if (row == rows - 1) k - row * perRow else perRow
                    val col = idx % perRow
                    val rowWidth = inRow * crateS + (inRow - 1) * 12f
                    // RTL reading order for the crate row: first option on the right
                    val cx = crateAreaLeft + (crateAreaW + rowWidth) / 2f - (col + 1) * crateS - col * 12f
                    val cy = crateAreaTop + row * rowH + (rowH - crateS) / 2f
                    val isDrag = draggingId == token.id
                    val isHint = hintTokenId == token.id && phase == TrainPhase.PLAYING
                    val isWrong = wrongTokenId == token.id
                    val rot = if (isWrong) kotlin.math.sin(wobble.value * 3f * 2f * Math.PI.toFloat()) * 7f * (1f - wobble.value) else 0f
                    val glowScale = if (isHint) 1f + 0.06f * arrowBob else 1f
                    Box(
                        modifier = Modifier
                            .offset(x = cx.dp, y = cy.dp)
                            .offset { if (isDrag) IntOffset(dragOffset.x.roundToInt(), dragOffset.y.roundToInt()) else IntOffset.Zero }
                            .size(crateS.dp)
                            .scale(if (isDrag) 1.08f else glowScale)
                            .rotate(rot)
                            .pointerInput(token.id, phase, isPaused) {
                                if (phase == TrainPhase.PLAYING && !isPaused) {
                                    var startCenterY = 0f
                                    detectDragGestures(
                                        onDragStart = {
                                            draggingId = token.id
                                            dragOffset = Offset.Zero
                                            startCenterY = cy.dp.toPx() + crateS.dp.toPx() / 2f
                                        },
                                        onDrag = { change, amount ->
                                            change.consume()
                                            dragOffset += amount
                                        },
                                        onDragCancel = {
                                            draggingId = null
                                            dragOffset = Offset.Zero
                                        },
                                        onDragEnd = {
                                            val dropY = startCenterY + dragOffset.y
                                            draggingId = null
                                            dragOffset = Offset.Zero
                                            if (dropY in trainDropTopPx..trainDropBottomPx) {
                                                chooseToken(token)
                                            }
                                        }
                                    )
                                }
                            }
                            .clickable(enabled = phase == TrainPhase.PLAYING && !isPaused) { chooseToken(token) }
                            .testTag("available_letter_$idx")
                            .semantics { contentDescription = "صُنْدُوقُ الْحَرْفِ ${token.displayText}" },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isHint) {
                            Canvas(Modifier.fillMaxSize().scale(1.45f)) {
                                drawCircle(
                                    Brush.radialGradient(
                                        0.55f to WtGold.copy(alpha = 0.95f),
                                        1f to WtGold.copy(alpha = 0f)
                                    ),
                                    radius = size.minDimension / 2f
                                )
                            }
                        }
                        Image(
                            painter = painterResource(R.drawable.wt_letter_crate),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                        val len = normToken(token.displayText).length
                        val f = if (sentence || len > 2) min(crateS * 0.42f, crateS * 0.70f / (len * 0.55f)) else crateS * 0.46f
                        Text(
                            text = ArabicWordUtils.displayCarriageToken(token.displayText),
                            fontSize = with(density) { f.dp.toSp() },
                            fontWeight = FontWeight.ExtraBold,
                            color = WtNavy,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            softWrap = false,
                            style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = true))
                        )
                    }
                    if (isHint && !isDrag) {
                        Canvas(
                            modifier = Modifier
                                .offset(x = (cx + crateS / 2f - 16f).dp, y = (cy - 30f - arrowBob * 8f).dp)
                                .size(32.dp, 24.dp)
                                .testTag("train_hint_arrow")
                        ) {
                            val p = Path().apply {
                                moveTo(0f, 0f); lineTo(size.width, 0f); lineTo(size.width / 2f, size.height); close()
                            }
                            drawPath(p, WtPeach)
                            drawPath(p, Color.White, style = Stroke(width = 3.dp.toPx()))
                        }
                    }
                }

                // ---------- HUD (minimal) ----------
                // stars, top-left
                HuroofiStarCounter(
                    stars = stars,
                    modifier = Modifier.offset(x = 10.dp, y = (top + 8f).dp)
                )
                // title pill + progress, top-centre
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
                            .background(Brush.verticalGradient(listOf(Color(0xFFFFE6A3), WtGold, Color(0xFFE9B85C))))
                            .border(2.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(26.dp))
                            .padding(horizontal = 22.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "قِطَارُ الْكَلِمَاتِ",
                            fontSize = if (landscape) 20.sp else 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = WtNavy
                        )
                    }
                    val total = max(1, session.challenges.size)
                    val doneCount = session.currentChallengeIndex + if (phase == TrainPhase.REVEAL || phase == TrainPhase.DEPARTING) 1 else 0
                    Canvas(
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .size(width = (total * 16).dp, height = 10.dp)
                            .semantics { contentDescription = "${min(doneCount + 1, total)} / $total" }
                    ) {
                        val step = size.width / total
                        for (d in 0 until total) {
                            val c = Offset(step * d + step / 2f, size.height / 2f)
                            drawCircle(Color.White, radius = 5.dp.toPx(), center = c)
                            drawCircle(
                                if (d < doneCount) WtMint else if (d == doneCount) WtGold else WtSky.copy(alpha = 0.6f),
                                radius = 3.6.dp.toPx(), center = c
                            )
                        }
                    }
                }
                // pause, top-right (fully visible)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = (top + 6f).dp, end = 10.dp)
                        .size(54.dp)
                        .shadow(6.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Brush.verticalGradient(listOf(Color(0xFF7FC4EC), Color(0xFF4A9BD6))))
                        .border(2.5.dp, Color.White, CircleShape)
                        .clickable {
                            onStopAudio()
                            session = EducationalGameEngine.pauseSession(session)
                            onSaveSession(session)
                        }
                        .testTag("train_pause_button")
                        .semantics { contentDescription = "إِيقَافٌ مُؤَقَّتٌ" },
                    contentAlignment = Alignment.Center
                ) {
                    Image(painterResource(R.drawable.wt_icon_pause), contentDescription = null, modifier = Modifier.size(30.dp))
                }

                // ---------- prompt bubble (target picture) + sound + hint ----------
                val bubbleH = if (landscape) min(H * 0.24f, 150f) else min(H * 0.15f, 170f)
                val bubbleW = bubbleH * 294f / 231f
                val bubbleX = 10f
                val bubbleY = top + 62f
                if (ch != null) {
                    Box(
                        modifier = Modifier
                            .offset(x = bubbleX.dp, y = bubbleY.dp)
                            .size(bubbleW.dp, bubbleH.dp)
                            .clickable { speakPrompt(false) }
                            .testTag("train_prompt_bubble")
                            .semantics { contentDescription = "إِعَادَةُ نُطْقِ الْكَلِمَةِ" }
                    ) {
                        Image(
                            painterResource(R.drawable.wt_order_bubble),
                            contentDescription = null,
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier.fillMaxSize()
                        )
                        val pictureRes = wordTrainPictureFor(ch.target.displayArabic, ch.target.illustrationKey, ch.target.linkedLetterChar)
                        if (pictureRes != null) Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = (bubbleH * 0.12f).dp)
                                .size((bubbleH * 0.60f).dp)
                                .clip(RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(pictureRes),
                                contentDescription = ch.target.displayArabic,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize().testTag("train_word_picture")
                            )
                        }
                    }
                    val btn = if (landscape) 50f else 48f
                    val btnX = bubbleX + bubbleW + 6f
                    RoundAssetButton(
                        res = R.drawable.wt_icon_sound,
                        size = btn,
                        bg = listOf(Color(0xFFFFF1C9), WtGold),
                        desc = "اسْتَمِعْ لِلْكَلِمَةِ",
                        tag = "train_replay_speaker",
                        modifier = Modifier.offset(x = btnX.dp, y = (bubbleY + 4f).dp)
                    ) { speakPrompt(false) }
                    RoundAssetButton(
                        res = R.drawable.wt_icon_hint,
                        size = btn,
                        bg = listOf(Color(0xFFFFF1C9), WtPeach),
                        desc = "تَلْمِيحٌ ذَكِيٌّ",
                        tag = "train_hint_button",
                        modifier = Modifier.offset(x = btnX.dp, y = (bubbleY + btn + 12f).dp)
                    ) { triggerHint() }
                }

                // ---------- status pill: short instruction / gentle hint / connected word ----------
                val pillTop = if (landscape) top + 82f else bubbleY + bubbleH + 10f
                val pillCenterX = if (landscape) W / 2f + 30f else W / 2f
                val isReveal = phase == TrainPhase.REVEAL || phase == TrainPhase.DEPARTING
                val pillText = when {
                    isReveal && ch != null -> ch.target.displayArabic
                    feedback.isNotBlank() -> feedback
                    else -> "اخْتَرِ الصُّنْدُوقَ الصَّحِيحَ"
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = pillTop.dp),
                    contentAlignment = Alignment.TopStart
                ) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(x = (pillCenterX - W / 2f).dp)
                            .widthIn(max = (if (landscape) W * 0.42f else W * 0.86f).dp)
                            .shadow(4.dp, RoundedCornerShape(22.dp))
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                when {
                                    isReveal -> WtCream
                                    feedbackPositive -> WtCream.copy(alpha = 0.94f)
                                    else -> Color(0xFFFFF1E6)
                                }
                            )
                            .border(
                                2.dp,
                                when {
                                    isReveal -> WtMint
                                    feedbackPositive -> WtGold
                                    else -> WtPeach
                                },
                                RoundedCornerShape(22.dp)
                            )
                            .padding(horizontal = 16.dp, vertical = if (isReveal) 4.dp else 7.dp)
                            .testTag("train_status_pill"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!isReveal && feedback.isBlank()) {
                            Icon(Icons.Default.TouchApp, contentDescription = null, tint = WtNavy, modifier = Modifier.size(22.dp))
                        }
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = pillText,
                            fontSize = if (isReveal) (if (landscape) 38.sp else 34.sp) else 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = WtNavy,
                            textAlign = TextAlign.Center,
                            style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = true)),
                            modifier = Modifier.testTag(if (isReveal) "train_completed_word" else "train_feedback")
                        )
                        }
                    }
                }

                // gentle sparkle near the newest wagon (encouragement)
                if (!reduceFx && zaidPose == 1 && phase == TrainPhase.PLAYING) {
                    val last = slotEntry.keys.maxOrNull()
                    if (last != null) {
                        val e = slotEntry[last]?.value ?: 1f
                        if (e >= 0.98f) {
                            val sx = wagonLeft(last) + wagonW * 0.78f
                            Image(
                                painterResource(R.drawable.wt_sparkle),
                                contentDescription = null,
                                modifier = Modifier
                                    .offset(x = sx.dp, y = (railY - wagonH - 18f - arrowBob * 6f).dp)
                                    .size((wagonW * 0.22f).dp)
                                    .alpha(0.9f)
                            )
                        }
                    }
                }
            }
        }

        HuroofiPauseDialog(
            visible = isPaused,
            gameTitle = "قِطَارُ تَرْكِيبِ الْكَلِمَاتِ",
            onResume = {
                session = EducationalGameEngine.resumeSession(session)
                onSaveSession(session)
            },
            onRestart = { startFreshSession() },
            onExit = { exitGame() }
        )

        val resultToShow = completedResult
        HuroofiCelebrationOverlay(
            visible = showCelebration,
            title = "قَائِدُ الْقِطَارِ الذَّكِيُّ!",
            subtitle = "كَوَّنْتَ ${resultToShow?.correctCount ?: session.correctCount} كَلِمَاتٍ وَمَقَاطِعَ صَحِيحَةً",
            earnedStars = resultToShow?.earnedStars ?: 0,
            companion = CharacterCompanion.BOY,
            unlockedBadges = resultToShow?.rewardEvent?.unlockedCosmetics?.map { it.titleArabic } ?: emptyList(),
            primaryButtonText = "الْعَوْدَةُ لِلْحَدِيقَةِ",
            onDismiss = {
                showCelebration = false
                onNavigateBack()
            },
            onPlayAgain = { startFreshSession() }
        )
    }
}

@Composable
private fun RoundAssetButton(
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
