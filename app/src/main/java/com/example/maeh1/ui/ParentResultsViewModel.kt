package com.example.maeh1.ui

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ParentResultsViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    private val _results =
        MutableStateFlow<List<Result>>(emptyList())

    val results: StateFlow<List<Result>> = _results

    private val _student =
        MutableStateFlow<Student?>(null)

    val student: StateFlow<Student?> = _student

    private val _isLoading =
        MutableStateFlow(false)

    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error =
        MutableStateFlow<String?>(null)

    val error: StateFlow<String?> = _error

    init {
        loadChildAndResults()
    }

    private fun loadChildAndResults() {

        val parentId =
            FirebaseAuth
                .getInstance()
                .currentUser
                ?.uid

        if (parentId == null) {
            _error.value = "Parent is not logged in."
            return
        }

        _isLoading.value = true

        db.collection("Students")
            .whereEqualTo("parentId", parentId)
            .get()
            .addOnSuccessListener { snapshot ->

                if (snapshot.isEmpty) {

                    _error.value =
                        "No child is linked to this parent account."

                    _isLoading.value = false

                    return@addOnSuccessListener
                }

                val document =
                    snapshot.documents.first()

                val child = Student(
                    id = document.id,
                    fullName =
                        document.getString("fullName") ?: "",
                    studentNumber =
                        document.getString("studentNumber") ?: "",
                    grade =
                        document.getString("grade") ?: "",
                    className =
                        document.getString("className") ?: "",
                    parentName =
                        document.getString("parentName") ?: "",
                    parentPhone =
                        document.getString("parentPhone") ?: "",
                    email =
                        document.getString("email") ?: "",
                    teacherId =
                        document.getString("teacherId") ?: "",
                    parentId =
                        document.getString("parentId") ?: ""
                )

                _student.value = child

                loadResults(child.id)
            }
            .addOnFailureListener {

                _error.value =
                    it.localizedMessage
                        ?: "Failed to find child."

                _isLoading.value = false
            }
    }

    private fun loadResults(studentId: String) {

        db.collection("Results")
            .whereEqualTo(
                "studentId",
                studentId
            )
            .get()
            .addOnSuccessListener { snapshot ->

                val resultList =
                    snapshot.documents.mapNotNull { document ->

                        try {

                            Result(
                                id = document.id,
                                studentId =
                                    document.getString(
                                        "studentId"
                                    ) ?: "",
                                subject =
                                    document.getString(
                                        "subject"
                                    ) ?: "",
                                testMark =
                                    document.getDouble(
                                        "testMark"
                                    ) ?: 0.0,
                                examMark =
                                    document.getDouble(
                                        "examMark"
                                    ) ?: 0.0,
                                totalMark =
                                    document.getDouble(
                                        "totalMark"
                                    ) ?: 0.0,
                                term =
                                    document.getString(
                                        "term"
                                    ) ?: "",
                                year =
                                    document.getString(
                                        "year"
                                    ) ?: ""
                            )

                        } catch (
                            exception: Exception
                        ) {

                            null
                        }
                    }

                _results.value = resultList
                _isLoading.value = false
            }
            .addOnFailureListener {

                _error.value =
                    it.localizedMessage
                        ?: "Failed to load results."

                _isLoading.value = false
            }
    }
}

