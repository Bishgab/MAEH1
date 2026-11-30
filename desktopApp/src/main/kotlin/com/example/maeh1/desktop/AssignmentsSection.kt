
package com.example.maeh1.desktop

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.maeh1.desktop.firebase.Assignment
import com.example.maeh1.desktop.firebase.AssignmentSubmission
import com.example.maeh1.desktop.firebase.SchoolUser
import com.example.shared.model.Student
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.foundation.layout.Row

import androidx.compose.ui.Alignment

@Composable
fun AssignmentsSection(
    assignments: List<Assignment>,
    submissions: List<AssignmentSubmission>,
    teachers: List<SchoolUser>,
    students: List<Student>,
    isLoading: Boolean,
    selectedAssignmentId: String,
    onRefresh: () -> Unit,
    onSelectAssignment: (String) -> Unit,
    onSaveAssignment: (Assignment) -> Unit,
    onDeleteAssignment: (String) -> Unit,
    onGradeSubmission: (String, Double, String) -> Unit
) {
    var editingId by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var instructions by remember { mutableStateOf("") }
    var className by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var teacherId by remember { mutableStateOf("") }
    var teacherName by remember { mutableStateOf("") }
    var assignedDate by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf("") }
    var academicYear by remember { mutableStateOf("") }
    var term by remember { mutableStateOf("") }

    var teacherMenuExpanded by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    fun clearForm() {
        editingId = ""
        title = ""
        instructions = ""
        className = ""
        subject = ""
        teacherId = ""
        teacherName = ""
        assignedDate = ""
        dueDate = ""
        academicYear = ""
        term = ""
        error = ""
    }

    fun editAssignment(assignment: Assignment) {
        editingId = assignment.id
        title = assignment.title
        instructions = assignment.instructions
        className = assignment.className
        subject = assignment.subject
        teacherId = assignment.teacherId
        teacherName = assignment.teacherName
        assignedDate = assignment.assignedDate
        dueDate = assignment.dueDate
        academicYear = assignment.academicYear
        term = assignment.term
        error = ""
    }

    val scrollState = rememberScrollState()

    Row(
        modifier = Modifier.fillMaxSize()
    ) {

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
        Text(
            text = "Assignments Management",
            style = MaterialTheme.typography.h5
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = onRefresh, enabled = !isLoading) {
                Text("Refresh")
            }

            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Divider()

        Text(
            text = if (editingId.isBlank()) "Create Assignment"
            else "Edit Assignment",
            style = MaterialTheme.typography.h6
        )

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Assignment title") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = instructions,
            onValueChange = { instructions = it },
            label = { Text("Instructions") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        OutlinedTextField(
            value = className,
            onValueChange = { className = it },
            label = { Text("Class (e.g. Form 3)") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = subject,
            onValueChange = { subject = it },
            label = { Text("Subject") },
            modifier = Modifier.fillMaxWidth()
        )

        Text("Assign teacher")

        Box {
            OutlinedButton(
                onClick = { teacherMenuExpanded = true }
            ) {
                Text(
                    if (teacherName.isBlank()) "Select teacher"
                    else teacherName
                )
            }

            DropdownMenu(
                expanded = teacherMenuExpanded,
                onDismissRequest = { teacherMenuExpanded = false }
            ) {
                teachers.forEach { teacher ->
                    DropdownMenuItem(
                        onClick = {
                            teacherId = teacher.id
                            teacherName = teacher.name
                            teacherMenuExpanded = false
                        }
                    ) {
                        Text(teacher.name)
                    }
                }
            }
        }

        OutlinedTextField(
            value = assignedDate,
            onValueChange = { assignedDate = it },
            label = { Text("Assigned date (YYYY-MM-DD)") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = dueDate,
            onValueChange = { dueDate = it },
            label = { Text("Due date (YYYY-MM-DD)") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = academicYear,
            onValueChange = { academicYear = it },
            label = { Text("Academic year") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = term,
            onValueChange = { term = it },
            label = { Text("Term") },
            modifier = Modifier.fillMaxWidth()
        )

        if (error.isNotBlank()) {
            Text(
                text = error,
                color = MaterialTheme.colors.error
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                enabled = !isLoading,
                onClick = {
                    if (title.isBlank() ||
                        className.isBlank() ||
                        subject.isBlank() ||
                        dueDate.isBlank()
                    ) {
                        error = "Please enter the title, class, subject and due date."
                    } else {
                        error = ""
                        onSaveAssignment(
                            Assignment(
                                id = editingId,
                                title = title.trim(),
                                instructions = instructions.trim(),
                                className = className.trim(),
                                subject = subject.trim(),
                                teacherId = teacherId,
                                teacherName = teacherName,
                                assignedDate = assignedDate.trim(),
                                dueDate = dueDate.trim(),
                                academicYear = academicYear.trim(),
                                term = term.trim()
                            )
                        )
                        clearForm()
                    }
                }
            ) {
                Text(if (editingId.isBlank()) "Save Assignment" else "Update Assignment")
            }

            OutlinedButton(onClick = { clearForm() }) {
                Text("Clear")
            }
        }

        Divider()

        Text("Assignment Records", style = MaterialTheme.typography.h6)

        if (assignments.isEmpty()) {
            Text("No assignments have been created yet.")
        }

            assignments.forEach { assignment ->

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = 3.dp
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        // Assignment information
                        Text(
                            text = assignment.title,
                            style = MaterialTheme.typography.h6
                        )

                        Text("Class: ${assignment.className}")
                        Text("Subject: ${assignment.subject}")
                        Text("Teacher: ${assignment.teacherName}")
                        Text("Assigned: ${assignment.assignedDate}")
                        Text("Due: ${assignment.dueDate}")
                        Text("Academic year: ${assignment.academicYear}")
                        Text("Term: ${assignment.term}")

                        Text(
                            text = "Instructions: ${assignment.instructions}"
                        )

                        // Action buttons appear below the information
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {

                            OutlinedButton(
                                onClick = {
                                    editAssignment(assignment)
                                }
                            ) {
                                Text("Edit")
                            }

                            Button(
                                onClick = {
                                    println("VIEW SUBMISSIONS CLICKED")
                                    println("Assignment ID: ${assignment.id}")
                                    onSelectAssignment(assignment.id)
                                }
                            ) {
                                Text("View Submissions")
                            }

                            OutlinedButton(
                                onClick = {
                                    onDeleteAssignment(assignment.id)
                                },
                                enabled = !isLoading
                            ) {
                                Text("Delete")
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }


        if (selectedAssignmentId.isNotBlank()) {

            Divider()

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Student Submissions",
                    style = MaterialTheme.typography.h5
                )

                val selectedAssignment = assignments.find {
                    it.id == selectedAssignmentId
                }

                Text("Assignment: ${selectedAssignment?.title ?: selectedAssignmentId}")

                if (submissions.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = 2.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "No submissions yet",
                                style = MaterialTheme.typography.h6
                            )

                            Text(
                                "This assignment has been selected successfully, " +
                                        "but no student submissions have been received yet."
                            )

                            Text(
                                "Assignment ID: $selectedAssignmentId",
                                style = MaterialTheme.typography.caption
                            )
                        }
                    }
                }

                submissions.forEach { submission ->
                    SubmissionGradingCard(
                        submission = submission,
                        isLoading = isLoading,
                        onGrade = { mark, feedback ->
                            onGradeSubmission(
                                submission.id,
                                mark,
                                feedback
                            )
                        }
                    )
                }
            }
        }
        }

        VerticalScrollbar(
            adapter = rememberScrollbarAdapter(scrollState),
            modifier = Modifier
                .fillMaxHeight()
                .padding(end = 4.dp)
        )
    }
}


@Composable
private fun SubmissionGradingCard(
    submission: AssignmentSubmission,
    isLoading: Boolean,
    onGrade: (Double, String) -> Unit
) {
    var markText by remember(submission.id, submission.mark) {
        mutableStateOf(submission.mark?.toString() ?: "")
    }

    var feedback by remember(submission.id, submission.feedback) {
        mutableStateOf(submission.feedback)
    }

    var error by remember { mutableStateOf("") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                submission.studentName,
                style = MaterialTheme.typography.h6
            )

            Text("Student number: ${submission.studentNumber}")
            Text("Submitted: ${submission.submittedAt}")
            Text("Status: ${submission.status}")

            Text("Answer:")
            Text(submission.answerText.ifBlank { "No written answer supplied." })

            if (submission.attachmentPath.isNotBlank()) {
                Text("Attachment: ${submission.attachmentPath}")
            }

            OutlinedTextField(
                value = markText,
                onValueChange = { markText = it },
                label = { Text("Mark") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = feedback,
                onValueChange = { feedback = it },
                label = { Text("Teacher feedback") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            if (error.isNotBlank()) {
                Text(error, color = MaterialTheme.colors.error)
            }

            Button(
                enabled = !isLoading,
                onClick = {
                    val mark = markText.toDoubleOrNull()

                    if (mark == null || mark < 0.0) {
                        error = "Enter a valid mark of zero or greater."
                    } else {
                        error = ""
                        onGrade(mark, feedback)
                    }
                }
            ) {
                Text("Save Grade")
            }
        }
    }
}

