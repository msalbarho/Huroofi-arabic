package com.example.data.model

import com.example.handwriting.ArabicHandwritingCatalog

object ArabicCurriculum {

    fun generateTracingPathForLetter(char: String): List<TracingStroke> {
        val spec = ArabicHandwritingCatalog.getSpec(char)
        return spec.strokes.map { stroke ->
            TracingStroke(
                points = stroke.points.map { TracingPoint(it.x, it.y) },
                startHint = stroke.hintText,
                order = stroke.strokeOrder
            )
        }
    }

    val letters: List<LetterItem> = listOf(
        LetterItem(
            id = 1,
            char = "أ",
            name = "أَلِف",
            word = "أَسَد",
            englishTranslation = "Lion",
            accentColor = 0xFFEF4444,
            shapes = LetterShapes(isolated = "أ", initial = "أ", medial = "ـأ", final = "ـأ"),
            harakat = listOf(
                HarakatPhoneme("َ", "فَتْحَة", "أَ", "أَ - أَسَد", "أَسَدٌ"),
                HarakatPhoneme("ُ", "ضَمَّة", "أُ", "أُ - أُذُن", "أُذُنٌ"),
                HarakatPhoneme("ِ", "كَسْرَة", "إِ", "إِ - إِبْرِيق", "إِبْرِيقٌ"),
                HarakatPhoneme("ْ", "سُكُون", "أْ", "فَأْ - فَأْر", "فَأْرٌ")
            ),
            tracingStrokes = generateTracingPathForLetter("أ"),
            drawableResName = "huroofi_lion"
        ),
        LetterItem(
            id = 2,
            char = "ب",
            name = "بَاء",
            word = "بَطَّة",
            englishTranslation = "Duck",
            accentColor = 0xFF38BDF8,
            shapes = LetterShapes(isolated = "ب", initial = "بـ", medial = "ـبـ", final = "ـب"),
            harakat = listOf(
                HarakatPhoneme("َ", "فَتْحَة", "بَ", "بَ - بَطَّة", "بَطَّةٌ"),
                HarakatPhoneme("ُ", "ضَمَّة", "بُ", "بُ - بُرْتُقَال", "بُرْتُقَالٌ"),
                HarakatPhoneme("ِ", "كَسْرَة", "بِ", "بِ - بِطِّيخ", "بِطِّيخٌ"),
                HarakatPhoneme("ْ", "سُكُون", "بْ", "حَبْ - حَبْل", "حَبْلٌ")
            ),
            tracingStrokes = generateTracingPathForLetter("ب"),
            drawableResName = "huroofi_duck"
        ),
        LetterItem(
            id = 3,
            char = "ت",
            name = "تَاء",
            word = "تُفَّاحَة",
            englishTranslation = "Apple",
            accentColor = 0xFFEF4444,
            shapes = LetterShapes(isolated = "ت", initial = "تـ", medial = "ـتـ", final = "ـت"),
            harakat = listOf(
                HarakatPhoneme("َ", "فَتْحَة", "تَ", "تَ - تَمْر", "تَمْرٌ"),
                HarakatPhoneme("ُ", "ضَمَّة", "تُ", "تُ - تُفَّاح", "تُفَّاحٌ"),
                HarakatPhoneme("ِ", "كَسْرَة", "تِ", "تِ - تِمْسَاح", "تِمْسَاحٌ"),
                HarakatPhoneme("ْ", "سُكُون", "تْ", "كَتْ - كَتْكُوت", "كَتْكُوتٌ")
            ),
            tracingStrokes = generateTracingPathForLetter("ت")
        ),
        LetterItem(
            id = 4,
            char = "ث",
            name = "ثَاء",
            word = "ثَعْلَب",
            englishTranslation = "Fox",
            accentColor = 0xFFFF922B,
            shapes = LetterShapes(isolated = "ث", initial = "ثـ", medial = "ـثـ", final = "ـث"),
            harakat = listOf(
                HarakatPhoneme("َ", "فَتْحَة", "ثَ", "ثَ - ثَعْلَب", "ثَعْلَبٌ"),
                HarakatPhoneme("ُ", "ضَمَّة", "ثُ", "ثُ - ثُعْبَان", "ثُعْبَانٌ"),
                HarakatPhoneme("ِ", "كَسْرَة", "ثِ", "ثِ - ثِيَاب", "ثِيَابٌ"),
                HarakatPhoneme("ْ", "سُكُون", "ثْ", "مِثْ - مِثْقَاب", "مِثْقَابٌ")
            ),
            tracingStrokes = generateTracingPathForLetter("ث")
        ),
        LetterItem(
            id = 5,
            char = "ج",
            name = "جِيم",
            word = "جَمَل",
            englishTranslation = "Camel",
            accentColor = 0xFF8B5CF6,
            shapes = LetterShapes(isolated = "ج", initial = "جـ", medial = "ـجـ", final = "ـج"),
            harakat = listOf(
                HarakatPhoneme("َ", "فَتْحَة", "جَ", "جَ - جَمَل", "جَمَلٌ"),
                HarakatPhoneme("ُ", "ضَمَّة", "جُ", "جُ - جُبْن", "جُبْنٌ"),
                HarakatPhoneme("ِ", "كَسْرَة", "جِ", "جِ - جِسْر", "جِسْرٌ"),
                HarakatPhoneme("ْ", "سُكُون", "جْ", "نَجْ - نَجْم", "نَجْمٌ")
            ),
            tracingStrokes = generateTracingPathForLetter("ج")
        ),
        LetterItem(
            id = 6,
            char = "ح",
            name = "حَاء",
            word = "حِصَان",
            englishTranslation = "Horse",
            accentColor = 0xFF65C832,
            shapes = LetterShapes(isolated = "ح", initial = "حـ", medial = "ـحـ", final = "ـح"),
            harakat = listOf(
                HarakatPhoneme("َ", "فَتْحَة", "حَ", "حَ - حَمَامَة", "حَمَامَةٌ"),
                HarakatPhoneme("ُ", "ضَمَّة", "حُ", "حُ - حُوت", "حُوتٌ"),
                HarakatPhoneme("ِ", "كَسْرَة", "حِ", "حِ - حِصَان", "حِصَانٌ"),
                HarakatPhoneme("ْ", "سُكُون", "حْ", "بَحْ - بَحْر", "بَحْرٌ")
            ),
            tracingStrokes = generateTracingPathForLetter("ح")
        ),
        LetterItem(
            id = 7,
            char = "خ",
            name = "خَاء",
            word = "خَرُوف",
            englishTranslation = "Sheep",
            accentColor = 0xFF10B981,
            shapes = LetterShapes(isolated = "خ", initial = "خـ", medial = "ـخـ", final = "ـخ"),
            harakat = listOf(
                HarakatPhoneme("َ", "فَتْحَة", "خَ", "خَ - خَرُوف", "خَرُوفٌ"),
                HarakatPhoneme("ُ", "ضَمَّة", "خُ", "خُ - خُبْز", "خُبْزٌ"),
                HarakatPhoneme("ِ", "كَسْرَة", "خِ", "خِ - خِيَار", "خِيَارٌ"),
                HarakatPhoneme("ْ", "سُكُون", "خْ", "نَخْ - نَخْلَة", "نَخْلَةٌ")
            ),
            tracingStrokes = generateTracingPathForLetter("خ")
        ),
        LetterItem(
            id = 8,
            char = "د",
            name = "دَال",
            word = "دُبّ",
            englishTranslation = "Bear",
            accentColor = 0xFFF59E0B,
            shapes = LetterShapes(isolated = "د", initial = "د", medial = "ـد", final = "ـد"),
            harakat = listOf(
                HarakatPhoneme("َ", "فَتْحَة", "دَ", "دَ - دَرَّاجَة", "دَرَّاجَةٌ"),
                HarakatPhoneme("ُ", "ضَمَّة", "دُ", "دُ - دُبّ", "دُبٌّ"),
                HarakatPhoneme("ِ", "كَسْرَة", "دِ", "دِ - دَلْو", "دَلْوٌ"),
                HarakatPhoneme("ْ", "سُكُون", "دْ", "بَدْ - بَدْر", "بَدْرٌ")
            ),
            tracingStrokes = generateTracingPathForLetter("د")
        ),
        LetterItem(
            id = 9,
            char = "ذ",
            name = "ذَال",
            word = "ذُرَة",
            englishTranslation = "Corn",
            accentColor = 0xFFEC4899,
            shapes = LetterShapes(isolated = "ذ", initial = "ذ", medial = "ـذ", final = "ـذ"),
            harakat = listOf(
                HarakatPhoneme("َ", "فَتْحَة", "ذَ", "ذَ - ذَهَب", "ذَهَبٌ"),
                HarakatPhoneme("ُ", "ضَمَّة", "ذُ", "ذُ - ذُرَة", "ذُرَةٌ"),
                HarakatPhoneme("ِ", "كَسْرَة", "ذِ", "ذِ - ذِئْب", "ذِئْبٌ"),
                HarakatPhoneme("ْ", "سُكُون", "ذْ", "جَذْ - جَذْر", "جَذْرٌ")
            ),
            tracingStrokes = generateTracingPathForLetter("ذ")
        ),
        LetterItem(
            id = 10,
            char = "ر",
            name = "رَاء",
            word = "رُمَّان",
            englishTranslation = "Pomegranate",
            accentColor = 0xFFEF4444,
            shapes = LetterShapes(isolated = "ر", initial = "ر", medial = "ـر", final = "ـر"),
            harakat = listOf(
                HarakatPhoneme("َ", "فَتْحَة", "رَ", "رَ - رَسَّام", "رَسَّامٌ"),
                HarakatPhoneme("ُ", "ضَمَّة", "رُ", "رُ - رُمَّان", "رُمَّانٌ"),
                HarakatPhoneme("ِ", "كَسْرَة", "رِ", "رِ - رِيشَة", "رِيشَةٌ"),
                HarakatPhoneme("ْ", "سُكُون", "رْ", "بَرْ - بَرْق", "بَرْقٌ")
            ),
            tracingStrokes = generateTracingPathForLetter("ر")
        ),
        LetterItem(
            id = 11,
            char = "ز",
            name = "زَاي",
            word = "زَرَافَة",
            englishTranslation = "Giraffe",
            accentColor = 0xFF65C832,
            shapes = LetterShapes(isolated = "ز", initial = "ز", medial = "ـز", final = "ـز"),
            harakat = listOf(
                HarakatPhoneme("َ", "فَتْحَة", "زَ", "زَ - زَرَافَة", "زَرَافَةٌ"),
                HarakatPhoneme("ُ", "ضَمَّة", "زُ", "زُ - زُهُور", "زُهُورٌ"),
                HarakatPhoneme("ِ", "كَسْرَة", "زِ", "زِ - زِرّ", "زِرٌّ"),
                HarakatPhoneme("ْ", "سُكُون", "زْ", "مَزْ - مَزْرَعَة", "مَزْرَعَةٌ")
            ),
            tracingStrokes = generateTracingPathForLetter("ز")
        ),
        LetterItem(
            id = 12,
            char = "س",
            name = "سِين",
            word = "سَمَكَة",
            englishTranslation = "Fish",
            accentColor = 0xFF0284C7,
            shapes = LetterShapes(isolated = "س", initial = "سـ", medial = "ـسـ", final = "ـس"),
            harakat = listOf(
                HarakatPhoneme("َ", "فَتْحَة", "سَ", "سَ - سَمَكَة", "سَمَكَةٌ"),
                HarakatPhoneme("ُ", "ضَمَّة", "سُ", "سُ - سُلَحْفَاة", "سُلَحْفَاةٌ"),
                HarakatPhoneme("ِ", "كَسْرَة", "سِ", "سِ - سِتَار", "سِتَارٌ"),
                HarakatPhoneme("ْ", "سُكُون", "سْ", "شَمْ - شَمْس", "شَمْسٌ")
            ),
            tracingStrokes = generateTracingPathForLetter("س")
        ),
        LetterItem(
            id = 13,
            char = "ش",
            name = "شِين",
            word = "شَمْس",
            englishTranslation = "Sun",
            accentColor = 0xFFFFD43B,
            shapes = LetterShapes(isolated = "ش", initial = "شـ", medial = "ـشـ", final = "ـش"),
            harakat = listOf(
                HarakatPhoneme("َ", "فَتْحَة", "شَ", "شَ - شَمْس", "شَمْسٌ"),
                HarakatPhoneme("ُ", "ضَمَّة", "شُ", "شُ - شُرْطِيّ", "شُرْطِيٌّ"),
                HarakatPhoneme("ِ", "كَسْرَة", "شِ", "شِ - شِتَاء", "شِتَاءٌ"),
                HarakatPhoneme("ْ", "سُكُون", "شْ", "عُشْ - عُشّ", "عُشٌّ")
            ),
            tracingStrokes = generateTracingPathForLetter("ش")
        ),
        LetterItem(
            id = 14,
            char = "ص",
            name = "صَاد",
            word = "صَقْر",
            englishTranslation = "Falcon",
            accentColor = 0xFF8B5CF6,
            shapes = LetterShapes(isolated = "ص", initial = "صـ", medial = "ـصـ", final = "ـص"),
            harakat = listOf(
                HarakatPhoneme("َ", "فَتْحَة", "صَ", "صَ - صَقْر", "صَقْرٌ"),
                HarakatPhoneme("ُ", "ضَمَّة", "صُ", "صُ - صُنْدُوق", "صُنْدُوقٌ"),
                HarakatPhoneme("ِ", "كَسْرَة", "صِ", "صِ - صِينِيَّة", "صِينِيَّةٌ"),
                HarakatPhoneme("ْ", "سُكُون", "صْ", "قَصْ - قَصْر", "قَصْرٌ")
            ),
            tracingStrokes = generateTracingPathForLetter("ص")
        ),
        LetterItem(
            id = 15,
            char = "ض",
            name = "ضَاد",
            word = "ضِفْدَع",
            englishTranslation = "Frog",
            accentColor = 0xFF10B981,
            shapes = LetterShapes(isolated = "ض", initial = "ضـ", medial = "ـضـ", final = "ـض"),
            harakat = listOf(
                HarakatPhoneme("َ", "فَتْحَة", "ضَ", "ضَ - ضَوْء", "ضَوْءٌ"),
                HarakatPhoneme("ُ", "ضَمَّة", "ضُ", "ضُ - ضُيُوف", "ضُيُوفٌ"),
                HarakatPhoneme("ِ", "كَسْرَة", "ضِ", "ضِ - ضِفْدَع", "ضِفْدَعٌ"),
                HarakatPhoneme("ْ", "سُكُون", "ضْ", "بَيْ - بَيْض", "بَيْضٌ")
            ),
            tracingStrokes = generateTracingPathForLetter("ض")
        ),
        LetterItem(
            id = 16,
            char = "ط",
            name = "طَاء",
            word = "طَيَّارَة",
            englishTranslation = "Airplane",
            accentColor = 0xFF38BDF8,
            shapes = LetterShapes(isolated = "ط", initial = "طـ", medial = "ـطـ", final = "ـط"),
            harakat = listOf(
                HarakatPhoneme("َ", "فَتْحَة", "طَ", "طَ - طَيَّارَة", "طَيَّارَةٌ"),
                HarakatPhoneme("ُ", "ضَمَّة", "طُ", "طُ - طُيُور", "طُيُورٌ"),
                HarakatPhoneme("ِ", "كَسْرَة", "طِ", "طِ - طِفْل", "طِفْلٌ"),
                HarakatPhoneme("ْ", "سُكُون", "طْ", "مَطْ - مَطَر", "مَطَرٌ")
            ),
            tracingStrokes = generateTracingPathForLetter("ط")
        ),
        LetterItem(
            id = 17,
            char = "ظ",
            name = "ظَاء",
            word = "ظَبْي",
            englishTranslation = "Antelope",
            accentColor = 0xFFD97706,
            shapes = LetterShapes(isolated = "ظ", initial = "ظـ", medial = "ـظـ", final = "ـظ"),
            harakat = listOf(
                HarakatPhoneme("َ", "فَتْحَة", "ظَ", "ظَ - ظَرْف", "ظَرْفٌ"),
                HarakatPhoneme("ُ", "ضَمَّة", "ظُ", "ظُ - ظُفُر", "ظُفُرٌ"),
                HarakatPhoneme("ِ", "كَسْرَة", "ظِ", "ظِ - ظِلّ", "ظِلٌّ"),
                HarakatPhoneme("ْ", "سُكُون", "ظْ", "عَظْ - عَظْم", "عَظْمٌ")
            ),
            tracingStrokes = generateTracingPathForLetter("ظ")
        ),
        LetterItem(
            id = 18,
            char = "ع",
            name = "عَيْن",
            word = "عُصْفُور",
            englishTranslation = "Sparrow",
            accentColor = 0xFF65C832,
            shapes = LetterShapes(isolated = "ع", initial = "عـ", medial = "ـعـ", final = "ـع"),
            harakat = listOf(
                HarakatPhoneme("َ", "فَتْحَة", "عَ", "عَ - عَيْن", "عَيْنٌ"),
                HarakatPhoneme("ُ", "ضَمَّة", "عُ", "عُ - عُصْفُور", "عُصْفُورٌ"),
                HarakatPhoneme("ِ", "كَسْرَة", "عِ", "عِ - عِنَب", "عِنَبٌ"),
                HarakatPhoneme("ْ", "سُكُون", "عْ", "لَعْ - لُعْبَة", "لُعْبَةٌ")
            ),
            tracingStrokes = generateTracingPathForLetter("ع")
        ),
        LetterItem(
            id = 19,
            char = "غ",
            name = "غَيْن",
            word = "غَزَال",
            englishTranslation = "Gazelle",
            accentColor = 0xFFEC4899,
            shapes = LetterShapes(isolated = "غ", initial = "غـ", medial = "ـغـ", final = "ـغ"),
            harakat = listOf(
                HarakatPhoneme("َ", "فَتْحَة", "غَ", "غَ - غَزَال", "غَزَالٌ"),
                HarakatPhoneme("ُ", "ضَمَّة", "غُ", "غُ - غُرَاب", "غُرَابٌ"),
                HarakatPhoneme("ِ", "كَسْرَة", "غِ", "غِ - غِطَاء", "غِطَاءٌ"),
                HarakatPhoneme("ْ", "سُكُون", "غْ", "مَغْ - مَغْنَاطِيس", "مَغْنَاطِيسٌ")
            ),
            tracingStrokes = generateTracingPathForLetter("غ")
        ),
        LetterItem(
            id = 20,
            char = "ف",
            name = "فَاء",
            word = "فَرَاشَة",
            englishTranslation = "Butterfly",
            accentColor = 0xFF8B5CF6,
            shapes = LetterShapes(isolated = "ف", initial = "فـ", medial = "ـفـ", final = "ـف"),
            harakat = listOf(
                HarakatPhoneme("َ", "فَتْحَة", "فَ", "فَ - فَرَاشَة", "فَرَاشَةٌ"),
                HarakatPhoneme("ُ", "ضَمَّة", "فُ", "فُ - فُلْفُل", "فُلْفُلٌ"),
                HarakatPhoneme("ِ", "كَسْرَة", "فِ", "فِ - فِيل", "فِيلٌ"),
                HarakatPhoneme("ْ", "سُكُون", "فْ", "ضَفْ - ضِفْدَع", "ضِفْدَعٌ")
            ),
            tracingStrokes = generateTracingPathForLetter("ف")
        ),
        LetterItem(
            id = 21,
            char = "ق",
            name = "قَاف",
            word = "قِطَّة",
            englishTranslation = "Cat",
            accentColor = 0xFFEA580C,
            shapes = LetterShapes(isolated = "ق", initial = "قـ", medial = "ـقـ", final = "ـق"),
            harakat = listOf(
                HarakatPhoneme("َ", "فَتْحَة", "قَ", "قَ - قَلَم", "قَلَمٌ"),
                HarakatPhoneme("ُ", "ضَمَّة", "قُ", "قُ - قُبَّعَة", "قُبَّعَةٌ"),
                HarakatPhoneme("ِ", "كَسْرَة", "قِ", "قِ - قِطَّة", "قِطَّةٌ"),
                HarakatPhoneme("ْ", "سُكُون", "قْ", "صَقْ - صَقْر", "صَقْرٌ")
            ),
            tracingStrokes = generateTracingPathForLetter("ق")
        ),
        LetterItem(
            id = 22,
            char = "ك",
            name = "كَاف",
            word = "كِتَاب",
            englishTranslation = "Book",
            accentColor = 0xFF2563EB,
            shapes = LetterShapes(isolated = "ك", initial = "كـ", medial = "ـكـ", final = "ـك"),
            harakat = listOf(
                HarakatPhoneme("َ", "فَتْحَة", "كَ", "كَ - كَلْب", "كَلْبٌ"),
                HarakatPhoneme("ُ", "ضَمَّة", "كُ", "كُ - كُرَة", "كُرَةٌ"),
                HarakatPhoneme("ِ", "كَسْرَة", "كِ", "كِ - كِتَاب", "كِتَابٌ"),
                HarakatPhoneme("ْ", "سُكُون", "كْ", "مَكْ - مَكْتَبَة", "مَكْتَبَةٌ")
            ),
            tracingStrokes = generateTracingPathForLetter("ك")
        ),
        LetterItem(
            id = 23,
            char = "ل",
            name = "لَام",
            word = "لَيْمُون",
            englishTranslation = "Lemon",
            accentColor = 0xFFFBBF24,
            shapes = LetterShapes(isolated = "ل", initial = "لـ", medial = "ـلـ", final = "ـل"),
            harakat = listOf(
                HarakatPhoneme("َ", "فَتْحَة", "لَ", "لَ - لَيْمُون", "لَيْمُونٌ"),
                HarakatPhoneme("ُ", "ضَمَّة", "لُ", "لُ - لُعْبَة", "لُعْبَةٌ"),
                HarakatPhoneme("ِ", "كَسْرَة", "لِ", "لِ - لِسَان", "لِسَانٌ"),
                HarakatPhoneme("ْ", "سُكُون", "لْ", "قَلْ - قَلْب", "قَلْبٌ")
            ),
            tracingStrokes = generateTracingPathForLetter("ل")
        ),
        LetterItem(
            id = 24,
            char = "م",
            name = "مِيم",
            word = "مَوْز",
            englishTranslation = "Banana",
            accentColor = 0xFF65C832,
            shapes = LetterShapes(isolated = "م", initial = "مـ", medial = "ـمـ", final = "ـم"),
            harakat = listOf(
                HarakatPhoneme("َ", "فَتْحَة", "مَ", "مَ - مَوْز", "مَوْزٌ"),
                HarakatPhoneme("ُ", "ضَمَّة", "مُ", "مُ - مُهَنْدِس", "مُهَنْدِسٌ"),
                HarakatPhoneme("ِ", "كَسْرَة", "مِ", "مِ - مِقَصّ", "مِقَصٌّ"),
                HarakatPhoneme("ْ", "سُكُون", "مْ", "شَمْ - شَمْس", "شَمْسٌ")
            ),
            tracingStrokes = generateTracingPathForLetter("م")
        ),
        LetterItem(
            id = 25,
            char = "ن",
            name = "نُون",
            word = "نَحْلَة",
            englishTranslation = "Bee",
            accentColor = 0xFFF59E0B,
            shapes = LetterShapes(isolated = "ن", initial = "نـ", medial = "ـنـ", final = "ـن"),
            harakat = listOf(
                HarakatPhoneme("َ", "فَتْحَة", "نَ", "نَ - نَحْلَة", "نَحْلَةٌ"),
                HarakatPhoneme("ُ", "ضَمَّة", "نُ", "نُ - نُجُوم", "نُجُومٌ"),
                HarakatPhoneme("ِ", "كَسْرَة", "نِ", "نِ - نِمْر", "نِمْرٌ"),
                HarakatPhoneme("ْ", "سُكُون", "نْ", "عِنْ - عِنَب", "عِنَبٌ")
            ),
            tracingStrokes = generateTracingPathForLetter("ن")
        ),
        LetterItem(
            id = 26,
            char = "هـ",
            name = "هَاء",
            word = "هُدْهُد",
            englishTranslation = "Hoopoe",
            accentColor = 0xFF8B5CF6,
            shapes = LetterShapes(isolated = "هـ", initial = "هـ", medial = "ـهـ", final = "ـه"),
            harakat = listOf(
                HarakatPhoneme("َ", "فَتْحَة", "هَ", "هَ - هَدِيَّة", "هَدِيَّةٌ"),
                HarakatPhoneme("ُ", "ضَمَّة", "هُ", "هُ - هُدْهُد", "هُدْهُدٌ"),
                HarakatPhoneme("ِ", "كَسْرَة", "هِ", "هِ - هِلَال", "هِلَالٌ"),
                HarakatPhoneme("ْ", "سُكُون", "هْ", "نَهْ - نَهْر", "نَهْرٌ")
            ),
            tracingStrokes = generateTracingPathForLetter("هـ")
        ),
        LetterItem(
            id = 27,
            char = "و",
            name = "وَاو",
            word = "وَرْدَة",
            englishTranslation = "Rose",
            accentColor = 0xFFEC4899,
            shapes = LetterShapes(isolated = "و", initial = "و", medial = "ـو", final = "ـو"),
            harakat = listOf(
                HarakatPhoneme("َ", "فَتْحَة", "وَ", "وَ - وَرْدَة", "وَرْدَةٌ"),
                HarakatPhoneme("ُ", "ضَمَّة", "وُ", "وُ - وُجُوه", "وُجُوهٌ"),
                HarakatPhoneme("ِ", "كَسْرَة", "وِ", "وِ - وِسَادَة", "وِسَادَةٌ"),
                HarakatPhoneme("ْ", "سُكُون", "وْ", "حَوْ - حَوْض", "حَوْضٌ")
            ),
            tracingStrokes = generateTracingPathForLetter("و")
        ),
        LetterItem(
            id = 28,
            char = "ي",
            name = "يَاء",
            word = "يَد",
            englishTranslation = "Hand",
            accentColor = 0xFF38BDF8,
            shapes = LetterShapes(isolated = "ي", initial = "يـ", medial = "ـيـ", final = "ـي"),
            harakat = listOf(
                HarakatPhoneme("َ", "فَتْحَة", "يَ", "يَ - يَد", "يَدٌ"),
                HarakatPhoneme("ُ", "ضَمَّة", "يُ", "يُ - يُوسُفِيّ", "يُوسُفِيٌّ"),
                HarakatPhoneme("ِ", "كَسْرَة", "يِ", "يِ - يَنَابِيع", "يَنَابِيعٌ"),
                HarakatPhoneme("ْ", "سُكُون", "يْ", "بَيْ - بَيْت", "بَيْتٌ")
            ),
            tracingStrokes = generateTracingPathForLetter("ي")
        )
    )

    val stories: List<StoryBook> = com.example.story.ArabicStoryCatalog.allStories.map { spec ->
        val firstQ = spec.questions.firstOrNull()
        StoryBook(
            id = spec.id,
            title = spec.titleAr,
            subtitle = spec.shortDescriptionAr,
            themeColor = spec.themeColorHex,
            pages = spec.pages.map { p ->
                StoryPage(
                    pageNumber = p.pageNumber,
                    text = p.textAr,
                    words = p.tappableWords,
                    highlightWord = p.tappableWords.firstOrNull().orEmpty(),
                    soundPrompt = p.spokenAudioText
                )
            },
            quizQuestion = firstQ?.promptAr ?: "",
            quizOptions = firstQ?.options?.map { it.labelAr } ?: emptyList(),
            correctOptionIndex = firstQ?.options?.indexOfFirst { it.isCorrect }?.coerceAtLeast(0) ?: 0
        )
    }

    val achievements: List<AchievementItem> = listOf(
        AchievementItem("ach_first_letter", "الْخُطْوَةُ الْأُولَى", "تَعَلَّمْتَ حَرْفَكَ الْأَوَّلَ بِنَجَاحٍ!", 10, "medal"),
        AchievementItem("ach_five_letters", "مُسْتَكْشِفُ الْحُرُوفِ", "أَتْقَنْتَ خَمْسَةَ حُرُوفٍ عَرَبِيَّةٍ!", 30, "trophy"),
        AchievementItem("ach_tracing_pro", "الْكَاتِبُ الصَّغِيرُ", "كَتَبْتَ الْحُرُوفَ بِدِقَّةٍ وَإِتْقَانٍ!", 50, "pencil"),
        AchievementItem("ach_game_champion", "بَطَلُ السِّبَاقِ", "فُزْتَ فِي لُعْبَةِ سِبَاقِ السَّيَّارَاتِ!", 70, "star"),
        AchievementItem("ach_balloon_master", "قَنَّاصُ الْبَالُونَاتِ", "فَرْقَعْتَ الْبَالُونَاتِ بِسُرْعَةٍ وَذَكَاءٍ!", 90, "balloon"),
        AchievementItem("ach_reading_star", "الْقَارِئُ الْمَاهِرُ", "قَرَأْتَ قِصَّتَكَ الْأُولَى كَامِلَةً!", 120, "book"),
        AchievementItem("ach_super_huroofi", "تَاجُ حُرُوفِي الذَّهَبِيّ", "أَتْقَنْتَ كُلَّ الْحُرُوفِ وَالْحَرَكَاتِ!", 200, "crown")
    )
}
