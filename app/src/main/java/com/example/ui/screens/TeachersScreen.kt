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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.TeacherEntity
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateView
import com.example.ui.components.PaiSearchBar
import com.example.ui.components.PaiTopBar
import com.example.ui.components.QrBadgeDialog
import com.example.ui.theme.BlueAccent
import com.example.ui.theme.StatusAbsent
import com.example.ui.theme.StatusSickContainer
import com.example.ui.viewmodel.PaiAttendUiState

@Composable
fun TeachersScreen(
    state: PaiAttendUiState,
    onBack: () -> Unit,
    onSaveTeacher: (
        id: Long, nip: String, fullName: String, gender: String,
        specialization: String, phone: String, email: String, isHomeroom: Boolean
    ) -> Unit,
    onDeleteTeacher: (TeacherEntity) -> Unit
) {
    val canEdit = state.currentRole.canManageMasterData()
    var query by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<TeacherEntity?>(null) }
    var showForm by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<TeacherEntity?>(null) }
    var qrTeacher by remember { mutableStateOf<TeacherEntity?>(null) }

    val filtered = remember(state.teachers, query) {
        state.teachers.filter {
            query.isBlank() ||
                it.fullName.contains(query, ignoreCase = true) ||
                it.nip.contains(query, ignoreCase = true) ||
                it.specialization.contains(query, ignoreCase = true)
        }
    }

    Scaffold(
        topBar = {
            PaiTopBar(title = "Data Guru & Dosen", subtitle = "${filtered.size} pengajar", onBack = onBack)
        },
        floatingActionButton = {
            if (canEdit) {
                FloatingActionButton(
                    onClick = { editing = null; showForm = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Default.Add, contentDescription = stringResource(R.string.cd_add))
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            PaiSearchBar(
                query = query,
                onQueryChange = { query = it },
                placeholder = "Cari nama, NIP, atau bidang studi...",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
            if (filtered.isEmpty()) {
                EmptyStateView(
                    title = "Belum ada data guru",
                    description = "Tambahkan guru atau dosen untuk mulai mengelola kelas dan jadwal."
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { teacher ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier.size(44.dp).clip(CircleShape).background(StatusSickContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = teacher.fullName.take(1).uppercase(),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = BlueAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = teacher.fullName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "NIP: ${teacher.nip}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = teacher.specialization,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BlueAccent,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        if (teacher.isHomeroom) {
                                            Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primaryContainer) {
                                                Text(
                                                    "Wali Kelas",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                IconButton(onClick = { qrTeacher = teacher }) {
                                    Icon(Icons.Default.QrCode2, contentDescription = stringResource(R.string.cd_qr_code), tint = MaterialTheme.colorScheme.primary)
                                }
                                if (canEdit) {
                                    IconButton(onClick = { editing = teacher; showForm = true }) {
                                        Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.cd_edit), modifier = Modifier.size(20.dp))
                                    }
                                    IconButton(onClick = { toDelete = teacher }) {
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

    if (showForm) {
        var nip by remember { mutableStateOf(editing?.nip ?: "") }
        var fullName by remember { mutableStateOf(editing?.fullName ?: "") }
        var gender by remember { mutableStateOf(editing?.gender ?: "L") }
        var spec by remember { mutableStateOf(editing?.specialization ?: "") }
        var phone by remember { mutableStateOf(editing?.phone ?: "") }
        var email by remember { mutableStateOf(editing?.email ?: "") }
        var isHomeroom by remember { mutableStateOf(editing?.isHomeroom ?: false) }

        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text(if (editing == null) "Tambah Guru" else "Edit Guru", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = nip, onValueChange = { nip = it }, label = { Text("NIP / NIDN *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Nama Lengkap *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = gender == "L", onClick = { gender = "L" }, label = { Text("Laki-laki") })
                        FilterChip(selected = gender == "P", onClick = { gender = "P" }, label = { Text("Perempuan") })
                    }
                    OutlinedTextField(value = spec, onValueChange = { spec = it }, label = { Text("Bidang Studi / Mapel") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("No. Telepon") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isHomeroom, onCheckedChange = { isHomeroom = it })
                        Text("Bertugas sebagai Wali Kelas")
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveTeacher(editing?.id ?: 0L, nip, fullName, gender, spec, phone, email, isHomeroom)
                        showForm = false
                    },
                    enabled = nip.isNotBlank() && fullName.isNotBlank()
                ) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showForm = false }) { Text("Batal") } }
        )
    }

    toDelete?.let { t ->
        ConfirmDeleteDialog(
            title = "Hapus Data Guru?",
            message = "Apakah Anda yakin ingin menghapus \"${t.fullName}\"?",
            onConfirm = { onDeleteTeacher(t); toDelete = null },
            onDismiss = { toDelete = null }
        )
    }

    qrTeacher?.let { t ->
        QrBadgeDialog(
            title = t.fullName,
            subtitle = "NIP: ${t.nip} • ${t.specialization}",
            qrContent = t.qrCode.ifBlank { "PAI-TCH-${t.nip.takeLast(6)}" },
            onDismiss = { qrTeacher = null }
        )
    }
}
