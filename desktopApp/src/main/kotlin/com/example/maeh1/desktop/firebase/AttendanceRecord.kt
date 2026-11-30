package com.example.maeh1.desktop.firebase




data class AttendanceRecord(
    val id: String = "",
    val studentId: String = "",
    val studentNumber: String = "",
    val studentName: String = "",
    val fingerprintId: Int = 0,
    val event: String = "",
    val date: String = "",
    val timestamp: String = "",
    val deviceId: String = "",
    val source: String = "ESP32"
)
