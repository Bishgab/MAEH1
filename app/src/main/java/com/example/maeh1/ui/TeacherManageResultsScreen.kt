package com.example.maeh1.ui



import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherManageResultsScreen(
    navController: NavController,
    studentId: String,
    studentName: String,
    viewModel: TeacherManageResultsViewModel =
        viewModel()
) {

    val results by
    viewModel.results.collectAsState()

    val isLoading by
    viewModel.isLoading.collectAsState()

    val error by
    viewModel.error.collectAsState()

    var showDeleteDialog by
    remember {
        mutableStateOf<TeacherResult?>(null)
    }

    LaunchedEffect(studentId) {

        viewModel.loadResults(studentId)
    }

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text("Student Results")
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
        },

        floatingActionButton = {

            FloatingActionButton(

                onClick = {

                    navController.navigate(
                        Screen.EnterResult.createRoute(
                            studentId
                        )
                    )
                }
            ) {

                Icon(
                    imageVector =
                        Icons.Default.Add,
                    contentDescription =
                        "Add Result"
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
                    .padding(16.dp)
            ) {

                Column(
                    modifier =
                        Modifier.padding(16.dp)
                ) {

                    Text(
                        text = studentName,
                        style =
                            MaterialTheme
                                .typography
                                .headlineSmall
                    )

                    Spacer(
                        modifier =
                            Modifier.height(4.dp)
                    )

                    Text(
                        text =
                            "${results.size} result(s)"
                    )
                }
            }

            error?.let { message ->

                Text(
                    text = message,
                    color =
                        MaterialTheme
                            .colorScheme
                            .error,
                    modifier =
                        Modifier.padding(16.dp)
                )
            }

            if (isLoading) {

                Box(
                    modifier =
                        Modifier.fillMaxSize(),
                    contentAlignment =
                        Alignment.Center
                ) {

                    CircularProgressIndicator()
                }

            } else if (results.isEmpty()) {

                Box(
                    modifier =
                        Modifier.fillMaxSize(),
                    contentAlignment =
                        Alignment.Center
                ) {

                    Text(
                        text =
                            "No results entered yet.",
                        style =
                            MaterialTheme
                                .typography
                                .titleMedium
                    )
                }

            } else {

                LazyColumn(
                    modifier =
                        Modifier.fillMaxSize(),

                    contentPadding =
                        PaddingValues(
                            horizontal = 12.dp,
                            vertical = 8.dp
                        )
                ) {

                    items(results) { result ->

                        TeacherResultCard(
                            result = result,
                            onDelete = {

                                showDeleteDialog =
                                    result
                            }
                        )
                    }
                }
            }
        }
    }

    showDeleteDialog?.let { result ->

        AlertDialog(

            onDismissRequest = {

                showDeleteDialog = null
            },

            title = {
                Text("Delete Result")
            },

            text = {

                Text(
                    "Delete the ${result.subject} result for $studentName?"
                )
            },

            confirmButton = {

                Button(

                    onClick = {

                        viewModel.deleteResult(
                            resultId = result.id,
                            studentId = studentId
                        )

                        showDeleteDialog = null
                    }
                ) {

                    Text("Delete")
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {

                        showDeleteDialog = null
                    }
                ) {

                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun TeacherResultCard(
    result: TeacherResult,
    onDelete: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {

        Column(
            modifier =
                Modifier.padding(16.dp)
        ) {

            Row(
                modifier =
                    Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween,
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = result.subject,
                    style =
                        MaterialTheme
                            .typography
                            .titleLarge
                )

                IconButton(
                    onClick = onDelete
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.Delete,
                        contentDescription =
                            "Delete result"
                    )
                }
            }

            Spacer(
                modifier =
                    Modifier.height(8.dp)
            )

            Text(
                "Test: ${formatTeacherMark(result.testMark)}"
            )

            Text(
                "Exam: ${formatTeacherMark(result.examMark)}"
            )

            Text(
                "Total: ${formatTeacherMark(result.totalMark)}",
                style =
                    MaterialTheme
                        .typography
                        .titleMedium
            )

            Spacer(
                modifier =
                    Modifier.height(6.dp)
            )

            Text(
                "${result.term} • ${result.year}",
                style =
                    MaterialTheme
                        .typography
                        .bodyMedium
            )
        }
    }
}

private fun formatTeacherMark(
    mark: Double
): String {

    return if (mark % 1.0 == 0.0) {

        mark.toInt().toString()

    } else {

        String.format(
            "%.1f",
            mark
        )
    }
}