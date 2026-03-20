package com.example.student_course_management_system

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "courses",
    // ADD THIS: It ensures that no two courses can have the same courseCode.
    // It also makes searching for courses by their code much faster.
    indices = [Index(value = ["courseCode"], unique = true)]
)
data class Course(
    @PrimaryKey(autoGenerate = true) val courseId: Int = 0,
    val courseName: String,
    val courseCode: String
)