package com.example.maeh1.desktop

import com.example.maeh1.desktop.firebase.PaymentRecord
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.example.maeh1.desktop.firebase.FirebaseService
import com.example.shared.model.Student
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import java.net.HttpURLConnection
import java.net.URL
import java.io.OutputStreamWriter
import kotlinx.serialization.json.*
import com.example.maeh1.desktop.firebase.SchoolUser
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp
import java.io.File
import java.time.LocalDate
import javax.swing.JFileChooser
import javax.swing.filechooser.FileNameExtensionFilter
import java.util.prefs.Preferences
import com.example.maeh1.desktop.firebase.TimetableEntry
import com.example.maeh1.desktop.firebase.Assignment
import com.example.maeh1.desktop.firebase.AssignmentSubmission
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.example.shared.model.Announcement
import com.example.shared.model.Result




fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "MAEH - School Management System"
    ) {
        MaterialTheme(
            colorScheme = lightColorScheme(
                primary = androidx.compose.ui.graphics.Color(0xFF6750A4),
                secondary = androidx.compose.ui.graphics.Color(0xFF625B71),
                background = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
                surface = androidx.compose.ui.graphics.Color(0xFFFFFFFF)
            )
        ) {
            DesktopApp()
        }
    }
}

@Composable
fun DesktopApp() {
    val firebase = remember { FirebaseService() }
    val scope = rememberCoroutineScope()

    var sessionReady by remember { mutableStateOf(false) }
    var selectedPage by remember { mutableStateOf("Dashboard") }
    var students by remember { mutableStateOf<List<Student>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var teachers by remember { mutableStateOf<List<SchoolUser>>(emptyList()) }
    var parents by remember { mutableStateOf<List<SchoolUser>>(emptyList()) }
    var accountants by remember { mutableStateOf<List<SchoolUser>>(emptyList()) }
    var timetableEntries by remember {
        mutableStateOf<List<TimetableEntry>>(emptyList())
    }
    var payments by remember { mutableStateOf<List<PaymentRecord>>(emptyList()) }
    val attendanceGateway = remember { AttendanceGateway() }
    val enrollmentGateway = remember { FingerprintEnrollmentGateway() }
    var enrollmentBusy by remember { mutableStateOf(false) }
    var enrollmentStudentId by remember { mutableStateOf("") }
    var enrollmentFingerprintId by remember { mutableStateOf(1) }
    var enrollmentStatus by remember { mutableStateOf("Select a student and fingerprint ID to begin.") }

    var attendanceEvents by remember {
        mutableStateOf<List<AttendanceEvent>>(emptyList())
    }
    var assignments by remember {
        mutableStateOf<List<Assignment>>(emptyList())
    }

    var assignmentSubmissions by remember {
        mutableStateOf<List<AssignmentSubmission>>(emptyList())
    }
    var announcements by remember {
        mutableStateOf<List<Announcement>>(emptyList())
    }
    var results by remember {
        mutableStateOf<List<Result>>(emptyList())
    }

    var selectedAssignmentId by remember {
        mutableStateOf("")
    }
    // Scroll states (declared before the early return so composition order stays stable)
    val sidebarScroll = rememberScrollState()
    val contentScroll = rememberScrollState()

    // Start each page at the top when switching sections
    LaunchedEffect(selectedPage) {
        contentScroll.scrollTo(0)
    }

    fun loadStudents() {
        scope.launch {
            isLoading = true
            errorMessage = ""
            try {
                students = firebase.getStudents()
                message = "Student records loaded successfully."
            } catch (e: Exception) {
                errorMessage = e.message ?: "Could not load student records."
            } finally {
                isLoading = false
            }
        }
    }
    fun loadTeachers() {
        scope.launch {
            isLoading = true
            errorMessage = ""
            try {
                teachers = firebase.getUsers("teacher")
                message = "Teachers loaded successfully."
            } catch (e: Exception) {
                errorMessage = e.message ?: "Could not load teachers."
            } finally {
                isLoading = false
            }
        }
    }

    fun loadParents() {
        scope.launch {
            isLoading = true
            errorMessage = ""
            try {
                parents = firebase.getUsers("parent")
                message = "Parents loaded successfully."
            } catch (e: Exception) {
                errorMessage = e.message ?: "Could not load parents."
            } finally {
                isLoading = false
            }
        }
    }
    fun loadAccountants() {
        scope.launch {
            isLoading = true
            errorMessage = ""

            try {
                accountants = firebase.getUsers("accountant")
                message = "Accountants loaded successfully."
            } catch (e: Exception) {
                errorMessage = e.message ?: "Could not load accountants."
            } finally {
                isLoading = false
            }
        }
    }
    fun loadAnnouncements() {
        scope.launch {
            isLoading = true
            errorMessage = ""
            message = ""

            try {
                announcements = firebase.getAnnouncements()
                message = "Announcements loaded successfully."
            } catch (e: Exception) {
                errorMessage =
                    e.message ?: "Could not load announcements."
            } finally {
                isLoading = false
            }
        }
    }
    fun loadResults() {
        scope.launch {
            isLoading = true
            errorMessage = ""
            message = ""

            try {
                results = firebase.getResults()
                message = "Results loaded successfully."
            } catch (e: Exception) {
                errorMessage = e.message ?: "Could not load results."
            } finally {
                isLoading = false
            }
        }
    }
    fun loadPayments() {
        scope.launch {
            isLoading = true
            errorMessage = ""
            try {
                payments = firebase.getPayments()
            } catch (e: Exception) {
                errorMessage = e.message ?: "Could not load payments."
            } finally {
                isLoading = false
            }
        }
    }
    fun loadTimetable() {
        scope.launch {
            isLoading = true
            errorMessage = ""
            message = ""

            try {
                timetableEntries = firebase.getTimetable()
                message = "Timetable loaded successfully."
            } catch (e: Exception) {
                errorMessage = e.message ?: "Could not load timetable."
            } finally {
                isLoading = false
            }
        }
    }
    fun loadAssignments() {
        scope.launch {
            isLoading = true
            errorMessage = ""
            message = ""

            try {
                assignments = firebase.getAssignments()
                message = "Assignments loaded successfully."
            } catch (e: Exception) {
                errorMessage = e.message ?: "Could not load assignments."
            } finally {
                isLoading = false
            }
        }
    }

    fun loadAssignmentSubmissions(assignmentId: String) {
        println("Loading submissions for: $assignmentId")
        scope.launch {
            isLoading = true
            errorMessage = ""
            message = ""

            try {
                selectedAssignmentId = assignmentId
                assignmentSubmissions =
                    firebase.getAssignmentSubmissions(assignmentId)
                println("Submissions found: ${assignmentSubmissions.size}")
            } catch (e: Exception) {
                errorMessage =
                    e.message ?: "Could not load assignment submissions."
                println("Submission error: ${e.message}")
            } finally {
                isLoading = false
            }
        }
    }

    fun loadAttendance() {
        scope.launch {
            isLoading = true
            errorMessage = ""
            message = ""

            try {
                students = firebase.getStudents()
                attendanceEvents = firebase.getAttendance()

                println("FIRESTORE ATTENDANCE COUNT: ${attendanceEvents.size}")

                attendanceEvents.take(3).forEach { event ->
                    println(
                        "Attendance: id=${event.id}, " +
                                "fingerprintId=${event.fingerprintId}, " +
                                "eventType=${event.eventType}, " +
                                "receivedAt=${event.receivedAt}"
                    )
                }

                message = "Attendance records loaded successfully from Firestore."
            } catch (e: Exception) {
                errorMessage = e.message ?: "Could not load attendance records."
            } finally {
                isLoading = false
            }
        }
    }


    DisposableEffect(firebase) {
        onDispose { firebase.close() }
    }

    if (!sessionReady) {
        LoginScreen(
            onLogin = { email, password ->
                scope.launch {
                    isLoading = true
                    errorMessage = ""
                    try {
                        firebase.signIn(email, password)
                        sessionReady = true
                        selectedPage = "Dashboard"
                        loadStudents()
                    } catch (e: Exception) {
                        errorMessage = e.message ?: "Sign-in failed."
                    } finally {
                        isLoading = false
                    }
                }
            },
            isLoading = isLoading,
            errorMessage = errorMessage
        )
        return
    }

    Row(Modifier.fillMaxSize()) {
        // Sidebar with scrollbar
        Row(
            modifier = Modifier
                .width(230.dp)
                .fillMaxHeight()
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(sidebarScroll)
                    .padding(16.dp)
            ) {
                Text(
                    "MAEH",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text("School Management", style = MaterialTheme.typography.bodySmall)

                Spacer(Modifier.height(24.dp))

                val menuItems = listOf(
                    "Dashboard",
                    "Students",
                    "Teachers",
                    "Parents",
                    "Accountants",
                    "Fees",
                    "Results",
                    "Attendance",
                    "Announcements",
                    "Assignments",
                    "Timetable",
                    "Fingerprint Enrollment",
                    "Settings"
                )

                menuItems.forEach { item ->
                    NavigationDrawerItem(
                        label = { Text(item) },
                        selected = selectedPage == item,
                        onClick = {
                            selectedPage = item
                            when (item) {
                                "Students" -> loadStudents()
                                "Accountants" -> loadAccountants()
                                "Attendance" -> loadAttendance()
                                "Dashboard" -> {
                                    loadStudents()
                                    loadTeachers()
                                    loadParents()
                                }
                                "Assignments" -> loadAssignments()
                                "Announcements" -> loadAnnouncements()
                                "Teachers" -> loadTeachers()
                                "Parents" -> loadParents()
                                "Timetable" -> {
                                    loadTeachers()
                                    loadTimetable()
                                }
                                "Results" -> {
                                    loadStudents()
                                    loadResults()
                                }
                                "Fees" -> {
                                    loadStudents()
                                    loadPayments()
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                    )
                }

                Spacer(Modifier.height(24.dp))

                OutlinedButton(
                    onClick = {
                        firebase.session?.let {
                            // Clear the local session. Firebase REST tokens are not
                            // persisted by this desktop implementation.
                        }
                        sessionReady = false
                        students = emptyList()
                        message = ""
                        errorMessage = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Sign Out")
                }
            }

            VerticalScrollbar(
                adapter = rememberScrollbarAdapter(sidebarScroll),
                modifier = Modifier
                    .fillMaxHeight()
                    .width(8.dp)
            )
        }

        VerticalDivider()

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(28.dp)
        ) {
            Text(
                selectedPage,
                style = MaterialTheme.typography.headlineLarge
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Midlands Academic Excellence Hub",
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(Modifier.height(24.dp))

            if (errorMessage.isNotBlank()) {
                Text(
                    errorMessage,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(Modifier.height(8.dp))
            }

            if (message.isNotBlank()) {
                Text(message, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
            }

            when (selectedPage) {
                "Students" -> {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth()
                    ) {
                        StudentsSection(
                            students = students,
                            isLoading = isLoading,
                            onRefresh = { loadStudents() },

                            onSave = { student ->
                                scope.launch {
                                    isLoading = true
                                    errorMessage = ""
                                    message = ""

                                    try {
                                        firebase.saveStudent(student)
                                        students = firebase.getStudents()
                                        message = "Student saved successfully."
                                    } catch (e: Exception) {
                                        errorMessage = e.message ?: "Could not save student."
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            },

                            onCreate = { student, temporaryPassword ->
                                scope.launch {
                                    isLoading = true
                                    errorMessage = ""
                                    message = ""

                                    try {
                                        firebase.createStudentAccount(
                                            student = student,
                                            temporaryPassword = temporaryPassword
                                        )

                                        students = firebase.getStudents()
                                        message = "Student account created successfully."
                                    } catch (e: Exception) {
                                        errorMessage = e.message ?: "Could not create student account."
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            },

                            onDelete = { student ->
                                scope.launch {
                                    isLoading = true
                                    errorMessage = ""
                                    message = ""

                                    try {
                                        firebase.deleteStudent(student.id)
                                        students = firebase.getStudents()
                                        message = "Student deleted successfully."
                                    } catch (e: Exception) {
                                        errorMessage = e.message ?: "Could not delete student."
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            }
                        )
                    }
                }

                "Teachers" -> {
                    Box(Modifier.weight(1f).fillMaxWidth()) {
                        SchoolUsersSection(
                            title = "Teacher Management",
                            role = "teacher",
                            users = teachers,
                            students = students,
                            isLoading = isLoading,
                            onRefresh = { loadTeachers() },
                            onSave = { user ->
                                scope.launch {
                                    isLoading = true
                                    errorMessage = ""
                                    message = ""
                                    try {
                                        firebase.saveUser(user)
                                        teachers = firebase.getUsers("teacher")
                                        message = "Teacher saved successfully."
                                    } catch (e: Exception) {
                                        errorMessage = e.message ?: "Could not save teacher."
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            },
                            onCreate = { user, temporaryPassword ->
                                scope.launch {
                                    isLoading = true
                                    errorMessage = ""
                                    message = ""

                                    try {
                                        firebase.createSchoolUserAccount(
                                            user = user,
                                            temporaryPassword = temporaryPassword
                                        )

                                        teachers = firebase.getUsers("teacher")
                                        message = "Teacher account created successfully."
                                    } catch (e: Exception) {
                                        errorMessage = e.message ?: "Could not create teacher account."
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            },
                            onDelete = { user ->
                                scope.launch {
                                    isLoading = true
                                    errorMessage = ""
                                    message = ""
                                    try {
                                        firebase.deleteUser(user.id)
                                        teachers = firebase.getUsers("teacher")
                                        message = "Teacher deleted successfully."
                                    } catch (e: Exception) {
                                        errorMessage = e.message ?: "Could not delete teacher."
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            }
                        )
                    }
                }
                "Accountants" -> {
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        SchoolUsersSection(
                            title = "Accountant Management",
                            role = "accountant",
                            users = accountants,
                            students = emptyList(),
                            isLoading = isLoading,
                            onRefresh = { loadAccountants() },
                            onCreate = { user, temporaryPassword ->
                                scope.launch {
                                    isLoading = true
                                    errorMessage = ""
                                    message = ""

                                    try {
                                        firebase.createAccountantAccount(
                                            fullName = user.name,
                                            email = user.email,
                                            phone = user.phone,
                                            temporaryPassword = temporaryPassword
                                        )

                                        accountants = firebase.getUsers("accountant")
                                        message = "Accountant account created successfully."

                                    } catch (e: Exception) {
                                        errorMessage =
                                            e.message ?: "Could not create accountant account."
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            },

                            onSave = { user ->
                                errorMessage =
                                    "Editing accountant profiles has not been enabled yet."
                            },

                            onDelete = { user ->
                                errorMessage =
                                    "Accountant deletion has not been enabled yet."
                            }
                        )
                    }
                }

                "Parents" -> {
                    Box(Modifier.weight(1f).fillMaxWidth()) {
                        SchoolUsersSection(
                            title = "Parent Management",
                            role = "parent",
                            users = parents,
                            students = students,
                            isLoading = isLoading,
                            onRefresh = { loadParents() },
                            onSave = { user ->
                                scope.launch {
                                    isLoading = true
                                    errorMessage = ""
                                    message = ""
                                    try {
                                        val previous = parents.firstOrNull { it.id == user.id }
                                        if (previous != null &&
                                            previous.studentId.isNotBlank() &&
                                            previous.studentId != user.studentId
                                        ) {
                                            firebase.unlinkParentFromStudent(previous.id, previous.studentId)
                                        }
                                        firebase.saveUser(user)
                                        if (user.studentId.isNotBlank()) {
                                            firebase.linkParentToStudent(user.id, user.studentId)
                                        }
                                        parents = firebase.getUsers("parent")
                                        students = firebase.getStudents()
                                        message = "Parent saved and student relationship updated successfully."
                                    } catch (e: Exception) {
                                        errorMessage = e.message ?: "Could not save parent."
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            },
                            onCreate = { user, temporaryPassword ->
                                scope.launch {
                                    isLoading = true
                                    errorMessage = ""
                                    message = ""

                                    try {
                                        val createdParent = firebase.createSchoolUserAccount(
                                            user = user,
                                            temporaryPassword = temporaryPassword
                                        )

                                        if (createdParent.studentId.isNotBlank()) {
                                            firebase.linkParentToStudent(
                                                createdParent.id,
                                                createdParent.studentId
                                            )
                                        }

                                        parents = firebase.getUsers("parent")
                                        students = firebase.getStudents()

                                        message = "Parent account created successfully."
                                    } catch (e: Exception) {
                                        errorMessage = e.message ?: "Could not create parent account."
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            },
                            onDelete = { user ->
                                scope.launch {
                                    isLoading = true
                                    errorMessage = ""
                                    message = ""
                                    try {
                                        if (user.studentId.isNotBlank()) {
                                            firebase.unlinkParentFromStudent(user.id, user.studentId)
                                        }
                                        firebase.deleteUser(user.id)
                                        parents = firebase.getUsers("parent")
                                        students = firebase.getStudents()
                                        message = "Parent deleted successfully."
                                    } catch (e: Exception) {
                                        errorMessage = e.message ?: "Could not delete parent."
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            }
                        )
                    }
                }
                "Fees" -> {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth()
                    ) {
                        PaymentsSection(
                            students = students,
                            payments = payments,
                            isLoading = isLoading,
                            onRefresh = {
                                loadStudents()
                                loadPayments()
                            },
                            onSave = { payment ->
                                scope.launch {
                                    isLoading = true
                                    errorMessage = ""
                                    message = ""
                                    try {
                                        firebase.savePayment(payment)
                                        payments = firebase.getPayments()
                                        message = "Payment recorded successfully."
                                    } catch (e: Exception) {
                                        errorMessage = e.message ?: "Could not save payment."
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            },
                            onDelete = { payment ->
                                scope.launch {
                                    isLoading = true
                                    errorMessage = ""
                                    message = ""
                                    try {
                                        firebase.deletePayment(payment.id)
                                        payments = firebase.getPayments()
                                        message = "Payment deleted successfully."
                                    } catch (e: Exception) {
                                        errorMessage = e.message ?: "Could not delete payment."
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            }
                        )
                    }
                }
                "Results" -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .fillMaxHeight()
                    ) {
                        ResultsSection(
                            results = results,
                            students = students,
                            isLoading = isLoading,

                            onRefresh = {
                                loadResults()
                            },

                            onSave = { result ->
                                scope.launch {
                                    isLoading = true
                                    errorMessage = ""
                                    message = ""

                                    try {
                                        firebase.saveResult(result)
                                        results = firebase.getResults()
                                        message = "Result saved successfully."
                                    } catch (e: Exception) {
                                        errorMessage =
                                            e.message ?: "Could not save result."
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            },

                            onDelete = { resultId ->
                                scope.launch {
                                    isLoading = true
                                    errorMessage = ""
                                    message = ""

                                    try {
                                        firebase.deleteResult(resultId)
                                        results = firebase.getResults()
                                        message = "Result deleted successfully."
                                    } catch (e: Exception) {
                                        errorMessage =
                                            e.message ?: "Could not delete result."
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            }
                        )
                    }
                }

                "Announcements" -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        AnnouncementsSection(
                            announcements = announcements,
                            isLoading = isLoading,

                            onRefresh = {
                                loadAnnouncements()
                            },

                            onSave = { announcement ->
                                scope.launch {
                                    isLoading = true
                                    errorMessage = ""
                                    message = ""

                                    try {
                                        firebase.saveAnnouncement(announcement)

                                        announcements = firebase.getAnnouncements()

                                        message = "Announcement published successfully."
                                    } catch (e: Exception) {
                                        errorMessage =
                                            e.message ?: "Could not publish announcement."
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            },

                            onDelete = { announcementId ->
                                scope.launch {
                                    isLoading = true
                                    errorMessage = ""
                                    message = ""

                                    try {
                                        firebase.deleteAnnouncement(announcementId)

                                        announcements = firebase.getAnnouncements()

                                        message = "Announcement deleted successfully."
                                    } catch (e: Exception) {
                                        errorMessage =
                                            e.message ?: "Could not delete announcement."
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            }
                        )
                    }
                }


                "Assignments" -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .fillMaxHeight()
                    ) {
                        AssignmentsSection(
                            assignments = assignments,
                            submissions = assignmentSubmissions,
                            teachers = teachers,
                            students = students,
                            isLoading = isLoading,
                            selectedAssignmentId = selectedAssignmentId,

                            onRefresh = {
                                loadAssignments()
                            },

                            onSelectAssignment = { assignmentId: String ->
                                loadAssignmentSubmissions(assignmentId)
                            },

                            onSaveAssignment = { assignment: Assignment ->
                                scope.launch {
                                    isLoading = true
                                    errorMessage = ""
                                    message = ""

                                    try {
                                        firebase.saveAssignment(assignment)
                                        assignments = firebase.getAssignments()
                                        message = "Assignment saved successfully."
                                    } catch (e: Exception) {
                                        errorMessage =
                                            e.message ?: "Could not save assignment."
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            },

                            onDeleteAssignment = { assignmentId: String ->
                                scope.launch {
                                    isLoading = true
                                    errorMessage = ""
                                    message = ""

                                    try {
                                        firebase.deleteAssignment(assignmentId)
                                        assignments = firebase.getAssignments()
                                        assignmentSubmissions = emptyList()
                                        selectedAssignmentId = ""
                                        message = "Assignment deleted successfully."
                                    } catch (e: Exception) {
                                        errorMessage =
                                            e.message ?: "Could not delete assignment."
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            },

                            onGradeSubmission = {
                                    submissionId: String,
                                    mark: Double,
                                    feedback: String ->

                                scope.launch {
                                    isLoading = true
                                    errorMessage = ""
                                    message = ""

                                    try {
                                        firebase.gradeAssignmentSubmission(
                                            submissionId = submissionId,
                                            mark = mark,
                                            feedback = feedback
                                        )

                                        assignmentSubmissions =
                                            firebase.getAssignmentSubmissions(
                                                selectedAssignmentId
                                            )

                                        message = "Submission graded successfully."
                                    } catch (e: Exception) {
                                        errorMessage =
                                            e.message ?: "Could not grade submission."
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            }
                        )
                    }
                }

                "Fingerprint Enrollment" -> {
                    FingerprintEnrollmentSection(
                        students = students,
                        isBusy = enrollmentBusy,
                        status = enrollmentStatus,
                        selectedStudentId = enrollmentStudentId,
                        selectedFingerprintId = enrollmentFingerprintId,
                        onStudentSelected = { enrollmentStudentId = it },
                        onFingerprintSelected = { enrollmentFingerprintId = it },
                        onRefresh = { loadStudents() },
                        onStart = {
                            val student = students.firstOrNull { it.id == enrollmentStudentId }
                            if (student == null) {
                                errorMessage = "Please select a student."
                            } else if (student.fingerprintId != null) {
                                errorMessage = "This student already has fingerprint ID ${student.fingerprintId}."
                            } else {
                                scope.launch {
                                    enrollmentBusy = true
                                    errorMessage = ""
                                    enrollmentStatus = "Sending enrollment request to gateway..."
                                    try {
                                        val requestId = withContext(Dispatchers.IO) {
                                            enrollmentGateway.start(
                                                student.id, student.fullName, enrollmentFingerprintId
                                            )
                                        }
                                        enrollmentStatus = "Request accepted. Place the selected student's finger on the sensor..."
                                        var terminalStatus = ""
                                        var terminalMessage = ""
                                        for (attempt in 0 until 180) {
                                            delay(2000)
                                            val result = withContext(Dispatchers.IO) {
                                                enrollmentGateway.status(requestId)
                                            }
                                            terminalStatus = result.first
                                            terminalMessage = result.second
                                            enrollmentStatus = "Status: $terminalStatus. $terminalMessage"
                                            if (terminalStatus in listOf("success", "failed", "cancelled")) break
                                        }
                                        if (terminalStatus == "success") {
                                            firebase.saveStudent(student.copy(fingerprintId = enrollmentFingerprintId))
                                            students = firebase.getStudents()
                                            enrollmentStatus = "Enrollment successful. Fingerprint ID $enrollmentFingerprintId saved to Firebase."
                                            message = "Fingerprint enrollment completed for ${student.fullName}."
                                        } else if (terminalStatus.isBlank() || terminalStatus == "running" || terminalStatus == "pending") {
                                            enrollmentStatus = "Timed out waiting for ESP32. Check the sensor and gateway, then refresh before retrying."
                                        } else {
                                            errorMessage = "Enrollment $terminalStatus: $terminalMessage"
                                        }
                                    } catch (e: Exception) {
                                        errorMessage = e.message ?: "Fingerprint enrollment failed."
                                        enrollmentStatus = errorMessage
                                    } finally {
                                        enrollmentBusy = false
                                    }
                                }
                            }
                        }
                    )
                }
                "Attendance" -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        AttendanceSection(
                            events = attendanceEvents,
                            students = students,
                            isLoading = isLoading,
                            onRefresh = { loadAttendance() },
                            onNotifyParent = { event, student ->
                                scope.launch {
                                    isLoading = true
                                    errorMessage = ""
                                    message = ""
                                    try {
                                        firebase.saveAttendanceNotification(
                                            parentId = student.parentId,
                                            studentId = student.id,
                                            studentName = student.fullName,
                                            fingerprintId = event.fingerprintId,
                                            eventType = event.eventType,
                                            receivedAt = event.receivedAt
                                        )
                                        message = "Attendance notification saved for ${student.parentName.ifBlank { student.fullName }}'s parent."
                                    } catch (e: Exception) {
                                        errorMessage = e.message ?: "Could not save the parent attendance notification."
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            }
                        )
                    }
                }
                "Settings" -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        SettingsSection()
                    }
                }
                "Timetable" -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .fillMaxHeight()
                    ) {
                        TimetableSection(
                            entries = timetableEntries,
                            teachers = teachers,
                            isLoading = isLoading,
                            onRefresh = { loadTimetable() },
                            onSave = { entry ->
                                scope.launch {
                                    isLoading = true
                                    errorMessage = ""
                                    message = ""

                                    try {
                                        firebase.saveTimetableEntry(entry)
                                        timetableEntries = firebase.getTimetable()
                                        message = "Timetable lesson saved successfully."
                                    } catch (e: Exception) {
                                        errorMessage = e.message
                                            ?: "Could not save timetable lesson."
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            },
                            onDelete = { id ->
                                scope.launch {
                                    isLoading = true
                                    errorMessage = ""
                                    message = ""

                                    try {
                                        firebase.deleteTimetableEntry(id)
                                        timetableEntries = firebase.getTimetable()
                                        message = "Timetable lesson deleted successfully."
                                    } catch (e: Exception) {
                                        errorMessage = e.message
                                            ?: "Could not delete timetable lesson."
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            }
                        )
                    }
                }
                else -> {
                    Row(
                        modifier = Modifier.weight(1f).fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.weight(1f).fillMaxHeight()
                                .verticalScroll(contentScroll)
                        ) {
                            if (selectedPage == "Dashboard") {
                                Text("School Overview", style = MaterialTheme.typography.titleLarge)
                                Spacer(Modifier.height(16.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    DashboardCard("Students", students.size.toString(), Modifier.weight(1f))
                                    DashboardCard("Teachers", teachers.size.toString(), Modifier.weight(1f))
                                    DashboardCard("Parents", parents.size.toString(), Modifier.weight(1f))
                                    DashboardCard("Attendance", "—", Modifier.weight(1f))
                                }
                                Spacer(Modifier.height(24.dp))
                                if (isLoading) CircularProgressIndicator()
                                else Text("Counts are based on records loaded from Firestore.")
                                Spacer(Modifier.height(12.dp))
                                OutlinedButton(onClick = {
                                    loadStudents()
                                    loadTeachers()
                                    loadParents()
                                }) { Text("Refresh Dashboard") }
                            } else {
                                Text("$selectedPage section", style = MaterialTheme.typography.titleLarge)
                                Spacer(Modifier.height(12.dp))
                                Text("This section will be connected to Firebase in the next implementation batch.")
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        VerticalScrollbar(
                            adapter = rememberScrollbarAdapter(contentScroll),
                            modifier = Modifier.fillMaxHeight().width(12.dp)
                        )
                    }
                }
            }
        }
    }
}


@Composable
fun TimetableSection(
    entries: List<TimetableEntry>,
    teachers: List<SchoolUser>,
    isLoading: Boolean,
    onRefresh: () -> Unit,
    onSave: (TimetableEntry) -> Unit,
    onDelete: (String) -> Unit
) {
    var editingId by remember { mutableStateOf("") }
    var className by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var teacherId by remember { mutableStateOf("") }
    var teacherName by remember { mutableStateOf("") }
    var dayOfWeek by remember { mutableStateOf("Monday") }
    var startTime by remember { mutableStateOf("08:00") }
    var endTime by remember { mutableStateOf("09:00") }
    var room by remember { mutableStateOf("") }
    var academicYear by remember { mutableStateOf("") }
    var term by remember { mutableStateOf("Term 1") }
    var formMessage by remember { mutableStateOf("") }

    var teacherMenuExpanded by remember { mutableStateOf(false) }
    var dayMenuExpanded by remember { mutableStateOf(false) }
    var termMenuExpanded by remember { mutableStateOf(false) }

    val days = listOf(
        "Monday",
        "Tuesday",
        "Wednesday",
        "Thursday",
        "Friday",
        "Saturday",
        "Sunday"
    )

    val terms = listOf("Term 1", "Term 2", "Term 3")

    val scrollState = rememberScrollState()

    val timeRegex = Regex("""([01]\d|2[0-3]):[0-5]\d""")

    val overlaps = entries.filter { existing ->
        existing.id != editingId &&
                existing.dayOfWeek == dayOfWeek &&
                startTime.matches(timeRegex) &&
                endTime.matches(timeRegex) &&
                startTime < existing.endTime &&
                endTime > existing.startTime &&
                (
                        existing.className.equals(
                            className.trim(),
                            ignoreCase = true
                        ) ||
                                (
                                        teacherId.isNotBlank() &&
                                                existing.teacherId == teacherId
                                        )
                        )
    }

    // Main layout: content on the left and scrollbar on the right.
    Row(
        modifier = Modifier.fillMaxSize()
    ) {

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(20.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Text(
                text = "School Timetable",
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                text = "Create and manage lessons for each class.",
                style = MaterialTheme.typography.bodyMedium
            )

            // Class and subject
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = className,
                    onValueChange = { className = it },
                    label = { Text("Class (e.g. Form 1A)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Subject") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            // Teacher selection
            Text(
                "Teacher",
                style = MaterialTheme.typography.titleMedium
            )

            Box {
                OutlinedButton(
                    onClick = { teacherMenuExpanded = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (teacherName.isBlank()) {
                            "Select teacher"
                        } else {
                            teacherName
                        }
                    )
                }

                DropdownMenu(
                    expanded = teacherMenuExpanded,
                    onDismissRequest = {
                        teacherMenuExpanded = false
                    }
                ) {
                    teachers.forEach { teacher ->
                        DropdownMenuItem(
                            text = { Text(teacher.name) },
                            onClick = {
                                teacherId = teacher.id
                                teacherName = teacher.name
                                teacherMenuExpanded = false
                            }
                        )
                    }
                }
            }

            // Day and lesson times
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedButton(
                        onClick = { dayMenuExpanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(dayOfWeek)
                    }

                    DropdownMenu(
                        expanded = dayMenuExpanded,
                        onDismissRequest = {
                            dayMenuExpanded = false
                        }
                    ) {
                        days.forEach { day ->
                            DropdownMenuItem(
                                text = { Text(day) },
                                onClick = {
                                    dayOfWeek = day
                                    dayMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = startTime,
                    onValueChange = { startTime = it },
                    label = { Text("Start (HH:MM)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

                OutlinedTextField(
                    value = endTime,
                    onValueChange = { endTime = it },
                    label = { Text("End (HH:MM)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            // Room, academic year and term
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = room,
                    onValueChange = { room = it },
                    label = { Text("Classroom / Room") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

                OutlinedTextField(
                    value = academicYear,
                    onValueChange = { academicYear = it },
                    label = { Text("Academic Year (e.g. 2026)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

                Box(modifier = Modifier.weight(1f)) {
                    OutlinedButton(
                        onClick = { termMenuExpanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(term)
                    }

                    DropdownMenu(
                        expanded = termMenuExpanded,
                        onDismissRequest = {
                            termMenuExpanded = false
                        }
                    ) {
                        terms.forEach { selectedTerm ->
                            DropdownMenuItem(
                                text = { Text(selectedTerm) },
                                onClick = {
                                    term = selectedTerm
                                    termMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Overlap warning
            if (overlaps.isNotEmpty()) {
                Text(
                    text = "Warning: this lesson overlaps with ${overlaps.size} existing lesson(s) for the same class or teacher.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            // Form validation message
            if (formMessage.isNotBlank()) {
                Text(
                    text = formMessage,
                    color = MaterialTheme.colorScheme.error
                )
            }

            // Save, refresh and cancel buttons
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        formMessage = ""

                        when {
                            className.isBlank() -> {
                                formMessage = "Please enter a class."
                            }

                            subject.isBlank() -> {
                                formMessage = "Please enter a subject."
                            }

                            !startTime.matches(timeRegex) -> {
                                formMessage =
                                    "Enter a valid start time, e.g. 08:00."
                            }

                            !endTime.matches(timeRegex) -> {
                                formMessage =
                                    "Enter a valid end time, e.g. 09:00."
                            }

                            startTime >= endTime -> {
                                formMessage =
                                    "End time must be later than start time."
                            }

                            overlaps.isNotEmpty() -> {
                                formMessage =
                                    "Resolve the timetable overlap before saving."
                            }

                            else -> {
                                onSave(
                                    TimetableEntry(
                                        id = editingId,
                                        className = className.trim(),
                                        subject = subject.trim(),
                                        teacherId = teacherId,
                                        teacherName = teacherName,
                                        dayOfWeek = dayOfWeek,
                                        startTime = startTime,
                                        endTime = endTime,
                                        room = room.trim(),
                                        academicYear = academicYear.trim(),
                                        term = term
                                    )
                                )

                                editingId = ""
                                className = ""
                                subject = ""
                                teacherId = ""
                                teacherName = ""
                                dayOfWeek = "Monday"
                                startTime = "08:00"
                                endTime = "09:00"
                                room = ""
                                academicYear = ""
                                term = "Term 1"
                                formMessage = ""
                            }
                        }
                    }
                ) {
                    Text(
                        if (editingId.isBlank()) {
                            "Save Lesson"
                        } else {
                            "Update Lesson"
                        }
                    )
                }

                OutlinedButton(
                    onClick = onRefresh,
                    enabled = !isLoading
                ) {
                    Text(
                        if (isLoading) {
                            "Loading..."
                        } else {
                            "Refresh Timetable"
                        }
                    )
                }

                if (editingId.isNotBlank()) {
                    OutlinedButton(
                        onClick = {
                            editingId = ""
                            className = ""
                            subject = ""
                            teacherId = ""
                            teacherName = ""
                            dayOfWeek = "Monday"
                            startTime = "08:00"
                            endTime = "09:00"
                            room = ""
                            academicYear = ""
                            term = "Term 1"
                            formMessage = ""
                        }
                    ) {
                        Text("Cancel Edit")
                    }
                }
            }

            HorizontalDivider()

            // Saved lessons
            Text(
                text = "Saved Lessons (${entries.size})",
                style = MaterialTheme.typography.titleLarge
            )

            if (entries.isEmpty()) {
                Text("No timetable entries have been saved yet.")
            } else {
                entries.forEach { entry ->
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${entry.dayOfWeek}: ${entry.startTime}–${entry.endTime}",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                "Class: ${entry.className} | Subject: ${entry.subject}"
                            )

                            Text(
                                "Teacher: ${entry.teacherName.ifBlank { "Not assigned" }}"
                            )

                            Text(
                                "Room: ${entry.room.ifBlank { "Not specified" }}"
                            )

                            Text(
                                "Academic year: ${entry.academicYear.ifBlank { "Not specified" }} | ${entry.term}"
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TextButton(
                                    onClick = {
                                        editingId = entry.id
                                        className = entry.className
                                        subject = entry.subject
                                        teacherId = entry.teacherId
                                        teacherName = entry.teacherName
                                        dayOfWeek = entry.dayOfWeek
                                        startTime = entry.startTime
                                        endTime = entry.endTime
                                        room = entry.room
                                        academicYear = entry.academicYear
                                        term = entry.term.ifBlank { "Term 1" }
                                        formMessage = ""

                                        // Return to the form when editing.
                                        // The user can then see the selected lesson fields.
                                    }
                                ) {
                                    Text("Edit")
                                }

                                TextButton(
                                    onClick = {
                                        onDelete(entry.id)
                                    }
                                ) {
                                    Text(
                                        "Delete",
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Visible vertical scrollbar
        VerticalScrollbar(
            adapter = rememberScrollbarAdapter(scrollState),
            modifier = Modifier
                .fillMaxHeight()
                .width(12.dp)
        )
    }
}

@Composable
fun LoginScreen(
    onLogin: (String, String) -> Unit,
    isLoading: Boolean,
    errorMessage: String
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .widthIn(min = 320.dp, max = 440.dp)
                .padding(24.dp)
        ) {
            Column(Modifier.padding(28.dp)) {
                Text(
                    "MAEH",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text("School Management System")
                Spacer(Modifier.height(24.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email address") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(Modifier.height(16.dp))

                if (errorMessage.isNotBlank()) {
                    Text(
                        errorMessage,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(Modifier.height(12.dp))
                }

                Button(
                    onClick = { onLogin(email, password) },
                    enabled = !isLoading && email.isNotBlank() && password.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Sign In")
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.height(110.dp)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(value, style = MaterialTheme.typography.headlineMedium)
        }
    }
}


@Composable
fun StudentsSection(
    students: List<Student>,
    isLoading: Boolean,
    onRefresh: () -> Unit,
    onSave: (Student) -> Unit,
    onCreate: (Student, String) -> Unit,
    onDelete: (Student) -> Unit
) {
    var searchText by remember { mutableStateOf("") }
    var selectedStudent by remember { mutableStateOf<Student?>(null) }
    var isAdding by remember { mutableStateOf(false) }
    var isEditing by remember { mutableStateOf(false) }
    var showDeleteConfirmation by remember { mutableStateOf(false) }
    var formError by remember { mutableStateOf("") }
    var temporaryPassword by remember { mutableStateOf("") }

    // Student form fields
    var name by remember { mutableStateOf("") }
    var number by remember { mutableStateOf("") }
    var grade by remember { mutableStateOf("") }
    var className by remember { mutableStateOf("") }
    var parentName by remember { mutableStateOf("") }
    var parentPhone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }

    val listState = rememberLazyListState()
    val detailScroll = rememberScrollState()

    fun clearForm() {
        name = ""
        number = ""
        grade = ""
        className = ""
        parentName = ""
        parentPhone = ""
        email = ""
        formError = ""
        temporaryPassword = ""
    }

    fun populateForm(student: Student) {
        name = student.fullName
        number = student.studentNumber
        grade = student.grade
        className = student.className
        parentName = student.parentName
        parentPhone = student.parentPhone
        email = student.email
        formError = ""
    }

    val filteredStudents = students.filter {
        it.fullName.contains(searchText, true) ||
                it.studentNumber.contains(searchText, true) ||
                it.grade.contains(searchText, true) ||
                it.className.contains(searchText, true)
    }

    Column(Modifier.fillMaxSize()) {

        Text(
            "Student Management",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(8.dp))

        Text("${students.size} student records loaded from Firestore")

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            label = { Text("Search students") },
            placeholder = { Text("Name, number, grade or class") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {

            Button(
                onClick = {
                    clearForm()
                    selectedStudent = null
                    isAdding = true
                    isEditing = false
                }
            ) {
                Text("Add Student")
            }

            OutlinedButton(onClick = onRefresh) {
                Text("Refresh")
            }

            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp
                )
            }
        }

        if (formError.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                formError,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // LEFT: Student list
            Column(
                modifier = Modifier
                    .weight(1.4f)
                    .fillMaxHeight()
            ) {

                Row(Modifier.fillMaxWidth()) {
                    Text("Name", Modifier.weight(2f))
                    Text("Student No.", Modifier.weight(1.4f))
                    Text("Grade", Modifier.weight(1f))
                    Text("Class", Modifier.weight(1f))
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {

                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {

                        items(
                            filteredStudents,
                            key = { it.id }
                        ) { student ->

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedStudent = student
                                        populateForm(student)
                                        isAdding = false
                                        isEditing = false
                                    }
                                    .padding(vertical = 12.dp),
                                horizontalArrangement =
                                    Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    student.fullName,
                                    Modifier.weight(2f)
                                )

                                Text(
                                    student.studentNumber,
                                    Modifier.weight(1.4f)
                                )

                                Text(
                                    student.grade,
                                    Modifier.weight(1f)
                                )

                                Text(
                                    student.className,
                                    Modifier.weight(1f)
                                )
                            }

                            HorizontalDivider()
                        }
                    }

                    VerticalScrollbar(
                        adapter = rememberScrollbarAdapter(listState),
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(12.dp)
                    )
                }
            }

            // RIGHT: Student details and form
            Card(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.surfaceVariant
                )
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp)
                ) {

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(detailScroll)
                    ) {

                        if (isAdding || isEditing) {

                            Text(
                                if (isAdding) "Add New Student"
                                else "Edit Student",
                                style = MaterialTheme.typography.titleLarge
                            )

                            Spacer(Modifier.height(12.dp))

                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text("Full Name") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = number,
                                onValueChange = { number = it },
                                label = { Text("Student Number") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = grade,
                                onValueChange = { grade = it },
                                label = { Text("Grade") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = className,
                                onValueChange = { className = it },
                                label = { Text("Class") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = parentName,
                                onValueChange = { parentName = it },
                                label = { Text("Parent Name") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = parentPhone,
                                onValueChange = { parentPhone = it },
                                label = { Text("Parent Phone") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text("Email") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            Spacer(Modifier.height(12.dp))
                            if (isAdding) {
                                OutlinedTextField(
                                    value = temporaryPassword,
                                    onValueChange = { temporaryPassword = it },
                                    label = { Text("Temporary Password") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    visualTransformation = PasswordVisualTransformation()
                                )

                                Spacer(Modifier.height(12.dp))
                            }

                            Button(
                                onClick = {
                                    if (
                                        name.isBlank() ||
                                        number.isBlank() ||
                                        grade.isBlank() ||
                                        className.isBlank()
                                    ) {
                                        formError =
                                            "Name, student number, grade and class are required."
                                    } else if (isAdding && temporaryPassword.length < 6) {
                                        formError =
                                            "Temporary password must contain at least 6 characters."
                                    } else {
                                        val existing = selectedStudent

                                        val student = Student(
                                            id = if (isEditing) {
                                                existing?.id.orEmpty()
                                            } else {
                                                ""
                                            },
                                            fullName = name.trim(),
                                            studentNumber = number.trim(),
                                            grade = grade.trim(),
                                            className = className.trim(),
                                            parentName = parentName.trim(),
                                            parentPhone = parentPhone.trim(),
                                            email = email.trim(),
                                            teacherId = existing?.teacherId.orEmpty(),
                                            parentId = existing?.parentId.orEmpty()
                                        )

                                        if (isAdding) {
                                            onCreate(student, temporaryPassword)
                                        } else {
                                            onSave(student)
                                        }

                                        isAdding = false
                                        isEditing = false
                                        selectedStudent = student
                                        temporaryPassword = ""
                                        formError = ""
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !isLoading
                            ) {
                                Text(if (isAdding) "Create Student Account" else "Save Changes")
                            }

                            OutlinedButton(
                                onClick = {
                                    isAdding = false
                                    isEditing = false
                                    formError = ""
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Cancel")
                            }

                        } else {

                            val student = selectedStudent

                            if (student == null) {

                                Text("Select a student to view details.")

                            } else {

                                Text(
                                    "Student Details",
                                    style = MaterialTheme.typography.titleLarge
                                )

                                Spacer(Modifier.height(16.dp))

                                StudentDetail("Full Name", student.fullName)
                                StudentDetail("Student Number", student.studentNumber)
                                StudentDetail("Grade", student.grade)
                                StudentDetail("Class", student.className)
                                StudentDetail("Parent Name", student.parentName)
                                StudentDetail("Parent Phone", student.parentPhone)
                                StudentDetail("Email", student.email)

                                Spacer(Modifier.height(20.dp))

                                Button(
                                    onClick = {
                                        populateForm(student)
                                        isEditing = true
                                        isAdding = false
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Edit Student")
                                }

                                Spacer(Modifier.height(8.dp))

                                OutlinedButton(
                                    onClick = {
                                        showDeleteConfirmation = true
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor =
                                            MaterialTheme.colorScheme.error
                                    )
                                ) {
                                    Text("Delete Student")
                                }
                            }
                        }
                    }

                    Spacer(Modifier.width(8.dp))

                    VerticalScrollbar(
                        adapter = rememberScrollbarAdapter(detailScroll),
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(12.dp)
                    )
                }
            }
        }
    }

    // Delete confirmation
    if (showDeleteConfirmation && selectedStudent != null) {

        AlertDialog(
            onDismissRequest = {
                showDeleteConfirmation = false
            },
            title = {
                Text("Delete Student?")
            },
            text = {
                Text(
                    "Delete ${selectedStudent?.fullName}? This cannot be undone."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedStudent?.let(onDelete)
                        selectedStudent = null
                        showDeleteConfirmation = false
                    }
                ) {
                    Text(
                        "Delete",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirmation = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}


@Composable
fun StudentDetail(label: String, value: String) {
    Column(Modifier.padding(bottom = 12.dp)) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            value.ifBlank { "Not provided" },
            style = MaterialTheme.typography.bodyLarge
        )
    }
}



@Composable
fun SchoolUsersSection(
    title: String,
    role: String,
    users: List<SchoolUser>,
    students: List<Student>,
    isLoading: Boolean,
    onRefresh: () -> Unit,
    onSave: (SchoolUser) -> Unit,
    onCreate: (SchoolUser, String) -> Unit,
    onDelete: (SchoolUser) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<SchoolUser?>(null) }
    var editing by remember { mutableStateOf(false) }
    var adding by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var formError by remember { mutableStateOf("") }
    var temporaryPassword by remember { mutableStateOf("") }

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var grade by remember { mutableStateOf("") }
    var className by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var studentId by remember { mutableStateOf("") }
    var regNumber by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }

    var studentMenuExpanded by remember { mutableStateOf(false) }

    val detailScroll = rememberScrollState()
    val userListState = rememberLazyListState()

    val filtered = users.filter {
        it.name.contains(search, ignoreCase = true) ||
                it.username.contains(search, ignoreCase = true) ||
                it.email.contains(search, ignoreCase = true) ||
                it.studentId.contains(search, ignoreCase = true)
    }

    fun clearForm() {
        name = ""
        phone = ""
        subject = ""
        grade = ""
        className = ""
        username = ""
        email = ""
        studentId = ""
        regNumber = ""
        dob = ""
        formError = ""
        temporaryPassword = ""
        studentMenuExpanded = false
    }

    fun populate(user: SchoolUser) {
        name = user.name
        username = user.username
        email = user.email
        studentId = user.studentId
        regNumber = user.regNumber
        dob = user.dob
        phone = user.phone
        subject = user.subject
        grade = user.grade
        className = user.className
    }

    Column(Modifier.fillMaxSize()) {

        Text(
            title,
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(8.dp))

        Text("${users.size} $role profiles loaded from Firestore")

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            label = {
                Text("Search by name, username, email or student ID")
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(12.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    clearForm()
                    selected = null
                    adding = true
                    editing = false
                }
            ) {
                Text(
                    "Add ${
                        when (role) {
                            "teacher" -> "Teacher"
                            "parent" -> "Parent"
                            "accountant" -> "Accountant"
                            else -> "User"
                        }
                    }"
                )
            }

            OutlinedButton(onClick = onRefresh) {
                Text("Refresh")
            }

            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp
                )
            }
        }

        if (formError.isNotBlank()) {
            Text(
                formError,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(Modifier.height(16.dp))

        Row(
            Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // LEFT: USER LIST
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {

                Row(Modifier.fillMaxWidth()) {
                    Text("Name", Modifier.weight(1.3f))
                    Text("Username", Modifier.weight(1f))
                    Text("Email", Modifier.weight(1.5f))
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {

                    LazyColumn(
                        state = userListState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        items(
                            filtered,
                            key = { it.id }
                        ) { user ->

                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selected = user
                                        populate(user)
                                        adding = false
                                        editing = false
                                        formError = ""
                                    }
                                    .padding(vertical = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    user.name,
                                    Modifier.weight(1.3f)
                                )
                                Text(
                                    user.username,
                                    Modifier.weight(1f)
                                )
                                Text(
                                    user.email,
                                    Modifier.weight(1.5f)
                                )
                            }

                            HorizontalDivider()
                        }
                    }

                    VerticalScrollbar(
                        adapter = rememberScrollbarAdapter(userListState),
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(12.dp)
                    )
                }
            }

            // RIGHT: PROFILE / FORM
            Card(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {

                Row(
                    Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {

                    Column(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(detailScroll)
                    ) {

                        if (adding || editing) {

                            Text(
                                if (adding) {
                                    "Add ${role.replaceFirstChar { it.uppercase() }}"
                                } else {
                                    "Edit ${role.replaceFirstChar { it.uppercase() }}"
                                },
                                style = MaterialTheme.typography.titleLarge
                            )

                            Spacer(Modifier.height(12.dp))

                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text("Full Name") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            if (role != "accountant") {
                            OutlinedTextField(
                                value = username,
                                onValueChange = { username = it },
                                label = { Text("Username") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                enabled = adding
                            )}

                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text("Email") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            if (adding) {
                                OutlinedTextField(
                                    value = temporaryPassword,
                                    onValueChange = { temporaryPassword = it },
                                    label = { Text("Temporary Password") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    visualTransformation = PasswordVisualTransformation()
                                )

                                Spacer(Modifier.height(8.dp))
                            }

                            // TEACHER-SPECIFIC FIELDS
                            if (role == "teacher") {

                                Spacer(Modifier.height(8.dp))

                                Text(
                                    "Teacher Information",
                                    style = MaterialTheme.typography.titleMedium
                                )

                                OutlinedTextField(
                                    value = phone,
                                    onValueChange = { phone = it },
                                    label = { Text("Phone Number") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )

                                OutlinedTextField(
                                    value = subject,
                                    onValueChange = { subject = it },
                                    label = { Text("Subject") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )

                                OutlinedTextField(
                                    value = grade,
                                    onValueChange = { grade = it },
                                    label = { Text("Grade / Form") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )

                                OutlinedTextField(
                                    value = className,
                                    onValueChange = { className = it },
                                    label = { Text("Class") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                            }

                            // PARENT-SPECIFIC FIELDS
                            if (role == "parent") {

                                Spacer(Modifier.height(8.dp))

                                Text(
                                    "Link to a student",
                                    style = MaterialTheme.typography.labelLarge
                                )

                                val selectedStudent = students.firstOrNull {
                                    it.id == studentId ||
                                            it.studentNumber == studentId
                                }

                                Box {
                                    OutlinedButton(
                                        onClick = {
                                            studentMenuExpanded = true
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            selectedStudent?.let {
                                                "${it.fullName} (${it.studentNumber})"
                                            } ?: "No student linked"
                                        )
                                    }

                                    DropdownMenu(
                                        expanded = studentMenuExpanded,
                                        onDismissRequest = {
                                            studentMenuExpanded = false
                                        }
                                    ) {

                                        DropdownMenuItem(
                                            text = {
                                                Text("No student linked")
                                            },
                                            onClick = {
                                                studentId = ""
                                                studentMenuExpanded = false
                                            }
                                        )

                                        students
                                            .filter {
                                                it.studentNumber.isNotBlank()
                                            }
                                            .forEach { student ->

                                                DropdownMenuItem(
                                                    text = {
                                                        Text(
                                                            "${student.fullName} (${student.studentNumber})"
                                                        )
                                                    },
                                                    onClick = {
                                                        studentId = student.id
                                                        studentMenuExpanded = false
                                                    }
                                                )
                                            }
                                    }
                                }

                                OutlinedTextField(
                                    value = regNumber,
                                    onValueChange = { regNumber = it },
                                    label = {
                                        Text("Registration Number (optional)")
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )

                                OutlinedTextField(
                                    value = dob,
                                    onValueChange = { dob = it },
                                    label = {
                                        Text("Date of Birth (optional)")
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                            }

                            Spacer(Modifier.height(12.dp))

                            Button(
                                onClick = {
                                    val needsUsername = role == "teacher" || role == "parent"

                                    if (
                                        name.isBlank() ||
                                        email.isBlank() ||
                                        (needsUsername && username.isBlank())
                                    ) {
                                        formError = "Name, email and username are required."
                                    } else if (adding && temporaryPassword.length < 6) {
                                        formError = "Temporary password must contain at least 6 characters."
                                    } else {
                                        val user = SchoolUser(
                                            id = if (editing) selected?.id.orEmpty() else "",
                                            name = name.trim(),
                                            role = role,
                                            username = username.trim(),
                                            email = email.trim(),
                                            studentId = studentId.trim(),
                                            regNumber = regNumber.trim(),
                                            dob = dob.trim(),
                                            phone = phone.trim(),
                                            subject = subject.trim(),
                                            grade = grade.trim(),
                                            className = className.trim()
                                        )

                                        if (adding) {
                                            onCreate(user, temporaryPassword)
                                        } else {
                                            onSave(user)
                                        }

                                        adding = false
                                        editing = false
                                        temporaryPassword = ""
                                        formError = ""
                                    }
                                },
                                enabled = !isLoading,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (adding) "Create ${role.replaceFirstChar { it.uppercase() }} Account" else "Save Changes")
                            }

                            OutlinedButton(
                                onClick = {
                                    adding = false
                                    editing = false
                                    formError = ""
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Cancel")
                            }

                        } else {

                            val user = selected

                            if (user == null) {

                                Text("Select a profile to view details.")

                            } else {

                                Text(
                                    "Profile Details",
                                    style = MaterialTheme.typography.titleLarge
                                )

                                Spacer(Modifier.height(12.dp))

                                StudentDetail("Name", user.name)
                                StudentDetail("Role", user.role)
                                StudentDetail("Username", user.username)
                                StudentDetail("Email", user.email)

                                if (role == "teacher" || role == "accountant") {
                                    StudentDetail("Phone", user.phone)
                                    if (role == "teacher") {
                                    StudentDetail("Subject", user.subject)
                                    StudentDetail("Grade", user.grade)
                                    StudentDetail("Class", user.className)
                                }}

                                if (role == "parent") {

                                    val linked = students.firstOrNull {
                                        it.id == user.studentId ||
                                                it.studentNumber == user.studentId
                                    }

                                    StudentDetail(
                                        "Linked Student",
                                        linked?.fullName ?: user.studentId
                                    )

                                    StudentDetail(
                                        "Registration Number",
                                        user.regNumber
                                    )

                                    StudentDetail(
                                        "Date of Birth",
                                        user.dob
                                    )
                                }

                                Button(
                                    onClick = {
                                        populate(user)
                                        editing = true
                                        adding = false
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Edit Profile")
                                }

                                Spacer(Modifier.height(8.dp))

                                OutlinedButton(
                                    onClick = {
                                        confirmDelete = true
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = MaterialTheme.colorScheme.error
                                    )
                                ) {
                                    Text("Delete Profile")
                                }
                            }
                        }
                    }

                    Spacer(Modifier.width(8.dp))

                    VerticalScrollbar(
                        adapter = rememberScrollbarAdapter(detailScroll),
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(12.dp)
                    )
                }
            }
        }
    }

    // DELETE CONFIRMATION
    if (confirmDelete && selected != null) {

        AlertDialog(
            onDismissRequest = {
                confirmDelete = false
            },
            title = {
                Text("Delete profile?")
            },
            text = {
                Text("Delete ${selected?.name}? This cannot be undone.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        selected?.let(onDelete)
                        selected = null
                        confirmDelete = false
                    }
                ) {
                    Text(
                        "Delete",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        confirmDelete = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}



@Composable
fun AttendanceSection(
    events: List<AttendanceEvent>,
    students: List<Student>,
    isLoading: Boolean,
    onRefresh: () -> Unit,
    onNotifyParent: (AttendanceEvent, Student) -> Unit
) {
    var selectedDate by remember {
        mutableStateOf(LocalDate.now().toString())
    }
    var searchText by remember { mutableStateOf("") }
    var selectedEventType by remember { mutableStateOf("All") }
    var eventMenuExpanded by remember { mutableStateOf(false) }
    var reportMessage by remember { mutableStateOf("") }

    val today = LocalDate.now().toString()

    val matchedEvents = events.map { event ->
        event to students.firstOrNull {
            it.fingerprintId == event.fingerprintId
        }
    }

    // The date portion is expected to be YYYY-MM-DD.
    val dailyEvents = matchedEvents.filter { (event, _) ->
        event.receivedAt.take(10) == selectedDate
    }

    val filteredEvents = dailyEvents.filter { (event, student) ->
        val matchesSearch =
            searchText.isBlank() ||
                    student?.fullName.orEmpty().contains(
                        searchText, ignoreCase = true
                    ) ||
                    student?.studentNumber.orEmpty().contains(
                        searchText, ignoreCase = true
                    ) ||
                    event.fingerprintId.toString().contains(searchText.trim())

        val matchesType =
            selectedEventType == "All" ||
                    event.eventType.equals(selectedEventType, ignoreCase = true)

        matchesSearch && matchesType
    }

    // Latest event per fingerprint determines current presence.
    val latestTodayEvents = events
        .filter { it.receivedAt.take(10) == today }
        .groupBy { it.fingerprintId }
        .mapNotNull { (_, records) ->
            records.maxByOrNull { it.receivedAt }
        }

    val loggedInToday = events.count {
        it.receivedAt.take(10) == today &&
                it.eventType.equals("login", ignoreCase = true)
    }

    val loggedOutToday = events.count {
        it.receivedAt.take(10) == today &&
                it.eventType.equals("logout", ignoreCase = true)
    }

    val currentlyPresent = latestTodayEvents.count {
        it.eventType.equals("login", ignoreCase = true)
    }

    val knownStudentsPresent = latestTodayEvents.count { event ->
        event.eventType.equals("login", ignoreCase = true) &&
                students.any { it.fingerprintId == event.fingerprintId }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "Fingerprint Attendance",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AttendanceStatCard(
                title = "Present now",
                value = currentlyPresent.toString()
            )
            AttendanceStatCard(
                title = "Login events today",
                value = loggedInToday.toString()
            )
            AttendanceStatCard(
                title = "Logout events today",
                value = loggedOutToday.toString()
            )
            AttendanceStatCard(
                title = "Known students present",
                value = knownStudentsPresent.toString()
            )
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = selectedDate,
                onValueChange = {
                    // Accept only date-shaped input. The user can enter
                    // dates in YYYY-MM-DD format.
                    if (it.length <= 10 &&
                        it.all { ch -> ch.isDigit() || ch == '-' }
                    ) {
                        selectedDate = it
                    }
                },
                label = { Text("Report date (YYYY-MM-DD)") },
                singleLine = true,
                modifier = Modifier.width(240.dp)
            )

            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                label = { Text("Search student / number / fingerprint") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box {
                OutlinedButton(
                    onClick = { eventMenuExpanded = true }
                ) {
                    Text("Event: $selectedEventType")
                }

                DropdownMenu(
                    expanded = eventMenuExpanded,
                    onDismissRequest = { eventMenuExpanded = false }
                ) {
                    listOf("All", "login", "logout").forEach { type ->
                        DropdownMenuItem(
                            text = { Text(type) },
                            onClick = {
                                selectedEventType = type
                                eventMenuExpanded = false
                            }
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    selectedDate = today
                    searchText = ""
                    selectedEventType = "All"
                    reportMessage = ""
                }
            ) {
                Text("Today")
            }

            Button(
                onClick = onRefresh,
                enabled = !isLoading
            ) {
                Text(if (isLoading) "Loading..." else "Refresh")
            }

            OutlinedButton(
                onClick = {
                    try {
                        val chooser = JFileChooser().apply {
                            dialogTitle = "Export attendance report"
                            selectedFile = File(
                                "MAEH_Attendance_$selectedDate.csv"
                            )
                            fileFilter = FileNameExtensionFilter(
                                "CSV files (*.csv)", "csv"
                            )
                        }

                        if (
                            chooser.showSaveDialog(null) ==
                            JFileChooser.APPROVE_OPTION
                        ) {
                            var file = chooser.selectedFile
                            if (!file.name.endsWith(".csv", true)) {
                                file = File(file.parentFile, file.name + ".csv")
                            }

                            fun csv(value: String): String =
                                "\"" + value.replace("\"", "\"\"") + "\""

                            file.writeText(
                                buildString {
                                    appendLine(
                                        "Student,Student Number,Fingerprint ID,Event,Timestamp"
                                    )

                                    filteredEvents.forEach { (event, student) ->
                                        appendLine(
                                            listOf(
                                                student?.fullName
                                                    ?: "Unknown fingerprint",
                                                student?.studentNumber.orEmpty(),
                                                event.fingerprintId.toString(),
                                                event.eventType,
                                                event.receivedAt
                                            ).joinToString(",") {
                                                csv(it)
                                            }
                                        )
                                    }
                                },
                                Charsets.UTF_8
                            )

                            reportMessage =
                                "Exported ${filteredEvents.size} records to ${file.absolutePath}"
                        }
                    } catch (e: Exception) {
                        reportMessage =
                            "Export failed: ${e.message ?: "Unknown error"}"
                    }
                }
            ) {
                Text("Export CSV")
            }
        }

        Spacer(Modifier.height(8.dp))

        Text(
            "${filteredEvents.size} records shown for $selectedDate " +
                    "(${dailyEvents.size} total records for that date)"
        )

        if (isLoading) {
            Spacer(Modifier.height(8.dp))
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.dp
            )
        }

        if (reportMessage.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(reportMessage)
        }

        Spacer(Modifier.height(12.dp))


        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val tableWidth = 1120.dp
            val listState = rememberLazyListState()

            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .horizontalScroll(rememberScrollState())
            ) {
                Column(
                    modifier = Modifier
                        .width(tableWidth)
                        .fillMaxHeight()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Student",
                            Modifier.width(190.dp),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Student No.",
                            Modifier.width(130.dp),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Fingerprint",
                            Modifier.width(100.dp),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Event",
                            Modifier.width(80.dp),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Timestamp",
                            Modifier.width(350.dp),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Parent action",
                            Modifier.width(180.dp),
                            fontWeight = FontWeight.Bold
                        )
                    }

                    HorizontalDivider()

                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        items(
                            items = filteredEvents,
                            key = { (event, _) -> event.id }
                        ) { (event, student) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        vertical = 8.dp,
                                        horizontal = 8.dp
                                    ),
                                horizontalArrangement =
                                    Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    student?.fullName
                                        ?: "Unknown fingerprint",
                                    Modifier.width(190.dp)
                                )
                                Text(
                                    student?.studentNumber ?: "—",
                                    Modifier.width(130.dp)
                                )
                                Text(
                                    event.fingerprintId.toString(),
                                    Modifier.width(100.dp)
                                )
                                Text(
                                    event.eventType,
                                    Modifier.width(80.dp)
                                )
                                Text(
                                    event.receivedAt,
                                    Modifier.width(350.dp)
                                )

                                Box(Modifier.width(180.dp)) {
                                    if (student == null) {
                                        Text("No student match")
                                    } else if (student.parentId.isBlank()) {
                                        Text("No parent linked")
                                    } else {
                                        OutlinedButton(
                                            onClick = {
                                                onNotifyParent(event, student)
                                            }
                                        ) {
                                            Text("Notify parent")
                                        }
                                    }
                                }
                            }

                            HorizontalDivider()
                        }
                    }
                }
            }

            VerticalScrollbar(
                adapter = rememberScrollbarAdapter(listState),
                modifier = Modifier
                    .fillMaxHeight()
                    .width(12.dp)
                    .align(Alignment.CenterVertically)
            )
        }

    }
}


@Composable
private fun AttendanceStatCard(
    title: String,
    value: String
) {
    Card(
        modifier = Modifier.widthIn(min = 120.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}






private class FingerprintEnrollmentGateway {
    private val baseUrl = System.getenv("MAEH_GATEWAY_URL")?.trim()?.trimEnd('/')
        ?.takeIf { it.isNotBlank() } ?: "http://192.168.1.203:5000"
    private val token = System.getenv("MAEH_DEVICE_TOKEN").orEmpty()

    private fun request(path: String, method: String, body: String? = null): String {
        require(token.isNotBlank()) {
            "MAEH_DEVICE_TOKEN is not set. Set it before launching the desktop app."
        }
        val connection = (URL("$baseUrl$path").openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("X-MAEH-Token", token)
            setRequestProperty("Accept", "application/json")
            if (body != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
            }
        }
        try {
            if (body != null) OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { it.write(body) }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val response = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                val detail = runCatching {
                    Json.parseToJsonElement(response).jsonObject["message"]?.jsonPrimitive?.content
                }.getOrNull() ?: response
                throw IllegalStateException("Gateway returned HTTP $code: $detail")
            }
            return response
        } finally {
            connection.disconnect()
        }
    }

    fun start(studentId: String, studentName: String, fingerprintId: Int): String {
        require(fingerprintId in 1..300) { "Fingerprint ID must be between 1 and 300." }
        val payload = buildJsonObject {
            put("student_id", studentId)
            put("student_name", studentName)
            put("fingerprint_id", fingerprintId)
        }.toString()
        val result = Json.parseToJsonElement(request("/enrollment/start", "POST", payload)).jsonObject
        return result["request_id"]?.jsonPrimitive?.content
            ?: throw IllegalStateException("Gateway response did not include request_id.")
    }

    fun status(requestId: String): Pair<String, String> {
        val result = Json.parseToJsonElement(
            request("/enrollment/status/$requestId", "GET")
        ).jsonObject
        return (result["status"]?.jsonPrimitive?.contentOrNull ?: "") to
                (result["message"]?.jsonPrimitive?.contentOrNull ?: "")
    }
}

@Composable
private fun FingerprintEnrollmentSection(
    students: List<Student>,
    isBusy: Boolean,
    status: String,
    selectedStudentId: String,
    selectedFingerprintId: Int,
    onStudentSelected: (String) -> Unit,
    onFingerprintSelected: (Int) -> Unit,
    onRefresh: () -> Unit,
    onStart: () -> Unit
) {
    var studentMenuExpanded by remember { mutableStateOf(false) }
    var fingerprintMenuExpanded by remember { mutableStateOf(false) }
    val selectedStudent = students.firstOrNull { it.id == selectedStudentId }
    val assignedIds = students.mapNotNull { it.fingerprintId }.toSet()
    val availableIds = (1..300).filter { it !in assignedIds }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
        Text("Fingerprint Enrollment", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text("Choose a student without an assigned fingerprint, then select an unused sensor ID.")
        Spacer(Modifier.height(20.dp))

        Box {
            OutlinedButton(onClick = { studentMenuExpanded = true }, enabled = !isBusy) {
                Text(selectedStudent?.let { "${it.fullName} (${it.studentNumber})" } ?: "Select student")
            }
            DropdownMenu(expanded = studentMenuExpanded, onDismissRequest = { studentMenuExpanded = false }) {
                students.filter { it.fingerprintId == null }.forEach { student ->
                    DropdownMenuItem(
                        text = { Text("${student.fullName} (${student.studentNumber})") },
                        onClick = { onStudentSelected(student.id); studentMenuExpanded = false }
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Box {
            OutlinedButton(onClick = { fingerprintMenuExpanded = true }, enabled = !isBusy && availableIds.isNotEmpty()) {
                Text("Fingerprint ID: $selectedFingerprintId")
            }
            DropdownMenu(expanded = fingerprintMenuExpanded, onDismissRequest = { fingerprintMenuExpanded = false }) {
                availableIds.take(100).forEach { id ->
                    DropdownMenuItem(text = { Text(id.toString()) }, onClick = {
                        onFingerprintSelected(id); fingerprintMenuExpanded = false
                    })
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("${assignedIds.size} IDs assigned. ${availableIds.size} IDs available.")
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onStart,
            enabled = !isBusy && selectedStudent != null && selectedStudent.fingerprintId == null && selectedFingerprintId in availableIds
        ) {
            if (isBusy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
            else Text("Start Enrollment")
        }
        Spacer(Modifier.height(20.dp))
        Text("Enrollment status", style = MaterialTheme.typography.titleMedium)
        Text(status)
        Spacer(Modifier.height(16.dp))
        OutlinedButton(onClick = onRefresh, enabled = !isBusy) { Text("Refresh Students") }
    }
}



@Composable
fun SettingsSection() {
    val preferences = remember {
        Preferences.userRoot().node("MAEH/DesktopSettings")
    }

    var schoolName by remember {
        mutableStateOf(preferences.get("schoolName", "Midlands Academic Excellence Hub"))
    }
    var schoolEmail by remember {
        mutableStateOf(preferences.get("schoolEmail", ""))
    }
    var schoolPhone by remember {
        mutableStateOf(preferences.get("schoolPhone", ""))
    }
    var academicYear by remember {
        mutableStateOf(preferences.get("academicYear", "2026"))
    }
    var term by remember {
        mutableStateOf(preferences.get("term", "Term 1"))
    }
    var gatewayUrl by remember {
        mutableStateOf(
            preferences.get(
                "gatewayUrl",
                System.getenv("MAEH_GATEWAY_URL") ?: "http://192.168.1.203:5000"
            )
        )
    }

    var statusMessage by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    val pageScroll = rememberScrollState()

    Row(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(pageScroll)
                .padding(end = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        )  {
        Text(
            "School Configuration",
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            "Configure school information, academic details and the ESP32 gateway used by MAEH."
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("School Information", style = MaterialTheme.typography.titleLarge)

                OutlinedTextField(
                    value = schoolName,
                    onValueChange = { schoolName = it },
                    label = { Text("School Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = schoolEmail,
                    onValueChange = { schoolEmail = it },
                    label = { Text("School Email") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = schoolPhone,
                    onValueChange = { schoolPhone = it },
                    label = { Text("School Phone") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Academic Settings", style = MaterialTheme.typography.titleLarge)

                OutlinedTextField(
                    value = academicYear,
                    onValueChange = { academicYear = it },
                    label = { Text("Academic Year") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = term,
                    onValueChange = { term = it },
                    label = { Text("Current Term") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("ESP32 Gateway", style = MaterialTheme.typography.titleLarge)

                OutlinedTextField(
                    value = gatewayUrl,
                    onValueChange = { gatewayUrl = it },
                    label = { Text("Gateway Base URL") },
                    placeholder = { Text("http://192.168.1.203:5000") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Text(
                    "Use the gateway's reachable address, including its port. " +
                            "This setting is saved locally; your existing gateway code may still " +
                            "need to be updated to read it.",
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    "Device token: read from the MAEH_DEVICE_TOKEN environment variable. " +
                            "Do not store the token in this screen.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        if (statusMessage.isNotBlank()) {
            Text(statusMessage, color = MaterialTheme.colorScheme.primary)
        }

        if (errorMessage.isNotBlank()) {
            Text(errorMessage, color = MaterialTheme.colorScheme.error)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = {
                    errorMessage = ""
                    statusMessage = ""

                    if (schoolName.isBlank()) {
                        errorMessage = "School name is required."
                    } else if (academicYear.isBlank()) {
                        errorMessage = "Academic year is required."
                    } else if (term.isBlank()) {
                        errorMessage = "Current term is required."
                    } else if (
                        gatewayUrl.isNotBlank() &&
                        !gatewayUrl.trim().startsWith("http://") &&
                        !gatewayUrl.trim().startsWith("https://")
                    ) {
                        errorMessage = "Gateway URL must start with http:// or https://."
                    } else {
                        try {
                            preferences.put("schoolName", schoolName.trim())
                            preferences.put("schoolEmail", schoolEmail.trim())
                            preferences.put("schoolPhone", schoolPhone.trim())
                            preferences.put("academicYear", academicYear.trim())
                            preferences.put("term", term.trim())
                            preferences.put("gatewayUrl", gatewayUrl.trim())
                            preferences.flush()

                            statusMessage = "Settings saved on this computer."
                        } catch (e: Exception) {
                            errorMessage = e.message ?: "Could not save settings."
                        }
                    }
                }
            ) {
                Text("Save Settings")
            }

            OutlinedButton(
                onClick = {
                    schoolName = "Midlands Academic Excellence Hub"
                    schoolEmail = ""
                    schoolPhone = ""
                    academicYear = "2026"
                    term = "Term 1"
                    gatewayUrl = System.getenv("MAEH_GATEWAY_URL")
                        ?: "http://192.168.1.203:5000"

                    statusMessage = ""
                    errorMessage = ""
                }
            ) {
                Text("Reset Form")
            }
        }
    }
}
    VerticalScrollbar(
        adapter = rememberScrollbarAdapter(pageScroll),
        modifier = Modifier
            .fillMaxHeight()
            .width(12.dp)
    )
}


@Composable
fun ResultsSection(
    results: List<Result>,
    students: List<Student>,
    isLoading: Boolean,
    onRefresh: () -> Unit,
    onSave: (Result) -> Unit,
    onDelete: (String) -> Unit
) {
    val scrollState = rememberScrollState()

    var searchQuery by remember { mutableStateOf("") }

    var selectedResult by remember {
        mutableStateOf<Result?>(null)
    }

    var showEditor by remember {
        mutableStateOf(false)
    }

    var selectedStudentId by remember {
        mutableStateOf("")
    }

    var studentDropdownExpanded by remember {
        mutableStateOf(false)
    }

    var subject by remember { mutableStateOf("") }
    var testMark by remember { mutableStateOf("") }
    var examMark by remember { mutableStateOf("") }
    var term by remember { mutableStateOf("Term 1") }
    var year by remember { mutableStateOf("2026") }

    var validationMessage by remember {
        mutableStateOf("")
    }

    var showDeleteConfirmation by remember {
        mutableStateOf(false)
    }

    val selectedStudent = students.firstOrNull {
        it.id == selectedStudentId
    }

    val filteredResults = results.filter { result ->
        val student = students.firstOrNull {
            it.id == result.studentId
        }

        val studentName = student?.fullName ?: ""

        result.subject.contains(searchQuery, ignoreCase = true) ||
                result.studentId.contains(searchQuery, ignoreCase = true) ||
                studentName.contains(searchQuery, ignoreCase = true) ||
                result.term.contains(searchQuery, ignoreCase = true) ||
                result.year.contains(searchQuery, ignoreCase = true)
    }

    val parsedTest = testMark.toDoubleOrNull()
    val parsedExam = examMark.toDoubleOrNull()

    val calculatedTotal =
        if (parsedTest != null && parsedExam != null) {
            parsedTest + parsedExam
        } else {
            null
        }

    fun startNewResult() {
        selectedResult = null
        selectedStudentId = ""
        subject = ""
        testMark = ""
        examMark = ""
        term = "Term 1"
        year = "2026"
        validationMessage = ""
        showEditor = true
    }

    fun startEditing(result: Result) {
        selectedResult = result
        selectedStudentId = result.studentId
        subject = result.subject
        testMark = result.testMark.toString()
        examMark = result.examMark.toString()
        term = result.term
        year = result.year
        validationMessage = ""
        showEditor = true
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Search and action buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search results") },
                placeholder = {
                    Text("Student, subject, term or year")
                },
                modifier = Modifier.weight(1f),
                singleLine = true
            )

            Button(
                onClick = onRefresh,
                enabled = !isLoading
            ) {
                Text("Refresh")
            }

            Button(
                onClick = { startNewResult() }
            ) {
                Text("New Result")
            }
        }

        Spacer(Modifier.height(16.dp))

        Text(
            "Results Management",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Total records: ${results.size} | Showing: ${filteredResults.size}"
        )

        Spacer(Modifier.height(12.dp))

        // Scrollable results list and editor
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(end = 18.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(12.dp))
                }

                if (filteredResults.isEmpty()) {
                    Text(
                        if (searchQuery.isBlank()) {
                            "No results have been recorded yet."
                        } else {
                            "No matching results found."
                        }
                    )
                }

                // Existing results
                filteredResults.forEach { result ->
                    val student = students.firstOrNull {
                        it.id == result.studentId
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                            .clickable {
                                startEditing(result)
                            },
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 2.dp
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                student?.fullName
                                    ?: "Student ID: ${result.studentId}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Text("Subject: ${result.subject}")
                            Text("Test mark: ${result.testMark}")
                            Text("Exam mark: ${result.examMark}")

                            Text(
                                "Total: ${result.totalMark}",
                                fontWeight = FontWeight.Bold
                            )

                            Text("Term: ${result.term}")
                            Text("Year: ${result.year}")

                            Spacer(Modifier.height(6.dp))

                            Text(
                                "Click to edit this result",
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                // New result or edit form
                if (showEditor) {
                    Spacer(Modifier.height(20.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(16.dp))

                    Text(
                        if (selectedResult == null) {
                            "Create New Result"
                        } else {
                            "Edit Result"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(12.dp))

                    // Student selector
                    Text(
                        "Select Student",
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(Modifier.height(6.dp))

                    Box(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = selectedStudent?.let {
                                "${it.fullName} (${it.id})"
                            } ?: "",
                            onValueChange = {},
                            readOnly = true,
                            label = {
                                Text("Student")
                            },
                            placeholder = {
                                Text("Choose a registered student")
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = selectedResult == null
                        )

                        if (selectedResult == null) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable {
                                        studentDropdownExpanded = true
                                    }
                            )
                        }

                        DropdownMenu(
                            expanded = studentDropdownExpanded,
                            onDismissRequest = {
                                studentDropdownExpanded = false
                            },
                            modifier = Modifier.fillMaxWidth(0.85f)
                        ) {
                            students.forEach { student ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            "${student.fullName} (${student.id})"
                                        )
                                    },
                                    onClick = {
                                        selectedStudentId = student.id
                                        studentDropdownExpanded = false
                                        validationMessage = ""
                                    }
                                )
                            }

                            if (students.isEmpty()) {
                                DropdownMenuItem(
                                    text = {
                                        Text("No registered students found")
                                    },
                                    onClick = {
                                        studentDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = { Text("Subject") },
                        placeholder = { Text("e.g. Mathematics") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = testMark,
                        onValueChange = { testMark = it },
                        label = { Text("Test Mark (0–100)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = examMark,
                        onValueChange = { examMark = it },
                        label = { Text("Examination Mark (0–100)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = term,
                        onValueChange = { term = it },
                        label = { Text("Term") },
                        placeholder = { Text("e.g. Term 1") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = year,
                        onValueChange = { year = it },
                        label = { Text("Academic Year") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(Modifier.height(12.dp))

                    // Automatic total
                    if (calculatedTotal != null) {
                        Text(
                            "Calculated Total: $calculatedTotal / 200",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Text(
                            "Enter valid test and examination marks to calculate the total."
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    if (validationMessage.isNotBlank()) {
                        Text(
                            validationMessage,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(Modifier.height(8.dp))
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            enabled = !isLoading,
                            onClick = {
                                when {
                                    selectedStudentId.isBlank() ->
                                        validationMessage =
                                            "Please select a student."

                                    subject.isBlank() ->
                                        validationMessage =
                                            "Please enter a subject."

                                    term.isBlank() ->
                                        validationMessage =
                                            "Please enter the term."

                                    year.isBlank() ->
                                        validationMessage =
                                            "Please enter the academic year."

                                    parsedTest == null ||
                                            parsedExam == null ->
                                        validationMessage =
                                            "Please enter valid marks."

                                    parsedTest !in 0.0..100.0 ||
                                            parsedExam !in 0.0..100.0 ->
                                        validationMessage =
                                            "Marks must be between 0 and 100."

                                    else -> {
                                        validationMessage = ""

                                        val resultToSave = Result(
                                            id = selectedResult?.id ?: "",
                                            studentId = selectedStudentId,
                                            subject = subject.trim(),
                                            testMark = parsedTest,
                                            examMark = parsedExam,
                                            totalMark = parsedTest + parsedExam,
                                            term = term.trim(),
                                            year = year.trim(),
                                            teacherId = selectedResult?.teacherId ?: ""
                                        )

                                        onSave(resultToSave)
                                        showEditor = false
                                        selectedResult = null
                                    }
                                }
                            }
                        ) {
                            Text(
                                if (selectedResult == null) {
                                    "Save Result"
                                } else {
                                    "Save Changes"
                                }
                            )
                        }

                        if (selectedResult != null) {
                            OutlinedButton(
                                onClick = {
                                    showDeleteConfirmation = true
                                }
                            ) {
                                Text("Delete")
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                showEditor = false
                                selectedResult = null
                                validationMessage = ""
                            }
                        ) {
                            Text("Cancel")
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
            }

            // Functional vertical scrollbar
            VerticalScrollbar(
                adapter = rememberScrollbarAdapter(scrollState),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .width(12.dp)
            )
        }
    }

    // Delete confirmation
    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = {
                showDeleteConfirmation = false
            },
            title = {
                Text("Delete Result")
            },
            text = {
                Text(
                    "Are you sure you want to permanently delete this result?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedResult?.let {
                            onDelete(it.id)
                        }

                        selectedResult = null
                        showEditor = false
                        showDeleteConfirmation = false
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirmation = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}



