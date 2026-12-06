package com.example.audio

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.util.Log
import com.example.data.local.KidProfileEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

enum class VoicePracticeRecorderState {
    IDLE,
    RECORDING,
    READY,
    PLAYING,
    ERROR
}

/**
 * Local-only child voice practice recorder, strictly isolated per child profileId.
 * Stores temporary AAC audio inside cacheDir with a 6-second hard cap,
 * performs ZERO amplitude/duration/accuracy grading, and automatically deletes
 * temporary recordings when switching profiles or disposing.
 */
class LocalVoiceRecorder(private val context: Context) {

    companion object {
        const val MAX_DURATION_MS = 6000
        private const val TEMP_FILE_NAME = "huroofi_voice_practice_temp.m4a"
        private const val SAVED_DIR_NAME = "parent_saved_voice"
    }

    @Volatile
    private var activeProfileId: String = KidProfileEntity.DEFAULT_PROFILE_ID

    private fun safeProfileSegment(profileId: String): String =
        profileId.replace(Regex("[^A-Za-z0-9_-]"), "_")

    private fun currentTempDir(): File {
        val dir = File(context.applicationContext.cacheDir, "voice_temp_${safeProfileSegment(activeProfileId)}")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private val currentTempFile: File
        get() = File(currentTempDir(), TEMP_FILE_NAME)

    private fun savedDirForProfile(profileId: String = activeProfileId): File =
        File(
            File(context.applicationContext.filesDir, SAVED_DIR_NAME),
            safeProfileSegment(profileId)
        )

    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null

    private val _state = MutableStateFlow(VoicePracticeRecorderState.IDLE)
    val state: StateFlow<VoicePracticeRecorderState> = _state.asStateFlow()

    private val _hasRecording = MutableStateFlow(false)
    val hasRecording: StateFlow<Boolean> = _hasRecording.asStateFlow()

    private val _statusMessage = MutableStateFlow("")
    val statusMessage: StateFlow<String> = _statusMessage.asStateFlow()

    fun setActiveProfile(profileId: String) {
        if (profileId.isBlank() || profileId == activeProfileId) return
        deleteTempRecording()
        activeProfileId = profileId
    }

    fun getSavedRecordingsCountForProfile(profileId: String = activeProfileId): Int {
        val dir = savedDirForProfile(profileId)
        return if (dir.exists()) dir.listFiles()?.count { it.isFile } ?: 0 else 0
    }

    fun getSavedRecordingsSizeBytesForProfile(profileId: String = activeProfileId): Long {
        val dir = savedDirForProfile(profileId)
        if (!dir.exists()) return 0L
        return dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    fun getAllSavedRecordingsSizeBytes(): Long {
        val root = File(context.applicationContext.filesDir, SAVED_DIR_NAME)
        if (!root.exists()) return 0L
        return root.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    fun getTempRecordingsSizeBytes(): Long {
        var total = 0L
        context.applicationContext.cacheDir.listFiles()?.forEach { child ->
            if (child.name.startsWith("voice_temp_") || child.name == TEMP_FILE_NAME) {
                total += if (child.isDirectory) {
                    child.walkTopDown().filter { it.isFile }.sumOf { it.length() }
                } else {
                    child.length()
                }
            }
        }
        return total
    }

    fun isRecordingOrPlaying(): Boolean =
        _state.value == VoicePracticeRecorderState.RECORDING || _state.value == VoicePracticeRecorderState.PLAYING

    fun startRecordingIfApproved(
        parentApproved: Boolean,
        onMaxDurationReached: () -> Unit = {}
    ): Boolean {
        if (!parentApproved) return false
        startRecording(onMaxDurationReached)
        return _state.value == VoicePracticeRecorderState.RECORDING
    }

    fun startRecording(onMaxDurationReached: () -> Unit = {}) {
        stopPlayback()
        releaseRecorder()
        val tempFile = currentTempFile
        try {
            if (tempFile.exists()) {
                tempFile.delete()
            }
            val newRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context.applicationContext)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            newRecorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioSamplingRate(22050)
                setAudioEncodingBitRate(48000)
                setMaxDuration(MAX_DURATION_MS)
                setOutputFile(tempFile.absolutePath)
                setOnInfoListener { _, what, _ ->
                    if (what == MediaRecorder.MEDIA_RECORDER_INFO_MAX_DURATION_REACHED) {
                        stopRecording()
                        onMaxDurationReached()
                    }
                }
                prepare()
                start()
            }
            recorder = newRecorder
            _hasRecording.value = false
            _state.value = VoicePracticeRecorderState.RECORDING
            _statusMessage.value = "جَارٍ التَّسْجِيلُ بِهُدُوءٍ... تَكَلَّمْ الْآنَ"
        } catch (e: Exception) {
            Log.w("LocalVoiceRecorder", "Unable to start recording", e)
            releaseRecorder()
            _state.value = VoicePracticeRecorderState.ERROR
            _statusMessage.value = "تَعَذَّرَ فَتْحُ الْمِيكْرُوفُونِ عَلَى هَذَا الْجِهَازِ"
        }
    }

    fun stopRecording() {
        val activeRecorder = recorder ?: return
        try {
            activeRecorder.stop()
        } catch (e: Exception) {
            Log.w("LocalVoiceRecorder", "Stop recording ignored", e)
        } finally {
            releaseRecorder()
        }
        val tempFile = currentTempFile
        val exists = tempFile.exists() && tempFile.length() > 0L
        _hasRecording.value = exists
        _state.value = if (exists) VoicePracticeRecorderState.READY else VoicePracticeRecorderState.IDLE
        _statusMessage.value = if (exists) {
            "تَمَّ الْحِفْظُ الْمُؤَقَّتُ عَلَى الْجِهَازِ فَقَطْ — اضْغَطْ لِتَسْمَعَ صَوْتَكَ"
        } else {
            ""
        }
    }

    fun playRecording(onBeforePlay: () -> Unit = {}, onDone: () -> Unit = {}) {
        val tempFile = currentTempFile
        if (!tempFile.exists() || tempFile.length() == 0L) return
        stopPlayback()
        onBeforePlay()
        try {
            val mp = MediaPlayer()
            mp.setDataSource(tempFile.absolutePath)
            mp.setOnCompletionListener {
                stopPlayback()
                onDone()
            }
            mp.setOnErrorListener { _, _, _ ->
                stopPlayback()
                onDone()
                true
            }
            mp.prepare()
            mp.start()
            player = mp
            _state.value = VoicePracticeRecorderState.PLAYING
            _statusMessage.value = "تَسْمَعُ الْآنَ تَسْجِيلَكَ الْمَحَلِّيَّ"
        } catch (e: Exception) {
            Log.w("LocalVoiceRecorder", "Unable to play local recording", e)
            stopPlayback()
            onDone()
        }
    }

    fun stopPlayback() {
        try {
            player?.stop()
        } catch (_: Exception) {}
        try {
            player?.release()
        } catch (_: Exception) {}
        player = null
        val tempFile = currentTempFile
        if (_state.value == VoicePracticeRecorderState.PLAYING) {
            _state.value = if (tempFile.exists() && tempFile.length() > 0L) {
                VoicePracticeRecorderState.READY
            } else {
                VoicePracticeRecorderState.IDLE
            }
        }
    }

    fun saveRecordingForParent(letterChar: String): Boolean {
        val tempFile = currentTempFile
        if (!tempFile.exists() || tempFile.length() == 0L) return false
        return try {
            val savedDir = savedDirForProfile(activeProfileId)
            if (!savedDir.exists()) savedDir.mkdirs()
            val safeName = "huroofi_${letterChar.hashCode()}_${System.currentTimeMillis()}.m4a"
            val dest = File(savedDir, safeName)
            tempFile.copyTo(dest, overwrite = true)
            _statusMessage.value = "تَمَّ حِفْظُ التَّسْجِيلِ مَحَلِّيًّا لِمُرَاجَعَةِ الْأَهْلِ فَقَطْ"
            true
        } catch (e: Exception) {
            Log.w("LocalVoiceRecorder", "Failed saving local parent recording", e)
            false
        }
    }

    fun deleteTempRecording() {
        stopPlayback()
        releaseRecorder()
        try {
            val tempFile = currentTempFile
            if (tempFile.exists()) {
                tempFile.delete()
            }
            // Also remove any legacy pre-Phase-09 un-scoped temp file
            val legacyTemp = File(context.applicationContext.cacheDir, TEMP_FILE_NAME)
            if (legacyTemp.exists()) {
                legacyTemp.delete()
            }
        } catch (_: Exception) {}
        _hasRecording.value = false
        _state.value = VoicePracticeRecorderState.IDLE
        _statusMessage.value = ""
    }

    fun deleteAllSavedParentRecordings(profileId: String = activeProfileId) {
        try {
            val savedDir = savedDirForProfile(profileId)
            if (savedDir.exists()) {
                savedDir.deleteRecursively()
            }
            if (profileId == KidProfileEntity.DEFAULT_PROFILE_ID) {
                // Clean any loose legacy pre-Phase-09 files in root savedDir (keeping per-profile subdirs)
                val legacyRoot = File(context.applicationContext.filesDir, SAVED_DIR_NAME)
                legacyRoot.listFiles()?.filter { it.isFile }?.forEach { it.delete() }
            }
        } catch (_: Exception) {}
    }

    fun deleteProfileRecordings(profileId: String) {
        if (profileId == activeProfileId) {
            deleteTempRecording()
        } else {
            try {
                File(
                    context.applicationContext.cacheDir,
                    "voice_temp_${safeProfileSegment(profileId)}"
                ).deleteRecursively()
            } catch (_: Exception) {}
        }
        deleteAllSavedParentRecordings(profileId)
    }

    fun dispose() {
        deleteTempRecording()
    }

    private fun releaseRecorder() {
        try {
            recorder?.reset()
        } catch (_: Exception) {}
        try {
            recorder?.release()
        } catch (_: Exception) {}
        recorder = null
    }
}
