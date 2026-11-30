package com.example.maeh1.ui

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ParentAssignmentsViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    private val _student =
        MutableStateFlow<Student?>(null)

    val student: StateFlow<Student?> = _student

    private val _assignments =
        MutableStateFlow<List<Assignment>>(emptyList())

    val assignments: StateFlow<List<Assignment>> =
        _assignments

    private val _isLoading =
        MutableStateFlow(false)

    val isLoading: StateFlow<Boolean> =
        _isLoading

    private val _error =
        MutableStateFlow<String?>(null)

    val error: StateFlow<String?> =
        _error

    init {
        loadChild()
    }

    private fun loadChild() {

        val parentId =
            FirebaseAuth.getInstance()
                .currentUser
                ?.uid

        if (parentId == null) {

            _error.value =
                "Parent is not logged in."

            return
        }

        _isLoading.value = true

        db.collection("Students")
            .whereEqualTo("parentId", parentId)
            .get()
            .addOnSuccessListener { snapshot ->

                if (snapshot.isEmpty) {

                    _error.value =
                        "No child is linked to this parent account."

                    _isLoading.value = false

                    return@addOnSuccessListener
                }

                val document =
                    snapshot.documents.first()

                val child = Student(
                    id = document.id,
                    fullName =
                        document.getString("fullName") ?: "",
                    studentNumber =
                        document.getString("studentNumber") ?: "",
                    grade =
                        document.getString("grade") ?: "",
                    className =
                        document.getString("className") ?: "",
                    parentName =
                        document.getString("parentName") ?: "",
                    parentPhone =
                        document.getString("parentPhone") ?: "",
                    email =
                        document.getString("email") ?: "",
                    teacherId =
                        document.getString("teacherId") ?: "",
                    parentId =
                        document.getString("parentId") ?: ""
                )

                _student.value = child

                loadAssignments(
                    grade = child.grade,
                    className = child.className
                )
            }
            .addOnFailureListener {

                _error.value =
                    it.localizedMessage
                        ?: "Failed to find child."

                _isLoading.value = false
            }
    }

    private fun loadAssignments(
        grade: String,
        className: String
    ) {

        db.collection("Assignments")
            .whereEqualTo("grade", grade)
            .whereEqualTo("className", className)
            .get()
            .addOnSuccessListener { snapshot ->

                val assignmentList =
                    snapshot.documents.map { document ->

                        Assignment(
                            id = document.id,
                            title =
                                document.getString("title")
                                    ?: "",
                            description =
                                document.getString("description")
                                    ?: "",
                            subject =
                                document.getString("subject")
                                    ?: "",
                            grade =
                                document.getString("grade")
                                    ?: "",
                            className =
                                document.getString("className")
                                    ?: "",
                            dueDate =
                                document.getString("dueDate")
                                    ?: ""
                        )
                    }

                _assignments.value =
                    assignmentList

                _isLoading.value = false
            }
            .addOnFailureListener {

                _error.value =
                    it.localizedMessage
                        ?: "Failed to load assignments."

                _isLoading.value = false
            }
    }
}

