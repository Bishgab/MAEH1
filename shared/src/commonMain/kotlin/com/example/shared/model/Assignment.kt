
package com.example.shared.model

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
    val term: String = "",

    // Retained for compatibility with existing Android screens.
    val grade: String = "",
    val description: String = "",
    val createdDate: String = ""
)

