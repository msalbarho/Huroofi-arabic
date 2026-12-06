package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Accessibility
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Forest
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Toys
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WbSunny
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioCatalog
import com.example.data.curriculum.ArabicVocabularyCatalog
import com.example.data.curriculum.VocabularyCategory
import com.example.data.curriculum.VocabularyEntry
import com.example.data.model.CharacterCompanion
import com.example.ui.components.ButtonStyle3D
import com.example.ui.components.CircularIconButton3D
import com.example.ui.components.Huroofi3DButton
import com.example.ui.components.HuroofiAnimatedBackground
import com.example.ui.components.HuroofiBackgroundVariant
import com.example.ui.components.HuroofiCartoonIllustration
import com.example.ui.components.HuroofiMascot
import com.example.ui.components.HuroofiStarCounter
import com.example.ui.components.MascotMood
import com.example.ui.theme.ButtonGoldTop
import com.example.ui.theme.ButtonPurpleBottom
import com.example.ui.theme.ButtonPurpleShadow
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CheerfulRed
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.LocalReduceMotion
import com.example.ui.theme.MintLight
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark
import kotlinx.coroutines.launch
import java.util.UUID

@Composable
fun WordsForestScreen(
    stars: Int,
    onNavigateBack: () -> Unit,
    onSpeak: (String) -> Unit,
    onRecordWordAttempt: (
        attemptId: String,
        targetId: String,
        linkedLetterChar: String?,
        isCorrect: Boolean,
        claimKey: String?
    ) -> Unit,
    onStopAudio: () -> Unit = {},
    modifier: Modifier = Modifier,
    onPlayClip: (String, String?) -> Unit = { _, text -> if (text != null) onSpeak(text) }
) {
    val categories = remember { VocabularyCategory.values().toList() }
    var selectedCategory by remember { mutableStateOf(VocabularyCategory.ANIMALS) }
    var showChallenge by remember { mutableStateOf(false) }
    var playedIntro by rememberSaveable("words_forest_intro_spoken") { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (!playedIntro) {
            playedIntro = true
            onPlayClip(
                "instruction_words_forest",
                AudioCatalog.getClip("instruction_words_forest")?.arabicScriptWithTashkeel
                    ?: "اضْغَطْ عَلَى أَيِّ صُورَةٍ لِتَسْمَعَ نُطْقَ الْكَلِمَةِ."
            )
        }
    }

    DisposableEffect(Unit) {
        onDispose { onStopAudio() }
    }

    val filteredWords = remember(selectedCategory) {
        ArabicVocabularyCatalog.wordsForCategory(selectedCategory)
    }

    val challengePool = remember(filteredWords) {
        val categoryVerified = filteredWords.filter { it.hasVerifiedVisualAsset }
        if (categoryVerified.size >= 3) {
            categoryVerified
        } else {
            ArabicVocabularyCatalog.wordsWithVerifiedArtwork()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        HuroofiAnimatedBackground(variant = HuroofiBackgroundVariant.FOREST_GROVE)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 16.dp)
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
                    testTag = "words_back_button"
                )

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = CardWhite,
                    shadowElevation = 4.dp,
                    border = BorderStroke(1.5.dp, MintLight)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Forest,
                            contentDescription = null,
                            tint = DarkGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "غَابَةُ الْكَلِمَاتِ (${ArabicVocabularyCatalog.allWords.size})",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepBlue
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(ButtonGoldTop)
                            .border(2.dp, CardWhite, CircleShape)
                            .clickable {
                                onPlayClip(
                                    "instruction_words_forest",
                                    AudioCatalog.getClip("instruction_words_forest")?.arabicScriptWithTashkeel
                                        ?: "اضْغَطْ عَلَى أَيِّ صُورَةٍ لِتَسْمَعَ نُطْقَ الْكَلِمَةِ."
                                )
                            }
                            .testTag("words_replay_instruction"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = "إِعَادَةُ التَّوْجِيهِ",
                            tint = TextDark,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    HuroofiStarCounter(stars = stars)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 20-Category Scrollable Chips Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { category ->
                    val isSelected = selectedCategory == category
                    Surface(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { selectedCategory = category }
                            .testTag("cat_${category.id}"),
                        shape = RoundedCornerShape(18.dp),
                        color = if (isSelected) FreshGreen else CardWhite,
                        shadowElevation = if (isSelected) 5.dp else 2.dp,
                        border = BorderStroke(
                            1.5.dp,
                            if (isSelected) ButtonGoldTop else SkyBlueLight
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = iconForCategory(category),
                                contentDescription = null,
                                tint = if (isSelected) CardWhite else DarkGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = category.titleAr,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isSelected) CardWhite else TextDark
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Vocabulary Grid bound to central 360+ word catalog
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredWords, key = { it.id }) { item ->
                    WordItemCard(
                        item = item,
                        onClick = { onPlayClip(item.audioClipId, item.word) }
                    )
                }
            }

            Huroofi3DButton(
                text = "اخْتَبِرْ كَلِمَاتِكَ",
                icon = Icons.Default.Quiz,
                onClick = { showChallenge = true },
                style = ButtonStyle3D.GREEN,
                height = 54.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                testTag = "words_challenge_button"
            )

            Spacer(modifier = Modifier.navigationBarsPadding())
        }

        if (showChallenge && challengePool.size >= 3) {
            WordsChallengeModal(
                words = challengePool,
                onDismiss = { showChallenge = false },
                onSpeak = onSpeak,
                onRecordAttempt = onRecordWordAttempt
            )
        }
    }
}

private fun iconForCategory(category: VocabularyCategory): ImageVector = when (category) {
    VocabularyCategory.ANIMALS -> Icons.Default.Pets
    VocabularyCategory.BIRDS -> Icons.Default.Eco
    VocabularyCategory.FRUITS -> Icons.Default.Eco
    VocabularyCategory.VEGETABLES -> Icons.Default.Eco
    VocabularyCategory.FOOD -> Icons.Default.Restaurant
    VocabularyCategory.COLORS -> Icons.Default.Palette
    VocabularyCategory.NUMBERS -> Icons.Default.Pin
    VocabularyCategory.FAMILY -> Icons.Default.Group
    VocabularyCategory.BODY_PARTS -> Icons.Default.Accessibility
    VocabularyCategory.CLOTHES -> Icons.Default.Checkroom
    VocabularyCategory.HOME -> Icons.Default.Home
    VocabularyCategory.SCHOOL -> Icons.Default.School
    VocabularyCategory.TOYS_GAMES -> Icons.Default.Toys
    VocabularyCategory.TRANSPORT -> Icons.Default.DirectionsCar
    VocabularyCategory.NATURE -> Icons.Default.Landscape
    VocabularyCategory.WEATHER_SEASONS -> Icons.Default.WbSunny
    VocabularyCategory.DAILY_ACTIONS -> Icons.Default.DirectionsRun
    VocabularyCategory.FEELINGS -> Icons.Default.Mood
    VocabularyCategory.SHAPES -> Icons.Default.Category
    VocabularyCategory.PLACES -> Icons.Default.Place
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WordsChallengeModal(
    words: List<VocabularyEntry>,
    onDismiss: () -> Unit,
    onSpeak: (String) -> Unit,
    onRecordAttempt: (
        attemptId: String,
        targetId: String,
        linkedLetterChar: String?,
        isCorrect: Boolean,
        claimKey: String?
    ) -> Unit
) {
    // Safety guard: picture-matching challenge strictly uses entries with dedicated verified artwork
    val verifiedWords = remember(words) { words.filter { it.hasVerifiedVisualAsset && it.visualAssetKey != null } }
    if (verifiedWords.size < 3) return

    var round by remember { mutableIntStateOf(0) }
    val questionNonce = remember(round, verifiedWords) { UUID.randomUUID().toString() }
    val targetWord = remember(round, verifiedWords) { verifiedWords[round % verifiedWords.size] }
    val options = remember(round, verifiedWords) {
        val distractors = verifiedWords.filter { it.id != targetWord.id }.shuffled().take(2)
        (distractors + targetWord).shuffled()
    }
    var answeredCorrectly by remember(questionNonce) { mutableStateOf<Boolean?>(null) }
    var wrongCount by remember(questionNonce) { mutableIntStateOf(0) }

    LaunchedEffect(questionNonce) {
        onSpeak("أَيْنَ كَلِمَةُ: ${targetWord.word}؟")
    }

    BasicAlertDialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = CardWhite,
            shadowElevation = 10.dp,
            border = BorderStroke(2.5.dp, MintLight),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .testTag("words_challenge_dialog")
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "تَحَدِّي غَابَةِ الْكَلِمَاتِ",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepBlue
                )
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .clip(CircleShape)
                        .background(MintLight.copy(alpha = 0.7f))
                        .border(2.dp, FreshGreen.copy(alpha = 0.4f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    HuroofiCartoonIllustration(
                        key = targetWord.visualAssetKey ?: targetWord.word,
                        contentDescription = targetWord.word,
                        modifier = Modifier.size(70.dp),
                        preferPhoto = true
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "اخْتَرِ الْكَلِمَةَ الصَّحِيحَةَ لِهَذِهِ الصُّورَةِ:",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))

                options.forEachIndexed { idx, opt ->
                    val isTarget = opt.id == targetWord.id
                    val isHighlight = answeredCorrectly == true && isTarget
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isHighlight) MintLight else SkyBlueLight.copy(alpha = 0.45f))
                            .border(
                                2.dp,
                                if (isHighlight) FreshGreen else DeepBlue.copy(alpha = 0.65f),
                                RoundedCornerShape(16.dp)
                            )
                            .clickable(enabled = answeredCorrectly != true) {
                                if (isTarget) {
                                    answeredCorrectly = true
                                    onRecordAttempt(
                                        "word_${questionNonce}_correct",
                                        targetWord.word,
                                        targetWord.primaryLetter,
                                        true,
                                        "words_challenge_${targetWord.id}"
                                    )
                                    onSpeak("مُمْتَازٌ! ${targetWord.word}")
                                } else {
                                    wrongCount += 1
                                    answeredCorrectly = false
                                    onRecordAttempt(
                                        "word_${questionNonce}_wrong_$wrongCount",
                                        targetWord.word,
                                        targetWord.primaryLetter,
                                        false,
                                        null
                                    )
                                    onSpeak("حَاوِلْ مَرَّةً أُخْرَى!")
                                }
                            }
                            .padding(vertical = 12.dp)
                            .testTag("words_challenge_option_$idx"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = opt.word,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isHighlight) DarkGreen else DeepBlue
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                if (answeredCorrectly == true) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = DarkGreen,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "إِجَابَةٌ صَحِيحَةٌ!",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkGreen
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Huroofi3DButton(
                            text = "كَلِمَةٌ تَالِيَةٌ",
                            onClick = { round += 1 },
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HuroofiMascot(
                            companion = CharacterCompanion.BOY,
                            mood = MascotMood.ENCOURAGING,
                            size = 42.dp
                        )
                        Text(
                            text = "حَاوِلْ مَرَّةً أُخْرَى!",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = CheerfulRed
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WordItemCard(
    item: VocabularyEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    val coroutineScope = rememberCoroutineScope()
    val scale = remember { Animatable(1f) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(162.dp)
            .shadow(6.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .border(2.dp, CardWhite, RoundedCornerShape(24.dp))
            .clickable {
                if (!reduceMotion) {
                    coroutineScope.launch {
                        scale.animateTo(1.12f, tween(100, easing = FastOutSlowInEasing))
                        scale.animateTo(1f, tween(100, easing = FastOutSlowInEasing))
                    }
                }
                onClick()
            }
            .testTag("word_card_${item.id}"),
        shape = RoundedCornerShape(24.dp),
        color = CardWhite
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .clip(CircleShape)
                    .background(
                        if (item.hasVerifiedVisualAsset) {
                            Brush.radialGradient(listOf(MintLight.copy(alpha = 0.75f), SkyBlueLight.copy(alpha = 0.5f)))
                        } else {
                            Brush.radialGradient(listOf(SkyBlueLight.copy(alpha = 0.85f), MintLight.copy(alpha = 0.55f)))
                        }
                    )
                    .border(
                        1.5.dp,
                        if (item.hasVerifiedVisualAsset) FreshGreen.copy(alpha = 0.35f) else DeepPurple.copy(alpha = 0.35f),
                        CircleShape
                    )
                    .scale(scale.value),
                contentAlignment = Alignment.Center
            ) {
                if (item.hasVerifiedVisualAsset && item.visualAssetKey != null) {
                    HuroofiCartoonIllustration(
                        key = item.visualAssetKey,
                        contentDescription = item.word,
                        modifier = Modifier.size(56.dp),
                        preferPhoto = true
                    )
                } else {
                    // Honest calligraphy/letter-badge tile for abstract or unillustrated words (zero fake fallback art)
                    Text(
                        text = item.primaryLetter,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepPurple,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Text(
                text = item.word,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DeepBlue,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ButtonGoldTop.copy(alpha = 0.35f)
                ) {
                    Text(
                        text = "حَرْفُ ${item.primaryLetter}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepPurple,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Icon(
                    imageVector = Icons.Default.VolumeUp,
                    contentDescription = "نُطْقُ الْكَلِمَةِ",
                    tint = DarkGreen,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
