package com.example.ui.screens

import android.graphics.Matrix
import android.graphics.Path as AndroidPath
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.handwriting.DrawnStroke
import com.example.handwriting.GuideStrokeSpec
import com.example.handwriting.HandwritingCanvasGeometry
import com.example.handwriting.HandwritingGesture
import com.example.handwriting.HandwritingStage
import com.example.handwriting.NotoArabicTracing
import com.example.handwriting.NormalizedPoint
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.TracingPaperWarm
import com.example.ui.theme.TracingRuleBlue

@Composable
@OptIn(ExperimentalComposeUiApi::class)
internal fun LetterTracingCanvas(
    strokes: List<GuideStrokeSpec>,
    glyphOutline: AndroidPath?,
    stage: HandwritingStage,
    guideIndex: Int,
    partialGuideFraction: Float,
    demoRange: IntRange?,
    demoIndex: () -> Int,
    demoProgress: () -> Float,
    ink: List<DrawnStroke>,
    preview: MutableList<NormalizedPoint>,
    inputEnabled: Boolean,
    inputVersion: Int,
    description: String,
    onBegin: () -> Unit,
    onRelease: (DrawnStroke) -> Unit,
    modifier: Modifier = Modifier,
    paperAspect: Float = 1f,
    showFullTemplateDuringReplay: Boolean = true,
    showMovementPaths: Boolean = false,
    emphasizeStart: Boolean = false
) {
    val latestOnBegin = rememberUpdatedState(onBegin)
    val latestOnRelease = rememberUpdatedState(onRelease)
    val hasFullGuide = stage == HandwritingStage.WATCH_AND_LEARN ||
        stage == HandwritingStage.FULL_TRACING
    val paperInput = if (inputEnabled) {
        Modifier.pointerInput(preview, inputVersion, paperAspect) {
            awaitEachGesture {
                val down = awaitFirstDown()
                val gestureSize = size
                val geometry = HandwritingCanvasGeometry(size.width.toFloat(), size.height.toFloat(), paperAspect)
                val start = geometry.pointInPaper(down.position.x, down.position.y)
                    ?: return@awaitEachGesture
                down.consume()
                latestOnBegin.value()
                val gesture = HandwritingGesture(down.id.value, start, preview)
                try {
                    gestureEvents@ while (true) {
                        val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id }
                            ?: break
                        if (change.isConsumed || size != gestureSize) break
                        val point = geometry.pointInPaper(change.position.x, change.position.y) ?: break
                        change.consume()
                        // Preserve samples between dispatched events on fast curves.
                        for (sample in change.historical) {
                            val historicalPoint = geometry.pointInPaper(sample.position.x, sample.position.y)
                                ?: break@gestureEvents
                            gesture.move(change.id.value, historicalPoint)
                        }
                        if (!change.pressed) {
                            gesture.release(change.id.value, point)?.let(latestOnRelease.value)
                            break
                        }
                        gesture.move(change.id.value, point)
                    }
                } finally {
                    gesture.cancel()
                }
            }
        }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .then(paperInput)
            .testTag("tracing_canvas")
            .semantics { contentDescription = description }
            .drawWithCache {
                val geometry = HandwritingCanvasGeometry(size.width, size.height, paperAspect)
                val glyph = glyphOutline?.let { geometry.placeNotoGlyph(it) }
                val guides = strokes.map { stroke ->
                    val path = geometry.path(stroke.points)
                    val measure = PathMeasure().apply { setPath(path, false) }
                    CachedGuide(stroke, path, measure, geometry.position(stroke.points.first()))
                }
                val width = 8.dp.toPx().coerceAtMost(geometry.side * 0.038f)
                val corner = CornerRadius(20.dp.toPx().coerceAtMost(geometry.side * 0.08f))
                val paperOrigin = Offset(geometry.left, geometry.top)
                val paperSize = Size(geometry.paperWidth, geometry.side)
                val segment = Path()
                val rules = listOf(0.32f, NotoArabicTracing.BASELINE, 0.82f)
                onDrawBehind {
                    drawRoundRect(TracingPaperWarm, paperOrigin, paperSize, corner)
                    drawRoundRect(TracingRuleBlue, paperOrigin, paperSize, corner, style = Stroke(1.dp.toPx()))
                    for (baseline in rules) {
                        drawLine(
                            TracingRuleBlue.copy(alpha = 0.46f),
                            Offset(geometry.x(0f), geometry.y(baseline)),
                            Offset(geometry.x(geometry.contentWidth), geometry.y(baseline)),
                            1.dp.toPx()
                        )
                    }
                    val currentDemo = demoRange?.takeUnless { it.isEmpty() }
                        ?.let { demoIndex().coerceIn(it.first, it.last) }
                    if (showMovementPaths && hasFullGuide) {
                        for (guide in guides) drawGuide(guide, DeepBlue.copy(alpha = .20f), width * .78f)
                    }
                    if (glyph != null) {
                        if (hasFullGuide || (currentDemo != null && showFullTemplateDuringReplay)) {
                            val alpha = if (stage == HandwritingStage.WATCH_AND_LEARN) 0.44f else 0.23f
                            drawPath(glyph, DeepBlue.copy(alpha = alpha))
                        }
                    }
                    if (currentDemo != null) {
                        guides.getOrNull(currentDemo)?.let { guide ->
                            val progress = demoProgress().coerceIn(0f, 1f)
                            val distance = guide.measure.length * progress
                            if (guide.measure.length > 0f) {
                                segment.reset()
                                if (guide.measure.getSegment(0f, distance, segment, true)) {
                                    drawPath(segment, DeepPurple.copy(alpha = 0.42f), style = roundedStroke(width * 0.34f))
                                }
                                drawCircle(DeepPurple, width * 0.70f, guide.measure.getPosition(distance))
                            } else {
                                drawGuide(guide, DeepPurple, width)
                            }
                            drawStartAndDirection(guide, width, emphasizeStart, showMovementPaths)
                        }
                    } else if (stage != HandwritingStage.FREE_WRITING || (showMovementPaths && emphasizeStart)) {
                        guides.getOrNull(guideIndex)?.let { guide ->
                            if (stage == HandwritingStage.PARTIAL_ASSISTANCE && guide.stroke.isDotStroke) {
                                for (other in guides.drop(guideIndex + 1)) {
                                    if (other.stroke.isDotStroke) {
                                        drawGuide(other, DeepBlue.copy(alpha = 0.22f), width)
                                    }
                                }
                            }
                            if (!hasFullGuide && !guide.stroke.isDotStroke) {
                                segment.reset()
                                guide.measure.getSegment(0f, guide.measure.length * partialGuideFraction, segment, true)
                                drawPath(segment, DeepBlue.copy(alpha = 0.40f), style = roundedStroke(width * 0.45f))
                            }
                            drawStartAndDirection(guide, width, emphasizeStart, showMovementPaths)
                        }
                    }
                }
            }
    ) {
        Canvas(
            Modifier.matchParentSize().drawWithCache {
                val geometry = HandwritingCanvasGeometry(size.width, size.height, paperAspect)
                val width = 7.dp.toPx().coerceAtMost(geometry.side * 0.032f)
                val inkStyle = roundedStroke(width)
                val completed = ink.map { geometry.position(it.points.first()) to geometry.path(it.points) }
                onDrawBehind {
                    for ((index, path) in completed.withIndex()) {
                        if (ink[index].points.size == 1) drawCircle(DeepPurple, width * 0.66f, path.first)
                        else drawPath(path.second, DeepPurple, style = inkStyle)
                    }
                }
            }
        ) {}
        Canvas(Modifier.matchParentSize()) {
            if (preview.isNotEmpty()) {
                val geometry = HandwritingCanvasGeometry(size.width, size.height, paperAspect)
                val width = 7.dp.toPx().coerceAtMost(geometry.side * 0.032f)
                if (preview.size == 1) drawCircle(DeepPurple, width * 0.66f, geometry.position(preview.first()))
                else drawPath(geometry.path(preview), DeepPurple, style = roundedStroke(width))
            }
        }
    }
}

private fun HandwritingCanvasGeometry.placeNotoGlyph(outline: AndroidPath): Path {
    val transform = Matrix().apply {
        setScale(scale, scale)
        postTranslate(x(0f), y(0f))
    }
    val placed = AndroidPath()
    outline.transform(transform, placed)
    return placed.asComposePath()
}

private class CachedGuide(
    val stroke: GuideStrokeSpec,
    val path: Path,
    val measure: PathMeasure,
    val start: Offset
)

private fun HandwritingCanvasGeometry.position(point: NormalizedPoint): Offset =
    Offset(x(point.x), y(point.y))

private fun HandwritingCanvasGeometry.path(points: List<NormalizedPoint>): Path = Path().apply {
    val first = points.first()
    moveTo(x(first.x), y(first.y))
    for (index in 1 until points.size) {
        val point = points[index]
        lineTo(x(point.x), y(point.y))
    }
}

private fun roundedStroke(width: Float) = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round)

private fun DrawScope.drawGuide(guide: CachedGuide, color: Color, width: Float) {
    if (guide.measure.length > 0f) drawPath(guide.path, color, style = roundedStroke(width))
    else drawCircle(color, width * 0.66f, guide.start)
}

private fun DrawScope.drawStartAndDirection(
    guide: CachedGuide,
    width: Float,
    emphasizeStart: Boolean,
    motorGoal: Boolean
) {
    val length = guide.measure.length
    val marker = if (guide.stroke.isDotStroke) width else minOf(width, length * 0.32f)
    if (emphasizeStart) drawCircle(FreshGreen.copy(alpha = .28f), marker * 1.55f, guide.start)
    drawCircle(Color.White, marker * 0.94f, guide.start)
    drawCircle(DarkGreen, marker * 0.75f, guide.start)
    drawCircle(FreshGreen, marker * 0.54f, guide.start)
    if (guide.stroke.isDotStroke || length <= 0f) return

    val end = guide.measure.getPosition(length)
    if (motorGoal) {
        val goalRadius = if ((end - guide.start).getDistance() <= marker) marker * 1.14f else marker * .66f
        drawCircle(DeepPurple.copy(alpha = .80f), goalRadius, end, style = Stroke(marker * .23f))
    } else {
        drawCircle(DarkGreen.copy(alpha = 0.70f), marker * 0.44f, end, style = Stroke(marker * 0.17f))
    }
    val distance = (width * 2.8f).coerceAtMost(length * 0.56f)
    val tip = guide.measure.getPosition(distance)
    val tangent = guide.measure.getTangent(distance)
    if (tangent.getDistance() < 0.001f) return
    val direction = tangent / tangent.getDistance()
    val perpendicular = Offset(-direction.y, direction.x)
    val tail = tip - direction * (marker * 1.02f)
    val wing = perpendicular * (marker * 0.62f)
    drawLine(DarkGreen, tail + wing, tip, marker * 0.28f, StrokeCap.Round)
    drawLine(DarkGreen, tip, tail - wing, marker * 0.28f, StrokeCap.Round)
}
