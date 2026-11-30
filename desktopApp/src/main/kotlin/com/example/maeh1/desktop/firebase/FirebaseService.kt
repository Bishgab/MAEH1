package com.example.maeh1.desktop.firebase


import com.example.shared.model.Student
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.*
import java.io.Closeable
import com.example.maeh1.desktop.firebase.Assignment
import com.example.maeh1.desktop.firebase.AssignmentSubmission
import com.example.shared.model.Announcement
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import com.example.shared.model.Result


data class FirebaseSession(
    val idToken: String,
    val localId: String,
    val email: String
)

data class SchoolUser(
    val id: String = "",
    val name: String = "",
    val role: String = "",
    val username: String = "",
    val email: String = "",
    val studentId: String = "",
    val regNumber: String = "",
    val dob: String = "",

    // Teacher details
    val phone: String = "",
    val subject: String = "",
    val grade: String = "",
    val className: String = ""
)
class FirebaseService : Closeable {

    companion object {
        private const val PROJECT_ID = "maeh1-b590c"

        // Use the Web API key from Firebase Console > Project settings.
        private const val API_KEY = "AIzaSyBgr7eWcTFzjrPtUvp_kIsKIetP_-u4lYo"

        private const val AUTH_URL =
            "https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword"

        private const val DOCUMENTS_URL =
            "https://firestore.googleapis.com/v1/projects/$PROJECT_ID/databases/(default)/documents"
    }

    private val jsonParser = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(jsonParser)
        }
    }

    var session: FirebaseSession? = null
        private set

    suspend fun signIn(email: String, password: String): FirebaseSession {
        require(API_KEY.isNotBlank() && !API_KEY.startsWith("YOUR_")) {
            "Add your Firebase Web API key in FirebaseService.kt first."
        }

        val response = client.post("$AUTH_URL?key=$API_KEY") {
            contentType(ContentType.Application.Json)
            setBody(
                buildJsonObject {
                    put("email", email.trim())
                    put("password", password)
                    put("returnSecureToken", true)
                }
            )
        }

        val body = response.bodyAsText()

        if (!response.status.isSuccess()) {
            val message = runCatching {
                jsonParser.parseToJsonElement(body)
                    .jsonObject["error"]?.jsonObject?.get("message")
                    ?.jsonPrimitive?.content
            }.getOrNull() ?: "Sign-in failed."
            throw IllegalStateException(message)
        }

        val result = jsonParser.parseToJsonElement(body).jsonObject

        return FirebaseSession(
            idToken = result.getValue("idToken").jsonPrimitive.content,
            localId = result.getValue("localId").jsonPrimitive.content,
            email = result["email"]?.jsonPrimitive?.content ?: email
        ).also { session = it }
    }

// ==========================================
// ANNOUNCEMENTS
// Shared with the Android MAEH application
// Firestore collection: Announcements
// ==========================================

    suspend fun getAnnouncements(): List<Announcement> {
        val response = client.get("$DOCUMENTS_URL/Announcements") {
            bearerAuth(requireSession())
        }

        if (!response.status.isSuccess()) {
            throw Exception(
                "Failed to load announcements: ${response.bodyAsText()}"
            )
        }

        val root = Json.parseToJsonElement(
            response.bodyAsText()
        ).jsonObject

        return root["documents"]
            ?.jsonArray
            ?.map { documentElement ->

                val document = documentElement.jsonObject
                val fields = document["fields"]?.jsonObject

                fun readString(fieldName: String): String {
                    return fields
                        ?.get(fieldName)
                        ?.jsonObject
                        ?.get("stringValue")
                        ?.jsonPrimitive
                        ?.contentOrNull
                        ?: ""
                }

                Announcement(
                    id = document["name"]
                        ?.jsonPrimitive
                        ?.content
                        ?.substringAfterLast("/")
                        ?: "",
                    title = readString("title"),
                    message = readString("message"),
                    date = readString("date")
                )
            }
            ?: emptyList()
    }


    suspend fun saveAnnouncement(
        announcement: Announcement
    ) {
        val documentId = announcement.id.ifBlank {
            UUID.randomUUID().toString()
        }

        val date = announcement.date.ifBlank {
            SimpleDateFormat(
                "dd MMM yyyy, HH:mm",
                Locale.getDefault()
            ).format(Date())
        }

        val fields = buildJsonObject {
            put("title", stringField(announcement.title.trim()))
            put("message", stringField(announcement.message.trim()))
            put("date", stringField(date))
        }

        val response = client.patch(
            "$DOCUMENTS_URL/Announcements/$documentId"
        ) {
            bearerAuth(requireSession())

            url {
                parameters.append("updateMask.fieldPaths", "title")
                parameters.append("updateMask.fieldPaths", "message")
                parameters.append("updateMask.fieldPaths", "date")
            }

            contentType(ContentType.Application.Json)

            setBody(
                buildJsonObject {
                    put("fields", fields)
                }
            )
        }

        if (!response.status.isSuccess()) {
            throw Exception(
                "Failed to save announcement: ${response.bodyAsText()}"
            )
        }
    }


    suspend fun deleteAnnouncement(
        announcementId: String
    ) {
        require(announcementId.isNotBlank()) {
            "Announcement ID cannot be empty."
        }

        val response = client.delete(
            "$DOCUMENTS_URL/Announcements/$announcementId"
        ) {
            bearerAuth(requireSession())
        }

        if (!response.status.isSuccess() &&
            response.status != HttpStatusCode.NotFound
        ) {
            throw Exception(
                "Failed to delete announcement: ${response.bodyAsText()}"
            )
        }
    }

    private suspend fun createAuthAccount(
        email: String,
        password: String
    ): FirebaseSession {
        require(email.isNotBlank()) { "Email is required." }
        require(password.length >= 6) {
            "Temporary password must contain at least 6 characters."
        }

        val response = client.post(
            "https://identitytoolkit.googleapis.com/v1/accounts:signUp?key=$API_KEY"
        ) {
            contentType(ContentType.Application.Json)
            setBody(
                buildJsonObject {
                    put("email", email.trim())
                    put("password", password)
                    put("returnSecureToken", true)
                }
            )
        }

        val body = response.bodyAsText()

        if (!response.status.isSuccess()) {
            val error = runCatching {
                jsonParser.parseToJsonElement(body)
                    .jsonObject["error"]?.jsonObject
                    ?.get("message")?.jsonPrimitive?.content
            }.getOrNull() ?: body

            throw IllegalStateException(
                "Could not create Firebase account: $error"
            )
        }

        val result = jsonParser.parseToJsonElement(body).jsonObject

        // IMPORTANT:
        // Do not assign this account to the service's admin session.
        return FirebaseSession(
            idToken = result.getValue("idToken").jsonPrimitive.content,
            localId = result.getValue("localId").jsonPrimitive.content,
            email = result["email"]?.jsonPrimitive?.content ?: email.trim()
        )
    }
    private suspend fun deleteNewAuthAccount(account: FirebaseSession) {
        val response = client.post(
            "https://identitytoolkit.googleapis.com/v1/accounts:delete?key=$API_KEY"
        ) {
            contentType(ContentType.Application.Json)
            setBody(
                buildJsonObject {
                    put("idToken", account.idToken)
                }
            )
        }

        if (!response.status.isSuccess()) {
            throw IllegalStateException(
                "The Firestore save failed and the new Authentication account " +
                        "could not be removed: ${response.bodyAsText()}"
            )
        }
    }

    private suspend fun writeAccountDocument(
        collection: String,
        documentId: String,
        fields: JsonObject,
        fieldPaths: List<String>
    ) {
        val response = client.patch(
            "$DOCUMENTS_URL/$collection/$documentId"
        ) {
            bearerAuth(requireSession())
            contentType(ContentType.Application.Json)

            fieldPaths.forEach {
                parameter("updateMask.fieldPaths", it)
            }

            setBody(
                buildJsonObject {
                    put("fields", fields)
                }
            )
        }

        val body = response.bodyAsText()

        if (!response.status.isSuccess()) {
            throw IllegalStateException(
                "Could not save $collection/$documentId: $body"
            )
        }
    }

    private suspend fun deleteAccountDocument(
        collection: String,
        documentId: String
    ) {
        val response = client.delete(
            "$DOCUMENTS_URL/$collection/$documentId"
        ) {
            bearerAuth(requireSession())
        }

        if (!response.status.isSuccess() &&
            response.status != HttpStatusCode.NotFound
        ) {
            throw IllegalStateException(
                "Could not remove incomplete $collection record: " +
                        response.bodyAsText()
            )
        }
    }

    suspend fun getStudents(): List<Student> {
        val token = requireSession()
        val response = client.get("$DOCUMENTS_URL/Students") {
            bearerAuth(token)
        }

        val body = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException("Could not load students: $body")
        }

        val root = jsonParser.parseToJsonElement(body).jsonObject
        return root["documents"]?.jsonArray?.map { element ->
            val doc = element.jsonObject
            val fields = doc["fields"]?.jsonObject ?: buildJsonObject { }

            fun field(name: String): String =
                fields[name]?.jsonObject?.get("stringValue")
                    ?.jsonPrimitive?.content ?: ""

            fun intField(name: String): Int? =
                fields[name]?.jsonObject
                    ?.get("integerValue")
                    ?.jsonPrimitive
                    ?.contentOrNull
                    ?.toIntOrNull()

            val documentName = doc["name"]?.jsonPrimitive?.content.orEmpty()
            val documentId = documentName.substringAfterLast('/')

            Student(
                id = documentId,
                fullName = field("fullName"),
                studentNumber = field("studentNumber"),
                grade = field("grade"),
                className = field("className"),
                parentName = field("parentName"),
                parentPhone = field("parentPhone"),
                email = field("email"),
                teacherId = field("teacherId"),
                parentId = field("parentId"),
                fingerprintId = intField("fingerprintId")
            )
        } ?: emptyList()
    }
    suspend fun createStudentAccount(
        student: Student,
        temporaryPassword: String
    ): Student {
        val adminToken = requireSession()

        val studentNumber = student.studentNumber.trim()

        require(studentNumber.isNotBlank()) {
            "Student number is required."
        }
        require(!studentNumber.contains("/")) {
            "Student number cannot contain a slash."
        }

        val internalEmail =
            "${studentNumber.lowercase()}@student.midlandsapp.local"

        val account = createAuthAccount(
            email = internalEmail,
            password = temporaryPassword
        )

        val uid = account.localId

        try {
            // Android-compatible Students/{uid} record.
            writeAccountDocument(
                collection = "Students",
                documentId = uid,
                fields = buildJsonObject {
                    put("fullName", stringField(student.fullName.trim()))
                    put("studentNumber", stringField(studentNumber))
                    put("grade", stringField(student.grade.trim()))
                    put("className", stringField(student.className.trim()))
                    put("parentName", stringField(student.parentName.trim()))
                    put("parentPhone", stringField(student.parentPhone.trim()))
                    put("email", stringField(internalEmail))
                    put("teacherId", stringField(""))
                    put("parentId", stringField(""))
                },
                fieldPaths = listOf(
                    "fullName",
                    "studentNumber",
                    "grade",
                    "className",
                    "parentName",
                    "parentPhone",
                    "email",
                    "teacherId",
                    "parentId"
                )
            )

            // Android-compatible Users/{uid} record.
            writeAccountDocument(
                collection = "Users",
                documentId = uid,
                fields = buildJsonObject {
                    put("role", stringField("student"))
                    put("email", stringField(internalEmail))
                    put("fullName", stringField(student.fullName.trim()))
                    put("studentNumber", stringField(studentNumber))
                },
                fieldPaths = listOf(
                    "role",
                    "email",
                    "fullName",
                    "studentNumber"
                )
            )

            // Android login looks up StudentLogin/{studentNumber}.
            writeAccountDocument(
                collection = "StudentLogin",
                documentId = studentNumber,
                fields = buildJsonObject {
                    put("studentNumber", stringField(studentNumber))
                    put("email", stringField(internalEmail))
                },
                fieldPaths = listOf("studentNumber", "email")
            )

            return student.copy(
                id = uid,
                email = internalEmail,
                studentNumber = studentNumber
            )
        } catch (error: Exception) {
            // Remove partial Firestore records before removing the Auth account.
            runCatching {
                deleteAccountDocument("StudentLogin", studentNumber)
            }
            runCatching {
                deleteAccountDocument("Users", uid)
            }
            runCatching {
                deleteAccountDocument("Students", uid)
            }

            try {
                deleteNewAuthAccount(account)
            } catch (cleanupError: Exception) {
                throw IllegalStateException(
                    "${error.message}\n\n" +
                            "IMPORTANT: Automatic cleanup also failed: " +
                            cleanupError.message
                )
            }

            throw error
        }
    }

    suspend fun saveStudent(student: Student): Student {
        val token = requireSession()
        val documentId = student.id.ifBlank {
            student.studentNumber.trim()
        }
        require(documentId.isNotBlank()) {
            "A student ID or student number is required."
        }

        val fields = buildJsonObject {
            put("fullName", stringField(student.fullName))
            put("studentNumber", stringField(student.studentNumber))
            put("grade", stringField(student.grade))
            put("className", stringField(student.className))
            put("parentName", stringField(student.parentName))
            put("parentPhone", stringField(student.parentPhone))
            put("email", stringField(student.email))
            put("teacherId", stringField(student.teacherId))
            put("parentId", stringField(student.parentId))

            student.fingerprintId?.let {
                put("fingerprintId", buildJsonObject {
                    put("integerValue", it.toString())
                })
            }
        }

        val response = client.patch("$DOCUMENTS_URL/Students/$documentId") {
            bearerAuth(token)
            contentType(ContentType.Application.Json)
            parameter("updateMask.fieldPaths", "fullName")
            parameter("updateMask.fieldPaths", "studentNumber")
            parameter("updateMask.fieldPaths", "grade")
            parameter("updateMask.fieldPaths", "className")
            parameter("updateMask.fieldPaths", "parentName")
            parameter("updateMask.fieldPaths", "parentPhone")
            parameter("updateMask.fieldPaths", "email")
            parameter("updateMask.fieldPaths", "teacherId")
            parameter("updateMask.fieldPaths", "parentId")
            parameter("updateMask.fieldPaths", "fingerprintId")
            setBody(buildJsonObject { put("fields", fields) })
        }

        val body = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException("Could not save student: $body")
        }

        return student.copy(id = documentId)
    }

    suspend fun deleteStudent(id: String) {
        require(id.isNotBlank()) { "Student ID is missing." }

        val response = client.delete("$DOCUMENTS_URL/Students/$id") {
            bearerAuth(requireSession())
        }

        if (!response.status.isSuccess() && response.status != HttpStatusCode.NotFound) {
            throw IllegalStateException(
                "Could not delete student: ${response.bodyAsText()}"
            )
        }
    }


    /**
     * Links a parent profile to a student using Firestore document IDs.
     * The parent Users document stores the student document ID in student_id,
     * and the Students document stores the parent Users document ID in parentId.
     */
    suspend fun linkParentToStudent(parentId: String, studentId: String) {
        require(parentId.isNotBlank()) { "Parent document ID is missing." }
        require(studentId.isNotBlank()) { "Student document ID is missing." }

        val token = requireSession()
        val parent = getUserById(parentId, token)
            ?: throw IllegalStateException("Parent profile was not found.")
        require(parent.role == "parent") { "Selected user is not a parent." }

        val student = getStudentById(studentId, token)
            ?: throw IllegalStateException("Student record was not found.")

        patchDocument(
            path = "Students/$studentId",
            fields = buildJsonObject {
                put("parentId", stringField(parentId))
                put("parentName", stringField(parent.name))
            },
            fieldPaths = listOf("parentId", "parentName"),
            token = token,
            failureMessage = "Could not update the student relationship"
        )
        patchDocument(
            path = "Users/$parentId",
            fields = buildJsonObject {
                put("student_id", stringField(studentId))
            },
            fieldPaths = listOf("student_id"),
            token = token,
            failureMessage = "Could not update the parent relationship"
        )
    }

    /**
     * Removes the parent/student relationship only if the student is currently
     * linked to this parent. Uses document IDs, not student numbers.
     */
    suspend fun unlinkParentFromStudent(parentId: String, studentId: String) {
        if (parentId.isBlank() || studentId.isBlank()) return
        val token = requireSession()
        val student = getStudentById(studentId, token)
        val parent = getUserById(parentId, token)

        if (student != null && student.parentId == parentId) {
            patchDocument(
                path = "Students/$studentId",
                fields = buildJsonObject {
                    put("parentId", stringField(""))
                    put("parentName", stringField(""))
                },
                fieldPaths = listOf("parentId", "parentName"),
                token = token,
                failureMessage = "Could not remove the student relationship"
            )
        }

        if (parent != null && parent.studentId == studentId) {
            patchDocument(
                path = "Users/$parentId",
                fields = buildJsonObject {
                    put("student_id", stringField(""))
                },
                fieldPaths = listOf("student_id"),
                token = token,
                failureMessage = "Could not remove the parent relationship"
            )
        }
    }

    private suspend fun getUserById(id: String, token: String): SchoolUser? {
        val response = client.get("$DOCUMENTS_URL/Users/$id") {
            bearerAuth(token)
        }
        if (response.status == HttpStatusCode.NotFound) return null
        val body = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException("Could not read parent profile: $body")
        }
        val doc = jsonParser.parseToJsonElement(body).jsonObject
        val fields = doc["fields"]?.jsonObject ?: buildJsonObject { }
        fun read(field: String) = fields[field]?.jsonObject
            ?.get("stringValue")?.jsonPrimitive?.content.orEmpty()
        return SchoolUser(
            id = doc["name"]?.jsonPrimitive?.content?.substringAfterLast('/') ?: id,
            name = read("name"),
            role = read("role").lowercase(),
            username = read("username"),
            email = read("email"),
            studentId = read("student_id"),
            regNumber = read("reg_number"),
            dob = read("dob")

        )
    }

    private suspend fun getStudentById(id: String, token: String): Student? {
        val response = client.get("$DOCUMENTS_URL/Students/$id") {
            bearerAuth(token)
        }
        if (response.status == HttpStatusCode.NotFound) return null
        val body = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException("Could not read student record: $body")
        }
        val doc = jsonParser.parseToJsonElement(body).jsonObject
        val fields = doc["fields"]?.jsonObject ?: buildJsonObject { }
        fun read(field: String) = fields[field]?.jsonObject
            ?.get("stringValue")?.jsonPrimitive?.content.orEmpty()
        fun readInt(field: String): Int? =
            fields[field]?.jsonObject
                ?.get("integerValue")
                ?.jsonPrimitive
                ?.contentOrNull
                ?.toIntOrNull()
        return Student(
            id = doc["name"]?.jsonPrimitive?.content?.substringAfterLast('/') ?: id,
            fullName = read("fullName"),
            studentNumber = read("studentNumber"),
            grade = read("grade"),
            className = read("className"),
            parentName = read("parentName"),
            parentPhone = read("parentPhone"),
            email = read("email"),
            teacherId = read("teacherId"),
            parentId = read("parentId"),
            fingerprintId = readInt("fingerprintId")
        )
    }

    private suspend fun patchDocument(
        path: String,
        fields: JsonObject,
        fieldPaths: List<String>,
        token: String,
        failureMessage: String
    ) {
        val response = client.patch("$DOCUMENTS_URL/$path") {
            bearerAuth(token)
            contentType(ContentType.Application.Json)
            fieldPaths.forEach { parameter("updateMask.fieldPaths", it) }
            setBody(buildJsonObject { put("fields", fields) })
        }
        val body = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException("$failureMessage: $body")
        }
    }

    private fun stringField(value: String) =
        buildJsonObject { put("stringValue", value) }

    private fun requireSession(): String =
        session?.idToken ?: throw IllegalStateException(
            "Please sign in before accessing student records."
        )

    suspend fun getAttendance(): List<com.example.maeh1.desktop.AttendanceEvent> {
        val token = requireSession()

        val response = client.get("$DOCUMENTS_URL/Attendance") {
            bearerAuth(token)
        }

        val body = response.bodyAsText()

        if (!response.status.isSuccess()) {
            throw IllegalStateException("Could not load attendance: $body")
        }

        val root = jsonParser.parseToJsonElement(body).jsonObject

        return root["documents"]?.jsonArray?.map { element ->
            val doc = element.jsonObject
            val fields = doc["fields"]?.jsonObject ?: buildJsonObject {}

            fun readInt(name: String): Int =
                fields[name]?.jsonObject
                    ?.get("integerValue")
                    ?.jsonPrimitive
                    ?.contentOrNull
                    ?.toIntOrNull()
                    ?: 0

            fun readString(name: String): String =
                fields[name]?.jsonObject
                    ?.get("stringValue")
                    ?.jsonPrimitive
                    ?.contentOrNull
                    ?: ""

            com.example.maeh1.desktop.AttendanceEvent(
                id = readInt("gatewayRecordId").toLong(),
                fingerprintId = readInt("fingerprintId"),
                eventType = readString("eventType"),
                receivedAt = readString("receivedAt")
            )
        }?.sortedByDescending { it.id } ?: emptyList()
    }

    suspend fun saveAttendanceNotification(
        parentId: String,
        studentId: String,
        studentName: String,
        fingerprintId: Int,
        eventType: String,
        receivedAt: String
    ) {
        require(parentId.isNotBlank()) {
            "This student has no linked parent profile."
        }

        val documentId = java.util.UUID.randomUUID().toString()
        val title = "Student ${eventType.lowercase()} notification"
        val message = "$studentName recorded a ${eventType.lowercase()} " +
                "at $receivedAt. Fingerprint ID: $fingerprintId."

        val fields = buildJsonObject {
            put("recipientId", stringField(parentId))
            put("recipientType", stringField("parent"))
            put("studentId", stringField(studentId))
            put("studentName", stringField(studentName))
            put("title", stringField(title))
            put("message", stringField(message))
            put("eventType", stringField(eventType))
            put("receivedAt", stringField(receivedAt))
            put("createdAt", stringField(java.time.Instant.now().toString()))
            put("read", buildJsonObject {
                put("booleanValue", false)
            })
        }

        val response = client.patch(
            "$DOCUMENTS_URL/Notifications/$documentId"
        ) {
            bearerAuth(requireSession())
            contentType(ContentType.Application.Json)

            listOf(
                "recipientId",
                "recipientType",
                "studentId",
                "studentName",
                "title",
                "message",
                "eventType",
                "receivedAt",
                "createdAt",
                "read"
            ).forEach {
                parameter("updateMask.fieldPaths", it)
            }

            setBody(buildJsonObject {
                put("fields", fields)
            })
        }

        val body = response.bodyAsText()

        if (!response.status.isSuccess()) {
            throw IllegalStateException(
                "Could not create parent notification: $body"
            )
        }
        println("NOTIFICATION SAVED: $documentId")
        println("Parent ID: $parentId")
        println("Student: $studentName")
        println("Event: $eventType")
    }

// ================= RESULTS =================

    suspend fun getResults(): List<Result> {
        val response = client.get("$DOCUMENTS_URL/Results") {
            bearerAuth(requireSession())
        }

        val body = response.bodyAsText()

        if (!response.status.isSuccess()) {
            throw IllegalStateException("Could not load results: $body")
        }

        val root = jsonParser.parseToJsonElement(body).jsonObject

        return root["documents"]?.jsonArray?.map { element ->
            val doc = element.jsonObject
            val fields = doc["fields"]?.jsonObject ?: buildJsonObject {}

            fun readString(name: String): String =
                fields[name]?.jsonObject
                    ?.get("stringValue")
                    ?.jsonPrimitive
                    ?.contentOrNull ?: ""

            fun readNumber(name: String): Double =
                fields[name]?.jsonObject?.let { field ->
                    field["doubleValue"]?.jsonPrimitive?.doubleOrNull
                        ?: field["integerValue"]?.jsonPrimitive
                            ?.contentOrNull?.toDoubleOrNull()
                        ?: 0.0
                } ?: 0.0

            Result(
                id = doc["name"]?.jsonPrimitive?.content
                    ?.substringAfterLast('/') ?: "",
                studentId = readString("studentId"),
                subject = readString("subject"),
                testMark = readNumber("testMark"),
                examMark = readNumber("examMark"),
                totalMark = readNumber("totalMark"),
                term = readString("term"),
                year = readString("year"),
                teacherId = readString("teacherId")
            )
        } ?: emptyList()
    }

    suspend fun saveResult(result: Result): Result {
        require(result.studentId.isNotBlank()) {
            "Student ID is required."
        }
        require(result.subject.isNotBlank()) {
            "Subject is required."
        }
        require(result.term.isNotBlank()) {
            "Term is required."
        }
        require(result.year.isNotBlank()) {
            "Academic year is required."
        }
        require(result.testMark in 0.0..100.0) {
            "Test mark must be between 0 and 100."
        }
        require(result.examMark in 0.0..100.0) {
            "Exam mark must be between 0 and 100."
        }

        val documentId = result.id.ifBlank {
            java.util.UUID.randomUUID().toString()
        }

        // Preserve the Android application's existing calculation.
        val total = result.testMark + result.examMark

        val fields = buildJsonObject {
            put("studentId", stringField(result.studentId.trim()))
            put("subject", stringField(result.subject.trim()))
            put("testMark", buildJsonObject {
                put("doubleValue", result.testMark)
            })
            put("examMark", buildJsonObject {
                put("doubleValue", result.examMark)
            })
            put("totalMark", buildJsonObject {
                put("doubleValue", total)
            })
            put("term", stringField(result.term.trim()))
            put("year", stringField(result.year.trim()))
            put("teacherId", stringField(result.teacherId.trim()))
        }

        val response = client.patch(
            "$DOCUMENTS_URL/Results/$documentId"
        ) {
            bearerAuth(requireSession())
            contentType(ContentType.Application.Json)

            listOf(
                "studentId",
                "subject",
                "testMark",
                "examMark",
                "totalMark",
                "term",
                "year",
                "teacherId"
            ).forEach {
                parameter("updateMask.fieldPaths", it)
            }

            setBody(buildJsonObject {
                put("fields", fields)
            })
        }

        val body = response.bodyAsText()

        if (!response.status.isSuccess()) {
            throw IllegalStateException("Could not save result: $body")
        }

        return result.copy(
            id = documentId,
            totalMark = total
        )
    }

    suspend fun deleteResult(id: String) {
        require(id.isNotBlank()) {
            "Result ID is missing."
        }

        val response = client.delete("$DOCUMENTS_URL/Results/$id") {
            bearerAuth(requireSession())
        }

        if (!response.status.isSuccess() &&
            response.status != HttpStatusCode.NotFound
        ) {
            throw IllegalStateException(
                "Could not delete result: ${response.bodyAsText()}"
            )
        }
    }


    override fun close() {
        client.close()
    }
    suspend fun getUsers(role: String): List<SchoolUser> {
        require(
            role == "teacher" ||
                    role == "parent" ||
                    role == "accountant"
        ) {
            "Unsupported user role."
        }

        val result = mutableListOf<SchoolUser>()
        var nextPageToken: String? = null

        do {
            val response = client.get("$DOCUMENTS_URL/Users") {
                bearerAuth(requireSession())
                parameter("pageSize", 300)

                if (!nextPageToken.isNullOrBlank()) {
                    parameter("pageToken", nextPageToken)
                }
            }

            val body = response.bodyAsText()

            if (!response.status.isSuccess()) {
                throw IllegalStateException("Could not load users: $body")
            }

            val root = jsonParser.parseToJsonElement(body).jsonObject

            val documents = root["documents"]?.jsonArray.orEmpty()

            documents.forEach { element ->
                val doc = element.jsonObject
                val fields = doc["fields"]?.jsonObject ?: return@forEach

                fun readString(fieldName: String): String =
                    fields[fieldName]
                        ?.jsonObject
                        ?.get("stringValue")
                        ?.jsonPrimitive
                        ?.content
                        .orEmpty()

                val actualRole = readString("role").trim().lowercase()

                if (actualRole == role) {
                    val fullName = readString("fullName")
                        .ifBlank { readString("name") }

                    result.add(
                        SchoolUser(
                            id = doc["name"]?.jsonPrimitive?.content
                                ?.substringAfterLast('/') ?: "",
                            name = fullName,
                            role = actualRole,
                            username = readString("username"),
                            email = readString("email"),
                            studentId = readString("student_id"),
                            regNumber = readString("reg_number"),
                            dob = readString("dob"),

                            phone = readString("phone"),
                            subject = readString("subject"),
                            grade = readString("grade"),
                            className = readString("className")
                        )
                    )
                }
            }

            nextPageToken = root["nextPageToken"]
                ?.jsonPrimitive
                ?.content

        } while (!nextPageToken.isNullOrBlank())

        return result
    }
    suspend fun createSchoolUserAccount(
        user: SchoolUser,
        temporaryPassword: String
    ): SchoolUser {
        require(user.role == "teacher" || user.role == "parent") {
            "Only teacher and parent accounts can be created here."
        }

        require(user.name.isNotBlank()) { "Full name is required." }
        require(user.email.isNotBlank()) { "Email is required." }

        val account = createAuthAccount(
            email = user.email.trim(),
            password = temporaryPassword
        )

        val uid = account.localId

        try {
            writeAccountDocument(
                collection = "Users",
                documentId = uid,
                fields = buildJsonObject {
                    put("fullName", stringField(user.name.trim()))
                    put("name", stringField(user.name.trim()))
                    put("email", stringField(user.email.trim()))
                    put("role", stringField(user.role))
                    put("phone", stringField(user.phone.trim()))

                    put("username", stringField(user.username.trim()))
                    put("student_id", stringField(user.studentId.trim()))
                    put("reg_number", stringField(user.regNumber.trim()))
                    put("dob", stringField(user.dob.trim()))

                    put("subject", stringField(user.subject.trim()))
                    put("grade", stringField(user.grade.trim()))
                    put("className", stringField(user.className.trim()))
                },
                fieldPaths = listOf(
                    "fullName",
                    "name",
                    "email",
                    "role",
                    "phone",
                    "username",
                    "student_id",
                    "reg_number",
                    "dob",
                    "subject",
                    "grade",
                    "className"
                )
            )

            return user.copy(id = uid)
        } catch (error: Exception) {
            runCatching {
                deleteAccountDocument("Users", uid)
            }

            try {
                deleteNewAuthAccount(account)
            } catch (cleanupError: Exception) {
                throw IllegalStateException(
                    "${error.message}\n\n" +
                            "Automatic Authentication cleanup failed: " +
                            cleanupError.message
                )
            }

            throw error
        }
    }
    suspend fun createAccountantAccount(
        fullName: String,
        email: String,
        phone: String,
        temporaryPassword: String
    ): SchoolUser {
        require(fullName.isNotBlank()) { "Full name is required." }
        require(email.isNotBlank()) { "Email is required." }

        val account = createAuthAccount(
            email = email.trim(),
            password = temporaryPassword
        )

        val uid = account.localId

        try {
            writeAccountDocument(
                collection = "Accountants",
                documentId = uid,
                fields = buildJsonObject {
                    put("fullName", stringField(fullName.trim()))
                    put("email", stringField(email.trim()))
                    put("phone", stringField(phone.trim()))
                    put("role", stringField("accountant"))
                },
                fieldPaths = listOf(
                    "fullName",
                    "email",
                    "phone",
                    "role"
                )
            )

            writeAccountDocument(
                collection = "Users",
                documentId = uid,
                fields = buildJsonObject {
                    put("role", stringField("accountant"))
                    put("email", stringField(email.trim()))
                    put("fullName", stringField(fullName.trim()))
                },
                fieldPaths = listOf("role", "email", "fullName")
            )

            return SchoolUser(
                id = uid,
                name = fullName.trim(),
                role = "accountant",
                email = email.trim(),
                phone = phone.trim()
            )
        } catch (error: Exception) {
            runCatching {
                deleteAccountDocument("Users", uid)
            }
            runCatching {
                deleteAccountDocument("Accountants", uid)
            }

            try {
                deleteNewAuthAccount(account)
            } catch (cleanupError: Exception) {
                throw IllegalStateException(
                    "${error.message}\n\n" +
                            "Automatic Authentication cleanup failed: " +
                            cleanupError.message
                )
            }

            throw error
        }
    }
    suspend fun saveUser(user: SchoolUser): SchoolUser {
        require(user.role == "teacher" || user.role == "parent") {
            "Role must be teacher or parent."
        }

        require(user.name.isNotBlank()) {
            "Name is required."
        }

        require(user.username.isNotBlank()) {
            "Username is required."
        }

        val documentId = user.id.ifBlank {
            user.username.trim()
        }

        require(documentId.isNotBlank()) {
            "A user ID is required."
        }

        val fields = buildJsonObject {
            // Keep both fields for compatibility
            put("name", stringField(user.name.trim()))
            put("fullName", stringField(user.name.trim()))

            put("role", stringField(user.role))
            put("username", stringField(user.username.trim()))
            put("email", stringField(user.email.trim()))

            // Parent fields
            put("student_id", stringField(user.studentId.trim()))
            put("reg_number", stringField(user.regNumber.trim()))
            put("dob", stringField(user.dob.trim()))

            // Teacher fields
            put("phone", stringField(user.phone.trim()))
            put("subject", stringField(user.subject.trim()))
            put("grade", stringField(user.grade.trim()))
            put("className", stringField(user.className.trim()))
        }

        val fieldNames = listOf(
            "name",
            "fullName",
            "role",
            "username",
            "email",
            "student_id",
            "reg_number",
            "dob",
            "phone",
            "subject",
            "grade",
            "className"
        )

        val response = client.patch("$DOCUMENTS_URL/Users/$documentId") {
            bearerAuth(requireSession())
            contentType(ContentType.Application.Json)

            fieldNames.forEach {
                parameter("updateMask.fieldPaths", it)
            }

            setBody(
                buildJsonObject {
                    put("fields", fields)
                }
            )
        }

        val body = response.bodyAsText()

        if (!response.status.isSuccess()) {
            throw IllegalStateException("Could not save user: $body")
        }

        return user.copy(id = documentId)
    }

    suspend fun deleteUser(id: String) {
        require(id.isNotBlank()) { "User ID is missing." }

        val response = client.delete("$DOCUMENTS_URL/Users/$id") {
            bearerAuth(requireSession())
        }

        if (!response.status.isSuccess() &&
            response.status != HttpStatusCode.NotFound
        ) {
            throw IllegalStateException(
                "Could not delete user: ${response.bodyAsText()}"
            )
        }
    }

    suspend fun getPayments(): List<PaymentRecord> {
        val token = requireSession()
        val response = client.get("$DOCUMENTS_URL/Payments") {
            bearerAuth(token)
        }

        val body = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException("Could not load payments: $body")
        }

        val root = jsonParser.parseToJsonElement(body).jsonObject

        return root["documents"]?.jsonArray?.map { element ->
            val doc = element.jsonObject
            val fields = doc["fields"]?.jsonObject ?: buildJsonObject {}

            fun readString(name: String): String =
                fields[name]?.jsonObject?.get("stringValue")
                    ?.jsonPrimitive?.contentOrNull ?: ""

            fun readNumber(name: String): Double =
                fields[name]?.jsonObject?.get("doubleValue")
                    ?.jsonPrimitive?.doubleOrNull
                    ?: fields[name]?.jsonObject?.get("integerValue")
                        ?.jsonPrimitive?.contentOrNull?.toDoubleOrNull()
                    ?: 0.0

            PaymentRecord(
                id = doc["name"]?.jsonPrimitive?.content
                    ?.substringAfterLast('/') ?: "",
                studentId = readString("studentId"),
                studentNumber = readString("studentNumber"),
                studentName = readString("studentName"),
                amount = readNumber("amount"),
                paymentDate = readString("paymentDate"),
                paymentMethod = readString("paymentMethod"),
                reference = readString("reference"),
                description = readString("description"),
                recordedBy = readString("recordedBy")
            )
        } ?: emptyList()
    }

    suspend fun savePayment(payment: PaymentRecord): PaymentRecord {
        require(payment.studentId.isNotBlank()) {
            "Please select a student."
        }
        require(payment.amount > 0.0) {
            "Payment amount must be greater than zero."
        }
        require(payment.paymentDate.isNotBlank()) {
            "Payment date is required."
        }

        val token = requireSession()
        val documentId = payment.id.ifBlank {
            java.util.UUID.randomUUID().toString()
        }

        val fields = buildJsonObject {
            put("studentId", stringField(payment.studentId))
            put("studentNumber", stringField(payment.studentNumber))
            put("studentName", stringField(payment.studentName))
            put("amount", buildJsonObject {
                put("doubleValue", payment.amount)
            })
            put("paymentDate", stringField(payment.paymentDate))
            put("paymentMethod", stringField(payment.paymentMethod))
            put("reference", stringField(payment.reference))
            put("description", stringField(payment.description))
            put("recordedBy", stringField(payment.recordedBy))
        }

        val response = client.patch("$DOCUMENTS_URL/Payments/$documentId") {
            bearerAuth(token)
            contentType(ContentType.Application.Json)

            listOf(
                "studentId",
                "studentNumber",
                "studentName",
                "amount",
                "paymentDate",
                "paymentMethod",
                "reference",
                "description",
                "recordedBy"
            ).forEach {
                parameter("updateMask.fieldPaths", it)
            }

            setBody(buildJsonObject {
                put("fields", fields)
            })
        }

        val body = response.bodyAsText()

        if (!response.status.isSuccess()) {
            println("PAYMENT SAVE FAILED: HTTP ${response.status.value}")
            println("Firebase response: $body")

            throw IllegalStateException(
                "Could not save payment: $body"
            )
        }

        println("PAYMENT SAVED: $documentId")

        return payment.copy(id = documentId)
    }


    suspend fun deletePayment(id: String) {
        require(id.isNotBlank()) { "Payment ID is missing." }

        val response = client.delete("$DOCUMENTS_URL/Payments/$id") {
            bearerAuth(requireSession())
        }

        if (!response.status.isSuccess() &&
            response.status != HttpStatusCode.NotFound
        ) {
            throw IllegalStateException(
                "Could not delete payment: ${response.bodyAsText()}"
            )
        }
    }
    suspend fun getTimetable(): List<TimetableEntry> {
        val response = client.get("$DOCUMENTS_URL/Timetable") {
            bearerAuth(requireSession())
        }

        val body = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException("Could not load timetable: $body")
        }

        val root = jsonParser.parseToJsonElement(body).jsonObject

        return root["documents"]?.jsonArray?.map { element ->
            val doc = element.jsonObject
            val fields = doc["fields"]?.jsonObject ?: buildJsonObject {}

            fun read(name: String): String =
                fields[name]?.jsonObject
                    ?.get("stringValue")
                    ?.jsonPrimitive
                    ?.contentOrNull ?: ""

            TimetableEntry(
                id = doc["name"]?.jsonPrimitive?.content
                    ?.substringAfterLast('/') ?: "",
                className = read("className"),
                subject = read("subject"),
                teacherId = read("teacherId"),
                teacherName = read("teacherName"),
                dayOfWeek = read("dayOfWeek"),
                startTime = read("startTime"),
                endTime = read("endTime"),
                room = read("room"),
                academicYear = read("academicYear"),
                term = read("term")
            )
        }?.sortedWith(
            compareBy<TimetableEntry> { dayOrder(it.dayOfWeek) }
                .thenBy { it.startTime }
        ) ?: emptyList()
    }

    suspend fun saveTimetableEntry(entry: TimetableEntry): TimetableEntry {
        require(entry.className.isNotBlank()) { "Class is required." }
        require(entry.subject.isNotBlank()) { "Subject is required." }
        require(entry.dayOfWeek.isNotBlank()) { "Day is required." }
        require(entry.startTime.isNotBlank()) { "Start time is required." }
        require(entry.endTime.isNotBlank()) { "End time is required." }
        require(entry.startTime < entry.endTime) {
            "End time must be later than start time."
        }

        val documentId = entry.id.ifBlank {
            java.util.UUID.randomUUID().toString()
        }

        val fields = buildJsonObject {
            put("className", stringField(entry.className.trim()))
            put("subject", stringField(entry.subject.trim()))
            put("teacherId", stringField(entry.teacherId.trim()))
            put("teacherName", stringField(entry.teacherName.trim()))
            put("dayOfWeek", stringField(entry.dayOfWeek))
            put("startTime", stringField(entry.startTime))
            put("endTime", stringField(entry.endTime))
            put("room", stringField(entry.room.trim()))
            put("academicYear", stringField(entry.academicYear.trim()))
            put("term", stringField(entry.term.trim()))
        }

        val fieldNames = listOf(
            "className", "subject", "teacherId", "teacherName",
            "dayOfWeek", "startTime", "endTime", "room",
            "academicYear", "term"
        )

        val response = client.patch("$DOCUMENTS_URL/Timetable/$documentId") {
            bearerAuth(requireSession())
            contentType(ContentType.Application.Json)
            fieldNames.forEach { parameter("updateMask.fieldPaths", it) }
            setBody(buildJsonObject { put("fields", fields) })
        }

        val body = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException("Could not save timetable entry: $body")
        }

        return entry.copy(id = documentId)
    }

    suspend fun deleteTimetableEntry(id: String) {
        require(id.isNotBlank()) { "Timetable entry ID is missing." }

        val response = client.delete("$DOCUMENTS_URL/Timetable/$id") {
            bearerAuth(requireSession())
        }

        if (!response.status.isSuccess() &&
            response.status != HttpStatusCode.NotFound
        ) {
            throw IllegalStateException(
                "Could not delete timetable entry: ${response.bodyAsText()}"
            )
        }
    }

    private fun dayOrder(day: String): Int = when (day) {
        "Monday" -> 1
        "Tuesday" -> 2
        "Wednesday" -> 3
        "Thursday" -> 4
        "Friday" -> 5
        "Saturday" -> 6
        "Sunday" -> 7
        else -> 8
    }

    // ================= ASSIGNMENTS =================

    suspend fun getAssignments(): List<Assignment> {
        val response = client.get("$DOCUMENTS_URL/Assignments") {
            bearerAuth(requireSession())
        }

        val body = response.bodyAsText()

        if (!response.status.isSuccess()) {
            throw IllegalStateException("Could not load assignments: $body")
        }

        val root = jsonParser.parseToJsonElement(body).jsonObject

        val documents = root["documents"]?.jsonArray ?: return emptyList()

        return documents.map { element ->
            val doc = element.jsonObject
            val fields = doc["fields"]?.jsonObject ?: buildJsonObject {}

            fun read(name: String): String {
                return fields[name]
                    ?.jsonObject
                    ?.get("stringValue")
                    ?.jsonPrimitive
                    ?.contentOrNull
                    ?: ""
            }

            Assignment(
                id = doc["name"]?.jsonPrimitive?.content
                    ?.substringAfterLast('/') ?: "",
                title = read("title"),
                instructions = read("instructions"),
                className = read("className"),
                subject = read("subject"),
                teacherId = read("teacherId"),
                teacherName = read("teacherName"),
                assignedDate = read("assignedDate"),
                dueDate = read("dueDate"),
                academicYear = read("academicYear"),
                term = read("term")
            )
        }.sortedBy { it.dueDate }
    }

    suspend fun saveAssignment(assignment: Assignment): Assignment {
        require(assignment.title.isNotBlank()) {
            "Assignment title is required."
        }
        require(assignment.className.isNotBlank()) {
            "Class is required."
        }
        require(assignment.subject.isNotBlank()) {
            "Subject is required."
        }
        require(assignment.dueDate.isNotBlank()) {
            "Due date is required."
        }

        val documentId = assignment.id.ifBlank {
            java.util.UUID.randomUUID().toString()
        }

        val fields = buildJsonObject {
            put("title", stringField(assignment.title.trim()))
            put("instructions", stringField(assignment.instructions.trim()))
            put("className", stringField(assignment.className.trim()))
            put("subject", stringField(assignment.subject.trim()))
            put("teacherId", stringField(assignment.teacherId.trim()))
            put("teacherName", stringField(assignment.teacherName.trim()))
            put("assignedDate", stringField(assignment.assignedDate))
            put("dueDate", stringField(assignment.dueDate))
            put("academicYear", stringField(assignment.academicYear.trim()))
            put("term", stringField(assignment.term.trim()))
        }

        val fieldNames = listOf(
            "title", "instructions", "className", "subject",
            "teacherId", "teacherName", "assignedDate", "dueDate",
            "academicYear", "term"
        )

        val response = client.patch(
            "$DOCUMENTS_URL/Assignments/$documentId"
        ) {
            bearerAuth(requireSession())
            contentType(ContentType.Application.Json)
            fieldNames.forEach {
                parameter("updateMask.fieldPaths", it)
            }
            setBody(buildJsonObject {
                put("fields", fields)
            })
        }

        val body = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException("Could not save assignment: $body")
        }

        return assignment.copy(id = documentId)
    }

    suspend fun deleteAssignment(id: String) {
        require(id.isNotBlank()) { "Assignment ID is missing." }

        val response = client.delete("$DOCUMENTS_URL/Assignments/$id") {
            bearerAuth(requireSession())
        }

        if (!response.status.isSuccess() &&
            response.status != HttpStatusCode.NotFound
        ) {
            throw IllegalStateException(
                "Could not delete assignment: ${response.bodyAsText()}"
            )
        }
    }

    // ============== ASSIGNMENT SUBMISSIONS ==============
    suspend fun getAssignmentSubmissions(
        assignmentId: String
    ): List<AssignmentSubmission> {

        require(assignmentId.isNotBlank()) {
            "Assignment ID is required."
        }

        val response = client.get(
            "$DOCUMENTS_URL/AssignmentSubmissions"
        ) {
            bearerAuth(requireSession())
        }

        val body = response.bodyAsText()

        if (!response.status.isSuccess()) {
            throw IllegalStateException(
                "Could not load submissions: $body"
            )
        }

        val root = jsonParser.parseToJsonElement(body).jsonObject
        val documents = root["documents"]?.jsonArray ?: return emptyList()

        return documents.mapNotNull { element ->
            val doc = element.jsonObject
            val fields = doc["fields"]?.jsonObject ?: buildJsonObject {}

            fun read(name: String): String {
                return fields[name]
                    ?.jsonObject
                    ?.get("stringValue")
                    ?.jsonPrimitive
                    ?.contentOrNull
                    ?: ""
            }

            fun readMark(): Double? {
                val value = fields["mark"]?.jsonObject ?: return null

                return value["doubleValue"]?.jsonPrimitive?.doubleOrNull
                    ?: value["integerValue"]?.jsonPrimitive
                        ?.contentOrNull?.toDoubleOrNull()
            }

            val submission = AssignmentSubmission(
                id = doc["name"]?.jsonPrimitive?.content
                    ?.substringAfterLast('/') ?: "",
                assignmentId = read("assignmentId"),
                studentId = read("studentId"),
                studentName = read("studentName"),
                studentNumber = read("studentNumber"),
                answerText = read("answerText"),
                attachmentPath = read("attachmentPath"),
                submittedAt = read("submittedAt"),
                status = read("status").ifBlank { "Submitted" },
                mark = readMark(),
                feedback = read("feedback"),
                teacherId = read("teacherId")
            )

            submission.takeIf {
                it.assignmentId == assignmentId
            }
        }
    }

    suspend fun saveAssignmentSubmission(
        submission: AssignmentSubmission
    ): AssignmentSubmission {
        require(submission.assignmentId.isNotBlank()) {
            "Assignment is required."
        }
        require(submission.studentId.isNotBlank()) {
            "Student ID is required."
        }

        val documentId = submission.id.ifBlank {
            java.util.UUID.randomUUID().toString()
        }

        val fields = buildJsonObject {
            put("assignmentId", stringField(submission.assignmentId))
            put("studentId", stringField(submission.studentId))
            put("studentName", stringField(submission.studentName.trim()))
            put("studentNumber", stringField(submission.studentNumber.trim()))
            put("answerText", stringField(submission.answerText.trim()))
            put("attachmentPath", stringField(submission.attachmentPath.trim()))
            put(
                "submittedAt",
                stringField(
                    submission.submittedAt.ifBlank {
                        java.time.Instant.now().toString()
                    }
                )
            )
            put("status", stringField(submission.status))
            put("teacherId", stringField(submission.teacherId))
            put("feedback", stringField(submission.feedback))

            submission.mark?.let {
                put("mark", buildJsonObject {
                    put("doubleValue", it)
                })
            }
        }

        val fieldNames = mutableListOf(
            "assignmentId", "studentId", "studentName",
            "studentNumber", "answerText", "attachmentPath",
            "submittedAt", "status", "teacherId", "feedback"
        )

        if (submission.mark != null) {
            fieldNames.add("mark")
        }

        val response = client.patch(
            "$DOCUMENTS_URL/AssignmentSubmissions/$documentId"
        ) {
            bearerAuth(requireSession())
            contentType(ContentType.Application.Json)
            fieldNames.forEach {
                parameter("updateMask.fieldPaths", it)
            }
            setBody(buildJsonObject {
                put("fields", fields)
            })
        }

        val body = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException(
                "Could not save submission: $body"
            )
        }

        return submission.copy(
            id = documentId,
            submittedAt = submission.submittedAt.ifBlank {
                java.time.Instant.now().toString()
            }
        )
    }

    suspend fun gradeAssignmentSubmission(
        submissionId: String,
        mark: Double,
        feedback: String
    ) {
        require(submissionId.isNotBlank()) {
            "Submission ID is required."
        }
        require(mark >= 0.0) {
            "Mark cannot be negative."
        }

        val fields = buildJsonObject {
            put("mark", buildJsonObject {
                put("doubleValue", mark)
            })
            put("feedback", stringField(feedback.trim()))
            put("status", stringField("Graded"))
        }

        val response = client.patch(
            "$DOCUMENTS_URL/AssignmentSubmissions/$submissionId"
        ) {
            bearerAuth(requireSession())
            contentType(ContentType.Application.Json)

            listOf("mark", "feedback", "status").forEach {
                parameter("updateMask.fieldPaths", it)
            }

            setBody(buildJsonObject {
                put("fields", fields)
            })
        }

        val body = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException(
                "Could not grade submission: $body"
            )
        }
    }

}
