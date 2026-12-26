package com.sakurapi.app.export

import com.sakurapi.app.domain.model.Category
import com.sakurapi.app.domain.model.CategoryColorRole
import com.sakurapi.app.domain.model.CategoryTotal
import com.sakurapi.app.domain.model.Transaction
import com.sakurapi.app.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.time.LocalDate
import java.time.LocalTime
import java.util.zip.ZipInputStream
import javax.xml.parsers.DocumentBuilderFactory

class XlsxReportGeneratorTest {

    private val generator = XlsxReportGenerator()

    @Test
    fun escapeXml_escapesAllReservedCharacters() {
        assertEquals(
            "F&amp;B &lt;Kopi&gt; &quot;Spesial&quot; &apos;A&apos;",
            XlsxReportGenerator.escapeXml("F&B <Kopi> \"Spesial\" 'A'"),
        )
    }

    @Test
    fun generate_producesValidOoxmlZipWithWellFormedXml() {
        val fnbCategory = Category(
            id = 1L,
            name = "F&B",
            type = TransactionType.EXPENSE,
            iconKey = "restaurant",
            colorRole = CategoryColorRole.SECONDARY,
        )
        val gajiCategory = Category(
            id = 4L,
            name = "Gaji Bulanan",
            type = TransactionType.INCOME,
            iconKey = "payments",
            colorRole = CategoryColorRole.SUCCESS,
        )

        val payload = ExportReportPayload(
            periodSubtitle = "Bulanan • Des 2026",
            fileSlug = "Bulanan_2026-12",
            exportedDate = LocalDate.of(2026, 12, 24),
            totalIncome = 12_500_000L,
            totalExpense = 97_000L,
            netBalance = 12_403_000L,
            categoryTotals = listOf(
                CategoryTotal(4L, "Gaji Bulanan", TransactionType.INCOME, "payments", CategoryColorRole.SUCCESS, 12_500_000L, 1),
                CategoryTotal(1L, "F&B", TransactionType.EXPENSE, "restaurant", CategoryColorRole.SECONDARY, 97_000L, 2),
            ),
            transactions = listOf(
                Transaction(1L, TransactionType.EXPENSE, 42_000L, fnbCategory, "Kopi & Roti", LocalDate.of(2026, 12, 24), LocalTime.of(9, 15)),
                Transaction(2L, TransactionType.INCOME, 12_500_000L, gajiCategory, "Gaji Desember", LocalDate.of(2026, 12, 1), LocalTime.of(8, 0)),
            ),
        )

        val output = ByteArrayOutputStream()
        generator.generate(payload, output)
        val bytes = output.toByteArray()
        assertTrue(bytes.isNotEmpty())

        val entries = mutableMapOf<String, String>()
        ZipInputStream(ByteArrayInputStream(bytes)).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                entries[entry.name] = zis.readBytes().decodeToString()
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }

        val expectedEntries = listOf(
            "[Content_Types].xml",
            "_rels/.rels",
            "xl/workbook.xml",
            "xl/_rels/workbook.xml.rels",
            "xl/styles.xml",
            "xl/worksheets/sheet1.xml",
            "xl/worksheets/sheet2.xml",
        )
        expectedEntries.forEach { name ->
            assertTrue("Missing OOXML entry: $name", entries.containsKey(name))
        }

        // Pastikan seluruh XML valid dan dapat diparse (termasuk karakter '&' pada "F&B" & "Kopi & Roti")
        val factory = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
        val builder = factory.newDocumentBuilder()
        entries.forEach { (name, xml) ->
            val doc = builder.parse(ByteArrayInputStream(xml.toByteArray()))
            assertTrue("Invalid root in $name", doc.documentElement != null)
        }

        assertTrue(entries["xl/worksheets/sheet1.xml"]!!.contains("F&amp;B"))
        assertTrue(entries["xl/worksheets/sheet2.xml"]!!.contains("Kopi &amp; Roti"))
        assertEquals("SakuRapi_Laporan_Bulanan_2026-12.xlsx", payload.suggestedFileName(ExportFormat.XLSX))
        assertEquals("SakuRapi_Laporan_Bulanan_2026-12.pdf", payload.suggestedFileName(ExportFormat.PDF))
    }
}
