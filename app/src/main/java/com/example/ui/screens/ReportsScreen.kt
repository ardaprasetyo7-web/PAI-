package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AttendanceRecordJoined
import com.example.data.model.AttendanceStatus
import com.example.ui.components.EmptyStateView
import com.example.ui.components.PaiTopBar
import com.example.ui.components.StatusBadge
import com.example.ui.theme.StatusAbsent
import com.example.ui.theme.StatusPermission
import com.example.ui.theme.StatusPresent
import com.example.ui.theme.StatusSick
import com.example.ui.viewmodel.PaiAttendUiState
import com.example.utils.DateTimeUtils
import com.example.utils.FileShareHelper
import java.io.File

private enum class ReportPeriod(val label: String) {
    DAILY("Harian"),
    WEEKLY("Mingguan"),
    MONTHLY("Bulanan"),
    ALL("Semua")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReportsScreen(
    state: PaiAttendUiState,
    onBack: () -> Unit,
    onExportPdf: (title: String, periodLabel: String, records: List<AttendanceRecordJoined>, onReady: (File) -> Unit) -> Unit,
    onExportExcel: (title: String, periodLabel: String, records: List<AttendanceRecordJoined>, onReady: (File) -> Unit) -> Unit
) {
    val context = LocalContext.current
    var period by remember { mutableStateOf(ReportPeriod.WEEKLY) }
    var selectedClassId by remember { mutableStateOf<Long?>(null) }
    var selectedStudentId by remember { mutableStateOf<Long?>(null) }
    var lastGeneratedPdf by remember { mutableStateOf<File?>(null) }
    var lastGeneratedExcel by remember { mutableStateOf<File?>(null) }

    val (startDate, endDate, periodLabel) = remember(period) {
        val today = DateTimeUtils.todayIso()
        when (period) {
            ReportPeriod.DAILY -> Triple(today, today, DateTimeUtils.formatDisplayDate(today))
            ReportPeriod.WEEKLY -> Triple(DateTimeUtils.daysAgoIso(6), today, "7 Hari Terakhir")
            ReportPeriod.MONTHLY -> Triple(DateTimeUtils.startOfMonthIso(), today, DateTimeUtils.formatMonthYear(today))
            ReportPeriod.ALL -> Triple("2000-01-01", "2099-12-31", "Seluruh Riwayat")
        }
    }

    val filtered = remember(state.joinedRecords, startDate, endDate, selectedClassId, selectedStudentId) {
        state.joinedRecords.filter { rec ->
            val inRange = rec.date in startDate..endDate
            val matchClass = selectedClassId == null || rec.classId == selectedClassId
            val matchStu = selectedStudentId == null || rec.studentId == selectedStudentId
            inRange && matchClass && matchStu
        }
    }

    val hadir = filtered.count { it.status == AttendanceStatus.PRESENT.name }
    val izin = filtered.count { it.status == AttendanceStatus.PERMISSION.name }
    val sakit = filtered.count { it.status == AttendanceStatus.SICK.name }
    val alpa = filtered.count { it.status == AttendanceStatus.ABSENT.name }
    val pct = if (filtered.isNotEmpty()) hadir * 100f / filtered.size else 0f

    val reportTitle = buildString {
        append("Laporan Kehadiran ${period.label}")
        selectedClassId?.let { id -> state.classes.firstOrNull { it.id == id }?.name?.let { append(" - $it") } }
        selectedStudentId?.let { id -> state.students.firstOrNull { it.id == id }?.fullName?.let { append(" ($it)") } }
    }

    Scaffold(
        topBar = {
            PaiTopBar(
                title = "Laporan & Ekspor",
                subtitle = "PDF, Excel (.xlsx), Cetak & Bagikan",
                onBack = onBack
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Filter Periode Laporan", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ReportPeriod.entries.forEach { p ->
                                FilterChip(selected = period == p, onClick = { period = p }, label = { Text(p.label) })
                            }
                        }

                        Text("Filter Per Kelas", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                FilterChip(selected = selectedClassId == null, onClick = { selectedClassId = null; selectedStudentId = null }, label = { Text("Semua Kelas") })
                            }
                            items(state.classes, key = { it.id }) { c ->
                                FilterChip(selected = selectedClassId == c.id, onClick = { selectedClassId = c.id; selectedStudentId = null }, label = { Text(c.name) })
                            }
                        }

                        val studentsChoices = remember(state.students, selectedClassId) {
                            state.students.filter { selectedClassId == null || it.classId == selectedClassId }
                        }
                        Text("Filter Per Siswa", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                FilterChip(selected = selectedStudentId == null, onClick = { selectedStudentId = null }, label = { Text("Semua Siswa") })
                            }
                            items(studentsChoices, key = { it.id }) { s ->
                                FilterChip(selected = selectedStudentId == s.id, onClick = { selectedStudentId = s.id }, label = { Text(s.fullName) })
                            }
                        }
                    }
                }
            }

            // Rekapitulasi Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Rekapitulasi • $periodLabel", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            MiniRecap("Total", "${filtered.size}", MaterialTheme.colorScheme.primary)
                            MiniRecap("Hadir", "$hadir (${pct.toInt()}%)", StatusPresent)
                            MiniRecap("Izin", "$izin", StatusPermission)
                            MiniRecap("Sakit", "$sakit", StatusSick)
                            MiniRecap("Alpa", "$alpa", StatusAbsent)
                        }
                    }
                }
            }

            // Export Actions
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Ekspor, Cetak & Bagikan", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    onExportPdf(reportTitle, periodLabel, filtered) { file ->
                                        lastGeneratedPdf = file
                                        FileShareHelper.shareFile(context, file, "application/pdf", "Bagikan Laporan PDF")
                                    }
                                },
                                modifier = Modifier.weight(1f).testTag("export_pdf_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(6.dp))
                                Text("Ekspor PDF")
                            }
                            Button(
                                onClick = {
                                    onExportExcel(reportTitle, periodLabel, filtered) { file ->
                                        lastGeneratedExcel = file
                                        FileShareHelper.shareFile(
                                            context,
                                            file,
                                            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                                            "Bagikan Laporan Excel"
                                        )
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = StatusPresent),
                                modifier = Modifier.weight(1f).testTag("export_excel_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(6.dp))
                                Text("Ekspor Excel")
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = {
                                    onExportPdf(reportTitle, periodLabel, filtered) { file ->
                                        lastGeneratedPdf = file
                                        FileShareHelper.printPdfFile(context, file, reportTitle)
                                    }
                                },
                                modifier = Modifier.weight(1f).testTag("print_pdf_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(6.dp))
                                Text("Cetak Laporan")
                            }
                            OutlinedButton(
                                onClick = {
                                    val target = lastGeneratedPdf
                                    if (target != null && target.exists()) {
                                        FileShareHelper.shareFile(context, target, "application/pdf", "Bagikan Laporan")
                                    } else {
                                        onExportPdf(reportTitle, periodLabel, filtered) { file ->
                                            lastGeneratedPdf = file
                                            FileShareHelper.shareFile(context, file, "application/pdf", "Bagikan Laporan")
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(6.dp))
                                Text("Bagikan")
                            }
                        }
                        if (lastGeneratedPdf != null || lastGeneratedExcel != null) {
                            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = buildString {
                                        lastGeneratedPdf?.let { append("PDF terakhir: ${it.name}\n") }
                                        lastGeneratedExcel?.let { append("Excel terakhir: ${it.name}") }
                                    }.trim(),
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    "Pratinjau Data (${filtered.size} baris)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateView(
                        title = "Belum ada data untuk filter ini",
                        description = "Ubah rentang periode atau filter kelas/siswa untuk menampilkan rekap absensi."
                    )
                }
            } else {
                items(filtered.take(30), key = { it.detailId }) { rec ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rec.studentName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "${rec.date} • ${rec.className} • ${rec.timeRecorded}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            StatusBadge(statusName = rec.status)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniRecap(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
