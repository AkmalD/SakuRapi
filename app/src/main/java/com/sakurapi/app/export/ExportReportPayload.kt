package com.sakurapi.app.export

import com.sakurapi.app.domain.model.CategoryTotal
import com.sakurapi.app.domain.model.Transaction
import com.sakurapi.app.util.DateFormatter
import java.time.LocalDate

enum class ExportFormat(
    val extension: String,
    val mimeType: String,
    val displayName: String,
) {
    PDF(
        extension = "pdf",
        mimeType = "application/pdf",
        displayName = "PDF",
    ),
    XLSX(
        extension = "xlsx",
        mimeType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
        displayName = "XLSX",
    ),
}

data class ExportReportPayload(
    val title: String = "Laporan Keuangan SakuRapi",
    val periodSubtitle: String,
    val fileSlug: String,
    val exportedDate: LocalDate = LocalDate.now(),
    val totalIncome: Long,
    val totalExpense: Long,
    val netBalance: Long,
    val categoryTotals: List<CategoryTotal>,
    val transactions: List<Transaction>,
) {
    val exportedDateLabel: String
        get() = DateFormatter.formatShortDate(exportedDate)

    fun suggestedFileName(format: ExportFormat): String =
        "SakuRapi_Laporan_${fileSlug}.${format.extension}"
}
