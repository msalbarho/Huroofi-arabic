package com.example.reading

import android.content.Context
import com.example.audio.AudioCatalog
import com.example.audio.TtsArabicStatus
import com.example.data.curriculum.ArabicVocabularyCatalog
import com.example.data.curriculum.VocabularyEntry
import com.example.data.local.LetterProgressEntity
import com.example.data.local.SkillProgressEntity
import com.example.data.model.ArabicCurriculum
import com.example.engine.MasteryCalculator
import com.example.engine.SkillType
import com.example.game.ArabicWordUtils

enum class ReadingInteractionMode {
    WRITTEN_READING,
    SPOKEN_LISTENING
}

enum class WordExerciseMode(val titleAr: String) {
    BUILD_WORD("بِنَاءُ الْكَلِمَةِ"),
    MATCH_WORD_TO_IMAGE("مُطَابَقَةُ الْكَلِمَةِ بِالصُّورَةِ"),
    MATCH_IMAGE_TO_WORD("اخْتِيَارُ الْكَلِمَةِ لِلصُّورَةِ"),
    MISSING_LETTER("إِكْمَالُ الْحَرْفِ النَّاقِصِ"),
    FIRST_OR_LAST_LETTER("الْحَرْفُ الْأَوَّلُ وَالْأَخِيرُ"),
    DISCRIMINATE_SIMILAR("التَّمْيِيزُ بَيْنَ الْكَلِمَاتِ"),
    LISTEN_AND_CHOOSE("اسْمَعْ وَاخْتَرِ الْكَلِمَةَ"),
    UNASSISTED_READ("قِرَاءَةٌ مُسْتَقِلَّةٌ")
}

enum class SentenceExerciseMode(val titleAr: String) {
    READ_AND_UNDERSTAND("اقْرَأْ وَأَجِبْ"),
    ORDER_WORDS_RTL("رَتِّبِ الْجُمْلَةَ"),
    FILL_MISSING_WORD("أَكْمِلِ الْكَلِمَةَ النَّاقِصَةَ"),
    MATCH_SENTENCE_TO_SCENE("طَابِقِ الْجُمْلَةَ بِالْمَشْهَدِ"),
    LISTEN_AND_CHOOSE("اسْمَعْ وَاخْتَرِ")
}

data class WordChallengeQuestion(
    val id: String,
    val mode: WordExerciseMode,
    val entry: VocabularyEntry,
    val promptAr: String,
    val displayTargetAr: String,
    val optionsText: List<String>,
    val optionEntries: List<VocabularyEntry> = emptyList(),
    val correctOptionIndex: Int,
    val segmentsRightToLeft: List<String> = emptyList(),
    val distractorSegments: List<String> = emptyList(),
    val requiresOfflineAudio: Boolean = false
)

data class SentenceChallengeQuestion(
    val id: String,
    val mode: SentenceExerciseMode,
    val sentence: ReadingSentence,
    val promptAr: String,
    val displayTextWithGap: String,
    val optionsAr: List<String>,
    val correctOptionIndex: Int,
    val optionScenes: List<CartoonSceneSpec> = emptyList(),
    val distractorWords: List<String> = emptyList(),
    val requiresOfflineAudio: Boolean = false
)

/**
 * Pure domain engine powering all 6 rooms of the Reading Castle:
 * Harakat, Madd, Syllables, Words, Sentences, and Reading Comprehension.
 */
object ArabicReadingEngine {

    private val DIACRITIC_SET = setOf(
        '\u064E', // Fatha
        '\u064F', // Damma
        '\u0650', // Kasra
        '\u0652', // Sukun
        '\u0651', // Shaddah
        '\u064B', // Tanween Fath
        '\u064C', // Tanween Damm
        '\u064D', // Tanween Kasr
        '\u0670'  // Dagger Alif
    )

    private val VOWEL_MARKS = setOf('\u064E', '\u064F', '\u0650', '\u064B', '\u064C', '\u064D')
    private val SUKUN = '\u0652'
    private val SHADDAH = '\u0651'
    private val FATHA = '\u064E'
    private val DAMMA = '\u064F'
    private val KASRA = '\u0650'

    /**
     * Checks that Sukun is NEVER placed standalone or on an unpreceded initial consonant.
     * In Arabic phonology, a sukun consonant requires a preceding vocalized letter.
     */
    fun isValidContextualSukunSyllable(syllable: String): Boolean {
        val trimmed = syllable.trim()
        if (trimmed.isEmpty() || SUKUN !in trimmed) return false
        val clusters = splitIntoBaseClusters(trimmed)
        if (clusters.size < 2) return false
        val firstHasVowel = clusters.first().any { it in VOWEL_MARKS }
        val lastHasSukun = SUKUN in clusters.last()
        return firstHasVowel && lastHasSukun
    }

    /**
     * Combines a base Arabic letter with a Haraka mark orthographically.
     * Handles Alif + Kasra -> إِ, Alif + Fatha/Damma -> أَ/أُ.
     * Returns null if Sukun is requested on an isolated letter (rule enforcement).
     */
    fun applyHarakaToLetter(letterChar: String, haraka: HarakaKind): String? {
        if (haraka == HarakaKind.SUKUN_IN_CONTEXT) return null
        val cleanBase = letterChar.replace("ـ", "").trim()
        val effectiveBase = when {
            (cleanBase == "أ" || cleanBase == "ا") && haraka == HarakaKind.KASRA -> "إ"
            (cleanBase == "إ" || cleanBase == "ا") && (haraka == HarakaKind.FATHA || haraka == HarakaKind.DAMMA) -> "أ"
            cleanBase == "هـ" -> "ه"
            else -> cleanBase
        }
        return "$effectiveBase${haraka.mark}"
    }

    /**
     * Checks if a syllable or word correctly contains the specified Madd rule
     * (matching preceding haraka + Madd letter without Hamza or Sukun on the Madd letter).
     */
    fun wordContainsMaddKind(word: String, maddKind: MaddKind): Boolean {
        val clusters = splitIntoBaseClusters(word)
        for (i in 1 until clusters.size) {
            val prev = clusters[i - 1]
            val curr = clusters[i]
            val currBase = curr.firstOrNull() ?: continue
            val currHasSukunOrVowel = curr.any { it in VOWEL_MARKS || it == SUKUN || it == SHADDAH }
            val matchesMaddLetter = when (maddKind) {
                MaddKind.ALIF_MADD -> currBase == 'ا' && !currHasSukunOrVowel && FATHA in prev
                MaddKind.WAAW_MADD -> currBase == 'و' && !currHasSukunOrVowel && DAMMA in prev
                MaddKind.YAA_MADD -> currBase == 'ي' && !currHasSukunOrVowel && KASRA in prev
            }
            if (matchesMaddLetter) return true
        }
        return false
    }

    /**
     * Detects which MaddKind is present in a short/long syllable token (or null if short syllable).
     */
    fun detectMaddInSyllable(syllable: String): MaddKind? {
        return MaddKind.values().firstOrNull { wordContainsMaddKind(syllable, it) }
    }

    /**
     * Phonologically valid Arabic word syllabification:
     * - Groups each base consonant with its diacritics.
     * - Keeps Madd letters (ا / و / ي following matching Fatha / Damma / Kasra without diacritics) attached to preceding consonant.
     * - Keeps Sukun letters attached to preceding vocalized consonant.
     * - Splits Shaddah conservatively without generating invalid/fake characters if requested directly on an unlisted word.
     */
    fun segmentWordPhonologically(word: String): List<String> {
        val preset = ArabicSyllableCatalog.allLessons.firstOrNull { it.word == word }
        if (preset != null) return preset.syllablesRightToLeft

        val cleanWord = word.replace("\u0640", "").trim()
        if (cleanWord.isEmpty()) return emptyList()

        val clusters = splitIntoBaseClusters(cleanWord)
        if (clusters.isEmpty()) return emptyList()

        val result = mutableListOf<String>()
        var idx = 0
        while (idx < clusters.size) {
            val current = StringBuilder(clusters[idx])
            if (idx + 1 < clusters.size) {
                val next = clusters[idx + 1]
                val nextBase = next.first()
                val nextHasSukun = SUKUN in next
                val nextNoVowel = next.none { it in VOWEL_MARKS || it == SUKUN || it == SHADDAH }
                val currHasFatha = FATHA in clusters[idx]
                val currHasDamma = DAMMA in clusters[idx]
                val currHasKasra = KASRA in clusters[idx]

                val isMaddAttachment = nextNoVowel && (
                    (nextBase == 'ا' && currHasFatha) ||
                        (nextBase == 'و' && currHasDamma) ||
                        (nextBase == 'ي' && currHasKasra)
                    )

                if (nextHasSukun || isMaddAttachment) {
                    current.append(next)
                    idx += 2
                    result.add(current.toString())
                    continue
                }
            }
            result.add(current.toString())
            idx += 1
        }
        return result
    }

    fun splitIntoBaseClusters(text: String): List<String> {
        val cleaned = text.replace("\u0640", "").trim()
        if (cleaned.isEmpty()) return emptyList()
        val clusters = mutableListOf<String>()
        for (ch in cleaned) {
            if (ch.isWhitespace()) continue
            if (ch in DIACRITIC_SET) {
                if (clusters.isNotEmpty()) {
                    clusters[clusters.lastIndex] = clusters.last() + ch
                }
            } else {
                clusters.add(ch.toString())
            }
        }
        return clusters
    }

    fun assembleRtlSegments(segmentsRightToLeft: List<String>, isSentence: Boolean = false): String {
        return ArabicWordUtils.joinRightToLeftSegments(segmentsRightToLeft, isSentence = isSentence)
    }

    fun matchesRtlOrder(placed: List<String>, expected: List<String>): Boolean {
        return ArabicWordUtils.matchesRightToLeftOrder(placed, expected)
    }

    /**
     * Checks whether a listening-dependent exercise can honestly be scored as verified audio playback.
     */
    fun canScoreListeningExercise(
        context: Context?,
        clipId: String?,
        ttsStatus: TtsArabicStatus,
        requireReviewedSpeech: Boolean = false
    ): Boolean {
        if (requireReviewedSpeech) {
            return context != null && clipId != null && AudioCatalog.isClipApprovedForEvaluation(context, clipId)
        }
        if (ttsStatus == TtsArabicStatus.READY_OFFLINE) return true
        if (context != null && clipId != null && AudioCatalog.isLocalAssetBundled(context, clipId)) return true
        return false
    }

    fun buildWordChallenge(
        entry: VocabularyEntry,
        mode: WordExerciseMode,
        allPool: List<VocabularyEntry> = ArabicVocabularyCatalog.allWords
    ): WordChallengeQuestion {
        val verifiedArtPool = ArabicVocabularyCatalog.wordsWithVerifiedArtwork()
        val safeArtEntry = if (entry.hasVerifiedVisualAsset) entry else verifiedArtPool.firstOrNull() ?: entry

        return when (mode) {
            WordExerciseMode.MATCH_WORD_TO_IMAGE, WordExerciseMode.MATCH_IMAGE_TO_WORD -> {
                val distractors = verifiedArtPool
                    .filter { it.id != safeArtEntry.id }
                    .sortedBy { if (it.category == safeArtEntry.category) 0 else 1 }
                    .take(2)
                val combined = (listOf(safeArtEntry) + distractors).sortedBy { it.id }
                val correctIdx = combined.indexOfFirst { it.id == safeArtEntry.id }.coerceAtLeast(0)
                WordChallengeQuestion(
                    id = "wc_${mode.name}_${safeArtEntry.id}",
                    mode = mode,
                    entry = safeArtEntry,
                    promptAr = if (mode == WordExerciseMode.MATCH_WORD_TO_IMAGE) {
                        "اقْرَأِ الْكَلِمَةَ وَاخْتَرِ الصُّورَةَ الصَّحِيحَةَ: ${safeArtEntry.word}"
                    } else {
                        "انْظُرْ إِلَى الصُّورَةِ وَاخْتَرِ الْكَلِمَةَ الصَّحِيحَةَ"
                    },
                    displayTargetAr = safeArtEntry.word,
                    optionsText = combined.map { it.word },
                    optionEntries = combined,
                    correctOptionIndex = correctIdx
                )
            }

            WordExerciseMode.BUILD_WORD -> {
                val segments = segmentWordPhonologically(entry.word)
                val distractors = ArabicWordUtils.distractorTokensFor(segments, 2)
                WordChallengeQuestion(
                    id = "wc_build_${entry.id}",
                    mode = mode,
                    entry = entry,
                    promptAr = "رَتِّبْ مَقَاطِعَ الْكَلِمَةِ مِنَ الْيَمِينِ لِلْيَسَارِ:",
                    displayTargetAr = entry.word,
                    optionsText = segments,
                    correctOptionIndex = 0,
                    segmentsRightToLeft = segments,
                    distractorSegments = distractors
                )
            }

            WordExerciseMode.MISSING_LETTER -> {
                val clusters = splitIntoBaseClusters(entry.word)
                val targetIndex = if (clusters.size >= 3) 1 else clusters.lastIndex.coerceAtLeast(0)
                val missingCluster = clusters.getOrElse(targetIndex) { entry.primaryLetter }
                val missingDisplay = clusters.mapIndexed { idx, s -> if (idx == targetIndex) "؟" else s }.joinToString("")
                val distractorLetters = ArabicCurriculum.letters
                    .mapNotNull { it.harakat.firstOrNull()?.phonetic }
                    .filter { ArabicWordUtils.stripDiacriticsAndTatweel(it) != ArabicWordUtils.stripDiacriticsAndTatweel(missingCluster) }
                    .take(2)
                val options = (listOf(missingCluster) + distractorLetters).sorted()
                WordChallengeQuestion(
                    id = "wc_missing_${entry.id}",
                    mode = mode,
                    entry = entry,
                    promptAr = "اخْتَرِ الْحَرْفَ النَّاقِصَ لِتَكْتَمِلَ الْكَلِمَةُ:",
                    displayTargetAr = missingDisplay,
                    optionsText = options,
                    correctOptionIndex = options.indexOf(missingCluster).coerceAtLeast(0)
                )
            }

            WordExerciseMode.FIRST_OR_LAST_LETTER -> {
                val clusters = splitIntoBaseClusters(entry.word)
                val firstCluster = clusters.firstOrNull() ?: entry.primaryLetter
                val firstBase = ArabicWordUtils.stripDiacriticsAndTatweel(firstCluster)
                val distractorPool = ArabicCurriculum.letters
                    .map { it.char }
                    .filter { it != firstBase && it != entry.primaryLetter }
                    .take(2)
                val options = (listOf(firstCluster) + distractorPool).sorted()
                WordChallengeQuestion(
                    id = "wc_first_${entry.id}",
                    mode = mode,
                    entry = entry,
                    promptAr = "مَا الْحَرْفُ الْأَوَّلُ فِي كَلِمَةِ (${entry.word})؟",
                    displayTargetAr = entry.word,
                    optionsText = options,
                    correctOptionIndex = options.indexOf(firstCluster).coerceAtLeast(0)
                )
            }

            WordExerciseMode.DISCRIMINATE_SIMILAR, WordExerciseMode.LISTEN_AND_CHOOSE, WordExerciseMode.UNASSISTED_READ -> {
                val distractors = allPool
                    .filter { it.id != entry.id }
                    .sortedBy {
                        val samePrefix = it.primaryLetter == entry.primaryLetter
                        val similarLength = kotlin.math.abs(it.unvocalizedWord.length - entry.unvocalizedWord.length)
                        (if (samePrefix) 0 else 10) + similarLength
                    }
                    .take(2)
                val combined = (listOf(entry) + distractors).sortedBy { it.id }
                val correctIdx = combined.indexOfFirst { it.id == entry.id }.coerceAtLeast(0)
                WordChallengeQuestion(
                    id = "wc_${mode.name}_${entry.id}",
                    mode = mode,
                    entry = entry,
                    promptAr = when (mode) {
                        WordExerciseMode.LISTEN_AND_CHOOSE -> "اسْمَعِ الْكَلِمَةَ جَيِّدًا وَاخْتَرْهَا:"
                        WordExerciseMode.UNASSISTED_READ -> "اقْرَأِ الْكَلِمَةَ بِنَفْسِكَ ثُمَّ طَابِقْ مَعْنَاهَا:"
                        else -> "اخْتَرِ الْكَلِمَةَ الْمُطَابِقَةَ: ${entry.word}"
                    },
                    displayTargetAr = if (mode == WordExerciseMode.LISTEN_AND_CHOOSE) "؟؟؟" else entry.word,
                    optionsText = combined.map {
                        if (mode == WordExerciseMode.UNASSISTED_READ && entry.hasVerifiedVisualAsset) it.word else it.word
                    },
                    optionEntries = combined,
                    correctOptionIndex = correctIdx,
                    requiresOfflineAudio = mode == WordExerciseMode.LISTEN_AND_CHOOSE
                )
            }
        }
    }

    fun buildSentenceChallenge(
        sentence: ReadingSentence,
        mode: SentenceExerciseMode
    ): SentenceChallengeQuestion {
        return when (mode) {
            SentenceExerciseMode.ORDER_WORDS_RTL -> {
                SentenceChallengeQuestion(
                    id = "sc_order_${sentence.id}",
                    mode = mode,
                    sentence = sentence,
                    promptAr = "رَتِّبِ الْكَلِمَاتِ مِنَ الْيَمِينِ إِلَى الْيَسَارِ لِتَكْوِينِ الْجُمْلَةِ:",
                    displayTextWithGap = sentence.text,
                    optionsAr = sentence.wordsRightToLeft,
                    correctOptionIndex = 0
                )
            }

            SentenceExerciseMode.FILL_MISSING_WORD -> {
                val words = sentence.wordsRightToLeft
                val gapIdx = (words.size - 1).coerceAtLeast(0)
                val missingWord = words[gapIdx]
                val displayGap = words.mapIndexed { idx, w -> if (idx == gapIdx) "____" else w }.joinToString(" ")
                val distractors = ArabicSentenceCatalog.allSentences
                    .asSequence()
                    .flatMap { it.wordsRightToLeft.asSequence() }
                    .filter { it != missingWord && it !in words }
                    .distinct()
                    .take(2)
                    .toList()
                val options = (listOf(missingWord) + distractors).sorted()
                SentenceChallengeQuestion(
                    id = "sc_gap_${sentence.id}",
                    mode = mode,
                    sentence = sentence,
                    promptAr = "اخْتَرِ الْكَلِمَةَ النَّاقِصَةَ لِتَكْتَمِلَ الْجُمْلَةُ:",
                    displayTextWithGap = displayGap,
                    optionsAr = options,
                    correctOptionIndex = options.indexOf(missingWord).coerceAtLeast(0)
                )
            }

            SentenceExerciseMode.MATCH_SENTENCE_TO_SCENE -> {
                val matchingComp = ReadingComprehensionCatalog.allChallenges.firstOrNull {
                    it.options.any { opt -> opt.isCorrect && opt.sceneSpec.kind == sentence.sceneKind }
                } ?: ReadingComprehensionCatalog.allChallenges.first()
                val scenes = matchingComp.options.map { it.sceneSpec }
                val correctIdx = matchingComp.options.indexOfFirst { it.isCorrect }.coerceAtLeast(0)
                SentenceChallengeQuestion(
                    id = "sc_scene_${sentence.id}",
                    mode = mode,
                    sentence = sentence,
                    promptAr = "اقْرَأِ الْجُمْلَةَ وَاخْتَرِ الْمَشْهَدَ الْمُنَاسِبَ:",
                    displayTextWithGap = sentence.text,
                    optionsAr = scenes.map { it.titleAr },
                    correctOptionIndex = correctIdx,
                    optionScenes = scenes
                )
            }

            SentenceExerciseMode.LISTEN_AND_CHOOSE -> {
                val distractors = ArabicSentenceCatalog.allSentences
                    .filter { it.id != sentence.id && it.level == sentence.level }
                    .take(2)
                val options = (listOf(sentence) + distractors).sortedBy { it.id }
                SentenceChallengeQuestion(
                    id = "sc_listen_${sentence.id}",
                    mode = mode,
                    sentence = sentence,
                    promptAr = "اسْمَعِ الْجُمْلَةَ ثُمَّ اخْتَرْهَا بِدُونِ مُسَاعَدَةٍ:",
                    displayTextWithGap = "اسْتَمِعْ جَيِّدًا...",
                    optionsAr = options.map { it.text },
                    correctOptionIndex = options.indexOfFirst { it.id == sentence.id }.coerceAtLeast(0),
                    requiresOfflineAudio = true
                )
            }

            SentenceExerciseMode.READ_AND_UNDERSTAND -> {
                val q = sentence.comprehensionQuestion
                if (q != null) {
                    SentenceChallengeQuestion(
                        id = "sc_read_${sentence.id}",
                        mode = mode,
                        sentence = sentence,
                        promptAr = q.questionAr,
                        displayTextWithGap = sentence.text,
                        optionsAr = q.optionsAr,
                        correctOptionIndex = q.correctOptionIndex
                    )
                } else {
                    val distractors = ArabicSentenceCatalog.allSentences
                        .filter { it.id != sentence.id && it.level == sentence.level }
                        .take(2)
                    val options = (listOf(sentence) + distractors).sortedBy { it.id }
                    SentenceChallengeQuestion(
                        id = "sc_read_${sentence.id}",
                        mode = mode,
                        sentence = sentence,
                        promptAr = "اقْرَأِ الْجُمْلَةَ التَّالِيَةَ وَطَابِقْهَا بِثِقَةٍ:",
                        displayTextWithGap = sentence.text,
                        optionsAr = options.map { it.text },
                        correctOptionIndex = options.indexOfFirst { it.id == sentence.id }.coerceAtLeast(0)
                    )
                }
            }
        }
    }

    /**
     * Computes live, honest readiness summaries for each of the 6 Reading Castle rooms
     * from Room skill progress + DataStore mastery progress.
     */
    fun computeRoomSummaries(
        lettersProgress: List<LetterProgressEntity>,
        skillProgress: List<SkillProgressEntity>,
        readingState: ReadingCastleProgressState
    ): List<RoomReadinessSummary> {
        val masteredLettersCount = lettersProgress.count { it.masteryPercent >= MasteryCalculator.MASTERY_THRESHOLD }

        fun skillAvg(skillType: SkillType): Int {
            val matching = skillProgress.filter { it.skillType == skillType.name && it.attemptsCount > 0 }
            return if (matching.isEmpty()) 0 else matching.sumOf { it.masteryPercent } / matching.size
        }

        val harakatMastery = skillAvg(SkillType.HARAKAT)
        val maddMastery = skillAvg(SkillType.MADD_DISCRIMINATION)
        val syllableMastery = maxOf(
            skillAvg(SkillType.SYLLABLE_READING),
            ((readingState.masteredSyllableIds.size * 100) / ArabicSyllableCatalog.allLessons.size.coerceAtLeast(1))
        ).coerceIn(0, 100)
        val wordMastery = maxOf(
            skillAvg(SkillType.WORD_KNOWLEDGE),
            skillAvg(SkillType.WORD_COMPREHENSION),
            ((readingState.masteredWordIds.size * 100) / 30)
        ).coerceIn(0, 100)
        val sentenceMastery = maxOf(
            skillAvg(SkillType.SENTENCE_READING),
            ((readingState.masteredSentenceIds.size * 100) / 20)
        ).coerceIn(0, 100)
        val comprehensionMastery = maxOf(
            skillAvg(SkillType.READING_COMPREHENSION),
            skillAvg(SkillType.LISTENING_COMPREHENSION),
            ((readingState.masteredComprehensionIds.size * 100) / ReadingComprehensionCatalog.allChallenges.size.coerceAtLeast(1))
        ).coerceIn(0, 100)

        val recommendedRoom = when {
            harakatMastery < 60 -> ReadingRoomId.HARAKAT_ROOM
            maddMastery < 60 -> ReadingRoomId.MADD_ROOM
            syllableMastery < 60 -> ReadingRoomId.SYLLABLES_ROOM
            wordMastery < 60 -> ReadingRoomId.WORDS_ROOM
            sentenceMastery < 60 -> ReadingRoomId.SENTENCES_ROOM
            else -> ReadingRoomId.COMPREHENSION_ROOM
        }

        val foundationNote = if (masteredLettersCount < 4) {
            "مُتَاحَةٌ لِلِاسْتِكْشَافِ وَالتَّدَرُّجِ السَّهْلِ"
        } else {
            "جَاهِزٌ بِفَضْلِ إِتْقَانِكَ $masteredLettersCount حُرُوفٍ"
        }

        return listOf(
            RoomReadinessSummary(
                roomId = ReadingRoomId.HARAKAT_ROOM,
                masteryPercent = harakatMastery,
                isRecommendedNext = recommendedRoom == ReadingRoomId.HARAKAT_ROOM,
                readinessNoteAr = foundationNote,
                completedItemsCount = skillProgress.count { it.skillType == SkillType.HARAKAT.name && it.correctCount > 0 },
                totalItemsCount = 16
            ),
            RoomReadinessSummary(
                roomId = ReadingRoomId.MADD_ROOM,
                masteryPercent = maddMastery,
                isRecommendedNext = recommendedRoom == ReadingRoomId.MADD_ROOM,
                readinessNoteAr = "تَدَرَّبْ عَلَى إِطَالَةِ الصَّوْتِ: ا / و / ي",
                completedItemsCount = skillProgress.count { it.skillType == SkillType.MADD_DISCRIMINATION.name && it.correctCount > 0 },
                totalItemsCount = ArabicSyllableCatalog.maddPairs.size
            ),
            RoomReadinessSummary(
                roomId = ReadingRoomId.SYLLABLES_ROOM,
                masteryPercent = syllableMastery,
                isRecommendedNext = recommendedRoom == ReadingRoomId.SYLLABLES_ROOM,
                readinessNoteAr = "دَمْجُ الْمَقَاطِعِ مِنْ غَيْرِ تَجْزِئَةٍ خَاطِئَةٍ",
                completedItemsCount = readingState.masteredSyllableIds.size,
                totalItemsCount = ArabicSyllableCatalog.allLessons.size
            ),
            RoomReadinessSummary(
                roomId = ReadingRoomId.WORDS_ROOM,
                masteryPercent = wordMastery,
                isRecommendedNext = recommendedRoom == ReadingRoomId.WORDS_ROOM,
                readinessNoteAr = "مُفْرَدَاتٌ مُتَدَرِّجَةٌ مِنَ الْقَامُوسِ الشَّامِلِ",
                completedItemsCount = readingState.masteredWordIds.size,
                totalItemsCount = ArabicVocabularyCatalog.allWords.size
            ),
            RoomReadinessSummary(
                roomId = ReadingRoomId.SENTENCES_ROOM,
                masteryPercent = sentenceMastery,
                isRecommendedNext = recommendedRoom == ReadingRoomId.SENTENCES_ROOM,
                readinessNoteAr = "${ArabicSentenceCatalog.allSentences.size} جُمْلَةً مَضْبُوطَةً بِالتَّشْكِيلِ",
                completedItemsCount = readingState.masteredSentenceIds.size,
                totalItemsCount = ArabicSentenceCatalog.allSentences.size
            ),
            RoomReadinessSummary(
                roomId = ReadingRoomId.COMPREHENSION_ROOM,
                masteryPercent = comprehensionMastery,
                isRecommendedNext = recommendedRoom == ReadingRoomId.COMPREHENSION_ROOM,
                readinessNoteAr = "فَهْمٌ قِرَائِيٌّ حَقِيقِيٌّ بِلَا ضَغْطِ وَقْتٍ",
                completedItemsCount = readingState.masteredComprehensionIds.size,
                totalItemsCount = ReadingComprehensionCatalog.allChallenges.size
            )
        )
    }

    /**
     * Gentle adaptive Robo helper text based on mistakes, assistance, and current room.
     */
    fun roboGuidanceMessage(
        roomId: ReadingRoomId,
        recentErrorsInRoom: Int,
        ttsStatus: TtsArabicStatus
    ): String {
        if (ttsStatus != TtsArabicStatus.READY_OFFLINE && recentErrorsInRoom == 0) {
            return when (roomId) {
                ReadingRoomId.HARAKAT_ROOM -> "انْظُرْ إِلَى مَوْقِعِ الْحَرَكَةِ فَوْقَ الْحَرْفِ أَوْ تَحْتَهُ، وَاخْتَرِ الصَّحِيحَةَ!"
                ReadingRoomId.MADD_ROOM -> "تَذَكَّرْ: الْفَتْحَةُ يُطِيلُهَا (ا)، وَالضَّمَّةُ يُطِيلُهَا (و)، وَالْكَسْرَةُ يُطِيلُهَا (ي)."
                ReadingRoomId.SYLLABLES_ROOM -> "رَتِّبِ الْمَقَاطِعَ مِنَ الْيَمِينِ إِلَى الْيَسَارِ لِتَلْتَحِمَ الْكَلِمَةُ!"
                ReadingRoomId.WORDS_ROOM -> "اقْرَأِ الْكَلِمَةَ بِهُدُوءٍ ثُمَّ طَابِقْهَا مَعَ الْحَرْفِ أَوِ الصُّورَةِ."
                ReadingRoomId.SENTENCES_ROOM -> "خُذْ وَقْتَكَ بِهُدُوءٍ؛ لَا يُوجَدُ عَدَّادُ وَقْتٍ هُنَا!"
                ReadingRoomId.COMPREHENSION_ROOM -> "اقْرَأِ الْجُمْلَةَ بِنَفْسِكَ ثُمَّ اخْتَرِ الْمَشْهَدَ الْكَرْتُونِيَّ الصَّحِيحَ!"
            }
        }
        return when {
            recentErrorsInRoom >= 2 -> when (roomId) {
                ReadingRoomId.HARAKAT_ROOM -> "لَا بَأْسَ! تَذَكَّرْ: الْفَتْحَةُ وَالضَّمَّةُ فَوْقَ الْحَرْفِ، وَالْكَسْرَةُ تَحْتَهُ، وَالسُّكُونُ يَأْتِي بَعْدَ حَرْفٍ مُتَحَرِّكٍ."
                ReadingRoomId.MADD_ROOM -> "تَلْمِيحٌ لَطِيفٌ: ابْحَثْ عَنْ حَرْفِ الْمَدِّ الْمُنَاسِبِ لِلْحَرَكَةِ الَّتِي قَبْلَهُ!"
                ReadingRoomId.SYLLABLES_ROOM -> "هَيَّا نُرَكِّزُ عَلَى الْمَقْطَعِ الْأَوَّلِ عَلَى الْيَمِينِ أَوَّلًا!"
                ReadingRoomId.WORDS_ROOM -> "لَا تَقْلَقْ! رَكِّزْ عَلَى الْحَرْفِ الْأَوَّلِ وَأَصْوَاتِهِ."
                ReadingRoomId.SENTENCES_ROOM -> "اقْرَأْ كُلَّ كَلِمَةٍ عَلَى حِدَةٍ بِهُدُوءٍ ثُمَّ اجْمَعْهُمَا مَعًا."
                ReadingRoomId.COMPREHENSION_ROOM -> "تَأَمَّلِ الصُّوَرَ الثَّلَاثَ جَيِّدًا؛ كُلُّ تَفْصِيلٍ صَغِيرٍ يَدُلُّكَ عَلَى الْإِجَابَةِ!"
            }
            else -> when (roomId) {
                ReadingRoomId.HARAKAT_ROOM -> "أَحْسَنْتَ! اخْتَرِ الْحَرَكَةَ الْمُنَاسِبَةَ أَوْ ضَعْهَا فَوْقَ الْحَرْفِ."
                ReadingRoomId.MADD_ROOM -> "قَارِنْ بَيْنَ الصَّوْتِ الْقَصِيرِ وَالطَّوِيلِ؛ مَتَى يَمْتَدُّ الصَّوْتُ؟"
                ReadingRoomId.SYLLABLES_ROOM -> "ادْمِجِ الْمَقَاطِعَ الصَّوْتِيَّةَ لِتَكْوِينِ كَلِمَةٍ كَامِلَةٍ!"
                ReadingRoomId.WORDS_ROOM -> "اكْتَشِفْ كَلِمَاتٍ جَدِيدَةً بِالْحَرَكَاتِ وَالصُّوَرِ الْمُوَثَّقَةِ."
                ReadingRoomId.SENTENCES_ROOM -> "رَتِّبْ وَأَكْمِلْ وَاقْرَأِ الْجُمْلَةَ بِثِقَةٍ!"
                ReadingRoomId.COMPREHENSION_ROOM -> "هَلْ تَسْتَطِيعُ فَهْمَ الْمَشْهَدِ مِنَ الْقِرَاءَةِ الْمُبَاشِرَةِ؟"
            }
        }
    }
}
