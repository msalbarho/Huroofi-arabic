package com.example.ui.screens

import android.os.SystemClock
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.AudioCatalog
import com.example.data.local.GameRecordEntity
import com.example.game.GameDifficulty
import com.example.game.GameRecommendation
import com.example.game.GameSessionState
import com.example.game.GameType
import com.example.ui.components.CircularIconButton3D
import com.example.ui.components.HuroofiAnimatedBackground
import com.example.ui.components.HuroofiBackgroundVariant
import com.example.ui.components.HuroofiCartoonIllustration
import com.example.ui.components.HuroofiPoseFigure
import com.example.ui.components.LearningMoment
import com.example.ui.components.HuroofiSpeechBubble
import com.example.ui.components.HuroofiStarCounter
import com.example.ui.components.HuroofiWoodHeaderBanner
import com.example.ui.components.MascotMood
import com.example.ui.theme.AmberDark
import com.example.ui.theme.ButtonGoldTop
import com.example.ui.theme.ButtonPurpleBottom
import com.example.ui.theme.ButtonPurpleShadow
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CheerfulRed
import com.example.ui.theme.CreamCardBottom
import com.example.ui.theme.CreamCardTop
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.GoldBevelDark
import com.example.ui.theme.GoldBevelLight
import com.example.ui.theme.GoldBevelMid
import com.example.ui.theme.LocalAnimationsActive
import com.example.ui.theme.MintLight
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark
import com.example.ui.theme.WarmOrange
import com.example.ui.theme.WoodPlaqueBottom
import com.example.ui.theme.WoodPlaqueRim
import com.example.ui.theme.WoodPlaqueTop

@Composable
fun GamesHubScreen(
    stars: Int,
    onNavigateBack: () -> Unit,
    onOpenCarRacing: () -> Unit,
    onOpenBalloonPop: () -> Unit,
    onOpenWordTrain: () -> Unit,
    onOpenLetterAdventure: () -> Unit = {},
    onOpenLittleSupermarket: () -> Unit = {},
    onOpenSpaceAdventure: () -> Unit = {},
    onOpenAnimalRescue: () -> Unit = {},
    onOpenMagicMemory: () -> Unit = {},
    onOpenLetterFishing: () -> Unit = {},
    onOpenCityBuilder: () -> Unit = {},
    onOpenIceCreamShop: () -> Unit = {},
    onOpenRobotLab: () -> Unit = {},
    onSpeak: (String) -> Unit,
    onStopAudio: () -> Unit = {},
    recentGames: List<GameRecordEntity> = emptyList(),
    savedCarSession: GameSessionState? = null,
    savedBalloonSession: GameSessionState? = null,
    savedTrainSession: GameSessionState? = null,
    savedAdventureSession: GameSessionState? = null,
    savedMarketSession: GameSessionState? = null,
    savedSpaceSession: GameSessionState? = null,
    savedAnimalRescueSession: GameSessionState? = null,
    savedMagicMemorySession: GameSessionState? = null,
    savedLetterFishingSession: GameSessionState? = null,
    savedCitySession: GameSessionState? = null,
    savedIceCreamSession: GameSessionState? = null,
    savedRobotSession: GameSessionState? = null,
    recommendedDifficulty: GameDifficulty? = null,
    recommendedGame: GameRecommendation? = null,
    modifier: Modifier = Modifier,
    onPlayClip: (String, String?) -> Unit = { _, fallback -> if (fallback != null) onSpeak(fallback) }
) {
    var playedIntro by rememberSaveable("games_hub_intro") { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!playedIntro) {
            playedIntro = true
            onPlayClip(
                "instruction_games_hub",
                AudioCatalog.getClip("instruction_games_hub")?.arabicScriptWithTashkeel
                    ?: "اخْتَرْ لُعْبَتَكَ الْمُفَضَّلَةَ وَاسْتَمْتِعْ بِالتَّعَلُّمِ."
            )
        }
    }
    DisposableEffect(Unit) {
        onDispose { onStopAudio() }
    }

    fun bestScoreFor(vararg keywords: String): Int? =
        recentGames.filter { rec -> keywords.any { kw -> rec.gameName.contains(kw) } }.maxOfOrNull { it.score }

    val racingBest = remember(recentGames) { bestScoreFor("السَّيَّارَاتِ", "السيارات", "سَيَّارَاتِ") }
    val balloonBest = remember(recentGames) { bestScoreFor("الْبَالُونَاتِ", "البالونات", "بَالُونَاتِ") }
    val trainBest = remember(recentGames) { bestScoreFor("الْقِطَار", "قِطَارُ", "قطار") }
    val adventureBest = remember(recentGames) { bestScoreFor("مُغَامَرَةُ الْحُرُوفِ", "مغامرة") }
    val marketBest = remember(recentGames) { bestScoreFor("السُّوبَر مَارْكِت", "سوبر") }
    val spaceBest = remember(recentGames) { bestScoreFor("رِحْلَةُ الْفَضَاءِ", "الفضاء") }
    val rescueBest = remember(recentGames) { bestScoreFor("إِنْقَاذُ الْحَيَوَانَاتِ", "إنقاذ", "الحيوانات") }
    val memoryBest = remember(recentGames) { bestScoreFor("الذَّاكِرَةُ السِّحْرِيَّةُ", "الذاكرة", "السحرية") }
    val fishingBest = remember(recentGames) { bestScoreFor("صَيْدُ الْأَسْمَاكِ", "صيد", "الأسماك") }
    val cityBest = remember(recentGames) { bestScoreFor("بِنَاءُ الْمَدِينَةِ", "بناء المدينة", "الْمَدِينَةِ") }
    val iceBest = remember(recentGames) { bestScoreFor("مَتْجَرُ الْآيْس كْرِيمِ", "الآيس كريم", "آيس") }
    val robotBest = remember(recentGames) { bestScoreFor("مُخْتَبَرُ الرُّوبُوتِ", "الروبوت", "مختبر") }

    val openForGame: (GameType) -> Unit = { type ->
        when (type) {
            GameType.CAR_RACING -> onOpenCarRacing()
            GameType.BALLOON_POP -> onOpenBalloonPop()
            GameType.WORD_TRAIN -> onOpenWordTrain()
            GameType.LETTER_ADVENTURE -> onOpenLetterAdventure()
            GameType.LITTLE_SUPERMARKET -> onOpenLittleSupermarket()
            GameType.SPACE_ADVENTURE -> onOpenSpaceAdventure()
            GameType.ANIMAL_RESCUE -> onOpenAnimalRescue()
            GameType.MAGIC_MEMORY -> onOpenMagicMemory()
            GameType.LETTER_FISHING -> onOpenLetterFishing()
            GameType.CITY_BUILDER -> onOpenCityBuilder()
            GameType.ICE_CREAM_SHOP -> onOpenIceCreamShop()
            GameType.ROBOT_LABORATORY -> onOpenRobotLab()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        HuroofiAnimatedBackground(variant = HuroofiBackgroundVariant.MEADOW_ISLAND)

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
                    testTag = "games_hub_back"
                )

                HuroofiWoodHeaderBanner(
                    title = "حَدِيقَةُ الْأَلْعَابِ التَّعْلِيمِيَّةِ",
                    leadingIcon = Icons.Default.SportsEsports,
                    fontSize = 13,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 6.dp)
                )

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
                                onSpeak(
                                    AudioCatalog.getClip("instruction_games_hub")?.arabicScriptWithTashkeel
                                        ?: "اخْتَرْ لُعْبَتَكَ الْمُفَضَّلَةَ وَاسْتَمْتِعْ بِالتَّعَلُّمِ."
                                )
                            }
                            .testTag("games_hub_replay_instruction"),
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

            Spacer(modifier = Modifier.height(8.dp))

            // Companion welcome header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HuroofiPoseFigure(
                    moment = LearningMoment.INSTRUCTION,
                    mood = MascotMood.HAPPY,
                    height = 104.dp
                )
                HuroofiSpeechBubble(
                    message = "مَرْحَبًا يَا بَطَلُ! اخْتَرْ لُعْبَتَكَ الْمُفَضَّلَةَ وَارْبَحِ النُّجُومَ!",
                    accentColor = FreshGreen,
                    onReplayAudio = {
                        onSpeak(
                            AudioCatalog.getClip("instruction_games_hub")?.arabicScriptWithTashkeel
                                ?: "اخْتَرْ لُعْبَتَكَ الْمُفَضَّلَةَ وَاسْتَمْتِعْ بِالتَّعَلُّمِ."
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            // Smart Recommended Game Banner powered by LearningEngine / AdaptiveChallengeGenerator
            if (recommendedGame != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(8.dp, RoundedCornerShape(24.dp), ambientColor = GoldBevelDark.copy(alpha = 0.25f))
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { openForGame(recommendedGame.gameType) }
                        .testTag("recommended_game_card"),
                    shape = RoundedCornerShape(24.dp),
                    color = CreamCardTop,
                    border = BorderStroke(2.5.dp, GoldBevelMid)
                ) {
                    Row(
                        modifier = Modifier
                            .background(Brush.horizontalGradient(listOf(CreamCardTop, MintLight)))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(ButtonGoldTop),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = TextDark, modifier = Modifier.size(22.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "لُعْبَةٌ مُقْتَرَحَةٌ لَكَ: ${recommendedGame.gameType.arabicTitle}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DeepBlue
                                )
                                Text(
                                    text = recommendedGame.reasonArabic,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DarkGreen
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(FreshGreen)
                                .testTag("recommended_game_play"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "ابْدَأِ الْآنَ", tint = CardWhite, modifier = Modifier.size(26.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            GameHubCategoryHeader(title = "أَلْعَابُ الْبِنَاءِ وَالْإِبْدَاعِ (٣ أَلْعَابٍ جَدِيدَةٍ)")
            Spacer(modifier = Modifier.height(8.dp))

            // Game 10 (Phase 07C): My Little City
            PlayableGameBannerCard(
                title = "بِنَاءُ الْمَدِينَةِ",
                subtitle = "ابْنِ مَدِينَتَكَ الصَّغِيرَةَ بِالْمَنَازِلِ وَالْمَدَارِسِ وَالْحَدَائِقِ عَبْرَ تَحَدِّيَاتِ الْحُرُوفِ!",
                illustrationKey = "city",
                bannerDrawableRes = R.drawable.img_city_builder_bg,
                skillTag = "بِنَاءٌ وَإِبْدَاعٌ",
                bestScore = cityBest,
                hasSavedSession = savedCitySession != null && !savedCitySession.isCompleted,
                difficultyLabel = (savedCitySession?.difficulty ?: recommendedDifficulty)?.arabicLabel,
                badgeColor = FreshGreen,
                onClick = onOpenCityBuilder,
                onSpeakTitle = { onSpeak("بِنَاءُ الْمَدِينَةِ. حُلَّ التَّحَدِّيَاتِ وَابْنِ مَدِينَتَكَ السَّعِيدَةَ!") },
                testTag = "open_city_builder"
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Game 11 (Phase 07C): Ice Cream Shop
            PlayableGameBannerCard(
                title = "مَتْجَرُ الْآيْس كْرِيمِ",
                subtitle = "حَضِّرْ طَلَبَاتِ الزَّبَائِنِ اللَّطِيفِينَ بِالنَّكَهَاتِ وَالْأَلْوَانِ وَالْأَعْدَادِ!",
                illustrationKey = "ice_cream",
                bannerDrawableRes = R.drawable.img_ice_cream_shop_bg,
                skillTag = "أَلْوَانٌ وَتَعْلِيمَاتٌ",
                bestScore = iceBest,
                hasSavedSession = savedIceCreamSession != null && !savedIceCreamSession.isCompleted,
                difficultyLabel = (savedIceCreamSession?.difficulty ?: recommendedDifficulty)?.arabicLabel,
                badgeColor = CheerfulRed,
                onClick = onOpenIceCreamShop,
                onSpeakTitle = { onSpeak("مَتْجَرُ الْآيْس كْرِيمِ. اسْمَعْ طَلَبَ الزَّبُونِ وَحَضِّرْ أَلَذَّ آيْس كْرِيمٍ!") },
                testTag = "open_ice_cream_shop"
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Game 12 (Phase 07C): Robot Laboratory
            PlayableGameBannerCard(
                title = "مُخْتَبَرُ الرُّوبُوتِ",
                subtitle = "صَمِّمْ رُوبُوتَكَ الْخَاصَّ وَبَرْمِجْهُ بِالشَّاشَةِ وَالْقَلَمِ الْإِلِكْتْرُونِيِّ!",
                illustrationKey = "robot_lab",
                bannerDrawableRes = R.drawable.img_robot_lab_bg,
                skillTag = "تَصْمِيمٌ وَتَحَدِّيَاتٌ",
                bestScore = robotBest,
                hasSavedSession = savedRobotSession != null && !savedRobotSession.isCompleted,
                difficultyLabel = (savedRobotSession?.difficulty ?: recommendedDifficulty)?.arabicLabel,
                badgeColor = DeepPurple,
                onClick = onOpenRobotLab,
                onSpeakTitle = { onSpeak("مُخْتَبَرُ الرُّوبُوتِ. رَكِّبْ رُوبُوتَكَ وَأَكْمِلْ مَهَامَّ الْمُخْتَبَرِ!") },
                testTag = "open_robot_lab"
            )

            Spacer(modifier = Modifier.height(16.dp))
            GameHubCategoryHeader(title = "أَلْعَابُ الْحُرُوفِ وَالْكَلِمَاتِ")
            Spacer(modifier = Modifier.height(8.dp))

            // Game 1: Car Racing
            PlayableGameBannerCard(
                title = "سِبَاقُ سَيَّارَاتِ الْحُرُوفِ",
                subtitle = "اسْتَمِعْ لِصَوْتِ الْحَرْفِ وَوَجِّهِ السَّيَّارَةَ نَحْوَ الْمَسَارِ الصَّحِيحِ!",
                illustrationKey = "car",
                skillTag = "التَّمْيِيزُ الصَّوْتِيُّ",
                bestScore = racingBest,
                hasSavedSession = savedCarSession != null && !savedCarSession.isCompleted,
                difficultyLabel = (savedCarSession?.difficulty ?: recommendedDifficulty)?.arabicLabel,
                badgeColor = CheerfulRed,
                onClick = onOpenCarRacing,
                onSpeakTitle = { onSpeak("سِبَاقُ سَيَّارَاتِ الْحُرُوفِ. اسْتَمِعْ لِلْحَرْفِ وَوَجِّهِ السَّيَّارَةَ!") },
                testTag = "open_car_racing"
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Game 2: Balloon Pop
            PlayableGameBannerCard(
                title = "فَرْقَعَةُ بَالُونَاتِ الْحُرُوفِ",
                subtitle = "بَالُونَاتٌ مُلَوَّنَةٌ تَطِيرُ فِي السَّمَاءِ، انْقُرْ عَلَى الْبَالُونِ الْمَطْلُوبِ!",
                illustrationKey = "balloon",
                skillTag = "سُرْعَةُ الْبَدِيهَةِ",
                bestScore = balloonBest,
                hasSavedSession = savedBalloonSession != null && !savedBalloonSession.isCompleted,
                difficultyLabel = (savedBalloonSession?.difficulty ?: recommendedDifficulty)?.arabicLabel,
                badgeColor = DeepPurple,
                onClick = onOpenBalloonPop,
                onSpeakTitle = { onSpeak("فَرْقَعَةُ بَالُونَاتِ الْحُرُوفِ. افْتَحِ السَّمَاءَ وَفَرْقِعِ الْبَالُونَ الصَّحِيحَ!") },
                testTag = "open_balloon_pop"
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Game 3: Word Builder Train
            PlayableGameBannerCard(
                title = "قِطَارُ تَرْكِيبِ الْكَلِمَاتِ",
                subtitle = "رَتِّبْ عَرَبَاتِ الْقِطَارِ مِنَ الْيَمِينِ إِلَى الْيَسَارِ لِتَكْوِينِ كَلِمَةٍ صَحِيحَةٍ!",
                illustrationKey = "train",
                skillTag = "تَرْكِيبُ الْكَلِمَاتِ",
                bestScore = trainBest,
                hasSavedSession = savedTrainSession != null && !savedTrainSession.isCompleted,
                difficultyLabel = (savedTrainSession?.difficulty ?: recommendedDifficulty)?.arabicLabel,
                badgeColor = FreshGreen,
                onClick = onOpenWordTrain,
                onSpeakTitle = { onSpeak("قِطَارُ تَرْكِيبِ الْكَلِمَاتِ. رَكِّبِ الْحُرُوفَ لِتَصْنَعَ كَلِمَةً!") },
                testTag = "open_word_train"
            )

            Spacer(modifier = Modifier.height(16.dp))
            GameHubCategoryHeader(title = "أَلْعَابُ الْمُغَامَرَاتِ وَالِاسْتِكْشَافِ")
            Spacer(modifier = Modifier.height(8.dp))

            // Game 4 (Phase 07A): Letter Adventure
            PlayableGameBannerCard(
                title = "مُغَامَرَةُ الْحُرُوفِ",
                subtitle = "اقْفِزْ فِي عَوَالِمَ ثُلَاثِيَّةِ الْأَبْعَادِ وَاكْتَشِفِ الْحُرُوفَ وَالْجُسُورَ!",
                illustrationKey = "adventure",
                bannerDrawableRes = R.drawable.img_letter_adventure_bg,
                skillTag = "مِنَصَّاتٌ وَاسْتِكْشَافٌ",
                bestScore = adventureBest,
                hasSavedSession = savedAdventureSession != null && !savedAdventureSession.isCompleted,
                difficultyLabel = (savedAdventureSession?.difficulty ?: recommendedDifficulty)?.arabicLabel,
                badgeColor = WarmOrange,
                onClick = onOpenLetterAdventure,
                onSpeakTitle = { onSpeak("مُغَامَرَةُ الْحُرُوفِ. تَحَرَّكْ وَاقْفِزْ لِفَتْحِ الْجُسُورِ وَالْبَوَّابَاتِ!") },
                testTag = "open_letter_adventure"
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Game 5 (Phase 07A): Little Supermarket
            PlayableGameBannerCard(
                title = "السُّوبَر مَارْكِت",
                subtitle = "تَسَوَّقْ وَاجْمَعِ الْفَوَاكِهَ وَالْأَلْوَانَ وَالْأَعْدَادَ فِي عَرَبَةِ التَّسَوُّقِ!",
                illustrationKey = "supermarket",
                bannerDrawableRes = R.drawable.img_supermarket_bg,
                skillTag = "الْكَلِمَاتُ وَالْأَعْدَادُ",
                bestScore = marketBest,
                hasSavedSession = savedMarketSession != null && !savedMarketSession.isCompleted,
                difficultyLabel = (savedMarketSession?.difficulty ?: recommendedDifficulty)?.arabicLabel,
                badgeColor = DeepBlue,
                onClick = onOpenLittleSupermarket,
                onSpeakTitle = { onSpeak("السُّوبَر مَارْكِت. اسْمَعِ الطَّلَبَاتِ وَضَعْهَا فِي عَرَبَةِ التَّسَوُّقِ!") },
                testTag = "open_little_supermarket"
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Game 6 (Phase 07A): Space Adventure
            PlayableGameBannerCard(
                title = "رِحْلَةُ الْفَضَاءِ",
                subtitle = "قُدْ مَرْكَبَتَكَ بَيْنَ الْكَوَاكِبِ وَالنُّجُومِ لِفَتْحِ بَوَّابَةِ الْفَضَاءِ!",
                illustrationKey = "space",
                bannerDrawableRes = R.drawable.img_space_adventure_bg,
                skillTag = "مَجَرَّةُ الْحُرُوفِ",
                bestScore = spaceBest,
                hasSavedSession = savedSpaceSession != null && !savedSpaceSession.isCompleted,
                difficultyLabel = (savedSpaceSession?.difficulty ?: recommendedDifficulty)?.arabicLabel,
                badgeColor = DeepPurple,
                onClick = onOpenSpaceAdventure,
                onSpeakTitle = { onSpeak("رِحْلَةُ الْفَضَاءِ. وَجِّهِ الْمَرْكَبَةَ نَحْوَ الْكَوْكَبِ الصَّحِيحِ!") },
                testTag = "open_space_adventure"
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Game 7 (Phase 07B): Animal Rescue
            PlayableGameBannerCard(
                title = "إِنْقَاذُ الْحَيَوَانَاتِ",
                subtitle = "سَاعِدِ الْحَيَوَانَاتِ اللَّطِيفَةَ بِبِنَاءِ الْجُسُورِ وَفَتْحِ الْأَبْوَابِ وَالْكِتَابَةِ!",
                illustrationKey = "rescue",
                bannerDrawableRes = R.drawable.img_animal_rescue_bg,
                skillTag = "مُغَامَرَاتٌ وَأَلْغَازٌ",
                bestScore = rescueBest,
                hasSavedSession = savedAnimalRescueSession != null && !savedAnimalRescueSession.isCompleted,
                difficultyLabel = (savedAnimalRescueSession?.difficulty ?: recommendedDifficulty)?.arabicLabel,
                badgeColor = FreshGreen,
                onClick = onOpenAnimalRescue,
                onSpeakTitle = { onSpeak("إِنْقَاذُ الْحَيَوَانَاتِ. حُلَّ اللُّغْزَ وَسَاعِدِ الْحَيَوَانَ الصَّغِيرَ!") },
                testTag = "open_animal_rescue"
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Game 8 (Phase 07B): Magic Memory
            PlayableGameBannerCard(
                title = "الذَّاكِرَةُ السِّحْرِيَّةُ",
                subtitle = "اقْلِبِ الْبِطَاقَاتِ السِّحْرِيَّةَ وَطَابِقِ الْحُرُوفَ وَالصُّوَرَ وَالْأَصْوَاتَ!",
                illustrationKey = "memory",
                bannerDrawableRes = R.drawable.img_magic_memory_bg,
                skillTag = "الذَّاكِرَةُ وَالتَّرْكِيزُ",
                bestScore = memoryBest,
                hasSavedSession = savedMagicMemorySession != null && !savedMagicMemorySession.isCompleted,
                difficultyLabel = (savedMagicMemorySession?.difficulty ?: recommendedDifficulty)?.arabicLabel,
                badgeColor = DeepPurple,
                onClick = onOpenMagicMemory,
                onSpeakTitle = { onSpeak("الذَّاكِرَةُ السِّحْرِيَّةُ. اقْلِبِ الْبِطَاقَاتِ وَطَابِقِ الْأَزْوَاجَ!") },
                testTag = "open_magic_memory"
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Game 9 (Phase 07B): Letter Fishing
            PlayableGameBannerCard(
                title = "صَيْدُ الْأَسْمَاكِ",
                subtitle = "اسْتَعْمِلِ الصَّنَّارَةَ فِي الْبُحَيْرَةِ الصَّافِيَةِ لِاصْطِيَادِ سَمَكَةِ الْحَرْفِ الصَّحِيحِ!",
                illustrationKey = "fishing",
                bannerDrawableRes = R.drawable.img_letter_fishing_bg,
                skillTag = "صَيْدٌ وَتَفَاعُلٌ",
                bestScore = fishingBest,
                hasSavedSession = savedLetterFishingSession != null && !savedLetterFishingSession.isCompleted,
                difficultyLabel = (savedLetterFishingSession?.difficulty ?: recommendedDifficulty)?.arabicLabel,
                badgeColor = SkyBlue,
                onClick = onOpenLetterFishing,
                onSpeakTitle = { onSpeak("صَيْدُ الْأَسْمَاكِ. حَرِّكِ الصَّنَّارَةَ وَاصْطَدِ السَّمَكَةَ الصَّحِيحَةَ!") },
                testTag = "open_letter_fishing"
            )

            Spacer(modifier = Modifier.height(24.dp))
            Spacer(modifier = Modifier.navigationBarsPadding())
        }
    }
}

@Composable
private fun GameHubCategoryHeader(title: String) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, shape)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(WoodPlaqueTop, WoodPlaqueBottom)))
            .border(1.8.dp, WoodPlaqueRim, shape)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            color = CreamCardTop
        )
    }
}

@Composable
fun PlayableGameBannerCard(
    title: String,
    subtitle: String,
    illustrationKey: String,
    skillTag: String,
    bestScore: Int?,
    badgeColor: Color,
    onClick: () -> Unit,
    testTag: String,
    @DrawableRes bannerDrawableRes: Int? = null,
    onSpeakTitle: (() -> Unit)? = null,
    hasSavedSession: Boolean = false,
    difficultyLabel: String? = null,
    modifier: Modifier = Modifier
) {
    var lastClickAt by remember { mutableLongStateOf(-10_000L) }
    val animationsActive = LocalAnimationsActive.current
    val pulseScale = if (animationsActive) {
        val inf = rememberInfiniteTransition(label = "card_icon_$testTag")
        val s by inf.animateFloat(
            initialValue = 0.96f,
            targetValue = 1.04f,
            animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "card_icon_scale_$testTag"
        )
        s
    } else 1f

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(9.dp, RoundedCornerShape(28.dp), ambientColor = GoldBevelDark.copy(alpha = 0.25f))
            .clip(RoundedCornerShape(28.dp))
            .border(2.5.dp, GoldBevelMid, RoundedCornerShape(28.dp))
            .clickable {
                val now = SystemClock.elapsedRealtime()
                if (now - lastClickAt >= 300L) {
                    lastClickAt = now
                    onClick()
                }
            }
            .testTag(testTag),
        shape = RoundedCornerShape(28.dp),
        color = CreamCardTop
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (bannerDrawableRes != null) {
                Image(
                    painter = painterResource(id = bannerDrawableRes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                        .alpha(0.16f)
                )
            }

            Row(
                modifier = Modifier
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                CreamCardTop.copy(alpha = 0.92f),
                                CreamCardBottom.copy(alpha = 0.88f)
                            )
                        )
                    )
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background(badgeColor.copy(alpha = 0.14f))
                        .border(2.5.dp, badgeColor.copy(alpha = 0.55f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    HuroofiCartoonIllustration(
                        key = illustrationKey,
                        contentDescription = title,
                        modifier = Modifier.size(54.dp),
                        preferPhoto = false
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = badgeColor.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = skillTag,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = badgeColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        if (bestScore != null && bestScore > 0) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MintLight
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.EmojiEvents,
                                        contentDescription = null,
                                        tint = DarkGreen,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "$bestScore",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = DarkGreen
                                    )
                                }
                            }
                        }
                        if (hasSavedSession) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ButtonGoldTop.copy(alpha = 0.28f)
                            ) {
                                Text(
                                    text = "تَابِعْ",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextDark,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        } else if (!difficultyLabel.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SkyBlueLight.copy(alpha = 0.7f)
                            ) {
                                Text(
                                    text = difficultyLabel,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepBlue,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepBlue
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = TextDark.copy(alpha = 0.85f),
                        lineHeight = 17.sp
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (onSpeakTitle != null) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(SkyBlueLight)
                                .border(1.5.dp, SkyBlue, CircleShape)
                                .clickable { onSpeakTitle() }
                                .testTag("speak_$testTag"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = "اسْمَعِ اسْمَ اللُّعْبَةِ",
                                tint = AmberDark,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .shadow(4.dp, CircleShape)
                            .clip(CircleShape)
                            .background(badgeColor)
                            .border(2.dp, CardWhite, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "الْعَبِ الْآنَ",
                            tint = CardWhite,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }
    }
}
