package com.example.maeh1.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
fun ParentResultsScreen(
    navController: NavController,
    viewModel: ParentResultsViewModel =
        viewModel()
) {

    val results by
    viewModel.results.collectAsState()

    val student by
    viewModel.student.collectAsState()

    val isLoading by
    viewModel.isLoading.collectAsState()

    val error by
    viewModel.error.collectAsState()

    val average =
        if (results.isNotEmpty()) {
            results
                .map { it.totalMark }
                .average()
        } else {
            0.0
        }

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text("My Child's Results")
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

        if (isLoading) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment =
                    Alignment.Center
            ) {

                CircularProgressIndicator()
            }

        } else {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {

                student?.let {

                    Text(
                        text =
                            it.fullName,
                        style =
                            MaterialTheme
                                .typography
                                .headlineSmall,
                        modifier =
                            Modifier.padding(
                                16.dp
                            )
                    )
                }

                error?.let {

                    Text(
                        text = it,
                        color =
                            MaterialTheme
                                .colorScheme
                                .error,
                        modifier =
                            Modifier.padding(
                                horizontal = 16.dp
                            )
                    )
                }

                if (results.isNotEmpty()) {

                    Card(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = 16.dp
                                )
                    ) {

                        Column(
                            modifier =
                                Modifier.padding(
                                    20.dp
                                )
                        ) {

                            Text(
                                text =
                                    "Overall Average",
                                style =
                                    MaterialTheme
                                        .typography
                                        .titleMedium
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(8.dp)
                            )

                            Text(
                                text =
                                    String.format(
                                        "%.1f%%",
                                        average
                                    ),
                                style =
                                    MaterialTheme
                                        .typography
                                        .headlineMedium
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(4.dp)
                            )

                            Text(
                                "${results.size} result(s)"
                            )
                        }
                    }
                }

                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )

                if (
                    !isLoading &&
                    results.isEmpty() &&
                    error == null
                ) {

                    Box(
                        modifier =
                            Modifier.fillMaxSize(),
                        contentAlignment =
                            Alignment.Center
                    ) {

                        Text(
                            "No results available yet."
                        )
                    }

                } else {

                    LazyColumn(
                        modifier =
                            Modifier.fillMaxSize(),

                        contentPadding =
                            PaddingValues(12.dp)
                    ) {

                        items(results) { result ->

                            ParentResultCard(
                                result = result
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ParentResultCard(
    result: Result
) {

    Card(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    vertical = 6.dp
                )
    ) {

        Column(
            modifier =
                Modifier.padding(16.dp)
        ) {

            Text(
                text =
                    result.subject,
                style =
                    MaterialTheme
                        .typography
                        .titleLarge
            )

            Spacer(
                modifier =
                    Modifier.height(8.dp)
            )

            Text(
                "Test: ${formatParentMark(result.testMark)}"
            )

            Text(
                "Exam: ${formatParentMark(result.examMark)}"
            )

            Text(
                text =
                    "Total: ${formatParentMark(result.totalMark)}",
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
                text =
                    "${result.term} • ${result.year}",
                style =
                    MaterialTheme
                        .typography
                        .bodyMedium
            )
        }
    }
}

private fun formatParentMark(
    mark: Double
): String {

    return if (mark % 1.0 == 0.0) {
        mark.toInt().toString()
    } else {
        String.format("%.1f", mark)
    }
}

