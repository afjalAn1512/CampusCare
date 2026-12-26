package com.campuscare.repository

import com.campuscare.exception.BadRequestException
import com.campuscare.model.ComplaintDocument
import com.campuscare.model.ComplaintStatus
import com.campuscare.model.ComplaintUpdateDocument
import com.campuscare.model.NotificationDocument
import com.campuscare.model.Role
import com.campuscare.model.UserDocument
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Component
import org.springframework.stereotype.Repository
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

@Component
@Profile("dev")
class DevCredentialStore {
    private data class Credential(val userId: String, val password: String)

    private val credentials = ConcurrentHashMap<String, Credential>().apply {
        put("admin@campus.edu", Credential("dev-admin-1", "admin1234"))
        put("student@campus.edu", Credential("dev-student-1", "student1234"))
    }

    fun verify(email: String, password: String): String? {
        val entry = credentials[email.trim().lowercase()] ?: return null
        return if (entry.password == password) entry.userId else null
    }

    fun register(email: String, userId: String, password: String) {
        val normalized = email.trim().lowercase()
        val existing = credentials.putIfAbsent(normalized, Credential(userId, password))
        if (existing != null) {
            throw BadRequestException("An account with this email already exists")
        }
    }
}

@Repository
@Profile("dev")
class InMemoryUserRepository : UserRepository {
    private val users = ConcurrentHashMap<String, UserDocument>().apply {
        val now = Instant.now()
        put(
            "dev-admin-1",
            UserDocument(
                userId = "dev-admin-1",
                name = "CampusCare Admin",
                email = "admin@campus.edu",
                phone = "01700000000",
                role = Role.ADMIN,
                createdAt = now.minus(30, ChronoUnit.DAYS),
            ),
        )
        put(
            "dev-student-1",
            UserDocument(
                userId = "dev-student-1",
                name = "Demo Student",
                email = "student@campus.edu",
                phone = "01711111111",
                role = Role.STUDENT,
                createdAt = now.minus(15, ChronoUnit.DAYS),
            ),
        )
    }

    override fun save(user: UserDocument): UserDocument {
        users[user.userId] = user
        return user
    }

    override fun findById(userId: String): UserDocument? = users[userId]

    override fun updateFcmToken(userId: String, fcmToken: String?) {
        users.computeIfPresent(userId) { _, existing -> existing.copy(fcmToken = fcmToken) }
    }
}

@Repository
@Profile("dev")
class InMemoryComplaintRepository : ComplaintRepository {
    private val complaints = ConcurrentHashMap<String, ComplaintDocument>().apply {
        val now = Instant.now()
        val samples = listOf(
            ComplaintDocument(
                complaintId = "c-1001",
                userId = "dev-student-1",
                category = "Electrical",
                title = "Ceiling fan not working",
                description = "Two ceiling fans in Room 301 are completely off.",
                location = "Room 301",
                status = ComplaintStatus.PENDING,
                createdAt = now.minus(2, ChronoUnit.HOURS),
            ),
            ComplaintDocument(
                complaintId = "c-1002",
                userId = "dev-student-1",
                category = "Internet",
                title = "Wi-Fi disconnects frequently",
                description = "Campus Wi-Fi drops every few minutes on the 2nd floor.",
                location = "CSE Building 2F",
                status = ComplaintStatus.IN_PROGRESS,
                assignedStaff = "Karim Ahmed",
                assignedStaffPhone = "01812345678",
                createdAt = now.minus(1, ChronoUnit.DAYS),
            ),
            ComplaintDocument(
                complaintId = "c-1003",
                userId = "dev-student-1",
                category = "Classroom",
                title = "Projector HDMI port damaged",
                description = "HDMI cable cannot connect to the ceiling projector.",
                location = "Room 204",
                status = ComplaintStatus.IN_PROGRESS,
                assignedStaff = "Rahim Mia",
                assignedStaffPhone = "01912345678",
                createdAt = now.minus(2, ChronoUnit.DAYS),
            ),
            ComplaintDocument(
                complaintId = "c-1004",
                userId = "dev-student-1",
                category = "Laboratory",
                title = "PC #12 monitor flickering",
                description = "Display flickers intermittently during lab sessions.",
                location = "Computer Lab 2",
                status = ComplaintStatus.RESOLVED,
                assignedStaff = "Karim Ahmed",
                assignedStaffPhone = "01812345678",
                createdAt = now.minus(4, ChronoUnit.DAYS),
            ),
        )
        samples.forEach { put(it.complaintId, it) }
    }

    override fun save(complaint: ComplaintDocument): ComplaintDocument {
        val id = complaint.complaintId.ifBlank { "c-${UUID.randomUUID().toString().take(8)}" }
        val saved = complaint.copy(complaintId = id)
        complaints[id] = saved
        return saved
    }

    override fun findById(complaintId: String): ComplaintDocument? = complaints[complaintId]

    override fun findByUserId(userId: String, status: ComplaintStatus?): List<ComplaintDocument> =
        complaints.values
            .filter { it.userId == userId && (status == null || it.status == status) }
            .sortedByDescending { it.createdAt }

    override fun findAll(): List<ComplaintDocument> =
        complaints.values.sortedByDescending { it.createdAt }

    override fun updateStatus(complaintId: String, status: ComplaintStatus) {
        complaints.computeIfPresent(complaintId) { _, existing -> existing.copy(status = status) }
    }

    override fun assignStaff(complaintId: String, staffName: String, staffPhone: String?) {
        complaints.computeIfPresent(complaintId) { _, existing ->
            existing.copy(assignedStaff = staffName, assignedStaffPhone = staffPhone)
        }
    }
}

@Repository
@Profile("dev")
class InMemoryComplaintUpdateRepository : ComplaintUpdateRepository {
    private val updates = ConcurrentHashMap<String, ComplaintUpdateDocument>().apply {
        val now = Instant.now()
        put(
            "u-1001",
            ComplaintUpdateDocument(
                updateId = "u-1001",
                complaintId = "c-1002",
                adminId = "dev-admin-1",
                status = ComplaintStatus.IN_PROGRESS,
                remarks = "Assigned network technician to inspect AP.",
                updatedAt = now.minus(12, ChronoUnit.HOURS),
            ),
        )
        put(
            "u-1002",
            ComplaintUpdateDocument(
                updateId = "u-1002",
                complaintId = "c-1004",
                adminId = "dev-admin-1",
                status = ComplaintStatus.RESOLVED,
                remarks = "Replaced faulty VGA/DisplayPort cable.",
                updatedAt = now.minus(2, ChronoUnit.DAYS),
            ),
        )
    }

    override fun save(update: ComplaintUpdateDocument): ComplaintUpdateDocument {
        val id = update.updateId.ifBlank { "u-${UUID.randomUUID().toString().take(8)}" }
        val saved = update.copy(updateId = id)
        updates[id] = saved
        return saved
    }

    override fun findByComplaintId(complaintId: String): List<ComplaintUpdateDocument> =
        updates.values
            .filter { it.complaintId == complaintId }
            .sortedByDescending { it.updatedAt }
}

@Repository
@Profile("dev")
class InMemoryNotificationRepository : NotificationRepository {
    private val notifications = ConcurrentHashMap<String, NotificationDocument>()

    override fun save(notification: NotificationDocument): NotificationDocument {
        val id = notification.notificationId.ifBlank { "n-${UUID.randomUUID().toString().take(8)}" }
        val saved = notification.copy(notificationId = id)
        notifications[id] = saved
        return saved
    }
}
