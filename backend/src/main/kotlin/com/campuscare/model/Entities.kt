package com.campuscare.model

import java.time.Instant

data class UserDocument(
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val role: Role = Role.STUDENT,
    val fcmToken: String? = null,
    val createdAt: Instant = Instant.now(),
)

data class ComplaintDocument(
    val complaintId: String = "",
    val userId: String = "",
    val category: String = "",
    val title: String = "",
    val description: String = "",
    val imageUrl: String? = null,
    val location: String = "",
    val status: ComplaintStatus = ComplaintStatus.PENDING,
    val assignedStaff: String? = null,
    val assignedStaffPhone: String? = null,
    val createdAt: Instant = Instant.now(),
)

data class ComplaintUpdateDocument(
    val updateId: String = "",
    val complaintId: String = "",
    val adminId: String = "",
    val status: ComplaintStatus = ComplaintStatus.PENDING,
    val remarks: String = "",
    val updatedAt: Instant = Instant.now(),
)

data class NotificationDocument(
    val notificationId: String = "",
    val userId: String = "",
    val complaintId: String = "",
    val message: String = "",
    val isRead: Boolean = false,
    val createdAt: Instant = Instant.now(),
)
