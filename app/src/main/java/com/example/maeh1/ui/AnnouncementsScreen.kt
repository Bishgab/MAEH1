package com.example.maeh1.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnnouncementsScreen(

    navController: NavController,

    viewModel: AnnouncementViewModel = viewModel()

) {

    val announcements by viewModel.announcements.collectAsState()

    Scaffold(

        topBar = {

            CenterAlignedTopAppBar(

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
                            Icons.Default.ArrowBack,
                            null
                        )

                    }

                },

                colors = TopAppBarDefaults.centerAlignedTopAppBarColors()

            )

        }

    ) { padding ->

        if (announcements.isEmpty()) {

            androidx.compose.foundation.layout.Column(

                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),

                verticalArrangement = Arrangement.Center

            ) {

                Text(
                    "No announcements.",
                    modifier = Modifier.padding(16.dp)
                )

            }

        } else {

            LazyColumn(

                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),

                contentPadding = PaddingValues(16.dp)

            ) {

                items(announcements) { announcement ->

                    Card(

                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),

                        elevation = CardDefaults.cardElevation(6.dp)

                    ) {

                        androidx.compose.foundation.layout.Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Icon(
                                Icons.Default.Campaign,
                                null
                            )

                            Text(
                                announcement.title,
                                style = MaterialTheme.typography.titleLarge
                            )

                            Text(
                                announcement.date,
                                style = MaterialTheme.typography.labelMedium
                            )

                            androidx.compose.foundation.layout.Spacer(
                                modifier = Modifier.padding(4.dp)
                            )

                            Text(
                                announcement.message,
                                style = MaterialTheme.typography.bodyLarge
                            )

                        }

                    }

                }

            }

        }

    }

}