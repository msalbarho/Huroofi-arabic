package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Icecream
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.example.ui.components.HuroofiAnimatedBackground
import com.example.ui.components.HuroofiBackgroundVariant
import com.example.ui.components.HuroofiCartoonIllustration
import com.example.ui.components.HuroofiCelebrationOverlay
import com.example.ui.components.HuroofiGameHUD
import com.example.ui.components.HuroofiPauseDialog
import com.example.ui.components.IceCreamParlorStageCanvas
import com.example.ui.components.IceCreamPreviewCanvas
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun IceCreamShopGameScreen(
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

    BackHandler {
        if (session.pauseState == GamePauseState.RUNNING && !session.isCompleted) {
            session = EducationalGameEngine.pauseSession(session)
            onSaveSession(session)
        } else {
            onNavigateBack()
        }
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
            val intro = if (session.currentChallengeIndex == 0) {
                (AudioCatalog.getClip("instruction_ice_cream_shop")?.arabicScriptWithTashkeel ?: "") + " "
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

    fun completeOrderRoundSuccess() {
        roundResolved = true
        highlightMismatch = null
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
                val outcome = EducationalGameEngine.submitAnswer(session, false, confusedChar = opt.targetChar)
                session = outcome.updatedState
                emitOutcome(outcome.attemptRecords)
                feedbackBanner = ch.target.spokenHintArabic
                onSpeak(feedbackBanner ?: "")
            }
        }
    }

    val activeTheme = customization.selectedIceCreamShopTheme

    Box(modifier = modifier.fillMaxSize()) {
        HuroofiAnimatedBackground(variant = HuroofiBackgroundVariant.MEADOW_ISLAND)
        Image(
            painter = painterResource(id = R.drawable.img_ice_cream_shop_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.22f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(activeTheme.wallHex).copy(alpha = 0.25f),
                            Color(activeTheme.counterHex).copy(alpha = 0.16f)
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
                title = "مَتْجَرُ الْآيْس كْرِيمِ",
                roundLabel = "طَلَبٌ ${(session.currentChallengeIndex + 1).coerceAtMost(session.challenges.size)} / ${session.challenges.size}",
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
                backTestTag = "ice_back",
                pauseTestTag = "ice_pause"
            )

            // Toolbar: Customize Shop + Hint + Audio Replay
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFFDF2F8),
                    border = BorderStroke(1.5.dp, Color(0xFFEC4899)),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showCustomizeDialog = true }
                        .testTag("ice_customize_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.Storefront, contentDescription = null, tint = Color(0xFFBE185D), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "تَزْيِينُ الْمَتْجَرِ (${customization.iceCreamOrdersServed})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF9D174D)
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
                            feedbackBanner = activeChallenge?.target?.spokenHintArabic ?: ""
                            onSpeak(feedbackBanner ?: "")
                        }
                        .testTag("ice_hint")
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
                        .clickable { activeChallenge?.let { onSpeak(it.target.spokenPromptArabic) } }
                        .testTag("ice_speak")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "إِعَادَةُ الصَّوْتِ", tint = DeepBlue, modifier = Modifier.size(22.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (activeChallenge != null) {
                // Shopfront & Customer Order Bubble
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = CreamCardTop,
                    shadowElevation = 7.dp,
                    border = BorderStroke(3.dp, GoldBevelMid),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.background(Brush.verticalGradient(listOf(CreamCardTop, CreamCardBottom))),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        IceCreamParlorStageCanvas(
                            theme = activeTheme,
                            customerId = customerId,
                            outfit = customization.selectedCustomerOutfit,
                            isCustomerHappy = roundResolved,
                            ambientPhase = ambientPhase,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(145.dp)
                        )
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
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

                when (activeChallenge.kind) {
                    GameChallengeKind.ICE_CREAM_FIRST_LETTER -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            activeChallenge.options.forEachIndexed { idx, opt ->
                                val isHighlighted = session.currentChallengeHintLevel > 0 && opt.isCorrect
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = if (isHighlighted) ButtonGoldTop.copy(alpha = 0.28f) else CreamCardTop,
                                    shadowElevation = 6.dp,
                                    border = BorderStroke(2.5.dp, if (isHighlighted) GoldBevelDark else GoldBevelMid),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(110.dp)
                                        .clickable(enabled = !roundResolved) { handleOptionTap(opt) }
                                        .testTag("ice_opt_$idx")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .then(
                                                if (!isHighlighted) {
                                                    Modifier.background(Brush.verticalGradient(listOf(CreamCardTop, CreamCardBottom)))
                                                } else Modifier
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = opt.displayText,
                                            fontSize = 34.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = DeepBlue
                                        )
                                    }
                                }
                            }
                        }
                    }

                    GameChallengeKind.ICE_CREAM_ORDER_STEPS -> {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = CreamCardTop,
                            shadowElevation = 7.dp,
                            border = BorderStroke(2.5.dp, GoldBevelMid),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .background(Brush.verticalGradient(listOf(CreamCardTop, CreamCardBottom)))
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "خُطُوَاتُ التَّحْضِيرِ بِالتَّرْتِيبِ:",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DeepPurple
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    for (sIdx in activeChallenge.sequencePartsRightToLeft.indices) {
                                        val filled = orderedSteps.getOrNull(sIdx)
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (filled != null) MintLight else SkyBlueLight.copy(alpha = 0.5f),
                                            border = BorderStroke(1.5.dp, if (filled != null) FreshGreen else SkyBlue),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = filled ?: "${sIdx + 1}",
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = if (filled != null) DarkGreen else DeepBlue
                                                )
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
                                            shape = RoundedCornerShape(16.dp),
                                            color = if (isUsed) MintLight else CreamCardTop,
                                            shadowElevation = if (isUsed) 2.dp else 5.dp,
                                            border = BorderStroke(2.dp, if (isUsed) FreshGreen else GoldBevelMid),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(58.dp)
                                                .clickable(enabled = !isUsed && !roundResolved) { handleOptionTap(opt) }
                                                .testTag("ice_opt_$idx")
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
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = DeepBlue,
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        // INTERACTIVE SCOOP & TOPPING COUNTER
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
                                // Live Ice Cream Preview + Quick Container Switch + Scoop Counter
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    IceCreamPreviewCanvas(
                                        containerStyle = selectedContainer,
                                        scoopFlavors = preparedScoops,
                                        topping = selectedTopping,
                                        highlightMismatch = highlightMismatch,
                                        modifier = Modifier
                                            .size(width = 110.dp, height = 132.dp)
                                            .testTag("ice_preview_canvas")
                                    )

                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "١. اخْتَرِ الْإِنَاءَ:",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = DeepPurple
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = if (!selectedContainer.isCup) MintLight else CardWhite,
                                                border = BorderStroke(2.dp, if (!selectedContainer.isCup) FreshGreen else SkyBlueLight),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clickable(enabled = !roundResolved) {
                                                        selectedContainer = if (EducationalGameEngine.isIceCreamContainerUnlocked(IceCreamContainerStyle.RAINBOW_CONE, stars) &&
                                                            customization.selectedIceCreamContainer == IceCreamContainerStyle.RAINBOW_CONE
                                                        ) IceCreamContainerStyle.RAINBOW_CONE else IceCreamContainerStyle.WAFFLE_CONE
                                                        onPlaySfx(SoundEffectType.CLICK)
                                                    }
                                                    .testTag("ice_container_cone")
                                            ) {
                                                Text(
                                                    text = "بَسْكُوتٌ",
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = DeepBlue,
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier.padding(vertical = 10.dp)
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = if (selectedContainer.isCup) MintLight else CardWhite,
                                                border = BorderStroke(2.dp, if (selectedContainer.isCup) FreshGreen else SkyBlueLight),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clickable(enabled = !roundResolved) {
                                                        selectedContainer = if (EducationalGameEngine.isIceCreamContainerUnlocked(IceCreamContainerStyle.STAR_BOWL, stars) &&
                                                            customization.selectedIceCreamContainer == IceCreamContainerStyle.STAR_BOWL
                                                        ) IceCreamContainerStyle.STAR_BOWL else IceCreamContainerStyle.PASTEL_CUP
                                                        onPlaySfx(SoundEffectType.CLICK)
                                                    }
                                                    .testTag("ice_container_cup")
                                            ) {
                                                Text(
                                                    text = "كُوبٌ",
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = DeepBlue,
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier.padding(vertical = 10.dp)
                                                )
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "الْكُرَاتُ: ${preparedScoops.size}/3",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = DarkGreen
                                            )
                                            if (preparedScoops.isNotEmpty()) {
                                                Surface(
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = Color(0xFFFEE2E2),
                                                    modifier = Modifier
                                                        .clickable(enabled = !roundResolved) {
                                                            if (preparedScoops.isNotEmpty()) {
                                                                preparedScoops.removeAt(preparedScoops.lastIndex)
                                                                onPlaySfx(SoundEffectType.CLICK)
                                                            }
                                                        }
                                                        .testTag("ice_remove_scoop")
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "إِنْقَاصُ كُرَةٍ", tint = Color(0xFFDC2626), modifier = Modifier.size(15.dp))
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("إِنْقَاصٌ", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // 2. Flavor Scoops Palette
                                Text(
                                    text = "٢. انْقُرْ لِإِضَافَةِ نَكْهَةِ الْآيْس كْرِيمِ:",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DeepPurple,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("ice_flavors_row")
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    IceCreamFlavor.values().forEach { flavor ->
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = Color(flavor.accentHex).copy(alpha = 0.25f),
                                            border = BorderStroke(2.dp, Color(flavor.colorHex)),
                                            modifier = Modifier
                                                .clickable(enabled = !roundResolved) {
                                                    if (preparedScoops.size < 3) {
                                                        preparedScoops.add(flavor)
                                                        onPlaySfx(SoundEffectType.SCOOP_PLOP)
                                                        highlightMismatch = null
                                                    } else {
                                                        feedbackBanner = "الْحَدُّ الْأَقْصَى ٣ كُرَاتٍ! انْقُرْ إِنْقَاصٌ لِلتَّغْيِيرِ."
                                                    }
                                                }
                                                .testTag("ice_flavor_${flavor.id}")
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(28.dp)
                                                        .clip(CircleShape)
                                                        .background(Color(flavor.colorHex))
                                                        .border(1.5.dp, CardWhite, CircleShape)
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = flavor.arabicName,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = DeepBlue
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // 3. Toppings Row
                                Text(
                                    text = "٣. اخْتَرِ الْإِضَافَةَ وَالْفَاكِهَةَ:",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DeepPurple,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("ice_toppings_row")
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    IceCreamTopping.values().forEach { top ->
                                        val selected = top == selectedTopping
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = if (selected) MintLight else CardWhite,
                                            border = BorderStroke(
                                                2.dp,
                                                if (selected) FreshGreen else Color(top.accentHex).copy(alpha = 0.6f)
                                            ),
                                            modifier = Modifier
                                                .clickable(enabled = !roundResolved) {
                                                    selectedTopping = if (selected) null else top
                                                    onPlaySfx(SoundEffectType.TOPPING_SPARKLE)
                                                    highlightMismatch = null
                                                }
                                                .testTag("ice_topping_${top.id}")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                HuroofiCartoonIllustration(
                                                    key = top.illustrationKey,
                                                    contentDescription = top.arabicName,
                                                    modifier = Modifier.size(26.dp),
                                                    preferPhoto = false
                                                )
                                                Text(
                                                    text = top.arabicName,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = DeepBlue
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Huroofi3DButton(
                                    text = "تَقْدِيمُ الطَّلَبِ لِلزَّبُونِ!",
                                    icon = Icons.Default.Icecream,
                                    onClick = { servePreparedIceCream() },
                                    style = ButtonStyle3D.GREEN,
                                    height = 52.dp,
                                    debounceMs = 0L,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "ice_serve_button"
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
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
            subtitle = "حَضَّرْتَ طَلَبَاتِ الزَّبَائِنِ السُّعَدَاءِ بِإِتْقَانٍ!",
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
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ice_shop_customize_dialog"),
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
                    text = "تَزْيِينُ مَتْجَرِ الْآيْس كْرِيمِ",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepBlue
                )
                Spacer(modifier = Modifier.height(10.dp))

                Text("طِرَازُ الْمَتْجَرِ:", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = DeepPurple, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                IceCreamShopTheme.values().forEach { theme ->
                    val unlocked = EducationalGameEngine.isIceCreamShopThemeUnlocked(theme, stars, masteredLettersCount)
                    val selected = theme == customization.selectedIceCreamShopTheme
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) MintLight else Color(0xFFF8FAFC),
                        border = BorderStroke(1.5.dp, if (selected) FreshGreen else SkyBlueLight),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clickable(enabled = unlocked) { onSelectTheme(theme) }
                            .testTag("ice_theme_${theme.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(theme.arabicName, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = DeepBlue)
                                Text(theme.unlockRequirementLabel, fontSize = 11.sp, color = DarkGreen)
                            }
                            if (unlocked && selected) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = FreshGreen, modifier = Modifier.size(20.dp))
                            } else if (!unlocked) {
                                Icon(Icons.Default.Lock, contentDescription = "مُقْفَلٌ", tint = Color(0xFF94A3B8), modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text("أَشْكَالُ الْأَوَانِي:", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = DeepPurple, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                IceCreamContainerStyle.values().forEach { container ->
                    val unlocked = EducationalGameEngine.isIceCreamContainerUnlocked(container, stars)
                    val selected = container == customization.selectedIceCreamContainer
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) MintLight else Color(0xFFF8FAFC),
                        border = BorderStroke(1.5.dp, if (selected) FreshGreen else SkyBlueLight),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clickable(enabled = unlocked) { onSelectContainer(container) }
                            .testTag("ice_style_${container.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(container.arabicName, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = DeepBlue)
                                Text(container.unlockRequirementLabel, fontSize = 11.sp, color = DarkGreen)
                            }
                            if (!unlocked) {
                                Icon(Icons.Default.Lock, contentDescription = "مُقْفَلٌ", tint = Color(0xFF94A3B8), modifier = Modifier.size(18.dp))
                            } else if (selected) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = FreshGreen, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text("مَلَابِسُ الزَّبَائِنِ:", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = DeepPurple, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                CustomerOutfitStyle.values().forEach { outfit ->
                    val unlocked = EducationalGameEngine.isCustomerOutfitUnlocked(outfit, stars)
                    val selected = outfit == customization.selectedCustomerOutfit
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) MintLight else Color(0xFFF8FAFC),
                        border = BorderStroke(1.5.dp, if (selected) FreshGreen else SkyBlueLight),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clickable(enabled = unlocked) { onSelectOutfit(outfit) }
                            .testTag("ice_outfit_${outfit.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(outfit.arabicName, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = DeepBlue)
                            if (!unlocked) {
                                Icon(Icons.Default.Lock, contentDescription = "مُقْفَلٌ", tint = Color(0xFF94A3B8), modifier = Modifier.size(18.dp))
                            } else if (selected) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = FreshGreen, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Huroofi3DButton(
                    text = "تَمَّ",
                    onClick = onDismiss,
                    style = ButtonStyle3D.GREEN,
                    height = 48.dp,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "ice_customize_done"
                )
            }
        }
    }
}
