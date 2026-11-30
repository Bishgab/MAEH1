package com.example.maeh1.desktop.firebase


data class Assignment(
    val id: String = "",
    val title: String = "",
    val instructions: String = "",
    val className: String = "",
    val subject: String = "",
    val teacherId: String = "",
    val teacherName: String = "",
    val assignedDate: String = "",
    val dueDate: String = "",
    val academicYear: String = "",
    val term: String = ""
)

data class AssignmentSubmission(
    val id: String = "",
    val assignmentId: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val studentNumber: String = "",
    val answerText: String = "",
    val attachmentPath: String = "",
    val submittedAt: String = "",
    val status: String = "Submitted",
    val mark: Double? = null,
    val feedback: String = "",
    val teacherId: String = ""
)
