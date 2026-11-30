package com.example.maeh1.ui

import androidx.compose.material.icons.filled.Edit
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageTeachersScreen(
    navController: NavController,
    viewModel: ManageTeachersViewModel = viewModel()
) {

    val teachers by viewModel.teachers.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    var search by remember {
        mutableStateOf("")
    }

    var selectedTeacher by remember {
        mutableStateOf<Teacher?>(null)
    }

    val filteredTeachers =
        teachers.filter { teacher ->

            teacher.fullName.contains(
                search,
                ignoreCase = true
            ) ||

                    teacher.email.contains(
                        search,
                        ignoreCase = true
                    ) ||

                    teacher.subject.contains(
                        search,
                        ignoreCase = true
                    )
        }

    Scaffold(

        floatingActionButton = {

            FloatingActionButton(
                onClick = {
                    navController.navigate(
                        Screen.AddTeacher.route
                    )
                }
            ) {

                Text("+")
            }
        },

        topBar = {

            TopAppBar(

                title = {
                    Text("Manage Teachers")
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
        ) {

            OutlinedTextField(

                value = search,

                onValueChange = {
                    search = it
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),

                label = {
                    Text("Search teacher")
                },

                leadingIcon = {

                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null
                    )
                },

                singleLine = true
            )

            if (isLoading) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {

                    CircularProgressIndicator()
                }

            } else if (error != null) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = error ?: "Error",
                        color = MaterialTheme.colorScheme.error
                    )
                }

            } else if (filteredTeachers.isEmpty()) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {

                    Column(
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.Person,
                            contentDescription = null,
                            modifier = Modifier.size(60.dp)
                        )

                        Spacer(
                            modifier = Modifier.height(12.dp)
                        )

                        Text(
                            text = "No teachers found.",
                            style =
                                MaterialTheme.typography.titleMedium
                        )
                    }
                }

            } else {

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding =
                        PaddingValues(12.dp)
                ) {

                    items(filteredTeachers) { teacher ->

                        Card(

                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clickable {

                                    selectedTeacher =
                                        teacher
                                }
                        ) {

                            Column(
                                modifier =
                                    Modifier.padding(16.dp)
                            ) {

                                Text(
                                    text = teacher.fullName,
                                    style =
                                        MaterialTheme
                                            .typography
                                            .titleMedium
                                )

                                Spacer(
                                    modifier =
                                        Modifier.height(4.dp)
                                )

                                Text(
                                    "Email: ${teacher.email}"
                                )

                                Text(
                                    "Phone: ${teacher.phone}"
                                )

                                Text(
                                    "Subject: ${teacher.subject}"
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    selectedTeacher?.let { teacher ->

        AlertDialog(

            onDismissRequest = {
                selectedTeacher = null
            },

            title = {
                Text(teacher.fullName)
                Text("Grade: ${teacher.grade}")
                Text("Class: ${teacher.className}")
            },

            text = {

                Column {

                    Text(
                        "Email: ${teacher.email}"
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    Text(
                        "Phone: ${teacher.phone}"
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    Text(
                        "Subject: ${teacher.subject}"
                    )
                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    Text("Grade: ${teacher.grade}")

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    Text("Class: ${teacher.className}")
                }
            },

            confirmButton = {

                Button(
                    onClick = {
                        selectedTeacher = null
                    }
                ) {

                    Text("Close")
                }
            },

            dismissButton = {

                Row {

                    IconButton(
                        onClick = {

                            selectedTeacher = null

                            navController.navigate(
                                Screen.EditTeacher.createRoute(
                                    teacher.id
                                )
                            )
                        }
                    ) {

                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit teacher"
                        )
                    }

                    IconButton(
                        onClick = {

                            viewModel.deleteTeacher(
                                teacher.id
                            )

                            selectedTeacher = null
                        }
                    ) {

                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete teacher"
                        )
                    }
                }
            }
        )
    }
}