package com.example.ui.components

import android.icu.text.BreakIterator
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import java.text.Normalizer
import java.util.Locale

// A letter and its combining marks, in the original UTF-16 offsets used by Compose.
private val letterClusters = Regex("\\p{L}[\\p{M}\\u200D]*")
private val vocalization = Regex("[\\p{M}&&[^\\u0653-\\u0655]]|\\u200D")

private fun letterIdentity(cluster: String): String =
    Normalizer.normalize(cluster, Normalizer.Form.NFD).replace(vocalization, "")

internal fun arabicLetterRange(text: String, target: String, occurrence: Int = 0): IntRange? {
    if (occurrence < 0) return null
    val letter = letterClusters.matchEntire(target.trim().trim('\u0640')) ?: return null
    val identity = letterIdentity(letter.value)
    return letterClusters.findAll(text)
        .filter { letterIdentity(it.value) == identity }
        .drop(occurrence)
        .firstOrNull()?.range
}

internal fun highlightedArabicWord(
    text: String,
    target: String,
    color: Color,
    occurrence: Int = 0
) = buildAnnotatedString {
    append(text)
    arabicLetterRange(text, target, occurrence)?.let { range ->
        // Color is a draw-only span. A font or weight span can split the shaping run.
        addStyle(SpanStyle(color = color), range.first, range.last + 1)
    }
}

// Sizing labels by visible units keeps added vowels from shrinking game and exercise text.
internal fun displayGraphemeCount(text: String): Int {
    val iterator = BreakIterator.getCharacterInstance(Locale.ROOT)
    iterator.setText(text)
    var count = 0
    while (iterator.next() != BreakIterator.DONE) count++
    return count
}
