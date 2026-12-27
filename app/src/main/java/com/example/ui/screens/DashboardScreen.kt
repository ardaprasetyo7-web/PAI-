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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Class
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MedicalInformation
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WavingHand
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.UserRole
import com.example.ui.components.AttendanceDonutCard
import com.example.ui.components.OfflineModeChip
import com.example.ui.components.StatCard
import com.example.ui.components.WeeklyBarChartCard
import com.example.ui.navigation.AppRoutes
import com.example.ui.theme.BlueAccent
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SkyLight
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

private data class QuickMenuItem(
    val title: String,
    val icon: ImageVector,
    val tint: Color,
    val bg: Color,
    val route: String,
    val badgeCount: Int = 0
)

@Composable
fun DashboardScreen(
    state: PaiAttendUiState,
    onNavigate: (String) -> Unit,
    onShowStudentQr: () -> Unit,
    modifier: Modifier = Modifier
) {
    val stats = state.dashboardStats
    val role = state.currentRole
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_campus_banner)
    } else null

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Branded Header Hero
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
            ) {
                AsyncImage(
                    model = R.drawable.img_campus_banner,
                    contentDescription = stringResource(R.string.cd_campus_banner),
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    NavyPrimary.copy(alpha = 0.88f),
                                    NavyPrimary.copy(alpha = 0.78f),
                                    NavyPrimary.copy(alpha = 0.94f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OfflineModeChip()
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = SkyLight.copy(alpha = 0.22f)
                        ) {
                            Text(
                                text = role.shortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Halo, ${state.currentUser?.fullName ?: "Pengguna"}",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${state.institution?.name ?: "PAI Attend"} • ${state.activeAcademicYear?.let { "${it.name} (${it.semester})" } ?: "Belum ada TA"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.84f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = DateTimeUtils.formatFullDate(DateTimeUtils.todayIso()),
                                style = MaterialTheme.typography.labelSmall,
                                color = SkyLight
                            )
                        }
                        if (role == UserRole.STUDENT) {
                            IconButton(
                                onClick = onShowStudentQr,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.16f))
                            ) {
                                Icon(
                                    Icons.Default.QrCode2,
                                    contentDescription = stringResource(R.string.cd_qr_code),
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        // Key Metrics Grid
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Statistik Kehadiran & Lembaga",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        title = "Total Siswa",
                        value = "${stats.totalStudents}",
                        icon = Icons.Default.Groups,
                        tint = NavyPrimary,
                        containerColor = SkyContainer,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Total Guru",
                        value = "${stats.totalTeachers}",
                        icon = Icons.Default.Badge,
                        tint = BlueAccent,
                        containerColor = StatusSickContainer,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Total Kelas",
                        value = "${stats.totalClasses}",
                        icon = Icons.Default.Class,
                        tint = StatusPendingColor(),
                        containerColor = Color(0xFFE0E7FF),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        title = "Hadir",
                        value = "${stats.presentToday}",
                        subtitle = "${stats.attendancePercentToday.toInt()}%",
                        icon = Icons.Default.CheckCircle,
                        tint = StatusPresent,
                        containerColor = StatusPresentContainer,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Izin",
                        value = "${stats.permissionToday}",
                        icon = Icons.AutoMirrored.Filled.Assignment,
                        tint = StatusPermission,
                        containerColor = StatusPermissionContainer,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Sakit",
                        value = "${stats.sickToday}",
                        icon = Icons.Default.MedicalInformation,
                        tint = StatusSick,
                        containerColor = StatusSickContainer,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Alpa",
                        value = "${stats.absentToday}",
                        icon = Icons.AutoMirrored.Filled.FactCheck,
                        tint = StatusAbsent,
                        containerColor = StatusAbsentContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Donut & Weekly Bar Chart
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AttendanceDonutCard(
                    present = stats.presentToday,
                    permission = stats.permissionToday,
                    sick = stats.sickToday,
                    absent = stats.absentToday,
                    percentage = stats.attendancePercentToday
                )
                WeeklyBarChartCard(bars = stats.dailyBars)
            }
        }

        // Quick Attendance Section (for roles that record attendance)
        if (role.canRecordAttendance()) {
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Absensi Cepat",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    val attendanceItems = listOf(
                        QuickMenuItem("Kedatangan", Icons.Default.WavingHand, StatusPresent, StatusPresentContainer, AppRoutes.ATTENDANCE_ARRIVAL),
                        QuickMenuItem("Mata Pelajaran", Icons.Default.MenuBook, BlueAccent, StatusSickContainer, AppRoutes.ATTENDANCE_SUBJECT),
                        QuickMenuItem("Kepulangan", Icons.AutoMirrored.Filled.Logout, StatusPermission, StatusPermissionContainer, AppRoutes.ATTENDANCE_DEPARTURE)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        attendanceItems.forEach { item ->
                            QuickTileCard(
                                item = item,
                                onClick = { onNavigate(item.route) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quick_${item.route}")
                            )
                        }
                    }
                }
            }
        }

        // Role-specific quick access menu grid
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Menu Utama",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                val menus = buildList {
                    if (role == UserRole.PARENT) {
                        add(QuickMenuItem("Pantau Anak", Icons.Default.FamilyRestroom, NavyPrimary, SkyContainer, AppRoutes.PARENT_MONITORING))
                        add(QuickMenuItem("Izin & Sakit", Icons.AutoMirrored.Filled.Assignment, StatusPermission, StatusPermissionContainer, AppRoutes.LEAVE_REQUESTS))
                        add(QuickMenuItem("Riwayat Absensi", Icons.Default.History, BlueAccent, StatusSickContainer, AppRoutes.ATTENDANCE_HISTORY))
                        add(QuickMenuItem("Profil & Akun", Icons.Default.Person, NavyPrimary, SkyContainer, AppRoutes.PROFILE))
                    } else if (role == UserRole.STUDENT) {
                        add(QuickMenuItem("Riwayat Saya", Icons.Default.History, BlueAccent, StatusSickContainer, AppRoutes.ATTENDANCE_HISTORY))
                        add(QuickMenuItem("Ajukan Izin/Sakit", Icons.AutoMirrored.Filled.Assignment, StatusPermission, StatusPermissionContainer, AppRoutes.LEAVE_REQUESTS))
                        add(QuickMenuItem("Jadwal Pelajaran", Icons.Default.Schedule, NavyPrimary, SkyContainer, AppRoutes.SCHEDULES))
                        add(QuickMenuItem("Profil & QR Saya", Icons.Default.QrCode2, StatusPresent, StatusPresentContainer, AppRoutes.PROFILE))
                    } else {
                        add(QuickMenuItem("Data Siswa", Icons.Default.Groups, NavyPrimary, SkyContainer, AppRoutes.STUDENTS))
                        add(QuickMenuItem("Data Guru", Icons.Default.Badge, BlueAccent, StatusSickContainer, AppRoutes.TEACHERS))
                        add(QuickMenuItem("Data Kelas", Icons.Default.Class, StatusPendingColor(), Color(0xFFE0E7FF), AppRoutes.CLASSES))
                        add(QuickMenuItem("Mata Pelajaran", Icons.Default.MenuBook, StatusPresent, StatusPresentContainer, AppRoutes.SUBJECTS))
                        add(QuickMenuItem("Jadwal", Icons.Default.Schedule, StatusPermission, StatusPermissionContainer, AppRoutes.SCHEDULES))
                        add(QuickMenuItem("Izin & Sakit", Icons.AutoMirrored.Filled.Assignment, StatusSick, StatusSickContainer, AppRoutes.LEAVE_REQUESTS, badgeCount = stats.pendingLeaves))
                        add(QuickMenuItem("Riwayat Absensi", Icons.Default.History, NavyPrimary, SkyContainer, AppRoutes.ATTENDANCE_HISTORY))
                        add(QuickMenuItem("Laporan PDF/XLS", Icons.Default.Assessment, StatusPresent, StatusPresentContainer, AppRoutes.REPORTS))
                        add(QuickMenuItem("Pantau Ortu", Icons.Default.FamilyRestroom, BlueAccent, StatusSickContainer, AppRoutes.PARENT_MONITORING))
                        add(QuickMenuItem("Pengaturan", Icons.Default.Settings, NavyPrimary, SkyContainer, AppRoutes.SETTINGS))
                    }
                }

                menus.chunked(3).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { item ->
                            QuickTileCard(
                                item = item,
                                onClick = { onNavigate(item.route) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("menu_${item.route}")
                            )
                        }
                        repeat(3 - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

private fun StatusPendingColor() = Color(0xFF4F46E5)

@Composable
private fun QuickTileCard(
    item: QuickMenuItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (item.badgeCount > 0) {
                Surface(
                    shape = CircleShape,
                    color = StatusAbsent,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "${item.badgeCount}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp, horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(item.bg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = item.tint,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
