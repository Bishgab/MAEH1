package com.example.maeh1.ui



import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageAccountantsScreen(
    navController: NavController
) {

    var accountants by remember {
        mutableStateOf<List<Map<String, String>>>(emptyList())
    }

    var loading by remember {
        mutableStateOf(true)
    }

    val db = FirebaseFirestore.getInstance()

    LaunchedEffect(Unit) {

        db.collection("Accountants")
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    loading = false
                    return@addSnapshotListener
                }

                accountants =
                    snapshot?.documents?.map { document ->

                        mapOf(
                            "id" to document.id,
                            "fullName" to (
                                    document.getString("fullName")
                                        ?: ""
                                    ),
                            "email" to (
                                    document.getString("email")
                                        ?: ""
                                    ),
                            "phone" to (
                                    document.getString("phone")
                                        ?: ""
                                    )
                        )

                    } ?: emptyList()

                loading = false
            }
    }

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text("Manage Accountants")
                },

                navigationIcon = {

                    IconButton(
                        onClick = {
                            navController.popBackStack()
                        }
                    ) {

                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },

        floatingActionButton = {

            FloatingActionButton(
                onClick = {

                    navController.navigate(
                        Screen.AddAccountant.route
                    )
                }
            ) {

                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Accountant"
                )
            }
        }

    ) { padding ->

        if (loading) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {

                CircularProgressIndicator()
            }

        } else if (accountants.isEmpty()) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {

                Column(
                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.AccountBalance,
                        contentDescription = null,
                        modifier =
                            Modifier.size(60.dp)
                    )

                    Spacer(
                        modifier =
                            Modifier.height(12.dp)
                    )

                    Text(
                        "No accountants have been added."
                    )

                    Spacer(
                        modifier =
                            Modifier.height(16.dp)
                    )

                    Button(
                        onClick = {

                            navController.navigate(
                                Screen.AddAccountant.route
                            )
                        }
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.Add,
                            contentDescription = null
                        )

                        Spacer(
                            modifier =
                                Modifier.width(8.dp)
                        )

                        Text("Add Accountant")
                    }
                }
            }

        } else {

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding =
                    PaddingValues(16.dp)
            ) {

                items(accountants.size) { index ->

                    val accountant =
                        accountants[index]

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                vertical = 6.dp
                            )
                    ) {

                        Column(
                            modifier =
                                Modifier.padding(16.dp)
                        ) {

                            Text(
                                text =
                                    accountant["fullName"]
                                        ?: "",
                                style =
                                    MaterialTheme
                                        .typography
                                        .titleLarge
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(6.dp)
                            )

                            Text(
                                text =
                                    "Email: ${
                                        accountant["email"]
                                            ?: ""
                                    }"
                            )

                            Text(
                                text =
                                    "Phone: ${
                                        accountant["phone"]
                                            ?: ""
                                    }"
                            )
                        }
                    }
                }
            }
        }
    }
}