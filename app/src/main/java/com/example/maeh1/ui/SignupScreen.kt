package com.example.maeh1.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun SignupScreen(navController: NavController) {

    var fullName by remember { mutableStateOf("") }
    var studentNumber by remember { mutableStateOf("") }
    var grade by remember { mutableStateOf("") }
    var className by remember { mutableStateOf("") }
    var parentName by remember { mutableStateOf("") }
    var parentPhone by remember { mutableStateOf("") }

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val auth = FirebaseAuth.getInstance()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Student Registration",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(20.dp))

        TextField(
            value = fullName,
            onValueChange = { fullName = it },
            label = { Text("Full Name") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        TextField(
            value = studentNumber,
            onValueChange = { studentNumber = it },
            label = { Text("Student Number") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        TextField(
            value = grade,
            onValueChange = { grade = it },
            label = { Text("Grade (e.g. Form 4)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        TextField(
            value = className,
            onValueChange = { className = it },
            label = { Text("Class") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        TextField(
            value = parentName,
            onValueChange = { parentName = it },
            label = { Text("Parent / Guardian") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        TextField(
            value = parentPhone,
            onValueChange = { parentPhone = it },
            label = { Text("Parent Phone") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        TextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        TextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        TextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = { Text("Confirm Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {

                errorMessage = null

                when {
                    fullName.isBlank() -> errorMessage = "Enter full name"
                    studentNumber.isBlank() -> errorMessage = "Enter student number"
                    grade.isBlank() -> errorMessage = "Enter grade"
                    className.isBlank() -> errorMessage = "Enter class"
                    parentName.isBlank() -> errorMessage = "Enter parent name"
                    parentPhone.isBlank() -> errorMessage = "Enter parent phone"
                    email.isBlank() -> errorMessage = "Enter email"
                    password.length < 6 -> errorMessage = "Password must be at least 6 characters"
                    password != confirmPassword -> errorMessage = "Passwords do not match"

                    else -> {

                        isLoading = true

                        auth.createUserWithEmailAndPassword(email.trim(), password)
                            .addOnCompleteListener { task ->

                                if (task.isSuccessful) {

                                    val uid = auth.currentUser!!.uid

                                    val student = hashMapOf(
                                        "fullName" to fullName,
                                        "studentNumber" to studentNumber,
                                        "grade" to grade,
                                        "className" to className,
                                        "parentName" to parentName,
                                        "parentPhone" to parentPhone,
                                        "email" to email
                                    )

                                    FirebaseFirestore.getInstance()
                                        .collection("Students")
                                        .document(uid)
                                        .set(student)
                                        .addOnSuccessListener {

                                            val user = hashMapOf(
                                                "role" to "student",
                                                "email" to email,
                                                "fullName" to fullName
                                            )

                                            FirebaseFirestore.getInstance()
                                                .collection("Users")
                                                .document(uid)
                                                .set(user)
                                                .addOnSuccessListener {

                                                    isLoading = false

                                                    navController.navigate(Screen.StudentDashboard.route) {
                                                        popUpTo(Screen.Signup.route) {
                                                            inclusive = true
                                                        }
                                                        launchSingleTop = true
                                                    }

                                                }
                                                .addOnFailureListener {

                                                    isLoading = false
                                                    errorMessage = "Student registered, but failed to create user role."

                                                }

                                        }
                                        .addOnFailureListener {

                                            isLoading = false
                                            errorMessage = it.message

                                        }

                                } else {

                                    isLoading = false
                                    errorMessage = task.exception?.message

                                }

                            }

                    }
                }

            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) {

            if (isLoading)
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp
                )
            else
                Text("Register")

        }

        errorMessage?.let {

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )

        }

    }

}



