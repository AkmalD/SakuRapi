package com.sakurapi.app.export

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.sakurapi.app.domain.model.TransactionType
import com.sakurapi.app.util.CurrencyFormatter
import com.sakurapi.app.util.DateFormatter
import java.io.OutputStream
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Generator PDF 100% offline menggunakan Android native PdfDocument API (A4 595x842 pt)
 * dengan dukungan pagination otomatis.
 */
@Singleton
class PdfReportGenerator @Inject constructor() {

    private companion object {
        const val PAGE_WIDTH = 595
        const val PAGE_HEIGHT = 842
        const val MARGIN_X = 36f
        const val MARGIN_TOP = 40f
        const val MARGIN_BOTTOM = 44f
        const val CONTENT_WIDTH = PAGE_WIDTH - (MARGIN_X * 2)
    }

    fun generate(payload: ExportReportPayload, outputStream: OutputStream) {
        val document = PdfDocument()

        val primaryColor = Color.parseColor("#2F6B52")
        val primarySoftColor = Color.parseColor("#EBF2EE")
        val surfaceLowColor = Color.parseColor("#F1F5EF")
        val outlineColor = Color.parseColor("#DBE5DC")
        val textPrimaryColor = Color.parseColor("#181D19")
        val textSecondaryColor = Color.parseColor("#3F4942")
        val errorColor = Color.parseColor("#BA1A1A")

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryColor
            textSize = 18f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textSecondaryColor
            textSize = 10f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimaryColor
            textSize = 12f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textSecondaryColor
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimaryColor
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val monoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimaryColor
            textSize = 9.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        }
        val monoBoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimaryColor
            textSize = 11f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = outlineColor
            strokeWidth = 1f
        }

        var pageNumber = 1
        var currentPage = document.startPage(
            PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
        )
        var canvas: Canvas = currentPage.canvas
        var y = MARGIN_TOP

        fun drawFooter(c: Canvas, pageNum: Int) {
            val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textSecondaryColor
                textSize = 8.5f
            }
            c.drawLine(MARGIN_X, PAGE_HEIGHT - 30f, PAGE_WIDTH - MARGIN_X, PAGE_HEIGHT - 30f, strokePaint)
            c.drawText("Dibuat secara offline oleh SakuRapi • ${payload.exportedDateLabel}", MARGIN_X, PAGE_HEIGHT - 16f, footerPaint)
            val pageText = "Halaman $pageNum"
            val pageTextWidth = footerPaint.measureText(pageText)
            c.drawText(pageText, PAGE_WIDTH - MARGIN_X - pageTextWidth, PAGE_HEIGHT - 16f, footerPaint)
        }

        fun ensureSpace(neededHeight: Float, onNewPageHeader: ((Canvas) -> Float)? = null) {
            if (y + neededHeight > PAGE_HEIGHT - MARGIN_BOTTOM) {
                drawFooter(canvas, pageNumber)
                document.finishPage(currentPage)
                pageNumber++
                currentPage = document.startPage(
                    PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
                )
                canvas = currentPage.canvas
                y = MARGIN_TOP
                if (onNewPageHeader != null) {
                    y = onNewPageHeader(canvas)
                }
            }
        }

        // --- Header Dokumen ---
        canvas.drawText(payload.title, MARGIN_X, y + 16f, titlePaint)
        y += 24f
        canvas.drawText("Periode: ${payload.periodSubtitle}   •   Dicetak: ${payload.exportedDateLabel}", MARGIN_X, y + 10f, subtitlePaint)
        y += 22f

        // --- Kotak Ringkasan ---
        val summaryRect = RectF(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + 62f)
        fillPaint.color = primarySoftColor
        canvas.drawRoundRect(summaryRect, 8f, 8f, fillPaint)
        canvas.drawRoundRect(summaryRect, 8f, 8f, strokePaint)

        val colW = CONTENT_WIDTH / 3f
        // Pemasukan
        canvas.drawText("Total Pemasukan", MARGIN_X + 12f, y + 20f, subtitlePaint)
        monoBoldPaint.color = primaryColor
        canvas.drawText(CurrencyFormatter.formatRupiah(payload.totalIncome), MARGIN_X + 12f, y + 42f, monoBoldPaint)
        // Pengeluaran
        canvas.drawText("Total Pengeluaran", MARGIN_X + colW + 12f, y + 20f, subtitlePaint)
        monoBoldPaint.color = errorColor
        canvas.drawText(CurrencyFormatter.formatRupiah(payload.totalExpense), MARGIN_X + colW + 12f, y + 42f, monoBoldPaint)
        // Selisih Bersih
        canvas.drawText("Selisih Bersih", MARGIN_X + colW * 2 + 12f, y + 20f, subtitlePaint)
        monoBoldPaint.color = if (payload.netBalance >= 0L) primaryColor else errorColor
        canvas.drawText(CurrencyFormatter.formatSignedRupiah(payload.netBalance), MARGIN_X + colW * 2 + 12f, y + 42f, monoBoldPaint)
        y += 80f

        // --- Bagian 1: Ringkasan Per Kategori ---
        canvas.drawText("Ringkasan Per Kategori", MARGIN_X, y + 12f, sectionPaint)
        y += 20f

        fun drawCategoryTableHeader(c: Canvas, startY: Float): Float {
            fillPaint.color = surfaceLowColor
            c.drawRect(MARGIN_X, startY, PAGE_WIDTH - MARGIN_X, startY + 22f, fillPaint)
            c.drawLine(MARGIN_X, startY + 22f, PAGE_WIDTH - MARGIN_X, startY + 22f, strokePaint)
            c.drawText("Kategori", MARGIN_X + 10f, startY + 15f, headerPaint)
            val totalHdr = "Total"
            c.drawText(totalHdr, PAGE_WIDTH - MARGIN_X - 10f - headerPaint.measureText(totalHdr), startY + 15f, headerPaint)
            return startY + 22f
        }

        y = drawCategoryTableHeader(canvas, y)
        payload.categoryTotals.forEach { item ->
            ensureSpace(22f) { c -> drawCategoryTableHeader(c, MARGIN_TOP) }
            val isIncome = item.type == TransactionType.INCOME
            val name = if (isIncome) "${item.categoryName} (Masuk)" else item.categoryName
            val amountStr = if (isIncome) {
                CurrencyFormatter.formatSignedRupiah(item.totalAmount)
            } else {
                CurrencyFormatter.formatRupiah(item.totalAmount)
            }
            canvas.drawText(truncateText(name, bodyPaint, CONTENT_WIDTH - 140f), MARGIN_X + 10f, y + 15f, bodyPaint)
            monoPaint.color = if (isIncome) primaryColor else textPrimaryColor
            canvas.drawText(amountStr, PAGE_WIDTH - MARGIN_X - 10f - monoPaint.measureText(amountStr), y + 15f, monoPaint)
            canvas.drawLine(MARGIN_X, y + 22f, PAGE_WIDTH - MARGIN_X, y + 22f, strokePaint)
            y += 22f
        }
        y += 18f

        // --- Bagian 2: Detail Transaksi Keseluruhan ---
        ensureSpace(48f)
        canvas.drawText("Detail Transaksi (${payload.transactions.size} transaksi)", MARGIN_X, y + 12f, sectionPaint)
        y += 20f

        val colDateX = MARGIN_X + 8f
        val colNoteX = MARGIN_X + 92f
        val colCatX = MARGIN_X + 310f
        val colAmountRightX = PAGE_WIDTH - MARGIN_X - 8f

        fun drawTransactionTableHeader(c: Canvas, startY: Float): Float {
            fillPaint.color = surfaceLowColor
            c.drawRect(MARGIN_X, startY, PAGE_WIDTH - MARGIN_X, startY + 22f, fillPaint)
            c.drawLine(MARGIN_X, startY + 22f, PAGE_WIDTH - MARGIN_X, startY + 22f, strokePaint)
            c.drawText("Tanggal", colDateX, startY + 15f, headerPaint)
            c.drawText("Keterangan", colNoteX, startY + 15f, headerPaint)
            c.drawText("Kategori", colCatX, startY + 15f, headerPaint)
            val nomHdr = "Nominal"
            c.drawText(nomHdr, colAmountRightX - headerPaint.measureText(nomHdr), startY + 15f, headerPaint)
            return startY + 22f
        }

        y = drawTransactionTableHeader(canvas, y)
        payload.transactions.forEach { tx ->
            ensureSpace(22f) { c -> drawTransactionTableHeader(c, MARGIN_TOP) }
            val isIncome = tx.type == TransactionType.INCOME
            val dateText = DateFormatter.formatShortDate(tx.date)
            val noteText = tx.note.ifBlank { tx.category.name }
            val amountStr = if (isIncome) {
                CurrencyFormatter.formatSignedRupiah(tx.amount)
            } else {
                CurrencyFormatter.formatSignedRupiah(-tx.amount)
            }

            canvas.drawText(dateText, colDateX, y + 15f, bodyPaint)
            canvas.drawText(truncateText(noteText, bodyPaint, 208f), colNoteX, y + 15f, bodyPaint)
            canvas.drawText(truncateText(tx.category.name, bodyPaint, 100f), colCatX, y + 15f, bodyPaint)
            monoPaint.color = if (isIncome) primaryColor else errorColor
            canvas.drawText(amountStr, colAmountRightX - monoPaint.measureText(amountStr), y + 15f, monoPaint)
            canvas.drawLine(MARGIN_X, y + 22f, PAGE_WIDTH - MARGIN_X, y + 22f, strokePaint)
            y += 22f
        }

        drawFooter(canvas, pageNumber)
        document.finishPage(currentPage)

        try {
            document.writeTo(outputStream)
        } finally {
            document.close()
        }
    }

    private fun truncateText(text: String, paint: Paint, maxWidth: Float): String {
        if (paint.measureText(text) <= maxWidth) return text
        var end = text.length
        while (end > 1 && paint.measureText(text.substring(0, end) + "…") > maxWidth) {
            end--
        }
        return text.substring(0, end) + "…"
    }
}
