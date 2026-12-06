package com.example.ui.screens.parents

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import kotlin.math.roundToInt
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.analytics.ActivityTimeReport
import com.example.analytics.AudioDiagnosticsInfo
import com.example.analytics.DashboardTimeRange
import com.example.analytics.ParentRecommendation
import com.example.audio.AudioSettingsState
import com.example.localization.ParentStringResources
import com.example.profile.ScreenTimeSettingsState
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.MintLight
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark

@Composable
fun ParentsActivityAndRecommendationsSection(
    activityReport: ActivityTimeReport,
    selectedRange: DashboardTimeRange,
    onSelectRange: (DashboardTimeRange) -> Unit,
    recommendations: List<ParentRecommendation>,
    onLaunchRecommendation: (ParentRecommendation) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Activity Charts Card
        ParentSectionCard(testTag = "parent_section_activity") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.BarChart,
                    contentDescription = null,
                    tint = DeepBlue,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.parent_activity_title),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepBlue
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DashboardTimeRange.values().forEach { range ->
                    val selected = selectedRange == range
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectRange(range) }
                            .testTag("range_chip_${range.name.lowercase()}"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) DeepBlue else SkyBlueLight.copy(alpha = 0.45f)
                    ) {
                        Text(
                            text = stringResource(ParentStringResources.timeRangeRes(range)),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) CardWhite else TextDark,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(
                    R.string.parent_chart_total_summary,
                    activityReport.totalMinutesInRange,
                    activityReport.totalAttemptsInRange,
                    activityReport.averageMinutesPerActiveDay
                ),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = DeepPurple
            )

            Spacer(modifier = Modifier.height(10.dp))

            val points = activityReport.dailyPoints
            val hasAnyChartValue = points.any { it.activeMinutes > 0 || it.attemptsCount > 0 }
            if (!hasAnyChartValue) {
                Text(
                    text = stringResource(R.string.parent_chart_no_activity),
                    fontSize = 12.sp,
                    color = Color(0xFF64748B),
                    modifier = Modifier.testTag("parent_chart_empty_text")
                )
            } else {
                val orderedPoints = if (isRtl) points.reversed() else points
                val maxVal = orderedPoints.maxOf { maxOf(it.activeMinutes, it.attemptsCount) }.coerceAtLeast(1)

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .testTag("parent_activity_bar_chart")
                ) {
                    val count = orderedPoints.size.coerceAtLeast(1)
                    val slotWidth = size.width / count
                    val barWidth = (slotWidth * 0.56f).coerceAtMost(28.dp.toPx())
                    val chartBottom = size.height - 6.dp.toPx()
                    val usableHeight = (chartBottom - 8.dp.toPx()).coerceAtLeast(12f)

                    orderedPoints.forEachIndexed { idx, pt ->
                        val v = if (pt.activeMinutes > 0) pt.activeMinutes else pt.attemptsCount
                        val ratio = (v.toFloat() / maxVal).coerceIn(0f, 1f)
                        val barH = if (v > 0) (usableHeight * ratio).coerceAtLeast(6.dp.toPx()) else 2.dp.toPx()
                        val x = idx * slotWidth + (slotWidth - barWidth) / 2f
                        val y = chartBottom - barH
                        drawRoundRect(
                            color = if (pt.activeMinutes > 0) FreshGreen else SkyBlue,
                            topLeft = Offset(x, y),
                            size = Size(barWidth, barH),
                            cornerRadius = CornerRadius(4.dp.toPx())
                        )
                    }
                }
            }
        }

        // Recommendations Card
        ParentSectionCard(testTag = "parent_section_recommendations") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Lightbulb,
                    contentDescription = null,
                    tint = DeepPurple,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.parent_recs_title),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepBlue
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            recommendations.forEach { rec ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SkyBlueLight.copy(alpha = 0.3f),
                    border = BorderStroke(1.dp, DeepPurple.copy(alpha = 0.22f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .testTag("rec_card_${rec.id}")
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = ParentStringResources.formatRecommendationTitle(context, rec),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepBlue
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = ParentStringResources.formatRecommendationBody(context, rec),
                            fontSize = 12.sp,
                            color = TextDark
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { onLaunchRecommendation(rec) },
                            colors = ButtonDefaults.buttonColors(containerColor = DeepPurple),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("rec_action_${rec.id}")
                        ) {
                            Text(
                                text = stringResource(ParentStringResources.recommendationTextRes(rec.actionKey)),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = CardWhite
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ParentsScreenTimeAndAudioSection(
    inspectedProfileId: String,
    screenTimeSettings: ScreenTimeSettingsState,
    todayActiveMinutes: Int,
    onSetScreenTimeEnabled: (Boolean) -> Unit,
    onSetSuggestedSessionMinutes: (Int) -> Unit,
    onSetDailyLimitMinutes: (Int) -> Unit,
    onSetBreakReminderEnabled: (Boolean) -> Unit,
    onExtendTodayTime: () -> Unit,
    audioDiagnostics: AudioDiagnosticsInfo,
    audioSettings: AudioSettingsState,
    onToggleInstructional: (Boolean) -> Unit,
    onToggleCharacter: (Boolean) -> Unit,
    onToggleSfx: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onToggleMicApproved: (Boolean) -> Unit,
    onToggleReduceMotion: (Boolean) -> Unit,
    onSetChannelVolumes: (instructional: Float?, character: Float?, sfx: Float?, music: Float?) -> Unit = { _, _, _, _ -> },
    onToggleGentleSoundMode: (Boolean) -> Unit = {},
    onToggleReduceVisualEffects: (Boolean) -> Unit = {},
    parentTextScale: Float = 1.0f,
    onSetParentTextScale: (Float) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Screen Time Card
        ParentSectionCard(testTag = "parent_section_screentime") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Timer,
                    contentDescription = null,
                    tint = DeepBlue,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.parent_screentime_title),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepBlue
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            ParentSwitchRow(
                label = stringResource(R.string.parent_screentime_enable),
                checked = screenTimeSettings.isEnabled,
                onCheckedChange = onSetScreenTimeEnabled,
                testTag = "switch_screentime_enabled"
            )
            Text(
                text = stringResource(R.string.parent_screentime_enable_desc),
                fontSize = 11.sp,
                color = Color(0xFF475569)
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.parent_screentime_today_usage, todayActiveMinutes),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = DarkGreen
            )

            if (screenTimeSettings.isEnabled) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.parent_screentime_session_label),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
                Spacer(modifier = Modifier.height(6.dp))
                MinuteChoiceRow(
                    options = listOf(0, 5, 10, 15, 20, 30),
                    selected = screenTimeSettings.suggestedSessionMinutes,
                    onSelect = onSetSuggestedSessionMinutes,
                    tagPrefix = "session_min_${inspectedProfileId}"
                )

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.parent_screentime_daily_label),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
                Spacer(modifier = Modifier.height(6.dp))
                MinuteChoiceRow(
                    options = listOf(0, 15, 30, 45, 60, 90),
                    selected = screenTimeSettings.dailyLimitMinutes,
                    onSelect = onSetDailyLimitMinutes,
                    tagPrefix = "daily_min_${inspectedProfileId}"
                )

                Spacer(modifier = Modifier.height(8.dp))
                ParentSwitchRow(
                    label = stringResource(R.string.parent_screentime_break_switch),
                    checked = screenTimeSettings.breakReminderEnabled,
                    onCheckedChange = onSetBreakReminderEnabled,
                    testTag = "switch_break_reminder"
                )

                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = onExtendTodayTime,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_extend_screentime")
                ) {
                    Text(
                        text = stringResource(R.string.parent_screentime_extend_today),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepPurple
                    )
                }
            }
        }

        // Audio Status & Accessibility Card
        ParentSectionCard(testTag = "parent_section_audio") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.VolumeUp,
                    contentDescription = null,
                    tint = DeepPurple,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.parent_audio_status_title),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepBlue
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            val inv = audioDiagnostics.inventory
            val missingTotal = inv.missingCriticalClips + inv.missingWordClips + inv.missingOtherClips
            val sizeLabel = if (inv.totalBundledSizeBytes >= 1024L * 1024L) {
                String.format(java.util.Locale.US, "%.1f MB", inv.totalBundledSizeBytes / (1024.0 * 1024.0))
            } else {
                val kb = ((inv.totalBundledSizeBytes + 512L) / 1024L).coerceAtLeast(if (inv.totalBundledSizeBytes > 0L) 1L else 0L)
                "$kb KB"
            }
            Text(
                text = stringResource(R.string.parent_audio_inventory, inv.bundledClips, inv.totalClips),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextDark
            )
            Text(
                text = stringResource(
                    R.string.parent_audio_speech_coverage,
                    inv.bundledSpeechClips,
                    inv.speechClips,
                    inv.speechCoveragePercent
                ),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (inv.speechCoveragePercent >= 80) DarkGreen else DeepPurple,
                modifier = Modifier.testTag("parent_audio_speech_coverage_text")
            )
            Text(
                text = stringResource(
                    R.string.parent_audio_review_breakdown,
                    inv.reviewedSpeechClips,
                    inv.unreviewedBundledClips,
                    inv.syntheticSfxAndMusicClips
                ),
                fontSize = 11.sp,
                color = TextDark
            )
            Text(
                text = stringResource(
                    R.string.parent_audio_sources_breakdown,
                    inv.googleCloudGeneratedClips,
                    inv.humanStudioClips,
                    inv.missingSpeechClips
                ),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = DeepBlue,
                modifier = Modifier.testTag("parent_audio_sources_breakdown_text")
            )
            Text(
                text = stringResource(
                    R.string.parent_audio_p0_storage_detail,
                    inv.missingCriticalP0Clips,
                    sizeLabel
                ),
                fontSize = 11.sp,
                color = Color(0xFF475569)
            )
            if (missingTotal > 0) {
                Text(
                    text = stringResource(
                        R.string.parent_audio_missing_detail,
                        inv.missingCriticalClips,
                        inv.missingWordClips,
                        inv.missingOtherClips
                    ),
                    fontSize = 11.sp,
                    color = DeepPurple
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${stringResource(R.string.parent_tts_status_label)} ${
                    stringResource(ParentStringResources.ttsStatusRes(audioDiagnostics.ttsArabicStatus))
                }",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = DarkGreen
            )
            Text(
                text = stringResource(
                    if (audioSettings.micRecordingParentApproved) R.string.parent_audio_mic_status_enabled
                    else R.string.parent_audio_mic_status_locked
                ),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (audioSettings.micRecordingParentApproved) DarkGreen else DeepPurple
            )

            Spacer(modifier = Modifier.height(10.dp))

            ParentSwitchRow(
                label = stringResource(R.string.parent_audio_instructional),
                checked = audioSettings.instructionalEnabled,
                onCheckedChange = onToggleInstructional,
                testTag = "switch_instructional_audio"
            )
            if (audioSettings.instructionalEnabled) {
                VolumeSliderRow(
                    label = stringResource(
                        R.string.parent_audio_vol_instructional,
                        (audioSettings.instructionalVolume * 100).roundToInt()
                    ),
                    value = audioSettings.instructionalVolume,
                    onValueChange = { onSetChannelVolumes(it, null, null, null) },
                    testTag = "slider_vol_instructional"
                )
            }

            ParentSwitchRow(
                label = stringResource(R.string.parent_audio_character),
                checked = audioSettings.characterEnabled,
                onCheckedChange = onToggleCharacter,
                testTag = "switch_character_audio"
            )
            if (audioSettings.characterEnabled) {
                VolumeSliderRow(
                    label = stringResource(
                        R.string.parent_audio_vol_character,
                        (audioSettings.characterVolume * 100).roundToInt()
                    ),
                    value = audioSettings.characterVolume,
                    onValueChange = { onSetChannelVolumes(null, it, null, null) },
                    testTag = "slider_vol_character"
                )
            }

            ParentSwitchRow(
                label = stringResource(R.string.parent_audio_sfx),
                checked = audioSettings.sfxEnabled,
                onCheckedChange = onToggleSfx,
                testTag = "switch_sfx_audio"
            )
            if (audioSettings.sfxEnabled) {
                VolumeSliderRow(
                    label = stringResource(
                        R.string.parent_audio_vol_sfx,
                        (audioSettings.sfxVolume * 100).roundToInt()
                    ),
                    value = audioSettings.sfxVolume,
                    onValueChange = { onSetChannelVolumes(null, null, it, null) },
                    testTag = "slider_vol_sfx"
                )
            }

            ParentSwitchRow(
                label = stringResource(R.string.parent_audio_music),
                checked = audioSettings.musicEnabled,
                onCheckedChange = onToggleMusic,
                testTag = "switch_music_audio"
            )
            if (audioSettings.musicEnabled) {
                VolumeSliderRow(
                    label = stringResource(
                        R.string.parent_audio_vol_music,
                        (audioSettings.musicVolume * 100).roundToInt()
                    ),
                    value = audioSettings.musicVolume,
                    onValueChange = { onSetChannelVolumes(null, null, null, it) },
                    testTag = "slider_vol_music"
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MintLight.copy(alpha = 0.42f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    ParentSwitchRow(
                        label = stringResource(R.string.parent_gentle_sound_mode),
                        checked = audioSettings.gentleSoundMode,
                        onCheckedChange = onToggleGentleSoundMode,
                        testTag = "switch_gentle_sound_mode"
                    )
                    Text(
                        text = stringResource(R.string.parent_gentle_sound_mode_desc),
                        fontSize = 11.sp,
                        color = TextDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SkyBlueLight.copy(alpha = 0.35f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ParentSwitchRow(
                        label = stringResource(R.string.parent_reduce_motion),
                        checked = audioSettings.reduceMotionEnabled,
                        onCheckedChange = onToggleReduceMotion,
                        testTag = "switch_reduce_motion"
                    )
                    Text(
                        text = stringResource(R.string.parent_reduce_motion_desc),
                        fontSize = 11.sp,
                        color = TextDark
                    )
                    ParentSwitchRow(
                        label = stringResource(R.string.parent_reduce_visual_effects),
                        checked = audioSettings.reduceVisualEffectsEnabled,
                        onCheckedChange = onToggleReduceVisualEffects,
                        testTag = "switch_reduce_visual_effects"
                    )
                    Text(
                        text = stringResource(R.string.parent_reduce_visual_effects_desc),
                        fontSize = 11.sp,
                        color = TextDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFF8FAFC),
                border = BorderStroke(1.dp, SkyBlueLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = stringResource(R.string.parent_text_scale_title),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepBlue
                    )
                    Text(
                        text = stringResource(R.string.parent_text_scale_desc),
                        fontSize = 11.sp,
                        color = Color(0xFF475569)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .testTag("parent_text_scale_row"),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val scales = listOf(
                            Triple(1.0f, R.string.parent_text_scale_normal, "text_scale_chip_100"),
                            Triple(1.15f, R.string.parent_text_scale_large, "text_scale_chip_115"),
                            Triple(1.3f, R.string.parent_text_scale_xlarge, "text_scale_chip_130")
                        )
                        scales.forEach { (scaleVal, labelRes, tag) ->
                            val selected = kotlin.math.abs(parentTextScale - scaleVal) < 0.05f
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSetParentTextScale(scaleVal) }
                                    .testTag(tag),
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) DeepPurple else SkyBlueLight.copy(alpha = 0.45f)
                            ) {
                                Text(
                                    text = stringResource(labelRes),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) CardWhite else TextDark,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MintLight.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    ParentSwitchRow(
                        label = stringResource(R.string.parent_mic_consent),
                        checked = audioSettings.micRecordingParentApproved,
                        onCheckedChange = onToggleMicApproved,
                        testTag = "switch_mic_parent_approved"
                    )
                    Text(
                        text = stringResource(R.string.parent_mic_consent_desc),
                        fontSize = 11.sp,
                        color = TextDark
                    )
                }
            }
        }
    }
}

@Composable
private fun MinuteChoiceRow(
    options: List<Int>,
    selected: Int,
    onSelect: (Int) -> Unit,
    tagPrefix: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        options.forEach { mins ->
            val isSelected = selected == mins
            val label = if (mins == 0) {
                stringResource(R.string.parent_unlimited)
            } else {
                pluralStringResource(R.plurals.parent_minutes_count, mins, mins)
            }
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelect(mins) }
                    .testTag("${tagPrefix}_$mins"),
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) DeepPurple else SkyBlueLight.copy(alpha = 0.45f)
            ) {
                Text(
                    text = label,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) CardWhite else TextDark,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
fun ParentSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = TextDark,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = CardWhite,
                checkedTrackColor = FreshGreen
            )
        )
    }
}

@Composable
private fun VolumeSliderRow(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    testTag: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp, end = 4.dp, bottom = 4.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = Color(0xFF475569),
            fontWeight = FontWeight.Medium
        )
        Slider(
            value = value.coerceIn(0f, 1f),
            onValueChange = onValueChange,
            valueRange = 0.1f..1.0f,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag)
        )
    }
}
