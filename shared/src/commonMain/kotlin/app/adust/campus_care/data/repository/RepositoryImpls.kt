package app.adust.campus_care.data.repository

import app.adust.campus_care.data.local.TokenStorage
import app.adust.campus_care.data.local.currentFcmToken
import app.adust.campus_care.data.remote.AssignStaffRequestDto
import app.adust.campus_care.data.remote.CampusCareApi
import app.adust.campus_care.data.remote.ComplaintDetailDto
import app.adust.campus_care.data.remote.ComplaintSummaryDto
import app.adust.campus_care.data.remote.CreateComplaintRequestDto
import app.adust.campus_care.data.remote.LoginRequestDto
import app.adust.campus_care.data.remote.RegisterRequestDto
import app.adust.campus_care.data.remote.UpdateStatusRequestDto
import app.adust.campus_care.domain.model.Complaint
import app.adust.campus_care.domain.model.ComplaintDetail
import app.adust.campus_care.domain.model.ComplaintStatus
import app.adust.campus_care.domain.model.ComplaintUpdate
import app.adust.campus_care.domain.model.ReportSummary
import app.adust.campus_care.domain.model.Role
import app.adust.campus_care.domain.model.StaffMember
import app.adust.campus_care.domain.model.UserSession
import app.adust.campus_care.domain.repository.AuthRepository
import app.adust.campus_care.domain.repository.ComplaintRepository

class AuthRepositoryImpl(
    private val api: CampusCareApi,
    private val tokenStorage: TokenStorage,
) : AuthRepository {

    override fun getSavedSession(): UserSession? = tokenStorage.loadSession()

    override suspend fun register(
        name: String,
        email: String,
        phone: String,
        password: String,
    ): Result<Unit> = runCatching {
        api.register(RegisterRequestDto(name = name, email = email, phone = phone, password = password))
        Unit
    }

    override suspend fun login(email: String, password: String): Result<UserSession> = runCatching {
        val response = api.login(LoginRequestDto(email = email, password = password))
        val role = Role.entries.firstOrNull { it.name == response.role } ?: Role.STUDENT
        val session = UserSession(
            token = response.token,
            userId = response.userId,
            name = email.substringBefore("@"),
            email = email,
            role = role,
        )
        tokenStorage.saveSession(session)
        currentFcmToken()?.let { fcm ->
            runCatching { api.saveDeviceToken(fcm) }
        }
        session
    }

    override suspend fun syncDeviceToken(fcmToken: String): Result<Unit> = runCatching {
        api.saveDeviceToken(fcmToken)
    }

    override suspend fun logout() {
        runCatching { api.clearDeviceToken() }
        tokenStorage.clearSession()
    }
}

class ComplaintRepositoryImpl(
    private val api: CampusCareApi,
) : ComplaintRepository {

    override suspend fun uploadImage(
        bytes: ByteArray,
        fileName: String,
        mimeType: String,
    ): Result<String> = runCatching {
        api.uploadImage(bytes, fileName, mimeType).imageUrl
    }

    override suspend fun submitComplaint(
        category: String,
        title: String,
        description: String,
        location: String,
        imageUrl: String?,
    ): Result<String> = runCatching {
        api.createComplaint(
            CreateComplaintRequestDto(
                category = category,
                title = title,
                description = description,
                location = location,
                imageUrl = imageUrl,
            ),
        ).complaintId
    }

    override suspend fun getMyComplaints(status: ComplaintStatus?): Result<List<Complaint>> = runCatching {
        api.getMyComplaints(status?.name).map { it.toDomain() }
    }

    override suspend fun getComplaintDetail(id: String): Result<ComplaintDetail> = runCatching {
        api.getComplaintDetail(id).toDomain()
    }

    override suspend fun getAllComplaints(
        category: String?,
        status: ComplaintStatus?,
        query: String?,
    ): Result<List<Complaint>> = runCatching {
        api.getAllComplaints(category, status?.name, query).map { it.toDomain() }
    }

    override suspend fun updateStatus(
        id: String,
        status: ComplaintStatus,
        remarks: String,
    ): Result<Unit> = runCatching {
        api.updateStatus(id, UpdateStatusRequestDto(status = status.name, remarks = remarks))
    }

    override suspend fun assignStaff(
        id: String,
        staffName: String,
        staffPhone: String?,
    ): Result<Unit> = runCatching {
        api.assignStaff(id, AssignStaffRequestDto(staffName = staffName, staffPhone = staffPhone))
    }

    override suspend fun getStaff(): Result<List<StaffMember>> = runCatching {
        api.getStaff().map { StaffMember(it.name, it.department, it.phone) }
    }

    override suspend fun getReportSummary(): Result<ReportSummary> = runCatching {
        val dto = api.getReportSummary()
        ReportSummary(
            total = dto.total,
            pending = dto.pending,
            inProgress = dto.inProgress,
            resolved = dto.resolved,
            byCategory = dto.byCategory,
        )
    }

    private fun ComplaintSummaryDto.toDomain() = Complaint(
        complaintId = complaintId,
        userId = userId,
        studentName = studentName,
        category = category,
        location = location,
        title = title,
        status = parseStatus(status),
        assignedStaff = assignedStaff,
        createdAt = createdAt,
    )

    private fun ComplaintDetailDto.toDomain() = ComplaintDetail(
        complaintId = complaintId,
        userId = userId,
        studentName = studentName,
        category = category,
        title = title,
        description = description,
        imageUrl = imageUrl,
        location = location,
        status = parseStatus(status),
        assignedStaff = assignedStaff,
        createdAt = createdAt,
        updates = updates.map {
            ComplaintUpdate(
                updateId = it.updateId,
                status = parseStatus(it.status),
                remarks = it.remarks,
                updatedAt = it.updatedAt,
            )
        },
    )

    private fun parseStatus(raw: String): ComplaintStatus =
        ComplaintStatus.entries.firstOrNull { it.name == raw } ?: ComplaintStatus.PENDING
}
