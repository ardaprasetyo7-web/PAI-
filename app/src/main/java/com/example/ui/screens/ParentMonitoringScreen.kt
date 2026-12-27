package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MedicalInformation
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AttendanceStatus
import com.example.data.model.AttendanceType
import com.example.data.model.UserRole
import com.example.ui.components.EmptyStateView
import com.example.ui.components.OfflineModeChip
import com.example.ui.components.PaiTopBar
import com.example.ui.components.QrBadgeDialog
import com.example.ui.components.StatCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.StatusAbsent
import com.example.ui.theme.StatusAbsentContainer
import com.example.ui.theme.StatusPermission
import com.example.ui.theme.StatusPermissionContainer
import com.example.ui.theme.StatusPresent
import com.example.ui.theme.StatusPresentContainer
import com.example.ui.theme.StatusSick
import com.example.ui.theme.StatusSickContainer
import com.example.ui.viewmodel.PaiAttendUiState
import com.example.utils.DateTimeUtils

@Composable
fun ParentMonitoringScreen(
    state: PaiAttendUiState,
    onBack: () -> Unit
) {
    val isParentRole = state.currentRole == UserRole.PARENT
    val initialChildId = state.currentUser?.linkedStudentId ?: state.students.firstOrNull()?.id
    var selectedStudentId by remember(state.students, state.currentUser) {
        mutableStateOf(initialChildId)
    }
    var showQr by remember { mutableStateOf(false) }

    val classMap = remember(state.classes) { state.classes.associateBy { it.id } }
    val selectedStudent = remember(state.students, selectedStudentId) {
        state.students.firstOrNull { it.id == selectedStudentId }
    }
    val parentInfo = remember(state.parents, selectedStudentId) {
        state.parents.firstOrNull { it.studentId == selectedStudentId }
    }

    val studentHistory = remember(state.joinedRecords, selectedStudentId) {
        state.joinedRecords.filter { it.studentId == selectedStudentId }
    }

    val hadirCount = studentHistory.count { it.status == AttendanceStatus.PRESENT.name }
    val izinCount = studentHistory.count { it.status == AttendanceStatus.PERMISSION.name }
    val sakitCount = studentHistory.count { it.status == AttendanceStatus.SICK.name }
    val alpaCount = studentHistory.count { it.status == AttendanceStatus.ABSENT.name }

    Scaffold(
        topBar = {
            PaiTopBar(
                title = "Pemantauan Orang Tua",
                subtitle = "Data kehadiran lokal di perangkat ini",
                onBack = onBack
            )
        }
    ) { padding ->
        if (selectedStudent == null) {
            EmptyStateView(
                title = "Belum ada data siswa terhubung",
                description = "Hubungkan akun orang tua dengan data siswa melalui menu Pengaturan > Kelola Akun.",
                modifier = Modifier.padding(padding)
            )
        } else {
            val className = selectedStudent.classId?.let { classMap[it]?.name } ?: "-"
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    OfflineModeChip()
                }

                if (!isParentRole && state.students.size > 1) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(state.students, key = { it.id }) { s ->
                                FilterChip(
                                    selected = selectedStudentId == s.id,
                                    onClick = { selectedStudentId = s.id },
                                    label = { Text(s.fullName) }
                                )
                            }
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(52.dp).clip(CircleShape).background(SkyContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    selectedStudent.fullName.take(1).uppercase(),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(selectedStudent.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("NISN: ${selectedStudent.nisn} • Kelas $className", style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono), color = MaterialTheme.colorScheme.primary)
                                Text(
                                    "Wali: ${parentInfo?.fullName ?: "Belum diisi"} ${parentInfo?.phone?.let { "($it)" } ?: ""}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { showQr = true }) {
                                Icon(Icons.Default.QrCode2, contentDescription = stringResource(R.string.cd_qr_code), tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }

                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatCard("Hadir", "$hadirCount", Icons.Default.CheckCircle, StatusPresent, StatusPresentContainer, Modifier.weight(1f))
                        StatCard("Izin", "$izinCount", Icons.AutoMirrored.Filled.Assignment, StatusPermission, StatusPermissionContainer, Modifier.weight(1f))
                    }
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatCard("Sakit", "$sakitCount", Icons.Default.MedicalInformation, StatusSick, StatusSickContainer, Modifier.weight(1f))
                        StatCard("Alpa", "$alpaCount", Icons.AutoMirrored.Filled.FactCheck, StatusAbsent, StatusAbsentContainer, Modifier.weight(1f))
                    }
                }

                item {
                    Text(
                        "Catatan Kehadiran Anak (${studentHistory.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (studentHistory.isEmpty()) {
                    item {
                        EmptyStateView(
                            title = "Belum ada catatan kehadiran",
                            description = "Riwayat kehadiran akan muncul setelah guru melakukan absensi."
                        )
                    }
                } else {
                    items(studentHistory, key = { it.detailId }) { rec ->
                        val typeLabel = try { AttendanceType.valueOf(rec.type).label } catch (_: Exception) { rec.type }
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${DateTimeUtils.formatDisplayDate(rec.date)} • $typeLabel",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        "Waktu: ${rec.timeRecorded}" + (rec.subjectName?.let { " • $it" } ?: ""),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                StatusBadge(statusName = rec.status)
                            }
                        }
                    }
                }

                item {
                    Text(
                        "Catatan: Pada versi offline, pemantauan orang tua membaca data yang tersimpan langsung pada perangkat Android ini (tanpa sinkronisasi online).",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (showQr && selectedStudent != null) {
        QrBadgeDialog(
            title = selectedStudent.fullName,
            subtitle = "NISN: ${selectedStudent.nisn}",
            qrContent = selectedStudent.qrCode,
            onDismiss = { showQr = false }
        )
    }
}
