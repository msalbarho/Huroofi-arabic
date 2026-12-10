package com.example.handwriting

import kotlin.math.hypot
import kotlin.math.min

/** Display and input use height-relative units and a uniform scale on both axes. */
internal class HandwritingCanvasGeometry(width: Float, height: Float, paperAspect: Float = 1f) {
    val side = min(width / paperAspect, height).coerceAtLeast(0f)
    val paperWidth = side * paperAspect
    val contentWidth = (paperAspect - 0.24f) / 0.76f
    val left = (width - paperWidth) / 2f
    val top = (height - side) / 2f
    private val inset = side * 0.12f
    val scale = side - 2f * inset

    fun x(unitX: Float): Float = left + inset + unitX * scale
    fun y(unitY: Float): Float = top + inset + unitY * scale

    fun pointInPaper(x: Float, y: Float): NormalizedPoint? {
        if (side <= 0f || x !in left..(left + paperWidth) || y !in top..(top + side)) return null
        return NormalizedPoint((x - left - inset) / scale, (y - top - inset) / scale)
    }
}

// Persist unit coordinates, independent of the paper's pre-rotation dimensions.
internal fun packHandwritingInk(strokes: List<DrawnStroke>): List<FloatArray> =
    strokes.map { stroke ->
        FloatArray(stroke.points.size * 2) { index ->
            val point = stroke.points[index / 2]
            if (index % 2 == 0) point.x else point.y
        }
    }

internal fun restoreHandwritingInk(strokes: List<FloatArray>): List<DrawnStroke> =
    strokes.map { coordinates ->
        DrawnStroke(List(coordinates.size / 2) { index ->
            NormalizedPoint(coordinates[index * 2], coordinates[index * 2 + 1])
        })
    }

/** Tracks the primary pointer until release. Interrupted ink only lives in the preview. */
internal class HandwritingGesture(
    private val pointerId: Long,
    start: NormalizedPoint,
    private val preview: MutableList<NormalizedPoint>
) {
    init {
        preview.add(start)
    }

    fun move(id: Long, point: NormalizedPoint) {
        if (id != pointerId) return
        val last = preview.lastOrNull() ?: return
        // Drop only sub-pixel jitter while retaining corners and the exact release point.
        if (hypot(point.x - last.x, point.y - last.y) >= 0.0008f) preview.add(point)
    }

    fun release(id: Long, point: NormalizedPoint): DrawnStroke? {
        if (id != pointerId || preview.isEmpty()) return null
        if (point != preview.last()) preview.add(point)
        return DrawnStroke(preview.toList()).also { cancel() }
    }

    fun cancel() = preview.clear()
}
