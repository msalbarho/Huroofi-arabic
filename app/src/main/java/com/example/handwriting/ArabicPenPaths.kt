package com.example.handwriting

import kotlin.math.ceil
import kotlin.math.hypot
import kotlin.math.min

/**
 * Educational pen centerlines in canvas units. The sampled points are the template
 * for both rendering and recognition. Font outlines are only a visual reference.
 */
internal object ArabicPenPaths {
    fun shallowBowl(top: Float): List<NormalizedPoint> = path(0.80f, top) {
        cubic(0.811f, top + 0.08f, 0.819f, top + 0.174f, 0.765f, top + 0.226f)
        cubic(0.711f, top + 0.278f, 0.645f, top + 0.275f, 0.50f, top + 0.275f)
        cubic(0.355f, top + 0.275f, 0.289f, top + 0.278f, 0.235f, top + 0.226f)
        cubic(0.181f, top + 0.174f, 0.189f, top + 0.08f, 0.20f, top)
    }

    // The far right lip is the turn between the crown and the descending bowl.
    fun jeemCrown(drop: Float = 0f): List<NormalizedPoint> = path(0.23f, 0.28f + drop) {
        cubic(0.32f, 0.18f + drop, 0.42f, 0.18f + drop, 0.54f, 0.245f + drop)
        cubic(0.61f, 0.283f + drop, 0.68f, 0.307f + drop, 0.74f, 0.285f + drop)
    }

    fun jeemBowl(drop: Float = 0f): List<NormalizedPoint> = path(0.74f, 0.285f + drop) {
        cubic(0.62f, 0.329f + drop, 0.47f, 0.352f + drop, 0.36f, 0.443f + drop)
        cubic(0.24f, 0.542f + drop, 0.20f, 0.679f + drop, 0.27f, 0.775f + drop)
        cubic(0.35f, 0.885f + drop, 0.57f, 0.867f + drop, 0.73f, 0.785f + drop)
    }

    fun seen(form: LetterFormType, drop: Float = 0f): List<NormalizedPoint> {
        val incoming = form == LetterFormType.MEDIAL || form == LetterFormType.FINAL
        val outgoing = form == LetterFormType.INITIAL || form == LetterFormType.MEDIAL
        return path(if (incoming) 0.90f else 0.84f, if (incoming) 0.66f else 0.405f + drop) {
            if (incoming) {
                cubic(0.856f, 0.66f, 0.866f, 0.55f, 0.855f, 0.457f + drop)
                cubic(0.851f, 0.424f + drop, 0.834f, 0.410f + drop, 0.84f, 0.45f + drop)
            }
            seenTeeth(drop)
            if (outgoing) {
                cubic(0.497f, 0.682f, 0.459f, 0.66f, 0.398f, 0.66f)
                line(NormalizedPoint(0.20f, 0.66f))
            } else {
                cubic(0.454f, 0.750f + drop, 0.399f, 0.788f + drop, 0.32f, 0.78f + drop)
                cubic(0.215f, 0.77f + drop, 0.168f, 0.673f + drop, 0.18f, 0.54f + drop)
            }
        }
    }

    private fun CurveBuilder.seenTeeth(drop: Float) {
        cubic(0.85f, 0.483f + drop, 0.829f, 0.553f + drop, 0.766f, 0.553f + drop)
        cubic(0.717f, 0.553f + drop, 0.725f, 0.484f + drop, 0.719f, 0.439f + drop)
        cubic(0.714f, 0.405f + drop, 0.694f, 0.409f + drop, 0.693f, 0.444f + drop)
        cubic(0.69f, 0.502f + drop, 0.693f, 0.557f + drop, 0.638f, 0.557f + drop)
        cubic(0.59f, 0.557f + drop, 0.602f, 0.49f + drop, 0.595f, 0.447f + drop)
        cubic(0.59f, 0.414f + drop, 0.571f, 0.416f + drop, 0.571f, 0.454f + drop)
        cubic(0.571f, 0.525f + drop, 0.558f, 0.589f + drop, 0.52f, 0.648f + drop)
    }

    /**
     * Saad and tah share a closed bowl at the baseline. Saad continues through
     * a tooth and either a left connector or a descending cup.
     */
    fun closedBowl(form: LetterFormType, hasTooth: Boolean): List<NormalizedPoint> {
        val incoming = form == LetterFormType.MEDIAL || form == LetterFormType.FINAL
        val baseline = if (hasTooth) 0.62f else 0.66f
        val join = if (hasTooth) 0.54f else 0.48f
        return path(if (incoming) 0.88f else join, baseline) {
            if (incoming) line(NormalizedPoint(join, baseline))
            cubic(join + 0.072f, baseline - 0.11f, 0.69f, baseline - 0.235f, 0.79f, baseline - 0.184f)
            cubic(0.872f, baseline - 0.142f, 0.857f, baseline - 0.035f, 0.80f, baseline - 0.013f)
            cubic(0.73f, baseline + 0.014f, 0.62f, baseline, join, baseline)
            if (hasTooth) {
                cubic(0.504f, baseline, 0.494f, baseline - 0.096f, 0.468f, baseline - 0.091f)
                cubic(0.445f, baseline - 0.087f, 0.446f, baseline - 0.035f, 0.43f, baseline)
            }
            if (hasTooth && form == LetterFormType.FINAL) {
                cubic(0.398f, 0.703f, 0.362f, 0.795f, 0.285f, 0.784f)
                cubic(0.213f, 0.774f, 0.184f, 0.682f, 0.184f, 0.525f)
            } else {
                cubic(0.399f, baseline + 0.018f, 0.31f, baseline + 0.004f, 0.20f, baseline + 0.004f)
            }
        }
    }

    fun meem(form: LetterFormType): List<NormalizedPoint> {
        val incoming = form == LetterFormType.MEDIAL || form == LetterFormType.FINAL
        val outgoing = form == LetterFormType.INITIAL || form == LetterFormType.MEDIAL
        return path(if (incoming) 0.88f else 0.57f, 0.56f) {
            if (incoming) line(NormalizedPoint(0.57f, 0.56f))
            cubic(0.58f, 0.484f, 0.644f, 0.385f, 0.712f, 0.405f)
            cubic(0.786f, 0.428f, 0.798f, 0.53f, 0.729f, 0.553f)
            cubic(0.676f, 0.571f, 0.624f, 0.56f, 0.57f, 0.56f)
            if (outgoing) {
                cubic(0.511f, 0.56f, 0.479f, 0.635f, 0.42f, 0.64f)
                line(NormalizedPoint(0.20f, 0.64f))
            } else {
                cubic(0.48f, 0.56f, 0.405f, 0.58f, 0.37f, 0.654f)
                cubic(0.34f, 0.721f, 0.352f, 0.785f, 0.352f, 0.85f)
            }
        }
    }

    // The isolated haa follows the six-step authored reference in Arabic Steps (tools/haa_trace.py).
    fun isolatedHaa(): List<NormalizedPoint> = path(0.28f, 0.38f) {
        cubic(0.34f, 0.23f, 0.43f, 0.13f, 0.53f, 0.16f)
        cubic(0.65f, 0.17f, 0.77f, 0.38f, 0.78f, 0.53f)
        cubic(0.79f, 0.69f, 0.60f, 0.85f, 0.47f, 0.80f)
        cubic(0.34f, 0.75f, 0.32f, 0.34f, 0.47f, 0.34f)
        cubic(0.65f, 0.34f, 0.64f, 0.70f, 0.47f, 0.80f)
        cubic(0.40f, 0.84f, 0.33f, 0.80f, 0.24f, 0.80f)
    }

    /**
     * Fits tangent quadratics within the existing adjacent segments. Keep the
     * endpoints, straight runs, reversals and repeated junctions of the taught path.
     */
    fun roundJoins(points: List<NormalizedPoint>): List<NormalizedPoint> {
        if (points.size < 3) return points
        val junctions = points.groupingBy { it }.eachCount()
        val builder = CurveBuilder(points.first())
        for (index in 1 until points.lastIndex) {
            val previous = points[index - 1]
            val knot = points[index]
            val next = points[index + 1]
            val incoming = distance(previous, knot)
            val outgoing = distance(knot, next)
            val radius = (min(incoming, outgoing) * 0.44f).coerceAtMost(0.09f)
            val cosine = if (radius > 0f) {
                ((knot.x - previous.x) * (next.x - knot.x) +
                    (knot.y - previous.y) * (next.y - knot.y)) / (incoming * outgoing)
            } else {
                1f
            }
            if (cosine <= -0.58f || cosine >= 0.998f || junctions.getValue(knot) > 1) {
                builder.line(knot)
            } else {
                builder.line(interpolate(knot, previous, radius / incoming))
                builder.quadratic(knot, interpolate(knot, next, radius / outgoing))
            }
        }
        builder.line(points.last())
        return builder.points.toList()
    }

    private fun path(startX: Float, startY: Float, draw: CurveBuilder.() -> Unit): List<NormalizedPoint> =
        CurveBuilder(NormalizedPoint(startX, startY)).apply(draw).points.toList()

    private class CurveBuilder(start: NormalizedPoint) {
        val points = mutableListOf(start)

        fun line(end: NormalizedPoint) {
            if (end != points.last()) points += end
        }

        fun quadratic(control: NormalizedPoint, end: NormalizedPoint) {
            val start = points.last()
            val steps = subdivisions(2f * maxOf(distance(start, control), distance(control, end)))
            for (index in 1 until steps) {
                val t = index.toFloat() / steps
                points += interpolate(interpolate(start, control, t), interpolate(control, end, t), t)
            }
            line(end)
        }

        fun cubic(x1: Float, y1: Float, x2: Float, y2: Float, x: Float, y: Float) {
            val start = points.last()
            val a = NormalizedPoint(x1, y1)
            val b = NormalizedPoint(x2, y2)
            val end = NormalizedPoint(x, y)
            val steps = subdivisions(3f * maxOf(distance(start, a), distance(a, b), distance(b, end)))
            for (index in 1 until steps) {
                val t = index.toFloat() / steps
                val s = 1f - t
                points += NormalizedPoint(
                    s * s * s * start.x + 3 * s * s * t * a.x + 3 * s * t * t * b.x + t * t * t * end.x,
                    s * s * s * start.y + 3 * s * s * t * a.y + 3 * s * t * t * b.y + t * t * t * end.y
                )
            }
            line(end)
        }
    }

    private fun distance(from: NormalizedPoint, to: NormalizedPoint): Float =
        hypot(to.x - from.x, to.y - from.y)

    private fun interpolate(from: NormalizedPoint, to: NormalizedPoint, ratio: Float) =
        NormalizedPoint(from.x + (to.x - from.x) * ratio, from.y + (to.y - from.y) * ratio)

    private fun subdivisions(speedBound: Float): Int =
        ceil(speedBound / 0.012f).toInt().coerceAtLeast(2)
}
