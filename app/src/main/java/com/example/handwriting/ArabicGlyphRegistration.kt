package com.example.handwriting

import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

internal data class GlyphBounds(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    val width get() = right - left
    val height get() = bottom - top
    val centerX get() = (left + right) / 2f
    val centerY get() = (top + bottom) / 2f
}

internal data class ArabicGlyphPlacement(val scale: Float, val x: Float, val baseline: Float)

internal class GlyphInkMask(private val pixels: BooleanArray, private val side: Int) {
    private val groups by lazy { components() }

    private class Component(val points: List<NormalizedPoint>) {
        val bounds = points.bounds()
        val center = NormalizedPoint(
            points.sumOf { it.x.toDouble() }.toFloat() / points.size,
            points.sumOf { it.y.toDouble() }.toFloat() / points.size
        )
    }

    fun register(base: HandwritingLetterSpec): HandwritingLetterSpec {
        if (groups.isEmpty()) return base
        val nonDots = groups.toMutableList()
        val source = base.bodyStrokes.flatMap { it.points }.bounds()
        val target = nonDots.first().bounds
        var dots = emptyMap<NormalizedPoint, NormalizedPoint>()
        if (base.dots.isNotEmpty()) {
            // Use actual disconnected ink components. A dot never takes the main body.
            val detached = nonDots.drop(1).toMutableList()
            dots = base.dots.associate { dot ->
                val old = NormalizedPoint(dot.x, dot.y)
                val near = fit(source, target).map(old)
                val match = detached.minByOrNull { distance(it.center, near) }
                if (match != null) {
                    detached.remove(match)
                    nonDots.remove(match)
                }
                old to (match?.center ?: near)
            }
        }
        val body = BodyInk(nonDots.flatMap { it.points })
        val initialFit = fit(source, body.bounds)
        val representative = base.bodyStrokes.flatMap {
            AdvancedHandwritingEngine.resamplePolyline(it.points, 17)
        }
        val alignment = bestFit(initialFit, representative, body)
        val calibrations = mutableMapOf<List<NormalizedPoint>, List<NormalizedPoint>>()

        fun registerPlan(plan: List<GuideStrokeSpec>): List<GuideStrokeSpec> = plan.map { stroke ->
            val points = calibrations.getOrPut(stroke.points) {
                if (stroke.isDotStroke) listOf(dots[stroke.points.first()] ?: alignment.map(stroke.points.first()))
                else fitStroke(stroke.points, alignment, body)
            }
            stroke.copy(points = points)
        }
        return base.copy(
            strokes = registerPlan(base.strokes),
            dots = base.dots.map { dot ->
                val point = dots.getValue(NormalizedPoint(dot.x, dot.y))
                dot.copy(x = point.x, y = point.y)
            },
            alternativeStrokePlans = base.alternativeStrokePlans.map(::registerPlan)
        )
    }

    private fun bestFit(initial: Fit, points: List<NormalizedPoint>, body: BodyInk): Fit {
        // Fit the taught movement, not the outline traversal. Keep axes and order intact.
        val shifts = listOf(0f, -0.025f, 0.025f)
        val scales = listOf(1f, 0.88f, 1.07f)
        var best = initial
        var bestCost = Float.POSITIVE_INFINITY
        for (dx in shifts) for (dy in shifts) for (sx in scales) for (sy in scales) {
            val fit = initial.copy(
                scaleX = initial.scaleX * sx,
                scaleY = initial.scaleY * sy,
                x = initial.x + dx + (1f - sx) * initial.scaleX * initial.center.x,
                y = initial.y + dy + (1f - sy) * initial.scaleY * initial.center.y
            )
            val cost = points.sumOf { body.distanceToInk(fit.map(it)).toDouble() }.toFloat() / points.size +
                (abs(dx) + abs(dy)) * 0.14f + (abs(sx - 1f) + abs(sy - 1f)) * 0.009f
            if (cost < bestCost) {
                bestCost = cost
                best = fit
            }
        }
        return best
    }

    private fun fitStroke(points: List<NormalizedPoint>, fit: Fit, body: BodyInk): List<NormalizedPoint> {
        val placed = points.map(fit::map)
        val length = placed.zipWithNext().sumOf { (a, b) -> distance(a, b).toDouble() }
        if (length <= 0.025) return placed
        val samples = AdvancedHandwritingEngine.resamplePolyline(placed, (length * 125).roundToInt().coerceIn(8, 180))
        val movement = samples.mapIndexed { index, point ->
            val near = body.nearest(point)
            val d = distance(point, near)
            // Small corrections leave loops, joins and genuine changes of direction in the teaching path.
            val cap = if (index == 0 || index == samples.lastIndex) 0.12f else 0.097f
            val amount = if (d > 0.001f) d.coerceAtMost(cap) / d else 0f
            NormalizedPoint((near.x - point.x) * amount, (near.y - point.y) * amount)
        }
        return samples.mapIndexed { index, point ->
            val shift = if (index == 0 || index == samples.lastIndex) movement[index] else {
                val previous = movement[index - 1]
                val current = movement[index]
                val next = movement[index + 1]
                NormalizedPoint(
                    (previous.x + current.x * 2f + next.x) / 4f,
                    (previous.y + current.y * 2f + next.y) / 4f
                )
            }
            val fitted = NormalizedPoint(point.x + shift.x, point.y + shift.y)
            if (index == 0 || index == samples.lastIndex) body.endpointInsideInk(fitted) else fitted
        }
    }

    // Nearest ink is cached per sample cell and reused by all fit candidates and plans.
    private inner class BodyInk(private val points: List<NormalizedPoint>) {
        val bounds = points.bounds()
        private val occupied = BooleanArray(side * side).apply {
            points.forEach { this[cell(it)] = true }
        }
        private val nearest = arrayOfNulls<NormalizedPoint>(side * side)

        fun nearest(point: NormalizedPoint): NormalizedPoint {
            val cell = cell(point)
            if (occupied[cell]) return point
            return nearest[cell] ?: fromRing(cell).also { nearest[cell] = it }
        }

        fun distanceToInk(point: NormalizedPoint): Float = distance(point, nearest(point))

        fun endpointInsideInk(endpoint: NormalizedPoint): NormalizedPoint {
            val index = cell(endpoint)
            val x = index % side
            val y = index / side
            var closest = endpoint
            var cap = 0.021f
            for (yy in maxOf(1, y - 2)..minOf(side - 2, y + 2)) {
                for (xx in maxOf(1, x - 2)..minOf(side - 2, x + 2)) {
                    val candidate = yy * side + xx
                    if (occupied[candidate] && occupied[candidate - 1] && occupied[candidate + 1] &&
                        occupied[candidate - side] && occupied[candidate + side]
                    ) {
                        val inward = point(candidate)
                        val gap = distance(endpoint, inward)
                        if (gap < cap) {
                            closest = inward
                            cap = gap
                        }
                    }
                }
            }
            return closest
        }

        private fun fromRing(cell: Int): NormalizedPoint {
            val x = cell % side
            val y = cell / side
            for (radius in 1..(side / 3)) {
                var hit: NormalizedPoint? = null
                var closest = Int.MAX_VALUE
                fun check(xx: Int, yy: Int) {
                    if (xx !in 0 until side || yy !in 0 until side || !occupied[yy * side + xx]) return
                    val dx = xx - x
                    val dy = yy - y
                    val square = dx * dx + dy * dy
                    if (square < closest) {
                        closest = square
                        hit = point(yy * side + xx)
                    }
                }
                for (d in -radius..radius) {
                    check(x + d, y - radius)
                    check(x + d, y + radius)
                }
                for (d in (1 - radius) until radius) {
                    check(x - radius, y + d)
                    check(x + radius, y + d)
                }
                if (hit != null) return checkNotNull(hit)
            }
            val from = point(cell)
            return points.minBy { distance(from, it) }
        }
    }

    private fun components(): List<Component> {
        val remaining = pixels.copyOf()
        val queue = IntArray(pixels.size)
        val result = mutableListOf<Component>()
        for (start in remaining.indices) {
            if (!remaining[start]) continue
            var front = 0
            var end = 1
            queue[0] = start
            remaining[start] = false
            while (front < end) {
                val pixel = queue[front++]
                val x = pixel % side
                val y = pixel / side
                for (dy in -1..1) for (dx in -1..1) {
                    val nx = x + dx
                    val ny = y + dy
                    if (nx !in 0 until side || ny !in 0 until side) continue
                    val next = ny * side + nx
                    if (remaining[next]) {
                        remaining[next] = false
                        queue[end++] = next
                    }
                }
            }
            if (end >= 5) result.add(Component(List(end) { point(queue[it]) }))
        }
        return result.sortedByDescending { it.points.size }
    }

    private fun point(cell: Int) =
        NormalizedPoint((cell % side + 0.5f) / side, (cell / side + 0.5f) / side)

    private fun cell(point: NormalizedPoint): Int =
        (point.y * side).toInt().coerceIn(0, side - 1) * side +
            (point.x * side).toInt().coerceIn(0, side - 1)
}

private data class Fit(
    val scaleX: Float,
    val scaleY: Float,
    val x: Float,
    val y: Float,
    val center: NormalizedPoint
) {
    fun map(point: NormalizedPoint) = NormalizedPoint(point.x * scaleX + x, point.y * scaleY + y)
}

private fun fit(source: GlyphBounds, target: GlyphBounds): Fit {
    val sx = (target.width - 0.025f).coerceAtLeast(0.015f) / source.width.coerceAtLeast(0.02f)
    val sy = (target.height - 0.025f).coerceAtLeast(0.015f) / source.height.coerceAtLeast(0.02f)
    return Fit(sx, sy, target.centerX - source.centerX * sx, target.centerY - source.centerY * sy,
        NormalizedPoint(source.centerX, source.centerY))
}

private fun List<NormalizedPoint>.bounds(): GlyphBounds =
    GlyphBounds(minOf { it.x }, minOf { it.y }, maxOf { it.x }, maxOf { it.y })

private fun distance(a: NormalizedPoint, b: NormalizedPoint): Float = hypot(a.x - b.x, a.y - b.y)
