package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ClassEntity
import com.example.data.model.StudentEntity
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateView
import com.example.ui.components.PaiSearchBar
import com.example.ui.components.PaiTopBar
import com.example.ui.components.QrBadgeDialog
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.StatusAbsent
import com.example.ui.viewmodel.PaiAttendUiState

@Composable
fun StudentsScreen(
    state: PaiAttendUiState,
    onBack: () -> Unit,
    onSaveStudent: (
        id: Long,
        nisn: String,
        fullName: String,
        gender: String,
        classId: Long?,
        phone: String,
        address: String,
        parentName: String,
        parentPhone: String
    ) -> Unit,
    onDeleteStudent: (StudentEntity) -> Unit
) {
    val canEdit = state.currentRole.canManageMasterData()
    var query by remember { mutableStateOf("") }
    var selectedClassId by remember { mutableStateOf<Long?>(null) }
    var editingStudent by remember { mutableStateOf<StudentEntity?>(null) }
    var showFormDialog by remember { mutableStateOf(false) }
    var studentToDelete by remember { mutableStateOf<StudentEntity?>(null) }
    var qrStudent by remember { mutableStateOf<StudentEntity?>(null) }

    val classMap = remember(state.classes) { state.classes.associateBy { it.id } }

    val filtered = remember(state.students, query, selectedClassId) {
        state.students.filter { s ->
            val matchClass = selectedClassId == null || s.classId == selectedClassId
            val matchQuery = query.isBlank() ||
                s.fullName.contains(query, ignoreCase = true) ||
                s.nisn.contains(query, ignoreCase = true)
            matchClass && matchQuery
        }
    }

    Scaffold(
        topBar = {
            PaiTopBar(
                title = "Data Siswa",
                subtitle = "${filtered.size} dari ${state.students.size} siswa",
                onBack = onBack
            )
        },
        floatingActionButton = {
            if (canEdit) {
                FloatingActionButton(
                    onClick = {
                        editingStudent = null
                        showFormDialog = true
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("add_student_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = stringResource(R.string.cd_add))
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PaiSearchBar(
                    query = query,
                    onQueryChange = { query = it },
                    placeholder = "Cari nama atau NISN siswa..."
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedClassId == null,
                            onClick = { selectedClassId = null },
                            label = { Text("Semua Kelas") }
                        )
                    }
                    items(state.classes, key = { it.id }) { cls ->
                        FilterChip(
                            selected = selectedClassId == cls.id,
                            onClick = { selectedClassId = cls.id },
                            label = { Text(cls.name) }
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                EmptyStateView(
                    title = "Belum ada data siswa",
                    description = "Tambahkan siswa baru atau ubah kata kunci pencarian.",
                    actionLabel = if (canEdit) "Tambah Siswa" else null,
                    onAction = if (canEdit) {
                        {
                            editingStudent = null
                            showFormDialog = true
                        }
                    } else null
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { student ->
                        val clsName = student.classId?.let { classMap[it]?.name } ?: "Belum ada kelas"
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(SkyContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = student.fullName.take(1).uppercase(),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = student.fullName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "NISN: ${student.nisn} • $clsName",
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (student.phone.isNotBlank()) {
                                        Text(
                                            text = "Telp: ${student.phone} • ${if (student.gender == "L") "Laki-laki" else "Perempuan"}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(onClick = { qrStudent = student }) {
                                    Icon(
                                        Icons.Default.QrCode2,
                                        contentDescription = stringResource(R.string.cd_qr_code),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                if (canEdit) {
                                    IconButton(onClick = {
                                        editingStudent = student
                                        showFormDialog = true
                                    }) {
                                        Icon(
                                            Icons.Default.Edit,
                                            contentDescription = stringResource(R.string.cd_edit),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(onClick = { studentToDelete = student }) {
                                        Icon(
                                            Icons.Default.DeleteOutline,
                                            contentDescription = stringResource(R.string.cd_delete),
                                            tint = StatusAbsent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFormDialog) {
        StudentFormDialog(
            initial = editingStudent,
            classes = state.classes,
            onDismiss = { showFormDialog = false },
            onSave = { nisn, name, gender, clsId, phone, addr, parentName, parentPhone ->
                onSaveStudent(editingStudent?.id ?: 0L, nisn, name, gender, clsId, phone, addr, parentName, parentPhone)
                showFormDialog = false
            }
        )
    }

    studentToDelete?.let { st ->
        ConfirmDeleteDialog(
            title = "Hapus Data Siswa?",
            message = "Menghapus \"${st.fullName}\" juga akan menghapus riwayat absensi siswa ini.",
            onConfirm = {
                onDeleteStudent(st)
                studentToDelete = null
            },
            onDismiss = { studentToDelete = null }
        )
    }

    qrStudent?.let { st ->
        QrBadgeDialog(
            title = st.fullName,
            subtitle = "NISN: ${st.nisn} • ${st.classId?.let { classMap[it]?.name } ?: "-"}",
            qrContent = st.qrCode,
            onDismiss = { qrStudent = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudentFormDialog(
    initial: StudentEntity?,
    classes: List<ClassEntity>,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Long?, String, String, String, String) -> Unit
) {
    var nisn by remember { mutableStateOf(initial?.nisn ?: "") }
    var fullName by remember { mutableStateOf(initial?.fullName ?: "") }
    var gender by remember { mutableStateOf(initial?.gender ?: "L") }
    var classId by remember { mutableStateOf(initial?.classId ?: classes.firstOrNull()?.id) }
    var phone by remember { mutableStateOf(initial?.phone ?: "") }
    var address by remember { mutableStateOf(initial?.address ?: "") }
    var parentName by remember { mutableStateOf("") }
    var parentPhone by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Siswa" else "Edit Data Siswa", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = nisn,
                    onValueChange = { nisn = it },
                    label = { Text("NISN / NIM *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Nama Lengkap *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Jenis Kelamin", style = MaterialTheme.typography.labelSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = gender == "L", onClick = { gender = "L" }, label = { Text("Laki-laki") })
                    FilterChip(selected = gender == "P", onClick = { gender = "P" }, label = { Text("Perempuan") })
                }
                Text("Pilih Kelas", style = MaterialTheme.typography.labelSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    classes.forEach { cls ->
                        FilterChip(
                            selected = classId == cls.id,
                            onClick = { classId = cls.id },
                            label = { Text(cls.name) }
                        )
                    }
                }
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("No. Telepon") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Alamat") },
                    modifier = Modifier.fillMaxWidth()
                )
                if (initial == null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("Kontak Orang Tua (Opsional)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = parentName,
                        onValueChange = { parentName = it },
                        label = { Text("Nama Orang Tua / Wali") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = parentPhone,
                        onValueChange = { parentPhone = it },
                        label = { Text("Telepon Orang Tua") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(nisn, fullName, gender, classId, phone, address, parentName, parentPhone) },
                enabled = nisn.isNotBlank() && fullName.isNotBlank()
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
