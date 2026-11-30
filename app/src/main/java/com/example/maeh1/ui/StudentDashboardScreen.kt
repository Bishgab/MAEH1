package com.example.maeh1.ui

import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.AccountBalance


data class DashboardCard(
    val title: String,
    val icon: ImageVector,
    val route: String
)


@Composable
fun StudentDashboardScreen(
    navController: NavController,
    viewModel: DashboardViewModel = viewModel()
) {

    val cards = listOf(
        DashboardCard(
            "Profile",
            Icons.Default.Person,
            Screen.Profile.route
        ),

        DashboardCard(
            "Bursary",
            Icons.Default.AccountCircle,
            Screen.Bursary.route
        ),

        DashboardCard(
            "Admission",
            Icons.Default.School,
            Screen.Admission.route
        ),

        DashboardCard(
            "Announcements",
            Icons.Default.Campaign,
            Screen.Announcements.route
        ),

        DashboardCard(
            "Fees",
            Icons.Default.AccountBalance,
            route = Screen.StudentFees.route
        ),

        DashboardCard(
            "Results",
            Icons.Default.BarChart,
            Screen.StudentResults.route
        ),

        DashboardCard(
            "Assignments",
            Icons.Default.Assignment,
            Screen.Assignments.route
        ),

        DashboardCard(
            "Timetable",
            Icons.Default.CalendarMonth,
            Screen.Timetable.route
        )
    )

    val student by viewModel.student.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {

        // Student information header
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp)
        ) {

            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = " Midlands Academic",
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = " Excellence Hub",
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Takulandirani!",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = student.fullName,
                    style = MaterialTheme.typography.headlineSmall
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Grade: ${student.grade}",
                    style = MaterialTheme.typography.bodyLarge
                )

                Text(
                    text = "Class: ${student.className}",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }


        // Dashboard cards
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
                        .height(150.dp)
                        .clickable {
                            navController.navigate(card.route)
                        },
                    elevation = CardDefaults.cardElevation(8.dp)
                ) {

                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Icon(
                            imageVector = card.icon,
                            contentDescription = null,
                            modifier = Modifier.size(50.dp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = card.title,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }


        // Logout button
        Button(
            onClick = {

                FirebaseAuth.getInstance().signOut()

                navController.navigate(Screen.Login.route) {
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
                imageVector = Icons.Default.ExitToApp,
                contentDescription = null
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text("Logout")
        }
    }
}





