package com.example.sound

import android.content.Context
import android.speech.tts.TextToSpeech
import com.example.audio.AudioChannel
import com.example.audio.EducationalAudioEngine
import com.example.audio.SoundEffectType

/**
 * Compatibility facade delegating all audio operations to EducationalAudioEngine.
 * Eliminates raw overlapping TextToSpeech calls and blocking AudioTrack waits.
 */
class SoundManager(
    context: Context,
    val engine: EducationalAudioEngine = EducationalAudioEngine(context)
) {

    var soundEffectsEnabled: Boolean
        get() = engine.settings.value.sfxEnabled
        set(value) {
            engine.updateSettings(engine.settings.value.copy(sfxEnabled = value))
        }

    var speechEnabled: Boolean
        get() = engine.settings.value.instructionalEnabled
        set(value) {
            engine.updateSettings(
                engine.settings.value.copy(
                    instructionalEnabled = value,
                    characterEnabled = value
                )
            )
        }

    fun speak(text: String, @Suppress("UNUSED_PARAMETER") queueMode: Int = TextToSpeech.QUEUE_FLUSH) {
        engine.speakInstructionText(text, channel = AudioChannel.INSTRUCTIONAL)
    }

    fun playClip(clipId: String, fallbackText: String? = null) {
        engine.playClip(clipId, fallbackText)
    }

    fun stopSpeech() {
        engine.stopInstructionalAudio()
    }

    fun playClick() = engine.playSfx(SoundEffectType.CLICK)

    fun playSuccess() = engine.playSfx(SoundEffectType.CORRECT)

    fun playStarEarned() = engine.playSfx(SoundEffectType.STAR_EARNED)

    fun playPop() = engine.playSfx(SoundEffectType.BALLOON_POP)

    fun playWrong() = engine.playSfx(SoundEffectType.GENTLE_RETRY)

    fun playFanfare() = engine.playSfx(SoundEffectType.CELEBRATION)

    fun playSfx(type: SoundEffectType) = engine.playSfx(type)

    fun release() {
        engine.release()
    }
}
