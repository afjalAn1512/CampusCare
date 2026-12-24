package com.campuscare.controller

import com.campuscare.dto.ComplaintDetailResponse
import com.campuscare.dto.ComplaintSummaryResponse
import com.campuscare.dto.CreateComplaintRequest
import com.campuscare.dto.CreateComplaintResponse
import com.campuscare.model.ComplaintStatus
import com.campuscare.security.AuthPrincipal
import com.campuscare.service.ComplaintService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/complaints")
class ComplaintController(
    private val complaintService: ComplaintService,
) {
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('STUDENT')")
    fun submitComplaint(
        @AuthenticationPrincipal principal: AuthPrincipal,
        @Valid @RequestBody request: CreateComplaintRequest,
    ): CreateComplaintResponse =
        complaintService.createComplaint(principal.userId, request)

    @GetMapping("/my")
    @PreAuthorize("hasRole('STUDENT')")
    fun getMyComplaints(
        @AuthenticationPrincipal principal: AuthPrincipal,
        @RequestParam(required = false) status: ComplaintStatus?,
    ): List<ComplaintSummaryResponse> =
        complaintService.getMyComplaints(principal.userId, status)

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    fun getComplaintDetail(
        @PathVariable id: String,
        @AuthenticationPrincipal principal: AuthPrincipal,
    ): ComplaintDetailResponse =
        complaintService.getComplaintDetail(id, principal)
}
