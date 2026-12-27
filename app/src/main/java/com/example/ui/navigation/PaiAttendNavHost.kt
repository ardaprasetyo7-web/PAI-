package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.model.AttendanceType
import com.example.data.model.UserRole
import com.example.ui.components.QrBadgeDialog
import com.example.ui.screens.AttendanceHistoryScreen
import com.example.ui.screens.AttendanceScreen
import com.example.ui.screens.ClassesScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.LeaveRequestsScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.ParentMonitoringScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RegisterInstitutionScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SchedulesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StudentsScreen
import com.example.ui.screens.SubjectsScreen
import com.example.ui.screens.TeachersScreen
import com.example.ui.viewmodel.PaiAttendUiState
import com.example.ui.viewmodel.PaiAttendViewModel

private data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun PaiAttendNavHost(
    state: PaiAttendUiState,
    viewModel: PaiAttendViewModel
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    var showStudentQrDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val bottomItems = remember(state.currentRole) {
        when (state.currentRole) {
            UserRole.PARENT -> listOf(
                BottomNavItem(AppRoutes.DASHBOARD, "Beranda", Icons.Default.Dashboard),
                BottomNavItem(AppRoutes.PARENT_MONITORING, "Anak", Icons.Default.FamilyRestroom),
                BottomNavItem(AppRoutes.ATTENDANCE_HISTORY, "Riwayat", Icons.Default.History),
                BottomNavItem(AppRoutes.PROFILE, "Profil", Icons.Default.Person)
            )
            UserRole.STUDENT -> listOf(
                BottomNavItem(AppRoutes.DASHBOARD, "Beranda", Icons.Default.Dashboard),
                BottomNavItem(AppRoutes.ATTENDANCE_HISTORY, "Riwayat", Icons.Default.History),
                BottomNavItem(AppRoutes.LEAVE_REQUESTS, "Izin", Icons.Default.Assessment),
                BottomNavItem(AppRoutes.PROFILE, "Profil", Icons.Default.Person)
            )
            else -> listOf(
                BottomNavItem(AppRoutes.DASHBOARD, "Beranda", Icons.Default.Dashboard),
                BottomNavItem(AppRoutes.ATTENDANCE_ARRIVAL, "Absensi", Icons.Default.QrCodeScanner),
                BottomNavItem(AppRoutes.REPORTS, "Laporan", Icons.Default.Assessment),
                BottomNavItem(AppRoutes.PROFILE, "Profil", Icons.Default.Person)
            )
        }
    }

    val showBottomBar = currentRoute in setOf(
        AppRoutes.DASHBOARD,
        AppRoutes.PROFILE,
        if (state.currentRole == UserRole.PARENT) AppRoutes.PARENT_MONITORING else "",
        if (state.currentRole == UserRole.STUDENT) AppRoutes.LEAVE_REQUESTS else ""
    )

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = {
                                if (currentRoute != item.route) {
                                    navController.navigate(item.route) {
                                        popUpTo(AppRoutes.DASHBOARD) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(bottom = if (showBottomBar) innerPadding.calculateBottomPadding() else innerPadding.calculateBottomPadding() * 0f)) {
            NavHost(
                navController = navController,
                startDestination = AppRoutes.SPLASH
            ) {
                composable(AppRoutes.SPLASH) {
                    SplashScreen(
                        isInitializing = state.isInitializing,
                        isLoggedIn = state.currentUser != null,
                        onNavigateNext = { loggedIn ->
                            val target = if (loggedIn) AppRoutes.DASHBOARD else AppRoutes.LOGIN
                            navController.navigate(target) {
                                popUpTo(AppRoutes.SPLASH) { inclusive = true }
                            }
                        }
                    )
                }

                composable(AppRoutes.LOGIN) {
                    LoginScreen(
                        institutionName = state.institution?.name,
                        onLogin = { u, p, onErr ->
                            viewModel.login(
                                username = u,
                                password = p,
                                onSuccess = {
                                    navController.navigate(AppRoutes.DASHBOARD) {
                                        popUpTo(AppRoutes.LOGIN) { inclusive = true }
                                    }
                                },
                                onError = onErr
                            )
                        },
                        onNavigateRegister = {
                            navController.navigate(AppRoutes.REGISTER_INSTITUTION)
                        }
                    )
                }

                composable(AppRoutes.REGISTER_INSTITUTION) {
                    RegisterInstitutionScreen(
                        onBack = { navController.popBackStack() },
                        onRegister = { instName, npsn, level, addr, city, phone, head, year, sem, adminName, adminUser, adminPass, onErr ->
                            viewModel.registerInstitution(
                                instName, npsn, level, addr, city, phone, head, year, sem,
                                adminName, adminUser, adminPass,
                                onSuccess = {
                                    navController.navigate(AppRoutes.DASHBOARD) {
                                        popUpTo(AppRoutes.LOGIN) { inclusive = true }
                                    }
                                },
                                onError = onErr
                            )
                        }
                    )
                }

                composable(AppRoutes.DASHBOARD) {
                    DashboardScreen(
                        state = state,
                        onNavigate = { route -> navController.navigate(route) },
                        onShowStudentQr = { showStudentQrDialog = true }
                    )
                }

                composable(AppRoutes.STUDENTS) {
                    StudentsScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onSaveStudent = { id, nisn, name, gender, clsId, phone, addr, pName, pPhone ->
                            viewModel.saveStudent(id, nisn, name, gender, clsId, phone, addr, pName, pPhone)
                        },
                        onDeleteStudent = { viewModel.deleteStudent(it) }
                    )
                }

                composable(AppRoutes.TEACHERS) {
                    TeachersScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onSaveTeacher = { id, nip, name, gender, spec, phone, email, hr ->
                            viewModel.saveTeacher(id, nip, name, gender, spec, phone, email, hr)
                        },
                        onDeleteTeacher = { viewModel.deleteTeacher(it) }
                    )
                }

                composable(AppRoutes.CLASSES) {
                    ClassesScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onSaveClass = { id, name, grade, major, room, hrId ->
                            viewModel.saveClass(id, name, grade, major, room, hrId)
                        },
                        onDeleteClass = { viewModel.deleteClass(it) }
                    )
                }

                composable(AppRoutes.SUBJECTS) {
                    SubjectsScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onSaveSubject = { id, code, name, desc, tId ->
                            viewModel.saveSubject(id, code, name, desc, tId)
                        },
                        onDeleteSubject = { viewModel.deleteSubject(it) }
                    )
                }

                composable(AppRoutes.SCHEDULES) {
                    SchedulesScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onSaveSchedule = { id, clsId, subId, tId, day, start, end, room ->
                            viewModel.saveSchedule(id, clsId, subId, tId, day, start, end, room)
                        },
                        onDeleteSchedule = { viewModel.deleteSchedule(it) }
                    )
                }

                composable(AppRoutes.ATTENDANCE_ARRIVAL) {
                    AttendanceScreen(
                        type = AttendanceType.ARRIVAL,
                        state = state,
                        onBack = { navController.popBackStack() },
                        onRecordManual = { student, date, type, status, subId, schId ->
                            viewModel.recordManualAttendance(student, date, type, status, subId, schId)
                        },
                        onRecordQr = { code, date, type, subId, schId ->
                            viewModel.recordQrAttendance(code, date, type, subId, schId) {}
                        }
                    )
                }

                composable(AppRoutes.ATTENDANCE_SUBJECT) {
                    AttendanceScreen(
                        type = AttendanceType.SUBJECT,
                        state = state,
                        onBack = { navController.popBackStack() },
                        onRecordManual = { student, date, type, status, subId, schId ->
                            viewModel.recordManualAttendance(student, date, type, status, subId, schId)
                        },
                        onRecordQr = { code, date, type, subId, schId ->
                            viewModel.recordQrAttendance(code, date, type, subId, schId) {}
                        }
                    )
                }

                composable(AppRoutes.ATTENDANCE_DEPARTURE) {
                    AttendanceScreen(
                        type = AttendanceType.DEPARTURE,
                        state = state,
                        onBack = { navController.popBackStack() },
                        onRecordManual = { student, date, type, status, subId, schId ->
                            viewModel.recordManualAttendance(student, date, type, status, subId, schId)
                        },
                        onRecordQr = { code, date, type, subId, schId ->
                            viewModel.recordQrAttendance(code, date, type, subId, schId) {}
                        }
                    )
                }

                composable(AppRoutes.LEAVE_REQUESTS) {
                    LeaveRequestsScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onSubmitLeave = { stuId, type, start, end, reason, uri ->
                            viewModel.submitLeaveRequest(stuId, type, start, end, reason, uri)
                        },
                        onReviewLeave = { req, decision, note ->
                            viewModel.reviewLeaveRequest(req, decision, note)
                        },
                        onDeleteLeave = { viewModel.deleteLeaveRequest(it) }
                    )
                }

                composable(AppRoutes.ATTENDANCE_HISTORY) {
                    AttendanceHistoryScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onDeleteDetail = { viewModel.deleteAttendanceDetail(it) }
                    )
                }

                composable(AppRoutes.REPORTS) {
                    ReportsScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onExportPdf = { title, periodLabel, records, onReady ->
                            viewModel.exportPdfReport(title, periodLabel, records, onReady)
                        },
                        onExportExcel = { title, periodLabel, records, onReady ->
                            viewModel.exportExcelReport(title, periodLabel, records, onReady)
                        }
                    )
                }

                composable(AppRoutes.PARENT_MONITORING) {
                    ParentMonitoringScreen(
                        state = state,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(AppRoutes.PROFILE) {
                    ProfileScreen(
                        state = state,
                        onNavigateSettings = { navController.navigate(AppRoutes.SETTINGS) },
                        onChangePassword = { oldP, newP, onDone ->
                            viewModel.changePassword(oldP, newP, onDone)
                        },
                        onLogout = {
                            viewModel.logout {
                                navController.navigate(AppRoutes.LOGIN) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        }
                    )
                }

                composable(AppRoutes.SETTINGS) {
                    SettingsScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onToggleDarkMode = { viewModel.toggleDarkMode(it) },
                        onUpdateInstitution = { viewModel.updateInstitution(it) },
                        onAddAcademicYear = { n, s, active -> viewModel.addAcademicYear(n, s, active) },
                        onActivateAcademicYear = { viewModel.activateAcademicYear(it) },
                        onDeleteAcademicYear = { viewModel.deleteAcademicYear(it) },
                        onCreateUser = { u, n, p, r, ph, stuId ->
                            viewModel.createUserAccount(u, n, p, r, ph, linkedStudentId = stuId)
                        },
                        onDeleteUser = { viewModel.deleteUser(it) },
                        onExportBackup = { onReady -> viewModel.exportBackup(onReady) },
                        onRestoreBackup = { uri -> viewModel.restoreBackup(uri) }
                    )
                }
            }
        }
    }

    if (showStudentQrDialog) {
        val stu = state.currentUser?.linkedStudentId?.let { id ->
            state.students.firstOrNull { it.id == id }
        }
        if (stu != null) {
            QrBadgeDialog(
                title = stu.fullName,
                subtitle = "NISN: ${stu.nisn}",
                qrContent = stu.qrCode,
                onDismiss = { showStudentQrDialog = false }
            )
        } else {
            showStudentQrDialog = false
        }
    }
}
