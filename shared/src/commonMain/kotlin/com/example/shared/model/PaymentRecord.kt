package com.example.shared.model



data class PaymentRecord(
    val id: String = "",
    val studentId: String = "",
    val studentNumber: String = "",
    val studentName: String = "",
    val amount: String = "",
    val paymentDate: String = "",
    val paymentMethod: String = "",
    val reference: String = "",
    val description: String = ""
)