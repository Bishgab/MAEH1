package com.example.maeh1.ui



import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class TeacherManageResultsViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    private val _results =
        MutableStateFlow<List<TeacherResult>>(emptyList())

    val results: StateFlow<List<TeacherResult>> = _results

    private val _isLoading =
        MutableStateFlow(false)

    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error =
        MutableStateFlow<String?>(null)

    val error: StateFlow<String?> = _error

    fun loadResults(studentId: String) {

        _isLoading.value = true
        _error.value = null

        db.collection("Results")
            .whereEqualTo(
                "studentId",
                studentId
            )
            .get()
            .addOnSuccessListener { snapshot ->

                val resultList =
                    snapshot.documents.map { document ->

                        TeacherResult(
                            id = document.id,

                            studentId =
                                document.getString(
                                    "studentId"
                                ) ?: "",

                            studentName =
                                document.getString(
                                    "studentName"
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
                                document.getLong(
                                    "year"
                                )?.toInt() ?: 0
                        )
                    }

                _results.value = resultList
                _isLoading.value = false
            }
            .addOnFailureListener { exception ->

                _error.value =
                    exception.localizedMessage
                        ?: "Failed to load results."

                _isLoading.value = false
            }
    }

    fun deleteResult(
        resultId: String,
        studentId: String
    ) {

        db.collection("Results")
            .document(resultId)
            .delete()
            .addOnSuccessListener {

                loadResults(studentId)
            }
            .addOnFailureListener { exception ->

                _error.value =
                    exception.localizedMessage
                        ?: "Failed to delete result."
            }
    }
}