package com.example.shared.model



data class Student(
    val id: String = "",
    val fullName: String = "",
    val studentNumber: String = "",
    val grade: String = "",
    val className: String = "",
    val parentName: String = "",
    val parentPhone: String = "",
    val email: String = "",
    val teacherId: String = "",
    val parentId: String = "",
    val fingerprintId: Int? = null
)