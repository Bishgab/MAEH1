package com.example.maeh1.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ManageParentsViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    private val _parents =
        MutableStateFlow<List<Parent>>(emptyList())

    val parents: StateFlow<List<Parent>> = _parents

    private val _students =
        MutableStateFlow<List<Student>>(emptyList())

    val students: StateFlow<List<Student>> = _students

    private val _isLoading =
        MutableStateFlow(true)

    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error =
        MutableStateFlow<String?>(null)

    val error: StateFlow<String?> = _error

    private val _message =
        MutableStateFlow<String?>(null)

    val message: StateFlow<String?> = _message

    init {
        loadParents()
        loadStudents()
    }

    fun loadParents() {

        db.collection("Users")
            .whereEqualTo("role", "parent")
            .get()
            .addOnSuccessListener { snapshot ->

                _parents.value =
                    snapshot.documents.map { document ->

                        Parent(
                            id = document.id,
                            fullName =
                                document.getString("fullName") ?: "",
                            email =
                                document.getString("email") ?: "",
                            phone =
                                document.getString("phone") ?: ""
                        )
                    }

                checkLoadingFinished()
            }
            .addOnFailureListener { exception ->

                _error.value =
                    exception.localizedMessage
                        ?: "Failed to load parents."

                _isLoading.value = false
            }
    }

    fun loadStudents() {

        db.collection("Students")
            .get()
            .addOnSuccessListener { snapshot ->

                _students.value =
                    snapshot.documents.map { document ->

                        Student(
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
                    }

                checkLoadingFinished()
            }
            .addOnFailureListener { exception ->

                _error.value =
                    exception.localizedMessage
                        ?: "Failed to load students."

                _isLoading.value = false
            }
    }

    private fun checkLoadingFinished() {
        _isLoading.value = false
    }

    fun clearMessage() {
        _message.value = null
    }

    fun addParent(
        context: Context,
        fullName: String,
        email: String,
        phone: String,
        password: String
    ) {

        _error.value = null
        _message.value = null

        val appName = "ParentCreationApp"

        val secondaryApp =
            try {
                FirebaseApp.getInstance(appName)
            } catch (_: IllegalStateException) {

                val options = FirebaseOptions.fromResource(context)

                if (options == null) {

                    _error.value =
                        "Failed to load Firebase configuration."

                    return
                }

                FirebaseApp.initializeApp(
                    context,
                    options,
                    appName
                )
            }

        val secondaryAuth =
            FirebaseAuth.getInstance(secondaryApp)

        secondaryAuth
            .createUserWithEmailAndPassword(
                email.trim(),
                password
            )
            .addOnSuccessListener { authResult ->

                val parentUid =
                    authResult.user?.uid

                if (parentUid == null) {

                    _error.value =
                        "Failed to create parent account."

                    return@addOnSuccessListener
                }

                val parentData: Map<String, Any> =
                    hashMapOf(
                        "fullName" to fullName.trim(),
                        "email" to email.trim(),
                        "phone" to phone.trim(),
                        "role" to "parent"
                    )

                db.collection("Users")
                    .document(parentUid)
                    .set(parentData)
                    .addOnSuccessListener {

                        secondaryAuth.signOut()

                        _message.value =
                            "Parent account created successfully."

                        loadParents()
                    }
                    .addOnFailureListener { exception ->

                        secondaryAuth
                            .currentUser
                            ?.delete()

                        _error.value =
                            exception.localizedMessage
                                ?: "Parent account created, but failed to save details."
                    }
            }
            .addOnFailureListener { exception ->

                _error.value =
                    exception.localizedMessage
                        ?: "Failed to create parent account."
            }
    }

    fun linkStudentToParent(
        studentId: String,
        parent: Parent
    ) {

        val updates: Map<String, Any> =
            mapOf(
                "parentId" to parent.id,
                "parentName" to parent.fullName,
                "parentPhone" to parent.phone
            )

        db.collection("Students")
            .document(studentId)
            .update(updates)
            .addOnSuccessListener {
                loadStudents()
            }
            .addOnFailureListener { exception ->

                _error.value =
                    exception.localizedMessage
                        ?: "Failed to link student."
            }
    }

    fun unlinkStudentFromParent(
        studentId: String
    ) {

        val updates: Map<String, Any> =
            mapOf(
                "parentId" to "",
                "parentName" to "",
                "parentPhone" to ""
            )

        db.collection("Students")
            .document(studentId)
            .update(updates)
            .addOnSuccessListener {
                loadStudents()
            }
            .addOnFailureListener { exception ->

                _error.value =
                    exception.localizedMessage
                        ?: "Failed to unlink student."
            }
    }
}