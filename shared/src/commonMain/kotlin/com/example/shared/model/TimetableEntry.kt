package com.example.shared.model



data class TimetableEntry(
    val id: String = "",
    val subject: String = "",
    val teacher: String = "",
    val grade: String = "",
    val className: String = "",
    val day: String = "",
    val time: String = ""
)