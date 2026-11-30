package com.example.maeh1.ui

import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AssignTeacherViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    private val _students =
        MutableStateFlow<List<Student>>(emptyList())

    val students: StateFlow<List<Student>> = _students

    private val _teachers =
        MutableStateFlow<List<Teacher>>(emptyList())

    val teachers: StateFlow<List<Teacher>> = _teachers

    init {
        loadStudents()
        loadTeachers()
    }

    private fun loadStudents() {

        db.collection("Students")
            .get()
            .addOnSuccessListener { snapshot ->

                val studentList =
                    snapshot.documents.map { document ->

                        Student(
                            id = document.id,

                            fullName =
                                document.getString("fullName")
                                    ?: "",

                            studentNumber =
                                document.getString("studentNumber")
                                    ?: "",

                            grade =
                                document.getString("grade")
                                    ?: "",

                            className =
                                document.getString("className")
                                    ?: "",

                            parentName =
                                document.getString("parentName")
                                    ?: "",

                            parentPhone =
                                document.getString("parentPhone")
                                    ?: "",

                            email =
                                document.getString("email")
                                    ?: "",

                            teacherId =
                                document.getString("teacherId")
                                    ?: ""
                        )
                    }

                _students.value = studentList
            }
    }

    private fun loadTeachers() {

        db.collection("Users")
            .whereEqualTo("role", "teacher")
            .get()
            .addOnSuccessListener { snapshot ->

                val teacherList =
                    snapshot.documents.map { document ->

                        Teacher(
                            id = document.id,

                            fullName =
                                document.getString("fullName")
                                    ?: "",

                            email =
                                document.getString("email")
                                    ?: "",

                            phone =
                                document.getString("phone")
                                    ?: "",

                            subject =
                                document.getString("subject")
                                    ?: "",

                            grade =
                                document.getString("grade")
                                    ?: "",

                            className =
                                document.getString("className")
                                    ?: ""
                        )
                    }

                _teachers.value = teacherList
            }
    }

    fun assignTeacher(
        studentId: String,
        teacherId: String
    ) {

        db.collection("Students")
            .document(studentId)
            .update(
                "teacherId",
                teacherId
            )
            .addOnSuccessListener {

                loadStudents()
            }
    }
}