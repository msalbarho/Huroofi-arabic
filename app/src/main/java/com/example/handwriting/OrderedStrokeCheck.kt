package com.example.handwriting

import kotlin.math.ceil
import kotlin.math.hypot

/** Ordered, arc-spaced checkpoints adapted from Arabic Steps' tracing lesson. */
internal object OrderedStrokeCheck {
    fun isComplete(
        guide: List<NormalizedPoint>,
        ink: List<NormalizedPoint>,
        tolerance: Float
    ): Boolean {
        if (guide.size < 2 || ink.size < 2) return false
        val guideLength = length(guide)
        val inkLength = length(ink)
        if (inkLength < guideLength * 0.67f) return false

        val radius = (tolerance * 0.52f).coerceIn(0.048f, 0.082f)
        if (distance(ink.first(), guide.first()) > radius * 1.4f ||
            distance(ink.last(), guide.last()) > radius * 1.4f
        ) return false

        val checkpoints = AdvancedHandwritingEngine.resamplePolyline(
            guide, (ceil(guideLength / 0.037f).toInt() + 1).coerceAtLeast(3)
        )
        val samples = AdvancedHandwritingEngine.resamplePolyline(
            ink, (ceil(inkLength / 0.012f).toInt() + 1).coerceIn(3, 512)
        )
        var next = 0
        for (checkpoint in checkpoints.drop(1).dropLast(1)) {
            // One sample cannot consume multiple checkpoints in a small loop.
            while (next < samples.lastIndex && distance(checkpoint, samples[next]) > radius) next++
            if (next >= samples.lastIndex) return false
            next++
        }
        return true
    }

    private fun distance(a: NormalizedPoint, b: NormalizedPoint) = hypot(a.x - b.x, a.y - b.y)

    private fun length(points: List<NormalizedPoint>): Float {
        var length = 0f
        for (i in 1 until points.size) length += distance(points[i - 1], points[i])
        return length
    }
}
