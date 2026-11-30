package com.example.maeh1.desktop.firebase




data class PaymentRecord(
    val id: String = "",
    val studentId: String = "",
    val studentNumber: String = "",
    val studentName: String = "",
    val amount: Double = 0.0,
    val paymentDate: String = "",
    val paymentMethod: String = "Cash",
    val reference: String = "",
    val description: String = "",
    val recordedBy: String = ""
)
