package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.LeaveRequestEntity
import com.example.data.model.LeaveStatus
import com.example.data.model.LeaveType
import com.example.data.model.UserRole
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateView
import com.example.ui.components.PaiTopBar
import com.example.ui.components.StatusBadge
import com.example.ui.theme.StatusAbsent
import com.example.ui.theme.StatusPresent
import com.example.ui.viewmodel.PaiAttendUiState
import com.example.utils.DateTimeUtils
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LeaveRequestsScreen(
    state: PaiAttendUiState,
    onBack: () -> Unit,
    onSubmitLeave: (studentId: Long, type: LeaveType, startDate: String, endDate: String, reason: String, attachmentUri: Uri?) -> Unit,
    onReviewLeave: (request: LeaveRequestEntity, decision: LeaveStatus, note: String) -> Unit,
    onDeleteLeave: (LeaveRequestEntity) -> Unit
) {
    val canApprove = state.currentRole.canApproveLeave()
    var filterStatus by remember { mutableStateOf<String?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var reviewTarget by remember { mutableStateOf<Pair<LeaveRequestEntity, LeaveStatus>?>(null) }
    var deleteTarget by remember { mutableStateOf<LeaveRequestEntity?>(null) }

    val studentMap = remember(state.students) { state.students.associateBy { it.id } }
    val classMap = remember(state.classes) { state.classes.associateBy { it.id } }

    val visibleRequests = remember(state.leaveRequests, filterStatus, state.currentUser, state.currentRole) {
        state.leaveRequests.filter { req ->
            val roleMatch = when (state.currentRole) {
                UserRole.STUDENT, UserRole.PARENT ->
                    state.currentUser?.linkedStudentId == null || req.studentId == state.currentUser.linkedStudentId
                else -> true
            }
            val statusMatch = filterStatus == null || req.status == filterStatus
            roleMatch && statusMatch
        }
    }

    Scaffold(
        topBar = {
            PaiTopBar(title = "Pengajuan Izin & Sakit", subtitle = "${visibleRequests.size} pengajuan", onBack = onBack)
        },
        floatingActionButton = {
            if (state.students.isNotEmpty()) {
                FloatingActionButton(
                    onClick = { showCreateDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Default.Add, contentDescription = stringResource(R.string.cd_add))
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            FlowRow(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(selected = filterStatus == null, onClick = { filterStatus = null }, label = { Text("Semua") })
                LeaveStatus.entries.forEach { st ->
                    FilterChip(selected = filterStatus == st.name, onClick = { filterStatus = st.name }, label = { Text(st.label) })
                }
            }

            if (visibleRequests.isEmpty()) {
                EmptyStateView(
                    title = "Tidak ada pengajuan",
                    description = "Tekan tombol + untuk mengajukan izin atau keterangan sakit dengan lampiran bukti."
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp, 4.dp, 16.dp, 88.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(visibleRequests, key = { it.id }) { req ->
                        val student = studentMap[req.studentId]
                        val clsName = student?.classId?.let { classMap[it]?.name } ?: "-"
                        val typeLabel = if (req.type == LeaveType.SICK.name) "Sakit" else "Izin"

                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            student?.fullName ?: "Siswa",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            "$clsName • $typeLabel • ${DateTimeUtils.formatDisplayDate(req.startDate)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    StatusBadge(statusName = req.status)
                                }

                                Text(req.reason, style = MaterialTheme.typography.bodyMedium)

                                if (!req.attachmentPath.isNullOrBlank()) {
                                    val file = File(req.attachmentPath)
                                    if (file.exists()) {
                                        AsyncImage(
                                            model = file,
                                            contentDescription = stringResource(R.string.cd_attachment),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(140.dp)
                                                .clip(RoundedCornerShape(12.dp)),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                }

                                if (req.reviewerNote.isNotBlank()) {
                                    Text(
                                        "Catatan: ${req.reviewerNote}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (canApprove && req.status == LeaveStatus.PENDING.name) {
                                        OutlinedButton(
                                            onClick = { reviewTarget = req to LeaveStatus.REJECTED },
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusAbsent),
                                            modifier = Modifier.padding(end = 8.dp)
                                        ) {
                                            Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.size(4.dp))
                                            Text("Tolak")
                                        }
                                        Button(
                                            onClick = { reviewTarget = req to LeaveStatus.APPROVED },
                                            colors = ButtonDefaults.buttonColors(containerColor = StatusPresent)
                                        ) {
                                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.size(4.dp))
                                            Text("Setujui")
                                        }
                                    } else if (canApprove || req.status == LeaveStatus.PENDING.name) {
                                        IconButton(onClick = { deleteTarget = req }) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = stringResource(R.string.cd_delete), tint = StatusAbsent)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        val defaultStudentId = state.currentUser?.linkedStudentId ?: state.students.first().id
        var selectedStudentId by remember { mutableStateOf(defaultStudentId) }
        var leaveType by remember { mutableStateOf(LeaveType.PERMISSION) }
        var startDate by remember { mutableStateOf(DateTimeUtils.todayIso()) }
        var endDate by remember { mutableStateOf(DateTimeUtils.todayIso()) }
        var reason by remember { mutableStateOf("") }
        var attachmentUri by remember { mutableStateOf<Uri?>(null) }

        val photoPicker = rememberLauncherForActivityResult(
            ActivityResultContracts.PickVisualMedia()
        ) { uri -> attachmentUri = uri }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Ajukan Izin / Sakit", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (state.currentRole != UserRole.STUDENT && state.currentRole != UserRole.PARENT) {
                        Text("Pilih Siswa", style = MaterialTheme.typography.labelSmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            state.students.take(8).forEach { s ->
                                FilterChip(
                                    selected = selectedStudentId == s.id,
                                    onClick = { selectedStudentId = s.id },
                                    label = { Text(s.fullName.substringBefore(" ")) }
                                )
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LeaveType.entries.forEach { t ->
                            FilterChip(selected = leaveType == t, onClick = { leaveType = t }, label = { Text(t.label) })
                        }
                    }
                    OutlinedTextField(value = startDate, onValueChange = { startDate = it }, label = { Text("Tanggal Mulai (yyyy-MM-dd)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = endDate, onValueChange = { endDate = it }, label = { Text("Tanggal Selesai (yyyy-MM-dd)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Alasan *") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.AttachFile, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(if (attachmentUri == null) "Lampirkan Foto Bukti (Opsional)" else "Foto bukti dipilih ✓")
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSubmitLeave(selectedStudentId, leaveType, startDate, endDate, reason, attachmentUri)
                        showCreateDialog = false
                    },
                    enabled = reason.isNotBlank()
                ) { Text("Kirim") }
            },
            dismissButton = { TextButton(onClick = { showCreateDialog = false }) { Text("Batal") } }
        )
    }

    reviewTarget?.let { (req, decision) ->
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { reviewTarget = null },
            title = { Text(if (decision == LeaveStatus.APPROVED) "Setujui Pengajuan?" else "Tolak Pengajuan?", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        if (decision == LeaveStatus.APPROVED) "Status akan otomatis diperbarui pada absensi kedatangan siswa."
                        else "Tambahkan alasan penolakan jika diperlukan."
                    )
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Catatan Guru / Admin") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    onReviewLeave(req, decision, note)
                    reviewTarget = null
                }) { Text("Konfirmasi") }
            },
            dismissButton = { TextButton(onClick = { reviewTarget = null }) { Text("Batal") } }
        )
    }

    deleteTarget?.let { req ->
        ConfirmDeleteDialog(
            title = "Hapus Pengajuan?",
            message = "Apakah Anda yakin ingin menghapus pengajuan izin/sakit ini?",
            onConfirm = { onDeleteLeave(req); deleteTarget = null },
            onDismiss = { deleteTarget = null }
        )
    }
}
