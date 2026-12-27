package com.example.data.repository

import com.example.data.local.PaiAttendDao
import com.example.data.model.AcademicYearEntity
import com.example.data.model.AttendanceDetailEntity
import com.example.data.model.AttendanceEntity
import com.example.data.model.AttendanceMethod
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
import com.example.security.PasswordHasher
import com.example.utils.DateTimeUtils

/**
 * Mengisi data awal realistis sekolah Indonesia saat database lokal pertama kali dibuat
 * agar seluruh dashboard, absensi, grafik, dan laporan langsung berfungsi secara offline.
 * Password semua akun demo tetap di-hash dengan PBKDF2WithHmacSHA256 + salt acak.
 */
object DemoDataSeeder {
    const val DEMO_PASSWORD_LABEL = "Pai@2026"

    suspend fun seedIfEmpty(dao: PaiAttendDao) {
        if (dao.countUsers() > 0) return

        val instId = dao.insertInstitution(
            InstitutionEntity(
                name = "SMA Negeri 1 Nusantara",
                npsn = "20109988",
                level = "SMA",
                address = "Jl. Pendidikan No. 45, Kebayoran Baru",
                city = "Jakarta Selatan",
                phone = "021-7201234",
                headmasterName = "Dr. Hendra Wijaya, M.Pd.",
                email = "tatausaha@sman1nusantara.sch.id"
            )
        )

        val yearId = dao.insertAcademicYear(
            AcademicYearEntity(
                institutionId = instId,
                name = "2026/2027",
                semester = "Ganjil",
                isActive = true
            )
        )
        dao.insertAcademicYear(
            AcademicYearEntity(
                institutionId = instId,
                name = "2025/2026",
                semester = "Genap",
                isActive = false
            )
        )

        // Teachers
        val t1 = dao.insertTeacher(
            TeacherEntity(
                institutionId = instId, nip = "197805122005011002",
                fullName = "Budi Santoso, S.Pd.", gender = "L",
                specialization = "Matematika", phone = "081234567801",
                email = "budi@sman1nusantara.sch.id", isHomeroom = true, qrCode = "PAI-TCH-001"
            )
        )
        val t2 = dao.insertTeacher(
            TeacherEntity(
                institutionId = instId, nip = "198311202009022004",
                fullName = "Siti Rahmawati, M.Pd.", gender = "P",
                specialization = "Bahasa Indonesia", phone = "081234567802",
                email = "siti@sman1nusantara.sch.id", isHomeroom = true, qrCode = "PAI-TCH-002"
            )
        )
        val t3 = dao.insertTeacher(
            TeacherEntity(
                institutionId = instId, nip = "198702142014031001",
                fullName = "Agus Pratama, S.Kom.", gender = "L",
                specialization = "Informatika", phone = "081234567803",
                email = "agus@sman1nusantara.sch.id", isHomeroom = false, qrCode = "PAI-TCH-003"
            )
        )
        val t4 = dao.insertTeacher(
            TeacherEntity(
                institutionId = instId, nip = "199004092019032007",
                fullName = "Dewi Lestari, S.Si.", gender = "P",
                specialization = "Biologi", phone = "081234567804",
                email = "dewi@sman1nusantara.sch.id", isHomeroom = true, qrCode = "PAI-TCH-004"
            )
        )

        // Classes
        val c1 = dao.insertClass(
            ClassEntity(
                institutionId = instId, academicYearId = yearId,
                name = "X IPA 1", gradeLevel = "X", major = "IPA",
                homeroomTeacherId = t1, roomName = "Ruang 101"
            )
        )
        val c2 = dao.insertClass(
            ClassEntity(
                institutionId = instId, academicYearId = yearId,
                name = "XI IPA 2", gradeLevel = "XI", major = "IPA",
                homeroomTeacherId = t2, roomName = "Ruang 204"
            )
        )
        val c3 = dao.insertClass(
            ClassEntity(
                institutionId = instId, academicYearId = yearId,
                name = "XII IPS 1", gradeLevel = "XII", major = "IPS",
                homeroomTeacherId = t4, roomName = "Ruang 302"
            )
        )

        // Students
        val studentsSeed = listOf(
            StudentEntity(institutionId = instId, classId = c1, nisn = "0081000101", fullName = "Ahmad Fauzi", gender = "L", phone = "0857000101", address = "Jl. Melati No. 12", qrCode = "PAI-STU-0081000101"),
            StudentEntity(institutionId = instId, classId = c1, nisn = "0081000102", fullName = "Aisyah Putri", gender = "P", phone = "0857000102", address = "Jl. Mawar No. 8", qrCode = "PAI-STU-0081000102"),
            StudentEntity(institutionId = instId, classId = c1, nisn = "0081000103", fullName = "Bagas Saputra", gender = "L", phone = "0857000103", address = "Jl. Kenanga No. 5", qrCode = "PAI-STU-0081000103"),
            StudentEntity(institutionId = instId, classId = c1, nisn = "0081000104", fullName = "Citra Kirana", gender = "P", phone = "0857000104", address = "Jl. Anggrek No. 19", qrCode = "PAI-STU-0081000104"),
            StudentEntity(institutionId = instId, classId = c1, nisn = "0081000105", fullName = "Dimas Arya", gender = "L", phone = "0857000105", address = "Jl. Dahlia No. 3", qrCode = "PAI-STU-0081000105"),
            StudentEntity(institutionId = instId, classId = c2, nisn = "0072000201", fullName = "Eka Nurhaliza", gender = "P", phone = "0857000201", address = "Jl. Flamboyan No. 21", qrCode = "PAI-STU-0072000201"),
            StudentEntity(institutionId = instId, classId = c2, nisn = "0072000202", fullName = "Fajar Nugroho", gender = "L", phone = "0857000202", address = "Jl. Kemuning No. 7", qrCode = "PAI-STU-0072000202"),
            StudentEntity(institutionId = instId, classId = c2, nisn = "0072000203", fullName = "Gita Permata", gender = "P", phone = "0857000203", address = "Jl. Teratai No. 14", qrCode = "PAI-STU-0072000203"),
            StudentEntity(institutionId = instId, classId = c2, nisn = "0072000204", fullName = "Hafiz Maulana", gender = "L", phone = "0857000204", address = "Jl. Kamboja No. 9", qrCode = "PAI-STU-0072000204"),
            StudentEntity(institutionId = instId, classId = c3, nisn = "0063000301", fullName = "Indah Sari", gender = "P", phone = "0857000301", address = "Jl. Cempaka No. 11", qrCode = "PAI-STU-0063000301"),
            StudentEntity(institutionId = instId, classId = c3, nisn = "0063000302", fullName = "Joko Susilo", gender = "L", phone = "0857000302", address = "Jl. Sakura No. 2", qrCode = "PAI-STU-0063000302"),
            StudentEntity(institutionId = instId, classId = c3, nisn = "0063000303", fullName = "Kartika Dewi", gender = "P", phone = "0857000303", address = "Jl. Seroja No. 16", qrCode = "PAI-STU-0063000303")
        )
        val studentIds = studentsSeed.map { dao.insertStudent(it) }

        // Parents
        dao.insertParent(
            ParentEntity(
                institutionId = instId, studentId = studentIds[0],
                fullName = "Bpk. Rahman Fauzi", relation = "Ayah",
                phone = "081398765401", address = "Jl. Melati No. 12"
            )
        )
        dao.insertParent(
            ParentEntity(
                institutionId = instId, studentId = studentIds[1],
                fullName = "Ibu Ratna Sari", relation = "Ibu",
                phone = "081398765402", address = "Jl. Mawar No. 8"
            )
        )

        // Subjects
        val s1 = dao.insertSubject(SubjectEntity(institutionId = instId, code = "MTK", name = "Matematika", description = "Matematika Wajib", teacherId = t1))
        val s2 = dao.insertSubject(SubjectEntity(institutionId = instId, code = "BIN", name = "Bahasa Indonesia", description = "Literasi & Sastra Indonesia", teacherId = t2))
        val s3 = dao.insertSubject(SubjectEntity(institutionId = instId, code = "INF", name = "Informatika", description = "Pemrograman & Teknologi Digital", teacherId = t3))
        val s4 = dao.insertSubject(SubjectEntity(institutionId = instId, code = "BIO", name = "Biologi", description = "Ilmu Kehidupan & Praktikum", teacherId = t4))
        val s5 = dao.insertSubject(SubjectEntity(institutionId = instId, code = "PAI", name = "Pendidikan Agama", description = "Akhlak & Budi Pekerti", teacherId = t2))

        // Schedules
        val todayDay = DateTimeUtils.todayIndonesianDayName()
        val sch1 = dao.insertSchedule(ScheduleEntity(institutionId = instId, classId = c1, subjectId = s1, teacherId = t1, dayOfWeek = todayDay, startTime = "07:00", endTime = "08:30", room = "Ruang 101"))
        dao.insertSchedule(ScheduleEntity(institutionId = instId, classId = c1, subjectId = s3, teacherId = t3, dayOfWeek = todayDay, startTime = "08:30", endTime = "10:00", room = "Lab Komputer"))
        dao.insertSchedule(ScheduleEntity(institutionId = instId, classId = c1, subjectId = s2, teacherId = t2, dayOfWeek = "Selasa", startTime = "07:00", endTime = "08:30", room = "Ruang 101"))
        dao.insertSchedule(ScheduleEntity(institutionId = instId, classId = c2, subjectId = s4, teacherId = t4, dayOfWeek = todayDay, startTime = "07:30", endTime = "09:00", room = "Lab Biologi"))
        dao.insertSchedule(ScheduleEntity(institutionId = instId, classId = c3, subjectId = s5, teacherId = t2, dayOfWeek = "Rabu", startTime = "09:30", endTime = "11:00", room = "Ruang 302"))

        // Demo Users (7 roles, all salted PBKDF2 hashed!)
        val adminUserId = insertHashedUser(dao, instId, "admin", "Admin Sekolah Nusantara", UserRole.ADMIN_SCHOOL, "0811000011")
        insertHashedUser(dao, instId, "superadmin", "Admin Aplikasi PAI", UserRole.ADMIN_APP, "0811000001")
        insertHashedUser(dao, instId, "kepsek", "Dr. Hendra Wijaya, M.Pd.", UserRole.HEADMASTER, "0811000022")
        insertHashedUser(dao, instId, "guru", "Agus Pratama, S.Kom.", UserRole.TEACHER, "081234567803", linkedTeacherId = t3)
        insertHashedUser(dao, instId, "walikelas", "Budi Santoso, S.Pd.", UserRole.HOMEROOM_TEACHER, "081234567801", linkedTeacherId = t1)
        insertHashedUser(dao, instId, "siswa", "Ahmad Fauzi", UserRole.STUDENT, "0857000101", linkedStudentId = studentIds[0])
        insertHashedUser(dao, instId, "orangtua", "Bpk. Rahman Fauzi", UserRole.PARENT, "081398765401", linkedStudentId = studentIds[0])

        // Seed 5 days of realistic attendance history including today
        for (daysAgo in 4 downTo 0) {
            val date = DateTimeUtils.daysAgoIso(daysAgo)
            val arrC1 = dao.insertAttendance(
                AttendanceEntity(
                    institutionId = instId, academicYearId = yearId,
                    classId = c1, subjectId = null, scheduleId = 0L,
                    date = date, type = AttendanceType.ARRIVAL.name,
                    recordedByUserId = adminUserId, notes = "Absensi pagi otomatis"
                )
            )
            val statusesC1 = listOf(
                AttendanceStatus.PRESENT,
                AttendanceStatus.PRESENT,
                if (daysAgo == 0) AttendanceStatus.SICK else AttendanceStatus.PRESENT,
                if (daysAgo == 1) AttendanceStatus.PERMISSION else AttendanceStatus.PRESENT,
                if (daysAgo == 2) AttendanceStatus.ABSENT else AttendanceStatus.PRESENT
            )
            statusesC1.forEachIndexed { idx, st ->
                dao.insertAttendanceDetailReplace(
                    AttendanceDetailEntity(
                        attendanceId = arrC1,
                        studentId = studentIds[idx],
                        status = st.name,
                        method = if (idx % 2 == 0) AttendanceMethod.QR_CODE.name else AttendanceMethod.MANUAL.name,
                        timeRecorded = "06:${45 + idx}:12",
                        notes = if (st == AttendanceStatus.SICK) "Surat dokter terlampir" else ""
                    )
                )
            }

            // Class XI IPA 2 arrival
            val arrC2 = dao.insertAttendance(
                AttendanceEntity(
                    institutionId = instId, academicYearId = yearId,
                    classId = c2, subjectId = null, scheduleId = 0L,
                    date = date, type = AttendanceType.ARRIVAL.name,
                    recordedByUserId = adminUserId
                )
            )
            (5..8).forEachIndexed { i, stuIdx ->
                val st = if (daysAgo == 0 && i == 2) AttendanceStatus.PERMISSION else AttendanceStatus.PRESENT
                dao.insertAttendanceDetailReplace(
                    AttendanceDetailEntity(
                        attendanceId = arrC2,
                        studentId = studentIds[stuIdx],
                        status = st.name,
                        method = AttendanceMethod.QR_CODE.name,
                        timeRecorded = "06:${50 + i}:05"
                    )
                )
            }

            // Class XII IPS 1 arrival
            val arrC3 = dao.insertAttendance(
                AttendanceEntity(
                    institutionId = instId, academicYearId = yearId,
                    classId = c3, subjectId = null, scheduleId = 0L,
                    date = date, type = AttendanceType.ARRIVAL.name,
                    recordedByUserId = adminUserId
                )
            )
            (9..11).forEachIndexed { i, stuIdx ->
                val st = if (daysAgo == 0 && i == 1) AttendanceStatus.ABSENT else AttendanceStatus.PRESENT
                dao.insertAttendanceDetailReplace(
                    AttendanceDetailEntity(
                        attendanceId = arrC3,
                        studentId = studentIds[stuIdx],
                        status = st.name,
                        method = AttendanceMethod.MANUAL.name,
                        timeRecorded = "06:${52 + i}:20"
                    )
                )
            }

            if (daysAgo == 0) {
                val subjSession = dao.insertAttendance(
                    AttendanceEntity(
                        institutionId = instId, academicYearId = yearId,
                        classId = c1, subjectId = s1, scheduleId = sch1,
                        date = date, type = AttendanceType.SUBJECT.name,
                        recordedByUserId = adminUserId, notes = "Pertemuan Matematika"
                    )
                )
                (0..4).forEach { idx ->
                    dao.insertAttendanceDetailReplace(
                        AttendanceDetailEntity(
                            attendanceId = subjSession,
                            studentId = studentIds[idx],
                            status = if (idx == 2) AttendanceStatus.SICK.name else AttendanceStatus.PRESENT.name,
                            method = AttendanceMethod.QR_CODE.name,
                            timeRecorded = "07:05:1${idx}"
                        )
                    )
                }
            }
        }

        // Leave Requests
        dao.insertLeaveRequest(
            LeaveRequestEntity(
                institutionId = instId, studentId = studentIds[2],
                type = LeaveType.SICK.name,
                startDate = DateTimeUtils.todayIso(),
                endDate = DateTimeUtils.todayIso(),
                reason = "Demam tinggi dan sedang beristirahat sesuai anjuran dokter.",
                status = LeaveStatus.APPROVED.name,
                reviewerUserId = adminUserId,
                reviewerNote = "Semoga lekas sembuh.",
                reviewedAt = System.currentTimeMillis()
            )
        )
        dao.insertLeaveRequest(
            LeaveRequestEntity(
                institutionId = instId, studentId = studentIds[7],
                type = LeaveType.PERMISSION.name,
                startDate = DateTimeUtils.todayIso(),
                endDate = DateTimeUtils.todayIso(),
                reason = "Mengikuti acara keluarga di luar kota.",
                status = LeaveStatus.PENDING.name
            )
        )
        dao.insertLeaveRequest(
            LeaveRequestEntity(
                institutionId = instId, studentId = studentIds[0],
                type = LeaveType.PERMISSION.name,
                startDate = DateTimeUtils.daysAgoIso(3),
                endDate = DateTimeUtils.daysAgoIso(3),
                reason = "Menghadiri perlombaan olimpiade sains tingkat kota.",
                status = LeaveStatus.APPROVED.name,
                reviewerUserId = adminUserId,
                reviewerNote = "Izin disetujui, selamat berlomba!",
                reviewedAt = System.currentTimeMillis() - 86_400_000L
            )
        )
    }

    private suspend fun insertHashedUser(
        dao: PaiAttendDao,
        instId: Long,
        username: String,
        fullName: String,
        role: UserRole,
        phone: String,
        linkedStudentId: Long? = null,
        linkedTeacherId: Long? = null
    ): Long {
        val salt = PasswordHasher.generateSalt()
        val hash = PasswordHasher.hashPassword(DEMO_PASSWORD_LABEL, salt)
        return dao.insertUser(
            UserEntity(
                institutionId = instId,
                username = username,
                fullName = fullName,
                passwordHash = hash,
                passwordSalt = salt,
                role = role.name,
                phone = phone,
                email = "$username@sman1nusantara.sch.id",
                linkedStudentId = linkedStudentId,
                linkedTeacherId = linkedTeacherId
            )
        )
    }
}
