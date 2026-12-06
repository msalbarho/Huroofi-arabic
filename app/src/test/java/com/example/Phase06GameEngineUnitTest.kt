package com.example

import com.example.data.local.LearningAttemptEntity
import com.example.data.local.LetterProgressEntity
import com.example.data.local.SkillProgressEntity
import com.example.engine.ActivityType
import com.example.engine.MasteryCalculator
import com.example.engine.SkillType
import com.example.game.AdaptiveChallengeGenerator
import com.example.game.ArabicWordUtils
import com.example.game.BalloonShapeStyle
import com.example.game.CarColorStyle
import com.example.game.CarModelStyle
import com.example.game.EducationalGameEngine
import com.example.game.GameChallengeKind
import com.example.game.GameDifficulty
import com.example.game.GamePauseState
import com.example.game.GameType
import com.example.game.RacingEnvironment
import com.example.game.TrainThemeStyle
import com.example.ui.components.racingLaneCenterXFraction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class Phase06GameEngineUnitTest {

    @Test
    fun createSession_clampsCountBetweenFiveAndTen_andStartsRunning() {
        val tooSmall = EducationalGameEngine.createSession(GameType.CAR_RACING, challengeCount = 2)
        assertEquals(5, tooSmall.challenges.size)
        assertEquals(GamePauseState.RUNNING, tooSmall.pauseState)

        val tooLarge = EducationalGameEngine.createSession(GameType.BALLOON_POP, challengeCount = 20)
        assertEquals(10, tooLarge.challenges.size)

        val paused = EducationalGameEngine.pauseSession(tooSmall)
        assertEquals(GamePauseState.PAUSED, paused.pauseState)
        val resumed = EducationalGameEngine.resumeSession(paused)
        assertEquals(GamePauseState.RUNNING, resumed.pauseState)
    }

    @Test
    fun adaptiveDifficulty_neverDependsOnStarsAlone_andRaisesOnlyOnRealMastery() {
        val emptySnapshot = AdaptiveChallengeGenerator.buildLearnerSnapshot(
            lettersProgress = emptyList(),
            skillProgress = emptyList(),
            recentAttempts = emptyList()
        )
        assertEquals(GameDifficulty.BEGINNER, emptySnapshot.difficulty)
        assertFalse(emptySnapshot.canUseHarakat)
        assertFalse(emptySnapshot.canUseSyllablesAndWords)
        assertFalse(emptySnapshot.canUseSentences)

        // Even with practiced letters having 0% mastery, difficulty stays BEGINNER
        val lowMastery = listOf("أ", "ب", "ت", "ث", "ج", "ح").map { ch ->
            LetterProgressEntity(
                char = ch,
                letterName = ch,
                masteryPercent = 20,
                visualRecognizedCount = 1,
                soundRecognizedCount = 1,
                lastPracticedTime = 1_000L
            )
        }
        val lowSnapshot = AdaptiveChallengeGenerator.buildLearnerSnapshot(
            lettersProgress = lowMastery,
            skillProgress = emptyList(),
            recentAttempts = emptyList()
        )
        assertEquals(GameDifficulty.BEGINNER, lowSnapshot.difficulty)

        // Developing tier: 3+ mastered letters and >= 65% recent accuracy
        val developingLetters = listOf("أ", "ب", "ت", "ث").map { ch ->
            LetterProgressEntity(
                char = ch,
                letterName = ch,
                masteryPercent = MasteryCalculator.MASTERY_THRESHOLD + 5,
                visualRecognizedCount = 3,
                soundRecognizedCount = 3,
                lastPracticedTime = 2_000L
            )
        }
        val goodAttempts = (1..8).map { i ->
            LearningAttemptEntity(
                attemptId = "att_$i",
                targetId = "أ",
                skillType = SkillType.VISUAL_RECOGNITION.name,
                activityType = ActivityType.CAR_RACING.name,
                isCorrect = i <= 6,
                assistanceLevel = 0,
                timestamp = 2_000L + i
            )
        }
        val devSnapshot = AdaptiveChallengeGenerator.buildLearnerSnapshot(
            lettersProgress = developingLetters,
            skillProgress = emptyList(),
            recentAttempts = goodAttempts
        )
        assertEquals(GameDifficulty.DEVELOPING, devSnapshot.difficulty)
        assertTrue(devSnapshot.canUseHarakat)
        assertTrue(devSnapshot.canUseSyllablesAndWords)
        assertFalse(devSnapshot.canUseSentences)

        // Advanced tier: 6+ mastered letters and >= 75% recent accuracy
        val advancedLetters = listOf("أ", "ب", "ت", "ث", "ج", "ح", "خ").map { ch ->
            LetterProgressEntity(
                char = ch,
                letterName = ch,
                masteryPercent = 85,
                visualRecognizedCount = 4,
                soundRecognizedCount = 4,
                lastPracticedTime = 5_000L
            )
        }
        val strongAttempts = (1..10).map { i ->
            LearningAttemptEntity(
                attemptId = "adv_$i",
                targetId = "ب",
                skillType = SkillType.PHONETIC_RECOGNITION.name,
                activityType = ActivityType.PHONETIC_DISCRIMINATION.name,
                isCorrect = true,
                assistanceLevel = 0,
                timestamp = 5_000L + i
            )
        }
        val advSnapshot = AdaptiveChallengeGenerator.buildLearnerSnapshot(
            lettersProgress = advancedLetters,
            skillProgress = emptyList(),
            recentAttempts = strongAttempts
        )
        assertEquals(GameDifficulty.ADVANCED, advSnapshot.difficulty)
        assertTrue(advSnapshot.canUseSentences)
    }

    @Test
    fun weakPhoneticSkillShiftsChallengesToPhoneticAndTargetsConfusedSimilarLetters() {
        val lettersProgress = listOf(
            LetterProgressEntity(
                char = "ب",
                letterName = "باء",
                masteryPercent = 45,
                visualRecognizedCount = 5,
                soundRecognizedCount = 1,
                timesConfused = 4,
                lastPracticedTime = 1_000L
            ),
            LetterProgressEntity(
                char = "ت",
                letterName = "تاء",
                masteryPercent = 50,
                visualRecognizedCount = 4,
                soundRecognizedCount = 1,
                timesConfused = 3,
                lastPracticedTime = 1_000L
            ),
            LetterProgressEntity(
                char = "أ",
                letterName = "ألف",
                masteryPercent = 85,
                visualRecognizedCount = 6,
                soundRecognizedCount = 6,
                lastPracticedTime = 1_000L
            )
        )
        val skillProgress = listOf(
            SkillProgressEntity(
                skillKey = "${SkillType.VISUAL_RECOGNITION.name}:ب",
                targetId = "ب",
                skillType = SkillType.VISUAL_RECOGNITION.name,
                masteryPercent = 85
            ),
            SkillProgressEntity(
                skillKey = "${SkillType.PHONETIC_RECOGNITION.name}:ب",
                targetId = "ب",
                skillType = SkillType.PHONETIC_RECOGNITION.name,
                masteryPercent = 25
            ),
            SkillProgressEntity(
                skillKey = "${SkillType.SIMILAR_LETTERS_DISCRIMINATION.name}:ب",
                targetId = "ب",
                skillType = SkillType.SIMILAR_LETTERS_DISCRIMINATION.name,
                masteryPercent = 20
            )
        )

        val session = EducationalGameEngine.createSession(
            gameType = GameType.CAR_RACING,
            lettersProgress = lettersProgress,
            skillProgress = skillProgress,
            challengeCount = 6,
            random = Random(42)
        )

        assertTrue(
            session.challenges.any {
                it.kind == GameChallengeKind.PHONETIC_LETTER_MATCH ||
                    it.kind == GameChallengeKind.SIMILAR_LETTER_DISCRIMINATION
            }
        )
        // Confused letter "ب" or "ت" should be targeted in early challenges
        assertTrue(
            session.challenges.any { it.target.linkedLetterChar == "ب" || it.target.linkedLetterChar == "ت" }
        )

        // Ensure no two consecutive challenges repeat the exact same (kind, targetId)
        for (i in 1 until session.challenges.size) {
            val prev = session.challenges[i - 1]
            val curr = session.challenges[i]
            assertNotEquals(
                "Consecutive duplicate challenge at $i",
                "${prev.kind.name}:${prev.target.targetId}",
                "${curr.kind.name}:${curr.target.targetId}"
            )
        }
    }

    @Test
    fun retriesHintsAndIdempotentRewardsDoNotFakeFirstTryMasteryOrDuplicateStars() {
        var state = EducationalGameEngine.createSession(
            gameType = GameType.BALLOON_POP,
            challengeCount = 5,
            sessionId = "test_sess_1",
            random = Random(7)
        )

        // Challenge 0: wrong first attempt -> honest failure recorded, wrong count increments, retry succeeds without faking firstTryCorrectCount
        val wrongOutcome = EducationalGameEngine.submitAnswer(state, isCorrect = false, confusedChar = "ت")
        assertEquals(1, wrongOutcome.updatedState.wrongAttemptsCount)
        assertTrue(wrongOutcome.wasFirstAttempt)
        assertFalse(wrongOutcome.attemptRecords.first().isCorrect)

        val retryOutcome = EducationalGameEngine.submitAnswer(wrongOutcome.updatedState, isCorrect = true)
        assertTrue(retryOutcome.challengeCompletedNow)
        assertFalse(retryOutcome.wasFirstAttempt)
        assertTrue("Retry should not emit duplicate primary attempt", retryOutcome.attemptRecords.isEmpty())
        assertEquals(1, retryOutcome.updatedState.correctCount)
        assertEquals(0, retryOutcome.updatedState.firstTryCorrectCount)

        // Challenge 1: request full hint (level 2) -> reduces mastery credit (assistanceLevel = 2) and no firstTryCorrectCount
        state = EducationalGameEngine.advanceChallenge(retryOutcome.updatedState)
        state = EducationalGameEngine.requestHint(state, fullHint = true)
        assertEquals(2, state.currentChallengeHintLevel)
        val hintedOutcome = EducationalGameEngine.submitAnswer(state, isCorrect = true)
        assertEquals(2, hintedOutcome.attemptRecords.single().assistanceLevel)
        assertEquals(0, hintedOutcome.updatedState.firstTryCorrectCount)

        // Challenge 2: clean first try without hints
        state = EducationalGameEngine.advanceChallenge(hintedOutcome.updatedState)
        val cleanOutcome = EducationalGameEngine.submitAnswer(state, isCorrect = true)
        assertEquals(1, cleanOutcome.updatedState.firstTryCorrectCount)
        assertEquals(0, cleanOutcome.attemptRecords.single().assistanceLevel)

        // Duplicate submission on already solved challenge does nothing
        val dupOutcome = EducationalGameEngine.submitAnswer(cleanOutcome.updatedState, isCorrect = true)
        assertFalse(dupOutcome.challengeCompletedNow)
        assertTrue(dupOutcome.attemptRecords.isEmpty())

        // Reward claiming is strictly idempotent
        val (completedOnce, result1) = EducationalGameEngine.completeSession(dupOutcome.updatedState)
        assertTrue(result1.earnedStars > 0)
        assertFalse(result1.rewardEvent.alreadyClaimed)

        val (_, result2) = EducationalGameEngine.completeSession(completedOnce)
        assertEquals(0, result2.earnedStars)
        assertTrue(result2.rewardEvent.alreadyClaimed)
    }

    @Test
    fun arabicWordUtils_respectsRtlOrderingConnectionRulesAndTashkeel() {
        // Non-connecting letters after themselves: أ، د، ذ، ر، ز، و، ة، ى
        assertFalse(ArabicWordUtils.connectsToNextLetter("أَ"))
        assertFalse(ArabicWordUtils.connectsToNextLetter("دٌ"))
        assertFalse(ArabicWordUtils.connectsToNextLetter("و"))
        assertFalse(ArabicWordUtils.connectsToNextLetter("ةٌ"))

        // Connecting letters
        assertTrue(ArabicWordUtils.connectsToNextLetter("بَ"))
        assertTrue(ArabicWordUtils.connectsToNextLetter("سَ"))
        assertTrue(ArabicWordUtils.connectsToNextLetter("مَ"))

        // Preserves diacritics and joins RTL segments
        val joinedWord = ArabicWordUtils.joinRightToLeftSegments(listOf("أَ", "سَ", "دٌ"), isSentence = false)
        assertEquals("أَسَدٌ", joinedWord)

        val joinedSentence = ArabicWordUtils.joinRightToLeftSegments(listOf("أَسَدٌ", "قَوِيٌّ"), isSentence = true)
        assertEquals("أَسَدٌ قَوِيٌّ", joinedSentence)

        assertTrue(ArabicWordUtils.matchesRightToLeftOrder(listOf("بَ", "طَّ", "ةٌ"), listOf("بَ", "طَّ", "ةٌ")))
        assertFalse(ArabicWordUtils.matchesRightToLeftOrder(listOf("ةٌ", "طَّ", "بَ"), listOf("بَ", "طَّ", "ةٌ")))
    }

    @Test
    fun racingPerspectiveLaneGeometryAndCosmeticUnlocks_areAccurate() {
        val leftX = racingLaneCenterXFraction(laneIndex = 0, progressY = 0.5f)
        val centerX = racingLaneCenterXFraction(laneIndex = 1, progressY = 0.5f)
        val rightX = racingLaneCenterXFraction(laneIndex = 2, progressY = 0.5f)
        assertEquals(0.5f, centerX, 0.001f)
        assertTrue(leftX < centerX && centerX < rightX)

        // Starter items unlocked at 0 stars / 0 mastery
        assertTrue(EducationalGameEngine.isEnvironmentUnlocked(RacingEnvironment.MEADOW, 0, 0))
        assertFalse(EducationalGameEngine.isEnvironmentUnlocked(RacingEnvironment.CITY, 0, 0))
        // Unlocked by real letter mastery OR stars
        assertTrue(EducationalGameEngine.isEnvironmentUnlocked(RacingEnvironment.CITY, 0, 2))
        assertTrue(EducationalGameEngine.isCarModelUnlocked(CarModelStyle.SKY_ROCKET, 40, 0))
        assertFalse(EducationalGameEngine.isCarColorUnlocked(CarColorStyle.PURPLE, 10))
        assertTrue(EducationalGameEngine.isBalloonShapeUnlocked(BalloonShapeStyle.STAR, 8, 0))
        assertTrue(EducationalGameEngine.isTrainThemeUnlocked(TrainThemeStyle.DESERT_EXPRESS, 0, 1))
    }
}
