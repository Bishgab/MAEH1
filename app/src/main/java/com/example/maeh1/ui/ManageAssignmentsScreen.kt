package com.example.maeh1.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageAssignmentsScreen(
    navController: NavController,
    viewModel: ManageAssignmentsViewModel = viewModel()
) {

    val assignments by
    viewModel.assignments.collectAsState()

    val isLoading by
    viewModel.isLoading.collectAsState()

    val error by
    viewModel.error.collectAsState()

    var showAddDialog by remember {
        mutableStateOf(false)
    }

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text("Manage Assignments")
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
                            contentDescription = "Back"
                        )
                    }
                },

                actions = {

                    IconButton(
                        onClick = {
                            showAddDialog = true
                        }
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.Add,
                            contentDescription =
                                "Add Assignment"
                        )
                    }
                }
            )
        }

    ) { padding ->

        when {

            isLoading -> {

                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(padding),
                    contentAlignment =
                        Alignment.Center
                ) {

                    CircularProgressIndicator()
                }
            }

            assignments.isEmpty() -> {

                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(padding),
                    contentAlignment =
                        Alignment.Center
                ) {

                    Text(
                        text =
                            error ?: "No assignments yet.",
                        color =
                            if (error != null) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onBackground
                            },
                        style =
                            MaterialTheme
                                .typography
                                .titleMedium
                    )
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

                    items(
                        items = assignments,
                        key = { it.id }
                    ) { assignment ->

                        AssignmentCard(
                            assignment = assignment,
                            onDelete = {

                                viewModel.deleteAssignment(
                                    assignment.id
                                )
                            }
                        )
                    }
                }
            }
        }
    }


    if (showAddDialog) {
        AddAssignmentDialog(
            onDismiss = {
                showAddDialog = false
            },
            onAdd = { title,
                      subject,
                      className,
                      instructions,
                      teacherId,
                      teacherName,
                      assignedDate,
                      dueDate,
                      academicYear,
                      term ->

                viewModel.addAssignment(
                    title = title,
                    subject = subject,
                    className = className,
                    instructions = instructions,
                    teacherId = teacherId,
                    teacherName = teacherName,
                    assignedDate = assignedDate,
                    dueDate = dueDate,
                    academicYear = academicYear,
                    term = term
                )

                showAddDialog = false
            }
        )
    }

}

@Composable
private fun AssignmentCard(
    assignment: Assignment,
    onDelete: () -> Unit
) {

    Card(
        modifier =
            Modifier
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
                    Alignment.Top
            ) {

                Column(
                    modifier =
                        Modifier.weight(1f)
                ) {

                    Text(
                        text = assignment.title,
                        style =
                            MaterialTheme
                                .typography
                                .titleLarge
                    )

                    Spacer(
                        modifier =
                            Modifier.height(4.dp)
                    )

                    Text(
                        text =
                            "${assignment.subject} • ${assignment.grade} ${assignment.className}",
                        style =
                            MaterialTheme
                                .typography
                                .bodyMedium
                    )
                }

                IconButton(
                    onClick = onDelete
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.Delete,
                        contentDescription =
                            "Delete Assignment"
                    )
                }
            }

            Spacer(
                modifier =
                    Modifier.height(12.dp)
            )

            HorizontalDivider()

            Spacer(
                modifier =
                    Modifier.height(12.dp)
            )

            Text(
                text = assignment.description,
                style =
                    MaterialTheme
                        .typography
                        .bodyLarge
            )

            Spacer(
                modifier =
                    Modifier.height(12.dp)
            )

            Text(
                text =
                    "Due: ${assignment.dueDate}",
                style =
                    MaterialTheme
                        .typography
                        .titleSmall
            )

            Spacer(
                modifier =
                    Modifier.height(6.dp)
            )

            Text(
                text =
                    "Created: ${assignment.createdDate}",
                style =
                    MaterialTheme
                        .typography
                        .bodySmall
            )
        }
    }
}

@Composable
private fun AddAssignmentDialog(
    onDismiss: () -> Unit,
    onAdd: (
        String, String, String, String, String,
        String, String, String, String, String
    ) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var className by remember { mutableStateOf("") }
    var instructions by remember { mutableStateOf("") }
    var teacherId by remember { mutableStateOf("") }
    var teacherName by remember { mutableStateOf("") }
    var assignedDate by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf("") }
    var academicYear by remember { mutableStateOf("") }
    var term by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("New Assignment")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Assignment Title") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Subject") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = className,
                    onValueChange = { className = it },
                    label = { Text("Class") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = instructions,
                    onValueChange = { instructions = it },
                    label = { Text("Instructions") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5
                )

                OutlinedTextField(
                    value = teacherId,
                    onValueChange = { teacherId = it },
                    label = { Text("Teacher ID") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = teacherName,
                    onValueChange = { teacherName = it },
                    label = { Text("Teacher Name") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = assignedDate,
                    onValueChange = { assignedDate = it },
                    label = { Text("Assigned Date") },
                    placeholder = { Text("e.g. 10 Nov 2026") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = dueDate,
                    onValueChange = { dueDate = it },
                    label = { Text("Due Date") },
                    placeholder = { Text("e.g. 20 Nov 2026") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = academicYear,
                    onValueChange = { academicYear = it },
                    label = { Text("Academic Year") },
                    placeholder = { Text("e.g. 2026") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = term,
                    onValueChange = { term = it },
                    label = { Text("Term") },
                    placeholder = { Text("e.g. Term 1") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onAdd(
                        title,
                        subject,
                        className,
                        instructions,
                        teacherId,
                        teacherName,
                        assignedDate,
                        dueDate,
                        academicYear,
                        term
                    )
                }
            ) {
                Text("Post Assignment")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
