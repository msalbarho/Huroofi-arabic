package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Lightbulb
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.example.engine.MasteryCalculator
import com.example.engine.SkillType
import com.example.game.ArabicWordUtils
import com.example.game.BalloonShapeStyle
import com.example.game.EducationalGameEngine
import com.example.game.GameAttemptRecord
import com.example.game.GameChallengeKind
import com.example.game.GameCustomizationState
import com.example.game.GameDifficulty
import com.example.game.GameOption
import com.example.game.GamePauseState
import com.example.game.GameResult
import com.example.game.GameSessionState
import com.example.game.GameType
import com.example.ui.components.Huroofi3DButton
import com.example.ui.components.HuroofiCartoonIllustration
import com.example.ui.components.HuroofiCelebrationOverlay
import com.example.ui.components.HuroofiGameHUD
import com.example.ui.components.HuroofiMascot
import com.example.ui.components.HuroofiPauseDialog
import com.example.ui.components.LocalSelectedCompanion
import com.example.ui.components.MascotMood
import com.example.ui.components.ButtonStyle3D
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
import com.example.ui.theme.LocalAnimationsActive
import com.example.ui.theme.MintLight
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark
import com.example.ui.theme.VibrantPink
import com.example.ui.theme.WarmOrange
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class BalloonNodeUi(
    val index: Int,
    val option: GameOption,
    val color: Color,
    val sizeDp: Int,
    val phaseSeed: Float
)

private fun balloonPaletteKey(color: Color): String {
    val r = color.red
    val g = color.green
    val b = color.blue
    return when {
        g > r && g > b -> "green"
        b > r && b > g + 0.08f -> "blue"
        r > 0.72f && g > 0.55f && b < 0.35f -> "gold"
        r > 0.70f && g > 0.38f && b < 0.42f -> "peach"
        r > 0.35f && b > 0.45f && g < 0.45f -> "lavender"
        else -> "pink"
    }
}

private fun balloonArt(shape: BalloonShapeStyle, color: Color): Int {
    val key = balloonPaletteKey(color)
    return when (shape) {
        BalloonShapeStyle.ROUND -> when (key) {
            "green" -> R.drawable.bp_round_green
            "blue" -> R.drawable.bp_round_blue
            "gold" -> R.drawable.bp_round_gold
            "peach" -> R.drawable.bp_round_peach
            "lavender" -> R.drawable.bp_round_lavender
            else -> R.drawable.bp_round_pink
        }
        BalloonShapeStyle.STAR -> if (key == "blue" || key == "lavender") {
            R.drawable.bp_star_lavender
        } else {
            R.drawable.bp_star_pink
        }
        BalloonShapeStyle.HEART -> when (key) {
            "blue" -> R.drawable.bp_heart_blue
            "peach", "gold" -> R.drawable.bp_heart_peach
            else -> R.drawable.bp_heart_pink
        }
        BalloonShapeStyle.CLOUD -> R.drawable.bp_cloud
    }
}

private fun balloonPreviewArt(shape: BalloonShapeStyle): Int = when (shape) {
    BalloonShapeStyle.ROUND -> R.drawable.bp_round_pink
    BalloonShapeStyle.STAR -> R.drawable.bp_star_pink
    BalloonShapeStyle.HEART -> R.drawable.bp_heart_blue
    BalloonShapeStyle.CLOUD -> R.drawable.bp_cloud
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BalloonPopGameScreen(
    stars: Int,
    onNavigateBack: () -> Unit,
    onPopSound: () -> Unit,
    onRecordRoundAttempt: (
        attemptId: String,
        targetChar: String,
        skillType: SkillType,
        isCorrect: Boolean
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
        onRecordRoundAttempt(rec.attemptId, rec.targetId, rec.skillType, rec.isCorrect)
    },
    onCompleteSessionResult: (GameResult) -> Unit = { res ->
        onGameComplete(res.score, res.earnedStars, res.claimKey)
    },
    onSelectBalloonShape: (BalloonShapeStyle) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val animationsActive = LocalAnimationsActive.current
    val companion = LocalSelectedCompanion.current
    val scope = rememberCoroutineScope()
    val masteredCount = remember(lettersProgress) {
        lettersProgress.count { it.masteryPercent >= MasteryCalculator.MASTERY_THRESHOLD }
    }

    var session by remember {
        mutableStateOf(
            if (savedSession != null && savedSession.gameType == GameType.BALLOON_POP && !savedSession.isCompleted) {
                EducationalGameEngine.resumeSession(savedSession)
            } else {
                EducationalGameEngine.createSession(
                    gameType = GameType.BALLOON_POP,
                    lettersProgress = lettersProgress,
                    skillProgress = skillProgress,
                    recentAttempts = recentAttempts,
                    recentGames = recentGames,
                    challengeCount = 6
                )
            }
        )
    }

    val poppedOptionIds = remember { mutableStateListOf<String>() }
    val foundSequenceTokens = remember { mutableStateListOf<String>() }
    var feedbackBanner by remember { mutableStateOf("") }
    var mascotMood by remember { mutableStateOf(MascotMood.HAPPY) }
    var isRoundTransitioning by remember { mutableStateOf(false) }
    var showStylePicker by remember { mutableStateOf(false) }
    var showCelebration by remember { mutableStateOf(false) }
    var completedResult by remember { mutableStateOf<GameResult?>(null) }

    val balloonPalette = remember {
        listOf(CheerfulRed, FreshGreen, SkyBlue, WarmOrange, DeepPurple, VibrantPink)
    }
    val currentChallenge = session.currentChallenge
    val isPaused = session.pauseState == GamePauseState.PAUSED || showStylePicker

    val balloonNodes = remember(session.sessionId, session.currentChallengeIndex) {
        val ch = session.currentChallenge
        val rotatedPalette = balloonPalette.shuffled()
        ch?.options?.mapIndexed { idx, opt ->
            BalloonNodeUi(
                index = idx,
                option = opt,
                color = rotatedPalette[idx % rotatedPalette.size],
                sizeDp = 78 + (idx % 3) * 6,
                phaseSeed = idx * 1.15f
            )
        } ?: emptyList()
    }

    fun startFreshSession() {
        onStopAudio()
        onClearSession()
        val fresh = EducationalGameEngine.createSession(
            gameType = GameType.BALLOON_POP,
            lettersProgress = lettersProgress,
            skillProgress = skillProgress,
            recentAttempts = recentAttempts,
            recentGames = recentGames,
            challengeCount = 6
        )
        session = fresh
        poppedOptionIds.clear()
        foundSequenceTokens.clear()
        feedbackBanner = ""
        mascotMood = MascotMood.HAPPY
        isRoundTransitioning = false
        showCelebration = false
        completedResult = null
        onSaveSession(fresh)
    }

    DisposableEffect(Unit) {
        onDispose {
            onStopAudio()
            if (!session.isCompleted) {
                onSaveSession(EducationalGameEngine.pauseSession(session))
            }
        }
    }

    LaunchedEffect(session.sessionId, session.currentChallengeIndex) {
        val ch = session.currentChallenge
        if (ch != null && !session.isCompleted) {
            poppedOptionIds.clear()
            foundSequenceTokens.clear()
            feedbackBanner = ""
            mascotMood = MascotMood.HAPPY
            isRoundTransitioning = false
            onSaveSession(session)
            onSpeakSegments(
                buildList {
                    if (session.currentChallengeIndex == 0) {
                        AudioCatalog.getClip("instruction_balloon_pop")?.let { add(SpeechSegment(it.arabicScriptWithTashkeel, it.id)) }
                    }
                    add(SpeechSegment(ch.target.spokenPromptArabic))
                }
            )
        }
    }

    fun finishRoundAndAdvance() {
        isRoundTransitioning = true
        scope.launch {
            delay(850L)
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
    }

    fun onBalloonTapped(node: BalloonNodeUi) {
        val ch = currentChallenge ?: return
        if (isPaused || session.isCompleted || isRoundTransitioning) return
        if (node.option.id in poppedOptionIds) return

        val isSpellMode = ch.kind == GameChallengeKind.BALLOON_SPELL_WORD
        val isFindAllMode = ch.kind == GameChallengeKind.BALLOON_FIND_ALL

        val isCorrectTap = if (isSpellMode) {
            val expectedNext = ch.sequencePartsRightToLeft.getOrNull(foundSequenceTokens.size)
            expectedNext != null && node.option.displayText == expectedNext
        } else {
            node.option.isCorrect
        }

        if (isCorrectTap) {
            onPopSound()
            poppedOptionIds.add(node.option.id)

            if (isSpellMode) {
                foundSequenceTokens.add(node.option.displayText)
                val completedWord = foundSequenceTokens.size >= ch.sequencePartsRightToLeft.size
                if (!completedWord) {
                    mascotMood = MascotMood.ENCOURAGING
                    feedbackBanner = "مُمْتَازٌ! اخْتَرِ الْحَرْفَ التَّالِيَ!"
                    onSpeak(node.option.displayText)
                    return
                }
            } else if (isFindAllMode) {
                val poppedTargets = balloonNodes.count { it.option.isCorrect && it.option.id in poppedOptionIds }
                if (poppedTargets < ch.requiredCorrectCount) {
                    mascotMood = MascotMood.ENCOURAGING
                    val rem = ch.requiredCorrectCount - poppedTargets
                    feedbackBanner = "أَحْسَنْتَ! بَقِيَ $rem بَالُونٌ يَحْمِلُ ${ch.target.targetId}"
                    onSpeak("أَحْسَنْتَ! ابْحَثْ عَنِ الْبَالُونِ الْآخَرِ!")
                    return
                }
            }

            // Full challenge solved!
            val outcome = EducationalGameEngine.submitAnswer(
                state = session,
                isCorrect = true
            )
            session = outcome.updatedState
            outcome.attemptRecords.forEach { onRecordAttemptFull(it) }
            mascotMood = MascotMood.CELEBRATING
            feedbackBanner = "رَائِعٌ! ${ch.target.displayArabic}"
            onSpeak("أَحْسَنْتَ! ${ch.target.displayArabic}")
            finishRoundAndAdvance()
        } else {
            // Gentle error correction: do NOT pop target balloons falsely, do NOT deduct stars
            poppedOptionIds.add(node.option.id)
            val outcome = EducationalGameEngine.submitAnswer(
                state = session,
                isCorrect = false,
                confusedChar = node.option.targetChar
            )
            session = outcome.updatedState
            outcome.attemptRecords.forEach { onRecordAttemptFull(it) }
            mascotMood = MascotMood.THINKING
            feedbackBanner = "هَذَا ${node.option.displayText}، ${ch.target.spokenHintArabic}"
            onPlaySfx(SoundEffectType.GENTLE_RETRY)
            onSpeak("هَذَا ${node.option.displayText}، ${ch.target.spokenHintArabic}")
            onSaveSession(session)
        }
    }

    val floatCycle = if (animationsActive && !isPaused && !session.isCompleted) {
        val duration = when (session.difficulty) {
            GameDifficulty.BEGINNER -> 2300
            GameDifficulty.DEVELOPING -> 1650
            GameDifficulty.ADVANCED -> 1300
        }
        val inf = rememberInfiniteTransition(label = "balloon_gentle_float")
        val p by inf.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI.toFloat()),
            animationSpec = infiniteRepeatable(
                animation = tween(duration, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "balloon_phase"
        )
        p
    } else {
        0f
    }

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.bp_bg_sky),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Image(
            painter = painterResource(R.drawable.bp_cloud_decor),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 8.dp, top = 92.dp)
                .width(92.dp)
        )
        Image(
            painter = painterResource(R.drawable.bp_cloud),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 4.dp, bottom = 78.dp)
                .width(78.dp)
        )
        Image(
            painter = painterResource(R.drawable.bp_bunting),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 6.dp)
                .fillMaxWidth()
                .height(42.dp)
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
                title = "فَرْقَعَةُ الْبَالُونَاتِ",
                roundLabel = "$roundDisplay / ${session.challenges.size}",
                score = session.score,
                stars = stars,
                onBack = {
                    onStopAudio()
                    if (!session.isCompleted) {
                        onSaveSession(EducationalGameEngine.pauseSession(session))
                    }
                    onNavigateBack()
                },
                onPause = {
                    session = EducationalGameEngine.pauseSession(session)
                    onSaveSession(session)
                },
                backTestTag = "balloon_back"
            )

            // Prompt Banner with Mascot + Hint + Shape Style Picker + Replay Speaker
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .shadow(7.dp, RoundedCornerShape(22.dp), ambientColor = GoldBevelDark.copy(alpha = 0.25f)),
                shape = RoundedCornerShape(22.dp),
                color = CreamCardTop,
                border = BorderStroke(2.5.dp, GoldBevelMid)
            ) {
                Row(
                    modifier = Modifier
                        .background(Brush.verticalGradient(listOf(CreamCardTop, CreamCardBottom)))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        HuroofiMascot(
                            companion = companion,
                            mood = mascotMood,
                            size = 46.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = currentChallenge?.promptTitleAr ?: "فَرْقَعَةُ الْبَالُونَاتِ",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepBlue
                            )
                            Text(
                                text = "${currentChallenge?.kind?.arabicLabel ?: ""} • ${session.difficulty.arabicLabel}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepPurple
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
                                    val ch = session.currentChallenge
                                    if (ch != null) {
                                        feedbackBanner = ch.target.spokenHintArabic
                                        onPlaySfx(SoundEffectType.HINT)
                                        onSpeak(ch.target.spokenHintArabic)
                                    }
                                }
                                .testTag("balloon_hint_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = "تَلْمِيحٌ",
                                tint = AmberDark,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MintLight)
                                .border(2.dp, FreshGreen, CircleShape)
                                .clickable { showStylePicker = true }
                                .testTag("balloon_style_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "شَكْلُ الْبَالُونِ",
                                tint = DarkGreen,
                                modifier = Modifier.size(22.dp)
                            )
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
                                .testTag("balloon_replay_speaker"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = "إِعَادَةُ سَمَاعِ السُّؤَالِ",
                                tint = TextDark,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            // Optional RTL Spell Progress Strip when in BALLOON_SPELL_WORD mode
            if (currentChallenge?.kind == GameChallengeKind.BALLOON_SPELL_WORD) {
                Spacer(modifier = Modifier.height(6.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CreamCardTop.copy(alpha = 0.94f), RoundedCornerShape(18.dp))
                            .border(2.dp, GoldBevelMid, RoundedCornerShape(18.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        currentChallenge.sequencePartsRightToLeft.forEachIndexed { slotIdx, _ ->
                            val filled = foundSequenceTokens.getOrNull(slotIdx)
                            Surface(
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .size(44.dp),
                                shape = RoundedCornerShape(12.dp),
                                color = if (filled != null) ButtonGoldTop else CreamCardBottom,
                                border = BorderStroke(1.5.dp, GoldBevelMid)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = filled ?: "${slotIdx + 1}",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = DeepPurple
                                    )
                                }
                            }
                        }
                        if (foundSequenceTokens.size == currentChallenge.sequencePartsRightToLeft.size) {
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = ArabicWordUtils.joinRightToLeftSegments(foundSequenceTokens),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DarkGreen
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                    val driftAmplitude = when (session.difficulty) {
                        GameDifficulty.BEGINNER -> 6f
                        GameDifficulty.DEVELOPING -> 10f
                        GameDifficulty.ADVANCED -> 13f
                    }

                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.Center),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                        maxItemsInEachRow = 3
                    ) {
                        balloonNodes.forEach { node ->
                            val isPopped = node.option.id in poppedOptionIds
                            val dy = if (animationsActive && !isPaused) {
                                sin(floatCycle + node.phaseSeed) * driftAmplitude
                            } else 0f
                            val dx = if (animationsActive && !isPaused && session.difficulty != GameDifficulty.BEGINNER) {
                                cos(floatCycle + node.phaseSeed) * (driftAmplitude * 0.45f)
                            } else 0f

                            Box(
                                modifier = Modifier
                                    .width(118.dp)
                                    .height(148.dp)
                                    .offset(x = dx.dp, y = dy.dp)
                                    .clickable(enabled = !isPopped && !isPaused && !session.isCompleted) {
                                        onBalloonTapped(node)
                                    }
                                    .testTag("balloon_${node.index}"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!isPopped) {
                                    PremiumBalloon(
                                        shapeStyle = customization.selectedBalloonShape,
                                        color = node.color,
                                        label = node.option.displayText,
                                        illustrationKey = node.option.illustrationKey,
                                        sizeDp = node.sizeDp + 28
                                    )
                                } else {
                                    Image(
                                        painter = painterResource(R.drawable.bp_pop),
                                        contentDescription = null,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.size(78.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (feedbackBanner.isNotEmpty() && !showCelebration) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 8.dp),
                            shape = RoundedCornerShape(18.dp),
                            color = CardWhite.copy(alpha = 0.96f),
                            border = BorderStroke(1.5.dp, SkyBlue),
                            shadowElevation = 6.dp
                        ) {
                            Text(
                                text = feedbackBanner,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepBlue,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Spacer(modifier = Modifier.navigationBarsPadding())
        }

        BalloonShapePickerDialog(
            visible = showStylePicker,
            selected = customization.selectedBalloonShape,
            stars = stars,
            masteredCount = masteredCount,
            onSelect = { onSelectBalloonShape(it) },
            onDismiss = { showStylePicker = false }
        )

        HuroofiPauseDialog(
            visible = session.pauseState == GamePauseState.PAUSED && !showStylePicker,
            gameTitle = "فَرْقَعَةُ بَالُونَاتِ الْحُرُوفِ",
            onResume = {
                session = EducationalGameEngine.resumeSession(session)
                onSaveSession(session)
            },
            onRestart = { startFreshSession() },
            onExit = {
                onStopAudio()
                if (!session.isCompleted) {
                    onSaveSession(EducationalGameEngine.pauseSession(session))
                }
                onNavigateBack()
            }
        )

        val finalRes = completedResult
        HuroofiCelebrationOverlay(
            visible = showCelebration && finalRes != null,
            title = "قَنَّاصُ الْبَالُونَاتِ!",
            subtitle = "أَنْهَيْتَ ${finalRes?.correctCount ?: 0} جَوْلَاتٍ بِمَجْمُوعِ ${finalRes?.score ?: 0} نُقْطَةً",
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

@Composable
private fun PremiumBalloon(
    shapeStyle: BalloonShapeStyle,
    color: Color,
    label: String,
    illustrationKey: String?,
    sizeDp: Int
) {
    Box(
        modifier = Modifier.size(width = (sizeDp * 0.92f).dp, height = sizeDp.dp),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(balloonArt(shapeStyle, color)),
            contentDescription = label,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-10).dp)
                .size((sizeDp * 0.38f).dp)
                .clip(CircleShape)
                .background(CardWhite.copy(alpha = 0.92f))
                .border(1.5.dp, GoldBevelMid, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (!illustrationKey.isNullOrBlank()) {
                HuroofiCartoonIllustration(
                    key = illustrationKey,
                    contentDescription = label,
                    modifier = Modifier.size((sizeDp * 0.28f).dp),
                    preferPhoto = true
                )
            } else {
                Text(
                    text = label,
                    fontSize = if (label.length > 2) 18.sp else 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepBlue,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BalloonShapePickerDialog(
    visible: Boolean,
    selected: BalloonShapeStyle,
    stars: Int,
    masteredCount: Int,
    onSelect: (BalloonShapeStyle) -> Unit,
    onDismiss: () -> Unit
) {
    if (!visible) return
    BasicAlertDialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("cosmetic_picker_dialog"),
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
                    text = "اخْتَرْ شَكْلَ الْبَالُونِ",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepBlue
                )
                Spacer(modifier = Modifier.height(10.dp))
                BalloonShapeStyle.values().forEach { shape ->
                    val unlocked = EducationalGameEngine.isBalloonShapeUnlocked(shape, stars, masteredCount)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = unlocked) { onSelect(shape) }
                            .testTag("cosmetic_option_${shape.id}"),
                        shape = RoundedCornerShape(16.dp),
                        color = if (shape == selected) DeepPurple.copy(alpha = 0.12f) else Color(0xFFF8FAFC),
                        border = BorderStroke(
                            if (shape == selected) 2.dp else 1.dp,
                            if (shape == selected) DeepPurple else SkyBlueLight
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(balloonPreviewArt(shape)),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = shape.arabicName,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (unlocked) DeepBlue else Color(0xFF94A3B8),
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = shape.unlockRequirementLabel,
                                    fontSize = 11.sp,
                                    color = DeepPurple
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Huroofi3DButton(
                    text = "تَمَّ",
                    onClick = onDismiss,
                    style = ButtonStyle3D.GREEN,
                    height = 48.dp,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "cosmetic_done_button"
                )
            }
        }
    }
}
