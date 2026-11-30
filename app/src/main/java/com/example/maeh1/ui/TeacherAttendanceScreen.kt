package com.example.maeh1.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import java.text.SimpleDateFormat
import java.util.Date
import androidx.compose.ui.platform.LocalConfiguration

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherAttendanceScreen(
    navController: NavController,
    viewModel: TeacherAttendanceViewModel =
        viewModel()
) {

    val students by
    viewModel.students.collectAsState()

    val attendance by
    viewModel.attendance.collectAsState()

    val isLoading by
    viewModel.isLoading.collectAsState()

    val error by
    viewModel.error.collectAsState()

    var selectedStudent by
    remember {
        mutableStateOf<Student?>(null)
    }

    var selectedStatus by
    remember {
        mutableStateOf("")
    }

    var showDialog by
    remember {
        mutableStateOf(false)
    }

    val locale = LocalConfiguration.current.locales[0]
    val today = remember(locale) {
        SimpleDateFormat("yyyy-MM-dd", locale).format(Date())
    }

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text("Attendance")
                },

                navigationIcon = {

                    IconButton(
                        onClick = {
                            navController.popBackStack()
                        }
                    ) {

                        Icon(
                            imageVector =
                                Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription =
                                "Back"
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

            Text(
                text = "Date: $today",
                style =
                    MaterialTheme
                        .typography
                        .titleMedium,
                modifier =
                    Modifier.padding(16.dp)
            )

            error?.let { message ->

                Text(
                    text = message,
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

            if (isLoading && students.isEmpty()) {

                Box(
                    modifier =
                        Modifier.fillMaxSize(),
                    contentAlignment =
                        Alignment.Center
                ) {

                    CircularProgressIndicator()
                }

            } else if (students.isEmpty()) {

                Box(
                    modifier =
                        Modifier.fillMaxSize(),
                    contentAlignment =
                        Alignment.Center
                ) {

                    Text(
                        "No students have been assigned to you yet."
                    )
                }

            } else {

                LazyColumn(
                    modifier =
                        Modifier.fillMaxSize(),
                    contentPadding =
                        PaddingValues(12.dp)
                ) {

                    items(students) { student ->

                        val studentAttendance =
                            attendance.filter {
                                it.studentId ==
                                        student.id
                            }

                        Card(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        vertical = 6.dp
                                    )
                                    .clickable {

                                        selectedStudent =
                                            student

                                        viewModel
                                            .loadAttendance(
                                                student.id
                                            )
                                    }
                        ) {

                            Column(
                                modifier =
                                    Modifier.padding(
                                        16.dp
                                    )
                            ) {

                                Text(
                                    text =
                                        student.fullName,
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
                                    "Student No: ${student.studentNumber}"
                                )

                                Text(
                                    "${student.grade} • ${student.className}"
                                )

                                Spacer(
                                    modifier =
                                        Modifier.height(12.dp)
                                )

                                Row(
                                    modifier =
                                        Modifier.fillMaxWidth(),
                                    horizontalArrangement =
                                        Arrangement.spacedBy(
                                            8.dp
                                        )
                                ) {

                                    Button(
                                        onClick = {

                                            selectedStudent =
                                                student

                                            selectedStatus =
                                                "Present"

                                            showDialog =
                                                true
                                        },
                                        modifier =
                                            Modifier.weight(
                                                1f
                                            )
                                    ) {

                                        Text("Present")
                                    }

                                    Button(
                                        onClick = {

                                            selectedStudent =
                                                student

                                            selectedStatus =
                                                "Absent"

                                            showDialog =
                                                true
                                        },
                                        modifier =
                                            Modifier.weight(
                                                1f
                                            )
                                    ) {

                                        Text("Absent")
                                    }

                                    Button(
                                        onClick = {

                                            selectedStudent =
                                                student

                                            selectedStatus =
                                                "Late"

                                            showDialog =
                                                true
                                        },
                                        modifier =
                                            Modifier.weight(
                                                1f
                                            )
                                    ) {

                                        Text("Late")
                                    }
                                }

                                if (
                                    studentAttendance
                                        .isNotEmpty()
                                ) {

                                    Spacer(
                                        modifier =
                                            Modifier.height(
                                                12.dp
                                            )
                                    )

                                    Text(
                                        text =
                                            "Attendance records: ${studentAttendance.size}",
                                        style =
                                            MaterialTheme
                                                .typography
                                                .bodyMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    /*
     * ATTENDANCE HISTORY DIALOG
     */

    selectedStudent?.let { student ->

        if (!showDialog) {

            AlertDialog(

                onDismissRequest = {

                    selectedStudent = null
                },

                title = {

                    Text(
                        "${student.fullName} Attendance"
                    )
                },

                text = {

                    if (isLoading) {

                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .height(100.dp),
                            contentAlignment =
                                Alignment.Center
                        ) {

                            CircularProgressIndicator()
                        }

                    } else if (
                        attendance.isEmpty()
                    ) {

                        Text(
                            "No attendance records found."
                        )

                    } else {

                        Column {

                            attendance.forEach { record ->

                                Text(
                                    text =
                                        "${record.date} — ${record.status}",
                                    style =
                                        MaterialTheme
                                            .typography
                                            .bodyLarge
                                )

                                Spacer(
                                    modifier =
                                        Modifier.height(
                                            6.dp
                                        )
                                )
                            }
                        }
                    }
                },

                confirmButton = {

                    TextButton(
                        onClick = {

                            selectedStudent = null
                        }
                    ) {

                        Text("Close")
                    }
                }
            )
        }
    }

    /*
     * MARK ATTENDANCE CONFIRMATION
     */

    if (
        showDialog &&
        selectedStudent != null
    ) {

        AlertDialog(

            onDismissRequest = {

                showDialog = false
            },

            title = {

                Text("Confirm Attendance")
            },

            text = {

                Text(
                    "${selectedStudent!!.fullName} will be marked $selectedStatus."
                )
            },

            confirmButton = {

                Button(

                    onClick = {

                        viewModel.markAttendance(
                            student =
                                selectedStudent!!,
                            date = today,
                            status =
                                selectedStatus
                        )

                        showDialog = false
                    }
                ) {

                    Text("Confirm")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {

                        showDialog = false
                    }
                ) {

                    Text("Cancel")
                }
            }
        )
    }
}