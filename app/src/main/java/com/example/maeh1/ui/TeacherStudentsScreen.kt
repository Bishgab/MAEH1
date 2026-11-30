package com.example.maeh1.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherStudentsScreen(
    navController: NavController,
    viewModel: TeacherStudentsViewModel = viewModel()
) {

    val students by
    viewModel.students.collectAsState()

    val isLoading by
    viewModel.isLoading.collectAsState()

    val error by
    viewModel.error.collectAsState()

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text("My Students")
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

        when {

            isLoading -> {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment =
                        Alignment.Center
                ) {

                    CircularProgressIndicator()
                }
            }

            error != null -> {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment =
                        Alignment.Center
                ) {

                    Text(
                        text = error!!,
                        color =
                            MaterialTheme
                                .colorScheme
                                .error
                    )
                }
            }

            students.isEmpty() -> {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment =
                        Alignment.Center
                ) {

                    Column(
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.Person,
                            contentDescription =
                                null,
                            modifier =
                                Modifier.size(60.dp)
                        )

                        Spacer(
                            modifier =
                                Modifier.height(12.dp)
                        )

                        Text(
                            text =
                                "No students found.",
                            style =
                                MaterialTheme
                                    .typography
                                    .titleMedium
                        )
                    }
                }
            }

            else -> {

                LazyColumn(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(padding),

                    contentPadding =
                        PaddingValues(12.dp)
                ) {

                    item {

                        Text(
                            text =
                                "${students.size} student(s)",
                            style =
                                MaterialTheme
                                    .typography
                                    .titleMedium,

                            modifier =
                                Modifier.padding(
                                    8.dp
                                )
                        )
                    }

                    items(students) { student ->
                        StudentCard(
                            student = student,
                            onClick = {

                                navController.navigate(
                                    Screen.TeacherManageResults.createRoute(
                                        student.id,
                                        student.fullName
                                    )
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}
@Composable
private fun StudentCard(
    student: Student,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable {
                onClick()
            }
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = student.fullName,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(
                modifier = Modifier.height(6.dp)
            )

            Text(
                text = "Student No: ${student.studentNumber}"
            )

            Text(
                text = "Grade: ${student.grade}"
            )

            Text(
                text = "Class: ${student.className}"
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = "Tap to enter result",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}