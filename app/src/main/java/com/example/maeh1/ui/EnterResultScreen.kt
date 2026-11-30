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
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnterResultScreen(
    navController: NavController,
    studentId: String
) {

    val db = FirebaseFirestore.getInstance()

    var student by remember {
        mutableStateOf<Student?>(null)
    }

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
        mutableStateOf("")
    }

    var year by remember {
        mutableStateOf("2026")
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    var isLoading by remember {
        mutableStateOf(true)
    }

    var isSaving by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(studentId) {

        db.collection("Students")
            .document(studentId)
            .get()
            .addOnSuccessListener { document ->

                if (document.exists()) {

                    student = Student(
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
                                ?: ""
                    )

                } else {

                    errorMessage =
                        "Student not found."
                }

                isLoading = false
            }
            .addOnFailureListener {

                errorMessage =
                    it.localizedMessage
                        ?: "Failed to load student."

                isLoading = false
            }
    }

    val test = testMark.toDoubleOrNull() ?: 0.0
    val exam = examMark.toDoubleOrNull() ?: 0.0
    val total = test + exam

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text("Enter Result")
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

        if (isLoading) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {

                CircularProgressIndicator()
            }

        } else if (student == null) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {

                Text(
                    text =
                        errorMessage
                            ?: "Student not found.",
                    color =
                        MaterialTheme
                            .colorScheme
                            .error
                )
            }

        } else {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {

                Text(
                    text = student!!.fullName,
                    style =
                        MaterialTheme
                            .typography
                            .headlineSmall
                )

                Text(
                    text =
                        "Student No: ${student!!.studentNumber}"
                )

                Text(
                    text =
                        "${student!!.grade} • ${student!!.className}"
                )

                Spacer(
                    modifier =
                        Modifier.height(20.dp)
                )

                OutlinedTextField(
                    value = subject,
                    onValueChange = {
                        subject = it
                    },
                    label = {
                        Text("Subject")
                    },
                    modifier =
                        Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )

                OutlinedTextField(
                    value = testMark,
                    onValueChange = {
                        testMark = it
                    },
                    label = {
                        Text("Test Mark")
                    },
                    modifier =
                        Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions =
                        KeyboardOptions(
                            keyboardType =
                                KeyboardType.Number
                        )
                )

                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )

                OutlinedTextField(
                    value = examMark,
                    onValueChange = {
                        examMark = it
                    },
                    label = {
                        Text("Exam Mark")
                    },
                    modifier =
                        Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions =
                        KeyboardOptions(
                            keyboardType =
                                KeyboardType.Number
                        )
                )

                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )

                OutlinedTextField(
                    value = term,
                    onValueChange = {
                        term = it
                    },
                    label = {
                        Text("Term")
                    },
                    modifier =
                        Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )

                OutlinedTextField(
                    value = year,
                    onValueChange = {
                        year = it
                    },
                    label = {
                        Text("Year")
                    },
                    modifier =
                        Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions =
                        KeyboardOptions(
                            keyboardType =
                                KeyboardType.Number
                        )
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
                            Modifier.padding(16.dp)
                    ) {

                        Text(
                            text = "Total Mark",
                            style =
                                MaterialTheme
                                    .typography
                                    .titleMedium
                        )

                        Spacer(
                            modifier =
                                Modifier.height(4.dp)
                        )

                        Text(
                            text =
                                String.format(
                                    "%.1f",
                                    total
                                ),
                            style =
                                MaterialTheme
                                    .typography
                                    .headlineMedium
                        )
                    }
                }

                Spacer(
                    modifier =
                        Modifier.height(20.dp)
                )

                Button(

                    onClick = {

                        errorMessage = null

                        val testValue =
                            testMark.toDoubleOrNull()

                        val examValue =
                            examMark.toDoubleOrNull()

                        val yearValue =
                            year.toIntOrNull()

                        when {

                            subject.isBlank() -> {
                                errorMessage =
                                    "Enter the subject."
                            }

                            testValue == null -> {
                                errorMessage =
                                    "Enter a valid test mark."
                            }

                            examValue == null -> {
                                errorMessage =
                                    "Enter a valid exam mark."
                            }

                            testValue < 0 ||
                                    testValue > 100 -> {
                                errorMessage =
                                    "Test mark must be between 0 and 100."
                            }

                            examValue < 0 ||
                                    examValue > 100 -> {
                                errorMessage =
                                    "Exam mark must be between 0 and 100."
                            }

                            term.isBlank() -> {
                                errorMessage =
                                    "Enter the term."
                            }

                            yearValue == null -> {
                                errorMessage =
                                    "Enter a valid year."
                            }

                            else -> {

                                isSaving = true

                                val result =
                                    hashMapOf<String, Any>(
                                        "studentId" to
                                                studentId,

                                        "studentName" to
                                                student!!.fullName,

                                        "subject" to
                                                subject.trim(),

                                        "testMark" to
                                                testValue,

                                        "examMark" to
                                                examValue,

                                        "totalMark" to
                                                (testValue + examValue),

                                        "term" to
                                                term.trim(),

                                        "year" to
                                                yearValue
                                    )

                                db.collection("Results")
                                    .add(result)
                                    .addOnSuccessListener {

                                        isSaving = false

                                        navController
                                            .popBackStack()
                                    }
                                    .addOnFailureListener {

                                        isSaving = false

                                        errorMessage =
                                            it.localizedMessage
                                                ?: "Failed to save result."
                                    }
                            }
                        }
                    },

                    modifier =
                        Modifier.fillMaxWidth(),

                    enabled = !isSaving
                ) {

                    if (isSaving) {

                        CircularProgressIndicator(
                            modifier =
                                Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )

                        Spacer(
                            modifier =
                                Modifier.width(8.dp)
                        )

                        Text("Saving...")

                    } else {

                        Text("Save Result")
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
            }
        }
    }
}