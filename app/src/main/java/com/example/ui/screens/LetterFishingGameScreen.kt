package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phishing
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.displayGraphemeCount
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
import com.example.game.EducationalGameEngine
import com.example.game.FishingBoatStyle
import com.example.game.FishingFishSpecies
import com.example.game.FishingLakeTheme
import com.example.game.FishingRodStyle
import com.example.game.GameAttemptRecord
import com.example.game.GameChallengeKind
import com.example.game.GameCustomizationState
import com.example.game.GameOption
import com.example.game.GamePauseState
import com.example.game.GameResult
import com.example.game.GameSessionState
import com.example.game.GameType
import com.example.ui.components.ButtonStyle3D
import com.example.ui.components.CharacterPose
import com.example.ui.components.LocalSelectedCompanion
import com.example.ui.components.characterPoseDrawable
import com.example.ui.components.Huroofi3DButton
import com.example.ui.components.HuroofiCartoonIllustration
import com.example.ui.components.HuroofiCelebrationOverlay
import com.example.ui.components.HuroofiGameHUD
import com.example.ui.components.HuroofiPauseDialog
import com.example.ui.theme.AmberDark
import com.example.ui.theme.ButtonGoldTop
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CreamCardBottom
import com.example.ui.theme.CreamCardTop
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.GoldBevelMid
import com.example.ui.theme.LocalAnimationsActive
import com.example.ui.theme.MintLight
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun LetterFishingGameScreen(
    stars: Int,
    onNavigateBack: () -> Unit,
    onRecordRoundAttempt: (String, String, SkillType, Boolean, String?) -> Unit,
    onGameComplete: (Int, Int, String) -> Unit,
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
    onSelectFishingLake: (FishingLakeTheme) -> Unit = {},
    onSelectFishingBoat: (FishingBoatStyle) -> Unit = {},
    onSelectFishingRod: (FishingRodStyle) -> Unit = {},
    onCatchFishSpecies: (String) -> Unit = {},
    initialSessionOverride: GameSessionState? = null,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val masteredCount = remember(lettersProgress) {
        lettersProgress.count { it.masteryPercent >= MasteryCalculator.MASTERY_THRESHOLD }
    }

    var session by remember {
        mutableStateOf(
            initialSessionOverride
                ?: savedSession?.takeIf { !it.isCompleted && it.gameType == GameType.LETTER_FISHING }
                ?: EducationalGameEngine.createSession(
                    gameType = GameType.LETTER_FISHING,
                    lettersProgress = lettersProgress,
                    skillProgress = skillProgress,
                    recentAttempts = recentAttempts,
                    recentGames = recentGames,
                    challengeCount = 6,
                    environmentId = customization.selectedFishingLake.id
                )
        )
    }

    var roundResolved by remember(session.currentChallengeIndex, session.sessionId) { mutableStateOf(false) }
    var caughtFishIds by remember(session.currentChallengeIndex, session.sessionId) { mutableStateOf(emptySet<String>()) }
    var caughtRtlTokens by remember(session.currentChallengeIndex, session.sessionId) { mutableStateOf(emptyList<String>()) }
    var gentlyFledFishIds by remember(session.currentChallengeIndex, session.sessionId) { mutableStateOf(emptySet<String>()) }
    var feedbackBanner by remember { mutableStateOf<String?>(null) }

    // Lure position in normalized pond coordinates [0..1]
    var lureX by remember { mutableFloatStateOf(0.50f) }
    var lureY by remember { mutableFloatStateOf(0.42f) }

    // Horizontal swim phase [0..1] for non-overlapping horizontal lanes
    var swimClockSec by remember { mutableFloatStateOf(0f) }

    var showCustomizeDialog by remember { mutableStateOf(false) }
    var completionResult by remember { mutableStateOf<GameResult?>(null) }

    val activeChallenge = session.currentChallenge
    val animationsActive = LocalAnimationsActive.current

    // Gentle continuous swim loop — paused cleanly when game paused or reduced motion enabled
    LaunchedEffect(session.pauseState, animationsActive, session.currentChallengeIndex) {
        if (session.pauseState == GamePauseState.RUNNING && animationsActive) {
            var lastNanos = 0L
            while (true) {
                withFrameNanos { frameNanos ->
                    if (lastNanos != 0L) {
                        val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                        swimClockSec += dt
                    }
                    lastNanos = frameNanos
                }
            }
        }
    }

    LaunchedEffect(session.currentChallengeIndex, session.sessionId) {
        if (activeChallenge != null && session.pauseState == GamePauseState.RUNNING) {
            feedbackBanner = null
            onSpeakSegments(
                buildList {
                    if (session.currentChallengeIndex == 0) {
                        AudioCatalog.getClip("instruction_letter_fishing")?.let { add(SpeechSegment(it.arabicScriptWithTashkeel, it.id)) }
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

    fun fishLaneNorm(index: Int, total: Int, speedMul: Float): Pair<Float, Float> {
        val yNorm = if (total <= 1) 0.52f else 0.25f + index * (0.60f / (total - 1))
        val facingRight = index % 2 == 0
        val laneSpeed = (0.09f + (index % 3) * 0.025f) * speedMul
        val offset = ((swimClockSec * laneSpeed + index * 0.23f) % 1f)
        val xNorm = if (facingRight) {
            0.12f + offset * 0.76f
        } else {
            0.88f - offset * 0.76f
        }
        return xNorm to yNorm
    }

    fun handleCatchAttempt(opt: GameOption, fishCenterNorm: Offset) {
        if (roundResolved || session.pauseState != GamePauseState.RUNNING) return
        val ch = activeChallenge ?: return
        if (opt.id in caughtFishIds || opt.id in gentlyFledFishIds) return

        // Snap rod lure smoothly to the tapped/caught fish
        lureX = fishCenterNorm.x
        lureY = fishCenterNorm.y
        onPlaySfx(SoundEffectType.WATER_SPLASH)

        if (ch.kind == GameChallengeKind.FISHING_SPELL_WORD_RTL) {
            val expectedToken = ch.sequencePartsRightToLeft.getOrNull(caughtRtlTokens.size)
            val cleanPicked = ArabicWordUtils.displayCarriageToken(opt.displayText)
            val cleanExpected = expectedToken?.let { ArabicWordUtils.displayCarriageToken(it) }
            if (cleanExpected != null && cleanPicked == cleanExpected) {
                caughtFishIds = caughtFishIds + opt.id
                caughtRtlTokens = caughtRtlTokens + opt.displayText
                onCatchFishSpecies(FishingFishSpecies.fromId(opt.animalId).id)
                onPlaySfx(SoundEffectType.CORRECT)

                if (caughtRtlTokens.size >= ch.sequencePartsRightToLeft.size) {
                    val outcome = EducationalGameEngine.submitAnswer(session, true)
                    session = outcome.updatedState
                    emitOutcome(outcome.attemptRecords)
                    roundResolved = true
                    feedbackBanner = AudioCatalog.getClip("instruction_catch_the_letter")?.arabicScriptWithTashkeel ?: "صَيْدٌ رَائِعٌ!"
                    onSpeak(feedbackBanner ?: "")
                    scope.launch {
                        delay(950L)
                        val next = EducationalGameEngine.advanceChallenge(session)
                        if (next.isCompleted) {
                            val (doneState, res) = EducationalGameEngine.completeSession(next, stars, masteredCount)
                            session = doneState
                            completionResult = res
                            if (onCompleteSessionResult != null) onCompleteSessionResult(res)
                            else onGameComplete(res.score, res.earnedStars, res.claimKey)
                        } else {
                            session = next
                            onSaveSession(next)
                        }
                    }
                }
            } else {
                gentlyFledFishIds = gentlyFledFishIds + opt.id
                onPlaySfx(SoundEffectType.GENTLE_RETRY)
                val outcome = EducationalGameEngine.submitAnswer(session, false, confusedChar = opt.targetChar)
                session = outcome.updatedState
                emitOutcome(outcome.attemptRecords)
                feedbackBanner = ch.target.spokenHintArabic
                onSpeak(feedbackBanner ?: "")
            }
            return
        }

        if (opt.isCorrect) {
            caughtFishIds = caughtFishIds + opt.id
            onCatchFishSpecies(FishingFishSpecies.fromId(opt.animalId).id)
            onPlaySfx(SoundEffectType.STAR_EARNED)
            val outcome = EducationalGameEngine.submitAnswer(session, true)
            session = outcome.updatedState
            emitOutcome(outcome.attemptRecords)
            roundResolved = true
            feedbackBanner = AudioCatalog.getClip("instruction_catch_the_letter")?.arabicScriptWithTashkeel ?: "صَيْدٌ رَائِعٌ!"
            onSpeak(feedbackBanner ?: "")

            scope.launch {
                delay(950L)
                val next = EducationalGameEngine.advanceChallenge(session)
                if (next.isCompleted) {
                    val (doneState, res) = EducationalGameEngine.completeSession(next, stars, masteredCount)
                    session = doneState
                    completionResult = res
                    if (onCompleteSessionResult != null) onCompleteSessionResult(res)
                    else onGameComplete(res.score, res.earnedStars, res.claimKey)
                } else {
                    session = next
                    onSaveSession(next)
                }
            }
        } else {
            // Wrong fish gently swims away — zero penalty, zero star loss!
            gentlyFledFishIds = gentlyFledFishIds + opt.id
            onPlaySfx(SoundEffectType.GENTLE_RETRY)
            val outcome = EducationalGameEngine.submitAnswer(session, false, confusedChar = opt.targetChar)
            session = outcome.updatedState
            emitOutcome(outcome.attemptRecords)
            feedbackBanner = ch.target.spokenHintArabic
            onSpeak(feedbackBanner ?: "")
        }
    }

    val companion = LocalSelectedCompanion.current
    val screen = LocalConfiguration.current
    val fishWidth = when {
        screen.screenWidthDp >= 840 -> 136.dp
        screen.screenWidthDp >= 600 -> 120.dp
        screen.screenWidthDp > screen.screenHeightDp -> 92.dp
        else -> 112.dp
    }
    val fishHeight = fishWidth * 0.62f

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_letter_fishing_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HuroofiGameHUD(
                title = "صَيْدُ الْأَسْمَاكِ",
                roundLabel = "صَيْدٌ ${(session.currentChallengeIndex + 1).coerceAtMost(session.challenges.size)} / ${session.challenges.size}",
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
                backTestTag = "letter_fishing_back",
                pauseTestTag = "letter_fishing_pause"
            )

            // Action bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MintLight,
                    border = BorderStroke(1.5.dp, FreshGreen),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showCustomizeDialog = true }
                        .testTag("letter_fishing_customize_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.Phishing, contentDescription = null, tint = DarkGreen, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "الْقَارِبُ وَالأَسْمَاكُ (${customization.caughtFishSpeciesIds.size}/5)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkGreen
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ButtonGoldTop,
                    modifier = Modifier
                        .clickable {
                            session = EducationalGameEngine.requestHint(session)
                            onPlaySfx(SoundEffectType.HINT)
                            val hintText = activeChallenge?.target?.spokenHintArabic ?: ""
                            feedbackBanner = hintText
                            onSpeak(hintText)
                        }
                        .testTag("letter_fishing_hint")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Lightbulb, contentDescription = "تَلْمِيحٌ", tint = TextDark, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("تَلْمِيحٌ", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = TextDark)
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = SkyBlueLight,
                    border = BorderStroke(1.5.dp, SkyBlue),
                    modifier = Modifier
                        .size(48.dp)
                        .clickable { activeChallenge?.let { onSpeak(it.target.spokenPromptArabic) } }
                        .testTag("letter_fishing_speak")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.VolumeUp, contentDescription = "سَمَاعٌ", tint = DeepBlue, modifier = Modifier.size(22.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (activeChallenge != null) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = CreamCardTop,
                    shadowElevation = 7.dp,
                    border = BorderStroke(2.5.dp, GoldBevelMid),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .background(Brush.verticalGradient(listOf(CreamCardTop, CreamCardBottom)))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (activeChallenge.kind == GameChallengeKind.FISHING_PICTURE_START_LETTER) {
                            HuroofiCartoonIllustration(
                                key = activeChallenge.target.illustrationKey ?: "",
                                contentDescription = activeChallenge.target.displayArabic,
                                modifier = Modifier.size(48.dp),
                                preferPhoto = false
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activeChallenge.promptTitleAr,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepBlue
                            )
                            Text(
                                text = feedbackBanner ?: activeChallenge.target.spokenPromptArabic,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextDark
                            )
                            if (activeChallenge.kind == GameChallengeKind.FISHING_SPELL_WORD_RTL) {
                                Spacer(modifier = Modifier.height(6.dp))
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        for (i in activeChallenge.sequencePartsRightToLeft.indices) {
                                            val token = caughtRtlTokens.getOrNull(i)
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (token != null) MintLight else SkyBlueLight,
                                                border = BorderStroke(1.5.dp, if (token != null) FreshGreen else SkyBlue)
                                            ) {
                                                Text(
                                                    text = token ?: "؟",
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = DeepBlue,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(activeChallenge.challengeId) {
                            detectDragGestures { change, _ ->
                                change.consume()
                                val nx = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0.08f, 0.92f)
                                val ny = (change.position.y / size.height.coerceAtLeast(1)).coerceIn(0.18f, 0.90f)
                                lureX = nx
                                lureY = ny
                                // Check proximity to any fish in pond
                                activeChallenge.options.forEachIndexed { idx, opt ->
                                    val (fx, fy) = fishLaneNorm(idx, activeChallenge.options.size, activeChallenge.difficulty.speedMultiplier)
                                    if (hypot((nx - fx).toDouble(), (ny - fy).toDouble()) < 0.11) {
                                        handleCatchAttempt(opt, Offset(fx, fy))
                                    }
                                }
                            }
                        }
                        .testTag("letter_fishing_pond")
                ) {
                    val pondW = maxWidth
                    val pondH = maxHeight
                    val density = LocalDensity.current

                    Image(
                        painter = painterResource(R.drawable.lf_lily),
                        contentDescription = null,
                        modifier = Modifier.align(Alignment.TopStart).padding(8.dp).size(72.dp)
                    )
                    Image(
                        painter = painterResource(R.drawable.lf_plant),
                        contentDescription = null,
                        modifier = Modifier.align(Alignment.CenterEnd).padding(end = 4.dp).size(78.dp)
                    )
                    Image(
                        painter = painterResource(R.drawable.lf_boat),
                        contentDescription = "الْقَارِبُ",
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 4.dp)
                            .size(width = if (screen.screenWidthDp >= 600) 150.dp else 124.dp, height = 78.dp)
                    )
                    Image(
                        painter = painterResource(R.drawable.lf_rod),
                        contentDescription = "الصَّنَّارَةُ",
                        modifier = Modifier.align(Alignment.TopStart).padding(start = 8.dp, top = 36.dp).size(86.dp)
                    )
                    Image(
                        painter = painterResource(
                            characterPoseDrawable(
                                companion,
                                if (roundResolved) CharacterPose.SUCCESS else CharacterPose.HELPING
                            )
                        ),
                        contentDescription = companion.arabicName,
                        modifier = Modifier.align(Alignment.BottomStart).padding(6.dp).size(64.dp)
                    )
                    Image(
                        painter = painterResource(R.drawable.lf_bucket),
                        contentDescription = "سَلَّةُ الصَّيْدِ",
                        modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp).size(72.dp).testTag("fishing_bucket")
                    )

                    activeChallenge.options.forEachIndexed { idx, opt ->
                        val (laneX, laneY) = fishLaneNorm(idx, activeChallenge.options.size, activeChallenge.difficulty.speedMultiplier)
                        val isCaught = opt.id in caughtFishIds
                        val isFled = opt.id in gentlyFledFishIds
                        val species = FishingFishSpecies.fromId(opt.animalId)
                        val facingRight = idx % 2 == 0
                        val hintHighlight = session.currentChallengeHintLevel > 0 && opt.isCorrect
                        val xNorm = if (isCaught) 0.78f else laneX
                        val yNorm = if (isCaught) 0.78f else laneY
                        val shownW = if (isCaught) 52.dp else fishWidth
                        val shownH = if (isCaught) 34.dp else fishHeight
                        val fishPxX = with(density) { (pondW * xNorm - shownW / 2).toPx() }.roundToInt()
                        val fishPxY = with(density) { (pondH * yNorm - shownH / 2).toPx() }.roundToInt()

                        Box(
                            modifier = Modifier
                                .offset { IntOffset(fishPxX, fishPxY) }
                                .size(width = shownW, height = shownH)
                                .alpha(if (isFled) 0.28f else 1f)
                                .border(
                                    width = if (hintHighlight && !isCaught) 3.dp else 0.dp,
                                    color = if (hintHighlight) ButtonGoldTop else Color.Transparent,
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .clickable(enabled = !isCaught && !isFled && !roundResolved) {
                                    handleCatchAttempt(opt, Offset(laneX, laneY))
                                }
                                .testTag("fishing_fish_$idx"),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(fishingArt(species)),
                                contentDescription = species.arabicName,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer { scaleX = if (facingRight) -1f else 1f },
                                contentScale = ContentScale.Fit
                            )
                            if (!isCaught) {
                                Text(
                                    text = opt.displayText,
                                    fontSize = if (displayGraphemeCount(opt.displayText) <= 2) 22.sp else 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF1E3A5F),
                                    textAlign = TextAlign.Center,
                                    style = TextStyle(shadow = androidx.compose.ui.graphics.Shadow(Color.White, blurRadius = 8f))
                                )
                            }
                        }
                    }

                    val bobberX = with(density) { (pondW * lureX - 18.dp).toPx() }.roundToInt()
                    val bobberY = with(density) { (pondH * lureY - 18.dp).toPx() }.roundToInt()
                    Image(
                        painter = painterResource(R.drawable.lf_bobber),
                        contentDescription = "الطُّعْمُ",
                        modifier = Modifier.offset { IntOffset(bobberX, bobberY) }.size(36.dp)
                    )

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val start = Offset(size.width * 0.20f, size.height * 0.16f)
                        val end = Offset(size.width * lureX, size.height * lureY)
                        val line = Path().apply {
                            moveTo(start.x, start.y)
                            quadraticTo((start.x + end.x) * 0.5f, (start.y + end.y) * 0.35f, end.x, end.y)
                        }
                        drawPath(
                            path = line,
                            color = Color.White.copy(alpha = 0.85f),
                            style = Stroke(width = 3f, cap = StrokeCap.Round)
                        )
                    }
                }
                }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        if (showCustomizeDialog) {
            LetterFishingCustomizeDialog(
                stars = stars,
                masteredLettersCount = masteredCount,
                customization = customization,
                onSelectLake = onSelectFishingLake,
                onSelectBoat = onSelectFishingBoat,
                onSelectRod = onSelectFishingRod,
                onDismiss = { showCustomizeDialog = false }
            )
        }

        HuroofiPauseDialog(
            visible = session.pauseState == GamePauseState.PAUSED && completionResult == null,
            gameTitle = "صَيْدُ الْأَسْمَاكِ",
            onResume = {
                session = EducationalGameEngine.resumeSession(session)
                onSaveSession(session)
            },
            onRestart = {
                onClearSession()
                completionResult = null
                session = EducationalGameEngine.createSession(
                    gameType = GameType.LETTER_FISHING,
                    lettersProgress = lettersProgress,
                    skillProgress = skillProgress,
                    recentAttempts = recentAttempts,
                    recentGames = recentGames,
                    challengeCount = 6,
                    environmentId = customization.selectedFishingLake.id
                )
            },
            onExit = {
                if (!session.isCompleted) onSaveSession(session)
                onNavigateBack()
            }
        )

        HuroofiCelebrationOverlay(
            visible = completionResult != null,
            title = "صَيَّادُ الْحُرُوفِ الْمَاهِرُ!",
            subtitle = "اصْطَدْتَ الْأَسْمَاكَ الصَّحِيحَةَ وَجَمَعْتَ أَنْوَاعًا جَدِيدَةً!",
            earnedStars = completionResult?.earnedStars ?: 0,
            companion = companion,
            unlockedBadges = completionResult?.rewardEvent?.unlockedCosmetics?.map { it.titleArabic } ?: emptyList(),
            onPlayAgain = {
                onClearSession()
                completionResult = null
                session = EducationalGameEngine.createSession(
                    gameType = GameType.LETTER_FISHING,
                    lettersProgress = lettersProgress,
                    skillProgress = skillProgress,
                    recentAttempts = recentAttempts,
                    recentGames = recentGames,
                    challengeCount = 6,
                    environmentId = customization.selectedFishingLake.id
                )
            },
            onDismiss = {
                onClearSession()
                completionResult = null
                onNavigateBack()
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LetterFishingCustomizeDialog(
    stars: Int,
    masteredLettersCount: Int,
    customization: GameCustomizationState,
    onSelectLake: (FishingLakeTheme) -> Unit,
    onSelectBoat: (FishingBoatStyle) -> Unit,
    onSelectRod: (FishingRodStyle) -> Unit,
    onDismiss: () -> Unit
) {
    BasicAlertDialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = CardWhite,
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("letter_fishing_customize_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("الْقَارِبُ وَالْبُحَيْرَةُ وَأَلْبُومُ الْأَسْمَاكِ", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = DeepBlue, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(10.dp))

                Text("الْبُحَيْرَةُ:", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = DeepPurple, modifier = Modifier.align(Alignment.Start))
                FishingLakeTheme.values().forEach { lake ->
                    val unlocked = EducationalGameEngine.isFishingLakeUnlocked(lake, stars, masteredLettersCount)
                    val selected = customization.selectedFishingLake == lake
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) MintLight else CardWhite,
                        border = BorderStroke(1.5.dp, if (selected) FreshGreen else SkyBlueLight),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clickable(enabled = unlocked) { onSelectLake(lake) }
                            .testTag("fishing_lake_${lake.id}")
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(lake.arabicName, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = DeepBlue)
                                Text(lake.unlockRequirementLabel, fontSize = 10.sp, color = TextDark.copy(alpha = 0.72f))
                            }
                            if (!unlocked) Icon(Icons.Default.Lock, contentDescription = "مُقْفَلٌ", tint = Color.Gray, modifier = Modifier.size(18.dp))
                            else if (selected) Icon(Icons.Default.CheckCircle, contentDescription = "مُخْتَارٌ", tint = FreshGreen, modifier = Modifier.size(20.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text("الْقَارِبُ:", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = DeepPurple, modifier = Modifier.align(Alignment.Start))
                FishingBoatStyle.values().forEach { boat ->
                    val unlocked = EducationalGameEngine.isFishingBoatUnlocked(boat, stars, masteredLettersCount)
                    val selected = customization.selectedFishingBoat == boat
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) MintLight else CardWhite,
                        border = BorderStroke(1.5.dp, if (selected) FreshGreen else SkyBlueLight),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clickable(enabled = unlocked) { onSelectBoat(boat) }
                            .testTag("fishing_boat_${boat.id}")
                    ) {
                        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(R.drawable.lf_boat),
                                contentDescription = boat.arabicName,
                                modifier = Modifier.size(48.dp, 32.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(boat.arabicName, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = DeepBlue)
                                Text(boat.unlockRequirementLabel, fontSize = 10.sp, color = TextDark.copy(alpha = 0.72f))
                            }
                            if (!unlocked) Icon(Icons.Default.Lock, contentDescription = "مُقْفَلٌ", tint = Color.Gray, modifier = Modifier.size(18.dp))
                            else if (selected) Icon(Icons.Default.CheckCircle, contentDescription = "مُخْتَارٌ", tint = FreshGreen, modifier = Modifier.size(20.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text("الصَّنَّارَةُ:", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = DeepPurple, modifier = Modifier.align(Alignment.Start))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FishingRodStyle.values().forEach { rod ->
                        val unlocked = EducationalGameEngine.isFishingRodUnlocked(rod, stars)
                        val selected = customization.selectedFishingRod == rod
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MintLight else CardWhite,
                            border = BorderStroke(1.5.dp, if (selected) FreshGreen else SkyBlueLight),
                            modifier = Modifier
                                .weight(1f)
                                .clickable(enabled = unlocked) { onSelectRod(rod) }
                                .testTag("fishing_rod_${rod.id}")
                        ) {
                            Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(rod.arabicName, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = DeepBlue, textAlign = TextAlign.Center)
                                if (!unlocked) Text("${rod.requiredStars} ⭐", fontSize = 9.sp, color = Color.Gray)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text("أَلْبُومُ الْأَسْمَاكِ (${customization.caughtFishSpeciesIds.size}/5):", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = DeepPurple, modifier = Modifier.align(Alignment.Start))
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FishingFishSpecies.values().forEach { species ->
                        val caught = species.id in customization.caughtFishSpeciesIds
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (caught) MintLight else Color(0xFFF1F5F9),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Image(
                                    painter = painterResource(fishingArt(species)),
                                    contentDescription = species.arabicName,
                                    modifier = Modifier
                                        .size(40.dp, 26.dp)
                                        .alpha(if (caught) 1f else 0.3f)
                                )
                                Text(species.arabicName, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = DeepBlue, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Huroofi3DButton(
                    text = "إِغْلَاقٌ",
                    onClick = onDismiss,
                    style = ButtonStyle3D.GREEN,
                    height = 48.dp,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "fishing_customize_close"
                )
            }
        }
    }
}

private fun fishingArt(species: FishingFishSpecies): Int = when (species) {
    FishingFishSpecies.SUNFISH -> R.drawable.lf_sunfish
    FishingFishSpecies.CORAL_FIN -> R.drawable.lf_coral
    FishingFishSpecies.AZURE_SWIMMER -> R.drawable.lf_azure
    FishingFishSpecies.EMERALD_KOI -> R.drawable.lf_koi
    FishingFishSpecies.GOLDEN_STARFISH_FIN -> R.drawable.lf_golden
}
