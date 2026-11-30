package com.example.maeh1.ui

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ParentAttendanceViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    private val _student =
        MutableStateFlow<Student?>(null)

    val student: StateFlow<Student?> = _student

    private val _attendance =
        MutableStateFlow<List<AttendanceRecord>>(emptyList())

    val attendance: StateFlow<List<AttendanceRecord>> =
        _attendance

    private val _isLoading =
        MutableStateFlow(false)

    val isLoading: StateFlow<Boolean> =
        _isLoading

    private val _error =
        MutableStateFlow<String?>(null)

    val error: StateFlow<String?> =
        _error

    init {
        loadChildAndAttendance()
    }

    private fun loadChildAndAttendance() {

        val parentId =
            FirebaseAuth
                .getInstance()
                .currentUser
                ?.uid

        if (parentId == null) {

            _error.value =
                "Parent is not logged in."

            return
        }

        _isLoading.value = true

        db.collection("Students")
            .whereEqualTo(
                "parentId",
                parentId
            )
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
                            ?: "",
                    parentId =
                        document.getString("parentId")
                            ?: ""
                )

                _student.value = child

                loadAttendance(child.id)
            }
            .addOnFailureListener {

                _error.value =
                    it.localizedMessage
                        ?: "Failed to find child."

                _isLoading.value = false
            }
    }

    private fun loadAttendance(
        studentId: String
    ) {

        db.collection("Attendance")
            .whereEqualTo(
                "studentId",
                studentId
            )
            .get()
            .addOnSuccessListener { snapshot ->

                val records =
                    snapshot.documents.mapNotNull { document ->

                        val id =
                            document.id

                        val date =
                            document.getString(
                                "date"
                            ) ?: ""

                        val status =
                            document.getString(
                                "status"
                            ) ?: ""

                        if (
                            date.isBlank() ||
                            status.isBlank()
                        ) {
                            null
                        } else {

                            AttendanceRecord(
                                id = id,
                                studentId =
                                    studentId,
                                date = date,
                                status = status
                            )
                        }
                    }

                _attendance.value = records

                _isLoading.value = false
            }
            .addOnFailureListener {

                _error.value =
                    it.localizedMessage
                        ?: "Failed to load attendance."

                _isLoading.value = false
            }
    }
}

