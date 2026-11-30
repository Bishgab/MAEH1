package com.example.maeh1.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun TeacherDashboardScreen(
    navController: NavController
) {

    var teacher by remember {
        mutableStateOf<Teacher?>(null)
    }

    var isLoading by remember {
        mutableStateOf(true)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    LaunchedEffect(Unit) {

        val user = FirebaseAuth
            .getInstance()
            .currentUser

        if (user == null) {

            errorMessage = "Teacher is not logged in."
            isLoading = false

        } else {

            FirebaseFirestore
                .getInstance()
                .collection("Users")
                .document(user.uid)
                .get()
                .addOnSuccessListener { document ->

                    if (document.exists()) {

                        teacher = Teacher(
                            id = document.id,
                            fullName =
                                document.getString("fullName")
                                    ?: "",
                            email =
                                document.getString("email")
                                    ?: "",
                            phone =
                                document.getString("phone")
                                    ?: "",
                            subject =
                                document.getString("subject")
                                    ?: "",
                            grade =
                                document.getString("grade")
                                    ?: "",
                            className =
                                document.getString("className")
                                    ?: ""
                        )

                    } else {

                        errorMessage =
                            "Teacher profile not found."
                    }

                    isLoading = false
                }
                .addOnFailureListener {

                    errorMessage =
                        it.localizedMessage
                            ?: "Failed to load teacher profile."

                    isLoading = false
                }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Teacher Dashboard",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        when {

            isLoading -> {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {

                    CircularProgressIndicator()
                }
            }

            errorMessage != null -> {

                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error
                )
            }

            teacher != null -> {

                TeacherInformationCard(
                    teacher = teacher!!
                )
            }
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        // MY STUDENTS CARD

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {

                    navController.navigate(
                        Screen.TeacherStudents.route
                    )
                },
            shape = RoundedCornerShape(16.dp)
        ) {

            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                Row(
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.Person,
                        contentDescription =
                            "My Students",
                        modifier =
                            Modifier.size(40.dp)
                    )

                    Spacer(
                        modifier =
                            Modifier.width(16.dp)
                    )

                    Column {

                        Text(
                            text = "My Students",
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
                                "View students assigned to you."
                        )
                    }
                }
            }
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        // ATTENDANCE CARD

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {

                    navController.navigate(
                        Screen.TeacherAttendance.route
                    )
                },
            shape = RoundedCornerShape(16.dp)
        ) {

            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                Row(
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.CalendarMonth,
                        contentDescription =
                            "Attendance",
                        modifier =
                            Modifier.size(40.dp)
                    )

                    Spacer(
                        modifier =
                            Modifier.width(16.dp)
                    )

                    Column {

                        Text(
                            text = "Attendance",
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
                                "Mark students present, absent, or late."
                        )
                    }
                }
            }
        }

        Spacer(
            modifier = Modifier.height(24.dp)
        )

        // LOGOUT BUTTON

        Button(
            onClick = {

                FirebaseAuth
                    .getInstance()
                    .signOut()

                navController.navigate(
                    Screen.Login.route
                ) {

                    popUpTo(
                        navController.graph.startDestinationId
                    ) {
                        inclusive = true
                    }

                    launchSingleTop = true
                }
            },
            modifier = Modifier.fillMaxWidth()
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

@Composable
private fun TeacherInformationCard(
    teacher: Teacher
) {

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {

        Column(
            modifier = Modifier.padding(20.dp)
        ) {

            Row(
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Icon(
                    imageVector =
                        Icons.Default.Person,
                    contentDescription = null,
                    modifier =
                        Modifier.size(50.dp)
                )

                Spacer(
                    modifier =
                        Modifier.width(16.dp)
                )

                Column {

                    Text(
                        text = "Welcome,",
                        style =
                            MaterialTheme
                                .typography
                                .bodyLarge
                    )

                    Text(
                        text = teacher.fullName,
                        style =
                            MaterialTheme
                                .typography
                                .headlineSmall
                    )
                }
            }

            Spacer(
                modifier =
                    Modifier.height(20.dp)
            )

            HorizontalDivider()

            Spacer(
                modifier =
                    Modifier.height(16.dp)
            )

            Text(
                text =
                    "Subject: ${teacher.subject}",
                style =
                    MaterialTheme
                        .typography
                        .bodyLarge
            )

            Spacer(
                modifier =
                    Modifier.height(8.dp)
            )

            Text(
                text =
                    "Grade: ${teacher.grade}",
                style =
                    MaterialTheme
                        .typography
                        .bodyLarge
            )

            Spacer(
                modifier =
                    Modifier.height(8.dp)
            )

            Text(
                text =
                    "Class: ${teacher.className}",
                style =
                    MaterialTheme
                        .typography
                        .bodyLarge
            )
        }
    }
}