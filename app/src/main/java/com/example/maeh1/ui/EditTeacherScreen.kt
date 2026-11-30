package com.example.maeh1.ui


import java.util.HashMap
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTeacherScreen(
    navController: NavController,
    teacherId: String
) {

    val db = FirebaseFirestore.getInstance()

    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var grade by remember { mutableStateOf("") }
    var className by remember { mutableStateOf("") }

    LaunchedEffect(teacherId) {

        db.collection("Users")
            .document(teacherId)
            .get()
            .addOnSuccessListener { document ->

                if (document.exists()) {

                    fullName =
                        document.getString("fullName") ?: ""

                    email =
                        document.getString("email") ?: ""

                    phone =
                        document.getString("phone") ?: ""

                    subject =
                        document.getString("subject") ?: ""
                    grade =
                        document.getString("grade") ?: ""

                    className =
                        document.getString("className") ?: ""

                } else {

                    errorMessage = "Teacher not found."
                }

                isLoading = false
            }
            .addOnFailureListener {

                errorMessage =
                    it.localizedMessage
                        ?: "Failed to load teacher."

                isLoading = false
            }
    }

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text("Edit Teacher")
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

        if (isLoading) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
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
                    singleLine = true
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
                    singleLine = true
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

                        if (fullName.isBlank()) {
                            errorMessage =
                                "Enter teacher name"
                            return@Button
                        }

                        if (email.isBlank()) {
                            errorMessage =
                                "Enter email"
                            return@Button
                        }

                        if (phone.isBlank()) {
                            errorMessage =
                                "Enter phone number"
                            return@Button
                        }

                        if (subject.isBlank()) {
                            errorMessage =
                                "Enter subject"
                            return@Button
                        }

                        isSaving = true

                        val updates =
                            HashMap<String, Any>()

                        updates["fullName"] =
                            fullName.trim()

                        updates["email"] =
                            email.trim()

                        updates["phone"] =
                            phone.trim()

                        updates["subject"] =
                            subject.trim()
                        updates["grade"] = grade.trim()

                        updates["className"] = className.trim()

                        db.collection("Users")
                            .document(teacherId)
                            .update(updates)
                            .addOnSuccessListener {

                                isSaving = false

                                navController.popBackStack()
                            }
                            .addOnFailureListener {

                                isSaving = false

                                errorMessage =
                                    it.localizedMessage
                                        ?: "Failed to update teacher."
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

                        Text("Save Changes")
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
}