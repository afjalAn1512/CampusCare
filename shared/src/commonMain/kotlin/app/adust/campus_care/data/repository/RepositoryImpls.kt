package app.adust.campus_care.data.repository

import app.adust.campus_care.data.firebase.FirebaseDataSource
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
import app.adust.campus_care.domain.model.ApprovalStatus
import app.adust.campus_care.domain.model.CategoryItem
import app.adust.campus_care.domain.model.Complaint
import app.adust.campus_care.domain.model.ComplaintDetail
import app.adust.campus_care.domain.model.ComplaintStatus
import app.adust.campus_care.domain.model.ComplaintUpdate
import app.adust.campus_care.domain.model.DepartmentItem
import app.adust.campus_care.domain.model.MaintenanceConfig
import app.adust.campus_care.domain.model.NotificationItem
import app.adust.campus_care.domain.model.ReportSummary
import app.adust.campus_care.domain.model.Role
import app.adust.campus_care.domain.model.RoomItem
import app.adust.campus_care.domain.model.StaffMember
import app.adust.campus_care.domain.model.UserAccount
import app.adust.campus_care.domain.model.UserSession
import kotlinx.coroutines.flow.Flow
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

class FirebaseAuthRepositoryImpl(
    private val firebase: FirebaseDataSource,
    private val tokenStorage: TokenStorage,
) : AuthRepository {

    override fun getSavedSession(): UserSession? = tokenStorage.loadSession()

    override suspend fun register(
        name: String,
        email: String,
        phone: String,
        password: String,
    ): Result<Unit> = runCatching {
        firebase.register(name = name, email = email, phone = phone, password = password)
    }

    override suspend fun registerWithRole(
        name: String,
        email: String,
        phone: String,
        password: String,
        role: Role,
        studentId: String?,
        department: String?,
    ): Result<Unit> = runCatching {
        firebase.register(
            name = name,
            email = email,
            phone = phone,
            password = password,
            role = role,
            studentId = studentId,
            department = department,
        )
    }

    override suspend fun getAllUsers(): Result<List<UserAccount>> = runCatching {
        firebase.getAllUsers()
    }

    override suspend fun updateUserApproval(userId: String, status: ApprovalStatus): Result<Unit> = runCatching {
        firebase.updateUserApproval(userId, status)
    }

    override suspend fun createStaffByAdmin(
        name: String,
        email: String,
        phone: String,
        department: String,
        password: String,
    ): Result<Unit> = runCatching {
        firebase.createStaffByAdmin(
            name = name,
            email = email,
            phone = phone,
            department = department,
            password = password,
        )
    }

    override suspend fun updateStaffByAdmin(
        userId: String,
        name: String,
        email: String,
        phone: String,
        department: String,
    ): Result<Unit> = runCatching {
        firebase.updateStaffByAdmin(userId, name, email, phone, department)
    }

    override suspend fun createStudentByAdmin(
        name: String,
        email: String,
        phone: String,
        studentId: String,
        department: String,
        password: String,
    ): Result<Unit> = runCatching {
        firebase.createStudentByAdmin(name, email, phone, studentId, department, password)
    }

    override suspend fun updateStudentByAdmin(
        userId: String,
        name: String,
        phone: String,
        studentId: String,
        department: String,
    ): Result<Unit> = runCatching {
        firebase.updateStudentByAdmin(userId, name, phone, studentId, department)
    }

    override suspend fun deleteUserByAdmin(userId: String): Result<Unit> = runCatching {
        firebase.deleteUserByAdmin(userId)
    }

    override suspend fun login(email: String, password: String): Result<UserSession> = runCatching {
        val session = firebase.login(email = email, password = password)
        tokenStorage.saveSession(session)
        currentFcmToken()?.let { fcm ->
            runCatching { firebase.updateDeviceToken(fcm) }
        }
        session
    }

    override suspend fun syncDeviceToken(fcmToken: String): Result<Unit> = runCatching {
        firebase.updateDeviceToken(fcmToken)
    }

    override suspend fun logout() {
        runCatching { firebase.logout() }
        tokenStorage.clearSession()
    }
}

class FirebaseComplaintRepositoryImpl(
    private val firebase: FirebaseDataSource,
) : ComplaintRepository {

    override suspend fun uploadImage(
        bytes: ByteArray,
        fileName: String,
        mimeType: String,
    ): Result<String> = runCatching {
        firebase.uploadImage(bytes = bytes, fileName = fileName, mimeType = mimeType)
    }

    override suspend fun submitComplaint(
        category: String,
        title: String,
        description: String,
        location: String,
        imageUrl: String?,
    ): Result<String> = runCatching {
        firebase.submitComplaint(
            category = category,
            title = title,
            description = description,
            location = location,
            imageUrl = imageUrl,
        )
    }

    override suspend fun getMyComplaints(status: ComplaintStatus?): Result<List<Complaint>> = runCatching {
        firebase.getMyComplaints(status)
    }

    override suspend fun getAssignedComplaints(staffName: String): Result<List<Complaint>> = runCatching {
        firebase.getAssignedComplaints(staffName)
    }

    override suspend fun getComplaintDetail(id: String): Result<ComplaintDetail> = runCatching {
        firebase.getComplaintDetail(id)
    }

    override suspend fun getAllComplaints(
        category: String?,
        status: ComplaintStatus?,
        query: String?,
    ): Result<List<Complaint>> = runCatching {
        firebase.getAllComplaints(category = category, status = status, query = query)
    }

    override suspend fun updateStatus(
        id: String,
        status: ComplaintStatus,
        remarks: String,
    ): Result<Unit> = runCatching {
        firebase.updateStatus(id = id, status = status, remarks = remarks)
    }

    override suspend fun assignStaff(
        id: String,
        staffName: String,
        staffPhone: String?,
    ): Result<Unit> = runCatching {
        firebase.assignStaff(id = id, staffName = staffName, staffPhone = staffPhone)
    }

    override suspend fun getStaff(): Result<List<StaffMember>> = runCatching {
        firebase.getStaff()
    }

    override suspend fun getReportSummary(): Result<ReportSummary> = runCatching {
        firebase.getReportSummary()
    }

    override suspend fun getCategories(): Result<List<CategoryItem>> = runCatching {
        firebase.getCategories()
    }

    override suspend fun createCategory(name: String, locationType: String): Result<Unit> = runCatching {
        firebase.createCategory(name, locationType)
    }

    override suspend fun updateCategory(categoryId: String, name: String, locationType: String): Result<Unit> = runCatching {
        firebase.updateCategory(categoryId, name, locationType)
    }

    override suspend fun deleteCategory(categoryId: String): Result<Unit> = runCatching {
        firebase.deleteCategory(categoryId)
    }

    override suspend fun getRooms(): Result<List<RoomItem>> = runCatching {
        firebase.getRooms()
    }

    override suspend fun createRoom(type: String, name: String, building: String?, gender: String?): Result<Unit> = runCatching {
        firebase.createRoom(type, name, building, gender)
    }

    override suspend fun updateRoom(roomId: String, type: String, name: String, building: String?, gender: String?): Result<Unit> = runCatching {
        firebase.updateRoom(roomId, type, name, building, gender)
    }

    override suspend fun deleteRoom(roomId: String): Result<Unit> = runCatching {
        firebase.deleteRoom(roomId)
    }

    override suspend fun getDepartments(type: String?): Result<List<DepartmentItem>> = runCatching {
        firebase.getDepartments(type)
    }

    override suspend fun createDepartment(name: String, type: String): Result<Unit> = runCatching {
        firebase.createDepartment(name, type)
    }

    override suspend fun updateDepartment(departmentId: String, name: String, type: String): Result<Unit> = runCatching {
        firebase.updateDepartment(departmentId, name, type)
    }

    override suspend fun deleteDepartment(departmentId: String): Result<Unit> = runCatching {
        firebase.deleteDepartment(departmentId)
    }

    override suspend fun getMyNotifications(): Result<List<NotificationItem>> = runCatching {
        firebase.getMyNotifications()
    }

    override fun observeMaintenanceConfig(): Flow<MaintenanceConfig> =
        firebase.observeMaintenanceConfig()

    override suspend fun getMaintenanceConfig(): Result<MaintenanceConfig> = runCatching {
        firebase.getMaintenanceConfig()
    }

    override suspend fun updateMaintenanceConfig(config: MaintenanceConfig): Result<Unit> = runCatching {
        firebase.updateMaintenanceConfig(config)
    }
}
