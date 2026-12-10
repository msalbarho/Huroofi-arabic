package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.getTextLayoutResult
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.sp

@Composable
internal fun ArabicExampleWord(
    word: String,
    target: String,
    color: Color,
    highlight: Color,
    modifier: Modifier = Modifier
) {
    val annotated = remember(word, target, highlight) { highlightedArabicWord(word, target, highlight) }
    val style = arabicDisplayTextStyle().copy(
        color = color,
        fontWeight = FontWeight.ExtraBold,
        textAlign = TextAlign.Center,
        textDirection = TextDirection.Rtl
    )
    val measurer = rememberTextMeasurer(cacheSize = 0)
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val width = constraints.maxWidth
        if (width > 0) {
            val result = remember(annotated, style, measurer, width) {
                measureArabicExampleWord(measurer, annotated, style, width)
            }
            // Paint the layout whose visible end was checked, using its original width and baseline.
            Canvas(
                Modifier.fillMaxWidth()
                    .height(with(LocalDensity.current) { result.size.height.toDp() })
                    .semantics {
                        text = annotated
                        getTextLayoutResult { layouts -> layouts.add(result) }
                    }
            ) {
                drawText(result)
            }
        }
    }
}

internal fun measureArabicExampleWord(
    measurer: TextMeasurer,
    text: AnnotatedString,
    style: TextStyle,
    availableWidth: Int
): TextLayoutResult {
    val constraints = Constraints.fixedWidth(availableWidth)
    fun measure(size: Float) = measurer.measure(
        text = text,
        style = style.copy(fontSize = size.sp),
        overflow = TextOverflow.Visible,
        constraints = constraints
    )
    fun TextLayoutResult.showsWholeWord() =
        lineCount == 1 && getLineEnd(0, visibleEnd = true) == text.length && !hasVisualOverflow

    val preferred = measure(34f)
    if (preferred.showsWholeWord()) return preferred

    // Leave wrapping enabled during measurement so that a split word is detected, not truncated.
    var smallestSize = 8f
    var best = measure(smallestSize)
    while (!best.showsWholeWord() && smallestSize > .125f) {
        smallestSize /= 2f
        best = measure(smallestSize)
    }
    var upperSize = 34f
    repeat(12) {
        val middle = (smallestSize + upperSize) / 2f
        val candidate = measure(middle)
        if (candidate.showsWholeWord()) {
            best = candidate
            smallestSize = middle
        } else {
            upperSize = middle
        }
    }
    return best
}
