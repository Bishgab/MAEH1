
package com.example.maeh1.desktop

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.maeh1.desktop.firebase.PaymentRecord
import com.example.shared.model.Student
import java.time.LocalDate
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentsSection(
    students: List<Student>,
    payments: List<PaymentRecord>,
    isLoading: Boolean,
    onRefresh: () -> Unit,
    onSave: (PaymentRecord) -> Unit,
    onDelete: (PaymentRecord) -> Unit
) {
    var selectedStudentId by remember { mutableStateOf("") }
    var studentDropdownExpanded by remember { mutableStateOf(false) }
    var amountText by remember { mutableStateOf("") }
    var paymentDate by remember { mutableStateOf(LocalDate.now().toString()) }
    var paymentMethod by remember { mutableStateOf("Cash") }
    var reference by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var searchText by remember { mutableStateOf("") }
    var validationMessage by remember { mutableStateOf("") }

    val formScrollState = rememberScrollState()
    val historyListState = rememberLazyListState()

    val selectedStudent = students.firstOrNull {
        it.id == selectedStudentId
    }

    val filteredPayments = remember(payments, searchText) {
        val query = searchText.trim().lowercase(Locale.getDefault())

        if (query.isBlank()) {
            payments
        } else {
            payments.filter { payment ->
                payment.studentName.lowercase(Locale.getDefault()).contains(query) ||
                        payment.studentNumber.lowercase(Locale.getDefault()).contains(query) ||
                        payment.reference.lowercase(Locale.getDefault()).contains(query) ||
                        payment.paymentMethod.lowercase(Locale.getDefault()).contains(query) ||
                        payment.paymentDate.lowercase(Locale.getDefault()).contains(query)
            }
        }
    }

    val totalReceived = payments.sumOf { it.amount }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        Text(
            text = "Fees and Payments Management",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // LEFT PANEL: PAYMENT FORM WITH DRAGGABLE SCROLLBAR
            Card(
                modifier = Modifier
                    .weight(0.95f)
                    .fillMaxHeight()
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(formScrollState)
                            .padding(start = 16.dp, top = 16.dp, bottom = 16.dp, end = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Record a Payment",
                            style = MaterialTheme.typography.titleLarge
                        )

                        HorizontalDivider()

                        Text("Select Student")

                        ExposedDropdownMenuBox(
                            expanded = studentDropdownExpanded,
                            onExpandedChange = {
                                studentDropdownExpanded = !studentDropdownExpanded
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = selectedStudent?.let {
                                    "${it.fullName} (${it.studentNumber})"
                                } ?: "",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Student") },
                                placeholder = { Text("Choose a student") },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(
                                        expanded = studentDropdownExpanded
                                    )
                                },
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth()
                            )

                            ExposedDropdownMenu(
                                expanded = studentDropdownExpanded,
                                onDismissRequest = {
                                    studentDropdownExpanded = false
                                }
                            ) {
                                students.forEach { student ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                "${student.fullName} (${student.studentNumber})"
                                            )
                                        },
                                        onClick = {
                                            selectedStudentId = student.id
                                            studentDropdownExpanded = false
                                            validationMessage = ""
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = amountText,
                            onValueChange = {
                                amountText = it
                                validationMessage = ""
                            },
                            label = { Text("Amount paid") },
                            placeholder = { Text("e.g. 150.00") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = paymentDate,
                            onValueChange = {
                                paymentDate = it
                                validationMessage = ""
                            },
                            label = { Text("Payment date (YYYY-MM-DD)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = "Payment Method",
                            style = MaterialTheme.typography.titleMedium
                        )

                        listOf(
                            "Cash",
                            "Bank Transfer",
                            "Mobile Money",
                            "Other"
                        ).forEach { method ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                RadioButton(
                                    selected = paymentMethod == method,
                                    onClick = { paymentMethod = method }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = method,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        OutlinedTextField(
                            value = reference,
                            onValueChange = { reference = it },
                            label = { Text("Payment reference (optional)") },
                            placeholder = { Text("Receipt or transaction number") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("Description (optional)") },
                            placeholder = { Text("e.g. Term 1 school fees") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (validationMessage.isNotBlank()) {
                            Text(
                                text = validationMessage,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        Button(
                            onClick = {
                                val amount = amountText.trim().toDoubleOrNull()
                                val parsedDate = runCatching {
                                    LocalDate.parse(paymentDate.trim())
                                }.getOrNull()

                                when {
                                    selectedStudent == null -> {
                                        validationMessage = "Please select a student."
                                    }

                                    amount == null || amount <= 0.0 -> {
                                        validationMessage =
                                            "Enter a valid amount greater than zero."
                                    }

                                    parsedDate == null -> {
                                        validationMessage =
                                            "Enter a valid date in YYYY-MM-DD format."
                                    }

                                    else -> {
                                        val payment = PaymentRecord(
                                            studentId = selectedStudent.id,
                                            studentNumber = selectedStudent.studentNumber,
                                            studentName = selectedStudent.fullName,
                                            amount = amount,
                                            paymentDate = parsedDate.toString(),
                                            paymentMethod = paymentMethod,
                                            reference = reference.trim(),
                                            description = description.trim()
                                        )

                                        onSave(payment)

                                        amountText = ""
                                        reference = ""
                                        description = ""
                                        validationMessage = ""
                                    }
                                }
                            },
                            enabled = !isLoading,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (isLoading) "Please wait..." else "Save Payment")
                        }

                        OutlinedButton(
                            onClick = onRefresh,
                            enabled = !isLoading,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Refresh Records")
                        }
                    }

                    VerticalScrollbar(
                        adapter = rememberScrollbarAdapter(formScrollState),
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .fillMaxHeight()
                            .width(16.dp)
                            .padding(vertical = 8.dp)
                    )
                }
            }

            // RIGHT PANEL: PAYMENT HISTORY WITH ITS OWN SCROLLBAR
            Card(
                modifier = Modifier
                    .weight(1.35f)
                    .fillMaxHeight()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Payment History",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SummaryCard(
                            title = "Total Received",
                            value = String.format(
                                Locale.US,
                                "%.2f",
                                totalReceived
                            ),
                            modifier = Modifier.weight(1f)
                        )

                        SummaryCard(
                            title = "Records",
                            value = payments.size.toString(),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = searchText,
                        onValueChange = { searchText = it },
                        label = { Text("Search payments") },
                        placeholder = { Text("Name, number, reference or method") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        if (filteredPayments.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    if (isLoading) {
                                        "Loading payments..."
                                    } else {
                                        "No payment records found."
                                    }
                                )
                            }
                        } else {
                            LazyColumn(
                                state = historyListState,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(
                                    end = 8.dp,
                                    bottom = 12.dp
                                )
                            ) {
                                items(
                                    items = filteredPayments,
                                    key = { payment ->
                                        payment.id.ifBlank {
                                            "${payment.studentId}-${payment.paymentDate}-${payment.amount}"
                                        }
                                    }
                                ) { payment ->
                                    PaymentHistoryItem(
                                        payment = payment,
                                        onDelete = { onDelete(payment) }
                                    )
                                }
                            }

                            VerticalScrollbar(
                                adapter = rememberScrollbarAdapter(historyListState),
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .width(16.dp)
                                    .padding(vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge
            )
        }
    }
}

@Composable
private fun PaymentHistoryItem(
    payment: PaymentRecord,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = payment.studentName.ifBlank { "Unknown student" },
                style = MaterialTheme.typography.titleMedium
            )

            Text("Student number: ${payment.studentNumber}")
            Text("Amount: ${String.format(Locale.US, "%.2f", payment.amount)}")
            Text("Date: ${payment.paymentDate}")
            Text("Method: ${payment.paymentMethod}")

            if (payment.reference.isNotBlank()) {
                Text("Reference: ${payment.reference}")
            }

            if (payment.description.isNotBlank()) {
                Text("Description: ${payment.description}")
            }

            Spacer(modifier = Modifier.height(4.dp))

            OutlinedButton(
                onClick = onDelete,
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("Delete")
            }
        }
    }
}

