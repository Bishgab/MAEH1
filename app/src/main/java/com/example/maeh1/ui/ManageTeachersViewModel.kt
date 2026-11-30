package com.example.maeh1.ui



import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ManageTeachersViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    private val _teachers =
        MutableStateFlow<List<Teacher>>(emptyList())

    val teachers: StateFlow<List<Teacher>> = _teachers

    private val _isLoading =
        MutableStateFlow(true)

    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error =
        MutableStateFlow<String?>(null)

    val error: StateFlow<String?> = _error

    init {
        loadTeachers()
    }

    fun loadTeachers() {

        _isLoading.value = true
        _error.value = null

        db.collection("Users")
            .whereEqualTo("role", "teacher")
            .get()
            .addOnSuccessListener { snapshot ->

                val teacherList =
                    snapshot.documents.map { document ->

                        Teacher(
                            id = document.id,
                            fullName = document.getString("fullName") ?: "",
                            email = document.getString("email") ?: "",
                            phone = document.getString("phone") ?: "",
                            subject = document.getString("subject") ?: "",
                            grade = document.getString("grade") ?: "",
                            className = document.getString("className") ?: ""
                        )
                    }

                _teachers.value = teacherList
                _isLoading.value = false
            }
            .addOnFailureListener { exception ->

                _isLoading.value = false

                _error.value =
                    exception.localizedMessage
                        ?: "Failed to load teachers."
            }
    }

    fun deleteTeacher(
        teacherId: String,
        onComplete: (Boolean) -> Unit = {}
    ) {

        db.collection("Users")
            .document(teacherId)
            .delete()
            .addOnSuccessListener {

                _teachers.value =
                    _teachers.value.filter {
                        it.id != teacherId
                    }

                onComplete(true)
            }
            .addOnFailureListener {

                onComplete(false)
            }
    }
}