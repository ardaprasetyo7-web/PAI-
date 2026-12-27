package com.example.utils

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.data.model.AttendanceRecordJoined
import com.example.data.model.AttendanceStatus
import com.example.data.model.AttendanceType
import com.example.data.model.InstitutionEntity
import java.io.File
import java.io.FileOutputStream

object PdfReportGenerator {

    fun generateAttendancePdf(
        context: Context,
        institution: InstitutionEntity?,
        reportTitle: String,
        periodLabel: String,
        records: List<AttendanceRecordJoined>
    ): File {
        val pageWidth = 595 // A4 pt
        val pageHeight = 842
        val margin = 36f
        val contentWidth = pageWidth - margin * 2

        val pdf = PdfDocument()
        var pageNumber = 1

        val navyPaint = Paint().apply {
            color = Color.rgb(13, 43, 82)
            style = Paint.Style.FILL
        }
        val lightBluePaint = Paint().apply {
            color = Color.rgb(224, 242, 254)
            style = Paint.Style.FILL
        }
        val zebraPaint = Paint().apply {
            color = Color.rgb(246, 249, 252)
            style = Paint.Style.FILL
        }
        val borderPaint = Paint().apply {
            color = Color.rgb(203, 213, 225)
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
        }
        val whiteTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 15f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val whiteSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(204, 228, 255)
            textSize = 9.5f
        }
        val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(13, 43, 82)
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(51, 65, 85)
            textSize = 9.5f
        }
        val headerCellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(13, 43, 82)
            textSize = 8.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val cellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(30, 41, 59)
            textSize = 8f
        }
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(100, 116, 139)
            textSize = 8f
        }

        // Column widths summing to 523
        val colWidths = floatArrayOf(24f, 64f, 128f, 66f, 68f, 52f, 52f, 69f)
        val headers = arrayOf("No", "Tanggal", "Nama Siswa", "Kelas", "Jenis", "Waktu", "Status", "Metode")

        fun startNewPage(isFirst: Boolean): Pair<PdfDocument.Page, Float> {
            val info = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            val page = pdf.startPage(info)
            val canvas = page.canvas
            var y = margin

            if (isFirst) {
                // Header banner with institution identity
                canvas.drawRoundRect(margin, y, pageWidth - margin, y + 72f, 8f, 8f, navyPaint)
                val instName = institution?.name ?: "PAI Attend"
                val instDetail = listOfNotNull(
                    institution?.level?.let { "Jenjang: $it" },
                    institution?.npsn?.takeIf { it.isNotBlank() }?.let { "NPSN: $it" },
                    institution?.city?.takeIf { it.isNotBlank() }
                ).joinToString("  •  ")
                canvas.drawText(instName.uppercase(), margin + 16f, y + 26f, whiteTitlePaint)
                canvas.drawText(instDetail.ifBlank { "Smart Attendance System (Offline)" }, margin + 16f, y + 44f, whiteSubPaint)
                val addr = institution?.address?.takeIf { it.isNotBlank() } ?: "Data Lokal Perangkat Android"
                canvas.drawText("$addr  |  Telp: ${institution?.phone ?: "-"}", margin + 16f, y + 59f, whiteSubPaint)
                y += 88f

                // Title & period
                canvas.drawText(reportTitle, margin, y + 12f, headingPaint)
                y += 20f
                canvas.drawText("Periode: $periodLabel  •  Dicetak: ${DateTimeUtils.formatFullDate(DateTimeUtils.todayIso())} ${DateTimeUtils.nowShortTime()}", margin, y + 10f, labelPaint)
                y += 22f

                // Summary box (Rekapitulasi)
                val hadir = records.count { it.status == AttendanceStatus.PRESENT.name }
                val izin = records.count { it.status == AttendanceStatus.PERMISSION.name }
                val sakit = records.count { it.status == AttendanceStatus.SICK.name }
                val alpa = records.count { it.status == AttendanceStatus.ABSENT.name }
                val total = records.size
                val pct = if (total > 0) (hadir * 100f / total) else 0f

                canvas.drawRoundRect(margin, y, pageWidth - margin, y + 46f, 6f, 6f, lightBluePaint)
                canvas.drawRoundRect(margin, y, pageWidth - margin, y + 46f, 6f, 6f, borderPaint)
                val boxW = contentWidth / 5f
                val summaryItems = listOf(
                    "Total Data" to "$total",
                    "Hadir" to "$hadir (${String.format("%.1f", pct)}%)",
                    "Izin" to "$izin",
                    "Sakit" to "$sakit",
                    "Alpa" to "$alpa"
                )
                summaryItems.forEachIndexed { i, (label, valStr) ->
                    val bx = margin + i * boxW + 10f
                    canvas.drawText(label, bx, y + 17f, labelPaint)
                    canvas.drawText(valStr, bx, y + 34f, headerCellPaint)
                }
                y += 60f
            } else {
                canvas.drawText("$reportTitle (Lanjutan) - $periodLabel", margin, y + 12f, headingPaint)
                y += 24f
            }

            // Table Header
            canvas.drawRect(margin, y, pageWidth - margin, y + 22f, lightBluePaint)
            canvas.drawRect(margin, y, pageWidth - margin, y + 22f, borderPaint)
            var cx = margin
            headers.forEachIndexed { i, h ->
                canvas.drawText(h, cx + 4f, y + 14f, headerCellPaint)
                cx += colWidths[i]
            }
            y += 22f
            return page to y
        }

        var (currentPage, y) = startNewPage(isFirst = true)
        val canvasLimitY = pageHeight - 70f

        if (records.isEmpty()) {
            val canvas = currentPage.canvas
            canvas.drawRect(margin, y, pageWidth - margin, y + 28f, borderPaint)
            canvas.drawText("Tidak ada data absensi untuk filter/periode yang dipilih.", margin + 10f, y + 18f, cellPaint)
            y += 28f
        } else {
            records.forEachIndexed { index, rec ->
                if (y + 20f > canvasLimitY) {
                    currentPage.canvas.drawText("Halaman $pageNumber • PAI Attend (Smart Attendance System)", margin, pageHeight - 24f, footerPaint)
                    pdf.finishPage(currentPage)
                    pageNumber++
                    val next = startNewPage(isFirst = false)
                    currentPage = next.first
                    y = next.second
                }
                val canvas = currentPage.canvas
                if (index % 2 == 1) {
                    canvas.drawRect(margin, y, pageWidth - margin, y + 20f, zebraPaint)
                }
                canvas.drawRect(margin, y, pageWidth - margin, y + 20f, borderPaint)

                val typeLabel = try {
                    AttendanceType.valueOf(rec.type).label
                } catch (_: Exception) { rec.type }
                val statusLabel = try {
                    AttendanceStatus.valueOf(rec.status).label
                } catch (_: Exception) { rec.status }
                val methodLabel = if (rec.method == "QR_CODE") "QR Code" else "Manual"

                val rowValues = arrayOf(
                    "${index + 1}",
                    rec.date,
                    rec.studentName.take(22),
                    rec.className.take(10),
                    typeLabel.take(11),
                    rec.timeRecorded.take(8),
                    statusLabel,
                    methodLabel
                )
                var cx = margin
                rowValues.forEachIndexed { i, text ->
                    canvas.drawText(text, cx + 4f, y + 13f, cellPaint)
                    cx += colWidths[i]
                }
                y += 20f
            }
        }

        // Signature section on last page if space allows
        if (y + 85f < pageHeight - 40f) {
            y += 24f
            val sigX = pageWidth - margin - 165f
            val canvas = currentPage.canvas
            canvas.drawText("${institution?.city?.ifBlank { "Kota" } ?: "Kota"}, ${DateTimeUtils.formatDisplayDate(DateTimeUtils.todayIso())}", sigX, y, labelPaint)
            canvas.drawText("Kepala Sekolah / Penanggung Jawab", sigX, y + 13f, labelPaint)
            canvas.drawText(institution?.headmasterName?.ifBlank { "_______________________" } ?: "_______________________", sigX, y + 58f, headerCellPaint)
        }

        currentPage.canvas.drawText("Halaman $pageNumber • PAI Attend (Smart Attendance System - Offline)", margin, pageHeight - 24f, footerPaint)
        pdf.finishPage(currentPage)

        val fileName = "PAI_Attend_Laporan_${DateTimeUtils.timestampFileSuffix()}.pdf"
        val outFile = File(FileShareHelper.getReportsDir(context), fileName)
        FileOutputStream(outFile).use { pdf.writeTo(it) }
        pdf.close()
        return outFile
    }
}
