package com.example.audio

enum class AudioCategory(val arabicLabel: String) {
    LETTER_NAME("اسْمُ الْحَرْفِ"),
    LETTER_ISOLATED("صَوْتُ الْحَرْفِ"),
    LETTER_HARAKAT("الْحَرْفُ مَعَ الْحَرَكَاتِ"),
    LETTER_SUKUN_EXAMPLE("السُّكُونُ فِي مَقْطَعٍ"),
    SHADDAH("الشَّدَّةُ"),
    TANWEEN("التَّنْوِينُ"),
    MADD("الْمُدُودُ"),
    SYLLABLE("الْمَقَاطِعُ الصَّوْتِيَّةُ"),
    WORD("كَلِمَةٌ مُصَوَّرَةٌ"),
    SENTENCE("جُمْلَةٌ تَعْلِيمِيَّةٌ"),
    STORY("قِصَّةٌ مُصَوَّرَةٌ"),
    INSTRUCTION("تَوْجِيهُ الشَّاشَةِ"),
    ROBOT_FEEDBACK("عِبَارَاتُ رُوبُو"),
    GAME_PROMPT("تَوْجِيهُ الْأَلْعَابِ"),
    SFX("مُؤَثِّرَاتٌ صَوْتِيَّةٌ"),
    MUSIC("مُوسِيقَى خَلْفِيَّةٌ")
}

/** What kind of speech a free-text request represents; used to pick a matching local clip. */
enum class SpeechTextContext {
    ANY,
    LETTER_NAME,
    LETTER_SOUND,
    HARAKA,
    WORD,
    SENTENCE,
    INSTRUCTION
}

/**
 * One part of a spoken prompt. [clipId] (when set and known) is played as-is; otherwise
 * [text] goes through the central clip resolution and only then to offline TTS.
 */
data class SpeechSegment(
    val text: String,
    val clipId: String? = null,
    val context: SpeechTextContext = SpeechTextContext.ANY
)

enum class AudioChannel {
    INSTRUCTIONAL,
    CHARACTER,
    SFX,
    MUSIC
}

enum class SoundEffectType {
    CLICK,
    NAVIGATE,
    STAR_EARNED,
    STAGE_COMPLETE,
    CORRECT,
    HINT,
    JUMP,
    BALLOON_POP,
    CAR_ENGINE,
    TRAIN_CHUG,
    CELEBRATION,
    GENTLE_RETRY,
    CARD_FLIP,
    WATER_SPLASH,
    WOOD_SNAP,
    DOOR_OPEN,
    ANIMAL_HAPPY,
    BUILD_PLACE,
    TREE_PLANT,
    SCOOP_PLOP,
    TOPPING_SPARKLE,
    ROBOT_PART_SNAP,
    ROBOT_POWER_UP
}

enum class AudioPriority(val code: String, val labelAr: String) {
    P0("P0", "أَسَاسِيٌّ حَرِجٌ"),
    P1("P1", "مَنْهَجٌ أَسَاسِيٌّ"),
    P2("P2", "تَفَاعُلِيٌّ وَتَعْلِيمِيٌّ"),
    P3("P3", "مُؤَثِّرَاتٌ وَمُوسِيقَى")
}

enum class AudioVoiceType(val code: String) {
    CHILD_FRIENDLY_INSTRUCTOR("CHILD_FRIENDLY_INSTRUCTOR"),
    YOUNG_STORYTELLER("YOUNG_STORYTELLER"),
    CHARACTER_ZAID("CHARACTER_ZAID"),
    CHARACTER_SARAH("CHARACTER_SARAH"),
    CHARACTER_ROBO("CHARACTER_ROBO"),
    SYNTH_INSTRUMENT("SYNTH_INSTRUMENT")
}

enum class PronunciationStyle(val code: String) {
    CLEAR_EDUCATIONAL_MSA("CLEAR_EDUCATIONAL_MSA"),
    ARTICULATION_CONTRAST("ARTICULATION_CONTRAST"),
    EXPRESSIVE_STORYTELLING("EXPRESSIVE_STORYTELLING"),
    GENTLE_COMPANION("GENTLE_COMPANION"),
    NON_SPEECH_AUDIO("NON_SPEECH_AUDIO")
}

enum class ReadingSpeed(val code: String, val rateHint: String) {
    SLOW_CHILD("SLOW_CHILD", "0.82x"),
    MODERATE_CLEAR("MODERATE_CLEAR", "0.92x"),
    NORMAL("NORMAL", "1.0x")
}

enum class AudioAvailabilityStatus(val code: String) {
    BUNDLED_REVIEWED("BUNDLED_REVIEWED"),
    BUNDLED_UNREVIEWED("BUNDLED_UNREVIEWED"),
    SYNTHESIZED_SFX("SYNTHESIZED_SFX"),
    MISSING_STUDIO_ASSET("MISSING_STUDIO_ASSET");

    companion object {
        fun fromCode(code: String?): AudioAvailabilityStatus =
            values().firstOrNull { it.code == code } ?: MISSING_STUDIO_ASSET
    }
}

enum class AudioRecordingSource(val code: String) {
    HUMAN_STUDIO("HUMAN_STUDIO"),
    GOOGLE_CLOUD_TTS_UNREVIEWED("GOOGLE_CLOUD_TTS_UNREVIEWED"),
    GOOGLE_CLOUD_TTS_REVIEWED("GOOGLE_CLOUD_TTS_REVIEWED"),
    IMPORTED_UNREVIEWED("IMPORTED_UNREVIEWED"),
    SYNTHESIZED_ORIGINAL_SFX("SYNTHESIZED_ORIGINAL_SFX"),
    NOT_RECORDED("NOT_RECORDED");

    val isGoogleCloudGenerated: Boolean
        get() = this == GOOGLE_CLOUD_TTS_UNREVIEWED || this == GOOGLE_CLOUD_TTS_REVIEWED

    companion object {
        fun fromCode(code: String?): AudioRecordingSource =
            values().firstOrNull { it.code == code } ?: NOT_RECORDED
    }
}

enum class LinguisticReviewStatus(val code: String) {
    APPROVED("APPROVED"),
    PENDING("PENDING"),
    NOT_APPLICABLE_SFX("NOT_APPLICABLE_SFX");

    companion object {
        fun fromCode(code: String?): LinguisticReviewStatus =
            values().firstOrNull { it.code == code } ?: PENDING
    }
}

enum class AudioPlaybackTier(val code: String) {
    BUNDLED_REVIEWED("BUNDLED_REVIEWED"),
    BUNDLED_UNREVIEWED("BUNDLED_UNREVIEWED"),
    LOCAL_OFFLINE_TTS("LOCAL_OFFLINE_TTS"),
    UNAVAILABLE("UNAVAILABLE")
}

enum class AudioApprovalTier(val code: String) {
    OWNER_APPROVED_LISTENED("OWNER_APPROVED_LISTENED"),
    OWNER_APPROVED_BULK("OWNER_APPROVED_BULK"),
    SYNTHESIZED_SFX("SYNTHESIZED_SFX"),
    UNAPPROVED_OR_MISSING("UNAPPROVED_OR_MISSING")
}

data class AudioUsagePolicyDecision(
    val clipId: String?,
    val canPlayAudio: Boolean,
    val canUseInPractice: Boolean,
    val canScoreStandardListening: Boolean,
    val canScoreSensitivePhonetics: Boolean,
    val canInferChildPronunciation: Boolean = false,
    val isBundledValid: Boolean = false,
    val hasUnresolvedReviewFlag: Boolean = false,
    val approvalTier: AudioApprovalTier = AudioApprovalTier.UNAPPROVED_OR_MISSING,
    val blockReason: String? = null
)

data class BundledAssetMetadataEntry(
    val fileName: String,
    val availabilityStatus: AudioAvailabilityStatus,
    val recordingSource: AudioRecordingSource,
    val linguisticReviewStatus: LinguisticReviewStatus,
    val license: String,
    val durationMs: Long,
    val fileSizeBytes: Long,
    val voiceName: String = "",
    val ownerApproval: String = "",
    val humanListened: Boolean = false,
    val approvedForDevBuild: Boolean = false,
    val futureReviewFlag: String = ""
)

data class AudioClipSpec(
    val id: String,
    val rawResourceName: String,
    val category: AudioCategory,
    val channel: AudioChannel,
    val arabicScriptWithTashkeel: String,
    val phoneticNote: String = "",
    val linkedLetterChar: String? = null,
    val expectedDurationMs: Long = 1400L,
    val isCriticalArticulation: Boolean = false,
    val priority: AudioPriority = if (isCriticalArticulation) AudioPriority.P0 else AudioPriority.P1,
    val voiceType: AudioVoiceType = AudioVoiceType.CHILD_FRIENDLY_INSTRUCTOR,
    val pronunciationStyle: PronunciationStyle = PronunciationStyle.CLEAR_EDUCATIONAL_MSA,
    val readingSpeed: ReadingSpeed = ReadingSpeed.SLOW_CHILD,
    val license: String = "Pending studio recording"
) {
    val isSpeechAsset: Boolean
        get() = category != AudioCategory.SFX && category != AudioCategory.MUSIC
}

data class LetterAudioBundle(
    val letterChar: String,
    val slug: String,
    val letterName: String,
    val nameClipId: String,
    val isolatedClipId: String,
    val fathaClipId: String,
    val dammaClipId: String,
    val kasraClipId: String,
    val sukunExampleClipId: String,
    val sukunSyllableDisplay: String,
    val word1: String,
    val word1Emoji: String,
    val word1ClipId: String,
    val word2: String,
    val word2Emoji: String,
    val word2ClipId: String,
    val phoneticGuidanceNote: String
)

data class AuditoryConfusionGroup(
    val id: String,
    val pairLabel: String,
    val letters: List<String>,
    val hintArabic: String
)

data class AudioSettingsState(
    val instructionalEnabled: Boolean = true,
    val characterEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val instructionalVolume: Float = 1.0f,
    val characterVolume: Float = 0.9f,
    val sfxVolume: Float = 0.7f,
    val musicVolume: Float = 0.22f,
    val micRecordingParentApproved: Boolean = false,
    val reduceMotionEnabled: Boolean = false,
    val gentleSoundMode: Boolean = false,
    val reduceVisualEffectsEnabled: Boolean = false
) {
    val isAnyLearningAudioEnabled: Boolean
        get() = instructionalEnabled || sfxEnabled
}

enum class TtsArabicStatus(val labelAr: String) {
    UNINITIALIZED("جَارِي التَّحَقُّقُ مِنَ الصَّوْتِ الْعَرَبِيِّ"),
    READY_OFFLINE("الصَّوْتُ الْعَرَبِيُّ جَاهِزٌ دُونَ اتِّصَالٍ"),
    READY_NETWORK_ONLY("الصَّوْتُ الْعَرَبِيُّ يَحْتَاجُ اتِّصَالًا بِالْإِنْتَرْنِتِ"),
    MISSING_LANGUAGE_DATA("حِزْمَةُ الصَّوْتِ الْعَرَبِيِّ غَيْرُ مُثَبَّتَةٍ عَلَى الْجِهَازِ"),
    UNSUPPORTED("النُّطْقُ الْآلِيُّ الْعَرَبِيُّ غَيْرُ مَدْعُومٍ عَلَى هَذَا الْجِهَازِ"),
    ENGINE_ERROR("تَعَذَّرَ تَشْغِيلُ مُحَرِّكِ النُّطْقِ الْآلِيِّ"),
    DISABLED("النُّطْقُ الْآلِيُّ مُعَطَّلٌ")
}

data class ActiveAudioState(
    val currentClipId: String? = null,
    val isPlayingInstruction: Boolean = false,
    val isPaused: Boolean = false,
    val usedTtsFallback: Boolean = false,
    val playbackTier: AudioPlaybackTier = AudioPlaybackTier.UNAVAILABLE,
    val missingStudioAssetClipId: String? = null,
    val currentArabicText: String? = null,
    val audioPlaybackVerified: Boolean = false,
    val ttsStatus: TtsArabicStatus = TtsArabicStatus.UNINITIALIZED,
    val unavailableReason: String? = null
)
