package com.example.student_course_management_system

import androidx.room.*

@Dao
interface ManagementDao {
    // --- COURSE OPERATIONS ---
    @Insert
    suspend fun insertCourse(course: Course)

    @Query("SELECT * FROM courses")
    suspend fun getAllCourses(): List<Course>

    // Added: To show how deleting a parent removes all children (Cascade)
    @Delete
    suspend fun deleteCourse(course: Course)

    // --- STUDENT OPERATIONS ---
    @Insert
    suspend fun insertStudent(student: Student)

    // Fetches students for a specific course
    @Query("SELECT * FROM students WHERE courseOwnerId = :cId")
    suspend fun getStudentsForCourse(cId: Int): List<Student>

    // --- THE JOINED REPORT ---
    // This query links the two tables using the Foreign Key (courseOwnerId)
    // The result is mapped automatically to your EnrollmentRecord class
    @Query("""
        SELECT students.studentName, courses.courseName 
        FROM students 
        INNER JOIN courses ON students.courseOwnerId = courses.courseId
    """)
    suspend fun getEnrollmentReport(): List<EnrollmentRecord>
}