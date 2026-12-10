package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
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
import com.example.ui.components.HuroofiCelebrationOverlay
import com.example.ui.components.HuroofiPauseDialog
import com.example.ui.components.HuroofiStarCounter
import com.example.ui.components.displayGraphemeCount
import com.example.ui.theme.LocalAnimationsActive
import com.example.ui.theme.LocalReduceMotion
import com.example.ui.theme.LocalReduceVisualEffects
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

// G14 – City Builder rebuilt as a real isometric 2.5D city (Soft Premium 3D assets, Word Train HUD identity).
// All game logic (missions, workshop, placement, tokens, saving) is kept as before; only the presentation changed.

private val CbNavy = Color(0xFF30465E)
private val CbCream = Color(0xFFFFF8EB)
private val CbGold = Color(0xFFF5D78E)
private val CbSky = Color(0xFFA8D8F0)
private val CbMint = Color(0xFF8CCBA0)
private val CbLav = Color(0xFFC6B5E8)
private val CbPink = Color(0xFFF3BDD1)
private val CbPeach = Color(0xFFF4BC94)
private val CbBlue = Color(0xFF4A9BD6)
private val CbGreen = Color(0xFF3FA66B)
private val CbOrange = Color(0xFFF08A3C)

private enum class CityScreenTab {
    MISSIONS,
    WORKSHOP
}

/** Iso geometry of the city plaza in px: top vertex of slot_0_0 at (ox, oy), half tile w/h. */
private data class CityGeo(val ox: Float, val oy: Float, val hw: Float, val hh: Float) {
    fun pt(r: Float, c: Float) = Offset(ox + (c - r) * hw, oy + (c + r) * hh)
    fun center(slot: CityGridSlot) = Offset(ox + (slot.col - slot.row) * hw, oy + (slot.col + slot.row + 1) * hh)
}

private fun cityItemArt(itemId: String): Int = when (itemId) {
    "house" -> R.drawable.city_house
    "tree" -> R.drawable.city_tree
    "road" -> R.drawable.city_road
    "school" -> R.drawable.city_school
    "library" -> R.drawable.city_library
    "shop" -> R.drawable.city_shop
    "fountain" -> R.drawable.city_fountain
    "playground" -> R.drawable.city_playground
    "lake" -> R.drawable.city_lake
    "station" -> R.drawable.city_station
    else -> R.drawable.city_house
}

/** Picture for a mission answer (the word قِطَارٌ uses the train, not the station). */
private fun cityOptionArt(key: String?): Int? = when (key) {
    "house" -> R.drawable.city_house
    "tree" -> R.drawable.city_tree
    "school" -> R.drawable.city_school
    "library" -> R.drawable.city_library
    "shop" -> R.drawable.city_shop
    "station" -> R.drawable.city_train
    "fountain" -> R.drawable.city_fountain
    "playground" -> R.drawable.city_playground
    "lake" -> R.drawable.city_lake
    else -> null
}

private const val ITEM_W = 1.9f // item image width in half-tiles
@Composable
fun CityBuilderGameScreen(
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
    // G14: after a correct mission the child gets one building to place in the city by hand
    var pendingBuild by remember { mutableStateOf<CityItemCatalog?>(null) }

    // System back always works: leave the game (progress is kept), or close the celebration.
    BackHandler(enabled = true) {
        if (completionResult != null) {
            completionResult = null
            onNavigateBack()
        } else {
            onStopAudio()
            if (!session.isCompleted) onSaveSession(session)
            onNavigateBack()
        }
    }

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
            onSpeakSegments(
                buildList {
                    if (session.currentChallengeIndex == 0) {
                        AudioCatalog.getClip("instruction_city_builder")?.let { add(SpeechSegment(it.arabicScriptWithTashkeel, it.id)) }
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

    fun completeMissionRoundSuccess() {
        val ch = activeChallenge ?: return
        roundResolved = true
        onPlaySfx(SoundEffectType.BUILD_PLACE)
        onAwardCityTokens("city_${session.sessionId}_${ch.challengeId}", 1)
        feedbackBanner = "أَحْسَنْتَ! رَبِحْتَ رَمْزَ بِنَاءٍ جَدِيدٍ لِمَدِينَتِكَ!"
        onSpeak(feedbackBanner ?: "")
        run {
            val key = ch.options.firstOrNull { it.isCorrect }?.illustrationKey ?: ch.target.illustrationKey
            val wanted = CityItemCatalog.values().firstOrNull { it.id == key }
                ?.takeIf { EducationalGameEngine.isCityItemUnlocked(it, stars, masteredCount) }
            val hasFreeSpot = CityGridSlot.allSlots.any { s ->
                s.zone.id in unlockedZoneIds && localCityState.placedItems.none { it.slotId == s.slotId }
            }
            pendingBuild = if (hasFreeSpot) (wanted ?: CityItemCatalog.PARK_TREE) else null
        }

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

    // ---------------- G14 presentation ----------------
    val reduceMotion = LocalReduceMotion.current || !animationsActive
    val reduceFx = LocalReduceVisualEffects.current
    var cityGeo by remember { mutableStateOf(CityGeo(0f, 0f, 1f, 0.55f)) }

    fun slotAtRoot(rootPos: Offset): CityGridSlot? =
        citySlotAt(cityGeo, rootPos - cityCanvasRootPos, localCityState)

    // soft "appear" animation for a newly placed building (snaps with reduce-motion)
    var knownSlots by remember { mutableStateOf(localCityState.placedItems.map { it.slotId }.toSet()) }
    var appearSlotId by remember { mutableStateOf<String?>(null) }
    val appear = remember { Animatable(1f) }
    LaunchedEffect(localCityState.placedItems) {
        val now = localCityState.placedItems.map { it.slotId }.toSet()
        val added = (now - knownSlots).firstOrNull()
        knownSlots = now
        if (added != null) {
            appearSlotId = added
            if (reduceMotion) {
                appear.snapTo(1f)
            } else {
                appear.snapTo(0f)
                appear.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 260f))
            }
        }
    }
    LaunchedEffect(feedbackBanner) {
        if (feedbackBanner != null) {
            delay(4200L)
            feedbackBanner = null
        }
    }

    fun onSlotTapped(slot: CityGridSlot) {
        if (session.pauseState == GamePauseState.PAUSED) return
        val pending = pendingBuild
        val occupied = localCityState.placedItems.any { it.slotId == slot.slotId }
        if (pending != null && !occupied && !isMoveMode && slot.zone.id in unlockedZoneIds) {
            handleCitySlotInteraction(slot, pending)
            if (localCityState.placedItems.any { it.slotId == slot.slotId }) pendingBuild = null
        } else {
            activeTab = CityScreenTab.WORKSHOP
            handleCitySlotInteraction(slot)
        }
    }

    fun speakPrompt() {
        activeChallenge?.let { onSpeak(it.target.spokenPromptArabic) }
    }

    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding().value
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding().value

    // ---------- mission panel content ----------
    val missionContent: @Composable () -> Unit = {
        val ch = activeChallenge
        if (ch == null) {
            Text("أَحْسَنْتَ! مَدِينَتُكَ تَكْبَرُ", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = CbNavy)
        } else {
            // prompt line: short, vowelled, tap to hear again
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { speakPrompt() }
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                val promptArt = when (ch.kind) {
                    GameChallengeKind.CITY_COMPLETE_BRIDGE_LETTER -> R.drawable.city_bridge
                    GameChallengeKind.CITY_WRITE_SCHOOL_DOOR -> R.drawable.city_school
                    GameChallengeKind.CITY_SPELL_ITEM_RTL -> R.drawable.city_shop
                    else -> null
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = ch.promptTitleAr,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CbNavy,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
                if (promptArt != null) {
                    Spacer(Modifier.width(8.dp))
                    Image(painterResource(promptArt), contentDescription = null, modifier = Modifier.size(46.dp))
                }
            }
            Spacer(Modifier.height(10.dp))
            when (ch.kind) {
                GameChallengeKind.CITY_WRITE_SCHOOL_DOOR -> {
                    val targetChar = ch.target.linkedLetterChar ?: "ب"
                    val spec = remember(targetChar) {
                        ArabicHandwritingCatalog.getSpec(targetChar, LetterFormType.ISOLATED)
                            ?: ArabicHandwritingCatalog.getSpec("ب", LetterFormType.ISOLATED)!!
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color(0xFFF0F9FF))
                            .border(2.dp, CbSky, RoundedCornerShape(22.dp))
                            .pointerInput(ch.challengeId) {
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
                            .pointerInput("tap_${ch.challengeId}") {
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
                                        guide.points.drop(1).forEach { pt -> lineTo(pt.x * size.width, pt.y * size.height) }
                                    }
                                    drawPath(p, Color(0xFF94A3B8).copy(alpha = 0.45f), style = Stroke(18f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                                }
                                guide.points.firstOrNull()?.let { start ->
                                    drawCircle(CbGreen, radius = 12f, center = Offset(start.x * size.width, start.y * size.height))
                                }
                            }
                            spec.dots.forEach { d ->
                                drawCircle(CbOrange.copy(alpha = 0.45f), radius = 12f, center = Offset(d.x * size.width, d.y * size.height))
                            }
                            val allStrokes = drawnStrokes.toList() +
                                if (currentStrokePoints.isNotEmpty()) listOf(DrawnStroke(currentStrokePoints)) else emptyList()
                            allStrokes.forEach { st ->
                                if (st.points.size == 1) {
                                    val pt = st.points.first()
                                    drawCircle(CbNavy, radius = 12f, center = Offset(pt.x * size.width, pt.y * size.height))
                                } else if (st.points.size >= 2) {
                                    val p = Path().apply {
                                        val f = st.points.first()
                                        moveTo(f.x * size.width, f.y * size.height)
                                        st.points.drop(1).forEach { pt -> lineTo(pt.x * size.width, pt.y * size.height) }
                                    }
                                    drawPath(p, CbNavy, style = Stroke(14f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Huroofi3DButton(
                            text = "مَسْحٌ",
                            icon = Icons.Default.Refresh,
                            onClick = { drawnStrokes.clear(); currentStrokePoints = emptyList() },
                            style = ButtonStyle3D.PURPLE,
                            height = 52.dp,
                            modifier = Modifier.weight(0.42f),
                            testTag = "city_hw_clear"
                        )
                        Huroofi3DButton(
                            text = "تَحَقَّقْ",
                            icon = Icons.Default.CheckCircle,
                            onClick = { evaluateSchoolDoorWriting() },
                            style = ButtonStyle3D.GREEN,
                            height = 52.dp,
                            modifier = Modifier.weight(0.58f),
                            testTag = "city_hw_check"
                        )
                    }
                }

                GameChallengeKind.CITY_SPELL_ITEM_RTL -> {
                    // the city sign being built, right to left
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(Brush.verticalGradient(listOf(Color(0xFFD9A066), Color(0xFFB97E45))))
                                .border(2.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(16.dp))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for (slotIdx in ch.sequencePartsRightToLeft.indices) {
                                val filled = spelledRtlTokens.getOrNull(slotIdx)
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (filled != null) Color(0xFFE9F7EE) else CbCream.copy(alpha = 0.85f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(filled ?: "", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = CbNavy)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ch.options.forEachIndexed { idx, opt ->
                            val isUsed = opt.id in usedOptionIds
                            CityTile(
                                selected = isUsed,
                                highlight = false,
                                enabled = !isUsed && !roundResolved,
                                tag = "city_opt_$idx",
                                onClick = { handleMissionOption(opt) },
                                desc = opt.displayText,
                                modifier = Modifier.weight(1f).height(72.dp)
                            ) {
                                Text(opt.displayText, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = if (isUsed) CbGreen else CbNavy)
                            }
                        }
                    }
                }

                else -> {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ch.options.forEachIndexed { idx, opt ->
                            val isHighlighted = session.currentChallengeHintLevel > 0 && opt.isCorrect
                            val art = cityOptionArt(opt.illustrationKey)
                            CityTile(
                                selected = false,
                                highlight = isHighlighted,
                                enabled = !roundResolved,
                                tag = "city_opt_$idx",
                                onClick = { handleMissionOption(opt) },
                                desc = opt.displayText,
                                modifier = Modifier.weight(1f).height(if (art != null) 124.dp else 92.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                    if (art != null) {
                                        Image(painterResource(art), contentDescription = null, modifier = Modifier.size(70.dp))
                                        Spacer(Modifier.height(2.dp))
                                    }
                                    Text(
                                        text = opt.displayText,
                                        fontSize = if (displayGraphemeCount(opt.displayText) <= 2) 34.sp else 20.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = CbNavy,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // ---------- workshop panel content ----------
    val workshopContent: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("city_palette_row")
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CityItemCatalog.values().forEach { item ->
                val unlocked = EducationalGameEngine.isCityItemUnlocked(item, stars, masteredCount)
                val selected = item == selectedCatalogItem && !isMoveMode
                var itemRootPos by remember { mutableStateOf(Offset.Zero) }
                Box(
                    modifier = Modifier
                        .size(width = 86.dp, height = 92.dp)
                        .shadow(if (selected) 6.dp else 3.dp, RoundedCornerShape(20.dp))
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            if (selected) Brush.verticalGradient(listOf(Color(0xFFFFF1C9), CbGold))
                            else Brush.verticalGradient(listOf(Color.White, CbCream))
                        )
                        .border(if (selected) 3.dp else 2.dp, if (selected) Color(0xFFE9A93C) else Color.White, RoundedCornerShape(20.dp))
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
                                    hoveredDropSlotId = slotAtRoot(dragRootPosition)?.slotId
                                },
                                onDragEnd = {
                                    val dropItem = draggingCatalogItem
                                    val slot = slotAtRoot(dragRootPosition)
                                    if (dropItem != null && slot != null) handleCitySlotInteraction(slot, dropItem)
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
                                feedbackBanner = "${item.arabicName}: الْمَسْ مَكَانًا فَارِغًا"
                            } else {
                                feedbackBanner = "${item.arabicName} مُقْفَلٌ: ${item.unlockRequirementLabel}"
                                onSpeak(feedbackBanner ?: "")
                            }
                        }
                        .testTag("city_palette_${item.id}")
                        .semantics { contentDescription = item.arabicName },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painterResource(cityItemArt(item.id)),
                        contentDescription = null,
                        modifier = Modifier.size(70.dp).alpha(if (unlocked) 1f else 0.45f)
                    )
                    if (!unlocked) {
                        Box(
                            modifier = Modifier.size(30.dp).clip(CircleShape).background(CbNavy.copy(alpha = 0.75f)),
                            contentAlignment = Alignment.Center
                        ) { Icon(Icons.Default.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp)) }
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        val selectedPlaced = selectedSlotId?.let { sId -> localCityState.placedItems.firstOrNull { it.slotId == sId } }
        if (selectedPlaced != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Image(painterResource(cityItemArt(selectedPlaced.itemId)), contentDescription = null, modifier = Modifier.size(48.dp))
                if (selectedPlaced.itemId == CityItemCatalog.COLORFUL_HOUSE.id) {
                    CityHouseColor.values().forEach { col ->
                        val isSel = selectedPlaced.colorId == col.id
                        Box(
                            modifier = Modifier
                                .size(if (isSel) 40.dp else 36.dp)
                                .shadow(3.dp, CircleShape)
                                .clip(CircleShape)
                                .background(Brush.verticalGradient(listOf(Color(col.wallHex), Color(col.roofHex))))
                                .border(if (isSel) 3.dp else 2.dp, if (isSel) CbNavy else Color.White, CircleShape)
                                .clickable {
                                    selectedHouseColor = col
                                    val sId = selectedSlotId ?: return@clickable
                                    val updated = EducationalGameEngine.recolorCityItem(localCityState, sId, col.id)
                                    localCityState = updated
                                    onSaveCityState(updated)
                                    onPlaySfx(SoundEffectType.CLICK)
                                }
                                .testTag("city_color_${col.id}")
                                .semantics { contentDescription = col.arabicName }
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                CityRoundIconButton(
                    icon = Icons.Default.OpenWith,
                    bg = if (isMoveMode) listOf(CbGold, Color(0xFFE9A93C)) else listOf(Color(0xFFE6F4FB), CbSky),
                    desc = "تَحْرِيكٌ",
                    tag = "city_move_toggle"
                ) {
                    isMoveMode = !isMoveMode
                    feedbackBanner = if (isMoveMode) "الْمَسْ مَكَانًا فَارِغًا لِلنَّقْلِ" else null
                }
                CityRoundIconButton(
                    icon = Icons.Default.Delete,
                    bg = listOf(Color(0xFFFFE4EC), CbPink),
                    desc = "حَذْفٌ",
                    tag = "city_remove_item"
                ) {
                    val sId = selectedSlotId ?: return@CityRoundIconButton
                    val updated = EducationalGameEngine.removeCityItem(localCityState, sId)
                    localCityState = updated
                    onSaveCityState(updated)
                    selectedSlotId = null
                    isMoveMode = false
                    onPlaySfx(SoundEffectType.CLICK)
                }
            }
        } else {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    "اخْتَرْ مَبْنًى ثُمَّ الْمَسْ مَكَانًا فَارِغًا",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CbNavy,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(modifier = modifier.fillMaxSize().background(CbSky)) {
            val W = maxWidth.value
            val H = maxHeight.value
            val landscape = W > H * 1.05f
            val top = statusTop

            val sceneMotion = !reduceMotion && session.pauseState == GamePauseState.RUNNING
            val ambient = if (sceneMotion) {
                val inf = rememberInfiniteTransition(label = "city_life")
                val p by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(16000, easing = LinearEasing), RepeatMode.Restart), label = "city_car")
                val q by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(26000, easing = LinearEasing), RepeatMode.Restart), label = "city_train")
                val pulse by inf.animateFloat(0.35f, 0.85f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "city_pulse")
                floatArrayOf(p, q, pulse)
            } else floatArrayOf(0.55f, 0.3f, 0.6f)

            val panel: @Composable (Modifier) -> Unit = { m ->
                Column(
                    modifier = m
                        .shadow(10.dp, RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = if (landscape) 28.dp else 0.dp, bottomEnd = if (landscape) 28.dp else 0.dp))
                        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = if (landscape) 28.dp else 0.dp, bottomEnd = if (landscape) 28.dp else 0.dp))
                        .background(Brush.verticalGradient(listOf(CbCream, Color(0xFFFDF1DC))))
                        .border(2.dp, Color.White, RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = if (landscape) 28.dp else 0.dp, bottomEnd = if (landscape) 28.dp else 0.dp))
                        .verticalScroll(rememberScrollState())
                        .padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = if (landscape) 12.dp else (navBottom + 12f).dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CityModeChip(
                            art = R.drawable.city_house,
                            label = "الْوَرْشَةُ",
                            selected = activeTab == CityScreenTab.WORKSHOP,
                            tag = "city_mode_workshop",
                            modifier = Modifier.weight(1f)
                        ) { activeTab = CityScreenTab.WORKSHOP }
                        CityModeChip(
                            art = R.drawable.city_school,
                            label = "التَّحَدِّيَاتُ",
                            selected = activeTab == CityScreenTab.MISSIONS,
                            tag = "city_mode_missions",
                            modifier = Modifier.weight(1f)
                        ) { activeTab = CityScreenTab.MISSIONS; isMoveMode = false }
                    }
                    Spacer(Modifier.height(10.dp))
                    if (activeTab == CityScreenTab.MISSIONS) missionContent() else workshopContent()
                }
            }

            val hudReserve = 62f
            val scene: @Composable (Modifier, Float) -> Unit = { m, sceneTopReserve ->
                CityScene(
                    modifier = m
                        .onGloballyPositioned { cityCanvasRootPos = it.positionInRoot(); cityCanvasSize = it.size }
                        .testTag("city_world_canvas"),
                    state = localCityState,
                    unlockedZoneIds = unlockedZoneIds,
                    selectedSlotId = selectedSlotId,
                    hoveredSlotId = hoveredDropSlotId,
                    inviteEmpty = pendingBuild != null || activeTab == CityScreenTab.WORKSHOP,
                    pulse = ambient[2],
                    carT = ambient[0],
                    trainT = ambient[1],
                    moving = sceneMotion,
                    appearSlotId = appearSlotId,
                    appear = appear.value,
                    showSparkles = !reduceFx && !reduceMotion,
                    topReservePx = sceneTopReserve,
                    onGeo = { cityGeo = it },
                    onSlotTap = { onSlotTapped(it) }
                )
            }

            if (landscape) {
                Row(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.weight(0.6f).fillMaxHeight()) {
                        scene(Modifier.fillMaxSize(), top + hudReserve)
                    }
                    panel(
                        Modifier
                            .weight(0.4f)
                            .fillMaxHeight()
                            .padding(top = (top + 8f).dp, bottom = (navBottom + 8f).dp, end = 8.dp)
                    )
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        scene(Modifier.fillMaxSize(), top + hudReserve + 12f)
                    }
                    panel(Modifier.fillMaxWidth().widthIn(max = 900.dp))
                }
            }

            val sceneW = if (landscape) W * 0.6f else W

            // ---- HUD (Word Train / Racing identity) ----
            HuroofiStarCounter(stars = stars, modifier = Modifier.offset(x = 10.dp, y = (top + 8f).dp))
            // build tokens pill
            Row(
                modifier = Modifier
                    .offset(x = 10.dp, y = (top + 62f).dp)
                    .shadow(4.dp, RoundedCornerShape(20.dp))
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.verticalGradient(listOf(Color.White, CbCream)))
                    .border(2.dp, CbGold, RoundedCornerShape(20.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
                    .semantics { contentDescription = "رُمُوزُ الْبِنَاءِ: ${localCityState.buildTokensEarned}" },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(painterResource(R.drawable.city_road), contentDescription = null, modifier = Modifier.size(26.dp))
                Spacer(Modifier.width(4.dp))
                Text("${localCityState.buildTokensEarned}", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = CbNavy)
            }
            // building waiting to be placed (after a correct answer)
            pendingBuild?.let { pb ->
                val s = if (reduceMotion) 1f else 0.94f + 0.08f * ambient[2]
                Box(
                    modifier = Modifier
                        .offset(x = 10.dp, y = (top + 104f).dp)
                        .size((64f * s).dp)
                        .shadow(6.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Brush.verticalGradient(listOf(Color(0xFFFFF1C9), CbGold)))
                        .border(3.dp, Color.White, CircleShape)
                        .clickable {
                            feedbackBanner = "الْمَسْ مَكَانًا فَارِغًا لِتَبْنِيَ ${pb.arabicName}"
                            onSpeak(feedbackBanner ?: "")
                        }
                        .testTag("city_pending_build")
                        .semantics { contentDescription = "ابْنِ: ${pb.arabicName}" },
                    contentAlignment = Alignment.Center
                ) {
                    Image(painterResource(cityItemArt(pb.id)), contentDescription = null, modifier = Modifier.size((46f * s).dp))
                }
            }
            Column(
                modifier = Modifier
                    .offset(x = 0.dp, y = (top + 6f).dp)
                    .width(sceneW.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .shadow(6.dp, RoundedCornerShape(26.dp))
                        .clip(RoundedCornerShape(26.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFFFFE6A3), CbGold, Color(0xFFE9B85C))))
                        .border(2.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(26.dp))
                        .padding(horizontal = 22.dp, vertical = 6.dp)
                ) {
                    Text("بِنَاءُ الْمَدِينَةِ", fontSize = if (landscape) 20.sp else 18.sp, fontWeight = FontWeight.ExtraBold, color = CbNavy)
                }
                val total = max(1, session.challenges.size)
                val done = min(total, session.currentChallengeIndex + if (roundResolved) 1 else 0)
                Canvas(
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .size(width = (total * 16).dp, height = 10.dp)
                        .semantics { contentDescription = "${min(done + 1, total)} / $total" }
                ) {
                    val step = size.width / total
                    for (i in 0 until total) {
                        val c = Offset(step * i + step / 2f, size.height / 2f)
                        drawCircle(Color.White, radius = 5.dp.toPx(), center = c)
                        drawCircle(
                            if (i < done) CbMint else if (i == done) CbGold else CbSky.copy(alpha = 0.6f),
                            radius = 3.6.dp.toPx(), center = c
                        )
                    }
                }
            }
            val rightX = sceneW - 10f
            CityRoundButton(
                res = R.drawable.wt_icon_pause, size = 54f,
                bg = listOf(Color(0xFF7FC4EC), CbBlue),
                desc = "إِيقَافٌ مُؤَقَّتٌ", tag = "city_pause",
                modifier = Modifier.offset(x = (rightX - 54f).dp, y = (top + 6f).dp)
            ) {
                onStopAudio()
                session = EducationalGameEngine.pauseSession(session)
                onSaveSession(session)
            }
            CityRoundButton(
                res = R.drawable.wt_icon_sound, size = 50f,
                bg = listOf(Color(0xFFFFF1C9), CbGold),
                desc = "إِعَادَةُ سَمَاعِ السُّؤَالِ", tag = "city_speak",
                modifier = Modifier.offset(x = (rightX - 52f).dp, y = (top + 70f).dp)
            ) { speakPrompt() }
            if (activeTab == CityScreenTab.MISSIONS && activeChallenge != null) {
                CityRoundButton(
                    res = R.drawable.wt_icon_hint, size = 50f,
                    bg = listOf(Color(0xFFFFF1C9), CbPeach),
                    desc = "تَلْمِيحٌ", tag = "city_hint",
                    modifier = Modifier.offset(x = (rightX - 52f).dp, y = (top + 130f).dp)
                ) {
                    session = EducationalGameEngine.requestHint(session)
                    onPlaySfx(SoundEffectType.HINT)
                    feedbackBanner = activeChallenge.target.spokenHintArabic
                    onSpeak(feedbackBanner ?: "")
                }
            }

            // ---- short feedback pill (over the sky, never over the panel) ----
            val fb = feedbackBanner
            if (!fb.isNullOrBlank() && completionResult == null) {
                Box(
                    modifier = Modifier
                        .offset(x = 0.dp, y = (top + 70f).dp)
                        .width(sceneW.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = (sceneW - 2f * 76f).coerceAtLeast(160f).dp)
                            .shadow(4.dp, RoundedCornerShape(20.dp))
                            .clip(RoundedCornerShape(20.dp))
                            .background(CbCream.copy(alpha = 0.97f))
                            .border(2.dp, if (roundResolved) CbMint else CbGold, RoundedCornerShape(20.dp))
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("city_feedback")
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(fb, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = CbNavy, textAlign = TextAlign.Center, maxLines = 3)
                        }
                    }
                }
            }

            // ---- drag ghost (real building art) ----
            draggingCatalogItem?.let { dragItem ->
                Image(
                    painterResource(cityItemArt(dragItem.id)),
                    contentDescription = null,
                    modifier = Modifier
                        .offset { IntOffset((dragRootPosition.x - 48.dp.toPx()).roundToInt(), (dragRootPosition.y - 80.dp.toPx()).roundToInt()) }
                        .size(96.dp)
                        .alpha(0.92f)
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
        title = "مُهَنْدِسُ الْمَدِينَةِ الصَّغِيرُ!",
        subtitle = "أَنْهَيْتَ مَهَامَّ الْمَدِينَةِ وَحَصَلْتَ عَلَى رُمُوزِ بِنَاءٍ جَدِيدَةٍ!",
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

/** Hit test in scene coordinates: plot diamond first, then the visible building of an occupied plot. */
private fun citySlotAt(geo: CityGeo, p: Offset, state: CityWorldState): CityGridSlot? {
    if (geo.hw <= 1f) return null
    CityGridSlot.allSlots.forEach { s ->
        val c = geo.center(s)
        if (abs(p.x - c.x) / geo.hw + abs(p.y - c.y) / geo.hh <= 1f) return s
    }
    val w = ITEM_W * geo.hw
    return CityGridSlot.allSlots
        .filter { s -> state.placedItems.any { it.slotId == s.slotId } }
        .sortedByDescending { it.row + it.col }
        .firstOrNull { s ->
            val c = geo.center(s)
            p.x in (c.x - w * 0.42f)..(c.x + w * 0.42f) && p.y in (c.y - w * 0.8f)..(c.y + geo.hh)
        }
}

private fun DrawScope.drawArt(img: ImageBitmap, left: Float, top: Float, w: Float, alpha: Float = 1f, filter: ColorFilter? = null) {
    val h = w * img.height / img.width.toFloat()
    drawImage(
        image = img,
        srcOffset = IntOffset.Zero,
        srcSize = IntSize(img.width, img.height),
        dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
        dstSize = IntSize(w.roundToInt().coerceAtLeast(1), h.roundToInt().coerceAtLeast(1)),
        alpha = alpha.coerceIn(0f, 1f),
        colorFilter = filter
    )
}

private fun quad(a: Offset, b: Offset, c: Offset, d: Offset) = Path().apply {
    moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(d.x, d.y); close()
}

@Composable
private fun CityScene(
    modifier: Modifier,
    state: CityWorldState,
    unlockedZoneIds: Set<String>,
    selectedSlotId: String?,
    hoveredSlotId: String?,
    inviteEmpty: Boolean,
    pulse: Float,
    carT: Float,
    trainT: Float,
    moving: Boolean,
    appearSlotId: String?,
    appear: Float,
    showSparkles: Boolean,
    topReservePx: Float, // dp actually: space kept free for the HUD
    onGeo: (CityGeo) -> Unit,
    onSlotTap: (CityGridSlot) -> Unit
) {
    val bg = ImageBitmap.imageResource(R.drawable.city_bg_meadow)
    val arts = CityItemCatalog.values().associate { it.id to ImageBitmap.imageResource(cityItemArt(it.id)) }
    val car = ImageBitmap.imageResource(R.drawable.city_car)
    val train = ImageBitmap.imageResource(R.drawable.city_train)
    val lamp = ImageBitmap.imageResource(R.drawable.wt_lamp)
    val bushA = ImageBitmap.imageResource(R.drawable.race_bush_a)
    val bushB = ImageBitmap.imageResource(R.drawable.race_bush_b)
    val sparkle = ImageBitmap.imageResource(R.drawable.wt_sparkle)
    val lockPainter = rememberVectorPainter(Icons.Default.Lock)

    BoxWithConstraints(modifier = modifier) {
        val dens = LocalDensity.current.density
        val sw = constraints.maxWidth.toFloat()
        val sh = constraints.maxHeight.toFloat()
        val regionTop = topReservePx * dens
        val regionBottom = sh - 10f * dens
        val avail = (regionBottom - regionTop).coerceAtLeast(100f)
        val hw = min(sw / 7.4f, avail / 5.4f)
        val hh = hw * 0.55f
        val startY = regionTop + max(0f, (avail - 5.34f * hw) * 0.45f)
        val geo = CityGeo(ox = sw / 2f - 0.5f * hw, oy = startY + 0.7f * hw, hw = hw, hh = hh)
        SideEffect { onGeo(geo) }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(geo, state) {
                    detectTapGestures { p -> citySlotAt(geo, p, state)?.let(onSlotTap) }
                }
        ) {
            // ---- backdrop: meadow island, grass centred under the plaza ----
            val s = max(sw / bg.width, sh / bg.height)
            val bw = bg.width * s
            val bh = bg.height * s
            val plazaCy = geo.oy + 3.5f * hh
            val by = if (bh > sh + 1f) (plazaCy - 0.46f * bh).coerceIn(sh - bh, 0f) else 0f
            drawArt(bg, (sw - bw) / 2f, by, bw)

            // ---- the city plaza: a soft 2.5D ground slab ----
            val r0 = -0.38f; val r1 = 3.38f; val c0 = -0.68f; val c1 = 4.7f
            val pTop = geo.pt(r0, c0); val pRight = geo.pt(r0, c1); val pBottom = geo.pt(r1, c1); val pLeft = geo.pt(r1, c0)
            val t = 0.3f * hw
            val down = Offset(0f, t)
            drawPath(quad(pTop + Offset(0.15f * hw, 0.5f * hw), pRight + Offset(0.15f * hw, 0.5f * hw), pBottom + Offset(0.15f * hw, 0.5f * hw), pLeft + Offset(0.15f * hw, 0.5f * hw)), Color.Black.copy(alpha = 0.13f))
            drawPath(quad(pLeft, pBottom, pBottom + down, pLeft + down), Brush.verticalGradient(listOf(Color(0xFFC69A66), Color(0xFFA77B4D)), pLeft.y, pBottom.y + t))
            drawPath(quad(pBottom, pRight, pRight + down, pBottom + down), Brush.verticalGradient(listOf(Color(0xFFB08455), Color(0xFF8F6740)), pRight.y, pBottom.y + t))
            drawPath(quad(pTop, pRight, pBottom, pLeft), Brush.verticalGradient(listOf(Color(0xFFB2E29A), Color(0xFF8DCB76)), pTop.y, pBottom.y))
            drawPath(quad(pTop, pRight, pBottom, pLeft), Color.White.copy(alpha = 0.45f), style = Stroke(2.2f * dens))

            // ---- railway along the back edge ----
            val rc0 = -0.62f; val rc1 = -0.1f
            drawPath(quad(geo.pt(r0 + 0.04f, rc0), geo.pt(r0 + 0.04f, rc1), geo.pt(r1 - 0.04f, rc1), geo.pt(r1 - 0.04f, rc0)), Color(0xFFDCCBA8))
            var rr = r0 + 0.1f
            while (rr < r1 - 0.05f) {
                drawLine(Color(0xFF9A7650), geo.pt(rr, rc0 + 0.06f), geo.pt(rr, rc1 - 0.06f), strokeWidth = 0.07f * hw, cap = StrokeCap.Round)
                rr += 0.2f
            }
            listOf(-0.5f, -0.22f).forEach { rc ->
                drawLine(Color(0xFF6B7280), geo.pt(r0 + 0.04f, rc), geo.pt(r1 - 0.04f, rc), strokeWidth = 0.05f * hw)
                drawLine(Color.White.copy(alpha = 0.5f), geo.pt(r0 + 0.04f, rc) + Offset(0f, -0.012f * hw), geo.pt(r1 - 0.04f, rc) + Offset(0f, -0.012f * hw), strokeWidth = 0.015f * hw)
            }

            // ---- road with sidewalks along the front edge ----
            val sc0 = 4.06f; val sc1 = 4.66f; val ac0 = 4.14f; val ac1 = 4.58f
            drawPath(quad(geo.pt(r0 + 0.04f, sc0), geo.pt(r0 + 0.04f, sc1), geo.pt(r1 - 0.04f, sc1), geo.pt(r1 - 0.04f, sc0)), Color(0xFFF1E8D4))
            drawPath(quad(geo.pt(r0 + 0.04f, ac0), geo.pt(r0 + 0.04f, ac1), geo.pt(r1 - 0.04f, ac1), geo.pt(r1 - 0.04f, ac0)), Color(0xFF8E98A6))
            var dr = r0 + 0.15f
            while (dr < r1 - 0.2f) {
                drawLine(Color.White.copy(alpha = 0.9f), geo.pt(dr, 4.36f), geo.pt(dr + 0.14f, 4.36f), strokeWidth = 0.035f * hw, cap = StrokeCap.Round)
                dr += 0.32f
            }

            // ---- train (behind the buildings) ----
            run {
                val tt = trainT
                val r = r0 - 0.3f + tt * (r1 - r0 + 0.6f)
                val pos = geo.pt(r, -0.36f)
                val a = if (!moving) 1f else min(1f, min(tt, 1f - tt) / 0.07f)
                val w = 1.5f * hw
                val h = w * train.height / train.width.toFloat()
                drawOval(Color.Black.copy(alpha = 0.12f * a), topLeft = Offset(pos.x - w * 0.42f, pos.y - 0.12f * hw), size = Size(w * 0.84f, 0.3f * hw))
                drawArt(train, pos.x - w / 2f, pos.y - h * 0.86f, w, a)
            }

            // ---- plots and buildings, back to front ----
            CityGridSlot.allSlots.sortedBy { it.row + it.col }.forEach { slot ->
                val c = geo.center(slot)
                val unlocked = slot.zone.id in unlockedZoneIds
                val placed = state.placedItems.firstOrNull { it.slotId == slot.slotId }
                val dia = quad(Offset(c.x, c.y - hh * 0.9f), Offset(c.x + hw * 0.9f, c.y), Offset(c.x, c.y + hh * 0.9f), Offset(c.x - hw * 0.9f, c.y))
                val hot = slot.slotId == selectedSlotId || slot.slotId == hoveredSlotId
                if (placed == null) {
                    if (unlocked) {
                        val fillA = if (inviteEmpty) 0.25f + 0.4f * pulse else 0.35f
                        drawPath(dia, Color(0xFFFFF8EB).copy(alpha = fillA))
                        drawPath(dia, if (hot) Color(0xFFE9A93C) else Color.White, style = Stroke(if (hot) 3.5f * dens else 2.5f * dens, pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f * dens, 6f * dens))))
                        val rad = 0.26f * hw
                        drawCircle(Color.Black.copy(alpha = 0.12f), radius = rad, center = c + Offset(0f, 0.06f * hw))
                        drawCircle(Brush.verticalGradient(listOf(Color(0xFFFFE6A3), Color(0xFFE9B85C)), c.y - rad, c.y + rad), radius = rad, center = c)
                        drawCircle(Color.White, radius = rad, center = c, style = Stroke(2f * dens))
                        drawLine(Color.White, c + Offset(-rad * 0.5f, 0f), c + Offset(rad * 0.5f, 0f), strokeWidth = 0.07f * hw, cap = StrokeCap.Round)
                        drawLine(Color.White, c + Offset(0f, -rad * 0.5f), c + Offset(0f, rad * 0.5f), strokeWidth = 0.07f * hw, cap = StrokeCap.Round)
                    } else {
                        drawPath(dia, Color(0xFF30465E).copy(alpha = 0.16f))
                        drawPath(dia, Color.White.copy(alpha = 0.5f), style = Stroke(1.5f * dens))
                        val rad = 0.22f * hw
                        drawCircle(Color(0xFF30465E).copy(alpha = 0.55f), radius = rad, center = c)
                        translate(c.x - rad * 0.6f, c.y - rad * 0.6f) {
                            with(lockPainter) { draw(Size(rad * 1.2f, rad * 1.2f), colorFilter = ColorFilter.tint(Color.White)) }
                        }
                    }
                } else {
                    val img = arts[placed.itemId] ?: return@forEach
                    if (hot) {
                        drawPath(dia, Color(0xFFF5D78E).copy(alpha = 0.55f))
                        drawPath(dia, Color(0xFFE9A93C), style = Stroke(3.5f * dens))
                    }
                    val k = if (slot.slotId == appearSlotId) appear else 1f
                    val scale = 0.35f + 0.65f * k
                    val w = ITEM_W * hw * scale
                    val h = w * img.height / img.width.toFloat()
                    val bottom = c.y + 0.36f * ITEM_W * hw * scale - (1f - k) * 0.5f * hw
                    // consistent soft shadow (light from top-left)
                    drawOval(Color.Black.copy(alpha = 0.14f * k.coerceIn(0f, 1f)), topLeft = Offset(c.x - w * 0.42f + 0.12f * hw, c.y - 0.2f * hw), size = Size(w * 0.9f, 0.62f * hw * scale))
                    val tint = if (placed.itemId == CityItemCatalog.COLORFUL_HOUSE.id) {
                        ColorFilter.tint(Color(CityHouseColor.fromId(placed.colorId).roofHex).copy(alpha = 0.2f), BlendMode.SrcAtop)
                    } else null
                    drawArt(img, c.x - w / 2f, bottom - h, w, (k * 2f).coerceIn(0f, 1f), tint)
                    if (showSparkles && slot.slotId == appearSlotId && k < 0.98f) {
                        val sa = (1f - k).coerceIn(0f, 1f)
                        listOf(Offset(-0.7f, -1.1f), Offset(0.75f, -0.9f), Offset(0.05f, -1.6f)).forEach { o ->
                            val sz = 0.4f * hw
                            drawArt(sparkle, c.x + o.x * hw - sz / 2f, c.y + o.y * hw - sz / 2f - k * 0.3f * hw, sz, sa)
                        }
                    }
                }
            }

            // ---- car on the front road ----
            run {
                val tt = carT
                val r = r0 - 0.25f + tt * (r1 - r0 + 0.5f)
                val pos = geo.pt(r, 4.36f)
                val a = if (!moving) 1f else min(1f, min(tt, 1f - tt) / 0.07f)
                val w = 0.95f * hw
                val h = w * car.height / car.width.toFloat()
                drawOval(Color.Black.copy(alpha = 0.14f * a), topLeft = Offset(pos.x - w * 0.4f, pos.y - 0.1f * hw), size = Size(w * 0.8f, 0.26f * hw))
                drawArt(car, pos.x - w / 2f, pos.y - h * 0.82f, w, a)
            }
            // street lamps along the sidewalk
            listOf(0.25f, 1.5f, 2.75f).forEach { r ->
                val p = geo.pt(r, 4.64f)
                val w = 0.2f * hw
                val h = w * lamp.height / lamp.width.toFloat()
                drawArt(lamp, p.x - w / 2f, p.y - h, w)
            }
            // plants on the plaza corners
            listOf(Triple(3.18f, 0.25f, bushA), Triple(3.2f, 2.2f, bushB), Triple(-0.2f, 3.55f, bushA), Triple(-0.22f, 1.2f, bushB)).forEach { (r, cc, im) ->
                val p = geo.pt(r, cc)
                val w = 0.6f * hw
                val h = w * im.height / im.width.toFloat()
                drawArt(im, p.x - w / 2f, p.y - h * 0.85f, w)
            }
        }

        // invisible, accessible plot targets (taps are handled by the scene above)
        CityGridSlot.allSlots.forEach { slot ->
            val c = geo.center(slot)
            val placed = state.placedItems.firstOrNull { it.slotId == slot.slotId }
            val label = when {
                slot.zone.id !in unlockedZoneIds -> "${slot.zone.arabicName}: مُقْفَلٌ"
                placed != null -> CityItemCatalog.fromId(placed.itemId).arabicName
                else -> "مَكَانٌ فَارِغٌ لِلْبِنَاءِ"
            }
            Box(
                modifier = Modifier
                    .offset { IntOffset((c.x - hw * 0.5f).roundToInt(), (c.y - hh * 0.5f).roundToInt()) }
                    .size(width = (hw / dens).dp, height = (hh / dens).dp)
                    .testTag("city_slot_${slot.slotId}")
                    .semantics { contentDescription = label }
            )
        }
    }
}

@Composable
private fun CityTile(
    selected: Boolean,
    highlight: Boolean,
    enabled: Boolean,
    tag: String,
    desc: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = modifier
            .shadow(if (selected) 2.dp else 5.dp, shape)
            .clip(shape)
            .background(
                when {
                    highlight -> Brush.verticalGradient(listOf(Color(0xFFFFF1C9), CbGold))
                    selected -> Brush.verticalGradient(listOf(Color(0xFFE9F7EE), Color(0xFFCDEBD7)))
                    else -> Brush.verticalGradient(listOf(Color.White, CbCream))
                }
            )
            .border(if (highlight) 3.5.dp else 2.dp, if (highlight) Color(0xFFE9A93C) else if (selected) CbMint else Color.White, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(tag)
            .semantics { contentDescription = desc },
        contentAlignment = Alignment.Center
    ) { content() }
}

@Composable
private fun CityModeChip(
    art: Int,
    label: String,
    selected: Boolean,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    Row(
        modifier = modifier
            .height(50.dp)
            .shadow(if (selected) 4.dp else 1.dp, shape)
            .clip(shape)
            .background(
                if (selected) Brush.verticalGradient(listOf(Color(0xFFFFE6A3), CbGold, Color(0xFFE9B85C)))
                else Brush.verticalGradient(listOf(Color.White, Color(0xFFF4EEE2)))
            )
            .border(2.dp, Color.White, shape)
            .clickable(onClick = onClick)
            .testTag(tag)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(label, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = CbNavy.copy(alpha = if (selected) 1f else 0.7f), maxLines = 1)
        Spacer(Modifier.width(6.dp))
        Image(painterResource(art), contentDescription = null, modifier = Modifier.size(38.dp))
    }
}

@Composable
private fun CityRoundButton(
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

@Composable
private fun CityRoundIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    bg: List<Color>,
    desc: String,
    tag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(50.dp)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(Brush.verticalGradient(bg))
            .border(2.dp, Color.White, CircleShape)
            .clickable(onClick = onClick)
            .testTag(tag)
            .semantics { contentDescription = desc },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = CbNavy, modifier = Modifier.size(26.dp))
    }
}
