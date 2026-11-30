package com.example.maeh1.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore

typealias TimetableEntry = com.example.shared.model.TimetableEntry

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageTimetableScreen(
    navController: NavController
) {
    val db = FirebaseFirestore.getInstance()

    var timetableEntries by remember {
        mutableStateOf<List<TimetableEntry>>(emptyList())
    }

    var isLoading by remember {
        mutableStateOf(true)
    }

    var showAddDialog by remember {
        mutableStateOf(false)
    }

    var entryToEdit by remember {
        mutableStateOf<TimetableEntry?>(null)
    }

    fun loadTimetable() {
        isLoading = true

        db.collection("Timetable")
            .get()
            .addOnSuccessListener { snapshot ->

                timetableEntries = snapshot.documents.map { document ->
                    TimetableEntry(
                        id = document.id,
                        subject = document.getString("subject") ?: "",
                        teacher = document.getString("teacher") ?: "",
                        grade = document.getString("grade") ?: "",
                        className = document.getString("className") ?: "",
                        day = document.getString("day") ?: "",
                        time = document.getString("time") ?: ""
                    )
                }

                isLoading = false
            }
            .addOnFailureListener {
                isLoading = false
            }
    }

    LaunchedEffect(Unit) {
        loadTimetable()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Manage Timetable")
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
                },

                actions = {
                    IconButton(
                        onClick = {
                            showAddDialog = true
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Timetable Entry"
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
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

        } else if (timetableEntries.isEmpty()) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No timetable entries yet.\nTap + to add one."
                )
            }

        } else {

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(12.dp)
            ) {

                items(
                    items = timetableEntries,
                    key = { it.id }
                ) { entry ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement =
                                    Arrangement.SpaceBetween,
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {

                                    Text(
                                        text = entry.subject,
                                        style =
                                            MaterialTheme
                                                .typography
                                                .titleLarge
                                    )

                                    Text(
                                        text =
                                            "${entry.grade} • ${entry.className}"
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        entryToEdit = entry
                                    }
                                ) {
                                    Icon(
                                        imageVector =
                                            Icons.Default.Edit,
                                        contentDescription =
                                            "Edit"
                                    )
                                }

                                IconButton(
                                    onClick = {

                                        db.collection("Timetable")
                                            .document(entry.id)
                                            .delete()
                                            .addOnSuccessListener {
                                                loadTimetable()
                                            }
                                    }
                                ) {
                                    Icon(
                                        imageVector =
                                            Icons.Default.Delete,
                                        contentDescription =
                                            "Delete"
                                    )
                                }
                            }

                            Spacer(
                                modifier =
                                    Modifier.height(8.dp)
                            )

                            HorizontalDivider()

                            Spacer(
                                modifier =
                                    Modifier.height(8.dp)
                            )

                            Text(
                                "Teacher: ${entry.teacher}"
                            )

                            Text(
                                "Day: ${entry.day}"
                            )

                            Text(
                                "Time: ${entry.time}"
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {

        TimetableEntryDialog(
            title = "Add Timetable Entry",

            onDismiss = {
                showAddDialog = false
            },

            onSave = {
                    subject,
                    teacher,
                    grade,
                    className,
                    day,
                    time ->

                val timetableData = hashMapOf(
                    "subject" to subject,
                    "teacher" to teacher,
                    "grade" to grade,
                    "className" to className,
                    "day" to day,
                    "time" to time
                )

                db.collection("Timetable")
                    .add(timetableData)
                    .addOnSuccessListener {
                        showAddDialog = false
                        loadTimetable()
                    }
            }
        )
    }

    entryToEdit?.let { entry ->

        TimetableEntryDialog(
            title = "Edit Timetable Entry",

            entry = entry,

            onDismiss = {
                entryToEdit = null
            },

            onSave = {
                    subject,
                    teacher,
                    grade,
                    className,
                    day,
                    time ->

                val timetableData = hashMapOf(
                    "subject" to subject,
                    "teacher" to teacher,
                    "grade" to grade,
                    "className" to className,
                    "day" to day,
                    "time" to time
                )

                db.collection("Timetable")
                    .document(entry.id)
                    .set(timetableData)
                    .addOnSuccessListener {
                        entryToEdit = null
                        loadTimetable()
                    }
            }
        )
    }

}

@Composable
fun TimetableEntryDialog(
    title: String,
    entry: TimetableEntry? = null,
    onDismiss: () -> Unit,
    onSave: (
        String,
        String,
        String,
        String,
        String,
        String
    ) -> Unit
) {

    var subject by remember(entry) {
        mutableStateOf(entry?.subject ?: "")
    }

    var teacher by remember(entry) {
        mutableStateOf(entry?.teacher ?: "")
    }

    var grade by remember(entry) {
        mutableStateOf(entry?.grade ?: "")
    }

    var className by remember(entry) {
        mutableStateOf(entry?.className ?: "")
    }

    var day by remember(entry) {
        mutableStateOf(entry?.day ?: "")
    }

    var time by remember(entry) {
        mutableStateOf(entry?.time ?: "")
    }

    AlertDialog(
        onDismissRequest = onDismiss,

        title = {
            Text(title)
        },

        text = {
            Column {

                OutlinedTextField(
                    value = subject,
                    onValueChange = {
                        subject = it
                    },
                    label = {
                        Text("Subject")
                    },
                    modifier =
                        Modifier.fillMaxWidth()
                )

                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )

                OutlinedTextField(
                    value = teacher,
                    onValueChange = {
                        teacher = it
                    },
                    label = {
                        Text("Teacher")
                    },
                    modifier =
                        Modifier.fillMaxWidth()
                )

                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )

                OutlinedTextField(
                    value = grade,
                    onValueChange = {
                        grade = it
                    },
                    label = {
                        Text("Grade")
                    },
                    modifier =
                        Modifier.fillMaxWidth()
                )

                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )

                OutlinedTextField(
                    value = className,
                    onValueChange = {
                        className = it
                    },
                    label = {
                        Text("Class")
                    },
                    modifier =
                        Modifier.fillMaxWidth()
                )

                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )

                OutlinedTextField(
                    value = day,
                    onValueChange = {
                        day = it
                    },
                    label = {
                        Text("Day")
                    },
                    modifier =
                        Modifier.fillMaxWidth()
                )

                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )

                OutlinedTextField(
                    value = time,
                    onValueChange = {
                        time = it
                    },
                    label = {
                        Text("Time")
                    },
                    modifier =
                        Modifier.fillMaxWidth()
                )
            }
        },

        confirmButton = {
            Button(
                onClick = {

                    if (
                        subject.isNotBlank() &&
                        teacher.isNotBlank() &&
                        grade.isNotBlank() &&
                        className.isNotBlank() &&
                        day.isNotBlank() &&
                        time.isNotBlank()
                    ) {
                        onSave(
                            subject,
                            teacher,
                            grade,
                            className,
                            day,
                            time
                        )
                    }
                }
            ) {
                Text("Save")
            }
        },

        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text("Cancel")
            }
        }
    )

}