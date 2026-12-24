package app.adust.campus_care.domain.repository

import app.adust.campus_care.domain.model.Complaint
import app.adust.campus_care.domain.model.ComplaintDetail
import app.adust.campus_care.domain.model.ComplaintStatus
import app.adust.campus_care.domain.model.ReportSummary
import app.adust.campus_care.domain.model.StaffMember
import app.adust.campus_care.domain.model.UserSession

interface AuthRepository {
    fun getSavedSession(): UserSession?
    suspend fun register(name: String, email: String, phone: String, password: String): Result<Unit>
    suspend fun login(email: String, password: String): Result<UserSession>
    suspend fun syncDeviceToken(fcmToken: String): Result<Unit>
    suspend fun logout()
}

interface ComplaintRepository {
    suspend fun uploadImage(bytes: ByteArray, fileName: String, mimeType: String): Result<String>
    suspend fun submitComplaint(
        category: String,
        title: String,
        description: String,
        location: String,
        imageUrl: String?,
    ): Result<String>

    suspend fun getMyComplaints(status: ComplaintStatus? = null): Result<List<Complaint>>
    suspend fun getComplaintDetail(id: String): Result<ComplaintDetail>

    // Admin endpoints
    suspend fun getAllComplaints(
        category: String? = null,
        status: ComplaintStatus? = null,
        query: String? = null,
    ): Result<List<Complaint>>

    suspend fun updateStatus(id: String, status: ComplaintStatus, remarks: String): Result<Unit>
    suspend fun assignStaff(id: String, staffName: String, staffPhone: String? = null): Result<Unit>
    suspend fun getStaff(): Result<List<StaffMember>>
    suspend fun getReportSummary(): Result<ReportSummary>
}
