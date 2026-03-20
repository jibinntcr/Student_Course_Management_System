package com.example.student_course_management_system

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.room.Room
import com.example.student_course_management_system.ui.theme.Student_Course_Management_SystemTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Student_Course_Management_SystemTheme {
                ManagementScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManagementScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // CRITICAL FIX: .fallbackToDestructiveMigration() stops the "fluctuation" crash
    val db = remember {
        Room.databaseBuilder(context, AppDatabase::class.java, "mgmt.db")
            .fallbackToDestructiveMigration()
            .build()
    }
    val dao = db.managementDao()

    // State
    var courseName by remember { mutableStateOf("") }
    var studentName by remember { mutableStateOf("") }
    var selectedCourse by remember { mutableStateOf<Course?>(null) }
    var coursesList by remember { mutableStateOf(listOf<Course>()) }
    var studentsInCourseList by remember { mutableStateOf(listOf<Student>()) }
    var enrollmentReport by remember { mutableStateOf(listOf<EnrollmentRecord>()) }

    LaunchedEffect(Unit) {
        coursesList = dao.getAllCourses()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Student-Course Management", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1565C0), titleContentColor = Color.White)
            )
        }
    ) { innerPadding ->
        LazyColumn(modifier = Modifier.padding(innerPadding).padding(16.dp).fillMaxSize()) {

            // --- SECTION 1: ADD COURSE ---
            item {
                Text("Add New Course", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(value = courseName, onValueChange = { courseName = it }, label = { Text("Course Name") }, modifier = Modifier.fillMaxWidth())
                Button(onClick = {
                    scope.launch {
                        dao.insertCourse(Course(courseName = courseName, courseCode = "CS-101"))
                        courseName = ""; coursesList = dao.getAllCourses()
                    }
                }, modifier = Modifier.padding(vertical = 8.dp).fillMaxWidth()) { Text("Save Course") }
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
            }

            // --- SECTION 2: COURSE LIST & DELETE ---
            item {
                Text("Available Courses (Select one)", fontWeight = FontWeight.Bold)
                coursesList.forEach { course ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable {
                            selectedCourse = course
                            scope.launch { studentsInCourseList = dao.getStudentsForCourse(course.courseId) }
                        }.background(if (selectedCourse == course) Color(0xFFE3F2FD) else Color.Transparent).padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(course.courseName)
                        IconButton(onClick = {
                            scope.launch {
                                dao.deleteCourse(course)
                                coursesList = dao.getAllCourses()
                                if (selectedCourse == course) { selectedCourse = null; studentsInCourseList = emptyList() }
                            }
                        }) { Icon(Icons.Default.Delete, "Delete", tint = Color.Red) }
                    }
                }
            }

            // --- SECTION 3: ADD STUDENT ---
            item {
                selectedCourse?.let { course ->
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F8E9)), modifier = Modifier.padding(vertical = 16.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Enroll Student in ${course.courseName}", fontWeight = FontWeight.Bold)
                            OutlinedTextField(value = studentName, onValueChange = { studentName = it }, label = { Text("Student Name") }, modifier = Modifier.fillMaxWidth())
                            Button(onClick = {
                                scope.launch {
                                    dao.insertStudent(Student(studentName = studentName, courseOwnerId = course.courseId))
                                    studentName = ""; studentsInCourseList = dao.getStudentsForCourse(course.courseId)
                                }
                            }, modifier = Modifier.padding(top = 8.dp).fillMaxWidth()) { Text("Enroll") }
                        }
                    }
                }
            }

            // --- SECTION 4: MASTER REPORT ---
            item {
                Button(onClick = { scope.launch { enrollmentReport = dao.getEnrollmentReport() } }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4527A0))) {
                    Text("Generate Enrollment Report")
                }

                if (enrollmentReport.isNotEmpty()) {
                    Column(modifier = Modifier.padding(top = 16.dp).background(Color(0xFFF5F5F5)).fillMaxWidth()) {
                        Row(Modifier.background(Color.Gray).padding(8.dp).fillMaxWidth()) {
                            Text("Student", Modifier.weight(1f), color = Color.White, fontWeight = FontWeight.Bold)
                            Text("Course", Modifier.weight(1f), color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        enrollmentReport.forEach { record ->
                            Row(Modifier.padding(8.dp).fillMaxWidth()) {
                                Text(record.studentName, Modifier.weight(1f))
                                Text(record.courseName, Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}