package com.example.student_course_management_system

import androidx.room.Database
import androidx.room.RoomDatabase

// 1. Versioning: If you see a crash, increment this to 2.
// 2. exportSchema: Set to false to avoid the "Schema export directory is not provided" warning.
@Database(
    entities = [Course::class, Student::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    // This connects the Database to your DAO functions
    abstract fun managementDao(): ManagementDao
}