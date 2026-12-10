package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Quiz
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.arabicDisplayTextStyle
import com.example.engine.ActivityType
import com.example.ui.components.ButtonStyle3D
import com.example.ui.components.CircularIconButton3D
import com.example.ui.components.Huroofi3DButton
import com.example.ui.components.HuroofiAnimatedBackground
import com.example.ui.components.HuroofiBackgroundVariant
import com.example.ui.components.HuroofiMascot
import com.example.ui.components.HuroofiPoseFigure
import com.example.ui.components.LearningMoment
import com.example.ui.components.LocalSelectedCompanion
import com.example.ui.components.HuroofiStarCounter
import com.example.ui.components.HuroofiWoodHeaderBanner
import com.example.ui.components.MascotMood
import com.example.ui.theme.ButtonGoldTop
import com.example.ui.theme.ButtonPurpleBottom
import com.example.ui.theme.ButtonPurpleShadow
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CheerfulRed
import com.example.ui.theme.CreamCardTop
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.GoldBevelMid
import com.example.ui.theme.GoldenYellow
import com.example.ui.theme.LocalReduceMotion
import com.example.ui.theme.MintLight
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark
import com.example.ui.theme.WarmOrange
import java.util.UUID

data class HarakatItem(
    val name: String,
    val symbol: String,
    val vowelSound: String,
    val exampleWithBaa: String,
    val wordExample: String,
    val color: Color,
    val audioClipId: String
)

@Composable
fun HarakatScreen(
    stars: Int,
    onNavigateBack: () -> Unit,
    onSpeak: (String) -> Unit,
    onRecordHarakatAttempt: (
        attemptId: String,
        targetId: String,
        activityType: ActivityType,
        isCorrect: Boolean,
        claimKey: String?
    ) -> Unit,
    onStopAudio: () -> Unit = {},
    modifier: Modifier = Modifier,
    onPlayClip: (String, String?) -> Unit = { _, text -> if (text != null) onSpeak(text) }
) {
    val reduceMotion = LocalReduceMotion.current
    val harakatList = listOf(
        HarakatItem("الْفَتْحَة", "َ", "فَتْحَة (ـَ)", "بَ", "بَطَّةٌ", FreshGreen, "letter_baa_fatha"),
        HarakatItem("الضَّمَّة", "ُ", "ضَمَّة (ـُ)", "بُ", "بُرْتُقَالٌ", WarmOrange, "letter_baa_damma"),
        HarakatItem("الْكَسْرَة", "ِ", "كَسْرَة (ـِ)", "بِ", "بِطِّيخٌ", SkyBlue, "letter_baa_kasra"),
        HarakatItem("السُّكُون", "ْ", "سُكُون (ـْ)", "بْ", "حَبْلٌ", DeepPurple, "letter_baa_sukun_example"),
        HarakatItem("مَدٌّ بِالْأَلِف", "ـَا", "بَا", "بَا", "بَابٌ", Color(0xFFE11D48), "madd_alif_baa"),
        HarakatItem("مَدٌّ بِالْوَاو", "ـُو", "بُو", "بُو", "بُومَةٌ", Color(0xFFD97706), "madd_waw_baa"),
        HarakatItem("مَدٌّ بِالْيَاء", "ـِي", "بِي", "بِي", "طَبِيبٌ", Color(0xFF2563EB), "madd_yaa_baa")
    )

    var selectedIndex by remember { mutableIntStateOf(0) }
    var showHarakatQuiz by remember { mutableStateOf(false) }
    val currentHarakat = harakatList[selectedIndex]
    var playedScreenIntro by rememberSaveable("harakat_intro_spoken") { mutableStateOf(false) }
    var lastSpokenTab by rememberSaveable("harakat_last_tab") { mutableIntStateOf(-1) }

    val scaleAnim = remember { Animatable(1f) }

    LaunchedEffect(selectedIndex) {
        if (!reduceMotion) {
            scaleAnim.animateTo(1.22f, tween(120, easing = FastOutSlowInEasing))
            scaleAnim.animateTo(1f, tween(120, easing = FastOutSlowInEasing))
        }
        val spokenFallback = "${currentHarakat.exampleWithBaa}... ${currentHarakat.name}... مِثْلُ: ${currentHarakat.wordExample}"
        if (!playedScreenIntro) {
            playedScreenIntro = true
            lastSpokenTab = selectedIndex
            onPlayClip(currentHarakat.audioClipId, spokenFallback)
        } else if (lastSpokenTab != selectedIndex) {
            lastSpokenTab = selectedIndex
            onPlayClip(currentHarakat.audioClipId, spokenFallback)
        }
    }

    DisposableEffect(Unit) {
        onDispose { onStopAudio() }
    }

    Box(modifier = modifier.fillMaxSize()) {
        HuroofiAnimatedBackground(variant = HuroofiBackgroundVariant.DEFAULT_SKY)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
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
                    testTag = "harakat_back_button"
                )

                HuroofiWoodHeaderBanner(
                    title = "وَادِي الْحَرَكَاتِ وَالتَّشْكِيلِ",
                    leadingIcon = Icons.Default.AutoAwesome,
                    fontSize = 14
                )

                HuroofiStarCounter(stars = stars)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Rainbow Bridge Diacritic Showcase Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(10.dp, RoundedCornerShape(32.dp))
                    .clip(RoundedCornerShape(32.dp))
                    .border(3.dp, GoldBevelMid, RoundedCornerShape(32.dp)),
                shape = RoundedCornerShape(32.dp),
                color = CreamCardTop
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Subtle Rainbow Bridge Arch Artwork behind showcase
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val bands = listOf(
                            CheerfulRed.copy(alpha = 0.08f),
                            WarmOrange.copy(alpha = 0.08f),
                            GoldenYellow.copy(alpha = 0.10f),
                            FreshGreen.copy(alpha = 0.08f),
                            SkyBlue.copy(alpha = 0.08f)
                        )
                        bands.forEachIndexed { idx, col ->
                            val inset = idx * 14f
                            drawArc(
                                color = col,
                                startAngle = 180f,
                                sweepAngle = 180f,
                                useCenter = false,
                                topLeft = Offset(size.width * 0.08f + inset, size.height * 0.08f + inset),
                                size = Size(size.width * 0.84f - inset * 2f, size.height * 0.90f - inset * 2f),
                                style = Stroke(width = 12f, cap = StrokeCap.Round)
                            )
                        }
                    }

                    // Companion Mascot in Top Start
                    HuroofiMascot(
                        companion = LocalSelectedCompanion.current,
                        mood = MascotMood.HAPPY,
                        size = 52.dp,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(14.dp)
                    )

                    // Speaker in Top End (>= 48dp touch target)
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(14.dp)
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(ButtonGoldTop)
                            .border(2.dp, CardWhite, CircleShape)
                            .clickable {
                                onPlayClip(
                                    currentHarakat.audioClipId,
                                    "${currentHarakat.exampleWithBaa}... ${currentHarakat.name}... مِثْلُ: ${currentHarakat.wordExample}"
                                )
                            }
                            .testTag("harakat_speaker_replay"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = "إِعَادَةُ الصَّوْتِ",
                            tint = TextDark,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 292.dp)
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = currentHarakat.exampleWithBaa,
                            style = arabicDisplayTextStyle(),
                            fontSize = 96.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = currentHarakat.color,
                            modifier = Modifier.scale(scaleAnim.value)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = currentHarakat.color.copy(alpha = 0.14f),
                            border = BorderStroke(1.5.dp, currentHarakat.color.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = currentHarakat.name,
                                style = arabicDisplayTextStyle(),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = currentHarakat.color,
                                modifier = Modifier.padding(horizontal = 22.dp, vertical = 6.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "مِثْلُ كَلِمَةِ: ${currentHarakat.wordExample}",
                            style = arabicDisplayTextStyle(),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepBlue
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "اخْتَرِ الْحَرَكَةَ لِتَسْمَعَ صَوْتَهَا:",
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DeepBlue,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Short Vowels
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (i in 0 until 4) {
                        val item = harakatList[i]
                        val isSelected = selectedIndex == i
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 68.dp)
                                .shadow(if (isSelected) 6.dp else 2.dp, RoundedCornerShape(20.dp))
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    if (isSelected) {
                                        Brush.verticalGradient(listOf(item.color, item.color.copy(alpha = 0.85f)))
                                    } else {
                                        Brush.verticalGradient(listOf(CardWhite, CardWhite))
                                    }
                                )
                                .border(
                                    width = if (isSelected) 3.dp else 1.5.dp,
                                    color = if (isSelected) ButtonGoldTop else item.color.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .clickable { selectedIndex = i }
                                .testTag("harakat_btn_$i"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = item.exampleWithBaa,
                                    style = arabicDisplayTextStyle(),
                                    fontSize = 23.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isSelected) CardWhite else item.color
                                )
                                Text(
                                    text = item.name,
                                    style = arabicDisplayTextStyle(),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) CardWhite else TextDark
                                )
                            }
                        }
                    }
                }

                // Long Vowels
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (i in 4 until harakatList.size) {
                        val item = harakatList[i]
                        val isSelected = selectedIndex == i
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 64.dp)
                                .shadow(if (isSelected) 6.dp else 2.dp, RoundedCornerShape(20.dp))
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    if (isSelected) {
                                        Brush.verticalGradient(listOf(item.color, item.color.copy(alpha = 0.85f)))
                                    } else {
                                        Brush.verticalGradient(listOf(CardWhite, CardWhite))
                                    }
                                )
                                .border(
                                    width = if (isSelected) 3.dp else 1.5.dp,
                                    color = if (isSelected) ButtonGoldTop else item.color.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .clickable { selectedIndex = i }
                                .testTag("harakat_btn_$i"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = item.exampleWithBaa,
                                    style = arabicDisplayTextStyle(),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isSelected) CardWhite else item.color
                                )
                                Text(
                                    text = item.name,
                                    style = arabicDisplayTextStyle(),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) CardWhite else TextDark
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Huroofi3DButton(
                text = "لُعْبَةُ تَمْيِيزِ الْحَرَكَاتِ",
                icon = Icons.Default.Quiz,
                onClick = { showHarakatQuiz = true },
                style = ButtonStyle3D.GREEN,
                fontSize = 17,
                modifier = Modifier.fillMaxWidth(),
                testTag = "harakat_game_button"
            )

            Spacer(modifier = Modifier.height(20.dp))
            Spacer(modifier = Modifier.navigationBarsPadding())
        }

        if (showHarakatQuiz) {
            HarakatQuizModal(
                harakatList = harakatList,
                initialItem = currentHarakat,
                onDismiss = { showHarakatQuiz = false },
                onSpeak = onSpeak,
                onRecordAttempt = onRecordHarakatAttempt
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HarakatQuizModal(
    harakatList: List<HarakatItem>,
    initialItem: HarakatItem,
    onDismiss: () -> Unit,
    onSpeak: (String) -> Unit,
    onRecordAttempt: (
        attemptId: String,
        targetId: String,
        activityType: ActivityType,
        isCorrect: Boolean,
        claimKey: String?
    ) -> Unit
) {
    var questionRound by remember { mutableIntStateOf(0) }
    val targetItem = remember(questionRound) {
        if (questionRound == 0) initialItem
        else harakatList[questionRound % harakatList.size]
    }
    val questionNonce = remember(questionRound) { UUID.randomUUID().toString() }
    val activityType = if (questionRound % 2 == 0) ActivityType.HARAKAT_QUIZ else ActivityType.HARAKAT_WORD_QUIZ

    val options = remember(questionRound, targetItem) {
        val others = harakatList.filter { it.name != targetItem.name }.shuffled().take(2)
        (others + targetItem).shuffled()
    }
    var answeredCorrectly by remember(questionNonce) { mutableStateOf<Boolean?>(null) }
    var wrongCount by remember(questionNonce) { mutableIntStateOf(0) }

    LaunchedEffect(questionNonce) {
        onSpeak("اخْتَرْ صَوْتَ: ${targetItem.exampleWithBaa}... ${targetItem.name}")
    }

    BasicAlertDialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = CardWhite,
            shadowElevation = 10.dp,
            border = BorderStroke(2.5.dp, SkyBlueLight),
            modifier = Modifier.fillMaxWidth(0.94f)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HuroofiPoseFigure(
                    moment = LearningMoment.EXERCISE,
                    mood = when (answeredCorrectly) {
                        true -> MascotMood.CELEBRATING
                        false -> MascotMood.ENCOURAGING
                        null -> MascotMood.THINKING
                    },
                    height = 112.dp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "تَحَدِّي الْحَرَكَاتِ",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepBlue
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (activityType == ActivityType.HARAKAT_QUIZ) {
                        "أَيُّ خِيَارٍ يُطَابِقُ (${targetItem.name})؟"
                    } else {
                        "اخْتَرِ الْحَرَكَةَ الْمُنَاسِبَةَ لِكَلِمَةِ (${targetItem.wordExample})"
                    },
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ButtonGoldTop)
                        .border(2.dp, CardWhite, CircleShape)
                        .clickable { onSpeak("${targetItem.exampleWithBaa}... ${targetItem.name}") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = "إِعَادَةُ السَّمَاعِ",
                        tint = TextDark
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    options.forEach { opt ->
                        val isTarget = opt.name == targetItem.name
                        val isHighlight = answeredCorrectly == true && isTarget
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 82.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .border(
                                    width = if (isHighlight) 3.dp else 2.dp,
                                    color = if (isHighlight) FreshGreen else opt.color,
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .clickable(enabled = answeredCorrectly != true) {
                                    if (isTarget) {
                                        answeredCorrectly = true
                                        onRecordAttempt(
                                            "harakat_${questionNonce}_correct",
                                            targetItem.name,
                                            activityType,
                                            true,
                                            "harakat_quiz_${targetItem.name}"
                                        )
                                        onSpeak("أَحْسَنْتَ! ${targetItem.name}")
                                    } else {
                                        wrongCount += 1
                                        answeredCorrectly = false
                                        onRecordAttempt(
                                            "harakat_${questionNonce}_wrong_$wrongCount",
                                            targetItem.name,
                                            activityType,
                                            false,
                                            null
                                        )
                                        onSpeak("حَاوِلْ مَرَّةً أُخْرَى!")
                                    }
                                }
                                .testTag("harakat_quiz_opt_${opt.name}"),
                            shape = RoundedCornerShape(20.dp),
                            color = if (isHighlight) MintLight else SkyBlueLight.copy(alpha = 0.45f)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = opt.exampleWithBaa,
                                    style = arabicDisplayTextStyle(),
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = opt.color
                                )
                                Text(
                                    text = opt.name,
                                    style = arabicDisplayTextStyle(),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                if (answeredCorrectly == true) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = DarkGreen,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "إِجَابَةٌ صَحِيحَةٌ! مُمْتَازٌ!",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkGreen
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Huroofi3DButton(
                            text = "حَرَكَةٌ أُخْرَى",
                            onClick = { questionRound += 1 },
                            style = ButtonStyle3D.PURPLE,
                            height = 48.dp,
                            modifier = Modifier.weight(1f)
                        )
                        Huroofi3DButton(
                            text = "إِغْلَاقٌ",
                            onClick = onDismiss,
                            style = ButtonStyle3D.GREEN,
                            height = 48.dp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else if (answeredCorrectly == false) {
                    Text(
                        text = "لَيْسَتْ هَذِهِ، اسْتَمِعْ ثُمَّ اخْتَرْ مُجَدَّدًا!",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = CheerfulRed,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
