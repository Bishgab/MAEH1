package com.example.maeh1.ui




import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

private data class ParentAttendanceNotification(
    val id: String = "",
    val studentName: String = "",
    val title: String = "",
    val message: String = "",
    val eventType: String = "",
    val receivedAt: String = "",
    val createdAt: String = "",
    val read: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentAttendanceNotificationsScreen(
    navController: NavController
) {
    var notifications by remember {
        mutableStateOf<List<ParentAttendanceNotification>>(emptyList())
    }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }

    val parentUid = FirebaseAuth.getInstance().currentUser?.uid

    LaunchedEffect(parentUid) {
        if (parentUid.isNullOrBlank()) {
            error = "Please sign in again to view your notifications."
            loading = false
            return@LaunchedEffect
        }

        val db = FirebaseFirestore.getInstance()
        var registration: ListenerRegistration? = null

        registration = db.collection("Notifications")
            .whereEqualTo("recipientId", parentUid)
            .whereEqualTo("recipientType", "parent")
            .addSnapshotListener { snapshot, exception ->
                if (exception != null) {
                    error = exception.localizedMessage
                        ?: "Could not load attendance notifications."
                    loading = false
                    return@addSnapshotListener
                }

                notifications = snapshot?.documents
                    ?.map { document ->
                        ParentAttendanceNotification(
                            id = document.id,
                            studentName = document.getString("studentName").orEmpty(),
                            title = document.getString("title").orEmpty(),
                            message = document.getString("message").orEmpty(),
                            eventType = document.getString("eventType").orEmpty(),
                            receivedAt = document.getString("receivedAt").orEmpty(),
                            createdAt = document.getString("createdAt").orEmpty(),
                            read = document.getBoolean("read") ?: false
                        )
                    }
                    ?.sortedByDescending {
                        it.createdAt.ifBlank { it.receivedAt }
                    }
                    ?: emptyList()

                error = ""
                loading = false
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Attendance Notifications") },
                navigationIcon = {
                    IconButton(
                        onClick = { navController.popBackStack() }
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            if (loading) {
                CircularProgressIndicator()
                Text("Loading notifications...")
            } else if (error.isNotBlank()) {
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        // The live Firestore listener will retry when
                        // the screen is reopened.
                        navController.navigate(
                            Screen.ParentAttendanceNotifications.route
                        ) {
                            launchSingleTop = true
                        }
                    }
                ) {
                    Text("Retry")
                }
            } else if (notifications.isEmpty()) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = null
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "No attendance notifications yet.",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "New notifications will appear here when they are saved for your account."
                )
            } else {
                Text(
                    text = "${notifications.size} notification(s)",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(Modifier.height(12.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = notifications,
                        key = { it.id }
                    ) { notification ->
                        Card(
                            modifier = Modifier.fillMaxWidth()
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
                                    Text(
                                        text = notification.title.ifBlank {
                                            "Attendance Update"
                                        },
                                        style =
                                            MaterialTheme.typography.titleMedium
                                    )

                                    Text(
                                        text = if (notification.read) {
                                            "Read"
                                        } else {
                                            "New"
                                        },
                                        color = if (notification.read) {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        } else {
                                            MaterialTheme.colorScheme.primary
                                        },
                                        style =
                                            MaterialTheme.typography.labelMedium
                                    )
                                }

                                Spacer(Modifier.height(6.dp))

                                if (notification.studentName.isNotBlank()) {
                                    Text(
                                        text = "Student: ${notification.studentName}"
                                    )
                                }

                                if (notification.eventType.isNotBlank()) {
                                    Text(
                                        text = "Event: ${notification.eventType}"
                                    )
                                }

                                Text(
                                    text = notification.message.ifBlank {
                                        "Attendance activity recorded."
                                    }
                                )

                                if (notification.receivedAt.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "Recorded at: ${notification.receivedAt}",
                                        style =
                                            MaterialTheme.typography.bodySmall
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
