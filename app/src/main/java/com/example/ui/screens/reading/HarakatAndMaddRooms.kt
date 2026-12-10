package com.example.ui.screens.reading

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.model.ArabicCurriculum
import com.example.engine.ActivityType
import com.example.engine.SkillType
import com.example.reading.ArabicReadingEngine
import com.example.reading.ArabicSyllableCatalog
import com.example.reading.HarakaKind
import com.example.reading.MaddKind
import com.example.reading.ReadingCastleProgressState
import com.example.reading.ReadingRoomId
import com.example.ui.components.ButtonStyle3D
import com.example.ui.components.Huroofi3DButton
import com.example.ui.components.MaddSoundWaveVisualizer
import com.example.ui.components.MascotMood
import com.example.ui.theme.ButtonGoldTop
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.TextDark
import com.example.ui.theme.WarmOrange

private enum class HarakatRoomMode(val titleAr: String) {
    LEARN_AND_PLACE("تَجْرِبَةُ الْحَرَكَاتِ"),
    DISCRIMINATE_MARK("مَيِّزِ الْحَرَكَةَ"),
    COMPLETE_MISSING("أَكْمِلِ الْحَرَكَةَ"),
    LISTEN_MATCH("اسْمَعْ وَاخْتَرْ")
}

@Composable
fun HarakatRoomContent(
    readingProgress: ReadingCastleProgressState,
    ttsArabicStatus: TtsArabicStatus,
    callbacks: ReadingRoomCallbacks,
    onFeedback: (String, MascotMood) -> Unit,
    hintSignal: Int
) {
    val context = LocalContext.current
    val initialModeName = readingProgress.currentActivityByRoom[ReadingRoomId.HARAKAT_ROOM.id]
    var mode by remember {
        mutableStateOf(
            HarakatRoomMode.values().firstOrNull { it.name == initialModeName } ?: HarakatRoomMode.LEARN_AND_PLACE
        )
    }
    var itemIdx by remember {
        mutableIntStateOf(
            (readingProgress.activeItemIndexByRoom[ReadingRoomId.HARAKAT_ROOM.id] ?: 0)
                .coerceIn(0, ArabicCurriculum.letters.lastIndex)
        )
    }
    var selectedPlacement by remember { mutableStateOf<HarakaKind?>(HarakaKind.FATHA) }
    var usedHintOnItem by remember { mutableStateOf(false) }

    val letter = ArabicCurriculum.letters[itemIdx % ArabicCurriculum.letters.size]
    val bundle = AudioCatalog.getLetterBundle(letter.char)

    LaunchedEffect(hintSignal) {
        if (hintSignal > 0) {
            usedHintOnItem = true
            val hint = when (mode) {
                HarakatRoomMode.LEARN_AND_PLACE ->
                    "انْظُرْ: الْفَتْحَةُ وَالضَّمَّةُ فَوْقَ الْحَرْفِ، وَالْكَسْرَةُ تَحْتَهُ، وَالسُّكُونُ مَعَ حَرْفٍ مُتَحَرِّكٍ قَبْلَهُ."
                else ->
                    "تَأَمَّلْ شَكْلَ الْحَرَكَةِ فِي الْمِثَالِ قَبْلَ الِاخْتِيَارِ."
            }
            onFeedback(hint, MascotMood.HINTING)
        }
    }

    // Mode Pills
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HarakatRoomMode.values().forEach { m ->
            val selected = mode == m
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(role = Role.Button) {
                        mode = m
                        usedHintOnItem = false
                        callbacks.onSaveSession(ReadingRoomId.HARAKAT_ROOM, m.name, itemIdx)
                    }
                    .testTag("harakat_room_mode_${m.name}"),
                shape = RoundedCornerShape(16.dp),
                color = if (selected) WarmOrange else CardWhite,
                border = BorderStroke(1.5.dp, WarmOrange)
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

    when (mode) {
        HarakatRoomMode.LEARN_AND_PLACE -> {
            val activeKind = selectedPlacement ?: HarakaKind.FATHA
            val displayForm = if (activeKind == HarakaKind.SUKUN_IN_CONTEXT) {
                letter.harakat.getOrNull(3)?.example ?: "${letter.char}ْ"
            } else {
                ArabicReadingEngine.applyHarakaToLetter(letter.char, activeKind) ?: letter.char
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = CardWhite,
                border = BorderStroke(2.dp, Color(activeKind.colorHex))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "اسْحَبْ أَوِ اضْغَطِ الْحَرَكَةَ لِتَرَى أَثَرَهَا عَلَى حَرْفِ ${letter.name}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepBlue,
                        textAlign = TextAlign.Center
                    )

                    Box(
                        modifier = Modifier
                            .widthIn(min = 136.dp)
                            .heightIn(min = 136.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .background(Color(activeKind.colorHex).copy(alpha = 0.12f))
                            .border(2.dp, Color(activeKind.colorHex), RoundedCornerShape(26.dp))
                            .clickable {
                                val clipId = when (activeKind) {
                                    HarakaKind.FATHA -> bundle?.fathaClipId
                                    HarakaKind.DAMMA -> bundle?.dammaClipId
                                    HarakaKind.KASRA -> bundle?.kasraClipId
                                    HarakaKind.SUKUN_IN_CONTEXT -> bundle?.sukunExampleClipId
                                }
                                if (clipId != null) callbacks.onPlayClip(clipId, displayForm)
                                else callbacks.onSpeakText(displayForm)
                            }
                            .testTag("harakat_room_preview_tile"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = displayForm,
                            style = arabicDisplayTextStyle(),
                            fontSize = if (activeKind == HarakaKind.SUKUN_IN_CONTEXT) 34.sp else 58.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(activeKind.colorHex),
                            textAlign = TextAlign.Center
                        )
                    }

                    Text(
                        text = activeKind.ruleNoteAr,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark,
                        textAlign = TextAlign.Center
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HarakaKind.values().forEach { hk ->
                            val active = hk == activeKind
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        selectedPlacement = hk
                                        val clipId = when (hk) {
                                            HarakaKind.FATHA -> bundle?.fathaClipId
                                            HarakaKind.DAMMA -> bundle?.dammaClipId
                                            HarakaKind.KASRA -> bundle?.kasraClipId
                                            HarakaKind.SUKUN_IN_CONTEXT -> bundle?.sukunExampleClipId
                                        }
                                        if (clipId != null) callbacks.onPlayClip(clipId, null)
                                    }
                                    .testTag("harakat_pick_${hk.id}"),
                                shape = RoundedCornerShape(16.dp),
                                color = if (active) Color(hk.colorHex) else Color(0xFFF8FAFC),
                                border = BorderStroke(1.5.dp, Color(hk.colorHex))
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = hk.markDisplay,
                                        style = arabicDisplayTextStyle(),
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (active) CardWhite else Color(hk.colorHex)
                                    )
                                    Text(
                                        text = hk.titleAr.split(" ").first(),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (active) CardWhite else TextDark,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    Huroofi3DButton(
                        text = "الْحَرْفُ التَّالِي",
                        icon = Icons.Default.ArrowForward,
                        onClick = {
                            itemIdx = (itemIdx + 1) % ArabicCurriculum.letters.size
                            callbacks.onSaveSession(ReadingRoomId.HARAKAT_ROOM, mode.name, itemIdx)
                        },
                        style = ButtonStyle3D.PURPLE,
                        height = 50.dp,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "harakat_next_letter_btn"
                    )
                }
            }
        }

        HarakatRoomMode.DISCRIMINATE_MARK,
        HarakatRoomMode.COMPLETE_MISSING,
        HarakatRoomMode.LISTEN_MATCH -> {
            val targetHaraka = HarakaKind.values()[itemIdx % 3] // Fatha, Damma, Kasra
            val targetSyllable = ArabicReadingEngine.applyHarakaToLetter(letter.char, targetHaraka) ?: letter.char
            val listenMode = mode == HarakatRoomMode.LISTEN_MATCH
            val audioReady = ArabicReadingEngine.canScoreListeningExercise(
                context,
                when (targetHaraka) {
                    HarakaKind.FATHA -> bundle?.fathaClipId
                    HarakaKind.DAMMA -> bundle?.dammaClipId
                    HarakaKind.KASRA -> bundle?.kasraClipId
                    HarakaKind.SUKUN_IN_CONTEXT -> bundle?.sukunExampleClipId
                },
                ttsArabicStatus,
                requireReviewedSpeech = true
            )
            val options = listOf(HarakaKind.FATHA, HarakaKind.DAMMA, HarakaKind.KASRA)

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = CardWhite,
                border = BorderStroke(2.dp, WarmOrange.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = when (mode) {
                            HarakatRoomMode.DISCRIMINATE_MARK -> "أَيُّ حَرَكَةٍ تَظْهَرُ عَلَى: $targetSyllable ؟"
                            HarakatRoomMode.COMPLETE_MISSING -> "أَكْمِلْ حَرْفَ ${letter.name} لِيُصْبِحَ بِصَوْتِ (${targetHaraka.titleAr}):"
                            else -> "اسْمَعِ الصَّوْتَ ثُمَّ اخْتَرِ الْحَرَكَةَ الْمُنَاسِبَةَ:"
                        },
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepBlue,
                        textAlign = TextAlign.Center
                    )

                    if (listenMode) {
                        Huroofi3DButton(
                            text = "اسْمَعِ الصَّوْتَ",
                            icon = Icons.Default.VolumeUp,
                            onClick = {
                                val clipId = when (targetHaraka) {
                                    HarakaKind.FATHA -> bundle?.fathaClipId
                                    HarakaKind.DAMMA -> bundle?.dammaClipId
                                    HarakaKind.KASRA -> bundle?.kasraClipId
                                    HarakaKind.SUKUN_IN_CONTEXT -> bundle?.sukunExampleClipId
                                }
                                if (clipId != null) callbacks.onPlayClip(clipId, targetSyllable)
                            },
                            style = ButtonStyle3D.BLUE,
                            height = 54.dp,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "harakat_listen_play"
                        )
                        if (!audioReady) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "صَوْتُ التَّطْبِيقِ يَعْمَلُ دُونَ إِنْتَرْنِت لِلتَّدْرِيبِ السَّمْعِيِّ الْحُرِّ، وَلِكَسْبِ النُّجُومِ وَالْإِتْقَانِ يُمْكِنُكَ الْبَدْءُ بِالتَّمْرِينِ الْبَصَرِيِّ.",
                                    fontSize = 11.sp,
                                    color = Color(0xFFB45309),
                                    textAlign = TextAlign.Center
                                )
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = WarmOrange,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            mode = HarakatRoomMode.DISCRIMINATE_MARK
                                            usedHintOnItem = false
                                            callbacks.onSaveSession(ReadingRoomId.HARAKAT_ROOM, mode.name, itemIdx)
                                        }
                                        .testTag("harakat_switch_visual_mode")
                                ) {
                                    Text(
                                        text = "الِانْتِقَالُ لِتَمْرِينِ الْحَرَكَةِ الْبَصَرِيِّ",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = CardWhite,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .widthIn(min = 110.dp)
                                .heightIn(min = 110.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(WarmOrange.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (mode == HarakatRoomMode.DISCRIMINATE_MARK) targetSyllable else "${letter.char} ؟",
                                style = arabicDisplayTextStyle(),
                                fontSize = 48.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = WarmOrange
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        options.forEach { opt ->
                            val label = ArabicReadingEngine.applyHarakaToLetter(letter.char, opt) ?: opt.markDisplay
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable {
                                        val isCorrect = opt == targetHaraka
                                        val allowScoring = !listenMode || audioReady
                                        if (allowScoring) {
                                            callbacks.onRecordOutcome(
                                                ReadingRoomId.HARAKAT_ROOM,
                                                letter.char,
                                                SkillType.HARAKAT,
                                                ActivityType.READING_HARAKAT_PRACTICE,
                                                isCorrect,
                                                usedHintOnItem,
                                                !usedHintOnItem && !listenMode,
                                                letter.char,
                                                if (isCorrect && !usedHintOnItem) "rc_harakat_${letter.char}_${targetHaraka.id}" else null,
                                                if (isCorrect && !usedHintOnItem) 2 else 0,
                                                if (isCorrect) "harakat_${targetHaraka.id}" else null
                                            )
                                        }
                                        if (isCorrect) {
                                            onFeedback("رَائِعٌ! تَعَرَّفْتَ عَلَى ${targetHaraka.titleAr} بِدِقَّةٍ.", MascotMood.CELEBRATING)
                                            usedHintOnItem = false
                                            itemIdx = (itemIdx + 1) % ArabicCurriculum.letters.size
                                            callbacks.onSaveSession(ReadingRoomId.HARAKAT_ROOM, mode.name, itemIdx)
                                        } else {
                                            onFeedback("حَاوِلْ مَرَّةً أُخْرَى! ${targetHaraka.ruleNoteAr}", MascotMood.ENCOURAGING)
                                        }
                                    }
                                    .testTag("harakat_option_${opt.id}"),
                                shape = RoundedCornerShape(18.dp),
                                color = Color(opt.colorHex).copy(alpha = 0.14f),
                                border = BorderStroke(2.dp, Color(opt.colorHex))
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = if (mode == HarakatRoomMode.DISCRIMINATE_MARK) opt.titleAr else label,
                                        fontSize = if (mode == HarakatRoomMode.DISCRIMINATE_MARK) 14.sp else 30.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(opt.colorHex),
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

private enum class MaddRoomMode(val titleAr: String) {
    DISCOVER("قَصِيرٌ وَطَوِيلٌ"),
    HEAR_AND_COMPARE("اسْمَعْ وَمَيِّزْ"),
    ATTACH_MADD("اخْتَرْ حَرْفَ الْمَدِّ"),
    SPOT_MADD_IN_WORD("أَيْنَ الْمَدُّ؟")
}

@Composable
fun MaddRoomContent(
    readingProgress: ReadingCastleProgressState,
    ttsArabicStatus: TtsArabicStatus,
    callbacks: ReadingRoomCallbacks,
    onFeedback: (String, MascotMood) -> Unit,
    hintSignal: Int
) {
    val context = LocalContext.current
    val initialModeName = readingProgress.currentActivityByRoom[ReadingRoomId.MADD_ROOM.id]
    var mode by remember {
        mutableStateOf(MaddRoomMode.values().firstOrNull { it.name == initialModeName } ?: MaddRoomMode.DISCOVER)
    }
    var pairIdx by remember {
        mutableIntStateOf(
            (readingProgress.activeItemIndexByRoom[ReadingRoomId.MADD_ROOM.id] ?: 0)
                .coerceIn(0, ArabicSyllableCatalog.maddPairs.lastIndex)
        )
    }
    var highlightLong by remember { mutableStateOf(true) }
    var usedHint by remember { mutableStateOf(false) }

    val pair = ArabicSyllableCatalog.maddPairs[pairIdx % ArabicSyllableCatalog.maddPairs.size]
    val accent = Color(pair.maddKind.colorHex)

    LaunchedEffect(hintSignal) {
        if (hintSignal > 0) {
            usedHint = true
            onFeedback(pair.maddKind.ruleAr, MascotMood.HINTING)
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MaddRoomMode.values().forEach { m ->
            val selected = m == mode
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable {
                        mode = m
                        usedHint = false
                        callbacks.onSaveSession(ReadingRoomId.MADD_ROOM, m.name, pairIdx)
                    }
                    .testTag("madd_room_mode_${m.name}"),
                shape = RoundedCornerShape(16.dp),
                color = if (selected) Color(0xFF0284C7) else CardWhite,
                border = BorderStroke(1.5.dp, Color(0xFF0284C7))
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
        border = BorderStroke(2.dp, accent.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (mode) {
                MaddRoomMode.DISCOVER -> {
                    Text(
                        text = pair.maddKind.titleAr,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent
                    )
                    MaddSoundWaveVisualizer(
                        shortLabel = pair.shortSyllable,
                        longLabel = pair.longSyllable,
                        maddKind = pair.maddKind,
                        highlightLong = highlightLong
                    )
                    Text(
                        text = "مِثَالٌ: ${pair.exampleWord}",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepBlue
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Huroofi3DButton(
                            text = "قَصِيرٌ (${pair.shortSyllable})",
                            icon = Icons.Default.VolumeUp,
                            onClick = {
                                highlightLong = false
                                callbacks.onPlayClip(pair.audioShortClipId, pair.shortSyllable)
                            },
                            style = ButtonStyle3D.BLUE,
                            height = 50.dp,
                            modifier = Modifier.weight(1f),
                            testTag = "madd_play_short"
                        )
                        Huroofi3DButton(
                            text = "طَوِيلٌ (${pair.longSyllable})",
                            icon = Icons.Default.VolumeUp,
                            onClick = {
                                highlightLong = true
                                callbacks.onPlayClip(pair.audioLongClipId, pair.longSyllable)
                            },
                            style = ButtonStyle3D.ORANGE,
                            height = 50.dp,
                            modifier = Modifier.weight(1f),
                            testTag = "madd_play_long"
                        )
                    }
                    Huroofi3DButton(
                        text = "الْمِثَالُ التَّالِي",
                        icon = Icons.Default.ArrowForward,
                        onClick = {
                            pairIdx = (pairIdx + 1) % ArabicSyllableCatalog.maddPairs.size
                            callbacks.onSaveSession(ReadingRoomId.MADD_ROOM, mode.name, pairIdx)
                        },
                        style = ButtonStyle3D.GREEN,
                        height = 50.dp,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "madd_next_btn"
                    )
                }

                MaddRoomMode.HEAR_AND_COMPARE -> {
                    val audioReady = ArabicReadingEngine.canScoreListeningExercise(
                        context = context,
                        clipId = pair.audioLongClipId,
                        ttsStatus = ttsArabicStatus,
                        requireReviewedSpeech = true
                    )
                    Text(
                        text = "اسْمَعِ الْمَقْطَعَ وَاخْتَرْ: هَلْ هُوَ قَصِيرٌ أَمْ مَدٌّ طَوِيلٌ (${pair.shortSyllable} / ${pair.longSyllable})؟",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepBlue,
                        textAlign = TextAlign.Center
                    )
                    Huroofi3DButton(
                        text = "اسْمَعِ الْمَقْطَعَ الطَّوِيلَ",
                        icon = Icons.Default.VolumeUp,
                        onClick = { callbacks.onPlayClip(pair.audioLongClipId, pair.longSyllable) },
                        style = ButtonStyle3D.BLUE,
                        height = 52.dp,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "madd_hear_quiz_play"
                    )
                    if (!audioReady) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "صَوْتُ التَّطْبِيقِ يَعْمَلُ دُونَ إِنْتَرْنِت لِلِاسْتِمَاعِ الْحُرِّ؛ وَلِاحْتِسَابِ النُّجُومِ وَالتَّقَدُّمِ انْتَقِلْ لِتَمْرِينِ الْمَدِّ الْبَصَرِيِّ.",
                                fontSize = 11.sp,
                                color = Color(0xFFB45309),
                                textAlign = TextAlign.Center
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF0284C7),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        mode = MaddRoomMode.ATTACH_MADD
                                        usedHint = false
                                        callbacks.onSaveSession(ReadingRoomId.MADD_ROOM, mode.name, pairIdx)
                                    }
                                    .testTag("madd_switch_visual_mode")
                            ) {
                                Text(
                                    text = "الِانْتِقَالُ لِتَمْرِينِ الْمَدِّ الْبَصَرِيِّ",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CardWhite,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(pair.shortSyllable to false, pair.longSyllable to true).forEach { (textOpt, isLongTarget) ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable {
                                        if (audioReady) {
                                            callbacks.onRecordOutcome(
                                                ReadingRoomId.MADD_ROOM,
                                                pair.id,
                                                SkillType.MADD_DISCRIMINATION,
                                                ActivityType.READING_MADD_PRACTICE,
                                                isLongTarget,
                                                usedHint,
                                                false,
                                                pair.baseLetterChar,
                                                if (isLongTarget && !usedHint) "rc_madd_${pair.id}" else null,
                                                if (isLongTarget && !usedHint) 2 else 0,
                                                if (isLongTarget) "madd_${pair.maddKind.id}" else null
                                            )
                                        }
                                        if (isLongTarget) {
                                            onFeedback("مُمْتَازٌ! هَذَا صَوْتُ الْمَدِّ الطَّوِيلِ: ${pair.longSyllable}", MascotMood.CELEBRATING)
                                            usedHint = false
                                            pairIdx = (pairIdx + 1) % ArabicSyllableCatalog.maddPairs.size
                                            callbacks.onSaveSession(ReadingRoomId.MADD_ROOM, mode.name, pairIdx)
                                        } else {
                                            onFeedback("انْتَبِهْ لِطُولِ الصَّوْتِ: ${pair.maddKind.ruleAr}", MascotMood.ENCOURAGING)
                                        }
                                    }
                                    .testTag("madd_compare_${if (isLongTarget) "long" else "short"}"),
                                shape = RoundedCornerShape(18.dp),
                                color = if (isLongTarget) accent.copy(alpha = 0.14f) else Color(0xFFF1F5F9),
                                border = BorderStroke(2.dp, accent)
                            ) {
                                Text(
                                    text = textOpt,
                                    style = arabicDisplayTextStyle(),
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DeepBlue,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 14.dp)
                                )
                            }
                        }
                    }
                }

                MaddRoomMode.ATTACH_MADD, MaddRoomMode.SPOT_MADD_IN_WORD -> {
                    Text(
                        text = if (mode == MaddRoomMode.ATTACH_MADD) {
                            "أَيُّ حَرْفِ مَدٍّ يُنَاسِبُ (${pair.shortSyllable}) لِيُصْبِحَ مَدًّا طَوِيلًا (${pair.longSyllable})؟"
                        } else {
                            "انْظُرْ إِلَى كَلِمَةِ (${pair.exampleWord})؛ مَا نَوْعُ الْمَدِّ فِيهَا؟"
                        },
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepBlue,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (mode == MaddRoomMode.ATTACH_MADD) "${pair.shortSyllable} + ؟" else pair.exampleWord,
                        style = arabicDisplayTextStyle(),
                        fontSize = 42.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MaddKind.values().forEach { mk ->
                            val isCorrect = if (mode == MaddRoomMode.SPOT_MADD_IN_WORD) {
                                ArabicReadingEngine.wordContainsMaddKind(pair.exampleWord, mk)
                            } else {
                                mk == pair.maddKind
                            }
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable {
                                        callbacks.onRecordOutcome(
                                            ReadingRoomId.MADD_ROOM,
                                            pair.id,
                                            SkillType.MADD_DISCRIMINATION,
                                            ActivityType.READING_MADD_PRACTICE,
                                            isCorrect,
                                            usedHint,
                                            !usedHint,
                                            pair.baseLetterChar,
                                            if (isCorrect && !usedHint) "rc_madd_rule_${pair.id}" else null,
                                            if (isCorrect && !usedHint) 3 else 0,
                                            if (isCorrect) "madd_spot_${mk.id}" else null
                                        )
                                        if (isCorrect) {
                                            onFeedback("أَحْسَنْتَ! ${pair.maddKind.titleAr} فِي ${pair.exampleWord}", MascotMood.CELEBRATING)
                                            usedHint = false
                                            pairIdx = (pairIdx + 1) % ArabicSyllableCatalog.maddPairs.size
                                            callbacks.onSaveSession(ReadingRoomId.MADD_ROOM, mode.name, pairIdx)
                                        } else {
                                            onFeedback("تَذَكَّرْ: ${pair.maddKind.ruleAr}", MascotMood.ENCOURAGING)
                                        }
                                    }
                                    .testTag("madd_kind_option_${mk.id}"),
                                shape = RoundedCornerShape(18.dp),
                                color = Color(mk.colorHex).copy(alpha = 0.14f),
                                border = BorderStroke(2.dp, Color(mk.colorHex))
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = mk.maddLetter,
                                        style = arabicDisplayTextStyle(),
                                        fontSize = 30.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(mk.colorHex)
                                    )
                                    Text(
                                        text = mk.titleAr.substringBefore("(").trim(),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextDark,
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
