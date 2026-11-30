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
fun ParentAttendanceScreen(
    navController: NavController,
    viewModel: ParentAttendanceViewModel =
        viewModel()
) {

    val student by
    viewModel.student.collectAsState()

    val attendance by
    viewModel.attendance.collectAsState()

    val isLoading by
    viewModel.isLoading.collectAsState()

    val error by
    viewModel.error.collectAsState()

    val presentCount =
        attendance.count {
            it.status.equals(
                "Present",
                ignoreCase = true
            )
        }

    val absentCount =
        attendance.count {
            it.status.equals(
                "Absent",
                ignoreCase = true
            )
        }

    val lateCount =
        attendance.count {
            it.status.equals(
                "Late",
                ignoreCase = true
            )
        }

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text("My Child's Attendance")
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
                        text = it.fullName,
                        style =
                            MaterialTheme
                                .typography
                                .headlineSmall,
                        modifier =
                            Modifier.padding(16.dp)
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

                if (attendance.isNotEmpty()) {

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
                                Modifier.padding(20.dp)
                        ) {

                            Text(
                                text =
                                    "Attendance Summary",
                                style =
                                    MaterialTheme
                                        .typography
                                        .titleLarge
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(12.dp)
                            )

                            Text(
                                "Present: $presentCount"
                            )

                            Text(
                                "Absent: $absentCount"
                            )

                            Text(
                                "Late: $lateCount"
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(8.dp)
                            )

                            Text(
                                "Total records: ${attendance.size}"
                            )
                        }
                    }
                }

                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )

                if (
                    attendance.isEmpty() &&
                    error == null
                ) {

                    Box(
                        modifier =
                            Modifier.fillMaxSize(),
                        contentAlignment =
                            Alignment.Center
                    ) {

                        Text(
                            "No attendance records available yet."
                        )
                    }

                } else {

                    LazyColumn(
                        modifier =
                            Modifier.fillMaxSize(),
                        contentPadding =
                            PaddingValues(12.dp)
                    ) {

                        items(attendance) { record ->

                            Card(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            vertical = 6.dp
                                        )
                            ) {

                                Row(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(
                                                16.dp
                                            ),
                                    horizontalArrangement =
                                        Arrangement.SpaceBetween,
                                    verticalAlignment =
                                        Alignment.CenterVertically
                                ) {

                                    Text(
                                        text =
                                            record.date,
                                        style =
                                            MaterialTheme
                                                .typography
                                                .bodyLarge
                                    )

                                    Text(
                                        text =
                                            record.status,
                                        style =
                                            MaterialTheme
                                                .typography
                                                .titleMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

