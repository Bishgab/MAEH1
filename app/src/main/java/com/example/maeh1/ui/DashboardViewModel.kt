package com.example.maeh1.ui


import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class DashboardViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    private val uid = FirebaseAuth.getInstance().currentUser?.uid

    private val _student = MutableStateFlow(Student())

    val student: StateFlow<Student> = _student

    init {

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