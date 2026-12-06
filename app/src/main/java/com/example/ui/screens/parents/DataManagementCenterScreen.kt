package com.example.ui.screens.parents

import android.net.Uri
import android.text.format.Formatter
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.backup.AppStorageBreakdown
import com.example.backup.BackupExportResult
import com.example.backup.BackupInspectionSummary
import com.example.backup.BackupPayload
import com.example.backup.BackupRestoreResult
import com.example.backup.BackupScope
import com.example.backup.BackupValidationError
import com.example.backup.BackupValidationException
import com.example.backup.RestoreMode
import com.example.data.local.KidProfileEntity
import com.example.localization.ParentSupportedLanguage
import com.example.localization.ProvideParentLocalization
import com.example.profile.PinVerificationResult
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
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class SensitiveDataGateAction {
    NONE,
    DELETE_VOICE,
    RESTORE_BACKUP,
    DELETE_PROFILE,
    FULL_FACTORY_RESET
}

@Composable
fun DataManagementCenterScreen(
    profiles: List<KidProfileEntity>,
    activeProfileId: String,
    storageBreakdown: AppStorageBreakdown,
    parentLanguage: ParentSupportedLanguage,
    parentTextScale: Float = 1.0f,
    isParentPinEnabled: Boolean,
    onVerifyPinDetailed: suspend (String) -> PinVerificationResult,
    onRefreshStorage: () -> Unit,
    onCleanTempAndCache: ((Long) -> Unit) -> Unit,
    onDeleteChildVoiceRecordings: (String, () -> Unit) -> Unit,
    onDeleteSingleChildProfile: (String, (String) -> Unit) -> Unit,
    onExportBackupToUri: suspend (Uri, BackupScope, String?, CharArray) -> BackupExportResult,
    onInspectBackupFromUri: suspend (Uri, CharArray) -> Result<Pair<BackupInspectionSummary, BackupPayload>>,
    onRestoreBackupPayload: suspend (BackupPayload, RestoreMode, String?, String?) -> BackupRestoreResult,
    onPerformFullReset: suspend () -> String,
    onOpenPdfReportExport: () -> Unit,
    onOpenPrivacyCenter: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        onRefreshStorage()
    }

    var statusBanner by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    var isBusy by remember { mutableStateOf(false) }

    // Backup form state
    var backupScope by remember { mutableStateOf(BackupScope.ALL_PROFILES) }
    var selectedBackupProfileId by remember(profiles, activeProfileId) {
        mutableStateOf(
            profiles.firstOrNull { it.profileId == activeProfileId }?.profileId
                ?: profiles.firstOrNull()?.profileId
                ?: KidProfileEntity.DEFAULT_PROFILE_ID
        )
    }
    var exportPassword by remember { mutableStateOf("") }
    var exportConfirmPassword by remember { mutableStateOf("") }

    // Restore form state
    var restorePassword by remember { mutableStateOf("") }
    var inspectedSummary by remember { mutableStateOf<BackupInspectionSummary?>(null) }
    var inspectedPayload by remember { mutableStateOf<BackupPayload?>(null) }
    var selectedRestoreMode by remember { mutableStateOf(RestoreMode.RESTORE_AS_NEW) }
    var selectedSourceRestorePid by remember { mutableStateOf<String?>(null) }
    var selectedTargetReplacePid by remember(profiles, activeProfileId) {
        mutableStateOf(
            profiles.firstOrNull { it.profileId == activeProfileId }?.profileId
                ?: profiles.firstOrNull()?.profileId
        )
    }

    // Delete child state
    var deleteCandidatePid by remember(profiles, activeProfileId) {
        mutableStateOf(
            profiles.firstOrNull { it.profileId == activeProfileId }?.profileId
                ?: profiles.firstOrNull()?.profileId
                ?: KidProfileEntity.DEFAULT_PROFILE_ID
        )
    }
    var pendingVoiceDeletePid by remember { mutableStateOf<String?>(null) }

    // Confirmation dialogs + Parental Gate
    var showRestoreConfirmDialog by remember { mutableStateOf(false) }
    var showDeleteChildConfirmDialog by remember { mutableStateOf(false) }
    var showFactoryResetConfirmDialog by remember { mutableStateOf(false) }
    var pendingGateAction by remember { mutableStateOf(SensitiveDataGateAction.NONE) }

    val exportDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val pwChars = exportPassword.toCharArray()
        exportPassword = ""
        exportConfirmPassword = ""
        isBusy = true
        scope.launch {
            val res = onExportBackupToUri(
                uri,
                backupScope,
                if (backupScope == BackupScope.SINGLE_PROFILE) selectedBackupProfileId else null,
                pwChars
            )
            pwChars.fill('\u0000')
            isBusy = false
            statusBanner = if (res.success && res.verifiedDecryptable) {
                true to context.getString(
                    R.string.parent_backup_export_success,
                    Formatter.formatShortFileSize(context, res.bytesWritten),
                    res.profileCount
                )
            } else {
                false to mapBackupErrorText(context, res.error)
            }
        }
    }

    val openBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val pwChars = restorePassword.toCharArray()
        restorePassword = ""
        isBusy = true
        scope.launch {
            val res = onInspectBackupFromUri(uri, pwChars)
            pwChars.fill('\u0000')
            isBusy = false
            res.fold(
                onSuccess = { (summary, payload) ->
                    inspectedSummary = summary
                    inspectedPayload = payload
                    selectedSourceRestorePid = summary.profiles.firstOrNull()?.originalProfileId
                    selectedRestoreMode = if (summary.profiles.size > 1) {
                        RestoreMode.FULL_REPLACE
                    } else {
                        RestoreMode.RESTORE_AS_NEW
                    }
                    statusBanner = null
                },
                onFailure = { err ->
                    inspectedSummary = null
                    inspectedPayload = null
                    val code = (err as? BackupValidationException)?.error
                    statusBanner = false to mapBackupErrorText(context, code)
                }
            )
        }
    }

    ProvideParentLocalization(language = parentLanguage, parentTextScale = parentTextScale) {
        if (pendingGateAction != SensitiveDataGateAction.NONE) {
            ParentalGateDialog(
                onDismiss = {
                    pendingGateAction = SensitiveDataGateAction.NONE
                    pendingVoiceDeletePid = null
                },
                onSuccess = {
                    val action = pendingGateAction
                    pendingGateAction = SensitiveDataGateAction.NONE
                    when (action) {
                        SensitiveDataGateAction.DELETE_VOICE -> {
                            val pid = pendingVoiceDeletePid
                            pendingVoiceDeletePid = null
                            if (!pid.isNullOrBlank()) {
                                isBusy = true
                                onDeleteChildVoiceRecordings(pid) {
                                    isBusy = false
                                    statusBanner = true to context.getString(R.string.parent_voice_deleted_done)
                                }
                            }
                        }
                        SensitiveDataGateAction.RESTORE_BACKUP -> {
                            val payload = inspectedPayload ?: return@ParentalGateDialog
                            isBusy = true
                            scope.launch {
                                val res = onRestoreBackupPayload(
                                    payload,
                                    selectedRestoreMode,
                                    selectedSourceRestorePid,
                                    selectedTargetReplacePid
                                )
                                isBusy = false
                                if (res.success) {
                                    inspectedSummary = null
                                    inspectedPayload = null
                                    statusBanner = true to context.getString(R.string.parent_restore_success)
                                } else {
                                    statusBanner = false to mapBackupErrorText(context, res.error)
                                }
                            }
                        }
                        SensitiveDataGateAction.DELETE_PROFILE -> {
                            isBusy = true
                            onDeleteSingleChildProfile(deleteCandidatePid) {
                                isBusy = false
                                statusBanner = true to context.getString(R.string.parent_delete_child_done)
                                onRefreshStorage()
                            }
                        }
                        SensitiveDataGateAction.FULL_FACTORY_RESET -> {
                            isBusy = true
                            scope.launch {
                                onPerformFullReset()
                                isBusy = false
                                statusBanner = true to context.getString(R.string.parent_factory_reset_done)
                            }
                        }
                        SensitiveDataGateAction.NONE -> Unit
                    }
                },
                isPinEnabled = isParentPinEnabled,
                onVerifyPinDetailed = onVerifyPinDetailed,
                parentLanguage = parentLanguage,
                parentTextScale = parentTextScale
            )
        }

        if (showRestoreConfirmDialog) {
            AlertDialog(
                onDismissRequest = { showRestoreConfirmDialog = false },
                title = {
                    Text(
                        text = stringResource(R.string.parent_restore_confirm_title),
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepBlue
                    )
                },
                text = { Text(stringResource(R.string.parent_restore_confirm_msg), fontSize = 13.sp) },
                confirmButton = {
                    Button(
                        onClick = {
                            showRestoreConfirmDialog = false
                            pendingGateAction = SensitiveDataGateAction.RESTORE_BACKUP
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepPurple),
                        modifier = Modifier.testTag("confirm_restore_proceed")
                    ) {
                        Text(stringResource(R.string.parent_restore_apply_btn), color = CardWhite)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showRestoreConfirmDialog = false }) {
                        Text(stringResource(R.string.parent_cancel))
                    }
                }
            )
        }

        if (showDeleteChildConfirmDialog) {
            val targetName = profiles.firstOrNull { it.profileId == deleteCandidatePid }?.name.orEmpty()
            AlertDialog(
                onDismissRequest = { showDeleteChildConfirmDialog = false },
                title = {
                    Text(
                        text = stringResource(R.string.parent_delete_child_confirm_title),
                        fontWeight = FontWeight.ExtraBold,
                        color = CheerfulRed
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.parent_delete_child_confirm_msg, targetName),
                        fontSize = 13.sp
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showDeleteChildConfirmDialog = false
                            pendingGateAction = SensitiveDataGateAction.DELETE_PROFILE
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CheerfulRed),
                        modifier = Modifier.testTag("confirm_delete_child_proceed")
                    ) {
                        Text(stringResource(R.string.parent_remove), color = CardWhite)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteChildConfirmDialog = false }) {
                        Text(stringResource(R.string.parent_cancel))
                    }
                }
            )
        }

        if (showFactoryResetConfirmDialog) {
            AlertDialog(
                onDismissRequest = { showFactoryResetConfirmDialog = false },
                title = {
                    Text(
                        text = stringResource(R.string.parent_factory_reset_confirm_title),
                        fontWeight = FontWeight.ExtraBold,
                        color = CheerfulRed
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.parent_factory_reset_confirm_msg),
                        fontSize = 13.sp
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showFactoryResetConfirmDialog = false
                            pendingGateAction = SensitiveDataGateAction.FULL_FACTORY_RESET
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CheerfulRed),
                        modifier = Modifier.testTag("confirm_factory_reset_proceed")
                    ) {
                        Text(stringResource(R.string.parent_factory_reset_btn), color = CardWhite)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showFactoryResetConfirmDialog = false }) {
                        Text(stringResource(R.string.parent_cancel))
                    }
                }
            )
        }

        Box(
            modifier = modifier
                .fillMaxSize()
                .testTag("data_management_center_screen")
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
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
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
                            testTag = "data_center_back"
                        )
                        Text(
                            text = stringResource(R.string.parent_data_center_title),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepBlue,
                            modifier = Modifier.weight(1f).padding(horizontal = 10.dp)
                        )
                    }

                    // Quick shortcuts for PDF & Privacy Center
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onOpenPdfReportExport,
                            colors = ButtonDefaults.buttonColors(containerColor = DeepBlue),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("btn_open_pdf_export")
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.parent_open_pdf_export_btn),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                        OutlinedButton(
                            onClick = onOpenPrivacyCenter,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("btn_open_privacy_center")
                        ) {
                            Icon(Icons.Default.PrivacyTip, contentDescription = null, tint = DeepPurple, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.parent_open_privacy_center_btn),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepPurple,
                                maxLines = 1
                            )
                        }
                    }

                    if (isBusy) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(color = DeepBlue)
                        }
                    }

                    statusBanner?.let { (isSuccess, msg) ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSuccess) MintLight else Color(0xFFFEE2E2),
                            border = BorderStroke(1.dp, if (isSuccess) FreshGreen else CheerfulRed),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("data_center_status_banner")
                        ) {
                            Text(
                                text = msg,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSuccess) DarkGreen else CheerfulRed,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    // SECTION 1: Storage Usage & Cleanup
                    ParentSectionCard(testTag = "data_storage_card") {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Storage, contentDescription = null, tint = DeepBlue, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.parent_storage_title),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepBlue
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(
                                R.string.parent_storage_db_label,
                                Formatter.formatShortFileSize(context, storageBreakdown.learningDatabaseBytes)
                            ),
                            fontSize = 12.sp,
                            color = TextDark
                        )
                        Text(
                            text = stringResource(
                                R.string.parent_storage_prefs_label,
                                Formatter.formatShortFileSize(context, storageBreakdown.preferencesBytes)
                            ),
                            fontSize = 12.sp,
                            color = TextDark
                        )
                        Text(
                            text = stringResource(
                                R.string.parent_storage_voice_label,
                                Formatter.formatShortFileSize(context, storageBreakdown.savedVoiceBytes)
                            ),
                            fontSize = 12.sp,
                            color = TextDark
                        )
                        Text(
                            text = stringResource(
                                R.string.parent_storage_temp_label,
                                Formatter.formatShortFileSize(context, storageBreakdown.totalCleanableTempAndCacheBytes)
                            ),
                            fontSize = 12.sp,
                            color = DeepPurple,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = {
                                onCleanTempAndCache { freed ->
                                    statusBanner = true to context.getString(
                                        R.string.parent_clean_temp_done,
                                        Formatter.formatShortFileSize(context, freed)
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("btn_clean_temp_cache")
                        ) {
                            Icon(Icons.Default.CleaningServices, contentDescription = null, tint = DeepBlue, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.parent_clean_temp_btn),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepBlue
                            )
                        }

                        if (storageBreakdown.perChildVoice.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = stringResource(R.string.parent_voice_per_child_title),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepBlue
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            storageBreakdown.perChildVoice.forEach { info ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = SkyBlueLight.copy(alpha = 0.25f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = stringResource(
                                                R.string.parent_voice_child_row,
                                                info.name,
                                                info.recordingsCount,
                                                Formatter.formatShortFileSize(context, info.bytes)
                                            ),
                                            fontSize = 12.sp,
                                            color = TextDark,
                                            modifier = Modifier.weight(1f)
                                        )
                                        TextButton(
                                            onClick = {
                                                pendingVoiceDeletePid = info.profileId
                                                pendingGateAction = SensitiveDataGateAction.DELETE_VOICE
                                            },
                                            enabled = info.recordingsCount > 0,
                                            modifier = Modifier.testTag("btn_delete_voice_${info.profileId}")
                                        ) {
                                            Text(
                                                text = stringResource(R.string.parent_voice_delete_btn),
                                                fontSize = 11.sp,
                                                color = if (info.recordingsCount > 0) CheerfulRed else Color.Gray,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // SECTION 2: Encrypted Local Backup (.huroofi)
                    ParentSectionCard(testTag = "data_backup_card") {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Shield, contentDescription = null, tint = DeepPurple, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.parent_backup_title),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepBlue
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val scopeOptions = listOf(
                                BackupScope.ALL_PROFILES to R.string.parent_backup_scope_all,
                                BackupScope.SINGLE_PROFILE to R.string.parent_backup_scope_single
                            )
                            scopeOptions.forEach { (sc, resId) ->
                                val selected = backupScope == sc
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { backupScope = sc }
                                        .testTag(if (sc == BackupScope.ALL_PROFILES) "scope_chip_all" else "scope_chip_single"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) DeepBlue else SkyBlueLight.copy(alpha = 0.35f)
                                ) {
                                    Text(
                                        text = stringResource(resId),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) CardWhite else TextDark,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }

                        if (backupScope == BackupScope.SINGLE_PROFILE && profiles.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                profiles.forEach { p ->
                                    val selected = p.profileId == selectedBackupProfileId
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { selectedBackupProfileId = p.profileId }
                                            .testTag("backup_child_${p.profileId}"),
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) DeepPurple else SkyBlueLight.copy(alpha = 0.35f)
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
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.parent_backup_included),
                            fontSize = 11.sp,
                            color = DarkGreen
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.parent_backup_excluded),
                            fontSize = 11.sp,
                            color = DeepBlue
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFFEF3C7),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(R.string.parent_backup_password_warning),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF92400E),
                                modifier = Modifier.padding(8.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = exportPassword,
                            onValueChange = { exportPassword = it },
                            label = { Text(stringResource(R.string.parent_backup_password_label), fontSize = 12.sp) },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_backup_password")
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = exportConfirmPassword,
                            onValueChange = { exportConfirmPassword = it },
                            label = { Text(stringResource(R.string.parent_backup_confirm_label), fontSize = 12.sp) },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_backup_confirm_password")
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                when {
                                    exportPassword.length < 6 -> {
                                        statusBanner = false to context.getString(R.string.parent_backup_err_short_pw)
                                    }
                                    exportPassword != exportConfirmPassword -> {
                                        statusBanner = false to context.getString(R.string.parent_backup_err_mismatch)
                                    }
                                    else -> {
                                        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
                                        exportDocLauncher.launch("huroofi_backup_$stamp.huroofi")
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = FreshGreen),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("btn_export_backup")
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.parent_backup_export_btn),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = CardWhite
                            )
                        }
                    }

                    // SECTION 3: Decrypt & Restore Backup
                    ParentSectionCard(testTag = "data_restore_card") {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Restore, contentDescription = null, tint = DeepBlue, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.parent_restore_title),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepBlue
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = restorePassword,
                            onValueChange = { restorePassword = it },
                            label = { Text(stringResource(R.string.parent_restore_password_label), fontSize = 12.sp) },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_restore_password")
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                if (restorePassword.isBlank()) {
                                    statusBanner = false to context.getString(R.string.parent_backup_err_short_pw)
                                } else {
                                    openBackupLauncher.launch(arrayOf("*/*"))
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("btn_pick_restore_file")
                        ) {
                            Icon(Icons.Default.UploadFile, contentDescription = null, tint = DeepPurple, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.parent_restore_pick_file_btn),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepPurple
                            )
                        }

                        inspectedSummary?.let { summary ->
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MintLight.copy(alpha = 0.5f),
                                border = BorderStroke(1.dp, FreshGreen),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("restore_preview_panel")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val dateStr = DateFormat.getDateTimeInstance(
                                        DateFormat.MEDIUM,
                                        DateFormat.SHORT,
                                        parentLanguage.locale
                                    ).format(Date(summary.createdAtEpochMs))
                                    Text(
                                        text = stringResource(
                                            R.string.parent_restore_preview_header,
                                            dateStr,
                                            summary.profiles.size,
                                            Formatter.formatShortFileSize(context, summary.totalSizeBytes)
                                        ),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = DarkGreen
                                    )
                                    summary.profiles.forEach { cp ->
                                        Text(
                                            text = "• " + stringResource(
                                                R.string.parent_restore_preview_child,
                                                cp.name,
                                                cp.currentLevel,
                                                cp.stars,
                                                cp.masteredLettersCount,
                                                cp.completedStoriesCount
                                            ),
                                            fontSize = 11.sp,
                                            color = TextDark
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))
                                    val modes = listOf(
                                        RestoreMode.RESTORE_AS_NEW to R.string.parent_restore_mode_new,
                                        RestoreMode.REPLACE_TARGET_PROFILE to R.string.parent_restore_mode_replace_one,
                                        RestoreMode.FULL_REPLACE to R.string.parent_restore_mode_full
                                    )
                                    modes.forEach { (m, labelRes) ->
                                        val sel = selectedRestoreMode == m
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { selectedRestoreMode = m }
                                                .testTag("restore_mode_${m.name.lowercase()}"),
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (sel) DeepPurple else CardWhite,
                                            border = BorderStroke(1.dp, DeepPurple.copy(alpha = 0.35f))
                                        ) {
                                            Text(
                                                text = stringResource(labelRes),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (sel) CardWhite else DeepPurple,
                                                modifier = Modifier.padding(10.dp)
                                            )
                                        }
                                    }

                                    if (selectedRestoreMode == RestoreMode.REPLACE_TARGET_PROFILE) {
                                        if (summary.profiles.size > 1) {
                                            Text(
                                                text = stringResource(R.string.parent_restore_source_child),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Row(
                                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                summary.profiles.forEach { cp ->
                                                    val sel = selectedSourceRestorePid == cp.originalProfileId
                                                    Surface(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(10.dp))
                                                            .clickable { selectedSourceRestorePid = cp.originalProfileId },
                                                        color = if (sel) DeepBlue else CardWhite
                                                    ) {
                                                        Text(
                                                            text = cp.name,
                                                            fontSize = 11.sp,
                                                            color = if (sel) CardWhite else TextDark,
                                                            modifier = Modifier.padding(8.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        if (profiles.isNotEmpty()) {
                                            Text(
                                                text = stringResource(R.string.parent_restore_target_child),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Row(
                                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                profiles.forEach { localP ->
                                                    val sel = selectedTargetReplacePid == localP.profileId
                                                    Surface(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(10.dp))
                                                            .clickable { selectedTargetReplacePid = localP.profileId },
                                                        color = if (sel) CheerfulRed else CardWhite
                                                    ) {
                                                        Text(
                                                            text = localP.name,
                                                            fontSize = 11.sp,
                                                            color = if (sel) CardWhite else TextDark,
                                                            modifier = Modifier.padding(8.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))
                                    Button(
                                        onClick = { showRestoreConfirmDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = DeepPurple),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("btn_apply_restore")
                                    ) {
                                        Text(
                                            text = stringResource(R.string.parent_restore_apply_btn),
                                            color = CardWhite,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // SECTION 4: Delete Profile / Full App Reset
                    ParentSectionCard(testTag = "data_danger_card") {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.DeleteForever, contentDescription = null, tint = CheerfulRed, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.parent_delete_reset_title),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = CheerfulRed
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        if (profiles.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                profiles.forEach { p ->
                                    val selected = deleteCandidatePid == p.profileId
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { deleteCandidatePid = p.profileId }
                                            .testTag("delete_child_${p.profileId}"),
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) CheerfulRed else SkyBlueLight.copy(alpha = 0.35f)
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
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { showDeleteChildConfirmDialog = true },
                                border = BorderStroke(1.dp, CheerfulRed),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("btn_delete_child_data")
                            ) {
                                Text(
                                    text = stringResource(R.string.parent_delete_child_btn),
                                    color = CheerfulRed,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { showFactoryResetConfirmDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = CheerfulRed),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("btn_full_factory_reset")
                        ) {
                            Icon(Icons.Default.CloudOff, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.parent_factory_reset_btn),
                                color = CardWhite,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}

private fun mapBackupErrorText(context: android.content.Context, error: BackupValidationError?): String {
    return when (error) {
        BackupValidationError.EMPTY_PASSWORD -> context.getString(R.string.parent_backup_err_short_pw)
        BackupValidationError.WRONG_PASSWORD_OR_TAMPERED -> context.getString(R.string.parent_backup_err_wrong_pw)
        BackupValidationError.UNSUPPORTED_FORMAT_VERSION -> context.getString(R.string.parent_backup_err_version)
        BackupValidationError.ROLLBACK_PERFORMED_AFTER_ERROR -> context.getString(R.string.parent_backup_err_rollback)
        BackupValidationError.CORRUPT_HEADER,
        BackupValidationError.FILE_TOO_LARGE,
        BackupValidationError.DECOMPRESSION_LIMIT_EXCEEDED -> context.getString(R.string.parent_backup_err_corrupt)
        else -> context.getString(R.string.parent_backup_err_integrity)
    }
}
