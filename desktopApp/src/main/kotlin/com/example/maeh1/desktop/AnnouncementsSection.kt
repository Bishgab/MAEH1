
package com.example.maeh1.desktop

import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import com.example.shared.model.Announcement

@Composable
fun AnnouncementsSection(
    announcements: List<Announcement>,
    isLoading: Boolean,
    onRefresh: () -> Unit,
    onSave: (Announcement) -> Unit,
    onDelete: (String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var announcementMessage by remember { mutableStateOf("") }

    val scrollState = rememberScrollState()

    Row(
        modifier = Modifier
            .fillMaxSize()
    ) {

        // Entire page scrollable
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(scrollState)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            // Publishing form
            ElevatedCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        "Publish New Announcement",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Announcement Title") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = announcementMessage,
                        onValueChange = { announcementMessage = it },
                        label = { Text("Announcement Message") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4
                    )

                    Button(
                        onClick = {
                            onSave(
                                Announcement(
                                    title = title.trim(),
                                    message = announcementMessage.trim()
                                )
                            )

                            title = ""
                            announcementMessage = ""
                        },
                        enabled = !isLoading &&
                                title.isNotBlank() &&
                                announcementMessage.isNotBlank()
                    ) {
                        Text("Publish Announcement")
                    }
                }
            }

            // Published announcements heading
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Published Announcements",
                    style = MaterialTheme.typography.titleLarge
                )

                OutlinedButton(
                    onClick = onRefresh,
                    enabled = !isLoading
                ) {
                    Text("Refresh")
                }
            }

            if (isLoading) {
                CircularProgressIndicator()
            } else if (announcements.isEmpty()) {
                Text("No announcements have been published yet.")
            } else {

                // All announcement cards
                announcements.forEach { announcement ->

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 3.dp
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {

                            Text(
                                announcement.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                announcement.date,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )

                            HorizontalDivider()

                            Text(
                                announcement.message,
                                style = MaterialTheme.typography.bodyLarge
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = {
                                        onDelete(announcement.id)
                                    },
                                    enabled = !isLoading
                                ) {
                                    Text(
                                        "Delete",
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
        }

        // Full-page scrollbar
        VerticalScrollbar(
            adapter = rememberScrollbarAdapter(scrollState),
            modifier = Modifier
                .fillMaxHeight()
                .width(12.dp)
        )
    }
}

