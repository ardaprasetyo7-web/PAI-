package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.PaiAttendApp
import com.example.data.model.AcademicYearEntity
import com.example.data.model.AttendanceMethod
import com.example.data.model.AttendanceRecordJoined
import com.example.data.model.AttendanceStatus
import com.example.data.model.AttendanceType
import com.example.data.model.ClassEntity
import com.example.data.model.InstitutionEntity
import com.example.data.model.LeaveRequestEntity
import com.example.data.model.LeaveStatus
import com.example.data.model.LeaveType
import com.example.data.model.ParentEntity
import com.example.data.model.ScheduleEntity
import com.example.data.model.StudentEntity
import com.example.data.model.SubjectEntity
import com.example.data.model.TeacherEntity
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.data.repository.RecordAttendanceResult
import com.example.utils.DatabaseBackupManager
import com.example.utils.DateTimeUtils
import com.example.utils.ExcelReportGenerator
import com.example.utils.FileShareHelper
import com.example.utils.PdfReportGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class PaiAttendViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as PaiAttendApp
    private val repo = app.repository
    private val sessionManager = app.sessionManager

    private val _uiState = MutableStateFlow(PaiAttendUiState())
    val uiState: StateFlow<PaiAttendUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
            val savedUserId = sessionManager.activeUserIdFlow.first()
            val restoredUser = savedUserId?.let { repo.getUserById(it) }
            val darkMode = sessionManager.darkModeFlow.first()

            _uiState.update {
                it.copy(
                    currentUser = restoredUser,
                    currentRole = restoredUser?.toUserRole() ?: UserRole.ADMIN_SCHOOL,
                    darkModeEnabled = darkMode,
                    isInitializing = false
                )
            }
            observeAllData()
        }
    }

    private fun observeAllData() {
        viewModelScope.launch {
            combine(
                repo.institutions,
                repo.academicYears,
                repo.users,
                repo.teachers,
                repo.classes
            ) { institutions, years, users, teachers, classes ->
                MasterDataBundle(institutions, years, users, teachers, classes)
            }.combine(
                combine(
                    repo.students,
                    repo.parents,
                    repo.subjects,
                    repo.schedules,
                    repo.leaveRequests
                ) { students, parents, subjects, schedules, leaves ->
                    SecondaryDataBundle(students, parents, subjects, schedules, leaves)
                }
            ) { master, secondary ->
                Pair(master, secondary)
            }.combine(repo.joinedAttendanceRecords) { (master, secondary), joined ->
                Triple(master, secondary, joined)
            }.collect { (master, secondary, joined) ->
                val inst = master.institutions.firstOrNull()
                val activeYear = master.years.firstOrNull { it.isActive } ?: master.years.firstOrNull()
                val refreshedUser = _uiState.value.currentUser?.let { curr ->
                    master.users.firstOrNull { it.id == curr.id }
                }
                val stats = computeDashboardStats(
                    students = secondary.students,
                    teachers = master.teachers,
                    classes = master.classes,
                    joined = joined,
                    leaves = secondary.leaves
                )
                _uiState.update { state ->
                    state.copy(
                        institution = inst,
                        academicYears = master.years,
                        activeAcademicYear = activeYear,
                        users = master.users,
                        teachers = master.teachers,
                        classes = master.classes,
                        students = secondary.students,
                        parents = secondary.parents,
                        subjects = secondary.subjects,
                        schedules = secondary.schedules,
                        leaveRequests = secondary.leaves,
                        joinedRecords = joined,
                        currentUser = refreshedUser ?: state.currentUser,
                        currentRole = (refreshedUser ?: state.currentUser)?.toUserRole() ?: state.currentRole,
                        dashboardStats = stats
                    )
                }
            }
        }
    }

    private fun computeDashboardStats(
        students: List<StudentEntity>,
        teachers: List<TeacherEntity>,
        classes: List<ClassEntity>,
        joined: List<AttendanceRecordJoined>,
        leaves: List<LeaveRequestEntity>
    ): DashboardStats {
        val today = DateTimeUtils.todayIso()
        // Count today's arrival attendance per student to avoid double counting subject sessions
        val todayArrival = joined.filter {
            it.date == today && it.type == AttendanceType.ARRIVAL.name
        }.distinctBy { it.studentId }

        val present = todayArrival.count { it.status == AttendanceStatus.PRESENT.name }
        val permission = todayArrival.count { it.status == AttendanceStatus.PERMISSION.name }
        val sick = todayArrival.count { it.status == AttendanceStatus.SICK.name }
        val absent = todayArrival.count { it.status == AttendanceStatus.ABSENT.name }
        val denom = if (todayArrival.isNotEmpty()) todayArrival.size else students.size
        val pct = if (denom > 0) (present * 100f / denom) else 0f

        val bars = (4 downTo 0).map { daysAgo ->
            val dateIso = DateTimeUtils.daysAgoIso(daysAgo)
            val rows = joined.filter {
                it.date == dateIso && it.type == AttendanceType.ARRIVAL.name
            }.distinctBy { it.studentId }
            val shortLabel = DateTimeUtils.formatDisplayDate(dateIso).take(6)
            DailyAttendanceBar(
                dateIso = dateIso,
                label = if (daysAgo == 0) "Hari Ini" else shortLabel,
                present = rows.count { it.status == AttendanceStatus.PRESENT.name },
                permission = rows.count { it.status == AttendanceStatus.PERMISSION.name },
                sick = rows.count { it.status == AttendanceStatus.SICK.name },
                absent = rows.count { it.status == AttendanceStatus.ABSENT.name }
            )
        }

        return DashboardStats(
            totalStudents = students.size,
            totalTeachers = teachers.size,
            totalClasses = classes.size,
            presentToday = present,
            permissionToday = permission,
            sickToday = sick,
            absentToday = absent,
            pendingLeaves = leaves.count { it.status == LeaveStatus.PENDING.name },
            attendancePercentToday = pct,
            dailyBars = bars
        )
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null, lastError = null) }
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(snackbarMessage = msg) }
    }

    fun toggleDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            sessionManager.setDarkMode(enabled)
            _uiState.update { it.copy(darkModeEnabled = enabled) }
        }
    }

    // ===== AUTH =====
    fun login(username: String, password: String, onSuccess: (UserRole) -> Unit, onError: (String) -> Unit) {
        if (username.isBlank() || password.isBlank()) {
            onError("Username dan kata sandi wajib diisi.")
            return
        }
        viewModelScope.launch {
            val user = repo.authenticate(username, password)
            if (user != null) {
                sessionManager.saveSession(user.id)
                val role = user.toUserRole()
                _uiState.update {
                    it.copy(
                        currentUser = user,
                        currentRole = role,
                        snackbarMessage = "Selamat datang, ${user.fullName}"
                    )
                }
                onSuccess(role)
            } else {
                onError("Username atau kata sandi tidak sesuai.")
            }
        }
    }

    fun registerInstitution(
        institutionName: String,
        npsn: String,
        level: String,
        address: String,
        city: String,
        phone: String,
        headmasterName: String,
        academicYearName: String,
        semester: String,
        adminFullName: String,
        adminUsername: String,
        adminPassword: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (institutionName.isBlank() || adminFullName.isBlank() || adminUsername.isBlank() || adminPassword.length < 6) {
            onError("Lengkapi seluruh data wajib (kata sandi minimal 6 karakter).")
            return
        }
        viewModelScope.launch {
            val result = repo.registerInstitutionWithAdmin(
                institutionName, npsn, level, address, city, phone, headmasterName,
                academicYearName, semester, adminFullName, adminUsername, adminPassword
            )
            result.onSuccess { user ->
                sessionManager.saveSession(user.id)
                _uiState.update {
                    it.copy(
                        currentUser = user,
                        currentRole = UserRole.ADMIN_SCHOOL,
                        snackbarMessage = "Lembaga berhasil didaftarkan secara lokal!"
                    )
                }
                onSuccess()
            }.onFailure { err ->
                onError(err.message ?: "Gagal mendaftarkan lembaga.")
            }
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            sessionManager.clearSession()
            _uiState.update { it.copy(currentUser = null, snackbarMessage = "Anda telah keluar.") }
            onDone()
        }
    }

    fun changePassword(oldPass: String, newPass: String, onDone: (Boolean, String) -> Unit) {
        val uid = _uiState.value.currentUser?.id ?: return
        if (newPass.length < 6) {
            onDone(false, "Kata sandi baru minimal 6 karakter.")
            return
        }
        viewModelScope.launch {
            val res = repo.changePassword(uid, oldPass, newPass)
            res.onSuccess { onDone(true, "Kata sandi berhasil diperbarui.") }
                .onFailure { onDone(false, it.message ?: "Gagal memperbarui kata sandi.") }
        }
    }

    fun createUserAccount(
        username: String,
        fullName: String,
        password: String,
        role: UserRole,
        phone: String,
        linkedStudentId: Long? = null,
        linkedTeacherId: Long? = null
    ) {
        val instId = _uiState.value.institution?.id ?: return
        if (username.isBlank() || fullName.isBlank() || password.length < 6) {
            showMessage("Username, nama lengkap, dan kata sandi (min. 6 karakter) wajib diisi.")
            return
        }
        viewModelScope.launch {
            val res = repo.createUser(instId, username, fullName, password, role, phone, linkedStudentId, linkedTeacherId)
            res.onSuccess { showMessage("Akun $fullName berhasil dibuat.") }
                .onFailure { showMessage(it.message ?: "Gagal membuat akun.") }
        }
    }

    fun deleteUser(user: UserEntity) {
        if (user.id == _uiState.value.currentUser?.id) {
            showMessage("Tidak dapat menghapus akun yang sedang aktif digunakan.")
            return
        }
        viewModelScope.launch {
            repo.deleteUser(user)
            showMessage("Akun ${user.username} dihapus.")
        }
    }

    fun updateInstitution(institution: InstitutionEntity) {
        viewModelScope.launch {
            repo.updateInstitution(institution)
            showMessage("Profil lembaga berhasil diperbarui.")
        }
    }

    // ===== ACADEMIC YEARS =====
    fun addAcademicYear(name: String, semester: String, setActive: Boolean) {
        val instId = _uiState.value.institution?.id ?: return
        if (name.isBlank()) return
        viewModelScope.launch {
            repo.addAcademicYear(instId, name, semester, setActive)
            showMessage("Tahun ajaran $name ($semester) ditambahkan.")
        }
    }

    fun activateAcademicYear(yearId: Long) {
        val instId = _uiState.value.institution?.id ?: return
        viewModelScope.launch {
            repo.setActiveAcademicYear(instId, yearId)
            showMessage("Tahun ajaran aktif diperbarui.")
        }
    }

    fun deleteAcademicYear(year: AcademicYearEntity) {
        viewModelScope.launch {
            repo.deleteAcademicYear(year)
            showMessage("Tahun ajaran ${year.name} dihapus.")
        }
    }

    // ===== MASTER DATA CRUD =====
    fun saveStudent(
        id: Long = 0L,
        nisn: String,
        fullName: String,
        gender: String,
        classId: Long?,
        phone: String,
        address: String,
        parentName: String = "",
        parentPhone: String = ""
    ) {
        val instId = _uiState.value.institution?.id ?: return
        if (nisn.isBlank() || fullName.isBlank()) {
            showMessage("NISN/NIM dan nama lengkap siswa wajib diisi.")
            return
        }
        val cleanNisn = nisn.trim()
        val qrCode = "PAI-STU-$cleanNisn"
        viewModelScope.launch {
            val res = repo.saveStudent(
                StudentEntity(
                    id = id,
                    institutionId = instId,
                    classId = classId,
                    nisn = cleanNisn,
                    fullName = fullName.trim(),
                    gender = gender,
                    phone = phone.trim(),
                    address = address.trim(),
                    qrCode = qrCode
                )
            )
            res.onSuccess { studentId ->
                if (id == 0L && parentName.isNotBlank()) {
                    repo.addParent(
                        ParentEntity(
                            institutionId = instId,
                            studentId = studentId,
                            fullName = parentName.trim(),
                            relation = "Orang Tua / Wali",
                            phone = parentPhone.trim()
                        )
                    )
                }
                showMessage(if (id == 0L) "Siswa $fullName berhasil ditambahkan." else "Data $fullName diperbarui.")
            }.onFailure {
                showMessage(it.message ?: "Gagal menyimpan data siswa.")
            }
        }
    }

    fun deleteStudent(student: StudentEntity) {
        viewModelScope.launch {
            repo.deleteStudent(student)
            showMessage("Data siswa ${student.fullName} dihapus.")
        }
    }

    fun saveTeacher(
        id: Long = 0L,
        nip: String,
        fullName: String,
        gender: String,
        specialization: String,
        phone: String,
        email: String,
        isHomeroom: Boolean
    ) {
        val instId = _uiState.value.institution?.id ?: return
        if (nip.isBlank() || fullName.isBlank()) {
            showMessage("NIP/NIDN dan nama lengkap guru wajib diisi.")
            return
        }
        viewModelScope.launch {
            val res = repo.saveTeacher(
                TeacherEntity(
                    id = id,
                    institutionId = instId,
                    nip = nip.trim(),
                    fullName = fullName.trim(),
                    gender = gender,
                    specialization = specialization.trim(),
                    phone = phone.trim(),
                    email = email.trim(),
                    isHomeroom = isHomeroom,
                    qrCode = "PAI-TCH-${nip.trim().takeLast(6)}"
                )
            )
            res.onSuccess {
                showMessage(if (id == 0L) "Guru $fullName berhasil ditambahkan." else "Data guru diperbarui.")
            }.onFailure {
                showMessage(it.message ?: "Gagal menyimpan data guru.")
            }
        }
    }

    fun deleteTeacher(teacher: TeacherEntity) {
        viewModelScope.launch {
            repo.deleteTeacher(teacher)
            showMessage("Data guru ${teacher.fullName} dihapus.")
        }
    }

    fun saveClass(
        id: Long = 0L,
        name: String,
        gradeLevel: String,
        major: String,
        roomName: String,
        homeroomTeacherId: Long?
    ) {
        val instId = _uiState.value.institution?.id ?: return
        if (name.isBlank()) {
            showMessage("Nama kelas wajib diisi.")
            return
        }
        viewModelScope.launch {
            repo.saveClass(
                ClassEntity(
                    id = id,
                    institutionId = instId,
                    academicYearId = _uiState.value.activeAcademicYear?.id,
                    name = name.trim(),
                    gradeLevel = gradeLevel.trim(),
                    major = major.trim(),
                    homeroomTeacherId = homeroomTeacherId,
                    roomName = roomName.trim()
                )
            )
            showMessage(if (id == 0L) "Kelas $name ditambahkan." else "Data kelas diperbarui.")
        }
    }

    fun deleteClass(classEntity: ClassEntity) {
        viewModelScope.launch {
            repo.deleteClass(classEntity)
            showMessage("Kelas ${classEntity.name} dihapus.")
        }
    }

    fun saveSubject(
        id: Long = 0L,
        code: String,
        name: String,
        description: String,
        teacherId: Long?
    ) {
        val instId = _uiState.value.institution?.id ?: return
        if (code.isBlank() || name.isBlank()) {
            showMessage("Kode dan nama mata pelajaran wajib diisi.")
            return
        }
        viewModelScope.launch {
            val res = repo.saveSubject(
                SubjectEntity(
                    id = id,
                    institutionId = instId,
                    code = code.trim().uppercase(),
                    name = name.trim(),
                    description = description.trim(),
                    teacherId = teacherId
                )
            )
            res.onSuccess {
                showMessage(if (id == 0L) "Mata pelajaran $name ditambahkan." else "Mata pelajaran diperbarui.")
            }.onFailure {
                showMessage(it.message ?: "Gagal menyimpan mata pelajaran.")
            }
        }
    }

    fun deleteSubject(subject: SubjectEntity) {
        viewModelScope.launch {
            repo.deleteSubject(subject)
            showMessage("Mata pelajaran ${subject.name} dihapus.")
        }
    }

    fun saveSchedule(
        id: Long = 0L,
        classId: Long,
        subjectId: Long,
        teacherId: Long?,
        dayOfWeek: String,
        startTime: String,
        endTime: String,
        room: String
    ) {
        val instId = _uiState.value.institution?.id ?: return
        viewModelScope.launch {
            repo.saveSchedule(
                ScheduleEntity(
                    id = id,
                    institutionId = instId,
                    classId = classId,
                    subjectId = subjectId,
                    teacherId = teacherId,
                    dayOfWeek = dayOfWeek,
                    startTime = startTime.trim(),
                    endTime = endTime.trim(),
                    room = room.trim()
                )
            )
            showMessage(if (id == 0L) "Jadwal pelajaran ditambahkan." else "Jadwal pelajaran diperbarui.")
        }
    }

    fun deleteSchedule(schedule: ScheduleEntity) {
        viewModelScope.launch {
            repo.deleteSchedule(schedule)
            showMessage("Jadwal pelajaran dihapus.")
        }
    }

    // ===== ATTENDANCE =====
    fun recordManualAttendance(
        student: StudentEntity,
        date: String,
        type: AttendanceType,
        status: AttendanceStatus,
        subjectId: Long? = null,
        scheduleId: Long = 0L,
        notes: String = "",
        allowUpdateExisting: Boolean = true,
        onResult: ((RecordAttendanceResult) -> Unit)? = null
    ) {
        val instId = _uiState.value.institution?.id ?: return
        val userId = _uiState.value.currentUser?.id ?: 0L
        val classId = student.classId ?: run {
            showMessage("${student.fullName} belum memiliki kelas.")
            return
        }
        viewModelScope.launch {
            val result = repo.recordStudentAttendance(
                institutionId = instId,
                classId = classId,
                student = student,
                date = date,
                type = type,
                status = status,
                method = AttendanceMethod.MANUAL,
                recordedByUserId = userId,
                subjectId = subjectId,
                scheduleId = scheduleId,
                notes = notes,
                allowUpdateExisting = allowUpdateExisting
            )
            when (result) {
                is RecordAttendanceResult.Success -> showMessage(result.message)
                is RecordAttendanceResult.Duplicate -> showMessage(result.message)
                is RecordAttendanceResult.Error -> showMessage(result.message)
            }
            onResult?.invoke(result)
        }
    }

    fun recordQrAttendance(
        qrOrNisn: String,
        date: String,
        type: AttendanceType,
        subjectId: Long? = null,
        scheduleId: Long = 0L,
        onResult: (RecordAttendanceResult) -> Unit
    ) {
        val instId = _uiState.value.institution?.id ?: return
        val userId = _uiState.value.currentUser?.id ?: 0L
        viewModelScope.launch {
            val student = repo.findStudentByQrOrNisn(qrOrNisn)
            if (student == null) {
                val err = RecordAttendanceResult.Error("Kode QR / NISN \"$qrOrNisn\" tidak ditemukan di data siswa.")
                showMessage(err.message)
                onResult(err)
                return@launch
            }
            val classId = student.classId
            if (classId == null) {
                val err = RecordAttendanceResult.Error("${student.fullName} belum terdaftar di kelas mana pun.")
                showMessage(err.message)
                onResult(err)
                return@launch
            }
            val result = repo.recordStudentAttendance(
                institutionId = instId,
                classId = classId,
                student = student,
                date = date,
                type = type,
                status = AttendanceStatus.PRESENT,
                method = AttendanceMethod.QR_CODE,
                recordedByUserId = userId,
                subjectId = subjectId,
                scheduleId = scheduleId,
                notes = "Pindai QR otomatis",
                allowUpdateExisting = false // Strict duplicate prevention for QR scan!
            )
            showMessage(
                when (result) {
                    is RecordAttendanceResult.Success -> result.message
                    is RecordAttendanceResult.Duplicate -> result.message
                    is RecordAttendanceResult.Error -> result.message
                }
            )
            onResult(result)
        }
    }

    fun deleteAttendanceDetail(detailId: Long) {
        viewModelScope.launch {
            repo.deleteAttendanceDetail(detailId)
            showMessage("Catatan absensi dihapus.")
        }
    }

    // ===== LEAVE REQUESTS =====
    fun submitLeaveRequest(
        studentId: Long,
        type: LeaveType,
        startDate: String,
        endDate: String,
        reason: String,
        attachmentUri: Uri?
    ) {
        val instId = _uiState.value.institution?.id ?: return
        if (reason.isBlank()) {
            showMessage("Alasan izin/sakit wajib diisi.")
            return
        }
        viewModelScope.launch {
            val savedPath = attachmentUri?.let { uri ->
                withContext(Dispatchers.IO) {
                    copyUriToPrivateAttachments(uri)
                }
            }
            repo.submitLeaveRequest(
                LeaveRequestEntity(
                    institutionId = instId,
                    studentId = studentId,
                    type = type.name,
                    startDate = startDate,
                    endDate = endDate,
                    reason = reason.trim(),
                    attachmentPath = savedPath,
                    status = LeaveStatus.PENDING.name
                )
            )
            showMessage("Pengajuan ${type.label} berhasil dikirim.")
        }
    }

    private fun copyUriToPrivateAttachments(uri: Uri): String? {
        return try {
            val dir = FileShareHelper.getAttachmentsDir(app)
            val file = File(dir, "bukti_${System.currentTimeMillis()}.jpg")
            app.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(file).use { output -> input.copyTo(output) }
            }
            file.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    fun reviewLeaveRequest(request: LeaveRequestEntity, decision: LeaveStatus, note: String) {
        val uid = _uiState.value.currentUser?.id ?: 0L
        viewModelScope.launch {
            repo.reviewLeaveRequest(request, decision, uid, note)
            val msg = if (decision == LeaveStatus.APPROVED) {
                "Pengajuan disetujui & otomatis tercatat di absensi."
            } else {
                "Pengajuan ditolak."
            }
            showMessage(msg)
        }
    }

    fun deleteLeaveRequest(request: LeaveRequestEntity) {
        viewModelScope.launch {
            repo.deleteLeaveRequest(request)
            showMessage("Pengajuan dihapus.")
        }
    }

    // ===== REPORTS (PDF & EXCEL) =====
    fun exportPdfReport(
        title: String,
        periodLabel: String,
        records: List<AttendanceRecordJoined>,
        onReady: (File) -> Unit
    ) {
        viewModelScope.launch {
            val file = withContext(Dispatchers.IO) {
                PdfReportGenerator.generateAttendancePdf(
                    context = app,
                    institution = _uiState.value.institution,
                    reportTitle = title,
                    periodLabel = periodLabel,
                    records = records
                )
            }
            showMessage("Laporan PDF berhasil dibuat: ${file.name}")
            onReady(file)
        }
    }

    fun exportExcelReport(
        title: String,
        periodLabel: String,
        records: List<AttendanceRecordJoined>,
        onReady: (File) -> Unit
    ) {
        viewModelScope.launch {
            val file = withContext(Dispatchers.IO) {
                ExcelReportGenerator.generateAttendanceXlsx(
                    context = app,
                    institution = _uiState.value.institution,
                    reportTitle = title,
                    periodLabel = periodLabel,
                    records = records
                )
            }
            showMessage("Laporan Excel berhasil dibuat: ${file.name}")
            onReady(file)
        }
    }

    // ===== BACKUP & RESTORE =====
    fun exportBackup(onReady: (File) -> Unit) {
        viewModelScope.launch {
            val file = withContext(Dispatchers.IO) {
                DatabaseBackupManager.exportBackupToFile(app, app.database.paiAttendDao())
            }
            showMessage("Backup lokal berhasil dibuat: ${file.name}")
            onReady(file)
        }
    }

    fun restoreBackup(uri: Uri) {
        viewModelScope.launch {
            val res = withContext(Dispatchers.IO) {
                DatabaseBackupManager.restoreBackupFromUri(app, uri, app.database.paiAttendDao())
            }
            res.onSuccess { count ->
                showMessage("Restore berhasil! $count baris data dipulihkan.")
            }.onFailure { err ->
                showMessage("Gagal memulihkan data: ${err.message}")
            }
        }
    }

    private data class MasterDataBundle(
        val institutions: List<InstitutionEntity>,
        val years: List<AcademicYearEntity>,
        val users: List<UserEntity>,
        val teachers: List<TeacherEntity>,
        val classes: List<ClassEntity>
    )

    private data class SecondaryDataBundle(
        val students: List<StudentEntity>,
        val parents: List<ParentEntity>,
        val subjects: List<SubjectEntity>,
        val schedules: List<ScheduleEntity>,
        val leaves: List<LeaveRequestEntity>
    )
}

fun UserEntity.toUserRole(): UserRole =
    try { UserRole.valueOf(this.role) } catch (_: Exception) { UserRole.STUDENT }
