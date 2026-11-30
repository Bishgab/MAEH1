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
typealias FeeItem = com.example.shared.model.FeeItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageFeesScreen(
    navController: NavController
) {


    val db = FirebaseFirestore.getInstance()

    var fees by remember {
        mutableStateOf<List<FeeItem>>(emptyList())
    }

    var isLoading by remember {
        mutableStateOf(true)
    }

    var showDialog by remember {
        mutableStateOf(false)
    }

    var editingFee by remember {
        mutableStateOf<FeeItem?>(null)
    }

    fun loadFees() {

        isLoading = true

        db.collection("Fees")
            .get()
            .addOnSuccessListener { snapshot ->

                fees = snapshot.documents.map { document ->

                    FeeItem(
                        id = document.id,
                        name =
                            document.getString("name") ?: "",
                        amount =
                            document.getString("amount") ?: "",
                        academicYear =
                            document.getString("academicYear") ?: "",
                        grade =
                            document.getString("grade") ?: "",
                        className =
                            document.getString("className") ?: ""
                    )
                }

                isLoading = false
            }
            .addOnFailureListener {

                isLoading = false
            }
    }

    LaunchedEffect(Unit) {
        loadFees()
    }

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text("Manage Fees")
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
                            editingFee = null
                            showDialog = true
                        }
                    ) {

                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Fee"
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

            fees.isEmpty() -> {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text =
                            "No fees have been added yet.\nTap + to add a fee."
                    )
                }
            }

            else -> {

                LazyColumn(

                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),

                    contentPadding =
                        PaddingValues(16.dp)
                ) {

                    items(
                        items = fees,
                        key = { it.id }
                    ) { fee ->

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    vertical = 6.dp
                                )
                        ) {

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {

                                Text(
                                    text = fee.name,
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
                                    text =
                                        "Amount: ${fee.amount}"
                                )

                                Text(
                                    text =
                                        "Academic Year: ${fee.academicYear}"
                                )

                                if (fee.grade.isNotBlank()) {

                                    Text(
                                        text =
                                            "Grade: ${fee.grade}"
                                    )
                                }

                                if (fee.className.isNotBlank()) {

                                    Text(
                                        text =
                                            "Class: ${fee.className}"
                                    )
                                }

                                Spacer(
                                    modifier =
                                        Modifier.height(12.dp)
                                )

                                Row(
                                    modifier =
                                        Modifier.fillMaxWidth(),
                                    horizontalArrangement =
                                        Arrangement.End
                                ) {

                                    IconButton(
                                        onClick = {

                                            editingFee = fee
                                            showDialog = true
                                        }
                                    ) {

                                        Icon(
                                            imageVector =
                                                Icons.Default.Edit,
                                            contentDescription =
                                                "Edit Fee"
                                        )
                                    }

                                    IconButton(
                                        onClick = {

                                            db.collection("Fees")
                                                .document(fee.id)
                                                .delete()
                                                .addOnSuccessListener {
                                                    loadFees()
                                                }
                                        }
                                    ) {

                                        Icon(
                                            imageVector =
                                                Icons.Default.Delete,
                                            contentDescription =
                                                "Delete Fee"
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

    if (showDialog) {

        FeeDialog(
            existingFee = editingFee,

            onDismiss = {
                showDialog = false
                editingFee = null
            },

            onSave = { name, amount, year, grade, className ->

                val data = hashMapOf(

                    "name" to name,
                    "amount" to amount,
                    "academicYear" to year,
                    "grade" to grade,
                    "className" to className
                )

                if (editingFee == null) {

                    db.collection("Fees")
                        .add(data)
                        .addOnSuccessListener {

                            showDialog = false
                            loadFees()
                        }

                } else {

                    db.collection("Fees")
                        .document(editingFee!!.id)
                        .set(data)
                        .addOnSuccessListener {

                            showDialog = false
                            editingFee = null
                            loadFees()
                        }
                }
            }
        )
    }


}

@Composable
private fun FeeDialog(
    existingFee: FeeItem?,
    onDismiss: () -> Unit,
    onSave: (
        String,
        String,
        String,
        String,
        String
    ) -> Unit
) {


    var name by remember(existingFee) {
        mutableStateOf(
            existingFee?.name ?: ""
        )
    }

    var amount by remember(existingFee) {
        mutableStateOf(
            existingFee?.amount ?: ""
        )
    }

    var year by remember(existingFee) {
        mutableStateOf(
            existingFee?.academicYear ?: ""
        )
    }

    var grade by remember(existingFee) {
        mutableStateOf(
            existingFee?.grade ?: ""
        )
    }

    var className by remember(existingFee) {
        mutableStateOf(
            existingFee?.className ?: ""
        )
    }

    AlertDialog(

        onDismissRequest = onDismiss,

        title = {

            Text(
                if (existingFee == null)
                    "Add Fee"
                else
                    "Edit Fee"
            )
        },

        text = {

            Column {

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                    },
                    label = {
                        Text("Fee Name")
                    },
                    modifier =
                        Modifier.fillMaxWidth()
                )

                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )

                OutlinedTextField(
                    value = amount,
                    onValueChange = {
                        amount = it
                    },
                    label = {
                        Text("Amount")
                    },
                    modifier =
                        Modifier.fillMaxWidth()
                )

                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )

                OutlinedTextField(
                    value = year,
                    onValueChange = {
                        year = it
                    },
                    label = {
                        Text("Academic Year")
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
            }
        },

        confirmButton = {

            Button(
                onClick = {

                    if (
                        name.isNotBlank() &&
                        amount.isNotBlank() &&
                        year.isNotBlank()
                    ) {

                        onSave(
                            name.trim(),
                            amount.trim(),
                            year.trim(),
                            grade.trim(),
                            className.trim()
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
