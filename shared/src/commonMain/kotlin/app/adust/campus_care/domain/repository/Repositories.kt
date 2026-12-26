package app.adust.campus_care.domain.repository

import app.adust.campus_care.domain.model.ApprovalStatus
import app.adust.campus_care.domain.model.CategoryItem
import app.adust.campus_care.domain.model.Complaint
import app.adust.campus_care.domain.model.ComplaintDetail
import app.adust.campus_care.domain.model.ComplaintStatus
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
import kotlinx.coroutines.flow.flowOf

interface AuthRepository {
    fun getSavedSession(): UserSession?
    suspend fun register(name: String, email: String, phone: String, password: String): Result<Unit>
    suspend fun registerWithRole(
        name: String,
        email: String,
        phone: String,
        password: String,
        role: Role,
        studentId: String? = null,
        department: String? = null,
    ): Result<Unit> = register(name, email, phone, password)

    suspend fun login(email: String, password: String): Result<UserSession>
    suspend fun syncDeviceToken(fcmToken: String): Result<Unit>
    suspend fun logout()
    suspend fun getAllUsers(): Result<List<UserAccount>> = Result.success(emptyList())
    suspend fun updateUserApproval(userId: String, status: ApprovalStatus): Result<Unit> = Result.success(Unit)
    suspend fun createStaffByAdmin(
        name: String,
        email: String,
        phone: String,
        department: String,
        password: String,
    ): Result<Unit> = Result.success(Unit)
    suspend fun updateStaffByAdmin(
        userId: String,
        name: String,
        email: String,
        phone: String,
        department: String,
    ): Result<Unit> = Result.success(Unit)
    suspend fun createStudentByAdmin(
        name: String,
        email: String,
        phone: String,
        studentId: String,
        department: String,
        password: String,
    ): Result<Unit> = Result.success(Unit)
    suspend fun updateStudentByAdmin(
        userId: String,
        name: String,
        phone: String,
        studentId: String,
        department: String,
    ): Result<Unit> = Result.success(Unit)
    suspend fun deleteUserByAdmin(userId: String): Result<Unit> = Result.success(Unit)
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
    suspend fun getAssignedComplaints(staffName: String): Result<List<Complaint>> = Result.success(emptyList())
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
    suspend fun getCategories(): Result<List<CategoryItem>> = Result.success(emptyList())
    suspend fun createCategory(name: String, locationType: String): Result<Unit> = Result.success(Unit)
    suspend fun updateCategory(categoryId: String, name: String, locationType: String): Result<Unit> = Result.success(Unit)
    suspend fun deleteCategory(categoryId: String): Result<Unit> = Result.success(Unit)

    suspend fun getRooms(): Result<List<RoomItem>> = Result.success(emptyList())
    suspend fun createRoom(type: String, name: String, building: String?, gender: String?): Result<Unit> = Result.success(Unit)
    suspend fun updateRoom(roomId: String, type: String, name: String, building: String?, gender: String?): Result<Unit> = Result.success(Unit)
    suspend fun deleteRoom(roomId: String): Result<Unit> = Result.success(Unit)

    suspend fun getDepartments(type: String? = null): Result<List<DepartmentItem>> = Result.success(emptyList())
    suspend fun createDepartment(name: String, type: String): Result<Unit> = Result.success(Unit)
    suspend fun updateDepartment(departmentId: String, name: String, type: String): Result<Unit> = Result.success(Unit)
    suspend fun deleteDepartment(departmentId: String): Result<Unit> = Result.success(Unit)

    suspend fun getMyNotifications(): Result<List<NotificationItem>> = Result.success(emptyList())
    fun observeMaintenanceConfig(): Flow<MaintenanceConfig> = flowOf(MaintenanceConfig())
    suspend fun getMaintenanceConfig(): Result<MaintenanceConfig> = Result.success(MaintenanceConfig())
    suspend fun updateMaintenanceConfig(config: MaintenanceConfig): Result<Unit> = Result.success(Unit)
}
