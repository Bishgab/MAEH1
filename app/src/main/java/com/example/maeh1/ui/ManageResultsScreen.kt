package com.example.maeh1.ui

import androidx.compose.material.icons.filled.Edit
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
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
fun ManageResultsScreen(
    navController: NavController,
    viewModel: AdminResultsViewModel = viewModel()
) {

    val results by viewModel.results.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    var search by remember {
        mutableStateOf("")
    }

    var selectedResult by remember {
        mutableStateOf<Result?>(null)
    }

    val filteredResults =
        results.filter { result ->

            result.subject.contains(search, ignoreCase = true) ||
                    result.studentId.contains(
                        search,
                        ignoreCase = true
                    ) ||
                    result.term.contains(
                        search,
                        ignoreCase = true
                    ) ||
                    result.year.contains(
                        search,
                        ignoreCase = true
                    )
        }

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text("Manage Results")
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
                    Text("Search results")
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

            } else if (filteredResults.isEmpty()) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {

                    Text("No results found.")
                }

            } else {

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        12.dp
                    )
                ) {

                    items(filteredResults) { result ->

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clickable {

                                    selectedResult = result
                                }
                        ) {

                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {

                                Text(
                                    text = result.subject,
                                    style = MaterialTheme
                                        .typography
                                        .titleMedium
                                )

                                Spacer(
                                    modifier =
                                        Modifier.height(6.dp)
                                )

                                Text(
                                    "Student ID: ${result.studentId}"
                                )

                                Text(
                                    "Test: ${formatAdminMark(result.testMark)}"
                                )

                                Text(
                                    "Exam: ${formatAdminMark(result.examMark)}"
                                )

                                Text(
                                    "Total: ${formatAdminMark(result.totalMark)}"
                                )

                                Text(
                                    "${result.term} • ${result.year}"
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    selectedResult?.let { result ->

        AlertDialog(

            onDismissRequest = {
                selectedResult = null
            },

            title = {
                Text(result.subject)
            },

            text = {

                Column {

                    Text(
                        "Student ID: ${result.studentId}"
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    Text(
                        "Test: ${formatAdminMark(result.testMark)}"
                    )

                    Text(
                        "Exam: ${formatAdminMark(result.examMark)}"
                    )

                    Text(
                        "Total: ${formatAdminMark(result.totalMark)}"
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    Text(
                        "${result.term} • ${result.year}"
                    )
                }
            },

            confirmButton = {

                Button(
                    onClick = {
                        selectedResult = null
                    }
                ) {

                    Text("Close")
                }
            },

            dismissButton = {

                Row {

                    IconButton(
                        onClick = {

                            selectedResult = null

                            navController.navigate(
                                Screen.EditResult.createRoute(result.id)
                            )
                        }
                    ) {

                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit result"
                        )
                    }

                    IconButton(
                        onClick = {

                            viewModel.deleteResult(result.id)

                            selectedResult = null
                        }
                    ) {

                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete result"
                        )
                    }
                }
            }
        )
    }
}

private fun formatAdminMark(
    mark: Double
): String {

    return if (mark % 1.0 == 0.0) {
        mark.toInt().toString()
    } else {
        String.format("%.1f", mark)
    }
}