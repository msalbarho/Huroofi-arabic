package com.example.engine

import com.example.data.local.SkillProgressEntity
import kotlin.math.roundToInt

object MasteryCalculator {

    const val MASTERY_THRESHOLD = 80
    const val MIN_ATTEMPTS_FOR_MASTERY = 3
    const val MIN_DISTINCT_ACTIVITIES = 2
    const val DAY_MILLIS = 24L * 60L * 60L * 1000L

    fun calculateSkillMastery(
        attemptsCount: Int,
        correctCount: Int,
        wrongCount: Int,
        distinctActivityCount: Int,
        totalAssistance: Int,
        reviewStage: Int,
        lastAttemptTimestamp: Long,
        nowMillis: Long = System.currentTimeMillis(),
        latestScore: Int? = null,
        skillTypeName: String? = null,
        activitiesSet: Set<String> = emptySet(),
        minDistinctActivities: Int = MIN_DISTINCT_ACTIVITIES
    ): Int {
        if (attemptsCount <= 0) return 0

        val accuracyRatio = correctCount.toFloat() / attemptsCount.toFloat()
        var score = accuracyRatio * 100f

        // Blend measured tracing score when available (strictly for writing quality signals)
        if (latestScore != null && latestScore > 0) {
            score = (score * 0.6f) + (latestScore.coerceIn(0, 100) * 0.4f)
        }

        // Penalty for heavy assistance / hints
        val avgAssistance = totalAssistance.toFloat() / attemptsCount.toFloat()
        val assistancePenalty = (avgAssistance * 12f).coerceAtMost(28f)
        score -= assistancePenalty

        // Bonus for verified spaced reviews (only when accuracy is solid)
        if (accuracyRatio >= 0.7f && reviewStage > 0) {
            score += (reviewStage.coerceIn(0, 4) * 2.5f)
        }

        // Gentle retention decay if skill hasn't been reviewed in > 14 days
        if (lastAttemptTimestamp > 0L && nowMillis > lastAttemptTimestamp) {
            val daysSince = ((nowMillis - lastAttemptTimestamp) / DAY_MILLIS).toInt()
            if (daysSince > 14) {
                score -= ((daysSince - 14) * 1.5f).coerceAtMost(25f)
            }
        }

        // Error drag: recent mistakes hold mastery back slightly
        if (wrongCount > 0 && correctCount <= wrongCount) {
            score = score.coerceAtMost(55f)
        }

        val rawMastery = score.roundToInt().coerceIn(0, 100)

        // Pedagogical gates: never grant mastery from a single attempt, single repeated activity, or heavy hint reliance
        val attemptCap = when {
            attemptsCount == 1 -> 35
            attemptsCount == 2 -> 65
            else -> 100
        }

        val diversityCap = if (distinctActivityCount < minDistinctActivities) 75 else 100
        val assistanceCap = if (avgAssistance >= 1.5f) 74 else 100
        val guidedReadingCap = if (
            skillTypeName == SkillType.READING_COMPREHENSION.name &&
            activitiesSet.isNotEmpty() &&
            activitiesSet.all { it == ActivityType.STORY_GUIDED_READING.name || it == ActivityType.STORY_LISTENING.name }
        ) {
            74
        } else {
            100
        }

        return rawMastery.coerceAtMost(minOf(attemptCap, diversityCap, assistanceCap, guidedReadingCap)).coerceIn(0, 100)
    }

    fun calculateLetterOverallMastery(
        letterSkills: List<SkillProgressEntity>
    ): Int {
        val practicedSkills = letterSkills.filter { it.attemptsCount > 0 }
        if (practicedSkills.isEmpty()) return 0

        val totalAttempts = practicedSkills.sumOf { it.attemptsCount }
        val distinctActivities = practicedSkills
            .flatMap { it.distinctActivities.split(",") }
            .filter { it.isNotBlank() }
            .toSet()
            .size

        val distinctSkillCount = practicedSkills.size

        // Core letter skills weighted average
        val weightedSum = practicedSkills.sumOf { skill ->
            val weight = when (skill.skillType) {
                SkillType.VISUAL_RECOGNITION.name -> 25
                SkillType.PHONETIC_RECOGNITION.name -> 25
                SkillType.WRITING.name -> 25
                SkillType.SIMILAR_LETTERS_DISCRIMINATION.name -> 15
                SkillType.LETTER_FORMS.name -> 10
                else -> 10
            }
            skill.masteryPercent * weight
        }
        val totalWeight = practicedSkills.sumOf { skill ->
            when (skill.skillType) {
                SkillType.VISUAL_RECOGNITION.name -> 25
                SkillType.PHONETIC_RECOGNITION.name -> 25
                SkillType.WRITING.name -> 25
                SkillType.SIMILAR_LETTERS_DISCRIMINATION.name -> 15
                SkillType.LETTER_FORMS.name -> 10
                else -> 10
            }
        }.coerceAtLeast(1)

        val avgMastery = (weightedSum.toFloat() / totalWeight.toFloat()).roundToInt().coerceIn(0, 100)

        // Letter cannot be considered mastered (< 80%) without sufficient attempts, skill breadth, and activity diversity
        val cap = when {
            totalAttempts < MIN_ATTEMPTS_FOR_MASTERY -> 45
            distinctActivities < MIN_DISTINCT_ACTIVITIES -> 70
            distinctSkillCount < 2 -> 75
            else -> 100
        }

        return avgMastery.coerceAtMost(cap)
    }
}
