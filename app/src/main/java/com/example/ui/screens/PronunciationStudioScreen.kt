package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.audio.ActiveAudioState
import com.example.audio.AudioCatalog
import com.example.audio.AudioSettingsState
import com.example.audio.LocalVoiceRecorder
import com.example.audio.VoicePracticeRecorderState
import com.example.data.model.ArabicCurriculum
import com.example.data.model.CharacterCompanion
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
import com.example.ui.theme.AmberDark
import com.example.ui.theme.ButtonGoldShadow
import com.example.ui.theme.ButtonGoldTop
import com.example.ui.theme.ButtonPurpleBottom
import com.example.ui.theme.ButtonPurpleShadow
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CheerfulRed
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.LilacLight
import com.example.ui.theme.LocalAnimationsActive
import com.example.ui.theme.MintLight
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextMuted
import com.example.ui.theme.WarmOrange

@Composable
fun PronunciationStudioScreen(
    letterIndex: Int,
    stars: Int,
    audioSettings: AudioSettingsState = AudioSettingsState(),
    activeAudioState: ActiveAudioState = ActiveAudioState(),
    voiceRecorder: LocalVoiceRecorder? = null,
    onNavigateBack: () -> Unit,
    onSelectLetter: (Int) -> Unit = {},
    onPlayClip: (clipId: String, fallbackText: String?) -> Unit = { _, _ -> },
    onSpeakText: (String) -> Unit = {},
    onStopAudio: () -> Unit = {},
    onOpenPhoneticQuiz: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val safeIdx = letterIndex.coerceIn(0, ArabicCurriculum.letters.lastIndex)
    val letter = ArabicCurriculum.letters[safeIdx]
    val bundle = remember(letter.char) { AudioCatalog.getLetterBundle(letter.char) }

    var playedScreenIntro by rememberSaveable("pronunciation_intro_spoken") { mutableStateOf(false) }
    var permissionDeniedNote by remember { mutableStateOf(false) }

    val recorderState by (voiceRecorder?.state?.collectAsState()
        ?: remember { mutableStateOf(VoicePracticeRecorderState.IDLE) })
    val hasTempRecording by (voiceRecorder?.hasRecording?.collectAsState()
        ?: remember { mutableStateOf(false) })
    val recorderStatusText by (voiceRecorder?.statusMessage?.collectAsState()
        ?: remember { mutableStateOf("") })

    val isAudioActive = activeAudioState.isPlayingInstruction ||
        recorderState == VoicePracticeRecorderState.RECORDING ||
        recorderState == VoicePracticeRecorderState.PLAYING

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedNote = false
            onStopAudio()
            voiceRecorder?.startRecording()
        } else {
            permissionDeniedNote = true
        }
    }

    LaunchedEffect(Unit) {
        if (!playedScreenIntro) {
            playedScreenIntro = true
            onPlayClip(
                "instruction_pronunciation_studio",
                AudioCatalog.getClip("instruction_pronunciation_studio")?.arabicScriptWithTashkeel
            )
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            onStopAudio()
            voiceRecorder?.dispose()
        }
    }

    fun startRecordingWithConsentCheck() {
        if (!audioSettings.micRecordingParentApproved) return
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            permissionDeniedNote = false
            onStopAudio()
            voiceRecorder?.startRecordingIfApproved(audioSettings.micRecordingParentApproved)
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        HuroofiAnimatedBackground(variant = HuroofiBackgroundVariant.DEFAULT_SKY)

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
                    .padding(horizontal = 14.dp),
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
                        onClick = {
                            onStopAudio()
                            onNavigateBack()
                        },
                        size = 48.dp,
                        backgroundColor = ButtonPurpleBottom,
                        shadowColor = ButtonPurpleShadow,
                        contentDescription = "رُجُوعٌ",
                        testTag = "pronunciation_back_button"
                    )

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = CardWhite,
                        shadowElevation = 4.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = null,
                                tint = DeepPurple,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "اسْتُودْيُو النُّطْقِ",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepBlue
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularIconButton3D(
                            icon = Icons.Default.VolumeUp,
                            onClick = {
                                onPlayClip(
                                    "instruction_pronunciation_studio",
                                    AudioCatalog.getClip("instruction_pronunciation_studio")?.arabicScriptWithTashkeel
                                )
                            },
                            size = 48.dp,
                            backgroundColor = ButtonGoldTop,
                            shadowColor = ButtonGoldShadow,
                            iconTint = TextDark,
                            contentDescription = "إِعَادَةُ التَّوْجِيهِ",
                            testTag = "pronunciation_replay_instruction"
                        )
                        HuroofiStarCounter(stars = stars)
                    }
                }

                // Robo Studio Host Card + Live Audio Visualizer
                HuroofiAdventureCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentColor = DeepBlue
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HuroofiMascot(
                            companion = CharacterCompanion.ROBOT,
                            mood = if (activeAudioState.isPlayingInstruction) MascotMood.TALKING else MascotMood.HAPPY,
                            size = 54.dp,
                            isSpeaking = activeAudioState.isPlayingInstruction,
                            modifier = Modifier.testTag("pronunciation_robo_guide"),
                            onClick = {
                                onPlayClip(
                                    "feedback_listen_carefully",
                                    "اضْغَطْ عَلَى السَّمَّاعَةِ لِتَسْمَعَ الصَّوْتَ مَرَّةً أُخْرَى!"
                                )
                            }
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "رُوبُو يَقُولُ: اضْغَطْ لِتَسْمَعَ اسْمَ الْحَرْفِ ثُمَّ صَوْتَهُ مَعَ الْحَرَكَاتِ!",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepBlue
                            )
                            if (activeAudioState.missingStudioAssetClipId != null) {
                                Text(
                                    text = "مُلَاحَظَةٌ: مَلَفُّ النُّطْقِ الْبَشَرِيِّ (${activeAudioState.missingStudioAssetClipId}) غَيْرُ مُضَمَّنٍ بَعْدُ — يَعْمَلُ النُّطْقُ التَّوْجِيهِيُّ الْمُؤَقَّتُ.",
                                    fontSize = 10.sp,
                                    color = AmberDark,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        StudioEqualizerBars(isActive = isAudioActive)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Main Big Letter Card + Name & Isolated Sound Buttons
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(8.dp, RoundedCornerShape(28.dp))
                        .border(3.dp, CardWhite, RoundedCornerShape(28.dp)),
                    shape = RoundedCornerShape(28.dp),
                    color = CardWhite
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            CircularIconButton3D(
                                icon = Icons.AutoMirrored.Filled.ArrowBack,
                                onClick = { if (safeIdx > 0) onSelectLetter(safeIdx - 1) },
                                size = 48.dp,
                                backgroundColor = if (safeIdx > 0) ButtonPurpleBottom else Color.LightGray,
                                shadowColor = ButtonPurpleShadow,
                                contentDescription = "الْحَرْفُ السَّابِقُ",
                                testTag = "pronunciation_prev_letter"
                            )

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = letter.char,
                                    fontSize = 74.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CheerfulRed
                                )
                                Text(
                                    text = "الِاسْمُ: حَرْفُ ${letter.name}",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DeepPurple
                                )
                            }

                            CircularIconButton3D(
                                icon = Icons.AutoMirrored.Filled.ArrowForward,
                                onClick = { if (safeIdx < ArabicCurriculum.letters.lastIndex) onSelectLetter(safeIdx + 1) },
                                size = 48.dp,
                                backgroundColor = if (safeIdx < ArabicCurriculum.letters.lastIndex) ButtonPurpleBottom else Color.LightGray,
                                shadowColor = ButtonPurpleShadow,
                                contentDescription = "الْحَرْفُ التَّالِي",
                                testTag = "pronunciation_next_letter"
                            )
                        }

                        if (bundle != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = LilacLight.copy(alpha = 0.72f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = bundle.phoneticGuidanceNote,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DeepPurple,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Huroofi3DButton(
                                text = "اسْمَعِ اسْمَ الْحَرْفِ",
                                icon = Icons.Default.VolumeUp,
                                onClick = {
                                    if (bundle != null) {
                                        onPlayClip(bundle.nameClipId, "حَرْفُ ${letter.name}")
                                    } else {
                                        onSpeakText("حَرْفُ ${letter.name}")
                                    }
                                },
                                style = ButtonStyle3D.PURPLE,
                                fontSize = 14,
                                height = 52.dp,
                                modifier = Modifier.weight(1f),
                                testTag = "pronunciation_listen_name"
                            )

                            Huroofi3DButton(
                                text = "صَوْتُ الْحَرْفِ",
                                icon = Icons.Default.GraphicEq,
                                onClick = {
                                    if (bundle != null) {
                                        onPlayClip(bundle.isolatedClipId, letter.char)
                                    } else {
                                        onSpeakText(letter.char)
                                    }
                                },
                                style = ButtonStyle3D.BLUE,
                                fontSize = 14,
                                height = 52.dp,
                                modifier = Modifier.weight(1f),
                                testTag = "pronunciation_listen_sound"
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Harakat + Sukun in Syllable Sounds Card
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
                                text = "اسْمَعِ الْحَرْفَ مَعَ الْحَرَكَاتِ وَالسُّكُونِ",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepBlue
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            letter.harakat.forEachIndexed { idx, h ->
                                val clipId = when (idx) {
                                    0 -> bundle?.fathaClipId
                                    1 -> bundle?.dammaClipId
                                    2 -> bundle?.kasraClipId
                                    else -> bundle?.sukunExampleClipId
                                }
                                val displayTop = if (idx == 3 && bundle != null) {
                                    bundle.sukunSyllableDisplay.substringBefore(" ")
                                } else {
                                    h.phonetic
                                }
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = SkyBlueLight.copy(alpha = 0.55f),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(74.dp)
                                        .border(1.5.dp, SkyBlue, RoundedCornerShape(16.dp))
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable {
                                            if (clipId != null) {
                                                onPlayClip(clipId, "${h.phonetic} ... ${h.exampleWord}")
                                            } else {
                                                onSpeakText("${h.phonetic} ... ${h.exampleWord}")
                                            }
                                        }
                                        .testTag("pronunciation_harakat_$idx")
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = displayTop,
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = DeepBlue
                                        )
                                        Text(
                                            text = h.name,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextDark
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (bundle != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                listOf(
                                    Triple(bundle.word1, bundle.word1Emoji, bundle.word1ClipId),
                                    Triple(bundle.word2, bundle.word2Emoji, bundle.word2ClipId)
                                ).forEachIndexed { wIdx, (wordTxt, artKey, wordClip) ->
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = MintLight.copy(alpha = 0.65f),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(68.dp)
                                            .border(1.5.dp, FreshGreen.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                                            .clip(RoundedCornerShape(18.dp))
                                            .clickable { onPlayClip(wordClip, wordTxt) }
                                            .testTag("pronunciation_word_$wIdx")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(horizontal = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Box(modifier = Modifier.size(40.dp)) {
                                                HuroofiCartoonIllustration(
                                                    key = artKey,
                                                    contentDescription = wordTxt,
                                                    modifier = Modifier.fillMaxSize(),
                                                    preferPhoto = false
                                                )
                                            }
                                            Text(
                                                text = wordTxt,
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = DeepBlue
                                            )
                                            Icon(
                                                imageVector = Icons.Default.VolumeUp,
                                                contentDescription = "اسْمَعْ $wordTxt",
                                                tint = DarkGreen,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Private Local Child Voice Mirror Card (Parental Gated, Zero Grading)
                HuroofiAdventureCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentColor = ButtonPurpleBottom
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = null,
                                tint = DeepPurple,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "مِرْآةُ الصَّوْتِ الْمَحَلِّيَّةُ (اخْتِيَارِيٌّ)",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepPurple
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "يُسَجَّلُ الصَّوْتُ مُؤَقَّتًا عَلَى الْجِهَازِ فَقَطْ لِتَسْمَعَهُ مَعَ أَهْلِكَ — بِلَا دَرَجَاتٍ وَبِلَا إِرْسَالٍ لِلْإِنْتَرْنِتِ.",
                            fontSize = 11.sp,
                            color = TextMuted,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        if (!audioSettings.micRecordingParentApproved) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = LilacLight.copy(alpha = 0.65f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("mic_parent_locked_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "مُقْفَلٌ بِإِذْنِ الْأَهْلِ",
                                        tint = DeepPurple,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Text(
                                        text = "لِحِمَايَةِ الْخُصُوصِيَّةِ: يُمْكِنُ لِلْأَهْلِ تَفْعِيلُ التَّسْجِيلِ الصَّوْتِيِّ الْمَحَلِّيِّ مِنْ لَوْحَةِ الْأَهْلِ.",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = DeepPurple
                                    )
                                }
                            }
                        } else {
                            if (permissionDeniedNote) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = WarmOrange.copy(alpha = 0.18f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 8.dp)
                                        .testTag("mic_permission_denied_notice")
                                ) {
                                    Text(
                                        text = "لَمْ يُمْنَحْ إِذْنُ الْمِيكْرُوفُونِ — يُمْكِنُكَ مُتَابَعَةُ الِاسْتِمَاعِ وَالتَّعَلُّمِ بِشَكْلٍ طَبِيعِيٍّ دَائِمًا!",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AmberDark,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val isRecording = recorderState == VoicePracticeRecorderState.RECORDING
                                Huroofi3DButton(
                                    text = if (isRecording) "أَوْقِفِ التَّسْجِيلَ" else "سَجِّلْ صَوْتَكَ",
                                    icon = if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
                                    onClick = {
                                        if (isRecording) {
                                            voiceRecorder?.stopRecording()
                                        } else {
                                            startRecordingWithConsentCheck()
                                        }
                                    },
                                    style = if (isRecording) ButtonStyle3D.ORANGE else ButtonStyle3D.PURPLE,
                                    fontSize = 14,
                                    height = 50.dp,
                                    modifier = Modifier.weight(1f),
                                    testTag = "pronunciation_record_button"
                                )

                                if (hasTempRecording && !isRecording) {
                                    Huroofi3DButton(
                                        text = if (recorderState == VoicePracticeRecorderState.PLAYING) "إِيقَافٌ" else "اسْمَعْ صَوْتَكَ",
                                        icon = if (recorderState == VoicePracticeRecorderState.PLAYING) Icons.Default.Stop else Icons.Default.PlayArrow,
                                        onClick = {
                                            if (recorderState == VoicePracticeRecorderState.PLAYING) {
                                                voiceRecorder?.stopPlayback()
                                            } else {
                                                voiceRecorder?.playRecording(onBeforePlay = { onStopAudio() })
                                            }
                                        },
                                        style = ButtonStyle3D.GREEN,
                                        fontSize = 14,
                                        height = 50.dp,
                                        modifier = Modifier.weight(1f),
                                        testTag = "pronunciation_play_own_button"
                                    )

                                    CircularIconButton3D(
                                        icon = Icons.Default.Delete,
                                        onClick = { voiceRecorder?.deleteTempRecording() },
                                        size = 50.dp,
                                        backgroundColor = CheerfulRed,
                                        shadowColor = Color(0xFFB91C1C),
                                        contentDescription = "حَذْفُ التَّسْجِيلِ",
                                        testTag = "pronunciation_delete_recording"
                                    )
                                }
                            }

                            if (recorderStatusText.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = recorderStatusText,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DarkGreen,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Quick Letter Jump Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ArabicCurriculum.letters.forEachIndexed { idx, item ->
                        val current = idx == safeIdx
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (current) DeepBlue else CardWhite)
                                .border(1.5.dp, if (current) ButtonGoldTop else SkyBlueLight, RoundedCornerShape(14.dp))
                                .clickable { onSelectLetter(idx) }
                                .testTag("pronunciation_jump_${item.char}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = item.char,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (current) CardWhite else DeepBlue
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Huroofi3DButton(
                    text = "تَمْرِينُ التَّمْيِيزِ الصَّوْتِيِّ",
                    icon = Icons.Default.GraphicEq,
                    onClick = {
                        onStopAudio()
                        onOpenPhoneticQuiz(safeIdx)
                    },
                    style = ButtonStyle3D.GREEN,
                    fontSize = 16,
                    height = 56.dp,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "pronunciation_open_quiz_button"
                )

                Spacer(modifier = Modifier.height(22.dp))
                Spacer(modifier = Modifier.navigationBarsPadding())
            }
        }
    }
}

@Composable
private fun StudioEqualizerBars(isActive: Boolean) {
    val animationsActive = LocalAnimationsActive.current
    val pulse = if (isActive && animationsActive) {
        val infinite = rememberInfiniteTransition(label = "studio_eq")
        val v by infinite.animateFloat(
            initialValue = 0.25f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(360, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "eq_bar"
        )
        v
    } else {
        0.22f
    }

    Row(
        modifier = Modifier
            .height(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(SkyBlueLight.copy(alpha = 0.45f))
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        val ratios = listOf(0.55f, 1f, 0.72f, 0.90f)
        ratios.forEachIndexed { idx, base ->
            val factor = if (isActive) ((base + pulse + idx * 0.15f) % 1f).coerceIn(0.28f, 1f) else 0.22f
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(26.dp * factor)
                    .clip(RoundedCornerShape(3.dp))
                    .background(if (isActive) FreshGreen else DeepBlue.copy(alpha = 0.35f))
            )
        }
    }
}
