package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CharacterCompanion
import com.example.profile.AvatarColorTheme
import com.example.profile.ChildAgeGroup
import com.example.profile.ChildStartingLevel
import com.example.ui.components.ButtonStyle3D
import com.example.ui.components.Huroofi3DButton
import com.example.ui.components.HuroofiAdventureCard
import com.example.ui.components.HuroofiAnimatedBackground
import com.example.ui.components.HuroofiBackgroundVariant
import com.example.ui.components.HuroofiMascot
import com.example.ui.components.HuroofiSpeechBubble
import com.example.audio.AudioCatalog
import com.example.ui.components.MascotMood
import com.example.ui.theme.ButtonGoldTop
import com.example.ui.theme.ButtonPurpleBottom
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.MintLight
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark

@Composable
fun OnboardingScreen(
    onStart: (name: String, companion: CharacterCompanion) -> Unit,
    onSpeak: (String) -> Unit,
    onStartExtended: ((name: String, companion: CharacterCompanion, ageGroup: ChildAgeGroup, avatarColor: AvatarColorTheme, startingLevel: ChildStartingLevel) -> Unit)? = null,
    modifier: Modifier = Modifier,
    onPlayClip: (String, String?) -> Unit = { _, fallback -> if (fallback != null) onSpeak(fallback) }
) {
    var selectedCompanion by remember { mutableStateOf(CharacterCompanion.BOY) }
    var kidName by remember { mutableStateOf("") }
    var isBeginner by remember { mutableStateOf(true) }
    var selectedAgeGroup by remember { mutableStateOf(ChildAgeGroup.AGE_5_6) }
    var selectedColorTheme by remember { mutableStateOf(AvatarColorTheme.SKY_BLUE) }

    Box(modifier = modifier.fillMaxSize()) {
        HuroofiAnimatedBackground(variant = HuroofiBackgroundVariant.DEFAULT_SKY)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(6.dp))

                // Title Banner
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = CardWhite,
                    modifier = Modifier
                        .shadow(6.dp, RoundedCornerShape(24.dp))
                        .border(2.dp, ButtonGoldTop, RoundedCornerShape(24.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = ButtonGoldTop,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "اخْتَرْ صَدِيقَكَ الْمُغَامِرَ!",
                            fontSize = 21.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepBlue,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Three Interactive Companion Platforms
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CharacterCompanion.values().forEach { companion ->
                        val isSelected = selectedCompanion == companion
                        val themeClr = Color(companion.themeColor)
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(24.dp))
                                .border(
                                    width = if (isSelected) 3.5.dp else 1.5.dp,
                                    color = if (isSelected) ButtonGoldTop else CardWhite,
                                    shape = RoundedCornerShape(24.dp)
                                )
                                .clickable {
                                    selectedCompanion = companion
                                    onPlayClip(AudioCatalog.companionGreetingClipId(companion.id), companion.greeting)
                                }
                                .testTag("companion_${companion.name.lowercase()}"),
                            shape = RoundedCornerShape(24.dp),
                            color = if (isSelected) CardWhite else CardWhite.copy(alpha = 0.88f),
                            shadowElevation = if (isSelected) 8.dp else 3.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 14.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                HuroofiMascot(
                                    companion = companion,
                                    mood = if (isSelected) MascotMood.WAVE else MascotMood.IDLE,
                                    size = 76.dp
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = companion.arabicName,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextDark
                                )

                                Text(
                                    text = companion.roleTitle,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = themeClr,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "مُخْتَارٌ",
                                        tint = FreshGreen,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else {
                                    Spacer(modifier = Modifier.height(20.dp))
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Interactive Speech Bubble with Audio Replay
                HuroofiSpeechBubble(
                    message = selectedCompanion.greeting,
                    accentColor = Color(selectedCompanion.themeColor),
                    onReplayAudio = { onSpeak(selectedCompanion.greeting) }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Optional Kid Nickname Input
                HuroofiAdventureCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentColor = SkyBlue
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "مَا هُوَ اسْمُكَ يَا بَطَلُ؟ (اخْتِيَارِيٌّ)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepBlue
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = kidName,
                            onValueChange = { kidName = it },
                            placeholder = { Text("اكْتُبِ اسْمَكَ هُنَا") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_kid_name"),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SkyBlue,
                                unfocusedBorderColor = SkyBlueLight
                            ),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "عُمْرُ الْبَطَلِ:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepBlue
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ChildAgeGroup.values().forEach { ag ->
                                val selected = ag == selectedAgeGroup
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { selectedAgeGroup = ag }
                                        .testTag("onboarding_age_${ag.id}"),
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) DeepBlue else SkyBlueLight.copy(alpha = 0.35f)
                                ) {
                                    Text(
                                        text = ag.arabicLabel,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) CardWhite else TextDark,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Arabic Readiness Selector (Visual Cards)
                HuroofiAdventureCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentColor = FreshGreen
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "مُسْتَوَاكَ فِي اللُّغَةِ الْعَرَبِيَّةِ:",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepBlue
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isBeginner) MintLight else SkyBlueLight.copy(alpha = 0.25f))
                                    .border(
                                        width = if (isBeginner) 2.5.dp else 1.dp,
                                        color = if (isBeginner) FreshGreen else SkyBlueLight,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clickable { isBeginner = true }
                                    .padding(horizontal = 10.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Eco,
                                    contentDescription = null,
                                    tint = if (isBeginner) FreshGreen else TextDark,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "مُبْتَدِئٌ تَمَامًا",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isBeginner) FreshGreen else TextDark
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (!isBeginner) ButtonPurpleBottom.copy(alpha = 0.14f) else SkyBlueLight.copy(alpha = 0.25f))
                                    .border(
                                        width = if (!isBeginner) 2.5.dp else 1.dp,
                                        color = if (!isBeginner) ButtonPurpleBottom else SkyBlueLight,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clickable { isBeginner = false }
                                    .padding(horizontal = 10.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RocketLaunch,
                                    contentDescription = null,
                                    tint = if (!isBeginner) ButtonPurpleBottom else TextDark,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "أَعْرِفُ حُرُوفًا",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (!isBeginner) ButtonPurpleBottom else TextDark
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Big Green 3D Start Button
                Huroofi3DButton(
                    text = "هَيَّا نَبْدَأُ الْمُغَامَرَةَ!",
                    icon = Icons.Default.PlayArrow,
                    onClick = {
                        val trimmed = kidName.trim()
                        val level = if (isBeginner) ChildStartingLevel.BEGINNER else ChildStartingLevel.LETTERS_BASIC
                        if (onStartExtended != null) {
                            onStartExtended(trimmed, selectedCompanion, selectedAgeGroup, selectedColorTheme, level)
                        } else {
                            onStart(trimmed, selectedCompanion)
                        }
                    },
                    style = ButtonStyle3D.GREEN,
                    fontSize = 19,
                    height = 62.dp,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "onboarding_start_button"
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
