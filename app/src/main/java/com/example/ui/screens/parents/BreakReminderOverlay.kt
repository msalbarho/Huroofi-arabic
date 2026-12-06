package com.example.ui.screens.parents

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CharacterCompanion
import com.example.localization.ParentSupportedLanguage
import com.example.localization.ProvideParentLocalization
import com.example.profile.PinVerificationResult
import com.example.ui.components.HuroofiMascot
import com.example.ui.components.MascotMood
import com.example.ui.components.ParentalGateDialog
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.MintLight
import com.example.ui.theme.TextDark

@Composable
fun BreakReminderOverlay(
    parentLanguage: ParentSupportedLanguage,
    companion: CharacterCompanion = CharacterCompanion.ROBOT,
    isPinEnabled: Boolean = false,
    onVerifyPinDetailed: (suspend (String) -> PinVerificationResult)? = null,
    onTakeBreak: () -> Unit,
    onParentExtendedTime: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showGateForExtend by remember { mutableStateOf(false) }

    ProvideParentLocalization(language = parentLanguage) {
        if (showGateForExtend) {
            ParentalGateDialog(
                onDismiss = { showGateForExtend = false },
                onSuccess = {
                    showGateForExtend = false
                    onParentExtendedTime()
                },
                isPinEnabled = isPinEnabled,
                onVerifyPinDetailed = onVerifyPinDetailed,
                parentLanguage = parentLanguage
            )
        }

        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color(0xD90F172A))
                .padding(20.dp)
                .testTag("break_reminder_overlay"),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = CardWhite,
                border = BorderStroke(2.dp, MintLight),
                shadowElevation = 10.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HuroofiMascot(
                        companion = companion,
                        mood = MascotMood.ENCOURAGING,
                        size = 92.dp
                    )

                    Text(
                        text = stringResource(R.string.break_title),
                        fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepBlue,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = stringResource(R.string.break_message),
                        fontSize = 14.sp,
                        color = TextDark,
                        textAlign = TextAlign.Center,
                        lineHeight = 21.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = onTakeBreak,
                        colors = ButtonDefaults.buttonColors(containerColor = FreshGreen),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("break_close_button")
                    ) {
                        Text(
                            text = stringResource(R.string.break_close_button),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = CardWhite
                        )
                    }

                    OutlinedButton(
                        onClick = { showGateForExtend = true },
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("break_extend_button")
                    ) {
                        Text(
                            text = stringResource(R.string.break_extend_button),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepPurple
                        )
                    }
                }
            }
        }
    }
}
