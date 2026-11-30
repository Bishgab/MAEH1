package com.example.shared.model



data class Result(
    val id: String = "",
    val studentId: String = "",
    val subject: String = "",
    val testMark: Double = 0.0,
    val examMark: Double = 0.0,
    val totalMark: Double = 0.0,
    val term: String = "",
    val year: String = "",
    val teacherId: String = ""
)