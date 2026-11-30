package com.example.maeh1.ui



import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class TeacherAttendanceViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    private val _students =
        MutableStateFlow<List<Student>>(emptyList())

    val students: StateFlow<List<Student>> = _students

    private val _attendance =
        MutableStateFlow<List<Attendance>>(emptyList())

    val attendance: StateFlow<List<Attendance>> = _attendance

    private val _isLoading =
        MutableStateFlow(false)

    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error =
        MutableStateFlow<String?>(null)

    val error: StateFlow<String?> = _error

    init {
        loadAssignedStudents()
    }

    private fun loadAssignedStudents() {

        val teacherId =
            FirebaseAuth
                .getInstance()
                .currentUser
                ?.uid

        if (teacherId == null) {
            _error.value = "Teacher is not logged in."
            return
        }

        _isLoading.value = true

        db.collection("Students")
            .whereEqualTo("teacherId", teacherId)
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
                _isLoading.value = false
            }
            .addOnFailureListener { exception ->

                _error.value =
                    exception.localizedMessage
                        ?: "Failed to load students."

                _isLoading.value = false
            }
    }

    fun loadAttendance(studentId: String) {

        _isLoading.value = true
        _error.value = null

        db.collection("Attendance")
            .whereEqualTo(
                "studentId",
                studentId
            )
            .get()
            .addOnSuccessListener { snapshot ->

                val attendanceList =
                    snapshot.documents.map { document ->

                        Attendance(
                            id = document.id,
                            studentId =
                                document.getString(
                                    "studentId"
                                ) ?: "",
                            studentName =
                                document.getString(
                                    "studentName"
                                ) ?: "",
                            date =
                                document.getString(
                                    "date"
                                ) ?: "",
                            status =
                                document.getString(
                                    "status"
                                ) ?: "",
                            teacherId =
                                document.getString(
                                    "teacherId"
                                ) ?: ""
                        )
                    }

                _attendance.value =
                    attendanceList

                _isLoading.value = false
            }
            .addOnFailureListener { exception ->

                _error.value =
                    exception.localizedMessage
                        ?: "Failed to load attendance."

                _isLoading.value = false
            }
    }

    fun markAttendance(
        student: Student,
        date: String,
        status: String
    ) {

        val teacherId =
            FirebaseAuth
                .getInstance()
                .currentUser
                ?.uid

        if (teacherId == null) {
            _error.value = "Teacher is not logged in."
            return
        }

        val attendance = hashMapOf(
            "studentId" to student.id,
            "studentName" to student.fullName,
            "date" to date,
            "status" to status,
            "teacherId" to teacherId
        )

        db.collection("Attendance")
            .add(attendance)
            .addOnSuccessListener {

                loadAttendance(student.id)
            }
            .addOnFailureListener { exception ->

                _error.value =
                    exception.localizedMessage
                        ?: "Failed to save attendance."
            }
    }
}