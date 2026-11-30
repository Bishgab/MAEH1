package com.example.maeh1.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale



typealias PaymentRecord = com.example.shared.model.PaymentRecord

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordPaymentScreen(
    navController: NavController
) {


    val db = FirebaseFirestore.getInstance()

    var payments by remember {
        mutableStateOf<List<PaymentRecord>>(emptyList())
    }

    var students by remember {
        mutableStateOf<List<Student>>(emptyList())
    }

    var selectedStudent by remember {
        mutableStateOf<Student?>(null)
    }

    var studentMenuExpanded by remember {
        mutableStateOf(false)
    }

    var amount by remember {
        mutableStateOf("")
    }

    var paymentMethod by remember {
        mutableStateOf("")
    }

    var reference by remember {
        mutableStateOf("")
    }

    var description by remember {
        mutableStateOf("")
    }

    var loading by remember {
        mutableStateOf(true)
    }

    var saving by remember {
        mutableStateOf(false)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

// ---------------------------------------------------------
// LOAD STUDENTS
// ---------------------------------------------------------

    LaunchedEffect(Unit) {

        db.collection("Students")
            .get()
            .addOnSuccessListener { snapshot ->

                students =
                    snapshot.documents.map { document ->

                        Student(
                            id = document.id,
                            fullName =
                                document.getString("fullName")
                                    ?: "",
                            studentNumber =
                                document.getString("studentNumber")
                                    ?: "",
                            grade =
                                document.getString("grade")
                                    ?: "",
                            className =
                                document.getString("className")
                                    ?: "",
                            parentName =
                                document.getString("parentName")
                                    ?: "",
                            parentPhone =
                                document.getString("parentPhone")
                                    ?: "",
                            email =
                                document.getString("email")
                                    ?: "",
                            teacherId =
                                document.getString("teacherId")
                                    ?: "",
                            parentId =
                                document.getString("parentId")
                                    ?: ""
                        )
                    }

                loading = false
            }
            .addOnFailureListener { exception ->

                loading = false

                errorMessage =
                    exception.localizedMessage
                        ?: "Failed to load students."
            }

        // -----------------------------------------------------
        // LOAD PAYMENTS
        // -----------------------------------------------------

        db.collection("Payments")
            .get()
            .addOnSuccessListener { snapshot ->

                payments =
                    snapshot.documents.map { document ->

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
                    }
            }
    }

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text("Record Payment")
                },

                navigationIcon = {

                    IconButton(
                        onClick = {
                            navController.popBackStack()
                        }
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.ArrowBack,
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

        } else {

            LazyColumn(

                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),

                contentPadding =
                    PaddingValues(16.dp)
            ) {

                item {

                    Text(
                        text = "Record New Payment",
                        style =
                            MaterialTheme
                                .typography
                                .headlineSmall
                    )

                    Spacer(
                        modifier =
                            Modifier.height(16.dp)
                    )

                    // -------------------------------------------------
                    // STUDENT DROPDOWN
                    // -------------------------------------------------

                    ExposedDropdownMenuBox(

                        expanded =
                            studentMenuExpanded,

                        onExpandedChange = {
                            studentMenuExpanded =
                                !studentMenuExpanded
                        },

                        modifier =
                            Modifier.fillMaxWidth()
                    ) {

                        OutlinedTextField(

                            value =
                                selectedStudent?.let {
                                    "${it.studentNumber} - ${it.fullName}"
                                } ?: "",

                            onValueChange = {},

                            readOnly = true,

                            label = {
                                Text("Student")
                            },

                            trailingIcon = {

                                ExposedDropdownMenuDefaults
                                    .TrailingIcon(
                                        expanded =
                                            studentMenuExpanded
                                    )
                            },

                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .menuAnchor()
                        )

                        ExposedDropdownMenu(

                            expanded =
                                studentMenuExpanded,

                            onDismissRequest = {
                                studentMenuExpanded =
                                    false
                            }
                        ) {

                            students.forEach { student ->

                                DropdownMenuItem(

                                    text = {

                                        Text(
                                            "${student.studentNumber} - ${student.fullName}"
                                        )
                                    },

                                    onClick = {

                                        selectedStudent =
                                            student

                                        studentMenuExpanded =
                                            false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(
                        modifier =
                            Modifier.height(12.dp)
                    )

                    // -------------------------------------------------
                    // AMOUNT
                    // -------------------------------------------------

                    OutlinedTextField(

                        value = amount,

                        onValueChange = {
                            amount = it
                        },

                        label = {
                            Text("Amount Paid")
                        },

                        modifier =
                            Modifier.fillMaxWidth(),

                        singleLine = true
                    )

                    Spacer(
                        modifier =
                            Modifier.height(12.dp)
                    )

                    // -------------------------------------------------
                    // PAYMENT METHOD
                    // -------------------------------------------------

                    OutlinedTextField(

                        value = paymentMethod,

                        onValueChange = {
                            paymentMethod = it
                        },

                        label = {
                            Text(
                                "Payment Method (Cash, Bank, Mobile Money)"
                            )
                        },

                        modifier =
                            Modifier.fillMaxWidth(),

                        singleLine = true
                    )

                    Spacer(
                        modifier =
                            Modifier.height(12.dp)
                    )

                    // -------------------------------------------------
                    // REFERENCE
                    // -------------------------------------------------

                    OutlinedTextField(

                        value = reference,

                        onValueChange = {
                            reference = it
                        },

                        label = {
                            Text("Payment Reference")
                        },

                        modifier =
                            Modifier.fillMaxWidth(),

                        singleLine = true
                    )

                    Spacer(
                        modifier =
                            Modifier.height(12.dp)
                    )

                    // -------------------------------------------------
                    // DESCRIPTION
                    // -------------------------------------------------

                    OutlinedTextField(

                        value = description,

                        onValueChange = {
                            description = it
                        },

                        label = {
                            Text("Description (Optional)")
                        },

                        modifier =
                            Modifier.fillMaxWidth()
                    )

                    Spacer(
                        modifier =
                            Modifier.height(20.dp)
                    )

                    // -------------------------------------------------
                    // SAVE PAYMENT
                    // -------------------------------------------------

                    Button(

                        modifier =
                            Modifier.fillMaxWidth(),

                        enabled =
                            !saving,

                        onClick = {

                            errorMessage = null

                            when {

                                selectedStudent == null -> {

                                    errorMessage =
                                        "Please select a student."

                                    return@Button
                                }

                                amount.isBlank() -> {

                                    errorMessage =
                                        "Please enter the amount paid."

                                    return@Button
                                }

                                paymentMethod.isBlank() -> {

                                    errorMessage =
                                        "Please enter the payment method."

                                    return@Button
                                }
                            }

                            saving = true

                            val date =
                                SimpleDateFormat(
                                    "dd/MM/yyyy",
                                    Locale.getDefault()
                                )
                                    .format(Date())

                            val student =
                                selectedStudent!!

                            val payment =
                                hashMapOf(

                                    "studentId" to
                                            student.id,

                                    "studentNumber" to
                                            student.studentNumber,

                                    "studentName" to
                                            student.fullName,

                                    "amount" to
                                            amount.trim(),

                                    "paymentDate" to
                                            date,

                                    "paymentMethod" to
                                            paymentMethod.trim(),

                                    "reference" to
                                            reference.trim(),

                                    "description" to
                                            description.trim()
                                )

                            db.collection("Payments")
                                .add(payment)
                                .addOnSuccessListener {

                                    saving = false

                                    // Clear form
                                    selectedStudent = null
                                    amount = ""
                                    paymentMethod = ""
                                    reference = ""
                                    description = ""

                                    // Reload payments
                                    db.collection("Payments")
                                        .get()
                                        .addOnSuccessListener { snapshot ->

                                            payments =
                                                snapshot.documents.map {
                                                        document ->

                                                    PaymentRecord(
                                                        id =
                                                            document.id,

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
                                        }
                                }
                                .addOnFailureListener { exception ->

                                    saving = false

                                    errorMessage =
                                        exception.localizedMessage
                                            ?: "Failed to save payment."
                                }
                        }
                    ) {

                        if (saving) {

                            CircularProgressIndicator(
                                modifier =
                                    Modifier.size(22.dp),
                                strokeWidth = 2.dp
                            )

                            Spacer(
                                modifier =
                                    Modifier.width(8.dp)
                            )

                            Text("Saving...")

                        } else {

                            Icon(
                                imageVector =
                                    Icons.Default.Payment,
                                contentDescription =
                                    null
                            )

                            Spacer(
                                modifier =
                                    Modifier.width(8.dp)
                            )

                            Text("Record Payment")
                        }
                    }

                    errorMessage?.let { message ->

                        Spacer(
                            modifier =
                                Modifier.height(12.dp)
                        )

                        Text(
                            text = message,
                            color =
                                MaterialTheme
                                    .colorScheme
                                    .error
                        )
                    }

                    Spacer(
                        modifier =
                            Modifier.height(28.dp)
                    )

                    HorizontalDivider()

                    Spacer(
                        modifier =
                            Modifier.height(20.dp)
                    )

                    Text(
                        text = "Payment History",
                        style =
                            MaterialTheme
                                .typography
                                .headlineSmall
                    )

                    Spacer(
                        modifier =
                            Modifier.height(12.dp)
                    )
                }

                // -----------------------------------------------------
                // PAYMENT HISTORY
                // -----------------------------------------------------

                items(
                    items = payments,
                    key = { it.id }
                ) { payment ->

                    Card(

                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(
                                    vertical = 6.dp
                                )
                    ) {

                        Column(
                            modifier =
                                Modifier.padding(16.dp)
                        ) {

                            Row(
                                modifier =
                                    Modifier.fillMaxWidth(),
                                horizontalArrangement =
                                    Arrangement.SpaceBetween
                            ) {

                                Column {

                                    Text(
                                        payment.studentName,
                                        style =
                                            MaterialTheme
                                                .typography
                                                .titleMedium
                                    )

                                    Text(
                                        "Reg No: ${payment.studentNumber}"
                                    )
                                }

                                Text(
                                    "$${payment.amount}",
                                    style =
                                        MaterialTheme
                                            .typography
                                            .titleLarge
                                )
                            }

                            Spacer(
                                modifier =
                                    Modifier.height(8.dp)
                            )

                            Text(
                                "Date: ${payment.paymentDate}"
                            )

                            Text(
                                "Method: ${payment.paymentMethod}"
                            )

                            if (
                                payment.reference.isNotBlank()
                            ) {

                                Text(
                                    "Reference: ${payment.reference}"
                                )
                            }

                            if (
                                payment.description.isNotBlank()
                            ) {

                                Text(
                                    "Description: ${payment.description}"
                                )
                            }

                            Spacer(
                                modifier =
                                    Modifier.height(8.dp)
                            )

                            Row(
                                modifier =
                                    Modifier.fillMaxWidth(),
                                horizontalArrangement =
                                    Arrangement.End
                            ) {

                                IconButton(
                                    onClick = {

                                        db.collection("Payments")
                                            .document(payment.id)
                                            .delete()
                                            .addOnSuccessListener {

                                                payments =
                                                    payments.filter {
                                                        it.id != payment.id
                                                    }
                                            }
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
    }


}
