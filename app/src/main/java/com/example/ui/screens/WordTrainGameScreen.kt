package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Train
import androidx.compose.material.icons.filled.VolumeUp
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.game.GamePauseState
import com.example.game.GameResult
import com.example.game.GameSessionState
import com.example.game.GameType
import com.example.game.TrainThemeStyle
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
import com.example.ui.components.SimpleCosmeticPickerDialog
import com.example.ui.components.drawStyledTrainEngineArt
import com.example.ui.components.drawTrainWorldTrackAndScenery
import com.example.ui.theme.AmberDark
import com.example.ui.theme.ButtonGoldTop
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CheerfulRed
import com.example.ui.theme.CreamCardBottom
import com.example.ui.theme.CreamCardTop
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.GoldBevelDark
import com.example.ui.theme.GoldBevelMid
import com.example.ui.theme.GoldenYellow
import com.example.ui.theme.LocalReduceMotion
import com.example.ui.theme.MintLight
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark
import com.example.ui.theme.WarmOrange
import kotlin.math.roundToInt

private data class TrainAvailableToken(
    val id: String,
    val displayText: String
)

@OptIn(ExperimentalLayoutApi::class)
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
    onSelectTrainTheme: (TrainThemeStyle) -> Unit = {},
    unlockedStoryVocabIds: Set<String> = emptySet(),
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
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
    var showThemePicker by remember { mutableStateOf(false) }
    var showCelebration by remember { mutableStateOf(false) }
    var completedResult by remember { mutableStateOf<GameResult?>(null) }

    val slotValues = remember { mutableStateListOf<String?>() }
    val slotFromTokenId = remember { mutableStateListOf<String?>() }
    val fixedSlots = remember { mutableStateListOf<Boolean>() }
    val availableTokens = remember { mutableStateListOf<TrainAvailableToken>() }
    val slotBounds = remember { mutableStateMapOf<Int, Rect>() }

    var isWordCompleted by remember { mutableStateOf(false) }
    var selectedSlotForSwap by remember { mutableStateOf<Int?>(null) }
    var feedbackBanner by remember { mutableStateOf("") }
    var roboMood by remember { mutableStateOf(MascotMood.HAPPY) }
    var draggingTokenIndex by remember { mutableStateOf<Int?>(null) }
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    var dragStartWindowOffset by remember { mutableStateOf(Offset.Zero) }

    val trainOffset = remember { Animatable(0f) }

    fun populateCurrentChallenge(speakPrompt: Boolean) {
        val ch = session.currentChallenge ?: return
        val expected = ch.sequencePartsRightToLeft
        val missingIdx = ch.missingSlotIndex

        slotValues.clear()
        slotFromTokenId.clear()
        fixedSlots.clear()
        availableTokens.clear()
        slotBounds.clear()
        selectedSlotForSwap = null
        isWordCompleted = false
        feedbackBanner = ""
        roboMood = MascotMood.HAPPY

        expected.forEachIndexed { idx, token ->
            val isPreFilled = missingIdx != null && idx != missingIdx
            slotValues.add(if (isPreFilled) token else null)
            slotFromTokenId.add(null)
            fixedSlots.add(isPreFilled)
        }

        ch.options.forEach { opt ->
            availableTokens.add(TrainAvailableToken(opt.id, opt.displayText))
        }

        if (speakPrompt) {
            onSpeak(ch.promptAudioText)
        }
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
            challengeCount = 6
        )
        showCelebration = false
        completedResult = null
        populateCurrentChallenge(speakPrompt = true)
    }

    DisposableEffect(Unit) {
        onDispose {
            onStopAudio()
            if (!session.isCompleted) {
                onSaveSession(session)
            }
        }
    }

    LaunchedEffect(session.sessionId, session.currentChallengeIndex) {
        if (!session.isCompleted) {
            populateCurrentChallenge(speakPrompt = true)
        }
    }

    LaunchedEffect(isWordCompleted) {
        if (isWordCompleted && !reduceMotion) {
            trainOffset.animateTo(-18f, tween(220, easing = FastOutSlowInEasing))
            trainOffset.animateTo(6f, tween(240, easing = FastOutSlowInEasing))
            trainOffset.animateTo(0f, tween(180, easing = FastOutSlowInEasing))
        }
    }

    fun evaluateCompletedSlots() {
        val ch = currentChallenge ?: return
        val expected = ch.sequencePartsRightToLeft
        if (slotValues.size != expected.size || slotValues.any { it == null }) return

        val placedList = slotValues.map { it.orEmpty() }
        val isMatch = ArabicWordUtils.matchesRightToLeftOrder(placedList, expected)
        val outcome = EducationalGameEngine.submitAnswer(
            state = session,
            isCorrect = isMatch,
            confusedChar = null
        )
        session = outcome.updatedState
        outcome.attemptRecords.forEach(onRecordAttemptFull)

        if (isMatch) {
            isWordCompleted = true
            roboMood = MascotMood.CELEBRATING
            feedbackBanner = "أَحْسَنْتَ! كَوَّنْتَ: ${ch.target.displayArabic}"
            onPlaySfx(SoundEffectType.TRAIN_CHUG)
            onSpeak("مُمْتَازٌ! كَوَّنْتَ ${ch.target.displayArabic}!")
            onSaveSession(session)
        } else {
            roboMood = MascotMood.ENCOURAGING
            feedbackBanner = "تَرْتِيبُ الْعَرَبَاتِ يَحْتَاجُ تَعْدِيلًا، اضْغَطْ عَلَى أَيِّ عَرَبَةٍ لِإِعَادَتِهَا!"
            onPlaySfx(SoundEffectType.GENTLE_RETRY)
            onSpeak("تَرْتِيبُ الْحُرُوفِ غَيْرُ صَحِيحٍ، حَاوِلْ مَرَّةً أُخْرَى!")
            onSaveSession(session)
        }
    }

    fun placeTokenInSlot(tokenIndex: Int, targetSlotIndex: Int? = null) {
        if (isPaused || showThemePicker || isWordCompleted || session.isCompleted) return
        val token = availableTokens.getOrNull(tokenIndex) ?: return

        val destinationIdx = when {
            targetSlotIndex != null && targetSlotIndex in slotValues.indices && !fixedSlots[targetSlotIndex] -> {
                targetSlotIndex
            }
            else -> slotValues.indexOfFirst { it == null }
        }
        if (destinationIdx == -1) return

        val displaced = slotValues[destinationIdx]
        val displacedId = slotFromTokenId[destinationIdx]

        availableTokens.removeAt(tokenIndex)
        if (displaced != null) {
            availableTokens.add(
                TrainAvailableToken(
                    id = displacedId ?: "returned_${System.nanoTime()}",
                    displayText = displaced
                )
            )
        }

        slotValues[destinationIdx] = token.displayText
        slotFromTokenId[destinationIdx] = token.id
        selectedSlotForSwap = null
        onPlaySfx(SoundEffectType.CLICK)
        evaluateCompletedSlots()
    }

    fun handlePlacedSlotTap(slotIdx: Int) {
        if (isPaused || showThemePicker || isWordCompleted || session.isCompleted) return
        if (fixedSlots.getOrElse(slotIdx) { false }) return

        val placedText = slotValues.getOrNull(slotIdx) ?: return
        val currentSwap = selectedSlotForSwap
        if (currentSwap != null && currentSwap != slotIdx && !fixedSlots.getOrElse(currentSwap) { false }) {
            // Swap two editable carriages
            val otherText = slotValues[currentSwap]
            val otherId = slotFromTokenId[currentSwap]
            slotValues[currentSwap] = placedText
            slotFromTokenId[currentSwap] = slotFromTokenId[slotIdx]
            slotValues[slotIdx] = otherText
            slotFromTokenId[slotIdx] = otherId
            selectedSlotForSwap = null
            onPlaySfx(SoundEffectType.CLICK)
            evaluateCompletedSlots()
        } else {
            // Return carriage to tray
            val removedId = slotFromTokenId[slotIdx]
            slotValues[slotIdx] = null
            slotFromTokenId[slotIdx] = null
            availableTokens.add(
                TrainAvailableToken(
                    id = removedId ?: "ret_${slotIdx}_${System.nanoTime()}",
                    displayText = placedText
                )
            )
            selectedSlotForSwap = null
            feedbackBanner = ""
            onPlaySfx(SoundEffectType.CLICK)
        }
    }

    fun triggerHint() {
        val ch = currentChallenge ?: return
        if (isPaused || isWordCompleted || session.isCompleted) return
        val fullHint = session.currentChallengeHintLevel >= 1
        session = EducationalGameEngine.requestHint(session, fullHint = fullHint)

        // Find first unfilled or wrong slot and place correct token if full hint or highlight clue
        val expected = ch.sequencePartsRightToLeft
        val nextMissing = expected.indices.firstOrNull { idx ->
            !fixedSlots.getOrElse(idx) { false } && slotValues.getOrNull(idx) != expected[idx]
        }
        if (fullHint && nextMissing != null) {
            val neededText = expected[nextMissing]
            val availIdx = availableTokens.indexOfFirst { it.displayText == neededText }
            if (availIdx >= 0) {
                placeTokenInSlot(availIdx, nextMissing)
            }
        }
        roboMood = MascotMood.THINKING
        feedbackBanner = "تَلْمِيحٌ: ${ch.target.spokenHintArabic}"
        onSpeak(ch.target.spokenHintArabic)
        onSaveSession(session)
    }

    val trainTheme = customization.selectedTrainTheme
    val bgVariant = when (trainTheme) {
        TrainThemeStyle.DESERT_EXPRESS -> HuroofiBackgroundVariant.ORCHARD_WARM
        TrainThemeStyle.ROYAL_EXPRESS -> HuroofiBackgroundVariant.PALACE_GOLD
        else -> HuroofiBackgroundVariant.MEADOW_ISLAND
    }
    val stationProgress = if (session.challenges.isEmpty()) 0f else {
        (session.currentChallengeIndex + if (isWordCompleted) 1 else 0).toFloat() / session.challenges.size.toFloat()
    }
    val isSentenceMode = currentChallenge?.kind == GameChallengeKind.TRAIN_ORDER_SENTENCE

    Box(modifier = modifier.fillMaxSize()) {
        HuroofiAnimatedBackground(variant = bgVariant)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 14.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HuroofiGameHUD(
                title = "قِطَارُ الْكَلِمَاتِ",
                roundLabel = "${(session.currentChallengeIndex + 1).coerceAtMost(session.challenges.size)} / ${session.challenges.size}",
                score = session.score,
                stars = stars,
                onBack = {
                    onStopAudio()
                    if (!session.isCompleted) onSaveSession(session)
                    onNavigateBack()
                },
                onPause = {
                    onStopAudio()
                    session = EducationalGameEngine.pauseSession(session)
                    onSaveSession(session)
                },
                backTestTag = "train_back"
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Mode + Difficulty + Hint + Train Theme Controls Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CardWhite.copy(alpha = 0.94f),
                    border = BorderStroke(1.5.dp, Color(trainTheme.primaryHex).copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "${session.difficulty.arabicLabel} • ${currentChallenge?.kind?.arabicLabel.orEmpty()}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(trainTheme.primaryHex),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(enabled = !isPaused && !isWordCompleted) { triggerHint() }
                            .testTag("train_hint_button"),
                        shape = CircleShape,
                        color = ButtonGoldTop,
                        border = BorderStroke(2.dp, CardWhite),
                        shadowElevation = 4.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = "تَلْمِيحٌ ذَكِيٌّ",
                                tint = TextDark,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { showThemePicker = true }
                            .testTag("train_theme_button"),
                        shape = CircleShape,
                        color = Color(trainTheme.primaryHex),
                        border = BorderStroke(2.dp, CardWhite),
                        shadowElevation = 4.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Train,
                                contentDescription = "طِرَازُ الْقِطَارِ",
                                tint = CardWhite,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Word / Syllable / Sentence Target Card
            if (currentChallenge != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(7.dp, RoundedCornerShape(24.dp), ambientColor = GoldBevelDark.copy(alpha = 0.25f)),
                    shape = RoundedCornerShape(24.dp),
                    color = CreamCardTop,
                    border = BorderStroke(2.5.dp, GoldBevelMid)
                ) {
                    Row(
                        modifier = Modifier
                            .background(Brush.verticalGradient(listOf(CreamCardTop, CreamCardBottom)))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(CircleShape)
                                    .background(MintLight.copy(alpha = 0.7f))
                                    .border(1.5.dp, FreshGreen.copy(alpha = 0.45f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                val illKey = currentChallenge.target.illustrationKey
                                    ?: currentChallenge.target.linkedLetterChar
                                    ?: currentChallenge.target.displayArabic
                                HuroofiCartoonIllustration(
                                    key = illKey,
                                    contentDescription = currentChallenge.target.displayArabic,
                                    modifier = Modifier.size(46.dp),
                                    preferPhoto = true
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = currentChallenge.promptTitleAr,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DeepBlue
                                )
                                Text(
                                    text = if (currentChallenge.missingSlotIndex != null) {
                                        "أَكْمِلِ الْعَرَبَةَ النَّاقِصَةَ مِنَ الْيَمِينِ لِلْيَسَارِ"
                                    } else {
                                        "رَتِّبْ عَرَبَاتِ الْقِطَارِ مِنَ الْيَمِينِ إِلَى الْيَسَارِ"
                                    },
                                    fontSize = 11.sp,
                                    color = TextDark.copy(alpha = 0.7f),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(ButtonGoldTop)
                                .border(2.dp, CardWhite, CircleShape)
                                .clickable { onSpeak(currentChallenge.promptAudioText) }
                                .testTag("train_replay_speaker"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = "إِعَادَةُ نُطْقِ الْكَلِمَةِ",
                                tint = TextDark,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Animated Scenic World + Twin Rails + RTL Locomotive & Carriages
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .shadow(9.dp, RoundedCornerShape(30.dp))
                    .clip(RoundedCornerShape(30.dp))
                    .border(3.5.dp, GoldBevelMid, RoundedCornerShape(30.dp)),
                shape = RoundedCornerShape(30.dp),
                color = MintLight.copy(alpha = 0.65f)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawTrainWorldTrackAndScenery(
                            theme = trainTheme,
                            stationProgress = stationProgress
                        )
                    }

                    // RTL Layout ensures Locomotive is on RIGHT (start in RTL) and carriages extend RIGHT -> LEFT!
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .offset { IntOffset(trainOffset.value.roundToInt(), 6) }
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Canvas(modifier = Modifier.size(66.dp)) {
                                    drawStyledTrainEngineArt(theme = trainTheme)
                                }
                                Text(
                                    text = "حُرُوفِي",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(trainTheme.primaryHex)
                                )
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            val expectedSegments = currentChallenge?.sequencePartsRightToLeft ?: emptyList()
                            for (i in expectedSegments.indices) {
                                val placedText = slotValues.getOrNull(i)
                                val isFixed = fixedSlots.getOrElse(i) { false }
                                val isSwapSelected = selectedSlotForSwap == i
                                val carriageWidth = if (isSentenceMode) 88.dp else 64.dp

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        modifier = Modifier
                                            .size(carriageWidth, 78.dp)
                                            .onGloballyPositioned { coords ->
                                                slotBounds[i] = coords.boundsInWindow()
                                            }
                                            .shadow(if (placedText != null) 5.dp else 2.dp, RoundedCornerShape(18.dp))
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(
                                                when {
                                                    isFixed -> Color(0xFFE2E8F0)
                                                    isWordCompleted -> FreshGreen.copy(alpha = 0.25f)
                                                    placedText != null -> ButtonGoldTop
                                                    else -> CardWhite
                                                }
                                            )
                                            .border(
                                                width = if (isSwapSelected) 3.5.dp else 2.5.dp,
                                                color = when {
                                                    isSwapSelected -> CheerfulRed
                                                    isWordCompleted -> FreshGreen
                                                    isFixed -> Color(0xFF94A3B8)
                                                    else -> Color(trainTheme.primaryHex)
                                                },
                                                shape = RoundedCornerShape(18.dp)
                                            )
                                            .clickable(enabled = !isPaused && !isWordCompleted && !isFixed) {
                                                handlePlacedSlotTap(i)
                                            }
                                            .testTag("train_slot_$i"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (placedText != null) {
                                            Text(
                                                text = ArabicWordUtils.displayCarriageToken(placedText),
                                                fontSize = if (isSentenceMode) 19.sp else 26.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (isFixed) TextDark else DeepPurple,
                                                textAlign = TextAlign.Center
                                            )
                                        } else {
                                            Text(
                                                text = "${i + 1}",
                                                fontSize = 18.sp,
                                                color = Color(0xFF94A3B8),
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    // Carriage wheels & optional swap affordance
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(top = 2.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(11.dp)
                                                .background(Color(0xFF334155), CircleShape)
                                        )
                                        if (placedText != null && !isFixed && !isWordCompleted && expectedSegments.size > 1) {
                                            Box(
                                                modifier = Modifier
                                                    .size(20.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (isSwapSelected) CheerfulRed else SkyBlueLight
                                                    )
                                                    .clickable {
                                                        selectedSlotForSwap = if (isSwapSelected) null else i
                                                    }
                                                    .testTag("train_swap_$i"),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.SwapHoriz,
                                                    contentDescription = "تَبْدِيلُ الْعَرَبَةِ",
                                                    tint = if (isSwapSelected) CardWhite else DeepBlue,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(11.dp)
                                                .background(Color(0xFF334155), CircleShape)
                                        )
                                    }
                                }

                                // Coupling Link Indicator: connected ONLY when Arabic letter connects to the left
                                if (i < expectedSegments.lastIndex) {
                                    val segForConnection = placedText ?: expectedSegments[i]
                                    val connects = !isSentenceMode && ArabicWordUtils.connectsToNextLetter(segForConnection)
                                    Box(
                                        modifier = Modifier
                                            .padding(bottom = 14.dp)
                                            .width(if (connects) 14.dp else 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (connects) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(3.dp))
                                                    .background(GoldenYellow)
                                                    .border(1.dp, AmberDark, RoundedCornerShape(3.dp))
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .size(5.dp)
                                                    .background(Color(0xFF94A3B8), CircleShape)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Connected Word Preview Strip + Robo Feedback
            val previewText = if (slotValues.isNotEmpty() && slotValues.all { it != null }) {
                ArabicWordUtils.joinRightToLeftSegments(
                    segments = slotValues.map { it.orEmpty() },
                    isSentence = isSentenceMode
                )
            } else if (slotValues.any { it != null }) {
                ArabicWordUtils.joinRightToLeftSegments(
                    segments = slotValues.map { it ?: "ـ" },
                    isSentence = isSentenceMode
                )
            } else {
                ""
            }

            if (previewText.isNotBlank() || feedbackBanner.isNotBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HuroofiMascot(
                        companion = CharacterCompanion.ROBOT,
                        mood = roboMood,
                        size = 44.dp
                    )
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        color = if (isWordCompleted) MintLight else CardWhite,
                        border = BorderStroke(
                            1.5.dp,
                            if (isWordCompleted) FreshGreen else SkyBlueLight
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (previewText.isNotBlank()) {
                                Text(
                                    text = previewText,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isWordCompleted) DarkGreen else DeepBlue
                                )
                            }
                            if (feedbackBanner.isNotBlank()) {
                                Text(
                                    text = feedbackBanner,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isWordCompleted) DarkGreen else AmberDark,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "اسْحَبِ الْعَرَبَةَ أَوِ انْقُرْ عَلَيْهَا لِتَرْكِيبِ الْقِطَارِ:",
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DeepBlue
            )

            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                availableTokens.forEachIndexed { index, token ->
                    val isBeingDragged = draggingTokenIndex == index
                    var tokenOriginWindow by remember(token.id) { mutableStateOf(Offset.Zero) }

                    Box(
                        modifier = Modifier
                            .offset {
                                if (isBeingDragged) {
                                    IntOffset(dragOffset.x.roundToInt(), dragOffset.y.roundToInt())
                                } else {
                                    IntOffset.Zero
                                }
                            }
                            .size(width = if (isSentenceMode) 108.dp else 72.dp, height = 72.dp)
                            .onGloballyPositioned { coords ->
                                if (!isBeingDragged) {
                                    tokenOriginWindow = coords.boundsInWindow().center
                                }
                            }
                            .shadow(if (isBeingDragged) 12.dp else 6.dp, RoundedCornerShape(20.dp))
                            .clip(RoundedCornerShape(20.dp))
                            .background(Brush.verticalGradient(listOf(CreamCardTop, CreamCardBottom)))
                            .border(2.5.dp, GoldBevelMid, RoundedCornerShape(20.dp))
                            .pointerInput(token.id, availableTokens.size, isPaused, isWordCompleted) {
                                if (!isPaused && !isWordCompleted && !session.isCompleted) {
                                    detectDragGestures(
                                        onDragStart = {
                                            draggingTokenIndex = index
                                            dragOffset = Offset.Zero
                                            dragStartWindowOffset = tokenOriginWindow
                                        },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            dragOffset += dragAmount
                                        },
                                        onDragCancel = {
                                            draggingTokenIndex = null
                                            dragOffset = Offset.Zero
                                        },
                                        onDragEnd = {
                                            val dropPoint = dragStartWindowOffset + dragOffset
                                            val hitSlot = slotBounds.entries.firstOrNull { (_, rect) ->
                                                rect.inflate(24f).contains(dropPoint)
                                            }?.key
                                            draggingTokenIndex = null
                                            dragOffset = Offset.Zero
                                            if (hitSlot != null) {
                                                placeTokenInSlot(index, hitSlot)
                                            }
                                        }
                                    )
                                }
                            }
                            .clickable(enabled = !isPaused && !isWordCompleted && !session.isCompleted) {
                                placeTokenInSlot(index)
                            }
                            .testTag("available_letter_$index"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = ArabicWordUtils.displayCarriageToken(token.displayText),
                            fontSize = if (isSentenceMode) 20.sp else 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = CheerfulRed,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (session.isCompleted) {
                Huroofi3DButton(
                    text = "أَحْسَنْتَ! الْعَوْدَةُ",
                    icon = Icons.Default.EmojiEvents,
                    onClick = {
                        onStopAudio()
                        onClearSession()
                        onNavigateBack()
                    },
                    style = ButtonStyle3D.GREEN,
                    height = 54.dp,
                    modifier = Modifier.fillMaxWidth(0.85f),
                    testTag = "train_done_back_button"
                )
            } else if (isWordCompleted) {
                val hasMore = session.currentChallengeIndex < session.challenges.lastIndex
                Huroofi3DButton(
                    text = if (hasMore) "الْكَلِمَةُ التَّالِيَةُ" else "أَتْمَمْتَ الْقِطَارَ!",
                    icon = if (hasMore) null else Icons.Default.EmojiEvents,
                    onClick = {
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
                    },
                    style = ButtonStyle3D.GREEN,
                    height = 54.dp,
                    modifier = Modifier.fillMaxWidth(0.85f),
                    testTag = "train_next_button"
                )
            } else {
                Huroofi3DButton(
                    text = "إِعَادَةُ الْمُحَاوَلَةِ",
                    icon = Icons.Default.Refresh,
                    onClick = { populateCurrentChallenge(speakPrompt = true) },
                    style = ButtonStyle3D.PURPLE,
                    height = 50.dp,
                    modifier = Modifier.fillMaxWidth(0.65f),
                    testTag = "train_reset_button"
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            Spacer(modifier = Modifier.navigationBarsPadding())
        }

        SimpleCosmeticPickerDialog(
            visible = showThemePicker,
            title = "اخْتَرْ طِرَازَ الْقِطَارِ",
            items = TrainThemeStyle.values().map { theme ->
                Triple(
                    theme.id,
                    "${theme.arabicName}|${theme.unlockRequirementLabel}",
                    EducationalGameEngine.isTrainThemeUnlocked(theme, stars, masteredCount)
                )
            },
            selectedId = trainTheme.id,
            accentColor = Color(trainTheme.primaryHex),
            onSelect = { id -> onSelectTrainTheme(TrainThemeStyle.fromId(id)) },
            onDismiss = { showThemePicker = false }
        )

        HuroofiPauseDialog(
            visible = isPaused,
            gameTitle = "قِطَارُ تَرْكِيبِ الْكَلِمَاتِ",
            onResume = {
                session = EducationalGameEngine.resumeSession(session)
                onSaveSession(session)
            },
            onRestart = { startFreshSession() },
            onExit = {
                onStopAudio()
                if (!session.isCompleted) onSaveSession(session)
                onNavigateBack()
            }
        )

        val resultToShow = completedResult
        HuroofiCelebrationOverlay(
            visible = showCelebration,
            title = "قَائِدُ الْقِطَارِ الذَّكِيُّ!",
            subtitle = "كَوَّنْتَ ${resultToShow?.correctCount ?: session.correctCount} كَلِمَاتٍ وَمَقَاطِعَ صَحِيحَةً",
            earnedStars = resultToShow?.earnedStars ?: 0,
            companion = CharacterCompanion.ROBOT,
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
