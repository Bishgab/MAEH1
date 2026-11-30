package com.example.maeh1.ui


import androidx.compose.material.icons.filled.Add
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageStudentsScreen(
    navController: NavController,
    viewModel: ManageStudentsViewModel = viewModel()
) {

    val students by viewModel.students.collectAsState()

    val totalStudents = students.size

    var search by remember { mutableStateOf("") }

    var selectedStudent by remember {
        mutableStateOf<Student?>(null)
    }

    val filteredStudents = students
        .filter {

            it.fullName.contains(search, true) ||
                    it.studentNumber.contains(search, true)

        }
        .sortedWith(
            compareBy<Student> { it.grade }
                .thenBy { it.className }
                .thenBy { it.fullName }
        )

    Scaffold(

        topBar = {

            TopAppBar(

                title = {

                    Text("Manage Students")

                },

                navigationIcon = {

                    IconButton(
                        onClick = {
                            navController.popBackStack()
                        }
                    ) {

                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = null
                        )

                    }

                }

            )

        },

        floatingActionButton = {

            FloatingActionButton(

                onClick = {

                    navController.navigate(Screen.AddStudent.route)

                }

            ) {

                Icon(
                    Icons.Default.Add,
                    contentDescription = "Add Student"
                )

            }

        }

    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                elevation = CardDefaults.cardElevation(6.dp)
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        text = "Student Statistics",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Total Students: $totalStudents",
                        style = MaterialTheme.typography.titleMedium
                    )

                }

            }

            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                label = { Text("Search student") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            )

            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {

                items(filteredStudents) { student ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp)
                            .clickable {
                                selectedStudent = student
                            }
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text(
                                student.fullName,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text("Student No: ${student.studentNumber}")
                            Text("Grade: ${student.grade}")
                            Text("Class: ${student.className}")
                            Spacer(modifier = Modifier.height(8.dp))

                            AssistChip(
                                onClick = { },
                                label = {
                                    Text("Active")
                                }
                            )

                        }

                    }

                }

            }

        }

    }

    selectedStudent?.let { student ->

        AlertDialog(

            onDismissRequest = {

                selectedStudent = null

            },

            title = {

                Text(student.fullName)

            },

            text = {

                Column {

                    Text("Student No: ${student.studentNumber}")
                    Text("Grade: ${student.grade}")
                    Text("Class: ${student.className}")
                    Text("Parent: ${student.parentName}")
                    Text("Phone: ${student.parentPhone}")
                    Text("Email: ${student.email}")

                }

            },

            confirmButton = {

                Button(

                    onClick = {

                        selectedStudent = null

                    }

                ) {

                    Text("Close")

                }

            },

            dismissButton = {

                Row {

                    IconButton(
                        onClick = {

                            viewModel.deleteStudent(student.id)

                            selectedStudent = null

                        }
                    ) {

                        Icon(Icons.Default.Delete, null)

                    }

                    IconButton(
                        onClick = {

                            selectedStudent = null

                            navController.navigate(
                                Screen.EditStudent.createRoute(student.id)
                            )

                        }
                    ) {

                        Icon(Icons.Default.Edit, null)

                    }

                }

            }

        )

    }

}