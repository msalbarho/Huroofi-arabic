package com.example.audio

import android.content.Context
import com.example.data.curriculum.ArabicVocabularyCatalog
import com.example.reading.ArabicSentenceCatalog
import com.example.reading.ArabicSyllableCatalog
import com.example.reading.ReadingComprehensionCatalog
import com.example.reading.ReadingRoomId
import com.example.story.ArabicStoryCatalog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.roundToInt

object AudioCatalog {

    private data class LetterSeed(
        val char: String,
        val slug: String,
        val name: String,
        val isolatedCue: String,
        val fathaSyllable: String,
        val fathaWord: String,
        val dammaSyllable: String,
        val dammaWord: String,
        val kasraSyllable: String,
        val kasraWord: String,
        val sukunSyllable: String,
        val sukunWord: String,
        val word1: String,
        val word1Emoji: String,
        val word2: String,
        val word2Emoji: String,
        val note: String
    )

    private val letterSeeds = listOf(
        LetterSeed(
            "أ", "alif", "أَلِف", "ءَ / أَ (هَمْزَةُ قَطْعٍ عَلَى الْأَلِفِ)",
            "أَ", "أَسَدٌ", "أُ", "أُذُنٌ", "إِ", "إِبْرِيقٌ", "فَأْ", "فَأْرٌ",
            "أَسَدٌ", "🦁", "أَرْنَبٌ", "🐰",
            "نُمَيِّزُ بَيْنَ (أ) الْأَلِفِ الْمَهْمُوزَةِ الَّتِي تَقْبَلُ الْحَرَكَاتِ (أَ أُ إِ)، وَالْهَمْزَةِ الْمُنْفَرِدَةِ (ء)، وَحَرْفِ الْمَدِّ السَّاكِنِ (ا)."
        ),
        LetterSeed(
            "ب", "baa", "بَاء", "بْـ (صَوْتُ الْبَاءِ)",
            "بَ", "بَطَّةٌ", "بُ", "بُرْتُقَالٌ", "بِ", "بِطِّيخٌ", "حَبْ", "حَبْلٌ",
            "بَطَّةٌ", "🦆", "بَابٌ", "🚪",
            "نُطْقُ الْبَاءِ يَخْرُجُ بِانْطِبَاقِ الشَّفَتَيْنِ بِلُطْفٍ."
        ),
        LetterSeed(
            "ت", "taa", "تَاء", "تْـ (صَوْتُ التَّاءِ)",
            "تَ", "تَمْرٌ", "تُ", "تُفَّاحٌ", "تِ", "تِمْسَاحٌ", "كَتْ", "كَتْكُوتٌ",
            "تُفَّاحَةٌ", "🍎", "تَاجٌ", "👑",
            "التَّاءُ حَرْفٌ مُرَقَّقٌ خَفِيفٌ يَخْتَلِفُ عَنِ الطَّاءِ الْمُفَخَّمَةِ."
        ),
        LetterSeed(
            "ث", "thaa", "ثَاء", "ثْـ (صَوْتُ الثَّاءِ)",
            "ثَ", "ثَعْلَبٌ", "ثُ", "ثُعْبَانٌ", "ثِ", "ثِيَابٌ", "مِثْ", "مِثْقَابٌ",
            "ثَعْلَبٌ", "🦊", "ثَلْجٌ", "❄️",
            "نُخْرِجُ طَرَفَ اللِّسَانِ قَلِيلًا عِنْدَ نُطْقِ الثَّاءِ لِتَمْيِيزِهَا عَنِ السِّينِ."
        ),
        LetterSeed(
            "ج", "jeem", "جِيم", "جْـ (صَوْتُ الْجِيمِ)",
            "جَ", "جَمَلٌ", "جُ", "جُبْنٌ", "جِ", "جِسْرٌ", "نَجْ", "نَجْمٌ",
            "جَمَلٌ", "🐪", "جَزَرٌ", "🥕",
            "نُطْقُ الْجِيمِ يَخْرُجُ مِنْ وَسَطِ اللِّسَانِ بِوُضُوحٍ."
        ),
        LetterSeed(
            "ح", "haa", "حَاء", "حْـ (صَوْتُ الْحَاءِ)",
            "حَ", "حَمَامَةٌ", "حُ", "حُوتٌ", "حِ", "حِصَانٌ", "بَحْ", "بَحْرٌ",
            "حِصَانٌ", "🐎", "حَلِيبٌ", "🥛",
            "الْحَاءُ صَوْتٌ صَافٍ مِنْ وَسَطِ الْحَلْقِ، وَهُوَ يَخْتَلِفُ عَنِ الْخَاءِ وَالْهَاءِ."
        ),
        LetterSeed(
            "خ", "khaa", "خَاء", "خْـ (صَوْتُ الْخَاءِ)",
            "خَ", "خَرُوفٌ", "خُ", "خُبْزٌ", "خِ", "خِيَارٌ", "نَخْ", "نَخْلَةٌ",
            "خَرُوفٌ", "🐑", "خَيْمَةٌ", "⛺",
            "الْخَاءُ حَرْفٌ مُفَخَّمٌ يَخْرُجُ مِنْ أَعْلَى الْحَلْقِ."
        ),
        LetterSeed(
            "د", "daal", "دَال", "دْـ (صَوْتُ الدَّالِ)",
            "دَ", "دَرَّاجَةٌ", "دُ", "دُبٌّ", "دِ", "دَلْوٌ", "بَدْ", "بَدْرٌ",
            "دُبٌّ", "🐻", "دِيكٌ", "🐓",
            "الدَّالُ مُرَقَّقَةٌ خَفِيفَةٌ تَخْتَلِفُ عَنِ الضَّادِ الْمُفَخَّمَةِ."
        ),
        LetterSeed(
            "ذ", "dhaal", "ذَال", "ذْـ (صَوْتُ الذَّالِ)",
            "ذَ", "ذَهَبٌ", "ذُ", "ذُرَةٌ", "ذِ", "ذِئْبٌ", "جَذْ", "جَذْرٌ",
            "ذُرَةٌ", "🌽", "ذَيْلٌ", "🦊",
            "نُخْرِجُ طَرَفَ اللِّسَانِ عِنْدَ نُطْقِ الذَّالِ، وَهِيَ مُرَقَّقَةٌ بِعَكْسِ الظَّاءِ."
        ),
        LetterSeed(
            "ر", "raa", "رَاء", "رْـ (صَوْتُ الرَّاءِ)",
            "رَ", "رَسَّامٌ", "رُ", "رُمَّانٌ", "رِ", "رِيشَةٌ", "بَرْ", "بَرْقٌ",
            "رُمَّانٌ", "🍎", "رِيشَةٌ", "🪶",
            "تَخْرُجُ الرَّاءُ بِاهْتِزَازٍ لَطِيفٍ فِي طَرَفِ اللِّسَانِ."
        ),
        LetterSeed(
            "ز", "zaay", "زَاي", "زْـ (صَوْتُ الزَّايِ)",
            "زَ", "زَرَافَةٌ", "زُ", "زُهُورٌ", "زِ", "زِرٌّ", "مَزْ", "مَزْرَعَةٌ",
            "زَرَافَةٌ", "🦒", "زَهْرَةٌ", "🌸",
            "الزَّايُ لَهَا رَنِينٌ وَاضِحٌ، بِخِلَافِ الذَّالِ الَّتِي نُخْرِجُ فِيهَا طَرَفَ اللِّسَانِ."
        ),
        LetterSeed(
            "س", "seen", "سِين", "سْـ (صَوْتُ السِّينِ)",
            "سَ", "سَمَكَةٌ", "سُ", "سُلَحْفَاةٌ", "سِ", "سِتَارٌ", "جِسْ", "جِسْرٌ",
            "سَمَكَةٌ", "🐟", "سَيَّارَةٌ", "🚗",
            "السِّينُ حَرْفٌ مُرَقَّقٌ خَفِيفٌ يَخْتَلِفُ عَنِ الصَّادِ الْمُفَخَّمَةِ."
        ),
        LetterSeed(
            "ش", "sheen", "شِين", "شْـ (صَوْتُ الشِّينِ)",
            "شَ", "شَمْسٌ", "شُ", "شُرْطِيٌّ", "شِ", "شِتَاءٌ", "عُشْ", "عُشٌّ",
            "شَمْسٌ", "☀️", "شَجَرَةٌ", "🌳",
            "الشِّينُ صَوْتٌ مُتَفَشٍّ نَاعِمٌ مِنْ وَسَطِ اللِّسَانِ."
        ),
        LetterSeed(
            "ص", "saad", "صَاد", "صْـ (صَوْتُ الصَّادِ)",
            "صَ", "صَقْرٌ", "صُ", "صُنْدُوقٌ", "صِ", "صِينِيَّةٌ", "قَصْ", "قَصْرٌ",
            "صَقْرٌ", "🦅", "صَارُوخٌ", "🚀",
            "الصَّادُ حَرْفٌ مُفَخَّمٌ قَوِيٌّ يَمْلَأُ الْفَمَ، عَلَى عَكْسِ السِّينِ."
        ),
        LetterSeed(
            "ض", "daad", "ضَاد", "ضْـ (صَوْتُ الضَّادِ)",
            "ضَ", "ضَوْءٌ", "ضُ", "ضُيُوفٌ", "ضِ", "ضِفْدَعٌ", "بَيْ", "بَيْضٌ",
            "ضِفْدَعٌ", "🐸", "ضَوْءٌ", "💡",
            "الضَّادُ مُفَخَّمَةٌ قَوِيَّةٌ تَتَمَيَّزُ بِهَا اللُّغَةُ الْعَرَبِيَّةُ عَنِ الدَّالِ."
        ),
        LetterSeed(
            "ط", "taa_heavy", "طَاء", "طْـ (صَوْتُ الطَّاءِ)",
            "طَ", "طَيَّارَةٌ", "طُ", "طُيُورٌ", "طِ", "طِفْلٌ", "مَطْ", "مَطَرٌ",
            "طَيَّارَةٌ", "✈️", "طَبْلٌ", "🥁",
            "الطَّاءُ مُفَخَّمَةٌ قَوِيَّةٌ تَخْتَلِفُ فِي النُّطْقِ عَنِ التَّاءِ الْمُرَقَّقَةِ."
        ),
        LetterSeed(
            "ظ", "dhaa_heavy", "ظَاء", "ظْـ (صَوْتُ الظَّاءِ)",
            "ظَ", "ظَرْفٌ", "ظُ", "ظُفُرٌ", "ظِ", "ظِلٌّ", "عَظْ", "عَظْمٌ",
            "ظَبْيٌ", "🦌", "ظَرْفٌ", "✉️",
            "نُخْرِجُ طَرَفَ اللِّسَانِ مَعَ التَّفْخِيمِ فِي الظَّاءِ، بِعَكْسِ الذَّالِ الْمُرَقَّقَةِ."
        ),
        LetterSeed(
            "ع", "ayn", "عَيْن", "عْـ (صَوْتُ الْعَيْنِ)",
            "عَ", "عَيْنٌ", "عُ", "عُصْفُورٌ", "عِ", "عِنَبٌ", "لَعْ", "لُعْبَةٌ",
            "عُصْفُورٌ", "🐦", "عَسَلٌ", "🍯",
            "الْعَيْنُ تَخْرُجُ مِنْ وَسَطِ الْحَلْقِ بِوُضُوحٍ، لَا نَخْلِطُهَا مَعَ الْأَلِفِ الْمَهْمُوزَةِ."
        ),
        LetterSeed(
            "غ", "ghayn", "غَيْن", "غْـ (صَوْتُ الْغَيْنِ)",
            "غَ", "غَزَالٌ", "غُ", "غُرَابٌ", "غِ", "غِطَاءٌ", "مَغْ", "مَغْنَاطِيسٌ",
            "غَزَالٌ", "🦌", "غَيْمَةٌ", "☁️",
            "الْغَيْنُ حَرْفٌ مُفَخَّمٌ مِنْ أَعْلَى الْحَلْقِ يَخْتَلِفُ عَنِ الْخَاءِ."
        ),
        LetterSeed(
            "ف", "faa", "فَاء", "فْـ (صَوْتُ الْفَاءِ)",
            "فَ", "فَرَاشَةٌ", "فُ", "فُلْفُلٌ", "فِ", "فِيلٌ", "ضَفْ", "ضِفْدَعٌ",
            "فَرَاشَةٌ", "🦋", "فِيلٌ", "🐘",
            "تَخْرُجُ الْفَاءُ بِلُطْفٍ مِنْ بَاطِنِ الشَّفَةِ السُّفْلَى مَعَ الثَّنَايَا الْعُلْيَا."
        ),
        LetterSeed(
            "ق", "qaaf", "قَاف", "قْـ (صَوْتُ الْقَافِ)",
            "قَ", "قَلَمٌ", "قُ", "قُبَّعَةٌ", "قِ", "قِطَّةٌ", "صَقْ", "صَقْرٌ",
            "قِطَّةٌ", "🐱", "قَمَرٌ", "🌙",
            "الْقَافُ حَرْفٌ مُفَخَّمٌ عَمِيقٌ مِنْ أَقْصَى اللِّسَانِ، بِعَكْسِ الْكَافِ."
        ),
        LetterSeed(
            "ك", "kaaf", "كَاف", "كْـ (صَوْتُ الْكَافِ)",
            "كَ", "كَلْبٌ", "كُ", "كُرَةٌ", "كِ", "كِتَابٌ", "مَكْ", "مَكْتَبَةٌ",
            "كِتَابٌ", "📖", "كُرَةٌ", "⚽",
            "الْكَافُ حَرْفٌ مُرَقَّقٌ خَفِيفٌ يَخْتَلِفُ عَنِ الْقَافِ."
        ),
        LetterSeed(
            "ل", "laam", "لَام", "لْـ (صَوْتُ اللَّامِ)",
            "لَ", "لَيْمُونٌ", "لُ", "لُعْبَةٌ", "لِ", "لِسَانٌ", "قَلْ", "قَلْبٌ",
            "لَيْمُونٌ", "🍋", "لُعْبَةٌ", "🧸",
            "تَخْرُجُ اللَّامُ مِنْ أَدْنَى حَافَّةِ اللِّسَانِ بِسُهُولَةٍ."
        ),
        LetterSeed(
            "م", "meem", "مِيم", "مْـ (صَوْتُ الْمِيمِ)",
            "مَ", "مَوْزٌ", "مُ", "مُهَنْدِسٌ", "مِ", "مِقَصٌّ", "شَمْ", "شَمْسٌ",
            "مَوْزٌ", "🍌", "مِفْتَاحٌ", "🔑",
            "تَخْرُجُ الْمِيمُ بِانْطِبَاقِ الشَّفَتَيْنِ مَعَ غُنَّةٍ خَفِيفَةٍ."
        ),
        LetterSeed(
            "ن", "noon", "نُون", "نْـ (صَوْتُ النُّونِ)",
            "نَ", "نَحْلَةٌ", "نُ", "نُجُومٌ", "نِ", "نِمْرٌ", "عِنْ", "عِنَبٌ",
            "نَحْلَةٌ", "🐝", "نَجْمَةٌ", "⭐",
            "تَخْرُجُ النُّونُ مِنْ طَرَفِ اللِّسَانِ مَعَ غُنَّةٍ جَمِيلَةٍ."
        ),
        LetterSeed(
            "هـ", "haa_light", "هَاء", "هْـ (صَوْتُ الْهَاءِ)",
            "هَ", "هَدِيَّةٌ", "هُ", "هُدْهُدٌ", "هِ", "هِلَالٌ", "نَهْ", "نَهْرٌ",
            "هُدْهُدٌ", "🐦", "هِلَالٌ", "🌙",
            "الْهَاءُ خَفِيفَةٌ مِنْ أَقْصَى الْحَلْقِ، وَتَخْتَلِفُ عَنِ الْحَاءِ."
        ),
        LetterSeed(
            "و", "waaw", "وَاو", "وْـ (صَوْتُ الْوَاوِ)",
            "وَ", "وَرْدَةٌ", "وُ", "وُجُوهٌ", "وِ", "وِسَادَةٌ", "حَوْ", "حَوْضٌ",
            "وَرْدَةٌ", "🌹", "وَرَقَةٌ", "🍃",
            "تَخْرُجُ الْوَاوُ بِضَمِّ الشَّفَتَيْنِ إِلَى الْأَمَامِ."
        ),
        LetterSeed(
            "ي", "yaa", "يَاء", "يْـ (صَوْتُ الْيَاءِ)",
            "يَ", "يَدٌ", "يُ", "يُوسُفِيٌّ", "يِ", "يَنَابِيعُ", "بَيْ", "بَيْتٌ",
            "يَدٌ", "✋", "يَمَامَةٌ", "🕊️",
            "تَخْرُجُ الْيَاءُ مِنْ وَسَطِ اللِّسَانِ بِانْسِيَابٍ وَوُضُوحٍ."
        )
    )

    val letterBundles: List<LetterAudioBundle> = letterSeeds.map { seed ->
        LetterAudioBundle(
            letterChar = seed.char,
            slug = seed.slug,
            letterName = seed.name,
            nameClipId = "letter_${seed.slug}_name",
            isolatedClipId = "letter_${seed.slug}_isolated",
            fathaClipId = "letter_${seed.slug}_fatha",
            dammaClipId = "letter_${seed.slug}_damma",
            kasraClipId = "letter_${seed.slug}_kasra",
            sukunExampleClipId = "letter_${seed.slug}_sukun_example",
            sukunSyllableDisplay = "${seed.sukunSyllable} (${seed.sukunWord})",
            word1 = seed.word1,
            word1Emoji = seed.word1Emoji,
            word1ClipId = "letter_${seed.slug}_word_1",
            word2 = seed.word2,
            word2Emoji = seed.word2Emoji,
            word2ClipId = "letter_${seed.slug}_word_2",
            phoneticGuidanceNote = seed.note
        )
    }

    private val letterClips: List<AudioClipSpec> = letterSeeds.flatMap { seed ->
        listOf(
            AudioClipSpec(
                id = "letter_${seed.slug}_name",
                rawResourceName = "letter_${seed.slug}_name",
                category = AudioCategory.LETTER_NAME,
                channel = AudioChannel.INSTRUCTIONAL,
                arabicScriptWithTashkeel = "حَرْفُ ${seed.name}",
                phoneticNote = seed.note,
                linkedLetterChar = seed.char,
                expectedDurationMs = 1100L,
                isCriticalArticulation = true,
                priority = AudioPriority.P0,
                voiceType = AudioVoiceType.CHILD_FRIENDLY_INSTRUCTOR,
                pronunciationStyle = PronunciationStyle.CLEAR_EDUCATIONAL_MSA,
                readingSpeed = ReadingSpeed.SLOW_CHILD
            ),
            AudioClipSpec(
                id = "letter_${seed.slug}_isolated",
                rawResourceName = "letter_${seed.slug}_isolated",
                category = AudioCategory.LETTER_ISOLATED,
                channel = AudioChannel.INSTRUCTIONAL,
                arabicScriptWithTashkeel = seed.isolatedCue,
                phoneticNote = seed.note,
                linkedLetterChar = seed.char,
                expectedDurationMs = 1000L,
                isCriticalArticulation = true,
                priority = AudioPriority.P0,
                voiceType = AudioVoiceType.CHILD_FRIENDLY_INSTRUCTOR,
                pronunciationStyle = PronunciationStyle.ARTICULATION_CONTRAST,
                readingSpeed = ReadingSpeed.SLOW_CHILD
            ),
            AudioClipSpec(
                id = "letter_${seed.slug}_fatha",
                rawResourceName = "letter_${seed.slug}_fatha",
                category = AudioCategory.LETTER_HARAKAT,
                channel = AudioChannel.INSTRUCTIONAL,
                arabicScriptWithTashkeel = "${seed.fathaSyllable} ... ${seed.fathaWord}",
                linkedLetterChar = seed.char,
                expectedDurationMs = 1500L,
                isCriticalArticulation = true,
                priority = AudioPriority.P0,
                voiceType = AudioVoiceType.CHILD_FRIENDLY_INSTRUCTOR,
                pronunciationStyle = PronunciationStyle.ARTICULATION_CONTRAST,
                readingSpeed = ReadingSpeed.SLOW_CHILD
            ),
            AudioClipSpec(
                id = "letter_${seed.slug}_damma",
                rawResourceName = "letter_${seed.slug}_damma",
                category = AudioCategory.LETTER_HARAKAT,
                channel = AudioChannel.INSTRUCTIONAL,
                arabicScriptWithTashkeel = "${seed.dammaSyllable} ... ${seed.dammaWord}",
                linkedLetterChar = seed.char,
                expectedDurationMs = 1500L,
                isCriticalArticulation = true,
                priority = AudioPriority.P0,
                voiceType = AudioVoiceType.CHILD_FRIENDLY_INSTRUCTOR,
                pronunciationStyle = PronunciationStyle.ARTICULATION_CONTRAST,
                readingSpeed = ReadingSpeed.SLOW_CHILD
            ),
            AudioClipSpec(
                id = "letter_${seed.slug}_kasra",
                rawResourceName = "letter_${seed.slug}_kasra",
                category = AudioCategory.LETTER_HARAKAT,
                channel = AudioChannel.INSTRUCTIONAL,
                arabicScriptWithTashkeel = "${seed.kasraSyllable} ... ${seed.kasraWord}",
                linkedLetterChar = seed.char,
                expectedDurationMs = 1500L,
                isCriticalArticulation = true,
                priority = AudioPriority.P0,
                voiceType = AudioVoiceType.CHILD_FRIENDLY_INSTRUCTOR,
                pronunciationStyle = PronunciationStyle.ARTICULATION_CONTRAST,
                readingSpeed = ReadingSpeed.SLOW_CHILD
            ),
            AudioClipSpec(
                id = "letter_${seed.slug}_sukun_example",
                rawResourceName = "letter_${seed.slug}_sukun_example",
                category = AudioCategory.LETTER_SUKUN_EXAMPLE,
                channel = AudioChannel.INSTRUCTIONAL,
                arabicScriptWithTashkeel = "${seed.sukunSyllable} ... ${seed.sukunWord}",
                phoneticNote = "السُّكُونُ يُنْطَقُ دَائِمًا مَعَ حَرْفٍ مُتَحَرِّكٍ قَبْلَهُ وَلَا يُنْطَقُ وَحْدَهُ.",
                linkedLetterChar = seed.char,
                expectedDurationMs = 1600L,
                isCriticalArticulation = true,
                priority = AudioPriority.P0,
                voiceType = AudioVoiceType.CHILD_FRIENDLY_INSTRUCTOR,
                pronunciationStyle = PronunciationStyle.ARTICULATION_CONTRAST,
                readingSpeed = ReadingSpeed.SLOW_CHILD
            ),
            AudioClipSpec(
                id = "letter_${seed.slug}_word_1",
                rawResourceName = "letter_${seed.slug}_word_1",
                category = AudioCategory.WORD,
                channel = AudioChannel.INSTRUCTIONAL,
                arabicScriptWithTashkeel = seed.word1,
                linkedLetterChar = seed.char,
                expectedDurationMs = 1300L,
                isCriticalArticulation = true,
                priority = AudioPriority.P1,
                voiceType = AudioVoiceType.CHILD_FRIENDLY_INSTRUCTOR,
                pronunciationStyle = PronunciationStyle.CLEAR_EDUCATIONAL_MSA,
                readingSpeed = ReadingSpeed.SLOW_CHILD
            ),
            AudioClipSpec(
                id = "letter_${seed.slug}_word_2",
                rawResourceName = "letter_${seed.slug}_word_2",
                category = AudioCategory.WORD,
                channel = AudioChannel.INSTRUCTIONAL,
                arabicScriptWithTashkeel = seed.word2,
                linkedLetterChar = seed.char,
                expectedDurationMs = 1300L,
                isCriticalArticulation = true,
                priority = AudioPriority.P1,
                voiceType = AudioVoiceType.CHILD_FRIENDLY_INSTRUCTOR,
                pronunciationStyle = PronunciationStyle.CLEAR_EDUCATIONAL_MSA,
                readingSpeed = ReadingSpeed.SLOW_CHILD
            )
        )
    }

    private fun instructionClip(
        id: String,
        script: String,
        priority: AudioPriority = AudioPriority.P1,
        isCritical: Boolean = false
    ) = AudioClipSpec(
        id = id,
        rawResourceName = id,
        category = AudioCategory.INSTRUCTION,
        channel = AudioChannel.INSTRUCTIONAL,
        arabicScriptWithTashkeel = script,
        expectedDurationMs = 2000L,
        isCriticalArticulation = isCritical,
        priority = priority,
        voiceType = AudioVoiceType.CHILD_FRIENDLY_INSTRUCTOR,
        pronunciationStyle = PronunciationStyle.CLEAR_EDUCATIONAL_MSA,
        readingSpeed = ReadingSpeed.MODERATE_CLEAR
    )

    private fun gamePromptClip(
        id: String,
        channel: AudioChannel,
        script: String
    ) = AudioClipSpec(
        id = id,
        rawResourceName = id,
        category = AudioCategory.GAME_PROMPT,
        channel = channel,
        arabicScriptWithTashkeel = script,
        expectedDurationMs = 1900L,
        isCriticalArticulation = false,
        priority = AudioPriority.P2,
        voiceType = if (channel == AudioChannel.CHARACTER) AudioVoiceType.CHARACTER_ROBO else AudioVoiceType.CHILD_FRIENDLY_INSTRUCTOR,
        pronunciationStyle = if (channel == AudioChannel.CHARACTER) PronunciationStyle.GENTLE_COMPANION else PronunciationStyle.CLEAR_EDUCATIONAL_MSA,
        readingSpeed = ReadingSpeed.MODERATE_CLEAR
    )

    private fun characterClip(
        id: String,
        voiceType: AudioVoiceType,
        script: String
    ) = AudioClipSpec(
        id = id,
        rawResourceName = id,
        category = AudioCategory.ROBOT_FEEDBACK,
        channel = AudioChannel.CHARACTER,
        arabicScriptWithTashkeel = script,
        expectedDurationMs = 1800L,
        isCriticalArticulation = false,
        priority = AudioPriority.P2,
        voiceType = voiceType,
        pronunciationStyle = PronunciationStyle.GENTLE_COMPANION,
        readingSpeed = ReadingSpeed.MODERATE_CLEAR
    )

    private val supplementalEducationalClips: List<AudioClipSpec> = listOf(
        // Hamzah explicit educational clip (P0)
        AudioClipSpec(
            id = "hamzah_isolated",
            rawResourceName = "hamzah_isolated",
            category = AudioCategory.LETTER_ISOLATED,
            channel = AudioChannel.INSTRUCTIONAL,
            arabicScriptWithTashkeel = "الْهَمْزَةُ: ءَ ... ءُ ... إِ — مِثْلُ: سَمَاءٌ",
            phoneticNote = "الْهَمْزَةُ صَوْتٌ يَقْبَلُ الْحَرَكَاتِ، أَمَّا الْأَلِفُ الْمَمْدُودَةُ (ا) فَتُطِيلُ الْفَتْحَةَ.",
            isCriticalArticulation = true,
            priority = AudioPriority.P0,
            voiceType = AudioVoiceType.CHILD_FRIENDLY_INSTRUCTOR,
            pronunciationStyle = PronunciationStyle.ARTICULATION_CONTRAST,
            readingSpeed = ReadingSpeed.SLOW_CHILD
        ),
        // Shaddah clips (P0)
        AudioClipSpec("shaddah_baa", "shaddah_baa", AudioCategory.SHADDAH, AudioChannel.INSTRUCTIONAL, "بَّ — بَطَّةٌ (حَرْفٌ مُشَدَّدٌ)", linkedLetterChar = "ب", isCriticalArticulation = true, priority = AudioPriority.P0, pronunciationStyle = PronunciationStyle.ARTICULATION_CONTRAST),
        AudioClipSpec("shaddah_taa", "shaddah_taa", AudioCategory.SHADDAH, AudioChannel.INSTRUCTIONAL, "تَّ — سِتَّةٌ (حَرْفٌ مُشَدَّدٌ)", linkedLetterChar = "ت", isCriticalArticulation = true, priority = AudioPriority.P0, pronunciationStyle = PronunciationStyle.ARTICULATION_CONTRAST),
        AudioClipSpec("shaddah_raa", "shaddah_raa", AudioCategory.SHADDAH, AudioChannel.INSTRUCTIONAL, "رَّ — دَرَّاجَةٌ (حَرْفٌ مُشَدَّدٌ)", linkedLetterChar = "ر", isCriticalArticulation = true, priority = AudioPriority.P0, pronunciationStyle = PronunciationStyle.ARTICULATION_CONTRAST),
        // Tanween clips (P0)
        AudioClipSpec("tanween_fath", "tanween_fath", AudioCategory.TANWEEN, AudioChannel.INSTRUCTIONAL, "بًا ... أَسَدًا (تَنْوِينُ الْفَتْحِ)", isCriticalArticulation = true, priority = AudioPriority.P0, pronunciationStyle = PronunciationStyle.ARTICULATION_CONTRAST),
        AudioClipSpec("tanween_damm", "tanween_damm", AudioCategory.TANWEEN, AudioChannel.INSTRUCTIONAL, "بٌ ... بَابٌ (تَنْوِينُ الضَّمِّ)", isCriticalArticulation = true, priority = AudioPriority.P0, pronunciationStyle = PronunciationStyle.ARTICULATION_CONTRAST),
        AudioClipSpec("tanween_kasr", "tanween_kasr", AudioCategory.TANWEEN, AudioChannel.INSTRUCTIONAL, "بٍ ... كِتَابٍ (تَنْوِينُ الْكَسْرِ)", isCriticalArticulation = true, priority = AudioPriority.P0, pronunciationStyle = PronunciationStyle.ARTICULATION_CONTRAST),
        // Madd base clips (P0)
        AudioClipSpec("madd_alif_baa", "madd_alif_baa", AudioCategory.MADD, AudioChannel.INSTRUCTIONAL, "بَا ... بَابٌ (مَدٌّ بِالْأَلِفِ)", linkedLetterChar = "ب", isCriticalArticulation = true, priority = AudioPriority.P0, pronunciationStyle = PronunciationStyle.ARTICULATION_CONTRAST),
        AudioClipSpec("madd_waw_baa", "madd_waw_baa", AudioCategory.MADD, AudioChannel.INSTRUCTIONAL, "بُو ... بُومَةٌ (مَدٌّ بِالْوَاوِ)", linkedLetterChar = "ب", isCriticalArticulation = true, priority = AudioPriority.P0, pronunciationStyle = PronunciationStyle.ARTICULATION_CONTRAST),
        AudioClipSpec("madd_yaa_baa", "madd_yaa_baa", AudioCategory.MADD, AudioChannel.INSTRUCTIONAL, "بِي ... طَبِيبٌ (مَدٌّ بِالْيَاءِ)", linkedLetterChar = "ب", isCriticalArticulation = true, priority = AudioPriority.P0, pronunciationStyle = PronunciationStyle.ARTICULATION_CONTRAST),
        // Key syllables (P0)
        AudioClipSpec("syllable_ka_ta_ba", "syllable_ka_ta_ba", AudioCategory.SYLLABLE, AudioChannel.INSTRUCTIONAL, "كَـ ... تَـ ... بَ ... كَتَبَ", isCriticalArticulation = true, priority = AudioPriority.P0, pronunciationStyle = PronunciationStyle.ARTICULATION_CONTRAST),
        AudioClipSpec("syllable_ba_ta", "syllable_ba_ta", AudioCategory.SYLLABLE, AudioChannel.INSTRUCTIONAL, "بَـ ... طَّـ ... ةٌ ... بَطَّةٌ", isCriticalArticulation = true, priority = AudioPriority.P0, pronunciationStyle = PronunciationStyle.ARTICULATION_CONTRAST),
        // Screen instructions (P1) & tracing stage guides (P2)
        instructionClip("instruction_home", "أَهْلًا بِكَ فِي حُرُوفِي! اخْتَرْ عَالَمًا لِتَبْدَأَ."),
        instructionClip("instruction_choose_letter", "اضْغَطْ عَلَى الْحَرْفِ لِتَسْمَعَ اسْمَهُ وَصَوْتَهُ."),
        instructionClip("instruction_start_tracing", "تَتَبَّعِ الْمَسَارَ بِإِصْبَعِكَ مِنَ النُّقْطَةِ الْخَضْرَاءِ."),
        instructionClip("tracing_stage_full", "الْمَرْحَلَةُ الْأُولَى: تَتَبَّعْ فَوْقَ الدَّلِيلِ الْكَامِلِ بِبُطْءٍ.", priority = AudioPriority.P2),
        instructionClip("tracing_stage_partial", "الْمَرْحَلَةُ الثَّانِيَةُ: نِقَاطٌ مُتَقَطِّعَةٌ، أَنْتَ تَتَحَسَّنُ!", priority = AudioPriority.P2),
        instructionClip("tracing_stage_free", "الْمَرْحَلَةُ الثَّالِثَةُ: اكْتُبِ الْحَرْفَ بِنَفْسِكَ بِحُرِّيَّةٍ!", priority = AudioPriority.P2),
        instructionClip("instruction_harakat_valley", "اخْتَرِ الْحَرَكَةَ لِتَسْمَعَ كَيْفَ يَتَغَيَّرُ صَوْتُ الْحَرْفِ."),
        instructionClip("instruction_words_forest", "اضْغَطْ عَلَى أَيِّ صُورَةٍ لِتَسْمَعَ نُطْقَ الْكَلِمَةِ."),
        instructionClip("instruction_pronunciation_studio", "اسْتَمِعْ جَيِّدًا لِاسْمِ الْحَرْفِ وَأَصْوَاتِهِ مَعَ الْحَرَكَاتِ، ثُمَّ رَدِّدْهُ بِهُدُوءٍ."),
        instructionClip("instruction_phonetic_quiz", "اسْتَمِعْ إِلَى الصَّوْتِ جَيِّدًا ثُمَّ اخْتَرِ الْإِجَابَةَ الصَّحِيحَةَ."),
        instructionClip("instruction_games_hub", "اخْتَرْ لُعْبَتَكَ الْمُفَضَّلَةَ وَاسْتَمْتِعْ بِالتَّعَلُّمِ."),
        // Game prompts (P2)
        gamePromptClip("instruction_car_racing", AudioChannel.INSTRUCTIONAL, "اسْتَمِعْ لِلْحَرْفِ وَوَجِّهِ السَّيَّارَةَ إِلَى مَسَارِهِ."),
        gamePromptClip("instruction_balloon_pop", AudioChannel.INSTRUCTIONAL, "فَرْقِعِ الْبَالُونَ الَّذِي يَحْمِلُ الْحَرْفَ الَّذِي تَسْمَعُهُ."),
        gamePromptClip("instruction_word_train", AudioChannel.INSTRUCTIONAL, "رَتِّبْ حُرُوفَ الْكَلِمَةِ فِي عَرَبَاتِ الْقِطَارِ."),
        gamePromptClip("instruction_letter_adventure", AudioChannel.INSTRUCTIONAL, "حَرِّكِ الْبَطَلَ وَاقْفِزْ لِتَجْمَعَ الْحَرْفَ الصَّحِيحَ وَتَفْتَحَ الْجِسْرَ."),
        gamePromptClip("instruction_little_supermarket", AudioChannel.INSTRUCTIONAL, "اسْتَمِعْ لِطَلَبِ السُّوبَر مَارْكِت وَضَعِ الْمُنْتَجَاتِ الصَّحِيحَةَ فِي الْعَرَبَةِ."),
        gamePromptClip("instruction_space_adventure", AudioChannel.INSTRUCTIONAL, "حَرِّكِ الْمَرْكَبَةَ الْفَضَائِيَّةَ وَاجْمَعِ النَّجْمَةَ الَّتِي تَحْمِلُ الْإِجَابَةَ الصَّحِيحَةَ."),
        gamePromptClip("instruction_supermarket_checkout", AudioChannel.CHARACTER, "مُمْتَازٌ! اتَّجَهَتِ الْعَرَبَةُ إِلَى صُنْدُوقِ الدَّفْعِ!"),
        gamePromptClip("instruction_space_portal", AudioChannel.CHARACTER, "فُتِحَتِ الْبَوَّابَةُ الْفَضَائِيَّةُ إِلَى الْكَوْكَبِ التَّالِي!"),
        gamePromptClip("instruction_adventure_gate", AudioChannel.CHARACTER, "أَحْسَنْتَ! فُتِحَ الْجِسْرُ وَالْبَوَّابَةُ السِّحْرِيَّةُ!"),
        gamePromptClip("instruction_animal_rescue", AudioChannel.INSTRUCTIONAL, "هَيَّا نُسَاعِدُ الْحَيَوَانَاتِ اللَّطِيفَةَ! اسْمَعِ الْقِصَّةَ وَحُلَّ الْمُهِمَّةَ."),
        gamePromptClip("instruction_help_the_animal", AudioChannel.CHARACTER, "شُكْرًا لَكَ! سَعِدَ الْحَيَوَانُ اللَّطِيفُ بِمُسَاعَدَتِكَ!"),
        gamePromptClip("instruction_magic_memory", AudioChannel.INSTRUCTIONAL, "اقْلِبِ الْبِطَاقَاتِ السِّحْرِيَّةَ وَطَابِقِ الْحُرُوفَ وَالصُّوَرَ وَالْأَصْوَاتَ."),
        gamePromptClip("instruction_match_the_cards", AudioChannel.CHARACTER, "أَحْسَنْتَ! تَذَكَّرْتَ أَمَاكِنَ الْبِطَاقَاتِ وَأَتْقَنْتَ الْحَرْفَ!"),
        gamePromptClip("instruction_letter_fishing", AudioChannel.INSTRUCTIONAL, "أَلْقِ الصَّنَّارَةَ فِي الْبُحَيْرَةِ وَاصْطَدِ السَّمَكَةَ الصَّحِيحَةَ."),
        gamePromptClip("instruction_catch_the_letter", AudioChannel.CHARACTER, "صَيْدٌ رَائِعٌ! أَمْسَكْتَ السَّمَكَةَ الصَّحِيحَةَ!"),
        gamePromptClip("instruction_city_builder", AudioChannel.INSTRUCTIONAL, "أَهْلًا بِكَ فِي مَدِينَتِكَ! أَكْمِلِ التَّحَدِّيَاتِ وَابْنِ الْمَدِينَةَ."),
        gamePromptClip("instruction_city_unlock", AudioChannel.CHARACTER, "رَائِعٌ! أَضَفْتَ عُنْصُرًا جَدِيدًا إِلَى مَدِينَتِكَ!"),
        gamePromptClip("instruction_ice_cream_shop", AudioChannel.INSTRUCTIONAL, "مَرْحَبًا فِي مَتْجَرِ الْآيْس كْرِيمِ! اسْمَعْ طَلَبَ الزَّبُونِ وَحَضِّرْهُ بِإِتْقَانٍ."),
        gamePromptClip("instruction_ice_cream_serve", AudioChannel.CHARACTER, "يَمِي! طَلَبٌ لَذِيذٌ وَصَحِيحٌ مِئَةً بِالْمِئَةِ!"),
        gamePromptClip("instruction_robot_lab", AudioChannel.INSTRUCTIONAL, "مَرْحَبًا فِي مُخْتَبَرِ الرُّوبُوتِ! رَكِّبِ الْأَجْزَاءَ وَاشْحَنِ الْبَطَّارِيَّةَ بِالْحُرُوفِ."),
        gamePromptClip("instruction_robot_power_up", AudioChannel.CHARACTER, "بِيب بُوب! عَمِلَ الرُّوبُوتُ بِنَجَاحٍ وَيَرْقُصُ فَرَحًا!"),
        // Story screen instructions (P1)
        instructionClip("instruction_stories_castle", "مَرْحَبًا بِكَ فِي مَكْتَبَةِ الْقِصَصِ السِّحْرِيَّةِ! اخْتَرْ قِصَّةً لِتَقْرَأَ وَتَسْتَمْتِعَ."),
        instructionClip("instruction_story_read_to_me", "وَضْعُ اقْرَأْ لِي: اسْتَمِعْ إِلَى الْقِصَّةِ وَتَأَمَّلِ الصُّوَرَ."),
        instructionClip("instruction_story_read_with_me", "وَضْعُ اقْرَأْ مَعِي: اقْرَأْ بِهُدُوءٍ، وَاضْغَطْ عَلَى أَيِّ كَلِمَةٍ لِتَسْمَعَ نُطْقَهَا."),
        instructionClip("instruction_story_read_myself", "وَضْعُ أَقْرَأُ بِنَفْسِي: اقْرَأِ الصَّفْحَةَ بِنَفْسِكَ ثُمَّ أَجِبْ عَنِ الْأَسْئِلَةِ!"),
        instructionClip("instruction_story_comprehension", "هَيَّا نَتَأَكَّدُ مِنْ فَهْمِ الْقِصَّةِ بِأَسْئِلَةٍ مُمْتِعَةٍ!"),
        // Companion greetings & gentle feedback (P2)
        characterClip("companion_boy_zaid", AudioVoiceType.CHARACTER_ZAID, "مَرْحَبًا! أَنَا آدَم، هَيَّا نَبْدَأُ رِحْلَتَنَا الْمُمْتِعَة فِي تَعَلُّمِ الْحُرُوفِ!"),
        characterClip("companion_girl_sarah", AudioVoiceType.CHARACTER_SARAH, "أَهْلًا بِكَ يَا صَدِيقِي! أَنَا سَارَة، سَنَتَعَلَّمُ الْقِرَاءَةَ وَالْكِتَابَةَ مَعًا!"),
        characterClip("companion_robot_robo", AudioVoiceType.CHARACTER_ROBO, "بِيبْ بُوبْ! أَنَا رَوْبُو، مُسْتَعِدٌّ لِمُسَاعَدَتِكَ فِي حَلِّ كُلِّ الْأَلْعَابِ!"),
        characterClip("feedback_try_again", AudioVoiceType.CHARACTER_ROBO, "حَاوِلْ مَرَّةً أُخْرَى، أَنْتَ تَتَقَدَّمُ فِي كُلِّ مُحَاوَلَةٍ!"),
        characterClip("feedback_excellent", AudioVoiceType.CHARACTER_ROBO, "مُمْتَازٌ يَا بَطَلُ! إِجَابَةٌ صَحِيحَةٌ وَجَمِيلَةٌ!"),
        characterClip("feedback_listen_carefully", AudioVoiceType.CHARACTER_ROBO, "اضْغَطْ عَلَى السَّمَّاعَةِ لِتَسْمَعَ الصَّوْتَ مَرَّةً أُخْرَى!"),
        characterClip("feedback_star_earned", AudioVoiceType.CHARACTER_ROBO, "رَائِعٌ! أَضَفْتَ نَجْمَةً جَدِيدَةً إِلَى مَجْمُوعَتِكَ!"),
        // Reading Castle prompt (P1) & room prompts (P0 for listening contrast rooms, P1 otherwise)
        instructionClip("instruction_reading_castle", "مَرْحَبًا بِكَ فِي قَلْعَةِ الْقِرَاءَةِ! اخْتَرْ غُرْفَةً لِنَتَعَلَّمَ الْقِرَاءَةَ خُطْوَةً بِخُطْوَةٍ.")
    ) + ReadingRoomId.values().map { room ->
        val isCriticalRoom = room == ReadingRoomId.HARAKAT_ROOM || room == ReadingRoomId.MADD_ROOM
        AudioClipSpec(
            id = room.roomAudioClipId,
            rawResourceName = room.roomAudioClipId,
            category = AudioCategory.INSTRUCTION,
            channel = AudioChannel.INSTRUCTIONAL,
            arabicScriptWithTashkeel = "${room.titleAr}: ${room.subtitleAr}",
            expectedDurationMs = 2000L,
            isCriticalArticulation = isCriticalRoom,
            priority = if (isCriticalRoom) AudioPriority.P0 else AudioPriority.P1,
            voiceType = AudioVoiceType.CHILD_FRIENDLY_INSTRUCTOR,
            pronunciationStyle = PronunciationStyle.CLEAR_EDUCATIONAL_MSA,
            readingSpeed = ReadingSpeed.MODERATE_CLEAR
        )
    }

    private val baseClips: List<AudioClipSpec> = letterClips + supplementalEducationalClips

    private val baseClipIds: Set<String> = baseClips.map { it.id }.toSet()

    private val readingMaddAndSyllableClips: List<AudioClipSpec> = buildList {
        ArabicSyllableCatalog.maddPairs.forEach { pair ->
            if (pair.audioLongClipId !in baseClipIds) {
                add(
                    AudioClipSpec(
                        id = pair.audioLongClipId,
                        rawResourceName = pair.audioLongClipId,
                        category = AudioCategory.MADD,
                        channel = AudioChannel.INSTRUCTIONAL,
                        arabicScriptWithTashkeel = "${pair.shortSyllable} ... ${pair.longSyllable} ... ${pair.exampleWord}",
                        phoneticNote = pair.maddKind.ruleAr,
                        linkedLetterChar = pair.baseLetterChar,
                        expectedDurationMs = 1700L,
                        isCriticalArticulation = true,
                        priority = AudioPriority.P0,
                        voiceType = AudioVoiceType.CHILD_FRIENDLY_INSTRUCTOR,
                        pronunciationStyle = PronunciationStyle.ARTICULATION_CONTRAST,
                        readingSpeed = ReadingSpeed.SLOW_CHILD
                    )
                )
            }
        }
        ArabicSyllableCatalog.allLessons.forEach { lesson ->
            add(
                AudioClipSpec(
                    id = lesson.audioClipId,
                    rawResourceName = lesson.audioClipId,
                    category = AudioCategory.SYLLABLE,
                    channel = AudioChannel.INSTRUCTIONAL,
                    arabicScriptWithTashkeel = "${lesson.syllablesRightToLeft.joinToString(" ... ")} ... ${lesson.word}",
                    phoneticNote = lesson.ruleNoteAr,
                    linkedLetterChar = lesson.targetLetterChar,
                    expectedDurationMs = 1900L,
                    isCriticalArticulation = true,
                    priority = AudioPriority.P0,
                    voiceType = AudioVoiceType.CHILD_FRIENDLY_INSTRUCTOR,
                    pronunciationStyle = PronunciationStyle.ARTICULATION_CONTRAST,
                    readingSpeed = ReadingSpeed.SLOW_CHILD
                )
            )
        }
    }.distinctBy { it.id }

    private val readingSentenceClips: List<AudioClipSpec> =
        ArabicSentenceCatalog.allSentences.map { sent ->
            AudioClipSpec(
                id = sent.audioClipId,
                rawResourceName = sent.audioClipId,
                category = AudioCategory.SENTENCE,
                channel = AudioChannel.INSTRUCTIONAL,
                arabicScriptWithTashkeel = sent.text,
                phoneticNote = "مُسْتَوَى ${sent.level}",
                linkedLetterChar = sent.prerequisiteLetterChars.firstOrNull(),
                expectedDurationMs = 2400L,
                isCriticalArticulation = false,
                priority = AudioPriority.P1,
                voiceType = AudioVoiceType.CHILD_FRIENDLY_INSTRUCTOR,
                pronunciationStyle = PronunciationStyle.CLEAR_EDUCATIONAL_MSA,
                readingSpeed = ReadingSpeed.MODERATE_CLEAR
            )
        }

    private val readingComprehensionClips: List<AudioClipSpec> =
        ReadingComprehensionCatalog.allChallenges.map { comp ->
            AudioClipSpec(
                id = comp.audioClipId,
                rawResourceName = comp.audioClipId,
                category = AudioCategory.SENTENCE,
                channel = AudioChannel.INSTRUCTIONAL,
                arabicScriptWithTashkeel = comp.spokenPromptAr,
                phoneticNote = comp.category.titleAr,
                expectedDurationMs = 2400L,
                isCriticalArticulation = false,
                priority = AudioPriority.P1,
                voiceType = AudioVoiceType.CHILD_FRIENDLY_INSTRUCTOR,
                pronunciationStyle = PronunciationStyle.CLEAR_EDUCATIONAL_MSA,
                readingSpeed = ReadingSpeed.MODERATE_CLEAR
            )
        }

    private val storyLibraryClips: List<AudioClipSpec> = buildList {
        ArabicStoryCatalog.allStories.forEach { story ->
            add(
                AudioClipSpec(
                    id = story.coverAudioClipId,
                    rawResourceName = story.coverAudioClipId,
                    category = AudioCategory.STORY,
                    channel = AudioChannel.INSTRUCTIONAL,
                    arabicScriptWithTashkeel = story.titleAr,
                    phoneticNote = story.level.titleAr,
                    linkedLetterChar = story.prerequisiteLetters.firstOrNull(),
                    expectedDurationMs = 1800L,
                    isCriticalArticulation = false,
                    priority = AudioPriority.P1,
                    voiceType = AudioVoiceType.YOUNG_STORYTELLER,
                    pronunciationStyle = PronunciationStyle.EXPRESSIVE_STORYTELLING,
                    readingSpeed = ReadingSpeed.MODERATE_CLEAR
                )
            )
            story.pages.forEach { p ->
                add(
                    AudioClipSpec(
                        id = p.audioClipId,
                        rawResourceName = p.audioClipId,
                        category = AudioCategory.STORY,
                        channel = AudioChannel.INSTRUCTIONAL,
                        arabicScriptWithTashkeel = p.textAr,
                        phoneticNote = "${story.titleAr} - صَفْحَةُ ${p.pageNumber}",
                        linkedLetterChar = p.sceneSpec.focusLetterChar,
                        expectedDurationMs = 3200L,
                        isCriticalArticulation = false,
                        priority = AudioPriority.P1,
                        voiceType = AudioVoiceType.YOUNG_STORYTELLER,
                        pronunciationStyle = PronunciationStyle.EXPRESSIVE_STORYTELLING,
                        readingSpeed = ReadingSpeed.MODERATE_CLEAR
                    )
                )
            }
            story.questions.forEach { q ->
                add(
                    AudioClipSpec(
                        id = q.audioClipId,
                        rawResourceName = q.audioClipId,
                        category = AudioCategory.STORY,
                        channel = AudioChannel.INSTRUCTIONAL,
                        arabicScriptWithTashkeel = q.promptAr,
                        phoneticNote = q.type.labelAr,
                        expectedDurationMs = 2400L,
                        isCriticalArticulation = false,
                        priority = AudioPriority.P1,
                        voiceType = AudioVoiceType.YOUNG_STORYTELLER,
                        pronunciationStyle = PronunciationStyle.EXPRESSIVE_STORYTELLING,
                        readingSpeed = ReadingSpeed.MODERATE_CLEAR
                    )
                )
            }
        }
    }

    private val readingAndBaseIds: Set<String> =
        baseClipIds +
            readingMaddAndSyllableClips.map { it.id } +
            readingSentenceClips.map { it.id } +
            readingComprehensionClips.map { it.id } +
            storyLibraryClips.map { it.id }

    private val vocabularyClips: List<AudioClipSpec> =
        ArabicVocabularyCatalog.allWords
            .filter { it.audioClipId !in readingAndBaseIds }
            .distinctBy { it.audioClipId }
            .map { entry ->
                AudioClipSpec(
                    id = entry.audioClipId,
                    rawResourceName = entry.audioClipId,
                    category = AudioCategory.WORD,
                    channel = AudioChannel.INSTRUCTIONAL,
                    arabicScriptWithTashkeel = entry.word,
                    phoneticNote = entry.category.titleAr,
                    linkedLetterChar = entry.primaryLetter,
                    expectedDurationMs = 1300L,
                    isCriticalArticulation = false,
                    priority = AudioPriority.P1,
                    voiceType = AudioVoiceType.CHILD_FRIENDLY_INSTRUCTOR,
                    pronunciationStyle = PronunciationStyle.CLEAR_EDUCATIONAL_MSA,
                    readingSpeed = ReadingSpeed.SLOW_CHILD
                )
            }

    private val outerPunctuationRegex = Regex("^[\\s،.!؟:؛\"«»()\\[\\]\\-—…]+|[\\s،.!؟:؛\"«»()\\[\\]\\-—…]+$")
    private val diacriticsRegex = Regex("[\\u064B-\\u065F\\u0670\\u0640]")

    internal fun cleanWordDisplay(raw: String): String =
        raw.replace(outerPunctuationRegex, "").trim()

    internal fun stripArabicDiacritics(raw: String): String =
        cleanWordDisplay(raw)
            .replace(diacriticsRegex, "")
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ى', 'ي')

    private val wordClipIndexResult: Pair<List<AudioClipSpec>, Pair<Map<String, String>, Map<String, String>>> = run {
        val exactMap = LinkedHashMap<String, String>()
        val strippedMap = LinkedHashMap<String, String>()
        (letterClips.filter { it.category == AudioCategory.WORD } + vocabularyClips).forEach { clip ->
            val cleaned = cleanWordDisplay(clip.arabicScriptWithTashkeel)
            if (cleaned.isNotBlank()) {
                exactMap.putIfAbsent(cleaned, clip.id)
                strippedMap.putIfAbsent(stripArabicDiacritics(cleaned), clip.id)
            }
        }
        val extraStoryWords = mutableListOf<AudioClipSpec>()
        var nextIndex = 1
        ArabicStoryCatalog.allStories.forEach { story ->
            story.pages.forEach { p ->
                p.tappableWords.forEach { rawWord ->
                    val cleaned = cleanWordDisplay(rawWord)
                    if (cleaned.isNotBlank() && cleaned !in exactMap) {
                        val id = "story_word_%03d".format(Locale.US, nextIndex++)
                        extraStoryWords.add(
                            AudioClipSpec(
                                id = id,
                                rawResourceName = id,
                                category = AudioCategory.WORD,
                                channel = AudioChannel.INSTRUCTIONAL,
                                arabicScriptWithTashkeel = cleaned,
                                phoneticNote = "كَلِمَةٌ مِنْ مَكْتَبَةِ الْقِصَصِ",
                                linkedLetterChar = p.sceneSpec.focusLetterChar,
                                expectedDurationMs = 1200L,
                                isCriticalArticulation = false,
                                priority = AudioPriority.P1,
                                voiceType = AudioVoiceType.YOUNG_STORYTELLER,
                                pronunciationStyle = PronunciationStyle.CLEAR_EDUCATIONAL_MSA,
                                readingSpeed = ReadingSpeed.SLOW_CHILD
                            )
                        )
                        exactMap[cleaned] = id
                        strippedMap.putIfAbsent(stripArabicDiacritics(cleaned), id)
                    }
                }
            }
        }
        Triple(extraStoryWords, exactMap.toMap(), strippedMap.toMap()).let { (list, ex, st) ->
            list to (ex to st)
        }
    }

    private val storyWordClips: List<AudioClipSpec> = wordClipIndexResult.first
    private val exactWordToClipId: Map<String, String> = wordClipIndexResult.second.first
    private val strippedWordToClipId: Map<String, String> = wordClipIndexResult.second.second

    private fun sfxLabelAr(type: SoundEffectType): String = when (type) {
        SoundEffectType.CLICK -> "نَقْرَةُ زِرٍّ لَطِيفَةٌ"
        SoundEffectType.NAVIGATE -> "صَوْتُ انْتِقَالٍ نَاعِمٌ"
        SoundEffectType.STAR_EARNED -> "صَوْتُ كَسْبِ نَجْمَةٍ"
        SoundEffectType.STAGE_COMPLETE -> "صَوْتُ إِتْمَامِ مَرْحَلَةٍ"
        SoundEffectType.CORRECT -> "صَوْتُ إِجَابَةٍ صَحِيحَةٍ"
        SoundEffectType.HINT -> "صَوْتُ تَلْمِيحٍ مُشَجِّعٍ"
        SoundEffectType.JUMP -> "صَوْتُ قَفْزَةٍ مَرِحَةٍ"
        SoundEffectType.BALLOON_POP -> "فَرْقَعَةُ بَالُونٍ نَاعِمَةٌ"
        SoundEffectType.CAR_ENGINE -> "صَوْتُ سَيَّارَةٍ لَطِيفَةٍ"
        SoundEffectType.TRAIN_CHUG -> "صَوْتُ قِطَارِ الْكَلِمَاتِ"
        SoundEffectType.CELEBRATION -> "نَغْمَةُ احْتِفَالٍ دَافِئَةٌ"
        SoundEffectType.GENTLE_RETRY -> "إِيقَاعٌ خَشَبِيٌّ دَافِئٌ لِلْمُحَاوَلَةِ"
        SoundEffectType.CARD_FLIP -> "قَلْبُ بِطَاقَةٍ سِحْرِيَّةٍ"
        SoundEffectType.WATER_SPLASH -> "تَنَاثُرُ مَاءٍ لَطِيفٌ"
        SoundEffectType.WOOD_SNAP -> "تَرْكِيبُ قِطْعَةٍ خَشَبِيَّةٍ"
        SoundEffectType.DOOR_OPEN -> "فَتْحُ بَابِ الْمَكْتَبَةِ"
        SoundEffectType.ANIMAL_HAPPY -> "نَغْمَةُ فَرَحِ الْحَيَوَانِ"
        SoundEffectType.BUILD_PLACE -> "وَضْعُ مَبْنًى فِي الْمَدِينَةِ"
        SoundEffectType.TREE_PLANT -> "غَرْسُ شَجَرَةٍ جَدِيدَةٍ"
        SoundEffectType.SCOOP_PLOP -> "وَضْعُ كُرَةِ آيْس كْرِيم"
        SoundEffectType.TOPPING_SPARKLE -> "لَمْعَةُ تَزْيِينٍ جَمِيلَةٌ"
        SoundEffectType.ROBOT_PART_SNAP -> "تَرْكِيبُ قِطْعَةِ الرُّوبُوتِ"
        SoundEffectType.ROBOT_POWER_UP -> "تَشْغِيلُ الرُّوبُوتِ بِفَرَحٍ"
    }

    private fun sfxDurationMs(type: SoundEffectType): Long = when (type) {
        SoundEffectType.CLICK -> 80L
        SoundEffectType.NAVIGATE -> 100L
        SoundEffectType.CARD_FLIP -> 110L
        SoundEffectType.WOOD_SNAP, SoundEffectType.ROBOT_PART_SNAP -> 130L
        SoundEffectType.BALLOON_POP -> 140L
        SoundEffectType.HINT, SoundEffectType.SCOOP_PLOP, SoundEffectType.TOPPING_SPARKLE -> 160L
        SoundEffectType.JUMP, SoundEffectType.BUILD_PLACE, SoundEffectType.TREE_PLANT -> 180L
        SoundEffectType.GENTLE_RETRY, SoundEffectType.CAR_ENGINE -> 200L
        SoundEffectType.WATER_SPLASH, SoundEffectType.DOOR_OPEN -> 220L
        SoundEffectType.TRAIN_CHUG -> 240L
        SoundEffectType.CORRECT, SoundEffectType.ANIMAL_HAPPY, SoundEffectType.STAR_EARNED -> 280L
        SoundEffectType.ROBOT_POWER_UP -> 360L
        SoundEffectType.STAGE_COMPLETE, SoundEffectType.CELEBRATION -> 480L
    }

    fun rawNameForSfx(type: SoundEffectType): String = "sfx_${type.name.lowercase(Locale.ROOT)}"

    const val AMBIENT_MUSIC_CLIP_ID = "music_calm_ambient"

    private val sfxAndMusicClips: List<AudioClipSpec> = SoundEffectType.values().map { type ->
        val rawName = rawNameForSfx(type)
        AudioClipSpec(
            id = rawName,
            rawResourceName = rawName,
            category = AudioCategory.SFX,
            channel = AudioChannel.SFX,
            arabicScriptWithTashkeel = sfxLabelAr(type),
            phoneticNote = "مُؤَثِّرٌ صَوْتِيٌّ اصْلِيٌّ لَطِيفٌ لِلْأَطْفَالِ",
            expectedDurationMs = sfxDurationMs(type),
            isCriticalArticulation = false,
            priority = AudioPriority.P3,
            voiceType = AudioVoiceType.SYNTH_INSTRUMENT,
            pronunciationStyle = PronunciationStyle.NON_SPEECH_AUDIO,
            readingSpeed = ReadingSpeed.NORMAL,
            license = "Original procedural synthesis (CC0 / Huroofi)"
        )
    } + AudioClipSpec(
        id = AMBIENT_MUSIC_CLIP_ID,
        rawResourceName = AMBIENT_MUSIC_CLIP_ID,
        category = AudioCategory.MUSIC,
        channel = AudioChannel.MUSIC,
        arabicScriptWithTashkeel = "مُوسِيقَى خَلْفِيَّةٌ هَادِئَةٌ لِلتَّعَلُّمِ",
        phoneticNote = "مَقْطَعٌ مُوسِيقِيٌّ هَادِئٌ قَابِلٌ لِلتَّكْرَارِ بِدُونِ انْقِطَاعٍ",
        expectedDurationMs = 16000L,
        isCriticalArticulation = false,
        priority = AudioPriority.P3,
        voiceType = AudioVoiceType.SYNTH_INSTRUMENT,
        pronunciationStyle = PronunciationStyle.NON_SPEECH_AUDIO,
        readingSpeed = ReadingSpeed.NORMAL,
        license = "Original procedural synthesis (CC0 / Huroofi)"
    )

    val allClips: List<AudioClipSpec> =
        (baseClips +
            readingMaddAndSyllableClips +
            readingSentenceClips +
            readingComprehensionClips +
            storyLibraryClips +
            vocabularyClips +
            storyWordClips +
            sfxAndMusicClips)
            .distinctBy { it.id }

    private val clipsById: Map<String, AudioClipSpec> = allClips.associateBy { it.id }

    private val bundlesByChar: Map<String, LetterAudioBundle> = letterBundles.associateBy { it.letterChar }

    val auditoryConfusionGroups: List<AuditoryConfusionGroup> = listOf(
        AuditoryConfusionGroup("pair_seen_saad", "س / ص", listOf("س", "ص"), "السِّينُ رَقِيقَةٌ وَالصَّادُ مُفَخَّمَةٌ قَوِيَّةٌ"),
        AuditoryConfusionGroup("pair_taa_taa_heavy", "ت / ط", listOf("ت", "ط"), "التَّاءُ خَفِيفَةٌ وَالطَّاءُ مُفَخَّمَةٌ"),
        AuditoryConfusionGroup("pair_daal_daad", "د / ض", listOf("د", "ض"), "الدَّالُ رَقِيقَةٌ وَالضَّادُ مُفَخَّمَةٌ"),
        AuditoryConfusionGroup("pair_dhaal_dhaa_heavy", "ذ / ظ", listOf("ذ", "ظ"), "الذَّالُ رَقِيقَةٌ وَالظَّاءُ مُفَخَّمَةٌ"),
        AuditoryConfusionGroup("pair_haa_haa_light", "ح / هـ", listOf("ح", "هـ"), "الْحَاءُ صَافِيَةٌ مِنَ الْحَلْقِ وَالْهَاءُ خَفِيفَةٌ"),
        AuditoryConfusionGroup("pair_ayn_alif", "ع / أ", listOf("ع", "أ"), "الْعَيْنُ مِنْ وَسَطِ الْحَلْقِ وَالْأَلِفُ مَهْمُوزَةٌ"),
        AuditoryConfusionGroup("pair_kaaf_qaaf", "ك / ق", listOf("ك", "ق"), "الْكَافُ خَفِيفَةٌ وَالْقَافُ عَمِيقَةٌ مُفَخَّمَةٌ"),
        AuditoryConfusionGroup("pair_khaa_ghayn", "خ / غ", listOf("خ", "غ"), "فَرِّقْ بَيْنَ صَوْتِ الْخَاءِ وَصَوْتِ الْغَيْنِ"),
        AuditoryConfusionGroup("pair_thaa_seen", "ث / س", listOf("ث", "س"), "فِي الثَّاءِ نُخْرِجُ طَرَفَ اللِّسَانِ قَلِيلًا")
    )

    private const val ASSET_METADATA_FILENAME = "audio_asset_metadata.json"
    private val metadataLoadLock = Any()
    private val preloadScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var cachedMetadataEntries: Map<String, BundledAssetMetadataEntry>? = null

    @Volatile
    private var preloadStartedForPackage: String? = null

    private val rawResourceIdCache = ConcurrentHashMap<String, Int>()
    private val bundledIntegrityCache = ConcurrentHashMap<String, Boolean>()

    fun invalidateMetadataCache() {
        synchronized(metadataLoadLock) {
            cachedMetadataEntries = null
            preloadStartedForPackage = null
            rawResourceIdCache.clear()
            bundledIntegrityCache.clear()
        }
    }

    fun isMetadataCacheWarm(): Boolean = cachedMetadataEntries != null

    fun preloadMetadataAsync(context: Context) {
        if (cachedMetadataEntries != null) return
        val appCtx = context.applicationContext ?: context
        val pkg = appCtx.packageName
        if (preloadStartedForPackage == pkg) return
        preloadStartedForPackage = pkg
        preloadScope.launch {
            loadBundledAssetMetadata(appCtx)
        }
    }

    fun loadBundledAssetMetadata(context: Context): Map<String, BundledAssetMetadataEntry> {
        cachedMetadataEntries?.let { return it }
        synchronized(metadataLoadLock) {
            cachedMetadataEntries?.let { return it }
            val loaded = try {
                val rawJson = context.assets.open(ASSET_METADATA_FILENAME).bufferedReader(Charsets.UTF_8).use { it.readText() }
                val root = JSONObject(rawJson)
                val clipsObj = root.optJSONObject("clips")
                if (clipsObj == null) {
                    emptyMap()
                } else {
                    val map = LinkedHashMap<String, BundledAssetMetadataEntry>(clipsObj.length())
                    val keys = clipsObj.keys()
                    while (keys.hasNext()) {
                        val clipId = keys.next()
                        val obj = clipsObj.optJSONObject(clipId) ?: continue
                        map[clipId] = BundledAssetMetadataEntry(
                            fileName = obj.optString("file_name", ""),
                            availabilityStatus = AudioAvailabilityStatus.fromCode(obj.optString("availability_status")),
                            recordingSource = AudioRecordingSource.fromCode(obj.optString("recording_source")),
                            linguisticReviewStatus = LinguisticReviewStatus.fromCode(obj.optString("linguistic_review_status")),
                            license = obj.optString("license", "Pending studio recording"),
                            durationMs = obj.optLong("duration_ms", 0L),
                            fileSizeBytes = obj.optLong("file_size_bytes", 0L),
                            voiceName = obj.optString("voice_name", ""),
                            ownerApproval = obj.optString("owner_approval", ""),
                            humanListened = obj.optBoolean("human_listened", false),
                            approvedForDevBuild = obj.optBoolean("approved_for_dev_build", false),
                            futureReviewFlag = obj.optString("future_review_flag", "")
                        )
                    }
                    map.toMap()
                }
            } catch (_: Exception) {
                emptyMap()
            }
            if (loaded.isNotEmpty()) {
                cachedMetadataEntries = loaded
            }
            return loaded
        }
    }

    fun getMetadataEntry(context: Context, clipId: String): BundledAssetMetadataEntry? =
        loadBundledAssetMetadata(context)[clipId]

    fun getClip(clipId: String): AudioClipSpec? = clipsById[clipId]

    fun getLetterBundle(char: String): LetterAudioBundle? = bundlesByChar[char]

    fun resolveWordClipId(word: String): String {
        val cleaned = cleanWordDisplay(word)
        if (cleaned.isBlank()) return "story_word_unknown"
        exactWordToClipId[cleaned]?.let { return it }
        val stripped = stripArabicDiacritics(cleaned)
        return strippedWordToClipId[stripped] ?: "story_word_unknown"
    }

    // ---------------------------------------------------------------------
    // Central text -> local clip resolution (Phase 01 audio routing repair).
    //
    // Used by EducationalAudioEngine.speakInstructionText when the caller did
    // not pass an explicit clip id. Rules:
    //  * Level 1 (EXACT): identical text after harmless normalisation only
    //    (Unicode NFC so mark order is canonical, tatweel removed, whitespace
    //    collapsed, outer punctuation trimmed via cleanWordDisplay).
    //  * Level 2 (FINAL_TANWEEN): additionally drops word-final tanween marks,
    //    e.g. "أَسَد" == "أَسَدٌ". Applied only to word/sentence/instruction
    //    style clips; all candidates are then the same word by construction.
    //  * No fuzzy matching, no full diacritic stripping (حَبّ / حُبّ stay distinct).
    //  * Context restricts which clip categories may answer (a letter name is
    //    never answered by a letter-sound or haraka clip, and vice versa).
    //  * Playing a clip never implies anything about the child's pronunciation.
    // ---------------------------------------------------------------------

    enum class SpeechTextMatchLevel { EXACT, FINAL_TANWEEN }

    data class SpeechClipResolution(
        val clipId: String,
        val matchLevel: SpeechTextMatchLevel
    )

    private val speechWhitespaceRegex = Regex("\\s+")
    private val finalTanweenRegex = Regex("[\\u064B-\\u064D](?=[\\u064B-\\u0652]*(?:\\s|$))")

    internal fun normalizeSpeechTextExact(raw: String): String {
        val nfc = java.text.Normalizer.normalize(raw, java.text.Normalizer.Form.NFC)
        return cleanWordDisplay(nfc.replace("\u0640", ""))
            .replace(speechWhitespaceRegex, " ")
            .trim()
    }

    internal fun normalizeSpeechTextFinalTanween(raw: String): String =
        normalizeSpeechTextExact(raw).replace(finalTanweenRegex, "")

    private fun categoriesFor(context: SpeechTextContext): Set<AudioCategory> = when (context) {
        SpeechTextContext.LETTER_NAME -> setOf(AudioCategory.LETTER_NAME)
        SpeechTextContext.LETTER_SOUND -> setOf(AudioCategory.LETTER_ISOLATED, AudioCategory.LETTER_SUKUN_EXAMPLE)
        SpeechTextContext.HARAKA -> setOf(
            AudioCategory.LETTER_HARAKAT, AudioCategory.SYLLABLE, AudioCategory.SHADDAH,
            AudioCategory.TANWEEN, AudioCategory.MADD
        )
        SpeechTextContext.WORD -> setOf(AudioCategory.WORD)
        SpeechTextContext.SENTENCE -> setOf(AudioCategory.SENTENCE, AudioCategory.STORY)
        SpeechTextContext.INSTRUCTION -> setOf(
            AudioCategory.INSTRUCTION, AudioCategory.GAME_PROMPT, AudioCategory.ROBOT_FEEDBACK
        )
        SpeechTextContext.ANY -> AudioCategory.values().filter {
            it != AudioCategory.SFX && it != AudioCategory.MUSIC
        }.toSet()
    }

    private val tanweenSafeCategories: Set<AudioCategory> = setOf(
        AudioCategory.WORD, AudioCategory.SENTENCE, AudioCategory.STORY,
        AudioCategory.INSTRUCTION, AudioCategory.GAME_PROMPT, AudioCategory.ROBOT_FEEDBACK
    )

    private class SpeechIndexEntry(val clip: AudioClipSpec, val exactText: String)

    private val speechExactIndex: Map<String, List<SpeechIndexEntry>> by lazy {
        allClips.asSequence()
            .filter { it.isSpeechAsset && it.arabicScriptWithTashkeel.isNotBlank() }
            .map { SpeechIndexEntry(it, normalizeSpeechTextExact(it.arabicScriptWithTashkeel)) }
            .filter { it.exactText.isNotBlank() }
            .groupBy { it.exactText }
    }

    private val speechTanweenIndex: Map<String, List<SpeechIndexEntry>> by lazy {
        speechExactIndex.values.asSequence().flatten()
            .filter { it.clip.category in tanweenSafeCategories }
            .groupBy { normalizeSpeechTextFinalTanween(it.exactText) }
    }

    /**
     * Returns the local clip that speaks exactly [text] in the given [context], or null.
     * [isPlayable] lets the engine require a bundled raw file (it receives the clip id).
     */
    fun resolveSpeechClipForText(
        text: String,
        context: SpeechTextContext = SpeechTextContext.ANY,
        isPlayable: (String) -> Boolean = { true }
    ): SpeechClipResolution? {
        val exact = normalizeSpeechTextExact(text)
        if (exact.isBlank()) return null
        val allowed = categoriesFor(context)

        // Level 1: exact text. For words, reuse the existing word index first so story,
        // letter and vocabulary words keep resolving to the same clip ids as before.
        if (context == SpeechTextContext.WORD || context == SpeechTextContext.ANY) {
            val legacyCleaned = cleanWordDisplay(text)
            exactWordToClipId[legacyCleaned]?.let { id ->
                val clip = clipsById[id]
                if (clip != null && clip.category in allowed && isPlayable(id)) {
                    return SpeechClipResolution(id, SpeechTextMatchLevel.EXACT)
                }
            }
        }
        pickUnique(speechExactIndex[exact].orEmpty(), allowed, context, isPlayable)?.let {
            return SpeechClipResolution(it, SpeechTextMatchLevel.EXACT)
        }

        // Level 2: word-final tanween only, and only when the match is unique.
        if (allowed.none { it in tanweenSafeCategories }) return null
        val tanweenKey = normalizeSpeechTextFinalTanween(text)
        if (tanweenKey.isBlank()) return null
        pickUnique(speechTanweenIndex[tanweenKey].orEmpty(), allowed, context, isPlayable)?.let {
            return SpeechClipResolution(it, SpeechTextMatchLevel.FINAL_TANWEEN)
        }
        return null
    }

    private fun pickUnique(
        entries: List<SpeechIndexEntry>,
        allowed: Set<AudioCategory>,
        context: SpeechTextContext,
        isPlayable: (String) -> Boolean
    ): String? {
        val candidates = entries.filter { it.clip.category in allowed }
        if (candidates.isEmpty()) return null
        // Uniqueness: every candidate shares one canonical spoken form - identical text at
        // level 1, or identical text up to word-final tanween at level 2 (e.g. أَسَد / أَسَدٌ,
        // the same word). Candidates differing in anything else never share a key, so there
        // is no guessing between different words.
        val playable = candidates.filter { isPlayable(it.clip.id) }
        if (playable.isEmpty()) return null
        val preferredOrder = when (context) {
            SpeechTextContext.WORD, SpeechTextContext.ANY -> listOf(AudioCategory.WORD)
            else -> emptyList()
        }
        return playable.sortedBy { entry ->
            val idx = preferredOrder.indexOf(entry.clip.category)
            if (idx < 0) preferredOrder.size else idx
        }.first().clip.id
    }

    fun companionGreetingClipId(companionId: String?): String = when (companionId) {
        "girl_sarah" -> "companion_girl_sarah"
        "robot_robo" -> "companion_robot_robo"
        else -> "companion_boy_zaid"
    }

    fun isLocalAssetBundled(context: Context, clipId: String): Boolean {
        val spec = clipsById[clipId] ?: return false
        return resolveRawResourceId(context, spec.rawResourceName) != 0
    }

    fun hasUnresolvedReviewFlag(context: Context, clipId: String?): Boolean {
        if (clipId.isNullOrBlank()) return false
        return getMetadataEntry(context, clipId)?.futureReviewFlag?.isNotBlank() == true
    }

    fun verifyBundledClipIntegrity(
        context: Context,
        clipId: String,
        metadataOverride: Map<String, BundledAssetMetadataEntry>? = null
    ): Boolean {
        val spec = clipsById[clipId] ?: return false
        val rawResId = resolveRawResourceId(context, spec.rawResourceName)
        if (rawResId == 0) return false

        val metadata = metadataOverride ?: loadBundledAssetMetadata(context)
        val meta = metadata[clipId] ?: return false
        if (meta.fileName != "${spec.rawResourceName}.ogg") return false

        if (metadataOverride == null) {
            val cacheKey = "${context.packageName}:$clipId:$rawResId"
            bundledIntegrityCache[cacheKey]?.let { return it }
            val verified = checkRawOggIntegrity(context, rawResId, meta.fileSizeBytes)
            bundledIntegrityCache[cacheKey] = verified
            return verified
        }
        return checkRawOggIntegrity(context, rawResId, meta.fileSizeBytes)
    }

    private fun checkRawOggIntegrity(context: Context, rawResId: Int, expectedSizeBytes: Long): Boolean {
        return try {
            context.resources.openRawResource(rawResId).use { input ->
                val header = ByteArray(4)
                var headerRead = 0
                while (headerRead < 4) {
                    val r = input.read(header, headerRead, 4 - headerRead)
                    if (r <= 0) break
                    headerRead += r
                }
                if (headerRead < 4) return false
                if (header[0] != 'O'.code.toByte() ||
                    header[1] != 'g'.code.toByte() ||
                    header[2] != 'g'.code.toByte() ||
                    header[3] != 'S'.code.toByte()
                ) {
                    return false
                }
                var totalBytes = headerRead.toLong()
                val buf = ByteArray(4096)
                while (true) {
                    val read = input.read(buf)
                    if (read <= 0) break
                    totalBytes += read
                }
                if (totalBytes <= 0L) return false
                if (expectedSizeBytes > 0L && totalBytes != expectedSizeBytes) return false
                true
            }
        } catch (_: Exception) {
            false
        }
    }

    fun getClipAvailability(context: Context, clipId: String): AudioAvailabilityStatus {
        val spec = clipsById[clipId] ?: return AudioAvailabilityStatus.MISSING_STUDIO_ASSET
        if (resolveRawResourceId(context, spec.rawResourceName) == 0) {
            return AudioAvailabilityStatus.MISSING_STUDIO_ASSET
        }
        if (!spec.isSpeechAsset) {
            return AudioAvailabilityStatus.SYNTHESIZED_SFX
        }
        val meta = getMetadataEntry(context, clipId)
        return if (
            meta?.availabilityStatus == AudioAvailabilityStatus.BUNDLED_REVIEWED &&
            meta.linguisticReviewStatus == LinguisticReviewStatus.APPROVED
        ) {
            AudioAvailabilityStatus.BUNDLED_REVIEWED
        } else {
            AudioAvailabilityStatus.BUNDLED_UNREVIEWED
        }
    }

    /**
     * Explicit 5-level audio policy separating:
     * 1) Playback permission
     * 2) Educational practice permission
     * 3) Standard listening-choice scoring (requires valid bundled file + metadata parity + owner approval + no unresolved review flag)
     * 4) Sensitive phonetic contrast / harakat / madd scoring (strictly requires human-listened review)
     * 5) Child pronunciation inference (never inferred from model audio or local voice mirror)
     */
    fun evaluateUsagePolicy(
        context: Context?,
        clipId: String?,
        ttsStatus: TtsArabicStatus,
        metadataOverride: Map<String, BundledAssetMetadataEntry>? = null
    ): AudioUsagePolicyDecision {
        val spec = clipId?.let { clipsById[it] }
        val isTtsReady = ttsStatus == TtsArabicStatus.READY_OFFLINE

        if (context == null || clipId.isNullOrBlank()) {
            return AudioUsagePolicyDecision(
                clipId = clipId,
                canPlayAudio = isTtsReady,
                canUseInPractice = isTtsReady,
                canScoreStandardListening = (clipId == null && isTtsReady),
                canScoreSensitivePhonetics = false,
                canInferChildPronunciation = false,
                isBundledValid = false,
                hasUnresolvedReviewFlag = false,
                approvalTier = AudioApprovalTier.UNAPPROVED_OR_MISSING,
                blockReason = if (context == null) "MISSING_CONTEXT" else "MISSING_CLIP_ID"
            )
        }

        if (spec == null) {
            return AudioUsagePolicyDecision(
                clipId = clipId,
                canPlayAudio = isTtsReady,
                canUseInPractice = isTtsReady,
                canScoreStandardListening = isTtsReady,
                canScoreSensitivePhonetics = false,
                canInferChildPronunciation = false,
                isBundledValid = false,
                hasUnresolvedReviewFlag = false,
                approvalTier = AudioApprovalTier.UNAPPROVED_OR_MISSING,
                blockReason = if (isTtsReady) null else "CLIP_NOT_IN_CATALOG"
            )
        }

        val metadata = metadataOverride ?: loadBundledAssetMetadata(context)
        val meta = metadata[clipId]
        val rawResId = resolveRawResourceId(context, spec.rawResourceName)
        val isBundledValid = rawResId != 0 && verifyBundledClipIntegrity(context, clipId, metadata)
        val hasFlag = meta?.futureReviewFlag?.isNotBlank() == true

        if (!spec.isSpeechAsset) {
            return AudioUsagePolicyDecision(
                clipId = clipId,
                canPlayAudio = isBundledValid,
                canUseInPractice = isBundledValid,
                canScoreStandardListening = isBundledValid,
                canScoreSensitivePhonetics = false,
                canInferChildPronunciation = false,
                isBundledValid = isBundledValid,
                hasUnresolvedReviewFlag = false,
                approvalTier = if (isBundledValid) AudioApprovalTier.SYNTHESIZED_SFX else AudioApprovalTier.UNAPPROVED_OR_MISSING,
                blockReason = if (isBundledValid) null else "CORRUPT_OR_MISSING_SFX"
            )
        }

        val isOwnerListened = meta?.availabilityStatus == AudioAvailabilityStatus.BUNDLED_REVIEWED &&
            meta.linguisticReviewStatus == LinguisticReviewStatus.APPROVED &&
            (meta.humanListened || meta.ownerApproval == "OWNER_APPROVED_LISTENED" || meta.ownerApproval.isBlank())

        val isOwnerBulkApproved = !isOwnerListened &&
            meta?.availabilityStatus == AudioAvailabilityStatus.BUNDLED_UNREVIEWED &&
            (meta.approvedForDevBuild || meta.ownerApproval == "OWNER_APPROVED_BULK")

        val approvalTier = when {
            !isBundledValid -> AudioApprovalTier.UNAPPROVED_OR_MISSING
            isOwnerListened -> AudioApprovalTier.OWNER_APPROVED_LISTENED
            isOwnerBulkApproved -> AudioApprovalTier.OWNER_APPROVED_BULK
            else -> AudioApprovalTier.UNAPPROVED_OR_MISSING
        }

        val canPlay = isBundledValid || isTtsReady
        val canScoreStandard = isBundledValid &&
            !hasFlag &&
            (isOwnerListened || isOwnerBulkApproved)
        val canScoreSensitive = isBundledValid &&
            !hasFlag &&
            isOwnerListened

        val blockReason = when {
            !isBundledValid && rawResId == 0 -> "MISSING_BUNDLED_AUDIO"
            !isBundledValid -> "CORRUPT_OR_METADATA_MISMATCH"
            hasFlag -> "UNRESOLVED_REVIEW_FLAG:${meta?.futureReviewFlag}"
            !isOwnerListened && !isOwnerBulkApproved -> "UNAPPROVED_AUDIO"
            !isOwnerListened -> "SENSITIVE_REQUIRES_LISTENED_REVIEW"
            else -> null
        }

        return AudioUsagePolicyDecision(
            clipId = clipId,
            canPlayAudio = canPlay,
            canUseInPractice = canPlay,
            canScoreStandardListening = canScoreStandard,
            canScoreSensitivePhonetics = canScoreSensitive,
            canInferChildPronunciation = false,
            isBundledValid = isBundledValid,
            hasUnresolvedReviewFlag = hasFlag,
            approvalTier = approvalTier,
            blockReason = blockReason
        )
    }

    fun canInferChildPronunciationAccuracy(@Suppress("UNUSED_PARAMETER") clipId: String? = null): Boolean = false

    fun resolvePlaybackTier(
        context: Context,
        clipId: String?,
        ttsStatus: TtsArabicStatus
    ): AudioPlaybackTier {
        if (clipId != null) {
            when (getClipAvailability(context, clipId)) {
                AudioAvailabilityStatus.BUNDLED_REVIEWED,
                AudioAvailabilityStatus.SYNTHESIZED_SFX -> return AudioPlaybackTier.BUNDLED_REVIEWED
                AudioAvailabilityStatus.BUNDLED_UNREVIEWED -> return AudioPlaybackTier.BUNDLED_UNREVIEWED
                AudioAvailabilityStatus.MISSING_STUDIO_ASSET -> Unit
            }
        }
        return if (ttsStatus == TtsArabicStatus.READY_OFFLINE) {
            AudioPlaybackTier.LOCAL_OFFLINE_TTS
        } else {
            AudioPlaybackTier.UNAVAILABLE
        }
    }

    fun isClipApprovedForEvaluation(context: Context, clipId: String): Boolean =
        evaluateUsagePolicy(context, clipId, TtsArabicStatus.UNINITIALIZED).canScoreSensitivePhonetics

    fun resolveRawResourceId(context: Context, rawResourceName: String): Int {
        if (rawResourceName.isBlank()) return 0
        val cacheKey = "${context.packageName}:$rawResourceName"
        rawResourceIdCache[cacheKey]?.let { return it }
        val resolved = try {
            context.resources.getIdentifier(rawResourceName, "raw", context.packageName)
        } catch (_: Exception) {
            0
        }
        if (resolved != 0) {
            rawResourceIdCache[cacheKey] = resolved
        }
        return resolved
    }

    private fun readRawResourceByteCount(context: Context, rawResId: Int): Long {
        if (rawResId == 0) return 0L
        return try {
            context.resources.openRawResourceFd(rawResId)?.use { afd ->
                if (afd.length > 0L) afd.length else 0L
            } ?: 0L
        } catch (_: Exception) {
            try {
                context.resources.openRawResource(rawResId).use { input ->
                    val buffer = ByteArray(4096)
                    var total = 0L
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        total += read
                    }
                    total
                }
            } catch (_: Exception) {
                0L
            }
        }
    }

    fun getMissingAudioClips(context: Context): List<AudioClipSpec> =
        allClips.filter { resolveRawResourceId(context, it.rawResourceName) == 0 }

    fun getBundledAudioClips(context: Context): List<AudioClipSpec> =
        allClips.filter { resolveRawResourceId(context, it.rawResourceName) != 0 }

    data class AudioAssetInventory(
        val totalClips: Int,
        val bundledClips: Int,
        val missingCriticalClips: Int,
        val missingWordClips: Int,
        val missingOtherClips: Int,
        val speechClips: Int = totalClips,
        val bundledSpeechClips: Int = 0,
        val reviewedSpeechClips: Int = 0,
        val unreviewedBundledClips: Int = 0,
        val syntheticSfxAndMusicClips: Int = 0,
        val missingSpeechClips: Int = (speechClips - bundledSpeechClips).coerceAtLeast(0),
        val missingCriticalP0Clips: Int = missingCriticalClips,
        val totalBundledSizeBytes: Long = 0L,
        val speechCoveragePercent: Int = 0,
        val totalBundledCoveragePercent: Int = 0,
        val googleCloudGeneratedClips: Int = 0,
        val humanStudioClips: Int = 0
    )

    fun getAssetInventory(context: Context): AudioAssetInventory {
        val metadata = loadBundledAssetMetadata(context)
        var bundled = 0
        var missingCritical = 0
        var missingWord = 0
        var missingOther = 0

        var speechTotal = 0
        var bundledSpeech = 0
        var reviewedSpeech = 0
        var unreviewedBundled = 0
        var syntheticSfxAndMusic = 0
        var missingSpeech = 0
        var missingCriticalP0 = 0
        var googleCloudGenerated = 0
        var humanStudio = 0
        var bundledBytes = 0L

        allClips.forEach { clip ->
            if (clip.isSpeechAsset) {
                speechTotal += 1
            }
            val rawResId = resolveRawResourceId(context, clip.rawResourceName)
            if (rawResId != 0) {
                bundled += 1
                val meta = metadata[clip.id]
                val sizeBytes = meta?.fileSizeBytes?.takeIf { it > 0L } ?: readRawResourceByteCount(context, rawResId)
                bundledBytes += sizeBytes
                if (!clip.isSpeechAsset) {
                    syntheticSfxAndMusic += 1
                } else {
                    bundledSpeech += 1
                    val src = meta?.recordingSource ?: AudioRecordingSource.IMPORTED_UNREVIEWED
                    if (src.isGoogleCloudGenerated) {
                        googleCloudGenerated += 1
                    } else if (src == AudioRecordingSource.HUMAN_STUDIO) {
                        humanStudio += 1
                    }
                    val isApproved = meta?.availabilityStatus == AudioAvailabilityStatus.BUNDLED_REVIEWED &&
                        meta.linguisticReviewStatus == LinguisticReviewStatus.APPROVED
                    if (isApproved) {
                        reviewedSpeech += 1
                    } else {
                        unreviewedBundled += 1
                    }
                }
            } else {
                when {
                    clip.isCriticalArticulation -> missingCritical += 1
                    clip.category == AudioCategory.WORD -> missingWord += 1
                    else -> missingOther += 1
                }
                if (clip.isSpeechAsset) {
                    missingSpeech += 1
                }
                if (clip.priority == AudioPriority.P0) {
                    missingCriticalP0 += 1
                }
            }
        }

        val speechCoverage = if (speechTotal > 0) ((bundledSpeech * 100f) / speechTotal).roundToInt() else 0
        val totalCoverage = if (allClips.isNotEmpty()) ((bundled * 100f) / allClips.size).roundToInt() else 0

        return AudioAssetInventory(
            totalClips = allClips.size,
            bundledClips = bundled,
            missingCriticalClips = missingCritical,
            missingWordClips = missingWord,
            missingOtherClips = missingOther,
            speechClips = speechTotal,
            bundledSpeechClips = bundledSpeech,
            reviewedSpeechClips = reviewedSpeech,
            unreviewedBundledClips = unreviewedBundled,
            syntheticSfxAndMusicClips = syntheticSfxAndMusic,
            missingSpeechClips = missingSpeech,
            missingCriticalP0Clips = missingCriticalP0,
            totalBundledSizeBytes = bundledBytes,
            speechCoveragePercent = speechCoverage,
            totalBundledCoveragePercent = totalCoverage,
            googleCloudGeneratedClips = googleCloudGenerated,
            humanStudioClips = humanStudio
        )
    }

    fun exportManifestCsv(context: Context): String {
        val sb = StringBuilder()
        sb.append("id,raw_resource_name,category,channel,critical,bundled,arabic_script,type,educational_priority,availability_status\n")
        allClips.forEach { clip ->
            val bundled = resolveRawResourceId(context, clip.rawResourceName) != 0
            val escapedArabic = clip.arabicScriptWithTashkeel.replace("\"", "\"\"")
            val priority = when {
                clip.isCriticalArticulation -> "CRITICAL"
                clip.category == AudioCategory.SENTENCE || clip.category == AudioCategory.WORD -> "HIGH"
                else -> "STANDARD"
            }
            val availability = getClipAvailability(context, clip.id).code
            sb.append("${clip.id},${clip.rawResourceName},${clip.category.name},${clip.channel.name},${clip.isCriticalArticulation},$bundled,\"$escapedArabic\",${clip.category.name},$priority,$availability\n")
        }
        return sb.toString()
    }

    private fun resolveClipProductionFields(
        context: Context,
        clip: AudioClipSpec,
        metadata: Map<String, BundledAssetMetadataEntry>
    ): BundledAssetMetadataEntry {
        val rawResId = resolveRawResourceId(context, clip.rawResourceName)
        val meta = metadata[clip.id]
        if (rawResId == 0) {
            return BundledAssetMetadataEntry(
                fileName = "${clip.rawResourceName}.ogg",
                availabilityStatus = AudioAvailabilityStatus.MISSING_STUDIO_ASSET,
                recordingSource = AudioRecordingSource.NOT_RECORDED,
                linguisticReviewStatus = if (clip.isSpeechAsset) LinguisticReviewStatus.PENDING else LinguisticReviewStatus.NOT_APPLICABLE_SFX,
                license = clip.license,
                durationMs = clip.expectedDurationMs,
                fileSizeBytes = 0L
            )
        }
        val sizeBytes = meta?.fileSizeBytes?.takeIf { it > 0L } ?: readRawResourceByteCount(context, rawResId)
        val durMs = meta?.durationMs?.takeIf { it > 0L } ?: clip.expectedDurationMs
        if (!clip.isSpeechAsset) {
            return BundledAssetMetadataEntry(
                fileName = meta?.fileName?.takeIf { it.isNotBlank() } ?: "${clip.rawResourceName}.ogg",
                availabilityStatus = AudioAvailabilityStatus.SYNTHESIZED_SFX,
                recordingSource = AudioRecordingSource.SYNTHESIZED_ORIGINAL_SFX,
                linguisticReviewStatus = LinguisticReviewStatus.NOT_APPLICABLE_SFX,
                license = meta?.license?.takeIf { it.isNotBlank() } ?: clip.license,
                durationMs = durMs,
                fileSizeBytes = sizeBytes
            )
        }
        val reviewed = meta?.availabilityStatus == AudioAvailabilityStatus.BUNDLED_REVIEWED &&
            meta.linguisticReviewStatus == LinguisticReviewStatus.APPROVED
        return BundledAssetMetadataEntry(
            fileName = meta?.fileName?.takeIf { it.isNotBlank() } ?: "${clip.rawResourceName}.ogg",
            availabilityStatus = if (reviewed) AudioAvailabilityStatus.BUNDLED_REVIEWED else AudioAvailabilityStatus.BUNDLED_UNREVIEWED,
            recordingSource = if (reviewed) meta.recordingSource else meta?.recordingSource ?: AudioRecordingSource.IMPORTED_UNREVIEWED,
            linguisticReviewStatus = if (reviewed) LinguisticReviewStatus.APPROVED else LinguisticReviewStatus.PENDING,
            license = meta?.license?.takeIf { it.isNotBlank() } ?: clip.license,
            durationMs = durMs,
            fileSizeBytes = sizeBytes
        )
    }

    fun exportProductionManifestCsv(context: Context): String {
        val metadata = loadBundledAssetMetadata(context)
        val sb = StringBuilder()
        sb.append("audio_id,file_name,arabic_script_tashkeel,category,priority,voice_type,pronunciation_style,reading_speed,availability_status,recording_source,linguistic_review_status,license,duration_ms,file_size_bytes\n")
        allClips.forEach { clip ->
            val fields = resolveClipProductionFields(context, clip, metadata)
            val escapedArabic = clip.arabicScriptWithTashkeel.replace("\"", "\"\"")
            val escapedLicense = fields.license.replace("\"", "\"\"")
            sb.append(
                "${clip.id},${fields.fileName},\"$escapedArabic\",${clip.category.name},${clip.priority.code}," +
                    "${clip.voiceType.code},${clip.pronunciationStyle.code},${clip.readingSpeed.code}," +
                    "${fields.availabilityStatus.code},${fields.recordingSource.code},${fields.linguisticReviewStatus.code}," +
                    "\"$escapedLicense\",${fields.durationMs},${fields.fileSizeBytes}\n"
            )
        }
        return sb.toString()
    }

    fun exportProductionManifestJson(context: Context): String {
        val metadata = loadBundledAssetMetadata(context)
        val inventory = getAssetInventory(context)
        val root = JSONObject()
        root.put("schema_version", 1)
        root.put("app_id", "com.aistudio.huroofi.kidapp")
        root.put("total_clips", inventory.totalClips)
        root.put("speech_clips", inventory.speechClips)
        root.put("bundled_clips", inventory.bundledClips)
        root.put("bundled_speech_clips", inventory.bundledSpeechClips)
        root.put("reviewed_speech_clips", inventory.reviewedSpeechClips)
        root.put("unreviewed_bundled_clips", inventory.unreviewedBundledClips)
        root.put("google_cloud_generated_clips", inventory.googleCloudGeneratedClips)
        root.put("human_studio_clips", inventory.humanStudioClips)
        root.put("synthetic_sfx_and_music_clips", inventory.syntheticSfxAndMusicClips)
        root.put("missing_speech_clips", inventory.missingSpeechClips)
        root.put("missing_critical_p0_clips", inventory.missingCriticalP0Clips)
        val items = JSONArray()
        allClips.forEach { clip ->
            val fields = resolveClipProductionFields(context, clip, metadata)
            items.put(
                JSONObject().apply {
                    put("audio_id", clip.id)
                    put("raw_resource_name", clip.rawResourceName)
                    put("file_name", fields.fileName)
                    put("arabic_script_tashkeel", clip.arabicScriptWithTashkeel)
                    put("category", clip.category.name)
                    put("channel", clip.channel.name)
                    put("priority", clip.priority.code)
                    put("is_critical_articulation", clip.isCriticalArticulation)
                    put("voice_type", clip.voiceType.code)
                    put("pronunciation_style", clip.pronunciationStyle.code)
                    put("reading_speed", clip.readingSpeed.code)
                    put("availability_status", fields.availabilityStatus.code)
                    put("recording_source", fields.recordingSource.code)
                    put("linguistic_review_status", fields.linguisticReviewStatus.code)
                    put("license", fields.license)
                    put("duration_ms", fields.durationMs)
                    put("file_size_bytes", fields.fileSizeBytes)
                }
            )
        }
        root.put("clips", items)
        return root.toString(2)
    }

    fun getConfusionGroupFor(char: String): AuditoryConfusionGroup? =
        auditoryConfusionGroups.firstOrNull { char in it.letters }
}
