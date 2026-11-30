package com.example.maeh1.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

typealias StudentResult = com.example.shared.model.StudentResult

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentResultsScreen(
    navController: NavController
) {

    val db = FirebaseFirestore.getInstance()
    val currentUser = FirebaseAuth.getInstance().currentUser

    var results by remember {
        mutableStateOf<List<StudentResult>>(emptyList())
    }

    var isLoading by remember {
        mutableStateOf(true)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    /*
     * Load the currently logged-in student's results
     */
    LaunchedEffect(Unit) {

        if (currentUser == null) {

            isLoading = false
            errorMessage = "You are not logged in."

            return@LaunchedEffect
        }

        val uid = currentUser.uid

        db.collection("Results")
            .whereEqualTo("studentId", uid)
            .get()
            .addOnSuccessListener { documents ->

                results = documents.documents.map { document ->
                    val testMark =
                        document.getDouble("testMark") ?: 0.0

                    val examMark =
                        document.getDouble("examMark") ?: 0.0

                    val totalMark =
                        document.getDouble("totalMark")
                            ?: (testMark + examMark)

                    val percentage =
                        (totalMark / 200.0) * 100.0

                    StudentResult(
                        subject = document.getString("subject") ?: "",
                        term = document.getString("term") ?: "",
                        mark = percentage.toInt()
                    )
                }

                isLoading = false
            }
            .addOnFailureListener { exception ->

                isLoading = false

                errorMessage =
                    exception.localizedMessage
                        ?: "Failed to load results."
            }
    }

    val average =
        if (results.isNotEmpty()) {
            results.map { it.mark }.average()
        } else {
            0.0
        }

    val highest =
        results.maxOfOrNull { it.mark } ?: 0

    val lowest =
        results.minOfOrNull { it.mark } ?: 0

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text("My Results")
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

        }

    ) { padding ->

        Column(

            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)

        ) {

            if (isLoading) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {

                    CircularProgressIndicator()

                }

            } else if (errorMessage != null) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error
                    )

                }

            } else if (results.isEmpty()) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = "No results available yet.",
                        style =
                            MaterialTheme.typography.titleMedium
                    )

                }

            } else {

                /*
                 * SUMMARY CARD
                 */

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        Text(
                            text = "Results Summary",
                            style =
                                MaterialTheme.typography.titleLarge
                        )

                        Spacer(
                            modifier = Modifier.height(10.dp)
                        )

                        Text(
                            "Subjects: ${results.size}"
                        )

                        Text(
                            "Average: ${
                                String.format(
                                    "%.1f",
                                    average
                                )
                            }%"
                        )

                        Text(
                            "Highest: $highest%"
                        )

                        Text(
                            "Lowest: $lowest%"
                        )

                    }

                }

                /*
                 * RESULTS LIST
                 */

                LazyColumn(
                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    items(results) { result ->

                        val passed =
                            result.mark >= 50

                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement =
                                    Arrangement.SpaceBetween,
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Column {

                                    Text(
                                        text = result.subject,
                                        style =
                                            MaterialTheme
                                                .typography
                                                .titleMedium
                                    )

                                    Text(
                                        text = result.term,
                                        style =
                                            MaterialTheme
                                                .typography
                                                .bodyMedium
                                    )

                                }

                                Column(
                                    horizontalAlignment =
                                        Alignment.End
                                ) {

                                    Text(
                                        text = "${result.mark}%",
                                        style =
                                            MaterialTheme
                                                .typography
                                                .titleLarge
                                    )

                                    Text(
                                        text =
                                            if (passed)
                                                "Pass"
                                            else
                                                "Fail",

                                        color =
                                            if (passed)
                                                MaterialTheme
                                                    .colorScheme
                                                    .primary
                                            else
                                                MaterialTheme
                                                    .colorScheme
                                                    .error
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