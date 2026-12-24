package com.campuscare.repository

import com.campuscare.model.ComplaintDocument
import com.campuscare.model.ComplaintStatus
import com.campuscare.model.ComplaintUpdateDocument
import com.campuscare.model.NotificationDocument
import com.campuscare.model.Role
import com.campuscare.model.UserDocument
import com.google.cloud.Timestamp
import com.google.cloud.firestore.DocumentSnapshot
import com.google.cloud.firestore.Firestore
import com.google.cloud.firestore.Query
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean
import org.springframework.stereotype.Repository
import java.time.Instant

interface UserRepository {
    fun save(user: UserDocument): UserDocument
    fun findById(userId: String): UserDocument?
    fun updateFcmToken(userId: String, fcmToken: String?)
}

interface ComplaintRepository {
    fun save(complaint: ComplaintDocument): ComplaintDocument
    fun findById(complaintId: String): ComplaintDocument?
    fun findByUserId(userId: String, status: ComplaintStatus?): List<ComplaintDocument>
    fun findAll(): List<ComplaintDocument>
    fun updateStatus(complaintId: String, status: ComplaintStatus)
    fun assignStaff(complaintId: String, staffName: String, staffPhone: String?)
}

interface ComplaintUpdateRepository {
    fun save(update: ComplaintUpdateDocument): ComplaintUpdateDocument
    fun findByComplaintId(complaintId: String): List<ComplaintUpdateDocument>
}

interface NotificationRepository {
    fun save(notification: NotificationDocument): NotificationDocument
}

@Repository
@ConditionalOnBean(Firestore::class)
class FirestoreUserRepository(
    private val firestore: Firestore,
) : UserRepository {

    private fun collection() = firestore.collection("users")

    override fun save(user: UserDocument): UserDocument {
        val data = mutableMapOf<String, Any?>(
            "userId" to user.userId,
            "name" to user.name,
            "email" to user.email,
            "phone" to user.phone,
            "role" to user.role.name,
            "fcmToken" to user.fcmToken,
            "createdAt" to Timestamp.ofTimeSecondsAndNanos(user.createdAt.epochSecond, user.createdAt.nano),
        )
        collection().document(user.userId).set(data).get()
        return user
    }

    override fun findById(userId: String): UserDocument? {
        val doc = collection().document(userId).get().get()
        if (!doc.exists()) return null
        return doc.toUserDocument()
    }

    override fun updateFcmToken(userId: String, fcmToken: String?) {
        collection().document(userId).update("fcmToken", fcmToken).get()
    }

    private fun DocumentSnapshot.toUserDocument(): UserDocument {
        val ts = getTimestamp("createdAt")
        return UserDocument(
            userId = getString("userId") ?: id,
            name = getString("name") ?: "",
            email = getString("email") ?: "",
            phone = getString("phone") ?: "",
            role = Role.valueOf(getString("role") ?: Role.STUDENT.name),
            fcmToken = getString("fcmToken"),
            createdAt = ts?.let { Instant.ofEpochSecond(it.seconds, it.nanos.toLong()) } ?: Instant.now(),
        )
    }
}

@Repository
@ConditionalOnBean(Firestore::class)
class FirestoreComplaintRepository(
    private val firestore: Firestore,
) : ComplaintRepository {

    private fun collection() = firestore.collection("complaints")

    override fun save(complaint: ComplaintDocument): ComplaintDocument {
        val docRef = if (complaint.complaintId.isBlank()) {
            collection().document()
        } else {
            collection().document(complaint.complaintId)
        }
        val saved = complaint.copy(complaintId = docRef.id)
        val data = mutableMapOf<String, Any?>(
            "complaintId" to saved.complaintId,
            "userId" to saved.userId,
            "category" to saved.category,
            "title" to saved.title,
            "description" to saved.description,
            "imageUrl" to saved.imageUrl,
            "location" to saved.location,
            "status" to saved.status.name,
            "assignedStaff" to saved.assignedStaff,
            "assignedStaffPhone" to saved.assignedStaffPhone,
            "createdAt" to Timestamp.ofTimeSecondsAndNanos(saved.createdAt.epochSecond, saved.createdAt.nano),
        )
        docRef.set(data).get()
        return saved
    }

    override fun findById(complaintId: String): ComplaintDocument? {
        val doc = collection().document(complaintId).get().get()
        if (!doc.exists()) return null
        return doc.toComplaintDocument()
    }

    override fun findByUserId(userId: String, status: ComplaintStatus?): List<ComplaintDocument> {
        val docs = collection()
            .whereEqualTo("userId", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .get()
            .documents
            .map { it.toComplaintDocument() }

        return if (status != null) docs.filter { it.status == status } else docs
    }

    override fun findAll(): List<ComplaintDocument> =
        collection()
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .get()
            .documents
            .map { it.toComplaintDocument() }

    override fun updateStatus(complaintId: String, status: ComplaintStatus) {
        collection().document(complaintId).update("status", status.name).get()
    }

    override fun assignStaff(complaintId: String, staffName: String, staffPhone: String?) {
        collection().document(complaintId).update(
            mapOf(
                "assignedStaff" to staffName,
                "assignedStaffPhone" to staffPhone,
            ),
        ).get()
    }

    private fun DocumentSnapshot.toComplaintDocument(): ComplaintDocument {
        val ts = getTimestamp("createdAt")
        return ComplaintDocument(
            complaintId = getString("complaintId") ?: id,
            userId = getString("userId") ?: "",
            category = getString("category") ?: "",
            title = getString("title") ?: "",
            description = getString("description") ?: "",
            imageUrl = getString("imageUrl"),
            location = getString("location") ?: "",
            status = ComplaintStatus.valueOf(getString("status") ?: ComplaintStatus.PENDING.name),
            assignedStaff = getString("assignedStaff"),
            assignedStaffPhone = getString("assignedStaffPhone"),
            createdAt = ts?.let { Instant.ofEpochSecond(it.seconds, it.nanos.toLong()) } ?: Instant.now(),
        )
    }
}

@Repository
@ConditionalOnBean(Firestore::class)
class FirestoreComplaintUpdateRepository(
    private val firestore: Firestore,
) : ComplaintUpdateRepository {

    private fun collection() = firestore.collection("complaintUpdates")

    override fun save(update: ComplaintUpdateDocument): ComplaintUpdateDocument {
        val docRef = if (update.updateId.isBlank()) {
            collection().document()
        } else {
            collection().document(update.updateId)
        }
        val saved = update.copy(updateId = docRef.id)
        val data = mapOf(
            "updateId" to saved.updateId,
            "complaintId" to saved.complaintId,
            "adminId" to saved.adminId,
            "status" to saved.status.name,
            "remarks" to saved.remarks,
            "updatedAt" to Timestamp.ofTimeSecondsAndNanos(saved.updatedAt.epochSecond, saved.updatedAt.nano),
        )
        docRef.set(data).get()
        return saved
    }

    override fun findByComplaintId(complaintId: String): List<ComplaintUpdateDocument> =
        collection()
            .whereEqualTo("complaintId", complaintId)
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .get()
            .get()
            .documents
            .map { doc ->
                val ts = doc.getTimestamp("updatedAt")
                ComplaintUpdateDocument(
                    updateId = doc.getString("updateId") ?: doc.id,
                    complaintId = doc.getString("complaintId") ?: complaintId,
                    adminId = doc.getString("adminId") ?: "",
                    status = ComplaintStatus.valueOf(doc.getString("status") ?: ComplaintStatus.PENDING.name),
                    remarks = doc.getString("remarks") ?: "",
                    updatedAt = ts?.let { Instant.ofEpochSecond(it.seconds, it.nanos.toLong()) } ?: Instant.now(),
                )
            }
}

@Repository
@ConditionalOnBean(Firestore::class)
class FirestoreNotificationRepository(
    private val firestore: Firestore,
) : NotificationRepository {

    private fun collection() = firestore.collection("notifications")

    override fun save(notification: NotificationDocument): NotificationDocument {
        val docRef = if (notification.notificationId.isBlank()) {
            collection().document()
        } else {
            collection().document(notification.notificationId)
        }
        val saved = notification.copy(notificationId = docRef.id)
        val data = mapOf(
            "notificationId" to saved.notificationId,
            "userId" to saved.userId,
            "complaintId" to saved.complaintId,
            "message" to saved.message,
            "isRead" to saved.isRead,
            "createdAt" to Timestamp.ofTimeSecondsAndNanos(saved.createdAt.epochSecond, saved.createdAt.nano),
        )
        docRef.set(data).get()
        return saved
    }
}
