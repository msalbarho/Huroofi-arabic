package com.example.ui.screens.parents

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.analytics.HandwritingDiagnosticSummary
import com.example.analytics.HandwritingErrorCategory
import com.example.analytics.LetterDiagnosticDetail
import com.example.analytics.SkillDiagnosticItem
import com.example.analytics.SkillStatus
import com.example.handwriting.LetterFormType
import com.example.localization.ParentStringResources
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CheerfulRed
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.MintLight
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark

@Composable
fun ParentsSkillsSection(
    skills: List<SkillDiagnosticItem>,
    modifier: Modifier = Modifier
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    ParentSectionCard(
        modifier = modifier,
        testTag = "parent_section_skills"
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Psychology,
                contentDescription = null,
                tint = DeepPurple,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.parent_sec_skills),
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DeepBlue
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        skills.forEach { item ->
            val pct = item.masteryPercent.coerceIn(0, 100)
            val barColor = when (item.status) {
                SkillStatus.MASTERED -> FreshGreen
                SkillStatus.NEEDS_REVIEW -> CheerfulRed
                SkillStatus.LEARNING -> SkyBlue
                SkillStatus.INSUFFICIENT_DATA -> Color(0xFFF59E0B)
                SkillStatus.NOT_STARTED -> Color(0xFFCBD5E1)
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
                    .testTag("skill_row_${item.skillType.name.lowercase()}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(ParentStringResources.skillTitleRes(item.skillType)),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    StatusPillBadge(status = item.status)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "$pct%",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepBlue
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                ) {
                    drawRoundRect(
                        color = Color(0xFFE2E8F0),
                        topLeft = Offset.Zero,
                        size = Size(size.width, size.height),
                        cornerRadius = CornerRadius(4.dp.toPx())
                    )
                    val fillW = size.width * (pct / 100f)
                    if (fillW > 0f) {
                        val startX = if (isRtl) size.width - fillW else 0f
                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset(startX, 0f),
                            size = Size(fillW, size.height),
                            cornerRadius = CornerRadius(4.dp.toPx())
                        )
                    }
                }

                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = stringResource(
                        R.string.parent_skill_metrics_row,
                        item.attemptsCount,
                        item.independentAttempts,
                        item.assistedAttempts,
                        item.accuracyPercent
                    ),
                    fontSize = 11.sp,
                    color = Color(0xFF475569)
                )
                if (item.needsReviewTargetsCount > 0) {
                    Text(
                        text = stringResource(
                            R.string.parent_skill_review_targets,
                            item.needsReviewTargetsCount
                        ),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CheerfulRed
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ParentsLettersAndHandwritingSection(
    letters: List<LetterDiagnosticDetail>,
    handwriting: HandwritingDiagnosticSummary,
    modifier: Modifier = Modifier
) {
    var selectedLetter by remember { mutableStateOf<LetterDiagnosticDetail?>(null) }

    if (selectedLetter != null) {
        val letter = selectedLetter!!
        AlertDialog(
            onDismissRequest = { selectedLetter = null },
            title = {
                Text(
                    text = stringResource(
                        R.string.parent_letter_detail_title,
                        letter.char,
                        letter.letterName
                    ),
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepBlue
                )
            },
            text = {
                Column(modifier = Modifier.testTag("letter_detail_dialog_${letter.char}")) {
                    StatusPillBadge(status = letter.status)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(
                            R.string.parent_letter_detail_scores,
                            letter.masteryPercent,
                            letter.visualCount,
                            letter.soundCount,
                            letter.writingScore
                        ),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextDark
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(
                            R.string.parent_letter_detail_attempts,
                            letter.totalAttempts,
                            letter.independentAttempts,
                            letter.confusedCount
                        ),
                        fontSize = 12.sp,
                        color = Color(0xFF475569)
                    )
                    if (letter.formsPracticed.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        val formsStr = letter.formsPracticed.joinToString(" • ") { formLabel(it) }
                        Text(
                            text = stringResource(R.string.parent_letter_forms_practiced, formsStr),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DeepPurple
                        )
                    }
                    letter.dominantHandwritingError?.let { domErr ->
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(ParentStringResources.handwritingErrorRes(domErr)),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = CheerfulRed
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedLetter = null }) {
                    Text(stringResource(R.string.parent_close))
                }
            }
        )
    }

    ParentSectionCard(
        modifier = modifier,
        testTag = "parent_section_letters"
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.GridView,
                contentDescription = null,
                tint = DeepBlue,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.parent_letters_map_title),
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DeepBlue
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.parent_letters_map_hint),
            fontSize = 11.sp,
            color = Color(0xFF64748B)
        )

        Spacer(modifier = Modifier.height(10.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            maxItemsInEachRow = 7
        ) {
            letters.forEach { letter ->
                val (bg, borderCol, textCol) = when (letter.status) {
                    SkillStatus.MASTERED -> Triple(MintLight, FreshGreen, DarkGreen)
                    SkillStatus.NEEDS_REVIEW -> Triple(Color(0xFFFEE2E2), CheerfulRed, CheerfulRed)
                    SkillStatus.LEARNING -> Triple(SkyBlueLight, DeepBlue, DeepBlue)
                    SkillStatus.INSUFFICIENT_DATA -> Triple(Color(0xFFFEF3C7), Color(0xFFF59E0B), Color(0xFF92400E))
                    SkillStatus.NOT_STARTED -> Triple(Color(0xFFF8FAFC), Color(0xFFCBD5E1), Color(0xFF64748B))
                }
                Box(
                    modifier = Modifier
                        .size(width = 44.dp, height = 52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(bg)
                        .border(1.5.dp, borderCol, RoundedCornerShape(12.dp))
                        .clickable { selectedLetter = letter }
                        .testTag("parent_letter_tile_${letter.char}"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = letter.char,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = textCol,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "${letter.masteryPercent}%",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = textCol
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Handwriting Diagnostics Card inside Section 3
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SkyBlueLight.copy(alpha = 0.28f),
            border = BorderStroke(1.dp, SkyBlueLight),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("parent_handwriting_card")
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Brush,
                        contentDescription = null,
                        tint = DeepPurple,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.parent_hw_title),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepPurple
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                if (handwriting.totalAttempts == 0) {
                    Text(
                        text = stringResource(R.string.parent_hw_no_attempts),
                        fontSize = 12.sp,
                        color = Color(0xFF475569)
                    )
                } else {
                    Text(
                        text = stringResource(
                            R.string.parent_hw_summary,
                            handwriting.totalAttempts,
                            handwriting.freeWritingPassed,
                            handwriting.freeWritingAttempts,
                            handwriting.averageOverallScore
                        ),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextDark
                    )

                    if (handwriting.formsPracticed.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        val formsStr = handwriting.formsPracticed.joinToString(" • ") { formLabel(it) }
                        Text(
                            text = stringResource(R.string.parent_letter_forms_practiced, formsStr),
                            fontSize = 11.sp,
                            color = DeepBlue,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    if (handwriting.errorBreakdown.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        val maxErr = handwriting.errorBreakdown.values.maxOrNull()?.coerceAtLeast(1) ?: 1
                        HandwritingErrorCategory.values().forEach { category ->
                            val count = handwriting.errorBreakdown[category] ?: 0
                            if (count > 0) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(ParentStringResources.handwritingErrorRes(category)),
                                        fontSize = 11.sp,
                                        color = TextDark,
                                        modifier = Modifier.weight(1.3f)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .weight(1.2f)
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color(0xFFE2E8F0))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth((count.toFloat() / maxErr).coerceIn(0.08f, 1f))
                                                .height(7.dp)
                                                .background(CheerfulRed.copy(alpha = 0.85f))
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "$count",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CheerfulRed
                                    )
                                }
                            }
                        }
                    }

                    if (handwriting.lettersNeedingPractice.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(
                                R.string.parent_hw_letters_focus,
                                handwriting.lettersNeedingPractice.joinToString(" ")
                            ),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = CheerfulRed
                        )
                    }
                }
            }
        }
    }
}

private fun formLabel(form: LetterFormType): String = when (form) {
    LetterFormType.ISOLATED -> "منفصل"
    LetterFormType.INITIAL -> "أول الكلمة"
    LetterFormType.MEDIAL -> "وسط الكلمة"
    LetterFormType.FINAL -> "آخر الكلمة"
}
