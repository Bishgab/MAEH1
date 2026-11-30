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
typealias BursaryItem = com.example.shared.model.BursaryItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageBursaryScreen(
    navController: NavController
) {


    val db = FirebaseFirestore.getInstance()

    var bursaryItems by remember {
        mutableStateOf<List<BursaryItem>>(emptyList())
    }

    var isLoading by remember {
        mutableStateOf(true)
    }

    var showAddDialog by remember {
        mutableStateOf(false)
    }

    var itemToEdit by remember {
        mutableStateOf<BursaryItem?>(null)
    }

    fun loadBursaryItems() {

        isLoading = true

        db.collection("Bursary")
            .get()
            .addOnSuccessListener { snapshot ->

                bursaryItems =
                    snapshot.documents.map { document ->

                        BursaryItem(
                            id = document.id,
                            detail =
                                document.getString(
                                    "detail"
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
        loadBursaryItems()
    }

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text("Manage Bursary")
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
                                "Add Bursary Information"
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

        } else if (bursaryItems.isEmpty()) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment =
                    Alignment.Center
            ) {

                Text(
                    "No bursary information yet.\nTap + to add information."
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
                    items = bursaryItems,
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
                                    item.detail,

                                style =
                                    MaterialTheme
                                        .typography
                                        .bodyLarge,

                                modifier =
                                    Modifier.weight(1f)
                            )

                            IconButton(

                                onClick = {
                                    itemToEdit =
                                        item
                                }

                            ) {

                                Icon(
                                    imageVector =
                                        Icons.Default.Edit,
                                    contentDescription =
                                        "Edit Bursary Information"
                                )
                            }

                            IconButton(

                                onClick = {

                                    db.collection(
                                        "Bursary"
                                    )
                                        .document(
                                            item.id
                                        )
                                        .delete()
                                        .addOnSuccessListener {

                                            loadBursaryItems()
                                        }
                                }

                            ) {

                                Icon(
                                    imageVector =
                                        Icons.Default.Delete,
                                    contentDescription =
                                        "Delete Bursary Information"
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {

        BursaryDialog(

            title =
                "Add Bursary Information",

            onDismiss = {
                showAddDialog =
                    false
            },

            onSave = { detail ->

                val data =
                    hashMapOf(
                        "detail" to detail
                    )

                db.collection("Bursary")
                    .add(data)
                    .addOnSuccessListener {

                        showAddDialog =
                            false

                        loadBursaryItems()
                    }
            }
        )
    }

    itemToEdit?.let { item ->

        BursaryDialog(

            title =
                "Edit Bursary Information",

            detail =
                item.detail,

            onDismiss = {
                itemToEdit =
                    null
            },

            onSave = { newDetail ->

                val data =
                    hashMapOf(
                        "detail" to
                                newDetail
                    )

                db.collection("Bursary")
                    .document(item.id)
                    .set(data)
                    .addOnSuccessListener {

                        itemToEdit =
                            null

                        loadBursaryItems()
                    }
            }
        )
    }


}

@Composable
fun BursaryDialog(


title: String,

detail: String = "",

onDismiss: () -> Unit,

onSave: (
String
) -> Unit


) {


    var detailText by remember(
        detail
    ) {
        mutableStateOf(
            detail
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
                    detailText,

                onValueChange = {
                    detailText =
                        it
                },

                label = {
                    Text(
                        "Bursary Information"
                    )
                },

                modifier =
                    Modifier.fillMaxWidth(),

                minLines = 4
            )
        },

        confirmButton = {

            Button(

                onClick = {

                    if (
                        detailText
                            .isNotBlank()
                    ) {

                        onSave(
                            detailText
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
