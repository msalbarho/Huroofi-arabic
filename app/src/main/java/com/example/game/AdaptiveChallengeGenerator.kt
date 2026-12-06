package com.example.game

import com.example.data.local.LearningAttemptEntity
import com.example.data.local.LetterProgressEntity
import com.example.data.local.SkillProgressEntity
import com.example.data.model.ArabicCurriculum
import com.example.data.model.LetterItem
import com.example.engine.LearningEngine
import com.example.engine.MasteryCalculator
import com.example.engine.SkillType
import com.example.engine.SpacedRepetitionEngine
import com.example.reading.ArabicSentenceCatalog
import com.example.reading.ArabicSyllableCatalog
import com.example.data.curriculum.ArabicVocabularyCatalog
import com.example.data.curriculum.VocabularyEntry
import com.example.reading.ArabicReadingEngine
import com.example.story.ArabicStoryCatalog
import kotlin.math.roundToInt
import kotlin.random.Random

data class AdaptiveLearnerSnapshot(
    val difficulty: GameDifficulty,
    val practicedLetters: List<LetterItem>,
    val masteredLetters: List<LetterItem>,
    val dueReviewLetters: List<LetterItem>,
    val confusedLetters: List<LetterItem>,
    val visualMasteryAvg: Int,
    val phoneticMasteryAvg: Int,
    val similarMasteryAvg: Int,
    val harakatMasteryAvg: Int,
    val wordMasteryAvg: Int,
    val prioritizePhonetic: Boolean,
    val prioritizeSimilarDiscrimination: Boolean,
    val canUseHarakat: Boolean,
    val canUseSyllablesAndWords: Boolean,
    val canUseSentences: Boolean,
    val unlockedStoryVocabIds: Set<String> = emptySet()
)

data class SupermarketProduct(
    val id: String,
    val singularArabic: String,
    val countTwoArabic: String,
    val pluralArabic: String,
    val colorArabic: String,
    val firstLetterChar: String,
    val firstLetterName: String,
    val department: SupermarketDepartment,
    val illustrationKey: String,
    val accentHex: Long
)

object SupermarketCatalog {
    val products: List<SupermarketProduct> = listOf(
        // Fruits
        SupermarketProduct("apple", "تُفَّاحَةٌ", "تُفَّاحَتَانِ", "تُفَّاحَاتٍ", "الْأَحْمَرُ", "ت", "تَاء", SupermarketDepartment.FRUITS, "تُفَّاحَة", 0xFFEF4444),
        SupermarketProduct("banana", "مَوْزَةٌ", "مَوْزَتَانِ", "مَوْزَاتٍ", "الْأَصْفَرُ", "م", "مِيم", SupermarketDepartment.FRUITS, "مَوْز", 0xFFFACC15),
        SupermarketProduct("orange", "بُرْتُقَالَةٌ", "بُرْتُقَالَتَانِ", "بُرْتُقَالَاتٍ", "الْبُرْتُقَالِيُّ", "ب", "بَاء", SupermarketDepartment.FRUITS, "بُرْتُقَالٌ", 0xFFFB923C),
        SupermarketProduct("strawberry", "فَرَاوْلَةٌ", "حَبَّتَا فَرَاوْلَةٍ", "حَبَّاتِ فَرَاوْلَةٍ", "الْأَحْمَرُ", "ف", "فَاء", SupermarketDepartment.FRUITS, "فَرَاوْلَةٌ", 0xFFF43F5E),
        SupermarketProduct("grapes", "عِنَبٌ", "عُنْقُودَا عِنَبٍ", "عَنَاقِيدِ عِنَبٍ", "الْبَنَفْسَجِيُّ", "ع", "عَيْن", SupermarketDepartment.FRUITS, "عِنَبٌ", 0xFF8B5CF6),
        // Vegetables
        SupermarketProduct("carrot", "جَزَرَةٌ", "جَزَرَتَانِ", "جَزَرَاتٍ", "الْبُرْتُقَالِيُّ", "ج", "جِيم", SupermarketDepartment.VEGETABLES, "جَزَرٌ", 0xFFF97316),
        SupermarketProduct("cucumber", "خِيَارَةٌ", "خِيَارَتَانِ", "خِيَارَاتٍ", "الْأَخْضَرُ", "خ", "خَاء", SupermarketDepartment.VEGETABLES, "خِيَارٌ", 0xFF22C55E),
        SupermarketProduct("tomato", "طَمَاطِمُ", "حَبَّتَا طَمَاطِمَ", "حَبَّاتِ طَمَاطِمَ", "الْأَحْمَرُ", "ط", "طَاء", SupermarketDepartment.VEGETABLES, "طَمَاطِمُ", 0xFFDC2626),
        SupermarketProduct("corn", "ذُرَةٌ", "كُوزَا ذُرَةٍ", "أَكْوَازِ ذُرَةٍ", "الْأَصْفَرُ", "ذ", "ذَال", SupermarketDepartment.VEGETABLES, "ذُرَة", 0xFFEAB308),
        // Clothes
        SupermarketProduct("shirt", "قَمِيصٌ", "قَمِيصَانِ", "قُمْصَانٍ", "الْأَزْرَقُ", "ق", "قَاف", SupermarketDepartment.CLOTHES, "قَمِيصٌ", 0xFF3B82F6),
        SupermarketProduct("shoes", "حِذَاءٌ", "حِذَاءَانِ", "أَحْذِيَةٍ", "الْأَحْمَرُ", "ح", "حَاء", SupermarketDepartment.CLOTHES, "حِذَاءٌ", 0xFFEF4444),
        SupermarketProduct("hat", "قُبَّعَةٌ", "قُبَّعَتَانِ", "قُبَّعَاتٍ", "الْأَصْفَرُ", "ق", "قَاف", SupermarketDepartment.CLOTHES, "قُبَّعَةٌ", 0xFFF59E0B),
        // School supplies
        SupermarketProduct("book", "كِتَابٌ", "كِتَابَانِ", "كُتُبٍ", "الْأَزْرَقُ", "ك", "كَاف", SupermarketDepartment.SCHOOL, "كِتَاب", 0xFF2563EB),
        SupermarketProduct("pen", "قَلَمٌ", "قَلَمَانِ", "أَقْلَامٍ", "الْأَصْفَرُ", "ق", "قَاف", SupermarketDepartment.SCHOOL, "pencil", 0xFFEAB308),
        SupermarketProduct("bag", "حَقِيبَةٌ", "حَقِيبَتَانِ", "حَقَائِبَ", "الْأَخْضَرُ", "ح", "حَاء", SupermarketDepartment.SCHOOL, "حَقِيبَةٌ", 0xFF16A34A),
        SupermarketProduct("notebook", "دَفْتَرٌ", "دَفْتَرَانِ", "دَفَاتِرَ", "الْبَنَفْسَجِيُّ", "د", "دَال", SupermarketDepartment.SCHOOL, "دَفْتَرٌ", 0xFF7C3AED)
    )
}

data class GameRecommendation(
    val gameType: GameType,
    val reasonArabic: String
)

object AdaptiveChallengeGenerator {

    private val beginnerFoundationChars = listOf("أ", "ب", "ت", "ث", "ج", "ح")

    fun buildLearnerSnapshot(
        lettersProgress: List<LetterProgressEntity>,
        skillProgress: List<SkillProgressEntity>,
        recentAttempts: List<LearningAttemptEntity>,
        forcedDifficulty: GameDifficulty? = null,
        nowMillis: Long = System.currentTimeMillis(),
        unlockedStoryVocabIds: Set<String> = emptySet()
    ): AdaptiveLearnerSnapshot {
        val letterByChar = ArabicCurriculum.letters.associateBy { it.char }
        val progressByChar = lettersProgress.associateBy { it.char }

        val practicedCharsFromSkills = skillProgress
            .filter { it.attemptsCount > 0 && it.targetId in letterByChar }
            .map { it.targetId }
            .toSet()

        val practicedCharsFromLetters = lettersProgress
            .filter { it.masteryPercent > 0 || it.lastPracticedTime > 0L || it.timesConfused > 0 }
            .map { it.char }
            .toSet()

        val combinedPracticedChars = (practicedCharsFromSkills + practicedCharsFromLetters)
        val practicedLetters = if (combinedPracticedChars.isEmpty()) {
            beginnerFoundationChars.mapNotNull { letterByChar[it] }
        } else {
            val existing = ArabicCurriculum.letters.filter { it.char in combinedPracticedChars }
            val nextFew = ArabicCurriculum.letters.filter { it.char !in combinedPracticedChars }.take(3)
            (existing + nextFew).distinctBy { it.char }
        }

        val masteredLetters = ArabicCurriculum.letters.filter { item ->
            (progressByChar[item.char]?.masteryPercent ?: 0) >= MasteryCalculator.MASTERY_THRESHOLD
        }

        val dueChars = skillProgress
            .filter {
                it.targetId in letterByChar &&
                    it.attemptsCount > 0 &&
                    it.masteryPercent < MasteryCalculator.MASTERY_THRESHOLD &&
                    SpacedRepetitionEngine.isDueForReview(it.nextReviewTimestamp, it.attemptsCount, nowMillis)
            }
            .sortedWith(compareByDescending<SkillProgressEntity> { it.wrongCount }.thenBy { it.nextReviewTimestamp })
            .map { it.targetId }
            .distinct()

        val confusedChars = (
            lettersProgress
                .filter { it.timesConfused > 0 && it.masteryPercent < MasteryCalculator.MASTERY_THRESHOLD }
                .sortedByDescending { it.timesConfused }
                .map { it.char } +
                skillProgress
                    .filter { it.targetId in letterByChar && it.wrongCount > 0 }
                    .sortedByDescending { it.wrongCount }
                    .map { it.targetId }
            ).distinct()

        fun avgSkill(type: SkillType): Int {
            val matching = skillProgress.filter { it.skillType == type.name && it.attemptsCount > 0 }
            return if (matching.isEmpty()) 0 else matching.map { it.masteryPercent }.average().roundToInt()
        }

        val visualAvg = avgSkill(SkillType.VISUAL_RECOGNITION)
        val phoneticAvg = avgSkill(SkillType.PHONETIC_RECOGNITION)
        val similarAvg = avgSkill(SkillType.SIMILAR_LETTERS_DISCRIMINATION)
        val harakatAvg = avgSkill(SkillType.HARAKAT)
        val wordAvg = avgSkill(SkillType.WORD_KNOWLEDGE)

        val totalAttempts = recentAttempts.size.coerceAtLeast(skillProgress.sumOf { it.attemptsCount })
        val totalCorrect = recentAttempts.count { it.isCorrect }.takeIf { recentAttempts.isNotEmpty() }
            ?: skillProgress.sumOf { it.correctCount }
        val accuracy = if (totalAttempts > 0) totalCorrect.toFloat() / totalAttempts.toFloat() else 0f

        // Never raise difficulty from stars alone; rely solely on mastered/practiced curriculum readiness & accuracy.
        val computedDifficulty = forcedDifficulty ?: when {
            masteredLetters.size >= 5 && accuracy >= 0.72f -> GameDifficulty.ADVANCED
            masteredLetters.size >= 2 || (combinedPracticedChars.size >= 3 && totalAttempts >= 5 && accuracy >= 0.60f) -> GameDifficulty.DEVELOPING
            else -> GameDifficulty.BEGINNER
        }

        val prioritizePhonetic = (visualAvg >= 55 && phoneticAvg + 10 <= visualAvg) ||
            skillProgress.any { it.skillType == SkillType.PHONETIC_RECOGNITION.name && it.wrongCount > it.correctCount }

        val prioritizeSimilar = confusedChars.any { ch -> LearningEngine.getSimilarLettersFor(ch).isNotEmpty() } ||
            skillProgress.any { it.skillType == SkillType.SIMILAR_LETTERS_DISCRIMINATION.name && it.wrongCount > 0 }

        val canUseHarakat = computedDifficulty != GameDifficulty.BEGINNER ||
            combinedPracticedChars.size >= 3 || harakatAvg > 0
        val canUseSyllablesAndWords = computedDifficulty != GameDifficulty.BEGINNER ||
            masteredLetters.size >= 2 || wordAvg > 0
        val canUseSentences = computedDifficulty == GameDifficulty.ADVANCED &&
            (masteredLetters.size >= 6 || wordAvg >= 50)

        return AdaptiveLearnerSnapshot(
            difficulty = computedDifficulty,
            practicedLetters = practicedLetters,
            masteredLetters = masteredLetters,
            dueReviewLetters = dueChars.mapNotNull { letterByChar[it] },
            confusedLetters = confusedChars.mapNotNull { letterByChar[it] },
            visualMasteryAvg = visualAvg,
            phoneticMasteryAvg = phoneticAvg,
            similarMasteryAvg = similarAvg,
            harakatMasteryAvg = harakatAvg,
            wordMasteryAvg = wordAvg,
            prioritizePhonetic = prioritizePhonetic,
            prioritizeSimilarDiscrimination = prioritizeSimilar,
            canUseHarakat = canUseHarakat,
            canUseSyllablesAndWords = canUseSyllablesAndWords,
            canUseSentences = canUseSentences,
            unlockedStoryVocabIds = unlockedStoryVocabIds
        )
    }

    private val storyVocabAliasMap: Map<String, String> = mapOf(
        "v_asad" to "1",
        "v_arnab" to "w_rabbit",
        "v_batta" to "w_duck",
        "v_samaka" to "w_fish",
        "v_qamar" to "w_moon",
        "v_shajara" to "w_tree",
        "v_fil" to "w_elephant",
        "v_qitta" to "w_cat",
        "v_hisan" to "w_horse",
        "v_ghazal" to "w_gazelle"
    )

    fun storyVocabWordPool(snapshot: AdaptiveLearnerSnapshot): List<VocabularyEntry> {
        if (snapshot.unlockedStoryVocabIds.isEmpty()) return emptyList()
        val directIds = snapshot.unlockedStoryVocabIds
        val mappedAliasIds = directIds.mapNotNull { storyVocabAliasMap[it] }.toSet()
        val matchedStories = ArabicStoryCatalog.allStories.filter { story ->
            story.targetVocabIds.any { it in directIds } ||
                story.questions.any { it.linkedVocabWordId in directIds }
        }
        val normalizedStoryTokens = matchedStories
            .flatMap { story -> story.pages.flatMap { it.tappableWords } }
            .map { ArabicWordUtils.stripDiacriticsAndTatweel(it.trim().trimEnd('،', '.', '!', '؟', ':', '؛')) }
            .filter { it.isNotBlank() }
            .toSet()

        return ArabicVocabularyCatalog.allWords.filter { entry ->
            entry.id in directIds ||
                entry.id in mappedAliasIds ||
                ArabicWordUtils.stripDiacriticsAndTatweel(entry.word) in normalizedStoryTokens
        }
    }

    fun recommendBestGame(snapshot: AdaptiveLearnerSnapshot): GameRecommendation {
        return when {
            snapshot.prioritizeSimilarDiscrimination -> GameRecommendation(
                gameType = GameType.LETTER_ADVENTURE,
                reasonArabic = "مُنَاسِبَةٌ لِتَمْيِيزِ الْحُرُوفِ الْمُتَشَابِهَةِ وَالِاسْتِكْشَافِ!"
            )
            snapshot.prioritizePhonetic -> GameRecommendation(
                gameType = GameType.SPACE_ADVENTURE,
                reasonArabic = "رِحْلَةٌ فَضَائِيَّةٌ لِتَقْوِيَةِ التَّمْيِيزِ الصَّوْتِيِّ!"
            )
            snapshot.harakatMasteryAvg < 45 && snapshot.canUseHarakat -> GameRecommendation(
                gameType = GameType.LETTER_FISHING,
                reasonArabic = "اصْطَدْ أَسْمَاكَ الْحُرُوفِ وَالْحَرَكَاتِ فِي الْبُحَيْرَةِ!"
            )
            snapshot.visualMasteryAvg in 20..69 -> GameRecommendation(
                gameType = GameType.MAGIC_MEMORY,
                reasonArabic = "طَابِقِ الْحُرُوفَ وَالصُّوَرَ فِي لُعْبَةِ الذَّاكِرَةِ السِّحْرِيَّةِ!"
            )
            snapshot.dueReviewLetters.isNotEmpty() -> GameRecommendation(
                gameType = GameType.ANIMAL_RESCUE,
                reasonArabic = "سَاعِدِ الْحَيَوَانَاتِ اللَّطِيفَةَ وَرَاجِعِ الْحُرُوفَ بِمَرَحٍ!"
            )
            snapshot.wordMasteryAvg in 1..39 && snapshot.canUseSyllablesAndWords -> GameRecommendation(
                gameType = GameType.ICE_CREAM_SHOP,
                reasonArabic = "حَضِّرِ الْآيْس كْرِيمَ وَتَعَلَّمِ الْأَلْوَانَ وَالْأَعْدَادَ وَالْكَلِمَاتِ!"
            )
            snapshot.canUseSentences || (snapshot.wordMasteryAvg >= 40 && snapshot.masteredLetters.size >= 4) -> GameRecommendation(
                gameType = GameType.ROBOT_LABORATORY,
                reasonArabic = "صَمِّمْ رُوبُوتًا ذَكِيًّا وَاشْحَنْهُ بِالْحُرُوفِ وَالْكَلِمَاتِ!"
            )
            snapshot.masteredLetters.size >= 3 -> GameRecommendation(
                gameType = GameType.CITY_BUILDER,
                reasonArabic = "أَبْدَعْتَ فِي التَّعَلُّمِ! ابْنِ مَدِينَتَكَ الْجَمِيلَةَ وَزَيِّنْهَا!"
            )
            snapshot.canUseSyllablesAndWords -> GameRecommendation(
                gameType = GameType.LITTLE_SUPERMARKET,
                reasonArabic = "تَسَوَّقْ وَطَبِّقِ الْكَلِمَاتِ وَالْأَعْدَادَ وَالْأَلْوَانَ!"
            )
            snapshot.practicedLetters.size >= 4 -> GameRecommendation(
                gameType = GameType.ANIMAL_RESCUE,
                reasonArabic = "مُغَامَرَةُ إِنْقَاذِ الْحَيَوَانَاتِ وَالْكِتَابَةِ التَّفَاعُلِيَّةِ!"
            )
            else -> GameRecommendation(
                gameType = GameType.CAR_RACING,
                reasonArabic = "بِدَايَةٌ مُمْتِعَةٌ لِتَعَلُّمِ أَصْوَاتِ الْحُرُوفِ!"
            )
        }
    }

    fun generateChallenges(
        gameType: GameType,
        snapshot: AdaptiveLearnerSnapshot,
        count: Int,
        sessionId: String,
        random: Random = Random.Default
    ): List<GameChallenge> {
        val targetPool = buildPrioritizedLetterSequence(snapshot, count, random)
        val challenges = mutableListOf<GameChallenge>()
        var lastSignature: String? = null

        for (index in 0 until count) {
            val candidateLetter = targetPool[index % targetPool.size]
            val challenge = when (gameType) {
                GameType.CAR_RACING -> buildCarRacingChallenge(
                    index = index,
                    sessionId = sessionId,
                    letter = candidateLetter,
                    snapshot = snapshot,
                    lastSignature = lastSignature,
                    random = random
                )
                GameType.BALLOON_POP -> buildBalloonPopChallenge(
                    index = index,
                    sessionId = sessionId,
                    letter = candidateLetter,
                    snapshot = snapshot,
                    lastSignature = lastSignature,
                    random = random
                )
                GameType.WORD_TRAIN -> buildWordTrainChallenge(
                    index = index,
                    sessionId = sessionId,
                    preferredLetter = candidateLetter,
                    snapshot = snapshot,
                    lastSignature = lastSignature,
                    random = random
                )
                GameType.LETTER_ADVENTURE -> buildLetterAdventureChallenge(
                    index = index,
                    sessionId = sessionId,
                    letter = candidateLetter,
                    snapshot = snapshot,
                    lastSignature = lastSignature,
                    random = random
                )
                GameType.LITTLE_SUPERMARKET -> buildLittleSupermarketChallenge(
                    index = index,
                    sessionId = sessionId,
                    preferredLetter = candidateLetter,
                    snapshot = snapshot,
                    lastSignature = lastSignature,
                    random = random
                )
                GameType.SPACE_ADVENTURE -> buildSpaceAdventureChallenge(
                    index = index,
                    sessionId = sessionId,
                    letter = candidateLetter,
                    snapshot = snapshot,
                    lastSignature = lastSignature,
                    random = random
                )
                GameType.ANIMAL_RESCUE -> buildAnimalRescueChallenge(
                    index = index,
                    sessionId = sessionId,
                    letter = candidateLetter,
                    snapshot = snapshot,
                    lastSignature = lastSignature,
                    random = random
                )
                GameType.MAGIC_MEMORY -> buildMagicMemoryChallenge(
                    index = index,
                    sessionId = sessionId,
                    letter = candidateLetter,
                    snapshot = snapshot,
                    lastSignature = lastSignature,
                    random = random
                )
                GameType.LETTER_FISHING -> buildLetterFishingChallenge(
                    index = index,
                    sessionId = sessionId,
                    letter = candidateLetter,
                    snapshot = snapshot,
                    lastSignature = lastSignature,
                    random = random
                )
                GameType.CITY_BUILDER -> buildCityBuilderChallenge(
                    index = index,
                    sessionId = sessionId,
                    letter = candidateLetter,
                    snapshot = snapshot,
                    lastSignature = lastSignature,
                    random = random
                )
                GameType.ICE_CREAM_SHOP -> buildIceCreamShopChallenge(
                    index = index,
                    sessionId = sessionId,
                    letter = candidateLetter,
                    snapshot = snapshot,
                    lastSignature = lastSignature,
                    random = random
                )
                GameType.ROBOT_LABORATORY -> buildRobotLabChallenge(
                    index = index,
                    sessionId = sessionId,
                    letter = candidateLetter,
                    snapshot = snapshot,
                    lastSignature = lastSignature,
                    random = random
                )
            }
            lastSignature = "${challenge.kind.name}:${challenge.target.targetId}"
            challenges.add(challenge)
        }
        return challenges
    }

    private fun buildPrioritizedLetterSequence(
        snapshot: AdaptiveLearnerSnapshot,
        needed: Int,
        random: Random
    ): List<LetterItem> {
        val ordered = mutableListOf<LetterItem>()
        ordered.addAll(snapshot.dueReviewLetters)
        ordered.addAll(snapshot.confusedLetters)
        ordered.addAll(snapshot.practicedLetters.shuffled(random))

        val deduplicated = ordered.distinctBy { it.char }.toMutableList()
        if (deduplicated.size < needed) {
            val extras = ArabicCurriculum.letters.filter { item ->
                deduplicated.none { it.char == item.char }
            }.take(needed - deduplicated.size)
            deduplicated.addAll(extras)
        }
        return deduplicated.ifEmpty { ArabicCurriculum.letters.take(6) }
    }

    private fun buildCarRacingChallenge(
        index: Int,
        sessionId: String,
        letter: LetterItem,
        snapshot: AdaptiveLearnerSnapshot,
        lastSignature: String?,
        random: Random
    ): GameChallenge {
        val availableKinds = buildList {
            if (snapshot.prioritizePhonetic) {
                add(GameChallengeKind.PHONETIC_LETTER_MATCH)
                add(GameChallengeKind.INITIAL_LETTER_OF_WORD)
            } else {
                add(GameChallengeKind.VISUAL_LETTER_MATCH)
                add(GameChallengeKind.PHONETIC_LETTER_MATCH)
            }
            if (LearningEngine.getSimilarLettersFor(letter.char).isNotEmpty()) {
                add(GameChallengeKind.SIMILAR_LETTER_DISCRIMINATION)
            }
            if (snapshot.canUseSyllablesAndWords) {
                add(GameChallengeKind.INITIAL_LETTER_OF_WORD)
            }
            if (snapshot.canUseHarakat && letter.harakat.isNotEmpty()) {
                add(GameChallengeKind.HARAKAT_MATCH)
            }
            if (snapshot.difficulty == GameDifficulty.ADVANCED) {
                add(GameChallengeKind.SYLLABLE_MATCH)
                add(GameChallengeKind.WORD_MATCH)
            }
        }

        val kind = pickNonRepeatingKind(availableKinds, index, letter.char, lastSignature, snapshot)
        val distractorsPool = snapshot.practicedLetters.ifEmpty { ArabicCurriculum.letters }

        return when (kind) {
            GameChallengeKind.SIMILAR_LETTER_DISCRIMINATION -> {
                val similars = LearningEngine.getSimilarLettersFor(letter.char)
                val distinctSimilars = similars.take(2).toMutableList()
                while (distinctSimilars.size < 2) {
                    val filler = distractorsPool.firstOrNull {
                        it.char != letter.char && it.char !in distinctSimilars
                    }?.char ?: ArabicCurriculum.letters.first { it.char != letter.char && it.char !in distinctSimilars }.char
                    distinctSimilars.add(filler)
                }
                val options = (listOf(
                    GameOption("opt_${letter.char}", letter.char, isCorrect = true, targetChar = letter.char)
                ) + distinctSimilars.map { d ->
                    GameOption("opt_$d", d, isCorrect = false, targetChar = d)
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_race_$index",
                    gameType = GameType.CAR_RACING,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = letter.char,
                        skillType = SkillType.SIMILAR_LETTERS_DISCRIMINATION,
                        linkedLetterChar = letter.char,
                        displayArabic = "${letter.name} (${letter.char})",
                        spokenPromptArabic = "مَيِّزْ وَادْخُلْ بَوَّابَةَ حَرْفِ ${letter.name}!",
                        spokenHintArabic = "انْتَبِهْ لِمَوْضِعِ النِّقَاطِ فِي حَرْفِ ${letter.name}!",
                        illustrationKey = letter.char
                    ),
                    promptTitleAr = "بَوَّابَةُ التَّمْيِيزِ: ${letter.name}",
                    promptAudioText = "اذْهَبْ إِلَى بَوَّابَةِ حَرْفِ ${letter.name}",
                    options = options
                )
            }

            GameChallengeKind.INITIAL_LETTER_OF_WORD -> {
                val others = distractorsPool.filter { it.char != letter.char }.shuffled(random).take(2)
                val options = (listOf(
                    GameOption("opt_${letter.char}", letter.char, isCorrect = true, targetChar = letter.char)
                ) + others.map {
                    GameOption("opt_${it.char}", it.char, isCorrect = false, targetChar = it.char)
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_race_$index",
                    gameType = GameType.CAR_RACING,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = letter.char,
                        skillType = SkillType.PHONETIC_RECOGNITION,
                        linkedLetterChar = letter.char,
                        displayArabic = letter.word,
                        spokenPromptArabic = "بِأَيِّ حَرْفٍ تَبْدَأُ كَلِمَةُ ${letter.word}؟",
                        spokenHintArabic = "كَلِمَةُ ${letter.word} تَبْدَأُ بِحَرْفِ ${letter.name}!",
                        illustrationKey = letter.word
                    ),
                    promptTitleAr = "بِدَايَةُ كَلِمَةِ: ${letter.word}",
                    promptAudioText = "بِأَيِّ حَرْفٍ تَبْدَأُ كَلِمَةُ ${letter.word}؟",
                    options = options
                )
            }

            GameChallengeKind.HARAKAT_MATCH -> {
                val harakaList = letter.harakat.take(3)
                val targetHaraka = harakaList[index % harakaList.size]
                val wrongHarakat = harakaList.filter { it.phonetic != targetHaraka.phonetic }.take(2)
                val options = (listOf(
                    GameOption("opt_${targetHaraka.phonetic}", targetHaraka.phonetic, isCorrect = true, targetChar = letter.char)
                ) + wrongHarakat.map {
                    GameOption("opt_${it.phonetic}", it.phonetic, isCorrect = false, targetChar = letter.char)
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_race_$index",
                    gameType = GameType.CAR_RACING,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = targetHaraka.phonetic,
                        skillType = SkillType.HARAKAT,
                        linkedLetterChar = letter.char,
                        displayArabic = "${targetHaraka.phonetic} (${targetHaraka.name})",
                        spokenPromptArabic = "اخْتَرِ الْحَرْفَ بِحَرَكَةِ ${targetHaraka.name}: ${targetHaraka.phonetic}",
                        spokenHintArabic = "حَرَكَةُ ${targetHaraka.name} مِثْلُ: ${targetHaraka.exampleWord}",
                        illustrationKey = letter.char
                    ),
                    promptTitleAr = "بَوَّابَةُ الْحَرَكَةِ: ${targetHaraka.name}",
                    promptAudioText = "اذْهَبْ إِلَى ${targetHaraka.phonetic} بِحَرَكَةِ ${targetHaraka.name}",
                    options = options
                )
            }

            GameChallengeKind.SYLLABLE_MATCH -> {
                val syllables = ArabicSyllableCatalog.maddPairs.map { it.longSyllable }.distinct()
                val targetSyl = syllables.firstOrNull { it.startsWith(letter.char) } ?: syllables[index % syllables.size]
                val wrongSyls = syllables.filter { it != targetSyl }.shuffled(random).take(2)
                val options = (listOf(
                    GameOption("opt_$targetSyl", targetSyl, isCorrect = true, targetChar = targetSyl.first().toString())
                ) + wrongSyls.map {
                    GameOption("opt_$it", it, isCorrect = false, targetChar = it.first().toString())
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_race_$index",
                    gameType = GameType.CAR_RACING,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = targetSyl,
                        skillType = SkillType.SYLLABLE_READING,
                        linkedLetterChar = targetSyl.first().toString(),
                        displayArabic = targetSyl,
                        spokenPromptArabic = "اذْهَبْ إِلَى الْمَقْطَعِ الصَّوْتِيِّ: $targetSyl",
                        spokenHintArabic = "اسْتَمِعْ لِلْمَقْطَعِ الطَّوِيلِ: $targetSyl"
                    ),
                    promptTitleAr = "الْمَقْطَعُ: $targetSyl",
                    promptAudioText = "اذْهَبْ إِلَى الْمَقْطَعِ $targetSyl",
                    options = options
                )
            }

            GameChallengeKind.WORD_MATCH -> {
                val others = distractorsPool.filter { it.char != letter.char }.shuffled(random).take(2)
                val options = (listOf(
                    GameOption("opt_${letter.word}", letter.word, isCorrect = true, targetChar = letter.char, illustrationKey = letter.word)
                ) + others.map {
                    GameOption("opt_${it.word}", it.word, isCorrect = false, targetChar = it.char, illustrationKey = it.word)
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_race_$index",
                    gameType = GameType.CAR_RACING,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = letter.word,
                        skillType = SkillType.WORD_KNOWLEDGE,
                        linkedLetterChar = letter.char,
                        displayArabic = letter.word,
                        spokenPromptArabic = "اخْتَرْ بَوَّابَةَ كَلِمَةِ: ${letter.word}",
                        spokenHintArabic = "كَلِمَةُ ${letter.word} تَبْدَأُ بِحَرْفِ ${letter.name}",
                        illustrationKey = letter.word
                    ),
                    promptTitleAr = "كَلِمَةُ: ${letter.word}",
                    promptAudioText = "اذْهَبْ إِلَى بَوَّابَةِ كَلِمَةِ ${letter.word}",
                    options = options
                )
            }

            else -> {
                val isPhonetic = (kind == GameChallengeKind.PHONETIC_LETTER_MATCH)
                val others = distractorsPool.filter { it.char != letter.char }.shuffled(random).take(2)
                val options = (listOf(
                    GameOption("opt_${letter.char}", letter.char, isCorrect = true, targetChar = letter.char)
                ) + others.map {
                    GameOption("opt_${it.char}", it.char, isCorrect = false, targetChar = it.char)
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_race_$index",
                    gameType = GameType.CAR_RACING,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = letter.char,
                        skillType = if (isPhonetic) SkillType.PHONETIC_RECOGNITION else SkillType.VISUAL_RECOGNITION,
                        linkedLetterChar = letter.char,
                        displayArabic = if (isPhonetic) letter.name else "${letter.name} (${letter.char})",
                        spokenPromptArabic = "اذْهَبْ إِلَى حَرْفِ ${letter.name}!",
                        spokenHintArabic = "حَرْفُ ${letter.name} مِثْلُ ${letter.word}!",
                        illustrationKey = letter.char
                    ),
                    promptTitleAr = if (isPhonetic) "اسْمَعْ وَاتَّجِهْ: ${letter.name}" else "بَوَّابَةُ حَرْفِ: ${letter.char}",
                    promptAudioText = "اذْهَبْ إِلَى حَرْفِ ${letter.name}",
                    options = options
                )
            }
        }
    }

    private fun buildBalloonPopChallenge(
        index: Int,
        sessionId: String,
        letter: LetterItem,
        snapshot: AdaptiveLearnerSnapshot,
        lastSignature: String?,
        random: Random
    ): GameChallenge {
        val availableKinds = buildList {
            if (snapshot.prioritizePhonetic) {
                add(GameChallengeKind.BALLOON_LISTEN_POP)
                add(GameChallengeKind.BALLOON_PICTURE_START_LETTER)
            } else {
                add(GameChallengeKind.BALLOON_LISTEN_POP)
                add(GameChallengeKind.BALLOON_FIND_ALL)
            }
            if (LearningEngine.getSimilarLettersFor(letter.char).isNotEmpty()) {
                add(GameChallengeKind.BALLOON_SIMILAR_LETTERS)
            }
            if (snapshot.canUseHarakat && letter.harakat.isNotEmpty()) {
                add(GameChallengeKind.BALLOON_HARAKAT_POP)
            }
            if (snapshot.canUseSyllablesAndWords) {
                add(GameChallengeKind.BALLOON_PICTURE_START_LETTER)
            }
            if (snapshot.difficulty == GameDifficulty.ADVANCED) {
                add(GameChallengeKind.BALLOON_SPELL_WORD)
            }
        }

        val kind = pickNonRepeatingKind(availableKinds, index, letter.char, lastSignature, snapshot)
        val balloonCount = when (snapshot.difficulty) {
            GameDifficulty.BEGINNER -> 4
            GameDifficulty.DEVELOPING -> 5
            GameDifficulty.ADVANCED -> 6
        }
        val pool = snapshot.practicedLetters.ifEmpty { ArabicCurriculum.letters }

        return when (kind) {
            GameChallengeKind.BALLOON_FIND_ALL -> {
                val targetCopies = 2
                val distractors = pool.filter { it.char != letter.char }.shuffled(random).take(balloonCount - targetCopies)
                val rawOptions = buildList {
                    repeat(targetCopies) { copyIdx ->
                        add(GameOption("opt_${letter.char}_$copyIdx", letter.char, isCorrect = true, targetChar = letter.char))
                    }
                    distractors.forEachIndexed { dIdx, d ->
                        add(GameOption("opt_${d.char}_d$dIdx", d.char, isCorrect = false, targetChar = d.char))
                    }
                }.shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_balloon_$index",
                    gameType = GameType.BALLOON_POP,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = letter.char,
                        skillType = SkillType.VISUAL_RECOGNITION,
                        linkedLetterChar = letter.char,
                        displayArabic = "${letter.name} (${letter.char})",
                        spokenPromptArabic = "ابْحَثْ عَنْ جَمِيعِ بَالُونَاتِ حَرْفِ ${letter.name}!",
                        spokenHintArabic = "هُنَاكَ بَالُونَانِ يَحْمِلَانِ حَرْفَ ${letter.char}!",
                        illustrationKey = letter.char
                    ),
                    promptTitleAr = "ابْحَثْ عَنْ جَمِيعِ بَالُونَاتِ: ${letter.char}",
                    promptAudioText = "ابْحَثْ عَنْ جَمِيعِ بَالُونَاتِ حَرْفِ ${letter.name}",
                    options = rawOptions,
                    requiredCorrectCount = targetCopies
                )
            }

            GameChallengeKind.BALLOON_SIMILAR_LETTERS -> {
                val similars = LearningEngine.getSimilarLettersFor(letter.char)
                val otherPool = pool.filter { it.char != letter.char && it.char !in similars }.shuffled(random)
                val chosenDistractors = (similars + otherPool.map { it.char }).distinct().take(balloonCount - 1)
                val options = (listOf(
                    GameOption("opt_${letter.char}", letter.char, isCorrect = true, targetChar = letter.char)
                ) + chosenDistractors.mapIndexed { i, d ->
                    GameOption("opt_${d}_$i", d, isCorrect = false, targetChar = d)
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_balloon_$index",
                    gameType = GameType.BALLOON_POP,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = letter.char,
                        skillType = SkillType.SIMILAR_LETTERS_DISCRIMINATION,
                        linkedLetterChar = letter.char,
                        displayArabic = letter.name,
                        spokenPromptArabic = "مَيِّزْ وَفَرْقِعْ بَالُونَ حَرْفِ ${letter.name}!",
                        spokenHintArabic = "انْظُرْ جَيِّدًا إِلَى النِّقَاطِ فِي حَرْفِ ${letter.name}",
                        illustrationKey = letter.char
                    ),
                    promptTitleAr = "مَيِّزِ الْمُتَشَابِهَاتِ: ${letter.name}",
                    promptAudioText = "فَرْقِعْ بَالُونَ حَرْفِ ${letter.name}",
                    options = options
                )
            }

            GameChallengeKind.BALLOON_PICTURE_START_LETTER -> {
                val others = pool.filter { it.char != letter.char }.shuffled(random).take(balloonCount - 1)
                val options = (listOf(
                    GameOption(
                        id = "opt_${letter.word}",
                        displayText = letter.word,
                        illustrationKey = letter.word,
                        isCorrect = true,
                        targetChar = letter.char
                    )
                ) + others.map { o ->
                    GameOption(
                        id = "opt_${o.word}",
                        displayText = o.word,
                        illustrationKey = o.word,
                        isCorrect = false,
                        targetChar = o.char
                    )
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_balloon_$index",
                    gameType = GameType.BALLOON_POP,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = letter.char,
                        skillType = SkillType.PHONETIC_RECOGNITION,
                        linkedLetterChar = letter.char,
                        displayArabic = "${letter.name} (${letter.char})",
                        spokenPromptArabic = "اخْتَرِ الصُّورَةَ الَّتِي تَبْدَأُ بِحَرْفِ ${letter.name}!",
                        spokenHintArabic = "صُورَةُ ${letter.word} تَبْدَأُ بِحَرْفِ ${letter.name}!",
                        illustrationKey = letter.word
                    ),
                    promptTitleAr = "صُورَةٌ تَبْدَأُ بِحَرْفِ: ${letter.char}",
                    promptAudioText = "اخْتَرِ الصُّورَةَ الَّتِي تَبْدَأُ بِحَرْفِ ${letter.name}",
                    options = options
                )
            }

            GameChallengeKind.BALLOON_HARAKAT_POP -> {
                val harakaList = letter.harakat.take(4)
                val targetHaraka = harakaList[index % harakaList.size]
                val wrongHarakat = harakaList.filter { it.phonetic != targetHaraka.phonetic }
                val options = (listOf(
                    GameOption("opt_${targetHaraka.phonetic}", targetHaraka.phonetic, isCorrect = true, targetChar = letter.char)
                ) + wrongHarakat.mapIndexed { i, h ->
                    GameOption("opt_${h.phonetic}_$i", h.phonetic, isCorrect = false, targetChar = letter.char)
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_balloon_$index",
                    gameType = GameType.BALLOON_POP,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = targetHaraka.phonetic,
                        skillType = SkillType.HARAKAT,
                        linkedLetterChar = letter.char,
                        displayArabic = "${targetHaraka.phonetic} (${targetHaraka.name})",
                        spokenPromptArabic = "فَرْقِعْ بَالُونَ ${targetHaraka.phonetic} بِحَرَكَةِ ${targetHaraka.name}!",
                        spokenHintArabic = "اسْتَمِعْ: ${targetHaraka.example}",
                        illustrationKey = letter.char
                    ),
                    promptTitleAr = "بَالُونُ الْحَرَكَةِ: ${targetHaraka.name}",
                    promptAudioText = "فَرْقِعْ بَالُونَ ${targetHaraka.phonetic} بِحَرَكَةِ ${targetHaraka.name}",
                    options = options
                )
            }

            GameChallengeKind.BALLOON_SPELL_WORD -> {
                val candidateWords = ArabicWordUtils.trainContentBank.filter {
                    it.category == WordTrainCategory.SHORT_WORD || it.category == WordTrainCategory.LETTER_ORDER
                }
                val chosen = candidateWords.firstOrNull { it.linkedLetterChar == letter.char }
                    ?: candidateWords[index % candidateWords.size]
                val distractors = ArabicWordUtils.distractorTokensFor(chosen.segmentsRightToLeft, 2)
                val options = (chosen.segmentsRightToLeft.mapIndexed { segIdx, token ->
                    GameOption("seq_${segIdx}_$token", token, isCorrect = true, targetChar = ArabicWordUtils.firstBaseLetter(token)?.toString())
                } + distractors.mapIndexed { dIdx, token ->
                    GameOption("dist_${dIdx}_$token", token, isCorrect = false, targetChar = ArabicWordUtils.firstBaseLetter(token)?.toString())
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_balloon_$index",
                    gameType = GameType.BALLOON_POP,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = chosen.completeText,
                        skillType = SkillType.WORD_KNOWLEDGE,
                        linkedLetterChar = chosen.linkedLetterChar,
                        displayArabic = chosen.completeText,
                        spokenPromptArabic = "فَرْقِعِ الْبَالُونَاتِ بِالتَّرْتِيبِ لِتَكْوِينَ كَلِمَةِ ${chosen.completeText}!",
                        spokenHintArabic = "ابْدَأْ مِنَ الْحَرْفِ الْأَوَّلِ عَلَى الْيَمِينِ: ${chosen.segmentsRightToLeft.first()}",
                        illustrationKey = chosen.illustrationKey
                    ),
                    promptTitleAr = "كَوِّنِ الْكَلِمَةَ: ${chosen.completeText}",
                    promptAudioText = "فَرْقِعِ الْبَالُونَاتِ بِالتَّرْتِيبِ لِتَكْوِينَ كَلِمَةِ ${chosen.completeText}",
                    options = options,
                    sequencePartsRightToLeft = chosen.segmentsRightToLeft,
                    requiredCorrectCount = chosen.segmentsRightToLeft.size
                )
            }

            else -> {
                val others = pool.filter { it.char != letter.char }.shuffled(random).take(balloonCount - 1)
                val options = (listOf(
                    GameOption("opt_${letter.char}", letter.char, isCorrect = true, targetChar = letter.char)
                ) + others.mapIndexed { i, o ->
                    GameOption("opt_${o.char}_$i", o.char, isCorrect = false, targetChar = o.char)
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_balloon_$index",
                    gameType = GameType.BALLOON_POP,
                    kind = GameChallengeKind.BALLOON_LISTEN_POP,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = letter.char,
                        skillType = SkillType.PHONETIC_RECOGNITION,
                        linkedLetterChar = letter.char,
                        displayArabic = letter.name,
                        spokenPromptArabic = "اسْمَعْ وَفَرْقِعْ بَالُونَ حَرْفِ ${letter.name}!",
                        spokenHintArabic = "حَرْفُ ${letter.name} مِثْلُ ${letter.word}",
                        illustrationKey = letter.char
                    ),
                    promptTitleAr = "فَرْقِعْ بَالُونَ: ${letter.name}",
                    promptAudioText = "اخْتَرِ الْحَرْفَ الَّذِي تَسْمَعُهُ: ${letter.name}",
                    options = options
                )
            }
        }
    }

    private fun buildWordTrainChallenge(
        index: Int,
        sessionId: String,
        preferredLetter: LetterItem,
        snapshot: AdaptiveLearnerSnapshot,
        lastSignature: String?,
        random: Random
    ): GameChallenge {
        val allowedKinds = buildList {
            when (snapshot.difficulty) {
                GameDifficulty.BEGINNER -> {
                    add(GameChallengeKind.TRAIN_ORDER_LETTERS)
                    add(GameChallengeKind.TRAIN_MATCH_LETTERS)
                    if (snapshot.canUseSyllablesAndWords) add(GameChallengeKind.TRAIN_BUILD_SYLLABLE)
                }
                GameDifficulty.DEVELOPING -> {
                    add(GameChallengeKind.TRAIN_BUILD_SYLLABLE)
                    add(GameChallengeKind.TRAIN_SHORT_WORD)
                    add(GameChallengeKind.TRAIN_MISSING_LETTER)
                    add(GameChallengeKind.TRAIN_ORDER_LETTERS)
                }
                GameDifficulty.ADVANCED -> {
                    add(GameChallengeKind.TRAIN_SHORT_WORD)
                    add(GameChallengeKind.TRAIN_LONGER_WORD)
                    add(GameChallengeKind.TRAIN_MISSING_LETTER)
                    if (snapshot.canUseSentences) add(GameChallengeKind.TRAIN_ORDER_SENTENCE)
                }
            }
        }

        val kind = pickNonRepeatingKind(allowedKinds, index, preferredLetter.char, lastSignature, snapshot)
        val bank = ArabicWordUtils.trainContentBank
        val storyWords = storyVocabWordPool(snapshot).map { entry ->
            WordTrainContentItem(
                id = "story_${entry.id}",
                completeText = entry.word,
                englishMeaning = entry.englishTranslation,
                segmentsRightToLeft = ArabicReadingEngine.segmentWordPhonologically(entry.word),
                linkedLetterChar = entry.primaryLetter,
                illustrationKey = entry.visualAssetKey ?: entry.primaryLetter,
                category = WordTrainCategory.SYLLABLE_BUILD
            )
        }
        val readingSyllableItems = if (snapshot.canUseSyllablesAndWords || storyWords.isNotEmpty()) {
            ArabicSyllableCatalog.allLessons
                .filter { it.level <= 2 && it.syllablesRightToLeft.size in 2..3 }
                .map { lesson ->
                    WordTrainContentItem(
                        id = lesson.id,
                        completeText = lesson.word,
                        englishMeaning = lesson.word,
                        segmentsRightToLeft = lesson.syllablesRightToLeft,
                        linkedLetterChar = lesson.targetLetterChar,
                        illustrationKey = lesson.visualAssetKey ?: lesson.targetLetterChar,
                        category = WordTrainCategory.SYLLABLE_BUILD
                    )
                } + storyWords
        } else emptyList()
        val readingSentenceItems = if (snapshot.canUseSentences) {
            ArabicSentenceCatalog.sentencesForLevel(1)
                .filter { it.wordsRightToLeft.size in 2..3 }
                .map { sent ->
                    WordTrainContentItem(
                        id = sent.id,
                        completeText = sent.text,
                        englishMeaning = sent.text,
                        segmentsRightToLeft = sent.wordsRightToLeft,
                        linkedLetterChar = sent.prerequisiteLetterChars.firstOrNull() ?: preferredLetter.char,
                        illustrationKey = sent.visualAssetKey ?: (sent.prerequisiteLetterChars.firstOrNull() ?: preferredLetter.char),
                        category = WordTrainCategory.SHORT_SENTENCE
                    )
                }
        } else emptyList()

        val item: WordTrainContentItem = when (kind) {
            GameChallengeKind.TRAIN_BUILD_SYLLABLE -> {
                val syls = (bank.filter { it.category == WordTrainCategory.SYLLABLE_BUILD } + readingSyllableItems)
                    .distinctBy { it.completeText }
                syls.firstOrNull { it.linkedLetterChar == preferredLetter.char && "${kind.name}:${it.completeText}" != lastSignature }
                    ?: syls.firstOrNull { "${kind.name}:${it.completeText}" != lastSignature }
                    ?: syls[index % syls.size]
            }
            GameChallengeKind.TRAIN_LONGER_WORD -> {
                val longs = bank.filter { it.category == WordTrainCategory.LONGER_WORD }
                longs.firstOrNull { "${kind.name}:${it.completeText}" != lastSignature }
                    ?: longs[index % longs.size]
            }
            GameChallengeKind.TRAIN_ORDER_SENTENCE -> {
                val sents = (bank.filter { it.category == WordTrainCategory.SHORT_SENTENCE } + readingSentenceItems)
                    .distinctBy { it.completeText }
                sents.firstOrNull { "${kind.name}:${it.completeText}" != lastSignature }
                    ?: sents[index % sents.size]
            }
            GameChallengeKind.TRAIN_ORDER_LETTERS, GameChallengeKind.TRAIN_MATCH_LETTERS -> {
                val simple = bank.filter { it.category == WordTrainCategory.LETTER_ORDER || it.category == WordTrainCategory.SHORT_WORD }
                simple.firstOrNull { it.linkedLetterChar == preferredLetter.char && "${kind.name}:${it.completeText}" != lastSignature }
                    ?: simple.firstOrNull { "${kind.name}:${it.completeText}" != lastSignature }
                    ?: simple[index % simple.size]
            }
            else -> {
                val shorts = bank.filter { it.category == WordTrainCategory.SHORT_WORD || it.category == WordTrainCategory.LETTER_ORDER }
                shorts.firstOrNull { it.linkedLetterChar == preferredLetter.char && "${kind.name}:${it.completeText}" != lastSignature }
                    ?: shorts.firstOrNull { "${kind.name}:${it.completeText}" != lastSignature }
                    ?: shorts[index % shorts.size]
            }
        }

        val distractorCount = when (kind) {
            GameChallengeKind.TRAIN_MATCH_LETTERS,
            GameChallengeKind.TRAIN_MISSING_LETTER -> 2
            GameChallengeKind.TRAIN_LONGER_WORD -> 1
            else -> if (snapshot.difficulty == GameDifficulty.BEGINNER) 0 else 1
        }
        val distractors = if (kind == GameChallengeKind.TRAIN_ORDER_SENTENCE) {
            emptyList()
        } else {
            ArabicWordUtils.distractorTokensFor(item.segmentsRightToLeft, distractorCount)
        }

        val missingIdx = if (kind == GameChallengeKind.TRAIN_MISSING_LETTER) {
            (item.missingSlotIndex ?: 0).coerceIn(0, item.segmentsRightToLeft.lastIndex)
        } else null

        val availableTokens = if (missingIdx != null) {
            listOf(item.segmentsRightToLeft[missingIdx]) + distractors
        } else {
            item.segmentsRightToLeft + distractors
        }

        val options = availableTokens.mapIndexed { optIdx, token ->
            val isRequired = if (missingIdx != null) {
                token == item.segmentsRightToLeft[missingIdx]
            } else {
                token in item.segmentsRightToLeft
            }
            GameOption(
                id = "carriage_${index}_${optIdx}_$token",
                displayText = token,
                isCorrect = isRequired,
                targetChar = ArabicWordUtils.firstBaseLetter(token)?.toString() ?: item.linkedLetterChar
            )
        }.shuffled(random)

        val promptTitle = when (kind) {
            GameChallengeKind.TRAIN_BUILD_SYLLABLE -> "كَوِّنِ الْمَقْطَعَ: ${item.completeText}"
            GameChallengeKind.TRAIN_MISSING_LETTER -> "أَكْمِلِ الْحَرْفَ النَّاقِصَ فِي: ${item.completeText}"
            GameChallengeKind.TRAIN_ORDER_SENTENCE -> "رَتِّبِ الْجُمْلَةَ: ${item.completeText}"
            GameChallengeKind.TRAIN_MATCH_LETTERS -> "طَابِقْ حُرُوفَ: ${item.completeText}"
            else -> "كَوِّنْ كَلِمَةَ: ${item.completeText}"
        }
        val promptAudio = when (kind) {
            GameChallengeKind.TRAIN_MISSING_LETTER -> "ابْحَثْ عَنِ الْحَرْفِ النَّاقِصِ فِي كَلِمَةِ ${item.completeText}"
            GameChallengeKind.TRAIN_ORDER_SENTENCE -> "رَتِّبْ كَلِمَاتِ الْجُمْلَةِ مِنَ الْيَمِينِ إِلَى الْيَسَارِ: ${item.completeText}"
            else -> "رَتِّبِ الْعَرَبَاتِ لِتَكْوِينَ ${item.completeText}"
        }
        val hintAudio = if (missingIdx != null) {
            "الْحَرْفُ النَّاقِصُ هُوَ ${item.segmentsRightToLeft[missingIdx]}"
        } else {
            "ابْدَأْ مِنَ الْيَمِينِ بِـ ${item.segmentsRightToLeft.first()}"
        }

        return GameChallenge(
            challengeId = "${sessionId}_train_$index",
            gameType = GameType.WORD_TRAIN,
            kind = kind,
            difficulty = snapshot.difficulty,
            target = GameLearningTarget(
                targetId = item.completeText,
                skillType = kind.skillType,
                linkedLetterChar = item.linkedLetterChar,
                displayArabic = item.completeText,
                spokenPromptArabic = promptAudio,
                spokenHintArabic = hintAudio,
                illustrationKey = item.illustrationKey
            ),
            promptTitleAr = promptTitle,
            promptAudioText = promptAudio,
            options = options,
            sequencePartsRightToLeft = item.segmentsRightToLeft,
            missingSlotIndex = missingIdx
        )
    }

    private fun buildLetterAdventureChallenge(
        index: Int,
        sessionId: String,
        letter: LetterItem,
        snapshot: AdaptiveLearnerSnapshot,
        lastSignature: String?,
        random: Random
    ): GameChallenge {
        val availableKinds = buildList {
            if (snapshot.prioritizePhonetic) {
                add(GameChallengeKind.ADVENTURE_SOUND_GATE)
                add(GameChallengeKind.ADVENTURE_COLLECT_LETTER)
            } else {
                add(GameChallengeKind.ADVENTURE_COLLECT_LETTER)
                add(GameChallengeKind.ADVENTURE_SOUND_GATE)
            }
            if (LearningEngine.getSimilarLettersFor(letter.char).isNotEmpty()) {
                add(GameChallengeKind.ADVENTURE_SIMILAR_BRIDGE)
            }
            if (snapshot.canUseHarakat && letter.harakat.isNotEmpty()) {
                add(GameChallengeKind.ADVENTURE_HARAKAT_KEY)
            }
        }
        val kind = pickNonRepeatingKind(availableKinds, index, letter.char, lastSignature, snapshot)
        val pool = snapshot.practicedLetters.ifEmpty { ArabicCurriculum.letters }

        return when (kind) {
            GameChallengeKind.ADVENTURE_SIMILAR_BRIDGE -> {
                val similars = LearningEngine.getSimilarLettersFor(letter.char)
                val extras = pool.filter { it.char != letter.char && it.char !in similars }.map { it.char }
                val distractors = (similars + extras).distinct().take(2)
                val options = (listOf(
                    GameOption("adv_opt_${letter.char}", letter.char, isCorrect = true, targetChar = letter.char)
                ) + distractors.mapIndexed { i, d ->
                    GameOption("adv_opt_${d}_$i", d, isCorrect = false, targetChar = d)
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_adv_$index",
                    gameType = GameType.LETTER_ADVENTURE,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = letter.char,
                        skillType = SkillType.SIMILAR_LETTERS_DISCRIMINATION,
                        linkedLetterChar = letter.char,
                        displayArabic = "${letter.name} (${letter.char})",
                        spokenPromptArabic = "اقْفِزْ وَافْتَحِ الْجِسْرَ بِحَرْفِ ${letter.name}!",
                        spokenHintArabic = "انْظُرْ لِلنِّقَاطِ فِي حَرْفِ ${letter.name} مِثْلُ ${letter.word}",
                        illustrationKey = letter.char
                    ),
                    promptTitleAr = "جِسْرُ الْمُتَشَابِهَاتِ: ${letter.name}",
                    promptAudioText = "ابْحَثْ عَنْ جَوْهَرَةِ حَرْفِ ${letter.name} لِفَتْحِ الْجِسْرِ",
                    options = options
                )
            }

            GameChallengeKind.ADVENTURE_HARAKAT_KEY -> {
                val harakaList = letter.harakat.take(3)
                val targetHaraka = harakaList[index % harakaList.size]
                val wrongs = harakaList.filter { it.phonetic != targetHaraka.phonetic }.take(2)
                val options = (listOf(
                    GameOption("adv_opt_${targetHaraka.phonetic}", targetHaraka.phonetic, isCorrect = true, targetChar = letter.char)
                ) + wrongs.mapIndexed { i, h ->
                    GameOption("adv_opt_${h.phonetic}_$i", h.phonetic, isCorrect = false, targetChar = letter.char)
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_adv_$index",
                    gameType = GameType.LETTER_ADVENTURE,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = targetHaraka.phonetic,
                        skillType = SkillType.HARAKAT,
                        linkedLetterChar = letter.char,
                        displayArabic = "${targetHaraka.phonetic} (${targetHaraka.name})",
                        spokenPromptArabic = "التَقِطْ مِفْتَاحَ الْحَرَكَةِ: ${targetHaraka.phonetic} بِحَرَكَةِ ${targetHaraka.name}!",
                        spokenHintArabic = "اسْتَمِعْ جَيِّدًا: ${targetHaraka.example}",
                        illustrationKey = letter.char
                    ),
                    promptTitleAr = "مِفْتَاحُ الْحَرَكَةِ: ${targetHaraka.name}",
                    promptAudioText = "اقْفِزْ إِلَى ${targetHaraka.phonetic} لِفَتْحِ الْبَوَّابَةِ السِّحْرِيَّةِ",
                    options = options
                )
            }

            GameChallengeKind.ADVENTURE_SOUND_GATE -> {
                val distractors = pool.filter { it.char != letter.char }.shuffled(random).take(2)
                val options = (listOf(
                    GameOption("adv_opt_${letter.char}", letter.char, isCorrect = true, targetChar = letter.char, illustrationKey = letter.word)
                ) + distractors.mapIndexed { i, o ->
                    GameOption("adv_opt_${o.char}_$i", o.char, isCorrect = false, targetChar = o.char, illustrationKey = o.word)
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_adv_$index",
                    gameType = GameType.LETTER_ADVENTURE,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = letter.char,
                        skillType = SkillType.PHONETIC_RECOGNITION,
                        linkedLetterChar = letter.char,
                        displayArabic = letter.word,
                        spokenPromptArabic = "بَوَّابَةُ الْكَهْفِ تُرِيدُ الْحَرْفَ الَّذِي تَبْدَأُ بِهِ كَلِمَةُ ${letter.word}!",
                        spokenHintArabic = "كَلِمَةُ ${letter.word} تَبْدَأُ بِحَرْفِ ${letter.name}!",
                        illustrationKey = letter.word
                    ),
                    promptTitleAr = "بَوَّابَةُ كَلِمَةِ: ${letter.word}",
                    promptAudioText = "اقْفِزْ وَالْتَقِطْ بِدَايَةَ كَلِمَةِ ${letter.word}",
                    options = options
                )
            }

            else -> {
                val distractors = pool.filter { it.char != letter.char }.shuffled(random).take(2)
                val options = (listOf(
                    GameOption("adv_opt_${letter.char}", letter.char, isCorrect = true, targetChar = letter.char)
                ) + distractors.mapIndexed { i, o ->
                    GameOption("adv_opt_${o.char}_$i", o.char, isCorrect = false, targetChar = o.char)
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_adv_$index",
                    gameType = GameType.LETTER_ADVENTURE,
                    kind = GameChallengeKind.ADVENTURE_COLLECT_LETTER,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = letter.char,
                        skillType = SkillType.VISUAL_RECOGNITION,
                        linkedLetterChar = letter.char,
                        displayArabic = "${letter.name} (${letter.char})",
                        spokenPromptArabic = "تَحَرَّكْ وَاقْفِزْ لِجَمْعِ حَرْفِ ${letter.name}!",
                        spokenHintArabic = "حَرْفُ ${letter.name} مِثْلُ ${letter.word}!",
                        illustrationKey = letter.char
                    ),
                    promptTitleAr = "اجْمَعْ حَرْفَ: ${letter.char}",
                    promptAudioText = "ابْحَثْ عَنْ جَوْهَرَةِ حَرْفِ ${letter.name} وَاقْفِزْ إِلَيْهَا",
                    options = options
                )
            }
        }
    }

    private fun buildLittleSupermarketChallenge(
        index: Int,
        sessionId: String,
        preferredLetter: LetterItem,
        snapshot: AdaptiveLearnerSnapshot,
        lastSignature: String?,
        random: Random
    ): GameChallenge {
        val availableKinds = buildList {
            add(GameChallengeKind.MARKET_COUNT_SINGLE)
            add(GameChallengeKind.MARKET_LISTEN_WORD)
            add(GameChallengeKind.MARKET_COLOR_ITEM)
            add(GameChallengeKind.MARKET_FIRST_LETTER)
            if (snapshot.difficulty != GameDifficulty.BEGINNER || index % 2 == 1) {
                add(GameChallengeKind.MARKET_COUNT_MULTI)
            }
        }
        val kind = pickNonRepeatingKind(availableKinds, index, preferredLetter.char, lastSignature, snapshot)
        val allProducts = SupermarketCatalog.products

        val candidateProduct = allProducts.firstOrNull {
            it.firstLetterChar == preferredLetter.char && "${kind.name}:${it.id}" != lastSignature
        } ?: allProducts.filter { "${kind.name}:${it.id}" != lastSignature }[index % allProducts.size]

        val distractors = allProducts
            .filter { it.id != candidateProduct.id }
            .sortedBy { if (it.department != candidateProduct.department) 0 else 1 }
            .shuffled(random)
            .take(5)

        val quantity = when (kind) {
            GameChallengeKind.MARKET_COUNT_MULTI -> when (snapshot.difficulty) {
                GameDifficulty.BEGINNER -> 2
                GameDifficulty.DEVELOPING -> 2 + (index % 2)
                GameDifficulty.ADVANCED -> 3 + (index % 2)
            }
            else -> 1
        }

        val countPhrase = when (quantity) {
            1 -> "${candidateProduct.singularArabic} وَاحِدًا"
            2 -> candidateProduct.countTwoArabic
            3 -> "ثَلَاثَ ${candidateProduct.pluralArabic}"
            else -> "أَرْبَعَ ${candidateProduct.pluralArabic}"
        }

        val options = (listOf(
            GameOption(
                id = "mkt_${candidateProduct.id}",
                displayText = candidateProduct.singularArabic,
                subText = candidateProduct.colorArabic,
                illustrationKey = candidateProduct.illustrationKey,
                isCorrect = true,
                targetChar = candidateProduct.firstLetterChar,
                requiredCount = quantity,
                categoryId = candidateProduct.department.id
            )
        ) + distractors.map { d ->
            GameOption(
                id = "mkt_${d.id}",
                displayText = d.singularArabic,
                subText = d.colorArabic,
                illustrationKey = d.illustrationKey,
                isCorrect = false,
                targetChar = d.firstLetterChar,
                requiredCount = 1,
                categoryId = d.department.id
            )
        }).shuffled(random)

        val promptTitle = when (kind) {
            GameChallengeKind.MARKET_COUNT_MULTI -> "أَحْضِرْ: $countPhrase ($quantity)"
            GameChallengeKind.MARKET_COLOR_ITEM -> "اخْتَرِ الْمُنْتَجَ ${candidateProduct.colorArabic}: ${candidateProduct.singularArabic}"
            GameChallengeKind.MARKET_FIRST_LETTER -> "مُنْتَجٌ يَبْدَأُ بِحَرْفِ: ${candidateProduct.firstLetterChar}"
            GameChallengeKind.MARKET_LISTEN_WORD -> "اسْمَعْ وَضَعْ فِي السَّلَّةِ: ${candidateProduct.singularArabic}"
            else -> "أَحْضِرْ: ${candidateProduct.singularArabic}"
        }

        val spokenPrompt = when (kind) {
            GameChallengeKind.MARKET_COUNT_MULTI -> "ضَعْ فِي السَّلَّةِ $countPhrase، ثُمَّ ادْفَعِ الْعَرَبَةَ لِلْمُحَاسِبِ!"
            GameChallengeKind.MARKET_COLOR_ITEM -> "ابْحَثْ عَنْ ${candidateProduct.singularArabic} ذِي اللَّوْنِ ${candidateProduct.colorArabic} وَضَعْهُ فِي السَّلَّةِ!"
            GameChallengeKind.MARKET_FIRST_LETTER -> "اخْتَرْ مِنَ الرُّفُوفِ الْمُنْتَجَ الَّذِي يَبْدَأُ بِحَرْفِ ${candidateProduct.firstLetterName}!"
            GameChallengeKind.MARKET_LISTEN_WORD -> "أُرِيدُ شِرَاءَ ${candidateProduct.singularArabic}، هَلْ يُمْكِنُكَ وَضْعُهُ فِي السَّلَّةِ؟"
            else -> "تَسَوَّقْ وَضَعْ ${candidateProduct.singularArabic} فِي السَّلَّةِ!"
        }

        val spokenHint = "ابْحَثْ فِي قِسْمِ ${candidateProduct.department.arabicName} عَنْ ${candidateProduct.singularArabic}، وَتَبْدَأُ بِحَرْفِ ${candidateProduct.firstLetterName}."

        return GameChallenge(
            challengeId = "${sessionId}_mkt_$index",
            gameType = GameType.LITTLE_SUPERMARKET,
            kind = kind,
            difficulty = snapshot.difficulty,
            target = GameLearningTarget(
                targetId = if (kind == GameChallengeKind.MARKET_FIRST_LETTER) candidateProduct.firstLetterChar else candidateProduct.singularArabic,
                skillType = kind.skillType,
                linkedLetterChar = candidateProduct.firstLetterChar,
                displayArabic = countPhrase,
                spokenPromptArabic = spokenPrompt,
                spokenHintArabic = spokenHint,
                illustrationKey = candidateProduct.illustrationKey
            ),
            promptTitleAr = promptTitle,
            promptAudioText = spokenPrompt,
            options = options,
            requiredCorrectCount = quantity
        )
    }

    private fun buildSpaceAdventureChallenge(
        index: Int,
        sessionId: String,
        letter: LetterItem,
        snapshot: AdaptiveLearnerSnapshot,
        lastSignature: String?,
        random: Random
    ): GameChallenge {
        val availableKinds = buildList {
            if (snapshot.prioritizePhonetic) {
                add(GameChallengeKind.SPACE_PHONETIC_STAR)
                add(GameChallengeKind.SPACE_COLLECT_LETTER)
            } else {
                add(GameChallengeKind.SPACE_COLLECT_LETTER)
                add(GameChallengeKind.SPACE_PHONETIC_STAR)
            }
            if (snapshot.canUseHarakat && letter.harakat.isNotEmpty()) {
                add(GameChallengeKind.SPACE_HARAKAT_PORTAL)
            }
            if (snapshot.canUseSyllablesAndWords) {
                add(GameChallengeKind.SPACE_SYLLABLE_DOCK)
                add(GameChallengeKind.SPACE_WORD_PLANET)
            }
        }
        val kind = pickNonRepeatingKind(availableKinds, index, letter.char, lastSignature, snapshot)
        val pool = snapshot.practicedLetters.ifEmpty { ArabicCurriculum.letters }

        return when (kind) {
            GameChallengeKind.SPACE_SYLLABLE_DOCK -> {
                val sylBank = ArabicSyllableCatalog.maddPairs.map { it.longSyllable }.distinct()
                val targetSyl = sylBank.firstOrNull { it.startsWith(letter.char) } ?: sylBank[index % sylBank.size]
                val wrongs = sylBank.filter { it != targetSyl }.shuffled(random).take(2)
                val options = (listOf(
                    GameOption("sp_opt_$targetSyl", targetSyl, isCorrect = true, targetChar = targetSyl.first().toString())
                ) + wrongs.mapIndexed { i, s ->
                    GameOption("sp_opt_${s}_$i", s, isCorrect = false, targetChar = s.first().toString())
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_space_$index",
                    gameType = GameType.SPACE_ADVENTURE,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = targetSyl,
                        skillType = SkillType.SYLLABLE_READING,
                        linkedLetterChar = targetSyl.first().toString(),
                        displayArabic = targetSyl,
                        spokenPromptArabic = "طِرْ بِالْمَرْكَبَةِ إِلَى كَبْسُولَةِ الْمَقْطَعِ: $targetSyl!",
                        spokenHintArabic = "كَوْكَبُ الْمَقَاطِعِ يَنْتَظِرُ الْمَقْطَعَ: $targetSyl"
                    ),
                    promptTitleAr = "كَوْكَبُ الْمَقَاطِعِ: $targetSyl",
                    promptAudioText = "وَجِّهِ الْمَرْكَبَةَ نَحْوَ $targetSyl لِفَتْحِ الْبَوَّابَةِ الْفَضَائِيَّةِ",
                    options = options
                )
            }

            GameChallengeKind.SPACE_HARAKAT_PORTAL -> {
                val harakaList = letter.harakat.take(3)
                val targetHaraka = harakaList[index % harakaList.size]
                val wrongs = harakaList.filter { it.phonetic != targetHaraka.phonetic }.take(2)
                val options = (listOf(
                    GameOption("sp_opt_${targetHaraka.phonetic}", targetHaraka.phonetic, isCorrect = true, targetChar = letter.char)
                ) + wrongs.mapIndexed { i, h ->
                    GameOption("sp_opt_${h.phonetic}_$i", h.phonetic, isCorrect = false, targetChar = letter.char)
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_space_$index",
                    gameType = GameType.SPACE_ADVENTURE,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = targetHaraka.phonetic,
                        skillType = SkillType.HARAKAT,
                        linkedLetterChar = letter.char,
                        displayArabic = "${targetHaraka.phonetic} (${targetHaraka.name})",
                        spokenPromptArabic = "ادْخُلْ بَوَّابَةَ الْفَضَاءِ عِنْدَ: ${targetHaraka.phonetic} بِحَرَكَةِ ${targetHaraka.name}!",
                        spokenHintArabic = "مِثَالُ الْحَرَكَةِ: ${targetHaraka.exampleWord}",
                        illustrationKey = letter.char
                    ),
                    promptTitleAr = "كَوْكَبُ الْحَرَكَاتِ: ${targetHaraka.name}",
                    promptAudioText = "اتَّجِهْ إِلَى نَجْمَةِ ${targetHaraka.phonetic}",
                    options = options
                )
            }

            GameChallengeKind.SPACE_WORD_PLANET -> {
                val wrongs = pool.filter { it.char != letter.char }.shuffled(random).take(2)
                val options = (listOf(
                    GameOption("sp_opt_${letter.word}", letter.word, isCorrect = true, targetChar = letter.char, illustrationKey = letter.word)
                ) + wrongs.mapIndexed { i, o ->
                    GameOption("sp_opt_${o.word}_$i", o.word, isCorrect = false, targetChar = o.char, illustrationKey = o.word)
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_space_$index",
                    gameType = GameType.SPACE_ADVENTURE,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = letter.word,
                        skillType = SkillType.WORD_KNOWLEDGE,
                        linkedLetterChar = letter.char,
                        displayArabic = letter.word,
                        spokenPromptArabic = "حَلِّقْ إِلَى كَوْكَبِ كَلِمَةِ: ${letter.word}!",
                        spokenHintArabic = "كَلِمَةُ ${letter.word} تَبْدَأُ بِحَرْفِ ${letter.name}",
                        illustrationKey = letter.word
                    ),
                    promptTitleAr = "كَوْكَبُ الْكَلِمَاتِ: ${letter.word}",
                    promptAudioText = "التَقِطْ كَبْسُولَةَ كَلِمَةِ ${letter.word}",
                    options = options
                )
            }

            else -> {
                val isPhonetic = kind == GameChallengeKind.SPACE_PHONETIC_STAR
                val wrongs = pool.filter { it.char != letter.char }.shuffled(random).take(2)
                val options = (listOf(
                    GameOption("sp_opt_${letter.char}", letter.char, isCorrect = true, targetChar = letter.char)
                ) + wrongs.mapIndexed { i, o ->
                    GameOption("sp_opt_${o.char}_$i", o.char, isCorrect = false, targetChar = o.char)
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_space_$index",
                    gameType = GameType.SPACE_ADVENTURE,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = letter.char,
                        skillType = if (isPhonetic) SkillType.PHONETIC_RECOGNITION else SkillType.VISUAL_RECOGNITION,
                        linkedLetterChar = letter.char,
                        displayArabic = "${letter.name} (${letter.char})",
                        spokenPromptArabic = "وَجِّهْ مَرْكَبَتَكَ نَحْوَ نَجْمَةِ حَرْفِ ${letter.name}!",
                        spokenHintArabic = "حَرْفُ ${letter.name} مِثْلُ ${letter.word}!",
                        illustrationKey = letter.char
                    ),
                    promptTitleAr = if (isPhonetic) "كَوْكَبُ الْأَصْوَاتِ: ${letter.name}" else "كَوْكَبُ الْحُرُوفِ: ${letter.char}",
                    promptAudioText = "طِرْ إِلَى حَرْفِ ${letter.name}",
                    options = options
                )
            }
        }
    }

    private fun buildAnimalRescueChallenge(
        index: Int,
        sessionId: String,
        letter: LetterItem,
        snapshot: AdaptiveLearnerSnapshot,
        lastSignature: String?,
        random: Random
    ): GameChallenge {
        val availableKinds = buildList {
            add(GameChallengeKind.RESCUE_DUCK_BRIDGE)
            add(GameChallengeKind.RESCUE_BUNNY_DOOR)
            add(GameChallengeKind.RESCUE_ANIMAL_FEEDING)
            add(GameChallengeKind.RESCUE_TURTLE_PATH)
            if (snapshot.canUseSyllablesAndWords || index >= 3) {
                add(GameChallengeKind.RESCUE_BIRD_NEST_RTL)
            }
        }
        val kind = availableKinds[index % availableKinds.size].let { base ->
            if ("${base.name}:${letter.char}" == lastSignature && availableKinds.size > 1) {
                availableKinds[(index + 1) % availableKinds.size]
            } else base
        }
        val pool = snapshot.practicedLetters.ifEmpty { ArabicCurriculum.letters }

        return when (kind) {
            GameChallengeKind.RESCUE_DUCK_BRIDGE -> {
                val animal = if (index % 2 == 0) RescueAnimalSpecies.DUCK else RescueAnimalSpecies.ELEPHANT
                val plankTargets = 2
                val distractors = pool.filter { it.char != letter.char }.shuffled(random).take(3)
                val options = (List(plankTargets) { idxCopy ->
                    GameOption(
                        id = "plank_${letter.char}_$idxCopy",
                        displayText = letter.char,
                        isCorrect = true,
                        targetChar = letter.char,
                        animalId = animal.id
                    )
                } + distractors.mapIndexed { dIdx, d ->
                    GameOption(
                        id = "plank_${d.char}_d$dIdx",
                        displayText = d.char,
                        isCorrect = false,
                        targetChar = d.char,
                        animalId = animal.id
                    )
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_rescue_$index",
                    gameType = GameType.ANIMAL_RESCUE,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = letter.char,
                        skillType = SkillType.VISUAL_RECOGNITION,
                        linkedLetterChar = letter.char,
                        displayArabic = "${letter.name} (${letter.char})",
                        spokenPromptArabic = "${animal.arabicName} تَنْتَظِرُ عُبُورَ النَّهْرِ! ضَعْ أَلْوَاحَ حَرْفِ ${letter.name} عَلَى الْجِسْرِ!",
                        spokenHintArabic = "ابْحَثْ عَنِ الْأَلْوَاحِ الَّتِي تَحْمِلُ حَرْفَ ${letter.char}",
                        illustrationKey = animal.id
                    ),
                    promptTitleAr = "سَاعِدْ ${animal.arabicName} لِلْعُبُورِ: ${letter.char}",
                    promptAudioText = "ابْنِ الْجِسْرَ بِأَلْوَاحِ حَرْفِ ${letter.name}",
                    options = options,
                    requiredCorrectCount = plankTargets
                )
            }

            GameChallengeKind.RESCUE_BUNNY_DOOR -> {
                val animal = if (index % 2 == 0) RescueAnimalSpecies.BUNNY else RescueAnimalSpecies.CAT
                val similars = LearningEngine.getSimilarLettersFor(letter.char)
                val distractorChars = (similars + pool.filter { it.char != letter.char }.map { it.char }).distinct().take(2)
                val options = (listOf(
                    GameOption(
                        id = "door_${letter.char}",
                        displayText = letter.char,
                        subText = "بَابُ ${letter.name}",
                        isCorrect = true,
                        targetChar = letter.char,
                        animalId = animal.id
                    )
                ) + distractorChars.mapIndexed { i, ch ->
                    GameOption(
                        id = "door_${ch}_$i",
                        displayText = ch,
                        isCorrect = false,
                        targetChar = ch,
                        animalId = animal.id
                    )
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_rescue_$index",
                    gameType = GameType.ANIMAL_RESCUE,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = letter.char,
                        skillType = SkillType.PHONETIC_RECOGNITION,
                        linkedLetterChar = letter.char,
                        displayArabic = letter.name,
                        spokenPromptArabic = "${animal.arabicName} يَسْمَعُ صَوْتَ حَرْفِ ${letter.name}! افْتَحِ الْبَابَ الصَّحِيحَ!",
                        spokenHintArabic = "صَوْتُ حَرْفِ ${letter.name} مِثْلُ ${letter.word}",
                        illustrationKey = animal.id
                    ),
                    promptTitleAr = "افْتَحْ بَابَ ${animal.arabicName}: ${letter.name}",
                    promptAudioText = "اسْمَعْ وَافْتَحْ بَابَ حَرْفِ ${letter.name}",
                    options = options
                )
            }

            GameChallengeKind.RESCUE_ANIMAL_FEEDING -> {
                val feedingAnimals = listOf(
                    RescueAnimalSpecies.MONKEY,
                    RescueAnimalSpecies.BUNNY,
                    RescueAnimalSpecies.SHEEP,
                    RescueAnimalSpecies.CAT,
                    RescueAnimalSpecies.DUCK
                )
                val chosenAnimal = feedingAnimals[index % feedingAnimals.size]
                val foodBank = listOf(
                    "جَزَرٌ" to "جَزَرٌ",
                    "عُشْبٌ" to "عُشْبٌ",
                    "بُذُورٌ" to "بُذُورٌ",
                    "مَوْزٌ" to "مَوْز",
                    "حَلِيبٌ" to "حَلِيبٌ",
                    "تُفَّاحَةٌ" to "تُفَّاحَة"
                )
                val correctFoodPair = foodBank.firstOrNull { it.second == chosenAnimal.foodKey } ?: foodBank.first()
                val wrongs = foodBank.filter { it.second != correctFoodPair.second }.shuffled(random).take(2)
                val options = (listOf(
                    GameOption(
                        id = "food_${correctFoodPair.second}",
                        displayText = correctFoodPair.first,
                        illustrationKey = correctFoodPair.second,
                        isCorrect = true,
                        targetChar = correctFoodPair.first.first().toString(),
                        animalId = chosenAnimal.id
                    )
                ) + wrongs.mapIndexed { i, pair ->
                    GameOption(
                        id = "food_${pair.second}_$i",
                        displayText = pair.first,
                        illustrationKey = pair.second,
                        isCorrect = false,
                        targetChar = pair.first.first().toString(),
                        animalId = chosenAnimal.id
                    )
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_rescue_$index",
                    gameType = GameType.ANIMAL_RESCUE,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = correctFoodPair.first,
                        skillType = SkillType.WORD_KNOWLEDGE,
                        linkedLetterChar = letter.char,
                        displayArabic = "${chosenAnimal.arabicName}: ${correctFoodPair.first}",
                        spokenPromptArabic = "${chosenAnimal.arabicName} جَائِعٌ قَلِيلًا! قَدِّمْ لَهُ: ${chosenAnimal.favoriteFoodArabic}!",
                        spokenHintArabic = "اخْتَرْ طَعَامَ ${chosenAnimal.arabicName}: ${correctFoodPair.first}",
                        illustrationKey = chosenAnimal.id
                    ),
                    promptTitleAr = "أَطْعِمْ ${chosenAnimal.arabicName}: ${correctFoodPair.first}",
                    promptAudioText = "أَعْطِ ${chosenAnimal.arabicName} طَعَامَهُ الْمُفَضَّلَ: ${correctFoodPair.first}",
                    options = options
                )
            }

            GameChallengeKind.RESCUE_BIRD_NEST_RTL -> {
                val animal = RescueAnimalSpecies.BIRD
                val candidates = ArabicWordUtils.trainContentBank.filter {
                    it.category == WordTrainCategory.SHORT_WORD || it.category == WordTrainCategory.LETTER_ORDER
                }
                val item = candidates.firstOrNull { it.linkedLetterChar == letter.char }
                    ?: candidates[index % candidates.size]
                val distractors = ArabicWordUtils.distractorTokensFor(item.segmentsRightToLeft, 1)
                val options = (item.segmentsRightToLeft.mapIndexed { segIdx, token ->
                    GameOption(
                        id = "nest_seg_${segIdx}_$token",
                        displayText = token,
                        isCorrect = true,
                        targetChar = ArabicWordUtils.firstBaseLetter(token)?.toString(),
                        animalId = animal.id
                    )
                } + distractors.mapIndexed { dIdx, token ->
                    GameOption(
                        id = "nest_dist_${dIdx}_$token",
                        displayText = token,
                        isCorrect = false,
                        targetChar = ArabicWordUtils.firstBaseLetter(token)?.toString(),
                        animalId = animal.id
                    )
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_rescue_$index",
                    gameType = GameType.ANIMAL_RESCUE,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = item.completeText,
                        skillType = SkillType.SYLLABLE_READING,
                        linkedLetterChar = item.linkedLetterChar,
                        displayArabic = item.completeText,
                        spokenPromptArabic = "رَتِّبْ أَغْصَانَ الْكَلِمَةِ مِنْ الْيَمِينِ لِلْيَسَارِ لِيَصِلَ الْعُصْفُورُ لِعُشِّهِ: ${item.completeText}",
                        spokenHintArabic = "ابْدَأْ بِالْحَرْفِ الْأَوَّلِ: ${item.segmentsRightToLeft.first()}",
                        illustrationKey = animal.id
                    ),
                    promptTitleAr = "أَرْجِعِ الْعُصْفُورَ لِعُشِّهِ: ${item.completeText}",
                    promptAudioText = "رَتِّبْ حُرُوفَ ${item.completeText} لِعُشِّ الْعُصْفُورِ",
                    options = options,
                    sequencePartsRightToLeft = item.segmentsRightToLeft,
                    requiredCorrectCount = item.segmentsRightToLeft.size
                )
            }

            else -> {
                val animal = RescueAnimalSpecies.TURTLE
                GameChallenge(
                    challengeId = "${sessionId}_rescue_$index",
                    gameType = GameType.ANIMAL_RESCUE,
                    kind = GameChallengeKind.RESCUE_TURTLE_PATH,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = letter.char,
                        skillType = SkillType.WRITING,
                        linkedLetterChar = letter.char,
                        displayArabic = "${letter.name} (${letter.char})",
                        spokenPromptArabic = "تَتَبَّعْ مَسَارَ حَرْفِ ${letter.name} لِتَمْشِيَ السُّلَحْفَاةُ بِسَعَادَةٍ إِلَى بَيْتِهَا!",
                        spokenHintArabic = "ابْدَأْ مِنَ النُّقْطَةِ الْخَضْرَاءِ وَاتَّبِعِ السَّهْمَ لِكِتَابَةِ ${letter.char}",
                        illustrationKey = animal.id
                    ),
                    promptTitleAr = "ارْسُمْ مَسَارَ السُّلَحْفَاةِ: ${letter.char}",
                    promptAudioText = "اكْتُبْ حَرْفَ ${letter.name} لِمُسَاعَدَةِ السُّلَحْفَاةِ",
                    options = listOf(
                        GameOption(
                            id = "trace_${letter.char}",
                            displayText = letter.char,
                            isCorrect = true,
                            targetChar = letter.char,
                            animalId = animal.id
                        )
                    )
                )
            }
        }
    }

    private fun buildMagicMemoryChallenge(
        index: Int,
        sessionId: String,
        letter: LetterItem,
        snapshot: AdaptiveLearnerSnapshot,
        lastSignature: String?,
        random: Random
    ): GameChallenge {
        val availableKinds = buildList {
            add(GameChallengeKind.MEMORY_IDENTICAL_LETTERS)
            add(GameChallengeKind.MEMORY_LETTER_PICTURE)
            add(GameChallengeKind.MEMORY_LETTER_AUDIO)
            if (snapshot.canUseSyllablesAndWords || index >= 2) {
                add(GameChallengeKind.MEMORY_WORD_PICTURE)
                add(GameChallengeKind.MEMORY_LETTER_FORMS)
            }
            if (snapshot.canUseHarakat && letter.harakat.isNotEmpty()) {
                add(GameChallengeKind.MEMORY_HARAKAT_SOUND)
            }
            if (LearningEngine.getSimilarLettersFor(letter.char).isNotEmpty()) {
                add(GameChallengeKind.MEMORY_SIMILAR_LETTERS)
            }
        }
        val kind = pickNonRepeatingKind(availableKinds, index, letter.char, lastSignature, snapshot)
        val pairCount = when (snapshot.difficulty) {
            GameDifficulty.BEGINNER -> 2 // 4 cards
            GameDifficulty.DEVELOPING -> if (index % 2 == 0) 3 else 4 // 6 or 8 cards
            GameDifficulty.ADVANCED -> 6 // 12 cards
        }
        val pool = snapshot.practicedLetters.ifEmpty { ArabicCurriculum.letters }
        val selectedLetters = (listOf(letter) + pool.filter { it.char != letter.char }.shuffled(random))
            .distinctBy { it.char }
            .let { existing ->
                if (existing.size >= pairCount) existing.take(pairCount)
                else (existing + ArabicCurriculum.letters.filter { a -> existing.none { it.char == a.char } })
                    .take(pairCount)
            }

        val cards = mutableListOf<GameOption>()
        when (kind) {
            GameChallengeKind.MEMORY_LETTER_PICTURE -> {
                selectedLetters.forEachIndexed { idx, item ->
                    val pk = "pair_${item.char}"
                    cards.add(GameOption("mem_a_${idx}_${item.char}", item.char, isCorrect = idx == 0, targetChar = item.char, pairKey = pk))
                    cards.add(GameOption("mem_b_${idx}_${item.char}", item.word, illustrationKey = item.word, isCorrect = idx == 0, targetChar = item.char, pairKey = pk))
                }
            }
            GameChallengeKind.MEMORY_LETTER_AUDIO -> {
                selectedLetters.forEachIndexed { idx, item ->
                    val pk = "pair_${item.char}"
                    cards.add(GameOption("mem_a_${idx}_${item.char}", item.char, isCorrect = idx == 0, targetChar = item.char, pairKey = pk))
                    // Audio-only card intentionally hides written letter on card face; only sound reveals it!
                    cards.add(
                        GameOption(
                            id = "mem_audio_${idx}_${item.char}",
                            displayText = "",
                            subText = "صَوْتُ حَرْفِ ${item.name}",
                            isCorrect = idx == 0,
                            targetChar = item.char,
                            pairKey = pk,
                            isAudioOnly = true
                        )
                    )
                }
            }
            GameChallengeKind.MEMORY_WORD_PICTURE -> {
                selectedLetters.forEachIndexed { idx, item ->
                    val pk = "pair_${item.word}"
                    cards.add(GameOption("mem_w_${idx}_${item.word}", item.word, isCorrect = idx == 0, targetChar = item.char, pairKey = pk))
                    cards.add(GameOption("mem_p_${idx}_${item.word}", "", illustrationKey = item.word, isCorrect = idx == 0, targetChar = item.char, pairKey = pk))
                }
            }
            GameChallengeKind.MEMORY_LETTER_FORMS -> {
                val formPairs = selectedLetters.map { item ->
                    val connectedForm = if (ArabicWordUtils.isLinearlyNonConnectingAfter(item.char.first())) {
                        "ـ${item.char}"
                    } else {
                        "${item.char}ـ"
                    }
                    item to connectedForm
                }
                formPairs.forEachIndexed { idx, (item, formDisplay) ->
                    val pk = "pair_form_${item.char}"
                    cards.add(GameOption("mem_iso_${idx}_${item.char}", item.char, subText = "مُنْفَصِلٌ", isCorrect = idx == 0, targetChar = item.char, pairKey = pk))
                    cards.add(GameOption("mem_con_${idx}_${item.char}", formDisplay, subText = "مُتَّصِلٌ", isCorrect = idx == 0, targetChar = item.char, pairKey = pk))
                }
            }
            GameChallengeKind.MEMORY_HARAKAT_SOUND -> {
                val harakaPool = selectedLetters.flatMap { it.harakat.take(2).map { h -> it to h } }
                    .distinctBy { it.second.phonetic }
                    .take(pairCount)
                harakaPool.forEachIndexed { idx, (item, haraka) ->
                    val pk = "pair_h_${haraka.phonetic}"
                    cards.add(GameOption("mem_ht_${idx}_${haraka.phonetic}", haraka.phonetic, subText = haraka.name, isCorrect = idx == 0, targetChar = item.char, pairKey = pk))
                    cards.add(GameOption("mem_ha_${idx}_${haraka.phonetic}", "", subText = "${haraka.phonetic} ... ${haraka.exampleWord}", isCorrect = idx == 0, targetChar = item.char, pairKey = pk, isAudioOnly = true))
                }
            }
            GameChallengeKind.MEMORY_SIMILAR_LETTERS -> {
                val similars = LearningEngine.getSimilarLettersFor(letter.char)
                val simItems = (listOf(letter) + similars.mapNotNull { ch -> ArabicCurriculum.letters.firstOrNull { it.char == ch } } + selectedLetters)
                    .distinctBy { it.char }
                    .take(pairCount)
                simItems.forEachIndexed { idx, item ->
                    val pk = "pair_sim_${item.char}"
                    cards.add(GameOption("mem_s1_${idx}_${item.char}", item.char, isCorrect = idx == 0, targetChar = item.char, pairKey = pk))
                    cards.add(GameOption("mem_s2_${idx}_${item.char}", item.char, isCorrect = idx == 0, targetChar = item.char, pairKey = pk))
                }
            }
            else -> {
                selectedLetters.forEachIndexed { idx, item ->
                    val pk = "pair_${item.char}"
                    cards.add(GameOption("mem_i1_${idx}_${item.char}", item.char, isCorrect = idx == 0, targetChar = item.char, pairKey = pk))
                    cards.add(GameOption("mem_i2_${idx}_${item.char}", item.char, isCorrect = idx == 0, targetChar = item.char, pairKey = pk))
                }
            }
        }

        val shuffledCards = cards.shuffled(random)

        // Independent language verification check so spatial misses never pollute linguistic mastery!
        val focusItem = selectedLetters.first()
        val verifyDistractors = (LearningEngine.getSimilarLettersFor(focusItem.char) +
            pool.filter { it.char != focusItem.char }.map { it.char }).distinct().take(2)
        val verificationOptions = (listOf(
            GameOption("verify_${focusItem.char}", focusItem.char, subText = focusItem.name, isCorrect = true, targetChar = focusItem.char)
        ) + verifyDistractors.mapIndexed { vIdx, ch ->
            GameOption("verify_${ch}_$vIdx", ch, isCorrect = false, targetChar = ch)
        }).shuffled(random)

        val treasure = MemoryTreasure.values()[index % MemoryTreasure.values().size]

        return GameChallenge(
            challengeId = "${sessionId}_memory_$index",
            gameType = GameType.MAGIC_MEMORY,
            kind = kind,
            difficulty = snapshot.difficulty,
            target = GameLearningTarget(
                targetId = focusItem.char,
                skillType = kind.skillType,
                linkedLetterChar = focusItem.char,
                displayArabic = "${focusItem.name} (${focusItem.char})",
                spokenPromptArabic = "طَابِقِ الْبِطَاقَاتِ السِّحْرِيَّةَ ثُمَّ اخْتَرْ حَرْفَ ${focusItem.name}!",
                spokenHintArabic = "ابْحَثْ عَنْ زَوْجِ كُلِّ بِطَاقَةٍ؛ الأَخْطَاءُ الْمَكَانِيَّةُ لَا تُنْقِصُ نُجُومَكَ!",
                illustrationKey = treasure.id
            ),
            promptTitleAr = "${kind.arabicLabel} • ${shuffledCards.size} بِطَاقَاتٍ",
            promptAudioText = "اقْلِبِ الْبِطَاقَاتِ وَطَابِقْ كُلَّ زَوْجٍ، ثُمَّ اخْتَرْ حَرْفَ ${focusItem.name}",
            options = shuffledCards,
            requiredCorrectCount = selectedLetters.size,
            verificationOptions = verificationOptions
        )
    }

    private fun buildLetterFishingChallenge(
        index: Int,
        sessionId: String,
        letter: LetterItem,
        snapshot: AdaptiveLearnerSnapshot,
        lastSignature: String?,
        random: Random
    ): GameChallenge {
        val availableKinds = buildList {
            if (snapshot.prioritizePhonetic) {
                add(GameChallengeKind.FISHING_HEAR_LETTER)
                add(GameChallengeKind.FISHING_PICTURE_START_LETTER)
            } else {
                add(GameChallengeKind.FISHING_HEAR_LETTER)
                add(GameChallengeKind.FISHING_MATCH_LETTER)
            }
            if (LearningEngine.getSimilarLettersFor(letter.char).isNotEmpty()) {
                add(GameChallengeKind.FISHING_SIMILAR_DISCRIMINATION)
            }
            if (snapshot.canUseHarakat && letter.harakat.isNotEmpty()) {
                add(GameChallengeKind.FISHING_HARAKAT)
            }
            if (snapshot.canUseSyllablesAndWords) {
                add(GameChallengeKind.FISHING_PICTURE_START_LETTER)
                add(GameChallengeKind.FISHING_LISTEN_WORD)
            }
            if (snapshot.difficulty == GameDifficulty.ADVANCED || (snapshot.canUseSyllablesAndWords && index >= 4)) {
                add(GameChallengeKind.FISHING_SPELL_WORD_RTL)
            }
        }
        val kind = pickNonRepeatingKind(availableKinds, index, letter.char, lastSignature, snapshot)
        val fishPool = snapshot.practicedLetters.ifEmpty { ArabicCurriculum.letters }
        val fishSpecies = FishingFishSpecies.values()
        val totalFishInPond = when (snapshot.difficulty) {
            GameDifficulty.BEGINNER -> 4
            GameDifficulty.DEVELOPING -> 5
            GameDifficulty.ADVANCED -> 6
        }

        return when (kind) {
            GameChallengeKind.FISHING_SIMILAR_DISCRIMINATION -> {
                val similars = LearningEngine.getSimilarLettersFor(letter.char)
                val wrongs = (similars + fishPool.filter { it.char != letter.char }.map { it.char })
                    .distinct()
                    .take(totalFishInPond - 1)
                val options = (listOf(
                    GameOption(
                        id = "fish_${letter.char}",
                        displayText = letter.char,
                        isCorrect = true,
                        targetChar = letter.char,
                        animalId = fishSpecies[index % fishSpecies.size].id
                    )
                ) + wrongs.mapIndexed { i, ch ->
                    GameOption(
                        id = "fish_${ch}_$i",
                        displayText = ch,
                        isCorrect = false,
                        targetChar = ch,
                        animalId = fishSpecies[(index + i + 1) % fishSpecies.size].id
                    )
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_fish_$index",
                    gameType = GameType.LETTER_FISHING,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = letter.char,
                        skillType = SkillType.SIMILAR_LETTERS_DISCRIMINATION,
                        linkedLetterChar = letter.char,
                        displayArabic = letter.name,
                        spokenPromptArabic = "اصْطَدِ السَّمَكَةَ الَّتِي تَحْمِلُ حَرْفَ ${letter.name} وَمَيِّزْهَا عَنْ أَشْبَاهِهَا!",
                        spokenHintArabic = "انْتَبِهْ لِعَدَدِ النِّقَاطِ عَلَى السَّمَكَةِ الصَّحِيحَةِ!",
                        illustrationKey = letter.char
                    ),
                    promptTitleAr = "صَيْدُ الْمُتَشَابِهَاتِ: ${letter.name}",
                    promptAudioText = "اصْطَدْ سَمَكَةَ حَرْفِ ${letter.name}",
                    options = options
                )
            }

            GameChallengeKind.FISHING_PICTURE_START_LETTER -> {
                val wrongs = fishPool.filter { it.char != letter.char }.shuffled(random).take(totalFishInPond - 1)
                val options = (listOf(
                    GameOption(
                        id = "fish_${letter.char}",
                        displayText = letter.char,
                        isCorrect = true,
                        targetChar = letter.char,
                        animalId = fishSpecies[index % fishSpecies.size].id
                    )
                ) + wrongs.mapIndexed { i, item ->
                    GameOption(
                        id = "fish_${item.char}_$i",
                        displayText = item.char,
                        isCorrect = false,
                        targetChar = item.char,
                        animalId = fishSpecies[(index + i + 1) % fishSpecies.size].id
                    )
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_fish_$index",
                    gameType = GameType.LETTER_FISHING,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = letter.char,
                        skillType = SkillType.PHONETIC_RECOGNITION,
                        linkedLetterChar = letter.char,
                        displayArabic = letter.word,
                        spokenPromptArabic = "بِأَيِّ حَرْفٍ تَبْدَأُ كَلِمَةُ ${letter.word}؟ اصْطَدْ سَمَكَةَ حَرْفِهَا!",
                        spokenHintArabic = "كَلِمَةُ ${letter.word} تَبْدَأُ بِحَرْفِ ${letter.name}",
                        illustrationKey = letter.word
                    ),
                    promptTitleAr = "اصْطَدْ أَوَّلَ حَرْفٍ لِـ: ${letter.word}",
                    promptAudioText = "اصْطَدْ حَرْفَ بِدَايَةِ كَلِمَةِ ${letter.word}",
                    options = options
                )
            }

            GameChallengeKind.FISHING_HARAKAT -> {
                val harakaList = letter.harakat.take(3)
                val targetHaraka = harakaList[index % harakaList.size]
                val wrongs = harakaList.filter { it.phonetic != targetHaraka.phonetic }
                val options = (listOf(
                    GameOption(
                        id = "fish_${targetHaraka.phonetic}",
                        displayText = targetHaraka.phonetic,
                        isCorrect = true,
                        targetChar = letter.char,
                        animalId = fishSpecies[index % fishSpecies.size].id
                    )
                ) + wrongs.mapIndexed { i, h ->
                    GameOption(
                        id = "fish_${h.phonetic}_$i",
                        displayText = h.phonetic,
                        isCorrect = false,
                        targetChar = letter.char,
                        animalId = fishSpecies[(index + i + 1) % fishSpecies.size].id
                    )
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_fish_$index",
                    gameType = GameType.LETTER_FISHING,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = targetHaraka.phonetic,
                        skillType = SkillType.HARAKAT,
                        linkedLetterChar = letter.char,
                        displayArabic = "${targetHaraka.phonetic} (${targetHaraka.name})",
                        spokenPromptArabic = "اصْطَدِ السَّمَكَةَ الَّتِي تَحْمِلُ ${targetHaraka.phonetic} بِحَرَكَةِ ${targetHaraka.name}!",
                        spokenHintArabic = "اسْتَمِعْ: ${targetHaraka.example}",
                        illustrationKey = letter.char
                    ),
                    promptTitleAr = "سَمَكَةُ الْحَرَكَةِ: ${targetHaraka.name}",
                    promptAudioText = "اصْطَدْ سَمَكَةَ ${targetHaraka.phonetic}",
                    options = options
                )
            }

            GameChallengeKind.FISHING_LISTEN_WORD -> {
                val wrongs = fishPool.filter { it.char != letter.char }.shuffled(random).take(totalFishInPond - 1)
                val options = (listOf(
                    GameOption(
                        id = "fish_${letter.word}",
                        displayText = letter.word,
                        illustrationKey = letter.word,
                        isCorrect = true,
                        targetChar = letter.char,
                        animalId = fishSpecies[index % fishSpecies.size].id
                    )
                ) + wrongs.mapIndexed { i, item ->
                    GameOption(
                        id = "fish_${item.word}_$i",
                        displayText = item.word,
                        illustrationKey = item.word,
                        isCorrect = false,
                        targetChar = item.char,
                        animalId = fishSpecies[(index + i + 1) % fishSpecies.size].id
                    )
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_fish_$index",
                    gameType = GameType.LETTER_FISHING,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = letter.word,
                        skillType = SkillType.WORD_KNOWLEDGE,
                        linkedLetterChar = letter.char,
                        displayArabic = letter.word,
                        spokenPromptArabic = "اسْمَعْ وَاصْطَدْ سَمَكَةَ كَلِمَةِ: ${letter.word}!",
                        spokenHintArabic = "كَلِمَةُ ${letter.word} تَبْدَأُ بِحَرْفِ ${letter.name}",
                        illustrationKey = letter.word
                    ),
                    promptTitleAr = "اصْطَدِ الْكَلِمَةَ: ${letter.word}",
                    promptAudioText = "اصْطَدْ كَلِمَةَ ${letter.word}",
                    options = options
                )
            }

            GameChallengeKind.FISHING_SPELL_WORD_RTL -> {
                val baseWords = ArabicWordUtils.trainContentBank.filter {
                    it.category == WordTrainCategory.SHORT_WORD || it.category == WordTrainCategory.LETTER_ORDER
                }
                val readingWords = if (snapshot.canUseSyllablesAndWords) {
                    ArabicSyllableCatalog.allLessons
                        .filter { it.level <= 2 && it.syllablesRightToLeft.size in 2..3 }
                        .map { lesson ->
                            WordTrainContentItem(
                                id = lesson.id,
                                completeText = lesson.word,
                                englishMeaning = lesson.word,
                                segmentsRightToLeft = lesson.syllablesRightToLeft,
                                linkedLetterChar = lesson.targetLetterChar,
                                illustrationKey = lesson.visualAssetKey ?: lesson.targetLetterChar,
                                category = WordTrainCategory.SYLLABLE_BUILD
                            )
                        }
                } else emptyList()
                val words = (baseWords + readingWords).distinctBy { it.completeText }
                val item = words.firstOrNull { it.linkedLetterChar == letter.char } ?: words[index % words.size]
                val distractors = ArabicWordUtils.distractorTokensFor(item.segmentsRightToLeft, 2)
                val options = (item.segmentsRightToLeft.mapIndexed { segIdx, token ->
                    GameOption(
                        id = "fish_seq_${segIdx}_$token",
                        displayText = token,
                        isCorrect = true,
                        targetChar = ArabicWordUtils.firstBaseLetter(token)?.toString(),
                        animalId = fishSpecies[segIdx % fishSpecies.size].id
                    )
                } + distractors.mapIndexed { dIdx, token ->
                    GameOption(
                        id = "fish_dist_${dIdx}_$token",
                        displayText = token,
                        isCorrect = false,
                        targetChar = ArabicWordUtils.firstBaseLetter(token)?.toString(),
                        animalId = fishSpecies[(dIdx + 2) % fishSpecies.size].id
                    )
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_fish_$index",
                    gameType = GameType.LETTER_FISHING,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = item.completeText,
                        skillType = SkillType.SYLLABLE_READING,
                        linkedLetterChar = item.linkedLetterChar,
                        displayArabic = item.completeText,
                        spokenPromptArabic = "اصْطَدِ الْأَسْمَاكَ بِالتَّرْتِيبِ مِنَ الْيَمِينِ لِلْيَسَارِ لِتَكْوِينَ: ${item.completeText}",
                        spokenHintArabic = "ابْدَأْ بِاصْطِيَادِ الْحَرْفِ الْأَوَّلِ: ${item.segmentsRightToLeft.first()}",
                        illustrationKey = item.illustrationKey
                    ),
                    promptTitleAr = "اصْطَدْ حُرُوفَ: ${item.completeText}",
                    promptAudioText = "اصْطَدْ حُرُوفَ كَلِمَةِ ${item.completeText} بِالتَّرْتِيبِ",
                    options = options,
                    sequencePartsRightToLeft = item.segmentsRightToLeft,
                    requiredCorrectCount = item.segmentsRightToLeft.size
                )
            }

            else -> {
                val isVisualMatch = kind == GameChallengeKind.FISHING_MATCH_LETTER
                val wrongs = fishPool.filter { it.char != letter.char }.shuffled(random).take(totalFishInPond - 1)
                val options = (listOf(
                    GameOption(
                        id = "fish_${letter.char}",
                        displayText = letter.char,
                        isCorrect = true,
                        targetChar = letter.char,
                        animalId = fishSpecies[index % fishSpecies.size].id
                    )
                ) + wrongs.mapIndexed { i, item ->
                    GameOption(
                        id = "fish_${item.char}_$i",
                        displayText = item.char,
                        isCorrect = false,
                        targetChar = item.char,
                        animalId = fishSpecies[(index + i + 1) % fishSpecies.size].id
                    )
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_fish_$index",
                    gameType = GameType.LETTER_FISHING,
                    kind = if (isVisualMatch) GameChallengeKind.FISHING_MATCH_LETTER else GameChallengeKind.FISHING_HEAR_LETTER,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = letter.char,
                        skillType = if (isVisualMatch) SkillType.VISUAL_RECOGNITION else SkillType.PHONETIC_RECOGNITION,
                        linkedLetterChar = letter.char,
                        displayArabic = if (isVisualMatch) "${letter.name} (${letter.char})" else letter.name,
                        spokenPromptArabic = "اسْمَعْ وَاصْطَدِ السَّمَكَةَ الَّتِي تَحْمِلُ حَرْفَ ${letter.name}!",
                        spokenHintArabic = "حَرْفُ ${letter.name} مِثْلُ ${letter.word}",
                        illustrationKey = letter.char
                    ),
                    promptTitleAr = if (isVisualMatch) "اصْطَدِ الْمُطَابِقَ: ${letter.char}" else "اسْمَعْ وَاصْطَدْ: ${letter.name}",
                    promptAudioText = "اصْطَدْ سَمَكَةَ حَرْفِ ${letter.name}",
                    options = options
                )
            }
        }
    }

    // -----------------------------------------------------------------------
    // PHASE 07C: CITY BUILDER, ICE CREAM SHOP & ROBOT LABORATORY
    // -----------------------------------------------------------------------

    private fun buildCityBuilderChallenge(
        index: Int,
        sessionId: String,
        letter: LetterItem,
        snapshot: AdaptiveLearnerSnapshot,
        lastSignature: String?,
        random: Random
    ): GameChallenge {
        val availableKinds = buildList {
            add(GameChallengeKind.CITY_MATCH_BUILDING_WORD)
            add(GameChallengeKind.CITY_LISTEN_PLACE_LOCATION)
            if (LearningEngine.getSimilarLettersFor(letter.char).isNotEmpty()) {
                add(GameChallengeKind.CITY_COMPLETE_BRIDGE_LETTER)
            }
            add(GameChallengeKind.CITY_WRITE_SCHOOL_DOOR)
            if (snapshot.canUseSyllablesAndWords || index >= 2) {
                add(GameChallengeKind.CITY_SPELL_ITEM_RTL)
            }
        }
        val kind = pickNonRepeatingKind(availableKinds, index, letter.char, lastSignature, snapshot)
        val pool = snapshot.practicedLetters.ifEmpty { ArabicCurriculum.letters }

        val buildingWords = listOf(
            Triple("بَيْتٌ", "house", "ب"),
            Triple("شَجَرَةٌ", "tree", "ش"),
            Triple("مَدْرَسَةٌ", "school", "م"),
            Triple("مَكْتَبَةٌ", "library", "م"),
            Triple("سُوقٌ", "shop", "س"),
            Triple("قِطَارٌ", "station", "ق")
        )

        return when (kind) {
            GameChallengeKind.CITY_WRITE_SCHOOL_DOOR -> {
                GameChallenge(
                    challengeId = "${sessionId}_city_$index",
                    gameType = GameType.CITY_BUILDER,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = letter.char,
                        skillType = SkillType.WRITING,
                        linkedLetterChar = letter.char,
                        displayArabic = "${letter.name} (${letter.char})",
                        spokenPromptArabic = "اكْتُبْ حَرْفَ ${letter.name} عَلَى بَوَّابَةِ مَدْرَسَةِ الْمَدِينَةِ!",
                        spokenHintArabic = "ابْدَأْ مِنَ النُّقْطَةِ الْخَضْرَاءِ لِكِتَابَةِ ${letter.char}",
                        illustrationKey = "school"
                    ),
                    promptTitleAr = "اكْتُبْ عَلَى بَابِ الْمَدْرَسَةِ: ${letter.char}",
                    promptAudioText = "اكْتُبْ حَرْفَ ${letter.name} عَلَى بَابِ الْمَدْرَسَةِ",
                    options = listOf(
                        GameOption(
                            id = "city_door_${letter.char}",
                            displayText = letter.char,
                            illustrationKey = "school",
                            isCorrect = true,
                            targetChar = letter.char
                        )
                    )
                )
            }

            GameChallengeKind.CITY_COMPLETE_BRIDGE_LETTER -> {
                val similars = LearningEngine.getSimilarLettersFor(letter.char)
                val wrongs = (similars + pool.filter { it.char != letter.char }.map { it.char })
                    .distinct()
                    .take(2)
                val options = (listOf(
                    GameOption(
                        id = "bridge_${letter.char}",
                        displayText = letter.char,
                        isCorrect = true,
                        targetChar = letter.char,
                        illustrationKey = "road"
                    )
                ) + wrongs.mapIndexed { i, ch ->
                    GameOption(
                        id = "bridge_${ch}_$i",
                        displayText = ch,
                        isCorrect = false,
                        targetChar = ch,
                        illustrationKey = "road"
                    )
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_city_$index",
                    gameType = GameType.CITY_BUILDER,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = letter.char,
                        skillType = SkillType.SIMILAR_LETTERS_DISCRIMINATION,
                        linkedLetterChar = letter.char,
                        displayArabic = letter.name,
                        spokenPromptArabic = "أَكْمِلْ جِسْرَ الْمَدِينَةِ بِحَرْفِ ${letter.name} الصَّحِيحِ!",
                        spokenHintArabic = "تَأَكَّدْ مِنْ مَوْضِعِ النِّقَاطِ فِي حَرْفِ ${letter.name}",
                        illustrationKey = "road"
                    ),
                    promptTitleAr = "أَكْمِلْ حَرْفَ الْجِسْرِ: ${letter.name}",
                    promptAudioText = "اخْتَرْ حَرْفَ ${letter.name} لِإِكْمَالِ جِسْرِ الْمَدِينَةِ",
                    options = options
                )
            }

            GameChallengeKind.CITY_SPELL_ITEM_RTL -> {
                val words = ArabicWordUtils.trainContentBank.filter {
                    it.category == WordTrainCategory.SHORT_WORD || it.category == WordTrainCategory.LETTER_ORDER
                }
                val item = words.firstOrNull { it.linkedLetterChar == letter.char } ?: words[index % words.size]
                val distractors = ArabicWordUtils.distractorTokensFor(item.segmentsRightToLeft, 1)
                val options = (item.segmentsRightToLeft.mapIndexed { sIdx, token ->
                    GameOption(
                        id = "city_seq_${sIdx}_$token",
                        displayText = token,
                        isCorrect = true,
                        targetChar = ArabicWordUtils.firstBaseLetter(token)?.toString()
                    )
                } + distractors.mapIndexed { dIdx, token ->
                    GameOption(
                        id = "city_dist_${dIdx}_$token",
                        displayText = token,
                        isCorrect = false,
                        targetChar = ArabicWordUtils.firstBaseLetter(token)?.toString()
                    )
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_city_$index",
                    gameType = GameType.CITY_BUILDER,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = item.completeText,
                        skillType = SkillType.SYLLABLE_READING,
                        linkedLetterChar = item.linkedLetterChar,
                        displayArabic = item.completeText,
                        spokenPromptArabic = "رَكِّبْ لَافِتَةَ الْمَدِينَةِ مِنَ الْيَمِينِ لِلْيَسَارِ: ${item.completeText}",
                        spokenHintArabic = "ابْدَأْ بِالْحَرْفِ الْأَوَّلِ: ${item.segmentsRightToLeft.first()}",
                        illustrationKey = item.illustrationKey
                    ),
                    promptTitleAr = "رَكِّبْ لَافِتَةَ الْمَدِينَةِ: ${item.completeText}",
                    promptAudioText = "رَكِّبْ حُرُوفَ ${item.completeText} عَلَى لَافِتَةِ الْمَدِينَةِ",
                    options = options,
                    sequencePartsRightToLeft = item.segmentsRightToLeft,
                    requiredCorrectCount = item.segmentsRightToLeft.size
                )
            }

            GameChallengeKind.CITY_LISTEN_PLACE_LOCATION -> {
                val chosen = buildingWords[index % buildingWords.size]
                val wrongs = buildingWords.filter { it.first != chosen.first }.shuffled(random).take(2)
                val options = (listOf(
                    GameOption(
                        id = "city_loc_${chosen.second}",
                        displayText = chosen.first,
                        illustrationKey = chosen.second,
                        isCorrect = true,
                        targetChar = chosen.third,
                        categoryId = chosen.second
                    )
                ) + wrongs.mapIndexed { i, w ->
                    GameOption(
                        id = "city_loc_${w.second}_$i",
                        displayText = w.first,
                        illustrationKey = w.second,
                        isCorrect = false,
                        targetChar = w.third,
                        categoryId = w.second
                    )
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_city_$index",
                    gameType = GameType.CITY_BUILDER,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = chosen.first,
                        skillType = SkillType.PHONETIC_RECOGNITION,
                        linkedLetterChar = chosen.third,
                        displayArabic = chosen.first,
                        spokenPromptArabic = "اسْمَعْ وَضَعْ فِي مَدِينَتِكَ: ${chosen.first}!",
                        spokenHintArabic = "ابْحَثْ عَنْ صُورَةِ ${chosen.first} الَّتِي تَبْدَأُ بِـ ${chosen.third}",
                        illustrationKey = chosen.second
                    ),
                    promptTitleAr = "اسْمَعْ وَأَضِفْ إِلَى الْمَدِينَةِ: ${chosen.first}",
                    promptAudioText = "اسْمَعْ وَأَضِفْ ${chosen.first} إِلَى الْمَدِينَةِ",
                    options = options
                )
            }

            else -> {
                val chosen = buildingWords[index % buildingWords.size]
                val wrongs = buildingWords.filter { it.first != chosen.first }.shuffled(random).take(2)
                val options = (listOf(
                    GameOption(
                        id = "city_bld_${chosen.second}",
                        displayText = chosen.first,
                        illustrationKey = chosen.second,
                        isCorrect = true,
                        targetChar = chosen.third,
                        categoryId = chosen.second
                    )
                ) + wrongs.mapIndexed { i, w ->
                    GameOption(
                        id = "city_bld_${w.second}_$i",
                        displayText = w.first,
                        illustrationKey = w.second,
                        isCorrect = false,
                        targetChar = w.third,
                        categoryId = w.second
                    )
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_city_$index",
                    gameType = GameType.CITY_BUILDER,
                    kind = GameChallengeKind.CITY_MATCH_BUILDING_WORD,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = chosen.first,
                        skillType = SkillType.WORD_KNOWLEDGE,
                        linkedLetterChar = chosen.third,
                        displayArabic = chosen.first,
                        spokenPromptArabic = "اقْرَأِ اللَّافِتَةَ وَاخْتَرِ الْمَبْنَى الصَّحِيحَ: ${chosen.first}!",
                        spokenHintArabic = "تَبْدَأُ كَلِمَةُ ${chosen.first} بِحَرْفِ ${chosen.third}",
                        illustrationKey = chosen.second
                    ),
                    promptTitleAr = "طَابِقِ الْمَبْنَى مَعَ الْكَلِمَةِ: ${chosen.first}",
                    promptAudioText = "اخْتَرِ الْمَبْنَى الْمُطَابِقَ لِكَلِمَةِ ${chosen.first}",
                    options = options
                )
            }
        }
    }

    private fun buildIceCreamShopChallenge(
        index: Int,
        sessionId: String,
        letter: LetterItem,
        snapshot: AdaptiveLearnerSnapshot,
        lastSignature: String?,
        random: Random
    ): GameChallenge {
        val availableKinds = buildList {
            add(GameChallengeKind.ICE_CREAM_COLOR)
            add(GameChallengeKind.ICE_CREAM_FLAVOR)
            add(GameChallengeKind.ICE_CREAM_QUANTITY)
            add(GameChallengeKind.ICE_CREAM_LISTEN_WORD)
            add(GameChallengeKind.ICE_CREAM_FIRST_LETTER)
            if (snapshot.difficulty != GameDifficulty.BEGINNER || index >= 2) {
                add(GameChallengeKind.ICE_CREAM_COMPOUND)
                add(GameChallengeKind.ICE_CREAM_ORDER_STEPS)
            }
            if (snapshot.difficulty == GameDifficulty.ADVANCED || (snapshot.canUseSyllablesAndWords && index >= 4)) {
                add(GameChallengeKind.ICE_CREAM_READ_ORDER)
            }
        }
        val kind = pickNonRepeatingKind(availableKinds, index, letter.char, lastSignature, snapshot)
        val flavors = IceCreamFlavor.values().toList()
        val targetFlavor = flavors[index % flavors.size]
        val toppings = IceCreamTopping.values().toList()
        val targetTopping = toppings[index % toppings.size]
        val scoopCount = when (snapshot.difficulty) {
            GameDifficulty.BEGINNER -> 1
            GameDifficulty.DEVELOPING -> if (index % 2 == 0) 1 else 2
            GameDifficulty.ADVANCED -> if (index % 2 == 0) 2 else 3
        }
        val expectCup = index % 2 == 1
        val containerArabic = if (expectCup) "كُوبًا" else "بَسْكُوتًا"
        val scoopPhrase = when (scoopCount) {
            1 -> "كُرَةً وَاحِدَةً (١)"
            2 -> "كُرَتَيْنِ (٢)"
            else -> "ثَلَاثَ كُرَاتٍ (٣)"
        }
        val customerName = when (index % 4) {
            0 -> "الْأَرْنَبُ السَّعِيدُ"
            1 -> "زَيْدٌ"
            2 -> "الْقِطَّةُ اللَّطِيفَةُ"
            else -> "سَارَةُ"
        }
        val customerId = when (index % 4) {
            0 -> "bunny"
            1 -> "zaid"
            2 -> "cat"
            else -> "sara"
        }

        val recipeMeta = listOf(
            GameOption(
                id = "recipe_container",
                displayText = if (expectCup) "كُوبٌ" else "بَسْكُوتٌ",
                categoryId = if (expectCup) "cup" else "cone",
                isCorrect = true
            ),
            GameOption(
                id = "recipe_flavor",
                displayText = targetFlavor.arabicName,
                categoryId = targetFlavor.id,
                targetChar = targetFlavor.firstLetterChar,
                requiredCount = scoopCount,
                isCorrect = true
            ),
            GameOption(
                id = "recipe_topping",
                displayText = targetTopping.arabicName,
                categoryId = targetTopping.id,
                illustrationKey = targetTopping.illustrationKey,
                isCorrect = true
            )
        )

        return when (kind) {
            GameChallengeKind.ICE_CREAM_FIRST_LETTER -> {
                val pool = snapshot.practicedLetters.ifEmpty { ArabicCurriculum.letters }
                val wrongs = pool.filter { it.char != targetFlavor.firstLetterChar }.shuffled(random).take(2)
                val letterOptions = (listOf(
                    GameOption(
                        id = "ice_letter_${targetFlavor.firstLetterChar}",
                        displayText = targetFlavor.firstLetterChar,
                        isCorrect = true,
                        targetChar = targetFlavor.firstLetterChar,
                        categoryId = targetFlavor.id
                    )
                ) + wrongs.mapIndexed { i, item ->
                    GameOption(
                        id = "ice_letter_${item.char}_$i",
                        displayText = item.char,
                        isCorrect = false,
                        targetChar = item.char,
                        categoryId = targetFlavor.id
                    )
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_ice_$index",
                    gameType = GameType.ICE_CREAM_SHOP,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = targetFlavor.firstLetterChar,
                        skillType = SkillType.PHONETIC_RECOGNITION,
                        linkedLetterChar = targetFlavor.firstLetterChar,
                        displayArabic = targetFlavor.arabicName,
                        spokenPromptArabic = "$customerName يَسْأَلُ: بِأَيِّ حَرْفٍ تَبْدَأُ نَكْهَةُ ${targetFlavor.arabicName}؟",
                        spokenHintArabic = "انْطِقِ اسْمَ النَّكْهَةِ: ${targetFlavor.arabicName} — تَبْدَأُ بِحَرْفِ ${targetFlavor.firstLetterChar}",
                        illustrationKey = targetFlavor.id
                    ),
                    promptTitleAr = "اخْتَرْ أَوَّلَ حَرْفٍ لِنَكْهَةِ: ${targetFlavor.arabicName}",
                    promptAudioText = "بِأَيِّ حَرْفٍ تَبْدَأُ نَكْهَةُ ${targetFlavor.arabicName}؟",
                    options = letterOptions,
                    requiredCorrectCount = 1,
                    verificationOptions = recipeMeta
                )
            }

            GameChallengeKind.ICE_CREAM_ORDER_STEPS -> {
                val steps = listOf(
                    if (expectCup) "كُوبٌ" else "بَسْكُوتٌ",
                    targetFlavor.arabicName,
                    targetTopping.arabicName
                )
                val wrongStep = GameOption(
                    id = "step_wrong_${index}",
                    displayText = "خُبْزٌ",
                    isCorrect = false
                )
                val stepOptions = (steps.mapIndexed { sIdx, stepLabel ->
                    GameOption(
                        id = "step_${sIdx}_$stepLabel",
                        displayText = stepLabel,
                        isCorrect = true,
                        categoryId = stepLabel
                    )
                } + wrongStep).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_ice_$index",
                    gameType = GameType.ICE_CREAM_SHOP,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = targetFlavor.arabicName,
                        skillType = SkillType.SYLLABLE_READING,
                        linkedLetterChar = targetFlavor.firstLetterChar,
                        displayArabic = "${steps[0]} ← ${steps[1]} ← ${steps[2]}",
                        spokenPromptArabic = "رَتِّبْ خُطُوَاتِ تَحْضِيرِ طَلَبِ $customerName: أَوَّلًا ${steps[0]}، ثُمَّ ${steps[1]}، ثُمَّ ${steps[2]}!",
                        spokenHintArabic = "ابْدَأْ دَائِمًا بِالْإِنَاءِ: ${steps[0]}",
                        illustrationKey = customerId
                    ),
                    promptTitleAr = "رَتِّبْ خُطُوَاتِ الْآيْس كْرِيمِ",
                    promptAudioText = "رَتِّبِ الْإِضَافَاتِ: ${steps[0]} ثُمَّ ${steps[1]} ثُمَّ ${steps[2]}",
                    options = stepOptions,
                    sequencePartsRightToLeft = steps,
                    requiredCorrectCount = steps.size,
                    verificationOptions = recipeMeta
                )
            }

            else -> {
                val wrongs = flavors.filter { it.id != targetFlavor.id }.shuffled(random).take(2)
                val flavorOptions = (listOf(
                    GameOption(
                        id = "flavor_${targetFlavor.id}",
                        displayText = targetFlavor.arabicName,
                        subText = targetFlavor.colorArabic,
                        categoryId = targetFlavor.id,
                        isCorrect = true,
                        targetChar = targetFlavor.firstLetterChar,
                        requiredCount = scoopCount,
                        animalId = customerId
                    )
                ) + wrongs.mapIndexed { i, f ->
                    GameOption(
                        id = "flavor_${f.id}_$i",
                        displayText = f.arabicName,
                        subText = f.colorArabic,
                        categoryId = f.id,
                        isCorrect = false,
                        targetChar = f.firstLetterChar,
                        requiredCount = scoopCount,
                        animalId = customerId
                    )
                }).shuffled(random)

                val promptText = when (kind) {
                    GameChallengeKind.ICE_CREAM_COLOR ->
                        "$customerName يُرِيدُ $containerArabic بِنَكْهَةٍ لَوْنُهَا ${targetFlavor.colorArabic} (${targetFlavor.arabicName})!"
                    GameChallengeKind.ICE_CREAM_QUANTITY ->
                        "$customerName يُرِيدُ $scoopPhrase مِنْ نَكْهَةِ ${targetFlavor.arabicName}!"
                    GameChallengeKind.ICE_CREAM_COMPOUND ->
                        "$customerName يَطْلُبُ: $containerArabic بِـ $scoopPhrase مِنْ ${targetFlavor.arabicName} وَإِضَافَةِ ${targetTopping.arabicName}!"
                    GameChallengeKind.ICE_CREAM_READ_ORDER ->
                        "اقْرَأِ الطَّلَبَ: أُرِيدُ $containerArabic بِـ $scoopPhrase ${targetFlavor.arabicName} مَعَ ${targetTopping.arabicName}."
                    GameChallengeKind.ICE_CREAM_LISTEN_WORD ->
                        "اسْمَعْ طَلَبَ $customerName: أُرِيدُ نَكْهَةَ ${targetFlavor.arabicName} مَعَ ${targetTopping.arabicName}!"
                    else ->
                        "$customerName يَطْلُبُ آيْس كْرِيمَ ${targetFlavor.arabicName}!"
                }

                GameChallenge(
                    challengeId = "${sessionId}_ice_$index",
                    gameType = GameType.ICE_CREAM_SHOP,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = targetFlavor.arabicName,
                        skillType = kind.skillType,
                        linkedLetterChar = targetFlavor.firstLetterChar,
                        displayArabic = "${targetFlavor.arabicName} × $scoopCount",
                        spokenPromptArabic = promptText,
                        spokenHintArabic = "اخْتَرِ الْإِنَاءَ (${if (expectCup) "كُوبٌ" else "بَسْكُوتٌ"}) وَ$scoopPhrase مِنْ ${targetFlavor.arabicName}",
                        illustrationKey = customerId
                    ),
                    promptTitleAr = when (kind) {
                        GameChallengeKind.ICE_CREAM_READ_ORDER -> "اقْرَأْ طَلَبَ $customerName:"
                        GameChallengeKind.ICE_CREAM_QUANTITY -> "حَضِّرْ $scoopPhrase ${targetFlavor.arabicName}"
                        else -> "طَلَبُ $customerName: ${targetFlavor.arabicName}"
                    },
                    promptAudioText = promptText,
                    options = flavorOptions,
                    requiredCorrectCount = scoopCount,
                    verificationOptions = recipeMeta
                )
            }
        }
    }

    private fun buildRobotLabChallenge(
        index: Int,
        sessionId: String,
        letter: LetterItem,
        snapshot: AdaptiveLearnerSnapshot,
        lastSignature: String?,
        random: Random
    ): GameChallenge {
        val availableKinds = buildList {
            add(GameChallengeKind.ROBOT_BATTERY_AUDIO)
            add(GameChallengeKind.ROBOT_WIRE_MATCH)
            add(GameChallengeKind.ROBOT_PEN_WRITE)
            add(GameChallengeKind.ROBOT_TEACH_WORD)
            if (LearningEngine.getSimilarLettersFor(letter.char).isNotEmpty()) {
                add(GameChallengeKind.ROBOT_SIMILAR_FIX)
            }
            if (snapshot.canUseHarakat && letter.harakat.isNotEmpty()) {
                add(GameChallengeKind.ROBOT_SOUND_ENGINE)
            }
            if (snapshot.canUseSyllablesAndWords || index >= 2) {
                add(GameChallengeKind.ROBOT_SCREEN_SPELL_RTL)
            }
        }
        val kind = pickNonRepeatingKind(availableKinds, index, letter.char, lastSignature, snapshot)
        val pool = snapshot.practicedLetters.ifEmpty { ArabicCurriculum.letters }

        return when (kind) {
            GameChallengeKind.ROBOT_PEN_WRITE -> {
                GameChallenge(
                    challengeId = "${sessionId}_robot_$index",
                    gameType = GameType.ROBOT_LABORATORY,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = letter.char,
                        skillType = SkillType.WRITING,
                        linkedLetterChar = letter.char,
                        displayArabic = "${letter.name} (${letter.char})",
                        spokenPromptArabic = "اكْتُبْ حَرْفَ ${letter.name} بِالْقَلَمِ الْإِلِكْتْرُونِيِّ عَلَى شَاشَةِ الرُّوبُوتِ!",
                        spokenHintArabic = "ابْدَأْ مِنَ النُّقْطَةِ الْخَضْرَاءِ لِرَسْمِ الدَّائِرَةِ الْإِلِكْتْرُونِيَّةِ!",
                        illustrationKey = letter.char
                    ),
                    promptTitleAr = "الْقَلَمُ الْإِلِكْتْرُونِيُّ: ${letter.char}",
                    promptAudioText = "اكْتُبْ حَرْفَ ${letter.name} عَلَى شَاشَةِ الرُّوبُوتِ",
                    options = listOf(
                        GameOption(
                            id = "robot_pen_${letter.char}",
                            displayText = letter.char,
                            isCorrect = true,
                            targetChar = letter.char
                        )
                    )
                )
            }

            GameChallengeKind.ROBOT_WIRE_MATCH -> {
                val connectedForm = if (ArabicWordUtils.isLinearlyNonConnectingAfter(letter.char.first())) {
                    "ـ${letter.char}"
                } else {
                    "${letter.char}ـ"
                }
                val wrongs = pool.filter { it.char != letter.char }.shuffled(random).take(2)
                val options = (listOf(
                    GameOption(
                        id = "wire_${letter.char}",
                        displayText = connectedForm,
                        subText = "مُتَّصِلٌ",
                        isCorrect = true,
                        targetChar = letter.char
                    )
                ) + wrongs.mapIndexed { i, item ->
                    val wForm = if (ArabicWordUtils.isLinearlyNonConnectingAfter(item.char.first())) {
                        "ـ${item.char}"
                    } else {
                        "${item.char}ـ"
                    }
                    GameOption(
                        id = "wire_${item.char}_$i",
                        displayText = wForm,
                        subText = "مُتَّصِلٌ",
                        isCorrect = false,
                        targetChar = item.char
                    )
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_robot_$index",
                    gameType = GameType.ROBOT_LABORATORY,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = letter.char,
                        skillType = SkillType.LETTER_FORMS,
                        linkedLetterChar = letter.char,
                        displayArabic = "${letter.char} ⟷ $connectedForm",
                        spokenPromptArabic = "وَصِّلْ سِلْكَ حَرْفِ ${letter.name} (${letter.char}) بِشَكْلِهِ الْمُتَّصِلِ!",
                        spokenHintArabic = "انْظُرْ إِلَى النِّقَاطِ وَالشَّكْلِ لِحَرْفِ ${letter.char}",
                        illustrationKey = letter.char
                    ),
                    promptTitleAr = "وَصِّلْ سِلْكَ الشَّكْلِ الْمُتَّصِلِ لِـ: ${letter.char}",
                    promptAudioText = "وَصِّلْ حَرْفَ ${letter.name} بِشَكْلِهِ الْمُتَّصِلِ",
                    options = options
                )
            }

            GameChallengeKind.ROBOT_SCREEN_SPELL_RTL -> {
                val baseWords = ArabicWordUtils.trainContentBank.filter {
                    it.category == WordTrainCategory.SHORT_WORD || it.category == WordTrainCategory.LETTER_ORDER
                }
                val readingWords = if (snapshot.canUseSyllablesAndWords) {
                    ArabicSyllableCatalog.allLessons
                        .filter { it.level == 1 && it.syllablesRightToLeft.size in 2..3 }
                        .map { lesson ->
                            WordTrainContentItem(
                                id = lesson.id,
                                completeText = lesson.word,
                                englishMeaning = lesson.word,
                                segmentsRightToLeft = lesson.syllablesRightToLeft,
                                linkedLetterChar = lesson.targetLetterChar,
                                illustrationKey = lesson.visualAssetKey ?: lesson.targetLetterChar,
                                category = WordTrainCategory.SYLLABLE_BUILD
                            )
                        }
                } else emptyList()
                val words = (baseWords + readingWords).distinctBy { it.completeText }
                val item = words.firstOrNull { it.linkedLetterChar == letter.char } ?: words[index % words.size]
                val distractors = ArabicWordUtils.distractorTokensFor(item.segmentsRightToLeft, 1)
                val options = (item.segmentsRightToLeft.mapIndexed { sIdx, token ->
                    GameOption(
                        id = "rscreen_seq_${sIdx}_$token",
                        displayText = token,
                        isCorrect = true,
                        targetChar = ArabicWordUtils.firstBaseLetter(token)?.toString()
                    )
                } + distractors.mapIndexed { dIdx, token ->
                    GameOption(
                        id = "rscreen_dist_${dIdx}_$token",
                        displayText = token,
                        isCorrect = false,
                        targetChar = ArabicWordUtils.firstBaseLetter(token)?.toString()
                    )
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_robot_$index",
                    gameType = GameType.ROBOT_LABORATORY,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = item.completeText,
                        skillType = SkillType.SYLLABLE_READING,
                        linkedLetterChar = item.linkedLetterChar,
                        displayArabic = item.completeText,
                        spokenPromptArabic = "اكْتُبْ عَلَى شَاشَةِ الرُّوبُوتِ مِنْ الْيَمِينِ لِلْيَسَارِ كَلِمَةَ: ${item.completeText}",
                        spokenHintArabic = "ابْدَأْ بِالْحَرْفِ الْأَوَّلِ: ${item.segmentsRightToLeft.first()}",
                        illustrationKey = item.illustrationKey
                    ),
                    promptTitleAr = "بَرْمِجْ شَاشَةَ الرُّوبُوتِ: ${item.completeText}",
                    promptAudioText = "رَكِّبْ كَلِمَةَ ${item.completeText} عَلَى شَاشَةِ الرُّوبُوتِ",
                    options = options,
                    sequencePartsRightToLeft = item.segmentsRightToLeft,
                    requiredCorrectCount = item.segmentsRightToLeft.size
                )
            }

            GameChallengeKind.ROBOT_SIMILAR_FIX -> {
                val similars = LearningEngine.getSimilarLettersFor(letter.char)
                val wrongs = (similars + pool.filter { it.char != letter.char }.map { it.char })
                    .distinct()
                    .take(2)
                val options = (listOf(
                    GameOption("rfix_${letter.char}", letter.char, isCorrect = true, targetChar = letter.char)
                ) + wrongs.mapIndexed { i, ch ->
                    GameOption("rfix_${ch}_$i", ch, isCorrect = false, targetChar = ch)
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_robot_$index",
                    gameType = GameType.ROBOT_LABORATORY,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = letter.char,
                        skillType = SkillType.SIMILAR_LETTERS_DISCRIMINATION,
                        linkedLetterChar = letter.char,
                        displayArabic = letter.name,
                        spokenPromptArabic = "أَصْلِحْ ذَاكِرَةَ الرُّوبُوتِ وَاخْتَرْ حَرْفَ ${letter.name} الصَّحِيحَ!",
                        spokenHintArabic = "لَا تَخْلِطْ بَيْنَ ${letter.char} وَأَشْبَاهِهِ!",
                        illustrationKey = letter.char
                    ),
                    promptTitleAr = "إِصْلَاحُ ذَاكِرَةِ الْمُتَشَابِهَاتِ: ${letter.name}",
                    promptAudioText = "أَصْلِحْ ذَاكِرَةَ الرُّوبُوتِ بِاخْتِيَارِ ${letter.name}",
                    options = options
                )
            }

            GameChallengeKind.ROBOT_SOUND_ENGINE -> {
                val harakaList = letter.harakat.take(3)
                val targetHaraka = harakaList[index % harakaList.size]
                val wrongs = harakaList.filter { it.phonetic != targetHaraka.phonetic }
                val options = (listOf(
                    GameOption(
                        id = "rsound_${targetHaraka.phonetic}",
                        displayText = targetHaraka.phonetic,
                        subText = targetHaraka.name,
                        isCorrect = true,
                        targetChar = letter.char
                    )
                ) + wrongs.mapIndexed { i, h ->
                    GameOption(
                        id = "rsound_${h.phonetic}_$i",
                        displayText = h.phonetic,
                        subText = h.name,
                        isCorrect = false,
                        targetChar = letter.char
                    )
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_robot_$index",
                    gameType = GameType.ROBOT_LABORATORY,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = targetHaraka.phonetic,
                        skillType = SkillType.HARAKAT,
                        linkedLetterChar = letter.char,
                        displayArabic = "${targetHaraka.phonetic} (${targetHaraka.name})",
                        spokenPromptArabic = "اضْبِطْ مُحَرِّكَ صَوْتِ الرُّوبُوتِ عَلَى ${targetHaraka.phonetic} بِحَرَكَةِ ${targetHaraka.name}!",
                        spokenHintArabic = "اسْتَمِعْ لِلصَّوْتِ: ${targetHaraka.example}",
                        illustrationKey = letter.char
                    ),
                    promptTitleAr = "مُحَرِّكُ الصَّوْتِ: ${targetHaraka.name}",
                    promptAudioText = "اضْبِطِ الصَّوْتَ عَلَى ${targetHaraka.phonetic}",
                    options = options
                )
            }

            GameChallengeKind.ROBOT_TEACH_WORD -> {
                val wrongs = pool.filter { it.char != letter.char }.shuffled(random).take(2)
                val options = (listOf(
                    GameOption(
                        id = "rteach_${letter.word}",
                        displayText = letter.word,
                        illustrationKey = letter.word,
                        isCorrect = true,
                        targetChar = letter.char
                    )
                ) + wrongs.mapIndexed { i, item ->
                    GameOption(
                        id = "rteach_${item.word}_$i",
                        displayText = item.word,
                        illustrationKey = item.word,
                        isCorrect = false,
                        targetChar = item.char
                    )
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_robot_$index",
                    gameType = GameType.ROBOT_LABORATORY,
                    kind = kind,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = letter.word,
                        skillType = SkillType.WORD_KNOWLEDGE,
                        linkedLetterChar = letter.char,
                        displayArabic = letter.word,
                        spokenPromptArabic = "عَلِّمِ الرُّوبُوتَ كَلِمَةَ الصُّورَةِ: ${letter.word}!",
                        spokenHintArabic = "كَلِمَةُ ${letter.word} تَبْدَأُ بِحَرْفِ ${letter.name}",
                        illustrationKey = letter.word
                    ),
                    promptTitleAr = "عَلِّمِ الرُّوبُوتَ الْكَلِمَةَ: ${letter.word}",
                    promptAudioText = "عَلِّمِ الرُّوبُوتَ كَلِمَةَ ${letter.word}",
                    options = options
                )
            }

            else -> {
                val wrongs = pool.filter { it.char != letter.char }.shuffled(random).take(2)
                val options = (listOf(
                    GameOption("rbat_${letter.char}", letter.char, subText = "بَطَّارِيَّةُ ${letter.name}", isCorrect = true, targetChar = letter.char)
                ) + wrongs.mapIndexed { i, item ->
                    GameOption("rbat_${item.char}_$i", item.char, isCorrect = false, targetChar = item.char)
                }).shuffled(random)

                GameChallenge(
                    challengeId = "${sessionId}_robot_$index",
                    gameType = GameType.ROBOT_LABORATORY,
                    kind = GameChallengeKind.ROBOT_BATTERY_AUDIO,
                    difficulty = snapshot.difficulty,
                    target = GameLearningTarget(
                        targetId = letter.char,
                        skillType = SkillType.PHONETIC_RECOGNITION,
                        linkedLetterChar = letter.char,
                        displayArabic = letter.name,
                        spokenPromptArabic = "اشْحَنْ بَطَّارِيَّةَ الرُّوبُوتِ بِحَرْفِ ${letter.name}!",
                        spokenHintArabic = "حَرْفُ ${letter.name} مِثْلُ ${letter.word}",
                        illustrationKey = letter.char
                    ),
                    promptTitleAr = "اشْحَنِ الْبَطَّارِيَّةَ: ${letter.name}",
                    promptAudioText = "اشْحَنِ الرُّوبُوتَ بِبَطَّارِيَّةِ حَرْفِ ${letter.name}",
                    options = options
                )
            }
        }
    }

    private fun pickNonRepeatingKind(
        availableKinds: List<GameChallengeKind>,
        index: Int,
        targetId: String,
        lastSignature: String?,
        snapshot: AdaptiveLearnerSnapshot
    ): GameChallengeKind {
        val candidates = availableKinds.distinct()
        if (candidates.isEmpty()) return GameChallengeKind.VISUAL_LETTER_MATCH
        // Emphasize weak skills while rotating kinds cleanly
        val rotated = candidates[index % candidates.size]
        return if ("${rotated.name}:$targetId" == lastSignature && candidates.size > 1) {
            candidates[(index + 1) % candidates.size]
        } else if (snapshot.prioritizeSimilarDiscrimination &&
            GameChallengeKind.SIMILAR_LETTER_DISCRIMINATION in candidates &&
            index % 2 == 1
        ) {
            GameChallengeKind.SIMILAR_LETTER_DISCRIMINATION
        } else if (snapshot.prioritizeSimilarDiscrimination &&
            GameChallengeKind.BALLOON_SIMILAR_LETTERS in candidates &&
            index % 2 == 1
        ) {
            GameChallengeKind.BALLOON_SIMILAR_LETTERS
        } else if (snapshot.prioritizeSimilarDiscrimination &&
            GameChallengeKind.ADVENTURE_SIMILAR_BRIDGE in candidates &&
            index % 2 == 1
        ) {
            GameChallengeKind.ADVENTURE_SIMILAR_BRIDGE
        } else if (snapshot.prioritizeSimilarDiscrimination &&
            GameChallengeKind.MEMORY_SIMILAR_LETTERS in candidates &&
            index % 2 == 1
        ) {
            GameChallengeKind.MEMORY_SIMILAR_LETTERS
        } else if (snapshot.prioritizeSimilarDiscrimination &&
            GameChallengeKind.FISHING_SIMILAR_DISCRIMINATION in candidates &&
            index % 2 == 1
        ) {
            GameChallengeKind.FISHING_SIMILAR_DISCRIMINATION
        } else if (snapshot.prioritizeSimilarDiscrimination &&
            GameChallengeKind.CITY_COMPLETE_BRIDGE_LETTER in candidates &&
            index % 2 == 1
        ) {
            GameChallengeKind.CITY_COMPLETE_BRIDGE_LETTER
        } else if (snapshot.prioritizeSimilarDiscrimination &&
            GameChallengeKind.ROBOT_SIMILAR_FIX in candidates &&
            index % 2 == 1
        ) {
            GameChallengeKind.ROBOT_SIMILAR_FIX
        } else {
            rotated
        }
    }
}
