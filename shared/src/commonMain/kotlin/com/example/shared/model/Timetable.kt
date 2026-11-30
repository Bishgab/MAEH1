package com.example.shared.model


data class Timetable(
    val className: String = "",
    val subject: String = "",
    val teacherId: String = "",
    val teacherName: String = "",
    val dayOfWeek: String = "",
    val startTime: String = "",
    val endTime: String = "",
    val room: String = "",
    val academicYear: String = "",
    val term: String = ""
)