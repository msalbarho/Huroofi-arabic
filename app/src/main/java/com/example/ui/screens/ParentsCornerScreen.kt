package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SwitchAccount
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.analytics.DashboardTimeRange
import com.example.analytics.ParentRecommendation
import com.example.analytics.ParentsAnalyticsRepository
import com.example.analytics.ParentsDashboardSnapshot
import com.example.audio.AudioCatalog
import com.example.audio.AudioSettingsState
import com.example.audio.TtsArabicStatus
import com.example.data.local.KidProfileEntity
import com.example.data.local.LetterProgressEntity
import com.example.engine.ParentAnalytics
import com.example.game.GameCustomizationState
import com.example.localization.ParentSupportedLanguage
import com.example.localization.ProvideParentLocalization
import com.example.profile.ParentPinCrypto
import com.example.profile.ScreenTimeSettingsState
import com.example.reading.ReadingCastleProgressState
import com.example.story.StoryProgressState
import com.example.ui.components.HuroofiAnimatedBackground
import com.example.ui.components.HuroofiBackgroundVariant
import com.example.ui.screens.parents.ChildProfileSelectorBar
import com.example.ui.screens.parents.ParentDashboardHeader
import com.example.ui.screens.parents.ParentDashboardSection
import com.example.ui.screens.parents.ParentSectionCard
import com.example.ui.screens.parents.ParentsActivityAndRecommendationsSection
import com.example.ui.screens.parents.ParentsLettersAndHandwritingSection
import com.example.ui.screens.parents.ParentsOverviewSection
import com.example.ui.screens.parents.ParentsReadingSection
import com.example.ui.screens.parents.ParentsScreenTimeAndAudioSection
import com.example.ui.screens.parents.ParentsSkillsSection
import com.example.ui.screens.parents.ParentsStoriesAndGamesSection
import com.example.ui.screens.parents.SectionJumpTabsRow
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CheerfulRed
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.TextDark
import kotlinx.coroutines.launch

@Composable
fun ParentsCornerScreen(
    profile: KidProfileEntity?,
    lettersProgress: List<LetterProgressEntity>,
    analytics: ParentAnalytics,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onNavigateBack: () -> Unit,
    audioSettings: AudioSettingsState = AudioSettingsState(),
    onToggleInstructional: (Boolean) -> Unit = {},
    onToggleCharacter: (Boolean) -> Unit = {},
    onToggleSfx: (Boolean) -> Unit = {},
    onToggleMusic: (Boolean) -> Unit = {},
    onToggleMicApproved: (Boolean) -> Unit = {},
    onToggleReduceMotion: (Boolean) -> Unit = {},
    missingClipsCount: Int = 0,
    allProfilesCount: Int = 1,
    onOpenManageProfiles: () -> Unit = {},
    onOpenProfilePicker: () -> Unit = {},
    isParentPinEnabled: Boolean = false,
    onSetParentPin: (String) -> Unit = {},
    onClearParentPin: () -> Unit = {},
    dashboardSnapshot: ParentsDashboardSnapshot? = null,
    allProfiles: List<KidProfileEntity> = listOfNotNull(profile),
    inspectedProfileId: String = profile?.profileId ?: KidProfileEntity.DEFAULT_PROFILE_ID,
    activePlayProfileId: String = inspectedProfileId,
    onSelectInspectedProfile: (String) -> Unit = {},
    selectedRange: DashboardTimeRange = DashboardTimeRange.LAST_7_DAYS,
    onSelectRange: (DashboardTimeRange) -> Unit = {},
    onLaunchRecommendation: (ParentRecommendation) -> Unit = {},
    onSetScreenTimeEnabled: (Boolean) -> Unit = {},
    onSetSuggestedSessionMinutes: (Int) -> Unit = {},
    onSetDailyLimitMinutes: (Int) -> Unit = {},
    onSetBreakReminderEnabled: (Boolean) -> Unit = {},
    onExtendTodayTime: () -> Unit = {},
    parentLanguage: ParentSupportedLanguage = ParentSupportedLanguage.ARABIC,
    onOpenLanguagePicker: () -> Unit = {},
    parentTextScale: Float = 1.0f,
    onSetParentTextScale: (Float) -> Unit = {},
    onSetChannelVolumes: (Float?, Float?, Float?, Float?) -> Unit = { _, _, _, _ -> },
    onToggleGentleSoundMode: (Boolean) -> Unit = {},
    onToggleReduceVisualEffects: (Boolean) -> Unit = {},
    onOpenDataManagement: () -> Unit = {},
    onOpenPdfReportExport: () -> Unit = {},
    onOpenPrivacyCenter: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val resolvedSnapshot = remember(dashboardSnapshot, profile, lettersProgress, selectedRange, inspectedProfileId) {
        dashboardSnapshot ?: ParentsAnalyticsRepository.buildSnapshot(
            context = null,
            profileId = inspectedProfileId,
            profile = profile,
            lettersProgress = lettersProgress,
            skillProgress = emptyList(),
            attempts = emptyList(),
            handwritingAttempts = emptyList(),
            gameRecords = emptyList(),
            sessions = emptyList(),
            readingState = ReadingCastleProgressState(),
            storyState = StoryProgressState(),
            gameCustomization = GameCustomizationState(),
            screenTimeSettings = ScreenTimeSettingsState(),
            ttsArabicStatus = TtsArabicStatus.UNINITIALIZED,
            timeRange = selectedRange
        )
    }

    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    var activeSection by remember { mutableStateOf(ParentDashboardSection.OVERVIEW) }
    val sectionOffsets = remember { mutableStateMapOf<ParentDashboardSection, Int>() }

    var showPinDialog by remember { mutableStateOf(false) }
    var pinDraft by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }

    ProvideParentLocalization(language = parentLanguage, parentTextScale = parentTextScale) {
        if (showPinDialog) {
            AlertDialog(
                onDismissRequest = {
                    showPinDialog = false
                    pinDraft = ""
                    pinError = false
                },
                title = {
                    Text(
                        text = stringResource(
                            if (isParentPinEnabled) R.string.parent_pin_dialog_change
                            else R.string.parent_pin_dialog_create
                        ),
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepBlue
                    )
                },
                text = {
                    Column(modifier = Modifier.testTag("pin_setup_dialog")) {
                        Text(
                            text = stringResource(R.string.parent_pin_dialog_prompt),
                            fontSize = 12.sp,
                            color = TextDark
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = pinDraft,
                            onValueChange = { input ->
                                if (input.length <= 6 && input.all { it in '0'..'9' }) {
                                    pinDraft = input
                                    pinError = false
                                }
                            },
                            singleLine = true,
                            label = { Text(stringResource(R.string.parent_pin_dialog_label)) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("pin_setup_input")
                        )
                        if (pinError) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.parent_pin_dialog_error),
                                color = CheerfulRed,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (ParentPinCrypto.isValidPinFormat(pinDraft)) {
                                onSetParentPin(pinDraft)
                                showPinDialog = false
                                pinDraft = ""
                                pinError = false
                            } else {
                                pinError = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = FreshGreen),
                        modifier = Modifier.testTag("pin_setup_confirm_button")
                    ) {
                        Text(
                            text = stringResource(R.string.parent_pin_save),
                            color = CardWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showPinDialog = false
                            pinDraft = ""
                            pinError = false
                        }
                    ) {
                        Text(stringResource(R.string.parent_cancel))
                    }
                }
            )
        }

        Box(
            modifier = modifier
                .fillMaxSize()
                .testTag("parents_corner_screen")
        ) {
            HuroofiAnimatedBackground(variant = HuroofiBackgroundVariant.PARENT_CALM)

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWide = maxWidth >= 780.dp
                val containerMaxWidth = if (isWide) 860.dp else 640.dp

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp)
                        .verticalScroll(scrollState),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = containerMaxWidth)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ParentDashboardHeader(
                            parentLanguage = parentLanguage,
                            onNavigateBack = onNavigateBack,
                            onOpenLanguagePicker = onOpenLanguagePicker
                        )

                        ChildProfileSelectorBar(
                            profiles = allProfiles,
                            inspectedProfileId = inspectedProfileId,
                            activePlayProfileId = activePlayProfileId,
                            onSelectInspectedProfile = onSelectInspectedProfile
                        )

                        SectionJumpTabsRow(
                            activeSection = activeSection,
                            onJumpToSection = { targetSection ->
                                activeSection = targetSection
                                val targetY = sectionOffsets[targetSection]
                                if (targetY != null) {
                                    scope.launch {
                                        scrollState.animateScrollTo(targetY.coerceAtLeast(0))
                                    }
                                }
                            }
                        )

                        // Section 1: Overview Summary
                        ParentsOverviewSection(
                            profile = resolvedSnapshot.profile ?: profile,
                            overview = resolvedSnapshot.overview,
                            parentLanguage = parentLanguage,
                            modifier = Modifier.onGloballyPositioned {
                                sectionOffsets[ParentDashboardSection.OVERVIEW] = it.positionInParent().y.toInt()
                            }
                        )

                        // Section 2 & 3 (side-by-side on wide tablets, stacked on phones)
                        if (isWide) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                ParentsSkillsSection(
                                    skills = resolvedSnapshot.skills,
                                    modifier = Modifier
                                        .weight(1f)
                                        .onGloballyPositioned {
                                            sectionOffsets[ParentDashboardSection.SKILLS] = it.positionInParent().y.toInt()
                                        }
                                )
                                ParentsLettersAndHandwritingSection(
                                    letters = resolvedSnapshot.letters,
                                    handwriting = resolvedSnapshot.handwriting,
                                    modifier = Modifier
                                        .weight(1f)
                                        .onGloballyPositioned {
                                            sectionOffsets[ParentDashboardSection.LETTERS] = it.positionInParent().y.toInt()
                                        }
                                )
                            }
                        } else {
                            ParentsSkillsSection(
                                skills = resolvedSnapshot.skills,
                                modifier = Modifier.onGloballyPositioned {
                                    sectionOffsets[ParentDashboardSection.SKILLS] = it.positionInParent().y.toInt()
                                }
                            )
                            ParentsLettersAndHandwritingSection(
                                letters = resolvedSnapshot.letters,
                                handwriting = resolvedSnapshot.handwriting,
                                modifier = Modifier.onGloballyPositioned {
                                    sectionOffsets[ParentDashboardSection.LETTERS] = it.positionInParent().y.toInt()
                                }
                            )
                        }

                        // Section 4: Vocabulary & Reading Castle (6 Rooms)
                        ParentsReadingSection(
                            vocabAndReading = resolvedSnapshot.vocabularyAndReading,
                            modifier = Modifier.onGloballyPositioned {
                                sectionOffsets[ParentDashboardSection.READING] = it.positionInParent().y.toInt()
                            }
                        )

                        // Section 5: 20 Stories & 12 Games
                        ParentsStoriesAndGamesSection(
                            stories = resolvedSnapshot.stories,
                            games = resolvedSnapshot.games,
                            modifier = Modifier.onGloballyPositioned {
                                sectionOffsets[ParentDashboardSection.STORIES_GAMES] = it.positionInParent().y.toInt()
                            }
                        )

                        // Section 6: Activity Charts & Priority Recommendations
                        ParentsActivityAndRecommendationsSection(
                            activityReport = resolvedSnapshot.activityReport,
                            selectedRange = selectedRange,
                            onSelectRange = onSelectRange,
                            recommendations = resolvedSnapshot.recommendations,
                            onLaunchRecommendation = onLaunchRecommendation,
                            modifier = Modifier.onGloballyPositioned {
                                sectionOffsets[ParentDashboardSection.ACTIVITY_RECS] = it.positionInParent().y.toInt()
                            }
                        )

                        // Section 7: Screen Time & Audio Diagnostics
                        ParentsScreenTimeAndAudioSection(
                            inspectedProfileId = inspectedProfileId,
                            screenTimeSettings = resolvedSnapshot.screenTimeSettings,
                            todayActiveMinutes = resolvedSnapshot.overview.activeMinutesToday,
                            onSetScreenTimeEnabled = onSetScreenTimeEnabled,
                            onSetSuggestedSessionMinutes = onSetSuggestedSessionMinutes,
                            onSetDailyLimitMinutes = onSetDailyLimitMinutes,
                            onSetBreakReminderEnabled = onSetBreakReminderEnabled,
                            onExtendTodayTime = onExtendTodayTime,
                            audioDiagnostics = resolvedSnapshot.audioDiagnostics,
                            audioSettings = audioSettings,
                            onToggleInstructional = onToggleInstructional,
                            onToggleCharacter = onToggleCharacter,
                            onToggleSfx = onToggleSfx,
                            onToggleMusic = onToggleMusic,
                            onToggleMicApproved = onToggleMicApproved,
                            onToggleReduceMotion = onToggleReduceMotion,
                            onSetChannelVolumes = onSetChannelVolumes,
                            onToggleGentleSoundMode = onToggleGentleSoundMode,
                            onToggleReduceVisualEffects = onToggleReduceVisualEffects,
                            parentTextScale = parentTextScale,
                            onSetParentTextScale = onSetParentTextScale,
                            modifier = Modifier.onGloballyPositioned {
                                sectionOffsets[ParentDashboardSection.TIME_AUDIO] = it.positionInParent().y.toInt()
                            }
                        )

                        // Section 8: Language, Profiles Management, Local PIN & Data/PDF/Privacy Hub
                        ParentsSettingsProfilesPinCard(
                            profilesCount = maxOf(allProfilesCount, allProfiles.size).coerceAtLeast(1),
                            parentLanguage = parentLanguage,
                            onOpenLanguagePicker = onOpenLanguagePicker,
                            onOpenManageProfiles = onOpenManageProfiles,
                            onOpenProfilePicker = onOpenProfilePicker,
                            isParentPinEnabled = isParentPinEnabled,
                            onOpenPinSetupDialog = { showPinDialog = true },
                            onClearParentPin = onClearParentPin,
                            onOpenDataManagement = onOpenDataManagement,
                            onOpenPdfReportExport = onOpenPdfReportExport,
                            onOpenPrivacyCenter = onOpenPrivacyCenter,
                            modifier = Modifier.onGloballyPositioned {
                                sectionOffsets[ParentDashboardSection.SETTINGS] = it.positionInParent().y.toInt()
                            }
                        )

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ParentsSettingsProfilesPinCard(
    profilesCount: Int,
    parentLanguage: ParentSupportedLanguage,
    onOpenLanguagePicker: () -> Unit,
    onOpenManageProfiles: () -> Unit,
    onOpenProfilePicker: () -> Unit,
    isParentPinEnabled: Boolean,
    onOpenPinSetupDialog: () -> Unit,
    onClearParentPin: () -> Unit,
    onOpenDataManagement: () -> Unit,
    onOpenPdfReportExport: () -> Unit,
    onOpenPrivacyCenter: () -> Unit,
    modifier: Modifier = Modifier
) {
    ParentSectionCard(
        modifier = modifier,
        testTag = "parents_profiles_security_card"
    ) {
        // Parent Language Entry
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Language,
                contentDescription = null,
                tint = DeepPurple,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.parent_language_title),
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DeepBlue
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.parent_language_subtitle),
            fontSize = 12.sp,
            color = TextDark
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(
            onClick = onOpenLanguagePicker,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("open_parent_language_picker")
        ) {
            Text(
                text = stringResource(R.string.parent_language_choose_btn, parentLanguage.nativeName),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = DeepPurple
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Family Profiles Management
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.ManageAccounts,
                contentDescription = null,
                tint = DeepBlue,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.parent_profiles_title, profilesCount),
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DeepBlue
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onOpenManageProfiles,
                colors = ButtonDefaults.buttonColors(containerColor = DeepPurple),
                modifier = Modifier
                    .weight(1.2f)
                    .height(48.dp)
                    .testTag("parents_manage_profiles_button")
            ) {
                Icon(
                    imageVector = Icons.Default.ManageAccounts,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.parent_manage_profiles),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            OutlinedButton(
                onClick = onOpenProfilePicker,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("parents_switch_profile_button")
            ) {
                Icon(
                    imageVector = Icons.Default.SwitchAccount,
                    contentDescription = null,
                    tint = DeepBlue,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.parent_switch_profile),
                    fontSize = 12.sp,
                    color = DeepBlue,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Local PIN Security
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SkyBlueLight.copy(alpha = 0.35f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = DeepBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = stringResource(
                                if (isParentPinEnabled) R.string.parent_pin_enabled
                                else R.string.parent_pin_optional
                            ),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepBlue
                        )
                        Text(
                            text = stringResource(R.string.parent_pin_security_note),
                            fontSize = 10.sp,
                            color = TextDark
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Button(
                        onClick = onOpenPinSetupDialog,
                        colors = ButtonDefaults.buttonColors(containerColor = DeepBlue),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("setup_parent_pin_button")
                    ) {
                        Text(
                            text = stringResource(
                                if (isParentPinEnabled) R.string.parent_change
                                else R.string.parent_set
                            ),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (isParentPinEnabled) {
                        TextButton(
                            onClick = onClearParentPin,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("remove_parent_pin_button")
                        ) {
                            Text(
                                text = stringResource(R.string.parent_remove),
                                fontSize = 11.sp,
                                color = CheerfulRed,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Data Management, PDF Reports & Privacy Center Hub (Phase 09C)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Storage,
                contentDescription = null,
                tint = DarkGreen,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.parent_data_privacy_hub_title),
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DeepBlue
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = onOpenDataManagement,
            colors = ButtonDefaults.buttonColors(containerColor = DeepBlue),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("open_data_management_button")
        ) {
            Icon(
                imageVector = Icons.Default.Storage,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.parent_open_data_center_btn),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = CardWhite
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onOpenPdfReportExport,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("open_pdf_export_button")
            ) {
                Icon(
                    imageVector = Icons.Default.PictureAsPdf,
                    contentDescription = null,
                    tint = DeepPurple,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.parent_open_pdf_export_btn),
                    fontSize = 12.sp,
                    color = DeepPurple,
                    fontWeight = FontWeight.Bold
                )
            }
            OutlinedButton(
                onClick = onOpenPrivacyCenter,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("open_privacy_center_button")
            ) {
                Icon(
                    imageVector = Icons.Default.PrivacyTip,
                    contentDescription = null,
                    tint = DarkGreen,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.parent_open_privacy_center_btn),
                    fontSize = 12.sp,
                    color = DarkGreen,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
