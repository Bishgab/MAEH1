package com.example.maeh1.ui



import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ManageAnnouncementsViewModel : ViewModel() {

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

    fun loadAnnouncements() {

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

    fun addAnnouncement(
        title: String,
        message: String
    ) {

        if (title.isBlank() || message.isBlank()) {

            _error.value =
                "Title and message cannot be empty."

            return
        }

        val dateFormat =
            SimpleDateFormat(
                "dd MMM yyyy, HH:mm",
                Locale.getDefault()
            )

        val announcementData =
            hashMapOf(
                "title" to title.trim(),
                "message" to message.trim(),
                "date" to dateFormat.format(Date())
            )

        db.collection("Announcements")
            .add(announcementData)
            .addOnSuccessListener {

                loadAnnouncements()
            }
            .addOnFailureListener { exception ->

                _error.value =
                    exception.localizedMessage
                        ?: "Failed to add announcement."
            }
    }

    fun deleteAnnouncement(
        announcementId: String
    ) {

        db.collection("Announcements")
            .document(announcementId)
            .delete()
            .addOnSuccessListener {

                loadAnnouncements()
            }
            .addOnFailureListener { exception ->

                _error.value =
                    exception.localizedMessage
                        ?: "Failed to delete announcement."
            }
    }
}