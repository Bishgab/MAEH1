package com.example.maeh1.ui


import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class StudentResultsViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    private val _results =
        MutableStateFlow<List<Result>>(emptyList())

    val results: StateFlow<List<Result>> = _results

    private val _isLoading =
        MutableStateFlow(true)

    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error =
        MutableStateFlow<String?>(null)

    val error: StateFlow<String?> = _error

    init {
        loadResults()
    }

    private fun loadResults() {

        val currentStudent = FirebaseAuth.getInstance().currentUser

        if (currentStudent == null) {
            _isLoading.value = false
            _error.value = "You are not logged in."
            return
        }

        val studentId = currentStudent.uid

        db.collection("Results")
            .whereEqualTo("studentId", studentId)
            .get()
            .addOnSuccessListener { snapshot ->

                val resultList =
                    snapshot.documents.map { document ->

                        Result(
                            id = document.id,
                            studentId =
                                document.getString("studentId") ?: "",
                            subject =
                                document.getString("subject") ?: "",
                            testMark =
                                document.getDouble("testMark") ?: 0.0,
                            examMark =
                                document.getDouble("examMark") ?: 0.0,
                            totalMark =
                                document.getDouble("totalMark") ?: 0.0,
                            term =
                                document.getString("term") ?: "",
                            year =
                                document.getString("year") ?: "",
                            teacherId =
                                document.getString("teacherId") ?: ""
                        )

                    }

                _results.value = resultList
                _isLoading.value = false
                _error.value = null

            }
            .addOnFailureListener { exception ->

                _isLoading.value = false

                _error.value =
                    exception.localizedMessage
                        ?: "Failed to load results."

            }

    }
}