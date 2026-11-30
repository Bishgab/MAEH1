package com.example.maeh1.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentAnnouncementsScreen(
    navController: NavController,
    viewModel: ParentAnnouncementsViewModel = viewModel()
) {

    val announcements by
    viewModel.announcements.collectAsState()

    val isLoading by
    viewModel.isLoading.collectAsState()

    val error by
    viewModel.error.collectAsState()

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text("Announcements")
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

            error != null -> {

                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(padding),
                    contentAlignment =
                        Alignment.Center
                ) {

                    Text(
                        text = error!!,
                        color =
                            MaterialTheme
                                .colorScheme
                                .error
                    )
                }
            }

            announcements.isEmpty() -> {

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
                            "No announcements available.",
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
                        items = announcements,
                        key = { it.id }
                    ) { announcement ->

                        ParentAnnouncementCard(
                            announcement =
                                announcement
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ParentAnnouncementCard(
    announcement: Announcement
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
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Icon(
                    imageVector =
                        Icons.Default.Campaign,
                    contentDescription = null,
                    modifier =
                        Modifier.size(30.dp)
                )

                Spacer(
                    modifier =
                        Modifier.width(12.dp)
                )

                Text(
                    text =
                        announcement.title,
                    style =
                        MaterialTheme
                            .typography
                            .titleLarge
                )
            }

            Spacer(
                modifier =
                    Modifier.height(12.dp)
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

            HorizontalDivider()

            Spacer(
                modifier =
                    Modifier.height(8.dp)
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