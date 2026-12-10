package com.example.ui.screens.reading

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import com.example.ui.components.arabicDisplayTextStyle
import com.example.audio.AudioCatalog
import com.example.audio.TtsArabicStatus
import com.example.data.curriculum.ArabicVocabularyCatalog
import com.example.engine.ActivityType
import com.example.engine.SkillType
import com.example.reading.ArabicReadingEngine
import com.example.reading.ArabicSyllableCatalog
import com.example.reading.ReadingCastleProgressState
import com.example.reading.ReadingRoomId
import com.example.reading.WordExerciseMode
import com.example.ui.components.ButtonStyle3D
import com.example.ui.components.Huroofi3DButton
import com.example.ui.components.HuroofiCartoonIllustration
import com.example.ui.components.MascotMood
import com.example.ui.components.SyllableMagnetMergeBar
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.TextDark
import com.example.ui.theme.WarmOrange
import kotlin.random.Random

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SyllablesRoomContent(
    readingProgress: ReadingCastleProgressState,
    ttsArabicStatus: TtsArabicStatus,
    callbacks: ReadingRoomCallbacks,
    onFeedback: (String, MascotMood) -> Unit,
    hintSignal: Int
) {
    val persistedLevel = readingProgress.currentActivityByRoom[ReadingRoomId.SYLLABLES_ROOM.id]
        ?.toIntOrNull()?.coerceIn(1, 3) ?: 1
    var selectedLevel by remember { mutableIntStateOf(persistedLevel) }
    val levelLessons = remember(selectedLevel) {
        ArabicSyllableCatalog.lessonsForLevel(selectedLevel).ifEmpty { ArabicSyllableCatalog.allLessons }
    }
    var lessonIdx by remember {
        mutableIntStateOf(
            (readingProgress.activeItemIndexByRoom[ReadingRoomId.SYLLABLES_ROOM.id] ?: 0)
                .coerceIn(0, levelLessons.lastIndex)
        )
    }
    val safeIndex = lessonIdx.coerceIn(0, levelLessons.lastIndex)
    val lesson = levelLessons[safeIndex]

    val placedIndices = remember(lesson.id) { mutableStateListOf<Int>() }
    var mergedSuccess by remember(lesson.id) { mutableStateOf(false) }
    var usedHint by remember(lesson.id) { mutableStateOf(false) }

    val poolTokens = remember(lesson.id) {
        (lesson.syllablesRightToLeft + lesson.distractorSyllables)
            .shuffled(Random(lesson.id.hashCode()))
    }
    val placedTokens = placedIndices.mapNotNull { poolTokens.getOrNull(it) }
    val assembledPreview = if (placedTokens.isEmpty()) {
        "اضْغَطِ الْمَقَاطِعَ مِنَ الْيَمِينِ"
    } else {
        ArabicReadingEngine.assembleRtlSegments(placedTokens)
    }

    LaunchedEffect(hintSignal) {
        if (hintSignal > 0) {
            usedHint = true
            val nextSlot = placedTokens.size
            val hintSeg = lesson.syllablesRightToLeft.getOrNull(nextSlot) ?: lesson.syllablesRightToLeft.first()
            onFeedback("تَلْمِيحٌ: ابْدَأْ أَوْ أَكْمِلْ بِالْمَقْطَعِ ($hintSeg) — ${lesson.ruleNoteAr}", MascotMood.HINTING)
        }
    }

    // Level Selector Pills
    val levelTitles = listOf(
        1 to "١: مَقَاطِعُ قَصِيرَةٌ",
        2 to "٢: مَقَاطِعُ الْمَدِّ",
        3 to "٣: السُّكُونُ وَالشَّدَّةُ"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        levelTitles.forEach { (lvl, label) ->
            val selected = selectedLevel == lvl
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(role = Role.Button) {
                        selectedLevel = lvl
                        lessonIdx = 0
                        callbacks.onSaveSession(ReadingRoomId.SYLLABLES_ROOM, lvl.toString(), 0)
                    }
                    .testTag("syllables_level_$lvl"),
                shape = RoundedCornerShape(16.dp),
                color = if (selected) DeepPurple else CardWhite,
                border = BorderStroke(1.5.dp, DeepPurple)
            ) {
                Text(
                    text = label,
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
        border = BorderStroke(2.dp, DeepPurple.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "بِنَاءُ الْكَلِمَةِ (${safeIndex + 1}/${levelLessons.size})",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepPurple
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DeepPurple.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = lesson.word,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepBlue,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = lesson.ruleNoteAr,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextDark,
                textAlign = TextAlign.Center
            )

            Huroofi3DButton(
                text = "اسْمَعِ الْكَلِمَةَ (${lesson.word})",
                icon = Icons.Default.VolumeUp,
                onClick = { callbacks.onPlayClip(lesson.audioClipId, lesson.word) },
                style = ButtonStyle3D.BLUE,
                height = 50.dp,
                modifier = Modifier.fillMaxWidth(),
                testTag = "syllables_play_audio"
            )

            SyllableMagnetMergeBar(
                syllablesRightToLeft = if (placedTokens.isEmpty()) listOf("...") else placedTokens,
                assembledWord = if (mergedSuccess) lesson.word else assembledPreview,
                isMerged = mergedSuccess
            )

            // Interactive Syllable Chips Pool
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                poolTokens.forEachIndexed { idx, token ->
                    val alreadyPicked = idx in placedIndices
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = !alreadyPicked && !mergedSuccess, role = Role.Button) {
                                placedIndices.add(idx)
                                callbacks.onSpeakText(token)
                            }
                            .testTag("syllables_pool_chip_$idx"),
                        shape = RoundedCornerShape(16.dp),
                        color = if (alreadyPicked) Color(0xFFE2E8F0) else DeepPurple.copy(alpha = 0.12f),
                        border = BorderStroke(
                            1.5.dp,
                            if (alreadyPicked) Color(0xFFCBD5E1) else DeepPurple
                        )
                    ) {
                        Text(
                            text = token,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (alreadyPicked) Color(0xFF94A3B8) else DeepPurple,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            // Action Row: Undo / Clear / Check
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Huroofi3DButton(
                    text = "تَرَاجُعٌ",
                    icon = Icons.Default.Backspace,
                    onClick = {
                        if (placedIndices.isNotEmpty() && !mergedSuccess) {
                            placedIndices.removeAt(placedIndices.lastIndex)
                        }
                    },
                    style = ButtonStyle3D.ORANGE,
                    height = 48.dp,
                    modifier = Modifier.weight(1f),
                    testTag = "syllables_undo_btn"
                )
                Huroofi3DButton(
                    text = "مَسْحٌ",
                    icon = Icons.Default.Refresh,
                    onClick = {
                        placedIndices.clear()
                        mergedSuccess = false
                    },
                    style = ButtonStyle3D.PURPLE,
                    height = 48.dp,
                    modifier = Modifier.weight(1f),
                    testTag = "syllables_clear_btn"
                )
            }

            Huroofi3DButton(
                text = if (mergedSuccess) "أَحْسَنْتَ! الْكَلِمَةُ التَّالِيَةُ" else "تَحَقَّقْ مِنَ الدَّمْجِ",
                icon = if (mergedSuccess) Icons.Default.ArrowForward else Icons.Default.Check,
                onClick = {
                    if (mergedSuccess) {
                        val nextIdx = (safeIndex + 1) % levelLessons.size
                        lessonIdx = nextIdx
                        callbacks.onSaveSession(ReadingRoomId.SYLLABLES_ROOM, selectedLevel.toString(), nextIdx)
                    } else if (placedTokens.isNotEmpty()) {
                        val isCorrect = ArabicReadingEngine.matchesRtlOrder(
                            placedTokens,
                            lesson.syllablesRightToLeft
                        )
                        callbacks.onRecordOutcome(
                            ReadingRoomId.SYLLABLES_ROOM,
                            lesson.id,
                            SkillType.SYLLABLE_READING,
                            ActivityType.READING_SYLLABLE_BLENDING,
                            isCorrect,
                            usedHint,
                            !usedHint,
                            lesson.targetLetterChar,
                            if (isCorrect && !usedHint) "rc_syl_${lesson.id}" else null,
                            if (isCorrect && !usedHint) 3 else 0,
                            if (isCorrect) "syl_lvl_${lesson.level}" else null
                        )
                        if (isCorrect) {
                            mergedSuccess = true
                            callbacks.onPlayClip(lesson.audioClipId, lesson.word)
                            onFeedback("بَطَلٌ! دَمَجْتَ مَقَاطِعَ (${lesson.word}) بِنَجَاحٍ!", MascotMood.CELEBRATING)
                        } else {
                            onFeedback("رَتِّبِ الْمَقَاطِعَ مِنَ الْيَمِينِ لِلْيَسَارِ بِدْءًا بِـ (${lesson.syllablesRightToLeft.first()})", MascotMood.ENCOURAGING)
                        }
                    }
                },
                style = if (mergedSuccess) ButtonStyle3D.GREEN else ButtonStyle3D.BLUE,
                height = 54.dp,
                modifier = Modifier.fillMaxWidth(),
                testTag = if (mergedSuccess) "syllables_next_btn" else "syllables_check_btn"
            )

            // Strict visual honesty: display illustration ONLY when verified artwork exists
            if (mergedSuccess && lesson.hasVerifiedArtwork && lesson.visualAssetKey != null) {
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0xFFF0FDF4))
                        .border(2.dp, FreshGreen, RoundedCornerShape(22.dp))
                        .padding(8.dp)
                        .testTag("syllables_verified_artwork"),
                    contentAlignment = Alignment.Center
                ) {
                    HuroofiCartoonIllustration(
                        key = lesson.visualAssetKey,
                        contentDescription = lesson.word,
                        modifier = Modifier.size(96.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordsRoomContent(
    readingProgress: ReadingCastleProgressState,
    ttsArabicStatus: TtsArabicStatus,
    callbacks: ReadingRoomCallbacks,
    onFeedback: (String, MascotMood) -> Unit,
    hintSignal: Int
) {
    val context = LocalContext.current
    val persistedMode = readingProgress.currentActivityByRoom[ReadingRoomId.WORDS_ROOM.id]
    var mode by remember {
        mutableStateOf(
            WordExerciseMode.values().firstOrNull { it.name == persistedMode }
                ?: WordExerciseMode.BUILD_WORD
        )
    }
    var selectedLevel by remember { mutableIntStateOf(1) }
    var entryIdx by remember {
        mutableIntStateOf(
            (readingProgress.activeItemIndexByRoom[ReadingRoomId.WORDS_ROOM.id] ?: 0).coerceAtLeast(0)
        )
    }

    val wordPool = remember(mode, selectedLevel) {
        when (mode) {
            WordExerciseMode.MATCH_WORD_TO_IMAGE,
            WordExerciseMode.MATCH_IMAGE_TO_WORD -> {
                val levelVerified = ArabicVocabularyCatalog.wordsWithVerifiedArtwork()
                    .filter { it.curriculumLevelId == selectedLevel }
                levelVerified.ifEmpty { ArabicVocabularyCatalog.wordsWithVerifiedArtwork() }
            }
            else -> {
                ArabicVocabularyCatalog.wordsForLevel(selectedLevel)
                    .ifEmpty { ArabicVocabularyCatalog.allWords }
            }
        }
    }
    val safeEntryIdx = entryIdx.coerceIn(0, wordPool.lastIndex)
    val entry = wordPool[safeEntryIdx]
    val challenge = remember(entry.id, mode, selectedLevel) {
        ArabicReadingEngine.buildWordChallenge(entry, mode, wordPool)
    }

    val placedBuildIndices = remember(challenge.id) { mutableStateListOf<Int>() }
    var usedHint by remember(challenge.id) { mutableStateOf(false) }
    var unassistedHeard by remember(challenge.id) { mutableStateOf(false) }
    var solvedCurrent by remember(challenge.id) { mutableStateOf(false) }

    val buildPoolTokens = remember(challenge.id) {
        (challenge.segmentsRightToLeft + challenge.distractorSegments)
            .shuffled(Random(challenge.id.hashCode()))
    }
    val placedSegments = placedBuildIndices.mapNotNull { buildPoolTokens.getOrNull(it) }

    LaunchedEffect(hintSignal) {
        if (hintSignal > 0) {
            usedHint = true
            val firstSeg = challenge.segmentsRightToLeft.firstOrNull() ?: entry.primaryLetter
            onFeedback("تَلْمِيحٌ: تَأَمَّلْ بِدَايَةَ كَلِمَةِ (${entry.word}) بِحَرْفِ ($firstSeg).", MascotMood.HINTING)
        }
    }

    // Level Chips 1..10
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        (1..10).forEach { lvl ->
            val selected = selectedLevel == lvl
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(role = Role.Button) {
                        selectedLevel = lvl
                        entryIdx = 0
                    }
                    .testTag("words_level_$lvl"),
                shape = RoundedCornerShape(14.dp),
                color = if (selected) DarkGreen else CardWhite,
                border = BorderStroke(1.5.dp, FreshGreen)
            ) {
                Text(
                    text = "مُسْتَوَى $lvl",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (selected) CardWhite else DeepBlue,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    // Mode Selector Pills (all 8 modes)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        WordExerciseMode.values().forEach { m ->
            val selected = mode == m
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(role = Role.Button) {
                        mode = m
                        entryIdx = 0
                        callbacks.onSaveSession(ReadingRoomId.WORDS_ROOM, m.name, 0)
                    }
                    .testTag("words_mode_${m.name}"),
                shape = RoundedCornerShape(16.dp),
                color = if (selected) FreshGreen else CardWhite,
                border = BorderStroke(1.5.dp, FreshGreen)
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
        border = BorderStroke(2.dp, FreshGreen.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = challenge.promptAr,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DeepBlue,
                textAlign = TextAlign.Center
            )

            // Artwork display strictly for verified visual assets when not matching images in options
            if (mode == WordExerciseMode.MATCH_IMAGE_TO_WORD &&
                challenge.entry.hasVerifiedVisualAsset &&
                challenge.entry.visualAssetKey != null
            ) {
                Box(
                    modifier = Modifier
                        .size(124.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0xFFF0FDF4))
                        .border(2.dp, FreshGreen, RoundedCornerShape(22.dp))
                        .padding(10.dp)
                        .testTag("words_prompt_artwork"),
                    contentAlignment = Alignment.Center
                ) {
                    HuroofiCartoonIllustration(
                        key = challenge.entry.visualAssetKey,
                        contentDescription = challenge.entry.word,
                        modifier = Modifier.size(100.dp)
                    )
                }
            } else if (mode != WordExerciseMode.MATCH_IMAGE_TO_WORD) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = FreshGreen.copy(alpha = 0.1f),
                    border = BorderStroke(1.5.dp, FreshGreen.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = challenge.displayTargetAr,
                        style = arabicDisplayTextStyle(),
                        fontSize = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepBlue,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                    )
                }
            }

            // Audio Playback Button (for UNASSISTED_READ, marks usedHint = true so unassisted read stays honest)
            if (mode == WordExerciseMode.UNASSISTED_READ) {
                Huroofi3DButton(
                    text = "تَأَكَّدْ بِالصَّوْتِ (يُحْسَبُ مُسَاعَدَةً)",
                    icon = Icons.Default.VolumeUp,
                    onClick = {
                        unassistedHeard = true
                        usedHint = true
                        callbacks.onPlayClip(challenge.entry.audioClipId, challenge.entry.word)
                    },
                    style = ButtonStyle3D.ORANGE,
                    height = 48.dp,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "words_unassisted_listen_verify"
                )
            } else {
                Huroofi3DButton(
                    text = "اسْمَعِ الْكَلِمَةَ",
                    icon = Icons.Default.VolumeUp,
                    onClick = { callbacks.onPlayClip(challenge.entry.audioClipId, challenge.entry.word) },
                    style = ButtonStyle3D.BLUE,
                    height = 48.dp,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "words_play_audio"
                )
            }

            val wordPolicy = AudioCatalog.evaluateUsagePolicy(
                context = context,
                clipId = challenge.entry.audioClipId,
                ttsStatus = ttsArabicStatus
            )
            val audioReady = wordPolicy.canScoreStandardListening
            if (challenge.requiresOfflineAudio && !audioReady) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (wordPolicy.isBundledValid && wordPolicy.hasUnresolvedReviewFlag) {
                            "هَذِهِ الْكَلِمَةُ فِي قَائِمَةِ الْمُرَاجَعَةِ الصَّوْتِيَّةِ — يُمْكِنُكَ التَّدَرُّبُ بِحُرِّيَّةٍ أَوِ انْتَقِلْ لِلتَّمْرِينِ الْبَصَرِيِّ لِحِفْظِ تَقَدُّمِكَ."
                        } else {
                            "التَّقْيِيمُ السَّمْعِيُّ غَيْرُ مُتَاحٍ لِهَذِهِ الْكَلِمَةِ حَالِيًّا — يُمْكِنُكَ اسْتِخْدَامُ التَّمْرِينِ الْبَصَرِيِّ."
                        },
                        fontSize = 11.sp,
                        color = Color(0xFFB45309),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("words_listen_offline_warning")
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = FreshGreen,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                mode = WordExerciseMode.BUILD_WORD
                                callbacks.onSaveSession(ReadingRoomId.WORDS_ROOM, mode.name, safeEntryIdx)
                            }
                            .testTag("words_switch_visual_mode")
                    ) {
                        Text(
                            text = "تَمْرِينُ بِنَاءِ الْكَلِمَةِ الْبَصَرِيُّ",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = CardWhite,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            if (mode == WordExerciseMode.BUILD_WORD) {
                val previewWord = if (placedSegments.isEmpty()) "___" else ArabicReadingEngine.assembleRtlSegments(placedSegments)
                SyllableMagnetMergeBar(
                    syllablesRightToLeft = if (placedSegments.isEmpty()) listOf("...") else placedSegments,
                    assembledWord = previewWord,
                    isMerged = solvedCurrent
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    buildPoolTokens.forEachIndexed { idx, seg ->
                        val picked = idx in placedBuildIndices
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(enabled = !picked && !solvedCurrent, role = Role.Button) {
                                    placedBuildIndices.add(idx)
                                    callbacks.onSpeakText(seg)
                                }
                                .testTag("words_build_chip_$idx"),
                            shape = RoundedCornerShape(16.dp),
                            color = if (picked) Color(0xFFE2E8F0) else FreshGreen.copy(alpha = 0.14f),
                            border = BorderStroke(1.5.dp, if (picked) Color(0xFFCBD5E1) else FreshGreen)
                        ) {
                            Text(
                                text = seg,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (picked) Color(0xFF94A3B8) else DarkGreen,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Huroofi3DButton(
                        text = "مَسْحٌ",
                        icon = Icons.Default.Refresh,
                        onClick = {
                            placedBuildIndices.clear()
                            solvedCurrent = false
                        },
                        style = ButtonStyle3D.ORANGE,
                        height = 48.dp,
                        modifier = Modifier.weight(1f),
                        testTag = "words_build_clear_btn"
                    )
                    Huroofi3DButton(
                        text = if (solvedCurrent) "التَّالِي" else "تَحَقَّقْ",
                        icon = if (solvedCurrent) Icons.Default.ArrowForward else Icons.Default.Check,
                        onClick = {
                            if (solvedCurrent) {
                                val next = (safeEntryIdx + 1) % wordPool.size
                                entryIdx = next
                                callbacks.onSaveSession(ReadingRoomId.WORDS_ROOM, mode.name, next)
                            } else if (placedSegments.isNotEmpty()) {
                                val isCorrect = ArabicReadingEngine.matchesRtlOrder(
                                    placedSegments,
                                    challenge.segmentsRightToLeft
                                )
                                callbacks.onRecordOutcome(
                                    ReadingRoomId.WORDS_ROOM,
                                    challenge.entry.id,
                                    SkillType.WORD_KNOWLEDGE,
                                    ActivityType.READING_WORD_PRACTICE,
                                    isCorrect,
                                    usedHint,
                                    !usedHint,
                                    challenge.entry.primaryLetter,
                                    if (isCorrect && !usedHint) "rc_word_build_${challenge.entry.id}" else null,
                                    if (isCorrect && !usedHint) 3 else 0,
                                    if (isCorrect) "word_lvl_${challenge.entry.curriculumLevelId}" else null
                                )
                                if (isCorrect) {
                                    solvedCurrent = true
                                    onFeedback("مُمْتَازٌ! بَنَيْتَ كَلِمَةَ (${challenge.entry.word}) بِدِقَّةٍ.", MascotMood.CELEBRATING)
                                } else {
                                    onFeedback("رَتِّبْ مَقَاطِعَ (${challenge.entry.word}) مِنَ الْيَمِينِ لِلْيَسَارِ.", MascotMood.ENCOURAGING)
                                }
                            }
                        },
                        style = if (solvedCurrent) ButtonStyle3D.GREEN else ButtonStyle3D.BLUE,
                        height = 48.dp,
                        modifier = Modifier.weight(1f),
                        testTag = "words_check_build_btn"
                    )
                }
            } else {
                // Multiple choice modes (text options or verified picture options)
                val useVisualCards = mode == WordExerciseMode.MATCH_WORD_TO_IMAGE
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    challenge.optionsText.forEachIndexed { idx, optText ->
                        val optEntry = challenge.optionEntries.getOrNull(idx)
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable(role = Role.Button) {
                                    val isCorrect = idx == challenge.correctOptionIndex
                                    val shouldScore = !challenge.requiresOfflineAudio || audioReady
                                    val assisted = usedHint || unassistedHeard
                                    val skill = when (mode) {
                                        WordExerciseMode.MATCH_WORD_TO_IMAGE,
                                        WordExerciseMode.MATCH_IMAGE_TO_WORD,
                                        WordExerciseMode.UNASSISTED_READ -> SkillType.WORD_COMPREHENSION
                                        else -> SkillType.WORD_KNOWLEDGE
                                    }
                                    if (shouldScore) {
                                        callbacks.onRecordOutcome(
                                            ReadingRoomId.WORDS_ROOM,
                                            challenge.entry.id,
                                            skill,
                                            ActivityType.READING_WORD_PRACTICE,
                                            isCorrect,
                                            assisted,
                                            !assisted && !challenge.requiresOfflineAudio,
                                            challenge.entry.primaryLetter,
                                            if (isCorrect && !assisted) "rc_word_${mode.name}_${challenge.entry.id}" else null,
                                            if (isCorrect && !assisted) 2 else 0,
                                            if (isCorrect) "word_mode_${mode.name}" else null
                                        )
                                    }
                                    if (isCorrect) {
                                        onFeedback("أَحْسَنْتَ! ${challenge.entry.word}", MascotMood.CELEBRATING)
                                        val next = (safeEntryIdx + 1) % wordPool.size
                                        entryIdx = next
                                        callbacks.onSaveSession(ReadingRoomId.WORDS_ROOM, mode.name, next)
                                    } else {
                                        onFeedback("حَاوِلْ مَرَّةً أُخْرَى! انْتَبِهْ لِأَحْرُفِ (${challenge.entry.word}).", MascotMood.ENCOURAGING)
                                    }
                                }
                                .testTag("words_option_$idx"),
                            shape = RoundedCornerShape(18.dp),
                            color = FreshGreen.copy(alpha = 0.12f),
                            border = BorderStroke(2.dp, FreshGreen)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (useVisualCards && optEntry?.hasVerifiedVisualAsset == true && optEntry.visualAssetKey != null) {
                                    HuroofiCartoonIllustration(
                                        key = optEntry.visualAssetKey,
                                        contentDescription = optEntry.word,
                                        modifier = Modifier.size(64.dp)
                                    )
                                } else {
                                    Text(
                                        text = optText,
                                        fontSize = 20.sp,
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
