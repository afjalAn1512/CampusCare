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

interface FirebaseDataSource {
    suspend fun register(
        name: String,
        email: String,
        phone: String,
        password: String,
        role: Role = Role.STUDENT,
        studentId: String? = null,
        department: String? = null,
    )
    suspend fun login(email: String, password: String): UserSession
    suspend fun updateDeviceToken(fcmToken: String?)
    suspend fun logout()
    suspend fun getAllUsers(): List<UserAccount>
    suspend fun updateUserApproval(userId: String, status: ApprovalStatus)
    suspend fun createStaffByAdmin(
        name: String,
        email: String,
        phone: String,
        department: String,
        password: String,
    )

    suspend fun uploadImage(bytes: ByteArray, fileName: String, mimeType: String): String
    suspend fun submitComplaint(
        category: String,
        title: String,
        description: String,
        location: String,
        imageUrl: String?,
    ): String

    suspend fun getMyComplaints(status: ComplaintStatus? = null): List<Complaint>
    suspend fun getAssignedComplaints(staffName: String): List<Complaint>
    suspend fun getComplaintDetail(id: String): ComplaintDetail

    suspend fun getAllComplaints(
        category: String? = null,
        status: ComplaintStatus? = null,
        query: String? = null,
    ): List<Complaint>

    suspend fun updateStatus(id: String, status: ComplaintStatus, remarks: String)
    suspend fun assignStaff(id: String, staffName: String, staffPhone: String?)
    suspend fun getStaff(): List<StaffMember>
    suspend fun getReportSummary(): ReportSummary
    suspend fun getCategories(): List<CategoryItem>
    suspend fun createCategory(name: String, locationType: String)
    suspend fun updateCategory(categoryId: String, name: String, locationType: String)
    suspend fun deleteCategory(categoryId: String)

    suspend fun getRooms(): List<RoomItem>
    suspend fun createRoom(type: String, name: String, building: String?, gender: String?)
    suspend fun updateRoom(roomId: String, type: String, name: String, building: String?, gender: String?)
    suspend fun deleteRoom(roomId: String)

    suspend fun getDepartments(type: String? = null): List<DepartmentItem>
    suspend fun createDepartment(name: String, type: String)
    suspend fun updateDepartment(departmentId: String, name: String, type: String)
    suspend fun deleteDepartment(departmentId: String)

    suspend fun createStudentByAdmin(
        name: String,
        email: String,
        phone: String,
        studentId: String,
        department: String,
        password: String,
    )
    suspend fun updateStudentByAdmin(
        userId: String,
        name: String,
        phone: String,
        studentId: String,
        department: String,
    )
    suspend fun updateStaffByAdmin(
        userId: String,
        name: String,
        email: String,
        phone: String,
        department: String,
    )
    suspend fun deleteUserByAdmin(userId: String)

    suspend fun getMyNotifications(): List<NotificationItem>
    fun observeMaintenanceConfig(): Flow<MaintenanceConfig>
    suspend fun getMaintenanceConfig(): MaintenanceConfig
    suspend fun updateMaintenanceConfig(config: MaintenanceConfig)
}

expect fun createFirebaseDataSource(): FirebaseDataSource
