
package com.example.maeh1.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import androidx.compose.material.icons.filled.Notifications

// ---------------------------------------------------------
// PARENT DASHBOARD CARD
// ---------------------------------------------------------

data class ParentCard(
    val title: String,
    val icon: ImageVector,
    val route: String
)

// ---------------------------------------------------------
// PARENT DASHBOARD
// ---------------------------------------------------------

@Composable
fun ParentDashboardScreen(
    navController: NavController
) {

    val cards = listOf(

        ParentCard(
            title = "My Child",
            icon = Icons.Default.Person,
            route = Screen.ParentChild.route
        ),

        ParentCard(
            title = "Results",
            icon = Icons.Default.Assessment,
            route = Screen.ParentResults.route
        ),

        ParentCard(
            title = "Attendance",
            icon = Icons.Default.CalendarMonth,
            route = Screen.ParentAttendance.route
        ),

        ParentCard(
            title = "Assignments",
            icon = Icons.Default.School,
            route = Screen.ParentAssignments.route
        ),

        ParentCard(
            title = "Announcements",
            icon = Icons.Default.Campaign,
            route = Screen.ParentAnnouncements.route
        ),
        ParentCard(
            title = "Attendance Notifications",
            icon = Icons.Default.Notifications,
            route = Screen.ParentAttendanceNotifications.route
        ),
        ParentCard(
            title = "Fees",
            icon = Icons.Default.AccountBalance,
            route = Screen.ParentFees.route
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        // -------------------------------------------------
        // HEADER
        // -------------------------------------------------

        Card(
            modifier = Modifier
                .fillMaxWidth(),
            shape = RoundedCornerShape(20.dp)
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                Text(
                    text = "Parent Dashboard",
                    style =
                        MaterialTheme
                            .typography
                            .headlineMedium,
                    fontWeight =
                        FontWeight.Bold
                )

                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )

                Text(
                    text = "School Management System",
                    style =
                        MaterialTheme
                            .typography
                            .titleMedium
                )
            }
        }

        Spacer(
            modifier =
                Modifier.height(16.dp)
        )

        // -------------------------------------------------
        // CARDS
        // -------------------------------------------------

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier =
                Modifier.weight(1f),
            contentPadding =
                PaddingValues(4.dp)
        ) {

            items(cards) { card ->

                Card(
                    modifier = Modifier
                        .padding(8.dp)
                        .fillMaxWidth()
                        .height(140.dp)
                        .clickable {

                            navController.navigate(
                                card.route
                            )
                        },

                    shape =
                        RoundedCornerShape(16.dp),

                    elevation =
                        CardDefaults.cardElevation(
                            defaultElevation = 6.dp
                        )
                ) {

                    Column(
                        modifier =
                            Modifier.fillMaxSize(),

                        horizontalAlignment =
                            Alignment.CenterHorizontally,

                        verticalArrangement =
                            Arrangement.Center
                    ) {

                        Icon(
                            imageVector =
                                card.icon,

                            contentDescription =
                                card.title,

                            modifier =
                                Modifier.size(44.dp)
                        )

                        Spacer(
                            modifier =
                                Modifier.height(10.dp)
                        )

                        Text(
                            text =
                                card.title,

                            style =
                                MaterialTheme
                                    .typography
                                    .titleMedium
                        )
                    }
                }
            }
        }

        // -------------------------------------------------
        // LOGOUT
        // -------------------------------------------------

        Button(
            onClick = {

                FirebaseAuth
                    .getInstance()
                    .signOut()

                navController.navigate(
                    Screen.Login.route
                ) {

                    popUpTo(0) {
                        inclusive = true
                    }

                    launchSingleTop = true
                }
            },

            modifier =
                Modifier.fillMaxWidth()
        ) {

            Icon(
                imageVector =
                    Icons.Default.ExitToApp,

                contentDescription =
                    "Logout"
            )

            Spacer(
                modifier =
                    Modifier.width(8.dp)
            )

            Text("Logout")
        }
    }
}

