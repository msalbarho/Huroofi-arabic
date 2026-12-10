package com.example.report

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.analytics.DashboardTimeRange
import com.example.analytics.ParentsDashboardSnapshot
import com.example.analytics.SkillStatus
import com.example.localization.ParentSupportedLanguage
import com.example.localization.ParentStringResources
import com.example.localization.createLocalizedContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.DateFormat
import java.util.Date

data class GeneratedPdfReport(
    val file: File,
    val pageCount: Int,
    val sizeBytes: Long,
    val childName: String,
    val language: ParentSupportedLanguage,
    val timeRange: DashboardTimeRange,
    val reportTextSummary: String
)

/**
 * Generates clean, multi-page A4 educational PDF reports offline using Android PdfDocument + StaticLayout
 * (preserving proper Arabic shaping/tashkeel and localized UI strings across all 8 Parent languages).
 */
class EducationalReportExporter(private val context: Context) {

    private val appContext = context.applicationContext

    private fun exportsDir(): File = File(appContext.cacheDir, "report_exports").apply { mkdirs() }

    suspend fun generateReport(
        snapshot: ParentsDashboardSnapshot,
        language: ParentSupportedLanguage,
        timeRange: DashboardTimeRange,
        nowMillis: Long = System.currentTimeMillis()
    ): GeneratedPdfReport = withContext(Dispatchers.IO) {
        cleanupExportedCache()

        val lCtx = appContext.createLocalizedContext(language)
        val isRtl = language.isRtl
        val summaryBuilder = StringBuilder()

        val doc = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val margin = 36f
        val contentWidth = (pageWidth - margin * 2).toInt()
        val footerReserve = 42f

        var currentPageNumber = 1
        var currentPage = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, currentPageNumber).create())
        var canvas: Canvas = currentPage.canvas
        var y = margin

        val regularFace = ResourcesCompat.getFont(appContext, R.font.ibm_plex_sans_arabic_regular)
            ?: Typeface.DEFAULT
        val semiFace = ResourcesCompat.getFont(appContext, R.font.ibm_plex_sans_arabic_semibold)
            ?: regularFace
        val boldFace = ResourcesCompat.getFont(appContext, R.font.ibm_plex_sans_arabic_bold)
            ?: Typeface.DEFAULT_BOLD
        val headerTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 18f
            typeface = boldFace
        }
        val headerSubtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(224, 242, 254)
            textSize = 10.5f
            typeface = regularFace
        }
        val sectionTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(30, 64, 175)
            textSize = 13.5f
            typeface = semiFace
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(30, 41, 59)
            textSize = 10.2f
            typeface = regularFace
        }
        val boldBodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(15, 23, 42)
            textSize = 10.5f
            typeface = boldFace
        }
        val mutedPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(71, 85, 105)
            textSize = 9.2f
            typeface = regularFace
        }
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG)

        fun drawFooter() {
            val footerText = "${lCtx.getString(R.string.pdf_footer_offline_notice)}  •  ${
                lCtx.getString(R.string.pdf_page_number_format, currentPageNumber)
            }"
            accentPaint.color = Color.rgb(226, 232, 240)
            accentPaint.strokeWidth = 1f
            canvas.drawLine(margin, pageHeight - 32f, pageWidth - margin, pageHeight - 32f, accentPaint)
            drawStaticText(canvas, footerText, mutedPaint, margin, pageHeight - 26f, contentWidth, isRtl)
        }

        fun ensureSpace(requiredHeight: Float) {
            if (y + requiredHeight > pageHeight - footerReserve) {
                drawFooter()
                doc.finishPage(currentPage)
                currentPageNumber++
                currentPage = doc.startPage(
                    PdfDocument.PageInfo.Builder(pageWidth, pageHeight, currentPageNumber).create()
                )
                canvas = currentPage.canvas
                y = margin
                // Subtle continuation banner
                accentPaint.color = Color.rgb(241, 245, 249)
                canvas.drawRoundRect(
                    RectF(margin, y, pageWidth - margin, y + 24f),
                    8f,
                    8f,
                    accentPaint
                )
                val contHeader = "${lCtx.getString(R.string.pdf_report_title)} — ${snapshot.overview.childName}"
                drawStaticText(canvas, contHeader, boldBodyPaint, margin + 8f, y + 5f, contentWidth - 16, isRtl)
                y += 34f
            }
        }

        fun drawSectionHeader(title: String) {
            ensureSpace(34f)
            accentPaint.color = Color.rgb(239, 246, 255)
            canvas.drawRoundRect(
                RectF(margin, y, pageWidth - margin, y + 24f),
                8f,
                8f,
                accentPaint
            )
            accentPaint.color = Color.rgb(37, 99, 235)
            val barX = if (isRtl) pageWidth - margin - 5f else margin
            canvas.drawRect(barX, y + 3f, barX + 5f, y + 21f, accentPaint)
            drawStaticText(canvas, title, sectionTitlePaint, margin + 10f, y + 4f, contentWidth - 20, isRtl)
            summaryBuilder.appendLine("\n[$title]")
            y += 30f
        }

        fun drawLineItem(text: String, paint: TextPaint = bodyPaint, extraGap: Float = 4f) {
            val layout = buildStaticLayout(text, paint, contentWidth - 8, isRtl)
            ensureSpace(layout.height + extraGap)
            canvas.save()
            canvas.translate(margin + 4f, y)
            layout.draw(canvas)
            canvas.restore()
            summaryBuilder.appendLine(text)
            y += layout.height + extraGap
        }

        // --- PAGE 1 TOP HERO BANNER ---
        val heroRect = RectF(margin, y, pageWidth - margin, y + 86f)
        accentPaint.color = Color.rgb(30, 64, 175)
        canvas.drawRoundRect(heroRect, 14f, 14f, accentPaint)

        // Small golden emblem inside hero banner
        val emblemCenterX = if (isRtl) margin + 32f else pageWidth - margin - 32f
        val emblemCenterY = y + 43f
        accentPaint.color = Color.rgb(250, 204, 21)
        canvas.drawCircle(emblemCenterX, emblemCenterY, 20f, accentPaint)
        accentPaint.color = Color.rgb(30, 64, 175)
        val starEmblemPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(30, 64, 175)
            textSize = 18f
            typeface = boldFace
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("ح", emblemCenterX, emblemCenterY + 6f, starEmblemPaint)

        val heroTitle = lCtx.getString(R.string.pdf_report_title)
        val rangeLabel = lCtx.getString(ParentStringResources.timeRangeRes(timeRange))
        val formattedDate = DateFormat.getDateTimeInstance(
            DateFormat.MEDIUM,
            DateFormat.SHORT,
            language.locale
        ).format(Date(nowMillis))
        val heroMeta = lCtx.getString(
            R.string.pdf_header_meta_format,
            snapshot.overview.childName,
            snapshot.overview.currentLevel,
            snapshot.overview.stars,
            rangeLabel,
            formattedDate
        )
        drawStaticText(canvas, heroTitle, headerTitlePaint, margin + 14f, y + 12f, contentWidth - 74, isRtl)
        drawStaticText(canvas, heroMeta, headerSubtitlePaint, margin + 14f, y + 40f, contentWidth - 74, isRtl)
        summaryBuilder.appendLine(heroTitle)
        summaryBuilder.appendLine(heroMeta)
        y += 98f

        // --- SECTION 1: OVERVIEW KPI ---
        drawSectionHeader(lCtx.getString(R.string.parent_section_overview))
        val ov = snapshot.overview
        val overviewKpis = listOf(
            lCtx.getString(R.string.pdf_kpi_mastery_format, ov.overallMasteryPercent),
            lCtx.getString(R.string.pdf_kpi_letters_format, ov.masteredLettersCount, ov.inProgressLettersCount),
            lCtx.getString(R.string.pdf_kpi_attempts_format, ov.totalAttempts, ov.independentAttempts, ov.assistedAttempts),
            lCtx.getString(R.string.pdf_kpi_accuracy_format, ov.totalCorrect, ov.totalWrong),
            lCtx.getString(R.string.pdf_kpi_time_format, ov.activeMinutesToday, ov.activeMinutes7Days, ov.activeMinutesAllTime, ov.activeDaysCount)
        )
        overviewKpis.forEach { drawLineItem("• $it", bodyPaint, 3f) }

        // --- SECTION 2: 13 EDUCATIONAL SKILLS ---
        drawSectionHeader(lCtx.getString(R.string.parent_section_skills))
        snapshot.skills.forEach { skill ->
            ensureSpace(26f)
            val skillName = lCtx.getString(ParentStringResources.skillTitleRes(skill.skillType))
            val statusLabel = lCtx.getString(ParentStringResources.skillStatusRes(skill.status))
            val rowText = "$skillName — ${skill.masteryPercent}% ($statusLabel | ${skill.attemptsCount})"
            drawStaticText(canvas, rowText, boldBodyPaint, margin + 4f, y, contentWidth - 110, isRtl)
            summaryBuilder.appendLine(rowText)

            // Progress bar
            val barWidth = 88f
            val barX = if (isRtl) margin + 4f else pageWidth - margin - barWidth - 4f
            val barY = y + 4f
            accentPaint.color = Color.rgb(226, 232, 240)
            canvas.drawRoundRect(RectF(barX, barY, barX + barWidth, barY + 8f), 4f, 4f, accentPaint)
            accentPaint.color = when (skill.status) {
                SkillStatus.MASTERED -> Color.rgb(22, 163, 74)
                SkillStatus.NEEDS_REVIEW -> Color.rgb(217, 119, 6)
                SkillStatus.LEARNING -> Color.rgb(37, 99, 235)
                else -> Color.rgb(148, 163, 184)
            }
            val fillW = (barWidth * (skill.masteryPercent.coerceIn(0, 100) / 100f)).coerceAtLeast(if (skill.masteryPercent > 0) 4f else 0f)
            canvas.drawRoundRect(RectF(barX, barY, barX + fillW, barY + 8f), 4f, 4f, accentPaint)
            y += 22f
        }

        // --- SECTION 3: 28 LETTERS GRID & HANDWRITING ---
        drawSectionHeader(lCtx.getString(R.string.parent_section_letters_hw))
        val cols = 4
        val cellW = (contentWidth / cols).toFloat()
        val cellH = 34f
        snapshot.letters.chunked(cols).forEach { rowLetters ->
            ensureSpace(cellH + 6f)
            rowLetters.forEachIndexed { colIdx, letter ->
                val cx = if (isRtl) {
                    pageWidth - margin - (colIdx + 1) * cellW
                } else {
                    margin + colIdx * cellW
                }
                val cellRect = RectF(cx + 2f, y, cx + cellW - 2f, y + cellH - 4f)
                accentPaint.color = when (letter.status) {
                    SkillStatus.MASTERED -> Color.rgb(220, 252, 231)
                    SkillStatus.NEEDS_REVIEW -> Color.rgb(254, 243, 199)
                    SkillStatus.LEARNING -> Color.rgb(219, 234, 254)
                    else -> Color.rgb(248, 250, 252)
                }
                canvas.drawRoundRect(cellRect, 6f, 6f, accentPaint)
                val label = "${letter.char} (${letter.letterName}) ${letter.masteryPercent}%"
                drawStaticText(canvas, label, bodyPaint, cellRect.left + 4f, cellRect.top + 6f, (cellRect.width() - 8f).toInt(), isRtl)
                summaryBuilder.append(label).append(" | ")
            }
            summaryBuilder.appendLine()
            y += cellH
        }
        val hw = snapshot.handwriting
        drawLineItem(
            lCtx.getString(
                R.string.pdf_handwriting_summary_format,
                hw.totalAttempts,
                hw.freeWritingPassed,
                hw.freeWritingAttempts,
                hw.averageOverallScore
            ),
            boldBodyPaint,
            4f
        )
        if (hw.errorBreakdown.isNotEmpty()) {
            val errLine = hw.errorBreakdown.entries.joinToString(" • ") { (cat, count) ->
                "${lCtx.getString(ParentStringResources.handwritingErrorRes(cat))}: $count"
            }
            drawLineItem("${lCtx.getString(R.string.parent_hw_error_breakdown)}: $errLine", bodyPaint, 4f)
        }

        // --- SECTION 4: READING CASTLE (6 ROOMS) & VOCABULARY ---
        drawSectionHeader(lCtx.getString(R.string.parent_section_vocab_reading))
        val vr = snapshot.vocabularyAndReading
        drawLineItem(
            lCtx.getString(
                R.string.pdf_vocab_summary_format,
                vr.masteredWordIdsCount,
                vr.totalCatalogWords,
                vr.masteredSyllablesCount,
                vr.masteredSentencesCount,
                vr.masteredComprehensionCount
            ),
            bodyPaint,
            4f
        )
        vr.roomItems.forEach { room ->
            val roomName = lCtx.getString(ParentStringResources.readingRoomRes(room.roomId))
            drawLineItem(
                "• $roomName: ${room.masteryPercent}% (${room.completedItemsCount}/${room.totalItemsCount})",
                bodyPaint,
                2f
            )
        }

        // --- SECTION 5: STORIES (20) & GAMES (12) ---
        drawSectionHeader(lCtx.getString(R.string.parent_section_stories_games))
        val st = snapshot.stories
        drawLineItem(
            lCtx.getString(
                R.string.pdf_stories_summary_format,
                st.completedStoriesCount,
                st.totalStories,
                st.independentReadStoriesCount,
                st.listeningOnlyCompletedCount,
                st.totalComprehensionCorrect,
                st.totalComprehensionQuestionsAnswered
            ),
            bodyPaint,
            4f
        )
        val gm = snapshot.games
        drawLineItem(
            lCtx.getString(
                R.string.pdf_games_summary_format,
                gm.totalSessionsPlayed,
                gm.distinctGamesPlayedCount,
                gm.totalGameStars,
                gm.collectiblesCount
            ),
            bodyPaint,
            4f
        )
        val playedGames = gm.items.filter { it.sessionsPlayed > 0 || it.attemptCount > 0 }
        if (playedGames.isNotEmpty()) {
            val gamesText = playedGames.joinToString(" • ") { item ->
                "${lCtx.getString(ParentStringResources.gameTitleRes(item.gameType))}: ${item.sessionsPlayed} (${item.bestScore})"
            }
            drawLineItem(gamesText, mutedPaint, 4f)
        }

        // --- SECTION 6: ACTIVITY TIME REPORT ---
        drawSectionHeader(lCtx.getString(R.string.parent_section_activity_time))
        val ar = snapshot.activityReport
        drawLineItem(
            lCtx.getString(
                R.string.pdf_activity_summary_format,
                rangeLabel,
                ar.totalMinutesInRange,
                ar.totalAttemptsInRange,
                ar.averageMinutesPerActiveDay
            ),
            bodyPaint,
            4f
        )
        if (ar.dailyPoints.any { it.activeMinutes > 0 || it.attemptsCount > 0 }) {
            val maxMinutes = (ar.dailyPoints.maxOfOrNull { it.activeMinutes } ?: 1).coerceAtLeast(1)
            val barChartH = 44f
            ensureSpace(barChartH + 22f)
            val points = ar.dailyPoints.takeLast(14)
            val slotW = contentWidth.toFloat() / points.size.coerceAtLeast(1)
            points.forEachIndexed { idx, pt ->
                val xLeft = margin + idx * slotW + 2f
                val bW = (slotW - 4f).coerceAtLeast(4f)
                val normH = ((pt.activeMinutes.toFloat() / maxMinutes) * (barChartH - 12f)).coerceAtLeast(2f)
                accentPaint.color = if (pt.activeMinutes > 0) Color.rgb(37, 99, 235) else Color.rgb(203, 213, 225)
                canvas.drawRoundRect(
                    RectF(xLeft, y + barChartH - normH, xLeft + bW, y + barChartH),
                    2f,
                    2f,
                    accentPaint
                )
            }
            y += barChartH + 10f
        }
        val dueReviewsCount = snapshot.skills.sumOf { it.needsReviewTargetsCount }
        drawLineItem(lCtx.getString(R.string.pdf_due_reviews_format, dueReviewsCount), boldBodyPaint, 4f)

        // --- SECTION 7: ADAPTIVE RECOMMENDATIONS ---
        drawSectionHeader(lCtx.getString(R.string.parent_section_recommendations))
        if (snapshot.recommendations.isEmpty()) {
            drawLineItem(lCtx.getString(R.string.pdf_no_recommendations), bodyPaint, 4f)
        } else {
            snapshot.recommendations.forEachIndexed { idx, rec ->
                val rTitle = ParentStringResources.formatRecommendationTitle(lCtx, rec)
                val rBody = ParentStringResources.formatRecommendationBody(lCtx, rec)
                drawLineItem("${idx + 1}. $rTitle — $rBody", bodyPaint, 4f)
            }
        }

        drawFooter()
        doc.finishPage(currentPage)

        val safeChildSlug = snapshot.overview.profileId.replace(Regex("[^A-Za-z0-9_-]"), "_")
        val outFile = File(exportsDir(), "huroofi_report_${safeChildSlug}_$nowMillis.pdf")
        FileOutputStream(outFile).use { fos ->
            doc.writeTo(fos)
            fos.flush()
        }
        doc.close()

        GeneratedPdfReport(
            file = outFile,
            pageCount = currentPageNumber,
            sizeBytes = outFile.length(),
            childName = snapshot.overview.childName,
            language = language,
            timeRange = timeRange,
            reportTextSummary = summaryBuilder.toString()
        )
    }

    suspend fun renderPdfPageThumbnails(
        pdfFile: File,
        maxPages: Int = 8
    ): List<Bitmap> = withContext(Dispatchers.IO) {
        if (!pdfFile.exists() || pdfFile.length() == 0L) return@withContext emptyList()
        val bitmaps = mutableListOf<Bitmap>()
        runCatching {
            ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    val count = renderer.pageCount.coerceAtMost(maxPages)
                    for (i in 0 until count) {
                        renderer.openPage(i).use { page ->
                            val bmpW = (page.width * 1.4f).toInt().coerceIn(320, 1200)
                            val bmpH = (page.height * 1.4f).toInt().coerceIn(450, 1700)
                            val bmp = Bitmap.createBitmap(bmpW, bmpH, Bitmap.Config.ARGB_8888)
                            bmp.eraseColor(Color.WHITE)
                            page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            bitmaps.add(bmp)
                        }
                    }
                }
            }
        }
        bitmaps
    }

    suspend fun savePdfToUri(
        sourceFile: File,
        destinationUri: Uri
    ): Boolean = withContext(Dispatchers.IO) {
        if (!sourceFile.exists()) return@withContext false
        runCatching {
            appContext.contentResolver.openOutputStream(destinationUri, "wt")?.use { out ->
                sourceFile.inputStream().use { ins ->
                    ins.copyTo(out)
                }
                out.flush()
                true
            } ?: false
        }.getOrDefault(false)
    }

    fun buildShareIntent(
        pdfFile: File,
        shareChooserTitle: String,
        subject: String
    ): Intent {
        val uri = FileProvider.getUriForFile(
            appContext,
            "${appContext.packageName}.fileprovider",
            pdfFile
        )
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(sendIntent, shareChooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun cleanupExportedCache() {
        runCatching {
            exportsDir().listFiles()?.forEach { it.deleteRecursively() }
        }
    }

    private fun buildStaticLayout(
        text: String,
        paint: TextPaint,
        widthPx: Int,
        isRtl: Boolean
    ): StaticLayout {
        val dir = if (isRtl) TextDirectionHeuristics.RTL else TextDirectionHeuristics.FIRSTSTRONG_LTR
        return StaticLayout.Builder.obtain(text, 0, text.length, paint, widthPx.coerceAtLeast(40))
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setTextDirection(dir)
            .setLineSpacing(2f, 1.05f)
            .setIncludePad(false)
            .build()
    }

    private fun drawStaticText(
        canvas: Canvas,
        text: String,
        paint: TextPaint,
        x: Float,
        y: Float,
        widthPx: Int,
        isRtl: Boolean
    ) {
        val layout = buildStaticLayout(text, paint, widthPx, isRtl)
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
    }
}
