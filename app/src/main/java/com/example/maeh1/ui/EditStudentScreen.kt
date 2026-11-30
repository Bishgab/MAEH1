package com.example.maeh1.ui



import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
fun EditStudentScreen(
    navController: NavController,
    studentId: String
) {

    val db = FirebaseFirestore.getInstance()

    var fullName by remember { mutableStateOf("") }
    var studentNumber by remember { mutableStateOf("") }
    var grade by remember { mutableStateOf("") }
    var className by remember { mutableStateOf("") }
    var parentName by remember { mutableStateOf("") }
    var parentPhone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }

    LaunchedEffect(studentId) {

        db.collection("Students")
            .document(studentId)
            .get()
            .addOnSuccessListener {

                fullName = it.getString("fullName") ?: ""
                studentNumber = it.getString("studentNumber") ?: ""
                grade = it.getString("grade") ?: ""
                className = it.getString("className") ?: ""
                parentName = it.getString("parentName") ?: ""
                parentPhone = it.getString("parentPhone") ?: ""
                email = it.getString("email") ?: ""

            }

    }

    Scaffold(

        topBar = {

            TopAppBar(

                title = {

                    Text("Edit Student")

                },

                navigationIcon = {

                    IconButton(
                        onClick = {
                            navController.popBackStack()
                        }
                    ) {

                        Icon(Icons.Default.ArrowBack, null)

                    }

                }

            )

        }

    ) { padding ->

        Column(

            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())

        ) {

            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("Full Name") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = studentNumber,
                onValueChange = { studentNumber = it },
                label = { Text("Student Number") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = grade,
                onValueChange = { grade = it },
                label = { Text("Grade") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = className,
                onValueChange = { className = it },
                label = { Text("Class") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = parentName,
                onValueChange = { parentName = it },
                label = { Text("Parent Name") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = parentPhone,
                onValueChange = { parentPhone = it },
                label = { Text("Parent Phone") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(20.dp))

            Button(

                modifier = Modifier.fillMaxWidth(),

                onClick = {

                    val updatedStudent = hashMapOf(

                        "fullName" to fullName,
                        "studentNumber" to studentNumber,
                        "grade" to grade,
                        "className" to className,
                        "parentName" to parentName,
                        "parentPhone" to parentPhone,
                        "email" to email

                    )

                    db.collection("Students")
                        .document(studentId)
                        .update(updatedStudent as Map<String, Any>)
                        .addOnSuccessListener {

                            navController.popBackStack()

                        }

                }

            ) {

                Text("Save Changes")

            }

        }

    }

}