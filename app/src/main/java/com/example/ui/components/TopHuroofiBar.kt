package com.example.ui.components

import android.os.SystemClock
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CharacterCompanion
import com.example.profile.AvatarAccessoryStyle
import com.example.profile.AvatarColorTheme
import com.example.profile.AvatarOutfitStyle
import com.example.ui.theme.ButtonPurpleBottom
import com.example.ui.theme.ButtonPurpleShadow
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark

@Composable
fun TopHuroofiBar(
    kidName: String,
    stars: Int,
    companion: CharacterCompanion,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onOpenParents: () -> Unit,
    onNavigateHome: (() -> Unit)? = null,
    onBack: (() -> Unit)? = null,
    overallProgress: Float? = null,
    avatarColorId: String? = null,
    outfitStyleId: String? = null,
    avatarAccessoryId: String? = null,
    adventureChrome: Boolean = false,
    onMascotClick: (() -> Unit)? = null,
    includeStatusPadding: Boolean = true,
    /** G12: when set, the child's avatar + name act as the profile switcher. */
    onIdentityClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var lastSoundClick by remember { mutableLongStateOf(-10_000L) }
    var lastParentsClick by remember { mutableLongStateOf(-10_000L) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(if (includeStatusPadding) Modifier.statusBarsPadding() else Modifier)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .shadow(if (adventureChrome) 2.dp else 6.dp, RoundedCornerShape(if (adventureChrome) 22.dp else 28.dp))
            .border(
                if (adventureChrome) 1.dp else 2.dp,
                CardWhite.copy(alpha = if (adventureChrome) 0.75f else 1f),
                RoundedCornerShape(if (adventureChrome) 22.dp else 28.dp)
            ),
        shape = RoundedCornerShape(if (adventureChrome) 22.dp else 28.dp),
        color = CardWhite.copy(alpha = if (adventureChrome) 0.9f else 0.96f),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left: Companion Mascot Avatar & Name or Back/Home Button
                Row(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onBack != null) {
                        CircularIconButton3D(
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            onClick = onBack,
                            size = 48.dp,
                            backgroundColor = ButtonPurpleBottom,
                            shadowColor = ButtonPurpleShadow,
                            contentDescription = "رُجُوعٌ",
                            testTag = "top_bar_back_button"
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }

                    if (onNavigateHome != null && onBack == null) {
                        CircularIconButton3D(
                            icon = Icons.Default.Home,
                            onClick = onNavigateHome,
                            size = 48.dp,
                            backgroundColor = ButtonPurpleBottom,
                            shadowColor = ButtonPurpleShadow,
                            contentDescription = "الرَّئِيسِيَّةُ",
                            testTag = "top_bar_home_button"
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }

                    Row(
                        modifier = if (onIdentityClick != null) {
                            Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .clickable(role = Role.Button) { onIdentityClick() }
                                .testTag("home_profile_switcher")
                                .semantics { contentDescription = "تَبْدِيلُ الطِّفْلِ: $kidName" }
                        } else Modifier,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                    HuroofiMascot(
                        companion = companion,
                        mood = MascotMood.IDLE,
                        size = 46.dp,
                        avatarColorTheme = avatarColorId?.let { AvatarColorTheme.fromId(it) },
                        avatarOutfitStyle = outfitStyleId?.let { AvatarOutfitStyle.fromId(it) },
                        avatarAccessoryStyle = avatarAccessoryId?.let { AvatarAccessoryStyle.fromId(it) },
                        onClick = onIdentityClick ?: onMascotClick
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Column {
                        Text(
                            text = kidName,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = TextDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = companion.arabicName,
                            fontSize = 11.sp,
                            color = Color(companion.themeColor),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                    if (onIdentityClick != null) {
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = null,
                            tint = DeepBlue,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Right: Stars & Action Controls (strict >= 48dp touch targets)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HuroofiStarCounter(stars = stars)

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (soundEnabled) SkyBlue else Color(0xFF94A3B8))
                            .border(2.dp, CardWhite, CircleShape)
                            .clickable(role = Role.Button) {
                                val now = SystemClock.elapsedRealtime()
                                if (now - lastSoundClick >= 220L) {
                                    lastSoundClick = now
                                    onToggleSound()
                                }
                            }
                            .testTag("toggle_sound_button")
                            .semantics {
                                contentDescription = if (soundEnabled) "كَتْمُ الصَّوْتِ" else "تَشْغِيلُ الصَّوْتِ"
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (soundEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                            contentDescription = null,
                            tint = CardWhite,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(listOf(DeepBlue, ButtonPurpleBottom))
                            )
                            .border(2.dp, CardWhite, CircleShape)
                            .clickable(role = Role.Button) {
                                val now = SystemClock.elapsedRealtime()
                                if (now - lastParentsClick >= 250L) {
                                    lastParentsClick = now
                                    onOpenParents()
                                }
                            }
                            .testTag("open_parents_corner")
                            .semantics {
                                contentDescription = "زَاوِيَةُ الْأَهْلِ"
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.FamilyRestroom,
                            contentDescription = null,
                            tint = CardWhite,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            if (overallProgress != null) {
                Spacer(modifier = Modifier.height(6.dp))
                HuroofiProgressBar(
                    progress = overallProgress,
                    fillColor = FreshGreen,
                    trackColor = SkyBlueLight.copy(alpha = 0.45f),
                    height = 8.dp
                )
            }
        }
    }
}
