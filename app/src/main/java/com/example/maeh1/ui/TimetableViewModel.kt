package com.example.maeh1.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class TimetableViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    private val _lessons = MutableStateFlow<List<Timetable>>(emptyList())
    val lessons: StateFlow<List<Timetable>> = _lessons

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        loadTimetable()
    }

    private fun normalize(value: String): String {
        return value.trim()
            .replace(Regex("\\s+"), " ")
            .lowercase()
    }

    private fun loadTimetable() {
        val currentUser = FirebaseAuth.getInstance().currentUser

        if (currentUser == null) {
            _error.value = "Please log in to view your timetable."
            _isLoading.value = false
            return
        }

        db.collection("Students")
            .document(currentUser.uid)
            .get()
            .addOnSuccessListener { studentDoc ->

                if (!studentDoc.exists()) {
                    _error.value = "Student profile was not found."
                    _isLoading.value = false
                    return@addOnSuccessListener
                }

                val grade = studentDoc.getString("grade") ?: ""
                val className = studentDoc.getString("className") ?: ""

                val studentClass = normalize("$grade $className")

                Log.d("TIMETABLE", "Student class: $studentClass")

                if (grade.isBlank() || className.isBlank()) {
                    _error.value = "Your grade or class is missing from your student profile."
                    _isLoading.value = false
                    return@addOnSuccessListener
                }

                db.collection("Timetable")
                    .get()
                    .addOnSuccessListener { timetableSnapshot ->

                        val matchingLessons = timetableSnapshot.documents
                            .mapNotNull { document ->
                                document.toObject(Timetable::class.java)
                            }
                            .filter { lesson ->
                                normalize(lesson.className) == studentClass
                            }
                            .sortedWith(
                                compareBy<Timetable> {
                                    dayOrder(it.dayOfWeek)
                                }.thenBy {
                                    it.startTime
                                }
                            )

                        _lessons.value = matchingLessons
                        _isLoading.value = false

                        Log.d(
                            "TIMETABLE",
                            "Matching lessons found: ${matchingLessons.size}"
                        )
                    }
                    .addOnFailureListener { exception ->
                        Log.e("TIMETABLE", "Could not load timetable", exception)
                        _error.value = exception.message
                            ?: "Could not load timetable."
                        _isLoading.value = false
                    }
            }
            .addOnFailureListener { exception ->
                Log.e("TIMETABLE", "Could not load student profile", exception)
                _error.value = exception.message
                    ?: "Could not load student profile."
                _isLoading.value = false
            }
    }

    private fun dayOrder(day: String): Int {
        return when (normalize(day)) {
            "monday" -> 1
            "tuesday" -> 2
            "wednesday" -> 3
            "thursday" -> 4
            "friday" -> 5
            "saturday" -> 6
            "sunday" -> 7
            else -> 8
        }
    }
}
