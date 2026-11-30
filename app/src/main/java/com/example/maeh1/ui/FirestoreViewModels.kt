package com.example.maeh1.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.QuerySnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

// Bursary
class BursaryViewModel : ViewModel() {

    private val db =
        FirebaseFirestore.getInstance()

    private val _info =
        MutableStateFlow<List<String>>(emptyList())

    val info: StateFlow<List<String>> =
        _info

    init {

        db.collection("Bursary")
            .addSnapshotListener { snapshot, error ->

                if (error != null) {

                    android.util.Log.e(
                        "FIRESTORE",
                        "Firestore error",
                        error
                    )

                    viewModelScope.launch {

                        _info.value =
                            listOf(
                                "Error: ${error.message}"
                            )
                    }

                    return@addSnapshotListener
                }

                android.util.Log.d(
                    "FIRESTORE",
                    "Documents found: ${snapshot?.size()}"
                )

                snapshot?.documents?.forEach {

                    android.util.Log.d(
                        "FIRESTORE",
                        "Document = ${it.data}"
                    )
                }

                viewModelScope.launch {

                    _info.value =
                        snapshot?.documents?.map {
                            it.getString("detail") ?: ""
                        } ?: emptyList()
                }
            }
    }
}

// Fees
class FeeViewModel : ViewModel() {

    private val db =
        FirebaseFirestore.getInstance()

    private val _fees =
        MutableStateFlow<
                List<Pair<String, String>>
                >(emptyList())

    val fees: StateFlow<
            List<Pair<String, String>>
            > = _fees

    init {

        db.collection("Fees")
            .addSnapshotListener {
                    snapshot: QuerySnapshot?,
                    error: FirebaseFirestoreException? ->

                viewModelScope.launch {

                    if (error != null) {

                        _fees.value =
                            listOf(
                                "Error" to
                                        (
                                                error.message
                                                    ?: "Unknown"
                                                )
                            )

                        return@launch
                    }

                    _fees.value =
                        snapshot?.documents?.map {

                            (
                                    it.getString("type") ?: ""
                                    ) to (
                                    it.getString("amount") ?: ""
                                    )

                        } ?: emptyList()
                }
            }
    }
}

// Results
class ResultsViewModel : ViewModel() {

    private val db =
        FirebaseFirestore.getInstance()

    private val _results =
        MutableStateFlow<
                List<Pair<String, String>>
                >(emptyList())

    val results: StateFlow<
            List<Pair<String, String>>
            > = _results

    init {

        db.collection("Results")
            .addSnapshotListener {
                    snapshot: QuerySnapshot?,
                    error: FirebaseFirestoreException? ->

                viewModelScope.launch {

                    if (error != null) {

                        _results.value =
                            listOf(
                                "Error" to
                                        (
                                                error.message
                                                    ?: "Unknown"
                                                )
                            )

                        return@launch
                    }

                    _results.value =
                        snapshot?.documents?.map {

                            (
                                    it.getString("course") ?: ""
                                    ) to (
                                    it.getString("grade") ?: ""
                                    )

                        } ?: emptyList()
                }
            }
    }
}

// Admission
class AdmissionViewModel : ViewModel() {

    private val db =
        FirebaseFirestore.getInstance()

    private val _requirements =
        MutableStateFlow<List<String>>(emptyList())

    val requirements: StateFlow<List<String>> =
        _requirements

    init {

        db.collection("Admission")
            .addSnapshotListener {
                    snapshot: QuerySnapshot?,
                    error: FirebaseFirestoreException? ->

                viewModelScope.launch {

                    if (error != null) {

                        _requirements.value =
                            listOf(
                                "Error: ${error.message}"
                            )

                        return@launch
                    }

                    _requirements.value =
                        snapshot?.documents?.map {
                            it.getString(
                                "requirement"
                            ) ?: ""
                        } ?: emptyList()
                }
            }
    }
}

// Announcements
class AnnouncementViewModel : ViewModel() {

    private val db =
        FirebaseFirestore.getInstance()

    private val _announcements =
        MutableStateFlow<
                List<Announcement>
                >(emptyList())

    val announcements:
            StateFlow<List<Announcement>> =
        _announcements

    init {

        db.collection("Announcements")
            .addSnapshotListener {
                    snapshot,
                    error ->

                if (error != null) {

                    _announcements.value =
                        emptyList()

                    return@addSnapshotListener
                }

                _announcements.value =
                    snapshot
                        ?.toObjects(
                            Announcement::class.java
                        )
                        ?: emptyList()
            }
    }
}

// Assignments
class AssignmentViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    private val _assignments =
        MutableStateFlow<List<Assignment>>(emptyList())
    val assignments: StateFlow<List<Assignment>> = _assignments

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _studentName = MutableStateFlow("")
    private val _studentNumber = MutableStateFlow("")

    private val _submissionStatus =
        MutableStateFlow<Map<String, String>>(emptyMap())

    val submissionStatus: StateFlow<Map<String, String>> =
        _submissionStatus

    init {
        loadAssignmentsForStudent()
    }

    fun loadAssignmentsForStudent() {
        _isLoading.value = true
        _error.value = null

        val studentId = FirebaseAuth.getInstance()
            .currentUser?.uid

        if (studentId == null) {
            _error.value = "Student is not logged in."
            _isLoading.value = false
            return
        }

        db.collection("Students")
            .document(studentId)
            .get()
            .addOnSuccessListener { document ->

                if (!document.exists()) {
                    _error.value = "Student profile not found."
                    _isLoading.value = false
                    return@addOnSuccessListener
                }
                val grade = document.getString("grade") ?: ""
                val className =
                    document.getString("className")?.trim().orEmpty()
                android.util.Log.d(
                    "MAEH_ASSIGNMENTS",
                    "Student grade: '$grade', class: '$className'"
                )
                _studentName.value =
                document.getString("fullName") ?: ""

                _studentNumber.value =
                    document.getString("studentNumber") ?: ""

                if (className.isBlank()) {
                    _error.value = "Student class is missing."
                    _isLoading.value = false
                    return@addOnSuccessListener
                }

                loadMatchingAssignments(
                    grade = grade,
                    className = className
                )
            }
            .addOnFailureListener { exception ->
                _error.value = exception.localizedMessage
                    ?: "Failed to load student profile."
                _isLoading.value = false
            }
    }



    private fun loadMatchingAssignments(
        grade: String,
        className: String
    ) {
        _isLoading.value = true
        _error.value = null

        // Construct the student's full class, e.g. Form4 A.
        val fullClassName = "$grade $className"

        fun normalize(value: String): String {
            return value.trim()
                .replace(Regex("\\s+"), " ")
                .lowercase()
        }

        val normalizedGrade = normalize(grade)
        val normalizedFullClass = normalize(fullClassName)

        db.collection("Assignments")
            .get()
            .addOnSuccessListener { snapshot ->

                val assignmentList = snapshot.documents
                    .filter { document ->

                        val assignmentClass =
                            normalize(
                                document.getString("className") ?: ""
                            )

                        assignmentClass == normalizedGrade ||
                                assignmentClass == normalizedFullClass
                    }
                    .map { document ->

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

                android.util.Log.d(
                    "MAEH_ASSIGNMENTS",
                    "Matching assignments: ${assignmentList.size}"
                )
            }
            .addOnFailureListener { exception ->

                _error.value = exception.localizedMessage
                    ?: "Failed to load assignments."

                _isLoading.value = false
            }
    }
    fun submitAssignment(
        assignment: Assignment,
        answerText: String,
        onResult: (Boolean, String) -> Unit
    ) {
        val studentId = FirebaseAuth.getInstance()
            .currentUser?.uid

        if (studentId.isNullOrBlank()) {
            onResult(false, "Please log in again.")
            return
        }

        if (answerText.isBlank()) {
            onResult(false, "Please enter your answer.")
            return
        }

        if (_studentName.value.isBlank()) {
            onResult(false, "Student name is missing from your profile.")
            return
        }

        if (assignment.id.isBlank()) {
            onResult(false, "Assignment ID is missing.")
            return
        }

        val submissionId = UUID.randomUUID().toString()

        val submittedAt = SimpleDateFormat(
            "yyyy-MM-dd HH:mm:ss",
            Locale.getDefault()
        ).format(Date())

        val submission = hashMapOf(
            "id" to submissionId,
            "assignmentId" to assignment.id,
            "studentId" to studentId,
            "studentName" to _studentName.value,
            "studentNumber" to _studentNumber.value,
            "answerText" to answerText.trim(),
            "attachmentPath" to "",
            "submittedAt" to submittedAt,
            "status" to "Submitted",
            "mark" to null,
            "feedback" to "",
            "teacherId" to assignment.teacherId
        )

        _submissionStatus.value =
            _submissionStatus.value + (assignment.id to "Submitting...")

        db.collection("AssignmentSubmissions")
            .document(submissionId)
            .set(submission)
            .addOnSuccessListener {
                _submissionStatus.value =
                    _submissionStatus.value +
                            (assignment.id to "Submitted successfully")

                onResult(true, "Assignment submitted successfully.")
            }
            .addOnFailureListener { exception ->
                _submissionStatus.value =
                    _submissionStatus.value +
                            (assignment.id to "Submission failed")

                onResult(
                    false,
                    exception.localizedMessage
                        ?: "Failed to submit assignment."
                )
            }
    }


}
