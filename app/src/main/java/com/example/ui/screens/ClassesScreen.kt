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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Class
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ClassEntity
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateView
import com.example.ui.components.PaiTopBar
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.StatusAbsent
import com.example.ui.viewmodel.PaiAttendUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ClassesScreen(
    state: PaiAttendUiState,
    onBack: () -> Unit,
    onSaveClass: (id: Long, name: String, gradeLevel: String, major: String, roomName: String, homeroomTeacherId: Long?) -> Unit,
    onDeleteClass: (ClassEntity) -> Unit
) {
    val canEdit = state.currentRole.canManageMasterData()
    var editing by remember { mutableStateOf<ClassEntity?>(null) }
    var showForm by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<ClassEntity?>(null) }

    val teacherMap = remember(state.teachers) { state.teachers.associateBy { it.id } }

    Scaffold(
        topBar = {
            PaiTopBar(
                title = "Data Kelas",
                subtitle = "${state.classes.size} kelas • ${state.activeAcademicYear?.name ?: ""}",
                onBack = onBack
            )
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
        if (state.classes.isEmpty()) {
            EmptyStateView(
                title = "Belum ada kelas",
                description = "Tambahkan kelas atau rombongan belajar.",
                modifier = Modifier.padding(padding)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 88.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.classes, key = { it.id }) { cls ->
                    val studentCount = state.students.count { it.classId == cls.id }
                    val homeroomName = cls.homeroomTeacherId?.let { teacherMap[it]?.fullName } ?: "Belum ditentukan"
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
                                modifier = Modifier.size(46.dp).clip(RoundedCornerShape(12.dp)).background(SkyContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Class, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(cls.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    "Tingkat ${cls.gradeLevel} • ${cls.roomName.ifBlank { "Ruang -" }} • $studentCount siswa",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    "Wali Kelas: $homeroomName",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            if (canEdit) {
                                IconButton(onClick = { editing = cls; showForm = true }) {
                                    Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.cd_edit), modifier = Modifier.size(20.dp))
                                }
                                IconButton(onClick = { toDelete = cls }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = stringResource(R.string.cd_delete), tint = StatusAbsent, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        var name by remember { mutableStateOf(editing?.name ?: "") }
        var gradeLevel by remember { mutableStateOf(editing?.gradeLevel ?: "") }
        var major by remember { mutableStateOf(editing?.major ?: "") }
        var room by remember { mutableStateOf(editing?.roomName ?: "") }
        var homeroomId by remember { mutableStateOf(editing?.homeroomTeacherId) }

        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text(if (editing == null) "Tambah Kelas" else "Edit Kelas", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Kelas * (mis. X IPA 1)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = gradeLevel, onValueChange = { gradeLevel = it }, label = { Text("Tingkat (mis. X / 7 / Semester 1)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = major, onValueChange = { major = it }, label = { Text("Jurusan / Program") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = room, onValueChange = { room = it }, label = { Text("Ruangan") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Text("Wali Kelas", style = MaterialTheme.typography.labelSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.teachers.forEach { t ->
                            FilterChip(
                                selected = homeroomId == t.id,
                                onClick = { homeroomId = t.id },
                                label = { Text(t.fullName.substringBefore(",")) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveClass(editing?.id ?: 0L, name, gradeLevel, major, room, homeroomId)
                        showForm = false
                    },
                    enabled = name.isNotBlank()
                ) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showForm = false }) { Text("Batal") } }
        )
    }

    toDelete?.let { cls ->
        ConfirmDeleteDialog(
            title = "Hapus Kelas?",
            message = "Apakah Anda yakin ingin menghapus kelas \"${cls.name}\"?",
            onConfirm = { onDeleteClass(cls); toDelete = null },
            onDismiss = { toDelete = null }
        )
    }
}
