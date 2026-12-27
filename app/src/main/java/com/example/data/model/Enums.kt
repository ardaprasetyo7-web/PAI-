package com.example.data.model

enum class UserRole(val label: String, val shortLabel: String) {
    ADMIN_APP("Admin Aplikasi", "Admin App"),
    ADMIN_SCHOOL("Admin Sekolah / Lembaga", "Admin Sekolah"),
    HEADMASTER("Kepala Sekolah / Pimpinan", "Kepsek"),
    TEACHER("Guru / Dosen", "Guru"),
    HOMEROOM_TEACHER("Wali Kelas", "Wali Kelas"),
    STUDENT("Siswa / Mahasiswa", "Siswa"),
    PARENT("Orang Tua / Wali", "Orang Tua");

    fun canManageMasterData(): Boolean =
        this == ADMIN_APP || this == ADMIN_SCHOOL

    fun canManageAcademicYears(): Boolean =
        this == ADMIN_APP || this == ADMIN_SCHOOL

    fun canRecordAttendance(): Boolean =
        this == ADMIN_APP || this == ADMIN_SCHOOL || this == HEADMASTER || this == TEACHER || this == HOMEROOM_TEACHER

    fun canApproveLeave(): Boolean =
        this == ADMIN_APP || this == ADMIN_SCHOOL || this == HEADMASTER || this == TEACHER || this == HOMEROOM_TEACHER

    fun canViewReports(): Boolean =
        this == ADMIN_APP || this == ADMIN_SCHOOL || this == HEADMASTER || this == TEACHER || this == HOMEROOM_TEACHER

    fun canManageUsers(): Boolean =
        this == ADMIN_APP || this == ADMIN_SCHOOL

    fun canBackupRestore(): Boolean =
        this == ADMIN_APP || this == ADMIN_SCHOOL
}

enum class EducationLevel(val label: String) {
    PAUD("PAUD"),
    TK("TK"),
    SD("SD"),
    MI("MI"),
    SMP("SMP"),
    MTS("MTs"),
    SMA("SMA"),
    SMK("SMK"),
    MA("MA"),
    PT("Perguruan Tinggi")
}

enum class AttendanceType(val label: String) {
    ARRIVAL("Kedatangan"),
    SUBJECT("Mata Pelajaran"),
    DEPARTURE("Kepulangan")
}

enum class AttendanceStatus(val label: String, val code: String) {
    PRESENT("Hadir", "H"),
    PERMISSION("Izin", "I"),
    SICK("Sakit", "S"),
    ABSENT("Alpa", "A")
}

enum class AttendanceMethod(val label: String) {
    MANUAL("Manual"),
    QR_CODE("QR Code")
}

enum class LeaveType(val label: String) {
    PERMISSION("Izin"),
    SICK("Sakit")
}

enum class LeaveStatus(val label: String) {
    PENDING("Menunggu"),
    APPROVED("Disetujui"),
    REJECTED("Ditolak")
}

object DayNames {
    val ALL = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu")
}
