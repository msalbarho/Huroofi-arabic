package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.KidProfileEntity
import com.example.data.model.CharacterCompanion
import com.example.localization.ParentSupportedLanguage
import com.example.profile.AvatarColorTheme
import com.example.profile.ChildAgeGroup
import com.example.profile.PinVerificationResult
import com.example.ui.components.ButtonStyle3D
import com.example.ui.components.ChildProfileAvatar
import com.example.ui.components.CircularIconButton3D
import com.example.ui.components.Huroofi3DButton
import com.example.ui.components.HuroofiAnimatedBackground
import com.example.ui.components.HuroofiBackgroundVariant
import com.example.ui.components.MascotMood
import com.example.ui.components.ParentalGateDialog
import com.example.ui.theme.ButtonGoldTop
import com.example.ui.theme.ButtonPurpleBottom
import com.example.ui.theme.ButtonPurpleShadow
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.GoldenYellow
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark

private enum class PickerParentDestination {
    MANAGE_PROFILES,
    PARENTS_CORNER
}

@Composable
fun ProfileSelectionScreen(
    profiles: List<KidProfileEntity>,
    activeProfileId: String,
    onSelectProfile: (String) -> Unit,
    onOpenManageProfiles: () -> Unit,
    onOpenParentsCorner: () -> Unit,
    onNavigateBack: (() -> Unit)? = null,
    isParentPinEnabled: Boolean = false,
    onVerifyParentPin: (suspend (String) -> Boolean)? = null,
    onVerifyPinDetailed: (suspend (String) -> PinVerificationResult)? = null,
    parentLanguage: ParentSupportedLanguage? = null,
    modifier: Modifier = Modifier
) {
    var pendingParentDest by remember { mutableStateOf<PickerParentDestination?>(null) }

    if (pendingParentDest != null) {
        val dest = pendingParentDest
        ParentalGateDialog(
            onDismiss = { pendingParentDest = null },
            onSuccess = {
                pendingParentDest = null
                when (dest) {
                    PickerParentDestination.MANAGE_PROFILES -> onOpenManageProfiles()
                    PickerParentDestination.PARENTS_CORNER -> onOpenParentsCorner()
                    null -> Unit
                }
            },
            isPinEnabled = isParentPinEnabled,
            onVerifyPin = onVerifyParentPin,
            onVerifyPinDetailed = onVerifyPinDetailed,
            parentLanguage = parentLanguage
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("profile_selection_screen")
    ) {
        HuroofiAnimatedBackground(variant = HuroofiBackgroundVariant.MEADOW_ISLAND)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (onNavigateBack != null) {
                        CircularIconButton3D(
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            onClick = onNavigateBack,
                            size = 48.dp,
                            backgroundColor = ButtonPurpleBottom,
                            shadowColor = ButtonPurpleShadow,
                            contentDescription = "رُجُوعٌ",
                            testTag = "profile_picker_back"
                        )
                    } else {
                        Spacer(modifier = Modifier.size(48.dp))
                    }

                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = CardWhite,
                        modifier = Modifier
                            .shadow(6.dp, RoundedCornerShape(24.dp))
                            .border(2.dp, ButtonGoldTop, RoundedCornerShape(24.dp))
                    ) {
                        Text(
                            text = "مَنْ سَيَتَعَلَّمُ الْيَوْمَ؟",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepBlue,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                            textAlign = TextAlign.Center
                        )
                    }

                    CircularIconButton3D(
                        icon = Icons.Default.FamilyRestroom,
                        onClick = { pendingParentDest = PickerParentDestination.PARENTS_CORNER },
                        size = 48.dp,
                        backgroundColor = DeepBlue,
                        shadowColor = DeepPurple,
                        contentDescription = "لَوْحَةُ الْأَهْلِ",
                        testTag = "picker_parents_button"
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "اخْتَرْ بَطَلَكَ لِلدُّخُولِ إِلَى عَالَمِهِ التَّعْلِيمِيِّ الْخَاصِّ",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepBlue,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    profiles.forEach { profile ->
                        val isActive = profile.profileId == activeProfileId
                        val colorTheme = AvatarColorTheme.fromId(profile.avatarColorId)
                        val accentColor = Color(colorTheme.ringColorHex)
                        val companion = CharacterCompanion.values()
                            .firstOrNull { it.id == profile.companionId } ?: CharacterCompanion.BOY
                        val ageGroup = ChildAgeGroup.fromId(profile.ageGroupId)

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(8.dp, RoundedCornerShape(28.dp))
                                .clip(RoundedCornerShape(28.dp))
                                .clickable { onSelectProfile(profile.profileId) }
                                .testTag("profile_card_${profile.profileId}"),
                            shape = RoundedCornerShape(28.dp),
                            color = CardWhite,
                            border = BorderStroke(
                                width = if (isActive) 3.dp else 2.dp,
                                color = if (isActive) ButtonGoldTop else accentColor.copy(alpha = 0.45f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ChildProfileAvatar(
                                    profile = profile,
                                    mood = if (isActive) MascotMood.HAPPY else MascotMood.IDLE,
                                    size = 76.dp
                                )

                                Spacer(modifier = Modifier.width(14.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = profile.name,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = DeepBlue,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (isActive) {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = FreshGreen.copy(alpha = 0.16f)
                                            ) {
                                                Text(
                                                    text = "النَّشِطُ",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = FreshGreen,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        text = "${companion.arabicName} • ${ageGroup.arabicLabel}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = accentColor
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = SkyBlueLight.copy(alpha = 0.55f)
                                        ) {
                                            Text(
                                                text = "المُسْتَوَى ${profile.currentLevel}",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = DeepBlue,
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                            )
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = ButtonGoldTop.copy(alpha = 0.28f)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Star,
                                                    contentDescription = null,
                                                    tint = GoldenYellow,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = "${profile.stars}",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = TextDark
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(FreshGreen)
                                        .border(2.dp, CardWhite, CircleShape)
                                        .clickable { onSelectProfile(profile.profileId) }
                                        .testTag("enter_profile_${profile.profileId}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = "دُخُولٌ إِلَى مَلَفِّ ${profile.name}",
                                        tint = CardWhite,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Parent-gated Profile Management CTA
                Huroofi3DButton(
                    text = "إِدَارَةُ مَلَفَّاتِ الْأَطْفَالِ وَإِضَافَةُ طِفْلٍ",
                    icon = Icons.Default.ManageAccounts,
                    onClick = { pendingParentDest = PickerParentDestination.MANAGE_PROFILES },
                    style = ButtonStyle3D.PURPLE,
                    fontSize = 15,
                    height = 58.dp,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "picker_manage_profiles_button"
                )
            }
        }
    }
}
