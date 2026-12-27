package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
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

@Database(
    entities = [
        InstitutionEntity::class,
        AcademicYearEntity::class,
        UserEntity::class,
        TeacherEntity::class,
        ClassEntity::class,
        StudentEntity::class,
        ParentEntity::class,
        SubjectEntity::class,
        ScheduleEntity::class,
        AttendanceEntity::class,
        AttendanceDetailEntity::class,
        LeaveRequestEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PaiAttendDatabase : RoomDatabase() {
    abstract fun paiAttendDao(): PaiAttendDao

    companion object {
        const val DATABASE_NAME = "pai_attend_local.db"

        @Volatile
        private var INSTANCE: PaiAttendDatabase? = null

        fun getInstance(context: Context): PaiAttendDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PaiAttendDatabase::class.java,
                    DATABASE_NAME
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
