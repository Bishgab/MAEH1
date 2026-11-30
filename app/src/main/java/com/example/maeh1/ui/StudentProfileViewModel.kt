package com.example.maeh1.ui


import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class StudentProfileViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    private val _student = mutableStateOf(Student())
    val student: State<Student> = _student

    init {

        val uid = FirebaseAuth.getInstance().currentUser?.uid

        if (uid != null) {

            db.collection("Students")
                .document(uid)
                .addSnapshotListener { snapshot, error ->

                    if (error != null) return@addSnapshotListener

                    snapshot?.toObject(Student::class.java)?.let {

                        _student.value = it

                    }

                }

        }

    }

}