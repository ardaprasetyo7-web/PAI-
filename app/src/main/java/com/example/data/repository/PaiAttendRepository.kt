package com.example.data.repository

import com.example.data.local.PaiAttendDao
import com.example.data.model.AcademicYearEntity
import com.example.data.model.AttendanceDetailEntity
import com.example.data.model.AttendanceEntity
import com.example.data.model.AttendanceMethod
import com.example.data.model.AttendanceRecordJoined
import com.example.data.model.AttendanceStatus
import com.example.data.model.AttendanceType
import com.example.data.model.ClassEntity
import com.example.data.model.InstitutionEntity
import com.example.data.model.LeaveRequestEntity
import com.example.data.model.LeaveStatus
import com.example.data.model.ParentEntity
import com.example.data.model.ScheduleEntity
import com.example.data.model.StudentEntity
import com.example.data.model.SubjectEntity
import com.example.data.model.TeacherEntity
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.security.PasswordHasher
import com.example.utils.DateTimeUtils
import kotlinx.coroutines.flow.Flow

sealed interface RecordAttendanceResult {
    data class Success(val message: String, val studentName: String) : RecordAttendanceResult
    data class Duplicate(val message: String, val studentName: String) : RecordAttendanceResult
    data class Error(val message: String) : RecordAttendanceResult
}

class PaiAttendRepository(val dao: PaiAttendDao) {

    val institutions: Flow<List<InstitutionEntity>> = dao.observeInstitutions()
    val academicYears: Flow<List<AcademicYearEntity>> = dao.observeAcademicYears()
    val users: Flow<List<UserEntity>> = dao.observeUsers()
    val teachers: Flow<List<TeacherEntity>> = dao.observeTeachers()
    val classes: Flow<List<ClassEntity>> = dao.observeClasses()
    val students: Flow<List<StudentEntity>> = dao.observeStudents()
    val parents: Flow<List<ParentEntity>> = dao.observeParents()
    val subjects: Flow<List<SubjectEntity>> = dao.observeSubjects()
    val schedules: Flow<List<ScheduleEntity>> = dao.observeSchedules()
    val attendances: Flow<List<AttendanceEntity>> = dao.observeAttendances()
    val attendanceDetails: Flow<List<AttendanceDetailEntity>> = dao.observeAttendanceDetails()
    val joinedAttendanceRecords: Flow<List<AttendanceRecordJoined>> = dao.observeJoinedAttendanceRecords()
    val leaveRequests: Flow<List<LeaveRequestEntity>> = dao.observeLeaveRequests()

    suspend fun ensureSeeded() {
        DemoDataSeeder.seedIfEmpty(dao)
    }

    suspend fun authenticate(username: String, password: String): UserEntity? {
        val clean = username.trim().lowercase()
        val user = dao.getUserByUsername(clean) ?: return null
        if (!user.isActive) return null
        return if (PasswordHasher.verifyPassword(password, user.passwordSalt, user.passwordHash)) {
            user
        } else {
            null
        }
    }

    suspend fun getUserById(id: Long): UserEntity? = dao.getUserById(id)

    suspend fun registerInstitutionWithAdmin(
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
        adminPassword: String
    ): Result<UserEntity> {
        return try {
            val cleanUser = adminUsername.trim().lowercase()
            if (dao.getUserByUsername(cleanUser) != null) {
                return Result.failure(IllegalArgumentException("Username \"$cleanUser\" sudah terdaftar."))
            }
            val instId = dao.insertInstitution(
                InstitutionEntity(
                    name = institutionName.trim(),
                    npsn = npsn.trim(),
                    level = level,
                    address = address.trim(),
                    city = city.trim(),
                    phone = phone.trim(),
                    headmasterName = headmasterName.trim()
                )
            )
            dao.deactivateAllAcademicYears(instId)
            dao.insertAcademicYear(
                AcademicYearEntity(
                    institutionId = instId,
                    name = academicYearName.trim(),
                    semester = semester,
                    isActive = true
                )
            )
            val salt = PasswordHasher.generateSalt()
            val hash = PasswordHasher.hashPassword(adminPassword, salt)
            val user = UserEntity(
                institutionId = instId,
                username = cleanUser,
                fullName = adminFullName.trim(),
                passwordHash = hash,
                passwordSalt = salt,
                role = UserRole.ADMIN_SCHOOL.name,
                phone = phone.trim()
            )
            val userId = dao.insertUser(user)
            Result.success(user.copy(id = userId))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createUser(
        institutionId: Long,
        username: String,
        fullName: String,
        rawPassword: String,
        role: UserRole,
        phone: String,
        linkedStudentId: Long? = null,
        linkedTeacherId: Long? = null
    ): Result<Long> {
        return try {
            val cleanUser = username.trim().lowercase()
            if (dao.getUserByUsername(cleanUser) != null) {
                return Result.failure(IllegalArgumentException("Username sudah digunakan."))
            }
            val salt = PasswordHasher.generateSalt()
            val hash = PasswordHasher.hashPassword(rawPassword, salt)
            val id = dao.insertUser(
                UserEntity(
                    institutionId = institutionId,
                    username = cleanUser,
                    fullName = fullName.trim(),
                    passwordHash = hash,
                    passwordSalt = salt,
                    role = role.name,
                    phone = phone.trim(),
                    linkedStudentId = linkedStudentId,
                    linkedTeacherId = linkedTeacherId
                )
            )
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun changePassword(userId: Long, oldPassword: String, newPassword: String): Result<Unit> {
        val user = dao.getUserById(userId)
            ?: return Result.failure(IllegalStateException("Pengguna tidak ditemukan."))
        if (!PasswordHasher.verifyPassword(oldPassword, user.passwordSalt, user.passwordHash)) {
            return Result.failure(IllegalArgumentException("Kata sandi lama tidak sesuai."))
        }
        val newSalt = PasswordHasher.generateSalt()
        val newHash = PasswordHasher.hashPassword(newPassword, newSalt)
        dao.updateUser(user.copy(passwordSalt = newSalt, passwordHash = newHash))
        return Result.success(Unit)
    }

    suspend fun updateInstitution(institution: InstitutionEntity) = dao.updateInstitution(institution)

    suspend fun deleteUser(user: UserEntity) = dao.deleteUser(user)

    // Academic Years
    suspend fun addAcademicYear(institutionId: Long, name: String, semester: String, setActive: Boolean) {
        if (setActive) dao.deactivateAllAcademicYears(institutionId)
        dao.insertAcademicYear(
            AcademicYearEntity(
                institutionId = institutionId,
                name = name.trim(),
                semester = semester,
                isActive = setActive
            )
        )
    }

    suspend fun setActiveAcademicYear(institutionId: Long, yearId: Long) {
        dao.deactivateAllAcademicYears(institutionId)
        dao.activateAcademicYear(yearId)
    }

    suspend fun deleteAcademicYear(year: AcademicYearEntity) = dao.deleteAcademicYear(year)

    // Students
    suspend fun saveStudent(student: StudentEntity): Result<Long> = try {
        val id = if (student.id == 0L) dao.insertStudent(student) else {
            dao.updateStudent(student)
            student.id
        }
        Result.success(id)
    } catch (e: Exception) {
        Result.failure(IllegalArgumentException("NISN atau Kode QR sudah digunakan siswa lain."))
    }

    suspend fun deleteStudent(student: StudentEntity) = dao.deleteStudent(student)

    suspend fun findStudentByQrOrNisn(code: String): StudentEntity? =
        dao.getStudentByQrOrNisn(code.trim())

    // Teachers
    suspend fun saveTeacher(teacher: TeacherEntity): Result<Long> = try {
        val id = if (teacher.id == 0L) dao.insertTeacher(teacher) else {
            dao.updateTeacher(teacher)
            teacher.id
        }
        Result.success(id)
    } catch (e: Exception) {
        Result.failure(IllegalArgumentException("NIP guru sudah terdaftar."))
    }

    suspend fun deleteTeacher(teacher: TeacherEntity) = dao.deleteTeacher(teacher)

    // Classes
    suspend fun saveClass(classEntity: ClassEntity): Long =
        if (classEntity.id == 0L) dao.insertClass(classEntity) else {
            dao.updateClass(classEntity)
            classEntity.id
        }

    suspend fun deleteClass(classEntity: ClassEntity) = dao.deleteClass(classEntity)

    // Subjects
    suspend fun saveSubject(subject: SubjectEntity): Result<Long> = try {
        val id = if (subject.id == 0L) dao.insertSubject(subject) else {
            dao.updateSubject(subject)
            subject.id
        }
        Result.success(id)
    } catch (e: Exception) {
        Result.failure(IllegalArgumentException("Kode mata pelajaran sudah terdaftar."))
    }

    suspend fun deleteSubject(subject: SubjectEntity) = dao.deleteSubject(subject)

    // Schedules
    suspend fun saveSchedule(schedule: ScheduleEntity): Long =
        if (schedule.id == 0L) dao.insertSchedule(schedule) else {
            dao.updateSchedule(schedule)
            schedule.id
        }

    suspend fun deleteSchedule(schedule: ScheduleEntity) = dao.deleteSchedule(schedule)

    // Parents
    suspend fun addParent(parent: ParentEntity): Long = dao.insertParent(parent)

    suspend fun deleteParent(parent: ParentEntity) = dao.deleteParent(parent)

    // Attendance with strict duplicate prevention
    suspend fun recordStudentAttendance(
        institutionId: Long,
        classId: Long,
        student: StudentEntity,
        date: String,
        type: AttendanceType,
        status: AttendanceStatus,
        method: AttendanceMethod,
        recordedByUserId: Long,
        subjectId: Long? = null,
        scheduleId: Long = 0L,
        notes: String = "",
        allowUpdateExisting: Boolean = false
    ): RecordAttendanceResult {
        val activeYear = dao.getActiveAcademicYear()
        var session = dao.findAttendanceSession(
            institutionId = institutionId,
            date = date,
            classId = classId,
            type = type.name,
            scheduleId = if (type == AttendanceType.SUBJECT) scheduleId else 0L
        )
        if (session == null) {
            val newSessionId = dao.insertAttendance(
                AttendanceEntity(
                    institutionId = institutionId,
                    academicYearId = activeYear?.id,
                    classId = classId,
                    subjectId = if (type == AttendanceType.SUBJECT) subjectId else null,
                    scheduleId = if (type == AttendanceType.SUBJECT) scheduleId else 0L,
                    date = date,
                    type = type.name,
                    recordedByUserId = recordedByUserId
                )
            )
            session = if (newSessionId != -1L) {
                AttendanceEntity(
                    id = newSessionId,
                    institutionId = institutionId,
                    academicYearId = activeYear?.id,
                    classId = classId,
                    subjectId = if (type == AttendanceType.SUBJECT) subjectId else null,
                    scheduleId = if (type == AttendanceType.SUBJECT) scheduleId else 0L,
                    date = date,
                    type = type.name,
                    recordedByUserId = recordedByUserId
                )
            } else {
                dao.findAttendanceSession(
                    institutionId = institutionId,
                    date = date,
                    classId = classId,
                    type = type.name,
                    scheduleId = if (type == AttendanceType.SUBJECT) scheduleId else 0L
                ) ?: return RecordAttendanceResult.Error("Gagal membuat sesi absensi.")
            }
        }

        val existing = dao.findAttendanceDetail(session.id, student.id)
        val timeNow = DateTimeUtils.nowTime()

        if (existing != null) {
            return if (allowUpdateExisting) {
                dao.updateAttendanceDetail(
                    existing.copy(
                        status = status.name,
                        method = method.name,
                        timeRecorded = timeNow,
                        notes = notes.ifBlank { existing.notes },
                        updatedAt = System.currentTimeMillis()
                    )
                )
                RecordAttendanceResult.Success(
                    message = "Status ${student.fullName} diperbarui menjadi ${status.label}.",
                    studentName = student.fullName
                )
            } else {
                RecordAttendanceResult.Duplicate(
                    message = "${student.fullName} sudah melakukan absensi ${type.label} hari ini (${existing.timeRecorded}).",
                    studentName = student.fullName
                )
            }
        }

        val inserted = dao.insertAttendanceDetailIgnore(
            AttendanceDetailEntity(
                attendanceId = session.id,
                studentId = student.id,
                status = status.name,
                method = method.name,
                timeRecorded = timeNow,
                notes = notes
            )
        )
        return if (inserted == -1L) {
            RecordAttendanceResult.Duplicate(
                message = "Duplikasi dicegah: ${student.fullName} sudah tercatat.",
                studentName = student.fullName
            )
        } else {
            RecordAttendanceResult.Success(
                message = "Absensi ${type.label} ${student.fullName} (${status.label}) berhasil dicatat pukul $timeNow.",
                studentName = student.fullName
            )
        }
    }

    suspend fun deleteAttendanceDetail(detailId: Long) = dao.deleteAttendanceDetailById(detailId)

    // Leave Requests
    suspend fun submitLeaveRequest(request: LeaveRequestEntity): Long = dao.insertLeaveRequest(request)

    suspend fun reviewLeaveRequest(
        request: LeaveRequestEntity,
        decision: LeaveStatus,
        reviewerUserId: Long,
        note: String
    ) {
        dao.updateLeaveRequest(
            request.copy(
                status = decision.name,
                reviewerUserId = reviewerUserId,
                reviewerNote = note.trim(),
                reviewedAt = System.currentTimeMillis()
            )
        )
        // Automatically reflect approved leave into attendance record for the start date
        if (decision == LeaveStatus.APPROVED) {
            val student = dao.getStudentById(request.studentId)
            val classId = student?.classId
            if (student != null && classId != null) {
                val mappedStatus = if (request.type == "SICK") {
                    AttendanceStatus.SICK
                } else {
                    AttendanceStatus.PERMISSION
                }
                recordStudentAttendance(
                    institutionId = request.institutionId,
                    classId = classId,
                    student = student,
                    date = request.startDate,
                    type = AttendanceType.ARRIVAL,
                    status = mappedStatus,
                    method = AttendanceMethod.MANUAL,
                    recordedByUserId = reviewerUserId,
                    notes = "Otomatis dari pengajuan: ${request.reason}",
                    allowUpdateExisting = true
                )
            }
        }
    }

    suspend fun deleteLeaveRequest(request: LeaveRequestEntity) = dao.deleteLeaveRequest(request)

    suspend fun getJoinedAttendanceBetween(startDate: String, endDate: String): List<AttendanceRecordJoined> =
        dao.getJoinedAttendanceBetween(startDate, endDate)
}
