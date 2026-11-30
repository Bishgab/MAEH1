package com.example.maeh1.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentChildScreen(
    navController: NavController,
    viewModel: ParentChildViewModel =
        viewModel()
) {

    val children by
    viewModel.children.collectAsState()

    val isLoading by
    viewModel.isLoading.collectAsState()

    val error by
    viewModel.error.collectAsState()

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text("My Child")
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

            children.isEmpty() -> {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment =
                        Alignment.Center
                ) {

                    Text(
                        text =
                            "No child has been linked to this parent account.",
                        style =
                            MaterialTheme
                                .typography
                                .titleMedium
                    )
                }
            }

            else -> {

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),

                    contentPadding =
                        PaddingValues(12.dp)
                ) {

                    items(children) { student ->

                        Card(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        vertical = 8.dp
                                    )
                        ) {

                            Column(
                                modifier =
                                    Modifier.padding(20.dp)
                            ) {

                                Row(
                                    verticalAlignment =
                                        Alignment.CenterVertically
                                ) {

                                    Icon(
                                        imageVector =
                                            Icons.Default.Person,
                                        contentDescription =
                                            null,
                                        modifier =
                                            Modifier.size(
                                                50.dp
                                            )
                                    )

                                    Spacer(
                                        modifier =
                                            Modifier.width(
                                                16.dp
                                            )
                                    )

                                    Column {

                                        Text(
                                            text =
                                                student.fullName,
                                            style =
                                                MaterialTheme
                                                    .typography
                                                    .headlineSmall
                                        )

                                        Text(
                                            text =
                                                "Student No: ${student.studentNumber}"
                                        )
                                    }
                                }

                                Spacer(
                                    modifier =
                                        Modifier.height(
                                            16.dp
                                        )
                                )

                                HorizontalDivider()

                                Spacer(
                                    modifier =
                                        Modifier.height(
                                            16.dp
                                        )
                                )

                                Text(
                                    "Grade: ${student.grade}"
                                )

                                Spacer(
                                    modifier =
                                        Modifier.height(6.dp)
                                )

                                Text(
                                    "Class: ${student.className}"
                                )

                                Spacer(
                                    modifier =
                                        Modifier.height(6.dp)
                                )

                                Text(
                                    "Parent: ${student.parentName}"
                                )

                                Spacer(
                                    modifier =
                                        Modifier.height(6.dp)
                                )

                                Text(
                                    "Email: ${student.email}"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

