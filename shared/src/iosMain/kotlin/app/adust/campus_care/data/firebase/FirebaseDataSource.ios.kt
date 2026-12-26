package app.adust.campus_care.data.firebase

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

object IosFirebaseBridge {
    var delegate: FirebaseDataSource? = null
}

actual fun createFirebaseDataSource(): FirebaseDataSource =
    IosFirebaseBridge.delegate ?: UnconfiguredIosFirebaseDataSource

private object UnconfiguredIosFirebaseDataSource : FirebaseDataSource {
    private fun unsupported(): Nothing =
        error("Firebase iOS SDK bridge is not configured. Register IosFirebaseBridge.delegate in iosApp.")

    override suspend fun register(
        name: String,
        email: String,
        phone: String,
        password: String,
        role: Role,
        studentId: String?,
        department: String?,
    ) = unsupported()

    override suspend fun login(email: String, password: String): UserSession = unsupported()
    override suspend fun updateDeviceToken(fcmToken: String?) = unsupported()
    override suspend fun logout() = Unit
    override suspend fun getAllUsers(): List<UserAccount> = unsupported()
    override suspend fun updateUserApproval(userId: String, status: ApprovalStatus) = unsupported()
    override suspend fun createStaffByAdmin(
        name: String,
        email: String,
        phone: String,
        department: String,
        password: String,
    ) = unsupported()
    override suspend fun uploadImage(bytes: ByteArray, fileName: String, mimeType: String): String = unsupported()
    override suspend fun submitComplaint(
        category: String,
        title: String,
        description: String,
        location: String,
        imageUrl: String?,
    ): String = unsupported()

    override suspend fun getMyComplaints(status: ComplaintStatus?): List<Complaint> = unsupported()
    override suspend fun getAssignedComplaints(staffName: String): List<Complaint> = unsupported()
    override suspend fun getComplaintDetail(id: String): ComplaintDetail = unsupported()
    override suspend fun getAllComplaints(
        category: String?,
        status: ComplaintStatus?,
        query: String?,
    ): List<Complaint> = unsupported()

    override suspend fun updateStatus(id: String, status: ComplaintStatus, remarks: String) = unsupported()
    override suspend fun assignStaff(id: String, staffName: String, staffPhone: String?) = unsupported()
    override suspend fun getStaff(): List<StaffMember> = unsupported()
    override suspend fun getReportSummary(): ReportSummary = unsupported()
    override suspend fun getCategories(): List<CategoryItem> = unsupported()
    override suspend fun createCategory(name: String, locationType: String) = unsupported()
    override suspend fun updateCategory(categoryId: String, name: String, locationType: String) = unsupported()
    override suspend fun deleteCategory(categoryId: String) = unsupported()
    override suspend fun getRooms(): List<RoomItem> = unsupported()
    override suspend fun createRoom(type: String, name: String, building: String?, gender: String?) = unsupported()
    override suspend fun updateRoom(roomId: String, type: String, name: String, building: String?, gender: String?) = unsupported()
    override suspend fun deleteRoom(roomId: String) = unsupported()
    override suspend fun getDepartments(type: String?): List<DepartmentItem> = unsupported()
    override suspend fun createDepartment(name: String, type: String) = unsupported()
    override suspend fun updateDepartment(departmentId: String, name: String, type: String) = unsupported()
    override suspend fun deleteDepartment(departmentId: String) = unsupported()
    override suspend fun createStudentByAdmin(name: String, email: String, phone: String, studentId: String, department: String, password: String) = unsupported()
    override suspend fun updateStudentByAdmin(userId: String, name: String, phone: String, studentId: String, department: String) = unsupported()
    override suspend fun updateStaffByAdmin(userId: String, name: String, email: String, phone: String, department: String) = unsupported()
    override suspend fun deleteUserByAdmin(userId: String) = unsupported()
    override suspend fun getMyNotifications(): List<NotificationItem> = unsupported()
    override fun observeMaintenanceConfig(): Flow<MaintenanceConfig> = flowOf(MaintenanceConfig())
    override suspend fun getMaintenanceConfig(): MaintenanceConfig = MaintenanceConfig()
    override suspend fun updateMaintenanceConfig(config: MaintenanceConfig) = unsupported()
}
