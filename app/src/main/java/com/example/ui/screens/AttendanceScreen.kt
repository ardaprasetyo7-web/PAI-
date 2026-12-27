package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AttendanceStatus
import com.example.data.model.AttendanceType
import com.example.data.model.StudentEntity
import com.example.ui.components.EmptyStateView
import com.example.ui.components.PaiSearchBar
import com.example.ui.components.PaiTopBar
import com.example.ui.components.QrScannerDialog
import com.example.ui.components.StatusBadge
import com.example.ui.theme.JetBrainsMono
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
fun AttendanceScreen(
    type: AttendanceType,
    state: PaiAttendUiState,
    onBack: () -> Unit,
    onRecordManual: (
        student: StudentEntity,
        date: String,
        type: AttendanceType,
        status: AttendanceStatus,
        subjectId: Long?,
        scheduleId: Long
    ) -> Unit,
    onRecordQr: (
        qrCode: String,
        date: String,
        type: AttendanceType,
        subjectId: Long?,
        scheduleId: Long
    ) -> Unit
) {
    val today = remember { DateTimeUtils.todayIso() }
    var selectedClassId by remember(state.classes) {
        mutableStateOf(state.classes.firstOrNull()?.id)
    }
    var selectedScheduleId by remember(state.schedules, selectedClassId) {
        mutableStateOf(
            state.schedules.firstOrNull { it.classId == selectedClassId }?.id ?: 0L
        )
    }
    var query by remember { mutableStateOf("") }
    var showQrScanner by remember { mutableStateOf(false) }

    val subjectMap = remember(state.subjects) { state.subjects.associateBy { it.id } }
    val classSchedules = remember(state.schedules, selectedClassId) {
        state.schedules.filter { it.classId == selectedClassId }
    }
    val activeSchedule = remember(classSchedules, selectedScheduleId) {
        classSchedules.firstOrNull { it.id == selectedScheduleId }
    }

    val studentsInClass = remember(state.students, selectedClassId, query) {
        state.students.filter { s ->
            val inClass = selectedClassId == null || s.classId == selectedClassId
            val matchQ = query.isBlank() ||
                s.fullName.contains(query, ignoreCase = true) ||
                s.nisn.contains(query, ignoreCase = true)
            inClass && matchQ
        }
    }

    val todayMap = remember(state.joinedRecords, today, type, selectedScheduleId) {
        state.joinedRecords.filter { rec ->
            rec.date == today &&
                rec.type == type.name &&
                (type != AttendanceType.SUBJECT || activeSchedule == null || rec.subjectName == subjectMap[activeSchedule.subjectId]?.name)
        }.associateBy { it.studentId }
    }

    val title = when (type) {
        AttendanceType.ARRIVAL -> "Absensi Kedatangan"
        AttendanceType.SUBJECT -> "Absensi Mata Pelajaran"
        AttendanceType.DEPARTURE -> "Absensi Kepulangan"
    }

    val canRecord = state.currentRole.canRecordAttendance()

    Scaffold(
        topBar = {
            PaiTopBar(
                title = title,
                subtitle = DateTimeUtils.formatFullDate(today),
                onBack = onBack
            )
        },
        floatingActionButton = {
            if (canRecord) {
                ExtendedFloatingActionButton(
                    onClick = { showQrScanner = true },
                    icon = { Icon(Icons.Default.QrCodeScanner, contentDescription = null) },
                    text = { Text("Pindai QR") },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("scan_qr_fab")
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.classes, key = { it.id }) { cls ->
                        FilterChip(
                            selected = selectedClassId == cls.id,
                            onClick = {
                                selectedClassId = cls.id
                                selectedScheduleId = state.schedules.firstOrNull { it.classId == cls.id }?.id ?: 0L
                            },
                            label = { Text(cls.name) }
                        )
                    }
                }

                if (type == AttendanceType.SUBJECT) {
                    if (classSchedules.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = StatusPermissionContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Kelas ini belum memiliki jadwal pelajaran. Tambahkan jadwal terlebih dahulu.",
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusPermission,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(classSchedules, key = { it.id }) { sch ->
                                val subName = subjectMap[sch.subjectId]?.name ?: "Mapel"
                                FilterChip(
                                    selected = selectedScheduleId == sch.id,
                                    onClick = { selectedScheduleId = sch.id },
                                    leadingIcon = {
                                        Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                                    },
                                    label = { Text("$subName (${sch.startTime})") }
                                )
                            }
                        }
                    }
                }

                PaiSearchBar(
                    query = query,
                    onQueryChange = { query = it },
                    placeholder = "Cari nama atau NISN..."
                )

                // Live recorded count chip row
                val recordedCount = studentsInClass.count { todayMap.containsKey(it.id) }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tercatat: $recordedCount / ${studentsInClass.size} siswa",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Ketuk H/I/S/A untuk absen manual",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (studentsInClass.isEmpty()) {
                EmptyStateView(
                    title = "Belum ada siswa di kelas ini",
                    description = "Pilih kelas lain atau tambahkan siswa melalui menu Data Siswa."
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(studentsInClass, key = { it.id }) { student ->
                        val rec = todayMap[student.id]
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = student.fullName,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "NISN: ${student.nisn}" + (rec?.let { " • ${it.timeRecorded}" } ?: " • Belum absen"),
                                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (rec != null) {
                                        StatusBadge(statusName = rec.status)
                                    }
                                }

                                if (canRecord) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        AttendanceStatusButton(
                                            label = "Hadir",
                                            code = "H",
                                            selected = rec?.status == AttendanceStatus.PRESENT.name,
                                            activeBg = StatusPresent,
                                            inactiveBg = StatusPresentContainer,
                                            inactiveFg = StatusPresent,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            onRecordManual(
                                                student, today, type, AttendanceStatus.PRESENT,
                                                activeSchedule?.subjectId, activeSchedule?.id ?: 0L
                                            )
                                        }
                                        AttendanceStatusButton(
                                            label = "Izin",
                                            code = "I",
                                            selected = rec?.status == AttendanceStatus.PERMISSION.name,
                                            activeBg = StatusPermission,
                                            inactiveBg = StatusPermissionContainer,
                                            inactiveFg = StatusPermission,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            onRecordManual(
                                                student, today, type, AttendanceStatus.PERMISSION,
                                                activeSchedule?.subjectId, activeSchedule?.id ?: 0L
                                            )
                                        }
                                        AttendanceStatusButton(
                                            label = "Sakit",
                                            code = "S",
                                            selected = rec?.status == AttendanceStatus.SICK.name,
                                            activeBg = StatusSick,
                                            inactiveBg = StatusSickContainer,
                                            inactiveFg = StatusSick,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            onRecordManual(
                                                student, today, type, AttendanceStatus.SICK,
                                                activeSchedule?.subjectId, activeSchedule?.id ?: 0L
                                            )
                                        }
                                        AttendanceStatusButton(
                                            label = "Alpa",
                                            code = "A",
                                            selected = rec?.status == AttendanceStatus.ABSENT.name,
                                            activeBg = StatusAbsent,
                                            inactiveBg = StatusAbsentContainer,
                                            inactiveFg = StatusAbsent,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            onRecordManual(
                                                student, today, type, AttendanceStatus.ABSENT,
                                                activeSchedule?.subjectId, activeSchedule?.id ?: 0L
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
    }

    if (showQrScanner) {
        QrScannerDialog(
            title = "Pindai QR • ${type.label}",
            onCodeDetected = { code ->
                onRecordQr(
                    code, today, type,
                    activeSchedule?.subjectId,
                    activeSchedule?.id ?: 0L
                )
            },
            onDismiss = { showQrScanner = false }
        )
    }
}

@Composable
private fun AttendanceStatusButton(
    label: String,
    code: String,
    selected: Boolean,
    activeBg: Color,
    inactiveBg: Color,
    inactiveFg: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) activeBg else inactiveBg
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = if (selected) "✓ $label" else "$code • $label",
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) Color.White else inactiveFg,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
