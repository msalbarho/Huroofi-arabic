package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.local.KidProfileEntity
import com.example.profile.AvatarColorTheme
import com.example.ui.theme.ButtonGoldTop
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.GoldenYellow

/**
 * G12: lightweight child-profile picker opened from the home header (avatar + name).
 * Same access policy as the full ProfilePicker screen: choosing a child is open,
 * profile management stays behind the parental gate (handled by the caller).
 */
@Composable
fun HuroofiProfileSwitcherDialog(
    profiles: List<KidProfileEntity>,
    activeProfileId: String?,
    onSelectProfile: (String) -> Unit,
    onDismiss: () -> Unit,
    onManageProfiles: (() -> Unit)? = null
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .testTag("profile_switcher_dialog"),
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFFFFF8EB),
            border = BorderStroke(2.dp, ButtonGoldTop),
            shadowElevation = 8.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "مَنْ سَيَتَعَلَّمُ الْآنَ؟",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepBlue,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(role = Role.Button) { onDismiss() }
                            .testTag("profile_switcher_close")
                            .semantics { contentDescription = "إِغْلَاقٌ" },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = DeepBlue)
                    }
                }
                Spacer(Modifier.size(8.dp))
                Column(
                    modifier = Modifier
                        .heightIn(max = 380.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    profiles.forEach { profile ->
                        val isActive = profile.profileId == activeProfileId
                        val ring = Color(AvatarColorTheme.fromId(profile.avatarColorId).ringColorHex)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .clickable(role = Role.Button) { onSelectProfile(profile.profileId) }
                                .testTag("profile_switch_${profile.profileId}")
                                .semantics { contentDescription = "دُخُولٌ إِلَى مَلَفِّ ${profile.name}" },
                            shape = RoundedCornerShape(22.dp),
                            color = CardWhite,
                            border = BorderStroke(if (isActive) 3.dp else 1.5.dp, if (isActive) ButtonGoldTop else ring.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ChildProfileAvatar(profile = profile, size = 56.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = profile.name,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = DeepBlue,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Star, contentDescription = null, tint = GoldenYellow, modifier = Modifier.size(16.dp))
                                        Text(text = " ${profile.stars}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DeepBlue)
                                    }
                                }
                                if (isActive) {
                                    Text(
                                        text = "النَّشِطُ",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = FreshGreen,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(FreshGreen.copy(alpha = 0.14f))
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                if (onManageProfiles != null) {
                    Spacer(Modifier.size(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(role = Role.Button) { onManageProfiles() }
                            .padding(vertical = 10.dp)
                            .testTag("profile_switcher_manage"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = DeepBlue, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "إِدَارَةُ الْمَلَفَّاتِ (لِلْأَهْلِ)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepBlue,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
