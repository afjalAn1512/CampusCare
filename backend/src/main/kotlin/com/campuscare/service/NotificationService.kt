package com.campuscare.service

import com.campuscare.model.ComplaintStatus
import com.campuscare.model.NotificationDocument
import com.campuscare.repository.NotificationRepository
import com.campuscare.repository.UserRepository
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.Message
import com.google.firebase.messaging.Notification
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.ObjectProvider
import org.springframework.stereotype.Service
import java.time.Instant

@Service
class NotificationService(
    private val userRepository: UserRepository,
    private val notificationRepository: NotificationRepository,
    private val firebaseMessagingProvider: ObjectProvider<FirebaseMessaging>,
) {
    private val logger = LoggerFactory.getLogger(NotificationService::class.java)

    fun notifyStatusUpdate(userId: String, complaintId: String, newStatus: ComplaintStatus) {
        val body = when (newStatus) {
            ComplaintStatus.IN_PROGRESS -> "Your complaint #$complaintId is now In Progress"
            ComplaintStatus.RESOLVED -> "Your complaint #$complaintId has been resolved"
            ComplaintStatus.PENDING -> "Your complaint #$complaintId is Pending"
        }

        notificationRepository.save(
            NotificationDocument(
                userId = userId,
                complaintId = complaintId,
                message = body,
                isRead = false,
                createdAt = Instant.now(),
            ),
        )

        val user = userRepository.findById(userId) ?: return
        val deviceToken = user.fcmToken?.takeIf { it.isNotBlank() } ?: return
        val messaging = firebaseMessagingProvider.ifAvailable ?: return

        try {
            val fcmMessage = Message.builder()
                .setToken(deviceToken)
                .setNotification(
                    Notification.builder()
                        .setTitle("Complaint Update")
                        .setBody(body)
                        .build(),
                )
                .putData("complaintId", complaintId)
                .putData("status", newStatus.name)
                .build()

            messaging.send(fcmMessage)
        } catch (ex: Exception) {
            logger.warn("Failed to send FCM notification for complaint {}: {}", complaintId, ex.message)
        }
    }
}
