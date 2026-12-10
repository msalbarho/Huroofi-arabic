package com.example.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.LruCache
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.handwriting.GlyphBounds
import com.example.handwriting.GlyphInkMask
import com.example.handwriting.HandwritingLetterSpec
import com.example.handwriting.NotoArabicTracing

internal class NotoTracingGlyph(val outline: Path, val spec: HandwritingLetterSpec)

internal object NotoTracingGlyphs {
    private val cache = LruCache<Pair<String, String>, NotoTracingGlyph>(112)

    fun get(context: Context, base: HandwritingLetterSpec): NotoTracingGlyph? {
        val key = base.letterId to base.formType.name
        cache.get(key)?.let { return it }
        val face = ResourcesCompat.getFont(context, R.font.noto_naskh_arabic) ?: return null
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = face
            textSize = NotoArabicTracing.FONT_UNITS
            isLinearText = true
        }
        // The surrounding join controls are invisible. Android shapes the complete run.
        val run = NotoArabicTracing.shapingText(base)
        val outline = Path().apply { paint.getTextPath(run, 0, run.length, 0f, 0f, this) }
        if (outline.isEmpty) return null
        val bounds = RectF().also { outline.computeBounds(it, true) }
        val placement = NotoArabicTracing.placement(GlyphBounds(bounds.left, bounds.top, bounds.right, bounds.bottom))
        outline.transform(Matrix().apply {
            setScale(placement.scale, placement.scale)
            postTranslate(placement.x, placement.baseline)
        })
        val spec = NotoArabicTracing.registeredSpec(base, rasterizeForRegistration(outline))
        return NotoTracingGlyph(outline, spec).also { cache.put(key, it) }
    }

    private fun rasterizeForRegistration(outline: Path): GlyphInkMask {
        val side = NotoArabicTracing.MASK_SIDE
        val pixels = IntArray(side * side)
        val bitmap = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888)
        try {
            Canvas(bitmap).apply {
                scale(side.toFloat(), side.toFloat())
                drawPath(outline, Paint(Paint.ANTI_ALIAS_FLAG))
            }
            bitmap.getPixels(pixels, 0, side, 0, 0, side, side)
        } finally {
            bitmap.recycle()
        }
        // Only the registration sees this mask. The visible template stays vector.
        return GlyphInkMask(BooleanArray(pixels.size) { pixels[it] ushr 24 >= 112 }, side)
    }
}
