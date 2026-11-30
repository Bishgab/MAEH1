package com.example.maeh1.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SchoolProfileScreen(
    navController: NavController
) {


    val db = FirebaseFirestore.getInstance()

    var schoolName by remember {
        mutableStateOf("")
    }

    var address by remember {
        mutableStateOf("")
    }

    var phone by remember {
        mutableStateOf("")
    }

    var email by remember {
        mutableStateOf("")
    }

    var website by remember {
        mutableStateOf("")
    }

    var principalName by remember {
        mutableStateOf("")
    }

    var description by remember {
        mutableStateOf("")
    }

    var isLoading by remember {
        mutableStateOf(true)
    }

    var isSaving by remember {
        mutableStateOf(false)
    }

    var message by remember {
        mutableStateOf<String?>(null)
    }

    LaunchedEffect(Unit) {

        db.collection("SchoolProfile")
            .document("schoolProfile")
            .get()
            .addOnSuccessListener { document ->

                if (document.exists()) {

                    schoolName =
                        document.getString(
                            "schoolName"
                        ) ?: ""

                    address =
                        document.getString(
                            "address"
                        ) ?: ""

                    phone =
                        document.getString(
                            "phone"
                        ) ?: ""

                    email =
                        document.getString(
                            "email"
                        ) ?: ""

                    website =
                        document.getString(
                            "website"
                        ) ?: ""

                    principalName =
                        document.getString(
                            "principalName"
                        ) ?: ""

                    description =
                        document.getString(
                            "description"
                        ) ?: ""
                }

                isLoading = false
            }
            .addOnFailureListener { exception ->

                message =
                    exception.localizedMessage
                        ?: "Failed to load school profile."

                isLoading = false
            }
    }

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text("School Profile")
                },

                navigationIcon = {

                    IconButton(

                        onClick = {
                            navController.popBackStack()
                        }

                    ) {

                        Icon(

                            imageVector =
                                Icons.Default.ArrowBack,

                            contentDescription =
                                "Back"
                        )
                    }
                }
            )
        }

    ) { padding ->

        if (isLoading) {

            Box(

                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),

                contentAlignment =
                    Alignment.Center
            ) {

                CircularProgressIndicator()
            }

        } else {

            Column(

                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(
                        rememberScrollState()
                    )
                    .padding(16.dp)
            ) {

                Text(

                    text =
                        "School Information",

                    style =
                        MaterialTheme
                            .typography
                            .headlineSmall
                )

                Spacer(
                    modifier =
                        Modifier.height(20.dp)
                )

                OutlinedTextField(

                    value = schoolName,

                    onValueChange = {
                        schoolName = it
                    },

                    label = {
                        Text("School Name")
                    },

                    modifier =
                        Modifier.fillMaxWidth()
                )

                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )

                OutlinedTextField(

                    value = address,

                    onValueChange = {
                        address = it
                    },

                    label = {
                        Text("School Address")
                    },

                    modifier =
                        Modifier.fillMaxWidth()
                )

                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )

                OutlinedTextField(

                    value = phone,

                    onValueChange = {
                        phone = it
                    },

                    label = {
                        Text("Phone Number")
                    },

                    modifier =
                        Modifier.fillMaxWidth()
                )

                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )

                OutlinedTextField(

                    value = email,

                    onValueChange = {
                        email = it
                    },

                    label = {
                        Text("School Email")
                    },

                    modifier =
                        Modifier.fillMaxWidth()
                )

                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )

                OutlinedTextField(

                    value = website,

                    onValueChange = {
                        website = it
                    },

                    label = {
                        Text("Website")
                    },

                    modifier =
                        Modifier.fillMaxWidth()
                )

                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )

                OutlinedTextField(

                    value = principalName,

                    onValueChange = {
                        principalName = it
                    },

                    label = {
                        Text("Principal / Head Name")
                    },

                    modifier =
                        Modifier.fillMaxWidth()
                )

                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )

                OutlinedTextField(

                    value = description,

                    onValueChange = {
                        description = it
                    },

                    label = {
                        Text("School Description")
                    },

                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(140.dp),

                    minLines = 5
                )

                Spacer(
                    modifier =
                        Modifier.height(24.dp)
                )

                Button(

                    onClick = {

                        if (
                            schoolName.isBlank()
                        ) {

                            message =
                                "Please enter the school name."

                            return@Button
                        }

                        isSaving = true

                        message = null

                        val schoolData =
                            hashMapOf(

                                "schoolName" to
                                        schoolName,

                                "address" to
                                        address,

                                "phone" to
                                        phone,

                                "email" to
                                        email,

                                "website" to
                                        website,

                                "principalName" to
                                        principalName,

                                "description" to
                                        description
                            )

                        db.collection(
                            "SchoolProfile"
                        )
                            .document(
                                "schoolProfile"
                            )
                            .set(
                                schoolData
                            )
                            .addOnSuccessListener {

                                isSaving =
                                    false

                                message =
                                    "School profile saved successfully."
                            }
                            .addOnFailureListener {

                                isSaving =
                                    false

                                message =
                                    it.localizedMessage
                                        ?: "Failed to save school profile."
                            }
                    },

                    modifier =
                        Modifier.fillMaxWidth(),

                    enabled =
                        !isSaving
                ) {

                    if (isSaving) {

                        CircularProgressIndicator(
                            modifier =
                                Modifier.size(
                                    22.dp
                                ),

                            strokeWidth =
                                2.dp
                        )

                    } else {

                        Text(
                            "Save School Profile"
                        )
                    }
                }

                message?.let { text ->

                    Spacer(
                        modifier =
                            Modifier.height(16.dp)
                    )

                    Text(

                        text = text,

                        color =
                            if (
                                text.contains(
                                    "successfully"
                                )
                            ) {

                                MaterialTheme
                                    .colorScheme
                                    .primary

                            } else {

                                MaterialTheme
                                    .colorScheme
                                    .error
                            }
                    )
                }

                Spacer(
                    modifier =
                        Modifier.height(30.dp)
                )
            }
        }
    }


}
