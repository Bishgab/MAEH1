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

typealias AdmissionRequirement =
        com.example.shared.model.AdmissionRequirement

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageAdmissionScreen(
    navController: NavController
) {


    val db = FirebaseFirestore.getInstance()

    var requirements by remember {
        mutableStateOf<List<AdmissionRequirement>>(emptyList())
    }

    var isLoading by remember {
        mutableStateOf(true)
    }

    var showAddDialog by remember {
        mutableStateOf(false)
    }

    var requirementToEdit by remember {
        mutableStateOf<AdmissionRequirement?>(null)
    }

    fun loadRequirements() {

        isLoading = true

        db.collection("Admission")
            .get()
            .addOnSuccessListener { snapshot ->

                requirements =
                    snapshot.documents.map { document ->

                        AdmissionRequirement(
                            id = document.id,
                            requirement =
                                document.getString(
                                    "requirement"
                                ) ?: ""
                        )
                    }

                isLoading = false
            }
            .addOnFailureListener {

                isLoading = false
            }
    }

    LaunchedEffect(Unit) {
        loadRequirements()
    }

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text("Manage Admission")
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
                                "Add Requirement"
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

        } else if (requirements.isEmpty()) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment =
                    Alignment.Center
            ) {

                Text(
                    "No admission requirements yet.\nTap + to add one."
                )
            }

        } else {

            LazyColumn(

                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),

                contentPadding =
                    PaddingValues(12.dp)
            ) {

                items(
                    items = requirements,
                    key = { it.id }
                ) { item ->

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
                                    .padding(16.dp),

                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Text(
                                text =
                                    item.requirement,

                                style =
                                    MaterialTheme
                                        .typography
                                        .bodyLarge,

                                modifier =
                                    Modifier.weight(1f)
                            )

                            IconButton(

                                onClick = {
                                    requirementToEdit =
                                        item
                                }

                            ) {

                                Icon(
                                    imageVector =
                                        Icons.Default.Edit,
                                    contentDescription =
                                        "Edit Requirement"
                                )
                            }

                            IconButton(

                                onClick = {

                                    db.collection(
                                        "Admission"
                                    )
                                        .document(
                                            item.id
                                        )
                                        .delete()
                                        .addOnSuccessListener {

                                            loadRequirements()
                                        }
                                }

                            ) {

                                Icon(
                                    imageVector =
                                        Icons.Default.Delete,
                                    contentDescription =
                                        "Delete Requirement"
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {

        AdmissionRequirementDialog(

            title =
                "Add Admission Requirement",

            onDismiss = {
                showAddDialog =
                    false
            },

            onSave = { requirement ->

                val data =
                    hashMapOf(
                        "requirement" to
                                requirement
                    )

                db.collection("Admission")
                    .add(data)
                    .addOnSuccessListener {

                        showAddDialog =
                            false

                        loadRequirements()
                    }
            }
        )
    }

    requirementToEdit?.let { item ->

        AdmissionRequirementDialog(

            title =
                "Edit Admission Requirement",

            requirement =
                item.requirement,

            onDismiss = {
                requirementToEdit =
                    null
            },

            onSave = { newRequirement ->

                val data =
                    hashMapOf(
                        "requirement" to
                                newRequirement
                    )

                db.collection("Admission")
                    .document(item.id)
                    .set(data)
                    .addOnSuccessListener {

                        requirementToEdit =
                            null

                        loadRequirements()
                    }
            }
        )
    }


}

@Composable
fun AdmissionRequirementDialog(


title: String,

requirement: String = "",

onDismiss: () -> Unit,

onSave: (
String
) -> Unit


) {

    var requirementText by remember(
        requirement
    ) {
        mutableStateOf(
            requirement
        )
    }

    AlertDialog(

        onDismissRequest =
            onDismiss,

        title = {
            Text(title)
        },

        text = {

            OutlinedTextField(

                value =
                    requirementText,

                onValueChange = {
                    requirementText =
                        it
                },

                label = {
                    Text(
                        "Admission Requirement"
                    )
                },

                modifier =
                    Modifier.fillMaxWidth(),

                minLines = 3
            )
        },

        confirmButton = {

            Button(

                onClick = {

                    if (
                        requirementText
                            .isNotBlank()
                    ) {

                        onSave(
                            requirementText
                        )
                    }
                }
            ) {

                Text("Save")
            }
        },

        dismissButton = {

            TextButton(

                onClick =
                    onDismiss

            ) {

                Text("Cancel")
            }
        }
    )


}
