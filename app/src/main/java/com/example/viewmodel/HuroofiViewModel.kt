package com.example.viewmodel

import android.app.Application
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.analytics.DashboardTimeRange
import com.example.analytics.LearningActivityTracker
import com.example.analytics.ParentRecommendation
import com.example.analytics.ParentsAnalyticsRepository
import com.example.analytics.ParentsDashboardSnapshot
import com.example.analytics.RecommendationLaunchTarget
import com.example.audio.ActiveAudioState
import com.example.audio.AudioCatalog
import com.example.audio.AudioChannel
import com.example.audio.SpeechSegment
import com.example.audio.SpeechTextContext
import com.example.audio.AudioPreferencesRepository
import com.example.audio.AudioSettingsState
import com.example.audio.EducationalAudioEngine
import com.example.audio.LocalVoiceRecorder
import com.example.audio.SoundEffectType
import com.example.audio.TtsArabicStatus
import com.example.backup.AppStorageBreakdown
import com.example.backup.BackupExportResult
import com.example.backup.BackupInspectionSummary
import com.example.backup.BackupPayload
import com.example.backup.BackupRestoreResult
import com.example.backup.BackupScope
import com.example.backup.DataOperationCoordinator
import com.example.backup.LocalBackupManager
import com.example.backup.RestoreMode
import com.example.backup.StorageAndResetManager
import com.example.data.local.GameRecordEntity
import com.example.data.local.HandwritingAttemptEntity
import com.example.data.local.KidProfileEntity
import com.example.data.local.LearningAttemptEntity
import com.example.data.local.LetterProgressEntity
import com.example.data.local.SkillProgressEntity
import com.example.data.model.ArabicCurriculum
import com.example.data.model.CharacterCompanion
import com.example.data.model.LetterItem
import com.example.data.repository.LearningRepository
import com.example.engine.ActivityType
import com.example.engine.AttemptInput
import com.example.engine.LearningEngine
import com.example.engine.ParentAnalytics
import com.example.engine.RecommendedNextAction
import com.example.engine.SkillType
import com.example.game.AdventureHeroChoice
import com.example.game.AdventureWorldTheme
import com.example.game.BalloonShapeStyle
import com.example.game.CarColorStyle
import com.example.game.CarModelStyle
import com.example.game.CityWorldState
import com.example.game.CustomerOutfitStyle
import com.example.game.FishingBoatStyle
import com.example.game.FishingLakeTheme
import com.example.game.FishingRodStyle
import com.example.game.GameAttemptRecord
import com.example.game.GameCustomizationState
import com.example.game.GamePreferencesRepository
import com.example.game.GameResult
import com.example.game.GameSessionState
import com.example.game.GameType
import com.example.game.IceCreamContainerStyle
import com.example.game.IceCreamShopTheme
import com.example.game.MemoryCardBackStyle
import com.example.game.MemoryTheme
import com.example.game.RacingEnvironment
import com.example.game.RescueEnvironment
import com.example.game.SavedRobotSpec
import com.example.game.SpaceshipColorStyle
import com.example.game.SpaceshipStyle
import com.example.game.TrainThemeStyle
import com.example.handwriting.HandwritingEvaluationResult
import com.example.handwriting.HandwritingStage
import com.example.localization.ParentSupportedLanguage
import com.example.profile.AvatarAccessoryStyle
import com.example.profile.AvatarColorTheme
import com.example.profile.AvatarOutfitStyle
import com.example.profile.ChildAgeGroup
import com.example.profile.ChildProfileDraft
import com.example.profile.ChildStartingLevel
import com.example.profile.ParentSecurityRepository
import com.example.profile.PinVerificationResult
import com.example.profile.ScreenTimePreferencesRepository
import com.example.profile.ScreenTimeSettingsState
import com.example.reading.ReadingCastleProgressState
import com.example.reading.ReadingPreferencesRepository
import com.example.reading.ReadingRoomId
import com.example.report.EducationalReportExporter
import com.example.report.GeneratedPdfReport
import com.example.sound.SoundManager
import com.example.story.StoryBookSpec
import com.example.story.StoryPreferencesRepository
import com.example.story.StoryProgressState
import com.example.story.StoryReadingMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

sealed class AppScreen {
    object Splash : AppScreen()
    object ProfilePicker : AppScreen()
    object ManageProfiles : AppScreen()
    object Onboarding : AppScreen()
    object Home : AppScreen()
    data class LetterLearning(val letterIndex: Int = 0) : AppScreen()
    data class LetterTracing(val letterIndex: Int = 0) : AppScreen()
    data object MotorReadiness : AppScreen()
    data class WordWriting(val reviewTarget: String? = null) : AppScreen()
    data class PronunciationStudio(val letterIndex: Int = 0) : AppScreen()
    data class PhoneticExercises(val letterIndex: Int = 0) : AppScreen()
    object HarakatValley : AppScreen()
    object WordsForest : AppScreen()
    object GamesHub : AppScreen()
    object GameCarRacing : AppScreen()
    object GameBalloonPop : AppScreen()
    object GameWordTrain : AppScreen()
    object GameLetterAdventure : AppScreen()
    object GameLittleSupermarket : AppScreen()
    object GameSpaceAdventure : AppScreen()
    object GameAnimalRescue : AppScreen()
    object GameMagicMemory : AppScreen()
    object GameLetterFishing : AppScreen()
    object GameCityBuilder : AppScreen()
    object GameIceCreamShop : AppScreen()
    object GameRobotLab : AppScreen()
    object StoriesCastle : AppScreen()
    data class ReadingCastle(val initialRoomId: ReadingRoomId? = null) : AppScreen()
    object AchievementsPalace : AppScreen()
    object ParentsCorner : AppScreen()
    object ParentLanguagePicker : AppScreen()
    object DataManagementCenter : AppScreen()
    object PdfReportExport : AppScreen()
    object PrivacyCenter : AppScreen()
}

@OptIn(ExperimentalCoroutinesApi::class)
class HuroofiViewModel(application: Application) : AndroidViewModel(application) {

    val repository: LearningRepository = LearningRepository.getInstance(application)
    val parentSecurityRepository: ParentSecurityRepository = ParentSecurityRepository(application)
    val audioPreferencesRepository: AudioPreferencesRepository = AudioPreferencesRepository(application)
    val gamePreferencesRepository: GamePreferencesRepository = GamePreferencesRepository(application)
    val readingPreferencesRepository: ReadingPreferencesRepository = ReadingPreferencesRepository(application)
    val storyPreferencesRepository: StoryPreferencesRepository = StoryPreferencesRepository(application)
    val screenTimePreferencesRepository: ScreenTimePreferencesRepository = ScreenTimePreferencesRepository(application)
    val audioEngine: EducationalAudioEngine = EducationalAudioEngine(application)
    val soundManager: SoundManager = SoundManager(application, audioEngine)
    val voiceRecorder: LocalVoiceRecorder = LocalVoiceRecorder(application)

    val localBackupManager: LocalBackupManager by lazy {
        LocalBackupManager(
            context = application,
            learningRepository = repository,
            audioPreferencesRepository = audioPreferencesRepository,
            gamePreferencesRepository = gamePreferencesRepository,
            readingPreferencesRepository = readingPreferencesRepository,
            storyPreferencesRepository = storyPreferencesRepository,
            screenTimePreferencesRepository = screenTimePreferencesRepository,
            parentSecurityRepository = parentSecurityRepository
        )
    }

    val storageAndResetManager: StorageAndResetManager by lazy {
        StorageAndResetManager(
            context = application,
            learningRepository = repository,
            audioPreferencesRepository = audioPreferencesRepository,
            gamePreferencesRepository = gamePreferencesRepository,
            readingPreferencesRepository = readingPreferencesRepository,
            storyPreferencesRepository = storyPreferencesRepository,
            screenTimePreferencesRepository = screenTimePreferencesRepository,
            parentSecurityRepository = parentSecurityRepository,
            localVoiceRecorder = voiceRecorder
        )
    }

    val educationalReportExporter: EducationalReportExporter by lazy {
        EducationalReportExporter(application)
    }

    private val profileSwitchMutex = Mutex()

    val activeProfileId: StateFlow<String> = repository.activeProfileIdFlow

    val allChildProfiles: StateFlow<List<KidProfileEntity>> = repository.allProfilesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val isParentPinEnabled: StateFlow<Boolean> = parentSecurityRepository.isPinEnabledFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val parentLanguage: StateFlow<ParentSupportedLanguage> = parentSecurityRepository.parentLanguageFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, ParentSupportedLanguage.detectFromDeviceLocale())

    val parentTextScale: StateFlow<Float> = parentSecurityRepository.parentTextScaleFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, 1.0f)

    private val _storageBreakdown = MutableStateFlow(AppStorageBreakdown())
    val storageBreakdown: StateFlow<AppStorageBreakdown> = _storageBreakdown.asStateFlow()

    val audioSettings: StateFlow<AudioSettingsState> = activeProfileId
        .flatMapLatest { pid -> audioPreferencesRepository.settingsFlowForProfile(pid) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, AudioSettingsState())

    val readingProgressState: StateFlow<ReadingCastleProgressState> = activeProfileId
        .flatMapLatest { pid -> readingPreferencesRepository.progressFlowForProfile(pid) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, ReadingCastleProgressState())

    val storyProgressState: StateFlow<StoryProgressState> = activeProfileId
        .flatMapLatest { pid -> storyPreferencesRepository.progressFlowForProfile(pid) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, StoryProgressState())

    val gameCustomizationState: StateFlow<GameCustomizationState> = activeProfileId
        .flatMapLatest { pid -> gamePreferencesRepository.customizationFlowForProfile(pid) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, GameCustomizationState())

    val savedCarSession: StateFlow<GameSessionState?> = activeProfileId
        .flatMapLatest { pid -> gamePreferencesRepository.savedSessionFlow(GameType.CAR_RACING, pid) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val savedBalloonSession: StateFlow<GameSessionState?> = activeProfileId
        .flatMapLatest { pid -> gamePreferencesRepository.savedSessionFlow(GameType.BALLOON_POP, pid) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val savedTrainSession: StateFlow<GameSessionState?> = activeProfileId
        .flatMapLatest { pid -> gamePreferencesRepository.savedSessionFlow(GameType.WORD_TRAIN, pid) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val savedAdventureSession: StateFlow<GameSessionState?> = activeProfileId
        .flatMapLatest { pid -> gamePreferencesRepository.savedSessionFlow(GameType.LETTER_ADVENTURE, pid) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val savedMarketSession: StateFlow<GameSessionState?> = activeProfileId
        .flatMapLatest { pid -> gamePreferencesRepository.savedSessionFlow(GameType.LITTLE_SUPERMARKET, pid) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val savedSpaceSession: StateFlow<GameSessionState?> = activeProfileId
        .flatMapLatest { pid -> gamePreferencesRepository.savedSessionFlow(GameType.SPACE_ADVENTURE, pid) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val savedAnimalRescueSession: StateFlow<GameSessionState?> = activeProfileId
        .flatMapLatest { pid -> gamePreferencesRepository.savedSessionFlow(GameType.ANIMAL_RESCUE, pid) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val savedMagicMemorySession: StateFlow<GameSessionState?> = activeProfileId
        .flatMapLatest { pid -> gamePreferencesRepository.savedSessionFlow(GameType.MAGIC_MEMORY, pid) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val savedLetterFishingSession: StateFlow<GameSessionState?> = activeProfileId
        .flatMapLatest { pid -> gamePreferencesRepository.savedSessionFlow(GameType.LETTER_FISHING, pid) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val savedCitySession: StateFlow<GameSessionState?> = activeProfileId
        .flatMapLatest { pid -> gamePreferencesRepository.savedSessionFlow(GameType.CITY_BUILDER, pid) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val savedIceCreamSession: StateFlow<GameSessionState?> = activeProfileId
        .flatMapLatest { pid -> gamePreferencesRepository.savedSessionFlow(GameType.ICE_CREAM_SHOP, pid) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val savedRobotSession: StateFlow<GameSessionState?> = activeProfileId
        .flatMapLatest { pid -> gamePreferencesRepository.savedSessionFlow(GameType.ROBOT_LABORATORY, pid) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val activeAudioState: StateFlow<ActiveAudioState> = audioEngine.activeState

    val ttsArabicStatus: StateFlow<TtsArabicStatus> = audioEngine.ttsArabicStatus

    val missingAudioClipsCount: Int by lazy {
        AudioCatalog.getMissingAudioClips(application).size
    }

    private val _selectedLetterIndex = MutableStateFlow(0)
    val selectedLetterIndex = _selectedLetterIndex.asStateFlow()

    private val _selectedDashboardProfileId = MutableStateFlow(KidProfileEntity.DEFAULT_PROFILE_ID)
    val selectedDashboardProfileId: StateFlow<String> = _selectedDashboardProfileId.asStateFlow()

    private val _selectedDashboardRange = MutableStateFlow(DashboardTimeRange.LAST_7_DAYS)
    val selectedDashboardRange: StateFlow<DashboardTimeRange> = _selectedDashboardRange.asStateFlow()

    val activeScreenTimeSettings: StateFlow<ScreenTimeSettingsState> = activeProfileId
        .flatMapLatest { pid -> screenTimePreferencesRepository.settingsFlowForProfile(pid) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, ScreenTimeSettingsState())

    private val _showBreakReminder = MutableStateFlow(false)
    val showBreakReminder: StateFlow<Boolean> = _showBreakReminder.asStateFlow()
    private var breakSessionBaselineSeconds: Long = 0L

    val learningActivityTracker: LearningActivityTracker = LearningActivityTracker(
        onFlushSession = { sessionEntity ->
            viewModelScope.launch {
                repository.upsertActivitySession(sessionEntity)
            }
        }
    )

    val parentsAnalyticsRepository: ParentsAnalyticsRepository = ParentsAnalyticsRepository(
        appContext = application,
        learningRepository = repository,
        readingPreferencesRepository = readingPreferencesRepository,
        storyPreferencesRepository = storyPreferencesRepository,
        gamePreferencesRepository = gamePreferencesRepository,
        screenTimePreferencesRepository = screenTimePreferencesRepository,
        ttsArabicStatusFlow = ttsArabicStatus
    )

    val dashboardSnapshot: StateFlow<ParentsDashboardSnapshot> = parentsAnalyticsRepository
        .observeDashboardSnapshot(_selectedDashboardProfileId, _selectedDashboardRange)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ParentsDashboardSnapshot())

    init {
        AudioCatalog.preloadMetadataAsync(application)
        viewModelScope.launch {
            repository.operationCoordinator.runExclusive(markMaintenance = true) {
                profileSwitchMutex.withLock {
                    // 1) Recover any pending/interrupted restore journal FIRST before any migration or profile seeding
                    localBackupManager.recoverPendingRestoreJournalIfNeeded { recoveredPid ->
                        parentSecurityRepository.setActiveProfileId(recoveredPid)
                        voiceRecorder.setActiveProfile(recoveredPid)
                    }

                    // 2) Coordinated non-destructive legacy migration into DEFAULT_PROFILE_ID + active profile resolution
                    audioPreferencesRepository.migrateLegacyGlobalDataToProfileIfNeeded(KidProfileEntity.DEFAULT_PROFILE_ID)
                    gamePreferencesRepository.migrateLegacyGlobalDataToProfileIfNeeded(KidProfileEntity.DEFAULT_PROFILE_ID)
                    readingPreferencesRepository.migrateLegacyGlobalDataToProfileIfNeeded(KidProfileEntity.DEFAULT_PROFILE_ID)
                    storyPreferencesRepository.migrateLegacyGlobalDataToProfileIfNeeded(KidProfileEntity.DEFAULT_PROFILE_ID)
                    parentSecurityRepository.markLegacyMigrationDone()
                    parentSecurityRepository.ensureDefaultLanguageDetected()

                    val preferredPid = parentSecurityRepository.getStateOnce().activeProfileId
                    val validPid = repository.ensureActiveProfileValid(preferredPid)
                    if (validPid != preferredPid) {
                        parentSecurityRepository.setActiveProfileId(validPid)
                    }
                    _selectedDashboardProfileId.value = validPid
                    voiceRecorder.setActiveProfile(validPid)
                    val loadedProfile = repository.switchActiveProfile(validPid)
                    if (loadedProfile != null) {
                        _selectedLetterIndex.value = loadedProfile.lastLetterIndex
                            .coerceIn(0, ArabicCurriculum.letters.lastIndex)
                    }
                }
            }
        }
        viewModelScope.launch {
            audioSettings.collect { settings ->
                audioEngine.updateSettings(settings)
            }
        }
    }

    private val _screenStack = MutableStateFlow<List<AppScreen>>(listOf(AppScreen.Splash))

    init {
        // Playback ownership: audio started while a screen is on top belongs to that screen,
        // so the screen fading out of a Crossfade cannot stop the incoming screen's clip.
        audioEngine.ownerTagProvider = { _screenStack.value.lastOrNull() }
    }
    val currentScreen: StateFlow<AppScreen> = MutableStateFlow<AppScreen>(AppScreen.Splash).also { state ->
        viewModelScope.launch {
            _screenStack.collect { stack ->
                val top = stack.lastOrNull() ?: AppScreen.Home
                state.value = top
                syncTrackerForScreen(top, repository.currentActiveProfileId)
            }
        }
    }

    val kidProfile: StateFlow<KidProfileEntity?> = repository.profileFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allLettersProgress: StateFlow<List<LetterProgressEntity>> = repository.allLettersProgressFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSkillProgress: StateFlow<List<SkillProgressEntity>> = repository.allSkillProgressFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentAttempts: StateFlow<List<LearningAttemptEntity>> = repository.recentAttemptsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val wordWritingAttempts = activeProfileId.flatMapLatest(repository::wordWritingAttemptsFor)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val motorAttempts = activeProfileId.flatMapLatest(repository::motorAttemptsFor)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allHandwritingAttempts: StateFlow<List<HandwritingAttemptEntity>> = repository.allHandwritingAttemptsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentGames: StateFlow<List<GameRecordEntity>> = repository.recentGamesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isAppForegrounded = MutableStateFlow(true)
    val isAppForegrounded: StateFlow<Boolean> = _isAppForegrounded.asStateFlow()

    val recommendedNextAction: StateFlow<RecommendedNextAction> = combine(
        kidProfile,
        allSkillProgress,
        allLettersProgress,
        recentAttempts
    ) { profile, skills, letters, attempts ->
        LearningEngine.recommendNextActivity(
            profile = profile,
            skillProgressList = skills,
            letterProgressList = letters,
            recentAttempts = attempts
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        RecommendedNextAction(
            destination = "letter_learning",
            letterIndex = 0,
            reason = "ابْدَأْ بِتَعَلُّمِ الْحَرْفِ الْأَوَّلِ"
        )
    )

    val parentAnalytics: StateFlow<ParentAnalytics> = combine(
        kidProfile,
        allSkillProgress,
        allLettersProgress,
        recentAttempts
    ) { profile, skills, letters, attempts ->
        LearningEngine.computeParentMetrics(
            profile = profile,
            skillProgressList = skills,
            letterProgressList = letters,
            attempts = attempts
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ParentAnalytics())

    val currentLetter: LetterItem
        get() = ArabicCurriculum.letters[_selectedLetterIndex.value.coerceIn(0, ArabicCurriculum.letters.size - 1)]

    val soundEnabled: StateFlow<Boolean> = audioSettings
        .map { it.isAnyLearningAudioEnabled }
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    fun handleSplashContinue() {
        val profiles = allChildProfiles.value
        when {
            profiles.size > 1 -> navigateTo(AppScreen.ProfilePicker)
            kidProfile.value?.completedOnboarding == true -> navigateTo(AppScreen.Home)
            else -> navigateTo(AppScreen.Onboarding)
        }
    }

    /**
     * Safely switches the active child profile:
     * 1) Stops audio, playback, active recording & deletes any temp voice audio.
     * 2) Atomically swaps activeProfileId in Room & ParentSecurityRepository.
     * 3) Scopes VoiceRecorder & resets selectedLetterIndex from target profile.
     * 4) Resets screen stack cleanly so zero previous child screen/state remains.
     */
    fun switchToProfile(
        targetProfileId: String,
        navigateToDestination: Boolean = true,
        onComplete: (KidProfileEntity?) -> Unit = {}
    ) {
        viewModelScope.launch {
            audioEngine.stopInstructionalAudio()
            voiceRecorder.stopPlayback()
            voiceRecorder.stopRecording()
            voiceRecorder.deleteTempRecording()
            learningActivityTracker.onProfileSwitching(repository.currentActiveProfileId)
            breakSessionBaselineSeconds = 0L
            _showBreakReminder.value = false

            val loaded = repository.operationCoordinator.runExclusive {
                profileSwitchMutex.withLock {
                    val profile = repository.switchActiveProfile(targetProfileId) ?: return@withLock null
                    parentSecurityRepository.setActiveProfileId(targetProfileId)
                    voiceRecorder.setActiveProfile(targetProfileId)
                    _selectedDashboardProfileId.value = targetProfileId
                    _selectedLetterIndex.value = profile.lastLetterIndex
                        .coerceIn(0, ArabicCurriculum.letters.lastIndex)
                    profile
                }
            }

            if (loaded != null) {
                audioEngine.playSfx(SoundEffectType.NAVIGATE)
                if (navigateToDestination) {
                    _screenStack.value = if (loaded.completedOnboarding) {
                        listOf(AppScreen.Home)
                    } else {
                        listOf(AppScreen.Onboarding)
                    }
                }
            }
            onComplete(loaded)
        }
    }

    fun createChildProfile(
        draft: ChildProfileDraft,
        switchImmediately: Boolean = true,
        enterWorldImmediately: Boolean = false,
        onCreated: (KidProfileEntity) -> Unit = {}
    ) {
        viewModelScope.launch {
            audioEngine.stopInstructionalAudio()
            voiceRecorder.deleteTempRecording()
            if (switchImmediately) {
                learningActivityTracker.onProfileSwitching(repository.currentActiveProfileId)
                breakSessionBaselineSeconds = 0L
            }

            val created = repository.operationCoordinator.runExclusive {
                profileSwitchMutex.withLock {
                    val entity = repository.createChildProfile(draft, setAsActive = switchImmediately)
                    if (switchImmediately) {
                        parentSecurityRepository.setActiveProfileId(entity.profileId)
                        voiceRecorder.setActiveProfile(entity.profileId)
                        _selectedDashboardProfileId.value = entity.profileId
                        _selectedLetterIndex.value = entity.lastLetterIndex
                            .coerceIn(0, ArabicCurriculum.letters.lastIndex)
                    }
                    entity
                }
            }
            audioEngine.playSfx(SoundEffectType.CELEBRATION)
            if (switchImmediately && enterWorldImmediately) {
                _screenStack.value = listOf(AppScreen.Home)
            }
            onCreated(created)
        }
    }

    fun updateChildProfileMetadata(
        profileId: String,
        draft: ChildProfileDraft,
        onUpdated: (KidProfileEntity?) -> Unit = {}
    ) {
        viewModelScope.launch {
            val updated = repository.operationCoordinator.runExclusive {
                profileSwitchMutex.withLock {
                    repository.updateChildProfileMetadata(profileId, draft)
                }
            }
            onUpdated(updated)
        }
    }

    fun deleteChildProfile(
        profileId: String,
        onDeleted: (nextActiveProfileId: String) -> Unit = {}
    ) {
        viewModelScope.launch {
            audioEngine.stopInstructionalAudio()
            voiceRecorder.stopPlayback()
            voiceRecorder.stopRecording()
            learningActivityTracker.onProfileSwitching(profileId)

            val nextActive = repository.operationCoordinator.runExclusive {
                profileSwitchMutex.withLock {
                    val nextPid = repository.deleteChildProfile(profileId)
                    gamePreferencesRepository.deleteProfileData(profileId)
                    readingPreferencesRepository.deleteProfileData(profileId)
                    storyPreferencesRepository.deleteProfileData(profileId)
                    audioPreferencesRepository.deleteProfileData(profileId)
                    screenTimePreferencesRepository.deleteProfileData(profileId)
                    voiceRecorder.deleteProfileRecordings(profileId)

                    parentSecurityRepository.setActiveProfileId(nextPid)
                    voiceRecorder.setActiveProfile(nextPid)
                    if (_selectedDashboardProfileId.value == profileId) {
                        _selectedDashboardProfileId.value = nextPid
                    }
                    val activeProf = repository.switchActiveProfile(nextPid)
                    _selectedLetterIndex.value = (activeProf?.lastLetterIndex ?: 0)
                        .coerceIn(0, ArabicCurriculum.letters.lastIndex)
                    nextPid
                }
            }
            onDeleted(nextActive)
        }
    }

    suspend fun verifyParentPin(candidatePin: String): Boolean {
        return parentSecurityRepository.verifyParentPin(candidatePin)
    }

    suspend fun verifyParentPinDetailed(candidatePin: String): PinVerificationResult {
        return parentSecurityRepository.verifyParentPinDetailed(candidatePin)
    }

    fun setParentPin(pin: String, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val saved = parentSecurityRepository.setParentPin(pin)
            onDone(saved)
        }
    }

    fun clearParentPin(onDone: () -> Unit = {}) {
        viewModelScope.launch {
            parentSecurityRepository.clearParentPin()
            onDone()
        }
    }

    fun selectDashboardProfile(profileId: String) {
        if (profileId.isNotBlank()) {
            _selectedDashboardProfileId.value = profileId
        }
    }

    fun selectDashboardTimeRange(range: DashboardTimeRange) {
        _selectedDashboardRange.value = range
    }

    fun setParentLanguage(language: ParentSupportedLanguage) {
        viewModelScope.launch {
            parentSecurityRepository.setParentLanguage(language)
        }
    }

    fun setParentTextScale(scale: Float) {
        viewModelScope.launch {
            parentSecurityRepository.setParentTextScale(scale)
        }
    }

    fun refreshStorageBreakdown() {
        viewModelScope.launch {
            _storageBreakdown.value = storageAndResetManager.getAppStorageBreakdown()
        }
    }

    fun cleanTempAndCache(onDone: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val freed = storageAndResetManager.cleanTemporaryAndCacheFiles {
                pauseMaintenanceOperations()
            }
            _storageBreakdown.value = storageAndResetManager.getAppStorageBreakdown()
            onDone(freed)
        }
    }

    fun deleteChildVoiceRecordings(profileId: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            storageAndResetManager.deleteSavedRecordingsForProfile(profileId) {
                pauseMaintenanceOperations()
            }
            _storageBreakdown.value = storageAndResetManager.getAppStorageBreakdown()
            onDone()
        }
    }

    suspend fun exportBackupToUri(
        destinationUri: Uri,
        scope: BackupScope,
        targetProfileId: String?,
        password: CharArray
    ): BackupExportResult {
        val result = localBackupManager.exportBackupToUri(
            destinationUri = destinationUri,
            scope = scope,
            targetProfileId = targetProfileId,
            password = password
        )
        _storageBreakdown.value = storageAndResetManager.getAppStorageBreakdown()
        return result
    }

    suspend fun inspectBackupFromUri(
        sourceUri: Uri,
        password: CharArray
    ): Result<Pair<BackupInspectionSummary, BackupPayload>> {
        return localBackupManager.inspectBackupFromUri(sourceUri, password)
    }

    suspend fun restoreBackupPayload(
        payload: BackupPayload,
        mode: RestoreMode,
        sourceProfileIdForSingle: String?,
        targetProfileIdToReplace: String?
    ): BackupRestoreResult {
        val result = localBackupManager.restoreValidatedPayload(
            payload = payload,
            mode = mode,
            sourceProfileIdForSingle = sourceProfileIdForSingle,
            targetProfileIdToReplace = targetProfileIdToReplace,
            beforeRestorePause = { pauseMaintenanceOperations() },
            afterRestoreSync = { restoredActivePid ->
                profileSwitchMutex.withLock {
                    parentSecurityRepository.setActiveProfileId(restoredActivePid)
                    voiceRecorder.setActiveProfile(restoredActivePid)
                    _selectedDashboardProfileId.value = restoredActivePid
                    val activeProf = repository.switchActiveProfile(restoredActivePid)
                    _selectedLetterIndex.value = (activeProf?.lastLetterIndex ?: 0)
                        .coerceIn(0, ArabicCurriculum.letters.lastIndex)
                }
                breakSessionBaselineSeconds = 0L
                _showBreakReminder.value = false
            }
        )
        _storageBreakdown.value = storageAndResetManager.getAppStorageBreakdown()
        return result
    }

    suspend fun performFullFactoryReset(): String {
        val defaultPid = storageAndResetManager.executeFullFactoryReset(
            pauseActiveOperations = { pauseMaintenanceOperations() },
            afterResetSync = { pid ->
                profileSwitchMutex.withLock {
                    voiceRecorder.setActiveProfile(pid)
                    _selectedDashboardProfileId.value = pid
                    repository.switchActiveProfile(pid)
                    _selectedLetterIndex.value = 0
                }
                breakSessionBaselineSeconds = 0L
                _showBreakReminder.value = false
            }
        )
        _storageBreakdown.value = storageAndResetManager.getAppStorageBreakdown()
        _screenStack.value = listOf(AppScreen.Onboarding)
        return defaultPid
    }

    suspend fun buildPdfSnapshotForProfile(
        profileId: String,
        range: DashboardTimeRange
    ): ParentsDashboardSnapshot = withContext(Dispatchers.Default) {
        val bundle = repository.exportProfileBundleOnce(profileId)
        val readingState = readingPreferencesRepository.progressFlowForProfile(profileId).first()
        val storyState = storyPreferencesRepository.progressFlowForProfile(profileId).first()
        val gameCustom = gamePreferencesRepository.customizationFlowForProfile(profileId).first()
        val screenTime = screenTimePreferencesRepository.settingsFlowForProfile(profileId).first()
        ParentsAnalyticsRepository.buildSnapshot(
            context = getApplication(),
            profileId = profileId,
            profile = bundle?.profile,
            lettersProgress = bundle?.letters.orEmpty(),
            skillProgress = bundle?.skillProgress.orEmpty(),
            attempts = bundle?.learningAttempts.orEmpty(),
            handwritingAttempts = bundle?.handwritingAttempts.orEmpty(),
            gameRecords = bundle?.gameRecords.orEmpty(),
            sessions = bundle?.activitySessions.orEmpty(),
            readingState = readingState,
            storyState = storyState,
            gameCustomization = gameCustom,
            screenTimeSettings = screenTime,
            ttsArabicStatus = ttsArabicStatus.value,
            timeRange = range
        )
    }

    suspend fun generatePdfReport(
        profileId: String,
        language: ParentSupportedLanguage,
        range: DashboardTimeRange
    ): GeneratedPdfReport {
        val snapshot = buildPdfSnapshotForProfile(profileId, range)
        return educationalReportExporter.generateReport(snapshot, language, range)
    }

    suspend fun renderPdfThumbnails(report: GeneratedPdfReport): List<Bitmap> {
        return educationalReportExporter.renderPdfPageThumbnails(report.file)
    }

    suspend fun savePdfReportToUri(report: GeneratedPdfReport, destinationUri: Uri): Boolean {
        return educationalReportExporter.savePdfToUri(report.file, destinationUri)
    }

    fun buildPdfShareIntent(report: GeneratedPdfReport, chooserTitle: String, subject: String): Intent {
        return educationalReportExporter.buildShareIntent(report.file, chooserTitle, subject)
    }

    fun cleanupPdfPreviewCache() {
        educationalReportExporter.cleanupExportedCache()
    }

    private fun pauseMaintenanceOperations() {
        audioEngine.stopInstructionalAudio()
        voiceRecorder.stopPlayback()
        voiceRecorder.stopRecording()
        voiceRecorder.deleteTempRecording()
        learningActivityTracker.onProfileSwitching(repository.currentActiveProfileId)
    }

    fun setScreenTimeEnabled(enabled: Boolean, profileId: String = _selectedDashboardProfileId.value) {
        viewModelScope.launch {
            screenTimePreferencesRepository.setScreenTimeEnabled(enabled, profileId)
        }
    }

    fun setSuggestedSessionMinutes(minutes: Int, profileId: String = _selectedDashboardProfileId.value) {
        viewModelScope.launch {
            screenTimePreferencesRepository.setSuggestedSessionMinutes(minutes, profileId)
        }
    }

    fun setDailyLimitMinutes(minutes: Int, profileId: String = _selectedDashboardProfileId.value) {
        viewModelScope.launch {
            screenTimePreferencesRepository.setDailyLimitMinutes(minutes, profileId)
        }
    }

    fun setBreakReminderEnabled(enabled: Boolean, profileId: String = _selectedDashboardProfileId.value) {
        viewModelScope.launch {
            screenTimePreferencesRepository.setBreakReminderEnabled(enabled, profileId)
        }
    }

    fun extendTodayScreenTimeForProfile(profileId: String = _selectedDashboardProfileId.value, extraMinutes: Int = 15) {
        viewModelScope.launch {
            screenTimePreferencesRepository.grantDailyExtension(extraMinutes, profileId = profileId)
            if (profileId == repository.currentActiveProfileId) {
                breakSessionBaselineSeconds = learningActivityTracker.tickAndGetUnsavedActiveSeconds(profileId)
                _showBreakReminder.value = false
                learningActivityTracker.setPausedForBreakOrGate(false)
            }
        }
    }

    fun extendActiveScreenTimeAfterBreakGate() {
        extendTodayScreenTimeForProfile(profileId = repository.currentActiveProfileId, extraMinutes = 15)
    }

    fun dismissBreakReminderToRest() {
        _showBreakReminder.value = false
        learningActivityTracker.setPausedForBreakOrGate(false)
        learningActivityTracker.flushCurrentSession(markCompleted = true)
        breakSessionBaselineSeconds = learningActivityTracker.tickAndGetUnsavedActiveSeconds(repository.currentActiveProfileId)
        audioEngine.stopInstructionalAudio()
        navigateTo(AppScreen.Home)
    }

    fun launchFromRecommendation(rec: ParentRecommendation) {
        val inspectedPid = _selectedDashboardProfileId.value
        viewModelScope.launch {
            if (inspectedPid != repository.currentActiveProfileId) {
                switchToProfile(inspectedPid, navigateToDestination = false)
            }
            val letterIdx = rec.targetChar?.let { ch ->
                ArabicCurriculum.letters.indexOfFirst { it.char == ch }.takeIf { it >= 0 }
            } ?: 0
            when (rec.launchTarget) {
                RecommendationLaunchTarget.LETTER_LEARNING -> {
                    selectLetter(letterIdx)
                    navigateTo(AppScreen.LetterLearning(letterIdx))
                }
                RecommendationLaunchTarget.LETTER_TRACING -> {
                    selectLetter(letterIdx)
                    navigateTo(AppScreen.LetterTracing(letterIdx))
                }
                RecommendationLaunchTarget.PHONETIC_EXERCISES -> {
                    selectLetter(letterIdx)
                    navigateTo(AppScreen.PhoneticExercises(letterIdx))
                }
                RecommendationLaunchTarget.READING_CASTLE_ROOM -> {
                    navigateTo(AppScreen.ReadingCastle(rec.targetRoomId))
                }
                RecommendationLaunchTarget.STORIES_CASTLE -> navigateTo(AppScreen.StoriesCastle)
                RecommendationLaunchTarget.GAMES_HUB -> navigateTo(AppScreen.GamesHub)
                RecommendationLaunchTarget.WORDS_FOREST -> navigateTo(AppScreen.WordsForest)
            }
        }
    }

    private fun syncTrackerForScreen(screen: AppScreen, profileId: String) {
        val (category, route, target) = when (screen) {
            is AppScreen.LetterLearning -> Triple("LETTERS", "letter_learning", ArabicCurriculum.letters.getOrNull(screen.letterIndex)?.char.orEmpty())
            is AppScreen.LetterTracing -> Triple("WRITING", "letter_tracing", ArabicCurriculum.letters.getOrNull(screen.letterIndex)?.char.orEmpty())
            AppScreen.MotorReadiness -> Triple("WRITING", "motor_readiness", "")
            is AppScreen.WordWriting -> Triple("WRITING", "word_writing", screen.reviewTarget.orEmpty())
            is AppScreen.PronunciationStudio -> Triple("PRONUNCIATION", "pronunciation_studio", ArabicCurriculum.letters.getOrNull(screen.letterIndex)?.char.orEmpty())
            is AppScreen.PhoneticExercises -> Triple("PHONETICS", "phonetic_exercises", ArabicCurriculum.letters.getOrNull(screen.letterIndex)?.char.orEmpty())
            is AppScreen.HarakatValley -> Triple("HARAKAT", "harakat", "")
            is AppScreen.WordsForest -> Triple("WORDS", "words_forest", "")
            is AppScreen.GameCarRacing -> Triple("GAMES", "car_racing", "")
            is AppScreen.GameBalloonPop -> Triple("GAMES", "balloon_pop", "")
            is AppScreen.GameWordTrain -> Triple("GAMES", "word_train", "")
            is AppScreen.GameLetterAdventure -> Triple("GAMES", "letter_adventure", "")
            is AppScreen.GameLittleSupermarket -> Triple("GAMES", "little_supermarket", "")
            is AppScreen.GameSpaceAdventure -> Triple("GAMES", "space_adventure", "")
            is AppScreen.GameAnimalRescue -> Triple("GAMES", "animal_rescue", "")
            is AppScreen.GameMagicMemory -> Triple("GAMES", "magic_memory", "")
            is AppScreen.GameLetterFishing -> Triple("GAMES", "letter_fishing", "")
            is AppScreen.GameCityBuilder -> Triple("GAMES", "city_builder", "")
            is AppScreen.GameIceCreamShop -> Triple("GAMES", "ice_cream_shop", "")
            is AppScreen.GameRobotLab -> Triple("GAMES", "robot_laboratory", "")
            is AppScreen.StoriesCastle -> Triple("STORIES", "stories", "")
            is AppScreen.ReadingCastle -> Triple("READING_CASTLE", "reading_castle", screen.initialRoomId?.id.orEmpty())
            else -> Triple(null, "non_learning", "")
        }
        learningActivityTracker.onDestinationChanged(
            profileId = profileId,
            activityCategory = category,
            routeKey = route,
            targetId = target
        )
    }

    private suspend fun notifyChallengeFinished(profileId: String) {
        learningActivityTracker.recordInteraction(challengeCompleted = true)
        val settings = activeScreenTimeSettings.value
        if (!settings.isEnabled || !settings.breakReminderEnabled) return
        if (profileId != repository.currentActiveProfileId) return
        if (_showBreakReminder.value) return

        val unsavedSec = learningActivityTracker.tickAndGetUnsavedActiveSeconds(profileId)
        val sessionElapsedSec = (unsavedSec - breakSessionBaselineSeconds).coerceAtLeast(0L)
        val sessionLimitSec = settings.suggestedSessionMinutes * 60L
        val sessionExceeded = sessionLimitSec > 0L && sessionElapsedSec >= sessionLimitSec

        val nowMs = System.currentTimeMillis()
        val zone = java.time.ZoneId.systemDefault()
        val todayStartMs = java.time.Instant.ofEpochMilli(nowMs)
            .atZone(zone)
            .toLocalDate()
            .atStartOfDay(zone)
            .toInstant()
            .toEpochMilli()
        val todayKey = ScreenTimePreferencesRepository.dateKeyForEpoch(nowMs)
        val effectiveDailyMin = settings.effectiveDailyLimitMinutes(todayKey)
        val dbTodaySec = repository.getTodayActiveSecondsForProfile(profileId, todayStartMs)
        val dailyExceeded = effectiveDailyMin > 0 && (maxOf(dbTodaySec, unsavedSec) / 60L) >= effectiveDailyMin.toLong()

        if (sessionExceeded || dailyExceeded) {
            learningActivityTracker.setPausedForBreakOrGate(true)
            _showBreakReminder.value = true
        }
    }

    fun navigateTo(screen: AppScreen) {
        audioEngine.stopInstructionalAudio()
        voiceRecorder.deleteTempRecording()
        audioEngine.playSfx(SoundEffectType.NAVIGATE)
        val currentStack = _screenStack.value.toMutableList()
        when (screen) {
            is AppScreen.Home -> {
                _screenStack.value = listOf(AppScreen.Home)
            }
            is AppScreen.ProfilePicker -> {
                _screenStack.value = listOf(AppScreen.ProfilePicker)
            }
            else -> {
                currentStack.add(screen)
                _screenStack.value = currentStack
            }
        }
        persistRouteIfLearning(screen)
    }

    private fun persistRouteIfLearning(screen: AppScreen) {
        val targetPid = repository.currentActiveProfileId
        val routeAndLetter: Pair<String, Int?>? = when (screen) {
            is AppScreen.LetterLearning -> "letter_learning" to screen.letterIndex
            is AppScreen.LetterTracing -> "letter_tracing" to screen.letterIndex
            is AppScreen.PronunciationStudio -> "pronunciation_studio" to screen.letterIndex
            is AppScreen.PhoneticExercises -> "phonetic_exercises" to screen.letterIndex
            is AppScreen.HarakatValley -> "harakat" to null
            is AppScreen.WordsForest -> "words_forest" to null
            is AppScreen.GameCarRacing -> "car_racing" to null
            is AppScreen.GameBalloonPop -> "balloon_pop" to null
            is AppScreen.GameWordTrain -> "word_train" to null
            is AppScreen.GameLetterAdventure -> "letter_adventure" to null
            is AppScreen.GameLittleSupermarket -> "little_supermarket" to null
            is AppScreen.GameSpaceAdventure -> "space_adventure" to null
            is AppScreen.GameAnimalRescue -> "animal_rescue" to null
            is AppScreen.GameMagicMemory -> "magic_memory" to null
            is AppScreen.GameLetterFishing -> "letter_fishing" to null
            is AppScreen.GameCityBuilder -> "city_builder" to null
            is AppScreen.GameIceCreamShop -> "ice_cream_shop" to null
            is AppScreen.GameRobotLab -> "robot_laboratory" to null
            is AppScreen.StoriesCastle -> "stories" to null
            is AppScreen.ReadingCastle -> {
                val route = screen.initialRoomId?.let { "reading_castle:${it.id}" } ?: "reading_castle"
                route to null
            }
            else -> null
        }
        if (routeAndLetter != null) {
            viewModelScope.launch {
                repository.updateNavigationProgress(
                    screenRoute = routeAndLetter.first,
                    letterIndex = routeAndLetter.second,
                    profileId = targetPid
                )
            }
        }
    }

    fun continueAdventure() {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch {
            val action = repository.getRecommendedNextAction(profileId = targetPid)
            if (repository.currentActiveProfileId != targetPid) return@launch
            val targetIdx = action.letterIndex.coerceIn(0, ArabicCurriculum.letters.lastIndex)
            when {
                action.destination == "letter_tracing" -> {
                    selectLetter(targetIdx)
                    navigateTo(AppScreen.LetterTracing(targetIdx))
                }
                action.destination == "word_writing" -> navigateTo(AppScreen.WordWriting(action.targetId))
                action.destination == "pronunciation_studio" -> {
                    selectLetter(targetIdx)
                    navigateTo(AppScreen.PronunciationStudio(targetIdx))
                }
                action.destination == "phonetic_exercises" -> {
                    selectLetter(targetIdx)
                    navigateTo(AppScreen.PhoneticExercises(targetIdx))
                }
                action.destination == "harakat" -> navigateTo(AppScreen.HarakatValley)
                action.destination == "words_forest" -> navigateTo(AppScreen.WordsForest)
                action.destination == "balloon_pop" -> navigateTo(AppScreen.GameBalloonPop)
                action.destination == "car_racing" -> navigateTo(AppScreen.GameCarRacing)
                action.destination == "word_train" -> navigateTo(AppScreen.GameWordTrain)
                action.destination == "letter_adventure" -> navigateTo(AppScreen.GameLetterAdventure)
                action.destination == "little_supermarket" -> navigateTo(AppScreen.GameLittleSupermarket)
                action.destination == "space_adventure" -> navigateTo(AppScreen.GameSpaceAdventure)
                action.destination == "animal_rescue" -> navigateTo(AppScreen.GameAnimalRescue)
                action.destination == "magic_memory" -> navigateTo(AppScreen.GameMagicMemory)
                action.destination == "letter_fishing" -> navigateTo(AppScreen.GameLetterFishing)
                action.destination == "city_builder" -> navigateTo(AppScreen.GameCityBuilder)
                action.destination == "ice_cream_shop" -> navigateTo(AppScreen.GameIceCreamShop)
                action.destination == "robot_laboratory" -> navigateTo(AppScreen.GameRobotLab)
                action.destination == "stories" -> navigateTo(AppScreen.StoriesCastle)
                action.destination == "reading_castle" -> navigateTo(AppScreen.ReadingCastle())
                action.destination.startsWith("reading_castle:") -> {
                    val roomId = ReadingRoomId.fromId(action.destination.substringAfter(":"))
                    navigateTo(AppScreen.ReadingCastle(roomId))
                }
                else -> {
                    selectLetter(targetIdx)
                    navigateTo(AppScreen.LetterLearning(targetIdx))
                }
            }
        }
    }

    fun navigateBack(): Boolean {
        audioEngine.stopInstructionalAudio()
        voiceRecorder.deleteTempRecording()
        audioEngine.playSfx(SoundEffectType.CLICK)
        val currentStack = _screenStack.value.toMutableList()
        return if (currentStack.size > 1) {
            currentStack.removeAt(currentStack.size - 1)
            _screenStack.value = currentStack
            true
        } else {
            false
        }
    }

    fun selectLetter(index: Int) {
        val targetPid = repository.currentActiveProfileId
        val clamped = index.coerceIn(0, ArabicCurriculum.letters.size - 1)
        _selectedLetterIndex.value = clamped
        viewModelScope.launch {
            repository.updateNavigationProgress("letter_learning", clamped, profileId = targetPid)
        }
    }

    fun nextLetter() {
        if (_selectedLetterIndex.value < ArabicCurriculum.letters.size - 1) {
            val nextIdx = _selectedLetterIndex.value + 1
            selectLetter(nextIdx)
            audioEngine.playSfx(SoundEffectType.CLICK)
            speakCurrentLetter()
        }
    }

    fun previousLetter() {
        if (_selectedLetterIndex.value > 0) {
            val prevIdx = _selectedLetterIndex.value - 1
            selectLetter(prevIdx)
            audioEngine.playSfx(SoundEffectType.CLICK)
            speakCurrentLetter()
        }
    }

    fun speakCurrentLetter() {
        val letter = currentLetter
        val bundle = AudioCatalog.getLetterBundle(letter.char)
        if (bundle != null) {
            audioEngine.playClipSequence(listOf(bundle.nameClipId, bundle.word1ClipId))
        } else {
            audioEngine.speakInstructionText("${letter.name}... ${letter.word}")
        }
    }

    fun playAudioClip(clipId: String, fallbackText: String? = null) {
        audioEngine.playClip(clipId, fallbackText)
    }

    fun speakText(text: String) {
        audioEngine.speakInstructionText(text, channel = AudioChannel.INSTRUCTIONAL)
    }

    /** Free text with a known meaning (word, letter name, haraka...) so a matching local clip is preferred. */
    fun speakText(text: String, context: SpeechTextContext) {
        audioEngine.speakInstructionText(text, channel = AudioChannel.INSTRUCTIONAL, context = context)
    }

    fun speakRoboPrompt(clipId: String, fallbackText: String? = null) {
        val spec = AudioCatalog.getClip(clipId)
        if (spec != null) {
            audioEngine.playClip(clipId, fallbackText)
        } else if (!fallbackText.isNullOrBlank()) {
            audioEngine.speakInstructionText(fallbackText, channel = AudioChannel.CHARACTER, clipId = clipId)
        }
    }

    fun pauseInstructionalAudio() {
        audioEngine.pauseInstructionalAudio()
    }

    fun resumeInstructionalAudio() {
        audioEngine.resumeInstructionalAudio()
    }

    fun stopInstructionalAudio() {
        audioEngine.stopInstructionalAudio()
    }

    /** Ordered parts (recorded clip + dynamic text); each part prefers a local clip. */
    fun speakSegments(segments: List<SpeechSegment>) {
        audioEngine.speakSegments(segments, channel = AudioChannel.INSTRUCTIONAL)
    }

    /** onDispose-safe stop: only stops audio that [screen] itself started (see ownerTagProvider). */
    fun stopInstructionalAudioOwnedBy(screen: AppScreen) {
        audioEngine.stopInstructionalAudioIfOwnedBy(screen)
    }

    fun playSfx(type: SoundEffectType) {
        audioEngine.playSfx(type)
    }

    fun toggleSound() {
        val targetPid = repository.currentActiveProfileId
        val next = !soundEnabled.value
        viewModelScope.launch {
            audioPreferencesRepository.setQuickMuteToggle(next, profileId = targetPid)
        }
    }

    fun setInstructionalEnabled(enabled: Boolean) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch { audioPreferencesRepository.setInstructionalEnabled(enabled, targetPid) }
    }

    fun setCharacterEnabled(enabled: Boolean) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch { audioPreferencesRepository.setCharacterEnabled(enabled, targetPid) }
    }

    fun setSfxEnabled(enabled: Boolean) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch { audioPreferencesRepository.setSfxEnabled(enabled, targetPid) }
    }

    fun setMusicEnabled(enabled: Boolean) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch { audioPreferencesRepository.setMusicEnabled(enabled, targetPid) }
    }

    fun setMicRecordingParentApproved(approved: Boolean) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch {
            audioPreferencesRepository.setMicRecordingParentApproved(approved, targetPid)
            if (!approved && repository.currentActiveProfileId == targetPid) {
                voiceRecorder.deleteTempRecording()
            }
        }
    }

    fun setReduceMotionEnabled(enabled: Boolean) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch {
            audioPreferencesRepository.setReduceMotionEnabled(enabled, targetPid)
        }
    }

    fun setGentleSoundMode(enabled: Boolean) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch {
            audioPreferencesRepository.setGentleSoundMode(enabled, targetPid)
        }
    }

    fun setReduceVisualEffectsEnabled(enabled: Boolean) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch {
            audioPreferencesRepository.setReduceVisualEffectsEnabled(enabled, targetPid)
        }
    }

    fun setAudioVolumes(
        instructional: Float? = null,
        character: Float? = null,
        sfx: Float? = null,
        music: Float? = null
    ) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch {
            audioPreferencesRepository.setChannelVolumes(instructional, character, sfx, music, targetPid)
        }
    }

    fun onAppBackgrounded() {
        _isAppForegrounded.value = false
        learningActivityTracker.onForegroundChanged(false)
        voiceRecorder.stopPlayback()
        voiceRecorder.stopRecording()
        audioEngine.onAppBackgrounded()
    }

    fun onAppForegrounded() {
        _isAppForegrounded.value = true
        learningActivityTracker.onForegroundChanged(true)
        audioEngine.onAppForegrounded()
    }

    fun completeOnboarding(
        name: String,
        companion: CharacterCompanion,
        ageGroup: ChildAgeGroup = ChildAgeGroup.AGE_5_6,
        avatarColor: AvatarColorTheme = AvatarColorTheme.SKY_BLUE,
        outfitStyle: AvatarOutfitStyle = AvatarOutfitStyle.ADVENTURER,
        accessoryStyle: AvatarAccessoryStyle = AvatarAccessoryStyle.CLASSIC,
        startingLevel: ChildStartingLevel = ChildStartingLevel.BEGINNER
    ) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch {
            val profile = kidProfile.value?.takeIf { it.profileId == targetPid }
                ?: KidProfileEntity(profileId = targetPid)
            repository.updateKidProfile(
                profile.copy(
                    profileId = targetPid,
                    name = name.trim().ifBlank { "بَطَلِي" },
                    companionId = companion.id,
                    ageGroupId = ageGroup.id,
                    avatarColorId = avatarColor.id,
                    outfitStyleId = outfitStyle.id,
                    avatarAccessoryId = accessoryStyle.id,
                    startingLevelId = startingLevel.id,
                    currentLevel = maxOf(profile.currentLevel, startingLevel.initialLevelNumber),
                    completedOnboarding = true,
                    createdAt = if (profile.createdAt > 0L) profile.createdAt else System.currentTimeMillis()
                )
            )
            if (repository.currentActiveProfileId == targetPid) {
                audioEngine.playSfx(SoundEffectType.CELEBRATION)
                audioEngine.playClip(AudioCatalog.companionGreetingClipId(companion.id), companion.greeting)
                _screenStack.value = listOf(AppScreen.Home)
            }
        }
    }

    fun updateCompanion(companion: CharacterCompanion) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch {
            val profile = kidProfile.value?.takeIf { it.profileId == targetPid }
                ?: KidProfileEntity(profileId = targetPid)
            repository.updateKidProfile(profile.copy(companionId = companion.id))
            if (repository.currentActiveProfileId == targetPid) {
                audioEngine.playClip(AudioCatalog.companionGreetingClipId(companion.id), companion.greeting)
            }
        }
    }

    internal fun recordMotorAttempt(
        profileId: String,
        attemptId: String,
        exerciseId: String,
        stage: com.example.handwriting.HandwritingStage,
        result: com.example.handwriting.MotorAssessment,
        usedHelp: Boolean
    ) {
        viewModelScope.launch {
            val (recorded, rewarded) = repository.recordMotorAttempt(
                attemptId, exerciseId, stage, result, usedHelp, profileId
            )
            if (recorded && repository.currentActiveProfileId == profileId) {
                if (rewarded) audioEngine.playSfx(SoundEffectType.STAR_EARNED)
                notifyChallengeFinished(profileId)
            }
        }
    }

    internal fun recordWordWriting(
        profileId: String,
        attemptId: String,
        wordId: String,
        stage: com.example.handwriting.HandwritingStage,
        result: com.example.handwriting.WordWritingResult,
        independent: Boolean,
        dictation: Boolean
    ) {
        viewModelScope.launch {
            val (recorded, rewarded) = repository.recordWordWriting(
                attemptId, wordId, stage, result, independent, dictation, profileId
            )
            if (recorded && repository.currentActiveProfileId == profileId) {
                audioEngine.playSfx(when {
                    rewarded -> SoundEffectType.STAR_EARNED
                    result.passed -> SoundEffectType.CORRECT
                    else -> SoundEffectType.GENTLE_RETRY
                })
                notifyChallengeFinished(profileId)
            }
        }
    }

    fun recordAttemptAndMaybeReward(
        attemptId: String,
        targetId: String,
        skillType: SkillType,
        activityType: ActivityType,
        isCorrect: Boolean,
        assistanceLevel: Int = 0,
        rawScore: Int? = null,
        linkedLetterChar: String? = null,
        rewardClaimKey: String? = null,
        starsToAward: Int = 0
    ) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch {
            val recorded = repository.recordLearningAttempt(
                input = AttemptInput(
                    attemptId = attemptId,
                    targetId = targetId,
                    skillType = skillType,
                    activityType = activityType,
                    isCorrect = isCorrect,
                    assistanceLevel = assistanceLevel,
                    rawScore = rawScore,
                    linkedLetterChar = linkedLetterChar
                ),
                profileId = targetPid
            )
            if (isCorrect) {
                val rewarded = if (recorded && rewardClaimKey != null && starsToAward > 0) {
                    repository.claimRewardOnce(rewardClaimKey, starsToAward, profileId = targetPid)
                } else {
                    false
                }
                if (repository.currentActiveProfileId == targetPid) {
                    if (rewarded) {
                        audioEngine.playSfx(SoundEffectType.STAR_EARNED)
                    } else {
                        audioEngine.playSfx(SoundEffectType.CORRECT)
                    }
                }
            } else if (repository.currentActiveProfileId == targetPid) {
                audioEngine.playSfx(SoundEffectType.GENTLE_RETRY)
            }
            notifyChallengeFinished(targetPid)
        }
    }

    fun recordTracingAttempt(
        letterChar: String,
        accuracy: Int,
        isSuccess: Boolean,
        usedDemo: Boolean,
        attemptId: String,
        claimKey: String
    ) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch {
            val activityType = if (usedDemo) ActivityType.TRACING_GUIDED else ActivityType.TRACING_VERIFY
            val recorded = repository.recordLearningAttempt(
                input = AttemptInput(
                    attemptId = attemptId,
                    targetId = letterChar,
                    skillType = SkillType.WRITING,
                    activityType = activityType,
                    isCorrect = isSuccess,
                    assistanceLevel = if (usedDemo) 1 else 0,
                    rawScore = accuracy
                ),
                profileId = targetPid
            )
            if (isSuccess && recorded) {
                val rewarded = repository.claimRewardOnce(claimKey, starsToAward = 5, profileId = targetPid)
                if (repository.currentActiveProfileId == targetPid) {
                    if (rewarded) {
                        audioEngine.playSfx(SoundEffectType.STAR_EARNED)
                    } else {
                        audioEngine.playSfx(SoundEffectType.CORRECT)
                    }
                }
            } else if (!isSuccess && repository.currentActiveProfileId == targetPid) {
                audioEngine.playSfx(SoundEffectType.GENTLE_RETRY)
            }
        }
    }

    fun recordAdvancedHandwritingAttempt(
        attemptId: String,
        evaluation: HandwritingEvaluationResult,
        assistanceUsed: Int
    ) {
        if (evaluation.stage == HandwritingStage.WATCH_AND_LEARN) return
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch {
            val (recorded, rewarded) = repository.recordHandwritingAttempt(
                attemptId = attemptId,
                evaluation = evaluation,
                assistanceUsed = assistanceUsed,
                profileId = targetPid
            )
            if (repository.currentActiveProfileId == targetPid) {
                if (evaluation.isAccepted) {
                    if (recorded && rewarded) {
                        audioEngine.playSfx(SoundEffectType.STAR_EARNED)
                    } else {
                        audioEngine.playSfx(SoundEffectType.CORRECT)
                    }
                } else {
                    audioEngine.playSfx(SoundEffectType.GENTLE_RETRY)
                }
            }
            notifyChallengeFinished(targetPid)
        }
    }

    fun completeGameSession(
        gameName: String,
        score: Int,
        earnedStars: Int,
        claimKey: String
    ) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch {
            val awarded = repository.recordGameSession(
                gameName = gameName,
                score = score,
                starsEarned = earnedStars,
                claimKey = claimKey,
                profileId = targetPid
            )
            if (awarded && repository.currentActiveProfileId == targetPid) {
                audioEngine.playSfx(SoundEffectType.CELEBRATION)
            }
            notifyChallengeFinished(targetPid)
        }
    }

    fun recordGameAttemptFull(record: GameAttemptRecord) {
        recordAttemptAndMaybeReward(
            attemptId = record.attemptId,
            targetId = record.targetId,
            skillType = record.skillType,
            activityType = record.activityType,
            isCorrect = record.isCorrect,
            assistanceLevel = record.assistanceLevel,
            linkedLetterChar = record.linkedLetterChar
        )
    }

    fun completeGameSessionResult(result: GameResult) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch {
            gamePreferencesRepository.clearSession(result.gameType, targetPid)
            val awarded = repository.recordGameSession(
                gameName = result.gameType.arabicTitle,
                score = result.score,
                starsEarned = result.earnedStars,
                claimKey = result.claimKey,
                profileId = targetPid
            )
            if (awarded && repository.currentActiveProfileId == targetPid) {
                audioEngine.playSfx(SoundEffectType.CELEBRATION)
            }
            notifyChallengeFinished(targetPid)
        }
    }

    fun saveGameSession(state: GameSessionState) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch {
            gamePreferencesRepository.saveSession(state, targetPid)
        }
    }

    fun clearGameSession(gameType: GameType) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch {
            gamePreferencesRepository.clearSession(gameType, targetPid)
        }
    }

    fun selectCarModel(model: CarModelStyle) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch { gamePreferencesRepository.setCarModel(model, targetPid) }
    }

    fun selectCarColor(color: CarColorStyle) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch { gamePreferencesRepository.setCarColor(color, targetPid) }
    }

    fun selectRacingEnvironment(env: RacingEnvironment) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch { gamePreferencesRepository.setRacingEnvironment(env, targetPid) }
    }

    fun selectBalloonShape(shape: BalloonShapeStyle) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch { gamePreferencesRepository.setBalloonShape(shape, targetPid) }
    }

    fun selectTrainTheme(theme: TrainThemeStyle) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch { gamePreferencesRepository.setTrainTheme(theme, targetPid) }
    }

    fun selectAdventureWorld(world: AdventureWorldTheme) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch { gamePreferencesRepository.setAdventureWorld(world, targetPid) }
    }

    fun selectAdventureHero(hero: AdventureHeroChoice) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch { gamePreferencesRepository.setAdventureHero(hero, targetPid) }
    }

    fun selectSpaceshipStyle(style: SpaceshipStyle) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch { gamePreferencesRepository.setSpaceshipStyle(style, targetPid) }
    }

    fun selectSpaceshipColor(color: SpaceshipColorStyle) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch { gamePreferencesRepository.setSpaceshipColor(color, targetPid) }
    }

    fun selectRescueEnvironment(env: RescueEnvironment) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch { gamePreferencesRepository.setRescueEnvironment(env, targetPid) }
    }

    fun recordRescuedAnimal(animalId: String, missionKindId: String) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch { gamePreferencesRepository.recordRescuedAnimal(animalId, missionKindId, targetPid) }
    }

    fun selectMemoryTheme(theme: MemoryTheme) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch { gamePreferencesRepository.setMemoryTheme(theme, targetPid) }
    }

    fun selectMemoryCardBack(back: MemoryCardBackStyle) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch { gamePreferencesRepository.setMemoryCardBack(back, targetPid) }
    }

    fun collectMemoryTreasure(treasureId: String) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch { gamePreferencesRepository.recordCollectedMemoryTreasure(treasureId, targetPid) }
    }

    fun selectFishingLake(lake: FishingLakeTheme) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch { gamePreferencesRepository.setFishingLake(lake, targetPid) }
    }

    fun selectFishingBoat(boat: FishingBoatStyle) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch { gamePreferencesRepository.setFishingBoat(boat, targetPid) }
    }

    fun selectFishingRod(rod: FishingRodStyle) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch { gamePreferencesRepository.setFishingRod(rod, targetPid) }
    }

    fun catchFishSpecies(speciesId: String) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch { gamePreferencesRepository.recordCaughtFishSpecies(speciesId, targetPid) }
    }

    fun saveCityState(cityState: CityWorldState) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch { gamePreferencesRepository.saveCityState(cityState, targetPid) }
    }

    fun awardCityBuildTokens(missionKey: String, tokens: Int) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch { gamePreferencesRepository.awardCityBuildTokens(missionKey, tokens, targetPid) }
    }

    fun selectIceCreamShopTheme(theme: IceCreamShopTheme) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch { gamePreferencesRepository.setIceCreamShopTheme(theme, targetPid) }
    }

    fun selectIceCreamContainer(container: IceCreamContainerStyle) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch { gamePreferencesRepository.setIceCreamContainer(container, targetPid) }
    }

    fun selectCustomerOutfit(outfit: CustomerOutfitStyle) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch { gamePreferencesRepository.setCustomerOutfit(outfit, targetPid) }
    }

    fun recordIceCreamOrderServed() {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch { gamePreferencesRepository.incrementIceCreamOrdersServed(targetPid) }
    }

    fun saveOrUpdateRobot(spec: SavedRobotSpec) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch { gamePreferencesRepository.saveOrUpdateRobot(spec, targetPid) }
    }

    fun setActiveRobot(spec: SavedRobotSpec) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch { gamePreferencesRepository.setActiveRobot(spec, targetPid) }
    }

    fun deleteSavedRobot(robotId: String) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch { gamePreferencesRepository.deleteSavedRobot(robotId, targetPid) }
    }

    fun saveReadingSession(
        roomId: ReadingRoomId,
        activityKey: String?,
        itemIndex: Int?
    ) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch {
            readingPreferencesRepository.saveRoomSession(roomId, activityKey, itemIndex, profileId = targetPid)
            repository.updateNavigationProgress("reading_castle:${roomId.id}", null, profileId = targetPid)
        }
    }

    fun recordReadingOutcome(
        roomId: ReadingRoomId,
        targetId: String,
        skillType: SkillType,
        activityType: ActivityType,
        isCorrect: Boolean,
        usedHint: Boolean,
        independentRead: Boolean,
        linkedLetterChar: String?,
        rewardClaimKey: String?,
        starsToAward: Int,
        completedStageKey: String?
    ) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch {
            val attemptId = "rc_${roomId.id}_${targetId}_${System.nanoTime()}"
            val assistanceLevel = if (usedHint) 2 else 0
            val recorded = repository.recordLearningAttempt(
                input = AttemptInput(
                    attemptId = attemptId,
                    targetId = targetId,
                    skillType = skillType,
                    activityType = activityType,
                    isCorrect = isCorrect,
                    assistanceLevel = assistanceLevel,
                    rawScore = if (isCorrect) (if (usedHint) 70 else 100) else 25,
                    linkedLetterChar = linkedLetterChar
                ),
                profileId = targetPid
            )
            readingPreferencesRepository.recordRoomOutcome(
                roomId = roomId,
                itemId = targetId,
                isCorrect = isCorrect,
                usedHint = usedHint,
                independentRead = independentRead,
                completedStageKey = completedStageKey,
                profileId = targetPid
            )
            if (isCorrect) {
                val rewarded = if (recorded && !usedHint && rewardClaimKey != null && starsToAward > 0) {
                    repository.claimRewardOnce(rewardClaimKey, starsToAward, profileId = targetPid)
                } else {
                    false
                }
                if (repository.currentActiveProfileId == targetPid) {
                    if (rewarded) {
                        audioEngine.playSfx(SoundEffectType.STAR_EARNED)
                    } else {
                        audioEngine.playSfx(SoundEffectType.CORRECT)
                    }
                }
            } else if (repository.currentActiveProfileId == targetPid) {
                audioEngine.playSfx(SoundEffectType.GENTLE_RETRY)
            }
            notifyChallengeFinished(targetPid)
        }
    }

    fun saveStoryPage(storyId: String, pageIndex: Int) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch {
            storyPreferencesRepository.saveStoryPage(storyId, pageIndex, profileId = targetPid)
            repository.updateNavigationProgress("stories", null, profileId = targetPid)
        }
    }

    fun setStoryReadingMode(storyId: String, mode: StoryReadingMode) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch {
            storyPreferencesRepository.setReadingMode(storyId, mode, profileId = targetPid)
        }
    }

    fun toggleFavoriteStory(storyId: String) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch {
            storyPreferencesRepository.toggleFavorite(storyId, profileId = targetPid)
            if (repository.currentActiveProfileId == targetPid) {
                audioEngine.playSfx(SoundEffectType.CLICK)
            }
        }
    }

    fun recordStoryWordTap(storyId: String, word: String, countsAsHint: Boolean) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch {
            if (countsAsHint) {
                storyPreferencesRepository.recordHintOrWordTap(storyId, word, profileId = targetPid)
            }
        }
    }

    fun recordStoryQuestionOutcome(
        attemptId: String,
        storyId: String,
        questionId: String,
        skillType: SkillType,
        activityType: ActivityType,
        isCorrect: Boolean,
        usedHint: Boolean,
        linkedLetterChar: String?,
        rewardClaimKey: String?,
        starsToAward: Int
    ) {
        val effectiveStars = if (isCorrect && !usedHint && rewardClaimKey != null) starsToAward else 0
        recordAttemptAndMaybeReward(
            attemptId = attemptId,
            targetId = "${storyId}_$questionId",
            skillType = skillType,
            activityType = activityType,
            isCorrect = isCorrect,
            assistanceLevel = if (usedHint) 2 else 0,
            rawScore = if (isCorrect) (if (usedHint) 70 else 100) else 25,
            linkedLetterChar = linkedLetterChar,
            rewardClaimKey = if (!usedHint) rewardClaimKey else null,
            starsToAward = effectiveStars
        )
    }

    fun completeStoryBook(
        story: StoryBookSpec,
        correctQuestionsCount: Int,
        totalQuestionsCount: Int,
        modeUsed: StoryReadingMode,
        hintsUsedInSession: Int
    ) {
        val targetPid = repository.currentActiveProfileId
        viewModelScope.launch {
            storyPreferencesRepository.recordStoryCompletion(
                story = story,
                correctQuestionsCount = correctQuestionsCount,
                totalQuestionsCount = totalQuestionsCount,
                modeUsed = modeUsed,
                hintsUsedInSession = hintsUsedInSession,
                profileId = targetPid
            )
            val bonusClaimed = repository.claimRewardOnce(
                claimKey = "story_complete_${story.id}",
                starsToAward = 5,
                profileId = targetPid
            )
            if (repository.currentActiveProfileId == targetPid) {
                if (bonusClaimed) {
                    audioEngine.playSfx(SoundEffectType.STAGE_COMPLETE)
                } else {
                    audioEngine.playSfx(SoundEffectType.CELEBRATION)
                }
            }
            notifyChallengeFinished(targetPid)
        }
    }

    override fun onCleared() {
        super.onCleared()
        learningActivityTracker.flushCurrentSession(markCompleted = false)
        educationalReportExporter.cleanupExportedCache()
        voiceRecorder.dispose()
        audioEngine.release()
    }
}
