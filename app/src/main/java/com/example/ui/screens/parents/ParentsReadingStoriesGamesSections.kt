package com.example.ui.screens.parents

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Castle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.analytics.GameAnalyticsSummary
import com.example.analytics.StoryAnalyticsSummary
import com.example.analytics.VocabularyReadingSummary
import com.example.localization.ParentStringResources
import com.example.ui.theme.ButtonGoldTop
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.MintLight
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark

@Composable
fun ParentsReadingSection(
    vocabAndReading: VocabularyReadingSummary,
    modifier: Modifier = Modifier
) {
    ParentSectionCard(
        modifier = modifier,
        testTag = "parent_section_reading"
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Castle,
                contentDescription = null,
                tint = DeepPurple,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.parent_vocab_title),
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DeepBlue
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(
                R.string.parent_vocab_counts,
                vocabAndReading.masteredWordIdsCount,
                vocabAndReading.totalCatalogWords,
                vocabAndReading.categoriesExploredCount,
                vocabAndReading.totalCategoriesCount,
                vocabAndReading.reviewWordsCount
            ),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextDark
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = stringResource(
                R.string.parent_reading_outputs,
                vocabAndReading.masteredSyllablesCount,
                vocabAndReading.masteredSentencesCount,
                vocabAndReading.masteredComprehensionCount
            ),
            fontSize = 11.sp,
            color = DeepPurple,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(10.dp))

        vocabAndReading.roomItems.forEach { room ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .testTag("reading_room_row_${room.roomId.id}"),
                shape = RoundedCornerShape(14.dp),
                color = if (room.isRecommendedNext) MintLight.copy(alpha = 0.5f) else SkyBlueLight.copy(alpha = 0.25f),
                border = if (room.isRecommendedNext) BorderStroke(1.5.dp, FreshGreen) else null
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(ParentStringResources.readingRoomRes(room.roomId)),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepBlue,
                            modifier = Modifier.weight(1f)
                        )
                        if (room.isRecommendedNext) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = FreshGreen
                            ) {
                                Text(
                                    text = stringResource(R.string.parent_room_recommended_badge),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(5.dp))
                    LinearProgressIndicator(
                        progress = { (room.masteryPercent / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (room.masteryPercent >= 80) FreshGreen else SkyBlue,
                        trackColor = Color(0xFFE2E8F0)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(
                            R.string.parent_room_stats,
                            room.masteryPercent,
                            room.completedItemsCount,
                            room.totalItemsCount,
                            room.errorCount,
                            room.hintCount
                        ),
                        fontSize = 11.sp,
                        color = Color(0xFF475569)
                    )
                }
            }
        }
    }
}

@Composable
fun ParentsStoriesAndGamesSection(
    stories: StoryAnalyticsSummary,
    games: GameAnalyticsSummary,
    modifier: Modifier = Modifier
) {
    var expandStoriesList by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Stories Card
        ParentSectionCard(testTag = "parent_section_stories") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expandStoriesList = !expandStoriesList },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoStories,
                        contentDescription = null,
                        tint = DeepPurple,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.parent_stories_title),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepBlue
                    )
                }
                Icon(
                    imageVector = if (expandStoriesList) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = DeepBlue
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(
                    R.string.parent_stories_summary,
                    stories.completedStoriesCount,
                    stories.independentReadStoriesCount,
                    stories.listeningOnlyCompletedCount,
                    stories.guidedCompletedCount
                ),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextDark
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = stringResource(
                    R.string.parent_stories_comprehension,
                    stories.totalComprehensionCorrect,
                    stories.totalComprehensionQuestionsAnswered,
                    stories.totalHintsUsed,
                    stories.unlockedBadgesCount
                ),
                fontSize = 11.sp,
                color = Color(0xFF475569)
            )

            if (expandStoriesList && stories.items.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                stories.items.forEach { item ->
                    val modeLabel = item.lastMode?.let {
                        stringResource(ParentStringResources.storyModeRes(it))
                    } ?: stringResource(R.string.status_not_started)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (item.isCompleted) MintLight.copy(alpha = 0.45f) else Color(0xFFF8FAFC))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.titleAr,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepBlue
                            )
                            Text(
                                text = modeLabel,
                                fontSize = 10.sp,
                                color = Color(0xFF475569)
                            )
                        }
                        Text(
                            text = "${item.bestCorrectCount}/${item.totalQuestionsCount}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (item.isCompleted) DarkGreen else Color(0xFF64748B)
                        )
                    }
                }
            }
        }

        // 12 Games Card
        ParentSectionCard(testTag = "parent_section_games") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.SportsEsports,
                    contentDescription = null,
                    tint = DarkGreen,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.parent_games_title),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepBlue
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(
                    R.string.parent_games_summary,
                    games.totalSessionsPlayed,
                    games.distinctGamesPlayedCount,
                    games.totalGameStars
                ),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextDark
            )
            Spacer(modifier = Modifier.height(4.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = ButtonGoldTop.copy(alpha = 0.2f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.parent_games_collectibles_note, games.collectiblesCount),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = DeepPurple,
                    modifier = Modifier.padding(8.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            games.items.forEach { g ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (g.sessionsPlayed > 0) SkyBlueLight.copy(alpha = 0.35f) else Color(0xFFF8FAFC))
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                        .testTag("game_analytics_row_${g.gameType.name.lowercase()}"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(ParentStringResources.gameTitleRes(g.gameType)),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepBlue,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(
                            R.string.parent_game_row_stats,
                            g.sessionsPlayed,
                            g.bestScore,
                            g.correctAttempts,
                            g.attemptCount
                        ),
                        fontSize = 10.sp,
                        color = Color(0xFF475569)
                    )
                }
            }
        }
    }
}
