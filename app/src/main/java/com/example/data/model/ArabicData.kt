package com.example.data.model

import androidx.compose.ui.graphics.Color

enum class CharacterCompanion(
    val id: String,
    val arabicName: String,
    val englishName: String,
    val roleTitle: String,
    val greeting: String,
    val themeColor: Long
) {
    BOY(
        id = "boy_zaid",
        arabicName = "زَيْد",
        englishName = "Zaid",
        roleTitle = "المُغَامِرُ الشُّجَاع",
        greeting = "مَرْحَبًا! أَنَا زَيْد، هَيَّا نَبْدَأُ رِحْلَتَنَا الْمُمْتِعَة فِي تَعَلُّمِ الْحُرُوفِ!",
        themeColor = 0xFF65C832
    ),
    GIRL(
        id = "girl_sarah",
        arabicName = "سَارَة",
        englishName = "Sarah",
        roleTitle = "البَطَلَةُ الذَّكِيَّة",
        greeting = "أَهْلًا بِكَ يَا صَدِيقِي! أَنَا سَارَة، سَنَتَعَلَّمُ الْقِرَاءَةَ وَالْكِتَابَةَ مَعًا!",
        themeColor = 0xFFEC4899
    ),
    ROBOT(
        id = "robot_robo",
        arabicName = "رَوْبُو",
        englishName = "Robo",
        roleTitle = "المُرْشِدُ التَّعْلِيمِيّ",
        greeting = "بِيبْ بُوبْ! أَنَا رَوْبُو، مُسْتَعِدٌّ لِمُسَاعَدَتِكَ فِي حَلِّ كُلِّ الْأَلْعَابِ!",
        themeColor = 0xFF38BDF8
    )
}

data class TracingPoint(val x: Float, val y: Float)

data class TracingStroke(
    val points: List<TracingPoint>,
    val startHint: String = "ابدأ من هنا",
    val order: Int = 1
)

data class LetterShapes(
    val isolated: String, // منفصل
    val initial: String,  // في البداية
    val medial: String,   // في الوسط
    val final: String     // في النهاية
)

data class HarakatPhoneme(
    val symbol: String,
    val name: String,
    val phonetic: String,
    val example: String,
    val exampleWord: String
)

data class LetterItem(
    val id: Int,
    val char: String,
    val name: String,
    val word: String,
    val englishTranslation: String,
    val targetCharColor: Long = 0xFFEF4444,
    val accentColor: Long = 0xFF38BDF8,
    val shapes: LetterShapes,
    val harakat: List<HarakatPhoneme>,
    val tracingStrokes: List<TracingStroke>,
    val drawableResName: String = ""
)

data class StoryPage(
    val pageNumber: Int,
    val text: String,
    val words: List<String>,
    val highlightWord: String,
    val soundPrompt: String
)

data class StoryBook(
    val id: String,
    val title: String,
    val subtitle: String,
    val themeColor: Long,
    val pages: List<StoryPage>,
    val quizQuestion: String,
    val quizOptions: List<String>,
    val correctOptionIndex: Int
)

data class VocabularyCard(
    val id: String,
    val word: String,
    val letter: String,
    val category: String,
    val translation: String,
    val emojiOrIcon: String
)

data class AchievementItem(
    val id: String,
    val title: String,
    val description: String,
    val requiredStars: Int,
    val iconType: String,
    val isUnlocked: Boolean = false
)
