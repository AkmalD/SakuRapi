package com.sakurapi.app.export

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExportFileManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val pdfReportGenerator: PdfReportGenerator,
    private val xlsxReportGenerator: XlsxReportGenerator,
) {
    /**
     * Menulis laporan PDF atau XLSX langsung ke Uri yang dipilih pengguna via
     * Android Storage Access Framework (CreateDocument).
     */
    suspend fun exportToUri(
        uri: Uri,
        format: ExportFormat,
        payload: ExportReportPayload,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val outputStream = context.contentResolver.openOutputStream(uri)
                ?: error("Tidak dapat membuka tujuan penyimpanan file.")
            outputStream.use { stream ->
                when (format) {
                    ExportFormat.PDF -> pdfReportGenerator.generate(payload, stream)
                    ExportFormat.XLSX -> xlsxReportGenerator.generate(payload, stream)
                }
            }
        }
    }

    /**
     * Membuat file di cache internal dan mengembalikan Intent Share Sheet via FileProvider.
     */
    suspend fun createShareIntent(
        format: ExportFormat,
        payload: ExportReportPayload,
    ): Result<Intent> = withContext(Dispatchers.IO) {
        runCatching {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val outFile = File(exportDir, payload.suggestedFileName(format))
            FileOutputStream(outFile).use { stream ->
                when (format) {
                    ExportFormat.PDF -> pdfReportGenerator.generate(payload, stream)
                    ExportFormat.XLSX -> xlsxReportGenerator.generate(payload, stream)
                }
            }
            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile,
            )
            Intent(Intent.ACTION_SEND).apply {
                type = format.mimeType
                putExtra(Intent.EXTRA_STREAM, contentUri)
                putExtra(Intent.EXTRA_SUBJECT, "${payload.title} (${payload.periodSubtitle})")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }
    }
}
