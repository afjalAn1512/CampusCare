package com.campuscare.service

import com.campuscare.dto.AssignStaffRequest
import com.campuscare.dto.ComplaintDetailResponse
import com.campuscare.dto.ComplaintSummaryResponse
import com.campuscare.dto.ComplaintUpdateItemResponse
import com.campuscare.dto.CreateComplaintRequest
import com.campuscare.dto.CreateComplaintResponse
import com.campuscare.dto.ReportSummaryResponse
import com.campuscare.dto.StaffMemberResponse
import com.campuscare.dto.UpdateStatusRequest
import com.campuscare.dto.UpdateStatusResponse
import com.campuscare.exception.BadRequestException
import com.campuscare.exception.ForbiddenException
import com.campuscare.exception.NotFoundException
import com.campuscare.model.ComplaintCategory
import com.campuscare.model.ComplaintDocument
import com.campuscare.model.ComplaintStatus
import com.campuscare.model.ComplaintUpdateDocument
import com.campuscare.model.Role
import com.campuscare.repository.ComplaintRepository
import com.campuscare.repository.ComplaintUpdateRepository
import com.campuscare.repository.UserRepository
import com.campuscare.security.AuthPrincipal
import org.springframework.stereotype.Service
import java.time.Instant

@Service
class ComplaintService(
    private val complaintRepository: ComplaintRepository,
    private val complaintUpdateRepository: ComplaintUpdateRepository,
    private val userRepository: UserRepository,
    private val notificationService: NotificationService,
) {
    fun createComplaint(userId: String, request: CreateComplaintRequest): CreateComplaintResponse {
        val category = ComplaintCategory.fromValue(request.category)
            ?: throw BadRequestException(
                "Invalid category '${request.category}'. Allowed: ${ComplaintCategory.entries.joinToString { it.displayName }}",
            )

        val saved = complaintRepository.save(
            ComplaintDocument(
                userId = userId,
                category = category.displayName,
                title = request.title.trim(),
                description = request.description.trim(),
                location = request.location.trim(),
                imageUrl = request.imageUrl?.takeIf { it.isNotBlank() },
                status = ComplaintStatus.PENDING,
                createdAt = Instant.now(),
            ),
        )

        return CreateComplaintResponse(
            complaintId = saved.complaintId,
            status = saved.status,
            createdAt = saved.createdAt.toString(),
        )
    }

    fun getMyComplaints(userId: String, status: ComplaintStatus?): List<ComplaintSummaryResponse> {
        val studentName = userRepository.findById(userId)?.name
        return complaintRepository.findByUserId(userId, status).map { it.toSummary(studentName) }
    }

    fun getComplaintDetail(complaintId: String, principal: AuthPrincipal): ComplaintDetailResponse {
        val complaint = complaintRepository.findById(complaintId)
            ?: throw NotFoundException("Complaint '$complaintId' not found")

        if (principal.role != Role.ADMIN && complaint.userId != principal.userId) {
            throw ForbiddenException("You do not have permission to view this complaint")
        }

        val studentName = userRepository.findById(complaint.userId)?.name
        val updates = complaintUpdateRepository.findByComplaintId(complaintId).map {
            ComplaintUpdateItemResponse(
                updateId = it.updateId,
                status = it.status,
                remarks = it.remarks,
                updatedAt = it.updatedAt.toString(),
            )
        }

        return ComplaintDetailResponse(
            complaintId = complaint.complaintId,
            userId = complaint.userId,
            studentName = studentName,
            category = complaint.category,
            title = complaint.title,
            description = complaint.description,
            imageUrl = complaint.imageUrl,
            location = complaint.location,
            status = complaint.status,
            assignedStaff = complaint.assignedStaff,
            createdAt = complaint.createdAt.toString(),
            updates = updates,
        )
    }

    fun getAllComplaints(
        category: String?,
        status: ComplaintStatus?,
        query: String?,
    ): List<ComplaintSummaryResponse> {
        val all = complaintRepository.findAll()
        val userNameCache = mutableMapOf<String, String?>()

        return all.asSequence()
            .filter { category.isNullOrBlank() || it.category.equals(category.trim(), ignoreCase = true) }
            .filter { status == null || it.status == status }
            .map { complaint ->
                val studentName = userNameCache.getOrPut(complaint.userId) {
                    userRepository.findById(complaint.userId)?.name
                }
                complaint.toSummary(studentName)
            }
            .filter { summary ->
                if (query.isNullOrBlank()) {
                    true
                } else {
                    val needle = query.trim().lowercase()
                    summary.title.lowercase().contains(needle) ||
                        summary.location.lowercase().contains(needle) ||
                        summary.category.lowercase().contains(needle) ||
                        (summary.studentName?.lowercase()?.contains(needle) == true)
                }
            }
            .toList()
    }

    fun updateStatus(
        complaintId: String,
        adminId: String,
        request: UpdateStatusRequest,
    ): UpdateStatusResponse {
        val complaint = complaintRepository.findById(complaintId)
            ?: throw NotFoundException("Complaint '$complaintId' not found")

        val now = Instant.now()
        complaintRepository.updateStatus(complaintId, request.status)
        complaintUpdateRepository.save(
            ComplaintUpdateDocument(
                complaintId = complaintId,
                adminId = adminId,
                status = request.status,
                remarks = request.remarks.trim(),
                updatedAt = now,
            ),
        )
        notificationService.notifyStatusUpdate(complaint.userId, complaintId, request.status)

        return UpdateStatusResponse(
            complaintId = complaintId,
            status = request.status,
            updatedAt = now.toString(),
        )
    }

    fun assignStaff(complaintId: String, request: AssignStaffRequest): ComplaintSummaryResponse {
        val complaint = complaintRepository.findById(complaintId)
            ?: throw NotFoundException("Complaint '$complaintId' not found")

        complaintRepository.assignStaff(
            complaintId = complaintId,
            staffName = request.staffName.trim(),
            staffPhone = request.staffPhone?.trim(),
        )
        val studentName = userRepository.findById(complaint.userId)?.name
        return complaint.copy(
            assignedStaff = request.staffName.trim(),
            assignedStaffPhone = request.staffPhone?.trim(),
        ).toSummary(studentName)
    }

    fun getReportSummary(): ReportSummaryResponse {
        val all = complaintRepository.findAll()
        val byCategory = ComplaintCategory.entries.associate { cat ->
            cat.displayName to all.count { it.category.equals(cat.displayName, ignoreCase = true) }
        }
        return ReportSummaryResponse(
            total = all.size,
            pending = all.count { it.status == ComplaintStatus.PENDING },
            inProgress = all.count { it.status == ComplaintStatus.IN_PROGRESS },
            resolved = all.count { it.status == ComplaintStatus.RESOLVED },
            byCategory = byCategory,
        )
    }

    fun getStaffList(): List<StaffMemberResponse> =
        listOf(
            StaffMemberResponse("Karim Uddin", "Electrical", "01811000001"),
            StaffMemberResponse("Tariqul Islam", "Internet", "01811000002"),
            StaffMemberResponse("Rafiqul Hasan", "Classroom", "01811000003"),
            StaffMemberResponse("Sumon Mia", "Washroom", "01811000004"),
            StaffMemberResponse("Nasir Ahmed", "Laboratory", "01811000005"),
        )

    private fun ComplaintDocument.toSummary(studentName: String?): ComplaintSummaryResponse =
        ComplaintSummaryResponse(
            complaintId = complaintId,
            userId = userId,
            studentName = studentName,
            category = category,
            location = location,
            title = title,
            status = status,
            assignedStaff = assignedStaff,
            createdAt = createdAt.toString(),
        )
}
