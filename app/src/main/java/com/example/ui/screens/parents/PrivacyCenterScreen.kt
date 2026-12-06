package com.example.ui.screens.parents

import android.text.format.Formatter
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.AudioSettingsState
import com.example.backup.AppStorageBreakdown
import com.example.localization.ParentSupportedLanguage
import com.example.localization.ProvideParentLocalization
import com.example.ui.components.CircularIconButton3D
import com.example.ui.components.HuroofiAnimatedBackground
import com.example.ui.components.HuroofiBackgroundVariant
import com.example.ui.theme.ButtonPurpleBottom
import com.example.ui.theme.ButtonPurpleShadow
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.MintLight
import com.example.ui.theme.TextDark

@Composable
fun PrivacyCenterScreen(
    parentLanguage: ParentSupportedLanguage,
    parentTextScale: Float = 1.0f,
    storageBreakdown: AppStorageBreakdown,
    audioSettings: AudioSettingsState,
    onRefreshStorage: () -> Unit,
    onOpenDataManagement: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        onRefreshStorage()
    }

    ProvideParentLocalization(language = parentLanguage, parentTextScale = parentTextScale) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .testTag("privacy_center_screen")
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
                        .widthIn(max = 720.dp)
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
                            testTag = "privacy_center_back"
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.parent_privacy_title),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepBlue
                        )
                    }

                    PrivacyInfoCard(
                        icon = Icons.Default.CloudOff,
                        tint = DarkGreen,
                        title = stringResource(R.string.parent_privacy_offline_title),
                        body = stringResource(R.string.parent_privacy_offline_body),
                        testTag = "privacy_card_offline"
                    )

                    PrivacyInfoCard(
                        icon = Icons.Default.Mic,
                        tint = DeepPurple,
                        title = stringResource(R.string.parent_privacy_mic_title),
                        body = stringResource(R.string.parent_privacy_mic_body),
                        extraStatus = stringResource(
                            R.string.parent_privacy_mic_status,
                            stringResource(
                                if (audioSettings.micRecordingParentApproved) R.string.parent_privacy_status_enabled
                                else R.string.parent_privacy_status_disabled
                            ),
                            Formatter.formatShortFileSize(context, storageBreakdown.savedVoiceBytes)
                        ),
                        testTag = "privacy_card_mic"
                    )

                    PrivacyInfoCard(
                        icon = Icons.Default.Lock,
                        tint = DeepBlue,
                        title = stringResource(R.string.parent_privacy_backup_title),
                        body = stringResource(R.string.parent_privacy_backup_body),
                        testTag = "privacy_card_backup"
                    )

                    PrivacyInfoCard(
                        icon = Icons.Default.PictureAsPdf,
                        tint = DeepBlue,
                        title = stringResource(R.string.parent_privacy_pdf_title),
                        body = stringResource(R.string.parent_privacy_pdf_body),
                        testTag = "privacy_card_pdf"
                    )

                    PrivacyInfoCard(
                        icon = Icons.Default.PrivacyTip,
                        tint = DeepPurple,
                        title = stringResource(R.string.parent_privacy_rights_title),
                        body = stringResource(R.string.parent_privacy_rights_body),
                        testTag = "privacy_card_rights"
                    )

                    Button(
                        onClick = onOpenDataManagement,
                        colors = ButtonDefaults.buttonColors(containerColor = DeepPurple),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_privacy_open_data_center")
                    ) {
                        Icon(Icons.Default.Storage, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.parent_open_data_center_btn),
                            color = CardWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}

@Composable
private fun PrivacyInfoCard(
    icon: ImageVector,
    tint: Color,
    title: String,
    body: String,
    extraStatus: String? = null,
    testTag: String
) {
    ParentSectionCard(testTag = testTag) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DeepBlue
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = body,
            fontSize = 12.sp,
            color = TextDark,
            lineHeight = 18.sp
        )
        if (!extraStatus.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MintLight.copy(alpha = 0.6f)
            ) {
                Text(
                    text = extraStatus,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreen,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}
