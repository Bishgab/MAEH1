package com.example.shared.model

data class TeacherResult(
    val id: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val subject: String = "",
    val testMark: Double = 0.0,
    val examMark: Double = 0.0,
    val totalMark: Double = 0.0,
    val term: String = "",
    val year: Int = 0
)

