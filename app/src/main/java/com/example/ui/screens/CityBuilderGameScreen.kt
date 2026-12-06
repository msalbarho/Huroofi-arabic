package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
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
import com.example.data.local.GameRecordEntity
import com.example.data.local.LearningAttemptEntity
import com.example.data.local.LetterProgressEntity
import com.example.data.local.SkillProgressEntity
import com.example.data.model.CharacterCompanion
import com.example.engine.MasteryCalculator
import com.example.engine.SkillType
import com.example.game.ArabicWordUtils
import com.example.game.CityGridSlot
import com.example.game.CityHouseColor
import com.example.game.CityItemCatalog
import com.example.game.CityWorldState
import com.example.game.CityZone
import com.example.game.EducationalGameEngine
import com.example.game.GameAttemptRecord
import com.example.game.GameChallengeKind
import com.example.game.GameCustomizationState
import com.example.game.GameOption
import com.example.game.GamePauseState
import com.example.game.GameResult
import com.example.game.GameSessionState
import com.example.game.GameType
import com.example.handwriting.AdvancedHandwritingEngine
import com.example.handwriting.ArabicHandwritingCatalog
import com.example.handwriting.DrawnStroke
import com.example.handwriting.HandwritingEvaluationResult
import com.example.handwriting.HandwritingStage
import com.example.handwriting.LetterFormType
import com.example.handwriting.NormalizedPoint
import com.example.ui.components.ButtonStyle3D
import com.example.ui.components.Huroofi3DButton
import com.example.ui.components.HuroofiAnimatedBackground
import com.example.ui.components.HuroofiBackgroundVariant
import com.example.ui.components.HuroofiCartoonIllustration
import com.example.ui.components.HuroofiCelebrationOverlay
import com.example.ui.components.HuroofiGameHUD
import com.example.ui.components.HuroofiPauseDialog
import com.example.ui.components.IsometricCityWorldCanvas
import com.example.ui.components.findCitySlotAtOffset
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
import com.example.ui.theme.WarmOrange
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.roundToInt

private enum class CityScreenTab {
    MISSIONS,
    WORKSHOP
}

@Composable
fun CityBuilderGameScreen(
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
    onSaveCityState: (CityWorldState) -> Unit = {},
    onAwardCityTokens: (missionKey: String, tokens: Int) -> Unit = { _, _ -> },
    onRecordHandwritingAttempt: ((attemptId: String, evaluation: HandwritingEvaluationResult, assistanceUsed: Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val masteredCount = remember(lettersProgress) {
        lettersProgress.count { it.masteryPercent >= MasteryCalculator.MASTERY_THRESHOLD }
    }

    var session by remember {
        mutableStateOf(
            savedSession?.takeIf { !it.isCompleted && it.gameType == GameType.CITY_BUILDER }
                ?.let { EducationalGameEngine.resumeSession(it) }
                ?: EducationalGameEngine.createSession(
                    gameType = GameType.CITY_BUILDER,
                    lettersProgress = lettersProgress,
                    skillProgress = skillProgress,
                    recentAttempts = recentAttempts,
                    recentGames = recentGames,
                    challengeCount = 6,
                    environmentId = CityZone.SUNNY_SQUARE.id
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

    var activeTab by remember { mutableStateOf(CityScreenTab.MISSIONS) }
    var localCityState by remember(customization.cityState) {
        mutableStateOf(EducationalGameEngine.syncCityUnlockedZones(customization.cityState, stars, masteredCount))
    }

    // Workshop selection & drag-and-drop state
    var selectedCatalogItem by remember { mutableStateOf(CityItemCatalog.COLORFUL_HOUSE) }
    var selectedHouseColor by remember { mutableStateOf(CityHouseColor.CORAL_SUN) }
    var selectedSlotId by remember { mutableStateOf<String?>(null) }
    var isMoveMode by remember { mutableStateOf(false) }
    var draggingCatalogItem by remember { mutableStateOf<CityItemCatalog?>(null) }
    var dragRootPosition by remember { mutableStateOf(Offset.Zero) }
    var cityCanvasRootPos by remember { mutableStateOf(Offset.Zero) }
    var cityCanvasSize by remember { mutableStateOf(IntSize.Zero) }
    var hoveredDropSlotId by remember { mutableStateOf<String?>(null) }

    // Mission state
    var roundResolved by remember { mutableStateOf(false) }
    var feedbackBanner by remember { mutableStateOf<String?>(null) }
    var spelledRtlTokens by remember(session.currentChallengeIndex, session.sessionId) {
        mutableStateOf<List<String>>(emptyList())
    }
    var usedOptionIds by remember(session.currentChallengeIndex, session.sessionId) {
        mutableStateOf(emptySet<String>())
    }
    val drawnStrokes = remember(session.currentChallengeIndex, session.sessionId) {
        mutableStateListOf<DrawnStroke>()
    }
    var currentStrokePoints by remember(session.currentChallengeIndex, session.sessionId) {
        mutableStateOf<List<NormalizedPoint>>(emptyList())
    }
    var writingMistakes by remember(session.currentChallengeIndex, session.sessionId) {
        mutableIntStateOf(0)
    }
    var completionResult by remember { mutableStateOf<GameResult?>(null) }

    val activeChallenge = session.currentChallenge
    val unlockedZoneIds = remember(stars, masteredCount, localCityState.unlockedZoneIds) {
        EducationalGameEngine.syncCityUnlockedZones(localCityState, stars, masteredCount).unlockedZoneIds
    }

    val animationsActive = LocalAnimationsActive.current
    val ambientPhase = if (animationsActive && session.pauseState == GamePauseState.RUNNING) {
        val inf = rememberInfiniteTransition(label = "city_ambient")
        val p by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
            label = "city_ambient_phase"
        )
        p
    } else 0.25f

    LaunchedEffect(session.currentChallengeIndex, session.sessionId) {
        if (activeChallenge != null && session.pauseState == GamePauseState.RUNNING) {
            roundResolved = false
            feedbackBanner = null
            val intro = if (session.currentChallengeIndex == 0) {
                (AudioCatalog.getClip("instruction_city_builder")?.arabicScriptWithTashkeel ?: "") + " "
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

    fun completeMissionRoundSuccess() {
        val ch = activeChallenge ?: return
        roundResolved = true
        onPlaySfx(SoundEffectType.BUILD_PLACE)
        onAwardCityTokens("city_${session.sessionId}_${ch.challengeId}", 1)
        feedbackBanner = "أَحْسَنْتَ! رَبِحْتَ رَمْزَ بِنَاءٍ جَدِيدٍ لِمَدِينَتِكَ!"
        onSpeak(feedbackBanner ?: "")

        scope.launch {
            delay(950L)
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

    fun handleMissionOption(opt: GameOption) {
        if (roundResolved || session.pauseState != GamePauseState.RUNNING) return
        val ch = activeChallenge ?: return

        if (ch.kind == GameChallengeKind.CITY_SPELL_ITEM_RTL) {
            val expected = ch.sequencePartsRightToLeft.getOrNull(spelledRtlTokens.size)
            val cleanPlaced = ArabicWordUtils.displayCarriageToken(opt.displayText)
            val cleanExpected = expected?.let { ArabicWordUtils.displayCarriageToken(it) }
            if (cleanExpected != null && cleanPlaced == cleanExpected && opt.id !in usedOptionIds) {
                onPlaySfx(SoundEffectType.BUILD_PLACE)
                usedOptionIds = usedOptionIds + opt.id
                spelledRtlTokens = spelledRtlTokens + opt.displayText
                if (spelledRtlTokens.size >= ch.sequencePartsRightToLeft.size) {
                    val outcome = EducationalGameEngine.submitAnswer(session, true)
                    session = outcome.updatedState
                    emitOutcome(outcome.attemptRecords)
                    completeMissionRoundSuccess()
                }
            } else {
                onPlaySfx(SoundEffectType.GENTLE_RETRY)
                val outcome = EducationalGameEngine.submitAnswer(session, false, confusedChar = opt.targetChar)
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
                completeMissionRoundSuccess()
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

    fun evaluateSchoolDoorWriting() {
        val ch = activeChallenge ?: return
        if (roundResolved || session.pauseState != GamePauseState.RUNNING) return
        val targetChar = ch.target.linkedLetterChar ?: "ب"
        val spec = ArabicHandwritingCatalog.getSpec(targetChar, LetterFormType.ISOLATED)
            ?: ArabicHandwritingCatalog.getSpec("ب", LetterFormType.ISOLATED)!!
        val strokesToEval = drawnStrokes.toList() +
            if (currentStrokePoints.isNotEmpty()) listOf(DrawnStroke(currentStrokePoints)) else emptyList()
        val eval = AdvancedHandwritingEngine.evaluate(
            spec = spec,
            drawnStrokes = strokesToEval,
            stage = HandwritingStage.FULL_TRACING,
            assistanceUsed = session.currentChallengeHintLevel,
            previousMistakes = writingMistakes
        )
        onRecordHandwritingAttempt?.invoke(
            "${session.sessionId}_city_hw_${session.currentChallengeIndex}_${UUID.randomUUID().toString().take(4)}",
            eval,
            session.currentChallengeHintLevel
        )
        if (eval.isAccepted) {
            val outcome = EducationalGameEngine.submitAnswer(session, true)
            session = outcome.updatedState
            emitOutcome(outcome.attemptRecords)
            completeMissionRoundSuccess()
        } else {
            writingMistakes += 1
            onPlaySfx(SoundEffectType.GENTLE_RETRY)
            val outcome = EducationalGameEngine.submitAnswer(session, false, confusedChar = eval.detectedSimilarConfusion)
            session = outcome.updatedState
            emitOutcome(outcome.attemptRecords)
            feedbackBanner = eval.feedbackMessageAr
            onSpeak(eval.feedbackMessageAr)
        }
    }

    fun handleCitySlotInteraction(slot: CityGridSlot, overrideCatalogItem: CityItemCatalog? = null) {
        val zoneUnlocked = slot.zone.id in unlockedZoneIds
        if (!zoneUnlocked) {
            feedbackBanner = "مِنْطَقَةُ ${slot.zone.arabicName} مُقْفَلَةٌ: ${slot.zone.unlockRequirementLabel}"
            onSpeak(feedbackBanner ?: "")
            onPlaySfx(SoundEffectType.GENTLE_RETRY)
            return
        }

        val existingItem = localCityState.placedItems.firstOrNull { it.slotId == slot.slotId }

        if (isMoveMode && selectedSlotId != null) {
            if (existingItem != null && slot.slotId != selectedSlotId) {
                feedbackBanner = "هَذَا الْمَوْقِعُ مَشْغُولٌ! اخْتَرْ مَرْبَعًا فَارِغًا لِلنَّقْلِ."
                onPlaySfx(SoundEffectType.GENTLE_RETRY)
                onSpeak(feedbackBanner ?: "")
                return
            }
            val (movedState, moved) = EducationalGameEngine.moveCityItem(
                state = localCityState,
                fromSlotId = selectedSlotId!!,
                toSlotId = slot.slotId,
                stars = stars,
                masteredLettersCount = masteredCount
            )
            if (moved) {
                localCityState = movedState
                onSaveCityState(movedState)
                selectedSlotId = slot.slotId
                isMoveMode = false
                onPlaySfx(SoundEffectType.BUILD_PLACE)
                feedbackBanner = "تَمَّ نَقْلُ الْعُنْصُرِ إِلَى ${slot.zone.arabicName}!"
            }
            return
        }

        if (overrideCatalogItem == null && existingItem != null) {
            selectedSlotId = slot.slotId
            val catalog = CityItemCatalog.fromId(existingItem.itemId)
            feedbackBanner = "مُحَدَّدٌ: ${catalog.arabicName}. يُمْكِنُكَ تَحْرِيكُهُ أَوْ تَلْوِينُهُ أَوْ حَذْفُهُ!"
            return
        }

        val itemToPlace = overrideCatalogItem ?: selectedCatalogItem
        if (!EducationalGameEngine.isCityItemUnlocked(itemToPlace, stars, masteredCount)) {
            feedbackBanner = "${itemToPlace.arabicName} مُقْفَلٌ: ${itemToPlace.unlockRequirementLabel}"
            onPlaySfx(SoundEffectType.GENTLE_RETRY)
            onSpeak(feedbackBanner ?: "")
            return
        }

        val (placedState, placedOk) = EducationalGameEngine.placeCityItem(
            state = localCityState,
            slotId = slot.slotId,
            itemId = itemToPlace.id,
            colorId = selectedHouseColor.id,
            stars = stars,
            masteredLettersCount = masteredCount,
            replaceExisting = false
        )
        if (placedOk) {
            localCityState = placedState
            onSaveCityState(placedState)
            selectedSlotId = slot.slotId
            val sfx = if (itemToPlace == CityItemCatalog.PARK_TREE) SoundEffectType.TREE_PLANT else SoundEffectType.BUILD_PLACE
            onPlaySfx(sfx)
            feedbackBanner = "رَائِعٌ! وَضَعْتَ ${itemToPlace.arabicName} فِي ${slot.zone.arabicName}!"
        } else {
            feedbackBanner = "هَذَا الْمَوْقِعُ مَشْغُولٌ! اخْتَرْ مَرْبَعًا فَارِغًا أَوْ حَرِّكِ الْمَبْنَى."
            onPlaySfx(SoundEffectType.GENTLE_RETRY)
            onSpeak(feedbackBanner ?: "")
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        HuroofiAnimatedBackground(variant = HuroofiBackgroundVariant.MEADOW_ISLAND)
        Image(
            painter = painterResource(id = R.drawable.img_city_builder_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.20f)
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
                title = "بِنَاءُ الْمَدِينَةِ",
                roundLabel = "مُهِمَّةٌ ${(session.currentChallengeIndex + 1).coerceAtMost(session.challenges.size)} / ${session.challenges.size}",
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
                backTestTag = "city_back",
                pauseTestTag = "city_pause"
            )

            // Mode switcher + Build Tokens pill + Audio
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (activeTab == CityScreenTab.MISSIONS) DeepBlue else CardWhite,
                    border = BorderStroke(1.5.dp, DeepBlue),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { activeTab = CityScreenTab.MISSIONS }
                        .testTag("city_mode_missions")
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.School,
                            contentDescription = null,
                            tint = if (activeTab == CityScreenTab.MISSIONS) CardWhite else DeepBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "التَّحَدِّيَاتُ",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (activeTab == CityScreenTab.MISSIONS) CardWhite else DeepBlue
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (activeTab == CityScreenTab.WORKSHOP) FreshGreen else CardWhite,
                    border = BorderStroke(1.5.dp, FreshGreen),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { activeTab = CityScreenTab.WORKSHOP }
                        .testTag("city_mode_workshop")
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Apartment,
                            contentDescription = null,
                            tint = if (activeTab == CityScreenTab.WORKSHOP) CardWhite else DarkGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "وَرْشَةُ الْمَدِينَةِ (${localCityState.placedItems.size}/12)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (activeTab == CityScreenTab.WORKSHOP) CardWhite else DarkGreen
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = SkyBlueLight,
                    border = BorderStroke(1.5.dp, SkyBlue),
                    modifier = Modifier
                        .size(48.dp)
                        .clickable { activeChallenge?.let { onSpeak(it.target.spokenPromptArabic) } }
                        .testTag("city_speak")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.VolumeUp, contentDescription = "إِعَادَةُ الصَّوْتِ", tint = DeepBlue, modifier = Modifier.size(22.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 2.5D Isometric Interactive City Canvas (always visible so child sees their growing world!)
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = CreamCardTop,
                shadowElevation = 8.dp,
                border = BorderStroke(3.dp, GoldBevelMid),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .onGloballyPositioned { coords ->
                        cityCanvasRootPos = coords.positionInRoot()
                    }
                    .testTag("city_world_canvas")
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    IsometricCityWorldCanvas(
                        cityState = localCityState,
                        selectedSlotId = selectedSlotId,
                        highlightedDropSlotId = hoveredDropSlotId,
                        activeHouseColor = selectedHouseColor,
                        ambientPhase = ambientPhase,
                        unlockedZoneIds = unlockedZoneIds,
                        onSlotTapped = { slot ->
                            if (activeTab == CityScreenTab.WORKSHOP) {
                                handleCitySlotInteraction(slot)
                            } else {
                                activeTab = CityScreenTab.WORKSHOP
                                handleCitySlotInteraction(slot)
                            }
                        },
                        onCanvasSizeChanged = { cityCanvasSize = it },
                        modifier = Modifier.fillMaxSize()
                    )

                    // Tokens badge overlay
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ButtonGoldTop,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "رُمُوزُ الْبِنَاءِ: ${localCityState.buildTokensEarned}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextDark,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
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

            if (activeTab == CityScreenTab.WORKSHOP) {
                // WORKSHOP SANDBOX CONTROLS (Building, Moving, Recoloring, Zones — NO mastery mutation)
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
                            .padding(14.dp)
                    ) {
                        Text(
                            text = "اسْحَبْ أَوِ انْقُرْ عَلَى عُنْصُرٍ ثُمَّ اخْتَرْ مَوْقِعًا فِي الْمَدِينَةِ:",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepBlue
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        // Catalog Palette (tap or long-press drag onto isometric canvas)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("city_palette_row")
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CityItemCatalog.values().forEach { item ->
                                val unlocked = EducationalGameEngine.isCityItemUnlocked(item, stars, masteredCount)
                                val selected = item == selectedCatalogItem
                                var itemRootPos by remember { mutableStateOf(Offset.Zero) }
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = when {
                                        !unlocked -> Color(0xFFF1F5F9)
                                        selected -> MintLight
                                        else -> CardWhite
                                    },
                                    border = BorderStroke(
                                        2.dp,
                                        if (selected) FreshGreen else if (unlocked) SkyBlue else Color(0xFFCBD5E1)
                                    ),
                                    modifier = Modifier
                                        .width(96.dp)
                                        .onGloballyPositioned { itemRootPos = it.positionInRoot() }
                                        .pointerInput(item.id, unlocked) {
                                            detectDragGesturesAfterLongPress(
                                                onDragStart = { startOffset ->
                                                    if (unlocked) {
                                                        selectedCatalogItem = item
                                                        draggingCatalogItem = item
                                                        dragRootPosition = itemRootPos + startOffset
                                                    }
                                                },
                                                onDrag = { change, dragAmount ->
                                                    change.consume()
                                                    dragRootPosition += dragAmount
                                                    val rel = dragRootPosition - cityCanvasRootPos
                                                    hoveredDropSlotId = findCitySlotAtOffset(rel, cityCanvasSize)?.slotId
                                                },
                                                onDragEnd = {
                                                    val dropItem = draggingCatalogItem
                                                    val rel = dragRootPosition - cityCanvasRootPos
                                                    val slot = findCitySlotAtOffset(rel, cityCanvasSize)
                                                    if (dropItem != null && slot != null) {
                                                        handleCitySlotInteraction(slot, dropItem)
                                                    }
                                                    draggingCatalogItem = null
                                                    hoveredDropSlotId = null
                                                },
                                                onDragCancel = {
                                                    draggingCatalogItem = null
                                                    hoveredDropSlotId = null
                                                }
                                            )
                                        }
                                        .clickable {
                                            if (unlocked) {
                                                selectedCatalogItem = item
                                                isMoveMode = false
                                                feedbackBanner = "مُخْتَارٌ: ${item.arabicName}. انْقُرْ عَلَى مَوْقِعٍ فَارِغٍ فِي الْمَدِينَةِ!"
                                            } else {
                                                feedbackBanner = "${item.arabicName} مُقْفَلٌ: ${item.unlockRequirementLabel}"
                                                onSpeak(feedbackBanner ?: "")
                                            }
                                        }
                                        .testTag("city_palette_${item.id}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            HuroofiCartoonIllustration(
                                                key = item.id,
                                                contentDescription = item.arabicName,
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .alpha(if (unlocked) 1f else 0.4f),
                                                preferPhoto = false
                                            )
                                            if (!unlocked) {
                                                Icon(Icons.Default.Lock, contentDescription = "مُقْفَلٌ", tint = DeepBlue, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = item.arabicName,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (unlocked) DeepBlue else Color(0xFF64748B),
                                            textAlign = TextAlign.Center,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // House colors & Move/Delete actions
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.Palette, contentDescription = null, tint = DeepPurple, modifier = Modifier.size(18.dp))
                                CityHouseColor.values().forEach { col ->
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(Color(col.roofHex))
                                            .border(
                                                width = if (col == selectedHouseColor) 3.dp else 1.5.dp,
                                                color = if (col == selectedHouseColor) DeepBlue else CardWhite,
                                                shape = CircleShape
                                            )
                                            .clickable {
                                                selectedHouseColor = col
                                                val sId = selectedSlotId
                                                if (sId != null) {
                                                    val updated = EducationalGameEngine.recolorCityItem(localCityState, sId, col.id)
                                                    localCityState = updated
                                                    onSaveCityState(updated)
                                                }
                                            }
                                            .testTag("city_color_${col.id}")
                                    )
                                }
                            }

                            if (selectedSlotId != null) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isMoveMode) ButtonGoldTop else SkyBlueLight,
                                        modifier = Modifier
                                            .clickable {
                                                isMoveMode = !isMoveMode
                                                feedbackBanner = if (isMoveMode) "انْقُرْ عَلَى مَوْقِعٍ فَارِغٍ لِنَقْلِ الْعُنْصُرِ!" else null
                                            }
                                            .testTag("city_move_toggle")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.OpenWith, contentDescription = "نَقْلٌ", tint = DeepBlue, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("نَقْلٌ", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = DeepBlue)
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = Color(0xFFFEE2E2),
                                        modifier = Modifier
                                            .clickable {
                                                val sId = selectedSlotId ?: return@clickable
                                                val updated = EducationalGameEngine.removeCityItem(localCityState, sId)
                                                localCityState = updated
                                                onSaveCityState(updated)
                                                selectedSlotId = null
                                                isMoveMode = false
                                            }
                                            .testTag("city_remove_item")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "حَذْفٌ", tint = Color(0xFFDC2626), modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Accessible Slot Grid Chips (supports screen readers, deterministic clicks & tests)
                        Text(
                            text = "مَوَاقِعُ الْمَدِينَةِ:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepPurple
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("city_slots_row")
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CityGridSlot.allSlots.forEachIndexed { idx, slot ->
                                val zoneUnlocked = slot.zone.id in unlockedZoneIds
                                val occupant = localCityState.placedItems.firstOrNull { it.slotId == slot.slotId }
                                val label = if (occupant != null) {
                                    CityItemCatalog.fromId(occupant.itemId).arabicName
                                } else if (zoneUnlocked) {
                                    "مَوْقِعٌ ${idx + 1} (فَارِغٌ)"
                                } else {
                                    "${slot.zone.arabicName} (مُقْفَلٌ)"
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = when {
                                        slot.slotId == selectedSlotId -> ButtonGoldTop.copy(alpha = 0.35f)
                                        occupant != null -> MintLight
                                        zoneUnlocked -> CardWhite
                                        else -> Color(0xFFF1F5F9)
                                    },
                                    border = BorderStroke(
                                        1.5.dp,
                                        if (slot.slotId == selectedSlotId) DeepPurple else SkyBlueLight
                                    ),
                                    modifier = Modifier
                                        .clickable { handleCitySlotInteraction(slot) }
                                        .testTag("city_slot_${slot.slotId}")
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (zoneUnlocked) DeepBlue else Color(0xFF64748B),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            } else if (activeChallenge != null) {
                // EDUCATIONAL MISSIONS TAB (5 challenge modes)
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = activeChallenge.kind.arabicLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepPurple
                            )
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ButtonGoldTop.copy(alpha = 0.25f),
                                modifier = Modifier
                                    .clickable {
                                        session = EducationalGameEngine.requestHint(session)
                                        onPlaySfx(SoundEffectType.HINT)
                                        feedbackBanner = activeChallenge.target.spokenHintArabic
                                        onSpeak(feedbackBanner ?: "")
                                    }
                                    .testTag("city_hint")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Lightbulb, contentDescription = "تَلْمِيحٌ", tint = AmberDark, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("تَلْمِيحٌ", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = AmberDark)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = activeChallenge.promptTitleAr,
                            fontSize = 18.sp,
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

                        Spacer(modifier = Modifier.height(10.dp))

                        when (activeChallenge.kind) {
                            GameChallengeKind.CITY_WRITE_SCHOOL_DOOR -> {
                                val targetChar = activeChallenge.target.linkedLetterChar ?: "ب"
                                val spec = remember(targetChar) {
                                    ArabicHandwritingCatalog.getSpec(targetChar, LetterFormType.ISOLATED)
                                        ?: ArabicHandwritingCatalog.getSpec("ب", LetterFormType.ISOLATED)!!
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(190.dp)
                                        .clip(RoundedCornerShape(22.dp))
                                        .background(Color(0xFFF0F9FF))
                                        .border(2.dp, SkyBlue, RoundedCornerShape(22.dp))
                                        .pointerInput(activeChallenge.challengeId) {
                                            detectDragGestures(
                                                onDragStart = { start ->
                                                    val nx = (start.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                                    val ny = (start.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                                                    currentStrokePoints = listOf(NormalizedPoint(nx, ny))
                                                },
                                                onDrag = { change, _ ->
                                                    change.consume()
                                                    val nx = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                                    val ny = (change.position.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                                                    currentStrokePoints = currentStrokePoints + NormalizedPoint(nx, ny)
                                                },
                                                onDragEnd = {
                                                    if (currentStrokePoints.isNotEmpty()) {
                                                        drawnStrokes.add(DrawnStroke(currentStrokePoints))
                                                        currentStrokePoints = emptyList()
                                                    }
                                                },
                                                onDragCancel = { currentStrokePoints = emptyList() }
                                            )
                                        }
                                        .pointerInput("tap_${activeChallenge.challengeId}") {
                                            detectTapGestures { tap ->
                                                val nx = (tap.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                                val ny = (tap.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                                                drawnStrokes.add(DrawnStroke(listOf(NormalizedPoint(nx, ny))))
                                            }
                                        }
                                        .testTag("city_hw_canvas")
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        spec.bodyStrokes.forEach { guide ->
                                            if (guide.points.size >= 2) {
                                                val p = Path().apply {
                                                    val f = guide.points.first()
                                                    moveTo(f.x * size.width, f.y * size.height)
                                                    guide.points.drop(1).forEach { pt ->
                                                        lineTo(pt.x * size.width, pt.y * size.height)
                                                    }
                                                }
                                                drawPath(
                                                    p,
                                                    Color(0xFF94A3B8).copy(alpha = 0.45f),
                                                    style = Stroke(18f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                                )
                                            }
                                            guide.points.firstOrNull()?.let { start ->
                                                drawCircle(FreshGreen, radius = 12f, center = Offset(start.x * size.width, start.y * size.height))
                                            }
                                        }
                                        spec.dots.forEach { d ->
                                            drawCircle(WarmOrange.copy(alpha = 0.45f), radius = 12f, center = Offset(d.x * size.width, d.y * size.height))
                                        }
                                        val allStrokes = drawnStrokes.toList() +
                                            if (currentStrokePoints.isNotEmpty()) listOf(DrawnStroke(currentStrokePoints)) else emptyList()
                                        allStrokes.forEach { st ->
                                            if (st.points.size == 1) {
                                                val pt = st.points.first()
                                                drawCircle(DeepBlue, radius = 12f, center = Offset(pt.x * size.width, pt.y * size.height))
                                            } else if (st.points.size >= 2) {
                                                val p = Path().apply {
                                                    val f = st.points.first()
                                                    moveTo(f.x * size.width, f.y * size.height)
                                                    st.points.drop(1).forEach { pt -> lineTo(pt.x * size.width, pt.y * size.height) }
                                                }
                                                drawPath(p, DeepBlue, style = Stroke(14f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Huroofi3DButton(
                                        text = "مَسْحٌ",
                                        icon = Icons.Default.Refresh,
                                        onClick = {
                                            drawnStrokes.clear()
                                            currentStrokePoints = emptyList()
                                        },
                                        style = ButtonStyle3D.PURPLE,
                                        height = 48.dp,
                                        modifier = Modifier.weight(0.42f),
                                        testTag = "city_hw_clear"
                                    )
                                    Huroofi3DButton(
                                        text = "تَحَقَّقْ",
                                        icon = Icons.Default.CheckCircle,
                                        onClick = { evaluateSchoolDoorWriting() },
                                        style = ButtonStyle3D.GREEN,
                                        height = 48.dp,
                                        modifier = Modifier.weight(0.58f),
                                        testTag = "city_hw_check"
                                    )
                                }
                            }

                            GameChallengeKind.CITY_SPELL_ITEM_RTL -> {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        for (slotIdx in activeChallenge.sequencePartsRightToLeft.indices) {
                                            val filled = spelledRtlTokens.getOrNull(slotIdx)
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = if (filled != null) MintLight else SkyBlueLight.copy(alpha = 0.55f),
                                                border = BorderStroke(2.dp, if (filled != null) FreshGreen else SkyBlue),
                                                modifier = Modifier.size(48.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = filled ?: "؟",
                                                        fontSize = 20.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = if (filled != null) DarkGreen else DeepBlue
                                                    )
                                                }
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
                                            shape = RoundedCornerShape(18.dp),
                                            color = if (isUsed) MintLight else CreamCardTop,
                                            shadowElevation = if (isUsed) 2.dp else 5.dp,
                                            border = BorderStroke(2.5.dp, if (isUsed) FreshGreen else GoldBevelMid),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(68.dp)
                                                .clickable(enabled = !isUsed && !roundResolved) { handleMissionOption(opt) }
                                                .testTag("city_opt_$idx")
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
                                                    fontSize = 24.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = DeepBlue
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            else -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    activeChallenge.options.forEachIndexed { idx, opt ->
                                        val isHighlighted = session.currentChallengeHintLevel > 0 && opt.isCorrect
                                        Surface(
                                            shape = RoundedCornerShape(20.dp),
                                            color = if (isHighlighted) ButtonGoldTop.copy(alpha = 0.28f) else CreamCardTop,
                                            shadowElevation = 6.dp,
                                            border = BorderStroke(
                                                2.5.dp,
                                                if (isHighlighted) GoldBevelDark else GoldBevelMid
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(118.dp)
                                                .clickable(enabled = !roundResolved) { handleMissionOption(opt) }
                                                .testTag("city_opt_$idx")
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .then(
                                                        if (!isHighlighted) {
                                                            Modifier.background(Brush.verticalGradient(listOf(CreamCardTop, CreamCardBottom)))
                                                        } else Modifier
                                                    )
                                                    .padding(8.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                if (!opt.illustrationKey.isNullOrBlank() && opt.illustrationKey != "road") {
                                                    HuroofiCartoonIllustration(
                                                        key = opt.illustrationKey,
                                                        contentDescription = opt.displayText,
                                                        modifier = Modifier.size(48.dp),
                                                        preferPhoto = false
                                                    )
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                }
                                                Text(
                                                    text = opt.displayText,
                                                    fontSize = if (opt.displayText.length <= 2) 30.sp else 16.sp,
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
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Drag Ghost Overlay
        draggingCatalogItem?.let { dragItem ->
            Surface(
                shape = CircleShape,
                color = CardWhite,
                shadowElevation = 10.dp,
                border = BorderStroke(2.5.dp, FreshGreen),
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (dragRootPosition.x - 42f).roundToInt(),
                            (dragRootPosition.y - 42f).roundToInt()
                        )
                    }
                    .size(72.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    HuroofiCartoonIllustration(
                        key = dragItem.id,
                        contentDescription = dragItem.arabicName,
                        modifier = Modifier.size(50.dp),
                        preferPhoto = false
                    )
                }
            }
        }

        HuroofiPauseDialog(
            visible = session.pauseState == GamePauseState.PAUSED && completionResult == null,
            gameTitle = "بِنَاءُ الْمَدِينَةِ",
            onResume = {
                session = EducationalGameEngine.resumeSession(session)
                onSaveSession(session)
            },
            onRestart = {
                onClearSession()
                completionResult = null
                session = EducationalGameEngine.createSession(
                    gameType = GameType.CITY_BUILDER,
                    lettersProgress = lettersProgress,
                    skillProgress = skillProgress,
                    recentAttempts = recentAttempts,
                    recentGames = recentGames,
                    challengeCount = 6,
                    environmentId = CityZone.SUNNY_SQUARE.id
                )
            },
            onExit = {
                if (!session.isCompleted) onSaveSession(session)
                onNavigateBack()
            }
        )

        HuroofiCelebrationOverlay(
            visible = completionResult != null,
            title = "مُهَنْدِسُ الْمَدِينَةِ الصَّغِيرُ!",
            subtitle = "أَنْهَيْتَ مَهَامَّ الْمَدِينَةِ وَحَصَلْتَ عَلَى رُمُوزِ بِنَاءٍ جَدِيدَةٍ!",
            earnedStars = completionResult?.earnedStars ?: 0,
            companion = CharacterCompanion.BOY,
            unlockedBadges = completionResult?.rewardEvent?.unlockedCosmetics?.map { it.titleArabic } ?: emptyList(),
            onPlayAgain = {
                onClearSession()
                completionResult = null
                session = EducationalGameEngine.createSession(
                    gameType = GameType.CITY_BUILDER,
                    lettersProgress = lettersProgress,
                    skillProgress = skillProgress,
                    recentAttempts = recentAttempts,
                    recentGames = recentGames,
                    challengeCount = 6,
                    environmentId = CityZone.SUNNY_SQUARE.id
                )
            },
            onDismiss = {
                completionResult = null
                onNavigateBack()
            }
        )
    }
}
