package com.sakurapi.app.export

import com.sakurapi.app.domain.model.TransactionType
import com.sakurapi.app.util.DateFormatter
import java.io.OutputStream
import java.nio.charset.StandardCharsets
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Generator file Excel (.xlsx / OOXML) 100% offline dan sangat ringan (tanpa Apache POI),
 * menghasilkan 2 worksheet valid: "Ringkasan" dan "Detail Transaksi".
 */
@Singleton
class XlsxReportGenerator @Inject constructor() {

    fun generate(payload: ExportReportPayload, outputStream: OutputStream) {
        val summarySheetXml = buildSummarySheetXml(payload)
        val detailSheetXml = buildDetailSheetXml(payload)

        ZipOutputStream(outputStream).use { zip ->
            writeZipEntry(zip, "[Content_Types].xml", CONTENT_TYPES_XML)
            writeZipEntry(zip, "_rels/.rels", ROOT_RELS_XML)
            writeZipEntry(zip, "xl/workbook.xml", WORKBOOK_XML)
            writeZipEntry(zip, "xl/_rels/workbook.xml.rels", WORKBOOK_RELS_XML)
            writeZipEntry(zip, "xl/styles.xml", STYLES_XML)
            writeZipEntry(zip, "xl/worksheets/sheet1.xml", summarySheetXml)
            writeZipEntry(zip, "xl/worksheets/sheet2.xml", detailSheetXml)
        }
    }

    private fun buildSummarySheetXml(payload: ExportReportPayload): String {
        val rows = StringBuilder()
        var rowIndex = 1

        fun addRow(vararg cells: CellSpec) {
            rows.append("<row r=\"").append(rowIndex).append("\">")
            cells.forEachIndexed { colIdx, cell ->
                val ref = "${colLetter(colIdx)}$rowIndex"
                rows.append(cell.toXml(ref))
            }
            rows.append("</row>")
            rowIndex++
        }

        addRow(CellSpec.text(payload.title, styleIndex = 1))
        addRow(CellSpec.text("Periode"), CellSpec.text(payload.periodSubtitle))
        addRow(CellSpec.text("Tanggal Ekspor"), CellSpec.text(payload.exportedDateLabel))
        rowIndex++ // baris kosong

        addRow(CellSpec.text("Ringkasan Periode", styleIndex = 1), CellSpec.text("Nominal (Rp)", styleIndex = 1))
        addRow(CellSpec.text("Total Pemasukan"), CellSpec.number(payload.totalIncome, styleIndex = 2))
        addRow(CellSpec.text("Total Pengeluaran"), CellSpec.number(payload.totalExpense, styleIndex = 2))
        addRow(CellSpec.text("Selisih Bersih"), CellSpec.number(payload.netBalance, styleIndex = 2))
        rowIndex++ // baris kosong

        addRow(
            CellSpec.text("Kategori", styleIndex = 1),
            CellSpec.text("Jenis", styleIndex = 1),
            CellSpec.text("Jumlah Transaksi", styleIndex = 1),
            CellSpec.text("Total (Rp)", styleIndex = 1),
        )
        payload.categoryTotals.forEach { cat ->
            val jenis = if (cat.type == TransactionType.INCOME) "Pemasukan" else "Pengeluaran"
            addRow(
                CellSpec.text(cat.categoryName),
                CellSpec.text(jenis),
                CellSpec.number(cat.transactionCount.toLong()),
                CellSpec.number(cat.totalAmount, styleIndex = 2),
            )
        }

        return wrapWorksheet(
            colsXml = """
                <cols>
                    <col min="1" max="1" width="28" customWidth="1"/>
                    <col min="2" max="2" width="22" customWidth="1"/>
                    <col min="3" max="3" width="18" customWidth="1"/>
                    <col min="4" max="4" width="20" customWidth="1"/>
                </cols>
            """.trimIndent(),
            sheetData = rows.toString(),
        )
    }

    private fun buildDetailSheetXml(payload: ExportReportPayload): String {
        val rows = StringBuilder()
        var rowIndex = 1

        fun addRow(vararg cells: CellSpec) {
            rows.append("<row r=\"").append(rowIndex).append("\">")
            cells.forEachIndexed { colIdx, cell ->
                val ref = "${colLetter(colIdx)}$rowIndex"
                rows.append(cell.toXml(ref))
            }
            rows.append("</row>")
            rowIndex++
        }

        addRow(
            CellSpec.text("Tanggal", styleIndex = 1),
            CellSpec.text("Jam", styleIndex = 1),
            CellSpec.text("Jenis", styleIndex = 1),
            CellSpec.text("Kategori", styleIndex = 1),
            CellSpec.text("Keterangan", styleIndex = 1),
            CellSpec.text("Nominal (Rp)", styleIndex = 1),
        )

        payload.transactions.forEach { tx ->
            val isIncome = tx.type == TransactionType.INCOME
            val signedAmount = if (isIncome) tx.amount else -tx.amount
            addRow(
                CellSpec.text(DateFormatter.toIsoDate(tx.date)),
                CellSpec.text(DateFormatter.toTimeString(tx.time)),
                CellSpec.text(if (isIncome) "Pemasukan" else "Pengeluaran"),
                CellSpec.text(tx.category.name),
                CellSpec.text(tx.note.ifBlank { tx.category.name }),
                CellSpec.number(signedAmount, styleIndex = 2),
            )
        }

        return wrapWorksheet(
            colsXml = """
                <cols>
                    <col min="1" max="1" width="14" customWidth="1"/>
                    <col min="2" max="2" width="10" customWidth="1"/>
                    <col min="3" max="3" width="15" customWidth="1"/>
                    <col min="4" max="4" width="18" customWidth="1"/>
                    <col min="5" max="5" width="32" customWidth="1"/>
                    <col min="6" max="6" width="18" customWidth="1"/>
                </cols>
            """.trimIndent(),
            sheetData = rows.toString(),
        )
    }

    private fun wrapWorksheet(colsXml: String, sheetData: String): String =
        """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
$colsXml
<sheetData>$sheetData</sheetData>
</worksheet>"""

    private fun writeZipEntry(zip: ZipOutputStream, name: String, content: String) {
        zip.putNextEntry(ZipEntry(name))
        zip.write(content.toByteArray(StandardCharsets.UTF_8))
        zip.closeEntry()
    }

    private fun colLetter(index: Int): String {
        var n = index
        val sb = StringBuilder()
        while (n >= 0) {
            sb.append(('A'.code + (n % 26)).toChar())
            n = (n / 26) - 1
        }
        return sb.reverse().toString()
    }

    private sealed class CellSpec(val styleIndex: Int) {
        abstract fun toXml(ref: String): String

        class TextCell(val value: String, styleIndex: Int) : CellSpec(styleIndex) {
            override fun toXml(ref: String): String {
                val styleAttr = if (styleIndex > 0) " s=\"$styleIndex\"" else ""
                return "<c r=\"$ref\"$styleAttr t=\"inlineStr\"><is><t>${escapeXml(value)}</t></is></c>"
            }
        }

        class NumberCell(val value: Long, styleIndex: Int) : CellSpec(styleIndex) {
            override fun toXml(ref: String): String {
                val styleAttr = if (styleIndex > 0) " s=\"$styleIndex\"" else ""
                return "<c r=\"$ref\"$styleAttr><v>$value</v></c>"
            }
        }

        companion object {
            fun text(value: String, styleIndex: Int = 0) = TextCell(value, styleIndex)
            fun number(value: Long, styleIndex: Int = 0) = NumberCell(value, styleIndex)
        }
    }

    companion object {
        fun escapeXml(input: String): String = buildString(input.length) {
            for (ch in input) {
                when (ch) {
                    '&' -> append("&amp;")
                    '<' -> append("&lt;")
                    '>' -> append("&gt;")
                    '"' -> append("&quot;")
                    '\'' -> append("&apos;")
                    else -> if (ch.code >= 0x20 || ch == '\t' || ch == '\n' || ch == '\r') append(ch)
                }
            }
        }

        private val CONTENT_TYPES_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
  <Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
  <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/worksheets/sheet2.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
</Types>"""

        private val ROOT_RELS_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"""

        private val WORKBOOK_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
  <sheets>
    <sheet name="Ringkasan" sheetId="1" r:id="rId1"/>
    <sheet name="Detail Transaksi" sheetId="2" r:id="rId2"/>
  </sheets>
</workbook>"""

        private val WORKBOOK_RELS_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet2.xml"/>
  <Relationship Id="rId3" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
</Relationships>"""

        private val STYLES_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <fonts count="2">
    <font><sz val="11"/><name val="Calibri"/></font>
    <font><b/><sz val="11"/><name val="Calibri"/></font>
  </fonts>
  <fills count="2">
    <fill><patternFill patternType="none"/></fill>
    <fill><patternFill patternType="gray125"/></fill>
  </fills>
  <borders count="1">
    <border><left/><right/><top/><bottom/><diagonal/></border>
  </borders>
  <cellStyleXfs count="1">
    <xf numFmtId="0" fontId="0" fillId="0" borderId="0"/>
  </cellStyleXfs>
  <cellXfs count="3">
    <xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>
    <xf numFmtId="0" fontId="1" fillId="0" borderId="0" xfId="0" applyFont="1"/>
    <xf numFmtId="3" fontId="0" fillId="0" borderId="0" xfId="0" applyNumberFormat="1"/>
  </cellXfs>
</styleSheet>"""
    }
}
