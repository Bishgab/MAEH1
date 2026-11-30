package com.example.maeh1.ui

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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddResultScreen(
    navController: NavController,
    studentId: String
) {

    var subject by remember {
        mutableStateOf("")
    }

    var testMark by remember {
        mutableStateOf("")
    }

    var examMark by remember {
        mutableStateOf("")
    }

    var term by remember {
        mutableStateOf("Term 1")
    }

    var year by remember {
        mutableStateOf("2026")
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    var isSaving by remember {
        mutableStateOf(false)
    }

    val db = FirebaseFirestore.getInstance()

    val auth = FirebaseAuth.getInstance()

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text("Add Student Result")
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

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {

            Text(
                text = "Enter Result",
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(
                modifier = Modifier.height(20.dp)
            )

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
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                )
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

                    val test = testMark.toDoubleOrNull()

                    if (test == null || test < 0 || test > 100) {
                        errorMessage = "Enter a valid test mark"
                        return@Button
                    }

                    val exam = examMark.toDoubleOrNull()

                    if (exam == null || exam < 0 || exam > 100) {
                        errorMessage = "Enter a valid exam mark"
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

                    val teacher = auth.currentUser

                    if (teacher == null) {
                        errorMessage = "You are not logged in"
                        return@Button
                    }

                    isSaving = true

                    val total = test + exam

                    val result = hashMapOf(
                        "studentId" to studentId,
                        "subject" to subject.trim(),
                        "testMark" to test,
                        "examMark" to exam,
                        "totalMark" to total,
                        "term" to term.trim(),
                        "year" to year.trim(),
                        "teacherId" to teacher.uid
                    )

                    db.collection("Results")
                        .add(result)
                        .addOnSuccessListener {

                            isSaving = false

                            navController.popBackStack()

                        }
                        .addOnFailureListener { exception ->

                            isSaving = false

                            errorMessage =
                                exception.localizedMessage
                                    ?: "Failed to save result"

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

                    Text("Save Result")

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