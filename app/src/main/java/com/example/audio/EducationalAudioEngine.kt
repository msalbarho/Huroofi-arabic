package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.MediaPlayer
import android.os.Build
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.sin

class EducationalAudioEngine(
    private val context: Context,
    private val enableTts: Boolean = true,
    private val enableAudioHardware: Boolean = true
) : TextToSpeech.OnInitListener {

    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private var tts: TextToSpeech? = null
    @Volatile
    private var isTtsReady = false

    private var activeMediaPlayer: MediaPlayer? = null
    @Volatile
    private var activeMusicPlayer: MediaPlayer? = null
    private var activeInstructionJob: Job? = null
    private var musicLoopJob: Job? = null

    private var pausedClipId: String? = null
    private var pausedChannel: AudioChannel = AudioChannel.INSTRUCTIONAL
    private var pausedSpeechText: String? = null
    private var pausedRawResId: Int = 0
    private var pausedExpectedDurationMs: Long = 1400L
    private var pausedMissingStudioFile: Boolean = false

    private var focusRequest: AudioFocusRequest? = null
    @Volatile
    private var hasAudioFocus = false
    @Volatile
    private var isAppForegrounded = true
    @Volatile
    private var isPausedByFocusLoss = false

    private val sfxCache = ConcurrentHashMap<SoundEffectType, ByteArray>()

    private val _settings = MutableStateFlow(AudioSettingsState())
    val settings: StateFlow<AudioSettingsState> = _settings.asStateFlow()

    private val _ttsArabicStatus = MutableStateFlow(
        if (enableTts) TtsArabicStatus.UNINITIALIZED else TtsArabicStatus.DISABLED
    )
    val ttsArabicStatus: StateFlow<TtsArabicStatus> = _ttsArabicStatus.asStateFlow()

    private val _activeState = MutableStateFlow(
        ActiveAudioState(ttsStatus = _ttsArabicStatus.value)
    )
    val activeState: StateFlow<ActiveAudioState> = _activeState.asStateFlow()

    private val _isMusicDucked = MutableStateFlow(false)
    val isMusicDucked: StateFlow<Boolean> = _isMusicDucked.asStateFlow()

    private val _isMusicActivelyPlaying = MutableStateFlow(false)
    val isMusicActivelyPlaying: StateFlow<Boolean> = _isMusicActivelyPlaying.asStateFlow()

    private var currentUtteranceToken: Long = 0L

    /**
     * Playback ownership: the tag (normally the AppScreen on top of the stack) that was
     * current when the active instruction started. A screen leaving composition may only
     * stop audio it owns, so the outgoing screen of a Crossfade cannot silence the intro
     * clip that the incoming screen just started.
     */
    @Volatile
    private var activeOwnerTag: Any? = null

    /** Supplies the owner tag for new playback (set by the ViewModel). */
    @Volatile
    var ownerTagProvider: (() -> Any?)? = null

    /**
     * Last speech request that could not be voiced (no bundled clip and no offline Arabic
     * TTS). UI may show a gentle notice; the engine never reports it as "playing".
     */
    private val _speechUnavailableNotice = MutableStateFlow<String?>(null)
    val speechUnavailableNotice: StateFlow<String?> = _speechUnavailableNotice.asStateFlow()

    companion object {
        internal fun isLanguageSupportedResult(code: Int): Boolean =
            code == TextToSpeech.LANG_AVAILABLE ||
                code == TextToSpeech.LANG_COUNTRY_AVAILABLE ||
                code == TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE

        internal fun evaluateArabicTtsReadiness(
            onInitStatus: Int,
            primaryResult: Int,
            fallbackResult: Int?,
            voiceRequiresNetwork: Boolean?
        ): TtsArabicStatus {
            if (onInitStatus != TextToSpeech.SUCCESS) {
                return TtsArabicStatus.ENGINE_ERROR
            }
            val effectiveCode = when {
                isLanguageSupportedResult(primaryResult) -> primaryResult
                fallbackResult != null -> fallbackResult
                else -> primaryResult
            }
            if (isLanguageSupportedResult(effectiveCode)) {
                return if (voiceRequiresNetwork == true) {
                    TtsArabicStatus.READY_NETWORK_ONLY
                } else {
                    TtsArabicStatus.READY_OFFLINE
                }
            }
            return when (effectiveCode) {
                TextToSpeech.LANG_MISSING_DATA -> TtsArabicStatus.MISSING_LANGUAGE_DATA
                else -> TtsArabicStatus.UNSUPPORTED
            }
        }

        internal fun selectBestOfflineArabicVoice(voices: Iterable<Voice>?): Voice? {
            if (voices == null) return null
            val candidates = voices.filter { voice ->
                val lang = voice.locale?.language?.lowercase(Locale.ROOT)
                val notInstalled = TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED in (voice.features ?: emptySet())
                lang == "ar" && !voice.isNetworkConnectionRequired && !notInstalled
            }
            if (candidates.isEmpty()) return null
            return candidates.minWithOrNull(
                compareBy<Voice>(
                    { if (it.locale?.country.equals("SA", ignoreCase = true)) 0 else 1 },
                    { -it.quality },
                    { it.latency },
                    { it.name ?: "" }
                )
            )
        }
    }

    private val focusChangeListener = AudioManager.OnAudioFocusChangeListener { change ->
        when (change) {
            AudioManager.AUDIOFOCUS_LOSS -> {
                hasAudioFocus = false
                isPausedByFocusLoss = true
                stopInstructionalAudio()
                stopBackgroundMusic()
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                isPausedByFocusLoss = true
                stopInstructionalAudio()
                stopBackgroundMusic()
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                _isMusicDucked.value = true
                updateMusicPlayerVolume()
            }
            AudioManager.AUDIOFOCUS_GAIN -> {
                isPausedByFocusLoss = false
                hasAudioFocus = true
                _isMusicDucked.value = _activeState.value.isPlayingInstruction
                updateMusicPlayerVolume()
                syncMusicPlayback()
            }
        }
    }

    init {
        if (enableTts) {
            try {
                tts = TextToSpeech(appContext, this)
            } catch (e: Exception) {
                Log.w("EducationalAudioEngine", "TTS unavailable on device", e)
                _ttsArabicStatus.value = TtsArabicStatus.ENGINE_ERROR
                _activeState.value = _activeState.value.copy(ttsStatus = TtsArabicStatus.ENGINE_ERROR)
            }
        }
    }

    override fun onInit(status: Int) {
        isTtsReady = false
        if (status != TextToSpeech.SUCCESS) {
            _ttsArabicStatus.value = TtsArabicStatus.ENGINE_ERROR
            _activeState.value = _activeState.value.copy(ttsStatus = TtsArabicStatus.ENGINE_ERROR)
            return
        }
        try {
            val bestOfflineVoice = try {
                selectBestOfflineArabicVoice(tts?.voices)
            } catch (_: Exception) {
                null
            }
            val primary: Int
            val fallback: Int?
            if (bestOfflineVoice != null) {
                val voiceResult = tts?.setVoice(bestOfflineVoice) ?: TextToSpeech.ERROR
                val localeResult = bestOfflineVoice.locale?.let { tts?.setLanguage(it) }
                    ?: TextToSpeech.LANG_AVAILABLE
                primary = if (voiceResult == TextToSpeech.SUCCESS) localeResult else (tts?.setLanguage(Locale("ar")) ?: TextToSpeech.LANG_NOT_SUPPORTED)
                fallback = if (!isLanguageSupportedResult(primary)) {
                    tts?.setLanguage(Locale.forLanguageTag("ar-SA"))
                } else {
                    null
                }
            } else {
                primary = tts?.setLanguage(Locale("ar")) ?: TextToSpeech.LANG_NOT_SUPPORTED
                fallback = if (!isLanguageSupportedResult(primary)) {
                    tts?.setLanguage(Locale.forLanguageTag("ar-SA"))
                } else {
                    null
                }
            }
            val activeVoice = try {
                tts?.voice ?: bestOfflineVoice
            } catch (_: Exception) {
                bestOfflineVoice
            }
            val voiceRequiresNetwork = activeVoice?.isNetworkConnectionRequired
            val evaluatedStatus = evaluateArabicTtsReadiness(
                onInitStatus = status,
                primaryResult = primary,
                fallbackResult = fallback,
                voiceRequiresNetwork = voiceRequiresNetwork
            )
            _ttsArabicStatus.value = evaluatedStatus
            if (evaluatedStatus == TtsArabicStatus.READY_OFFLINE) {
                tts?.setPitch(1.12f)
                tts?.setSpeechRate(0.84f)
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {}
                    override fun onDone(utteranceId: String?) {
                        val expected = "HuroofiUtterance_$currentUtteranceToken"
                        if (utteranceId == expected) {
                            markInstructionFinished()
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        val expected = "HuroofiUtterance_$currentUtteranceToken"
                        if (utteranceId == expected) {
                            markInstructionFinished()
                        }
                    }
                })
                isTtsReady = true
            } else {
                Log.w("EducationalAudioEngine", "Arabic offline TTS unavailable: $evaluatedStatus")
            }
            _activeState.value = _activeState.value.copy(ttsStatus = evaluatedStatus)
        } catch (e: Exception) {
            Log.w("EducationalAudioEngine", "Failed configuring Arabic TTS", e)
            _ttsArabicStatus.value = TtsArabicStatus.ENGINE_ERROR
            _activeState.value = _activeState.value.copy(ttsStatus = TtsArabicStatus.ENGINE_ERROR)
        }
    }

    fun isOfflineArabicReadyForClip(clipId: String?): Boolean {
        return AudioCatalog.resolvePlaybackTier(appContext, clipId, _ttsArabicStatus.value) != AudioPlaybackTier.UNAVAILABLE
    }

    fun updateSettings(newSettings: AudioSettingsState) {
        val previousGentle = _settings.value.gentleSoundMode
        _settings.value = newSettings
        if (previousGentle != newSettings.gentleSoundMode) {
            sfxCache.clear()
        }
        val activeClipChannel = _activeState.value.currentClipId?.let { AudioCatalog.getClip(it)?.channel }
        if (!newSettings.instructionalEnabled && !newSettings.characterEnabled) {
            stopInstructionalAudio()
        } else if (!newSettings.instructionalEnabled && activeClipChannel == AudioChannel.INSTRUCTIONAL) {
            stopInstructionalAudio()
        } else if (!newSettings.characterEnabled && activeClipChannel == AudioChannel.CHARACTER) {
            stopInstructionalAudio()
        }
        updateMusicPlayerVolume()
        syncMusicPlayback()
    }

    fun playClip(clipId: String, fallbackSpeechText: String? = null) {
        val spec = AudioCatalog.getClip(clipId)
        val channel = spec?.channel ?: AudioChannel.INSTRUCTIONAL
        if (!isChannelEnabled(channel)) return

        val spokenText = spec?.arabicScriptWithTashkeel ?: fallbackSpeechText ?: return
        val rawName = spec?.rawResourceName ?: ""
        val rawResId = if (rawName.isNotBlank()) AudioCatalog.resolveRawResourceId(appContext, rawName) else 0
        val isMissingStudioFile = (spec?.isCriticalArticulation == true && rawResId == 0)

        startExclusiveInstructionJob {
            playSingleUnitInternal(
                clipId = clipId,
                channel = channel,
                rawResId = rawResId,
                speechText = spokenText,
                expectedDurationMs = spec?.expectedDurationMs ?: 1400L,
                isMissingStudioFile = isMissingStudioFile
            )
        }
    }

    fun playClipSequence(clipIds: List<String>) {
        if (clipIds.isEmpty()) return
        startExclusiveInstructionJob {
            for (clipId in clipIds) {
                if (!coroutineContext[Job]!!.isActive) break
                val spec = AudioCatalog.getClip(clipId) ?: continue
                if (!isChannelEnabled(spec.channel)) continue
                val rawResId = AudioCatalog.resolveRawResourceId(appContext, spec.rawResourceName)
                val waitMs = playSingleUnitInternal(
                    clipId = clipId,
                    channel = spec.channel,
                    rawResId = rawResId,
                    speechText = spec.arabicScriptWithTashkeel,
                    expectedDurationMs = spec.expectedDurationMs,
                    isMissingStudioFile = (spec.isCriticalArticulation && rawResId == 0),
                    finishOnCompletion = false
                )
                delay(waitMs.coerceIn(250L, 4500L))
            }
            if (_activeState.value.isPlayingInstruction && !_activeState.value.isPaused) {
                releaseActiveMediaPlayer()
                markInstructionFinished()
            }
        }
    }

    /**
     * Speaks [text]. Resolution order:
     *  1. explicit [clipId] that exists in the catalog (never overridden);
     *  2. a bundled local clip whose text matches exactly (or by word-final tanween only,
     *     when unique) within [context] - see AudioCatalog.resolveSpeechClipForText;
     *  3. that clip is played through MediaPlayer;
     *  4. offline Arabic TTS only when no clip exists;
     *  5. with neither, a gentle "unavailable" state is published - never a fake "playing".
     */
    fun speakInstructionText(
        text: String,
        channel: AudioChannel = AudioChannel.INSTRUCTIONAL,
        clipId: String? = null,
        context: SpeechTextContext = SpeechTextContext.ANY
    ) {
        if (text.isBlank() || !isChannelEnabled(channel)) return
        val explicitSpec = clipId?.let { AudioCatalog.getClip(it) }
        val resolvedSpec = explicitSpec ?: AudioCatalog.resolveSpeechClipForText(text, context) { id ->
            val candidate = AudioCatalog.getClip(id)
            candidate != null && AudioCatalog.resolveRawResourceId(appContext, candidate.rawResourceName) != 0
        }?.let { AudioCatalog.getClip(it.clipId) }
        val effectiveClipId = explicitSpec?.id ?: resolvedSpec?.id ?: clipId
        val rawResId = resolvedSpec?.let { AudioCatalog.resolveRawResourceId(appContext, it.rawResourceName) } ?: 0
        val isMissingStudioFile = (resolvedSpec?.isCriticalArticulation == true && rawResId == 0)
        // When a recorded clip answers the request, speak its own script if TTS is ever needed.
        val speechText = if (rawResId != 0 && resolvedSpec != null) resolvedSpec.arabicScriptWithTashkeel else text
        val expectedMs = if (rawResId != 0 && resolvedSpec != null) {
            resolvedSpec.expectedDurationMs
        } else {
            estimateSpeechDurationMs(text)
        }

        startExclusiveInstructionJob {
            playSingleUnitInternal(
                clipId = effectiveClipId,
                channel = channel,
                rawResId = rawResId,
                speechText = speechText,
                expectedDurationMs = expectedMs,
                isMissingStudioFile = isMissingStudioFile
            )
        }
    }

    /**
     * Plays several parts in order (e.g. a recorded game instruction followed by a dynamic
     * prompt). Each part uses the same resolution order as [speakInstructionText]; parts that
     * have neither a clip nor offline TTS are skipped and reported via speechUnavailableNotice.
     */
    fun speakSegments(segments: List<SpeechSegment>, channel: AudioChannel = AudioChannel.INSTRUCTIONAL) {
        val parts = segments.filter { it.text.isNotBlank() || it.clipId != null }
        if (parts.isEmpty() || !isChannelEnabled(channel)) return
        if (parts.size == 1) {
            val only = parts.first()
            val onlySpec = only.clipId?.let { AudioCatalog.getClip(it) }
            val onlyText = only.text.ifBlank { onlySpec?.arabicScriptWithTashkeel ?: "" }
            speakInstructionText(onlyText, channel, only.clipId, only.context)
            return
        }
        startExclusiveInstructionJob {
            for (segment in parts) {
                if (!coroutineContext[Job]!!.isActive) break
                val explicitSpec = segment.clipId?.let { AudioCatalog.getClip(it) }
                val spec = explicitSpec ?: AudioCatalog.resolveSpeechClipForText(segment.text, segment.context) { id ->
                    val candidate = AudioCatalog.getClip(id)
                    candidate != null && AudioCatalog.resolveRawResourceId(appContext, candidate.rawResourceName) != 0
                }?.let { AudioCatalog.getClip(it.clipId) }
                val rawResId = spec?.let { AudioCatalog.resolveRawResourceId(appContext, it.rawResourceName) } ?: 0
                val text = when {
                    rawResId != 0 && spec != null -> spec.arabicScriptWithTashkeel
                    segment.text.isNotBlank() -> segment.text
                    else -> spec?.arabicScriptWithTashkeel ?: continue
                }
                val waitMs = playSingleUnitInternal(
                    clipId = spec?.id ?: segment.clipId,
                    channel = channel,
                    rawResId = rawResId,
                    speechText = text,
                    expectedDurationMs = if (rawResId != 0 && spec != null) spec.expectedDurationMs else estimateSpeechDurationMs(text),
                    isMissingStudioFile = (spec?.isCriticalArticulation == true && rawResId == 0),
                    finishOnCompletion = false
                )
                delay(waitMs.coerceIn(250L, 6000L))
            }
            if (_activeState.value.isPlayingInstruction && !_activeState.value.isPaused) {
                releaseActiveMediaPlayer()
                markInstructionFinished()
            }
        }
    }

    fun pauseInstructionalAudio() {
        val current = _activeState.value
        if (!current.isPlayingInstruction || current.isPaused) return
        activeInstructionJob?.cancel()
        activeInstructionJob = null
        currentUtteranceToken++
        val mp = activeMediaPlayer
        if (mp != null) {
            try {
                if (mp.isPlaying) mp.pause()
            } catch (_: Exception) {}
        } else {
            try {
                tts?.stop()
            } catch (_: Exception) {}
        }
        _activeState.value = current.copy(
            isPlayingInstruction = false,
            isPaused = true
        )
        _isMusicDucked.value = false
        updateMusicPlayerVolume()
    }

    fun resumeInstructionalAudio() {
        val current = _activeState.value
        if (!current.isPaused) return
        val channel = pausedChannel
        if (!isChannelEnabled(channel)) {
            stopInstructionalAudio()
            return
        }
        val mp = activeMediaPlayer
        if (mp != null) {
            requestTransientAudioFocus()
            _isMusicDucked.value = true
            updateMusicPlayerVolume()
            try {
                mp.start()
                _activeState.value = current.copy(
                    isPlayingInstruction = true,
                    isPaused = false
                )
                return
            } catch (_: Exception) {
                releaseActiveMediaPlayer()
            }
        }
        val text = pausedSpeechText ?: current.currentArabicText ?: return
        val clipId = pausedClipId ?: current.currentClipId
        val rawResId = pausedRawResId
        val expectedMs = pausedExpectedDurationMs
        val missingStudio = pausedMissingStudioFile
        startExclusiveInstructionJob {
            playSingleUnitInternal(
                clipId = clipId,
                channel = channel,
                rawResId = rawResId,
                speechText = text,
                expectedDurationMs = expectedMs,
                isMissingStudioFile = missingStudio
            )
        }
    }

    private fun startExclusiveInstructionJob(block: suspend kotlinx.coroutines.CoroutineScope.() -> Unit) {
        stopInstructionalAudioInternal(clearState = false)
        activeOwnerTag = try {
            ownerTagProvider?.invoke()
        } catch (_: Exception) {
            null
        }
        if (!requestTransientAudioFocus()) {
            // Proceed cautiously if AudioManager unavailable (e.g., headless unit test)
            if (audioManager != null && isPausedByFocusLoss) return
        }
        _isMusicDucked.value = true
        updateMusicPlayerVolume()
        activeInstructionJob = scope.launch(block = block)
    }

    private suspend fun playSingleUnitInternal(
        clipId: String?,
        channel: AudioChannel,
        rawResId: Int,
        speechText: String,
        expectedDurationMs: Long,
        isMissingStudioFile: Boolean,
        finishOnCompletion: Boolean = true
    ): Long {
        val currentSettings = _settings.value
        val rawVolume = when (channel) {
            AudioChannel.CHARACTER -> currentSettings.characterVolume
            else -> currentSettings.instructionalVolume
        }.coerceIn(0f, 1f)
        val volume = if (currentSettings.gentleSoundMode) {
            (rawVolume * 0.78f).coerceIn(0f, 0.72f)
        } else {
            rawVolume
        }

        val currentTtsStatus = _ttsArabicStatus.value
        val playbackTier = AudioCatalog.resolvePlaybackTier(appContext, clipId, currentTtsStatus)
        val ttsReadyNow = enableTts && isTtsReady && tts != null
        val playbackVerified = (rawResId != 0 && enableAudioHardware) || ttsReadyNow
        val reason = if (playbackVerified) null else currentTtsStatus.labelAr

        pausedClipId = clipId
        pausedChannel = channel
        pausedSpeechText = speechText
        pausedRawResId = rawResId
        pausedExpectedDurationMs = expectedDurationMs
        pausedMissingStudioFile = isMissingStudioFile

        _activeState.value = ActiveAudioState(
            currentClipId = clipId,
            isPlayingInstruction = true,
            isPaused = false,
            usedTtsFallback = (rawResId == 0 || playbackTier == AudioPlaybackTier.LOCAL_OFFLINE_TTS),
            playbackTier = playbackTier,
            missingStudioAssetClipId = if (isMissingStudioFile) clipId else null,
            currentArabicText = speechText,
            audioPlaybackVerified = playbackVerified,
            ttsStatus = currentTtsStatus,
            unavailableReason = reason
        )

        if (rawResId != 0 && enableAudioHardware) {
            // Never leak the previous unit's player (sequences call this repeatedly).
            releaseActiveMediaPlayer()
            val mp = try {
                MediaPlayer.create(appContext, rawResId)
            } catch (e: Exception) {
                Log.w("EducationalAudioEngine", "Failed creating MediaPlayer for $clipId", e)
                null
            }
            if (mp != null) {
                activeMediaPlayer = mp
                val duration = mp.duration.toLong().takeIf { it > 0L } ?: expectedDurationMs
                mp.setVolume(volume, volume)
                mp.setOnCompletionListener { finished ->
                    if (activeMediaPlayer === finished) {
                        releaseActiveMediaPlayer()
                        if (finishOnCompletion) markInstructionFinished()
                    } else {
                        try {
                            finished.release()
                        } catch (_: Exception) {}
                    }
                }
                mp.setOnErrorListener { failed, _, _ ->
                    if (activeMediaPlayer === failed) {
                        releaseActiveMediaPlayer()
                        if (finishOnCompletion) markInstructionFinished()
                    } else {
                        try {
                            failed.release()
                        } catch (_: Exception) {}
                    }
                    true
                }
                mp.start()
                _speechUnavailableNotice.value = null
                return duration
            }
        }

        if (rawResId == 0 && !ttsReadyNow) {
            // Neither a bundled clip nor offline Arabic TTS can voice this text: publish an
            // honest, non-playing state instead of pretending the instruction is playing.
            Log.i("EducationalAudioEngine", "No local clip or offline Arabic TTS for clip=$clipId")
            _speechUnavailableNotice.value = speechText
            _activeState.value = ActiveAudioState(
                currentClipId = clipId,
                isPlayingInstruction = false,
                isPaused = false,
                usedTtsFallback = false,
                playbackTier = AudioPlaybackTier.UNAVAILABLE,
                missingStudioAssetClipId = if (isMissingStudioFile) clipId else null,
                currentArabicText = speechText,
                audioPlaybackVerified = false,
                ttsStatus = currentTtsStatus,
                unavailableReason = currentTtsStatus.labelAr
            )
            pausedClipId = null
            pausedSpeechText = null
            pausedRawResId = 0
            _isMusicDucked.value = false
            updateMusicPlayerVolume()
            return 250L
        }
        _speechUnavailableNotice.value = null

        // Honest TTS fallback when studio OGG/AAC asset is not bundled yet
        val token = ++currentUtteranceToken
        if (enableTts && isTtsReady && tts != null) {
            try {
                tts?.setPitch(if (currentSettings.gentleSoundMode) 1.04f else 1.12f)
                val params = android.os.Bundle().apply {
                    putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume)
                }
                tts?.speak(speechText, TextToSpeech.QUEUE_FLUSH, params, "HuroofiUtterance_$token")
            } catch (e: Exception) {
                Log.w("EducationalAudioEngine", "TTS speak failed", e)
            }
        }
        val estimatedMs = expectedDurationMs.coerceAtLeast(estimateSpeechDurationMs(speechText))
        scope.launch {
            delay(estimatedMs)
            if (currentUtteranceToken == token && activeMediaPlayer == null && !_activeState.value.isPaused) {
                markInstructionFinished()
            }
        }
        return estimatedMs
    }

    private fun estimateSpeechDurationMs(text: String): Long {
        return (750L + text.length * 42L).coerceIn(900L, 4200L)
    }

    fun stopInstructionalAudio() {
        stopInstructionalAudioInternal(clearState = true)
    }

    /**
     * Stops instructional audio only if it was started while [owner] was the active owner
     * (or if nothing owns the current playback). Used by screens' onDispose so that a
     * screen fading out cannot cut off audio started by the screen fading in.
     */
    fun stopInstructionalAudioIfOwnedBy(owner: Any?) {
        val active = activeOwnerTag
        if (owner != null && active != null && active != owner) return
        stopInstructionalAudio()
    }

    fun clearSpeechUnavailableNotice() {
        _speechUnavailableNotice.value = null
    }

    private fun stopInstructionalAudioInternal(clearState: Boolean) {
        activeInstructionJob?.cancel()
        activeInstructionJob = null
        currentUtteranceToken++
        releaseActiveMediaPlayer()
        try {
            tts?.stop()
        } catch (_: Exception) {}
        if (clearState) {
            activeOwnerTag = null
            pausedClipId = null
            pausedSpeechText = null
            pausedRawResId = 0
            markInstructionFinished()
        }
    }

    private fun releaseActiveMediaPlayer() {
        val mp = activeMediaPlayer ?: return
        activeMediaPlayer = null
        try {
            if (mp.isPlaying) mp.stop()
        } catch (_: Exception) {}
        try {
            mp.release()
        } catch (_: Exception) {}
    }

    private fun markInstructionFinished() {
        pausedClipId = null
        pausedSpeechText = null
        pausedRawResId = 0
        _activeState.value = ActiveAudioState(
            currentClipId = null,
            isPlayingInstruction = false,
            isPaused = false,
            usedTtsFallback = false,
            playbackTier = AudioPlaybackTier.UNAVAILABLE,
            missingStudioAssetClipId = null,
            currentArabicText = null,
            audioPlaybackVerified = false,
            ttsStatus = _ttsArabicStatus.value,
            unavailableReason = null
        )
        _isMusicDucked.value = false
        updateMusicPlayerVolume()
    }

    fun playSfx(type: SoundEffectType) {
        val currentSettings = _settings.value
        if (!currentSettings.sfxEnabled || currentSettings.sfxVolume <= 0.01f) return
        if (!enableAudioHardware) return

        scope.launch {
            val gentle = currentSettings.gentleSoundMode
            val vol = if (gentle) {
                (currentSettings.sfxVolume * 0.65f).coerceIn(0f, 0.55f)
            } else {
                currentSettings.sfxVolume.coerceIn(0f, 1f)
            }
            val rawResId = AudioCatalog.resolveRawResourceId(appContext, AudioCatalog.rawNameForSfx(type))
            if (rawResId != 0) {
                val mp = try {
                    MediaPlayer.create(appContext, rawResId)
                } catch (_: Exception) {
                    null
                }
                if (mp != null) {
                    try {
                        mp.setVolume(vol, vol)
                        mp.setOnCompletionListener { player ->
                            try {
                                player.release()
                            } catch (_: Exception) {}
                        }
                        mp.setOnErrorListener { player, _, _ ->
                            try {
                                player.release()
                            } catch (_: Exception) {}
                            true
                        }
                        mp.start()
                        return@launch
                    } catch (_: Exception) {
                        try {
                            mp.release()
                        } catch (_: Exception) {}
                    }
                }
            }
            when (type) {
                SoundEffectType.CLICK -> playGentleTone(580.0, 40L, 0.35f * vol, type)
                SoundEffectType.NAVIGATE -> playGentleTone(660.0, 50L, 0.32f * vol, type)
                SoundEffectType.HINT -> playGentleTone(523.25, 95L, 0.35f * vol, type)
                SoundEffectType.JUMP -> playPitchSweep(420.0, 760.0, 85L, 0.38f * vol)
                SoundEffectType.BALLOON_POP -> playPitchSweep(780.0, 210.0, 68L, 0.42f * vol)
                SoundEffectType.CAR_ENGINE -> playPitchSweep(180.0, 310.0, 110L, 0.25f * vol)
                SoundEffectType.TRAIN_CHUG -> {
                    playGentleTone(440.0, 70L, 0.35f * vol)
                    playGentleTone(554.37, 90L, 0.35f * vol)
                }
                SoundEffectType.CORRECT -> {
                    playGentleTone(523.25, 55L, 0.35f * vol)
                    playGentleTone(659.25, 65L, 0.40f * vol)
                    playGentleTone(783.99, 95L, 0.45f * vol)
                }
                SoundEffectType.STAR_EARNED -> {
                    playGentleTone(783.99, 50L, 0.38f * vol)
                    playGentleTone(987.77, 60L, 0.42f * vol)
                    playGentleTone(1174.66, 110L, 0.46f * vol)
                }
                SoundEffectType.STAGE_COMPLETE,
                SoundEffectType.CELEBRATION -> {
                    val notes = listOf(523.25, 659.25, 783.99, 1046.50)
                    val durs = listOf(75L, 75L, 95L, 190L)
                    for (i in notes.indices) {
                        playGentleTone(notes[i], durs[i], 0.42f * vol)
                    }
                }
                SoundEffectType.GENTLE_RETRY -> {
                    // Warm soft wooden marimba double tap, never a harsh buzzer
                    playGentleTone(392.0, 65L, 0.28f * vol)
                    playGentleTone(349.23, 85L, 0.25f * vol)
                }
                SoundEffectType.CARD_FLIP -> playPitchSweep(460.0, 740.0, 55L, 0.30f * vol)
                SoundEffectType.WATER_SPLASH -> {
                    playPitchSweep(680.0, 290.0, 85L, 0.34f * vol)
                    playPitchSweep(410.0, 780.0, 65L, 0.28f * vol)
                }
                SoundEffectType.WOOD_SNAP -> {
                    playGentleTone(310.0, 45L, 0.36f * vol)
                    playGentleTone(480.0, 45L, 0.32f * vol)
                }
                SoundEffectType.DOOR_OPEN -> playPitchSweep(280.0, 590.0, 120L, 0.34f * vol)
                SoundEffectType.ANIMAL_HAPPY -> {
                    playGentleTone(587.33, 60L, 0.36f * vol)
                    playGentleTone(783.99, 75L, 0.40f * vol)
                    playGentleTone(987.77, 100L, 0.42f * vol)
                }
                SoundEffectType.BUILD_PLACE -> {
                    playGentleTone(260.0, 50L, 0.38f * vol)
                    playGentleTone(392.0, 65L, 0.36f * vol)
                }
                SoundEffectType.TREE_PLANT -> {
                    playPitchSweep(360.0, 640.0, 95L, 0.34f * vol)
                }
                SoundEffectType.SCOOP_PLOP -> {
                    playPitchSweep(490.0, 290.0, 65L, 0.38f * vol)
                    playGentleTone(587.33, 45L, 0.30f * vol)
                }
                SoundEffectType.TOPPING_SPARKLE -> {
                    playGentleTone(784.0, 45L, 0.30f * vol)
                    playGentleTone(1046.5, 65L, 0.32f * vol)
                }
                SoundEffectType.ROBOT_PART_SNAP -> {
                    playGentleTone(340.0, 35L, 0.35f * vol)
                    playGentleTone(680.0, 50L, 0.34f * vol)
                }
                SoundEffectType.ROBOT_POWER_UP -> {
                    playPitchSweep(300.0, 880.0, 140L, 0.36f * vol)
                    playGentleTone(1046.5, 95L, 0.36f * vol)
                }
            }
        }
    }

    private suspend fun playGentleTone(
        frequencyHz: Double,
        durationMs: Long,
        volume: Float,
        cacheKey: SoundEffectType? = null
    ) {
        try {
            val sampleRate = 22050
            val pcm = if (cacheKey != null) {
                sfxCache.getOrPut(cacheKey) { buildTonePcm(sampleRate, frequencyHz, durationMs, 1.0f) }
            } else {
                buildTonePcm(sampleRate, frequencyHz, durationMs, 1.0f)
            }
            playPcmBuffer(sampleRate, pcm, volume, durationMs, AudioAttributes.USAGE_GAME)
        } catch (_: Exception) {}
    }

    private suspend fun playPitchSweep(
        startFreq: Double,
        endFreq: Double,
        durationMs: Long,
        volume: Float
    ) {
        try {
            val sampleRate = 22050
            val numSamples = (sampleRate * (durationMs / 1000.0)).toInt().coerceAtLeast(1)
            val gentle = _settings.value.gentleSoundMode
            val attackSamples = (numSamples * if (gentle) 0.22 else 0.06).toInt().coerceAtLeast(1)
            val pcm = ByteArray(2 * numSamples)
            var phase = 0.0
            for (i in 0 until numSamples) {
                val p = i.toDouble() / numSamples
                val f = startFreq + (endFreq - startFreq) * p
                val attackEnv = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
                val env = (1.0 - p) * attackEnv
                phase += 2.0 * Math.PI * f / sampleRate
                val s = (sin(phase) * 32767.0 * env).toInt().toShort()
                pcm[2 * i] = (s.toInt() and 0x00ff).toByte()
                pcm[2 * i + 1] = ((s.toInt() and 0xff00) ushr 8).toByte()
            }
            playPcmBuffer(sampleRate, pcm, volume, durationMs, AudioAttributes.USAGE_GAME)
        } catch (_: Exception) {}
    }

    private fun buildTonePcm(
        sampleRate: Int,
        frequencyHz: Double,
        durationMs: Long,
        scale: Float
    ): ByteArray {
        val numSamples = (sampleRate * (durationMs / 1000.0)).toInt().coerceAtLeast(1)
        val generated = ByteArray(2 * numSamples)
        val attackFraction = if (_settings.value.gentleSoundMode) 0.24 else 0.12
        val attack = (numSamples * attackFraction).toInt().coerceAtLeast(1)
        val decay = (numSamples * 0.45).toInt().coerceAtLeast(1)
        for (i in 0 until numSamples) {
            val env = when {
                i < attack -> i.toDouble() / attack
                i > numSamples - decay -> (numSamples - i).toDouble() / decay
                else -> 1.0
            }
            val sinVal = sin(2.0 * Math.PI * i * frequencyHz / sampleRate)
            val sample = (sinVal * 32767.0 * scale * env).toInt().toShort()
            generated[2 * i] = (sample.toInt() and 0x00ff).toByte()
            generated[2 * i + 1] = ((sample.toInt() and 0xff00) ushr 8).toByte()
        }
        return generated
    }

    private suspend fun playPcmBuffer(
        sampleRate: Int,
        pcm: ByteArray,
        volume: Float,
        durationMs: Long,
        usage: Int
    ) {
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(pcm.size)
        val bufSize = maxOf(pcm.size, minBuf)
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(usage)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(bufSize)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        try {
            track.write(pcm, 0, pcm.size)
            track.setVolume(volume.coerceIn(0f, 1f))
            track.play()
            delay(durationMs + 15L)
        } finally {
            try {
                track.stop()
            } catch (_: Exception) {}
            try {
                track.release()
            } catch (_: Exception) {}
        }
    }

    fun onAppBackgrounded() {
        isAppForegrounded = false
        stopInstructionalAudio()
        stopBackgroundMusic()
        abandonAudioFocus()
    }

    fun onAppForegrounded() {
        isAppForegrounded = true
        isPausedByFocusLoss = false
        syncMusicPlayback()
    }

    private fun computeEffectiveMusicVolume(): Float {
        val s = _settings.value
        val musicCap = if (s.gentleSoundMode) 0.22f else 0.35f
        val baseVol = s.musicVolume.coerceIn(0f, musicCap)
        val duckFactor = if (_isMusicDucked.value) 0.15f else 1.0f
        return (baseVol * duckFactor).coerceIn(0f, musicCap)
    }

    private fun updateMusicPlayerVolume() {
        val mp = activeMusicPlayer ?: return
        val effVol = computeEffectiveMusicVolume()
        try {
            mp.setVolume(effVol, effVol)
        } catch (_: Exception) {}
    }

    private fun syncMusicPlayback() {
        val current = _settings.value
        val shouldPlayMusic = current.musicEnabled &&
            current.musicVolume > 0.01f &&
            isAppForegrounded &&
            !isPausedByFocusLoss

        if (!shouldPlayMusic) {
            stopBackgroundMusic()
            return
        }

        _isMusicActivelyPlaying.value = true
        if (!enableAudioHardware) return

        if (activeMusicPlayer != null) {
            updateMusicPlayerVolume()
            return
        }

        val musicResId = AudioCatalog.resolveRawResourceId(appContext, AudioCatalog.AMBIENT_MUSIC_CLIP_ID)
        if (musicResId != 0) {
            val mp = try {
                MediaPlayer.create(appContext, musicResId)
            } catch (_: Exception) {
                null
            }
            if (mp != null) {
                try {
                    mp.isLooping = true
                    val effVol = computeEffectiveMusicVolume()
                    mp.setVolume(effVol, effVol)
                    mp.setOnErrorListener { _, _, _ ->
                        stopBackgroundMusic()
                        true
                    }
                    activeMusicPlayer = mp
                    mp.start()
                    return
                } catch (_: Exception) {
                    try {
                        mp.release()
                    } catch (_: Exception) {}
                    activeMusicPlayer = null
                }
            }
        }

        if (musicLoopJob?.isActive == true) return
        musicLoopJob = scope.launch {
            val softMelody = listOf(261.63, 329.63, 392.00, 329.63, 293.66, 392.00, 329.63, 261.63)
            var idx = 0
            while (isActive && _settings.value.musicEnabled && isAppForegrounded && !isPausedByFocusLoss) {
                val effVol = computeEffectiveMusicVolume()
                if (effVol > 0.01f) {
                    val sampleRate = 16000
                    val pcm = buildTonePcm(sampleRate, softMelody[idx % softMelody.size], 550L, 0.30f)
                    try {
                        playPcmBuffer(sampleRate, pcm, effVol, 550L, AudioAttributes.USAGE_GAME)
                    } catch (_: Exception) {
                        delay(600L)
                    }
                } else {
                    delay(400L)
                }
                idx++
                delay(220L)
            }
            _isMusicActivelyPlaying.value = false
        }
    }

    private fun stopBackgroundMusic() {
        musicLoopJob?.cancel()
        musicLoopJob = null
        val mp = activeMusicPlayer
        activeMusicPlayer = null
        if (mp != null) {
            try {
                if (mp.isPlaying) mp.stop()
            } catch (_: Exception) {}
            try {
                mp.release()
            } catch (_: Exception) {}
        }
        _isMusicActivelyPlaying.value = false
    }

    private fun isChannelEnabled(channel: AudioChannel): Boolean {
        val s = _settings.value
        return when (channel) {
            AudioChannel.INSTRUCTIONAL -> s.instructionalEnabled
            AudioChannel.CHARACTER -> s.characterEnabled
            AudioChannel.SFX -> s.sfxEnabled
            AudioChannel.MUSIC -> s.musicEnabled
        }
    }

    private fun requestTransientAudioFocus(): Boolean {
        val am = audioManager ?: return true
        return try {
            val result = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
                val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                    .setAudioAttributes(attrs)
                    .setOnAudioFocusChangeListener(focusChangeListener)
                    .build()
                focusRequest = req
                am.requestAudioFocus(req)
            } else {
                @Suppress("DEPRECATION")
                am.requestAudioFocus(
                    focusChangeListener,
                    AudioManager.STREAM_MUSIC,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
                )
            }
            hasAudioFocus = (result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED)
            hasAudioFocus
        } catch (_: Exception) {
            true
        }
    }

    private fun abandonAudioFocus() {
        val am = audioManager ?: return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                focusRequest?.let { am.abandonAudioFocusRequest(it) }
            } else {
                @Suppress("DEPRECATION")
                am.abandonAudioFocus(focusChangeListener)
            }
        } catch (_: Exception) {}
        hasAudioFocus = false
    }

    fun release() {
        stopInstructionalAudio()
        stopBackgroundMusic()
        abandonAudioFocus()
        sfxCache.clear()
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {}
        tts = null
        scope.cancel()
    }
}
