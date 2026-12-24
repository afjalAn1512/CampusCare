package com.campuscare.dto

import com.campuscare.model.ComplaintStatus
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull

data class CreateComplaintRequest(
    @field:NotBlank(message = "Category is required")
    val category: String,
    @field:NotBlank(message = "Title is required")
    val title: String,
    @field:NotBlank(message = "Description is required")
    val description: String,
    @field:NotBlank(message = "Location is required")
    val location: String,
    val imageUrl: String? = null,
)

data class CreateComplaintResponse(
    val complaintId: String,
    val status: ComplaintStatus,
    val createdAt: String,
)

data class ComplaintSummaryResponse(
    val complaintId: String,
    val userId: String,
    val studentName: String? = null,
    val category: String,
    val location: String,
    val title: String,
    val status: ComplaintStatus,
    val assignedStaff: String? = null,
    val createdAt: String,
)

data class ComplaintUpdateItemResponse(
    val updateId: String,
    val status: ComplaintStatus,
    val remarks: String,
    val updatedAt: String,
)

data class ComplaintDetailResponse(
    val complaintId: String,
    val userId: String,
    val studentName: String? = null,
    val category: String,
    val title: String,
    val description: String,
    val imageUrl: String? = null,
    val location: String,
    val status: ComplaintStatus,
    val assignedStaff: String? = null,
    val createdAt: String,
    val updates: List<ComplaintUpdateItemResponse>,
)

data class UpdateStatusRequest(
    @field:NotNull(message = "Status is required")
    val status: ComplaintStatus,
    val remarks: String = "",
)

data class UpdateStatusResponse(
    val complaintId: String,
    val status: ComplaintStatus,
    val updatedAt: String,
)

data class AssignStaffRequest(
    @field:NotBlank(message = "Staff name is required")
    val staffName: String,
    val staffPhone: String? = null,
)

data class UploadResponse(
    val imageUrl: String,
)

data class StaffMemberResponse(
    val name: String,
    val department: String,
    val phone: String,
)

data class ReportSummaryResponse(
    val total: Int,
    val pending: Int,
    val inProgress: Int,
    val resolved: Int,
    val byCategory: Map<String, Int>,
)
