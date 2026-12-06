package com.example

import com.example.data.local.KidProfileEntity
import com.example.data.local.LetterProgressEntity
import com.example.data.local.SkillProgressEntity
import com.example.data.model.ArabicCurriculum
import com.example.engine.ActivityType
import com.example.engine.LearningEngine
import com.example.engine.MasteryCalculator
import com.example.engine.SkillType
import com.example.engine.SpacedRepetitionEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LearningEngineUnitTest {

    @Test
    fun masteryCalculator_neverGrantsMasteryFromSingleAttemptOrSingleActivity() {
        val now = 1_700_000_000_000L
        val singleAttempt = MasteryCalculator.calculateSkillMastery(
            attemptsCount = 1,
            correctCount = 1,
            wrongCount = 0,
            distinctActivityCount = 1,
            totalAssistance = 0,
            reviewStage = 1,
            lastAttemptTimestamp = now,
            nowMillis = now
        )
        assertTrue("Single attempt must stay well below 80%, was $singleAttempt", singleAttempt < 80)
        assertTrue("Single attempt must be capped <= 35, was $singleAttempt", singleAttempt <= 35)

        val repeatedSingleActivity = MasteryCalculator.calculateSkillMastery(
            attemptsCount = 10,
            correctCount = 10,
            wrongCount = 0,
            distinctActivityCount = 1,
            totalAssistance = 0,
            reviewStage = 2,
            lastAttemptTimestamp = now,
            nowMillis = now
        )
        assertTrue("Single repeated activity must be capped < 80%, was $repeatedSingleActivity", repeatedSingleActivity < 80)

        val diverseMultiAttempt = MasteryCalculator.calculateSkillMastery(
            attemptsCount = 4,
            correctCount = 4,
            wrongCount = 0,
            distinctActivityCount = 2,
            totalAssistance = 0,
            reviewStage = 2,
            lastAttemptTimestamp = now,
            nowMillis = now
        )
        assertTrue("Diverse multi-attempt mastery should reach >= 80%, was $diverseMultiAttempt", diverseMultiAttempt >= 80)
    }

    @Test
    fun masteryCalculator_appliesAssistancePenaltyAndTimeRetentionDecay() {
        val t0 = 1_700_000_000_000L
        val withoutHelp = MasteryCalculator.calculateSkillMastery(
            attemptsCount = 4,
            correctCount = 4,
            wrongCount = 0,
            distinctActivityCount = 2,
            totalAssistance = 0,
            reviewStage = 2,
            lastAttemptTimestamp = t0,
            nowMillis = t0
        )
        val withHeavyHelp = MasteryCalculator.calculateSkillMastery(
            attemptsCount = 4,
            correctCount = 4,
            wrongCount = 0,
            distinctActivityCount = 2,
            totalAssistance = 8,
            reviewStage = 2,
            lastAttemptTimestamp = t0,
            nowMillis = t0
        )
        assertTrue("Assistance must reduce mastery ($withHeavyHelp < $withoutHelp)", withHeavyHelp < withoutHelp)

        val afterThirtyDays = t0 + 30L * MasteryCalculator.DAY_MILLIS
        val decayed = MasteryCalculator.calculateSkillMastery(
            attemptsCount = 4,
            correctCount = 4,
            wrongCount = 0,
            distinctActivityCount = 2,
            totalAssistance = 0,
            reviewStage = 2,
            lastAttemptTimestamp = t0,
            nowMillis = afterThirtyDays
        )
        assertTrue("Retention decay after 30 days should lower score ($decayed < $withoutHelp)", decayed < withoutHelp)
    }

    @Test
    fun spacedRepetitionEngine_progressesThrough_1_3_7_14_dayIntervals_andResetsWithDifferentActivityOnMistake() {
        val dayMs = 24L * 60L * 60L * 1000L
        val now = 1_700_000_000_000L

        val s1 = SpacedRepetitionEngine.calculateNextReview(0, 1.0f, true, 0, ActivityType.LETTER_QUIZ, now)
        assertEquals(1, s1.reviewStage)
        assertEquals(now + 1 * dayMs, s1.nextReviewTimestamp)

        val s2 = SpacedRepetitionEngine.calculateNextReview(s1.reviewStage, s1.easeFactor, true, 0, ActivityType.BALLOON_POP, now)
        assertEquals(2, s2.reviewStage)
        assertEquals(now + 3 * dayMs, s2.nextReviewTimestamp)

        val s3 = SpacedRepetitionEngine.calculateNextReview(s2.reviewStage, s2.easeFactor, true, 0, ActivityType.CAR_RACING, now)
        assertEquals(3, s3.reviewStage)
        assertEquals(now + 7 * dayMs, s3.nextReviewTimestamp)

        val s4 = SpacedRepetitionEngine.calculateNextReview(s3.reviewStage, s3.easeFactor, true, 0, ActivityType.LETTER_QUIZ, now)
        assertEquals(4, s4.reviewStage)
        assertEquals(now + 14 * dayMs, s4.nextReviewTimestamp)

        val wrongUpdate = SpacedRepetitionEngine.calculateNextReview(2, 1.0f, false, 0, ActivityType.LETTER_QUIZ, now)
        assertEquals(1, wrongUpdate.reviewStage)
        assertEquals(now, wrongUpdate.nextReviewTimestamp)
        assertNotEquals(ActivityType.LETTER_QUIZ, wrongUpdate.recommendedActivity)
    }

    @Test
    fun learningEngine_recommendsDueReviewOrNextUnmasteredLetterInsteadOfHardcodedZero() {
        val now = 1_700_000_000_000L
        val allLettersZero = ArabicCurriculum.letters.mapIndexed { idx, l ->
            LetterProgressEntity(
                char = l.char,
                letterName = l.name,
                masteryPercent = if (idx == 0) 90 else 0 // Alif mastered
            )
        }

        // Case 1: Alif mastered -> recommends index 1 ("ب")
        val nextAction = LearningEngine.recommendNextActivity(
            profile = KidProfileEntity(stars = 10, lastLetterIndex = 0),
            skillProgressList = emptyList(),
            letterProgressList = allLettersZero,
            recentAttempts = emptyList(),
            nowMillis = now
        )
        assertEquals(1, nextAction.letterIndex)
        assertEquals("ب", nextAction.targetId)

        // Case 2: "ج" (index 4) has a due spaced-repetition mistake -> prioritizes reviewing "ج" with alternative activity
        val dueSkill = SkillProgressEntity(
            skillKey = "${SkillType.PHONETIC_RECOGNITION.name}:ج",
            targetId = "ج",
            skillType = SkillType.PHONETIC_RECOGNITION.name,
            attemptsCount = 2,
            correctCount = 1,
            wrongCount = 1,
            masteryPercent = 40,
            nextReviewTimestamp = now - 1000L,
            lastActivityType = ActivityType.BALLOON_POP.name,
            recommendedActivityType = ActivityType.LETTER_QUIZ.name
        )
        val dueAction = LearningEngine.recommendNextActivity(
            profile = KidProfileEntity(stars = 10, lastLetterIndex = 0),
            skillProgressList = listOf(dueSkill),
            letterProgressList = allLettersZero,
            recentAttempts = emptyList(),
            nowMillis = now
        )
        assertEquals(4, dueAction.letterIndex)
        assertEquals("ج", dueAction.targetId)
        assertEquals("spaced_repetition_due", dueAction.reason)
        assertEquals(ActivityType.LETTER_QUIZ, dueAction.recommendedActivity)
    }
}
