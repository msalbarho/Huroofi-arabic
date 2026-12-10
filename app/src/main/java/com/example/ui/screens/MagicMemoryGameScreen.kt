package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.example.game.EducationalGameEngine
import com.example.game.GameAttemptRecord
import com.example.game.GameCustomizationState
import com.example.game.GameOption
import com.example.game.GamePauseState
import com.example.game.GameResult
import com.example.game.GameSessionState
import com.example.game.GameType
import com.example.game.MemoryCardBackStyle
import com.example.game.MemoryTheme
import com.example.game.MemoryTreasure
import com.example.ui.components.ButtonStyle3D
import com.example.ui.components.CharacterPose
import com.example.ui.components.Huroofi3DButton
import com.example.ui.components.HuroofiCartoonIllustration
import com.example.ui.components.HuroofiCelebrationOverlay
import com.example.ui.components.HuroofiGameHUD
import com.example.ui.components.HuroofiPauseDialog
import com.example.ui.components.LocalSelectedCompanion
import com.example.ui.components.characterPoseDrawable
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
import com.example.ui.theme.LocalReduceMotion
import com.example.ui.theme.MintLight
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun MagicMemoryGameScreen(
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
    onSelectMemoryTheme: (MemoryTheme) -> Unit = {},
    onSelectMemoryCardBack: (MemoryCardBackStyle) -> Unit = {},
    onCollectMemoryTreasure: (String) -> Unit = {},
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
                ?: savedSession?.takeIf { !it.isCompleted && it.gameType == GameType.MAGIC_MEMORY }
                ?: EducationalGameEngine.createSession(
                    gameType = GameType.MAGIC_MEMORY,
                    lettersProgress = lettersProgress,
                    skillProgress = skillProgress,
                    recentAttempts = recentAttempts,
                    recentGames = recentGames,
                    challengeCount = 5,
                    environmentId = customization.selectedMemoryTheme.id
                )
        )
    }

    // Spatial memory state — strictly isolated from LearningEngine linguistic error recording!
    var flippedIndices by remember(session.currentChallengeIndex, session.sessionId) { mutableStateOf(emptyList<Int>()) }
    var matchedPairKeys by remember(session.currentChallengeIndex, session.sessionId) { mutableStateOf(emptySet<String>()) }
    var spatialMisses by remember(session.currentChallengeIndex, session.sessionId) { mutableIntStateOf(0) }
    var isComparingPair by remember(session.currentChallengeIndex, session.sessionId) { mutableStateOf(false) }

    // Independent Language Verification phase after spatial matching succeeds
    var awaitingLanguageVerification by remember(session.currentChallengeIndex, session.sessionId) { mutableStateOf(false) }
    var roundResolved by remember(session.currentChallengeIndex, session.sessionId) { mutableStateOf(false) }
    var feedbackBanner by remember { mutableStateOf<String?>(null) }

    var showCustomizeDialog by remember { mutableStateOf(false) }
    var completionResult by remember { mutableStateOf<GameResult?>(null) }

    val companion = LocalSelectedCompanion.current
    val screen = LocalConfiguration.current
    val activeChallenge = session.currentChallenge
    val reduceMotion = LocalReduceMotion.current

    LaunchedEffect(session.currentChallengeIndex, session.sessionId) {
        if (activeChallenge != null && session.pauseState == GamePauseState.RUNNING) {
            feedbackBanner = null
            onSpeakSegments(
                buildList {
                    if (session.currentChallengeIndex == 0) {
                        AudioCatalog.getClip("instruction_magic_memory")?.let { add(SpeechSegment(it.arabicScriptWithTashkeel, it.id)) }
                    }
                    add(SpeechSegment(activeChallenge.promptAudioText))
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

    fun speakCardSound(card: GameOption) {
        val spoken = card.subText?.takeIf { it.isNotBlank() }
            ?: card.targetChar?.let { AudioCatalog.getLetterBundle(it)?.nameClipId }?.let {
                AudioCatalog.getClip(it)?.arabicScriptWithTashkeel
            }
            ?: card.displayText
        if (spoken.isNotBlank()) onSpeak(spoken)
    }

    fun handleCardTap(index: Int) {
        if (isComparingPair || awaitingLanguageVerification || roundResolved || session.pauseState != GamePauseState.RUNNING) return
        val ch = activeChallenge ?: return
        val card = ch.options.getOrNull(index) ?: return
        val pk = card.pairKey ?: card.id
        if (pk in matchedPairKeys || index in flippedIndices) return

        onPlaySfx(SoundEffectType.CARD_FLIP)
        speakCardSound(card)

        val updatedFlipped = flippedIndices + index
        flippedIndices = updatedFlipped

        if (updatedFlipped.size == 2) {
            isComparingPair = true
            val first = ch.options[updatedFlipped[0]]
            val second = ch.options[updatedFlipped[1]]
            val isMatch = (first.pairKey != null && first.pairKey == second.pairKey)

            scope.launch {
                if (isMatch) {
                    delay(340L)
                    onPlaySfx(SoundEffectType.CORRECT)
                    matchedPairKeys = matchedPairKeys + (first.pairKey ?: first.id)
                    flippedIndices = emptyList()
                    isComparingPair = false

                    val allMatched = matchedPairKeys.size >= ch.requiredCorrectCount
                    if (allMatched) {
                        if (ch.verificationOptions.isNotEmpty()) {
                            awaitingLanguageVerification = true
                            feedbackBanner = "رَائِعٌ! طَابَقْتَ جَمِيعَ الْبِطَاقَاتِ! اخْتَرِ الْآنَ حَرْفَ ${ch.target.displayArabic} لِفَتْحِ الْكَنْزِ!"
                            onSpeak(feedbackBanner ?: "")
                        } else {
                            val outcome = EducationalGameEngine.submitAnswer(session, true)
                            session = outcome.updatedState
                            emitOutcome(outcome.attemptRecords)
                            roundResolved = true
                            ch.target.illustrationKey?.let { onCollectMemoryTreasure(it) }
                        }
                    }
                } else {
                    // Spatial miss: increment local counter ONLY; NEVER pollute LearningEngine mastery!
                    spatialMisses += 1
                    delay(650L)
                    flippedIndices = emptyList()
                    isComparingPair = false
                }
            }
        }
    }

    fun handleVerificationOptionTap(opt: GameOption) {
        val ch = activeChallenge ?: return
        if (!awaitingLanguageVerification || roundResolved || session.pauseState != GamePauseState.RUNNING) return

        if (opt.isCorrect) {
            onPlaySfx(SoundEffectType.STAR_EARNED)
            val outcome = EducationalGameEngine.submitAnswer(session, true)
            session = outcome.updatedState
            emitOutcome(outcome.attemptRecords)
            roundResolved = true
            ch.target.illustrationKey?.let { onCollectMemoryTreasure(it) }
            feedbackBanner = AudioCatalog.getClip("instruction_match_the_cards")?.arabicScriptWithTashkeel ?: "أَحْسَنْتَ!"
            onSpeak(feedbackBanner ?: "")

            scope.launch {
                delay(900L)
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
        } else {
            // ONLY linguistic verification mistakes record language mastery attempts!
            onPlaySfx(SoundEffectType.GENTLE_RETRY)
            val outcome = EducationalGameEngine.submitAnswer(session, false, confusedChar = opt.targetChar)
            session = outcome.updatedState
            emitOutcome(outcome.attemptRecords)
            feedbackBanner = "حَاوِلْ مَرَّةً أُخْرَى! اخْتَرْ ${ch.target.displayArabic}"
            onSpeak(feedbackBanner ?: "")
        }
    }

    val cardBackStyle = customization.selectedMemoryCardBack

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_magic_memory_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HuroofiGameHUD(
                title = "الذَّاكِرَةُ السِّحْرِيَّةُ",
                roundLabel = "جَوْلَةٌ ${(session.currentChallengeIndex + 1).coerceAtMost(session.challenges.size)} / ${session.challenges.size}",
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
                backTestTag = "magic_memory_back",
                pauseTestTag = "magic_memory_pause"
            )

            // Action bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CardWhite.copy(alpha = 0.94f),
                    border = BorderStroke(1.5.dp, ButtonGoldTop),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showCustomizeDialog = true }
                        .testTag("magic_memory_customize_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.Style, contentDescription = null, tint = DeepPurple, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "الْبِطَاقَاتُ وَالْكُنُوزُ (${customization.collectedMemoryTreasureIds.size}/4)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepBlue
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
                            val ch = activeChallenge
                            if (ch != null) {
                                val nextMissingPair = ch.options.firstOrNull {
                                    (it.pairKey ?: it.id) !in matchedPairKeys
                                }?.pairKey
                                val indices = ch.options.mapIndexedNotNull { i, opt ->
                                    if (opt.pairKey == nextMissingPair) i else null
                                }.take(2)
                                if (indices.size == 2 && !awaitingLanguageVerification) {
                                    flippedIndices = indices
                                    scope.launch {
                                        delay(900L)
                                        if (!awaitingLanguageVerification) flippedIndices = emptyList()
                                    }
                                }
                                onSpeak(ch.target.spokenHintArabic)
                            }
                        }
                        .testTag("magic_memory_hint")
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
                    color = CardWhite,
                    border = BorderStroke(1.5.dp, SkyBlue),
                    modifier = Modifier
                        .size(48.dp)
                        .clickable { activeChallenge?.let { onSpeak(it.promptAudioText) } }
                        .testTag("magic_memory_speak")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.VolumeUp, contentDescription = "سَمَاعٌ", tint = DeepBlue, modifier = Modifier.size(22.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (activeChallenge != null) {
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
                            text = activeChallenge.promptTitleAr,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepBlue,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "الأَزْوَاجُ: ${matchedPairKeys.size} / ${activeChallenge.requiredCorrectCount}  •  أَخْطَاءُ الْأَمَاكِنِ ($spatialMisses) لَا تُنْقِصُ النُّجُومَ",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DeepPurple,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(
                            if (roundResolved || awaitingLanguageVerification) R.drawable.mm_chest_open else R.drawable.mm_chest_closed
                        ),
                        contentDescription = "صُنْدُوقُ الْكَنْزِ",
                        modifier = Modifier.size(46.dp)
                    )
                    MemoryTreasure.values().forEach { treasure ->
                        val collected = treasure.id in customization.collectedMemoryTreasureIds
                        Image(
                            painter = painterResource(memoryTreasureArt(treasure)),
                            contentDescription = treasure.arabicName,
                            modifier = Modifier
                                .size(36.dp)
                                .alpha(if (collected) 1f else 0.35f)
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Image(
                        painter = painterResource(
                            characterPoseDrawable(
                                companion,
                                if (roundResolved) CharacterPose.SUCCESS else CharacterPose.HELPING
                            )
                        ),
                        contentDescription = companion.arabicName,
                        modifier = Modifier.size(48.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Independent Language Verification Micro-Check Card (shown after all pairs matched)
                if (awaitingLanguageVerification) {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = CreamCardTop,
                        shadowElevation = 8.dp,
                        border = BorderStroke(3.dp, GoldBevelMid),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("memory_verification_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .background(Brush.verticalGradient(listOf(CreamCardTop, CreamCardBottom)))
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = AmberDark, modifier = Modifier.size(34.dp))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "تَحَقُّقُ اللُّغَةِ لِفَتْحِ الْكَنْزِ!",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepPurple
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "اخْتَرْ حَرْفَ: ${activeChallenge.target.displayArabic}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepBlue
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                activeChallenge.verificationOptions.forEachIndexed { vIdx, opt ->
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = if (roundResolved) MintLight else CreamCardTop,
                                        shadowElevation = 5.dp,
                                        border = BorderStroke(2.5.dp, if (roundResolved) FreshGreen else GoldBevelMid),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(78.dp)
                                            .clickable(enabled = !roundResolved) {
                                                handleVerificationOptionTap(opt)
                                            }
                                            .testTag("memory_verify_opt_$vIdx")
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .then(
                                                    if (!roundResolved) {
                                                        Modifier.background(Brush.verticalGradient(listOf(CreamCardTop, CreamCardBottom)))
                                                    } else Modifier
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = opt.displayText,
                                                fontSize = 30.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = DeepBlue
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    val columns = when {
                        activeChallenge.options.size <= 4 -> 2
                        activeChallenge.options.size <= 6 -> 3
                        else -> 4
                    }
                    val wide = screen.screenWidthDp >= 600
                    val tablet = screen.screenWidthDp >= 840
                    val landscape = screen.screenWidthDp > screen.screenHeightDp
                    val cardHeight = when (columns) {
                        2 -> if (tablet) 188.dp else if (wide) 160.dp else if (landscape) 112.dp else 136.dp
                        3 -> if (tablet) 150.dp else if (landscape) 96.dp else 118.dp
                        else -> if (tablet) 128.dp else if (landscape) 84.dp else 104.dp
                    }
                    val indexedOptions = activeChallenge.options.mapIndexed { idx, opt -> idx to opt }
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        indexedOptions.chunked(columns).forEach { rowCards ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowCards.forEach { (cardIdx, card) ->
                                    val pk = card.pairKey ?: card.id
                                    val isMatched = pk in matchedPairKeys
                                    val isFaceUp = isMatched || cardIdx in flippedIndices
                                    MagicMemoryFlipCard(
                                        option = card,
                                        isFaceUp = isFaceUp,
                                        isMatched = isMatched,
                                        cardBackStyle = cardBackStyle,
                                        reduceMotion = reduceMotion,
                                        onClick = { handleCardTap(cardIdx) },
                                        testTag = "memory_card_$cardIdx",
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(cardHeight)
                                    )
                                }
                            }
                        }
                    }
                }

                if (!feedbackBanner.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CardWhite.copy(alpha = 0.94f),
                        border = BorderStroke(1.5.dp, ButtonGoldTop)
                    ) {
                        Text(
                            text = feedbackBanner!!,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepBlue,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        if (showCustomizeDialog) {
            MagicMemoryCustomizeAndTreasuresDialog(
                stars = stars,
                masteredLettersCount = masteredCount,
                customization = customization,
                onSelectTheme = onSelectMemoryTheme,
                onSelectCardBack = onSelectMemoryCardBack,
                onDismiss = { showCustomizeDialog = false }
            )
        }

        HuroofiPauseDialog(
            visible = session.pauseState == GamePauseState.PAUSED && completionResult == null,
            gameTitle = "الذَّاكِرَةُ السِّحْرِيَّةُ",
            onResume = {
                session = EducationalGameEngine.resumeSession(session)
                onSaveSession(session)
            },
            onRestart = {
                onClearSession()
                completionResult = null
                session = EducationalGameEngine.createSession(
                    gameType = GameType.MAGIC_MEMORY,
                    lettersProgress = lettersProgress,
                    skillProgress = skillProgress,
                    recentAttempts = recentAttempts,
                    recentGames = recentGames,
                    challengeCount = 5,
                    environmentId = customization.selectedMemoryTheme.id
                )
            },
            onExit = {
                if (!session.isCompleted) onSaveSession(session)
                onNavigateBack()
            }
        )

        HuroofiCelebrationOverlay(
            visible = completionResult != null,
            title = "سَاحِرُ الذَّاكِرَةِ السَّعِيدَةِ!",
            subtitle = "طَابَقْتَ الْبِطَاقَاتِ وَحَقَّقْتَ إِتْقَانَ الْحُرُوفِ!",
            earnedStars = completionResult?.earnedStars ?: 0,
            companion = companion,
            unlockedBadges = completionResult?.rewardEvent?.unlockedCosmetics?.map { it.titleArabic } ?: emptyList(),
            onPlayAgain = {
                onClearSession()
                completionResult = null
                session = EducationalGameEngine.createSession(
                    gameType = GameType.MAGIC_MEMORY,
                    lettersProgress = lettersProgress,
                    skillProgress = skillProgress,
                    recentAttempts = recentAttempts,
                    recentGames = recentGames,
                    challengeCount = 5,
                    environmentId = customization.selectedMemoryTheme.id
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

@Composable
private fun MagicMemoryFlipCard(
    option: GameOption,
    isFaceUp: Boolean,
    isMatched: Boolean,
    cardBackStyle: MemoryCardBackStyle,
    reduceMotion: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val rotation by animateFloatAsState(
        targetValue = if (isFaceUp) 180f else 0f,
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 360),
        label = "flip_$testTag"
    )
    val density = LocalDensity.current.density

    Box(
        modifier = modifier
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .shadow(if (isMatched) 3.dp else 7.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .clickable(enabled = !isMatched) { onClick() }
            .testTag(testTag)
    ) {
        if (rotation <= 90f) {
            Image(
                painter = painterResource(memoryBackArt(cardBackStyle)),
                contentDescription = "بِطَاقَةٌ مَخْفِيَّةٌ",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(if (isMatched) R.drawable.mm_matched else R.drawable.mm_front),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds
                )
                Box(modifier = Modifier.padding(6.dp), contentAlignment = Alignment.Center) {
                    when {
                        option.isAudioOnly -> {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(ButtonGoldTop.copy(alpha = 0.25f))
                                        .border(2.dp, ButtonGoldTop, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.VolumeUp,
                                        contentDescription = "بِطَاقَةٌ صَوْتِيَّةٌ",
                                        tint = DeepBlue,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        }
                        !option.illustrationKey.isNullOrBlank() -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                HuroofiCartoonIllustration(
                                    key = option.illustrationKey,
                                    contentDescription = option.displayText.ifBlank { option.illustrationKey },
                                    modifier = Modifier.size(56.dp),
                                    preferPhoto = true
                                )
                                if (option.displayText.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = option.displayText,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = DeepBlue,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                        else -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = option.displayText,
                                    fontSize = if (displayGraphemeCount(option.displayText) <= 2) 30.sp else 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isMatched) DarkGreen else DeepBlue,
                                    textAlign = TextAlign.Center
                                )
                                if (!option.subText.isNullOrBlank()) {
                                    Text(
                                        text = option.subText,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepPurple
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MagicMemoryCustomizeAndTreasuresDialog(
    stars: Int,
    masteredLettersCount: Int,
    customization: GameCustomizationState,
    onSelectTheme: (MemoryTheme) -> Unit,
    onSelectCardBack: (MemoryCardBackStyle) -> Unit,
    onDismiss: () -> Unit
) {
    BasicAlertDialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = CardWhite,
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("magic_memory_customize_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "عَالَمُ الذَّاكِرَةِ وَالْكُنُوزُ السِّحْرِيَّةُ",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepBlue,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))

                Text("الْعَالَمُ السِّحْرِيُّ:", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = DeepPurple, modifier = Modifier.align(Alignment.Start))
                Spacer(modifier = Modifier.height(4.dp))
                MemoryTheme.values().forEach { t ->
                    val unlocked = EducationalGameEngine.isMemoryThemeUnlocked(t, stars, masteredLettersCount)
                    val selected = customization.selectedMemoryTheme == t
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) MintLight else CardWhite,
                        border = BorderStroke(1.5.dp, if (selected) FreshGreen else SkyBlueLight),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clickable(enabled = unlocked) { onSelectTheme(t) }
                            .testTag("memory_theme_${t.id}")
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(t.arabicName, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = DeepBlue)
                                Text(t.unlockRequirementLabel, fontSize = 10.sp, color = TextDark.copy(alpha = 0.72f))
                            }
                            if (!unlocked) Icon(Icons.Default.Lock, contentDescription = "مُقْفَلٌ", tint = Color.Gray, modifier = Modifier.size(18.dp))
                            else if (selected) Icon(Icons.Default.CheckCircle, contentDescription = "مُخْتَارٌ", tint = FreshGreen, modifier = Modifier.size(20.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text("أَشْكَالُ ظَهْرِ الْبِطَاقَاتِ:", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = DeepPurple, modifier = Modifier.align(Alignment.Start))
                Spacer(modifier = Modifier.height(4.dp))
                MemoryCardBackStyle.values().forEach { back ->
                    val unlocked = EducationalGameEngine.isMemoryCardBackUnlocked(back, stars, masteredLettersCount)
                    val selected = customization.selectedMemoryCardBack == back
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) MintLight else CardWhite,
                        border = BorderStroke(1.5.dp, if (selected) FreshGreen else SkyBlueLight),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clickable(enabled = unlocked) { onSelectCardBack(back) }
                            .testTag("memory_back_${back.id}")
                    ) {
                        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(memoryBackArt(back)),
                                contentDescription = back.arabicName,
                                modifier = Modifier.size(34.dp, 42.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(back.arabicName, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = DeepBlue)
                                Text(back.unlockRequirementLabel, fontSize = 10.sp, color = TextDark.copy(alpha = 0.72f))
                            }
                            if (!unlocked) Icon(Icons.Default.Lock, contentDescription = "مُقْفَلٌ", tint = Color.Gray, modifier = Modifier.size(18.dp))
                            else if (selected) Icon(Icons.Default.CheckCircle, contentDescription = "مُخْتَارٌ", tint = FreshGreen, modifier = Modifier.size(20.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "كُنُوزُ الذَّاكِرَةِ (${customization.collectedMemoryTreasureIds.size}/4):",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepPurple,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MemoryTreasure.values().forEach { treasure ->
                        val collected = treasure.id in customization.collectedMemoryTreasureIds
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (collected) ButtonGoldTop.copy(alpha = 0.25f) else Color(0xFFF1F5F9),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Image(
                                    painter = painterResource(memoryTreasureArt(treasure)),
                                    contentDescription = treasure.arabicName,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .alpha(if (collected) 1f else 0.35f)
                                )
                                Text(
                                    text = treasure.arabicName,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepBlue,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Huroofi3DButton(
                    text = "حَسَنًا",
                    onClick = onDismiss,
                    style = ButtonStyle3D.GREEN,
                    height = 48.dp,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "memory_customize_close"
                )
            }
        }
    }
}

private fun memoryBackArt(style: MemoryCardBackStyle): Int = when (style) {
    MemoryCardBackStyle.STARRY_BLUE -> R.drawable.mm_back_moon
    MemoryCardBackStyle.ROYAL_GARDEN -> R.drawable.mm_back_leaf
    MemoryCardBackStyle.ANIMAL_PAWS -> R.drawable.mm_back_heart
    MemoryCardBackStyle.GOLDEN_CROWN -> R.drawable.mm_back_cloud
}

private fun memoryTreasureArt(treasure: MemoryTreasure): Int = when (treasure) {
    MemoryTreasure.CRYSTAL_STAR -> R.drawable.reward_memory_crystal_star
    MemoryTreasure.GOLDEN_BOOK -> R.drawable.reward_memory_golden_book
    MemoryTreasure.ROYAL_CROWN_TREASURE -> R.drawable.vocab_crown
    MemoryTreasure.MEDAL_OF_WORDS -> R.drawable.reward_memory_medal_of_words
}
