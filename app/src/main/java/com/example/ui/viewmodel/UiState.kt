package com.example.ui.viewmodel

import com.example.data.model.AcademicYearEntity
import com.example.data.model.AttendanceDetailEntity
import com.example.data.model.AttendanceEntity
import com.example.data.model.AttendanceRecordJoined
import com.example.data.model.ClassEntity
import com.example.data.model.InstitutionEntity
import com.example.data.model.LeaveRequestEntity
import com.example.data.model.ParentEntity
import com.example.data.model.ScheduleEntity
import com.example.data.model.StudentEntity
import com.example.data.model.SubjectEntity
import com.example.data.model.TeacherEntity
import com.example.data.model.UserEntity
import com.example.data.model.UserRole

data class DailyAttendanceBar(
    val dateIso: String,
    val label: String,
    val present: Int,
    val permission: Int,
    val sick: Int,
    val absent: Int
) {
    val total: Int get() = present + permission + sick + absent
}

data class DashboardStats(
    val totalStudents: Int = 0,
    val totalTeachers: Int = 0,
    val totalClasses: Int = 0,
    val presentToday: Int = 0,
    val permissionToday: Int = 0,
    val sickToday: Int = 0,
    val absentToday: Int = 0,
    val pendingLeaves: Int = 0,
    val attendancePercentToday: Float = 0f,
    val dailyBars: List<DailyAttendanceBar> = emptyList()
)

data class PaiAttendUiState(
    val isInitializing: Boolean = true,
    val darkModeEnabled: Boolean = false,
    val currentUser: UserEntity? = null,
    val currentRole: UserRole = UserRole.ADMIN_SCHOOL,
    val institution: InstitutionEntity? = null,
    val academicYears: List<AcademicYearEntity> = emptyList(),
    val activeAcademicYear: AcademicYearEntity? = null,
    val users: List<UserEntity> = emptyList(),
    val teachers: List<TeacherEntity> = emptyList(),
    val classes: List<ClassEntity> = emptyList(),
    val students: List<StudentEntity> = emptyList(),
    val parents: List<ParentEntity> = emptyList(),
    val subjects: List<SubjectEntity> = emptyList(),
    val schedules: List<ScheduleEntity> = emptyList(),
    val attendances: List<AttendanceEntity> = emptyList(),
    val attendanceDetails: List<AttendanceDetailEntity> = emptyList(),
    val joinedRecords: List<AttendanceRecordJoined> = emptyList(),
    val leaveRequests: List<LeaveRequestEntity> = emptyList(),
    val dashboardStats: DashboardStats = DashboardStats(),
    val snackbarMessage: String? = null,
    val lastError: String? = null
)
