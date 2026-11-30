package com.example.maeh1.ui


import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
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
fun AddAccountantScreen(
    navController: NavController
) {

    val context = LocalContext.current

    var fullName by remember {
        mutableStateOf("")
    }

    var email by remember {
        mutableStateOf("")
    }

    var phone by remember {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var loading by remember {
        mutableStateOf(false)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    var successMessage by remember {
        mutableStateOf<String?>(null)
    }

    val db = FirebaseFirestore.getInstance()

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text("Add Accountant")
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
                .verticalScroll(
                    rememberScrollState()
                )

        ) {

            Icon(
                imageVector = Icons.Default.AccountBalance,
                contentDescription = null,
                modifier = Modifier
                    .size(70.dp)
                    .padding(bottom = 10.dp)
            )

            Text(
                text = "Create Accountant Account",
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            // FULL NAME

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

            // EMAIL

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

            // PHONE

            OutlinedTextField(
                value = phone,
                onValueChange = {
                    phone = it
                },
                label = {
                    Text("Phone Number")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            // PASSWORD

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                },
                label = {
                    Text("Temporary Password")
                },
                visualTransformation =
                    PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(
                modifier = Modifier.height(6.dp)
            )

            Text(
                text = "The accountant will use this email and password to log in.",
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

                    // -----------------------------
                    // VALIDATION
                    // -----------------------------

                    when {

                        fullName.isBlank() -> {

                            errorMessage =
                                "Please enter the accountant's full name."

                            return@Button
                        }

                        email.isBlank() -> {

                            errorMessage =
                                "Please enter the accountant's email."

                            return@Button
                        }

                        !android.util.Patterns.EMAIL_ADDRESS
                            .matcher(email.trim())
                            .matches() -> {

                            errorMessage =
                                "Please enter a valid email address."

                            return@Button
                        }

                        phone.isBlank() -> {

                            errorMessage =
                                "Please enter the accountant's phone number."

                            return@Button
                        }

                        password.length < 6 -> {

                            errorMessage =
                                "Password must be at least 6 characters."

                            return@Button
                        }
                    }

                    loading = true

                    try {

                        // ---------------------------------------
                        // CREATE SECONDARY FIREBASE APP
                        // ---------------------------------------

                        val secondaryApp = try {

                            FirebaseApp.getInstance(
                                "AccountantRegistrationApp"
                            )

                        } catch (e: IllegalStateException) {

                            val options =
                                FirebaseApp
                                    .getInstance()
                                    .options

                            FirebaseApp.initializeApp(
                                context,
                                options,
                                "AccountantRegistrationApp"
                            )
                                ?: throw IllegalStateException(
                                    "Could not initialize secondary Firebase app."
                                )
                        }

                        val secondaryAuth =
                            FirebaseAuth.getInstance(
                                secondaryApp
                            )

                        // ---------------------------------------
                        // CREATE FIREBASE AUTH ACCOUNT
                        // ---------------------------------------

                        secondaryAuth
                            .createUserWithEmailAndPassword(
                                email.trim(),
                                password
                            )
                            .addOnSuccessListener { result ->

                                val accountantUid =
                                    result.user?.uid

                                if (accountantUid == null) {

                                    loading = false

                                    errorMessage =
                                        "Account created but no user ID was returned."

                                    return@addOnSuccessListener
                                }

                                // ---------------------------------
                                // ACCOUNTANT FIRESTORE DATA
                                // ---------------------------------

                                val accountant =
                                    hashMapOf(

                                        "fullName" to
                                                fullName.trim(),

                                        "email" to
                                                email.trim(),

                                        "phone" to
                                                phone.trim(),

                                        "role" to
                                                "accountant"
                                    )

                                // ---------------------------------
                                // USERS ROLE DOCUMENT
                                // ---------------------------------

                                val user =
                                    hashMapOf(

                                        "role" to
                                                "accountant",

                                        "email" to
                                                email.trim(),

                                        "fullName" to
                                                fullName.trim()
                                    )

                                // ---------------------------------
                                // SAVE ACCOUNTANT
                                // ---------------------------------

                                db.collection("Accountants")
                                    .document(accountantUid)
                                    .set(accountant)
                                    .addOnSuccessListener {

                                        // -----------------------------
                                        // SAVE USER ROLE
                                        // -----------------------------

                                        db.collection("Users")
                                            .document(accountantUid)
                                            .set(user)
                                            .addOnSuccessListener {

                                                // Sign out ONLY the
                                                // secondary account.

                                                secondaryAuth.signOut()

                                                loading = false

                                                successMessage =
                                                    "Accountant created successfully."

                                                // Return to Manage
                                                // Accountants screen.

                                                navController.popBackStack()
                                            }
                                            .addOnFailureListener { exception ->

                                                loading = false

                                                errorMessage =
                                                    exception.localizedMessage
                                                        ?: "Accountant created but failed to save user role."
                                            }
                                    }
                                    .addOnFailureListener { exception ->

                                        loading = false

                                        errorMessage =
                                            exception.localizedMessage
                                                ?: "Failed to save accountant information."
                                    }
                            }
                            .addOnFailureListener { exception ->

                                loading = false

                                errorMessage =
                                    exception.localizedMessage
                                        ?: "Failed to create accountant account."
                            }

                    } catch (exception: Exception) {

                        loading = false

                        errorMessage =
                            exception.localizedMessage
                                ?: "Failed to create accountant account."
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

                    Text("Creating Accountant...")

                } else {

                    Text("Create Accountant")
                }
            }

            // -----------------------------------------
            // ERROR
            // -----------------------------------------

            errorMessage?.let { message ->

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error
                )
            }

            // -----------------------------------------
            // SUCCESS
            // -----------------------------------------

            successMessage?.let { message ->

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}