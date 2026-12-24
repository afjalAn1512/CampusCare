package app.adust.campus_care.data.remote

import app.adust.campus_care.data.local.defaultApiBaseUrl
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.delete
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class CampusCareApi(
    private val baseUrl: String = defaultApiBaseUrl(),
    private val tokenProvider: () -> String?,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val client = HttpClient {
        install(ContentNegotiation) {
            json(json)
        }
    }

    private fun authHeader(): String? = tokenProvider()?.let { "Bearer $it" }

    private suspend inline fun <reified T> HttpResponse.parseOrThrow(): T {
        if (status.isSuccess()) {
            return body()
        }
        val raw = runCatching { bodyAsText() }.getOrNull().orEmpty()
        val parsed = runCatching { json.decodeFromString<ApiErrorDto>(raw) }.getOrNull()
        throw IllegalStateException(parsed?.message ?: "Request failed (${status.value})")
    }

    private suspend fun HttpResponse.ensureSuccess() {
        if (!status.isSuccess()) {
            val raw = runCatching { bodyAsText() }.getOrNull().orEmpty()
            val parsed = runCatching { json.decodeFromString<ApiErrorDto>(raw) }.getOrNull()
            throw IllegalStateException(parsed?.message ?: "Request failed (${status.value})")
        }
    }

    suspend fun register(request: RegisterRequestDto): RegisterResponseDto =
        client.post("$baseUrl/auth/register") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.parseOrThrow()

    suspend fun login(request: LoginRequestDto): LoginResponseDto =
        client.post("$baseUrl/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.parseOrThrow()

    suspend fun saveDeviceToken(fcmToken: String) {
        client.post("$baseUrl/users/device-token") {
            authHeader()?.let { header(HttpHeaders.Authorization, it) }
            contentType(ContentType.Application.Json)
            setBody(DeviceTokenRequestDto(fcmToken))
        }.ensureSuccess()
    }

    suspend fun clearDeviceToken() {
        client.delete("$baseUrl/users/device-token") {
            authHeader()?.let { header(HttpHeaders.Authorization, it) }
        }
    }

    suspend fun uploadImage(bytes: ByteArray, fileName: String, mimeType: String): UploadResponseDto =
        client.submitFormWithBinaryData(
            url = "$baseUrl/upload",
            formData = formData {
                append(
                    key = "file",
                    value = bytes,
                    headers = Headers.build {
                        append(HttpHeaders.ContentType, mimeType)
                        append(HttpHeaders.ContentDisposition, "filename=\"$fileName\"")
                    },
                )
            },
        ) {
            authHeader()?.let { header(HttpHeaders.Authorization, it) }
        }.parseOrThrow()

    suspend fun createComplaint(request: CreateComplaintRequestDto): CreateComplaintResponseDto =
        client.post("$baseUrl/complaints") {
            authHeader()?.let { header(HttpHeaders.Authorization, it) }
            contentType(ContentType.Application.Json)
            setBody(request)
        }.parseOrThrow()

    suspend fun getMyComplaints(status: String?): List<ComplaintSummaryDto> =
        client.get("$baseUrl/complaints/my") {
            authHeader()?.let { header(HttpHeaders.Authorization, it) }
            if (!status.isNullOrBlank()) parameter("status", status)
        }.parseOrThrow()

    suspend fun getComplaintDetail(id: String): ComplaintDetailDto =
        client.get("$baseUrl/complaints/$id") {
            authHeader()?.let { header(HttpHeaders.Authorization, it) }
        }.parseOrThrow()

    suspend fun getAllComplaints(
        category: String?,
        status: String?,
        query: String?,
    ): List<ComplaintSummaryDto> =
        client.get("$baseUrl/complaints") {
            authHeader()?.let { header(HttpHeaders.Authorization, it) }
            if (!category.isNullOrBlank()) parameter("category", category)
            if (!status.isNullOrBlank()) parameter("status", status)
            if (!query.isNullOrBlank()) parameter("q", query)
        }.parseOrThrow()

    suspend fun updateStatus(id: String, request: UpdateStatusRequestDto) {
        client.patch("$baseUrl/complaints/$id/status") {
            authHeader()?.let { header(HttpHeaders.Authorization, it) }
            contentType(ContentType.Application.Json)
            setBody(request)
        }.ensureSuccess()
    }

    suspend fun assignStaff(id: String, request: AssignStaffRequestDto) {
        client.post("$baseUrl/complaints/$id/assign") {
            authHeader()?.let { header(HttpHeaders.Authorization, it) }
            contentType(ContentType.Application.Json)
            setBody(request)
        }.ensureSuccess()
    }

    suspend fun getStaff(): List<StaffMemberDto> =
        client.get("$baseUrl/staff") {
            authHeader()?.let { header(HttpHeaders.Authorization, it) }
        }.parseOrThrow()

    suspend fun getReportSummary(): ReportSummaryDto =
        client.get("$baseUrl/reports/summary") {
            authHeader()?.let { header(HttpHeaders.Authorization, it) }
        }.parseOrThrow()
}
