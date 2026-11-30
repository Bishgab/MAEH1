package com.example.maeh1.desktop.firebase



data class TimetableEntry(
    val id: String = "",
    val className: String = "",
    val subject: String = "",
    val teacherId: String = "",
    val teacherName: String = "",
    val dayOfWeek: String = "Monday",
    val startTime: String = "08:00",
    val endTime: String = "09:00",
    val room: String = "",
    val academicYear: String = "",
    val term: String = ""
)