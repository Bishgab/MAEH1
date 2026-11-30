package com.example.maeh1.ui



import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ManageAssignmentsViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    private val _assignments =
        MutableStateFlow<List<Assignment>>(emptyList())

    val assignments: StateFlow<List<Assignment>> =
        _assignments

    private val _isLoading =
        MutableStateFlow(true)

    val isLoading: StateFlow<Boolean> =
        _isLoading

    private val _error =
        MutableStateFlow<String?>(null)

    val error: StateFlow<String?> =
        _error

    init {
        loadAssignments()
    }

    fun loadAssignments() {

        _isLoading.value = true
        _error.value = null

        db.collection("Assignments")
            .get()
            .addOnSuccessListener { snapshot ->


                val assignmentList = snapshot.documents.map { document ->
                    Assignment(
                        id = document.id,
                        title = document.getString("title") ?: "",
                        instructions = document.getString("instructions") ?: "",
                        className = document.getString("className") ?: "",
                        subject = document.getString("subject") ?: "",
                        teacherId = document.getString("teacherId") ?: "",
                        teacherName = document.getString("teacherName") ?: "",
                        assignedDate = document.getString("assignedDate") ?: "",
                        dueDate = document.getString("dueDate") ?: "",
                        academicYear = document.getString("academicYear") ?: "",
                        term = document.getString("term") ?: ""
                    )
                }

                _assignments.value = assignmentList
                _isLoading.value = false

            }
            .addOnFailureListener { exception ->

                _error.value =
                    exception.localizedMessage
                        ?: "Failed to load assignments."

                _isLoading.value = false
            }
    }

    fun addAssignment(
        title: String,
        subject: String,
        className: String,
        instructions: String,
        teacherId: String,
        teacherName: String,
        assignedDate: String,
        dueDate: String,
        academicYear: String,
        term: String
    ) {
        if (
            title.isBlank() ||
            subject.isBlank() ||
            className.isBlank() ||
            dueDate.isBlank()
        ) {
            _error.value =
                "Please fill in the title, subject, class and due date."
            return
        }

        _isLoading.value = true
        _error.value = null

        val assignmentData = hashMapOf(
            "title" to title.trim(),
            "subject" to subject.trim(),
            "className" to className.trim(),
            "instructions" to instructions.trim(),
            "teacherId" to teacherId.trim(),
            "teacherName" to teacherName.trim(),
            "assignedDate" to assignedDate.trim(),
            "dueDate" to dueDate.trim(),
            "academicYear" to academicYear.trim(),
            "term" to term.trim()
        )

        db.collection("Assignments")
            .add(assignmentData)
            .addOnSuccessListener {
                loadAssignments()
            }
            .addOnFailureListener { exception ->
                _error.value =
                    exception.localizedMessage
                        ?: "Failed to create assignment."
                _isLoading.value = false
            }
    }


    fun deleteAssignment(
        assignmentId: String
    ) {

        db.collection("Assignments")
            .document(assignmentId)
            .delete()
            .addOnSuccessListener {

                loadAssignments()
            }
            .addOnFailureListener { exception ->

                _error.value =
                    exception.localizedMessage
                        ?: "Failed to delete assignment."
            }
    }
}