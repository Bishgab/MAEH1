package com.example.shared.model


data class StudentFeeBalance(
    val studentId: String = "",
    val studentNumber: String = "",
    val studentName: String = "",
    val totalFees: Double = 0.0,
    val paidAmount: Double = 0.0
) {
    val balance: Double
        get() = totalFees - paidAmount
}