package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Schedule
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DayNames
import com.example.data.model.ScheduleEntity
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateView
import com.example.ui.components.PaiTopBar
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.StatusAbsent
import com.example.ui.viewmodel.PaiAttendUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SchedulesScreen(
    state: PaiAttendUiState,
    onBack: () -> Unit,
    onSaveSchedule: (
        id: Long, classId: Long, subjectId: Long, teacherId: Long?,
        dayOfWeek: String, startTime: String, endTime: String, room: String
    ) -> Unit,
    onDeleteSchedule: (ScheduleEntity) -> Unit
) {
    val canEdit = state.currentRole.canManageMasterData()
    var selectedDay by remember { mutableStateOf<String?>(null) }
    var editing by remember { mutableStateOf<ScheduleEntity?>(null) }
    var showForm by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<ScheduleEntity?>(null) }

    val classMap = remember(state.classes) { state.classes.associateBy { it.id } }
    val subjectMap = remember(state.subjects) { state.subjects.associateBy { it.id } }
    val teacherMap = remember(state.teachers) { state.teachers.associateBy { it.id } }

    val filtered = remember(state.schedules, selectedDay) {
        state.schedules.filter { selectedDay == null || it.dayOfWeek == selectedDay }
            .sortedWith(compareBy({ DayNames.ALL.indexOf(it.dayOfWeek) }, { it.startTime }))
    }

    Scaffold(
        topBar = {
            PaiTopBar(title = "Jadwal Pelajaran", subtitle = "${filtered.size} sesi jadwal", onBack = onBack)
        },
        floatingActionButton = {
            if (canEdit && state.classes.isNotEmpty() && state.subjects.isNotEmpty()) {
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
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedDay == null,
                        onClick = { selectedDay = null },
                        label = { Text("Semua Hari") }
                    )
                }
                items(DayNames.ALL) { day ->
                    FilterChip(
                        selected = selectedDay == day,
                        onClick = { selectedDay = day },
                        label = { Text(day) }
                    )
                }
            }

            if (filtered.isEmpty()) {
                EmptyStateView(
                    title = "Jadwal kosong",
                    description = "Belum ada jadwal pelajaran untuk hari yang dipilih."
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp, 4.dp, 16.dp, 88.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { sch ->
                        val clsName = classMap[sch.classId]?.name ?: "-"
                        val subName = subjectMap[sch.subjectId]?.name ?: "-"
                        val tchName = sch.teacherId?.let { teacherMap[it]?.fullName } ?: "-"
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
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(sch.dayOfWeek, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        Text(
                                            "${sch.startTime}",
                                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Text(
                                            "${sch.endTime}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(subName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("$clsName • ${sch.room.ifBlank { "Ruang -" }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                    Text(tchName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (canEdit) {
                                    IconButton(onClick = { editing = sch; showForm = true }) {
                                        Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.cd_edit), modifier = Modifier.size(20.dp))
                                    }
                                    IconButton(onClick = { toDelete = sch }) {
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
        var classId by remember { mutableStateOf(editing?.classId ?: state.classes.first().id) }
        var subjectId by remember { mutableStateOf(editing?.subjectId ?: state.subjects.first().id) }
        var teacherId by remember { mutableStateOf(editing?.teacherId ?: state.teachers.firstOrNull()?.id) }
        var day by remember { mutableStateOf(editing?.dayOfWeek ?: DayNames.ALL.first()) }
        var startTime by remember { mutableStateOf(editing?.startTime ?: "07:00") }
        var endTime by remember { mutableStateOf(editing?.endTime ?: "08:30") }
        var room by remember { mutableStateOf(editing?.room ?: "") }

        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text(if (editing == null) "Tambah Jadwal" else "Edit Jadwal", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Hari", style = MaterialTheme.typography.labelSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        DayNames.ALL.forEach { d ->
                            FilterChip(selected = day == d, onClick = { day = d }, label = { Text(d) })
                        }
                    }
                    Text("Kelas", style = MaterialTheme.typography.labelSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.classes.forEach { c ->
                            FilterChip(selected = classId == c.id, onClick = { classId = c.id }, label = { Text(c.name) })
                        }
                    }
                    Text("Mata Pelajaran", style = MaterialTheme.typography.labelSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.subjects.forEach { s ->
                            FilterChip(selected = subjectId == s.id, onClick = { subjectId = s.id }, label = { Text(s.name) })
                        }
                    }
                    Text("Guru Pengajar", style = MaterialTheme.typography.labelSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.teachers.forEach { t ->
                            FilterChip(selected = teacherId == t.id, onClick = { teacherId = t.id }, label = { Text(t.fullName.substringBefore(",")) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = startTime, onValueChange = { startTime = it }, label = { Text("Mulai") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = endTime, onValueChange = { endTime = it }, label = { Text("Selesai") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = room, onValueChange = { room = it }, label = { Text("Ruangan") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveSchedule(editing?.id ?: 0L, classId, subjectId, teacherId, day, startTime, endTime, room)
                    showForm = false
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showForm = false }) { Text("Batal") } }
        )
    }

    toDelete?.let { sch ->
        ConfirmDeleteDialog(
            title = "Hapus Jadwal?",
            message = "Apakah Anda yakin ingin menghapus jadwal ini?",
            onConfirm = { onDeleteSchedule(sch); toDelete = null },
            onDismiss = { toDelete = null }
        )
    }
}
