package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.QuestionMark
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TouchApp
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioCatalog
import com.example.data.local.LetterProgressEntity
import com.example.data.model.ArabicCurriculum
import com.example.data.model.CharacterCompanion
import com.example.data.model.LetterItem
import com.example.engine.ActivityType
import com.example.engine.LearningEngine
import com.example.engine.SkillType
import com.example.ui.components.ButtonStyle3D
import com.example.ui.components.CircularIconButton3D
import com.example.ui.components.Huroofi3DButton
import com.example.ui.components.HuroofiAdventureCard
import com.example.ui.components.HuroofiAnimatedBackground
import com.example.ui.components.HuroofiBackgroundVariant
import com.example.ui.components.HuroofiCartoonIllustration
import com.example.ui.components.HuroofiMascot
import com.example.ui.components.HuroofiStarCounter
import com.example.ui.components.MascotMood
import com.example.ui.theme.ButtonGoldShadow
import com.example.ui.theme.ButtonGoldTop
import com.example.ui.theme.ButtonPurpleBottom
import com.example.ui.theme.ButtonPurpleShadow
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CheerfulRed
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.LilacLight
import com.example.ui.theme.LocalReduceMotion
import com.example.ui.theme.MintLight
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark
import kotlinx.coroutines.launch
import java.util.UUID

@Composable
fun LetterLearningScreen(
    currentLetterIndex: Int,
    stars: Int,
    onNavigateBack: () -> Unit,
    onNavigateHome: () -> Unit,
    onNextLetter: () -> Unit,
    onPreviousLetter: () -> Unit,
    onSelectLetter: (Int) -> Unit,
    onOpenTracing: (Int) -> Unit,
    onSpeak: (String) -> Unit,
    onRecordQuizAttempt: (
        attemptId: String,
        targetChar: String,
        skillType: SkillType,
        activityType: ActivityType,
        isCorrect: Boolean,
        claimKey: String?
    ) -> Unit,
    onOpenPronunciation: (Int) -> Unit = {},
    onPlayClip: (String, String?) -> Unit = { _, fallback -> if (fallback != null) onSpeak(fallback) },
    onStopAudio: () -> Unit = {},
    lettersProgress: List<LetterProgressEntity> = emptyList(),
    modifier: Modifier = Modifier
) {
    val safeIndex = currentLetterIndex.coerceIn(0, ArabicCurriculum.letters.lastIndex)
    val letter: LetterItem = ArabicCurriculum.letters[safeIndex]
    val bundle = remember(letter.char) { AudioCatalog.getLetterBundle(letter.char) }
    val reduceMotion = LocalReduceMotion.current
    val letterBounce = remember { Animatable(1f) }
    val imageBounce = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    var selectedHarakatIndex by remember { mutableIntStateOf(0) }
    var showQuizDialog by remember { mutableStateOf(false) }
    var spokenLetterOnce by rememberSaveable(letter.char) { mutableStateOf(false) }

    val progressByChar = remember(lettersProgress) {
        lettersProgress.associateBy { it.char }
    }

    LaunchedEffect(safeIndex) {
        if (!reduceMotion) {
            letterBounce.animateTo(1.18f, tween(140, easing = FastOutSlowInEasing))
            letterBounce.animateTo(1f, tween(140, easing = FastOutSlowInEasing))
        }
        if (!spokenLetterOnce) {
            spokenLetterOnce = true
            if (bundle != null) {
                onPlayClip(bundle.nameClipId, "${letter.name}... ${letter.word}")
            } else {
                onSpeak("${letter.name}... ${letter.char}... ${letter.word}")
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { onStopAudio() }
    }

    Box(modifier = modifier.fillMaxSize()) {
        HuroofiAnimatedBackground(variant = HuroofiBackgroundVariant.MEADOW_ISLAND)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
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
                    CircularIconButton3D(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        onClick = onNavigateBack,
                        size = 48.dp,
                        backgroundColor = ButtonPurpleBottom,
                        shadowColor = ButtonPurpleShadow,
                        contentDescription = "رُجُوعٌ",
                        testTag = "learn_back_button"
                    )

                    HuroofiStarCounter(stars = stars)

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = CardWhite.copy(alpha = 0.94f),
                            shadowElevation = 2.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(modifier = Modifier.size(20.dp)) {
                                    HuroofiCartoonIllustration(
                                        key = "crown",
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxSize(),
                                        preferPhoto = false
                                    )
                                }
                                Text(
                                    text = "${safeIndex + 1} / ${ArabicCurriculum.letters.size}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DeepPurple
                                )
                            }
                        }
                    }

                    CircularIconButton3D(
                        icon = Icons.Default.Home,
                        onClick = onNavigateHome,
                        size = 48.dp,
                        backgroundColor = ButtonPurpleBottom,
                        shadowColor = ButtonPurpleShadow,
                        contentDescription = "الرَّئِيسِيَّةُ",
                        testTag = "learn_home_button"
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Main Interactive Storybook Frame
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(10.dp, RoundedCornerShape(32.dp))
                        .border(4.dp, CardWhite, RoundedCornerShape(32.dp)),
                    shape = RoundedCornerShape(32.dp),
                    color = CardWhite.copy(alpha = 0.96f)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Center Stage: Cartoon Illustration Card + Sculpted Big Letter Card
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Cartoon Animal/Object Illustration Card
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(156.dp)
                                    .scale(imageBounce.value)
                                    .clip(RoundedCornerShape(26.dp))
                                    .border(3.dp, SkyBlueLight, RoundedCornerShape(26.dp))
                                    .clickable {
                                        if (!reduceMotion) {
                                            scope.launch {
                                                imageBounce.animateTo(1.08f, tween(110))
                                                imageBounce.animateTo(1f, tween(140))
                                            }
                                        }
                                        onSpeak("${letter.word}... ${letter.englishTranslation}")
                                    },
                                shape = RoundedCornerShape(26.dp),
                                color = CreamWhite,
                                shadowElevation = 4.dp
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    HuroofiCartoonIllustration(
                                        key = letter.drawableResName.ifBlank { letter.char },
                                        contentDescription = letter.word,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(if (letter.drawableResName.isBlank()) 16.dp else 0.dp),
                                        preferPhoto = true
                                    )

                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = CardWhite.copy(alpha = 0.90f),
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(bottom = 6.dp)
                                    ) {
                                        Text(
                                            text = letter.englishTranslation,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DeepBlue,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            // Big Letter Card + Audio Speaker
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(156.dp)
                                    .clip(RoundedCornerShape(26.dp))
                                    .border(
                                        width = 3.dp,
                                        color = Color(letter.accentColor).copy(alpha = 0.65f),
                                        shape = RoundedCornerShape(26.dp)
                                    )
                                    .clickable {
                                        onSpeak("${letter.char}... ${letter.name}")
                                    }
                                    .testTag("letter_big_card"),
                                shape = RoundedCornerShape(26.dp),
                                color = CardWhite,
                                shadowElevation = 6.dp
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(CardWhite, Color(letter.accentColor).copy(alpha = 0.08f))
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    // Speaker Gold Button (>= 48dp touch target)
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(ButtonGoldTop)
                                            .border(2.dp, CardWhite, CircleShape)
                                            .clickable {
                                                if (bundle != null) {
                                                    onPlayClip(bundle.nameClipId, "${letter.name}... ${letter.char}")
                                                } else {
                                                    onSpeak("${letter.char}... ${letter.name}")
                                                }
                                            }
                                            .testTag("learn_speaker_replay"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.VolumeUp,
                                            contentDescription = "اسْمَعِ الْحَرْفَ",
                                            tint = TextDark,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }

                                    Text(
                                        text = letter.char,
                                        fontSize = 74.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = CheerfulRed,
                                        modifier = Modifier.scale(letterBounce.value)
                                    )

                                    Icon(
                                        imageVector = Icons.Default.TouchApp,
                                        contentDescription = null,
                                        tint = DeepBlue.copy(alpha = 0.45f),
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(8.dp)
                                            .size(20.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Diacritized Word Pill Highlighting Target Letter
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth(0.90f)
                                .clip(RoundedCornerShape(24.dp))
                                .border(2.5.dp, SkyBlueLight, RoundedCornerShape(24.dp))
                                .clickable { onSpeak(letter.word) },
                            shape = RoundedCornerShape(24.dp),
                            color = CardWhite,
                            shadowElevation = 4.dp
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                val annotatedString = buildAnnotatedString {
                                    val wordText = letter.word
                                    val targetChar = letter.char
                                    val index = wordText.indexOf(targetChar)
                                    if (index >= 0) {
                                        append(wordText.substring(0, index))
                                        withStyle(style = SpanStyle(color = CheerfulRed, fontWeight = FontWeight.ExtraBold)) {
                                            append(targetChar)
                                        }
                                        append(wordText.substring(index + targetChar.length))
                                    } else {
                                        append(wordText)
                                    }
                                }

                                Text(
                                    text = annotatedString,
                                    fontSize = 34.sp,
                                    lineHeight = 46.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextDark,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Previous / Current Letter Name / Next Bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularIconButton3D(
                                icon = Icons.AutoMirrored.Filled.ArrowBack,
                                onClick = onPreviousLetter,
                                size = 50.dp,
                                backgroundColor = ButtonPurpleBottom,
                                shadowColor = ButtonPurpleShadow,
                                contentDescription = "الْحَرْفُ السَّابِقُ",
                                testTag = "prev_letter_button"
                            )

                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = LilacLight,
                                modifier = Modifier
                                    .border(1.5.dp, ButtonPurpleBottom.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                                    .clickable { onSpeak(letter.name) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    HuroofiMascot(
                                        companion = CharacterCompanion.ROBOT,
                                        mood = MascotMood.TALKING,
                                        size = 32.dp
                                    )
                                    Text(
                                        text = "حَرْفُ ${letter.name}",
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = DeepPurple
                                    )
                                }
                            }

                            CircularIconButton3D(
                                icon = Icons.AutoMirrored.Filled.ArrowForward,
                                onClick = onNextLetter,
                                size = 50.dp,
                                backgroundColor = ButtonPurpleBottom,
                                shadowColor = ButtonPurpleShadow,
                                contentDescription = "الْحَرْفُ التَّالِي",
                                testTag = "next_letter_button"
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Harakat Quick Sound Board
                HuroofiAdventureCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentColor = SkyBlue
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.MusicNote,
                                contentDescription = null,
                                tint = DeepBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "أَصْوَاتُ الْحَرْفِ مَعَ الْحَرَكَاتِ",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepBlue
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            letter.harakat.forEachIndexed { idx, harakatItem ->
                                val isSelected = selectedHarakatIndex == idx
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(62.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (isSelected) FreshGreen else SkyBlueLight.copy(alpha = 0.45f))
                                        .border(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = if (isSelected) ButtonGoldTop else SkyBlue.copy(alpha = 0.35f),
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .clickable {
                                            selectedHarakatIndex = idx
                                            val harakatClip = when (idx) {
                                                0 -> bundle?.fathaClipId
                                                1 -> bundle?.dammaClipId
                                                2 -> bundle?.kasraClipId
                                                else -> bundle?.sukunExampleClipId
                                            }
                                            if (harakatClip != null) {
                                                onPlayClip(harakatClip, "${harakatItem.phonetic}... ${harakatItem.exampleWord}")
                                            } else {
                                                onSpeak("${harakatItem.phonetic}... ${harakatItem.name}... ${harakatItem.example}")
                                            }
                                        }
                                        .testTag("harakat_tab_$idx"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = harakatItem.phonetic,
                                            fontSize = 21.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isSelected) CardWhite else DeepBlue
                                        )
                                        Text(
                                            text = harakatItem.name,
                                            fontSize = 10.sp,
                                            color = if (isSelected) CardWhite else TextDark,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Action Buttons: Tracing + Pronunciation + Quick Quiz
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Huroofi3DButton(
                        text = "الكِتَابَةُ",
                        icon = Icons.Default.Create,
                        onClick = { onOpenTracing(safeIndex) },
                        style = ButtonStyle3D.GREEN,
                        fontSize = 14,
                        height = 56.dp,
                        modifier = Modifier.weight(1f),
                        testTag = "learn_open_tracing_button"
                    )
                    Huroofi3DButton(
                        text = "النُّطْقُ",
                        icon = Icons.Default.Mic,
                        onClick = { onOpenPronunciation(safeIndex) },
                        style = ButtonStyle3D.BLUE,
                        fontSize = 14,
                        height = 56.dp,
                        modifier = Modifier.weight(1f),
                        testTag = "learn_open_pronunciation_button"
                    )
                    Huroofi3DButton(
                        text = "اخْتَبِرْ",
                        icon = Icons.Default.QuestionMark,
                        onClick = { showQuizDialog = true },
                        style = ButtonStyle3D.PURPLE,
                        fontSize = 14,
                        height = 56.dp,
                        modifier = Modifier.weight(1f),
                        testTag = "learn_quiz_button"
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 28 Letters Island Station Path
                HuroofiAdventureCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentColor = ButtonPurpleBottom
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "مَحَطَّاتُ جَزِيرَةِ الحُرُوفِ (٢٨ حَرْفًا):",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepPurple
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ArabicCurriculum.letters.forEachIndexed { index, item ->
                                val isCurrent = index == safeIndex
                                val mastery = progressByChar[item.char]?.masteryPercent ?: 0
                                val isMastered = mastery >= 80
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            when {
                                                isCurrent -> DeepBlue
                                                isMastered -> MintLight
                                                else -> LilacLight
                                            }
                                        )
                                        .border(
                                            width = if (isCurrent) 2.5.dp else 1.5.dp,
                                            color = when {
                                                isCurrent -> ButtonGoldTop
                                                isMastered -> FreshGreen
                                                else -> Color.Transparent
                                            },
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .clickable { onSelectLetter(index) }
                                        .testTag("jump_letter_${item.char}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = item.char,
                                        fontSize = 21.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isCurrent) CardWhite else if (isMastered) DarkGreen else DeepBlue
                                    )
                                    if (isMastered && !isCurrent) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = "مُتْقَنٌ",
                                            tint = ButtonGoldTop,
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(2.dp)
                                                .size(12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                Spacer(modifier = Modifier.navigationBarsPadding())
            }
        }
    }

    if (showQuizDialog) {
        LetterQuizModal(
            targetLetter = letter,
            onDismiss = { showQuizDialog = false },
            onAttempt = { attemptId, skillType, activityType, isCorrect, claimKey ->
                onRecordQuizAttempt(
                    attemptId,
                    letter.char,
                    skillType,
                    activityType,
                    isCorrect,
                    claimKey
                )
                if (isCorrect) {
                    onSpeak("مُمْتَازٌ يَا بَطَلُ! إِجَابَةٌ صَحِيحَةٌ!")
                } else {
                    onSpeak("حَاوِلْ مَرَّةً أُخْرَى!")
                }
            }
        )
    }
}

private enum class LetterQuizMode {
    VISUAL,
    SIMILAR_LETTERS,
    LETTER_FORMS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LetterQuizModal(
    targetLetter: LetterItem,
    onDismiss: () -> Unit,
    onAttempt: (
        attemptId: String,
        skillType: SkillType,
        activityType: ActivityType,
        isCorrect: Boolean,
        claimKey: String?
    ) -> Unit
) {
    val similarChars = remember(targetLetter.char) { LearningEngine.getSimilarLettersFor(targetLetter.char) }
    var questionRound by remember(targetLetter.char) { mutableIntStateOf(0) }
    var questionNonce by remember(targetLetter.char, questionRound) {
        mutableStateOf(UUID.randomUUID().toString())
    }

    val quizMode = remember(targetLetter.char, questionRound) {
        val availableModes = buildList {
            add(LetterQuizMode.VISUAL)
            if (similarChars.isNotEmpty()) add(LetterQuizMode.SIMILAR_LETTERS)
            add(LetterQuizMode.LETTER_FORMS)
        }
        availableModes[questionRound % availableModes.size]
    }

    val choices = remember(targetLetter.char, questionRound) {
        when (quizMode) {
            LetterQuizMode.SIMILAR_LETTERS -> {
                val similarItems = ArabicCurriculum.letters.filter { it.char in similarChars }
                val fill = ArabicCurriculum.letters
                    .filter { it.char != targetLetter.char && it.char !in similarChars }
                    .shuffled()
                (similarItems + fill).take(2).let { (it + targetLetter).shuffled() }
                    .map { it.char to (it.char == targetLetter.char) }
            }
            LetterQuizMode.LETTER_FORMS -> {
                val correctForm = targetLetter.shapes.initial
                val distractors = ArabicCurriculum.letters
                    .filter { it.char != targetLetter.char }
                    .shuffled()
                    .take(2)
                    .map { it.shapes.initial to false }
                (distractors + (correctForm to true)).shuffled()
            }
            LetterQuizMode.VISUAL -> {
                val others = ArabicCurriculum.letters
                    .filter { it.char != targetLetter.char }
                    .shuffled()
                    .take(2)
                (others + targetLetter).shuffled()
                    .map { it.char to (it.char == targetLetter.char) }
            }
        }
    }

    var answeredCorrectly by remember(questionNonce) { mutableStateOf<Boolean?>(null) }
    var wrongTapCount by remember(questionNonce) { mutableIntStateOf(0) }

    val (skillType, activityType, promptText) = when (quizMode) {
        LetterQuizMode.SIMILAR_LETTERS -> Triple(
            SkillType.SIMILAR_LETTERS_DISCRIMINATION,
            ActivityType.SIMILAR_LETTER_QUIZ,
            "مَيِّزْ حَرْفَ (${targetLetter.name}) بَيْنَ الْحُرُوفِ الْمُتَشَابِهَةِ!"
        )
        LetterQuizMode.LETTER_FORMS -> Triple(
            SkillType.LETTER_FORMS,
            ActivityType.LETTER_FORMS_QUIZ,
            "اخْتَرْ شَكْلَ حَرْفِ (${targetLetter.name}) فِي بِدَايَةِ الْكَلِمَةِ!"
        )
        LetterQuizMode.VISUAL -> Triple(
            SkillType.VISUAL_RECOGNITION,
            ActivityType.LETTER_QUIZ,
            "مَا هُوَ حَرْفُ كَلِمَةِ (${targetLetter.word})؟"
        )
    }

    BasicAlertDialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = CardWhite,
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .border(3.dp, SkyBlueLight, RoundedCornerShape(30.dp))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HuroofiMascot(
                    companion = CharacterCompanion.ROBOT,
                    mood = when (answeredCorrectly) {
                        true -> MascotMood.CELEBRATING
                        false -> MascotMood.ENCOURAGING
                        null -> MascotMood.HAPPY
                    },
                    size = 64.dp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "اخْتَرِ الْحَرْفَ الصَّحِيحَ!",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepBlue
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = promptText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    choices.forEach { (displayLabel, isTarget) ->
                        val isWinner = answeredCorrectly == true && isTarget
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (isWinner) MintLight else SkyBlueLight.copy(alpha = 0.65f))
                                .border(
                                    width = if (isWinner) 3.dp else 2.dp,
                                    color = if (isWinner) FreshGreen else DeepBlue,
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .clickable(enabled = answeredCorrectly != true) {
                                    if (isTarget) {
                                        answeredCorrectly = true
                                        onAttempt(
                                            "quiz_${questionNonce}_correct",
                                            skillType,
                                            activityType,
                                            true,
                                            "letter_quiz_${targetLetter.char}_${quizMode.name}"
                                        )
                                    } else {
                                        wrongTapCount += 1
                                        answeredCorrectly = false
                                        onAttempt(
                                            "quiz_${questionNonce}_wrong_$wrongTapCount",
                                            skillType,
                                            activityType,
                                            false,
                                            null
                                        )
                                    }
                                }
                                .testTag("quiz_choice_$displayLabel"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = displayLabel,
                                fontSize = 34.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isWinner) DarkGreen else CheerfulRed
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                if (answeredCorrectly == true) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = FreshGreen,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "رَائِعٌ جِدًّا! إِجَابَةٌ صَحِيحَةٌ!",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = FreshGreen,
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Huroofi3DButton(
                            text = "سُؤَالٌ جَدِيدٌ",
                            onClick = { questionRound += 1 },
                            style = ButtonStyle3D.PURPLE,
                            height = 48.dp,
                            modifier = Modifier.weight(1f)
                        )
                        Huroofi3DButton(
                            text = "مُتَابَعَةٌ",
                            onClick = onDismiss,
                            style = ButtonStyle3D.GREEN,
                            height = 48.dp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else if (answeredCorrectly == false) {
                    Text(
                        text = "حَاوِلْ مَرَّةً أُخْرَى، انْتَبِهْ لِلْحَرْفِ!",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = CheerfulRed,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
