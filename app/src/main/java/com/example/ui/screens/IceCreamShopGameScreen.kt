package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.BiasAlignment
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
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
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
import com.example.game.CustomerOutfitStyle
import com.example.game.EducationalGameEngine
import com.example.game.GameAttemptRecord
import com.example.game.GameChallengeKind
import com.example.game.GameCustomizationState
import com.example.game.GameOption
import com.example.game.GamePauseState
import com.example.game.GameResult
import com.example.game.GameSessionState
import com.example.game.GameType
import com.example.game.IceCreamContainerStyle
import com.example.game.IceCreamFlavor
import com.example.game.IceCreamMismatchPart
import com.example.game.IceCreamShopTheme
import com.example.game.IceCreamTopping
import com.example.ui.components.ButtonStyle3D
import com.example.ui.components.Huroofi3DButton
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

// ---------------- G16 Ice Cream Shop: palette + art mapping ----------------
private val IcNavy = Color(0xFF4A3657)
private val IcCream = Color(0xFFFFF8EE)
private val IcGold = Color(0xFFF5D78E)
private val IcMint = Color(0xFF8CCBA0)
private val IcPink = Color(0xFFF6B9CF)
private val IcPeach = Color(0xFFF4BC94)
private val IcSky = Color(0xFFA8D8F0)
private val IcBlue = Color(0xFF4A9BD6)

private fun flavorArt(f: IceCreamFlavor): Int = when (f) {
    IceCreamFlavor.STRAWBERRY -> R.drawable.ics_scoop_strawberry
    IceCreamFlavor.VANILLA -> R.drawable.ics_scoop_vanilla
    IceCreamFlavor.CHOCOLATE -> R.drawable.ics_scoop_chocolate
    IceCreamFlavor.PISTACHIO -> R.drawable.ics_scoop_pistachio
    IceCreamFlavor.BLUEBERRY -> R.drawable.ics_scoop_blueberry
    IceCreamFlavor.MANGO -> R.drawable.ics_scoop_mango
}

private fun toppingArt(t: IceCreamTopping): Int = when (t) {
    IceCreamTopping.STRAWBERRY_SLICE -> R.drawable.ics_top_strawberry_slice
    IceCreamTopping.BANANA_SLICE -> R.drawable.ics_top_banana_slices
    IceCreamTopping.APPLE_BITS -> R.drawable.ics_top_apple_bits
    IceCreamTopping.RAINBOW_SPRINKLES -> R.drawable.ics_top_sprinkles
    IceCreamTopping.CARAMEL_SWIRL -> R.drawable.ics_top_caramel_swirl
    IceCreamTopping.CHERRY_TOP -> R.drawable.ics_top_cherry
}

private fun containerArt(c: IceCreamContainerStyle): Int = when (c) {
    IceCreamContainerStyle.WAFFLE_CONE -> R.drawable.ics_cone_waffle
    IceCreamContainerStyle.PASTEL_CUP -> R.drawable.ics_cup_pink
    IceCreamContainerStyle.RAINBOW_CONE -> R.drawable.ics_cone_rainbow
    IceCreamContainerStyle.STAR_BOWL -> R.drawable.ics_bowl_star
}

/** scoop width (fraction of container width) and where the first scoop's bottom sits (fraction of container height from its top) */
private fun containerFit(c: IceCreamContainerStyle): Pair<Float, Float> = when (c) {
    IceCreamContainerStyle.WAFFLE_CONE -> 0.98f to 0.15f
    IceCreamContainerStyle.RAINBOW_CONE -> 0.86f to 0.22f
    IceCreamContainerStyle.PASTEL_CUP -> 0.84f to 0.24f
    IceCreamContainerStyle.STAR_BOWL -> 0.56f to 0.60f
}

private fun arabicDigit(n: Int): String = n.toString().map { ch -> if (ch in '0'..'9') ('\u0660' + (ch - '0')) else ch }.joinToString("")

private class IceArts(
    val scoops: Map<IceCreamFlavor, ImageBitmap>,
    val toppings: Map<IceCreamTopping, ImageBitmap>,
    val containers: Map<IceCreamContainerStyle, ImageBitmap>
)

@Composable
private fun rememberIceArts(): IceArts {
    val s = IceCreamFlavor.values().associateWith { ImageBitmap.imageResource(flavorArt(it)) }
    val t = IceCreamTopping.values().associateWith { ImageBitmap.imageResource(toppingArt(it)) }
    val c = IceCreamContainerStyle.values().associateWith { ImageBitmap.imageResource(containerArt(it)) }
    return remember(s, t, c) { IceArts(s, t, c) }
}

@Composable
fun IceCreamShopGameScreen(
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
    onSelectShopTheme: (IceCreamShopTheme) -> Unit = {},
    onSelectContainerStyle: (IceCreamContainerStyle) -> Unit = {},
    onSelectCustomerOutfit: (CustomerOutfitStyle) -> Unit = {},
    onOrderServed: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val masteredCount = remember(lettersProgress) {
        lettersProgress.count { it.masteryPercent >= MasteryCalculator.MASTERY_THRESHOLD }
    }

    var session by remember {
        mutableStateOf(
            savedSession?.takeIf { !it.isCompleted && it.gameType == GameType.ICE_CREAM_SHOP }
                ?.let { EducationalGameEngine.resumeSession(it) }
                ?: EducationalGameEngine.createSession(
                    gameType = GameType.ICE_CREAM_SHOP,
                    lettersProgress = lettersProgress,
                    skillProgress = skillProgress,
                    recentAttempts = recentAttempts,
                    recentGames = recentGames,
                    challengeCount = 6,
                    environmentId = customization.selectedIceCreamShopTheme.id
                )
        )
    }


    var roundResolved by remember { mutableStateOf(false) }
    var feedbackBanner by remember { mutableStateOf<String?>(null) }
    var highlightMismatch by remember(session.currentChallengeIndex, session.sessionId) {
        mutableStateOf<IceCreamMismatchPart?>(null)
    }

    // Prep workbench state
    var selectedContainer by remember(session.currentChallengeIndex, session.sessionId) {
        mutableStateOf(customization.selectedIceCreamContainer)
    }
    val preparedScoops = remember(session.currentChallengeIndex, session.sessionId) {
        mutableStateListOf<IceCreamFlavor>()
    }
    var selectedTopping by remember(session.currentChallengeIndex, session.sessionId) {
        mutableStateOf<IceCreamTopping?>(null)
    }

    // Ordered steps state (for ICE_CREAM_ORDER_STEPS)
    var orderedSteps by remember(session.currentChallengeIndex, session.sessionId) {
        mutableStateOf<List<String>>(emptyList())
    }
    var usedOptionIds by remember(session.currentChallengeIndex, session.sessionId) {
        mutableStateOf(emptySet<String>())
    }

    var showCustomizeDialog by remember { mutableStateOf(false) }
    var completionResult by remember { mutableStateOf<GameResult?>(null) }
    var customerMood by remember { mutableIntStateOf(0) }

    val activeChallenge = session.currentChallenge
    val customerId = activeChallenge?.target?.illustrationKey ?: "bunny"

    val animationsActive = LocalAnimationsActive.current
    val ambientPhase = if (animationsActive && session.pauseState == GamePauseState.RUNNING) {
        val inf = rememberInfiniteTransition(label = "ice_ambient")
        val p by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
            label = "ice_ambient_phase"
        )
        p
    } else 0.25f

    LaunchedEffect(session.currentChallengeIndex, session.sessionId) {
        if (activeChallenge != null && session.pauseState == GamePauseState.RUNNING) {
            roundResolved = false
            feedbackBanner = null
            highlightMismatch = null
            onSpeakSegments(
                buildList {
                    if (session.currentChallengeIndex == 0) {
                        AudioCatalog.getClip("instruction_ice_cream_shop")?.let { add(SpeechSegment(it.arabicScriptWithTashkeel, it.id)) }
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

    fun completeOrderRoundSuccess() {
        roundResolved = true
        highlightMismatch = null
        customerMood = 1
        onPlaySfx(SoundEffectType.TOPPING_SPARKLE)
        onOrderServed()
        feedbackBanner = AudioCatalog.getClip("instruction_ice_cream_serve")?.arabicScriptWithTashkeel
            ?: "طَلَبٌ لَذِيذٌ! شُكْرًا لَكَ!"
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

    fun servePreparedIceCream() {
        if (roundResolved || session.pauseState != GamePauseState.RUNNING) return
        val ch = activeChallenge ?: return
        val recipeContainer = ch.verificationOptions.firstOrNull { it.id == "recipe_container" }
        val recipeFlavor = ch.verificationOptions.firstOrNull { it.id == "recipe_flavor" }
        val recipeTopping = ch.verificationOptions.firstOrNull { it.id == "recipe_topping" }

        val needsStrictContainer = ch.kind == GameChallengeKind.ICE_CREAM_COMPOUND ||
            ch.kind == GameChallengeKind.ICE_CREAM_COLOR ||
            ch.kind == GameChallengeKind.ICE_CREAM_READ_ORDER
        val expectedCup = if (needsStrictContainer) recipeContainer?.categoryId == "cup" else null
        val expectedFlavorId = recipeFlavor?.categoryId ?: IceCreamFlavor.STRAWBERRY.id
        val expectedScoops = (recipeFlavor?.requiredCount ?: ch.requiredCorrectCount).coerceIn(1, 3)
        val needsTopping = ch.kind == GameChallengeKind.ICE_CREAM_COMPOUND ||
            ch.kind == GameChallengeKind.ICE_CREAM_LISTEN_WORD ||
            ch.kind == GameChallengeKind.ICE_CREAM_READ_ORDER
        val expectedToppingId = if (needsTopping) recipeTopping?.categoryId else null

        val eval = EducationalGameEngine.evaluateIceCreamOrder(
            expectedContainerIsCup = expectedCup,
            selectedContainerIsCup = selectedContainer.isCup,
            expectedFlavorId = expectedFlavorId,
            selectedFlavorIds = preparedScoops.map { it.id },
            expectedScoopCount = expectedScoops,
            expectedToppingId = expectedToppingId,
            selectedToppingId = selectedTopping?.id
        )

        if (eval.isExactMatch) {
            val outcome = EducationalGameEngine.submitAnswer(session, true)
            session = outcome.updatedState
            emitOutcome(outcome.attemptRecords)
            completeOrderRoundSuccess()
        } else {
            onPlaySfx(SoundEffectType.GENTLE_RETRY)
                customerMood = 2
            highlightMismatch = eval.mismatchPart
            val outcome = EducationalGameEngine.submitAnswer(session, false)
            session = outcome.updatedState
            emitOutcome(outcome.attemptRecords)
            feedbackBanner = eval.feedbackArabic
            onSpeak(eval.feedbackArabic)
        }
    }

    fun handleOptionTap(opt: GameOption) {
        if (roundResolved || session.pauseState != GamePauseState.RUNNING) return
        val ch = activeChallenge ?: return

        if (ch.kind == GameChallengeKind.ICE_CREAM_ORDER_STEPS) {
            val expectedStep = ch.sequencePartsRightToLeft.getOrNull(orderedSteps.size)
            if (expectedStep != null && opt.displayText == expectedStep && opt.id !in usedOptionIds) {
                onPlaySfx(SoundEffectType.SCOOP_PLOP)
                usedOptionIds = usedOptionIds + opt.id
                orderedSteps = orderedSteps + opt.displayText
                if (orderedSteps.size >= ch.sequencePartsRightToLeft.size) {
                    val outcome = EducationalGameEngine.submitAnswer(session, true)
                    session = outcome.updatedState
                    emitOutcome(outcome.attemptRecords)
                    completeOrderRoundSuccess()
                }
            } else {
                onPlaySfx(SoundEffectType.GENTLE_RETRY)
                customerMood = 2
                val outcome = EducationalGameEngine.submitAnswer(session, false)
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
                completeOrderRoundSuccess()
            } else {
                onPlaySfx(SoundEffectType.GENTLE_RETRY)
                customerMood = 2
                val outcome = EducationalGameEngine.submitAnswer(session, false, confusedChar = opt.targetChar)
                session = outcome.updatedState
                emitOutcome(outcome.attemptRecords)
                feedbackBanner = ch.target.spokenHintArabic
                onSpeak(feedbackBanner ?: "")
            }
        }
    }

    // ---------------- G16 presentation ----------------
    val activeTheme = customization.selectedIceCreamShopTheme
    val reduceMotion = LocalReduceMotion.current || !animationsActive
    val reduceFx = LocalReduceVisualEffects.current
    val sceneMotion = !reduceMotion && session.pauseState == GamePauseState.RUNNING
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding().value
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding().value

    BackHandler(enabled = true) {
        when {
            showCustomizeDialog -> showCustomizeDialog = false
            completionResult != null -> {
                completionResult = null
                onNavigateBack()
            }
            else -> {
                onStopAudio()
                if (!session.isCompleted) onSaveSession(session)
                onNavigateBack()
            }
        }
    }

    LaunchedEffect(customerMood) {
        if (customerMood == 2) {
            delay(2400L)
            customerMood = 0
        }
    }
    LaunchedEffect(session.currentChallengeIndex, session.sessionId) { customerMood = 0 }
    LaunchedEffect(feedbackBanner) {
        if (feedbackBanner != null) {
            delay(4200L)
            feedbackBanner = null
        }
    }

    fun speakPrompt() {
        activeChallenge?.let { onSpeak(it.target.spokenPromptArabic) }
    }

    // ----- recipe the customer asked for (read-only view of the existing challenge data) -----
    val ch = activeChallenge
    val recipeContainer = ch?.verificationOptions?.firstOrNull { it.id == "recipe_container" }
    val recipeFlavor = ch?.verificationOptions?.firstOrNull { it.id == "recipe_flavor" }
    val recipeTopping = ch?.verificationOptions?.firstOrNull { it.id == "recipe_topping" }
    val wantFlavor = IceCreamFlavor.fromId(recipeFlavor?.categoryId)
    val wantTopping = recipeTopping?.categoryId?.let { IceCreamTopping.fromId(it) }
    val wantCount = (recipeFlavor?.requiredCount ?: ch?.requiredCorrectCount ?: 1).coerceIn(1, 3)
    val wantCup = recipeContainer?.categoryId == "cup"
    val strictContainer = ch?.kind == GameChallengeKind.ICE_CREAM_COMPOUND ||
        ch?.kind == GameChallengeKind.ICE_CREAM_COLOR ||
        ch?.kind == GameChallengeKind.ICE_CREAM_READ_ORDER
    val needsTopping = ch?.kind == GameChallengeKind.ICE_CREAM_COMPOUND ||
        ch?.kind == GameChallengeKind.ICE_CREAM_LISTEN_WORD ||
        ch?.kind == GameChallengeKind.ICE_CREAM_READ_ORDER
    val isBuilder = ch != null && ch.kind != GameChallengeKind.ICE_CREAM_FIRST_LETTER && ch.kind != GameChallengeKind.ICE_CREAM_ORDER_STEPS
    val hintOn = session.currentChallengeHintLevel > 0
    val coneStyle = if (EducationalGameEngine.isIceCreamContainerUnlocked(IceCreamContainerStyle.RAINBOW_CONE, stars) &&
        customization.selectedIceCreamContainer == IceCreamContainerStyle.RAINBOW_CONE
    ) IceCreamContainerStyle.RAINBOW_CONE else IceCreamContainerStyle.WAFFLE_CONE
    val cupStyle = if (EducationalGameEngine.isIceCreamContainerUnlocked(IceCreamContainerStyle.STAR_BOWL, stars) &&
        customization.selectedIceCreamContainer == IceCreamContainerStyle.STAR_BOWL
    ) IceCreamContainerStyle.STAR_BOWL else IceCreamContainerStyle.PASTEL_CUP

    // ----- what is on the counter right now -----
    val sceneContainer: IceCreamContainerStyle?
    val sceneScoops: List<IceCreamFlavor>
    val sceneTopping: IceCreamTopping?
    when (ch?.kind) {
        null -> { sceneContainer = null; sceneScoops = emptyList(); sceneTopping = null }
        GameChallengeKind.ICE_CREAM_ORDER_STEPS -> {
            sceneContainer = if (orderedSteps.isNotEmpty()) (if (ch?.sequencePartsRightToLeft?.firstOrNull() == "كُوبٌ") cupStyle else coneStyle) else null
            sceneScoops = if (orderedSteps.size >= 2) List(wantCount) { wantFlavor } else emptyList()
            sceneTopping = if (orderedSteps.size >= 3) wantTopping else null
        }
        GameChallengeKind.ICE_CREAM_FIRST_LETTER -> {
            sceneContainer = if (wantCup) cupStyle else coneStyle
            sceneScoops = List(wantCount) { wantFlavor }
            sceneTopping = if (roundResolved) wantTopping else null
        }
        else -> { sceneContainer = selectedContainer; sceneScoops = preparedScoops.toList(); sceneTopping = selectedTopping }
    }

    // ----- soft motion -----
    val scoopDrop = remember { Animatable(1f) }
    val topDrop = remember { Animatable(1f) }
    val cupPop = remember { Animatable(1f) }
    val serveT = remember { Animatable(0f) }
    val wobble = remember { Animatable(0f) }
    val jump = remember { Animatable(0f) }
    var lastScoopCount by remember { mutableIntStateOf(sceneScoops.size) }
    LaunchedEffect(sceneScoops.size) {
        val grew = sceneScoops.size > lastScoopCount
        lastScoopCount = sceneScoops.size
        if (grew && !reduceMotion) {
            scoopDrop.snapTo(0f)
            scoopDrop.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 420f))
        } else scoopDrop.snapTo(1f)
    }
    LaunchedEffect(sceneTopping) {
        if (sceneTopping != null && !reduceMotion) {
            topDrop.snapTo(0f)
            topDrop.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = 380f))
        } else topDrop.snapTo(1f)
    }
    LaunchedEffect(sceneContainer) {
        if (sceneContainer != null && !reduceMotion) {
            cupPop.snapTo(0.82f)
            cupPop.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 420f))
        } else cupPop.snapTo(1f)
    }
    LaunchedEffect(roundResolved) {
        if (roundResolved) {
            if (reduceMotion) serveT.snapTo(1f) else serveT.animateTo(1f, tween(700))
        } else serveT.snapTo(0f)
    }
    LaunchedEffect(customerMood) {
        if (reduceMotion) return@LaunchedEffect
        if (customerMood == 2) {
            wobble.snapTo(0f)
            wobble.animateTo(0f, keyframes { durationMillis = 700; 7f at 120; -6f at 300; 4f at 460; 0f at 700 })
        } else if (customerMood == 1) {
            jump.snapTo(0f)
            jump.animateTo(0f, keyframes { durationMillis = 900; 1f at 220; 0f at 450; 0.6f at 640; 0f at 900 })
        }
    }

    val idle = if (sceneMotion) {
        val inf = rememberInfiniteTransition(label = "ice_life")
        val p by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(3600, easing = LinearEasing), RepeatMode.Restart), label = "ice_idle")
        p
    } else 0f

    val arts = rememberIceArts()
    val totalCh = max(1, session.challenges.size)
    val solved = min(totalCh, session.currentChallengeIndex + if (roundResolved) 1 else 0)

    // ---------------- order bubble (pictures for pre-readers) ----------------
    val orderBubble: @Composable () -> Unit = {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            when (ch?.kind) {
                GameChallengeKind.ICE_CREAM_LISTEN_WORD, GameChallengeKind.ICE_CREAM_READ_ORDER -> {
                    Image(painterResource(R.drawable.wt_icon_sound), contentDescription = null, modifier = Modifier.size(40.dp))
                    Text("؟", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = IcNavy)
                }
                GameChallengeKind.ICE_CREAM_FIRST_LETTER -> {
                    Image(painterResource(flavorArt(wantFlavor)), contentDescription = null, modifier = Modifier.size(46.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("؟", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = IcNavy)
                }
                null -> {}
                else -> {
                    if (strictContainer || ch?.kind == GameChallengeKind.ICE_CREAM_ORDER_STEPS) {
                        Image(painterResource(if (wantCup) R.drawable.ics_cup_pink else R.drawable.ics_cone_waffle), contentDescription = null, modifier = Modifier.size(34.dp))
                    }
                    Image(painterResource(flavorArt(wantFlavor)), contentDescription = null, modifier = Modifier.size(42.dp))
                    Text("×${arabicDigit(wantCount)}", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = IcNavy)
                    if ((needsTopping || ch?.kind == GameChallengeKind.ICE_CREAM_ORDER_STEPS) && wantTopping != null) {
                        Spacer(Modifier.width(2.dp))
                        Image(painterResource(toppingArt(wantTopping)), contentDescription = null, modifier = Modifier.size(32.dp))
                    }
                }
            }
        }
    }

    // ---------------- bottom work panel ----------------
    val promptLine: @Composable () -> Unit = {
        if (ch != null) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = if (ch.kind == GameChallengeKind.ICE_CREAM_READ_ORDER) ch.target.spokenPromptArabic else ch.promptTitleAr,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = IcNavy,
                    textAlign = TextAlign.Center,
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { speakPrompt() }
                        .testTag("ice_prompt")
                )
            }
        }
    }

    val builderContent: @Composable () -> Unit = {
        val rowShape = RoundedCornerShape(22.dp)
        fun rowMod(part: Boolean) = if (part) Modifier.border(3.dp, IcPeach, rowShape).padding(4.dp) else Modifier.padding(4.dp)
        // 1) container + scoop counter + undo
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(
                modifier = Modifier.fillMaxWidth().then(rowMod(highlightMismatch == IceCreamMismatchPart.CONTAINER)),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IceTile(
                    selected = !selectedContainer.isCup,
                    highlight = hintOn && strictContainer && !wantCup,
                    enabled = !roundResolved,
                    tag = "ice_container_cone",
                    desc = "بَسْكُوتٌ",
                    onClick = {
                        selectedContainer = coneStyle
                        onPlaySfx(SoundEffectType.CLICK)
                        onSpeak("بَسْكُوتٌ")
                        highlightMismatch = null
                    },
                    modifier = Modifier.weight(1f).height(66.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(painterResource(containerArt(coneStyle)), contentDescription = null, modifier = Modifier.size(46.dp))
                        Text("بَسْكُوتٌ", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = IcNavy)
                    }
                }
                IceTile(
                    selected = selectedContainer.isCup,
                    highlight = hintOn && strictContainer && wantCup,
                    enabled = !roundResolved,
                    tag = "ice_container_cup",
                    desc = "كُوبٌ",
                    onClick = {
                        selectedContainer = cupStyle
                        onPlaySfx(SoundEffectType.CLICK)
                        onSpeak("كُوبٌ")
                        highlightMismatch = null
                    },
                    modifier = Modifier.weight(1f).height(66.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(painterResource(containerArt(cupStyle)), contentDescription = null, modifier = Modifier.size(44.dp))
                        Text("كُوبٌ", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = IcNavy)
                    }
                }
                // scoop counter: three slots filled with the real scoop art
                Row(
                    modifier = Modifier
                        .height(66.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.7f))
                        .border(if (highlightMismatch == IceCreamMismatchPart.SCOOP_COUNT) 3.dp else 0.dp, IcPeach, RoundedCornerShape(20.dp))
                        .padding(horizontal = 6.dp)
                        .semantics { contentDescription = "الْكُرَاتُ ${preparedScoops.size} / 3" }
                        .testTag("ice_scoop_counter"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in 0 until 3) {
                        val f = preparedScoops.getOrNull(i)
                        Image(
                            painterResource(flavorArt(f ?: IceCreamFlavor.VANILLA)),
                            contentDescription = null,
                            modifier = Modifier.size(26.dp).alpha(if (f != null) 1f else 0.22f)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .shadow(3.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Brush.verticalGradient(listOf(Color.White, IcPink)))
                        .border(2.dp, Color.White, CircleShape)
                        .clickable(enabled = !roundResolved && (preparedScoops.isNotEmpty() || selectedTopping != null)) {
                            if (selectedTopping != null) selectedTopping = null
                            else if (preparedScoops.isNotEmpty()) preparedScoops.removeAt(preparedScoops.lastIndex)
                            onPlaySfx(SoundEffectType.CLICK)
                        }
                        .semantics { contentDescription = "إِنْقَاصُ كُرَةٍ" }
                        .testTag("ice_remove_scoop"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null, tint = Color(0xFFB0476E), modifier = Modifier.size(26.dp))
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        // 2) flavours: real scoops
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(
                modifier = Modifier.fillMaxWidth().then(rowMod(highlightMismatch == IceCreamMismatchPart.FLAVOR)).testTag("ice_flavors_row"),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                IceCreamFlavor.values().forEach { flavor ->
                    IceTile(
                        selected = flavor in preparedScoops,
                        highlight = hintOn && flavor == wantFlavor,
                        enabled = !roundResolved,
                        tag = "ice_flavor_${flavor.id}",
                        desc = flavor.arabicName,
                        onClick = {
                            if (preparedScoops.size < 3) {
                                preparedScoops.add(flavor)
                                onPlaySfx(SoundEffectType.SCOOP_PLOP)
                                onSpeak(flavor.arabicName)
                                highlightMismatch = null
                            } else {
                                feedbackBanner = "الْحَدُّ الْأَقْصَى ٣ كُرَاتٍ! انْقُرْ إِنْقَاصٌ لِلتَّغْيِيرِ."
                            }
                        },
                        modifier = Modifier.weight(1f).height(86.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Image(painterResource(flavorArt(flavor)), contentDescription = null, modifier = Modifier.size(46.dp))
                            Text(flavor.arabicName, fontSize = 10.sp, lineHeight = 12.sp, fontWeight = FontWeight.ExtraBold, color = IcNavy, textAlign = TextAlign.Center, maxLines = 2)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        // 3) fruit + toppings
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(
                modifier = Modifier.fillMaxWidth().then(rowMod(highlightMismatch == IceCreamMismatchPart.TOPPING)).testTag("ice_toppings_row"),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                IceCreamTopping.values().forEach { top ->
                    val selected = top == selectedTopping
                    IceTile(
                        selected = selected,
                        highlight = hintOn && needsTopping && top == wantTopping,
                        enabled = !roundResolved,
                        tag = "ice_topping_${top.id}",
                        desc = top.arabicName,
                        onClick = {
                            selectedTopping = if (selected) null else top
                            onPlaySfx(SoundEffectType.TOPPING_SPARKLE)
                            if (!selected) onSpeak(top.arabicName)
                            highlightMismatch = null
                        },
                        modifier = Modifier.weight(1f).height(80.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Image(painterResource(toppingArt(top)), contentDescription = null, modifier = Modifier.size(40.dp))
                            Text(top.arabicName, fontSize = 10.sp, lineHeight = 12.sp, fontWeight = FontWeight.ExtraBold, color = IcNavy, textAlign = TextAlign.Center, maxLines = 2)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Huroofi3DButton(
            text = "قَدِّمِ الطَّلَبَ",
            onClick = { servePreparedIceCream() },
            style = ButtonStyle3D.GREEN,
            height = 54.dp,
            debounceMs = 0L,
            modifier = Modifier.fillMaxWidth(),
            testTag = "ice_serve_button"
        )
    }

    val letterContent: @Composable () -> Unit = {
        if (ch != null) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ch.options.forEachIndexed { idx, opt ->
                        IceTile(
                            selected = false,
                            highlight = hintOn && opt.isCorrect,
                            enabled = !roundResolved,
                            tag = "ice_opt_$idx",
                            desc = opt.displayText,
                            onClick = { handleOptionTap(opt) },
                            modifier = Modifier.weight(1f).height(118.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Image(painterResource(R.drawable.ics_cone_waffle), contentDescription = null, modifier = Modifier.size(70.dp).alpha(0.18f))
                                Text(opt.displayText, fontSize = 48.sp, fontWeight = FontWeight.ExtraBold, color = IcNavy)
                            }
                        }
                    }
                }
            }
        }
    }

    fun stepArt(opt: GameOption): Int? {
        return when {
            opt.id.startsWith("step_0_") -> if (opt.displayText == "كُوبٌ") R.drawable.ics_cup_pink else R.drawable.ics_cone_waffle
            opt.id.startsWith("step_1_") -> flavorArt(IceCreamFlavor.values().firstOrNull { it.arabicName == opt.displayText } ?: wantFlavor)
            opt.id.startsWith("step_2_") -> toppingArt(IceCreamTopping.values().firstOrNull { it.arabicName == opt.displayText } ?: (wantTopping ?: IceCreamTopping.STRAWBERRY_SLICE))
            else -> R.drawable.vocab_bread
        }
    }

    val stepsContent: @Composable () -> Unit = {
        if (ch != null) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        ch.sequencePartsRightToLeft.indices.forEach { sIdx ->
                            val filled = orderedSteps.getOrNull(sIdx)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(62.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(if (filled != null) Color(0xFFE9F7EE) else Color.White.copy(alpha = 0.6f))
                                    .border(2.dp, if (filled != null) IcMint else IcSky, RoundedCornerShape(18.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (filled != null) {
                                    val opt = ch.options.firstOrNull { it.id in usedOptionIds && it.displayText == filled }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        opt?.let { o -> stepArt(o)?.let { Image(painterResource(it), contentDescription = null, modifier = Modifier.size(40.dp)) } }
                                        Text(filled, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = IcNavy, maxLines = 2, textAlign = TextAlign.Center)
                                    }
                                } else {
                                    Text(arabicDigit(sIdx + 1), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = IcBlue.copy(alpha = 0.7f))
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ch.options.forEachIndexed { idx, opt ->
                            val isUsed = opt.id in usedOptionIds
                            IceTile(
                                selected = isUsed,
                                highlight = hintOn && !isUsed && opt.displayText == ch.sequencePartsRightToLeft.getOrNull(orderedSteps.size),
                                enabled = !isUsed && !roundResolved,
                                tag = "ice_opt_$idx",
                                desc = opt.displayText,
                                onClick = { handleOptionTap(opt) },
                                modifier = Modifier.weight(1f).height(100.dp).alpha(if (isUsed) 0.5f else 1f)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    stepArt(opt)?.let {
                                        Image(painterResource(it), contentDescription = null, modifier = Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)))
                                    }
                                    Text(opt.displayText, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = IcNavy, maxLines = 2, textAlign = TextAlign.Center)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize().background(Color(0xFFFBEFE6))) {
            val W = maxWidth.value
            val H = maxHeight.value
            val landscape = W > H * 1.05f
            val top = statusTop
            val hudReserve = 64f

            val panelShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = if (landscape) 28.dp else 0.dp, bottomEnd = if (landscape) 28.dp else 0.dp)
            val panel: @Composable (Modifier) -> Unit = { m ->
                Column(
                    modifier = m
                        .shadow(10.dp, panelShape)
                        .clip(panelShape)
                        .background(Brush.verticalGradient(listOf(IcCream, Color(0xFFFDEFE3))))
                        .border(2.dp, Color.White, panelShape)
                        .verticalScroll(rememberScrollState())
                        .padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = if (landscape) 12.dp else (navBottom + 10f).dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    promptLine()
                    Spacer(Modifier.height(6.dp))
                    when {
                        ch == null -> {}
                        ch.kind == GameChallengeKind.ICE_CREAM_FIRST_LETTER -> letterContent()
                        ch.kind == GameChallengeKind.ICE_CREAM_ORDER_STEPS -> stepsContent()
                        else -> builderContent()
                    }
                }
            }

            val stage: @Composable (Modifier) -> Unit = { m ->
                IceShopStage(
                    modifier = m,
                    arts = arts,
                    theme = activeTheme,
                    customerId = customerId,
                    outfit = customization.selectedCustomerOutfit,
                    happy = roundResolved || customerMood == 1,
                    thinking = customerMood == 2,
                    container = sceneContainer,
                    scoops = sceneScoops,
                    topping = sceneTopping,
                    planned = wantCount,
                    scoopDrop = scoopDrop.value,
                    topDrop = topDrop.value,
                    cupPop = cupPop.value,
                    serveT = serveT.value,
                    wobble = wobble.value,
                    jump = jump.value,
                    idle = idle,
                    showFx = !reduceFx && !reduceMotion,
                    landscape = landscape,
                    topReserve = top + hudReserve,
                    bubble = orderBubble,
                    onBubbleTap = { speakPrompt() }
                )
            }

            if (landscape) {
                Row(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.weight(0.58f).fillMaxHeight()) { stage(Modifier.fillMaxSize()) }
                    panel(
                        Modifier
                            .weight(0.42f)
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

            val sceneW = if (landscape) W * 0.58f else W

            // ---- HUD (Word Train / Racing / City / Robot identity) ----
            HuroofiStarCounter(stars = stars, modifier = Modifier.offset(x = 10.dp, y = (top + 8f).dp))
            Column(
                modifier = Modifier.offset(x = 0.dp, y = (top + 6f).dp).width(sceneW.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .shadow(6.dp, RoundedCornerShape(26.dp))
                        .clip(RoundedCornerShape(26.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFFFFE6A3), IcGold, Color(0xFFE9B85C))))
                        .border(2.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(26.dp))
                        .padding(horizontal = 22.dp, vertical = 6.dp)
                ) {
                    Text("مَتْجَرُ الْآيْس كْرِيمِ", fontSize = if (landscape) 20.sp else 18.sp, fontWeight = FontWeight.ExtraBold, color = IcNavy)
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
                            if (i < solved) IcMint else if (i == solved) IcGold else IcPink.copy(alpha = 0.8f),
                            radius = 3.6.dp.toPx(), center = c
                        )
                    }
                }
            }
            val rightX = sceneW - 10f
            IceRoundButton(
                res = R.drawable.wt_icon_pause, size = 54f,
                bg = listOf(Color(0xFF7FC4EC), IcBlue),
                desc = "إِيقَافٌ مُؤَقَّتٌ", tag = "ice_pause",
                modifier = Modifier.offset(x = (rightX - 54f).dp, y = (top + 6f).dp)
            ) {
                onStopAudio()
                session = EducationalGameEngine.pauseSession(session)
                onSaveSession(session)
            }
            IceRoundButton(
                res = R.drawable.wt_icon_sound, size = 50f,
                bg = listOf(Color(0xFFFFF1C9), IcGold),
                desc = "إِعَادَةُ سَمَاعِ الطَّلَبِ", tag = "ice_speak",
                modifier = Modifier.offset(x = (rightX - 52f).dp, y = (top + 70f).dp)
            ) { speakPrompt() }
            if (ch != null) {
                IceRoundButton(
                    res = R.drawable.wt_icon_hint, size = 50f,
                    bg = listOf(Color(0xFFFFF1C9), IcPeach),
                    desc = "تَلْمِيحٌ", tag = "ice_hint",
                    modifier = Modifier.offset(x = (rightX - 52f).dp, y = (top + 130f).dp)
                ) {
                    session = EducationalGameEngine.requestHint(session)
                    onPlaySfx(SoundEffectType.HINT)
                    feedbackBanner = ch.target.spokenHintArabic
                    onSpeak(feedbackBanner ?: "")
                }
            }
            // shop decoration (existing customization system)
            Box(modifier = Modifier.offset(x = (rightX - 52f).dp, y = (top + 190f).dp)) {
                IceRoundButton(
                    res = R.drawable.ics_counter, size = 52f,
                    bg = listOf(Color.White, IcPink),
                    desc = "تَزْيِينُ الْمَتْجَرِ", tag = "ice_customize_button",
                    modifier = Modifier
                ) { showCustomizeDialog = true }
                if (customization.iceCreamOrdersServed > 0) {
                    Box(
                        modifier = Modifier
                            .offset(x = 34.dp, y = (-4).dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE85D8E))
                            .border(1.5.dp, Color.White, CircleShape)
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                        Text(arabicDigit(customization.iceCreamOrdersServed), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    }
                }
            }

            // ---- short feedback pill ----
            val fb = feedbackBanner
            if (!fb.isNullOrBlank() && completionResult == null) {
                Box(
                    modifier = Modifier.offset(x = 0.dp, y = (top + 70f).dp).width(sceneW.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = (sceneW - 2f * 76f).coerceAtLeast(160f).dp)
                            .shadow(4.dp, RoundedCornerShape(20.dp))
                            .clip(RoundedCornerShape(20.dp))
                            .background(IcCream.copy(alpha = 0.97f))
                            .border(2.dp, if (customerMood == 2) IcPeach else if (roundResolved) IcMint else IcGold, RoundedCornerShape(20.dp))
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("ice_feedback")
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(fb, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = IcNavy, textAlign = TextAlign.Center, maxLines = 3)
                        }
                    }
                }
            }
        }
    }

    if (showCustomizeDialog) {
        IceCreamShopCustomizeDialog(
            stars = stars,
            masteredLettersCount = masteredCount,
            customization = customization,
            onSelectTheme = onSelectShopTheme,
            onSelectContainer = {
                onSelectContainerStyle(it)
                selectedContainer = it
            },
            onSelectOutfit = onSelectCustomerOutfit,
            onDismiss = { showCustomizeDialog = false }
        )
    }

    HuroofiPauseDialog(
        visible = session.pauseState == GamePauseState.PAUSED && completionResult == null,
        gameTitle = "مَتْجَرُ الْآيْس كْرِيمِ",
        onResume = {
            session = EducationalGameEngine.resumeSession(session)
            onSaveSession(session)
        },
        onRestart = {
            onClearSession()
            completionResult = null
            session = EducationalGameEngine.createSession(
                gameType = GameType.ICE_CREAM_SHOP,
                lettersProgress = lettersProgress,
                skillProgress = skillProgress,
                recentAttempts = recentAttempts,
                recentGames = recentGames,
                challengeCount = 6,
                environmentId = customization.selectedIceCreamShopTheme.id
            )
        },
        onExit = {
            if (!session.isCompleted) onSaveSession(session)
            onNavigateBack()
        }
    )

    HuroofiCelebrationOverlay(
        visible = completionResult != null,
        title = "صَانِعُ الْآيْس كْرِيمِ الْمَاهِرُ!",
        subtitle = "حَضَّرْتَ طَلَبَاتِ الزَّبَائِنِ السُّعَدَاءِ بِإِتْقَانٍ!",
        earnedStars = completionResult?.earnedStars ?: 0,
        companion = CharacterCompanion.GIRL,
        unlockedBadges = completionResult?.rewardEvent?.unlockedCosmetics?.map { it.titleArabic } ?: emptyList(),
        onPlayAgain = {
            onClearSession()
            completionResult = null
            session = EducationalGameEngine.createSession(
                gameType = GameType.ICE_CREAM_SHOP,
                lettersProgress = lettersProgress,
                skillProgress = skillProgress,
                recentAttempts = recentAttempts,
                recentGames = recentGames,
                challengeCount = 6,
                environmentId = customization.selectedIceCreamShopTheme.id
            )
        },
        onDismiss = {
            completionResult = null
            onNavigateBack()
        }
    )
    }
}

// ---------------- G16 helpers ----------------
private fun DrawScope.iceArt(img: ImageBitmap, cx: Float, bottom: Float, w: Float, alpha: Float = 1f): Float {
    val h = w * img.height / img.width
    drawImage(
        image = img,
        srcOffset = IntOffset.Zero,
        srcSize = IntSize(img.width, img.height),
        dstOffset = IntOffset((cx - w / 2f).roundToInt(), (bottom - h).roundToInt()),
        dstSize = IntSize(w.roundToInt().coerceAtLeast(1), h.roundToInt().coerceAtLeast(1)),
        alpha = alpha
    )
    return bottom - h
}

/** The ice cream being built: real container art, real scoops stacked naturally, real topping on top. */
private fun DrawScope.drawIceCream(
    arts: IceArts,
    container: IceCreamContainerStyle,
    scoops: List<IceCreamFlavor>,
    topping: IceCreamTopping?,
    cx: Float,
    base: Float,
    maxW: Float,
    maxH: Float,
    scoopDrop: Float,
    topDrop: Float,
    cupPop: Float,
    planned: Int
) {
    val cImg = arts.containers.getValue(container)
    val (sf, bf) = containerFit(container)
    val ref = arts.scoops.getValue(IceCreamFlavor.VANILLA)
    val cRatio = cImg.height.toFloat() / cImg.width
    val sRatio = ref.height.toFloat() / ref.width
    // size so a full 3-scoop cone always fits the space
    val perW = cRatio * (1f - bf) + sf * sRatio * (1f + 0.6f * (planned.coerceIn(1, 3) - 1)) + 0.12f
    val cw = min(maxW, maxH / perW)
    val ch = cw * cRatio
    val sw = cw * sf
    val sh = sw * sRatio
    // soft shadow on the tray
    drawOval(Color.Black.copy(alpha = 0.10f), topLeft = Offset(cx - cw * 0.42f, base - ch * 0.05f), size = Size(cw * 0.84f, ch * 0.10f))
    val pw = cw * cupPop
    val cTop = base - ch * cupPop
    iceArt(cImg, cx, base, pw)
    var b = cTop + bf * ch * cupPop
    var topEdge = b
    scoops.forEachIndexed { i, f ->
        val newest = i == scoops.lastIndex
        val lift = if (newest) (1f - scoopDrop) * sh * 1.4f else 0f
        val img = arts.scoops.getValue(f)
        val t = iceArt(img, cx, b - lift, sw, alpha = if (newest) (0.35f + 0.65f * scoopDrop).coerceIn(0f, 1f) else 1f)
        topEdge = t + lift
        b -= 0.6f * sh
    }
    if (topping != null) {
        val tImg = arts.toppings.getValue(topping)
        val cherry = topping == IceCreamTopping.CHERRY_TOP
        val tw = sw * if (cherry) 0.36f else 0.64f
        val anchor = if (scoops.isEmpty()) cTop + bf * ch * 0.6f else topEdge + sh * if (cherry) 0.20f else 0.36f
        val lift = (1f - topDrop) * sh
        iceArt(tImg, cx, anchor - lift, tw, alpha = (0.3f + 0.7f * topDrop).coerceIn(0f, 1f))
    }
}

@Composable
private fun IceShopStage(
    modifier: Modifier,
    arts: IceArts,
    theme: IceCreamShopTheme,
    customerId: String,
    outfit: CustomerOutfitStyle,
    happy: Boolean,
    thinking: Boolean,
    container: IceCreamContainerStyle?,
    scoops: List<IceCreamFlavor>,
    topping: IceCreamTopping?,
    planned: Int,
    scoopDrop: Float,
    topDrop: Float,
    cupPop: Float,
    serveT: Float,
    wobble: Float,
    jump: Float,
    idle: Float,
    showFx: Boolean,
    landscape: Boolean,
    topReserve: Float,
    bubble: @Composable () -> Unit,
    onBubbleTap: () -> Unit
) {
    BoxWithConstraints(modifier = modifier.clip(RoundedCornerShape(0.dp)).testTag("ice_stage")) {
        val sw = maxWidth.value
        val sh = maxHeight.value
        Image(
            painter = painterResource(R.drawable.img_ice_cream_shop_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = BiasAlignment(if (landscape) 0.2f else 0.62f, 0.4f),
            modifier = Modifier.fillMaxSize()
        )
        // gentle theme tint (existing shop-theme customization)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(theme.awningHex).copy(alpha = 0.10f), Color(theme.wallHex).copy(alpha = 0.10f), Color(theme.counterHex).copy(alpha = 0.16f))
                    )
                )
        )

        val counterW = min(sw * (if (landscape) 0.52f else 0.60f), sh * 0.36f * 454f / 301f)
        val counterH = counterW * 301f / 454f
        val counterCX = sw * (if (landscape) 0.56f else 0.60f)
        val counterTop = sh - counterH - 6f

        // seller (approved 2-pose sprite) behind the display counter
        val sellerH = min(sh * 0.50f, (counterTop + counterH * 0.55f) - topReserve + 30f).coerceAtLeast(120f)
        val sellerW = sellerH * 343f / 772f
        val sellerX = min(sw - sellerW - 2f, counterCX + counterW * 0.22f - sellerW / 2f)
        val iceCX = counterCX - counterW * 0.16f
        val sellerBob = if (showFx) (kotlin.math.sin(idle * 2f * Math.PI.toFloat()) * 2f) else 0f
        Image(
            painter = painterResource(if (happy) R.drawable.ics_seller_serve else R.drawable.ics_seller_idle),
            contentDescription = "بَائِعُ الْآيْس كْرِيمِ",
            modifier = Modifier
                .offset(x = sellerX.dp, y = (counterTop + counterH * 0.55f - sellerH + sellerBob).dp)
                .size(width = sellerW.dp, height = sellerH.dp)
        )

        // professional flavour display counter
        Image(
            painter = painterResource(R.drawable.ics_counter),
            contentDescription = null,
            modifier = Modifier
                .offset(x = (counterCX - counterW / 2f).dp, y = counterTop.dp)
                .size(width = counterW.dp, height = counterH.dp)
        )
        // serving tray on top of the display
        val trayW = counterW * 0.46f
        val trayH = trayW * 157f / 255f
        val trayBottom = counterTop + counterH * 0.20f
        Image(
            painter = painterResource(R.drawable.ics_tray),
            contentDescription = null,
            modifier = Modifier
                .offset(x = (iceCX - trayW / 2f).dp, y = (trayBottom - trayH).dp)
                .size(width = trayW.dp, height = trayH.dp)
        )

        // customer (existing cartoon assets)
        val isKid = customerId == "zaid" || customerId == "sara"
        val custRes = when (customerId) {
            "zaid" -> if (happy) R.drawable.img_zaid_success else if (thinking) R.drawable.img_zaid_thinking else R.drawable.img_zaid_welcome_full
            "sara" -> if (happy) R.drawable.img_sara_success else if (thinking) R.drawable.img_sara_thinking else R.drawable.img_sara_welcome_full
            "cat" -> R.drawable.ics_cust_cat
            else -> R.drawable.ics_cust_bunny
        }
        val custH = if (isKid) min(sh * 0.50f, sw * 0.62f) else min(sh * 0.33f, sw * 0.44f)
        val custRatio = when (customerId) {
            "zaid" -> if (happy || thinking) 1024f / 1536f else 1086f / 1448f
            "sara" -> 1024f / 1536f
            "cat" -> 216f / 274f
            else -> 228f / 329f
        }
        val custW = custH * custRatio
        val custX = if (landscape) sw * 0.04f else 2f
        val custBottom = sh - 4f
        val bob = if (showFx && !happy) kotlin.math.sin((idle + 0.3f) * 2f * Math.PI.toFloat()) * 2.5f else 0f
        val custTop = custBottom - custH - jump * 26f + bob

        // soft rug in the outfit colour
        Canvas(modifier = Modifier.offset(x = custX.dp, y = (custBottom - 18f).dp).size(width = custW.dp, height = 18.dp)) {
            drawOval(Color(outfit.apronHex).copy(alpha = 0.35f), topLeft = Offset(size.width * 0.08f, 0f), size = Size(size.width * 0.84f, size.height))
        }
        Box(
            modifier = Modifier
                .offset(x = custX.dp, y = custTop.dp)
                .size(width = custW.dp, height = custH.dp)
                .rotate(wobble + if (thinking && !isKid) -6f else 0f)
        ) {
            Image(
                painter = painterResource(custRes),
                contentDescription = "الزَّبُونُ",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
            if (thinking && !isKid) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(2.dp, IcPeach, CircleShape),
                    contentAlignment = Alignment.Center
                ) { Text("؟", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = IcNavy) }
            }
        }

        // the ice cream being built (slides to the customer on a correct serve)
        if (container != null) {
            val iceW = counterW * 0.62f
            val iceBase = trayBottom - trayH * 0.42f
            val iceMaxH = (iceBase - topReserve - 6f).coerceAtLeast(80f)
            val handX = custX + custW * (if (isKid) 0.78f else 0.62f)
            val handY = custTop + custH * (if (isKid) 0.62f else 0.70f)
            val dx = (handX - iceCX) * serveT
            val dy = (handY - iceBase) * serveT
            val scale = 1f - 0.35f * serveT
            Canvas(
                modifier = Modifier
                    .offset(x = (iceCX - iceW / 2f + dx).dp, y = (iceBase - iceMaxH + dy).dp)
                    .size(width = iceW.dp, height = iceMaxH.dp)
                    .testTag("ice_preview_canvas")
                    .semantics { contentDescription = "الْآيْس كْرِيمُ: ${scoops.size}" }
            ) {
                val cx = size.width / 2f
                val baseY = size.height
                val w = size.width * 0.62f * scale
                val hh = size.height * scale
                rotate(if (serveT > 0f && serveT < 1f) -8f * serveT else 0f, pivot = Offset(cx, baseY)) {
                    drawIceCream(arts, container, scoops, topping, cx, baseY, w, hh, scoopDrop, topDrop, cupPop, max(scoops.size, planned))
                }
            }
        }

        // order bubble above the customer (pictures + numeral, tap to hear)
        val bubbleW = min(sw * (if (landscape) 0.32f else 0.42f), 190f)
        val bubbleH = bubbleW * 231f / 294f
        val bubbleY = (custTop - bubbleH + 16f).coerceAtLeast(topReserve + 4f)
        Box(
            modifier = Modifier
                .offset(x = (custX + 4f).dp, y = bubbleY.dp)
                .size(width = bubbleW.dp, height = bubbleH.dp)
                .clickable { onBubbleTap() }
                .semantics { contentDescription = "طَلَبُ الزَّبُونِ" }
                .testTag("ice_order_bubble")
        ) {
            Image(painterResource(R.drawable.wt_order_bubble), contentDescription = null, modifier = Modifier.fillMaxSize())
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height((bubbleH * 0.74f).dp)
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { bubble() }
            }
        }

        // gentle sparkles on a happy customer
        if (happy && showFx) {
            val sp = listOf(Offset(0.15f, 0.05f), Offset(0.85f, 0.15f), Offset(0.95f, 0.5f), Offset(0.05f, 0.42f))
            sp.forEachIndexed { i, o ->
                val s = 22f + 8f * ((i % 2).toFloat())
                Image(
                    painterResource(R.drawable.wt_sparkle),
                    contentDescription = null,
                    modifier = Modifier
                        .offset(x = (custX + custW * o.x - s / 2f).dp, y = (custTop + custH * o.y - s / 2f - idle * 6f).dp)
                        .size(s.dp)
                        .alpha(0.9f)
                )
            }
        }
    }
}

@Composable
private fun IceTile(
    selected: Boolean,
    highlight: Boolean,
    enabled: Boolean,
    tag: String,
    desc: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .shadow(if (selected) 2.dp else 4.dp, shape)
            .clip(shape)
            .background(
                when {
                    highlight -> Brush.verticalGradient(listOf(Color(0xFFFFF1C9), IcGold))
                    selected -> Brush.verticalGradient(listOf(Color(0xFFE9F7EE), Color(0xFFCDEBD7)))
                    else -> Brush.verticalGradient(listOf(Color.White, IcCream))
                }
            )
            .border(if (highlight) 3.dp else 2.dp, if (highlight) Color(0xFFE9A93C) else if (selected) IcMint else Color.White, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(tag)
            .semantics { contentDescription = desc }
            .padding(2.dp),
        contentAlignment = Alignment.Center
    ) { content() }
}

@Composable
private fun IceRoundButton(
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
private fun IceCreamShopCustomizeDialog(
    stars: Int,
    masteredLettersCount: Int,
    customization: GameCustomizationState,
    onSelectTheme: (IceCreamShopTheme) -> Unit,
    onSelectContainer: (IceCreamContainerStyle) -> Unit,
    onSelectOutfit: (CustomerOutfitStyle) -> Unit,
    onDismiss: () -> Unit
) {
    BasicAlertDialog(onDismissRequest = onDismiss) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(12.dp, RoundedCornerShape(28.dp))
                    .clip(RoundedCornerShape(28.dp))
                    .background(Brush.verticalGradient(listOf(IcCream, Color(0xFFFDEFE3))))
                    .border(2.dp, Color.White, RoundedCornerShape(28.dp))
                    .testTag("ice_shop_customize_dialog")
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("تَزْيِينُ مَتْجَرِ الْآيْس كْرِيمِ", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = IcNavy)
                Spacer(Modifier.height(10.dp))

                DecorSection("طِرَازُ الْمَتْجَرِ")
                IceCreamShopTheme.values().toList().chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { theme ->
                            val unlocked = EducationalGameEngine.isIceCreamShopThemeUnlocked(theme, stars, masteredLettersCount)
                            DecorCard(
                                selected = theme == customization.selectedIceCreamShopTheme,
                                unlocked = unlocked,
                                title = theme.arabicName,
                                note = theme.unlockRequirementLabel,
                                tag = "ice_theme_${theme.id}",
                                onClick = { onSelectTheme(theme) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    Image(
                                        painterResource(R.drawable.img_ice_cream_shop_bg),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(Modifier.fillMaxSize().background(Color(theme.wallHex).copy(alpha = 0.30f)))
                                    // little awning in the theme colour
                                    Canvas(modifier = Modifier.fillMaxWidth().height(16.dp)) {
                                        val n = 7
                                        val w = size.width / n
                                        for (i in 0 until n) {
                                            val col = if (i % 2 == 0) Color(theme.awningHex) else Color.White
                                            drawRect(col, topLeft = Offset(i * w, 0f), size = Size(w, size.height * 0.6f))
                                            drawCircle(col, radius = w / 2f, center = Offset(i * w + w / 2f, size.height * 0.6f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }

                DecorSection("أَشْكَالُ الْأَوَانِي")
                IceCreamContainerStyle.values().toList().chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { container ->
                            DecorCard(
                                selected = container == customization.selectedIceCreamContainer,
                                unlocked = EducationalGameEngine.isIceCreamContainerUnlocked(container, stars),
                                title = container.arabicName,
                                note = container.unlockRequirementLabel,
                                tag = "ice_style_${container.id}",
                                onClick = { onSelectContainer(container) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(Modifier.fillMaxSize().background(Color(0xFFFFF3F7)), contentAlignment = Alignment.Center) {
                                    Image(painterResource(containerArt(container)), contentDescription = null, modifier = Modifier.size(60.dp))
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }

                DecorSection("مَلَابِسُ الزَّبَائِنِ")
                CustomerOutfitStyle.values().toList().chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { outfit ->
                            DecorCard(
                                selected = outfit == customization.selectedCustomerOutfit,
                                unlocked = EducationalGameEngine.isCustomerOutfitUnlocked(outfit, stars),
                                title = outfit.arabicName,
                                note = null,
                                tag = "ice_outfit_${outfit.id}",
                                onClick = { onSelectOutfit(outfit) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.White, Color(outfit.apronHex).copy(alpha = 0.35f)))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(painterResource(R.drawable.ics_cust_bunny), contentDescription = null, modifier = Modifier.size(62.dp))
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(6.dp)
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(Color(outfit.hatHex))
                                            .border(2.dp, Color.White, CircleShape)
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }

                Spacer(Modifier.height(6.dp))
                Huroofi3DButton(
                    text = "تَمَّ",
                    onClick = onDismiss,
                    style = ButtonStyle3D.GREEN,
                    height = 50.dp,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "ice_customize_done"
                )
            }
        }
    }
}

@Composable
private fun DecorSection(title: String) {
    Text(title, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF8A4F7D), modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp))
}

@Composable
private fun DecorCard(
    selected: Boolean,
    unlocked: Boolean,
    title: String,
    note: String?,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    art: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .shadow(if (selected) 2.dp else 4.dp, shape)
            .clip(shape)
            .background(if (selected) Color(0xFFE9F7EE) else Color.White)
            .border(if (selected) 3.dp else 1.5.dp, if (selected) IcMint else Color(0xFFF1E2D6), shape)
            .clickable(enabled = unlocked, onClick = onClick)
            .testTag(tag)
            .semantics { contentDescription = title }
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(78.dp)) {
            art()
            if (!unlocked) {
                Box(Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.55f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Lock, contentDescription = "مُقْفَلٌ", tint = Color(0xFF94A3B8), modifier = Modifier.size(26.dp))
                }
            } else if (selected) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF3FA66B), modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(22.dp))
            }
        }
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = IcNavy, textAlign = TextAlign.Center, maxLines = 2)
            if (note != null && !unlocked) {
                Text(note, fontSize = 10.sp, color = Color(0xFF6B8F71), textAlign = TextAlign.Center, maxLines = 2)
            }
        }
    }
}
