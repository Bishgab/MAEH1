
package com.example.maeh1.desktop

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL

@Serializable
data class AttendanceEvent(
    val id: Long,
    @SerialName("fingerprint_id")
    val fingerprintId: Int,
    @SerialName("event_type")
    val eventType: String,
    @SerialName("received_at")
    val receivedAt: String
)

class AttendanceGateway(
    private val baseUrl: String = "http://192.168.1.203:5000",
    private val deviceToken: String = System.getenv("MAEH_DEVICE_TOKEN").orEmpty()
) {
    private val json = Json {
        ignoreUnknownKeys = true
    }

    suspend fun getAttendance(): List<AttendanceEvent> =
        withContext(Dispatchers.IO) {
            require(deviceToken.isNotBlank()) {
                "MAEH_DEVICE_TOKEN environment variable is not set."
            }

            val connection = URL("$baseUrl/attendance")
                .openConnection() as HttpURLConnection

            try {
                connection.requestMethod = "GET"
                connection.connectTimeout = 5000
                connection.readTimeout = 5000
                connection.setRequestProperty(
                    "X-MAEH-Token",
                    deviceToken
                )

                val status = connection.responseCode

                if (status != HttpURLConnection.HTTP_OK) {
                    throw IllegalStateException(
                        "Attendance gateway returned HTTP $status"
                    )
                }

                val response = connection.inputStream
                    .bufferedReader()
                    .use { it.readText() }

                json.decodeFromString<List<AttendanceEvent>>(response)
            } finally {
                connection.disconnect()
            }
        }
}
