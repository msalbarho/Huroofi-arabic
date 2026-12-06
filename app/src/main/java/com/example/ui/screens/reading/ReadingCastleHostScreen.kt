package com.example.ui.screens.reading

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.TtsArabicStatus
import com.example.data.local.LetterProgressEntity
import com.example.data.local.SkillProgressEntity
import com.example.data.model.CharacterCompanion
import com.example.engine.ActivityType
import com.example.engine.SkillType
import com.example.reading.ArabicReadingEngine
import com.example.reading.ReadingCastleProgressState
import com.example.reading.ReadingRoomId
import com.example.ui.components.CircularIconButton3D
import com.example.ui.components.HuroofiAnimatedBackground
import com.example.ui.components.HuroofiBackgroundVariant
import com.example.ui.components.HuroofiMascot
import com.example.ui.components.MascotMood
import com.example.ui.theme.ButtonGoldShadow
import com.example.ui.theme.ButtonGoldTop
import com.example.ui.theme.ButtonPurpleBottom
import com.example.ui.theme.ButtonPurpleShadow
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.LocalReduceMotion
import com.example.ui.theme.TextDark

data class ReadingRoomCallbacks(
    val onPlayClip: (clipId: String, fallbackText: String?) -> Unit,
    val onSpeakText: (String) -> Unit,
    val onSaveSession: (roomId: ReadingRoomId, activityKey: String?, itemIndex: Int?) -> Unit,
    val onRecordOutcome: (
        roomId: ReadingRoomId,
        targetId: String,
        skillType: SkillType,
        activityType: ActivityType,
        isCorrect: Boolean,
        usedHint: Boolean,
        independentRead: Boolean,
        linkedLetterChar: String?,
        rewardClaimKey: String?,
        starsToAward: Int,
        completedStageKey: String?
    ) -> Unit
)

@Composable
fun ReadingCastleHostScreen(
    stars: Int,
    initialRoomId: ReadingRoomId?,
    lettersProgress: List<LetterProgressEntity>,
    skillProgress: List<SkillProgressEntity>,
    readingProgress: ReadingCastleProgressState,
    ttsArabicStatus: TtsArabicStatus,
    onNavigateBack: () -> Unit,
    onNavigateHome: () -> Unit,
    onPlayClip: (String, String?) -> Unit,
    onSpeakText: (String) -> Unit,
    onStopAudio: () -> Unit,
    onSaveRoomSession: (ReadingRoomId, String?, Int?) -> Unit,
    onRecordOutcome: (
        roomId: ReadingRoomId,
        targetId: String,
        skillType: SkillType,
        activityType: ActivityType,
        isCorrect: Boolean,
        usedHint: Boolean,
        independentRead: Boolean,
        linkedLetterChar: String?,
        rewardClaimKey: String?,
        starsToAward: Int,
        completedStageKey: String?
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeRoom by remember(initialRoomId) { mutableStateOf(initialRoomId) }

    val roomSummaries = remember(lettersProgress, skillProgress, readingProgress) {
        ArabicReadingEngine.computeRoomSummaries(lettersProgress, skillProgress, readingProgress)
    }

    DisposableEffect(Unit) {
        onDispose { onStopAudio() }
    }

    BackHandler(enabled = activeRoom != null) {
        onStopAudio()
        activeRoom = null
    }

    val callbacks = remember(onPlayClip, onSpeakText, onSaveRoomSession, onRecordOutcome) {
        ReadingRoomCallbacks(
            onPlayClip = onPlayClip,
            onSpeakText = onSpeakText,
            onSaveSession = onSaveRoomSession,
            onRecordOutcome = onRecordOutcome
        )
    }

    val reduceMotion = LocalReduceMotion.current

    AnimatedContent(
        targetState = activeRoom,
        transitionSpec = {
            if (reduceMotion) {
                EnterTransition.None togetherWith ExitTransition.None
            } else {
                fadeIn() togetherWith fadeOut()
            }
        },
        label = "reading_castle_room_transition",
        modifier = modifier.fillMaxSize()
    ) { room ->
        if (room == null) {
            ReadingCastleHubScreen(
                stars = stars,
                roomSummaries = roomSummaries,
                lastRoomId = readingProgress.currentRoomId,
                ttsArabicStatus = ttsArabicStatus,
                onNavigateBack = onNavigateBack,
                onOpenRoom = { chosen ->
                    onStopAudio()
                    onSaveRoomSession(chosen, null, null)
                    activeRoom = chosen
                },
                onPlayClip = onPlayClip
            )
        } else {
            ReadingRoomShell(
                room = room,
                stars = stars,
                readingProgress = readingProgress,
                ttsArabicStatus = ttsArabicStatus,
                onBackToHub = {
                    onStopAudio()
                    activeRoom = null
                },
                onHome = {
                    onStopAudio()
                    onNavigateHome()
                },
                onSpeakGuide = { guideText ->
                    onSpeakText(guideText)
                }
            ) { onFeedbackMessage, onTriggerHint ->
                when (room) {
                    ReadingRoomId.HARAKAT_ROOM -> HarakatRoomContent(
                        readingProgress = readingProgress,
                        ttsArabicStatus = ttsArabicStatus,
                        callbacks = callbacks,
                        onFeedback = onFeedbackMessage,
                        hintSignal = onTriggerHint
                    )
                    ReadingRoomId.MADD_ROOM -> MaddRoomContent(
                        readingProgress = readingProgress,
                        ttsArabicStatus = ttsArabicStatus,
                        callbacks = callbacks,
                        onFeedback = onFeedbackMessage,
                        hintSignal = onTriggerHint
                    )
                    ReadingRoomId.SYLLABLES_ROOM -> SyllablesRoomContent(
                        readingProgress = readingProgress,
                        ttsArabicStatus = ttsArabicStatus,
                        callbacks = callbacks,
                        onFeedback = onFeedbackMessage,
                        hintSignal = onTriggerHint
                    )
                    ReadingRoomId.WORDS_ROOM -> WordsRoomContent(
                        readingProgress = readingProgress,
                        ttsArabicStatus = ttsArabicStatus,
                        callbacks = callbacks,
                        onFeedback = onFeedbackMessage,
                        hintSignal = onTriggerHint
                    )
                    ReadingRoomId.SENTENCES_ROOM -> SentencesRoomContent(
                        readingProgress = readingProgress,
                        ttsArabicStatus = ttsArabicStatus,
                        callbacks = callbacks,
                        onFeedback = onFeedbackMessage,
                        hintSignal = onTriggerHint
                    )
                    ReadingRoomId.COMPREHENSION_ROOM -> ComprehensionRoomContent(
                        readingProgress = readingProgress,
                        ttsArabicStatus = ttsArabicStatus,
                        callbacks = callbacks,
                        onFeedback = onFeedbackMessage,
                        hintSignal = onTriggerHint
                    )
                }
            }
        }
    }
}

@Composable
private fun ReadingRoomShell(
    room: ReadingRoomId,
    stars: Int,
    readingProgress: ReadingCastleProgressState,
    ttsArabicStatus: TtsArabicStatus,
    onBackToHub: () -> Unit,
    onHome: () -> Unit,
    onSpeakGuide: (String) -> Unit,
    content: @Composable (
        onFeedbackMessage: (String, MascotMood) -> Unit,
        hintSignal: Int
    ) -> Unit
) {
    val accent = Color(room.accentHex)
    val recentErrors = readingProgress.errorsByRoom[room.id] ?: 0
    val defaultGuidance = ArabicReadingEngine.roboGuidanceMessage(room, recentErrors, ttsArabicStatus)
    var roboMessage by remember(room) { mutableStateOf(defaultGuidance) }
    var roboMood by remember(room) { mutableStateOf(MascotMood.HAPPY) }
    var hintClicks by remember(room) { mutableStateOf(0) }
    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxSize()) {
        HuroofiAnimatedBackground(variant = HuroofiBackgroundVariant.CASTLE_TWILIGHT)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Pinned Top Bar (always visible without scrolling)
            Row(
                modifier = Modifier
                    .widthIn(max = 780.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CircularIconButton3D(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        onClick = onBackToHub,
                        size = 48.dp,
                        backgroundColor = ButtonPurpleBottom,
                        shadowColor = ButtonPurpleShadow,
                        contentDescription = "الْعَوْدَةُ لِلْقَلْعَةِ",
                        testTag = "reading_room_back"
                    )
                    CircularIconButton3D(
                        icon = Icons.Default.Home,
                        onClick = onHome,
                        size = 48.dp,
                        backgroundColor = accent,
                        shadowColor = accent.copy(alpha = 0.7f),
                        contentDescription = "الرَّئِيسِيَّةُ",
                        testTag = "reading_room_home"
                    )
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CardWhite,
                    border = BorderStroke(2.dp, accent.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = room.titleAr,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepBlue,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ButtonGoldTop
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = TextDark, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "$stars", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = TextDark)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .widthIn(max = 780.dp)
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Robo Interactive Guidance + Hint Bar
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = CardWhite.copy(alpha = 0.96f),
                    border = BorderStroke(1.5.dp, accent.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HuroofiMascot(
                            companion = CharacterCompanion.ROBOT,
                            mood = roboMood,
                            size = 46.dp,
                            onClick = { onSpeakGuide(roboMessage) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = roboMessage,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDark,
                            lineHeight = 16.sp,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("reading_robo_message")
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        CircularIconButton3D(
                            icon = Icons.Default.HelpOutline,
                            onClick = {
                                hintClicks += 1
                                roboMood = MascotMood.HINTING
                            },
                            size = 48.dp,
                            backgroundColor = ButtonGoldTop,
                            shadowColor = ButtonGoldShadow,
                            iconTint = TextDark,
                            contentDescription = "تَلْمِيحٌ مِن رُوبُو",
                            testTag = "reading_room_hint_button"
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        CircularIconButton3D(
                            icon = Icons.Default.VolumeUp,
                            onClick = { onSpeakGuide(roboMessage) },
                            size = 48.dp,
                            backgroundColor = FreshGreen,
                            shadowColor = Color(0xFF15803D),
                            contentDescription = "اسْتِمَاعٌ لِلتَّوْجِيهِ",
                            testTag = "reading_room_speak_guide"
                        )
                    }
                }

                if (!ArabicReadingEngine.canScoreListeningExercise(context, room.roomAudioClipId, ttsArabicStatus)) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .testTag("reading_audio_offline_notice"),
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFFEF3C7),
                        border = BorderStroke(1.dp, Color(0xFFF59E0B))
                    ) {
                        Text(
                            text = "${ttsArabicStatus.labelAr} — يُمْكِنُكَ التَّعَلُّمُ بِالْقِرَاءَةِ وَالصُّوَرِ بِأَمَانٍ دُونَ أَيْ تَقْيِيمٍ سَمْعِيٍّ مُضَلِّلٍ.",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF92400E),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                content(
                    { msg, mood ->
                        roboMessage = msg
                        roboMood = mood
                    },
                    hintClicks
                )

                Spacer(modifier = Modifier.height(24.dp))
                Spacer(modifier = Modifier.navigationBarsPadding())
            }
        }
    }
}
