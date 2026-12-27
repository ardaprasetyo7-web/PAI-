package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AttendanceRecordJoined
import com.example.data.model.AttendanceStatus
import com.example.data.model.AttendanceType
import com.example.data.model.UserRole
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateView
import com.example.ui.components.PaiSearchBar
import com.example.ui.components.PaiTopBar
import com.example.ui.components.StatusBadge
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.StatusAbsent
import com.example.ui.viewmodel.PaiAttendUiState
import com.example.utils.DateTimeUtils

@Composable
fun AttendanceHistoryScreen(
    state: PaiAttendUiState,
    onBack: () -> Unit,
    onDeleteDetail: (Long) -> Unit
) {
    val canDelete = state.currentRole.canManageMasterData()
    var query by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf<String?>(null) }
    var selectedStatus by remember { mutableStateOf<String?>(null) }
    var deleteTarget by remember { mutableStateOf<AttendanceRecordJoined?>(null) }

    val filtered = remember(state.joinedRecords, query, selectedType, selectedStatus, state.currentRole, state.currentUser) {
        state.joinedRecords.filter { rec ->
            val roleMatch = when (state.currentRole) {
                UserRole.STUDENT, UserRole.PARENT ->
                    state.currentUser?.linkedStudentId == null || rec.studentId == state.currentUser.linkedStudentId
                else -> true
            }
            val matchType = selectedType == null || rec.type == selectedType
            val matchStatus = selectedStatus == null || rec.status == selectedStatus
            val matchQ = query.isBlank() ||
                rec.studentName.contains(query, ignoreCase = true) ||
                rec.nisn.contains(query, ignoreCase = true) ||
                rec.className.contains(query, ignoreCase = true) ||
                rec.date.contains(query, ignoreCase = true)
            roleMatch && matchType && matchStatus && matchQ
        }
    }

    Scaffold(
        topBar = {
            PaiTopBar(
                title = "Riwayat Absensi",
                subtitle = "${filtered.size} catatan ditemukan",
                onBack = onBack
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PaiSearchBar(
                    query = query,
                    onQueryChange = { query = it },
                    placeholder = "Cari siswa, NISN, kelas, atau tanggal..."
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(selected = selectedType == null, onClick = { selectedType = null }, label = { Text("Semua Jenis") })
                    }
                    items(AttendanceType.entries) { t ->
                        FilterChip(selected = selectedType == t.name, onClick = { selectedType = t.name }, label = { Text(t.label) })
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(selected = selectedStatus == null, onClick = { selectedStatus = null }, label = { Text("Semua Status") })
                    }
                    items(AttendanceStatus.entries) { s ->
                        FilterChip(selected = selectedStatus == s.name, onClick = { selectedStatus = s.name }, label = { Text(s.label) })
                    }
                }
            }

            if (filtered.isEmpty()) {
                EmptyStateView(
                    title = "Belum ada riwayat absensi",
                    description = "Data absensi kedatangan, mata pelajaran, dan kepulangan akan tampil di sini."
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp, 4.dp, 16.dp, 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.detailId }) { rec ->
                        val typeLabel = try { AttendanceType.valueOf(rec.type).label } catch (_: Exception) { rec.type }
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(rec.studentName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        if (rec.method == "QR_CODE") {
                                            Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                                                Icon(Icons.Default.QrCode2, contentDescription = "QR", modifier = Modifier.padding(2.dp).size(13.dp), tint = MaterialTheme.colorScheme.primary)
                                            }
                                        }
                                    }
                                    Text(
                                        "${rec.className} • $typeLabel" + (rec.subjectName?.let { " ($it)" } ?: ""),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        "${DateTimeUtils.formatDisplayDate(rec.date)} • ${rec.timeRecorded}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (rec.notes.isNotBlank()) {
                                        Text(rec.notes, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                StatusBadge(statusName = rec.status)
                                if (canDelete) {
                                    IconButton(onClick = { deleteTarget = rec }) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = stringResource(R.string.cd_delete), tint = StatusAbsent, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    deleteTarget?.let { rec ->
        ConfirmDeleteDialog(
            title = "Hapus Catatan Absensi?",
            message = "Hapus catatan ${rec.studentName} tanggal ${rec.date}?",
            onConfirm = { onDeleteDetail(rec.detailId); deleteTarget = null },
            onDismiss = { deleteTarget = null }
        )
    }
}
