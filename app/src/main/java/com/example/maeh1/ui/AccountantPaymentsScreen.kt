package com.example.maeh1.ui


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountantPaymentsScreen(
    navController: NavController
) {

    val db = FirebaseFirestore.getInstance()

    var payments by remember {
        mutableStateOf<List<PaymentRecord>>(emptyList())
    }

    var loading by remember {
        mutableStateOf(true)
    }

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text("Payments")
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

        } else if (payments.isEmpty()) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {

                Text("No payments recorded.")
            }

        } else {

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),

                contentPadding = PaddingValues(16.dp)
            ) {

                items(payments) { payment ->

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
                                        Icons.Default.ReceiptLong,
                                    contentDescription = null
                                )

                                Spacer(
                                    modifier =
                                        Modifier.width(10.dp)
                                )

                                Text(
                                    text =
                                        payment.studentName,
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
                                "Registration Number: ${payment.studentNumber}"
                            )

                            Text(
                                "Amount Paid: ${payment.amount}"
                            )

                            Text(
                                "Payment Date: ${payment.paymentDate}"
                            )

                            Text(
                                "Payment Method: ${payment.paymentMethod}"
                            )

                            if (payment.reference.isNotBlank()) {

                                Text(
                                    "Reference: ${payment.reference}"
                                )
                            }

                            if (payment.description.isNotBlank()) {

                                Text(
                                    "Description: ${payment.description}"
                                )
                            }

                            Spacer(
                                modifier =
                                    Modifier.height(8.dp)
                            )

                            IconButton(
                                onClick = {

                                    db.collection("Payments")
                                        .document(payment.id)
                                        .delete()
                                }
                            ) {

                                Icon(
                                    imageVector =
                                        Icons.Default.Delete,
                                    contentDescription =
                                        "Delete payment"
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // -----------------------------------------
    // LOAD PAYMENTS FROM FIRESTORE
    // -----------------------------------------

    LaunchedEffect(Unit) {

        db.collection("Payments")
            .addSnapshotListener { snapshot, error ->

                loading = false

                if (error != null) {
                    return@addSnapshotListener
                }

                payments =
                    snapshot?.documents?.map { document ->

                        PaymentRecord(

                            id = document.id,

                            studentId =
                                document.getString("studentId")
                                    ?: "",

                            studentNumber =
                                document.getString("studentNumber")
                                    ?: "",

                            studentName =
                                document.getString("studentName")
                                    ?: "",

                            amount =
                                document.getString("amount")
                                    ?: "",

                            paymentDate =
                                document.getString("paymentDate")
                                    ?: "",

                            paymentMethod =
                                document.getString("paymentMethod")
                                    ?: "",

                            reference =
                                document.getString("reference")
                                    ?: "",

                            description =
                                document.getString("description")
                                    ?: ""
                        )
                    } ?: emptyList()
            }
    }
}