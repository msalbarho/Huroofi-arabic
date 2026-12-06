package com.example.ui.screens.reading

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioCatalog
import com.example.audio.TtsArabicStatus
import com.example.engine.ActivityType
import com.example.engine.SkillType
import com.example.reading.ArabicReadingEngine
import com.example.reading.ArabicSentenceCatalog
import com.example.reading.ComprehensionCategory
import com.example.reading.ReadingCastleProgressState
import com.example.reading.ReadingComprehensionCatalog
import com.example.reading.ReadingInteractionMode
import com.example.reading.ReadingRoomId
import com.example.reading.SentenceExerciseMode
import com.example.ui.components.ButtonStyle3D
import com.example.ui.components.CartoonSceneIllustration
import com.example.ui.components.Huroofi3DButton
import com.example.ui.components.MascotMood
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.TextDark
import com.example.ui.theme.VibrantPink
import com.example.ui.theme.WarmOrange
import kotlin.random.Random

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SentencesRoomContent(
    readingProgress: ReadingCastleProgressState,
    ttsArabicStatus: TtsArabicStatus,
    callbacks: ReadingRoomCallbacks,
    onFeedback: (String, MascotMood) -> Unit,
    hintSignal: Int
) {
    val context = LocalContext.current
    val persistedMode = readingProgress.currentActivityByRoom[ReadingRoomId.SENTENCES_ROOM.id]
    var mode by remember {
        mutableStateOf(
            SentenceExerciseMode.values().firstOrNull { it.name == persistedMode }
                ?: SentenceExerciseMode.READ_AND_UNDERSTAND
        )
    }
    var selectedLevel by remember { mutableIntStateOf(1) }
    val sentencesPool = remember(selectedLevel, mode) {
        val base = ArabicSentenceCatalog.sentencesForLevel(selectedLevel)
        if (mode == SentenceExerciseMode.MATCH_SENTENCE_TO_SCENE) {
            base.filter { it.sceneKind != null }.ifEmpty { base }
        } else {
            base
        }
    }
    var sentenceIdx by remember {
        mutableIntStateOf(
            (readingProgress.activeItemIndexByRoom[ReadingRoomId.SENTENCES_ROOM.id] ?: 0)
                .coerceIn(0, sentencesPool.lastIndex)
        )
    }
    val safeIdx = sentenceIdx.coerceIn(0, sentencesPool.lastIndex)
    val sentence = sentencesPool[safeIdx]
    val challenge = remember(sentence.id, mode) {
        ArabicReadingEngine.buildSentenceChallenge(sentence, mode)
    }

    val orderedIndices = remember(challenge.id) { mutableStateListOf<Int>() }
    var solvedOrder by remember(challenge.id) { mutableStateOf(false) }
    var usedHint by remember(challenge.id) { mutableStateOf(false) }

    val shuffledWords = remember(challenge.id) {
        sentence.wordsRightToLeft.shuffled(Random(challenge.id.hashCode()))
    }
    val placedWords = orderedIndices.mapNotNull { shuffledWords.getOrNull(it) }

    LaunchedEffect(hintSignal) {
        if (hintSignal > 0) {
            usedHint = true
            onFeedback(
                "تَلْمِيحٌ: تَبْدَأُ الْجُمْلَةُ بِكَلِمَةِ (${sentence.wordsRightToLeft.first()})؛ اقْرَأْ بِهُدُوءٍ بِلَا عَجَلَةٍ.",
                MascotMood.HINTING
            )
        }
    }

    // Level Selector (1..3)
    val levelLabels = listOf(1 to "١: جُمَلٌ قَصِيرَةٌ", 2 to "٢: جُمَلُ الْأَفْعَالِ", 3 to "٣: جُمَلٌ مُتَقَدِّمَةٌ")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        levelLabels.forEach { (lvl, label) ->
            val selected = selectedLevel == lvl
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(role = Role.Button) {
                        selectedLevel = lvl
                        sentenceIdx = 0
                    }
                    .testTag("sentences_level_$lvl"),
                shape = RoundedCornerShape(14.dp),
                color = if (selected) VibrantPink else CardWhite,
                border = BorderStroke(1.5.dp, VibrantPink)
            ) {
                Text(
                    text = label,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (selected) CardWhite else DeepBlue,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    // Exercise Mode Pills (5 modes)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SentenceExerciseMode.values().forEach { m ->
            val selected = mode == m
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(role = Role.Button) {
                        mode = m
                        sentenceIdx = 0
                        callbacks.onSaveSession(ReadingRoomId.SENTENCES_ROOM, m.name, 0)
                    }
                    .testTag("sentences_mode_${m.name}"),
                shape = RoundedCornerShape(16.dp),
                color = if (selected) DeepPurple else CardWhite,
                border = BorderStroke(1.5.dp, DeepPurple)
            ) {
                Text(
                    text = m.titleAr,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (selected) CardWhite else DeepBlue,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(10.dp))

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = CardWhite,
        border = BorderStroke(2.dp, VibrantPink.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "رِحْلَةٌ هَادِئَةٌ بِلَا عَدَّادِ وَقْتٍ • جُمْلَةٌ ${safeIdx + 1} / ${sentencesPool.size}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = VibrantPink
            )

            Text(
                text = challenge.promptAr,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DeepBlue,
                textAlign = TextAlign.Center
            )

            // Tappable individual words so child can tap any word to hear it (hidden in audio-only listen mode)
            if (mode != SentenceExerciseMode.LISTEN_AND_CHOOSE && mode != SentenceExerciseMode.ORDER_WORDS_RTL) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFFDF2F8),
                    border = BorderStroke(1.5.dp, VibrantPink.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = challenge.displayTextWithGap,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepBlue,
                            textAlign = TextAlign.Center
                        )
                        if (mode == SentenceExerciseMode.READ_AND_UNDERSTAND || mode == SentenceExerciseMode.MATCH_SENTENCE_TO_SCENE) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                sentence.wordsRightToLeft.forEachIndexed { wIdx, word ->
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable(role = Role.Button) {
                                                callbacks.onSpeakText(word)
                                            }
                                            .testTag("sentences_word_chip_$wIdx"),
                                        shape = RoundedCornerShape(12.dp),
                                        color = CardWhite,
                                        border = BorderStroke(1.dp, VibrantPink.copy(alpha = 0.4f))
                                    ) {
                                        Text(
                                            text = word,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DeepPurple,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Huroofi3DButton(
                text = "اسْمَعِ الْجُمْلَةَ كَامِلَةً",
                icon = Icons.Default.VolumeUp,
                onClick = { callbacks.onPlayClip(sentence.audioClipId, sentence.text) },
                style = ButtonStyle3D.BLUE,
                height = 50.dp,
                modifier = Modifier.fillMaxWidth(),
                testTag = "sentences_play_audio"
            )

            val sentencePolicy = AudioCatalog.evaluateUsagePolicy(
                context = context,
                clipId = sentence.audioClipId,
                ttsStatus = ttsArabicStatus
            )
            val audioReady = sentencePolicy.canScoreStandardListening
            if (challenge.requiresOfflineAudio && !audioReady) {
                Text(
                    text = if (sentencePolicy.isBundledValid && sentencePolicy.hasUnresolvedReviewFlag) {
                        "هَذِهِ الْجُمْلَةُ قَيْدُ الْمُرَاجَعَةِ الصَّوْتِيَّةِ — يُمْكِنُكَ الِاسْتِمَاعُ وَالتَّدَرُّبُ بِحُرِّيَّةٍ."
                    } else {
                        "الصَّوْتُ غَيْرُ مُتَاحٍ لِلتَّقْيِيمِ السَّمْعِيِّ حَالِيًّا؛ يُمْكِنُكَ التَّدَرُّبُ وَالْقِرَاءَةُ بِحُرِّيَّةٍ."
                    },
                    fontSize = 11.sp,
                    color = Color(0xFFB45309),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("sentences_listen_offline_warning")
                )
            }

            when (mode) {
                SentenceExerciseMode.ORDER_WORDS_RTL -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = if (solvedOrder) Color(0xFFECFDF5) else Color(0xFFF8FAFC),
                        border = BorderStroke(2.dp, if (solvedOrder) FreshGreen else DeepPurple.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = if (placedWords.isEmpty()) "اضْغَطِ الْكَلِمَاتِ مِنَ الْيَمِينِ لِلْيَسَارِ" else placedWords.joinToString(" "),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (solvedOrder) FreshGreen else DeepBlue,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(16.dp)
                        )
                    }

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        shuffledWords.forEachIndexed { idx, w ->
                            val used = idx in orderedIndices
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable(enabled = !used && !solvedOrder, role = Role.Button) {
                                        orderedIndices.add(idx)
                                        callbacks.onSpeakText(w)
                                    }
                                    .testTag("sentences_order_pool_$idx"),
                                shape = RoundedCornerShape(14.dp),
                                color = if (used) Color(0xFFE2E8F0) else DeepPurple.copy(alpha = 0.12f),
                                border = BorderStroke(1.5.dp, if (used) Color(0xFFCBD5E1) else DeepPurple)
                            ) {
                                Text(
                                    text = w,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (used) Color(0xFF94A3B8) else DeepPurple,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Huroofi3DButton(
                            text = "تَرَاجُعٌ",
                            icon = Icons.Default.Backspace,
                            onClick = {
                                if (orderedIndices.isNotEmpty() && !solvedOrder) {
                                    orderedIndices.removeAt(orderedIndices.lastIndex)
                                }
                            },
                            style = ButtonStyle3D.ORANGE,
                            height = 48.dp,
                            modifier = Modifier.weight(1f),
                            testTag = "sentences_order_undo"
                        )
                        Huroofi3DButton(
                            text = "مَسْحٌ",
                            icon = Icons.Default.Refresh,
                            onClick = {
                                orderedIndices.clear()
                                solvedOrder = false
                            },
                            style = ButtonStyle3D.PURPLE,
                            height = 48.dp,
                            modifier = Modifier.weight(1f),
                            testTag = "sentences_order_clear"
                        )
                    }

                    Huroofi3DButton(
                        text = if (solvedOrder) "الْجُمْلَةُ التَّالِيَةُ" else "تَحَقَّقْ مِنَ التَّرْتِيبِ",
                        icon = if (solvedOrder) Icons.Default.ArrowForward else Icons.Default.Check,
                        onClick = {
                            if (solvedOrder) {
                                val next = (safeIdx + 1) % sentencesPool.size
                                sentenceIdx = next
                                callbacks.onSaveSession(ReadingRoomId.SENTENCES_ROOM, mode.name, next)
                            } else if (placedWords.isNotEmpty()) {
                                val isCorrect = ArabicReadingEngine.matchesRtlOrder(
                                    placedWords,
                                    sentence.wordsRightToLeft
                                )
                                callbacks.onRecordOutcome(
                                    ReadingRoomId.SENTENCES_ROOM,
                                    sentence.id,
                                    SkillType.SENTENCE_READING,
                                    ActivityType.READING_SENTENCE_PRACTICE,
                                    isCorrect,
                                    usedHint,
                                    !usedHint,
                                    sentence.prerequisiteLetterChars.firstOrNull(),
                                    if (isCorrect && !usedHint) "rc_sent_order_${sentence.id}" else null,
                                    if (isCorrect && !usedHint) 3 else 0,
                                    if (isCorrect) "sent_lvl_${sentence.level}" else null
                                )
                                if (isCorrect) {
                                    solvedOrder = true
                                    callbacks.onPlayClip(sentence.audioClipId, sentence.text)
                                    onFeedback("أَحْسَنْتَ! رَتَّبْتَ الْجُمْلَةَ بِشَكْلٍ صَحِيحٍ: ${sentence.text}", MascotMood.CELEBRATING)
                                } else {
                                    onFeedback("رَتِّبْهَا بِدْءًا بِـ (${sentence.wordsRightToLeft.first()}).", MascotMood.ENCOURAGING)
                                }
                            }
                        },
                        style = if (solvedOrder) ButtonStyle3D.GREEN else ButtonStyle3D.BLUE,
                        height = 52.dp,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "sentences_order_check"
                    )
                }

                SentenceExerciseMode.MATCH_SENTENCE_TO_SCENE -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        challenge.optionScenes.forEachIndexed { idx, spec ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable(role = Role.Button) {
                                        val isCorrect = idx == challenge.correctOptionIndex
                                        callbacks.onRecordOutcome(
                                            ReadingRoomId.SENTENCES_ROOM,
                                            sentence.id,
                                            SkillType.SENTENCE_READING,
                                            ActivityType.READING_SENTENCE_PRACTICE,
                                            isCorrect,
                                            usedHint,
                                            !usedHint,
                                            sentence.prerequisiteLetterChars.firstOrNull(),
                                            if (isCorrect && !usedHint) "rc_sent_scene_${sentence.id}" else null,
                                            if (isCorrect && !usedHint) 3 else 0,
                                            if (isCorrect) "sent_scene_${sentence.id}" else null
                                        )
                                        if (isCorrect) {
                                            onFeedback("مُمْتَازٌ! هَذَا هُوَ الْمَشْهَدُ الْمُطَابِقُ لِلْجُمْلَةِ.", MascotMood.CELEBRATING)
                                            val next = (safeIdx + 1) % sentencesPool.size
                                            sentenceIdx = next
                                            callbacks.onSaveSession(ReadingRoomId.SENTENCES_ROOM, mode.name, next)
                                        } else {
                                            onFeedback("اقْرَأِ الْجُمْلَةَ مَرَّةً أُخْرَى ثُمَّ تَأَمَّلِ الصُّورَةَ.", MascotMood.ENCOURAGING)
                                        }
                                    }
                                    .testTag("sentences_scene_option_$idx"),
                                shape = RoundedCornerShape(18.dp),
                                color = CardWhite,
                                border = BorderStroke(2.dp, VibrantPink.copy(alpha = 0.6f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    CartoonSceneIllustration(
                                        spec = spec,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(82.dp)
                                    )
                                    Text(
                                        text = spec.titleAr,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepBlue,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                else -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        challenge.optionsAr.forEachIndexed { idx, optText ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable(role = Role.Button) {
                                        val isCorrect = idx == challenge.correctOptionIndex
                                        val shouldScore = !challenge.requiresOfflineAudio || audioReady
                                        if (shouldScore) {
                                            callbacks.onRecordOutcome(
                                                ReadingRoomId.SENTENCES_ROOM,
                                                sentence.id,
                                                SkillType.SENTENCE_READING,
                                                ActivityType.READING_SENTENCE_PRACTICE,
                                                isCorrect,
                                                usedHint,
                                                !usedHint && !challenge.requiresOfflineAudio,
                                                sentence.prerequisiteLetterChars.firstOrNull(),
                                                if (isCorrect && !usedHint) "rc_sent_${mode.name}_${sentence.id}" else null,
                                                if (isCorrect && !usedHint) 3 else 0,
                                                if (isCorrect) "sent_lvl_${sentence.level}" else null
                                            )
                                        }
                                        if (isCorrect) {
                                            onFeedback("رَائِعٌ! إِجَابَةٌ صَحِيحَةٌ: ${sentence.text}", MascotMood.CELEBRATING)
                                            val next = (safeIdx + 1) % sentencesPool.size
                                            sentenceIdx = next
                                            callbacks.onSaveSession(ReadingRoomId.SENTENCES_ROOM, mode.name, next)
                                        } else {
                                            onFeedback("خُذْ وَقْتَكَ وَاقْرَأِ الْجُمْلَةَ بِهُدُوءٍ مَرَّةً أُخْرَى.", MascotMood.ENCOURAGING)
                                        }
                                    }
                                    .testTag("sentences_option_$idx"),
                                shape = RoundedCornerShape(16.dp),
                                color = VibrantPink.copy(alpha = 0.08f),
                                border = BorderStroke(1.5.dp, VibrantPink)
                            ) {
                                Text(
                                    text = optText,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DeepBlue,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 13.dp, horizontal = 12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ComprehensionRoomContent(
    readingProgress: ReadingCastleProgressState,
    ttsArabicStatus: TtsArabicStatus,
    callbacks: ReadingRoomCallbacks,
    onFeedback: (String, MascotMood) -> Unit,
    hintSignal: Int
) {
    val context = LocalContext.current
    val persistedMode = readingProgress.currentActivityByRoom[ReadingRoomId.COMPREHENSION_ROOM.id]
    var interactionMode by remember {
        mutableStateOf(
            ReadingInteractionMode.values().firstOrNull { it.name == persistedMode }
                ?: ReadingInteractionMode.WRITTEN_READING
        )
    }
    var selectedCategory by remember { mutableStateOf<ComprehensionCategory?>(null) }

    val challengePool = remember(selectedCategory) {
        if (selectedCategory == null) ReadingComprehensionCatalog.allChallenges
        else ReadingComprehensionCatalog.challengesForCategory(selectedCategory!!)
    }
    var itemIdx by remember {
        mutableIntStateOf(
            (readingProgress.activeItemIndexByRoom[ReadingRoomId.COMPREHENSION_ROOM.id] ?: 0)
                .coerceIn(0, challengePool.lastIndex)
        )
    }
    val safeIdx = itemIdx.coerceIn(0, challengePool.lastIndex)
    val challenge = challengePool[safeIdx]
    var usedHint by remember(challenge.id) { mutableStateOf(false) }

    LaunchedEffect(hintSignal) {
        if (hintSignal > 0) {
            usedHint = true
            onFeedback(
                "تَلْمِيحٌ: تَأَمَّلِ التَّفَاصِيلَ فِي الْمَشَاهِدِ الثَّلَاثَةِ؛ كُلُّ صُورَةٍ تَحْكِي مَعْنًى مُخْتَلِفًا.",
                MascotMood.HINTING
            )
        }
    }

    // Written Reading vs Spoken Listening Mode Switch
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val modes = listOf(
            ReadingInteractionMode.WRITTEN_READING to "قِرَاءَةٌ وَفَهْمٌ",
            ReadingInteractionMode.SPOKEN_LISTENING to "فَهْمٌ مَسْمُوعٌ"
        )
        modes.forEach { (m, label) ->
            val selected = interactionMode == m
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(role = Role.Button) {
                        interactionMode = m
                        callbacks.onSaveSession(ReadingRoomId.COMPREHENSION_ROOM, m.name, safeIdx)
                    }
                    .testTag("comp_mode_${m.name}"),
                shape = RoundedCornerShape(16.dp),
                color = if (selected) WarmOrange else CardWhite,
                border = BorderStroke(1.5.dp, WarmOrange)
            ) {
                Text(
                    text = label,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (selected) CardWhite else DeepBlue,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp)
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    // All 8 ComprehensionCategory Filter Pills
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .clickable(role = Role.Button) {
                    selectedCategory = null
                    itemIdx = 0
                }
                .testTag("comp_cat_ALL"),
            shape = RoundedCornerShape(14.dp),
            color = if (selectedCategory == null) DeepPurple else CardWhite,
            border = BorderStroke(1.5.dp, DeepPurple)
        ) {
            Text(
                text = "الْكُلُّ (${ReadingComprehensionCatalog.allChallenges.size})",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (selectedCategory == null) CardWhite else DeepBlue,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
            )
        }
        ComprehensionCategory.values().forEach { cat ->
            val selected = selectedCategory == cat
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(role = Role.Button) {
                        selectedCategory = cat
                        itemIdx = 0
                    }
                    .testTag("comp_cat_${cat.name}"),
                shape = RoundedCornerShape(14.dp),
                color = if (selected) DeepPurple else CardWhite,
                border = BorderStroke(1.5.dp, DeepPurple)
            ) {
                Text(
                    text = cat.titleAr,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (selected) CardWhite else DeepBlue,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(10.dp))

    val audioReady = ArabicReadingEngine.canScoreListeningExercise(
        context,
        challenge.audioClipId,
        ttsArabicStatus
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = CardWhite,
        border = BorderStroke(2.dp, WarmOrange.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = WarmOrange.copy(alpha = 0.14f)
            ) {
                Text(
                    text = "${challenge.category.titleAr} • ${safeIdx + 1}/${challengePool.size}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFB45309),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            if (interactionMode == ReadingInteractionMode.WRITTEN_READING) {
                Text(
                    text = challenge.writtenTextAr,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepBlue,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = challenge.questionAr,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark,
                    textAlign = TextAlign.Center
                )
            } else {
                Text(
                    text = "اسْمَعِ الْوصفَ الصَّوْتِيَّ وَاخْتَرِ الْمَشْهَدَ الْكَرْتُونِيَّ الصَّحِيحَ:",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepBlue,
                    textAlign = TextAlign.Center
                )
                if (!audioReady) {
                    Text(
                        text = "فَهْمُ الْمَسْمُوعِ يَحْتَاجُ تَوَفُّرَ النُّطْقِ الْعَرَبِيِّ دُونَ اتِّصَالٍ لِاحْتِسَابِ الدَّرَجَةِ؛ جَرِّبْ وَضْعَ (قِرَاءَةٌ وَفَهْمٌ) أَيْضًا.",
                        fontSize = 11.sp,
                        color = Color(0xFFB45309),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("comp_listen_offline_notice")
                    )
                }
            }

            Huroofi3DButton(
                text = "اسْمَعِ السُّؤَالَ",
                icon = Icons.Default.VolumeUp,
                onClick = { callbacks.onPlayClip(challenge.audioClipId, challenge.spokenPromptAr) },
                style = ButtonStyle3D.BLUE,
                height = 50.dp,
                modifier = Modifier.fillMaxWidth(),
                testTag = "comp_play_audio"
            )

            // 3 Distinct Illustrated Cartoon Scene Choices
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                challenge.options.forEachIndexed { idx, opt ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable(role = Role.Button) {
                                val isCorrect = opt.isCorrect
                                val isListeningMode = interactionMode == ReadingInteractionMode.SPOKEN_LISTENING
                                val canScore = !isListeningMode || audioReady
                                if (canScore) {
                                    callbacks.onRecordOutcome(
                                        ReadingRoomId.COMPREHENSION_ROOM,
                                        challenge.id,
                                        if (isListeningMode) SkillType.LISTENING_COMPREHENSION else SkillType.READING_COMPREHENSION,
                                        if (isListeningMode) ActivityType.READING_LISTENING_CHECK else ActivityType.READING_COMPREHENSION_PRACTICE,
                                        isCorrect,
                                        usedHint,
                                        !usedHint && !isListeningMode,
                                        null,
                                        if (isCorrect && !usedHint) "rc_comp_${interactionMode.name}_${challenge.id}" else null,
                                        if (isCorrect && !usedHint) 4 else 0,
                                        if (isCorrect) "comp_${challenge.category.name}" else null
                                    )
                                }
                                if (isCorrect) {
                                    onFeedback("عَبْقَرِيٌّ! فَهِمْتَ الْمَشْهَدَ الصَّحِيحَ: ${opt.labelAr}", MascotMood.CELEBRATING)
                                    val next = (safeIdx + 1) % challengePool.size
                                    itemIdx = next
                                    callbacks.onSaveSession(ReadingRoomId.COMPREHENSION_ROOM, interactionMode.name, next)
                                } else {
                                    onFeedback("تَأَمَّلِ الصُّوَرَ الثَّلَاثَ بِهُدُوءٍ وَجَرِّبْ مَرَّةً أُخْرَى.", MascotMood.ENCOURAGING)
                                }
                            }
                            .testTag("comp_option_$idx"),
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFFFFFBEB),
                        border = BorderStroke(2.dp, WarmOrange.copy(alpha = 0.65f))
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CartoonSceneIllustration(
                                spec = opt.sceneSpec,
                                modifier = Modifier
                                    .size(width = 128.dp, height = 84.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = opt.labelAr,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DeepBlue
                                )
                                Text(
                                    text = opt.sceneSpec.descriptionAr,
                                    fontSize = 12.sp,
                                    color = TextDark.copy(alpha = 0.8f),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
