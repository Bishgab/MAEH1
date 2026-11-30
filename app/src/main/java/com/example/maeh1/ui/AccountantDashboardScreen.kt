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
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth

data class AccountantCard(
    val title: String,
    val icon: ImageVector,
    val route: String
)

@Composable
fun AccountantDashboardScreen(
    navController: NavController
) {

    val cards = listOf(

        AccountantCard(
            title = "Record Payment",
            icon = Icons.Default.ReceiptLong,
            route = Screen.RecordPayment.route
        ),

        AccountantCard(
            title = "Payments",
            icon = Icons.Default.Assessment,
            route = Screen.AccountantPayments.route
        ),

        AccountantCard(
            title = "Fee Balances",
            icon = Icons.Default.AccountBalance,
            route = Screen.AccountantFeeBalances.route
        ),

        AccountantCard(
            title = "Students",
            icon = Icons.Default.Person,
            route = Screen.ManageStudents.route
        )
    )



    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                MaterialTheme.colorScheme.background
            )
    ) {

        // -----------------------------------------
        // HEADER
        // -----------------------------------------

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
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "Accountant Dashboard",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                Text(
                    text = "School Fees & Accounts",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
            }
        }

        // -----------------------------------------
        // CARDS
        // -----------------------------------------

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

                    shape = RoundedCornerShape(16.dp),

                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 8.dp
                    )
                ) {

                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {

                        Icon(
                            imageVector = card.icon,
                            contentDescription = card.title,
                            modifier = Modifier.size(48.dp)
                        )

                        Spacer(
                            modifier = Modifier.height(10.dp)
                        )

                        Text(
                            text = card.title,
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // -----------------------------------------
        // LOGOUT
        // -----------------------------------------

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
                imageVector = Icons.Default.ExitToApp,
                contentDescription = "Logout"
            )

            Spacer(
                modifier = Modifier.width(8.dp)
            )

            Text("Logout")
        }
    }
}

