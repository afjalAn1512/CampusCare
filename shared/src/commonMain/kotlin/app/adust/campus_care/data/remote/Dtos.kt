package app.adust.campus_care.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class ApiErrorDto(
    val timestamp: String? = null,
    val status: Int? = null,
    val error: String? = null,
    val message: String? = null,
    val path: String? = null,
)

@Serializable
data class RegisterRequestDto(
    val name: String,
    val email: String,
    val phone: String,
    val password: String,
)

@Serializable
data class RegisterResponseDto(
    val userId: String,
    val name: String,
    val email: String,
    val role: String,
)

@Serializable
data class LoginRequestDto(
    val email: String,
    val password: String,
)

@Serializable
data class LoginResponseDto(
    val token: String,
    val role: String,
    val userId: String,
)

@Serializable
data class DeviceTokenRequestDto(
    val fcmToken: String,
)

@Serializable
data class UploadResponseDto(
    val imageUrl: String,
)

@Serializable
data class CreateComplaintRequestDto(
    val category: String,
    val title: String,
    val description: String,
    val location: String,
    val imageUrl: String? = null,
)

@Serializable
data class CreateComplaintResponseDto(
    val complaintId: String,
    val status: String,
    val createdAt: String,
)

@Serializable
data class ComplaintSummaryDto(
    val complaintId: String,
    val userId: String,
    val studentName: String? = null,
    val category: String,
    val location: String,
    val title: String,
    val status: String,
    val assignedStaff: String? = null,
    val createdAt: String,
)

@Serializable
data class ComplaintUpdateDto(
    val updateId: String,
    val status: String,
    val remarks: String,
    val updatedAt: String,
)

@Serializable
data class ComplaintDetailDto(
    val complaintId: String,
    val userId: String,
    val studentName: String? = null,
    val category: String,
    val title: String,
    val description: String,
    val imageUrl: String? = null,
    val location: String,
    val status: String,
    val assignedStaff: String? = null,
    val createdAt: String,
    val updates: List<ComplaintUpdateDto> = emptyList(),
)

@Serializable
data class UpdateStatusRequestDto(
    val status: String,
    val remarks: String,
)

@Serializable
data class AssignStaffRequestDto(
    val staffName: String,
    val staffPhone: String? = null,
)

@Serializable
data class StaffMemberDto(
    val name: String,
    val department: String,
    val phone: String,
)

@Serializable
data class ReportSummaryDto(
    val total: Int,
    val pending: Int,
    val inProgress: Int,
    val resolved: Int,
    val byCategory: Map<String, Int> = emptyMap(),
)
