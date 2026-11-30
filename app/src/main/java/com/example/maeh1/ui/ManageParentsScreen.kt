package com.example.maeh1.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.compose.ui.platform.LocalContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageParentsScreen(
    navController: NavController,
    viewModel: ManageParentsViewModel = viewModel()
) {
    val parents by viewModel.parents.collectAsState()
    val students by viewModel.students.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    var search by remember { mutableStateOf("") }

    var selectedParent by remember {
        mutableStateOf<Parent?>(null)
    }

    var selectedStudent by remember {
        mutableStateOf<Student?>(null)
    }

    var studentMenuExpanded by remember {
        mutableStateOf(false)
    }
    var showAddParentDialog by remember {
        mutableStateOf(false)
    }

    val filteredParents = parents.filter { parent ->
        parent.fullName.contains(search, ignoreCase = true) ||
                parent.email.contains(search, ignoreCase = true)
    }
    val context = LocalContext.current
    val message by viewModel.message.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Manage Parents")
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

                    TextButton(
                        onClick = {
                            showAddParentDialog = true
                        }
                    ) {
                        Text("Add Parent")
                    }
                }
            )

        }  ) { padding ->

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
                        text = error ?: "An error occurred",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            else -> {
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
                        label = {
                            Text("Search parent")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        singleLine = true
                    )

                    if (filteredParents.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No parents found.")
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                horizontal = 12.dp,
                                vertical = 4.dp
                            )
                        ) {
                            items(filteredParents) { parent ->

                                val linkedStudent =
                                    students.find {
                                        it.parentId == parent.id
                                    }

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp)
                                        .clickable {

                                            selectedParent = parent

                                            selectedStudent =
                                                linkedStudent
                                        }
                                ) {

                                    Row(
                                        modifier =
                                            Modifier.padding(16.dp),
                                        verticalAlignment =
                                            Alignment.CenterVertically
                                    ) {

                                        Icon(
                                            imageVector =
                                                Icons.Default.Person,
                                            contentDescription = null,
                                            modifier =
                                                Modifier.size(42.dp)
                                        )

                                        Spacer(
                                            modifier =
                                                Modifier.width(16.dp)
                                        )

                                        Column {

                                            Text(
                                                text =
                                                    parent.fullName,
                                                style =
                                                    MaterialTheme
                                                        .typography
                                                        .titleMedium
                                            )

                                            Text(
                                                text =
                                                    parent.email
                                            )

                                            if (
                                                linkedStudent != null
                                            ) {

                                                Spacer(
                                                    modifier =
                                                        Modifier
                                                            .height(4.dp)
                                                )

                                                Text(
                                                    text =
                                                        "Child: ${linkedStudent.fullName}",
                                                    style =
                                                        MaterialTheme
                                                            .typography
                                                            .bodySmall
                                                )

                                            } else {

                                                Text(
                                                    text =
                                                        "Child: Not linked",
                                                    style =
                                                        MaterialTheme
                                                            .typography
                                                            .bodySmall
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
        }
    }

    selectedParent?.let { parent ->

        val currentLinkedStudent =
            students.find {
                it.parentId == parent.id
            }

        AlertDialog(
            onDismissRequest = {
                selectedParent = null
                selectedStudent = null
                studentMenuExpanded = false
            },

            title = {
                Text("Parent Details")
            },

            text = {
                Column {

                    Text(
                        text = parent.fullName,
                        style =
                            MaterialTheme.typography
                                .titleMedium
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text = "Email: ${parent.email}"
                    )

                    Text(
                        text = "Phone: ${parent.phone}"
                    )

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    Text(
                        text = "Linked Student",
                        style =
                            MaterialTheme.typography
                                .titleSmall
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    ExposedDropdownMenuBox(
                        expanded = studentMenuExpanded,
                        onExpandedChange = {
                            studentMenuExpanded =
                                !studentMenuExpanded
                        }
                    ) {

                        OutlinedTextField(
                            value =
                                selectedStudent?.fullName
                                    ?: "Select student",

                            onValueChange = {},

                            readOnly = true,

                            label = {
                                Text("Student")
                            },

                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )

                        ExposedDropdownMenu(
                            expanded = studentMenuExpanded,

                            onDismissRequest = {
                                studentMenuExpanded = false
                            }
                        ) {

                            students.forEach { student ->

                                DropdownMenuItem(
                                    text = {

                                        Column {

                                            Text(
                                                text =
                                                    student.fullName
                                            )

                                            Text(
                                                text =
                                                    "${student.grade} • ${student.className}",
                                                style =
                                                    MaterialTheme
                                                        .typography
                                                        .bodySmall
                                            )
                                        }
                                    },

                                    onClick = {

                                        selectedStudent =
                                            student

                                        studentMenuExpanded =
                                            false
                                    }
                                )
                            }
                        }
                    }

                    if (currentLinkedStudent != null) {

                        Spacer(
                            modifier =
                                Modifier.height(12.dp)
                        )

                        Text(
                            text =
                                "Currently linked: ${currentLinkedStudent.fullName}",
                            style =
                                MaterialTheme.typography
                                    .bodySmall
                        )
                    }
                }
            },

            confirmButton = {

                Button(
                    onClick = {

                        val student =
                            selectedStudent

                        if (student != null) {

                            viewModel.linkStudentToParent(
                                studentId = student.id,
                                parent = parent
                            )

                            selectedParent = null
                            selectedStudent = null
                        }
                    },

                    enabled =
                        selectedStudent != null
                ) {
                    Text("Save")
                }
            },

            dismissButton = {

                Row {

                    if (currentLinkedStudent != null) {

                        TextButton(
                            onClick = {

                                viewModel.unlinkStudentFromParent(
                                    studentId =
                                        currentLinkedStudent.id
                                )

                                selectedParent = null
                                selectedStudent = null
                            }
                        ) {
                            Text("Unlink")
                        }
                    }

                    TextButton(
                        onClick = {

                            selectedParent = null
                            selectedStudent = null
                            studentMenuExpanded = false
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            }
        )
    }
    if (showAddParentDialog) {

        var fullName by remember {
            mutableStateOf("")
        }

        var email by remember {
            mutableStateOf("")
        }

        var phone by remember {
            mutableStateOf("")
        }

        var password by remember {
            mutableStateOf("")
        }

        var confirmPassword by remember {
            mutableStateOf("")
        }

        var formError by remember {
            mutableStateOf<String?>(null)
        }

        AlertDialog(
            onDismissRequest = {
                showAddParentDialog = false
            },

            title = {
                Text("Add Parent")
            },

            text = {

                Column {

                    OutlinedTextField(
                        value = fullName,
                        onValueChange = {
                            fullName = it
                        },
                        label = {
                            Text("Full Name")
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    OutlinedTextField(
                        value = phone,
                        onValueChange = {
                            phone = it
                        },
                        label = {
                            Text("Phone Number")
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                        },
                        label = {
                            Text("Email")
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                        },
                        label = {
                            Text("Password")
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = {
                            confirmPassword = it
                        },
                        label = {
                            Text("Confirm Password")
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    formError?.let {

                        Spacer(
                            modifier = Modifier.height(8.dp)
                        )

                        Text(
                            text = it,
                            color =
                                MaterialTheme.colorScheme.error
                        )
                    }
                }
            },

            confirmButton = {

                Button(
                    onClick = {

                        formError = null

                        when {

                            fullName.isBlank() -> {
                                formError =
                                    "Enter the parent's full name."
                            }

                            phone.isBlank() -> {
                                formError =
                                    "Enter the parent's phone number."
                            }

                            email.isBlank() -> {
                                formError =
                                    "Enter the parent's email."
                            }

                            password.length < 6 -> {
                                formError =
                                    "Password must be at least 6 characters."
                            }

                            password != confirmPassword -> {
                                formError =
                                    "Passwords do not match."
                            }

                            else -> {

                                viewModel.addParent(
                                    context = context,
                                    fullName = fullName,
                                    email = email,
                                    phone = phone,
                                    password = password
                                )

                                showAddParentDialog = false
                            }
                        }
                    }
                ) {
                    Text("Create")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showAddParentDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
    message?.let { successMessage ->

        LaunchedEffect(successMessage) {

            // The parent list will already refresh automatically.
            viewModel.clearMessage()
        }
    }
}