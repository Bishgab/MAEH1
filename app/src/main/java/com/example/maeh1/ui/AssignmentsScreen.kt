package com.example.maeh1.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun AssignmentsScreen(
    navController: NavController,
    viewModel: AssignmentViewModel = viewModel()
) {

    val assignments by viewModel.assignments.collectAsState()

    val isLoading by viewModel.isLoading.collectAsState()

    val error by viewModel.error.collectAsState()

    val submissionStatus by
    viewModel.submissionStatus.collectAsState()

    var showMessage by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    Scaffold(

        topBar = {

            CenterAlignedTopAppBar(

                title = {
                    Text("Assignments")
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

        when {

            isLoading -> {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {

                    CircularProgressIndicator()
                }
            }

            error != null -> {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = error!!,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            assignments.isEmpty() -> {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = "No assignments available for your class."
                    )
                }
            }

            else -> {

                LazyColumn(

                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),

                    contentPadding = PaddingValues(16.dp),

                    verticalArrangement = Arrangement.spacedBy(8.dp)

                ) {

                    items(
                        items = assignments,
                        key = { it.id }
                    ) { assignment ->

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = 6.dp
                            )
                        ) {
                            var answerText by remember(assignment.id) {
                                mutableStateOf("")
                            }

                            var isSubmitting by remember(assignment.id) {
                                mutableStateOf(false)
                            }

                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Assignment,
                                    contentDescription = null
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = assignment.subject,
                                    style = MaterialTheme.typography.titleLarge
                                )

                                Text(
                                    text = assignment.title,
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text("Instructions")

                                Text(
                                    text = assignment.instructions.ifBlank {
                                        assignment.description
                                    }
                                )

                                HorizontalDivider()

                                Text("Class: ${assignment.className}")
                                Text("Teacher: ${assignment.teacherName.ifBlank { "Not specified" }}")
                                Text("Assigned: ${assignment.assignedDate.ifBlank { "Not specified" }}")
                                Text("Due: ${assignment.dueDate}")
                                Text("Academic Year: ${assignment.academicYear.ifBlank { "Not specified" }}")
                                Text("Term: ${assignment.term.ifBlank { "Not specified" }}")

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = "Your Answer",
                                    style = MaterialTheme.typography.titleMedium
                                )

                                OutlinedTextField(
                                    value = answerText,
                                    onValueChange = { answerText = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = {
                                        Text("Enter your assignment answer here...")
                                    },
                                    minLines = 4,
                                    maxLines = 10
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Button(
                                    onClick = {
                                        isSubmitting = true

                                        viewModel.submitAssignment(
                                            assignment = assignment,
                                            answerText = answerText
                                        ) { success, resultMessage ->

                                            isSubmitting = false
                                            message = resultMessage
                                            showMessage = true

                                            if (success) {
                                                answerText = ""
                                            }
                                        }
                                    },
                                    enabled = !isSubmitting &&
                                            answerText.isNotBlank(),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        if (isSubmitting) {
                                            "Submitting..."
                                        } else {
                                            "Submit Assignment"
                                        }
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = submissionStatus[assignment.id] ?: "",
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        }
                    }
                }
            }
        }
    if (showMessage) {
        AlertDialog(
            onDismissRequest = {
                showMessage = false
            },
            title = {
                Text("Assignment Submission")
            },
            text = {
                Text(message)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showMessage = false
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }
    }
