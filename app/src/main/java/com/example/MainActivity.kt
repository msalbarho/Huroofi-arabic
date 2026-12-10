package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.CharacterCompanion
import com.example.engine.ActivityType
import com.example.engine.SkillType
import com.example.game.AdaptiveChallengeGenerator
import com.example.localization.ProvideChildArabicRtl
import com.example.localization.ProvideParentLocalization
import com.example.reading.ArabicReadingEngine
import com.example.ui.components.HuroofiScreenTransition
import com.example.ui.components.LocalSelectedCompanion
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.AnimalRescueGameScreen
import com.example.ui.screens.BalloonPopGameScreen
import com.example.ui.screens.CarRacingGameScreen
import com.example.ui.screens.CityBuilderGameScreen
import com.example.ui.screens.GamesHubScreen
import com.example.ui.screens.HarakatScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IceCreamShopGameScreen
import com.example.ui.screens.LetterAdventureGameScreen
import com.example.ui.screens.LetterFishingGameScreen
import com.example.ui.screens.LetterLearningScreen
import com.example.ui.screens.LetterTracingScreen
import com.example.ui.screens.MotorReadinessScreen
import com.example.ui.screens.WordWritingScreen
import com.example.ui.screens.LittleSupermarketGameScreen
import com.example.ui.screens.MagicMemoryGameScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ParentsCornerScreen
import com.example.ui.screens.PhoneticDiscriminationScreen
import com.example.ui.screens.ProfileManagementScreen
import com.example.ui.screens.ProfileSelectionScreen
import com.example.ui.screens.PronunciationStudioScreen
import com.example.ui.screens.RobotLabGameScreen
import com.example.ui.screens.SpaceAdventureGameScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StoriesScreen
import com.example.ui.screens.WordTrainGameScreen
import com.example.ui.screens.WordsForestScreen
import com.example.ui.screens.parents.BreakReminderOverlay
import com.example.ui.screens.parents.DataManagementCenterScreen
import com.example.ui.screens.parents.ParentLanguageSelectionScreen
import com.example.ui.screens.parents.PdfReportExportScreen
import com.example.ui.screens.parents.PrivacyCenterScreen
import com.example.ui.screens.reading.ReadingCastleHostScreen
import com.example.ui.theme.HuroofiTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.HuroofiViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HuroofiTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets(0, 0, 0, 0)
                ) { _ ->
                    HuroofiApp()
                }
            }
        }
    }
}

@Composable
fun HuroofiApp(viewModel: HuroofiViewModel = viewModel()) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val kidProfile by viewModel.kidProfile.collectAsStateWithLifecycle()
    val lettersProgress by viewModel.allLettersProgress.collectAsStateWithLifecycle()
    val parentAnalytics by viewModel.parentAnalytics.collectAsStateWithLifecycle()
    val selectedLetterIndex by viewModel.selectedLetterIndex.collectAsStateWithLifecycle()
    val soundEnabled by viewModel.soundEnabled.collectAsStateWithLifecycle()
    val audioSettings by viewModel.audioSettings.collectAsStateWithLifecycle()
    val activeAudioState by viewModel.activeAudioState.collectAsStateWithLifecycle()
    val ttsArabicStatus by viewModel.ttsArabicStatus.collectAsStateWithLifecycle()
    val handwritingAttempts by viewModel.allHandwritingAttempts.collectAsStateWithLifecycle()
    val skillProgress by viewModel.allSkillProgress.collectAsStateWithLifecycle()
    val recentAttempts by viewModel.recentAttempts.collectAsStateWithLifecycle()
    val recentGames by viewModel.recentGames.collectAsStateWithLifecycle()
    val gameCustomization by viewModel.gameCustomizationState.collectAsStateWithLifecycle()
    val savedCarSession by viewModel.savedCarSession.collectAsStateWithLifecycle()
    val savedBalloonSession by viewModel.savedBalloonSession.collectAsStateWithLifecycle()
    val savedTrainSession by viewModel.savedTrainSession.collectAsStateWithLifecycle()
    val savedAdventureSession by viewModel.savedAdventureSession.collectAsStateWithLifecycle()
    val savedMarketSession by viewModel.savedMarketSession.collectAsStateWithLifecycle()
    val savedSpaceSession by viewModel.savedSpaceSession.collectAsStateWithLifecycle()
    val savedAnimalRescueSession by viewModel.savedAnimalRescueSession.collectAsStateWithLifecycle()
    val savedMagicMemorySession by viewModel.savedMagicMemorySession.collectAsStateWithLifecycle()
    val savedLetterFishingSession by viewModel.savedLetterFishingSession.collectAsStateWithLifecycle()
    val savedCitySession by viewModel.savedCitySession.collectAsStateWithLifecycle()
    val savedIceCreamSession by viewModel.savedIceCreamSession.collectAsStateWithLifecycle()
    val savedRobotSession by viewModel.savedRobotSession.collectAsStateWithLifecycle()
    val isAppForegrounded by viewModel.isAppForegrounded.collectAsStateWithLifecycle()
    val recommendedNextAction by viewModel.recommendedNextAction.collectAsStateWithLifecycle()
    val readingProgress by viewModel.readingProgressState.collectAsStateWithLifecycle()
    val storyProgress by viewModel.storyProgressState.collectAsStateWithLifecycle()
    val allChildProfiles by viewModel.allChildProfiles.collectAsStateWithLifecycle()
    val activeProfileId by viewModel.activeProfileId.collectAsStateWithLifecycle()
    val isParentPinEnabled by viewModel.isParentPinEnabled.collectAsStateWithLifecycle()
    val parentLanguage by viewModel.parentLanguage.collectAsStateWithLifecycle()
    val parentTextScale by viewModel.parentTextScale.collectAsStateWithLifecycle()
    val storageBreakdown by viewModel.storageBreakdown.collectAsStateWithLifecycle()
    val selectedDashboardProfileId by viewModel.selectedDashboardProfileId.collectAsStateWithLifecycle()
    val selectedDashboardRange by viewModel.selectedDashboardRange.collectAsStateWithLifecycle()
    val dashboardSnapshot by viewModel.dashboardSnapshot.collectAsStateWithLifecycle()
    val showBreakReminder by viewModel.showBreakReminder.collectAsStateWithLifecycle()

    val currentStars = kidProfile?.stars ?: 0

    // Pause background music, instructional audio, and decorative animations when app moves to background
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE,
                Lifecycle.Event.ON_STOP -> viewModel.onAppBackgrounded()
                Lifecycle.Event.ON_RESUME -> viewModel.onAppForegrounded()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Handle system back navigation
    BackHandler(
        enabled = currentScreen !is AppScreen.Home &&
            currentScreen !is AppScreen.Splash &&
            currentScreen !is AppScreen.ProfilePicker &&
            currentScreen !is AppScreen.Onboarding
    ) {
        if (!viewModel.navigateBack()) {
            viewModel.navigateTo(AppScreen.Home)
        }
    }

    val selectedCompanion = CharacterCompanion.values()
        .firstOrNull { it.id == kidProfile?.companionId }
        ?: CharacterCompanion.BOY

    HuroofiTheme(
        reduceMotion = audioSettings.reduceMotionEnabled,
        animationsActive = isAppForegrounded && !audioSettings.reduceMotionEnabled,
        reduceVisualEffects = audioSettings.reduceVisualEffectsEnabled
    ) {
        CompositionLocalProvider(LocalSelectedCompanion provides selectedCompanion) {
        Box(modifier = Modifier.fillMaxSize()) {
            HuroofiScreenTransition(
                targetState = currentScreen,
                label = "huroofi_screen_transition"
            ) { screen ->
                when (screen) {
                    is AppScreen.Splash -> {
                        ProvideChildArabicRtl {
                            SplashScreen(
                                onContinue = { viewModel.handleSplashContinue() }
                            )
                        }
                    }

                    is AppScreen.ProfilePicker -> {
                        ProvideChildArabicRtl {
                            ProfileSelectionScreen(
                                profiles = allChildProfiles,
                                activeProfileId = activeProfileId,
                                onSelectProfile = { profileId ->
                                    viewModel.switchToProfile(profileId, navigateToDestination = true)
                                },
                                onOpenManageProfiles = { viewModel.navigateTo(AppScreen.ManageProfiles) },
                                onOpenParentsCorner = { viewModel.navigateTo(AppScreen.ParentsCorner) },
                                onNavigateBack = if (kidProfile?.completedOnboarding == true) {
                                    {
                                        if (!viewModel.navigateBack()) {
                                            viewModel.navigateTo(AppScreen.Home)
                                        }
                                    }
                                } else null,
                                isParentPinEnabled = isParentPinEnabled,
                                onVerifyParentPin = { pin -> viewModel.verifyParentPin(pin) },
                                onVerifyPinDetailed = { pin -> viewModel.verifyParentPinDetailed(pin) },
                                parentLanguage = parentLanguage
                            )
                        }
                    }

                    is AppScreen.ManageProfiles -> {
                        ProvideParentLocalization(language = parentLanguage, parentTextScale = parentTextScale) {
                            ProfileManagementScreen(
                                profiles = allChildProfiles,
                                activeProfileId = activeProfileId,
                                onCreateProfile = { draft ->
                                    viewModel.createChildProfile(
                                        draft = draft,
                                        switchImmediately = true,
                                        enterWorldImmediately = false
                                    )
                                },
                                onUpdateProfile = { profileId, draft ->
                                    viewModel.updateChildProfileMetadata(profileId, draft)
                                },
                                onDeleteProfile = { profileId ->
                                    viewModel.deleteChildProfile(profileId)
                                },
                                onSwitchToProfile = { profileId ->
                                    viewModel.switchToProfile(profileId, navigateToDestination = true)
                                },
                                onNavigateBack = {
                                    if (!viewModel.navigateBack()) {
                                        viewModel.navigateTo(
                                            if (allChildProfiles.size > 1) AppScreen.ProfilePicker else AppScreen.Home
                                        )
                                    }
                                }
                            )
                        }
                    }

                    is AppScreen.ParentsCorner -> {
                        ProvideParentLocalization(language = parentLanguage, parentTextScale = parentTextScale) {
                            ParentsCornerScreen(
                                profile = dashboardSnapshot.profile ?: kidProfile,
                                lettersProgress = lettersProgress,
                                analytics = parentAnalytics,
                                soundEnabled = soundEnabled,
                                onToggleSound = { viewModel.toggleSound() },
                                onNavigateBack = { viewModel.navigateBack() },
                                audioSettings = audioSettings,
                                onToggleInstructional = { viewModel.setInstructionalEnabled(it) },
                                onToggleCharacter = { viewModel.setCharacterEnabled(it) },
                                onToggleSfx = { viewModel.setSfxEnabled(it) },
                                onToggleMusic = { viewModel.setMusicEnabled(it) },
                                onToggleMicApproved = { viewModel.setMicRecordingParentApproved(it) },
                                onToggleReduceMotion = { viewModel.setReduceMotionEnabled(it) },
                                missingClipsCount = viewModel.missingAudioClipsCount,
                                allProfilesCount = allChildProfiles.size.coerceAtLeast(1),
                                onOpenManageProfiles = { viewModel.navigateTo(AppScreen.ManageProfiles) },
                                onOpenProfilePicker = { viewModel.navigateTo(AppScreen.ProfilePicker) },
                                isParentPinEnabled = isParentPinEnabled,
                                onSetParentPin = { pin -> viewModel.setParentPin(pin) },
                                onClearParentPin = { viewModel.clearParentPin() },
                                dashboardSnapshot = dashboardSnapshot,
                                allProfiles = allChildProfiles,
                                inspectedProfileId = selectedDashboardProfileId,
                                activePlayProfileId = activeProfileId,
                                onSelectInspectedProfile = { viewModel.selectDashboardProfile(it) },
                                selectedRange = selectedDashboardRange,
                                onSelectRange = { viewModel.selectDashboardTimeRange(it) },
                                onLaunchRecommendation = { rec -> viewModel.launchFromRecommendation(rec) },
                                onSetScreenTimeEnabled = { viewModel.setScreenTimeEnabled(it) },
                                onSetSuggestedSessionMinutes = { viewModel.setSuggestedSessionMinutes(it) },
                                onSetDailyLimitMinutes = { viewModel.setDailyLimitMinutes(it) },
                                onSetBreakReminderEnabled = { viewModel.setBreakReminderEnabled(it) },
                                onExtendTodayTime = { viewModel.extendTodayScreenTimeForProfile() },
                                parentLanguage = parentLanguage,
                                onOpenLanguagePicker = { viewModel.navigateTo(AppScreen.ParentLanguagePicker) },
                                parentTextScale = parentTextScale,
                                onSetParentTextScale = { viewModel.setParentTextScale(it) },
                                onSetChannelVolumes = { inst, ch, sfx, mus ->
                                    viewModel.setAudioVolumes(
                                        instructional = inst,
                                        character = ch,
                                        sfx = sfx,
                                        music = mus
                                    )
                                },
                                onToggleGentleSoundMode = { viewModel.setGentleSoundMode(it) },
                                onToggleReduceVisualEffects = { viewModel.setReduceVisualEffectsEnabled(it) },
                                onOpenDataManagement = { viewModel.navigateTo(AppScreen.DataManagementCenter) },
                                onOpenPdfReportExport = { viewModel.navigateTo(AppScreen.PdfReportExport) },
                                onOpenPrivacyCenter = { viewModel.navigateTo(AppScreen.PrivacyCenter) }
                            )
                        }
                    }

                    is AppScreen.ParentLanguagePicker -> {
                        ParentLanguageSelectionScreen(
                            selectedLanguage = parentLanguage,
                            onSelectLanguage = { viewModel.setParentLanguage(it) },
                            onNavigateBack = { viewModel.navigateBack() },
                            parentTextScale = parentTextScale
                        )
                    }

                    is AppScreen.DataManagementCenter -> {
                        DataManagementCenterScreen(
                            profiles = allChildProfiles,
                            activeProfileId = selectedDashboardProfileId,
                            storageBreakdown = storageBreakdown,
                            parentLanguage = parentLanguage,
                            parentTextScale = parentTextScale,
                            isParentPinEnabled = isParentPinEnabled,
                            onVerifyPinDetailed = { pin -> viewModel.verifyParentPinDetailed(pin) },
                            onRefreshStorage = { viewModel.refreshStorageBreakdown() },
                            onCleanTempAndCache = { onDone -> viewModel.cleanTempAndCache(onDone) },
                            onDeleteChildVoiceRecordings = { pid, onDone ->
                                viewModel.deleteChildVoiceRecordings(pid, onDone)
                            },
                            onDeleteSingleChildProfile = { pid, onDeleted ->
                                viewModel.deleteChildProfile(pid, onDeleted)
                            },
                            onExportBackupToUri = { uri, scope, targetPid, pw ->
                                viewModel.exportBackupToUri(uri, scope, targetPid, pw)
                            },
                            onInspectBackupFromUri = { uri, pw ->
                                viewModel.inspectBackupFromUri(uri, pw)
                            },
                            onRestoreBackupPayload = { payload, mode, sourcePid, targetPid ->
                                viewModel.restoreBackupPayload(payload, mode, sourcePid, targetPid)
                            },
                            onPerformFullReset = { viewModel.performFullFactoryReset() },
                            onOpenPdfReportExport = { viewModel.navigateTo(AppScreen.PdfReportExport) },
                            onOpenPrivacyCenter = { viewModel.navigateTo(AppScreen.PrivacyCenter) },
                            onNavigateBack = { viewModel.navigateBack() }
                        )
                    }

                    is AppScreen.PdfReportExport -> {
                        PdfReportExportScreen(
                            profiles = allChildProfiles,
                            initialProfileId = selectedDashboardProfileId,
                            initialLanguage = parentLanguage,
                            parentTextScale = parentTextScale,
                            isParentPinEnabled = isParentPinEnabled,
                            onVerifyPinDetailed = { pin -> viewModel.verifyParentPinDetailed(pin) },
                            onGenerateReport = { pid, lang, range ->
                                viewModel.generatePdfReport(pid, lang, range)
                            },
                            onRenderThumbnails = { report -> viewModel.renderPdfThumbnails(report) },
                            onSaveReportToUri = { report, uri -> viewModel.savePdfReportToUri(report, uri) },
                            onBuildShareIntent = { report, title, subject ->
                                viewModel.buildPdfShareIntent(report, title, subject)
                            },
                            onCleanupPreviewCache = { viewModel.cleanupPdfPreviewCache() },
                            onNavigateBack = { viewModel.navigateBack() }
                        )
                    }

                    is AppScreen.PrivacyCenter -> {
                        PrivacyCenterScreen(
                            parentLanguage = parentLanguage,
                            parentTextScale = parentTextScale,
                            storageBreakdown = storageBreakdown,
                            audioSettings = audioSettings,
                            onRefreshStorage = { viewModel.refreshStorageBreakdown() },
                            onOpenDataManagement = { viewModel.navigateTo(AppScreen.DataManagementCenter) },
                            onNavigateBack = { viewModel.navigateBack() }
                        )
                    }

                    else -> androidx.compose.runtime.key(activeProfileId) {
                        ProvideChildArabicRtl {
                            when (screen) {
                        is AppScreen.Onboarding -> {
                            OnboardingScreen(
                                onStart = { name, companion ->
                                    viewModel.completeOnboarding(name, companion)
                                },
                                onSpeak = { text ->
                                    viewModel.speakText(text)
                                },
                                onStartExtended = { name, companion, ageGroup, avatarColor, startingLevel ->
                                    viewModel.completeOnboarding(
                                        name = name,
                                        companion = companion,
                                        ageGroup = ageGroup,
                                        avatarColor = avatarColor,
                                        startingLevel = startingLevel
                                    )
                                },
                                onPlayClip = { clipId, fallback -> viewModel.playAudioClip(clipId, fallback) }
                            )
                        }

                        is AppScreen.Home -> {
                            val roomSummaries = ArabicReadingEngine.computeRoomSummaries(
                                lettersProgress = lettersProgress,
                                skillProgress = skillProgress,
                                readingState = readingProgress
                            )
                            val overallReadingPercent = if (roomSummaries.isEmpty()) 0 else {
                                roomSummaries.sumOf { it.masteryPercent } / roomSummaries.size
                            }
                            HomeScreen(
                                profile = kidProfile,
                                lettersProgress = lettersProgress,
                                soundEnabled = soundEnabled,
                                onToggleSound = { viewModel.toggleSound() },
                                onContinueAdventure = { viewModel.continueAdventure() },
                                onOpenLetterLearning = { letterIdx ->
                                    viewModel.selectLetter(letterIdx)
                                    viewModel.navigateTo(AppScreen.LetterLearning(letterIdx))
                                },
                                onOpenLetterTracing = { letterIdx ->
                                    viewModel.selectLetter(letterIdx)
                                    viewModel.navigateTo(AppScreen.LetterTracing(letterIdx))
                                },
                                onOpenHarakat = { viewModel.navigateTo(AppScreen.HarakatValley) },
                                onOpenWordsForest = { viewModel.navigateTo(AppScreen.WordsForest) },
                                onOpenGames = { viewModel.navigateTo(AppScreen.GamesHub) },
                                onOpenStories = { viewModel.navigateTo(AppScreen.StoriesCastle) },
                                onOpenAchievements = { viewModel.navigateTo(AppScreen.AchievementsPalace) },
                                onOpenParents = { viewModel.navigateTo(AppScreen.ParentsCorner) },
                                onSpeak = { text -> viewModel.speakText(text) },
                                onOpenPronunciation = { letterIdx ->
                                    viewModel.selectLetter(letterIdx)
                                    viewModel.navigateTo(AppScreen.PronunciationStudio(letterIdx))
                                },
                                onOpenPhoneticQuiz = { letterIdx ->
                                    viewModel.selectLetter(letterIdx)
                                    viewModel.navigateTo(AppScreen.PhoneticExercises(letterIdx))
                                },
                                onPlayClip = { clipId, fallback -> viewModel.playAudioClip(clipId, fallback) },
                                onStopAudio = { viewModel.stopInstructionalAudioOwnedBy(screen) },
                                recommendedAction = recommendedNextAction,
                                onOpenReadingCastle = { viewModel.navigateTo(AppScreen.ReadingCastle()) },
                                readingProgressLabel = if (overallReadingPercent > 0) "تَقَدُّمٌ $overallReadingPercent%" else null,
                                storiesProgressLabel = if (storyProgress.completedStoryIds.isNotEmpty()) "${storyProgress.completedStoryIds.size} / 20" else null,
                                profilesCount = allChildProfiles.size,
                                onOpenProfileSwitcher = { viewModel.navigateTo(AppScreen.ProfilePicker) },
                                allProfiles = allChildProfiles,
                                activeProfileId = activeProfileId,
                                onSelectProfile = { profileId ->
                                    viewModel.switchToProfile(profileId, navigateToDestination = true)
                                },
                                onOpenManageProfiles = { viewModel.navigateTo(AppScreen.ManageProfiles) },
                                isParentPinEnabled = isParentPinEnabled,
                                onVerifyParentPin = { pin -> viewModel.verifyParentPin(pin) },
                                onVerifyPinDetailed = { pin -> viewModel.verifyParentPinDetailed(pin) },
                                parentLanguage = parentLanguage
                            )
                        }

                is AppScreen.LetterLearning -> {
                    LetterLearningScreen(
                        currentLetterIndex = selectedLetterIndex,
                        stars = currentStars,
                        onNavigateBack = { viewModel.navigateBack() },
                        onNavigateHome = { viewModel.navigateTo(AppScreen.Home) },
                        onNextLetter = { viewModel.nextLetter() },
                        onPreviousLetter = { viewModel.previousLetter() },
                        onSelectLetter = { idx -> viewModel.selectLetter(idx) },
                        onOpenTracing = { idx ->
                            viewModel.selectLetter(idx)
                            viewModel.navigateTo(AppScreen.LetterTracing(idx))
                        },
                        onSpeak = { text -> viewModel.speakText(text) },
                        onRecordQuizAttempt = { attemptId, targetChar, skillType, activityType, isCorrect, claimKey ->
                            viewModel.recordAttemptAndMaybeReward(
                                attemptId = attemptId,
                                targetId = targetChar,
                                skillType = skillType,
                                activityType = activityType,
                                isCorrect = isCorrect,
                                rewardClaimKey = claimKey,
                                starsToAward = if (isCorrect && claimKey != null) 3 else 0
                            )
                        },
                        onOpenPronunciation = { idx ->
                            viewModel.selectLetter(idx)
                            viewModel.navigateTo(AppScreen.PronunciationStudio(idx))
                        },
                        onPlayClip = { clipId, fallback -> viewModel.playAudioClip(clipId, fallback) },
                        onStopAudio = { viewModel.stopInstructionalAudioOwnedBy(screen) },
                        lettersProgress = lettersProgress
                    )
                }

                is AppScreen.LetterTracing -> {
                    val tracingProfileId = activeProfileId
                    LetterTracingScreen(
                        letterIndex = screen.letterIndex,
                        stars = currentStars,
                        handwritingAttempts = handwritingAttempts.filter { it.profileId == tracingProfileId },
                        useYoungerAgeCriteria = allChildProfiles.any {
                            it.profileId == tracingProfileId &&
                                it.ageGroupId == com.example.profile.ChildAgeGroup.AGE_3_4.id
                        },
                        onNavigateBack = { viewModel.navigateBack() },
                        onRecordHandwritingAttempt = { attemptId, evaluation, assistanceUsed ->
                            if (viewModel.activeProfileId.value == tracingProfileId) {
                                viewModel.recordAdvancedHandwritingAttempt(
                                    attemptId = attemptId,
                                    evaluation = evaluation,
                                    assistanceUsed = assistanceUsed
                                )
                            }
                        },
                        onSpeak = { text -> viewModel.speakText(text) },
                        onPlayClip = { clipId, fallback -> viewModel.playAudioClip(clipId, fallback) },
                        onStopAudio = { viewModel.stopInstructionalAudioOwnedBy(screen) },
                        onOpenWordWriting = { viewModel.navigateTo(AppScreen.WordWriting()) },
                        onOpenMotorReadiness = { viewModel.navigateTo(AppScreen.MotorReadiness) }
                    )
                }

                AppScreen.MotorReadiness -> {
                    val attempts by viewModel.motorAttempts.collectAsStateWithLifecycle()
                    val motorProfile = activeProfileId
                    MotorReadinessScreen(
                        profileId = motorProfile,
                        history = attempts,
                        younger = allChildProfiles.any {
                            it.profileId == motorProfile &&
                                it.ageGroupId == com.example.profile.ChildAgeGroup.AGE_3_4.id
                        },
                        onBack = { viewModel.navigateBack() },
                        playStartInstruction = { viewModel.playAudioClip("instruction_start_tracing") },
                        onStop = { viewModel.stopInstructionalAudioOwnedBy(screen) },
                        onAttempt = { attempt, exercise, stage, result, usedHelp ->
                            viewModel.recordMotorAttempt(motorProfile, attempt, exercise, stage, result, usedHelp)
                        }
                    )
                }

                is AppScreen.WordWriting -> {
                    val wordAttempts by viewModel.wordWritingAttempts.collectAsStateWithLifecycle()
                    val writingProfile = activeProfileId
                    WordWritingScreen(
                        profileId = writingProfile,
                        knownLetters = lettersProgress.filter { it.profileId == writingProfile && it.masteryPercent >= 40 }
                            .map { it.char }.toSet(),
                        attempts = wordAttempts,
                        reviewSkills = skillProgress.filter { it.profileId == writingProfile },
                        reviewTarget = screen.reviewTarget,
                        younger = allChildProfiles.any {
                            it.profileId == writingProfile &&
                                it.ageGroupId == com.example.profile.ChildAgeGroup.AGE_3_4.id
                        },
                        audio = activeAudioState,
                        onPlay = { viewModel.playAudioClip(it) },
                        onStop = { viewModel.stopInstructionalAudioOwnedBy(screen) },
                        onBack = { viewModel.navigateBack() },
                        onReviewLetters = { viewModel.navigateTo(AppScreen.LetterTracing(selectedLetterIndex)) },
                        onRecord = { attempt, word, stage, result, independent, dictation ->
                            viewModel.recordWordWriting(writingProfile, attempt, word, stage, result, independent, dictation)
                        }
                    )
                }

                is AppScreen.PronunciationStudio -> {
                    PronunciationStudioScreen(
                        letterIndex = selectedLetterIndex,
                        stars = currentStars,
                        audioSettings = audioSettings,
                        activeAudioState = activeAudioState,
                        voiceRecorder = viewModel.voiceRecorder,
                        onNavigateBack = { viewModel.navigateBack() },
                        onSelectLetter = { idx -> viewModel.selectLetter(idx) },
                        onPlayClip = { clipId, fallback -> viewModel.playAudioClip(clipId, fallback) },
                        onSpeakText = { text -> viewModel.speakText(text) },
                        onStopAudio = { viewModel.stopInstructionalAudioOwnedBy(screen) },
                        onOpenPhoneticQuiz = { idx ->
                            viewModel.selectLetter(idx)
                            viewModel.navigateTo(AppScreen.PhoneticExercises(idx))
                        }
                    )
                }

                is AppScreen.PhoneticExercises -> {
                    PhoneticDiscriminationScreen(
                        initialLetterIndex = selectedLetterIndex,
                        stars = currentStars,
                        ttsArabicStatus = ttsArabicStatus,
                        onNavigateBack = { viewModel.navigateBack() },
                        onPlayClip = { clipId, fallback -> viewModel.playAudioClip(clipId, fallback) },
                        onSpeakText = { text -> viewModel.speakText(text) },
                        onStopAudio = { viewModel.stopInstructionalAudioOwnedBy(screen) },
                        onRecordAttempt = { attemptId, targetId, skillType, activityType, isCorrect, linkedLetterChar, claimKey ->
                            viewModel.recordAttemptAndMaybeReward(
                                attemptId = attemptId,
                                targetId = targetId,
                                skillType = skillType,
                                activityType = activityType,
                                isCorrect = isCorrect,
                                linkedLetterChar = linkedLetterChar,
                                rewardClaimKey = claimKey,
                                starsToAward = if (isCorrect && claimKey != null) 2 else 0
                            )
                        }
                    )
                }

                is AppScreen.HarakatValley -> {
                    HarakatScreen(
                        stars = currentStars,
                        onNavigateBack = { viewModel.navigateBack() },
                        onSpeak = { text -> viewModel.speakText(text) },
                        onRecordHarakatAttempt = { attemptId, targetId, activityType, isCorrect, claimKey ->
                            viewModel.recordAttemptAndMaybeReward(
                                attemptId = attemptId,
                                targetId = targetId,
                                skillType = SkillType.HARAKAT,
                                activityType = activityType,
                                isCorrect = isCorrect,
                                rewardClaimKey = claimKey,
                                starsToAward = if (isCorrect && claimKey != null) 2 else 0
                            )
                        },
                        onStopAudio = { viewModel.stopInstructionalAudioOwnedBy(screen) },
                        onPlayClip = { clipId, fallback -> viewModel.playAudioClip(clipId, fallback) }
                    )
                }

                is AppScreen.WordsForest -> {
                    WordsForestScreen(
                        stars = currentStars,
                        onNavigateBack = { viewModel.navigateBack() },
                        onSpeak = { text -> viewModel.speakText(text) },
                        onRecordWordAttempt = { attemptId, targetId, linkedLetterChar, isCorrect, claimKey ->
                            viewModel.recordAttemptAndMaybeReward(
                                attemptId = attemptId,
                                targetId = targetId,
                                skillType = SkillType.WORD_KNOWLEDGE,
                                activityType = ActivityType.WORDS_CHALLENGE,
                                isCorrect = isCorrect,
                                linkedLetterChar = linkedLetterChar,
                                rewardClaimKey = claimKey,
                                starsToAward = if (isCorrect && claimKey != null) 2 else 0
                            )
                        },
                        onStopAudio = { viewModel.stopInstructionalAudioOwnedBy(screen) },
                        onPlayClip = { clipId, fallback -> viewModel.playAudioClip(clipId, fallback) }
                    )
                }

                is AppScreen.GamesHub -> {
                    val adaptiveSnapshot = AdaptiveChallengeGenerator.buildLearnerSnapshot(
                        lettersProgress = lettersProgress,
                        skillProgress = skillProgress,
                        recentAttempts = recentAttempts,
                        unlockedStoryVocabIds = storyProgress.unlockedStoryVocabIds
                    )
                    val recommendedGame = AdaptiveChallengeGenerator.recommendBestGame(adaptiveSnapshot)
                    GamesHubScreen(
                        stars = currentStars,
                        onNavigateBack = { viewModel.navigateBack() },
                        onOpenCarRacing = { viewModel.navigateTo(AppScreen.GameCarRacing) },
                        onOpenBalloonPop = { viewModel.navigateTo(AppScreen.GameBalloonPop) },
                        onOpenWordTrain = { viewModel.navigateTo(AppScreen.GameWordTrain) },
                        onOpenLetterAdventure = { viewModel.navigateTo(AppScreen.GameLetterAdventure) },
                        onOpenLittleSupermarket = { viewModel.navigateTo(AppScreen.GameLittleSupermarket) },
                        onOpenSpaceAdventure = { viewModel.navigateTo(AppScreen.GameSpaceAdventure) },
                        onOpenAnimalRescue = { viewModel.navigateTo(AppScreen.GameAnimalRescue) },
                        onOpenMagicMemory = { viewModel.navigateTo(AppScreen.GameMagicMemory) },
                        onOpenLetterFishing = { viewModel.navigateTo(AppScreen.GameLetterFishing) },
                        onOpenCityBuilder = { viewModel.navigateTo(AppScreen.GameCityBuilder) },
                        onOpenIceCreamShop = { viewModel.navigateTo(AppScreen.GameIceCreamShop) },
                        onOpenRobotLab = { viewModel.navigateTo(AppScreen.GameRobotLab) },
                        onSpeak = { text -> viewModel.speakText(text) },
                        onStopAudio = { viewModel.stopInstructionalAudioOwnedBy(screen) },
                        recentGames = recentGames,
                        savedCarSession = savedCarSession,
                        savedBalloonSession = savedBalloonSession,
                        savedTrainSession = savedTrainSession,
                        savedAdventureSession = savedAdventureSession,
                        savedMarketSession = savedMarketSession,
                        savedSpaceSession = savedSpaceSession,
                        savedAnimalRescueSession = savedAnimalRescueSession,
                        savedMagicMemorySession = savedMagicMemorySession,
                        savedLetterFishingSession = savedLetterFishingSession,
                        savedCitySession = savedCitySession,
                        savedIceCreamSession = savedIceCreamSession,
                        savedRobotSession = savedRobotSession,
                        recommendedDifficulty = adaptiveSnapshot.difficulty,
                        recommendedGame = recommendedGame,
                        onPlayClip = { clipId, fallback -> viewModel.playAudioClip(clipId, fallback) }
                    )
                }

                is AppScreen.GameCarRacing -> {
                    CarRacingGameScreen(
                        stars = currentStars,
                        onNavigateBack = { viewModel.navigateBack() },
                        onRecordRoundAttempt = { attemptId, targetChar, skillType, isCorrect ->
                            viewModel.recordAttemptAndMaybeReward(
                                attemptId = attemptId,
                                targetId = targetChar,
                                skillType = skillType,
                                activityType = ActivityType.CAR_RACING,
                                isCorrect = isCorrect
                            )
                        },
                        onGameComplete = { score, earnedStars, claimKey ->
                            viewModel.completeGameSession("سِبَاقُ سَيَّارَاتِ الْحُرُوفِ", score, earnedStars, claimKey)
                        },
                        onSpeak = { text -> viewModel.speakText(text) },
                        onPlaySfx = { sfx -> viewModel.playSfx(sfx) },
                        onStopAudio = { viewModel.stopInstructionalAudioOwnedBy(screen) },
                        onSpeakSegments = { segments -> viewModel.speakSegments(segments) },
                        lettersProgress = lettersProgress,
                        skillProgress = skillProgress,
                        recentAttempts = recentAttempts,
                        recentGames = recentGames,
                        savedSession = savedCarSession,
                        customization = gameCustomization,
                        onSaveSession = { viewModel.saveGameSession(it) },
                        onClearSession = { viewModel.clearGameSession(com.example.game.GameType.CAR_RACING) },
                        onRecordAttemptFull = { viewModel.recordGameAttemptFull(it) },
                        onCompleteSessionResult = { viewModel.completeGameSessionResult(it) },
                        onSelectCarModel = { viewModel.selectCarModel(it) },
                        onSelectCarColor = { viewModel.selectCarColor(it) },
                        onSelectRacingEnvironment = { viewModel.selectRacingEnvironment(it) }
                    )
                }

                is AppScreen.GameBalloonPop -> {
                    BalloonPopGameScreen(
                        stars = currentStars,
                        onNavigateBack = { viewModel.navigateBack() },
                        onPopSound = { viewModel.soundManager.playPop() },
                        onRecordRoundAttempt = { attemptId, targetChar, skillType, isCorrect ->
                            viewModel.recordAttemptAndMaybeReward(
                                attemptId = attemptId,
                                targetId = targetChar,
                                skillType = skillType,
                                activityType = ActivityType.BALLOON_POP,
                                isCorrect = isCorrect
                            )
                        },
                        onGameComplete = { score, earnedStars, claimKey ->
                            viewModel.completeGameSession("فَرْقَعَةُ بَالُونَاتِ الْحُرُوفِ", score, earnedStars, claimKey)
                        },
                        onSpeak = { text -> viewModel.speakText(text) },
                        onPlaySfx = { sfx -> viewModel.playSfx(sfx) },
                        onStopAudio = { viewModel.stopInstructionalAudioOwnedBy(screen) },
                        onSpeakSegments = { segments -> viewModel.speakSegments(segments) },
                        lettersProgress = lettersProgress,
                        skillProgress = skillProgress,
                        recentAttempts = recentAttempts,
                        recentGames = recentGames,
                        savedSession = savedBalloonSession,
                        customization = gameCustomization,
                        onSaveSession = { viewModel.saveGameSession(it) },
                        onClearSession = { viewModel.clearGameSession(com.example.game.GameType.BALLOON_POP) },
                        onRecordAttemptFull = { viewModel.recordGameAttemptFull(it) },
                        onCompleteSessionResult = { viewModel.completeGameSessionResult(it) },
                        onSelectBalloonShape = { viewModel.selectBalloonShape(it) }
                    )
                }

                is AppScreen.GameWordTrain -> {
                    WordTrainGameScreen(
                        stars = currentStars,
                        onNavigateBack = { viewModel.navigateBack() },
                        onRecordWordTrainAttempt = { attemptId, targetWord, skillType, isCorrect, linkedLetterChar ->
                            viewModel.recordAttemptAndMaybeReward(
                                attemptId = attemptId,
                                targetId = targetWord,
                                skillType = skillType,
                                activityType = ActivityType.WORD_TRAIN,
                                isCorrect = isCorrect,
                                linkedLetterChar = linkedLetterChar
                            )
                        },
                        onGameComplete = { score, earnedStars, claimKey ->
                            viewModel.completeGameSession("قِطَارُ تَرْكِيبِ الْكَلِمَاتِ", score, earnedStars, claimKey)
                        },
                        onSpeak = { text -> viewModel.speakText(text) },
                        onPlaySfx = { sfx -> viewModel.playSfx(sfx) },
                        onStopAudio = { viewModel.stopInstructionalAudioOwnedBy(screen) },
                        onSpeakSegments = { segments -> viewModel.speakSegments(segments) },
                        lettersProgress = lettersProgress,
                        skillProgress = skillProgress,
                        recentAttempts = recentAttempts,
                        recentGames = recentGames,
                        savedSession = savedTrainSession,
                        customization = gameCustomization,
                        onSaveSession = { viewModel.saveGameSession(it) },
                        onClearSession = { viewModel.clearGameSession(com.example.game.GameType.WORD_TRAIN) },
                        onRecordAttemptFull = { viewModel.recordGameAttemptFull(it) },
                        onCompleteSessionResult = { viewModel.completeGameSessionResult(it) },
                        onSelectTrainTheme = { viewModel.selectTrainTheme(it) },
                        unlockedStoryVocabIds = storyProgress.unlockedStoryVocabIds
                    )
                }

                is AppScreen.GameLetterAdventure -> {
                    LetterAdventureGameScreen(
                        stars = currentStars,
                        onNavigateBack = { viewModel.navigateBack() },
                        onRecordRoundAttempt = { attemptId, targetId, skillType, isCorrect, linkedLetterChar ->
                            viewModel.recordAttemptAndMaybeReward(
                                attemptId = attemptId,
                                targetId = targetId,
                                skillType = skillType,
                                activityType = ActivityType.LETTER_ADVENTURE,
                                isCorrect = isCorrect,
                                linkedLetterChar = linkedLetterChar
                            )
                        },
                        onGameComplete = { score, earnedStars, claimKey ->
                            viewModel.completeGameSession("مُغَامَرَةُ الْحُرُوفِ", score, earnedStars, claimKey)
                        },
                        onSpeak = { text -> viewModel.speakText(text) },
                        onPlaySfx = { sfx -> viewModel.playSfx(sfx) },
                        onStopAudio = { viewModel.stopInstructionalAudioOwnedBy(screen) },
                        onSpeakSegments = { segments -> viewModel.speakSegments(segments) },
                        lettersProgress = lettersProgress,
                        skillProgress = skillProgress,
                        recentAttempts = recentAttempts,
                        recentGames = recentGames,
                        savedSession = savedAdventureSession,
                        customization = gameCustomization,
                        onSaveSession = { viewModel.saveGameSession(it) },
                        onClearSession = { viewModel.clearGameSession(com.example.game.GameType.LETTER_ADVENTURE) },
                        onRecordAttemptFull = { viewModel.recordGameAttemptFull(it) },
                        onCompleteSessionResult = { viewModel.completeGameSessionResult(it) },
                        onSelectAdventureWorld = { viewModel.selectAdventureWorld(it) },
                        onSelectAdventureHero = { viewModel.selectAdventureHero(it) }
                    )
                }

                is AppScreen.GameLittleSupermarket -> {
                    LittleSupermarketGameScreen(
                        stars = currentStars,
                        onNavigateBack = { viewModel.navigateBack() },
                        onRecordRoundAttempt = { attemptId, targetId, skillType, isCorrect, linkedLetterChar ->
                            viewModel.recordAttemptAndMaybeReward(
                                attemptId = attemptId,
                                targetId = targetId,
                                skillType = skillType,
                                activityType = ActivityType.LITTLE_SUPERMARKET,
                                isCorrect = isCorrect,
                                linkedLetterChar = linkedLetterChar
                            )
                        },
                        onGameComplete = { score, earnedStars, claimKey ->
                            viewModel.completeGameSession("السُّوبَر مَارْكِت", score, earnedStars, claimKey)
                        },
                        onSpeak = { text -> viewModel.speakText(text) },
                        onPlaySfx = { sfx -> viewModel.playSfx(sfx) },
                        onStopAudio = { viewModel.stopInstructionalAudioOwnedBy(screen) },
                        onSpeakSegments = { segments -> viewModel.speakSegments(segments) },
                        lettersProgress = lettersProgress,
                        skillProgress = skillProgress,
                        recentAttempts = recentAttempts,
                        recentGames = recentGames,
                        savedSession = savedMarketSession,
                        onSaveSession = { viewModel.saveGameSession(it) },
                        onClearSession = { viewModel.clearGameSession(com.example.game.GameType.LITTLE_SUPERMARKET) },
                        onRecordAttemptFull = { viewModel.recordGameAttemptFull(it) },
                        onCompleteSessionResult = { viewModel.completeGameSessionResult(it) }
                    )
                }

                is AppScreen.GameSpaceAdventure -> {
                    SpaceAdventureGameScreen(
                        stars = currentStars,
                        onNavigateBack = { viewModel.navigateBack() },
                        onRecordRoundAttempt = { attemptId, targetId, skillType, isCorrect, linkedLetterChar ->
                            viewModel.recordAttemptAndMaybeReward(
                                attemptId = attemptId,
                                targetId = targetId,
                                skillType = skillType,
                                activityType = ActivityType.SPACE_ADVENTURE,
                                isCorrect = isCorrect,
                                linkedLetterChar = linkedLetterChar
                            )
                        },
                        onGameComplete = { score, earnedStars, claimKey ->
                            viewModel.completeGameSession("رِحْلَةُ الْفَضَاءِ", score, earnedStars, claimKey)
                        },
                        onSpeak = { text -> viewModel.speakText(text) },
                        onPlaySfx = { sfx -> viewModel.playSfx(sfx) },
                        onStopAudio = { viewModel.stopInstructionalAudioOwnedBy(screen) },
                        onSpeakSegments = { segments -> viewModel.speakSegments(segments) },
                        lettersProgress = lettersProgress,
                        skillProgress = skillProgress,
                        recentAttempts = recentAttempts,
                        recentGames = recentGames,
                        savedSession = savedSpaceSession,
                        customization = gameCustomization,
                        onSaveSession = { viewModel.saveGameSession(it) },
                        onClearSession = { viewModel.clearGameSession(com.example.game.GameType.SPACE_ADVENTURE) },
                        onRecordAttemptFull = { viewModel.recordGameAttemptFull(it) },
                        onCompleteSessionResult = { viewModel.completeGameSessionResult(it) },
                        onSelectSpaceshipStyle = { viewModel.selectSpaceshipStyle(it) },
                        onSelectSpaceshipColor = { viewModel.selectSpaceshipColor(it) }
                    )
                }

                is AppScreen.GameAnimalRescue -> {
                    AnimalRescueGameScreen(
                        stars = currentStars,
                        onNavigateBack = { viewModel.navigateBack() },
                        onRecordRoundAttempt = { attemptId, targetId, skillType, isCorrect, linkedLetterChar ->
                            viewModel.recordAttemptAndMaybeReward(
                                attemptId = attemptId,
                                targetId = targetId,
                                skillType = skillType,
                                activityType = ActivityType.ANIMAL_RESCUE,
                                isCorrect = isCorrect,
                                linkedLetterChar = linkedLetterChar
                            )
                        },
                        onGameComplete = { score, earnedStars, claimKey ->
                            viewModel.completeGameSession("إِنْقَاذُ الْحَيَوَانَاتِ", score, earnedStars, claimKey)
                        },
                        onSpeak = { text -> viewModel.speakText(text) },
                        onPlaySfx = { sfx -> viewModel.playSfx(sfx) },
                        onStopAudio = { viewModel.stopInstructionalAudioOwnedBy(screen) },
                        onSpeakSegments = { segments -> viewModel.speakSegments(segments) },
                        lettersProgress = lettersProgress,
                        skillProgress = skillProgress,
                        recentAttempts = recentAttempts,
                        recentGames = recentGames,
                        savedSession = savedAnimalRescueSession,
                        customization = gameCustomization,
                        onSaveSession = { viewModel.saveGameSession(it) },
                        onClearSession = { viewModel.clearGameSession(com.example.game.GameType.ANIMAL_RESCUE) },
                        onRecordAttemptFull = { viewModel.recordGameAttemptFull(it) },
                        onCompleteSessionResult = { viewModel.completeGameSessionResult(it) },
                        onSelectRescueEnvironment = { viewModel.selectRescueEnvironment(it) },
                        onRecordRescuedAnimal = { animalId, missionKindId ->
                            viewModel.recordRescuedAnimal(animalId, missionKindId)
                        },
                        onRecordHandwritingAttempt = { attemptId, evaluation, assistanceUsed ->
                            viewModel.recordAdvancedHandwritingAttempt(
                                attemptId = attemptId,
                                evaluation = evaluation,
                                assistanceUsed = assistanceUsed
                            )
                        }
                    )
                }

                is AppScreen.GameMagicMemory -> {
                    MagicMemoryGameScreen(
                        stars = currentStars,
                        onNavigateBack = { viewModel.navigateBack() },
                        onRecordRoundAttempt = { attemptId, targetId, skillType, isCorrect, linkedLetterChar ->
                            viewModel.recordAttemptAndMaybeReward(
                                attemptId = attemptId,
                                targetId = targetId,
                                skillType = skillType,
                                activityType = ActivityType.MAGIC_MEMORY,
                                isCorrect = isCorrect,
                                linkedLetterChar = linkedLetterChar
                            )
                        },
                        onGameComplete = { score, earnedStars, claimKey ->
                            viewModel.completeGameSession("الذَّاكِرَةُ السِّحْرِيَّةُ", score, earnedStars, claimKey)
                        },
                        onSpeak = { text -> viewModel.speakText(text) },
                        onPlaySfx = { sfx -> viewModel.playSfx(sfx) },
                        onStopAudio = { viewModel.stopInstructionalAudioOwnedBy(screen) },
                        onSpeakSegments = { segments -> viewModel.speakSegments(segments) },
                        lettersProgress = lettersProgress,
                        skillProgress = skillProgress,
                        recentAttempts = recentAttempts,
                        recentGames = recentGames,
                        savedSession = savedMagicMemorySession,
                        customization = gameCustomization,
                        onSaveSession = { viewModel.saveGameSession(it) },
                        onClearSession = { viewModel.clearGameSession(com.example.game.GameType.MAGIC_MEMORY) },
                        onRecordAttemptFull = { viewModel.recordGameAttemptFull(it) },
                        onCompleteSessionResult = { viewModel.completeGameSessionResult(it) },
                        onSelectMemoryTheme = { viewModel.selectMemoryTheme(it) },
                        onSelectMemoryCardBack = { viewModel.selectMemoryCardBack(it) },
                        onCollectMemoryTreasure = { viewModel.collectMemoryTreasure(it) }
                    )
                }

                is AppScreen.GameLetterFishing -> {
                    LetterFishingGameScreen(
                        stars = currentStars,
                        onNavigateBack = { viewModel.navigateBack() },
                        onRecordRoundAttempt = { attemptId, targetId, skillType, isCorrect, linkedLetterChar ->
                            viewModel.recordAttemptAndMaybeReward(
                                attemptId = attemptId,
                                targetId = targetId,
                                skillType = skillType,
                                activityType = ActivityType.LETTER_FISHING,
                                isCorrect = isCorrect,
                                linkedLetterChar = linkedLetterChar
                            )
                        },
                        onGameComplete = { score, earnedStars, claimKey ->
                            viewModel.completeGameSession("صَيْدُ الْأَسْمَاكِ", score, earnedStars, claimKey)
                        },
                        onSpeak = { text -> viewModel.speakText(text) },
                        onPlaySfx = { sfx -> viewModel.playSfx(sfx) },
                        onStopAudio = { viewModel.stopInstructionalAudioOwnedBy(screen) },
                        onSpeakSegments = { segments -> viewModel.speakSegments(segments) },
                        lettersProgress = lettersProgress,
                        skillProgress = skillProgress,
                        recentAttempts = recentAttempts,
                        recentGames = recentGames,
                        savedSession = savedLetterFishingSession,
                        customization = gameCustomization,
                        onSaveSession = { viewModel.saveGameSession(it) },
                        onClearSession = { viewModel.clearGameSession(com.example.game.GameType.LETTER_FISHING) },
                        onRecordAttemptFull = { viewModel.recordGameAttemptFull(it) },
                        onCompleteSessionResult = { viewModel.completeGameSessionResult(it) },
                        onSelectFishingLake = { viewModel.selectFishingLake(it) },
                        onSelectFishingBoat = { viewModel.selectFishingBoat(it) },
                        onSelectFishingRod = { viewModel.selectFishingRod(it) },
                        onCatchFishSpecies = { viewModel.catchFishSpecies(it) }
                    )
                }

                is AppScreen.GameCityBuilder -> {
                    CityBuilderGameScreen(
                        stars = currentStars,
                        onNavigateBack = { viewModel.navigateBack() },
                        onRecordRoundAttempt = { attemptId, targetId, skillType, isCorrect, linkedLetterChar ->
                            viewModel.recordAttemptAndMaybeReward(
                                attemptId = attemptId,
                                targetId = targetId,
                                skillType = skillType,
                                activityType = ActivityType.CITY_BUILDER,
                                isCorrect = isCorrect,
                                linkedLetterChar = linkedLetterChar
                            )
                        },
                        onGameComplete = { score, earnedStars, claimKey ->
                            viewModel.completeGameSession("بِنَاءُ الْمَدِينَةِ", score, earnedStars, claimKey)
                        },
                        onSpeak = { text -> viewModel.speakText(text) },
                        onPlaySfx = { sfx -> viewModel.playSfx(sfx) },
                        onStopAudio = { viewModel.stopInstructionalAudioOwnedBy(screen) },
                        onSpeakSegments = { segments -> viewModel.speakSegments(segments) },
                        lettersProgress = lettersProgress,
                        skillProgress = skillProgress,
                        recentAttempts = recentAttempts,
                        recentGames = recentGames,
                        savedSession = savedCitySession,
                        customization = gameCustomization,
                        onSaveSession = { viewModel.saveGameSession(it) },
                        onClearSession = { viewModel.clearGameSession(com.example.game.GameType.CITY_BUILDER) },
                        onRecordAttemptFull = { viewModel.recordGameAttemptFull(it) },
                        onCompleteSessionResult = { viewModel.completeGameSessionResult(it) },
                        onSaveCityState = { viewModel.saveCityState(it) },
                        onAwardCityTokens = { key, tokens -> viewModel.awardCityBuildTokens(key, tokens) },
                        onRecordHandwritingAttempt = { attemptId, evaluation, assistanceUsed ->
                            viewModel.recordAdvancedHandwritingAttempt(
                                attemptId = attemptId,
                                evaluation = evaluation,
                                assistanceUsed = assistanceUsed
                            )
                        }
                    )
                }

                is AppScreen.GameIceCreamShop -> {
                    IceCreamShopGameScreen(
                        stars = currentStars,
                        onNavigateBack = { viewModel.navigateBack() },
                        onRecordRoundAttempt = { attemptId, targetId, skillType, isCorrect, linkedLetterChar ->
                            viewModel.recordAttemptAndMaybeReward(
                                attemptId = attemptId,
                                targetId = targetId,
                                skillType = skillType,
                                activityType = ActivityType.ICE_CREAM_SHOP,
                                isCorrect = isCorrect,
                                linkedLetterChar = linkedLetterChar
                            )
                        },
                        onGameComplete = { score, earnedStars, claimKey ->
                            viewModel.completeGameSession("مَتْجَرُ الْآيْس كْرِيمِ", score, earnedStars, claimKey)
                        },
                        onSpeak = { text -> viewModel.speakText(text) },
                        onPlaySfx = { sfx -> viewModel.playSfx(sfx) },
                        onStopAudio = { viewModel.stopInstructionalAudioOwnedBy(screen) },
                        onSpeakSegments = { segments -> viewModel.speakSegments(segments) },
                        lettersProgress = lettersProgress,
                        skillProgress = skillProgress,
                        recentAttempts = recentAttempts,
                        recentGames = recentGames,
                        savedSession = savedIceCreamSession,
                        customization = gameCustomization,
                        onSaveSession = { viewModel.saveGameSession(it) },
                        onClearSession = { viewModel.clearGameSession(com.example.game.GameType.ICE_CREAM_SHOP) },
                        onRecordAttemptFull = { viewModel.recordGameAttemptFull(it) },
                        onCompleteSessionResult = { viewModel.completeGameSessionResult(it) },
                        onSelectShopTheme = { viewModel.selectIceCreamShopTheme(it) },
                        onSelectContainerStyle = { viewModel.selectIceCreamContainer(it) },
                        onSelectCustomerOutfit = { viewModel.selectCustomerOutfit(it) },
                        onOrderServed = { viewModel.recordIceCreamOrderServed() }
                    )
                }

                is AppScreen.GameRobotLab -> {
                    RobotLabGameScreen(
                        stars = currentStars,
                        onNavigateBack = { viewModel.navigateBack() },
                        onRecordRoundAttempt = { attemptId, targetId, skillType, isCorrect, linkedLetterChar ->
                            viewModel.recordAttemptAndMaybeReward(
                                attemptId = attemptId,
                                targetId = targetId,
                                skillType = skillType,
                                activityType = ActivityType.ROBOT_LABORATORY,
                                isCorrect = isCorrect,
                                linkedLetterChar = linkedLetterChar
                            )
                        },
                        onGameComplete = { score, earnedStars, claimKey ->
                            viewModel.completeGameSession("مُخْتَبَرُ الرُّوبُوتِ", score, earnedStars, claimKey)
                        },
                        onSpeak = { text -> viewModel.speakText(text) },
                        onPlaySfx = { sfx -> viewModel.playSfx(sfx) },
                        onStopAudio = { viewModel.stopInstructionalAudioOwnedBy(screen) },
                        onSpeakSegments = { segments -> viewModel.speakSegments(segments) },
                        lettersProgress = lettersProgress,
                        skillProgress = skillProgress,
                        recentAttempts = recentAttempts,
                        recentGames = recentGames,
                        savedSession = savedRobotSession,
                        customization = gameCustomization,
                        onSaveSession = { viewModel.saveGameSession(it) },
                        onClearSession = { viewModel.clearGameSession(com.example.game.GameType.ROBOT_LABORATORY) },
                        onRecordAttemptFull = { viewModel.recordGameAttemptFull(it) },
                        onCompleteSessionResult = { viewModel.completeGameSessionResult(it) },
                        onSaveOrUpdateRobot = { viewModel.saveOrUpdateRobot(it) },
                        onSetActiveRobot = { viewModel.setActiveRobot(it) },
                        onDeleteSavedRobot = { viewModel.deleteSavedRobot(it) },
                        onRecordHandwritingAttempt = { attemptId, evaluation, assistanceUsed ->
                            viewModel.recordAdvancedHandwritingAttempt(
                                attemptId = attemptId,
                                evaluation = evaluation,
                                assistanceUsed = assistanceUsed
                            )
                        }
                    )
                }

                is AppScreen.StoriesCastle -> {
                    StoriesScreen(
                        stars = currentStars,
                        onNavigateBack = { viewModel.navigateBack() },
                        onSpeak = { text -> viewModel.speakText(text) },
                        onRecordStoryQuizAttempt = { attemptId, storyId, isCorrect, claimKey ->
                            viewModel.recordAttemptAndMaybeReward(
                                attemptId = attemptId,
                                targetId = storyId,
                                skillType = SkillType.WORD_KNOWLEDGE,
                                activityType = ActivityType.STORY_COMPREHENSION,
                                isCorrect = isCorrect,
                                rewardClaimKey = claimKey,
                                starsToAward = if (isCorrect && claimKey != null) 5 else 0
                            )
                        },
                        onStopAudio = { viewModel.stopInstructionalAudioOwnedBy(screen) },
                        startInLibrary = true,
                        storyProgress = storyProgress,
                        lettersProgress = lettersProgress,
                        skillProgress = skillProgress,
                        ttsArabicStatus = ttsArabicStatus,
                        onPlayClip = { clipId, fallback -> viewModel.playAudioClip(clipId, fallback) },
                        onSaveStoryPage = { storyId, pageIndex -> viewModel.saveStoryPage(storyId, pageIndex) },
                        onSetReadingMode = { storyId, mode -> viewModel.setStoryReadingMode(storyId, mode) },
                        onToggleFavorite = { storyId -> viewModel.toggleFavoriteStory(storyId) },
                        onWordTapped = { storyId, word, countsAsHint ->
                            viewModel.recordStoryWordTap(storyId, word, countsAsHint)
                        },
                        onRecordStoryQuestionAttempt = { attemptId, storyId, questionId, skillType, activityType, isCorrect, usedHint, linkedLetterChar, claimKey, starsToAward ->
                            viewModel.recordStoryQuestionOutcome(
                                attemptId = attemptId,
                                storyId = storyId,
                                questionId = questionId,
                                skillType = skillType,
                                activityType = activityType,
                                isCorrect = isCorrect,
                                usedHint = usedHint,
                                linkedLetterChar = linkedLetterChar,
                                rewardClaimKey = claimKey,
                                starsToAward = starsToAward
                            )
                        },
                        onCompleteStory = { story, correctCount, totalCount, modeUsed, hintsUsed ->
                            viewModel.completeStoryBook(
                                story = story,
                                correctQuestionsCount = correctCount,
                                totalQuestionsCount = totalCount,
                                modeUsed = modeUsed,
                                hintsUsedInSession = hintsUsed
                            )
                        },
                        activeAudioState = activeAudioState,
                        onPauseAudio = { viewModel.pauseInstructionalAudio() },
                        onResumeAudio = { viewModel.resumeInstructionalAudio() }
                    )
                }

                is AppScreen.ReadingCastle -> {
                    ReadingCastleHostScreen(
                        stars = currentStars,
                        initialRoomId = screen.initialRoomId,
                        lettersProgress = lettersProgress,
                        skillProgress = skillProgress,
                        readingProgress = readingProgress,
                        ttsArabicStatus = ttsArabicStatus,
                        onNavigateBack = { viewModel.navigateBack() },
                        onNavigateHome = { viewModel.navigateTo(AppScreen.Home) },
                        onPlayClip = { clipId, fallback -> viewModel.playAudioClip(clipId, fallback) },
                        onSpeakText = { text -> viewModel.speakText(text) },
                        onStopAudio = { viewModel.stopInstructionalAudioOwnedBy(screen) },
                        onSaveRoomSession = { roomId, activityKey, itemIndex ->
                            viewModel.saveReadingSession(roomId, activityKey, itemIndex)
                        },
                        onRecordOutcome = { roomId, targetId, skillType, activityType, isCorrect, usedHint, independentRead, linkedLetterChar, rewardClaimKey, starsToAward, completedStageKey ->
                            viewModel.recordReadingOutcome(
                                roomId = roomId,
                                targetId = targetId,
                                skillType = skillType,
                                activityType = activityType,
                                isCorrect = isCorrect,
                                usedHint = usedHint,
                                independentRead = independentRead,
                                linkedLetterChar = linkedLetterChar,
                                rewardClaimKey = rewardClaimKey,
                                starsToAward = starsToAward,
                                completedStageKey = completedStageKey
                            )
                        }
                    )
                }

                is AppScreen.AchievementsPalace -> {
                    AchievementsScreen(
                        stars = currentStars,
                        onNavigateBack = { viewModel.navigateBack() },
                        lettersProgress = lettersProgress,
                        gameCustomization = gameCustomization,
                        storyProgress = storyProgress
                    )
                }

                        else -> Unit
                            }
                        }
                    }
                }
            }

            if (showBreakReminder) {
                val activeCompanion = CharacterCompanion.values()
                    .firstOrNull { it.id == kidProfile?.companionId }
                    ?: CharacterCompanion.ROBOT
                BreakReminderOverlay(
                    parentLanguage = parentLanguage,
                    companion = activeCompanion,
                    isPinEnabled = isParentPinEnabled,
                    onVerifyPinDetailed = { pin -> viewModel.verifyParentPinDetailed(pin) },
                    onTakeBreak = { viewModel.dismissBreakReminderToRest() },
                    onParentExtendedTime = { viewModel.extendActiveScreenTimeAfterBreakGate() }
                )
            }
        }
        }
    }
}
