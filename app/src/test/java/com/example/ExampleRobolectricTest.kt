package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.PaiAttendDatabase
import com.example.data.model.AttendanceMethod
import com.example.data.model.AttendanceStatus
import com.example.data.model.AttendanceType
import com.example.data.repository.DemoDataSeeder
import com.example.data.repository.PaiAttendRepository
import com.example.data.repository.RecordAttendanceResult
import com.example.security.PasswordHasher
import com.example.utils.DatabaseBackupManager
import com.example.utils.DateTimeUtils
import com.example.utils.ExcelReportGenerator
import com.example.utils.QrCodeGenerator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PaiAttendRobolectricTest {

    private lateinit var context: Context
    private lateinit var db: PaiAttendDatabase
    private lateinit var repo: PaiAttendRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, PaiAttendDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = PaiAttendRepository(db.paiAttendDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun appNameMatchesPaiAttend() {
        assertEquals("PAI Attend", context.getString(R.string.app_name))
    }

    @Test
    fun passwordHasherUsesSaltAndRejectsWrongPassword() {
        val salt1 = PasswordHasher.generateSalt()
        val salt2 = PasswordHasher.generateSalt()
        assertNotEquals(salt1, salt2)

        val hash = PasswordHasher.hashPassword("Rahasia123", salt1)
        assertNotEquals("Rahasia123", hash)
        assertTrue(PasswordHasher.verifyPassword("Rahasia123", salt1, hash))
        assertFalse(PasswordHasher.verifyPassword("Salah999", salt1, hash))
    }

    @Test
    fun seedingAndOfflineAuthenticationWork() = runTest {
        repo.ensureSeeded()

        val admin = repo.authenticate("admin", DemoDataSeeder.DEMO_PASSWORD_LABEL)
        assertNotNull(admin)
        assertEquals("ADMIN_SCHOOL", admin?.role)

        val wrong = repo.authenticate("admin", "wrongpassword")
        assertNull(wrong)

        val students = repo.students.first()
        assertEquals(12, students.size)
    }

    @Test
    fun duplicateAttendanceIsPreventedWhenStrict() = runTest {
        repo.ensureSeeded()
        val inst = repo.institutions.first().first()
        val stu = repo.students.first().first()
        val date = DateTimeUtils.daysAgoIso(10)

        val firstAttempt = repo.recordStudentAttendance(
            institutionId = inst.id,
            classId = stu.classId!!,
            student = stu,
            date = date,
            type = AttendanceType.DEPARTURE,
            status = AttendanceStatus.PRESENT,
            method = AttendanceMethod.QR_CODE,
            recordedByUserId = 1L,
            allowUpdateExisting = false
        )
        assertTrue(firstAttempt is RecordAttendanceResult.Success)

        val secondAttempt = repo.recordStudentAttendance(
            institutionId = inst.id,
            classId = stu.classId!!,
            student = stu,
            date = date,
            type = AttendanceType.DEPARTURE,
            status = AttendanceStatus.PRESENT,
            method = AttendanceMethod.QR_CODE,
            recordedByUserId = 1L,
            allowUpdateExisting = false
        )
        assertTrue(secondAttempt is RecordAttendanceResult.Duplicate)
    }

    @Test
    fun qrCodeBitmapAndExcelReportGenerateSuccessfully() = runTest {
        repo.ensureSeeded()
        val qrBitmap = QrCodeGenerator.generateQrBitmap("PAI-STU-0081000101", 256)
        assertNotNull(qrBitmap)
        assertEquals(256, qrBitmap?.width)

        val inst = repo.institutions.first().first()
        val records = repo.joinedAttendanceRecords.first()
        val xlsx = ExcelReportGenerator.generateAttendanceXlsx(
            context = context,
            institution = inst,
            reportTitle = "Laporan Uji",
            periodLabel = "Hari Ini",
            records = records
        )
        assertTrue(xlsx.exists())
        assertTrue(xlsx.length() > 1000L)
    }

    @Test
    fun backupAndRestorePreserveDatabaseRows() = runTest {
        repo.ensureSeeded()
        val originalCount = repo.students.first().size
        val backupFile = DatabaseBackupManager.exportBackupToFile(context, db.paiAttendDao())
        assertTrue(backupFile.exists())

        val json = backupFile.readText(Charsets.UTF_8)
        val restoreResult = DatabaseBackupManager.restoreFromJsonString(json, db.paiAttendDao())
        assertTrue(restoreResult.isSuccess)
        assertEquals(originalCount, repo.students.first().size)
    }
}
