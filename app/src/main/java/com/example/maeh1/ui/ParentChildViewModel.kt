package com.example.maeh1.ui

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ParentChildViewModel : ViewModel() {

    private val db =
        FirebaseFirestore.getInstance()

    private val _children =
        MutableStateFlow<List<Student>>(emptyList())

    val children: StateFlow<List<Student>> =
        _children

    private val _isLoading =
        MutableStateFlow(false)

    val isLoading: StateFlow<Boolean> =
        _isLoading

    private val _error =
        MutableStateFlow<String?>(null)

    val error: StateFlow<String?> =
        _error

    init {
        loadChildren()
    }

    private fun loadChildren() {

        val parentId =
            FirebaseAuth
                .getInstance()
                .currentUser
                ?.uid

        if (parentId == null) {

            _error.value =
                "Parent is not logged in."

            return
        }

        _isLoading.value = true

        db.collection("Students")
            .whereEqualTo(
                "parentId",
                parentId
            )
            .get()
            .addOnSuccessListener { snapshot ->

                val studentList =
                    snapshot.documents.map { document ->

                        Student(
                            id = document.id,

                            fullName =
                                document.getString(
                                    "fullName"
                                ) ?: "",

                            studentNumber =
                                document.getString(
                                    "studentNumber"
                                ) ?: "",

                            grade =
                                document.getString(
                                    "grade"
                                ) ?: "",

                            className =
                                document.getString(
                                    "className"
                                ) ?: "",

                            parentName =
                                document.getString(
                                    "parentName"
                                ) ?: "",

                            parentPhone =
                                document.getString(
                                    "parentPhone"
                                ) ?: "",

                            email =
                                document.getString(
                                    "email"
                                ) ?: "",

                            teacherId =
                                document.getString(
                                    "teacherId"
                                ) ?: "",

                            parentId =
                                document.getString(
                                    "parentId"
                                ) ?: ""
                        )
                    }

                _children.value =
                    studentList

                _isLoading.value = false
            }
            .addOnFailureListener { exception ->

                _error.value =
                    exception.localizedMessage
                        ?: "Failed to load child."

                _isLoading.value = false
            }
    }
}

