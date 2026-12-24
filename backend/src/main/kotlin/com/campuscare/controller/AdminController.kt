package com.campuscare.controller

import com.campuscare.dto.AssignStaffRequest
import com.campuscare.dto.ComplaintSummaryResponse
import com.campuscare.dto.ReportSummaryResponse
import com.campuscare.dto.StaffMemberResponse
import com.campuscare.dto.UpdateStatusRequest
import com.campuscare.dto.UpdateStatusResponse
import com.campuscare.model.ComplaintStatus
import com.campuscare.security.AuthPrincipal
import com.campuscare.service.ComplaintService
import jakarta.validation.Valid
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api")
@PreAuthorize("hasRole('ADMIN')")
class AdminController(
    private val complaintService: ComplaintService,
) {
    @GetMapping("/complaints")
    fun getAllComplaints(
        @RequestParam(required = false) category: String?,
        @RequestParam(required = false) status: ComplaintStatus?,
        @RequestParam(required = false) q: String?,
    ): List<ComplaintSummaryResponse> =
        complaintService.getAllComplaints(category, status, q)

    @PatchMapping("/complaints/{id}/status")
    fun updateStatus(
        @PathVariable id: String,
        @AuthenticationPrincipal principal: AuthPrincipal,
        @Valid @RequestBody request: UpdateStatusRequest,
    ): UpdateStatusResponse =
        complaintService.updateStatus(id, principal.userId, request)

    @PostMapping("/complaints/{id}/assign")
    fun assignStaff(
        @PathVariable id: String,
        @Valid @RequestBody request: AssignStaffRequest,
    ): ComplaintSummaryResponse =
        complaintService.assignStaff(id, request)

    @GetMapping("/staff")
    fun getStaff(): List<StaffMemberResponse> =
        complaintService.getStaffList()

    @GetMapping("/reports/summary")
    fun getReportSummary(): ReportSummaryResponse =
        complaintService.getReportSummary()
}
