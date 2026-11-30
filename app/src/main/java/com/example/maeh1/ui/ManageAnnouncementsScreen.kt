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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageAnnouncementsScreen(
    navController: NavController,
    viewModel: ManageAnnouncementsViewModel = viewModel()
) {

    val announcements by
    viewModel.announcements.collectAsState()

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
                    Text("Manage Announcements")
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
                                "Add Announcement"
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
                    contentAlignment =
                        Alignment.Center
                ) {

                    CircularProgressIndicator()
                }
            }

            else -> {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {

                    error?.let { message ->

                        Text(
                            text = message,
                            color =
                                MaterialTheme
                                    .colorScheme
                                    .error,
                            modifier =
                                Modifier.padding(16.dp)
                        )
                    }

                    if (announcements.isEmpty()) {

                        Box(
                            modifier =
                                Modifier.fillMaxSize(),
                            contentAlignment =
                                Alignment.Center
                        ) {

                            Text(
                                text =
                                    "No announcements yet.",
                                style =
                                    MaterialTheme
                                        .typography
                                        .titleMedium
                            )
                        }

                    } else {

                        LazyColumn(
                            modifier =
                                Modifier.fillMaxSize(),
                            contentPadding =
                                PaddingValues(12.dp)
                        ) {

                            items(
                                items = announcements,
                                key = { it.id }
                            ) { announcement ->

                                AnnouncementCard(
                                    announcement =
                                        announcement,
                                    onDelete = {

                                        viewModel
                                            .deleteAnnouncement(
                                                announcement.id
                                            )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {

        AddAnnouncementDialog(

            onDismiss = {
                showAddDialog = false
            },

            onAdd = { title, message ->

                viewModel.addAnnouncement(
                    title = title,
                    message = message
                )

                showAddDialog = false
            }
        )
    }
}

@Composable
private fun AnnouncementCard(
    announcement: Announcement,
    onDelete: () -> Unit
) {

    Card(
        modifier = Modifier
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

                Text(
                    text =
                        announcement.title,
                    style =
                        MaterialTheme
                            .typography
                            .titleLarge,
                    modifier =
                        Modifier.weight(1f)
                )

                IconButton(
                    onClick = onDelete
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.Delete,
                        contentDescription =
                            "Delete Announcement"
                    )
                }
            }

            Spacer(
                modifier =
                    Modifier.height(8.dp)
            )

            Text(
                text =
                    announcement.message,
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
                    announcement.date,
                style =
                    MaterialTheme
                        .typography
                        .bodySmall
            )
        }
    }
}

@Composable
private fun AddAnnouncementDialog(
    onDismiss: () -> Unit,
    onAdd: (
        String,
        String
    ) -> Unit
) {

    var title by remember {
        mutableStateOf("")
    }

    var message by remember {
        mutableStateOf("")
    }

    AlertDialog(

        onDismissRequest = onDismiss,

        title = {
            Text("New Announcement")
        },

        text = {

            Column {

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                    },
                    label = {
                        Text("Title")
                    },
                    modifier =
                        Modifier.fillMaxWidth()
                )

                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )

                OutlinedTextField(
                    value = message,
                    onValueChange = {
                        message = it
                    },
                    label = {
                        Text("Message")
                    },
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                    maxLines = 5
                )
            }
        },

        confirmButton = {

            Button(
                onClick = {

                    if (
                        title.isNotBlank() &&
                        message.isNotBlank()
                    ) {

                        onAdd(
                            title,
                            message
                        )
                    }
                }
            ) {

                Text("Post")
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