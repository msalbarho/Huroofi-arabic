// Local build tool. Compile alongside app/src/main/java/com/example/handwriting/*.kt.
// Arguments: project directory, external HTML review path.
import com.example.handwriting.*
import java.awt.Font
import java.awt.Shape
import java.awt.font.FontRenderContext
import java.awt.geom.AffineTransform
import java.awt.geom.PathIterator
import java.awt.geom.Rectangle2D
import java.awt.image.BufferedImage
import java.io.File
import java.util.Locale
import kotlin.math.hypot
import kotlin.math.roundToInt

private val batch = listOf(
    "w_father", "w_mother", "w_bear", "w_hand", "w_mouth",
    "1", "w_cat", "w_water", "w_dates", "w_banana", "w_door", "w_sun", "w_moon", "w_camel",
    "w_sister", "w_fish", "w_milk", "w_read", "w_book", "w_star",
    "w_three", "w_apple", "w_giraffe", "w_pear"
)
private val rendering = FontRenderContext(null, true, true)
private val breaks = "اأإآدذرزوؤء"
private fun Float.f() = String.format(Locale.ROOT, "%.4f", this)
private fun pair(p: NormalizedPoint) = "${p.x.f()},${p.y.f()}"
private fun path(vararg xy: Float) = xy.toList().chunked(2).map { NormalizedPoint(it[0], it[1]) }
private fun distance(a: NormalizedPoint, b: NormalizedPoint) = hypot(a.x - b.x, a.y - b.y)

private fun Shape.svg(): String = buildString {
    val iter = getPathIterator(null)
    val buffer = FloatArray(6)
    while (!iter.isDone) {
        when (iter.currentSegment(buffer)) {
            PathIterator.SEG_MOVETO -> append("M" + buffer.take(2).joinToString(" ") { it.f() })
            PathIterator.SEG_LINETO -> append("L" + buffer.take(2).joinToString(" ") { it.f() })
            PathIterator.SEG_QUADTO -> append("Q" + buffer.take(4).joinToString(" ") { it.f() })
            PathIterator.SEG_CUBICTO -> append("C" + buffer.take(6).joinToString(" ") { it.f() })
            PathIterator.SEG_CLOSE -> append("Z")
        }
        iter.next()
    }
}

private fun mask(shape: Shape): GlyphInkMask {
    val side = 144
    val image = BufferedImage(side, side, BufferedImage.TYPE_BYTE_GRAY)
    val graphics = image.createGraphics()
    graphics.color = java.awt.Color.WHITE
    graphics.scale(side.toDouble(), side.toDouble())
    graphics.fill(shape)
    graphics.dispose()
    return GlyphInkMask(BooleanArray(side * side) {
        image.raster.getSample(it % side, it / side, 0) > 0
    }, side)
}

private fun localTransform(box: Rectangle2D): AffineTransform {
    val s = 0.76 / maxOf(box.width, box.height)
    return AffineTransform(s, 0.0, 0.0, s, 0.5 - box.centerX * s, 0.5 - box.centerY * s)
}

private fun AffineTransform.map(point: NormalizedPoint): NormalizedPoint {
    val out = transform(java.awt.geom.Point2D.Float(point.x, point.y), null)
    return NormalizedPoint(out.x.toFloat(), out.y.toFloat())
}

private fun form(previous: Boolean, next: Boolean) = when {
    previous && next -> LetterFormType.MEDIAL
    previous -> LetterFormType.FINAL
    next -> LetterFormType.INITIAL
    else -> LetterFormType.ISOLATED
}

private fun taughtStrokes(char: Char, form: LetterFormType, lamAlif: Boolean): HandwritingLetterSpec {
    fun stroke(points: List<NormalizedPoint>, dot: Boolean = false) =
        GuideStrokeSpec(1, points, StrokeDirection.RIGHT_TO_LEFT, "", dot)
    val base = ArabicHandwritingCatalog.getSpec(if (char == 'ه') "هـ" else char.toString(), form)
    return when {
        lamAlif -> base.copy(strokes = listOf(
            stroke(path(.70f,.12f, .66f,.38f, .57f,.62f, .43f,.77f, .30f,.82f)),
            stroke(path(.23f,.12f, .28f,.36f, .38f,.53f, .54f,.69f, .58f,.79f, .45f,.84f, .30f,.82f))
        ), dots = emptyList(), alternativeStrokePlans = emptyList())
        char == 'ء' -> base.copy(strokes = listOf(stroke(path(
            .60f,.31f, .48f,.23f, .37f,.29f, .35f,.40f, .46f,.52f, .63f,.55f, .46f,.61f, .28f,.72f
        ))), dots = emptyList(), alternativeStrokePlans = emptyList())
        char == 'ا' -> base.copy(strokes = base.bodyStrokes.filter {
            it.direction == StrokeDirection.TOP_TO_BOTTOM || it.direction == StrokeDirection.RIGHT_TO_LEFT
        }.sortedBy { if (it.direction == StrokeDirection.RIGHT_TO_LEFT) 0 else 1 },
            dots = emptyList(), alternativeStrokePlans = emptyList())
        char == 'ى' -> ArabicHandwritingCatalog.getSpec("ي", form).let {
            it.copy(strokes = it.bodyStrokes, dots = emptyList(), alternativeStrokePlans = emptyList())
        }
        char == 'ة' -> {
            val dots = listOf(DotSpec(.44f,.24f, DotPlacement.ABOVE), DotSpec(.58f,.23f, DotPlacement.ABOVE))
            val round = path(.70f,.69f, .60f,.69f, .45f,.70f, .32f,.61f, .32f,.47f,
                .43f,.38f, .55f,.42f, .62f,.52f, .60f,.64f, .49f,.70f)
            base.copy(strokes = listOf(stroke(if (form == LetterFormType.FINAL) round else round.drop(1))) +
                dots.map { stroke(listOf(NormalizedPoint(it.x, it.y)), true) },
                dots = dots, alternativeStrokePlans = emptyList())
        }
        else -> ArabicStepsStrokeSeeds.applyTo(base)
    }
}

private data class LetterGuide(
    val strokes: List<WordStroke>,
    val joinBefore: Boolean,
    val joinAfter: Boolean,
    val bounds: Rectangle2D
)

private fun buildWord(font: Font, id: String, level: Int, spelling: String): WordWritingModel {
    val glyphs = font.layoutGlyphVector(rendering, spelling.toCharArray(), 0, spelling.length, Font.LAYOUT_RIGHT_TO_LEFT)
    val outline = glyphs.outline
    val box = outline.bounds2D
    val scale = minOf(.60 / 1000, .55 / (-box.minY).coerceAtLeast(1.0),
        .28 / box.maxY.coerceAtLeast(1.0), 1.99 / box.width)
    val width = (box.width * scale + .24).coerceAtLeast(1.12)
    val aspect = (.24 + width * .76).toFloat()
    val whole = AffineTransform(scale, 0.0, 0.0, scale, width / 2 - box.centerX * scale, .65)
    val shaped = whole.createTransformedShape(outline)
    val byChar = (0 until glyphs.numGlyphs).groupBy(glyphs::getGlyphCharIndex)
    var run = 0
    val letters = mutableListOf<LetterGuide>()
    var reliable = true
    for (index in spelling.indices) {
        val pairStart = spelling[index] == 'ل' && spelling.getOrNull(index + 1) == 'ا'
        if (index > 0 && spelling[index] == 'ا' && spelling[index - 1] == 'ل') continue
        val indices = byChar[index].orEmpty() + if (pairStart) byChar[index + 1].orEmpty() else emptyList()
        val glyph = java.awt.geom.Path2D.Float().apply {
            indices.forEach { append(glyphs.getGlyphOutline(it), false) }
        }
        if (glyph.bounds2D.isEmpty) { reliable = false; continue }
        val char = spelling[index]
        val joinsBefore = index > 0 && spelling[index - 1] !in breaks && char != 'ء'
        val joinsAfter = !pairStart && index < spelling.lastIndex && char !in breaks && spelling[index + 1] != 'ء'
        if (!joinsBefore) run++
        val local = localTransform(glyph.bounds2D)
        val placement = AffineTransform(whole).apply { concatenate(local.createInverse()) }
        val base = taughtStrokes(char, form(joinsBefore, joinsAfter), pairStart)
        val glyphMask = mask(local.createTransformedShape(glyph))
        val registered = glyphMask.register(
            if (char in "أةاءى" || pairStart) base else ArabicContextualPenGuides.refine(base)
        )
        val paths = registered.strokes.map { stroke ->
            val mark = when {
                stroke.isDotStroke -> WordMark.DOT
                char == 'ء' || (char == 'أ' &&
                    stroke.direction !in setOf(StrokeDirection.TOP_TO_BOTTOM, StrokeDirection.RIGHT_TO_LEFT)) -> WordMark.HAMZA
                else -> WordMark.BODY
            }
            WordStroke(mark, run, stroke.points.map(placement::map))
        }
        val placedGlyph = whole.createTransformedShape(glyph)
        val entry = if (pairStart && joinsBefore) {
            // After reaching the foot of the ligature from the preceding letter, the
            // child can lift to begin the upper lam and alif movements.
            val bounds = placedGlyph.bounds2D
            val right = bounds.maxX.toFloat()
            val foot = (0..18).flatMap { dx ->
                (0..12).map { dy -> NormalizedPoint(right - dx * .004f, .60f + dy * .006f) }
            }.firstOrNull { p ->
                (0..8).all { i -> placedGlyph.contains((p.x - i * .003).toDouble(), p.y.toDouble()) }
            }
            if (foot == null) { reliable = false; emptyList() }
            else listOf(WordStroke(WordMark.BODY, run, List(9) { i ->
                NormalizedPoint(foot.x - i * .003f, foot.y)
            }))
        } else emptyList()
        letters += LetterGuide(entry + paths, joinsBefore, joinsAfter, placedGlyph.bounds2D)
    }
    val bodies = mutableListOf<WordStroke>()
    val details = mutableListOf<WordStroke>()
    for ((index, current) in letters.withIndex()) {
        val body = current.strokes.filter { it.mark == WordMark.BODY }
        val previous = letters.getOrNull(index - 1)
        if (current.joinBefore && previous?.joinAfter == true && body.isNotEmpty()) {
            val a = bodies.last().points.last()
            val b = body.first().points.first()
            fun line(from: NormalizedPoint, to: NormalizedPoint) = List(11) { item ->
                val f = item / 10f
                NormalizedPoint(from.x + (to.x - from.x) * f, from.y + (to.y - from.y) * f)
            }
            fun onInk(point: NormalizedPoint) = shaped.intersects(
                point.x.toDouble() - .005, point.y.toDouble() - .005, .01, .01
            )
            val direct = line(a, b)
            // Prefer the actual seam between adjacent shaped glyphs. Search there only;
            // a distant stroke in a neighboring letter can never serve as the join.
            val seam = ((previous.bounds.minX + current.bounds.maxX) / 2).toFloat()
            val candidates = (-2..2).flatMap { horizontal ->
                (0..16).map { vertical -> NormalizedPoint(seam + horizontal * .008f, .53f + vertical * .009f) }
            }.filter(::onInk)
            val aroundSeam = candidates.map { point -> line(a, point) + line(point, b).drop(1) }
            val checkpoints = (listOf(direct) + aroundSeam).minBy { candidate ->
                candidate.count { !onInk(it) }.toFloat() / candidate.size +
                    candidate.zipWithNext().sumOf { (p, q) -> distance(p, q).toDouble() } * .5
            }
            if (distance(a, b) > .19f || checkpoints.count(::onInk).toFloat() / checkpoints.size < .80f) {
                reliable = false
                println("$id ${spelling} seam ${pair(a)} → ${pair(b)} on ink ${checkpoints.count(::onInk)}/${checkpoints.size}")
            }
            if (distance(a, b) > .007f) bodies += WordStroke(WordMark.JOIN, body.first().run, checkpoints)
        }
        bodies += body
        details += current.strokes.filter { it.mark != WordMark.BODY }
    }
    val strokes = bodies + details.filter { it.mark == WordMark.HAMZA } + details.filter { it.mark == WordMark.DOT }
    val tested = strokes.flatMap {
        if (it.mark == WordMark.DOT) it.points else AdvancedHandwritingEngine.resamplePolyline(it.points, 24)
    }
    val agreement = tested.count { shaped.intersects(it.x.toDouble() - .019, it.y.toDouble() - .019, .038, .038) }
    if (agreement.toFloat() / tested.size < .90f) {
        reliable = false
        println("$id guide-to-Noto proximity: $agreement/${tested.size}")
    }
    return WordWritingModel(id, level, spelling, aspect, shaped.svg(), strokes, reliable)
}

private fun serialize(word: WordWritingModel): String = listOf(
    word.id, word.level, word.spelling, word.aspect.f(), word.orderedGuide, word.outline,
    word.strokes.joinToString(";") { "${it.mark}:${it.run}:${it.points.joinToString(" ", transform = ::pair)}" }
).joinToString("\t")

private fun preview(model: WordWritingModel): String = buildString {
    val width = (model.aspect - .24f) / .76f
    append("""<svg viewBox="-.12 -.08 ${width + .24} 1.05" aria-label="قالب ومسار ${model.spelling}">
        <path d="M0 .65 H${width}" stroke="#9ab0cd" stroke-width=".008"/>
        <path d="${model.outline}" fill="#cedbed"/>""")
    model.strokes.forEach { stroke ->
        val color = if (stroke.mark == WordMark.JOIN) "#b45112" else "#265a46"
        if (stroke.mark != WordMark.DOT) {
            append("""<polyline points="${stroke.points.joinToString(" ", transform = ::pair)}" stroke="$color" stroke-width=".009" fill="none"/>""")
        }
    }
    model.movements.forEachIndexed { i, stroke ->
        val start = stroke.points.first()
        val end = stroke.points.last()
        if (!stroke.isDotStroke) {
            append("""<circle cx="${end.x}" cy="${end.y}" r=".012" fill="none" stroke="#a53348" stroke-width=".005"/>""")
        }
        append("""<circle cx="${start.x}" cy="${start.y}" r=".014" fill="#277953"/>
            <text x="${start.x + .018}" y="${start.y - .016}" font-size=".044">${i + 1}</text>""")
    }
    append("</svg>")
}

fun main(args: Array<String>) {
    val root = File(args[0])
    val source = root.resolve("app/src/main/java/com/example/data/curriculum/ArabicVocabularyCatalog.kt")
    val textById = Regex("""RawWordSeed\("([^"]+)", "([^"]+)"""").findAll(source.readText())
        .associate { it.groupValues[1] to it.groupValues[2] }
    val font = Font.createFont(Font.TRUETYPE_FONT, root.resolve("app/src/main/res/font/noto_naskh_arabic.ttf"))
        .deriveFont(1000f)
    val words = batch.mapIndexed { index, id ->
        val spelling = WordHandwriting.spelling(textById.getValue(id))
        buildWord(font, id, if (index < 5) 1 else if (index < 14) 2 else if (index < 20) 3 else 4, spelling)
    }
    root.resolve("app/src/main/assets/word_writing_models.tsv").writeText(words.joinToString("\n", postfix = "\n", transform = ::serialize))
    File(args[1]).writeText(buildString {
        append("""<!doctype html><html lang="ar" dir="rtl"><meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>حروفي | مسارات كتابة الكلمات</title>
        <style>body{margin:auto;max-width:72rem;padding:1.5rem;background:#fff8eb;color:#203653;font:1rem system-ui}
        main{display:grid;grid-template-columns:repeat(auto-fit,minmax(270px,1fr));gap:1rem}
        article{border:1px solid #ddd5ca;border-radius:12px;padding:1rem;background:#fff}h2{margin:0}
        svg{display:block;width:100%;max-height:190px;direction:ltr}</style>
        <h1>حروفي — كتابة الكلمات المتصلة</h1>
        <p>الأرقام ترتيب العرض. الدائرة الخضراء بدايةُ الحركة، والحمراء نهايتُها. الخط البرتقالي وصلة تستمر دون رفع القلم، ويُرفع القلم بين المسارات المنفصلة. الخط الأفقي خط الأساس.</p><main>""")
        words.forEach { word ->
            append("<article><h2>${textById.getValue(word.id)}</h2><p>المستوى ${word.level} · ${word.id}</p>")
            if (!word.orderedGuide) append("<p>معاينة القالب للتدريب. تحتاج المسارات إلى مراجعة قبل اعتماد ترتيبها.</p>")
            append(preview(word))
            append("</article>")
        }
        append("</main></html>")
    })
    println("Words: ${words.size}; path geometry qualified: ${words.count { it.orderedGuide }}")
    println("Needs registration review: ${words.filterNot { it.orderedGuide }.joinToString { it.id }}")
}
