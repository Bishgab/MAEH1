package com.example.maeh1.ui



import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ManageStudentsViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    private val _students = MutableStateFlow<List<Student>>(emptyList())
    val students: StateFlow<List<Student>> = _students

    init {
        loadStudents()
    }

    fun loadStudents() {

        db.collection("Students")
            .get()
            .addOnSuccessListener { result ->

                val list = result.documents.map {

                    Student(
                        id = it.id,
                        fullName = it.getString("fullName") ?: "",
                        studentNumber = it.getString("studentNumber") ?: "",
                        grade = it.getString("grade") ?: "",
                        className = it.getString("className") ?: "",
                        parentName = it.getString("parentName") ?: "",
                        parentPhone = it.getString("parentPhone") ?: "",
                        email = it.getString("email") ?: ""
                    )

                }

                _students.value = list

            }

    }
    fun deleteStudent(studentId: String) {

        db.collection("Students")
            .document(studentId)
            .delete()
            .addOnSuccessListener {
                loadStudents()
            }

    }

}