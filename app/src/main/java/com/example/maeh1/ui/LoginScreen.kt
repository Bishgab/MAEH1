package com.example.maeh1.ui

import android.app.Activity
import android.util.Log
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

import com.example.maeh1.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(navController: NavController) {


    var loginType by remember {
        mutableStateOf("Student")
    }

    var registrationNumber by remember {
        mutableStateOf("")
    }

    var email by remember {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    var isLoading by remember {
        mutableStateOf(false)
    }

    var loginTypeExpanded by remember {
        mutableStateOf(false)
    }

    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()

// ---------------------------------------------------------
// PRESSING THE PHONE BACK BUTTON ON LOGIN CLOSES THE APP
// ---------------------------------------------------------

    val context = LocalContext.current

    BackHandler {
        (context as? Activity)?.finish()
    }

// ---------------------------------------------------------
// LOGIN SCREEN
// ---------------------------------------------------------

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {

        // -----------------------------------------------------
        // SCHOOL LOGO
        // -----------------------------------------------------

        Spacer(
            modifier = Modifier.height(30.dp)
        )

        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "App Logo",
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .padding(bottom = 20.dp),
            contentScale = ContentScale.Fit
        )

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        // -----------------------------------------------------
        // ACCOUNT TYPE
        // -----------------------------------------------------

        ExposedDropdownMenuBox(
            expanded = loginTypeExpanded,
            onExpandedChange = {
                loginTypeExpanded = !loginTypeExpanded
            },
            modifier = Modifier.fillMaxWidth()
        ) {

            OutlinedTextField(
                value = loginType,
                onValueChange = {},
                readOnly = true,
                label = {
                    Text("Login As")
                },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = loginTypeExpanded
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )

            ExposedDropdownMenu(
                expanded = loginTypeExpanded,
                onDismissRequest = {
                    loginTypeExpanded = false
                }
            ) {

                DropdownMenuItem(
                    text = {
                        Text("Student")
                    },
                    onClick = {
                        loginType = "Student"
                        loginTypeExpanded = false
                        errorMessage = null
                    }
                )

                DropdownMenuItem(
                    text = {
                        Text("Parent")
                    },
                    onClick = {
                        loginType = "Parent"
                        loginTypeExpanded = false
                        errorMessage = null
                    }
                )

                DropdownMenuItem(
                    text = {
                        Text("Teacher")
                    },
                    onClick = {
                        loginType = "Teacher"
                        loginTypeExpanded = false
                        errorMessage = null
                    }
                )

                DropdownMenuItem(
                    text = {
                        Text("Administrator")
                    },
                    onClick = {
                        loginType = "Administrator"
                        loginTypeExpanded = false
                        errorMessage = null
                    }
                )
                DropdownMenuItem(
                    text = {
                        Text("Accountant")
                    },
                    onClick = {
                        loginType = "Accountant"
                        loginTypeExpanded = false
                        errorMessage = null
                    }
                )
            }
        }

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        // -----------------------------------------------------
        // STUDENT LOGIN
        // -----------------------------------------------------

        if (loginType == "Student") {

            TextField(
                value = registrationNumber,
                onValueChange = {
                    registrationNumber = it
                },
                label = {
                    Text("Registration Number")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

        } else {

            // -------------------------------------------------
            // PARENT / TEACHER / ADMIN LOGIN
            // -------------------------------------------------

            TextField(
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
        }

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        // -----------------------------------------------------
        // PASSWORD
        // -----------------------------------------------------

        TextField(
            value = password,
            onValueChange = {
                password = it
            },
            label = {
                Text("Password")
            },
            visualTransformation =
                PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        // -----------------------------------------------------
        // LOGIN BUTTON
        // -----------------------------------------------------

        Button(
            onClick = {

                errorMessage = null

                // ---------------------------------------------
                // VALIDATION
                // ---------------------------------------------

                if (loginType == "Student") {

                    if (registrationNumber.isBlank()) {

                        errorMessage =
                            "Please enter your registration number."

                        return@Button
                    }

                } else {

                    if (email.isBlank()) {

                        errorMessage =
                            "Please enter your email."

                        return@Button
                    }
                }

                if (password.isBlank()) {

                    errorMessage =
                        "Please enter your password."

                    return@Button
                }

                isLoading = true

                // ---------------------------------------------
                // STUDENT LOGIN
                // ---------------------------------------------

                if (loginType == "Student") {

                    db.collection("StudentLogin")
                        .document(registrationNumber.trim())
                        .get()
                        .addOnSuccessListener { document ->

                            if (!document.exists()) {

                                isLoading = false

                                errorMessage =
                                    "Registration number not found."

                                return@addOnSuccessListener
                            }

                            val studentEmail =
                                document.getString("email")
                                    ?.trim()

                            if (studentEmail.isNullOrBlank()) {

                                isLoading = false

                                errorMessage =
                                    "Student account has not been configured for login."

                                return@addOnSuccessListener
                            }

                            auth.signInWithEmailAndPassword(
                                studentEmail,
                                password
                            )
                                .addOnCompleteListener { task ->

                                    isLoading = false

                                    if (task.isSuccessful) {

                                        navController.navigate(
                                            Screen.StudentDashboard.route
                                        ) {

                                            popUpTo(
                                                Screen.Login.route
                                            ) {
                                                inclusive = true
                                            }

                                            launchSingleTop = true
                                        }

                                    } else {

                                        errorMessage =
                                            task.exception
                                                ?.localizedMessage
                                                ?: "Student login failed."
                                    }
                                }
                        }
                        .addOnFailureListener { exception ->

                            isLoading = false

                            Log.e(
                                "LOGIN_DEBUG",
                                "Failed to find student login record",
                                exception
                            )

                            errorMessage =
                                "Failed to find student account."
                        }
                }  else {

                    // -----------------------------------------
                    // PARENT / TEACHER / ADMIN LOGIN
                    // -----------------------------------------

                    auth.signInWithEmailAndPassword(
                        email.trim(),
                        password
                    )
                        .addOnCompleteListener { task ->

                            isLoading = false

                            if (task.isSuccessful) {

                                val currentUser =
                                    auth.currentUser

                                if (currentUser == null) {

                                    errorMessage =
                                        "Unable to get user information."

                                    return@addOnCompleteListener
                                }

                                val uid =
                                    currentUser.uid

                                // ---------------------------------
                                // GET USER ROLE FROM FIRESTORE
                                // ---------------------------------

                                db.collection("Users")
                                    .document(uid)
                                    .get()
                                    .addOnSuccessListener { document ->

                                        val role =
                                            document.getString("role")

                                        Log.d(
                                            "LOGIN_DEBUG",
                                            "UID = $uid"
                                        )

                                        Log.d(
                                            "LOGIN_DEBUG",
                                            "Role = $role"
                                        )

                                        Log.d(
                                            "LOGIN_DEBUG",
                                            "Document exists = ${document.exists()}"
                                        )

                                        // ---------------------------------
                                        // NAVIGATE ACCORDING TO ROLE
                                        // ---------------------------------

                                        when (role) {

                                            // STUDENT
                                            "student" -> {

                                                navController.navigate(
                                                    Screen.StudentDashboard.route
                                                ) {

                                                    popUpTo(
                                                        Screen.Login.route
                                                    ) {
                                                        inclusive = true
                                                    }

                                                    launchSingleTop = true
                                                }
                                            }

                                            // TEACHER
                                            "teacher" -> {

                                                navController.navigate(
                                                    Screen.TeacherDashboard.route
                                                ) {

                                                    popUpTo(
                                                        Screen.Login.route
                                                    ) {
                                                        inclusive = true
                                                    }

                                                    launchSingleTop = true
                                                }
                                            }

                                            // PARENT
                                            "parent" -> {

                                                navController.navigate(
                                                    Screen.ParentDashboard.route
                                                ) {

                                                    popUpTo(
                                                        Screen.Login.route
                                                    ) {
                                                        inclusive = true
                                                    }

                                                    launchSingleTop = true
                                                }
                                            }

                                            // ADMIN
                                            "admin" -> {

                                                navController.navigate(
                                                    Screen.AdminDashboard.route
                                                ) {

                                                    popUpTo(
                                                        Screen.Login.route
                                                    ) {
                                                        inclusive = true
                                                    }

                                                    launchSingleTop = true
                                                }
                                            }
                                            "accountant" -> {

                                                navController.navigate(
                                                    Screen.AccountantDashboard.route
                                                ) {

                                                    popUpTo(
                                                        Screen.Login.route
                                                    ) {
                                                        inclusive = true
                                                    }

                                                    launchSingleTop = true
                                                }
                                            }
                                            // UNKNOWN ROLE
                                            else -> {

                                                errorMessage =
                                                    "User role not found."
                                            }
                                        }
                                    }
                                    .addOnFailureListener { exception ->

                                        Log.e(
                                            "LOGIN_DEBUG",
                                            "Failed to read user role",
                                            exception
                                        )

                                        errorMessage =
                                            "Failed to read user role."
                                    }

                            } else {

                                errorMessage =
                                    task.exception
                                        ?.localizedMessage
                                        ?: "Login failed."
                            }
                        }
                }
            },

            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
                .height(48.dp),

            enabled = !isLoading

        ) {

            if (isLoading) {

                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )

                Spacer(
                    modifier = Modifier.width(8.dp)
                )

                Text("Logging in...")

            } else {

                Text("Login")
            }
        }

        // -----------------------------------------------------
        // ERROR MESSAGE
        // -----------------------------------------------------

        errorMessage?.let { message ->

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = message,
                color = MaterialTheme.colorScheme.error
            )
        }

        // -----------------------------------------------------
        // SIGN UP
        // -----------------------------------------------------

        if (loginType == "Parent") {

            TextButton(
                onClick = {
                    navController.navigate(
                        Screen.Signup.route
                    )
                }
            ) {

                Text(
                    "Don't have an account? Sign up"
                )
            }
        }
    }


}


