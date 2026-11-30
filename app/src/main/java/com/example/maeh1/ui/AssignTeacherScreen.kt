package com.example.maeh1.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssignTeacherScreen(
    navController: NavController,
    viewModel: AssignTeacherViewModel = viewModel()
) {

    val students by viewModel.students.collectAsState()
    val teachers by viewModel.teachers.collectAsState()

    var selectedStudent by remember {
        mutableStateOf<Student?>(null)
    }

    var selectedTeacher by remember {
        mutableStateOf<Teacher?>(null)
    }

    var teacherMenuExpanded by remember {
        mutableStateOf(false)
    }

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text("Assign Teachers")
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

        if (students.isEmpty()) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {

                CircularProgressIndicator()
            }

        } else {

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),

                contentPadding = PaddingValues(12.dp)
            ) {

                items(students) { student ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text(
                                text = student.fullName,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Spacer(
                                modifier = Modifier.height(4.dp)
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
                                modifier = Modifier.height(12.dp)
                            )

                            Button(
                                onClick = {

                                    selectedStudent = student

                                    selectedTeacher =
                                        teachers.find {
                                            it.id == student.teacherId
                                        }

                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {

                                Text(
                                    if (student.teacherId.isBlank()) {
                                        "Assign Teacher"
                                    } else {
                                        "Change Teacher"
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        /*
         * ASSIGN TEACHER DIALOG
         */

        selectedStudent?.let { student ->

            AlertDialog(

                onDismissRequest = {

                    selectedStudent = null
                    selectedTeacher = null
                    teacherMenuExpanded = false
                },

                title = {

                    Text("Assign Teacher")
                },

                text = {

                    Column {

                        Text(
                            text =
                                "Student: ${student.fullName}"
                        )

                        Spacer(
                            modifier = Modifier.height(16.dp)
                        )

                        ExposedDropdownMenuBox(

                            expanded =
                                teacherMenuExpanded,

                            onExpandedChange = {

                                teacherMenuExpanded =
                                    !teacherMenuExpanded
                            }
                        ) {

                            OutlinedTextField(

                                value =
                                    selectedTeacher
                                        ?.fullName
                                        ?: "",

                                onValueChange = {},

                                readOnly = true,

                                label = {
                                    Text("Select Teacher")
                                },

                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .menuAnchor()
                            )

                            ExposedDropdownMenu(

                                expanded =
                                    teacherMenuExpanded,

                                onDismissRequest = {

                                    teacherMenuExpanded =
                                        false
                                }
                            ) {

                                teachers.forEach { teacher ->

                                    DropdownMenuItem(

                                        text = {

                                            Column {

                                                Text(
                                                    text =
                                                        teacher.fullName
                                                )

                                                if (
                                                    teacher.subject
                                                        .isNotBlank()
                                                ) {

                                                    Text(
                                                        text =
                                                            "${teacher.subject} • ${teacher.grade} ${teacher.className}",

                                                        style =
                                                            MaterialTheme
                                                                .typography
                                                                .bodySmall
                                                    )
                                                }
                                            }
                                        },

                                        onClick = {

                                            selectedTeacher =
                                                teacher

                                            teacherMenuExpanded =
                                                false
                                        }
                                    )
                                }
                            }
                        }
                    }
                },

                confirmButton = {

                    Button(

                        onClick = {

                            val teacher =
                                selectedTeacher

                            if (teacher != null) {

                                viewModel.assignTeacher(
                                    studentId =
                                        student.id,

                                    teacherId =
                                        teacher.id
                                )

                                selectedStudent = null
                                selectedTeacher = null
                                teacherMenuExpanded = false
                            }
                        },

                        enabled =
                            selectedTeacher != null
                    ) {

                        Text("Assign")
                    }
                },

                dismissButton = {

                    TextButton(

                        onClick = {

                            selectedStudent = null
                            selectedTeacher = null
                            teacherMenuExpanded = false
                        }
                    ) {

                        Text("Cancel")
                    }
                }
            )
        }
    }
}