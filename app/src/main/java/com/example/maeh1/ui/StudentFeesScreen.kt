package com.example.maeh1.ui



import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentFeesScreen(
    navController: NavController
) {


    val db = FirebaseFirestore.getInstance()

    val studentId =
        FirebaseAuth.getInstance()
            .currentUser
            ?.uid

    var totalFees by remember {
        mutableStateOf(0.0)
    }

    var totalPaid by remember {
        mutableStateOf(0.0)
    }

    var payments by remember {
        mutableStateOf<List<PaymentRecord>>(emptyList())
    }

    var loading by remember {
        mutableStateOf(true)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

// ---------------------------------------------------------
// LOAD FEES AND PAYMENTS
// ---------------------------------------------------------

    LaunchedEffect(studentId) {

        if (studentId == null) {

            errorMessage = "Student is not logged in."
            loading = false

            return@LaunchedEffect
        }

        // -----------------------------------------------------
        // GET STUDENT PROFILE
        // -----------------------------------------------------

        db.collection("Students")
            .document(studentId)
            .get()
            .addOnSuccessListener { studentDocument ->

                if (!studentDocument.exists()) {

                    errorMessage =
                        "Student profile not found."

                    loading = false

                    return@addOnSuccessListener
                }

                val grade =
                    studentDocument.getString("grade") ?: ""

                val className =
                    studentDocument.getString("className") ?: ""

                // -------------------------------------------------
                // GET FEES FOR THIS STUDENT'S GRADE AND CLASS
                // -------------------------------------------------

                db.collection("Fees")
                    .get()
                    .addOnSuccessListener { feeSnapshot ->

                        totalFees =
                            feeSnapshot.documents.sumOf { document ->

                                val feeGrade =
                                    document.getString("grade") ?: ""

                                val feeClass =
                                    document.getString("className") ?: ""

                                val amount =
                                    document.getString("amount")
                                        ?.toDoubleOrNull()
                                        ?: 0.0

                                val gradeMatches =
                                    feeGrade.isBlank() ||
                                            feeGrade == grade

                                val classMatches =
                                    feeClass.isBlank() ||
                                            feeClass == className

                                if (
                                    gradeMatches &&
                                    classMatches
                                ) {
                                    amount
                                } else {
                                    0.0
                                }
                            }

                        // -------------------------------------------------
                        // GET PAYMENTS
                        // -------------------------------------------------

                        db.collection("Payments")
                            .whereEqualTo(
                                "studentId",
                                studentId
                            )
                            .get()
                            .addOnSuccessListener { paymentSnapshot ->

                                payments =
                                    paymentSnapshot.documents.map {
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

                                totalPaid =
                                    payments.sumOf {
                                        it.amount
                                            .toDoubleOrNull()
                                            ?: 0.0
                                    }

                                loading = false
                            }
                            .addOnFailureListener {

                                errorMessage =
                                    "Failed to load payment history."

                                loading = false
                            }
                    }
                    .addOnFailureListener {

                        errorMessage =
                            "Failed to load fees."

                        loading = false
                    }
            }
            .addOnFailureListener {

                errorMessage =
                    "Failed to load student information."

                loading = false
            }
    }

    val balance =
        totalFees - totalPaid

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text("My Fees")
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
                            contentDescription =
                                "Back"
                        )
                    }
                }
            )
        }

    ) { padding ->

        when {

            loading -> {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {

                    CircularProgressIndicator()
                }
            }

            errorMessage != null -> {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {

                    Text(
                        text = errorMessage!!,
                        color =
                            MaterialTheme
                                .colorScheme
                                .error
                    )
                }
            }

            else -> {

                LazyColumn(

                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),

                    contentPadding =
                        PaddingValues(16.dp)
                ) {

                    // -------------------------------------------------
                    // FEES SUMMARY
                    // -------------------------------------------------

                    item {

                        Text(
                            text = "Fees Summary",
                            style =
                                MaterialTheme
                                    .typography
                                    .headlineSmall
                        )

                        Spacer(
                            modifier =
                                Modifier.height(16.dp)
                        )

                        Card(
                            modifier =
                                Modifier.fillMaxWidth()
                        ) {

                            Column(
                                modifier =
                                    Modifier.padding(20.dp)
                            ) {

                                Text(
                                    "Total Fees: $${"%.2f".format(totalFees)}",
                                    style =
                                        MaterialTheme
                                            .typography
                                            .titleLarge
                                )

                                Spacer(
                                    modifier =
                                        Modifier.height(10.dp)
                                )

                                Text(
                                    "Amount Paid: $${"%.2f".format(totalPaid)}",
                                    style =
                                        MaterialTheme
                                            .typography
                                            .titleLarge
                                )

                                Spacer(
                                    modifier =
                                        Modifier.height(10.dp)
                                )

                                Text(
                                    "Balance: $${"%.2f".format(balance)}",
                                    style =
                                        MaterialTheme
                                            .typography
                                            .titleLarge
                                )
                            }
                        }

                        Spacer(
                            modifier =
                                Modifier.height(28.dp)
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

                    // -------------------------------------------------
                    // PAYMENT HISTORY
                    // -------------------------------------------------

                    if (payments.isEmpty()) {

                        item {

                            Text(
                                "No payments have been recorded yet."
                            )
                        }

                    } else {

                        items(
                            items = payments,
                            key = {
                                it.id
                            }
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

                                    Text(
                                        "$${payment.amount}",
                                        style =
                                            MaterialTheme
                                                .typography
                                                .titleLarge
                                    )

                                    Spacer(
                                        modifier =
                                            Modifier.height(6.dp)
                                    )

                                    Text(
                                        "Date: ${payment.paymentDate}"
                                    )

                                    Text(
                                        "Method: ${payment.paymentMethod}"
                                    )

                                    if (
                                        payment.reference
                                            .isNotBlank()
                                    ) {

                                        Text(
                                            "Reference: ${payment.reference}"
                                        )
                                    }

                                    if (
                                        payment.description
                                            .isNotBlank()
                                    ) {

                                        Text(
                                            payment.description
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


}
