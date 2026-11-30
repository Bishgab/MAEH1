
package com.example.maeh1.ui

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddStudentScreen(
    navController: NavController
) {

    val context = LocalContext.current

    var fullName by remember { mutableStateOf("") }
    var studentNumber by remember { mutableStateOf("") }
    var grade by remember { mutableStateOf("") }
    var className by remember { mutableStateOf("") }
    var parentName by remember { mutableStateOf("") }
    var parentPhone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    var loading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    val db = FirebaseFirestore.getInstance()

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text("Register Student")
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
                .verticalScroll(rememberScrollState())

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
                modifier = Modifier.height(10.dp)
            )

            OutlinedTextField(
                value = studentNumber,
                onValueChange = {
                    studentNumber = it
                },
                label = {
                    Text("Registration Number")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(
                modifier = Modifier.height(10.dp)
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
                modifier = Modifier.height(10.dp)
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
                modifier = Modifier.height(10.dp)
            )

            OutlinedTextField(
                value = parentName,
                onValueChange = {
                    parentName = it
                },
                label = {
                    Text("Parent / Guardian")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            OutlinedTextField(
                value = parentPhone,
                onValueChange = {
                    parentPhone = it
                },
                label = {
                    Text("Parent Phone")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                },
                label = {
                    Text("Temporary Password")
                },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(
                modifier = Modifier.height(6.dp)
            )

            Text(
                text = "The student will log in using their registration number and this password.",
                style = MaterialTheme.typography.bodySmall
            )

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            Button(

                modifier = Modifier.fillMaxWidth(),

                enabled = !loading,

                onClick = {

                    errorMessage = null
                    successMessage = null

                    // -----------------------------------------
                    // VALIDATION
                    // -----------------------------------------

                    when {

                        fullName.isBlank() -> {

                            errorMessage =
                                "Please enter the student's full name."

                            return@Button
                        }

                        studentNumber.isBlank() -> {

                            errorMessage =
                                "Please enter the registration number."

                            return@Button
                        }

                        grade.isBlank() -> {

                            errorMessage =
                                "Please enter the student's grade."

                            return@Button
                        }

                        className.isBlank() -> {

                            errorMessage =
                                "Please enter the student's class."

                            return@Button
                        }

                        parentName.isBlank() -> {

                            errorMessage =
                                "Please enter the parent or guardian name."

                            return@Button
                        }

                        parentPhone.isBlank() -> {

                            errorMessage =
                                "Please enter the parent phone number."

                            return@Button
                        }

                        password.length < 6 -> {

                            errorMessage =
                                "Temporary password must be at least 6 characters."

                            return@Button
                        }
                    }

                    loading = true

                    // -----------------------------------------
                    // CREATE INTERNAL FIREBASE EMAIL
                    // -----------------------------------------
                    //
                    // Example:
                    //
                    // Registration number:
                    // MID2026001
                    //
                    // Firebase email:
                    // mid2026001@student.midlandsapp.local
                    //
                    // The student does NOT need to know this.
                    // -----------------------------------------

                    val cleanStudentNumber =
                        studentNumber.trim()

                    val internalEmail =
                        "${cleanStudentNumber.lowercase()}@student.midlandsapp.local"

                    try {

                        // -----------------------------------------
                        // GET OR CREATE SECONDARY FIREBASE APP
                        // -----------------------------------------

                        val secondaryApp = try {

                            FirebaseApp.getInstance(
                                "StudentRegistrationApp"
                            )

                        } catch (e: IllegalStateException) {

                            val options =
                                FirebaseApp
                                    .getInstance()
                                    .options

                            FirebaseApp.initializeApp(
                                context,
                                options,
                                "StudentRegistrationApp"
                            )
                                ?: throw IllegalStateException(
                                    "Could not initialize secondary Firebase app."
                                )
                        }

                        // -----------------------------------------
                        // SECONDARY AUTH
                        // -----------------------------------------

                        val secondaryAuth =
                            FirebaseAuth.getInstance(
                                secondaryApp
                            )

                        // -----------------------------------------
                        // CREATE STUDENT AUTH ACCOUNT
                        // -----------------------------------------

                        secondaryAuth
                            .createUserWithEmailAndPassword(
                                internalEmail,
                                password
                            )
                            .addOnSuccessListener { result ->

                                val studentUid =
                                    result.user?.uid

                                if (studentUid == null) {

                                    loading = false

                                    errorMessage =
                                        "Student account was created, but no user ID was returned."

                                    secondaryAuth.signOut()

                                    return@addOnSuccessListener
                                }

                                // -----------------------------------------
                                // STUDENT FIRESTORE DATA
                                // -----------------------------------------

                                val student =
                                    hashMapOf(

                                        "fullName" to
                                                fullName.trim(),

                                        "studentNumber" to
                                                cleanStudentNumber,

                                        "grade" to
                                                grade.trim(),

                                        "className" to
                                                className.trim(),

                                        "parentName" to
                                                parentName.trim(),

                                        "parentPhone" to
                                                parentPhone.trim(),

                                        "email" to
                                                internalEmail,

                                        "teacherId" to
                                                "",

                                        "parentId" to
                                                ""
                                    )

                                // -----------------------------------------
                                // USERS FIRESTORE DATA
                                // -----------------------------------------

                                val user =
                                    hashMapOf(

                                        "role" to "student",

                                        "email" to internalEmail,

                                        "fullName" to fullName.trim(),

                                        "studentNumber" to cleanStudentNumber
                                    )

                                // -----------------------------------------
                                // STUDENT LOGIN LOOKUP
                                // -----------------------------------------

                                val studentLogin =
                                    hashMapOf(

                                        "studentNumber" to
                                                cleanStudentNumber,

                                        "email" to
                                                internalEmail
                                    )

                                // -----------------------------------------
                                // SAVE STUDENT
                                // -----------------------------------------

                                db.collection("Students")
                                    .document(studentUid)
                                    .set(student)
                                    .addOnSuccessListener {

                                        // -------------------------------------
                                        // SAVE USER ROLE
                                        // -------------------------------------

                                        db.collection("Users")
                                            .document(studentUid)
                                            .set(user)
                                            .addOnSuccessListener {

                                                // ---------------------------------
                                                // SAVE STUDENT LOGIN INFORMATION
                                                // ---------------------------------

                                                db.collection("StudentLogin")
                                                    .document(cleanStudentNumber)
                                                    .set(studentLogin)
                                                    .addOnSuccessListener {

                                                        // ---------------------------------
                                                        // SIGN OUT SECONDARY AUTH ONLY
                                                        // ---------------------------------

                                                        secondaryAuth.signOut()

                                                        loading = false

                                                        successMessage =
                                                            "Student created successfully."

                                                        navController.popBackStack()
                                                    }
                                                    .addOnFailureListener { exception ->

                                                        secondaryAuth.signOut()

                                                        loading = false

                                                        errorMessage =
                                                            exception.localizedMessage
                                                                ?: "Student created, but failed to create login information."
                                                    }
                                            }
                                            .addOnFailureListener { exception ->

                                                secondaryAuth.signOut()

                                                loading = false

                                                errorMessage =
                                                    exception.localizedMessage
                                                        ?: "Student created, but failed to save user information."
                                            }
                                    }
                                    .addOnFailureListener { exception ->

                                        secondaryAuth.signOut()

                                        loading = false

                                        errorMessage =
                                            exception.localizedMessage
                                                ?: "Failed to save student information."
                                    }
                            }
                            .addOnFailureListener { exception ->

                                loading = false

                                errorMessage =
                                    exception.localizedMessage
                                        ?: "Failed to create student account."
                            }

                    } catch (exception: Exception) {

                        loading = false

                        errorMessage =
                            exception.localizedMessage
                                ?: "Failed to create student account."
                    }
                }

            ) {

                if (loading) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp
                    )

                    Spacer(
                        modifier = Modifier.width(8.dp)
                    )

                    Text("Creating Student...")

                } else {

                    Text("Create Student")
                }
            }

            // ---------------------------------------------
            // ERROR MESSAGE
            // ---------------------------------------------

            errorMessage?.let { message ->

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error
                )
            }

            // ---------------------------------------------
            // SUCCESS MESSAGE
            // ---------------------------------------------

            successMessage?.let { message ->

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(
                modifier = Modifier.height(30.dp)
            )
        }
    }
}
