package com.example.ui.screens.parents

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.analytics.ParentsOverviewSummary
import com.example.analytics.SkillStatus
import com.example.data.local.KidProfileEntity
import com.example.data.model.CharacterCompanion
import com.example.localization.ParentStringResources
import com.example.localization.ParentSupportedLanguage
import com.example.profile.AvatarAccessoryStyle
import com.example.profile.AvatarColorTheme
import com.example.profile.AvatarOutfitStyle
import com.example.ui.components.ChildProfileAvatar
import com.example.ui.components.CircularIconButton3D
import com.example.ui.components.HuroofiMascot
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
import com.example.ui.theme.GoldenYellow
import com.example.ui.theme.MintLight
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark
import java.text.SimpleDateFormat
import java.util.Date

enum class ParentDashboardSection(val titleRes: Int) {
    OVERVIEW(R.string.parent_sec_overview),
    SKILLS(R.string.parent_sec_skills),
    LETTERS(R.string.parent_sec_letters),
    READING(R.string.parent_sec_reading),
    STORIES_GAMES(R.string.parent_sec_stories_games),
    ACTIVITY_RECS(R.string.parent_sec_activity_recs),
    TIME_AUDIO(R.string.parent_sec_time_audio),
    SETTINGS(R.string.parent_sec_settings)
}

@Composable
fun ParentSectionCard(
    modifier: Modifier = Modifier,
    testTag: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        shape = RoundedCornerShape(24.dp),
        color = CardWhite,
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            content = content
        )
    }
}

@Composable
fun StatusPillBadge(
    status: SkillStatus,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (status) {
        SkillStatus.MASTERED -> MintLight to DarkGreen
        SkillStatus.LEARNING -> SkyBlueLight to DeepBlue
        SkillStatus.NEEDS_REVIEW -> Color(0xFFFEE2E2) to CheerfulRed
        SkillStatus.INSUFFICIENT_DATA -> Color(0xFFFEF3C7) to Color(0xFF92400E)
        SkillStatus.NOT_STARTED -> Color(0xFFF1F5F9) to Color(0xFF475569)
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = bg
    ) {
        Text(
            text = stringResource(ParentStringResources.skillStatusRes(status)),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun ParentDashboardHeader(
    parentLanguage: ParentSupportedLanguage,
    onNavigateBack: () -> Unit,
    onOpenLanguagePicker: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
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
            contentDescription = stringResource(R.string.parent_back),
            testTag = "parents_back"
        )

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CardWhite,
            shadowElevation = 4.dp,
            border = BorderStroke(1.dp, SkyBlueLight)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = DeepBlue,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = stringResource(R.string.parent_dashboard_title),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepBlue,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("parents_dashboard_title")
                )
            }
        }

        Surface(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(onClick = onOpenLanguagePicker)
                .testTag("parents_header_language_btn"),
            shape = CircleShape,
            color = ButtonGoldTop,
            border = BorderStroke(2.dp, CardWhite),
            shadowElevation = 3.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = parentLanguage.nativeName,
                    tint = DeepPurple,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun ChildProfileSelectorBar(
    profiles: List<KidProfileEntity>,
    inspectedProfileId: String,
    activePlayProfileId: String,
    onSelectInspectedProfile: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (profiles.isEmpty()) return
    ParentSectionCard(
        modifier = modifier,
        testTag = "parents_child_selector_card"
    ) {
        Text(
            text = stringResource(R.string.parent_child_selector_label),
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            color = DeepBlue
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            profiles.forEach { child ->
                val isSelected = child.profileId == inspectedProfileId
                val isPlayActive = child.profileId == activePlayProfileId
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectInspectedProfile(child.profileId) }
                        .testTag("parent_child_chip_${child.profileId}"),
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) DeepBlue else SkyBlueLight.copy(alpha = 0.45f),
                    border = if (isSelected) BorderStroke(2.dp, ButtonGoldTop) else null
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ChildProfileAvatar(profile = child, size = 32.dp)
                        Column {
                            Text(
                                text = child.name.ifBlank { "—" },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) CardWhite else TextDark
                            )
                            if (isPlayActive) {
                                Text(
                                    text = "• ${child.currentLevel}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSelected) ButtonGoldTop else DarkGreen
                                )
                            }
                        }
                    }
                }
            }
        }
        if (profiles.size > 1 && inspectedProfileId != activePlayProfileId) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.parent_inspecting_note),
                fontSize = 11.sp,
                color = DeepPurple,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.testTag("parent_inspecting_note_text")
            )
        }
    }
}

@Composable
fun SectionJumpTabsRow(
    activeSection: ParentDashboardSection,
    onJumpToSection: (ParentDashboardSection) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ParentDashboardSection.values().forEach { section ->
            val selected = activeSection == section
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onJumpToSection(section) }
                    .testTag("parent_tab_${section.name.lowercase()}"),
                shape = RoundedCornerShape(14.dp),
                color = if (selected) DeepPurple else CardWhite,
                border = BorderStroke(1.dp, if (selected) DeepPurple else SkyBlueLight),
                shadowElevation = if (selected) 3.dp else 1.dp
            ) {
                Text(
                    text = stringResource(section.titleRes),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) CardWhite else DeepBlue,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                )
            }
        }
    }
}

@Composable
fun ParentsOverviewSection(
    profile: KidProfileEntity?,
    overview: ParentsOverviewSummary,
    parentLanguage: ParentSupportedLanguage,
    modifier: Modifier = Modifier
) {
    val companion = remember(profile?.companionId) {
        CharacterCompanion.values().firstOrNull { it.id == profile?.companionId }
            ?: CharacterCompanion.BOY
    }
    val notAvailableText = stringResource(R.string.parent_not_available)
    val lastPracticedText = remember(overview.lastPracticedTimestamp, parentLanguage, notAvailableText) {
        if (overview.lastPracticedTimestamp <= 0L) {
            notAvailableText
        } else {
            SimpleDateFormat("yyyy/MM/dd HH:mm", parentLanguage.locale)
                .format(Date(overview.lastPracticedTimestamp))
        }
    }

    ParentSectionCard(
        modifier = modifier,
        testTag = "parent_section_overview"
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            HuroofiMascot(
                companion = companion,
                mood = MascotMood.HAPPY,
                size = 58.dp,
                avatarColorTheme = profile?.avatarColorId?.let { AvatarColorTheme.fromId(it) },
                avatarOutfitStyle = profile?.outfitStyleId?.let { AvatarOutfitStyle.fromId(it) },
                avatarAccessoryStyle = profile?.avatarAccessoryId?.let { AvatarAccessoryStyle.fromId(it) }
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = overview.childName.ifBlank { profile?.name ?: "—" },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepBlue,
                    modifier = Modifier.testTag("overview_child_name")
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = GoldenYellow,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(
                            R.string.parent_overview_stats_line,
                            overview.stars,
                            overview.coins,
                            overview.currentLevel
                        ),
                        fontSize = 12.sp,
                        color = DarkGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = stringResource(R.string.parent_overview_last_practiced, lastPracticedText),
                    fontSize = 11.sp,
                    color = TextDark.copy(alpha = 0.78f)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.parent_overview_mastered_letters),
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DeepBlue
            )
            Text(
                text = "${overview.masteredLettersCount} / 28 (${overview.overallMasteryPercent}%)",
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DarkGreen
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        LinearProgressIndicator(
            progress = { (overview.masteredLettersCount / 28f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp)),
            color = FreshGreen,
            trackColor = MintLight
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OverviewKpiTile(
                label = stringResource(R.string.parent_overview_active_today),
                value = pluralStringResource(
                    R.plurals.parent_minutes_count,
                    overview.activeMinutesToday,
                    overview.activeMinutesToday
                ),
                accent = DeepBlue,
                modifier = Modifier.weight(1f)
            )
            OverviewKpiTile(
                label = stringResource(R.string.parent_overview_active_7d),
                value = pluralStringResource(
                    R.plurals.parent_minutes_count,
                    overview.activeMinutes7Days,
                    overview.activeMinutes7Days
                ),
                accent = DeepPurple,
                modifier = Modifier.weight(1f)
            )
            OverviewKpiTile(
                label = stringResource(R.string.parent_overview_active_days),
                value = pluralStringResource(
                    R.plurals.parent_days_count,
                    overview.activeDaysCount,
                    overview.activeDaysCount
                ),
                accent = DarkGreen,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (!overview.hasStartedLearning) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF8FAFC), RoundedCornerShape(12.dp))
                    .padding(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = SkyBlue,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.parent_overview_no_data),
                    fontSize = 12.sp,
                    color = Color(0xFF475569),
                    modifier = Modifier.testTag("overview_no_data_text")
                )
            }
        } else {
            Text(
                text = stringResource(
                    R.string.parent_overview_attempts_breakdown,
                    overview.independentAttempts,
                    overview.assistedAttempts,
                    overview.totalCorrect,
                    overview.totalAttempts
                ),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextDark
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(
                    R.string.parent_overview_challenges_done,
                    overview.completedChallengesCount
                ),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = DeepPurple
            )
        }
    }
}

@Composable
private fun OverviewKpiTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(SkyBlueLight.copy(alpha = 0.45f))
            .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextDark,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
