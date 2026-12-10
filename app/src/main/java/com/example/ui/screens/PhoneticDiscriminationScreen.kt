package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Hearing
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.ui.platform.LocalContext
import com.example.ui.components.arabicDisplayTextStyle
import com.example.ui.components.displayGraphemeCount
import com.example.audio.AudioCatalog
import com.example.audio.TtsArabicStatus
import com.example.data.model.ArabicCurriculum
import com.example.engine.ActivityType
import com.example.engine.SkillType
import com.example.reading.ArabicReadingEngine
import com.example.ui.components.ButtonStyle3D
import com.example.ui.components.CircularIconButton3D
import com.example.ui.components.Huroofi3DButton
import com.example.ui.components.HuroofiAnimatedBackground
import com.example.ui.components.HuroofiBackgroundVariant
import com.example.ui.components.HuroofiCartoonIllustration
import com.example.ui.components.HuroofiPoseFigure
import com.example.ui.components.LearningMoment
import com.example.ui.components.HuroofiSpeechBubble
import com.example.ui.components.HuroofiStarCounter
import com.example.ui.components.HuroofiWoodHeaderBanner
import com.example.ui.components.MascotMood
import com.example.ui.theme.ButtonGoldShadow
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
import com.example.ui.theme.MintLight
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark
import java.util.UUID

enum class PhoneticExerciseMode(val titleAr: String) {
    HEAR_LETTER_PICK_LETTER("اسْمَعِ الْحَرْفَ وَاخْتَرْهُ"),
    HEAR_WORD_PICK_IMAGE("اسْمَعِ الْكَلِمَةَ وَاخْتَرْ صُورَتَهَا"),
    CONFUSABLE_PAIR("تَمْيِيزُ الْحُرُوفِ الْمُتَقَارِبَةِ سَمْعًا"),
    HARAKAT_SHORT_VS_LONG("الْحَرَكَةُ وَالْمَدُّ الطَّوِيلُ"),
    FIRST_LETTER_OF_WORD("الْحَرْفُ الْأَوَّلُ مِنَ الْكَلِمَةِ")
}

data class PhoneticChoiceOption(
    val id: String,
    val primaryDisplay: String,
    val secondaryLabel: String = "",
    val isCorrect: Boolean
)

data class PhoneticRoundQuestion(
    val mode: PhoneticExerciseMode,
    val targetId: String,
    val linkedLetterChar: String?,
    val skillType: SkillType,
    val promptTextAr: String,
    val audioClipId: String?,
    val spokenPromptText: String,
    val options: List<PhoneticChoiceOption>
)

@Composable
fun PhoneticDiscriminationScreen(
    initialLetterIndex: Int = 0,
    stars: Int,
    ttsArabicStatus: TtsArabicStatus = TtsArabicStatus.READY_OFFLINE,
    onNavigateBack: () -> Unit,
    onPlayClip: (clipId: String, fallbackText: String?) -> Unit = { _, _ -> },
    onSpeakText: (String) -> Unit = {},
    onStopAudio: () -> Unit = {},
    onRecordAttempt: (
        attemptId: String,
        targetId: String,
        skillType: SkillType,
        activityType: ActivityType,
        isCorrect: Boolean,
        linkedLetterChar: String?,
        claimKey: String?
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val sessionId = remember { UUID.randomUUID().toString() }
    var roundIndex by remember { mutableIntStateOf(0) }
    var playedIntro by rememberSaveable("phonetic_intro_spoken") { mutableStateOf(false) }

    val question = remember(roundIndex, initialLetterIndex) {
        buildPhoneticQuestionForRound(roundIndex, initialLetterIndex)
    }
    val questionNonce = remember(roundIndex) { UUID.randomUUID().toString() }
    var answeredCorrectly by remember(questionNonce) { mutableStateOf<Boolean?>(null) }
    var wrongAttemptsInRound by remember(questionNonce) { mutableIntStateOf(0) }
    var useVisualAlternative by remember(questionNonce) { mutableStateOf(false) }

    fun playCurrentPromptAudio() {
        val clipId = question.audioClipId
        if (clipId != null) {
            onPlayClip(clipId, question.spokenPromptText)
        } else {
            onSpeakText(question.spokenPromptText)
        }
    }

    LaunchedEffect(questionNonce) {
        if (!playedIntro) {
            playedIntro = true
        }
        playCurrentPromptAudio()
    }

    DisposableEffect(Unit) {
        onDispose {
            onStopAudio()
        }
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
                    onClick = {
                        onStopAudio()
                        onNavigateBack()
                    },
                    size = 48.dp,
                    backgroundColor = ButtonPurpleBottom,
                    shadowColor = ButtonPurpleShadow,
                    contentDescription = "رُجُوعٌ",
                    testTag = "phonetic_back_button"
                )

                HuroofiWoodHeaderBanner(
                    title = "التَّمْيِيزُ الصَّوْتِيُّ (${roundIndex + 1})",
                    leadingIcon = Icons.Default.Hearing,
                    fontSize = 14
                )

                HuroofiStarCounter(stars = stars)
            }

            Spacer(modifier = Modifier.height(10.dp))

            val context = LocalContext.current
            val requireReviewedSpeech = question.mode == PhoneticExerciseMode.CONFUSABLE_PAIR ||
                question.mode == PhoneticExerciseMode.HARAKAT_SHORT_VS_LONG
            val policyDecision = AudioCatalog.evaluateUsagePolicy(
                context = context,
                clipId = question.audioClipId,
                ttsStatus = ttsArabicStatus
            )
            val canScoreListening = if (requireReviewedSpeech) {
                policyDecision.canScoreSensitivePhonetics
            } else {
                policyDecision.canScoreStandardListening
            }
            val showAudioReadinessBanner = !canScoreListening && (
                requireReviewedSpeech || !policyDecision.canPlayAudio || policyDecision.hasUnresolvedReviewFlag
            )
            if (showAudioReadinessBanner) {
                val hasBundledClip = policyDecision.isBundledValid
                val bannerTitle = when {
                    useVisualAlternative -> "تَحَدِّي التَّمْيِيزِ الْبَصَرِيِّ الْبَدِيلُ"
                    hasBundledClip && policyDecision.hasUnresolvedReviewFlag ->
                        "تَدْرِيبٌ سَمْعِيٌّ حُرٌّ (قَيْدُ الْمُرَاجَعَةِ الصَّوْتِيَّةِ)"
                    hasBundledClip ->
                        "تَدْرِيبٌ سَمْعِيٌّ حُرٌّ — صَوْتُ التَّطْبِيقِ يَعْمَلُ دُونَ إِنْتَرْنِت"
                    else ->
                        "الصَّوْتُ غَيْرُ مُتَاحٍ لِهَذَا التَّمْرِينِ حَالِيًّا"
                }
                val bannerBody = when {
                    useVisualAlternative ->
                        "تَتَدَرَّبُ الْآنَ عَلَى التَّمْيِيزِ الْبَصَرِيِّ لِلْحَرْفِ وَالْحَرَكَةِ، وَتُحْتَسَبُ نُجُومُ التَّمْيِيزِ الْبَصَرِيِّ فَقَطْ."
                    hasBundledClip && policyDecision.hasUnresolvedReviewFlag ->
                        "يُمْكِنُكَ سَمَاعُ الْمَقْطَعِ وَالتَّدَرُّبُ بِحُرِّيَّةٍ؛ وَلِحِفْظِ تَقَدُّمِكَ يُمْكِنُكَ اخْتِيَارُ التَّحَدِّي الْبَصَرِيِّ أَدْنَاهُ."
                    hasBundledClip ->
                        "يُمْكِنُكَ الِاسْتِمَاعُ بِحُرِّيَّةٍ (تُحْتَسَبُ نُجُومُ الِاسْتِمَاعِ بَعْدَ الْمُرَاجَعَةِ السَّمْعِيَّةِ). يُمْكِنُكَ أَيْضًا تَجْرِبَةُ التَّحَدِّي الْبَصَرِيِّ لِكَسْبِ التَّقَدُّمِ!"
                    else ->
                        "يُمْكِنُكَ مُتَابَعَةُ التَّعَلُّمِ عَبْرَ التَّحَدِّي الْبَصَرِيِّ الْبَدِيلِ أَدْنَاهُ دُونَ تَوَقُّفٍ."
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (useVisualAlternative) MintLight else ButtonGoldTop.copy(alpha = 0.25f),
                    border = BorderStroke(1.5.dp, if (useVisualAlternative) FreshGreen else ButtonGoldShadow),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .testTag("phonetic_tts_warning_banner")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (useVisualAlternative) Icons.Default.CheckCircle else Icons.Default.Warning,
                                contentDescription = null,
                                tint = if (useVisualAlternative) DarkGreen else CheerfulRed,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = bannerTitle,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DeepBlue
                                )
                                Text(
                                    text = bannerBody,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                            }
                        }
                        if (!useVisualAlternative) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = DeepPurple,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        useVisualAlternative = true
                                        answeredCorrectly = null
                                        wrongAttemptsInRound = 0
                                    }
                                    .testTag("phonetic_switch_visual_alternative")
                            ) {
                                Text(
                                    text = "جَرِّبِ التَّحَدِّيَ الْبَصَرِيَّ الْبَدِيلَ لِكَسْبِ النُّجُومِ",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CardWhite,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Mode & Sound Hero Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(8.dp, RoundedCornerShape(28.dp)),
                shape = RoundedCornerShape(28.dp),
                color = CreamCardTop,
                border = BorderStroke(2.5.dp, GoldBevelMid)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MintLight,
                        border = BorderStroke(1.dp, FreshGreen.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = question.mode.titleAr,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkGreen,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (useVisualAlternative) {
                            "التَّحَدِّي الْبَصَرِيُّ: طَابِقْ مَا تَرَاهُ أَمَامَكَ مَعَ الْخِيَارِ الصَّحِيحِ!"
                        } else {
                            question.promptTextAr
                        },
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepBlue,
                        textAlign = TextAlign.Center
                    )

                    if (useVisualAlternative) {
                        Spacer(modifier = Modifier.height(10.dp))
                        val visualHint = AudioCatalog.getConfusionGroupFor(question.targetId)?.hintArabic
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SkyBlueLight.copy(alpha = 0.4f),
                            border = BorderStroke(1.5.dp, DeepBlue.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("phonetic_visual_clue_box")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "الْمَطْلُوبُ بَصَرِيًّا: ${question.spokenPromptText}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DeepPurple,
                                    textAlign = TextAlign.Center
                                )
                                if (!visualHint.isNullOrBlank()) {
                                    Text(
                                        text = visualHint,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextDark,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Big 3D Speaker Replay Button (>= 48dp)
                    Surface(
                        shape = CircleShape,
                        color = ButtonGoldTop,
                        shadowElevation = 8.dp,
                        modifier = Modifier
                            .size(92.dp)
                            .border(4.dp, CardWhite, CircleShape)
                            .border(1.5.dp, ButtonGoldShadow, CircleShape)
                            .clip(CircleShape)
                            .clickable { playCurrentPromptAudio() }
                            .testTag("phonetic_replay_button")
                    ) {
                        Box(
                            modifier = Modifier.background(
                                Brush.verticalGradient(listOf(ButtonGoldTop, ButtonGoldShadow.copy(alpha = 0.25f)))
                            ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = "إِعَادَةُ الصَّوْتِ",
                                tint = TextDark,
                                modifier = Modifier.size(44.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "اضْغَطْ لِتَسْمَعَ الصَّوْتَ مَرَّةً أُخْرَى",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark.copy(alpha = 0.78f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Choice Cards (randomized position every round)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                question.options.forEachIndexed { idx, opt ->
                    val isWinnerShown = answeredCorrectly == true && opt.isCorrect
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 132.dp)
                            .shadow(6.dp, RoundedCornerShape(24.dp))
                            .clip(RoundedCornerShape(24.dp))
                            .border(
                                width = if (isWinnerShown) 3.5.dp else 2.dp,
                                color = if (isWinnerShown) FreshGreen else GoldBevelMid,
                                shape = RoundedCornerShape(24.dp)
                            )
                            .clickable(enabled = answeredCorrectly != true) {
                                val visualSkill = when (question.mode) {
                                    PhoneticExerciseMode.CONFUSABLE_PAIR -> SkillType.SIMILAR_LETTERS_DISCRIMINATION
                                    PhoneticExerciseMode.HARAKAT_SHORT_VS_LONG -> SkillType.HARAKAT
                                    else -> SkillType.VISUAL_RECOGNITION
                                }
                                val visualActivity = when (question.mode) {
                                    PhoneticExerciseMode.CONFUSABLE_PAIR -> ActivityType.SIMILAR_LETTER_QUIZ
                                    PhoneticExerciseMode.HARAKAT_SHORT_VS_LONG -> ActivityType.HARAKAT_QUIZ
                                    else -> ActivityType.LETTER_QUIZ
                                }
                                val allowAttemptScoring = canScoreListening || useVisualAlternative
                                val activeSkill = if (useVisualAlternative) visualSkill else question.skillType
                                val activeActivity = if (useVisualAlternative) visualActivity else ActivityType.PHONETIC_DISCRIMINATION
                                val claimPrefix = if (useVisualAlternative) "phonetic_visual" else "phonetic"
                                val attemptIdPrefix = if (useVisualAlternative) "phon_vis" else "phon"

                                if (opt.isCorrect) {
                                    answeredCorrectly = true
                                    if (allowAttemptScoring) {
                                        onRecordAttempt(
                                            "${attemptIdPrefix}_${sessionId}_r${roundIndex}_ok",
                                            question.targetId,
                                            activeSkill,
                                            activeActivity,
                                            true,
                                            question.linkedLetterChar,
                                            "${claimPrefix}_${question.mode.name}_${question.targetId}"
                                        )
                                    }
                                    onPlayClip("feedback_excellent", "مُمْتَازٌ يَا بَطَلُ! إِجَابَةٌ صَحِيحَةٌ!")
                                } else {
                                    wrongAttemptsInRound += 1
                                    answeredCorrectly = false
                                    if (allowAttemptScoring) {
                                        onRecordAttempt(
                                            "${attemptIdPrefix}_${sessionId}_r${roundIndex}_err_$wrongAttemptsInRound",
                                            question.targetId,
                                            activeSkill,
                                            activeActivity,
                                            false,
                                            question.linkedLetterChar,
                                            null
                                        )
                                    }
                                    onPlayClip("feedback_try_again", "حَاوِلْ مَرَّةً أُخْرَى، أَنْتَ تَتَقَدَّمُ!")
                                }
                            }
                            .testTag("phonetic_choice_$idx"),
                        shape = RoundedCornerShape(24.dp),
                        color = if (isWinnerShown) MintLight else CreamCardTop
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            if (question.mode == PhoneticExerciseMode.HEAR_WORD_PICK_IMAGE) {
                                HuroofiCartoonIllustration(
                                    key = opt.id,
                                    contentDescription = opt.id,
                                    modifier = Modifier.size(72.dp),
                                    preferPhoto = false
                                )
                            } else {
                                Text(
                                    text = if (opt.primaryDisplay == "هـ") "ه" else opt.primaryDisplay,
                                    style = arabicDisplayTextStyle(),
                                    fontSize = if (displayGraphemeCount(opt.primaryDisplay) <= 3) 42.sp else 24.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isWinnerShown) DarkGreen else CheerfulRed,
                                    textAlign = TextAlign.Center
                                )
                            }
                            if (opt.secondaryLabel.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = opt.secondaryLabel,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepPurple,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            if (answeredCorrectly == true) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MintLight,
                    border = BorderStroke(2.dp, FreshGreen),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        HuroofiPoseFigure(
                            moment = LearningMoment.ACHIEVEMENT,
                            mood = MascotMood.CELEBRATING,
                            height = 84.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = DarkGreen,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "أَحْسَنْتَ! تَمْيِيزٌ سَمْعِيٌّ رَائِعٌ!",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkGreen
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Huroofi3DButton(
                    text = "التَّمْرِينُ التَّالِي",
                    icon = Icons.Default.Refresh,
                    onClick = { roundIndex += 1 },
                    style = ButtonStyle3D.GREEN,
                    fontSize = 16,
                    height = 54.dp,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "phonetic_next_button"
                )
            } else if (answeredCorrectly == false) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HuroofiPoseFigure(
                        moment = LearningMoment.RETRY,
                        mood = MascotMood.ENCOURAGING,
                        height = 88.dp
                    )
                    HuroofiSpeechBubble(
                        message = "لَا بَأْسَ! اضْغَطْ عَلَى السَّمَّاعَةِ وَحَاوِلْ مُجَدَّدًا.",
                        accentColor = DeepPurple,
                        onReplayAudio = { playCurrentPromptAudio() },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Spacer(modifier = Modifier.navigationBarsPadding())
        }
    }
}

internal fun buildPhoneticQuestionForRound(roundIndex: Int, initialLetterIndex: Int): PhoneticRoundQuestion {
    val letters = ArabicCurriculum.letters
    val modes = PhoneticExerciseMode.values()
    val mode = modes[roundIndex % modes.size]
    val baseIdx = (initialLetterIndex + roundIndex * 3) % letters.size
    val targetLetter = letters[baseIdx]
    val bundle = AudioCatalog.getLetterBundle(targetLetter.char)

    return when (mode) {
        PhoneticExerciseMode.HEAR_LETTER_PICK_LETTER -> {
            val distractors = letters.filter { it.char != targetLetter.char }.shuffled().take(2)
            val opts = (distractors.map { PhoneticChoiceOption(it.char, it.char, "", false) } +
                PhoneticChoiceOption(targetLetter.char, targetLetter.char, "", true)).shuffled()
            PhoneticRoundQuestion(
                mode = mode,
                targetId = targetLetter.char,
                linkedLetterChar = targetLetter.char,
                skillType = SkillType.PHONETIC_RECOGNITION,
                promptTextAr = "اسْمَعِ الصَّوْتَ جَيِّدًا وَاخْتَرِ الْحَرْفَ الْمُطَابِقَ!",
                audioClipId = bundle?.nameClipId,
                spokenPromptText = "حَرْفُ ${targetLetter.name}",
                options = opts
            )
        }

        PhoneticExerciseMode.HEAR_WORD_PICK_IMAGE -> {
            val targetBundle = bundle ?: AudioCatalog.letterBundles.first()
            val otherBundles = AudioCatalog.letterBundles.filter { it.letterChar != targetBundle.letterChar }.shuffled().take(2)
            val opts = (otherBundles.map { PhoneticChoiceOption(it.word1, it.word1Emoji, "", false) } +
                PhoneticChoiceOption(targetBundle.word1, targetBundle.word1Emoji, "", true)).shuffled()
            PhoneticRoundQuestion(
                mode = mode,
                targetId = targetBundle.letterChar,
                linkedLetterChar = targetBundle.letterChar,
                skillType = SkillType.PHONETIC_RECOGNITION,
                promptTextAr = "اسْمَعِ الْكَلِمَةَ وَاخْتَرِ الصُّورَةَ الصَّحِيحَةَ!",
                audioClipId = targetBundle.word1ClipId,
                spokenPromptText = targetBundle.word1,
                options = opts
            )
        }

        PhoneticExerciseMode.CONFUSABLE_PAIR -> {
            val groups = AudioCatalog.auditoryConfusionGroups
            val group = groups[roundIndex % groups.size]
            val pairChars = group.letters
            val correctChar = pairChars[roundIndex % pairChars.size]
            val partnerChar = pairChars.first { it != correctChar }
            val extraChar = letters.first { it.char != correctChar && it.char != partnerChar }.char
            val correctBundle = AudioCatalog.getLetterBundle(correctChar)
            val opts = listOf(
                PhoneticChoiceOption(correctChar, correctChar, "", true),
                PhoneticChoiceOption(partnerChar, partnerChar, "", false),
                PhoneticChoiceOption(extraChar, extraChar, "", false)
            ).shuffled()
            val targetLetterItem = letters.firstOrNull { it.char == correctChar }
            PhoneticRoundQuestion(
                mode = mode,
                targetId = correctChar,
                linkedLetterChar = correctChar,
                skillType = SkillType.SIMILAR_LETTERS_DISCRIMINATION,
                promptTextAr = "مَيِّزْ بَيْنَ (${group.pairLabel}): اخْتَرِ الْحَرْفَ الَّذِي تَسْمَعُهُ!",
                audioClipId = correctBundle?.nameClipId,
                spokenPromptText = "حَرْفُ ${targetLetterItem?.name ?: correctChar}",
                options = opts
            )
        }

        PhoneticExerciseMode.HARAKAT_SHORT_VS_LONG -> {
            val baaMaddPairs = listOf(
                Triple("بَ", "فَتْحَة قَصِيرَة", "letter_baa_fatha") to Triple("بَا", "مَدٌّ بِالْأَلِفِ", "madd_alif_baa"),
                Triple("بُ", "ضَمَّة قَصِيرَة", "letter_baa_damma") to Triple("بُو", "مَدٌّ بِالْوَاوِ", "madd_waw_baa"),
                Triple("بِ", "كَسْرَة قَصِيرَة", "letter_baa_kasra") to Triple("بِي", "مَدٌّ بِالْيَاءِ", "madd_yaa_baa")
            )
            val chosenPair = baaMaddPairs[roundIndex % baaMaddPairs.size]
            val askLong = (roundIndex / baaMaddPairs.size) % 2 == 1
            val correctTuple = if (askLong) chosenPair.second else chosenPair.first
            val wrongTuple = if (askLong) chosenPair.first else chosenPair.second
            val thirdTuple = baaMaddPairs[(roundIndex + 1) % baaMaddPairs.size].first
            val opts = listOf(
                PhoneticChoiceOption(correctTuple.first, correctTuple.first, correctTuple.second, true),
                PhoneticChoiceOption(wrongTuple.first, wrongTuple.first, wrongTuple.second, false),
                PhoneticChoiceOption(thirdTuple.first, thirdTuple.first, thirdTuple.second, false)
            ).shuffled()
            PhoneticRoundQuestion(
                mode = mode,
                targetId = "ب",
                linkedLetterChar = "ب",
                skillType = SkillType.HARAKAT,
                promptTextAr = "هَلْ سَمِعْتَ حَرَكَةً قَصِيرَةً أَمْ مَدًّا طَوِيلًا؟ اخْتَرْ!",
                audioClipId = correctTuple.third,
                spokenPromptText = "${correctTuple.first} ... ${correctTuple.second}",
                options = opts
            )
        }

        PhoneticExerciseMode.FIRST_LETTER_OF_WORD -> {
            val targetBundle = bundle ?: AudioCatalog.letterBundles.first()
            val others = letters.filter { it.char != targetBundle.letterChar }.shuffled().take(2)
            val opts = (others.map { PhoneticChoiceOption(it.char, it.char, "", false) } +
                PhoneticChoiceOption(targetBundle.letterChar, targetBundle.letterChar, "", true)).shuffled()
            PhoneticRoundQuestion(
                mode = mode,
                targetId = targetBundle.letterChar,
                linkedLetterChar = targetBundle.letterChar,
                skillType = SkillType.PHONETIC_RECOGNITION,
                promptTextAr = "اسْمَعِ الْكَلِمَةَ، بِأَيِّ حَرْفٍ تَبْدَأُ؟",
                audioClipId = targetBundle.word1ClipId,
                spokenPromptText = targetBundle.word1,
                options = opts
            )
        }
    }
}
