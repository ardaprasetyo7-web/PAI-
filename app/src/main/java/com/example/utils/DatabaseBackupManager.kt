package com.example.utils

import android.content.Context
import android.net.Uri
import com.example.data.local.PaiAttendDao
import com.example.data.model.AcademicYearEntity
import com.example.data.model.AttendanceDetailEntity
import com.example.data.model.AttendanceEntity
import com.example.data.model.ClassEntity
import com.example.data.model.InstitutionEntity
import com.example.data.model.LeaveRequestEntity
import com.example.data.model.ParentEntity
import com.example.data.model.ScheduleEntity
import com.example.data.model.StudentEntity
import com.example.data.model.SubjectEntity
import com.example.data.model.TeacherEntity
import com.example.data.model.UserEntity
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Backup & Restore seluruh 12 tabel database lokal PAI Attend dalam format JSON terstruktur.
 * Tidak memerlukan internet atau server cloud.
 */
object DatabaseBackupManager {

    suspend fun exportBackupToFile(context: Context, dao: PaiAttendDao): File {
        val root = JSONObject().apply {
            put("app", "PAI Attend")
            put("schemaVersion", 1)
            put("exportedAt", System.currentTimeMillis())

            put("institutions", JSONArray().apply {
                dao.getAllInstitutionsOnce().forEach { i ->
                    put(JSONObject().apply {
                        put("id", i.id); put("name", i.name); put("npsn", i.npsn)
                        put("level", i.level); put("address", i.address); put("city", i.city)
                        put("phone", i.phone); put("headmasterName", i.headmasterName)
                        put("email", i.email); put("createdAt", i.createdAt)
                    })
                }
            })
            put("academic_years", JSONArray().apply {
                dao.getAllAcademicYearsOnce().forEach { y ->
                    put(JSONObject().apply {
                        put("id", y.id); put("institutionId", y.institutionId)
                        put("name", y.name); put("semester", y.semester)
                        put("isActive", y.isActive); put("createdAt", y.createdAt)
                    })
                }
            })
            put("users", JSONArray().apply {
                dao.getAllUsersOnce().forEach { u ->
                    put(JSONObject().apply {
                        put("id", u.id); put("institutionId", u.institutionId)
                        put("username", u.username); put("fullName", u.fullName)
                        put("passwordHash", u.passwordHash); put("passwordSalt", u.passwordSalt)
                        put("role", u.role); put("phone", u.phone); put("email", u.email)
                        put("isActive", u.isActive)
                        put("linkedStudentId", u.linkedStudentId ?: JSONObject.NULL)
                        put("linkedTeacherId", u.linkedTeacherId ?: JSONObject.NULL)
                        put("createdAt", u.createdAt)
                    })
                }
            })
            put("teachers", JSONArray().apply {
                dao.getAllTeachersOnce().forEach { t ->
                    put(JSONObject().apply {
                        put("id", t.id); put("institutionId", t.institutionId)
                        put("nip", t.nip); put("fullName", t.fullName); put("gender", t.gender)
                        put("specialization", t.specialization); put("phone", t.phone)
                        put("email", t.email); put("isHomeroom", t.isHomeroom); put("qrCode", t.qrCode)
                    })
                }
            })
            put("classes", JSONArray().apply {
                dao.getAllClassesOnce().forEach { c ->
                    put(JSONObject().apply {
                        put("id", c.id); put("institutionId", c.institutionId)
                        put("academicYearId", c.academicYearId ?: JSONObject.NULL)
                        put("name", c.name); put("gradeLevel", c.gradeLevel); put("major", c.major)
                        put("homeroomTeacherId", c.homeroomTeacherId ?: JSONObject.NULL)
                        put("roomName", c.roomName)
                    })
                }
            })
            put("students", JSONArray().apply {
                dao.getAllStudentsOnce().forEach { s ->
                    put(JSONObject().apply {
                        put("id", s.id); put("institutionId", s.institutionId)
                        put("classId", s.classId ?: JSONObject.NULL)
                        put("nisn", s.nisn); put("fullName", s.fullName); put("gender", s.gender)
                        put("phone", s.phone); put("address", s.address); put("qrCode", s.qrCode)
                        put("isActive", s.isActive)
                    })
                }
            })
            put("parents", JSONArray().apply {
                dao.getAllParentsOnce().forEach { p ->
                    put(JSONObject().apply {
                        put("id", p.id); put("institutionId", p.institutionId)
                        put("studentId", p.studentId); put("fullName", p.fullName)
                        put("relation", p.relation); put("phone", p.phone); put("address", p.address)
                    })
                }
            })
            put("subjects", JSONArray().apply {
                dao.getAllSubjectsOnce().forEach { s ->
                    put(JSONObject().apply {
                        put("id", s.id); put("institutionId", s.institutionId)
                        put("code", s.code); put("name", s.name); put("description", s.description)
                        put("teacherId", s.teacherId ?: JSONObject.NULL)
                    })
                }
            })
            put("schedules", JSONArray().apply {
                dao.getAllSchedulesOnce().forEach { sc ->
                    put(JSONObject().apply {
                        put("id", sc.id); put("institutionId", sc.institutionId)
                        put("classId", sc.classId); put("subjectId", sc.subjectId)
                        put("teacherId", sc.teacherId ?: JSONObject.NULL)
                        put("dayOfWeek", sc.dayOfWeek); put("startTime", sc.startTime)
                        put("endTime", sc.endTime); put("room", sc.room)
                    })
                }
            })
            put("attendance", JSONArray().apply {
                dao.getAllAttendancesOnce().forEach { a ->
                    put(JSONObject().apply {
                        put("id", a.id); put("institutionId", a.institutionId)
                        put("academicYearId", a.academicYearId ?: JSONObject.NULL)
                        put("classId", a.classId)
                        put("subjectId", a.subjectId ?: JSONObject.NULL)
                        put("scheduleId", a.scheduleId); put("date", a.date); put("type", a.type)
                        put("recordedByUserId", a.recordedByUserId); put("notes", a.notes)
                        put("createdAt", a.createdAt)
                    })
                }
            })
            put("attendance_details", JSONArray().apply {
                dao.getAllAttendanceDetailsOnce().forEach { d ->
                    put(JSONObject().apply {
                        put("id", d.id); put("attendanceId", d.attendanceId)
                        put("studentId", d.studentId); put("status", d.status)
                        put("method", d.method); put("timeRecorded", d.timeRecorded)
                        put("notes", d.notes); put("updatedAt", d.updatedAt)
                    })
                }
            })
            put("leave_requests", JSONArray().apply {
                dao.getAllLeaveRequestsOnce().forEach { lr ->
                    put(JSONObject().apply {
                        put("id", lr.id); put("institutionId", lr.institutionId)
                        put("studentId", lr.studentId); put("type", lr.type)
                        put("startDate", lr.startDate); put("endDate", lr.endDate)
                        put("reason", lr.reason)
                        put("attachmentPath", lr.attachmentPath ?: JSONObject.NULL)
                        put("status", lr.status)
                        put("reviewerUserId", lr.reviewerUserId ?: JSONObject.NULL)
                        put("reviewerNote", lr.reviewerNote)
                        put("createdAt", lr.createdAt)
                        put("reviewedAt", lr.reviewedAt ?: JSONObject.NULL)
                    })
                }
            })
        }

        val file = File(FileShareHelper.getBackupsDir(context), "PAI_Attend_Backup_${DateTimeUtils.timestampFileSuffix()}.json")
        file.writeText(root.toString(2), Charsets.UTF_8)
        return file
    }

    suspend fun restoreBackupFromUri(context: Context, uri: Uri, dao: PaiAttendDao): Result<Int> {
        return try {
            val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                ?: return Result.failure(IllegalArgumentException("Tidak dapat membaca file backup."))
            restoreFromJsonString(content, dao)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun restoreFromJsonString(jsonContent: String, dao: PaiAttendDao): Result<Int> {
        return try {
            val root = JSONObject(jsonContent)
            if (root.optString("app") != "PAI Attend") {
                return Result.failure(IllegalArgumentException("File bukan format backup PAI Attend yang valid."))
            }

            // Clear in reverse FK order
            dao.clearLeaveRequests()
            dao.clearAttendanceDetails()
            dao.clearAttendances()
            dao.clearSchedules()
            dao.clearSubjects()
            dao.clearParents()
            dao.clearStudents()
            dao.clearClasses()
            dao.clearTeachers()
            dao.clearAcademicYears()
            dao.clearUsers()
            dao.clearInstitutions()

            var restoredRows = 0

            root.optJSONArray("institutions")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    dao.insertInstitution(
                        InstitutionEntity(
                            id = o.getLong("id"), name = o.getString("name"),
                            npsn = o.optString("npsn"), level = o.optString("level", "SMA"),
                            address = o.optString("address"), city = o.optString("city"),
                            phone = o.optString("phone"), headmasterName = o.optString("headmasterName"),
                            email = o.optString("email"), createdAt = o.optLong("createdAt")
                        )
                    )
                    restoredRows++
                }
            }
            root.optJSONArray("academic_years")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    dao.insertAcademicYear(
                        AcademicYearEntity(
                            id = o.getLong("id"), institutionId = o.getLong("institutionId"),
                            name = o.getString("name"), semester = o.getString("semester"),
                            isActive = o.optBoolean("isActive"), createdAt = o.optLong("createdAt")
                        )
                    )
                    restoredRows++
                }
            }
            root.optJSONArray("users")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    dao.insertUserReplace(
                        UserEntity(
                            id = o.getLong("id"), institutionId = o.getLong("institutionId"),
                            username = o.getString("username"), fullName = o.getString("fullName"),
                            passwordHash = o.getString("passwordHash"), passwordSalt = o.getString("passwordSalt"),
                            role = o.getString("role"), phone = o.optString("phone"),
                            email = o.optString("email"), isActive = o.optBoolean("isActive", true),
                            linkedStudentId = if (o.isNull("linkedStudentId")) null else o.optLong("linkedStudentId"),
                            linkedTeacherId = if (o.isNull("linkedTeacherId")) null else o.optLong("linkedTeacherId"),
                            createdAt = o.optLong("createdAt")
                        )
                    )
                    restoredRows++
                }
            }
            root.optJSONArray("teachers")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    dao.insertTeacherReplace(
                        TeacherEntity(
                            id = o.getLong("id"), institutionId = o.getLong("institutionId"),
                            nip = o.getString("nip"), fullName = o.getString("fullName"),
                            gender = o.optString("gender", "L"), specialization = o.optString("specialization"),
                            phone = o.optString("phone"), email = o.optString("email"),
                            isHomeroom = o.optBoolean("isHomeroom"), qrCode = o.optString("qrCode")
                        )
                    )
                    restoredRows++
                }
            }
            root.optJSONArray("classes")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    dao.insertClass(
                        ClassEntity(
                            id = o.getLong("id"), institutionId = o.getLong("institutionId"),
                            academicYearId = if (o.isNull("academicYearId")) null else o.optLong("academicYearId"),
                            name = o.getString("name"), gradeLevel = o.optString("gradeLevel"),
                            major = o.optString("major"),
                            homeroomTeacherId = if (o.isNull("homeroomTeacherId")) null else o.optLong("homeroomTeacherId"),
                            roomName = o.optString("roomName")
                        )
                    )
                    restoredRows++
                }
            }
            root.optJSONArray("students")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    dao.insertStudentReplace(
                        StudentEntity(
                            id = o.getLong("id"), institutionId = o.getLong("institutionId"),
                            classId = if (o.isNull("classId")) null else o.optLong("classId"),
                            nisn = o.getString("nisn"), fullName = o.getString("fullName"),
                            gender = o.optString("gender", "L"), phone = o.optString("phone"),
                            address = o.optString("address"), qrCode = o.getString("qrCode"),
                            isActive = o.optBoolean("isActive", true)
                        )
                    )
                    restoredRows++
                }
            }
            root.optJSONArray("parents")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    dao.insertParent(
                        ParentEntity(
                            id = o.getLong("id"), institutionId = o.getLong("institutionId"),
                            studentId = o.getLong("studentId"), fullName = o.getString("fullName"),
                            relation = o.optString("relation"), phone = o.optString("phone"),
                            address = o.optString("address")
                        )
                    )
                    restoredRows++
                }
            }
            root.optJSONArray("subjects")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    dao.insertSubjectReplace(
                        SubjectEntity(
                            id = o.getLong("id"), institutionId = o.getLong("institutionId"),
                            code = o.getString("code"), name = o.getString("name"),
                            description = o.optString("description"),
                            teacherId = if (o.isNull("teacherId")) null else o.optLong("teacherId")
                        )
                    )
                    restoredRows++
                }
            }
            root.optJSONArray("schedules")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    dao.insertSchedule(
                        ScheduleEntity(
                            id = o.getLong("id"), institutionId = o.getLong("institutionId"),
                            classId = o.getLong("classId"), subjectId = o.getLong("subjectId"),
                            teacherId = if (o.isNull("teacherId")) null else o.optLong("teacherId"),
                            dayOfWeek = o.getString("dayOfWeek"), startTime = o.getString("startTime"),
                            endTime = o.getString("endTime"), room = o.optString("room")
                        )
                    )
                    restoredRows++
                }
            }
            root.optJSONArray("attendance")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    dao.insertAttendanceReplace(
                        AttendanceEntity(
                            id = o.getLong("id"), institutionId = o.getLong("institutionId"),
                            academicYearId = if (o.isNull("academicYearId")) null else o.optLong("academicYearId"),
                            classId = o.getLong("classId"),
                            subjectId = if (o.isNull("subjectId")) null else o.optLong("subjectId"),
                            scheduleId = o.optLong("scheduleId"), date = o.getString("date"),
                            type = o.getString("type"), recordedByUserId = o.getLong("recordedByUserId"),
                            notes = o.optString("notes"), createdAt = o.optLong("createdAt")
                        )
                    )
                    restoredRows++
                }
            }
            root.optJSONArray("attendance_details")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    dao.insertAttendanceDetailReplace(
                        AttendanceDetailEntity(
                            id = o.getLong("id"), attendanceId = o.getLong("attendanceId"),
                            studentId = o.getLong("studentId"), status = o.getString("status"),
                            method = o.optString("method", "MANUAL"),
                            timeRecorded = o.getString("timeRecorded"),
                            notes = o.optString("notes"), updatedAt = o.optLong("updatedAt")
                        )
                    )
                    restoredRows++
                }
            }
            root.optJSONArray("leave_requests")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    dao.insertLeaveRequest(
                        LeaveRequestEntity(
                            id = o.getLong("id"), institutionId = o.getLong("institutionId"),
                            studentId = o.getLong("studentId"), type = o.getString("type"),
                            startDate = o.getString("startDate"), endDate = o.getString("endDate"),
                            reason = o.getString("reason"),
                            attachmentPath = if (o.isNull("attachmentPath")) null else o.optString("attachmentPath"),
                            status = o.getString("status"),
                            reviewerUserId = if (o.isNull("reviewerUserId")) null else o.optLong("reviewerUserId"),
                            reviewerNote = o.optString("reviewerNote"),
                            createdAt = o.optLong("createdAt"),
                            reviewedAt = if (o.isNull("reviewedAt")) null else o.optLong("reviewedAt")
                        )
                    )
                    restoredRows++
                }
            }
            Result.success(restoredRows)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
