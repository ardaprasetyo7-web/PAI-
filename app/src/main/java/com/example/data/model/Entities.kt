package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "institutions")
data class InstitutionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val npsn: String,
    val level: String,
    val address: String,
    val city: String,
    val phone: String,
    val headmasterName: String,
    val email: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "academic_years",
    foreignKeys = [
        ForeignKey(
            entity = InstitutionEntity::class,
            parentColumns = ["id"],
            childColumns = ["institutionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("institutionId")]
)
data class AcademicYearEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val institutionId: Long,
    val name: String, // e.g., "2026/2027"
    val semester: String, // "Ganjil" or "Genap"
    val isActive: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "users",
    indices = [Index(value = ["username"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val institutionId: Long,
    val username: String,
    val fullName: String,
    val passwordHash: String,
    val passwordSalt: String,
    val role: String, // UserRole.name
    val phone: String = "",
    val email: String = "",
    val isActive: Boolean = true,
    val linkedStudentId: Long? = null,
    val linkedTeacherId: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "teachers",
    foreignKeys = [
        ForeignKey(
            entity = InstitutionEntity::class,
            parentColumns = ["id"],
            childColumns = ["institutionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("institutionId"), Index(value = ["nip"], unique = true)]
)
data class TeacherEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val institutionId: Long,
    val nip: String,
    val fullName: String,
    val gender: String, // "L" / "P"
    val specialization: String,
    val phone: String,
    val email: String = "",
    val isHomeroom: Boolean = false,
    val qrCode: String = ""
)

@Entity(
    tableName = "classes",
    foreignKeys = [
        ForeignKey(
            entity = InstitutionEntity::class,
            parentColumns = ["id"],
            childColumns = ["institutionId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = AcademicYearEntity::class,
            parentColumns = ["id"],
            childColumns = ["academicYearId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("institutionId"), Index("academicYearId")]
)
data class ClassEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val institutionId: Long,
    val academicYearId: Long? = null,
    val name: String, // e.g., "X IPA 1"
    val gradeLevel: String, // e.g., "X"
    val major: String = "",
    val homeroomTeacherId: Long? = null,
    val roomName: String = ""
)

@Entity(
    tableName = "students",
    foreignKeys = [
        ForeignKey(
            entity = InstitutionEntity::class,
            parentColumns = ["id"],
            childColumns = ["institutionId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ClassEntity::class,
            parentColumns = ["id"],
            childColumns = ["classId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index("institutionId"),
        Index("classId"),
        Index(value = ["nisn"], unique = true),
        Index(value = ["qrCode"], unique = true)
    ]
)
data class StudentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val institutionId: Long,
    val classId: Long? = null,
    val nisn: String,
    val fullName: String,
    val gender: String, // "L" / "P"
    val phone: String = "",
    val address: String = "",
    val qrCode: String, // e.g. "PAI-STU-001029"
    val isActive: Boolean = true
)

@Entity(
    tableName = "parents",
    foreignKeys = [
        ForeignKey(
            entity = StudentEntity::class,
            parentColumns = ["id"],
            childColumns = ["studentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("studentId"), Index("institutionId")]
)
data class ParentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val institutionId: Long,
    val studentId: Long,
    val fullName: String,
    val relation: String, // "Ayah", "Ibu", "Wali"
    val phone: String,
    val address: String = ""
)

@Entity(
    tableName = "subjects",
    foreignKeys = [
        ForeignKey(
            entity = InstitutionEntity::class,
            parentColumns = ["id"],
            childColumns = ["institutionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("institutionId"), Index(value = ["code"], unique = true)]
)
data class SubjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val institutionId: Long,
    val code: String,
    val name: String,
    val description: String = "",
    val teacherId: Long? = null
)

@Entity(
    tableName = "schedules",
    foreignKeys = [
        ForeignKey(
            entity = ClassEntity::class,
            parentColumns = ["id"],
            childColumns = ["classId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("classId"), Index("subjectId"), Index("teacherId"), Index("institutionId")]
)
data class ScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val institutionId: Long,
    val classId: Long,
    val subjectId: Long,
    val teacherId: Long? = null,
    val dayOfWeek: String, // "Senin" .. "Sabtu"
    val startTime: String, // "07:00"
    val endTime: String, // "08:30"
    val room: String = ""
)

/**
 * Header sesi absensi per tanggal, kelas, tipe (Kedatangan / Mapel / Kepulangan), dan opsional jadwal.
 */
@Entity(
    tableName = "attendance",
    indices = [
        Index(value = ["institutionId", "date", "classId", "type", "scheduleId"], unique = true),
        Index("date"),
        Index("classId")
    ]
)
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val institutionId: Long,
    val academicYearId: Long? = null,
    val classId: Long,
    val subjectId: Long? = null,
    val scheduleId: Long = 0L, // 0 = non-subject (Arrival / Departure)
    val date: String, // yyyy-MM-dd
    val type: String, // AttendanceType.name
    val recordedByUserId: Long,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Detail absensi per siswa. Unique index (attendanceId, studentId) mencegah absensi ganda!
 */
@Entity(
    tableName = "attendance_details",
    foreignKeys = [
        ForeignKey(
            entity = AttendanceEntity::class,
            parentColumns = ["id"],
            childColumns = ["attendanceId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = StudentEntity::class,
            parentColumns = ["id"],
            childColumns = ["studentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["attendanceId", "studentId"], unique = true),
        Index("studentId")
    ]
)
data class AttendanceDetailEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val attendanceId: Long,
    val studentId: Long,
    val status: String, // AttendanceStatus.name
    val method: String = AttendanceMethod.MANUAL.name, // MANUAL / QR_CODE
    val timeRecorded: String, // HH:mm:ss
    val notes: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "leave_requests",
    foreignKeys = [
        ForeignKey(
            entity = StudentEntity::class,
            parentColumns = ["id"],
            childColumns = ["studentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("studentId"), Index("institutionId"), Index("status")]
)
data class LeaveRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val institutionId: Long,
    val studentId: Long,
    val type: String, // LeaveType.name
    val startDate: String, // yyyy-MM-dd
    val endDate: String, // yyyy-MM-dd
    val reason: String,
    val attachmentPath: String? = null, // saved app-private copy path
    val status: String = LeaveStatus.PENDING.name,
    val reviewerUserId: Long? = null,
    val reviewerNote: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val reviewedAt: Long? = null
)

/**
 * Flat joined row untuk menampilkan riwayat dan membuat laporan PDF/Excel.
 */
data class AttendanceRecordJoined(
    val detailId: Long,
    val attendanceId: Long,
    val date: String,
    val timeRecorded: String,
    val type: String,
    val status: String,
    val method: String,
    val studentId: Long,
    val studentName: String,
    val nisn: String,
    val classId: Long,
    val className: String,
    val subjectName: String?,
    val notes: String
)
