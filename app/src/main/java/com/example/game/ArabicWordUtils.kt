package com.example.game

import com.example.data.model.ArabicCurriculum

data class WordTrainContentItem(
    val id: String,
    val completeText: String,
    val englishMeaning: String,
    val segmentsRightToLeft: List<String>,
    val linkedLetterChar: String,
    val illustrationKey: String,
    val category: WordTrainCategory,
    val missingSlotIndex: Int? = null
)

enum class WordTrainCategory {
    LETTER_ORDER,
    LETTER_MATCH,
    SYLLABLE_BUILD,
    SHORT_WORD,
    LONGER_WORD,
    MISSING_LETTER,
    SHORT_SENTENCE
}

object ArabicWordUtils {

    /**
     * الحروف التي لا تتصل بما بعدها خطيًا (الحروف الرافسة الستة + أشكال الألف/الواو المهموزة + الهمزة المفردة).
     * ملاحظة إملائية: لم نضع الألف المقصورة «ى» أو التاء المربوطة «ة» هنا لمجرد وقوعهما في آخر الكلمة؛
     * بل تم فصلهما أدناه للتمييز الدقيق بين الاتصال الخطي والموضع الإملائي.
     */
    val NON_CONNECTING_AFTER_LETTERS: Set<Char> = setOf(
        'أ', 'إ', 'آ', 'ا', 'د', 'ذ', 'ر', 'ز', 'و', 'ؤ', 'ء'
    )

    /**
     * حروف ثنائية الاتصال من جهة اليمين فقط (تتصل بما قبلها خطيًا ولا تتصل بما بعدها): التاء المربوطة.
     */
    val RIGHT_JOINING_ONLY_LETTERS: Set<Char> = setOf('ة')

    /**
     * حروف الموضع الإملائي النهائي فقط: الألف المقصورة «ى» (تقبل الاتصال الخطي الثنائي في جدول اليونيكود لكنها تأتي في نهاية الكلمة إملائياً)
     * والتاء المربوطة «ة».
     */
    val ORTHOGRAPHIC_WORD_FINAL_LETTERS: Set<Char> = setOf('ة', 'ى')

    /**
     * أشكال الهمزة التي تقبل الاتصال من الجهتين (اليمين واليسار): الهمزة على نبرة / ياء مهموزة «ئ».
     */
    val DUAL_JOINING_HAMZA_FORMS: Set<Char> = setOf('ئ')

    /**
     * الحروف المنعزلة خطيًا من الجهتين: الهمزة المفردة على السطر «ء».
     */
    val ISOLATED_ONLY_LETTERS: Set<Char> = setOf('ء')

    private val DIACRITIC_RANGE = '\u064B'..'\u065F'

    fun stripDiacriticsAndTatweel(input: String): String {
        return input.filter { ch ->
            ch !in DIACRITIC_RANGE && ch != '\u0670' && ch != '\u0640' && !ch.isWhitespace()
        }
    }

    fun firstBaseLetter(segment: String): Char? {
        return stripDiacriticsAndTatweel(segment).firstOrNull()
    }

    fun lastBaseLetter(segment: String): Char? {
        return stripDiacriticsAndTatweel(segment).lastOrNull()
    }

    fun isLinearlyNonConnectingAfter(ch: Char): Boolean {
        return ch in NON_CONNECTING_AFTER_LETTERS || ch in RIGHT_JOINING_ONLY_LETTERS
    }

    fun isWordFinalOnlyOrthography(ch: Char): Boolean {
        return ch in ORTHOGRAPHIC_WORD_FINAL_LETTERS
    }

    fun connectsFromPreviousLetter(segment: String): Boolean {
        val first = firstBaseLetter(segment) ?: return false
        return first !in ISOLATED_ONLY_LETTERS
    }

    /**
     * Returns true when [segment] connects linearly forward to the next letter on its left in Arabic RTL.
     * Note: 'ى' (Alif Maqsurah) IS linearly dual-joining (not in NON_CONNECTING_AFTER_LETTERS),
     * even though orthographically it appears at the end of words (tracked separately via [isWordFinalOnlyOrthography]).
     */
    fun connectsToNextLetter(segment: String): Boolean {
        val last = lastBaseLetter(segment) ?: return false
        return !isLinearlyNonConnectingAfter(last)
    }

    /**
     * Joins Right-to-Left segments into properly shaped Arabic text, preserving dots and tashkeel.
     */
    fun joinRightToLeftSegments(segments: List<String>, isSentence: Boolean = false): String {
        if (segments.isEmpty()) return ""
        if (isSentence) {
            return segments.joinToString(" ") { it.trim() }
        }
        return segments.joinToString("") { seg ->
            seg.replace("\u0640", "").trim()
        }
    }

    /**
     * Evaluates whether a child's placed segments match the expected RTL order.
     */
    fun matchesRightToLeftOrder(placed: List<String>, expected: List<String>): Boolean {
        if (placed.size != expected.size) return false
        return placed.indices.all { idx ->
            placed[idx].replace("\u0640", "").trim() == expected[idx].replace("\u0640", "").trim()
        }
    }

    /**
     * Computes a readable carriage form without distorting letters or stripping tashkeel/dots.
     */
    fun displayCarriageToken(segment: String): String {
        return segment.replace("\u0640", "").trim()
    }

    val trainContentBank: List<WordTrainContentItem> = listOf(
        // Syllables (بناء مقاطع صوتية)
        WordTrainContentItem(
            id = "syl_baa",
            completeText = "بَا",
            englishMeaning = "مَقْطَعٌ: بَا",
            segmentsRightToLeft = listOf("بَ", "ا"),
            linkedLetterChar = "ب",
            illustrationKey = "ب",
            category = WordTrainCategory.SYLLABLE_BUILD
        ),
        WordTrainContentItem(
            id = "syl_taa",
            completeText = "تَا",
            englishMeaning = "مَقْطَعٌ: تَا",
            segmentsRightToLeft = listOf("تَ", "ا"),
            linkedLetterChar = "ت",
            illustrationKey = "ت",
            category = WordTrainCategory.SYLLABLE_BUILD
        ),
        WordTrainContentItem(
            id = "syl_buu",
            completeText = "بُو",
            englishMeaning = "مَقْطَعٌ: بُو",
            segmentsRightToLeft = listOf("بُ", "و"),
            linkedLetterChar = "ب",
            illustrationKey = "ب",
            category = WordTrainCategory.SYLLABLE_BUILD
        ),
        WordTrainContentItem(
            id = "syl_fii",
            completeText = "فِي",
            englishMeaning = "مَقْطَعٌ: فِي",
            segmentsRightToLeft = listOf("فِ", "ي"),
            linkedLetterChar = "ف",
            illustrationKey = "ف",
            category = WordTrainCategory.SYLLABLE_BUILD
        ),

        // Short 3-letter words (كلمات قصيرة) & letter ordering / matching
        WordTrainContentItem(
            id = "word_asad",
            completeText = "أَسَدٌ",
            englishMeaning = "Lion",
            segmentsRightToLeft = listOf("أَ", "سَ", "دٌ"),
            linkedLetterChar = "أ",
            illustrationKey = "أَسَدٌ",
            category = WordTrainCategory.SHORT_WORD,
            missingSlotIndex = 1
        ),
        WordTrainContentItem(
            id = "word_battah",
            completeText = "بَطَّةٌ",
            englishMeaning = "Duck",
            segmentsRightToLeft = listOf("بَ", "طَّ", "ةٌ"),
            linkedLetterChar = "ب",
            illustrationKey = "بَطَّةٌ",
            category = WordTrainCategory.SHORT_WORD,
            missingSlotIndex = 0
        ),
        WordTrainContentItem(
            id = "word_jamal",
            completeText = "جَمَلٌ",
            englishMeaning = "Camel",
            segmentsRightToLeft = listOf("جَ", "مَ", "لٌ"),
            linkedLetterChar = "ج",
            illustrationKey = "جَمَلٌ",
            category = WordTrainCategory.SHORT_WORD,
            missingSlotIndex = 1
        ),
        WordTrainContentItem(
            id = "word_shams",
            completeText = "شَمْسٌ",
            englishMeaning = "Sun",
            segmentsRightToLeft = listOf("شَ", "مْ", "سٌ"),
            linkedLetterChar = "ش",
            illustrationKey = "شَمْس",
            category = WordTrainCategory.SHORT_WORD,
            missingSlotIndex = 2
        ),
        WordTrainContentItem(
            id = "word_mawz",
            completeText = "مَوْزٌ",
            englishMeaning = "Banana",
            segmentsRightToLeft = listOf("مَ", "وْ", "زٌ"),
            linkedLetterChar = "م",
            illustrationKey = "مَوْز",
            category = WordTrainCategory.SHORT_WORD,
            missingSlotIndex = 1
        ),
        WordTrainContentItem(
            id = "word_qittah",
            completeText = "قِطَّةٌ",
            englishMeaning = "Cat",
            segmentsRightToLeft = listOf("قِ", "طَّ", "ةٌ"),
            linkedLetterChar = "ق",
            illustrationKey = "قِطَّة",
            category = WordTrainCategory.SHORT_WORD,
            missingSlotIndex = 0
        ),
        WordTrainContentItem(
            id = "word_dubb",
            completeText = "دُبٌّ",
            englishMeaning = "Bear",
            segmentsRightToLeft = listOf("دُ", "بٌّ"),
            linkedLetterChar = "د",
            illustrationKey = "دُبّ",
            category = WordTrainCategory.LETTER_ORDER,
            missingSlotIndex = 0
        ),
        WordTrainContentItem(
            id = "word_yad",
            completeText = "يَدٌ",
            englishMeaning = "Hand",
            segmentsRightToLeft = listOf("يَ", "دٌ"),
            linkedLetterChar = "ي",
            illustrationKey = "يَد",
            category = WordTrainCategory.LETTER_ORDER,
            missingSlotIndex = 1
        ),
        WordTrainContentItem(
            id = "word_feel",
            completeText = "فِيلٌ",
            englishMeaning = "Elephant",
            segmentsRightToLeft = listOf("فِ", "ي", "لٌ"),
            linkedLetterChar = "ف",
            illustrationKey = "فِيلٌ",
            category = WordTrainCategory.SHORT_WORD,
            missingSlotIndex = 1
        ),

        // Longer words (كلمات أطول تدريجيًا)
        WordTrainContentItem(
            id = "word_kitab",
            completeText = "كِتَابٌ",
            englishMeaning = "Book",
            segmentsRightToLeft = listOf("كِ", "تَ", "ا", "بٌ"),
            linkedLetterChar = "ك",
            illustrationKey = "كِتَاب",
            category = WordTrainCategory.LONGER_WORD,
            missingSlotIndex = 2
        ),
        WordTrainContentItem(
            id = "word_hisan",
            completeText = "حِصَانٌ",
            englishMeaning = "Horse",
            segmentsRightToLeft = listOf("حِ", "صَ", "ا", "نٌ"),
            linkedLetterChar = "ح",
            illustrationKey = "حِصَان",
            category = WordTrainCategory.LONGER_WORD,
            missingSlotIndex = 1
        ),
        WordTrainContentItem(
            id = "word_kharouf",
            completeText = "خَرُوفٌ",
            englishMeaning = "Sheep",
            segmentsRightToLeft = listOf("خَ", "رُ", "و", "فٌ"),
            linkedLetterChar = "خ",
            illustrationKey = "خَرُوف",
            category = WordTrainCategory.LONGER_WORD,
            missingSlotIndex = 1
        ),
        WordTrainContentItem(
            id = "word_wardah",
            completeText = "وَرْدَةٌ",
            englishMeaning = "Rose",
            segmentsRightToLeft = listOf("وَ", "رْ", "دَ", "ةٌ"),
            linkedLetterChar = "و",
            illustrationKey = "وَرْدَة",
            category = WordTrainCategory.LONGER_WORD,
            missingSlotIndex = 2
        ),
        WordTrainContentItem(
            id = "word_samakah",
            completeText = "سَمَكَةٌ",
            englishMeaning = "Fish",
            segmentsRightToLeft = listOf("سَ", "مَ", "كَ", "ةٌ"),
            linkedLetterChar = "س",
            illustrationKey = "سَمَكَة",
            category = WordTrainCategory.LONGER_WORD,
            missingSlotIndex = 2
        ),

        // Short sentences for advanced level (جمل قصيرة)
        WordTrainContentItem(
            id = "sent_asad_qawi",
            completeText = "أَسَدٌ قَوِيٌّ",
            englishMeaning = "جُمْلَةٌ قَصِيرَةٌ",
            segmentsRightToLeft = listOf("أَسَدٌ", "قَوِيٌّ"),
            linkedLetterChar = "أ",
            illustrationKey = "أَسَدٌ",
            category = WordTrainCategory.SHORT_SENTENCE
        ),
        WordTrainContentItem(
            id = "sent_battah_tasbah",
            completeText = "بَطَّةٌ تَسْبَحُ",
            englishMeaning = "جُمْلَةٌ قَصِيرَةٌ",
            segmentsRightToLeft = listOf("بَطَّةٌ", "تَسْبَحُ"),
            linkedLetterChar = "ب",
            illustrationKey = "بَطَّةٌ",
            category = WordTrainCategory.SHORT_SENTENCE
        ),
        WordTrainContentItem(
            id = "sent_shams_mushriqah",
            completeText = "شَمْسٌ مُشْرِقَةٌ",
            englishMeaning = "جُمْلَةٌ قَصِيرَةٌ",
            segmentsRightToLeft = listOf("شَمْسٌ", "مُشْرِقَةٌ"),
            linkedLetterChar = "ش",
            illustrationKey = "شَمْس",
            category = WordTrainCategory.SHORT_SENTENCE
        )
    )

    fun distractorTokensFor(targetSegments: List<String>, count: Int): List<String> {
        val cleanSet = targetSegments.map { displayCarriageToken(it) }.toSet()
        val pool = ArabicCurriculum.letters
            .map { it.harakat.firstOrNull()?.phonetic ?: it.char }
            .filter { displayCarriageToken(it) !in cleanSet }
            .distinct()
        return pool.take(count.coerceAtLeast(0))
    }

    data class WordOrthographyAnalysis(
        val baseLetters: String,
        val hasLaamAlif: Boolean,
        val endsWithTaaMarbutah: Boolean,
        val endsWithAlifMaqsurah: Boolean,
        val containsHamzaForms: Boolean,
        val hasMedialOrInitialWordFinalViolation: Boolean,
        val nonConnectorBreaksCount: Int
    ) {
        val isOrthographicallyValid: Boolean
            get() = baseLetters.isNotEmpty() && !hasMedialOrInitialWordFinalViolation
    }

    private val allHamzaForms: Set<Char> = setOf('أ', 'إ', 'آ', 'ء', 'ئ', 'ؤ')

    fun analyzeWordConnections(word: String): WordOrthographyAnalysis {
        val clean = stripDiacriticsAndTatweel(word)
        var nonFinalError = false
        var breaks = 0
        for (i in clean.indices) {
            val ch = clean[i]
            if (i < clean.lastIndex && ch in ORTHOGRAPHIC_WORD_FINAL_LETTERS) {
                nonFinalError = true
            }
            if (i < clean.lastIndex && isLinearlyNonConnectingAfter(ch)) {
                breaks++
            }
        }
        return WordOrthographyAnalysis(
            baseLetters = clean,
            hasLaamAlif = clean.contains("لا") || clean.contains("لأ") || clean.contains("لإ") || clean.contains("لآ"),
            endsWithTaaMarbutah = clean.endsWith('ة'),
            endsWithAlifMaqsurah = clean.endsWith('ى'),
            containsHamzaForms = clean.any { it in allHamzaForms },
            hasMedialOrInitialWordFinalViolation = nonFinalError,
            nonConnectorBreaksCount = breaks
        )
    }

    fun isValidConnectedWord(word: String): Boolean {
        return analyzeWordConnections(word).isOrthographicallyValid
    }
}
