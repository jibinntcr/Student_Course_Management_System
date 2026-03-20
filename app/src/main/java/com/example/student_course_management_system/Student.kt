package com.example.student_course_management_system

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "students",
    foreignKeys = [
        ForeignKey(
            entity = Course::class,
            parentColumns = ["courseId"],
            childColumns = ["courseOwnerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    // ADD THIS: It indexes the foreign key for better performance
    indices = [Index(value = ["courseOwnerId"])]
)
data class Student(
    @PrimaryKey(autoGenerate = true) val studentId: Int = 0,
    val studentName: String,
    val courseOwnerId: Int
)

/**
 * NEW DATA CLASS: EnrollmentRecord
 * This is NOT a table. It is a "Data Transfer Object" (DTO).
 * We use this to hold the combined result of Student + Course
 * when we perform a SQL JOIN.
 */
data class EnrollmentRecord(
    val studentName: String,
    val courseName: String
)