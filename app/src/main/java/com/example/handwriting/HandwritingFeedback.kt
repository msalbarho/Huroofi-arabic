package com.example.handwriting

internal object HandwritingFeedback {
    fun focus(result: HandwritingEvaluationResult): HandwritingIssue? =
        result.assessment?.issues?.firstOrNull { it.kind != HandwritingIssueKind.BASELINE }

    fun message(result: HandwritingEvaluationResult, assistanceUsed: Int): String {
        if (result.isAccepted) return when (result.stage) {
            HandwritingStage.FREE_WRITING -> if (assistanceUsed == 0) {
                "رَائِعٌ! كَتَبْتَ الْحَرْفَ بِنَفْسِكَ."
            } else "أَحْسَنْتَ! أَكْمَلْتَ الْحَرْفَ بِمُسَاعَدَةٍ."
            HandwritingStage.FULL_TRACING -> "أَحْسَنْتَ! أَكْمَلْتَ التَّتَبُّعَ."
            else -> "أَحْسَنْتَ! أَكْمَلْتَ الْحَرْفَ بِمُسَاعَدَةٍ."
        }
        val issue = focus(result) ?: return result.feedbackMessageAr
        return hint(issue, result.stage == HandwritingStage.FREE_WRITING) ?: result.feedbackMessageAr
    }

    fun wordMessage(result: WordWritingResult, independent: Boolean): String {
        val issue = result.issue ?: return if (independent) "رَائِعٌ! كَتَبْتَ الْكَلِمَةَ بِنَفْسِكَ."
        else "أَحْسَنْتَ! أَكْمَلْتَ تَدْرِيبَ الْكَلِمَةِ."
        return when (issue.kind) {
            HandwritingIssueKind.INCOMPLETE_BODY -> "هَيَّا نُكْمِلُ الْجُزْءَ النَّاقِصَ مِنَ الْكَلِمَةِ."
            HandwritingIssueKind.WRONG_ORDER -> "لِنُكْمِلِ الْكَلِمَةَ مِنَ الْيَمِينِ إِلَى الْيَسَارِ."
            HandwritingIssueKind.MISSING_HAMZA -> "بَقِيَتِ الْهَمْزَةُ."
            else -> hint(issue, free = true) ?: "هَيَّا نُجَرِّبُ رَسْمَ الْكَلِمَةِ مَرَّةً أُخْرَى."
        }
    }

    private fun hint(issue: HandwritingIssue, free: Boolean): String? {
        return when (issue.kind) {
            HandwritingIssueKind.MISSING_DOT -> if (issue.count == 1) "أَحْسَنْتَ! بَقِيَتْ نُقْطَةٌ وَاحِدَةٌ."
                else "لِنُكْمِلِ النِّقَاطَ الْبَاقِيَةَ."
            HandwritingIssueKind.EXTRA_DOT -> "لِنَمْسَحِ النُّقْطَةَ الزَّائِدَةَ."
            HandwritingIssueKind.REPEATED_DOT -> "لِنَضَعْ كُلَّ نُقْطَةٍ فِي مَكَانِهَا."
            HandwritingIssueKind.MISPLACED_DOT -> "هَيَّا نُجَرِّبُ مَكَانَ النُّقْطَةِ مَرَّةً أُخْرَى."
            HandwritingIssueKind.OPEN_LOOP -> "جَرِّبْ إِكْمَالَ الْحَلْقَةِ حَتَّى تَلْتَقِيَ أَطْرَافُهَا."
            HandwritingIssueKind.MISSING_JOIN -> "لِنُكْمِلِ الْوَصْلَةَ."
            HandwritingIssueKind.EXTRA_JOIN -> "اِرْفَعِ الْقَلَمَ هُنَا، ثُمَّ اكْتُبِ الْحَرْفَ التَّالِيَ."
            HandwritingIssueKind.MISSING_HAMZA -> "بَقِيَتِ الْهَمْزَةُ فَوْقَ الْأَلِفِ."
            HandwritingIssueKind.WRONG_ORDER -> "لِنَرْسُمْ حَرَكَاتِ الْحَرْفِ بِالتَّرْتِيبِ."
            HandwritingIssueKind.REVERSED_DIRECTION -> if (free) {
                "جَرِّبِ الْكِتَابَةَ فِي الِاتِّجَاهِ الصَّحِيحِ."
            } else "اِبْدَأْ مِنَ النُّقْطَةِ الْخَضْرَاءِ وَاتَّبِعِ السَّهْمَ."
            HandwritingIssueKind.INCOMPLETE_BODY -> "لِنُكْمِلِ الْحَرْفَ مَعًا."
            HandwritingIssueKind.OFF_PATH -> "اِقْتَرَبْتَ! هَيَّا نُجَرِّبُ مَرَّةً أُخْرَى."
            else -> null
        }
    }
}
