package com.example.maeh1.ui

import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ParentAnnouncementsViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    private val _announcements =
        MutableStateFlow<List<Announcement>>(emptyList())

    val announcements: StateFlow<List<Announcement>> =
        _announcements

    private val _isLoading =
        MutableStateFlow(true)

    val isLoading: StateFlow<Boolean> =
        _isLoading

    private val _error =
        MutableStateFlow<String?>(null)

    val error: StateFlow<String?> =
        _error

    init {
        loadAnnouncements()
    }

    private fun loadAnnouncements() {

        _isLoading.value = true
        _error.value = null

        db.collection("Announcements")
            .get()
            .addOnSuccessListener { snapshot ->

                val announcementList =
                    snapshot.documents.map { document ->

                        Announcement(
                            id = document.id,
                            title =
                                document.getString("title") ?: "",
                            message =
                                document.getString("message") ?: "",
                            date =
                                document.getString("date") ?: ""
                        )
                    }

                _announcements.value =
                    announcementList

                _isLoading.value = false
            }
            .addOnFailureListener { exception ->

                _error.value =
                    exception.localizedMessage
                        ?: "Failed to load announcements."

                _isLoading.value = false
            }
    }
}