package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.local.KidProfileEntity
import com.example.data.model.CharacterCompanion
import com.example.localization.ParentStringResources
import com.example.profile.AvatarAccessoryStyle
import com.example.profile.AvatarColorTheme
import com.example.profile.AvatarOutfitStyle
import com.example.profile.ChildAgeGroup
import com.example.profile.ChildProfileDraft
import com.example.profile.ChildStartingLevel
import com.example.ui.components.ButtonStyle3D
import com.example.ui.components.ChildProfileAvatar
import com.example.ui.components.CircularIconButton3D
import com.example.ui.components.Huroofi3DButton
import com.example.ui.components.HuroofiAnimatedBackground
import com.example.ui.components.HuroofiBackgroundVariant
import com.example.ui.components.HuroofiMascot
import com.example.ui.components.MascotMood
import com.example.ui.theme.ButtonGoldTop
import com.example.ui.theme.ButtonPurpleBottom
import com.example.ui.theme.ButtonPurpleShadow
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CheerfulRed
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.MintLight
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark

@Composable
fun ProfileManagementScreen(
    profiles: List<KidProfileEntity>,
    activeProfileId: String,
    onCreateProfile: (ChildProfileDraft) -> Unit,
    onUpdateProfile: (profileId: String, ChildProfileDraft) -> Unit,
    onDeleteProfile: (profileId: String) -> Unit,
    onSwitchToProfile: (profileId: String) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var editingTarget by remember { mutableStateOf<KidProfileEntity?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var deleteCandidate by remember { mutableStateOf<KidProfileEntity?>(null) }

    if (showCreateDialog || editingTarget != null) {
        ChildProfileEditorDialog(
            existingProfile = editingTarget,
            onDismiss = {
                showCreateDialog = false
                editingTarget = null
            },
            onSave = { draft ->
                val target = editingTarget
                if (target == null) {
                    onCreateProfile(draft)
                } else {
                    onUpdateProfile(target.profileId, draft)
                }
                showCreateDialog = false
                editingTarget = null
            }
        )
    }

    val pendingDelete = deleteCandidate
    if (pendingDelete != null) {
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            title = {
                Text(
                    text = stringResource(R.string.parent_profile_delete_title),
                    fontWeight = FontWeight.ExtraBold,
                    color = CheerfulRed
                )
            },
            text = {
                Text(
                    text = if (profiles.size <= 1) {
                        stringResource(R.string.parent_profile_delete_last_msg, pendingDelete.name)
                    } else {
                        stringResource(R.string.parent_profile_delete_multi_msg, pendingDelete.name)
                    },
                    color = TextDark,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteProfile(pendingDelete.profileId)
                        deleteCandidate = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CheerfulRed),
                    modifier = Modifier.testTag("confirm_delete_profile_${pendingDelete.profileId}")
                ) {
                    Text(
                        text = stringResource(R.string.parent_profile_delete_confirm_btn),
                        fontWeight = FontWeight.Bold,
                        color = CardWhite
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { deleteCandidate = null },
                    modifier = Modifier.testTag("cancel_delete_profile")
                ) {
                    Text(stringResource(R.string.parent_cancel), fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("profile_management_screen")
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
                    .widthIn(max = 680.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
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
                        testTag = "manage_profiles_back"
                    )

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = CardWhite,
                        shadowElevation = 3.dp,
                        border = BorderStroke(1.dp, SkyBlueLight)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = DeepBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.parent_profile_mgmt_title),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepBlue
                            )
                        }
                    }

                    CircularIconButton3D(
                        icon = Icons.Default.PersonAdd,
                        onClick = { showCreateDialog = true },
                        size = 48.dp,
                        backgroundColor = FreshGreen,
                        shadowColor = Color(0xFF15803D),
                        contentDescription = stringResource(R.string.parent_profile_add_cd),
                        testTag = "top_add_child_button"
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MintLight.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, FreshGreen.copy(alpha = 0.3f))
                ) {
                    Text(
                        text = stringResource(R.string.parent_profile_privacy_banner),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DeepBlue,
                        modifier = Modifier.padding(12.dp),
                        lineHeight = 18.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Huroofi3DButton(
                    text = stringResource(R.string.parent_profile_add_btn),
                    icon = Icons.Default.Add,
                    onClick = { showCreateDialog = true },
                    style = ButtonStyle3D.GREEN,
                    fontSize = 15,
                    height = 56.dp,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "add_child_profile_button"
                )

                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    profiles.forEach { profile ->
                        val isActive = profile.profileId == activeProfileId
                        val ageGroup = ChildAgeGroup.fromId(profile.ageGroupId)
                        val companion = CharacterCompanion.values()
                            .firstOrNull { it.id == profile.companionId } ?: CharacterCompanion.BOY
                        val colorTheme = AvatarColorTheme.fromId(profile.avatarColorId)

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("manage_profile_card_${profile.profileId}"),
                            shape = RoundedCornerShape(24.dp),
                            color = CardWhite,
                            shadowElevation = 4.dp,
                            border = BorderStroke(
                                width = if (isActive) 2.5.dp else 1.dp,
                                color = if (isActive) FreshGreen else Color(colorTheme.ringColorHex).copy(alpha = 0.4f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    ChildProfileAvatar(
                                        profile = profile,
                                        mood = MascotMood.IDLE,
                                        size = 62.dp
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = profile.name,
                                                fontSize = 17.sp,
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
                                                        text = stringResource(R.string.parent_profile_active_badge),
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = FreshGreen,
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = stringResource(
                                                R.string.parent_profile_meta_format,
                                                stringResource(ParentStringResources.ageGroupRes(ageGroup)),
                                                stringResource(ParentStringResources.companionNameRes(companion)),
                                                profile.currentLevel,
                                                profile.stars
                                            ),
                                            fontSize = 12.sp,
                                            color = TextDark,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { onSwitchToProfile(profile.profileId) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isActive) DeepBlue else FreshGreen
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("switch_to_profile_${profile.profileId}")
                                    ) {
                                        Icon(
                                            imageVector = if (isActive) Icons.Default.PlayArrow else Icons.Default.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = stringResource(
                                                if (isActive) R.string.parent_profile_enter_btn else R.string.parent_profile_switch_btn
                                            ),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = { editingTarget = profile },
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("edit_profile_${profile.profileId}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = stringResource(R.string.parent_profile_edit_cd, profile.name),
                                            tint = DeepPurple,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = stringResource(R.string.parent_edit),
                                            fontSize = 12.sp,
                                            color = DeepPurple,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = { deleteCandidate = profile },
                                        border = BorderStroke(1.dp, CheerfulRed.copy(alpha = 0.5f)),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("delete_profile_${profile.profileId}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = stringResource(R.string.parent_profile_delete_cd, profile.name),
                                            tint = CheerfulRed,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun ChildProfileEditorDialog(
    existingProfile: KidProfileEntity?,
    onDismiss: () -> Unit,
    onSave: (ChildProfileDraft) -> Unit
) {
    var nickname by remember(existingProfile) {
        mutableStateOf(existingProfile?.name ?: "")
    }
    var ageGroup by remember(existingProfile) {
        mutableStateOf(ChildAgeGroup.fromId(existingProfile?.ageGroupId))
    }
    var companion by remember(existingProfile) {
        mutableStateOf(
            CharacterCompanion.values().firstOrNull { it.id == existingProfile?.companionId }
                ?: CharacterCompanion.BOY
        )
    }
    var avatarColor by remember(existingProfile) {
        mutableStateOf(AvatarColorTheme.fromId(existingProfile?.avatarColorId))
    }
    var outfitStyle by remember(existingProfile) {
        mutableStateOf(AvatarOutfitStyle.fromId(existingProfile?.outfitStyleId))
    }
    var accessoryStyle by remember(existingProfile) {
        mutableStateOf(AvatarAccessoryStyle.fromId(existingProfile?.avatarAccessoryId))
    }
    var startingLevel by remember(existingProfile) {
        mutableStateOf(ChildStartingLevel.fromId(existingProfile?.startingLevelId))
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("profile_editor_dialog"),
            shape = RoundedCornerShape(28.dp),
            color = CardWhite,
            shadowElevation = 10.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(
                        if (existingProfile == null) R.string.parent_profile_editor_create_title else R.string.parent_profile_editor_edit_title
                    ),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepBlue
                )

                Spacer(modifier = Modifier.height(10.dp))

                HuroofiMascot(
                    companion = companion,
                    mood = MascotMood.HAPPY,
                    size = 78.dp,
                    avatarColorTheme = avatarColor,
                    avatarOutfitStyle = outfitStyle,
                    avatarAccessoryStyle = accessoryStyle
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = nickname,
                    onValueChange = { if (it.length <= 20) nickname = it },
                    label = { Text(stringResource(R.string.parent_profile_nickname_label)) },
                    placeholder = { Text(stringResource(R.string.parent_profile_nickname_hint)) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DeepPurple,
                        unfocusedBorderColor = SkyBlueLight
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_name_input")
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = stringResource(R.string.parent_profile_nickname_privacy),
                    fontSize = 10.sp,
                    color = TextDark.copy(alpha = 0.75f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                EditorSectionTitle(stringResource(R.string.parent_profile_section_age))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ChildAgeGroup.values().forEach { ag ->
                        val selected = ag == ageGroup
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { ageGroup = ag }
                                .testTag("age_group_${ag.id}"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) DeepBlue else SkyBlueLight.copy(alpha = 0.4f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = stringResource(ParentStringResources.ageGroupRes(ag)),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) CardWhite else TextDark
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                EditorSectionTitle(stringResource(R.string.parent_profile_section_companion))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CharacterCompanion.values().forEach { comp ->
                        val selected = comp == companion
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { companion = comp }
                                .testTag("editor_companion_${comp.name.lowercase()}"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) Color(comp.themeColor) else SkyBlueLight.copy(alpha = 0.35f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = stringResource(ParentStringResources.companionNameRes(comp)),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (selected) CardWhite else TextDark
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                EditorSectionTitle(stringResource(R.string.parent_profile_section_color))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    AvatarColorTheme.values().forEach { theme ->
                        val selected = theme == avatarColor
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(theme.primaryColorHex))
                                .border(
                                    width = if (selected) 3.5.dp else 1.5.dp,
                                    color = if (selected) DeepBlue else CardWhite,
                                    shape = CircleShape
                                )
                                .clickable { avatarColor = theme }
                                .testTag("avatar_color_${theme.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = stringResource(ParentStringResources.avatarColorRes(theme)),
                                    tint = CardWhite,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                EditorSectionTitle(stringResource(R.string.parent_profile_section_outfit))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AvatarOutfitStyle.values().forEach { outfit ->
                        val selected = outfit == outfitStyle
                        Surface(
                            modifier = Modifier
                                .height(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { outfitStyle = outfit }
                                .testTag("avatar_outfit_${outfit.id}"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) DeepPurple else SkyBlueLight.copy(alpha = 0.35f)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(ParentStringResources.outfitStyleRes(outfit)),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) CardWhite else TextDark
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AvatarAccessoryStyle.values().forEach { acc ->
                        val selected = acc == accessoryStyle
                        Surface(
                            modifier = Modifier
                                .height(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { accessoryStyle = acc }
                                .testTag("avatar_accessory_${acc.id}"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) ButtonGoldTop else SkyBlueLight.copy(alpha = 0.35f)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(ParentStringResources.accessoryStyleRes(acc)),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                            }
                        }
                    }
                }

                if (existingProfile == null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    EditorSectionTitle(stringResource(R.string.parent_profile_section_start_level))
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ChildStartingLevel.values().forEach { level ->
                            val selected = level == startingLevel
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { startingLevel = level }
                                    .testTag("starting_level_${level.id}"),
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) MintLight else SkyBlueLight.copy(alpha = 0.3f),
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) FreshGreen else Color.Transparent
                                )
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = stringResource(ParentStringResources.startingLevelTitleRes(level)),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = DeepBlue
                                    )
                                    Text(
                                        text = stringResource(ParentStringResources.startingLevelSubtitleRes(level)),
                                        fontSize = 10.sp,
                                        color = TextDark
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("cancel_child_profile_button")
                    ) {
                        Text(stringResource(R.string.parent_cancel), fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            onSave(
                                ChildProfileDraft(
                                    nickname = nickname,
                                    ageGroup = ageGroup,
                                    companion = companion,
                                    avatarColor = avatarColor,
                                    outfitStyle = outfitStyle,
                                    accessoryStyle = accessoryStyle,
                                    startingLevel = startingLevel
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = FreshGreen),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp)
                            .testTag("save_child_profile_button")
                    ) {
                        Text(
                            text = stringResource(
                                if (existingProfile == null) R.string.parent_profile_create_btn else R.string.parent_profile_save_btn
                            ),
                            fontWeight = FontWeight.ExtraBold,
                            color = CardWhite
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorSectionTitle(title: String) {
    Text(
        text = title,
        fontSize = 12.sp,
        fontWeight = FontWeight.ExtraBold,
        color = DeepBlue,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp)
    )
}
