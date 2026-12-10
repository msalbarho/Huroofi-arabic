package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCartCheckout
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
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
import com.example.game.EducationalGameEngine
import com.example.game.GameAttemptRecord
import com.example.game.GameChallengeKind
import com.example.game.GameOption
import com.example.game.GamePauseState
import com.example.game.GameResult
import com.example.game.GameSessionState
import com.example.game.GameType
import com.example.game.SupermarketDepartment
import com.example.ui.components.ButtonStyle3D
import com.example.ui.components.Huroofi3DButton
import com.example.ui.components.HuroofiCelebrationOverlay
import com.example.ui.components.HuroofiGameHUD
import com.example.ui.components.HuroofiMascot
import com.example.ui.components.HuroofiPauseDialog
import com.example.ui.components.LocalSelectedCompanion
import com.example.ui.components.MascotMood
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
import com.example.ui.theme.GoldBevelLight
import com.example.ui.theme.GoldBevelMid
import com.example.ui.theme.LocalReduceMotion
import com.example.ui.theme.MintLight
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark
import com.example.ui.theme.WarmOrange
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private fun marketShelfArt(key: String?): Int = when (key) {
    "تُفَّاحَة" -> R.drawable.vocab_apple
    "مَوْز" -> R.drawable.vocab_banana
    "بُرْتُقَالٌ" -> R.drawable.vocab_orange
    "فَرَاوْلَةٌ" -> R.drawable.vocab_strawberry
    "عِنَبٌ" -> R.drawable.vocab_grapes
    "جَزَرٌ" -> R.drawable.vocab_carrot
    "خِيَارٌ" -> R.drawable.vocab_cucumber
    "طَمَاطِمُ" -> R.drawable.vocab_tomato
    "ذُرَة" -> R.drawable.vocab_corn
    "قَمِيصٌ" -> R.drawable.vocab_shirt
    "حِذَاءٌ" -> R.drawable.vocab_shoe
    "قُبَّعَةٌ" -> R.drawable.vocab_hat
    "كِتَاب" -> R.drawable.vocab_book
    "pencil" -> R.drawable.vocab_pen
    "حَقِيبَةٌ" -> R.drawable.vocab_bag
    "دَفْتَرٌ" -> R.drawable.vocab_notebook
    else -> R.drawable.vocab_box
}

@Composable
fun LittleSupermarketGameScreen(
    stars: Int,
    onNavigateBack: () -> Unit,
    onRecordRoundAttempt: (
        attemptId: String,
        targetId: String,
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
    onSaveSession: (GameSessionState) -> Unit = {},
    onClearSession: () -> Unit = {},
    onRecordAttemptFull: (GameAttemptRecord) -> Unit = { rec ->
        onRecordRoundAttempt(rec.attemptId, rec.targetId, rec.skillType, rec.isCorrect, rec.linkedLetterChar)
    },
    onCompleteSessionResult: (GameResult) -> Unit = { res ->
        onGameComplete(res.score, res.earnedStars, res.claimKey)
    },
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    val scope = rememberCoroutineScope()
    val masteredCount = remember(lettersProgress) {
        lettersProgress.count { it.masteryPercent >= MasteryCalculator.MASTERY_THRESHOLD }
    }

    var session by remember {
        mutableStateOf(
            if (savedSession != null && savedSession.gameType == GameType.LITTLE_SUPERMARKET && !savedSession.isCompleted) {
                EducationalGameEngine.resumeSession(savedSession)
            } else {
                EducationalGameEngine.createSession(
                    gameType = GameType.LITTLE_SUPERMARKET,
                    lettersProgress = lettersProgress,
                    skillProgress = skillProgress,
                    recentAttempts = recentAttempts,
                    recentGames = recentGames,
                    challengeCount = 6
                )
            }
        )
    }

    var selectedDepartment by remember { mutableStateOf(SupermarketDepartment.ALL) }
    val shelfGridState = rememberLazyGridState()
    var cartCounts by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var rollingToCheckout by remember { mutableStateOf(false) }
    var isRoundTransitioning by remember { mutableStateOf(false) }
    var feedbackMessage by remember { mutableStateOf("") }
    var roboMood by remember { mutableStateOf(MascotMood.HAPPY) }
    var showCelebration by remember { mutableStateOf(false) }
    var completedResult by remember { mutableStateOf<GameResult?>(null) }

    val currentChallenge = session.currentChallenge
    val isPaused = session.pauseState == GamePauseState.PAUSED

    fun addItemToCart(option: GameOption) {
        if (isPaused || isRoundTransitioning || session.isCompleted) return
        val nextCount = ((cartCounts[option.id] ?: 0) + 1).coerceAtMost(5)
        cartCounts = cartCounts + (option.id to nextCount)
        onPlaySfx(SoundEffectType.CLICK)
        onSpeak(option.displayText)
    }

    fun removeItemFromCart(option: GameOption) {
        if (isPaused || isRoundTransitioning || session.isCompleted) return
        val cur = cartCounts[option.id] ?: 0
        cartCounts = if (cur <= 1) cartCounts - option.id else cartCounts + (option.id to (cur - 1))
        onPlaySfx(SoundEffectType.CLICK)
    }

    fun submitCartOrder() {
        val ch = session.currentChallenge ?: return
        if (isPaused || isRoundTransitioning || session.isCompleted) return
        val correctOpt = ch.options.firstOrNull { it.isCorrect } ?: return
        val targetCount = cartCounts[correctOpt.id] ?: 0
        val wrongItemsSum = cartCounts.filterKeys { it != correctOpt.id }.values.sum()
        val isCorrect = (targetCount == ch.requiredCorrectCount && wrongItemsSum == 0)

        val firstWrongOpt = ch.options.firstOrNull { !it.isCorrect && (cartCounts[it.id] ?: 0) > 0 }
        val outcome = EducationalGameEngine.submitAnswer(
            state = session,
            isCorrect = isCorrect,
            confusedChar = firstWrongOpt?.targetChar
        )
        session = outcome.updatedState
        outcome.attemptRecords.forEach { onRecordAttemptFull(it) }

        if (isCorrect) {
            scope.launch {
                isRoundTransitioning = true
                rollingToCheckout = true
                roboMood = MascotMood.CELEBRATING
                feedbackMessage = "مُمْتَازٌ! طَلَبٌ صَحِيحٌ: ${ch.target.displayArabic}"
                onPlaySfx(SoundEffectType.CORRECT)
                onSpeak(
                    AudioCatalog.getClip("instruction_supermarket_checkout")?.arabicScriptWithTashkeel
                        ?: "مُمْتَازٌ! طَلَبٌ صَحِيحٌ فِي عَرَبَةِ التَّسَوُّقِ!"
                )
                delay(1000L)
                rollingToCheckout = false

                val advanced = EducationalGameEngine.advanceChallenge(session)
                session = advanced
                if (advanced.isCompleted) {
                    val (finalState, result) = EducationalGameEngine.completeSession(
                        state = advanced,
                        currentTotalStars = stars,
                        masteredLettersCount = masteredCount
                    )
                    session = finalState
                    completedResult = result
                    onClearSession()
                    if (!result.rewardEvent.alreadyClaimed) {
                        onCompleteSessionResult(result)
                        onPlaySfx(SoundEffectType.CELEBRATION)
                    }
                    showCelebration = true
                } else {
                    onSaveSession(advanced)
                }
            }
        } else {
            roboMood = MascotMood.ENCOURAGING
            feedbackMessage = when {
                wrongItemsSum > 0 -> "فِي السَّلَّةِ مُنْتَجٌ مُخْتَلِفٌ! ${ch.target.spokenHintArabic}"
                targetCount < ch.requiredCorrectCount -> "نَحْتَاجُ عَدَدَ ${ch.requiredCorrectCount}، أَضِفْ أَكْثَرَ!"
                else -> "الْعَدَدُ أَكْثَرُ مِنَ الْمَطْلُوبِ (${ch.requiredCorrectCount})، أَنْقِصْ قَلِيلًا!"
            }
            onPlaySfx(SoundEffectType.GENTLE_RETRY)
            onSpeak(feedbackMessage)
            onSaveSession(session)
        }
    }

    fun startFreshSession() {
        onStopAudio()
        onClearSession()
        val fresh = EducationalGameEngine.createSession(
            gameType = GameType.LITTLE_SUPERMARKET,
            lettersProgress = lettersProgress,
            skillProgress = skillProgress,
            recentAttempts = recentAttempts,
            recentGames = recentGames,
            challengeCount = 6
        )
        session = fresh
        selectedDepartment = SupermarketDepartment.ALL
        cartCounts = emptyMap()
        rollingToCheckout = false
        isRoundTransitioning = false
        feedbackMessage = ""
        roboMood = MascotMood.HAPPY
        showCelebration = false
        completedResult = null
        onSaveSession(fresh)
    }

    DisposableEffect(Unit) {
        onDispose {
            onStopAudio()
            if (!session.isCompleted) onSaveSession(EducationalGameEngine.pauseSession(session))
        }
    }

    LaunchedEffect(session.sessionId, session.currentChallengeIndex) {
        val ch = session.currentChallenge
        if (ch != null && !session.isCompleted) {
            cartCounts = emptyMap()
            selectedDepartment = SupermarketDepartment.ALL
            rollingToCheckout = false
            isRoundTransitioning = false
            feedbackMessage = ""
            roboMood = MascotMood.HAPPY
            onSaveSession(session)
            onSpeakSegments(
                buildList {
                    if (session.currentChallengeIndex == 0) {
                        AudioCatalog.getClip("instruction_little_supermarket")?.let { add(SpeechSegment(it.arabicScriptWithTashkeel, it.id)) }
                    }
                    add(SpeechSegment(ch.target.spokenPromptArabic))
                }
            )
        }
    }

    LaunchedEffect(selectedDepartment, session.currentChallengeIndex) {
        shelfGridState.scrollToItem(0)
    }

    val cartSlideX by animateFloatAsState(
        targetValue = if (rollingToCheckout) 32f else 0f,
        animationSpec = if (reduceMotion) tween(0) else spring(stiffness = 280f),
        label = "cart_checkout_roll"
    )

    val companion = LocalSelectedCompanion.current
    val screen = LocalConfiguration.current
    val shelfColumns = when {
        screen.screenWidthDp >= 900 -> 4
        screen.screenWidthDp >= 600 -> 3
        screen.screenWidthDp > screen.screenHeightDp -> 3
        else -> 2
    }
    val productArtSize = when {
        screen.screenWidthDp > screen.screenHeightDp && screen.screenWidthDp < 600 -> 64.dp
        screen.screenWidthDp >= 600 -> 96.dp
        else -> 88.dp
    }
    val wanted = currentChallenge?.options?.firstOrNull { it.isCorrect }
    val showWantedPicture = currentChallenge?.kind != GameChallengeKind.MARKET_FIRST_LETTER

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_supermarket_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val roundDisplay = (session.currentChallengeIndex + 1).coerceAtMost(session.challenges.size)
            HuroofiGameHUD(
                title = "السُّوبَر مَارْكِت",
                roundLabel = "$roundDisplay / ${session.challenges.size}",
                score = session.score,
                stars = stars,
                onBack = {
                    onStopAudio()
                    if (!session.isCompleted) onSaveSession(EducationalGameEngine.pauseSession(session))
                    onNavigateBack()
                },
                onPause = {
                    session = EducationalGameEngine.pauseSession(session)
                    onSaveSession(session)
                },
                backTestTag = "market_back"
            )

            // Customer / Robo Request Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(7.dp, RoundedCornerShape(22.dp), ambientColor = GoldBevelDark.copy(alpha = 0.25f)),
                shape = RoundedCornerShape(22.dp),
                color = CreamCardTop,
                border = BorderStroke(2.5.dp, GoldBevelMid)
            ) {
                Row(
                    modifier = Modifier
                        .background(Brush.verticalGradient(listOf(CreamCardTop, CreamCardBottom)))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        HuroofiMascot(companion = companion, mood = roboMood, size = 40.dp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(contentAlignment = Alignment.Center) {
                            if (showWantedPicture && wanted != null) {
                                Image(
                                    painter = painterResource(marketShelfArt(wanted.illustrationKey)),
                                    contentDescription = wanted.displayText,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(52.dp)
                                )
                            } else {
                                Image(
                                    painter = painterResource(R.drawable.mkt_crate),
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(52.dp)
                                )
                                Text(
                                    text = wanted?.targetChar ?: "",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DeepPurple
                                )
                            }
                            val need = currentChallenge?.requiredCorrectCount ?: 1
                            if (need > 1) {
                                Text(
                                    text = "×$need",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CardWhite,
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .background(FreshGreen, CircleShape)
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = currentChallenge?.promptTitleAr ?: "السُّوبَر مَارْكِت",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepBlue,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "اضْغَطْ أَوِ اسْحَبِ الْمُنْتَجَ إِلَى السَّلَّةِ",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AmberDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(SkyBlueLight)
                                .border(2.dp, SkyBlue, CircleShape)
                                .clickable {
                                    session = EducationalGameEngine.requestHint(session, fullHint = true)
                                    currentChallenge?.let { ch ->
                                        feedbackMessage = ch.target.spokenHintArabic
                                        onPlaySfx(SoundEffectType.HINT)
                                        onSpeak(ch.target.spokenHintArabic)
                                    }
                                }
                                .testTag("market_hint_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Lightbulb, contentDescription = "تَلْمِيحٌ", tint = AmberDark, modifier = Modifier.size(22.dp))
                        }

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(ButtonGoldTop)
                                .border(2.dp, CardWhite, CircleShape)
                                .clickable {
                                    currentChallenge?.let { onSpeak(it.target.spokenPromptArabic) }
                                }
                                .testTag("market_replay_speaker"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "سَمَاعُ الطَّلَبِ", tint = TextDark, modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Department Shelf Filter Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SupermarketDepartment.values().forEach { dept ->
                    val isSelected = dept == selectedDepartment
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { selectedDepartment = dept }
                            .testTag("market_dept_${dept.id}"),
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) DeepBlue else CardWhite,
                        border = BorderStroke(1.5.dp, if (isSelected) DeepBlue else SkyBlueLight)
                    ) {
                        Text(
                            text = dept.arabicName,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isSelected) CardWhite else DeepBlue,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Supermarket Shelf Products Grid (Supports BOTH Tap AND Drag-to-Cart!)
            val allOptions = currentChallenge?.options.orEmpty()
            val visibleOptions = remember(allOptions, selectedDepartment) {
                if (selectedDepartment == SupermarketDepartment.ALL) allOptions
                else allOptions.filter { it.categoryId == selectedDepartment.id }.ifEmpty { allOptions }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(shelfColumns),
                state = shelfGridState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(visibleOptions, key = { _, opt -> opt.id }) { idx, option ->
                    val countInCart = cartCounts[option.id] ?: 0
                    val isHintHighlight = session.currentChallengeHintLevel >= 2 && option.isCorrect
                    var dragOffsetY by remember(option.id) { mutableFloatStateOf(0f) }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset { IntOffset(0, dragOffsetY.roundToInt().coerceIn(-12, 54)) }
                            .pointerInput(option.id, isPaused, isRoundTransitioning) {
                                detectDragGestures(
                                    onDragEnd = {
                                        if (dragOffsetY > 42f) addItemToCart(option)
                                        dragOffsetY = 0f
                                    },
                                    onDragCancel = { dragOffsetY = 0f }
                                ) { _, dragAmount ->
                                    dragOffsetY += dragAmount.y
                                }
                            }
                            .clickable(enabled = !isPaused && !isRoundTransitioning) {
                                addItemToCart(option)
                            }
                            .testTag("market_item_$idx")
                            .padding(4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Image(
                                painter = painterResource(R.drawable.mkt_shelf),
                                contentDescription = null,
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(productArtSize + 28.dp)
                                    .alpha(0.92f)
                            )
                            Image(
                                painter = painterResource(marketShelfArt(option.illustrationKey)),
                                contentDescription = option.displayText,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(productArtSize)
                                    .padding(bottom = 8.dp)
                                    .border(
                                        width = if (isHintHighlight) 3.dp else 0.dp,
                                        color = if (isHintHighlight) ButtonGoldTop else Color.Transparent,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                            )
                            if (countInCart > 0) {
                                Text(
                                    text = "$countInCart",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CardWhite,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .background(FreshGreen, CircleShape)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = option.displayText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepBlue,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            modifier = Modifier
                                .background(CardWhite.copy(alpha = 0.88f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            if (countInCart > 0) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(CardWhite)
                                        .clickable { removeItemFromCart(option) }
                                        .testTag("market_remove_${option.id}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = "إِنْقَاصٌ", tint = CheerfulRed, modifier = Modifier.size(18.dp))
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(FreshGreen)
                                    .clickable(enabled = !isPaused && !isRoundTransitioning) { addItemToCart(option) }
                                    .testTag("market_add_${option.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "إِضَافَةٌ لِلسَّلَّةِ", tint = CardWhite, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            if (feedbackMessage.isNotEmpty() && !showCelebration) {
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CardWhite,
                    border = BorderStroke(2.dp, if (rollingToCheckout) FreshGreen else ButtonGoldTop)
                ) {
                    Text(
                        text = feedbackMessage,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepBlue,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Rolling Shopping Cart + Cashier Visual
            val cartKeys = remember(cartCounts, allOptions) {
                buildList {
                    cartCounts.forEach { (id, qty) ->
                        val opt = allOptions.firstOrNull { it.id == id }
                        val key = opt?.illustrationKey ?: opt?.displayText
                        if (key != null) repeat(qty) { add(key) }
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset { IntOffset(cartSlideX.roundToInt(), 0) },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(contentAlignment = Alignment.CenterStart) {
                    Image(
                        painter = painterResource(R.drawable.mkt_cart),
                        contentDescription = "عَرَبَةُ التَّسَوُّقِ",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(86.dp)
                    )
                    Row(
                        modifier = Modifier.padding(start = 18.dp, bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy((-8).dp)
                    ) {
                        cartKeys.take(4).forEach { key ->
                            Image(
                                painter = painterResource(marketShelfArt(key)),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
                Image(
                    painter = painterResource(R.drawable.mkt_basket),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(46.dp)
                )
                if (cartKeys.isNotEmpty()) {
                    Image(
                        painter = painterResource(R.drawable.mkt_bag),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(40.dp)
                    )
                    Text(
                        text = "${cartKeys.size}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepBlue,
                        modifier = Modifier
                            .background(CardWhite.copy(alpha = 0.9f), CircleShape)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                Image(
                    painter = painterResource(R.drawable.mkt_checkout),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Huroofi3DButton(
                text = "تَوَجَّهْ لِلْمُحَاسِبِ",
                icon = if (rollingToCheckout) Icons.Default.CheckCircle else Icons.Default.ShoppingCartCheckout,
                onClick = { submitCartOrder() },
                style = ButtonStyle3D.GREEN,
                height = 48.dp,
                enabled = cartKeys.isNotEmpty() && !isRoundTransitioning,
                modifier = Modifier.fillMaxWidth(),
                testTag = "market_checkout_button"
            )

            Spacer(modifier = Modifier.height(4.dp))
            Spacer(modifier = Modifier.navigationBarsPadding())
        }

        HuroofiPauseDialog(
            visible = session.pauseState == GamePauseState.PAUSED,
            gameTitle = "السُّوبَر مَارْكِت",
            onResume = {
                session = EducationalGameEngine.resumeSession(session)
                onSaveSession(session)
            },
            onRestart = { startFreshSession() },
            onExit = {
                onStopAudio()
                if (!session.isCompleted) onSaveSession(EducationalGameEngine.pauseSession(session))
                onNavigateBack()
            }
        )

        val finalRes = completedResult
        HuroofiCelebrationOverlay(
            visible = showCelebration && finalRes != null,
            title = "مُتَسَوِّقٌ ذَكِيٌّ!",
            subtitle = "أَحْضَرْتَ ${finalRes?.correctCount ?: 0} طَلَبَاتٍ بِمَجْمُوعِ ${finalRes?.score ?: 0} نُقْطَةً",
            earnedStars = finalRes?.earnedStars ?: 0,
            companion = companion,
            unlockedBadges = finalRes?.rewardEvent?.unlockedCosmetics?.map { it.titleArabic } ?: emptyList(),
            primaryButtonText = "تَابِعِ الْمُغَامَرَةَ",
            onPlayAgain = { startFreshSession() },
            onDismiss = {
                showCelebration = false
                onNavigateBack()
            }
        )
    }
}
