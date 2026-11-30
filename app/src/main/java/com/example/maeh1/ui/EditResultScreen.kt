package com.example.maeh1.ui

import java.util.HashMap
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditResultScreen(
    navController: NavController,
    resultId: String
) {

    val db = FirebaseFirestore.getInstance()

    var subject by remember { mutableStateOf("") }
    var testMark by remember { mutableStateOf("") }
    var examMark by remember { mutableStateOf("") }
    var term by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(resultId) {

        db.collection("Results")
            .document(resultId)
            .get()
            .addOnSuccessListener { document ->

                if (document.exists()) {

                    subject =
                        document.getString("subject") ?: ""

                    testMark =
                        (document.getDouble("testMark") ?: 0.0)
                            .toString()

                    examMark =
                        (document.getDouble("examMark") ?: 0.0)
                            .toString()

                    term =
                        document.getString("term") ?: ""

                    year =
                        document.getString("year") ?: ""

                } else {

                    errorMessage = "Result not found."
                }

                isLoading = false
            }
            .addOnFailureListener {

                errorMessage =
                    it.localizedMessage ?: "Failed to load result."

                isLoading = false
            }
    }

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text("Edit Result")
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
            ) {

                CircularProgressIndicator()
            }

        } else {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {

                OutlinedTextField(
                    value = subject,
                    onValueChange = {
                        subject = it
                    },
                    label = {
                        Text("Subject")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                OutlinedTextField(
                    value = testMark,
                    onValueChange = {
                        testMark = it
                    },
                    label = {
                        Text("Test Mark")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    )
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                OutlinedTextField(
                    value = examMark,
                    onValueChange = {
                        examMark = it
                    },
                    label = {
                        Text("Exam Mark")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    )
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                OutlinedTextField(
                    value = term,
                    onValueChange = {
                        term = it
                    },
                    label = {
                        Text("Term")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                OutlinedTextField(
                    value = year,
                    onValueChange = {
                        year = it
                    },
                    label = {
                        Text("Year")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(
                    modifier = Modifier.height(20.dp)
                )

                Button(
                    onClick = {

                        errorMessage = null

                        if (subject.isBlank()) {
                            errorMessage = "Enter subject"
                            return@Button
                        }

                        val test =
                            testMark.toDoubleOrNull()

                        if (
                            test == null ||
                            test < 0 ||
                            test > 100
                        ) {
                            errorMessage =
                                "Enter a valid test mark"
                            return@Button
                        }

                        val exam =
                            examMark.toDoubleOrNull()

                        if (
                            exam == null ||
                            exam < 0 ||
                            exam > 100
                        ) {
                            errorMessage =
                                "Enter a valid exam mark"
                            return@Button
                        }

                        if (term.isBlank()) {
                            errorMessage = "Enter term"
                            return@Button
                        }

                        if (year.isBlank()) {
                            errorMessage = "Enter year"
                            return@Button
                        }

                        isSaving = true

                        val total = test + exam

                        val updates = HashMap<String, Any>()

                        updates["subject"] = subject.trim()
                        updates["testMark"] = test
                        updates["examMark"] = exam
                        updates["totalMark"] = total
                        updates["term"] = term.trim()
                        updates["year"] = year.trim()

                        db.collection("Results")
                            .document(resultId)
                            .update(updates)
                            .addOnSuccessListener {

                                isSaving = false

                                navController.popBackStack()

                            }
                            .addOnFailureListener {

                                isSaving = false

                                errorMessage =
                                    it.localizedMessage
                                        ?: "Failed to update result."
                            }
                    },

                    modifier = Modifier.fillMaxWidth(),

                    enabled = !isSaving
                ) {

                    if (isSaving) {

                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )

                        Spacer(
                            modifier = Modifier.width(8.dp)
                        )

                        Text("Saving...")

                    } else {

                        Text("Save Changes")
                    }
                }

                errorMessage?.let {

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}