package com.example.ui.screens.parents

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.text.format.Formatter
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.analytics.DashboardTimeRange
import com.example.data.local.KidProfileEntity
import com.example.localization.ParentStringResources
import com.example.localization.ParentSupportedLanguage
import com.example.localization.ProvideParentLocalization
import com.example.profile.PinVerificationResult
import com.example.report.GeneratedPdfReport
import com.example.ui.components.CircularIconButton3D
import com.example.ui.components.HuroofiAnimatedBackground
import com.example.ui.components.HuroofiBackgroundVariant
import com.example.ui.components.ParentalGateDialog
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
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PdfReportExportScreen(
    profiles: List<KidProfileEntity>,
    initialProfileId: String,
    initialLanguage: ParentSupportedLanguage,
    parentTextScale: Float = 1.0f,
    isParentPinEnabled: Boolean,
    onVerifyPinDetailed: suspend (String) -> PinVerificationResult,
    onGenerateReport: suspend (profileId: String, language: ParentSupportedLanguage, range: DashboardTimeRange) -> GeneratedPdfReport,
    onRenderThumbnails: suspend (GeneratedPdfReport) -> List<Bitmap>,
    onSaveReportToUri: suspend (GeneratedPdfReport, Uri) -> Boolean,
    onBuildShareIntent: (GeneratedPdfReport, String, String) -> Intent,
    onCleanupPreviewCache: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    DisposableEffect(Unit) {
        onDispose {
            onCleanupPreviewCache()
        }
    }

    var selectedProfileId by remember(profiles, initialProfileId) {
        mutableStateOf(
            profiles.firstOrNull { it.profileId == initialProfileId }?.profileId
                ?: profiles.firstOrNull()?.profileId
                ?: KidProfileEntity.DEFAULT_PROFILE_ID
        )
    }
    var selectedRange by remember { mutableStateOf(DashboardTimeRange.LAST_7_DAYS) }
    var selectedReportLang by remember(initialLanguage) { mutableStateOf(initialLanguage) }

    var isGenerating by remember { mutableStateOf(false) }
    var generatedReport by remember { mutableStateOf<GeneratedPdfReport?>(null) }
    var pageThumbnails by remember { mutableStateOf<List<Bitmap>>(emptyList()) }
    var statusMessage by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    var showShareGateDialog by remember { mutableStateOf(false) }

    val savePdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val report = generatedReport ?: return@rememberLauncherForActivityResult
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val saved = onSaveReportToUri(report, uri)
            statusMessage = if (saved) {
                true to context.getString(R.string.parent_pdf_saved_done)
            } else {
                false to context.getString(R.string.parent_pdf_error)
            }
        }
    }

    ProvideParentLocalization(language = initialLanguage, parentTextScale = parentTextScale) {
        if (showShareGateDialog) {
            ParentalGateDialog(
                onDismiss = { showShareGateDialog = false },
                onSuccess = {
                    showShareGateDialog = false
                    val report = generatedReport ?: return@ParentalGateDialog
                    runCatching {
                        val chooser = onBuildShareIntent(
                            report,
                            context.getString(R.string.parent_pdf_share_btn),
                            "${context.getString(R.string.pdf_report_title)} - ${report.childName}"
                        )
                        context.startActivity(chooser)
                    }.onFailure {
                        statusMessage = false to context.getString(R.string.parent_pdf_error)
                    }
                },
                isPinEnabled = isParentPinEnabled,
                onVerifyPinDetailed = onVerifyPinDetailed,
                parentLanguage = initialLanguage,
                parentTextScale = parentTextScale
            )
        }

        Box(
            modifier = modifier
                .fillMaxSize()
                .testTag("pdf_report_export_screen")
        ) {
            HuroofiAnimatedBackground(variant = HuroofiBackgroundVariant.PARENT_CALM)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularIconButton3D(
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            onClick = onNavigateBack,
                            size = 48.dp,
                            backgroundColor = ButtonPurpleBottom,
                            shadowColor = ButtonPurpleShadow,
                            contentDescription = stringResource(R.string.parent_back),
                            testTag = "pdf_export_back"
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.parent_pdf_screen_title),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepBlue
                        )
                    }

                    ParentSectionCard(testTag = "pdf_options_card") {
                        Text(
                            text = stringResource(R.string.parent_pdf_select_child),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepBlue
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            profiles.forEach { p ->
                                val selected = p.profileId == selectedProfileId
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { selectedProfileId = p.profileId }
                                        .testTag("pdf_child_${p.profileId}"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) DeepBlue else SkyBlueLight.copy(alpha = 0.4f)
                                ) {
                                    Text(
                                        text = p.name,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) CardWhite else TextDark,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.parent_pdf_select_range),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepBlue
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            DashboardTimeRange.values().forEach { range ->
                                val selected = range == selectedRange
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { selectedRange = range }
                                        .testTag("pdf_range_${range.name.lowercase()}"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) DeepPurple else SkyBlueLight.copy(alpha = 0.4f)
                                ) {
                                    Text(
                                        text = stringResource(ParentStringResources.timeRangeRes(range)),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) CardWhite else TextDark,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.parent_pdf_select_lang),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepBlue
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ParentSupportedLanguage.values().forEach { lang ->
                                val selected = lang == selectedReportLang
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { selectedReportLang = lang }
                                        .testTag("pdf_lang_${lang.tag}"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) FreshGreen else SkyBlueLight.copy(alpha = 0.4f)
                                ) {
                                    Text(
                                        text = lang.nativeName,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) CardWhite else TextDark,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                isGenerating = true
                                statusMessage = null
                                scope.launch {
                                    runCatching {
                                        val report = onGenerateReport(selectedProfileId, selectedReportLang, selectedRange)
                                        val thumbs = onRenderThumbnails(report)
                                        report to thumbs
                                    }.fold(
                                        onSuccess = { (report, thumbs) ->
                                            generatedReport = report
                                            pageThumbnails = thumbs
                                            isGenerating = false
                                        },
                                        onFailure = {
                                            isGenerating = false
                                            statusMessage = false to context.getString(R.string.parent_pdf_error)
                                        }
                                    )
                                }
                            },
                            enabled = !isGenerating,
                            colors = ButtonDefaults.buttonColors(containerColor = DeepBlue),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("btn_generate_pdf")
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.parent_pdf_generate_btn),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = CardWhite
                            )
                        }
                    }

                    if (isGenerating) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(color = DeepBlue)
                        }
                    }

                    statusMessage?.let { (ok, msg) ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (ok) MintLight else Color(0xFFFEE2E2),
                            border = BorderStroke(1.dp, if (ok) FreshGreen else CheerfulRed),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = msg,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (ok) DarkGreen else CheerfulRed,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    generatedReport?.let { report ->
                        ParentSectionCard(testTag = "pdf_preview_card") {
                            Text(
                                text = stringResource(
                                    R.string.parent_pdf_preview_meta,
                                    report.pageCount,
                                    Formatter.formatShortFileSize(context, report.sizeBytes)
                                ),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepBlue
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.parent_pdf_share_notice),
                                fontSize = 11.sp,
                                color = Color(0xFF475569)
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
                                        savePdfLauncher.launch("huroofi_report_${report.language.tag}_$stamp.pdf")
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = FreshGreen),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("btn_save_pdf")
                                ) {
                                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.parent_pdf_save_btn),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CardWhite
                                    )
                                }

                                OutlinedButton(
                                    onClick = { showShareGateDialog = true },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("btn_share_pdf")
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, tint = DeepPurple, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.parent_pdf_share_btn),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepPurple
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            if (pageThumbnails.isNotEmpty()) {
                                pageThumbnails.forEachIndexed { idx, bmp ->
                                    Text(
                                        text = stringResource(R.string.parent_pdf_page_label, idx + 1),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepPurple
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, SkyBlueLight),
                                        shadowElevation = 2.dp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 10.dp)
                                    ) {
                                        Image(
                                            bitmap = bmp.asImageBitmap(),
                                            contentDescription = stringResource(R.string.parent_pdf_page_label, idx + 1),
                                            contentScale = ContentScale.FillWidth,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .aspectRatio(bmp.width.toFloat() / bmp.height.coerceAtLeast(1).toFloat())
                                        )
                                    }
                                }
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = SkyBlueLight.copy(alpha = 0.25f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = report.reportTextSummary.take(1500),
                                        fontSize = 11.sp,
                                        color = TextDark,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}
