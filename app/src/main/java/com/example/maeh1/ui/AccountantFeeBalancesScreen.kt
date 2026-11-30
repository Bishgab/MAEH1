package com.example.maeh1.ui


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore

typealias StudentFeeBalance = com.example.shared.model.StudentFeeBalance


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountantFeeBalancesScreen(
    navController: NavController
) {

    val db = FirebaseFirestore.getInstance()

    var students by remember {
        mutableStateOf<List<StudentFeeBalance>>(emptyList())
    }

    var loading by remember {
        mutableStateOf(true)
    }

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text("Fee Balances")
                },

                navigationIcon = {

                    IconButton(
                        onClick = {
                            navController.popBackStack()
                        }
                    ) {

                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }

    ) { padding ->

        if (loading) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {

                CircularProgressIndicator()
            }

        } else if (students.isEmpty()) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {

                Text("No student fee information available.")
            }

        } else {

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),

                contentPadding = PaddingValues(16.dp)
            ) {

                items(students) { student ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    ) {

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {

                            Row(
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Icon(
                                    imageVector =
                                        Icons.Default.AccountBalance,
                                    contentDescription = null
                                )

                                Spacer(
                                    modifier =
                                        Modifier.width(10.dp)
                                )

                                Text(
                                    text =
                                        student.studentName,
                                    style =
                                        MaterialTheme
                                            .typography
                                            .titleLarge
                                )
                            }

                            Spacer(
                                modifier =
                                    Modifier.height(10.dp)
                            )

                            Text(
                                "Registration Number: ${student.studentNumber}"
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(6.dp)
                            )

                            Text(
                                "Total Fees: $${String.format("%.2f", student.totalFees)}"
                            )

                            Text(
                                "Amount Paid: $${String.format("%.2f", student.paidAmount)}"
                            )

                            Text(
                                "Balance: $${String.format("%.2f", student.balance)}",
                                style =
                                    MaterialTheme
                                        .typography
                                        .titleMedium
                            )
                        }
                    }
                }
            }
        }
    }

    // -----------------------------------------
    // LOAD STUDENTS AND PAYMENTS
    // -----------------------------------------

    LaunchedEffect(Unit) {

        db.collection("Students")
            .get()
            .addOnSuccessListener { studentSnapshot ->

                db.collection("Payments")
                    .get()
                    .addOnSuccessListener { paymentSnapshot ->

                        val paymentTotals =
                            paymentSnapshot.documents
                                .groupBy {
                                    it.getString("studentId") ?: ""
                                }
                                .mapValues { (_, payments) ->

                                    payments.sumOf { payment ->

                                        payment.getString("amount")
                                            ?.toDoubleOrNull()
                                            ?: payment.getDouble("amount")
                                            ?: 0.0
                                    }
                                }

                        students =
                            studentSnapshot.documents.map { document ->

                                val studentId =
                                    document.id

                                val totalFees =
                                    document.getDouble("totalFees")
                                        ?: document.getString("totalFees")
                                            ?.toDoubleOrNull()
                                        ?: 0.0

                                val paidAmount =
                                    paymentTotals[studentId]
                                        ?: 0.0

                                StudentFeeBalance(

                                    studentId = studentId,

                                    studentNumber =
                                        document.getString(
                                            "studentNumber"
                                        ) ?: "",

                                    studentName =
                                        document.getString(
                                            "fullName"
                                        ) ?: "",

                                    totalFees =
                                        totalFees,

                                    paidAmount =
                                        paidAmount
                                )
                            }

                        loading = false
                    }
                    .addOnFailureListener {

                        loading = false
                    }
            }
            .addOnFailureListener {

                loading = false
            }
    }
}

