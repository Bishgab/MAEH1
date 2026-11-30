package com.example.maeh1.ui



import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ParentFeesViewModel : ViewModel() {

    private val db =
        FirebaseFirestore.getInstance()

    private val _children =
        MutableStateFlow<List<Student>>(emptyList())

    val children: StateFlow<List<Student>> =
        _children

    private val _payments =
        MutableStateFlow<List<PaymentRecord>>(emptyList())

    val payments: StateFlow<List<PaymentRecord>> =
        _payments

    private val _totalFees =
        MutableStateFlow(0.0)

    val totalFees: StateFlow<Double> =
        _totalFees

    private val _totalPaid =
        MutableStateFlow(0.0)

    val totalPaid: StateFlow<Double> =
        _totalPaid

    private val _isLoading =
        MutableStateFlow(true)

    val isLoading: StateFlow<Boolean> =
        _isLoading

    private val _error =
        MutableStateFlow<String?>(null)

    val error: StateFlow<String?> =
        _error

    init {
        loadParentFees()
    }

    private fun loadParentFees() {

        val parentId =
            FirebaseAuth
                .getInstance()
                .currentUser
                ?.uid

        if (parentId == null) {

            _error.value =
                "Parent is not logged in."

            _isLoading.value = false

            return
        }

        // -----------------------------------------
        // FIND CHILDREN LINKED TO THIS PARENT
        // -----------------------------------------

        db.collection("Students")
            .whereEqualTo(
                "parentId",
                parentId
            )
            .get()
            .addOnSuccessListener { snapshot ->

                val studentList =
                    snapshot.documents.map { document ->

                        Student(
                            id = document.id,

                            fullName =
                                document.getString(
                                    "fullName"
                                ) ?: "",

                            studentNumber =
                                document.getString(
                                    "studentNumber"
                                ) ?: "",

                            grade =
                                document.getString(
                                    "grade"
                                ) ?: "",

                            className =
                                document.getString(
                                    "className"
                                ) ?: "",

                            parentName =
                                document.getString(
                                    "parentName"
                                ) ?: "",

                            parentPhone =
                                document.getString(
                                    "parentPhone"
                                ) ?: "",

                            email =
                                document.getString(
                                    "email"
                                ) ?: "",

                            teacherId =
                                document.getString(
                                    "teacherId"
                                ) ?: "",

                            parentId =
                                document.getString(
                                    "parentId"
                                ) ?: ""
                        )
                    }

                _children.value = studentList

                if (studentList.isEmpty()) {

                    _isLoading.value = false

                    return@addOnSuccessListener
                }

                loadPayments(studentList)
                loadTotalFees()
            }
            .addOnFailureListener { exception ->

                _error.value =
                    exception.localizedMessage
                        ?: "Failed to load children."

                _isLoading.value = false
            }
    }

    // -----------------------------------------
    // LOAD PAYMENTS
    // -----------------------------------------

    private fun loadPayments(
        students: List<Student>
    ) {

        val studentIds =
            students.map { it.id }

        val allPayments =
            mutableListOf<PaymentRecord>()

        var completed = 0

        students.forEach { student ->

            db.collection("Payments")
                .whereEqualTo(
                    "studentId",
                    student.id
                )
                .get()
                .addOnSuccessListener { snapshot ->

                    val studentPayments =
                        snapshot.documents.map { document ->

                            PaymentRecord(

                                id = document.id,

                                studentId =
                                    document.getString(
                                        "studentId"
                                    ) ?: "",

                                studentNumber =
                                    document.getString(
                                        "studentNumber"
                                    ) ?: "",

                                studentName =
                                    document.getString(
                                        "studentName"
                                    ) ?: "",

                                amount =
                                    document.getString(
                                        "amount"
                                    ) ?: "",

                                paymentDate =
                                    document.getString(
                                        "paymentDate"
                                    ) ?: "",

                                paymentMethod =
                                    document.getString(
                                        "paymentMethod"
                                    ) ?: "",

                                reference =
                                    document.getString(
                                        "reference"
                                    ) ?: "",

                                description =
                                    document.getString(
                                        "description"
                                    ) ?: ""
                            )
                        }

                    allPayments.addAll(studentPayments)

                    completed++

                    if (completed == students.size) {

                        _payments.value =
                            allPayments

                        calculateTotalPaid(allPayments)

                        _isLoading.value = false
                    }
                }
                .addOnFailureListener {

                    completed++

                    if (completed == students.size) {

                        _payments.value =
                            allPayments

                        calculateTotalPaid(allPayments)

                        _isLoading.value = false
                    }
                }
        }
    }

    // -----------------------------------------
    // CALCULATE TOTAL PAID
    // -----------------------------------------

    private fun calculateTotalPaid(
        payments: List<PaymentRecord>
    ) {

        val total =
            payments.sumOf { payment ->

                payment.amount
                    .replace(",", "")
                    .toDoubleOrNull()
                    ?: 0.0
            }

        _totalPaid.value = total
    }

    // -----------------------------------------
    // LOAD SCHOOL FEES
    // -----------------------------------------

    private fun loadTotalFees() {

        db.collection("Fees")
            .get()
            .addOnSuccessListener { snapshot ->

                val total =
                    snapshot.documents.sumOf { document ->

                        document
                            .getString("amount")
                            ?.replace(",", "")
                            ?.toDoubleOrNull()
                            ?: 0.0
                    }

                _totalFees.value = total
            }
    }
}