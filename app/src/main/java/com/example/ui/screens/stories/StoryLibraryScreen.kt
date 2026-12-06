package com.example.ui.screens.stories

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Recommend
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.LetterProgressEntity
import com.example.data.local.SkillProgressEntity
import com.example.data.model.CharacterCompanion
import com.example.engine.LearningEngine
import com.example.story.ArabicStoryCatalog
import com.example.story.StoryBookSpec
import com.example.story.StoryLevel
import com.example.story.StoryProgressState
import com.example.story.StoryReadingMode
import com.example.ui.components.ButtonStyle3D
import com.example.ui.components.CircularIconButton3D
import com.example.ui.components.Huroofi3DButton
import com.example.ui.components.HuroofiAnimatedBackground
import com.example.ui.components.HuroofiBackgroundVariant
import com.example.ui.components.HuroofiMascot
import com.example.ui.components.HuroofiProgressBar
import com.example.ui.components.HuroofiStarCounter
import com.example.ui.components.MagicalTreehouseLibraryBanner
import com.example.ui.components.MascotMood
import com.example.ui.components.StoryBookCover3DCard
import com.example.ui.theme.AmberDark
import com.example.ui.theme.ButtonGoldTop
import com.example.ui.theme.ButtonPurpleBottom
import com.example.ui.theme.ButtonPurpleShadow
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CheerfulRed
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.MintLight
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoryLibraryScreen(
    stars: Int,
    storyProgress: StoryProgressState,
    lettersProgress: List<LetterProgressEntity>,
    skillProgress: List<SkillProgressEntity>,
    onNavigateBack: () -> Unit,
    onOpenStory: (story: StoryBookSpec, suggestedMode: StoryReadingMode?) -> Unit,
    onPlayClip: (String, String?) -> Unit,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val allStories = ArabicStoryCatalog.allStories
    val recommendation = remember(lettersProgress, skillProgress, storyProgress) {
        LearningEngine.recommendStoryForLearner(lettersProgress, skillProgress, storyProgress)
    }

    var selectedLevelNumber by rememberSaveable { mutableStateOf<Int?>(null) }
    var favoritesOnly by rememberSaveable { mutableStateOf(false) }

    val resumeStory = remember(storyProgress.currentStoryId) {
        ArabicStoryCatalog.findStory(storyProgress.currentStoryId)
    }

    val filteredStories = remember(selectedLevelNumber, favoritesOnly, storyProgress.favoriteStoryIds) {
        allStories.filter { story ->
            val levelMatches = selectedLevelNumber == null || story.level.levelNumber == selectedLevelNumber
            val favMatches = !favoritesOnly || story.id in storyProgress.favoriteStoryIds
            levelMatches && favMatches
        }
    }

    Box(modifier = modifier.fillMaxSize().testTag("stories_library_root")) {
        HuroofiAnimatedBackground(variant = HuroofiBackgroundVariant.FOREST_GROVE)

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
                    .widthIn(max = 860.dp)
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
                    CircularIconButton3D(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        onClick = onNavigateBack,
                        size = 48.dp,
                        backgroundColor = ButtonPurpleBottom,
                        shadowColor = ButtonPurpleShadow,
                        contentDescription = "رُجُوعٌ",
                        testTag = "stories_library_back"
                    )

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = CardWhite,
                        shadowElevation = 4.dp,
                        border = BorderStroke(1.5.dp, ButtonGoldTop)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = null,
                                tint = DeepPurple,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "مَكْتَبَةُ الْقِصَصِ السِّحْرِيَّةُ",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepBlue
                            )
                        }
                    }

                    HuroofiStarCounter(stars = stars)
                }

                // Magical Treehouse Hero Banner & Decor Collection
                MagicalTreehouseLibraryBanner(
                    unlockedDecorIds = storyProgress.unlockedDecorIds,
                    completedCount = storyProgress.completedStoryIds.size,
                    totalCount = allStories.size
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Overall Library Progress Bar
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = CardWhite.copy(alpha = 0.96f),
                    border = BorderStroke(1.5.dp, SkyBlueLight)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "رِحْلَتُكَ فِي عَالَمِ الْقِصَصِ",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepBlue
                            )
                            Text(
                                text = "${storyProgress.completedStoryIds.size} / ${allStories.size}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DarkGreen
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        HuroofiProgressBar(
                            progress = if (allStories.isEmpty()) 0f else storyProgress.completedStoryIds.size.toFloat() / allStories.size.toFloat(),
                            fillColor = FreshGreen,
                            trackColor = MintLight,
                            height = 10.dp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Resume Last Story CTA (if child already started a book)
                if (resumeStory != null) {
                    val savedPage = (storyProgress.lastPageByStory[resumeStory.id] ?: 0) + 1
                    Huroofi3DButton(
                        text = "أَكْمِلْ آخِرَ قِصَّةٍ: ${resumeStory.titleAr} (ص $savedPage)",
                        icon = Icons.Default.PlayArrow,
                        onClick = {
                            onOpenStory(resumeStory, storyProgress.readingModeByStory[resumeStory.id])
                        },
                        style = ButtonStyle3D.GOLD,
                        fontSize = 13,
                        height = 56.dp,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "story_resume_cta"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                // Recommended Next Story Spotlight
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(6.dp, RoundedCornerShape(24.dp))
                        .clip(RoundedCornerShape(24.dp))
                        .clickable(role = Role.Button) {
                            onOpenStory(recommendation.story, recommendation.suggestedMode)
                        }
                        .testTag("story_recommended_card"),
                    shape = RoundedCornerShape(24.dp),
                    color = CardWhite,
                    border = BorderStroke(2.dp, DeepPurple.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HuroofiMascot(
                            companion = CharacterCompanion.ROBOT,
                            mood = MascotMood.HAPPY,
                            size = 52.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Recommend,
                                    contentDescription = null,
                                    tint = DeepPurple,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "قِصَّةٌ مُرَشَّحَةٌ لَكَ: ${recommendation.story.level.titleAr}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DeepPurple
                                )
                            }
                            Text(
                                text = recommendation.story.titleAr,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepBlue
                            )
                            Text(
                                text = "${recommendation.reasonAr} (${recommendation.suggestedMode.titleAr})",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DarkGreen
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = DeepPurple
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoStories,
                                contentDescription = "افْتَحِ الْقِصَّةَ الْمُرَشَّحَةَ",
                                tint = CardWhite,
                                modifier = Modifier
                                    .padding(10.dp)
                                    .size(22.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Level & Favorites Filter Chips Row (accessible 48dp min height)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip3D(
                        label = "الْكُلُّ (${allStories.size})",
                        selected = selectedLevelNumber == null && !favoritesOnly,
                        accent = DeepBlue,
                        testTag = "story_level_tab_all",
                        onClick = {
                            selectedLevelNumber = null
                            favoritesOnly = false
                        }
                    )
                    FilterChip3D(
                        label = "مُسْتَوَى ١ (${ArabicStoryCatalog.byLevel(StoryLevel.LEVEL_1).size})",
                        selected = selectedLevelNumber == 1,
                        accent = FreshGreen,
                        testTag = "story_level_tab_1",
                        onClick = { selectedLevelNumber = 1 }
                    )
                    FilterChip3D(
                        label = "مُسْتَوَى ٢ (${ArabicStoryCatalog.byLevel(StoryLevel.LEVEL_2).size})",
                        selected = selectedLevelNumber == 2,
                        accent = Color(0xFF0EA5E9),
                        testTag = "story_level_tab_2",
                        onClick = { selectedLevelNumber = 2 }
                    )
                    FilterChip3D(
                        label = "مُسْتَوَى ٣ (${ArabicStoryCatalog.byLevel(StoryLevel.LEVEL_3).size})",
                        selected = selectedLevelNumber == 3,
                        accent = DeepPurple,
                        testTag = "story_level_tab_3",
                        onClick = { selectedLevelNumber = 3 }
                    )
                    FilterChip3D(
                        label = "الْمُفَضَّلَةُ (${storyProgress.favoriteStoryIds.size})",
                        selected = favoritesOnly,
                        accent = CheerfulRed,
                        icon = Icons.Default.Favorite,
                        testTag = "story_filter_favorites",
                        onClick = { favoritesOnly = !favoritesOnly }
                    )
                }

                // Helpful readiness note on Level 3 when child is still building letter mastery
                if (selectedLevelNumber == 3 && !recommendation.isLevel3IndependentReady) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("story_level3_readiness_notice"),
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFFEF3C7),
                        border = BorderStroke(1.5.dp, ButtonGoldTop)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LockOpen,
                                contentDescription = null,
                                tint = AmberDark,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "قِصَصُ الْمُسْتَوَى الثَّالِثِ مَفْتُوحَةٌ لِلِاسْتِمَاعِ! لِلْقِرَاءَةِ الْمُسْتَقِلَّةِ، أَتْقِنْ ١٠ حُرُوفٍ وَكَلِمَاتٍ أَكْثَرَ أَوَّلًا.",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextDark,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Bookshelf Grid (Responsive 1 / 2 / 3 Columns)
                if (filteredStories.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = CardWhite,
                        border = BorderStroke(1.5.dp, SkyBlueLight)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = null,
                                tint = CheerfulRed,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "لَا تُوجَدُ قِصَصٌ فِي الْمُفَضَّلَةِ بَعْدُ! اضْغَطْ عَلَى الْقَلْبِ بَعْدَ اخْتِيَارِ أَيِّ قِصَّةٍ.",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepBlue
                            )
                        }
                    }
                } else {
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val cols = when {
                            maxWidth >= 700.dp -> 3
                            maxWidth >= 470.dp -> 2
                            else -> 1
                        }
                        val rows = filteredStories.chunked(cols)

                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            rows.forEach { rowStories ->
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        rowStories.forEach { story ->
                                            StoryBookCover3DCard(
                                                story = story,
                                                isCompleted = story.id in storyProgress.completedStoryIds,
                                                isIndependentMastered = story.id in storyProgress.independentCompletedStoryIds,
                                                isFavorite = story.id in storyProgress.favoriteStoryIds,
                                                lastPageIndex = storyProgress.lastPageByStory[story.id],
                                                isRecommended = story.id == recommendation.story.id,
                                                onOpenStory = {
                                                    onOpenStory(story, storyProgress.readingModeByStory[story.id])
                                                },
                                                onPlayTitleAudio = {
                                                    onPlayClip(story.coverAudioClipId, story.titleAr)
                                                },
                                                onToggleFavorite = { onToggleFavorite(story.id) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (rowStories.size < cols) {
                                            repeat(cols - rowStories.size) {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }

                                    // Warm wooden bookshelf ledge under each row
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(10.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFFB45309))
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

@Composable
private fun FilterChip3D(
    label: String,
    selected: Boolean,
    accent: Color,
    testTag: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) accent else CardWhite,
        shadowElevation = if (selected) 5.dp else 2.dp,
        border = BorderStroke(1.5.dp, if (selected) CardWhite else accent.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) CardWhite else accent,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (selected) CardWhite else DeepBlue
            )
        }
    }
}
