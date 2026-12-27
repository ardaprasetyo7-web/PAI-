package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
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
import kotlinx.coroutines.flow.Flow

@Dao
interface PaiAttendDao {

    // ===== INSTITUTIONS =====
    @Query("SELECT * FROM institutions ORDER BY id ASC")
    fun observeInstitutions(): Flow<List<InstitutionEntity>>

    @Query("SELECT * FROM institutions ORDER BY id ASC LIMIT 1")
    suspend fun getPrimaryInstitution(): InstitutionEntity?

    @Query("SELECT * FROM institutions ORDER BY id ASC")
    suspend fun getAllInstitutionsOnce(): List<InstitutionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInstitution(institution: InstitutionEntity): Long

    @Update
    suspend fun updateInstitution(institution: InstitutionEntity)

    // ===== ACADEMIC YEARS =====
    @Query("SELECT * FROM academic_years ORDER BY isActive DESC, id DESC")
    fun observeAcademicYears(): Flow<List<AcademicYearEntity>>

    @Query("SELECT * FROM academic_years WHERE isActive = 1 LIMIT 1")
    suspend fun getActiveAcademicYear(): AcademicYearEntity?

    @Query("SELECT * FROM academic_years ORDER BY id ASC")
    suspend fun getAllAcademicYearsOnce(): List<AcademicYearEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAcademicYear(year: AcademicYearEntity): Long

    @Update
    suspend fun updateAcademicYear(year: AcademicYearEntity)

    @Delete
    suspend fun deleteAcademicYear(year: AcademicYearEntity)

    @Query("UPDATE academic_years SET isActive = 0 WHERE institutionId = :institutionId")
    suspend fun deactivateAllAcademicYears(institutionId: Long)

    @Query("UPDATE academic_years SET isActive = 1 WHERE id = :id")
    suspend fun activateAcademicYear(id: Long)

    // ===== USERS =====
    @Query("SELECT * FROM users ORDER BY role ASC, fullName ASC")
    fun observeUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users ORDER BY id ASC")
    suspend fun getAllUsersOnce(): List<UserEntity>

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Long): UserEntity?

    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserReplace(user: UserEntity): Long

    @Update
    suspend fun updateUser(user: UserEntity)

    @Delete
    suspend fun deleteUser(user: UserEntity)

    // ===== TEACHERS =====
    @Query("SELECT * FROM teachers ORDER BY fullName ASC")
    fun observeTeachers(): Flow<List<TeacherEntity>>

    @Query("SELECT * FROM teachers ORDER BY id ASC")
    suspend fun getAllTeachersOnce(): List<TeacherEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTeacher(teacher: TeacherEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeacherReplace(teacher: TeacherEntity): Long

    @Update
    suspend fun updateTeacher(teacher: TeacherEntity)

    @Delete
    suspend fun deleteTeacher(teacher: TeacherEntity)

    // ===== CLASSES =====
    @Query("SELECT * FROM classes ORDER BY gradeLevel ASC, name ASC")
    fun observeClasses(): Flow<List<ClassEntity>>

    @Query("SELECT * FROM classes ORDER BY id ASC")
    suspend fun getAllClassesOnce(): List<ClassEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClass(classEntity: ClassEntity): Long

    @Update
    suspend fun updateClass(classEntity: ClassEntity)

    @Delete
    suspend fun deleteClass(classEntity: ClassEntity)

    // ===== STUDENTS =====
    @Query("SELECT * FROM students ORDER BY fullName ASC")
    fun observeStudents(): Flow<List<StudentEntity>>

    @Query("SELECT * FROM students WHERE classId = :classId ORDER BY fullName ASC")
    fun observeStudentsByClass(classId: Long): Flow<List<StudentEntity>>

    @Query("SELECT * FROM students ORDER BY id ASC")
    suspend fun getAllStudentsOnce(): List<StudentEntity>

    @Query("SELECT * FROM students WHERE id = :id LIMIT 1")
    suspend fun getStudentById(id: Long): StudentEntity?

    @Query("SELECT * FROM students WHERE qrCode = :qrCode OR nisn = :qrCode LIMIT 1")
    suspend fun getStudentByQrOrNisn(qrCode: String): StudentEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertStudent(student: StudentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudentReplace(student: StudentEntity): Long

    @Update
    suspend fun updateStudent(student: StudentEntity)

    @Delete
    suspend fun deleteStudent(student: StudentEntity)

    // ===== PARENTS =====
    @Query("SELECT * FROM parents ORDER BY fullName ASC")
    fun observeParents(): Flow<List<ParentEntity>>

    @Query("SELECT * FROM parents ORDER BY id ASC")
    suspend fun getAllParentsOnce(): List<ParentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParent(parent: ParentEntity): Long

    @Delete
    suspend fun deleteParent(parent: ParentEntity)

    // ===== SUBJECTS =====
    @Query("SELECT * FROM subjects ORDER BY name ASC")
    fun observeSubjects(): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM subjects ORDER BY id ASC")
    suspend fun getAllSubjectsOnce(): List<SubjectEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSubject(subject: SubjectEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubjectReplace(subject: SubjectEntity): Long

    @Update
    suspend fun updateSubject(subject: SubjectEntity)

    @Delete
    suspend fun deleteSubject(subject: SubjectEntity)

    // ===== SCHEDULES =====
    @Query("SELECT * FROM schedules ORDER BY startTime ASC")
    fun observeSchedules(): Flow<List<ScheduleEntity>>

    @Query("SELECT * FROM schedules ORDER BY id ASC")
    suspend fun getAllSchedulesOnce(): List<ScheduleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchedule(schedule: ScheduleEntity): Long

    @Update
    suspend fun updateSchedule(schedule: ScheduleEntity)

    @Delete
    suspend fun deleteSchedule(schedule: ScheduleEntity)

    // ===== ATTENDANCE =====
    @Query("SELECT * FROM attendance ORDER BY date DESC, createdAt DESC")
    fun observeAttendances(): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance ORDER BY id ASC")
    suspend fun getAllAttendancesOnce(): List<AttendanceEntity>

    @Query(
        """
        SELECT * FROM attendance
        WHERE institutionId = :institutionId
          AND date = :date
          AND classId = :classId
          AND type = :type
          AND scheduleId = :scheduleId
        LIMIT 1
        """
    )
    suspend fun findAttendanceSession(
        institutionId: Long,
        date: String,
        classId: Long,
        type: String,
        scheduleId: Long
    ): AttendanceEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAttendance(attendance: AttendanceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendanceReplace(attendance: AttendanceEntity): Long

    // ===== ATTENDANCE DETAILS =====
    @Query("SELECT * FROM attendance_details ORDER BY updatedAt DESC")
    fun observeAttendanceDetails(): Flow<List<AttendanceDetailEntity>>

    @Query("SELECT * FROM attendance_details ORDER BY id ASC")
    suspend fun getAllAttendanceDetailsOnce(): List<AttendanceDetailEntity>

    @Query(
        """
        SELECT * FROM attendance_details
        WHERE attendanceId = :attendanceId AND studentId = :studentId
        LIMIT 1
        """
    )
    suspend fun findAttendanceDetail(attendanceId: Long, studentId: Long): AttendanceDetailEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAttendanceDetailIgnore(detail: AttendanceDetailEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendanceDetailReplace(detail: AttendanceDetailEntity): Long

    @Update
    suspend fun updateAttendanceDetail(detail: AttendanceDetailEntity)

    @Query("DELETE FROM attendance_details WHERE id = :detailId")
    suspend fun deleteAttendanceDetailById(detailId: Long)

    @Query(
        """
        SELECT
            d.id AS detailId,
            a.id AS attendanceId,
            a.date AS date,
            d.timeRecorded AS timeRecorded,
            a.type AS type,
            d.status AS status,
            d.method AS method,
            s.id AS studentId,
            s.fullName AS studentName,
            s.nisn AS nisn,
            c.id AS classId,
            c.name AS className,
            sub.name AS subjectName,
            d.notes AS notes
        FROM attendance_details d
        INNER JOIN attendance a ON a.id = d.attendanceId
        INNER JOIN students s ON s.id = d.studentId
        INNER JOIN classes c ON c.id = a.classId
        LEFT JOIN subjects sub ON sub.id = a.subjectId
        ORDER BY a.date DESC, d.timeRecorded DESC, s.fullName ASC
        """
    )
    fun observeJoinedAttendanceRecords(): Flow<List<AttendanceRecordJoined>>

    @Query(
        """
        SELECT
            d.id AS detailId,
            a.id AS attendanceId,
            a.date AS date,
            d.timeRecorded AS timeRecorded,
            a.type AS type,
            d.status AS status,
            d.method AS method,
            s.id AS studentId,
            s.fullName AS studentName,
            s.nisn AS nisn,
            c.id AS classId,
            c.name AS className,
            sub.name AS subjectName,
            d.notes AS notes
        FROM attendance_details d
        INNER JOIN attendance a ON a.id = d.attendanceId
        INNER JOIN students s ON s.id = d.studentId
        INNER JOIN classes c ON c.id = a.classId
        LEFT JOIN subjects sub ON sub.id = a.subjectId
        WHERE a.date BETWEEN :startDate AND :endDate
        ORDER BY a.date DESC, c.name ASC, s.fullName ASC
        """
    )
    suspend fun getJoinedAttendanceBetween(
        startDate: String,
        endDate: String
    ): List<AttendanceRecordJoined>

    // ===== LEAVE REQUESTS =====
    @Query("SELECT * FROM leave_requests ORDER BY createdAt DESC")
    fun observeLeaveRequests(): Flow<List<LeaveRequestEntity>>

    @Query("SELECT * FROM leave_requests ORDER BY id ASC")
    suspend fun getAllLeaveRequestsOnce(): List<LeaveRequestEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLeaveRequest(request: LeaveRequestEntity): Long

    @Update
    suspend fun updateLeaveRequest(request: LeaveRequestEntity)

    @Delete
    suspend fun deleteLeaveRequest(request: LeaveRequestEntity)

    // ===== CLEANUP FOR RESTORE =====
    @Query("DELETE FROM leave_requests")
    suspend fun clearLeaveRequests()

    @Query("DELETE FROM attendance_details")
    suspend fun clearAttendanceDetails()

    @Query("DELETE FROM attendance")
    suspend fun clearAttendances()

    @Query("DELETE FROM schedules")
    suspend fun clearSchedules()

    @Query("DELETE FROM subjects")
    suspend fun clearSubjects()

    @Query("DELETE FROM parents")
    suspend fun clearParents()

    @Query("DELETE FROM students")
    suspend fun clearStudents()

    @Query("DELETE FROM classes")
    suspend fun clearClasses()

    @Query("DELETE FROM teachers")
    suspend fun clearTeachers()

    @Query("DELETE FROM academic_years")
    suspend fun clearAcademicYears()

    @Query("DELETE FROM users")
    suspend fun clearUsers()

    @Query("DELETE FROM institutions")
    suspend fun clearInstitutions()
}
