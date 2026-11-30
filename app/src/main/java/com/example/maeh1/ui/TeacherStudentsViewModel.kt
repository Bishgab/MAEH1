package com.example.maeh1.ui

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class TeacherStudentsViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    private val _students =
        MutableStateFlow<List<Student>>(emptyList())

    val students: StateFlow<List<Student>> = _students

    private val _isLoading =
        MutableStateFlow(true)

    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error =
        MutableStateFlow<String?>(null)

    val error: StateFlow<String?> = _error

    init {
        loadStudents()
    }

    private fun loadStudents() {

        val teacherId =
            FirebaseAuth
                .getInstance()
                .currentUser
                ?.uid

        if (teacherId == null) {

            _error.value =
                "Teacher is not logged in."

            _isLoading.value = false

            return
        }

        db.collection("Students")
            .whereEqualTo(
                "teacherId",
                teacherId
            )
            .get()
            .addOnSuccessListener { snapshot ->

                val studentList =
                    snapshot.documents.map { document ->

                        Student(
                            id = document.id,

                            fullName =
                                document.getString(
                                    "fullName"
                                ) ?: "",

                            studentNumber =
                                document.getString(
                                    "studentNumber"
                                ) ?: "",

                            grade =
                                document.getString(
                                    "grade"
                                ) ?: "",

                            className =
                                document.getString(
                                    "className"
                                ) ?: "",

                            parentName =
                                document.getString(
                                    "parentName"
                                ) ?: "",

                            parentPhone =
                                document.getString(
                                    "parentPhone"
                                ) ?: "",

                            email =
                                document.getString(
                                    "email"
                                ) ?: "",

                            teacherId =
                                document.getString(
                                    "teacherId"
                                ) ?: ""
                        )
                    }

                _students.value = studentList
                _isLoading.value = false
            }
            .addOnFailureListener { exception ->

                _error.value =
                    exception.localizedMessage
                        ?: "Failed to load students."

                _isLoading.value = false
            }
    }

    fun refreshStudents() {

        _isLoading.value = true
        _error.value = null

        loadStudents()
    }
}