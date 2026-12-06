package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.localization.ParentSupportedLanguage
import com.example.localization.ProvideParentLocalization
import com.example.profile.ParentSecurityRepository
import com.example.profile.PinVerificationResult
import com.example.ui.theme.ButtonGreenBottom
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CheerfulRed
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class AdultMathChallenge(
    val promptArabic: String,
    val expectedAnswer: Int
)

private fun nextAdultMathChallenge(): AdultMathChallenge {
    val a = (4..9).random()
    val b = (6..9).random()
    val extra = (2..7).random()
    return if ((0..1).random() == 0) {
        AdultMathChallenge("$a × $b =", a * b)
    } else {
        AdultMathChallenge("$a × $b + $extra =", (a * b) + extra)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentalGateDialog(
    onDismiss: () -> Unit,
    onSuccess: () -> Unit,
    isPinEnabled: Boolean = false,
    onVerifyPin: (suspend (String) -> Boolean)? = null,
    onVerifyPinDetailed: (suspend (String) -> PinVerificationResult)? = null,
    parentLanguage: ParentSupportedLanguage? = null,
    parentTextScale: Float = 1.0f,
    subtitleOverride: String? = null
) {
    val content: @Composable () -> Unit = {
        ParentalGateDialogBody(
            onDismiss = onDismiss,
            onSuccess = onSuccess,
            isPinEnabled = isPinEnabled,
            onVerifyPin = onVerifyPin,
            onVerifyPinDetailed = onVerifyPinDetailed,
            subtitleOverride = subtitleOverride
        )
    }
    if (parentLanguage != null) {
        ProvideParentLocalization(
            language = parentLanguage,
            parentTextScale = parentTextScale,
            content = content
        )
    } else {
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ParentalGateDialogBody(
    onDismiss: () -> Unit,
    onSuccess: () -> Unit,
    isPinEnabled: Boolean,
    onVerifyPin: (suspend (String) -> Boolean)?,
    onVerifyPinDetailed: (suspend (String) -> PinVerificationResult)?,
    subtitleOverride: String?
) {
    val scope = rememberCoroutineScope()
    val pinMode = isPinEnabled && (onVerifyPinDetailed != null || onVerifyPin != null)

    var challenge by remember { mutableStateOf(nextAdultMathChallenge()) }
    var enteredAnswer by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    var remainingAttempts by remember { mutableIntStateOf(ParentSecurityRepository.MAX_ATTEMPTS_BEFORE_LOCKOUT) }
    var lockoutRemainingSeconds by remember { mutableIntStateOf(0) }
    var isVerifying by remember { mutableStateOf(false) }

    LaunchedEffect(lockoutRemainingSeconds) {
        if (lockoutRemainingSeconds > 0) {
            delay(1000L)
            lockoutRemainingSeconds = (lockoutRemainingSeconds - 1).coerceAtLeast(0)
            if (lockoutRemainingSeconds == 0) {
                isError = false
            }
        }
    }

    val isLockedOut = lockoutRemainingSeconds > 0

    BasicAlertDialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(28.dp))
                .border(2.dp, DeepBlue.copy(alpha = 0.3f), RoundedCornerShape(28.dp))
                .testTag("parental_gate_dialog"),
            color = CardWhite,
            shape = RoundedCornerShape(28.dp),
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(SkyBlueLight, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = DeepBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Text(
                        text = stringResource(R.string.gate_title),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = DeepBlue
                    )

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("parental_gate_close")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.parent_close),
                            tint = Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = subtitleOverride ?: if (pinMode) {
                        stringResource(R.string.gate_prompt_pin)
                    } else {
                        stringResource(R.string.gate_prompt_math)
                    },
                    fontSize = 13.sp,
                    color = TextDark,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SkyBlueLight.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                        .padding(vertical = 12.dp, horizontal = 12.dp)
                        .testTag("parental_gate_display"),
                    contentAlignment = Alignment.Center
                ) {
                    val displayText = if (pinMode) {
                        if (enteredAnswer.isEmpty()) "• • • •" else "•".repeat(enteredAnswer.length)
                    } else {
                        "${challenge.promptArabic} ${if (enteredAnswer.isEmpty()) "?" else enteredAnswer}"
                    }
                    Text(
                        text = displayText,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isError || isLockedOut) CheerfulRed else DeepBlue
                    )
                }

                if (isLockedOut) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.gate_locked_out, lockoutRemainingSeconds),
                        fontSize = 12.sp,
                        color = CheerfulRed,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("parental_gate_error")
                    )
                } else if (isError) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (pinMode) {
                            stringResource(R.string.gate_error_pin, remainingAttempts)
                        } else {
                            stringResource(R.string.gate_error_math)
                        },
                        fontSize = 12.sp,
                        color = CheerfulRed,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("parental_gate_error")
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("C", "0", "OK")
                )

                rows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        row.forEach { key ->
                            val keyEnabled = !isVerifying && !(key == "OK" && isLockedOut)
                            Box(
                                modifier = Modifier
                                    .padding(4.dp)
                                    .size(64.dp, 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        when {
                                            key == "OK" && isLockedOut -> Color(0xFF94A3B8)
                                            key == "OK" -> ButtonGreenBottom
                                            key == "C" -> CheerfulRed.copy(alpha = 0.85f)
                                            else -> SkyBlueLight
                                        }
                                    )
                                    .clickable(enabled = keyEnabled) {
                                        when (key) {
                                            "C" -> {
                                                enteredAnswer = ""
                                                if (!isLockedOut) isError = false
                                            }
                                            "OK" -> {
                                                if (pinMode) {
                                                    val attempt = enteredAnswer
                                                    isVerifying = true
                                                    scope.launch {
                                                        val detailedResult = if (onVerifyPinDetailed != null) {
                                                            onVerifyPinDetailed(attempt)
                                                        } else {
                                                            val ok = onVerifyPin?.invoke(attempt) == true
                                                            if (ok) PinVerificationResult.Success
                                                            else PinVerificationResult.Invalid(1, ParentSecurityRepository.MAX_ATTEMPTS_BEFORE_LOCKOUT - 1)
                                                        }
                                                        isVerifying = false
                                                        when (detailedResult) {
                                                            is PinVerificationResult.Success -> onSuccess()
                                                            is PinVerificationResult.Invalid -> {
                                                                remainingAttempts = detailedResult.attemptsRemainingBeforeLockout
                                                                isError = true
                                                                enteredAnswer = ""
                                                            }
                                                            is PinVerificationResult.LockedOut -> {
                                                                lockoutRemainingSeconds = detailedResult.remainingSeconds
                                                                isError = true
                                                                enteredAnswer = ""
                                                            }
                                                        }
                                                    }
                                                } else {
                                                    if (enteredAnswer.toIntOrNull() == challenge.expectedAnswer) {
                                                        onSuccess()
                                                    } else {
                                                        isError = true
                                                        enteredAnswer = ""
                                                        challenge = nextAdultMathChallenge()
                                                    }
                                                }
                                            }
                                            else -> {
                                                val maxLen = if (pinMode) 6 else 3
                                                if (enteredAnswer.length < maxLen) {
                                                    enteredAnswer += key
                                                    if (!isLockedOut) isError = false
                                                }
                                            }
                                        }
                                    }
                                    .testTag("keypad_$key"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = key,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (key == "OK" || key == "C") CardWhite else TextDark
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
