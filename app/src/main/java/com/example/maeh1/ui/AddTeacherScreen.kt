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
fun AddTeacherScreen(
    navController: NavController
) {

    var fullName by remember {
        mutableStateOf("")
    }

    var email by remember {
        mutableStateOf("")
    }

    var phone by remember {
        mutableStateOf("")
    }

    var subject by remember {
        mutableStateOf("")
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    var isSaving by remember {
        mutableStateOf(false)
    }
    var grade by remember {
        mutableStateOf("")
    }

    var className by remember {
        mutableStateOf("")
    }

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text("Add Teacher")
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

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {

            OutlinedTextField(
                value = fullName,
                onValueChange = {
                    fullName = it
                },
                label = {
                    Text("Full Name")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                },
                label = {
                    Text("Email")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType =
                        KeyboardType.Email
                )
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            OutlinedTextField(
                value = phone,
                onValueChange = {
                    phone = it
                },
                label = {
                    Text("Phone")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType =
                        KeyboardType.Phone
                )
            )

            Spacer(
                modifier = Modifier.height(12.dp)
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
                value = grade,
                onValueChange = {
                    grade = it
                },
                label = {
                    Text("Grade")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            OutlinedTextField(
                value = className,
                onValueChange = {
                    className = it
                },
                label = {
                    Text("Class")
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

                    when {

                        fullName.isBlank() ->
                            errorMessage =
                                "Enter teacher name"

                        email.isBlank() ->
                            errorMessage =
                                "Enter email"

                        phone.isBlank() ->
                            errorMessage =
                                "Enter phone number"

                        subject.isBlank() ->
                            errorMessage =
                                "Enter subject"
                        grade.isBlank() ->
                            errorMessage = "Enter grade"

                        className.isBlank() ->
                            errorMessage = "Enter class"

                        else -> {

                            isSaving = true

                            val teacher =
                                hashMapOf<String, Any>(

                                    "fullName" to
                                            fullName.trim(),

                                    "email" to
                                            email.trim(),

                                    "phone" to
                                            phone.trim(),

                                    "subject" to
                                            subject.trim(),

                                    "grade" to grade.trim(),

                                    "className" to className.trim(),

                                    "role" to
                                            "teacher"
                                )

                            FirebaseFirestore
                                .getInstance()
                                .collection("Users")
                                .add(teacher)
                                .addOnSuccessListener {

                                    isSaving = false

                                    navController
                                        .popBackStack()
                                }
                                .addOnFailureListener {

                                    isSaving = false

                                    errorMessage =
                                        it.localizedMessage
                                            ?: "Failed to add teacher."
                                }
                        }
                    }
                },

                modifier = Modifier.fillMaxWidth(),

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

                    Text("Add Teacher")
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
                        MaterialTheme.colorScheme.error
                )
            }
        }
    }
}