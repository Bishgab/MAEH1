package com.example.maeh1.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentFeesScreen(
    navController: NavController,
    viewModel: ParentFeesViewModel = viewModel()
) {

    val children by viewModel.children.collectAsState()
    val payments by viewModel.payments.collectAsState()
    val totalFees by viewModel.totalFees.collectAsState()
    val totalPaid by viewModel.totalPaid.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text("Fees")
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

        if (isLoading) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {

                CircularProgressIndicator()
            }

        } else if (error != null) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = error!!,
                    color = MaterialTheme.colorScheme.error
                )
            }

        } else {

            val outstanding =
                (totalFees - totalPaid).coerceAtLeast(0.0)

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp)
            ) {

                // -----------------------------------------
                // FEES SUMMARY
                // -----------------------------------------

                item {

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    ) {

                        Column(
                            modifier = Modifier.padding(20.dp)
                        ) {

                            Text(
                                text = "Fees Summary",
                                style = MaterialTheme.typography.headlineSmall
                            )

                            Spacer(
                                modifier = Modifier.height(16.dp)
                            )

                            Text(
                                text = "Total Fees: $%.2f"
                                    .format(totalFees)
                            )

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            Text(
                                text = "Amount Paid: $%.2f"
                                    .format(totalPaid)
                            )

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            Text(
                                text = "Outstanding Balance: $%.2f"
                                    .format(outstanding),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }

                    Text(
                        text = "My Children's Payments",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )
                }

                // -----------------------------------------
                // NO PAYMENTS
                // -----------------------------------------

                if (payments.isEmpty()) {

                    item {

                        Text(
                            text = "No payments have been recorded yet.",
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                    }

                } else {

                    // -------------------------------------
                    // PAYMENT HISTORY
                    // -------------------------------------

                    items(payments) { payment ->

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                        ) {

                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {

                                Row(
                                    verticalAlignment =
                                        Alignment.CenterVertically
                                ) {

                                    Icon(
                                        imageVector =
                                            Icons.Default.Receipt,
                                        contentDescription = null,
                                        modifier =
                                            Modifier.size(40.dp)
                                    )

                                    Spacer(
                                        modifier =
                                            Modifier.width(12.dp)
                                    )

                                    Column {

                                        Text(
                                            text =
                                                payment.studentName,
                                            style =
                                                MaterialTheme
                                                    .typography
                                                    .titleMedium
                                        )

                                        Text(
                                            text =
                                                "Student No: ${payment.studentNumber}"
                                        )
                                    }
                                }

                                Spacer(
                                    modifier =
                                        Modifier.height(12.dp)
                                )

                                HorizontalDivider()

                                Spacer(
                                    modifier =
                                        Modifier.height(12.dp)
                                )

                                Text(
                                    text =
                                        "Amount Paid: ${payment.amount}"
                                )

                                Spacer(
                                    modifier =
                                        Modifier.height(6.dp)
                                )

                                Text(
                                    text =
                                        "Payment Date: ${payment.paymentDate}"
                                )

                                Spacer(
                                    modifier =
                                        Modifier.height(6.dp)
                                )

                                Text(
                                    text =
                                        "Payment Method: ${payment.paymentMethod}"
                                )

                                if (payment.reference.isNotBlank()) {

                                    Spacer(
                                        modifier =
                                            Modifier.height(6.dp)
                                    )

                                    Text(
                                        text =
                                            "Reference: ${payment.reference}"
                                    )
                                }

                                if (payment.description.isNotBlank()) {

                                    Spacer(
                                        modifier =
                                            Modifier.height(6.dp)
                                    )

                                    Text(
                                        text =
                                            "Description: ${payment.description}"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}