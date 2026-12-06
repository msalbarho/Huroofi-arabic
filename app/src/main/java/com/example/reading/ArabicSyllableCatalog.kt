package com.example.reading

import com.example.ui.components.HuroofiArtworkRegistry

/**
 * Graded phonological syllable & Madd bank for Reading Castle Rooms 2 and 3.
 * Respects Arabic phonology:
 * - Never splits Sukun away from its preceding vowel consonant.
 * - Never splits Madd letters (ا / و / ي) away from their preceding consonant.
 * - Preserves Shaddah inside natural reading chunks without fake characters.
 */
object ArabicSyllableCatalog {

    val maddPairs: List<MaddPairSpec> = listOf(
        MaddPairSpec("madd_baa_alif", "ب", "بَاء", MaddKind.ALIF_MADD, "بَ", "بَا", "بَابٌ", false, null, "letter_baa_fatha", "madd_alif_baa"),
        MaddPairSpec("madd_baa_waw", "ب", "بَاء", MaddKind.WAAW_MADD, "بُ", "بُو", "بُومَةٌ", true, "بُومَةٌ", "letter_baa_damma", "madd_waw_baa"),
        MaddPairSpec("madd_baa_yaa", "ب", "بَاء", MaddKind.YAA_MADD, "بِ", "بِي", "طَبِيبٌ", false, null, "letter_baa_kasra", "madd_yaa_baa"),
        MaddPairSpec("madd_taa_alif", "ت", "تَاء", MaddKind.ALIF_MADD, "تَ", "تَا", "تَاجٌ", true, "تَاجٌ", "letter_taa_fatha", "madd_taa_alif"),
        MaddPairSpec("madd_taa_waw", "ت", "تَاء", MaddKind.WAAW_MADD, "تُ", "تُو", "تُوتٌ", true, "تُوتٌ", "letter_taa_damma", "madd_taa_waw"),
        MaddPairSpec("madd_taa_yaa", "ت", "تَاء", MaddKind.YAA_MADD, "تِ", "تِي", "تِينٌ", true, "تِينٌ", "letter_taa_kasra", "madd_taa_yaa"),
        MaddPairSpec("madd_daal_alif", "د", "دَال", MaddKind.ALIF_MADD, "دَ", "دَا", "دَارٌ", true, "دَارٌ", "letter_daal_fatha", "madd_daal_alif"),
        MaddPairSpec("madd_daal_waw", "د", "دَال", MaddKind.WAAW_MADD, "دُ", "دُو", "دُودَةٌ", false, null, "letter_daal_damma", "madd_daal_waw"),
        MaddPairSpec("madd_daal_yaa", "د", "دَال", MaddKind.YAA_MADD, "دِ", "دِي", "دِيكٌ", true, "دِيكٌ", "letter_daal_kasra", "madd_daal_yaa"),
        MaddPairSpec("madd_seen_alif", "س", "سِين", MaddKind.ALIF_MADD, "سَ", "سَا", "سَاعَةٌ", true, "سَاعَةٌ", "letter_seen_fatha", "madd_seen_alif"),
        MaddPairSpec("madd_seen_waw", "س", "سِين", MaddKind.WAAW_MADD, "سُ", "سُو", "سُوقٌ", true, "سُوقٌ", "letter_seen_damma", "madd_seen_waw"),
        MaddPairSpec("madd_seen_yaa", "س", "سِين", MaddKind.YAA_MADD, "سِ", "سِي", "عَصِيرٌ", true, "عَصِيرٌ", "letter_seen_kasra", "madd_seen_yaa"),
        MaddPairSpec("madd_faa_alif", "ف", "فَاء", MaddKind.ALIF_MADD, "فَ", "فَا", "فَانُوسٌ", false, null, "letter_faa_fatha", "madd_faa_alif"),
        MaddPairSpec("madd_faa_waw", "ف", "فَاء", MaddKind.WAAW_MADD, "فُ", "فُو", "فُولٌ", false, null, "letter_faa_damma", "madd_faa_waw"),
        MaddPairSpec("madd_faa_yaa", "ف", "فَاء", MaddKind.YAA_MADD, "فِ", "فِي", "فِيلٌ", true, "فِيلٌ", "letter_faa_kasra", "madd_faa_yaa"),
        MaddPairSpec("madd_meem_alif", "م", "مِيم", MaddKind.ALIF_MADD, "مَ", "مَا", "مَاءٌ", true, "مَاءٌ", "letter_meem_fatha", "madd_meem_alif"),
        MaddPairSpec("madd_meem_waw", "م", "مِيم", MaddKind.WAAW_MADD, "مُ", "مُو", "لَيْمُونٌ", true, "لَيْمُونٌ", "letter_meem_damma", "madd_meem_waw"),
        MaddPairSpec("madd_meem_yaa", "م", "مِيم", MaddKind.YAA_MADD, "مِ", "مِي", "قَمِيصٌ", true, "قَمِيصٌ", "letter_meem_kasra", "madd_meem_yaa"),
        MaddPairSpec("madd_noon_alif", "ن", "نُون", MaddKind.ALIF_MADD, "نَ", "نَا", "نَارٌ", true, "نَارٌ", "letter_noon_fatha", "madd_noon_alif"),
        MaddPairSpec("madd_noon_waw", "ن", "نُون", MaddKind.WAAW_MADD, "نُ", "نُو", "نُورٌ", true, "نُورٌ", "letter_noon_damma", "madd_noon_waw"),
        MaddPairSpec("madd_noon_yaa", "ن", "نُون", MaddKind.YAA_MADD, "نِ", "نِي", "رَنِينٌ", false, null, "letter_noon_kasra", "madd_noon_yaa")
    ).map { spec ->
        val verified = spec.visualAssetKey != null && HuroofiArtworkRegistry.hasDedicatedIllustration(spec.visualAssetKey)
        spec.copy(
            hasVerifiedArtwork = verified,
            visualAssetKey = if (verified) spec.visualAssetKey else null
        )
    }

    private data class SeedLesson(
        val id: String,
        val word: String,
        val targetLetterChar: String,
        val level: Int,
        val syllables: List<String>,
        val distractors: List<String>,
        val ruleNoteAr: String
    )

    private val rawLessons: List<SeedLesson> = listOf(
        // Level 1: Pure short open syllables (2-3 CV syllables)
        SeedLesson("syl_ka_ta_ba", "كَتَبَ", "ك", 1, listOf("كَ", "تَ", "بَ"), listOf("مَ", "سَ"), "ثَلَاثَةُ مَقَاطِعَ قَصِيرَةٍ بِالْفَتْحَةِ"),
        SeedLesson("syl_ja_la_sa", "جَلَسَ", "ج", 1, listOf("جَ", "لَ", "سَ"), listOf("بَ", "نَ"), "نَقْرَأُ كُلَّ مَقْطَعٍ بِفَتْحَةٍ قَصِيرَةٍ ثُمَّ نَدْمِجُهَا"),
        SeedLesson("syl_qa_ra_a", "قَرَأَ", "ق", 1, listOf("قَ", "رَ", "أَ"), listOf("تَ", "دَ"), "الرَّاءُ لَا تَتَّصِلُ بِمَا بَعْدَهَا، فَتَبْقَى الْهَمْزَةُ مُنْفَصِلَةً"),
        SeedLesson("syl_a_sa_dun", "أَسَدٌ", "أ", 1, listOf("أَ", "سَ", "دٌ"), listOf("بَ", "رٌ"), "نَبْدَأُ مِنَ الْيَمِينِ بِـ (أَ) ثُمَّ (سَ) ثُمَّ (دٌ)"),
        SeedLesson("syl_ja_ma_lun", "جَمَلٌ", "ج", 1, listOf("جَ", "مَ", "لٌ"), listOf("كَ", "بٌ"), "مَقَاطِعُ مُتَّصِلَةٌ مِنَ الْيَمِينِ إِلَى الْيَسَارِ"),
        SeedLesson("syl_qa_ma_run", "قَمَرٌ", "ق", 1, listOf("قَ", "مَ", "رٌ"), listOf("لَ", "تٌ"), "ثَلَاثَةُ مَقَاطِعَ تَصْنَعُ كَلِمَةَ قَمَرٌ"),
        SeedLesson("syl_ya_dun", "يَدٌ", "ي", 1, listOf("يَ", "دٌ"), listOf("بَ", "لٌ"), "كَلِمَةٌ بَسِيطَةٌ مِنْ مَقْطَعَيْنِ"),
        SeedLesson("syl_a_bun", "أَبٌ", "أ", 1, listOf("أَ", "بٌ"), listOf("سَ", "مٌ"), "أَلِفٌ مَهْمُوزَةٌ ثُمَّ بَاءٌ مُنَوَّنَةٌ"),
        SeedLesson("syl_fa_mun", "فَمٌ", "ف", 1, listOf("فَ", "مٌ"), listOf("قَ", "دٌ"), "مَقْطَعَانِ قَصِيرَانِ مُتَّصِلَانِ"),
        SeedLesson("syl_ja_za_run", "جَزَرٌ", "ج", 1, listOf("جَ", "زَ", "رٌ"), listOf("حَ", "مٌ"), "الزَّايُ وَالرَّاءُ حَرْفَانِ رَافِسَانِ"),
        SeedLesson("syl_a_sa_lun", "عَسَلٌ", "ع", 1, listOf("عَ", "سَ", "لٌ"), listOf("بَ", "مٌ"), "عَيْنٌ ثُمَّ سِينٌ ثُمَّ لَامٌ"),
        SeedLesson("syl_wa_la_dun", "وَلَدٌ", "و", 1, listOf("وَ", "لَ", "دٌ"), listOf("فَ", "نٌ"), "الْوَاوُ لَا تَتَّصِلُ بِمَا بَعْدَهَا"),

        // Level 2: Long Madd syllables (مدود بالألف والواو والياء)
        SeedLesson("syl_baa_bun", "بَابٌ", "ب", 2, listOf("بَا", "بٌ"), listOf("بُ", "تٌ"), "مَقْطَعُ الْمَدِّ (بَا) يَبْقَى مَعًا كَمَقْطَعٍ وَاحِدٍ"),
        SeedLesson("syl_taa_jun", "تَاجٌ", "ت", 2, listOf("تَا", "جٌ"), listOf("تُ", "دٌ"), "الْمَدُّ بِالْأَلِفِ (تَا) ثُمَّ (جٌ)"),
        SeedLesson("syl_fee_lun", "فِيلٌ", "ف", 2, listOf("فِي", "لٌ"), listOf("فَ", "بٌ"), "مَقْطَعُ الْمَدِّ بِالْيَاءِ (فِي) طَوِيلٌ وَلَا يُفْصَلُ"),
        SeedLesson("syl_dee_kun", "دِيكٌ", "د", 2, listOf("دِي", "كٌ"), listOf("دَ", "رٌ"), "الدَّالُ مَعَ يَاءِ الْمَدِّ (دِي) ثُمَّ (كٌ)"),
        SeedLesson("syl_huu_tun", "حُوتٌ", "ح", 2, listOf("حُو", "تٌ"), listOf("حَ", "مٌ"), "مَقْطَعُ الْمَدِّ بِالْوَاوِ (حُو) ثُمَّ (تٌ)"),
        SeedLesson("syl_buu_ma_tun", "بُومَةٌ", "ب", 2, listOf("بُو", "مَ", "ةٌ"), listOf("بَ", "لٌ"), "مَدٌّ بِالْوَاوِ ثُمَّ تَاءٌ مَرْبُوطَةٌ فِي النِّهَايَةِ"),
        SeedLesson("syl_ki_taa_bun", "كِتَابٌ", "ك", 2, listOf("كِ", "تَا", "بٌ"), listOf("مَا", "لٌ"), "كِـ + تَا (مَدٌّ بِالْأَلِفِ) + بٌ"),
        SeedLesson("syl_hi_saa_nun", "حِصَانٌ", "ح", 2, listOf("حِ", "صَا", "نٌ"), listOf("بَا", "تٌ"), "مَقْطَعُ الْمَدِّ (صَا) فِي وَسَطِ الْكَلِمَةِ"),
        SeedLesson("syl_kha_ruu_fun", "خَرُوفٌ", "خ", 2, listOf("خَ", "رُو", "فٌ"), listOf("لُو", "مٌ"), "مَقْطَعُ الْمَدِّ بِالْوَاوِ (رُو) فِي الْوَسَطِ"),
        SeedLesson("syl_ghu_raa_bun", "غُرَابٌ", "غ", 2, listOf("غُ", "رَا", "بٌ"), listOf("مَا", "تٌ"), "ضَمَّةٌ ثُمَّ مَدٌّ بِالْأَلِفِ (رَا)"),
        SeedLesson("syl_ti_nun", "تِينٌ", "ت", 2, listOf("تِي", "نٌ"), listOf("تَا", "لٌ"), "مَقْطَعُ الْمَدِّ بِالْيَاءِ (تِي) ثُمَّ (نٌ)"),
        SeedLesson("syl_nuu_run", "نُورٌ", "ن", 2, listOf("نُو", "رٌ"), listOf("نَا", "دٌ"), "مَدٌّ بِالْوَاوِ (نُو) ثُمَّ (رٌ)"),

        // Level 3: Sukun-in-context & Shaddah closed syllables (المقاطع الساكنة والمشددة)
        SeedLesson("syl_mak_ta_bun", "مَكْتَبٌ", "م", 3, listOf("مَكْ", "تَ", "بٌ"), listOf("مَا", "لٌ"), "السَّاكِنُ (كْ) يَبْقَى مَعَ الْحَرْفِ قَبْلَهُ: (مَكْ)"),
        SeedLesson("syl_mad_ra_sa_tun", "مَدْرَسَةٌ", "م", 3, listOf("مَدْ", "رَ", "سَ", "ةٌ"), listOf("مَا", "لَ"), "الْمَقْطَعُ السَّاكِنُ (مَدْ) يَقُودُ الْكَلِمَةَ"),
        SeedLesson("syl_sham_sun", "شَمْسٌ", "ش", 3, listOf("شَمْ", "سٌ"), listOf("شَا", "لٌ"), "الشِّينُ وَالْمِيمُ السَّاكِنَةُ مَعًا: (شَمْ)"),
        SeedLesson("syl_maw_zun", "مَوْزٌ", "م", 3, listOf("مَوْ", "زٌ"), listOf("مَا", "دٌ"), "الْوَاوُ السَّاكِنَةُ تَتْبَعُ الْفَتْحَةَ قَبْلَهَا: (مَوْ)"),
        SeedLesson("syl_war_da_tun", "وَرْدَةٌ", "و", 3, listOf("وَرْ", "دَ", "ةٌ"), listOf("وَا", "بٌ"), "مَقْطَعٌ سَاكِنٌ (وَرْ) ثُمَّ (دَ) ثُمَّ (ةٌ)"),
        SeedLesson("syl_nah_la_tun", "نَحْلَةٌ", "ن", 3, listOf("نَحْ", "لَ", "ةٌ"), listOf("نَا", "مٌ"), "الْحَاءُ السَّاكِنَةُ مَعَ النُّونِ قَبْلَهَا: (نَحْ)"),
        SeedLesson("syl_kal_bun", "كَلْبٌ", "ك", 3, listOf("كَلْ", "بٌ"), listOf("كَا", "مٌ"), "مَقْطَعٌ سَاكِنٌ (كَلْ) ثُمَّ (بٌ)"),
        SeedLesson("syl_qit_ta_tun", "قِطَّةٌ", "ق", 3, listOf("قِطْ", "طَ", "ةٌ"), listOf("قَا", "لٌ"), "الشَّدَّةُ حَرْفَانِ: طَاءٌ سَاكِنَةٌ فِي (قِطْ) وَطَاءٌ مَفْتُوحَةٌ (طَ)"),
        SeedLesson("syl_bat_ta_tun", "بَطَّةٌ", "ب", 3, listOf("بَطْ", "طَ", "ةٌ"), listOf("بَا", "لٌ"), "بَطْـ + طَـ + ةٌ (حَرْفُ الطَّاءِ مُشَدَّدٌ)"),
        SeedLesson("syl_us_fuu_run", "عُصْفُورٌ", "ع", 3, listOf("عُصْ", "فُو", "رٌ"), listOf("عَا", "تٌ"), "مَقْطَعٌ سَاكِنٌ (عُصْ) ثُمَّ مَقْطَعُ مَدٍّ (فُو)"),
        SeedLesson("syl_tuf_faa_ha_tun", "تُفَّاحَةٌ", "ت", 3, listOf("تُفْ", "فَا", "حَ", "ةٌ"), listOf("تَا", "مٌ"), "تُفْـ + فَا + حَـ + ةٌ"),
        SeedLesson("syl_bay_tun", "بَيْتٌ", "ب", 3, listOf("بَيْ", "تٌ"), listOf("بَا", "لٌ"), "الْيَاءُ السَّاكِنَةُ مَعَ الْبَاءِ الْمَفْتُوحَةِ: (بَيْ)")
    )

    val allLessons: List<SyllableLesson> = rawLessons.map { seed ->
        val hasSukun = seed.syllables.any { 'ْ' in it }
        val hasMadd = seed.syllables.any { seg ->
            val stripped = seg.filter { it !in '\u064B'..'\u065F' }
            stripped.length >= 2 && (stripped.last() == 'ا' || stripped.last() == 'و' || stripped.last() == 'ي') && 'ْ' !in seg
        }
        val hasShaddah = 'ّ' in seed.word
        val verifiedArt = HuroofiArtworkRegistry.hasDedicatedIllustration(seed.word)
        SyllableLesson(
            id = seed.id,
            word = seed.word,
            targetLetterChar = seed.targetLetterChar,
            level = seed.level,
            syllablesRightToLeft = seed.syllables,
            distractorSyllables = seed.distractors,
            audioClipId = "reading_${seed.id}",
            visualAssetKey = if (verifiedArt) seed.word else null,
            hasVerifiedArtwork = verifiedArt,
            ruleNoteAr = seed.ruleNoteAr,
            includesSukun = hasSukun,
            includesMadd = hasMadd,
            includesShaddah = hasShaddah
        )
    }

    fun lessonsForLevel(level: Int): List<SyllableLesson> = allLessons.filter { it.level == level }
    fun getLesson(id: String): SyllableLesson? = allLessons.firstOrNull { it.id == id }
}
