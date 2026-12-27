package com.example.utils

import android.content.Context
import com.example.data.model.AttendanceRecordJoined
import com.example.data.model.AttendanceStatus
import com.example.data.model.AttendanceType
import com.example.data.model.InstitutionEntity
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Pure-Kotlin OOXML (.xlsx) Excel generator tanpa dependency berat sehingga APK tetap ringan
 * dan kompatibel penuh dengan Microsoft Excel, Google Sheets, dan WPS Office (minSdk 24+).
 */
object ExcelReportGenerator {

    fun generateAttendanceXlsx(
        context: Context,
        institution: InstitutionEntity?,
        reportTitle: String,
        periodLabel: String,
        records: List<AttendanceRecordJoined>
    ): File {
        val fileName = "PAI_Attend_Laporan_${DateTimeUtils.timestampFileSuffix()}.xlsx"
        val outFile = File(FileShareHelper.getReportsDir(context), fileName)

        val hadir = records.count { it.status == AttendanceStatus.PRESENT.name }
        val izin = records.count { it.status == AttendanceStatus.PERMISSION.name }
        val sakit = records.count { it.status == AttendanceStatus.SICK.name }
        val alpa = records.count { it.status == AttendanceStatus.ABSENT.name }
        val total = records.size
        val pct = if (total > 0) String.format("%.1f%%", hadir * 100f / total) else "0%"

        val rowsXml = buildString {
            var rowNum = 1
            fun addRow(values: List<String>, styleIndex: Int = 0) {
                append("<row r=\"$rowNum\">")
                values.forEachIndexed { colIdx, v ->
                    val colRef = "${colName(colIdx)}$rowNum"
                    val escaped = escapeXml(v)
                    append("<c r=\"$colRef\" t=\"inlineStr\" s=\"$styleIndex\"><is><t>$escaped</t></is></c>")
                }
                append("</row>")
                rowNum++
            }

            addRow(listOf(institution?.name ?: "PAI Attend"), styleIndex = 1)
            addRow(listOf("$reportTitle - $periodLabel"), styleIndex = 0)
            addRow(listOf("Dicetak pada: ${DateTimeUtils.formatFullDate(DateTimeUtils.todayIso())} ${DateTimeUtils.nowShortTime()}"), styleIndex = 0)
            addRow(listOf("Ringkasan", "Total: $total", "Hadir: $hadir ($pct)", "Izin: $izin", "Sakit: $sakit", "Alpa: $alpa"), styleIndex = 2)
            rowNum++ // blank spacer row
            addRow(listOf("No", "Tanggal", "Waktu", "NISN", "Nama Siswa", "Kelas", "Jenis Absensi", "Mata Pelajaran", "Status", "Metode", "Catatan"), styleIndex = 1)

            records.forEachIndexed { index, rec ->
                val typeLabel = try { AttendanceType.valueOf(rec.type).label } catch (_: Exception) { rec.type }
                val statusLabel = try { AttendanceStatus.valueOf(rec.status).label } catch (_: Exception) { rec.status }
                val methodLabel = if (rec.method == "QR_CODE") "QR Code" else "Manual"
                addRow(
                    listOf(
                        "${index + 1}",
                        rec.date,
                        rec.timeRecorded,
                        rec.nisn,
                        rec.studentName,
                        rec.className,
                        typeLabel,
                        rec.subjectName ?: "-",
                        statusLabel,
                        methodLabel,
                        rec.notes
                    ),
                    styleIndex = 0
                )
            }
        }

        val contentTypesXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
  <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
</Types>"""

        val relsXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"""

        val workbookXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
  <sheets>
    <sheet name="Rekap Absensi" sheetId="1" r:id="rId1"/>
  </sheets>
</workbook>"""

        val workbookRelsXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
</Relationships>"""

        val stylesXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <fonts count="2">
    <font><sz val="11"/><name val="Calibri"/></font>
    <font><b/><sz val="11"/><color rgb="FFFFFFFF"/><name val="Calibri"/></font>
  </fonts>
  <fills count="4">
    <fill><patternFill patternType="none"/></fill>
    <fill><patternFill patternType="gray125"/></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FF0D2B52"/></patternFill></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FFE0F2FE"/></patternFill></fill>
  </fills>
  <borders count="1"><border><left/><right/><top/><bottom/><diagonal/></border></borders>
  <cellXfs count="3">
    <xf numFmtId="0" fontId="0" fillId="0" borderId="0"/>
    <xf numFmtId="0" fontId="1" fillId="2" borderId="0" applyFont="1" applyFill="1"/>
    <xf numFmtId="0" fontId="0" fillId="3" borderId="0" applyFill="1"/>
  </cellXfs>
</styleSheet>"""

        val sheetXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <cols>
    <col min="1" max="1" width="6" customWidth="1"/>
    <col min="2" max="3" width="13" customWidth="1"/>
    <col min="4" max="4" width="14" customWidth="1"/>
    <col min="5" max="5" width="24" customWidth="1"/>
    <col min="6" max="6" width="12" customWidth="1"/>
    <col min="7" max="8" width="18" customWidth="1"/>
    <col min="9" max="10" width="12" customWidth="1"/>
    <col min="11" max="11" width="26" customWidth="1"/>
  </cols>
  <sheetData>$rowsXml</sheetData>
</worksheet>"""

        ZipOutputStream(FileOutputStream(outFile)).use { zip ->
            writeEntry(zip, "[Content_Types].xml", contentTypesXml)
            writeEntry(zip, "_rels/.rels", relsXml)
            writeEntry(zip, "xl/workbook.xml", workbookXml)
            writeEntry(zip, "xl/_rels/workbook.xml.rels", workbookRelsXml)
            writeEntry(zip, "xl/styles.xml", stylesXml)
            writeEntry(zip, "xl/worksheets/sheet1.xml", sheetXml)
        }
        return outFile
    }

    private fun writeEntry(zip: ZipOutputStream, name: String, content: String) {
        zip.putNextEntry(ZipEntry(name))
        zip.write(content.toByteArray(Charsets.UTF_8))
        zip.closeEntry()
    }

    private fun colName(index: Int): String {
        var i = index
        val sb = StringBuilder()
        while (i >= 0) {
            sb.append(('A' + (i % 26)))
            i = i / 26 - 1
        }
        return sb.reverse().toString()
    }

    private fun escapeXml(input: String): String =
        input.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")
}
