package com.example.maeh1.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.maeh1.Routes
import com.google.firebase.auth.FirebaseAuth

data class AdminCard(
    val title: String,
    val icon: ImageVector,
    val route: String
)

@Composable
fun AdminDashboardScreen(
    navController: NavController
) {

    val cards = listOf(

        AdminCard(
            title = "Students",
            icon = Icons.Default.Person,
            route = Screen.ManageStudents.route
        ),

        AdminCard(
            title = "Manage Teachers",
            icon = Icons.Default.Person,
            route = Screen.ManageTeachers.route
        ),

        AdminCard(
            title = "Parents",
            icon = Icons.Default.Group,
            route = Screen.ManageParents.route
        ),

        AdminCard(
            title = "Announcements",
            icon = Icons.Default.Campaign,
            route = Screen.ManageAnnouncements.route
        ),

        AdminCard(
            title = "Assignments",
            icon = Icons.Default.Assignment,
            route = Screen.ManageAssignments.route
        ),

        AdminCard(
            title = "Timetable",
            icon = Icons.Default.CalendarMonth,
            route = Screen.ManageTimetable.route
        ),

        AdminCard(
            title = "Results",
            icon = Icons.Default.BarChart,
            route = Screen.ManageResults.route
        ),

        AdminCard(
            title = "Fees",
            icon = Icons.Default.AccountBalance,
            route = Routes.RECORD_PAYMENT
        ),

        AdminCard(
            title = "Admission",
            icon = Icons.Default.School,
            route = Screen.ManageAdmission.route
        ),

        AdminCard(
            title = "Bursary",
            icon = Icons.Default.AccountCircle,
            route = Screen.ManageBursary.route
        ),

        AdminCard(
            title = "School Profile",
            icon = Icons.Default.Business,
            route = Screen.SchoolProfile.route
        ),

        AdminCard(
            title = "Assign Teachers",
            icon = Icons.Default.Person,
            route = Screen.AssignTeacher.route
        ),
                AdminCard(
                title = "Accountants",
        icon = Icons.Default.AccountBalance,
        route = Screen.ManageAccountants.route
    ),

    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                MaterialTheme.colorScheme.background
            )
    ) {

        // HEADER

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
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
                    text = "Administrator Dashboard",
                    style =
                        MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                Text(
                    text = "School Management System",
                    style =
                        MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
            }
        }

        // ADMIN CARDS

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(12.dp)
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
                    elevation =
                        CardDefaults.cardElevation(
                            defaultElevation = 8.dp
                        )
                ) {

                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment =
                            Alignment.CenterHorizontally,
                        verticalArrangement =
                            Arrangement.Center
                    ) {

                        Icon(
                            imageVector = card.icon,
                            contentDescription =
                                card.title,
                            modifier =
                                Modifier.size(48.dp)
                        )

                        Spacer(
                            modifier =
                                Modifier.height(10.dp)
                        )

                        Text(
                            text = card.title,
                            style =
                                MaterialTheme.typography.titleMedium,
                            textAlign =
                                TextAlign.Center
                        )
                    }
                }
            }
        }

        // LOGOUT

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

            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {

            Icon(
                imageVector =
                    Icons.Default.ExitToApp,
                contentDescription = "Logout"
            )

            Spacer(
                modifier =
                    Modifier.width(8.dp)
            )

            Text("Logout")
        }
    }
}