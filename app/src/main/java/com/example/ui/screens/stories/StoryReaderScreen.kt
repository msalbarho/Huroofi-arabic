package com.example.ui.screens.stories

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VolumeUp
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.ActiveAudioState
import com.example.audio.AudioCatalog
import com.example.audio.TtsArabicStatus
import com.example.engine.ActivityType
import com.example.engine.SkillType
import com.example.reading.ArabicReadingEngine
import com.example.story.StoryBookSpec
import com.example.story.StoryQuestionType
import com.example.story.StoryReadingMode
import com.example.ui.components.ButtonStyle3D
import com.example.ui.components.CircularIconButton3D
import com.example.ui.components.Huroofi3DButton
import com.example.ui.components.HuroofiAnimatedBackground
import com.example.ui.components.HuroofiBackgroundVariant
import com.example.ui.components.HuroofiGlossyStarRow
import com.example.ui.components.HuroofiPoseFigure
import com.example.ui.components.LearningMoment
import com.example.ui.components.HuroofiRewardChestGraphic
import com.example.ui.components.HuroofiStarCounter
import com.example.ui.components.HuroofiWoodHeaderBanner
import com.example.ui.components.MascotMood
import com.example.ui.components.StoryPageSceneStage
import com.example.ui.components.StoryVisualKeyIcon
import com.example.ui.theme.AmberDark
import com.example.ui.theme.ButtonGoldShadow
import com.example.ui.theme.ButtonGoldTop
import com.example.ui.theme.ButtonPurpleBottom
import com.example.ui.theme.ButtonPurpleShadow
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CheerfulRed
import com.example.ui.theme.CreamCardTop
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.GoldBevelMid
import com.example.ui.theme.LocalReduceMotion
import com.example.ui.theme.MintLight
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoryReaderScreen(
    story: StoryBookSpec,
    initialPageIndex: Int,
    initialReadingMode: StoryReadingMode,
    isFavorite: Boolean,
    stars: Int,
    ttsArabicStatus: TtsArabicStatus,
    canReturnToLibrary: Boolean,
    onBackToLibrary: () -> Unit,
    onNavigateBack: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onReadingModeChanged: (String, StoryReadingMode) -> Unit,
    onPageChanged: (String, Int) -> Unit,
    onWordTapped: (storyId: String, word: String, countsAsHint: Boolean) -> Unit,
    onPlayClip: (String, String?) -> Unit,
    onSpeakText: (String) -> Unit,
    onStopAudio: () -> Unit,
    onRecordQuestionAttempt: (
        attemptId: String,
        storyId: String,
        questionId: String,
        skillType: SkillType,
        activityType: ActivityType,
        isCorrect: Boolean,
        usedHint: Boolean,
        linkedLetterChar: String?,
        claimKey: String?,
        starsToAward: Int
    ) -> Unit,
    onCompleteStory: (
        story: StoryBookSpec,
        correctQuestionsCount: Int,
        totalQuestionsCount: Int,
        modeUsed: StoryReadingMode,
        hintsUsedInSession: Int
    ) -> Unit,
    modifier: Modifier = Modifier,
    activeAudioState: ActiveAudioState = ActiveAudioState(),
    onPauseAudio: () -> Unit = {},
    onResumeAudio: () -> Unit = {}
) {
    val reduceMotion = LocalReduceMotion.current
    val context = LocalContext.current

    var currentPageIndex by remember(story.id) {
        mutableIntStateOf(initialPageIndex.coerceIn(0, story.pages.lastIndex.coerceAtLeast(0)))
    }
    var readingMode by remember(story.id) { mutableStateOf(initialReadingMode) }
    var interactivePropTriggered by remember(story.id, currentPageIndex) { mutableStateOf(false) }
    var activeWordIndex by remember(story.id, currentPageIndex) { mutableStateOf<Int?>(null) }
    var roboHelperMessage by remember(story.id) { mutableStateOf<String?>(null) }

    // Comprehension Quiz state across story.questions
    var currentQuestionIdx by remember(story.id) { mutableIntStateOf(0) }
    var selectedMcqOption by remember(story.id, currentQuestionIdx) { mutableStateOf<Int?>(null) }
    var sequencePickedIds by remember(story.id, currentQuestionIdx) { mutableStateOf<List<String>>(emptyList()) }
    var questionHintShown by remember(story.id, currentQuestionIdx) { mutableStateOf(false) }
    var questionAnsweredCorrect by remember(story.id, currentQuestionIdx) { mutableStateOf(false) }
    var quizWrongCount by remember(story.id, currentQuestionIdx) { mutableIntStateOf(0) }
    var sessionHintsUsed by remember(story.id) { mutableIntStateOf(0) }
    var correctQuestionsCount by remember(story.id) { mutableIntStateOf(0) }
    var storyCompletedAllQuestions by remember(story.id) { mutableStateOf(false) }
    val sessionNonce = remember(story.id) { UUID.randomUUID().toString() }

    val currentPage = story.pages[currentPageIndex.coerceIn(0, story.pages.lastIndex)]
    var lastAutoSpokenKey by rememberSaveable(story.id) { mutableStateOf("") }

    BackHandler(enabled = canReturnToLibrary) {
        onStopAudio()
        onBackToLibrary()
    }

    LaunchedEffect(story.id, currentPageIndex, readingMode) {
        onPageChanged(story.id, currentPageIndex)
        val key = "${story.id}_${currentPageIndex}_${readingMode.id}"
        if (lastAutoSpokenKey != key) {
            lastAutoSpokenKey = key
            when (readingMode) {
                StoryReadingMode.READ_TO_ME -> onPlayClip(currentPage.audioClipId, currentPage.spokenAudioText)
                StoryReadingMode.READ_WITH_ME -> Unit // Guided reading: lets the child read and tap words without full-page auto-play
                StoryReadingMode.READ_MYSELF -> Unit // Independent mode does not auto-read the story aloud!
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { onStopAudio() }
    }

    val currentQuestion = story.questions.getOrNull(currentQuestionIdx)
    val accent = Color(story.themeColorHex)

    Box(modifier = modifier.fillMaxSize().testTag("story_reader_root")) {
        HuroofiAnimatedBackground(variant = HuroofiBackgroundVariant.CASTLE_TWILIGHT)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 14.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 820.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularIconButton3D(
                            icon = if (canReturnToLibrary) Icons.Default.LibraryBooks else Icons.AutoMirrored.Filled.ArrowBack,
                            onClick = {
                                onStopAudio()
                                if (canReturnToLibrary) onBackToLibrary() else onNavigateBack()
                            },
                            size = 48.dp,
                            backgroundColor = ButtonPurpleBottom,
                            shadowColor = ButtonPurpleShadow,
                            contentDescription = if (canReturnToLibrary) "الْعَوْدَةُ لِلْمَكْتَبَةِ" else "رُجُوعٌ",
                            testTag = if (canReturnToLibrary) "stories_back_to_library" else "stories_back"
                        )

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .shadow(4.dp, CircleShape)
                                .clip(CircleShape)
                                .background(CardWhite)
                                .border(1.5.dp, if (isFavorite) CheerfulRed else SkyBlueLight, CircleShape)
                                .clickable(role = Role.Button) { onToggleFavorite(story.id) }
                                .testTag("story_reader_favorite"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "الْمُفَضَّلَةُ",
                                tint = if (isFavorite) CheerfulRed else DeepBlue,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    HuroofiWoodHeaderBanner(
                        title = story.titleAr,
                        subtitle = "صَفْحَةُ ${currentPageIndex + 1} / ${story.pages.size}",
                        fontSize = 13,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                    )

                    HuroofiStarCounter(stars = stars)
                }

                // Reading Mode Selector (3 Pedgogical Modes: اقْرَأْ لِي | اقْرَأْ مَعِي | أَقْرَأُ بِنَفْسِي)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StoryReadingMode.values().forEach { mode ->
                        val active = readingMode == mode
                        val tag = when (mode) {
                            StoryReadingMode.READ_TO_ME -> "story_mode_read_to_me"
                            StoryReadingMode.READ_WITH_ME -> "story_mode_read_with_me"
                            StoryReadingMode.READ_MYSELF -> "story_mode_read_myself"
                        }
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(role = Role.Button) {
                                    readingMode = mode
                                    onReadingModeChanged(story.id, mode)
                                    val instrClip = when (mode) {
                                        StoryReadingMode.READ_TO_ME -> "instruction_story_read_to_me"
                                        StoryReadingMode.READ_WITH_ME -> "instruction_story_read_with_me"
                                        StoryReadingMode.READ_MYSELF -> "instruction_story_read_myself"
                                    }
                                    onPlayClip(instrClip, AudioCatalog.getClip(instrClip)?.arabicScriptWithTashkeel)
                                }
                                .testTag(tag),
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) DeepPurple else CardWhite,
                            border = BorderStroke(1.5.dp, if (active) ButtonGoldTop else SkyBlueLight)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                                Text(
                                    text = mode.titleAr,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (active) CardWhite else DeepBlue,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Animated Book Page Container
                AnimatedContent(
                    targetState = currentPageIndex,
                    transitionSpec = {
                        if (reduceMotion) {
                            EnterTransition.None togetherWith ExitTransition.None
                        } else {
                            (fadeIn() + slideInHorizontally { if (targetState > initialState) -80 else 80 }) togetherWith
                                (fadeOut() + slideOutHorizontally { if (targetState > initialState) 80 else -80 })
                        }
                    },
                    label = "story_page_flip"
                ) { pageIdx ->
                    val page = story.pages[pageIdx.coerceIn(0, story.pages.lastIndex)]
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(10.dp, RoundedCornerShape(28.dp))
                            .border(2.5.dp, GoldBevelMid, RoundedCornerShape(28.dp)),
                        shape = RoundedCornerShape(28.dp),
                        color = CreamCardTop
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // 2.5D Interactive Illustrated Scene (Discovery Only)
                            StoryPageSceneStage(
                                page = page,
                                storyTitle = story.titleAr,
                                interactiveTriggered = interactivePropTriggered,
                                onInteractiveTap = {
                                    interactivePropTriggered = !interactivePropTriggered
                                    if (page.soundDescriptionAr.isNotBlank()) {
                                        roboHelperMessage = page.soundDescriptionAr
                                    }
                                }
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // High-contrast Vocalized Story Text Card
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                color = CardWhite,
                                border = BorderStroke(1.5.dp, GoldBevelMid.copy(alpha = 0.7f))
                            ) {
                                Text(
                                    text = page.textAr,
                                    fontSize = 23.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DeepBlue,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 36.sp,
                                    modifier = Modifier
                                        .padding(horizontal = 14.dp, vertical = 14.dp)
                                        .testTag("story_page_text")
                                )
                            }

                            // Interactive Tappable Words Bar (for Guided or Self-Help Word Tap)
                            if (readingMode != StoryReadingMode.READ_TO_ME && page.tappableWords.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = if (readingMode == StoryReadingMode.READ_MYSELF) {
                                        "اضْغَطْ عَلَى أَيِّ كَلِمَةٍ فَقَطْ إِذَا احْتَجْتَ لِسَمَاعِ نُطْقِهَا:"
                                    } else {
                                        "اضْغَطْ عَلَى الْكَلِمَاتِ لِتَقْرَأَهَا مَعَ الصَّوْتِ:"
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepPurple
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    page.tappableWords.forEachIndexed { wIdx, word ->
                                        val isActiveWord = activeWordIndex == wIdx
                                        Surface(
                                            modifier = Modifier
                                                .height(48.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable(role = Role.Button) {
                                                    activeWordIndex = wIdx
                                                    onPlayClip(AudioCatalog.resolveWordClipId(word), word)
                                                    val countsAsHint = readingMode == StoryReadingMode.READ_MYSELF
                                                    if (countsAsHint) {
                                                        sessionHintsUsed += 1
                                                    }
                                                    onWordTapped(story.id, word, countsAsHint)
                                                }
                                                .testTag("story_word_chip_$wIdx"),
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (isActiveWord) ButtonGoldTop else MintLight.copy(alpha = 0.7f),
                                            border = BorderStroke(1.5.dp, if (isActiveWord) DeepPurple else FreshGreen.copy(alpha = 0.5f))
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier.padding(horizontal = 12.dp)
                                            ) {
                                                Text(
                                                    text = word,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = DeepBlue
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Replay Page Audio & Gentle Robo Helper Row (>= 48dp touch targets)
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(24.dp))
                                        .clickable(role = Role.Button) {
                                            onPlayClip(page.audioClipId, page.spokenAudioText)
                                        }
                                        .testTag("story_replay_audio"),
                                    shape = RoundedCornerShape(24.dp),
                                    color = ButtonGoldTop,
                                    shadowElevation = 4.dp,
                                    border = BorderStroke(2.dp, CardWhite)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.VolumeUp,
                                            contentDescription = "اسْتَمِعْ لِلصَّفْحَةِ",
                                            tint = TextDark,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Text(
                                            text = "اسْتَمِعْ",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = TextDark
                                        )
                                    }
                                }

                                if (activeAudioState.isPlayingInstruction || activeAudioState.isPaused) {
                                    Surface(
                                        modifier = Modifier
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(24.dp))
                                            .clickable(role = Role.Button) {
                                                if (activeAudioState.isPaused) onResumeAudio() else onPauseAudio()
                                            }
                                            .testTag("story_pause_resume_audio"),
                                        shape = RoundedCornerShape(24.dp),
                                        color = if (activeAudioState.isPaused) FreshGreen else MintLight,
                                        shadowElevation = 3.dp,
                                        border = BorderStroke(1.5.dp, CardWhite)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (activeAudioState.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                                                contentDescription = if (activeAudioState.isPaused) "مُتَابَعَةُ الْقِرَاءَةِ" else "إِيقَافٌ مُؤَقَّتٌ",
                                                tint = if (activeAudioState.isPaused) CardWhite else DeepBlue,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = if (activeAudioState.isPaused) "تَشْغِيلٌ" else "إِيقَافٌ",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (activeAudioState.isPaused) CardWhite else DeepBlue
                                            )
                                        }
                                    }
                                }

                                Surface(
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(24.dp))
                                        .clickable(role = Role.Button) {
                                            val focusMsg = page.sceneSpec.focusLetterChar?.let {
                                                "مُلَاحَظَةُ رُوبُو: ابْحَثْ عَنْ حَرْفِ ($it) فِي الصَّفْحَةِ!"
                                            } ?: "رُوبُو يُشَجِّعُكَ: اقْرَأْ بِهُدُوءٍ وَاسْتَمْتِعْ بِالصُّورَةِ!"
                                            roboHelperMessage = focusMsg
                                            onSpeakText(focusMsg)
                                        }
                                        .testTag("story_robo_help"),
                                    shape = RoundedCornerShape(24.dp),
                                    color = SkyBlueLight,
                                    border = BorderStroke(1.5.dp, CardWhite)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.HelpOutline,
                                            contentDescription = "مُسَاعَدَةُ رُوبُو",
                                            tint = DeepBlue,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = "رُوبُو",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = DeepBlue
                                        )
                                    }
                                }
                            }

                            if (roboHelperMessage != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(0xFFEEF2FF),
                                    border = BorderStroke(1.dp, DeepPurple.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = roboHelperMessage.orEmpty(),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepBlue,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Page Navigation Row (Preserves exact legacy testTags story_prev_page / story_next_page)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularIconButton3D(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        onClick = {
                            if (currentPageIndex > 0) {
                                roboHelperMessage = null
                                currentPageIndex -= 1
                            }
                        },
                        size = 50.dp,
                        backgroundColor = if (currentPageIndex > 0) ButtonPurpleBottom else Color(0xFFCBD5E1),
                        shadowColor = if (currentPageIndex > 0) ButtonPurpleShadow else Color(0xFF94A3B8),
                        contentDescription = "الصَّفْحَةُ السَّابِقَةُ",
                        debounceMs = 0L,
                        testTag = "story_prev_page"
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        story.pages.forEachIndexed { idx, _ ->
                            val activeDot = idx == currentPageIndex
                            Box(
                                modifier = Modifier
                                    .size(if (activeDot) 12.dp else 8.dp)
                                    .clip(CircleShape)
                                    .background(if (activeDot) DeepPurple else SkyBlueLight)
                            )
                        }
                    }

                    CircularIconButton3D(
                        icon = Icons.AutoMirrored.Filled.ArrowForward,
                        onClick = {
                            if (currentPageIndex < story.pages.lastIndex) {
                                roboHelperMessage = null
                                currentPageIndex += 1
                            }
                        },
                        size = 50.dp,
                        backgroundColor = if (currentPageIndex < story.pages.lastIndex) ButtonPurpleBottom else Color(0xFFCBD5E1),
                        shadowColor = if (currentPageIndex < story.pages.lastIndex) ButtonPurpleShadow else Color(0xFF94A3B8),
                        contentDescription = "الصَّفْحَةُ التَّالِيَةُ",
                        debounceMs = 0L,
                        testTag = "story_next_page"
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // End-of-Story Multi-Question Comprehension Section
                if (currentPageIndex == story.pages.lastIndex && story.questions.isNotEmpty()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(8.dp, RoundedCornerShape(26.dp))
                            .testTag("story_comprehension_section"),
                        shape = RoundedCornerShape(26.dp),
                        color = CardWhite,
                        border = BorderStroke(2.dp, MintLight)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (storyCompletedAllQuestions) {
                                HuroofiGlossyStarRow(earnedCount = 3, totalCount = 3, starSize = 26.dp)
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    HuroofiPoseFigure(
                                        moment = LearningMoment.ACHIEVEMENT,
                                        mood = MascotMood.CELEBRATING,
                                        height = 108.dp
                                    )
                                    HuroofiRewardChestGraphic(
                                        isOpen = true,
                                        modifier = Modifier.size(64.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "أَحْسَنْتَ! أَكْمَلْتَ قِصَّةَ: ${story.titleAr}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DarkGreen,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.testTag("story_completion_banner")
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = when {
                                        readingMode == StoryReadingMode.READ_MYSELF && sessionHintsUsed == 0 ->
                                            "قِرَاءَةٌ مُسْتَقِلَّةٌ رَائِعَةٌ وَفَهْمٌ كَامِلٌ! أَضَفْتَ مُفْرَدَاتٍ جَدِيدَةً لِأَلْعَابِكَ."
                                        readingMode == StoryReadingMode.READ_TO_ME ->
                                            "اسْتِمَاعٌ وَفَهْمٌ جَمِيلٌ! جَرِّبِ الْآنَ وَضْعَ (اقْرَأْ مَعِي) أَوْ (أَقْرَأُ بِنَفْسِي)."
                                        else ->
                                            "تَقَدُّمٌ جَمِيلٌ فِي الْقِرَاءَةِ الْمُوَجَّهَةِ! حَاوِلْ مَرَّةً قَادِمَةً بِلَا تَلْمِيحَاتٍ."
                                    },
                                    fontSize = 13.sp,
                                    color = TextDark,
                                    textAlign = TextAlign.Center
                                )
                                if (canReturnToLibrary) {
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Huroofi3DButton(
                                        text = "عَوْدَةٌ إِلَى مَكْتَبَةِ الْقِصَصِ",
                                        icon = Icons.Default.LibraryBooks,
                                        onClick = onBackToLibrary,
                                        style = ButtonStyle3D.GREEN,
                                        fontSize = 14,
                                        height = 54.dp,
                                        modifier = Modifier.fillMaxWidth(),
                                        testTag = "story_completed_back_library"
                                    )
                                }
                            } else if (currentQuestion != null) {
                                val q = currentQuestion
                                val audioOfflineBlocked = q.requiresAudioVerification &&
                                    !ArabicReadingEngine.canScoreListeningExercise(context, q.audioClipId, ttsArabicStatus)

                                if (audioOfflineBlocked) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = Color(0xFFFEF3C7),
                                        border = BorderStroke(1.dp, ButtonGoldTop),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 8.dp)
                                            .testTag("story_audio_offline_notice")
                                    ) {
                                        Text(
                                            text = "صَوْتُ السُّؤَالِ غَيْرُ مُؤَهَّلٍ لِلتَّقْيِيمِ السَّمْعِيِّ حَالِيًّا — يُمْكِنُكَ قِرَاءَةُ السُّؤَالِ وَالْإِجَابَةُ بِحُرِّيَّةٍ.",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AmberDark,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        HuroofiPoseFigure(
                                            moment = LearningMoment.EXERCISE,
                                            mood = if (questionAnsweredCorrect) MascotMood.CELEBRATING else MascotMood.THINKING,
                                            height = 88.dp
                                        )
                                        Column {
                                            Text(
                                                text = "سُؤَالُ الْفَهْمِ (${currentQuestionIdx + 1} / ${story.questions.size})",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = DeepPurple
                                            )
                                            Text(
                                                text = q.type.labelAr,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = DarkGreen
                                            )
                                        }
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .background(ButtonGoldTop.copy(alpha = 0.28f))
                                                .clickable(role = Role.Button) {
                                                    onPlayClip(q.audioClipId, q.spokenPromptAr)
                                                }
                                                .testTag("story_question_speak"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.VolumeUp,
                                                contentDescription = "سَمَاعُ السُّؤَالِ",
                                                tint = TextDark,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }

                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .background(SkyBlueLight.copy(alpha = 0.5f))
                                                .clickable(role = Role.Button) {
                                                    if (!questionHintShown) {
                                                        questionHintShown = true
                                                        sessionHintsUsed += 1
                                                    }
                                                    onSpeakText(q.hintAr)
                                                }
                                                .testTag("story_question_hint_button"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.HelpOutline,
                                                contentDescription = "تَلْمِيحٌ",
                                                tint = DeepBlue,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = q.promptAr,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DeepBlue,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.testTag("story_question_prompt")
                                )

                                if (questionHintShown) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = Color(0xFFFEF3C7),
                                        border = BorderStroke(1.dp, ButtonGoldTop),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "تَلْمِيحٌ: ${q.hintAr}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextDark,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                val mappedSkill = when (readingMode) {
                                    StoryReadingMode.READ_TO_ME -> SkillType.LISTENING_COMPREHENSION
                                    StoryReadingMode.READ_WITH_ME -> SkillType.READING_COMPREHENSION
                                    StoryReadingMode.READ_MYSELF -> SkillType.READING_COMPREHENSION
                                }
                                val mappedActivity = when (readingMode) {
                                    StoryReadingMode.READ_TO_ME -> ActivityType.STORY_LISTENING
                                    StoryReadingMode.READ_WITH_ME -> ActivityType.STORY_GUIDED_READING
                                    StoryReadingMode.READ_MYSELF -> ActivityType.STORY_INDEPENDENT_READING
                                }

                                if (q.type == StoryQuestionType.SEQUENCE_ORDER) {
                                    // Display selected order slots
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        q.sequenceExpectedIds.forEachIndexed { sIdx, _ ->
                                            val pickedId = sequencePickedIds.getOrNull(sIdx)
                                            val pickedOpt = q.options.firstOrNull { it.id == pickedId }
                                            Surface(
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(14.dp),
                                                color = if (pickedOpt != null) MintLight else Color(0xFFF1F5F9),
                                                border = BorderStroke(1.5.dp, if (pickedOpt != null) FreshGreen else SkyBlueLight)
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(8.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    Text(
                                                        text = "${sIdx + 1}",
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = DeepPurple
                                                    )
                                                    Text(
                                                        text = pickedOpt?.labelAr ?: "؟",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = DeepBlue,
                                                        textAlign = TextAlign.Center,
                                                        maxLines = 2
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Shuffled deterministic scene cards for ordering
                                    val shuffledOpts = remember(q.id) {
                                        q.options.sortedBy { it.labelAr.hashCode() }
                                    }
                                    shuffledOpts.forEach { opt ->
                                        val alreadyPicked = opt.id in sequencePickedIds
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .clickable(enabled = !questionAnsweredCorrect && !alreadyPicked, role = Role.Button) {
                                                    val nextPicked = sequencePickedIds + opt.id
                                                    sequencePickedIds = nextPicked
                                                    if (nextPicked.size == q.sequenceExpectedIds.size) {
                                                        val isOrderCorrect = nextPicked == q.sequenceExpectedIds
                                                        val usedAnyHint = questionHintShown || (readingMode != StoryReadingMode.READ_MYSELF)
                                                        if (isOrderCorrect) {
                                                            questionAnsweredCorrect = true
                                                            correctQuestionsCount += 1
                                                            onRecordQuestionAttempt(
                                                                "sq_${q.id}_${sessionNonce}_ok",
                                                                story.id,
                                                                q.id,
                                                                mappedSkill,
                                                                mappedActivity,
                                                                true,
                                                                questionHintShown || sessionHintsUsed > 0,
                                                                story.prerequisiteLetters.firstOrNull(),
                                                                if (!questionHintShown) "story_quiz_${story.id}_${q.id}" else null,
                                                                if (!questionHintShown) 3 else 0
                                                            )
                                                            onSpeakText("تَرْتِيبٌ مُتْقَنٌ وَرَائِعٌ!")
                                                        } else {
                                                            quizWrongCount += 1
                                                            onRecordQuestionAttempt(
                                                                "sq_${q.id}_${sessionNonce}_err_$quizWrongCount",
                                                                story.id,
                                                                q.id,
                                                                mappedSkill,
                                                                mappedActivity,
                                                                false,
                                                                usedAnyHint,
                                                                null,
                                                                null,
                                                                0
                                                            )
                                                            onSpeakText("حَاوِلْ تَرْتِيبَهَا مَرَّةً أُخْرَى بِهُدُوءٍ!")
                                                            sequencePickedIds = emptyList()
                                                        }
                                                    }
                                                }
                                                .testTag("story_seq_option_${opt.id}"),
                                            shape = RoundedCornerShape(16.dp),
                                            color = if (alreadyPicked) MintLight else SkyBlueLight.copy(alpha = 0.4f),
                                            border = BorderStroke(1.5.dp, if (alreadyPicked) FreshGreen else SkyBlueLight)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                StoryVisualKeyIcon(
                                                    visualKey = opt.visualKey,
                                                    contentDescription = opt.labelAr,
                                                    modifier = Modifier.size(40.dp)
                                                )
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Text(
                                                    text = opt.labelAr,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = DeepBlue
                                                )
                                            }
                                        }
                                    }

                                    if (sequencePickedIds.isNotEmpty() && !questionAnsweredCorrect) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Surface(
                                            modifier = Modifier
                                                .height(48.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable(role = Role.Button) { sequencePickedIds = emptyList() }
                                                .testTag("story_seq_reset"),
                                            shape = RoundedCornerShape(14.dp),
                                            color = Color(0xFFF1F5F9)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 14.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.Default.Refresh, contentDescription = null, tint = DeepBlue, modifier = Modifier.size(18.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("إِعَادَةُ التَّرْتِيبِ", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DeepBlue)
                                            }
                                        }
                                    }
                                } else {
                                    // Standard Visual + Text MCQ Options
                                    q.options.forEachIndexed { optIdx, opt ->
                                        val isChosen = selectedMcqOption == optIdx
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .clickable(enabled = !questionAnsweredCorrect, role = Role.Button) {
                                                    selectedMcqOption = optIdx
                                                    if (opt.isCorrect) {
                                                        questionAnsweredCorrect = true
                                                        correctQuestionsCount += 1
                                                        onRecordQuestionAttempt(
                                                            "sq_${q.id}_${sessionNonce}_ok",
                                                            story.id,
                                                            q.id,
                                                            mappedSkill,
                                                            mappedActivity,
                                                            true,
                                                            questionHintShown || sessionHintsUsed > 0,
                                                            story.prerequisiteLetters.firstOrNull(),
                                                            if (!questionHintShown) "story_quiz_${story.id}_${q.id}" else null,
                                                            if (!questionHintShown) 3 else 0
                                                        )
                                                        onSpeakText("إِجَابَةٌ صَحِيحَةٌ! أَنْتَ قَارِئٌ ذَكِيٌّ!")
                                                    } else {
                                                        quizWrongCount += 1
                                                        onRecordQuestionAttempt(
                                                            "sq_${q.id}_${sessionNonce}_err_$quizWrongCount",
                                                            story.id,
                                                            q.id,
                                                            mappedSkill,
                                                            mappedActivity,
                                                            false,
                                                            questionHintShown,
                                                            null,
                                                            null,
                                                            0
                                                        )
                                                        onSpeakText("حَاوِلْ مَرَّةً أُخْرَى يَا بَطَل!")
                                                    }
                                                }
                                                .testTag("story_quiz_option_$optIdx"),
                                            shape = RoundedCornerShape(16.dp),
                                            color = when {
                                                isChosen && opt.isCorrect -> MintLight
                                                isChosen && !opt.isCorrect -> CheerfulRed.copy(alpha = 0.14f)
                                                else -> SkyBlueLight.copy(alpha = 0.4f)
                                            },
                                            border = BorderStroke(
                                                width = if (isChosen) 2.5.dp else 1.5.dp,
                                                color = when {
                                                    isChosen && opt.isCorrect -> FreshGreen
                                                    isChosen && !opt.isCorrect -> CheerfulRed
                                                    else -> SkyBlueLight
                                                }
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                StoryVisualKeyIcon(
                                                    visualKey = opt.visualKey,
                                                    contentDescription = opt.labelAr,
                                                    modifier = Modifier.size(44.dp)
                                                )
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Text(
                                                    text = opt.labelAr,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = if (isChosen && opt.isCorrect) DarkGreen else TextDark,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                if (isChosen && opt.isCorrect) {
                                                    Icon(
                                                        imageVector = Icons.Default.CheckCircle,
                                                        contentDescription = null,
                                                        tint = FreshGreen,
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                if (questionAnsweredCorrect) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    val isLastQuestion = currentQuestionIdx >= story.questions.lastIndex
                                    Huroofi3DButton(
                                        text = if (isLastQuestion) "إِنْهَاءُ الْقِصَّةِ وَاسْتِلَامُ الْوِسَامِ" else "السُّؤَالُ التَّالِي",
                                        icon = Icons.Default.CheckCircle,
                                        onClick = {
                                            if (isLastQuestion) {
                                                storyCompletedAllQuestions = true
                                                onCompleteStory(
                                                    story,
                                                    correctQuestionsCount.coerceAtLeast(1),
                                                    story.questions.size,
                                                    readingMode,
                                                    sessionHintsUsed
                                                )
                                            } else {
                                                currentQuestionIdx += 1
                                            }
                                        },
                                        style = ButtonStyle3D.GREEN,
                                        fontSize = 14,
                                        height = 52.dp,
                                        modifier = Modifier.fillMaxWidth(),
                                        testTag = "story_question_next_button"
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                Spacer(modifier = Modifier.navigationBarsPadding())
            }
        }
    }
}
