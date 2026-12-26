package app.adust.campus_care.data.firebase

import app.adust.campus_care.domain.model.ApprovalStatus
import app.adust.campus_care.domain.model.CategoryItem
import app.adust.campus_care.domain.model.Complaint
import app.adust.campus_care.domain.model.ComplaintCategory
import app.adust.campus_care.domain.model.ComplaintDetail
import app.adust.campus_care.domain.model.ComplaintStatus
import app.adust.campus_care.domain.model.ComplaintUpdate
import app.adust.campus_care.domain.model.DepartmentItem
import app.adust.campus_care.domain.model.MaintenanceConfig
import app.adust.campus_care.domain.model.NotificationItem
import app.adust.campus_care.domain.model.ReportSummary
import app.adust.campus_care.domain.model.Role
import app.adust.campus_care.domain.model.RoomItem
import app.adust.campus_care.domain.model.StaffMember
import app.adust.campus_care.domain.model.UserAccount
import app.adust.campus_care.domain.model.UserSession
import com.google.firebase.FirebaseApp
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageMetadata
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

actual fun createFirebaseDataSource(): FirebaseDataSource = AndroidFirebaseDataSource()

private const val BOOTSTRAP_ADMIN_UID = "QXGYPZiA2TSQMlC48TqeFInrNsH2"

private class AndroidFirebaseDataSource : FirebaseDataSource {

    private val auth: FirebaseAuth get() = FirebaseAuth.getInstance()
    private val db: FirebaseFirestore get() = FirebaseFirestore.getInstance()
    private val storage: FirebaseStorage get() = FirebaseStorage.getInstance()

    override suspend fun register(
        name: String,
        email: String,
        phone: String,
        password: String,
        role: Role,
        studentId: String?,
        department: String?,
    ) {
        val trimmedEmail = email.trim()
        val trimmedName = name.trim()
        val assignedRole = if (role == Role.STAFF) Role.STAFF else Role.STUDENT
        val result = auth.createUserWithEmailAndPassword(trimmedEmail, password).await()
        val fbUser = result.user ?: error("Registration failed: missing user")

        runCatching {
            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(trimmedName)
                .build()
            fbUser.updateProfile(profileUpdates).await()
        }

        val deptList = department
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?.ifEmpty { listOf("General") }
            ?: listOf("General")

        val userData = hashMapOf<String, Any?>(
            "userId" to fbUser.uid,
            "name" to trimmedName,
            "email" to trimmedEmail,
            "phone" to phone.trim(),
            "studentId" to if (assignedRole == Role.STUDENT) studentId?.trim()?.ifBlank { null } else null,
            "department" to deptList.joinToString(", "),
            "departments" to deptList,
            "role" to assignedRole.name,
            "approvalStatus" to ApprovalStatus.PENDING.name,
            "fcmToken" to null,
            "createdAt" to Timestamp.now(),
        )
        db.collection("users").document(fbUser.uid).set(userData).await()
        auth.signOut()
    }

    override suspend fun login(email: String, password: String): UserSession {
        val trimmedEmail = email.trim()
        val result = auth.signInWithEmailAndPassword(trimmedEmail, password).await()
        val fbUser = result.user ?: error("Login failed: missing user")

        val userRef = db.collection("users").document(fbUser.uid)
        val profileSnap = userRef.get().await()

        if (!profileSnap.exists()) {
            if (fbUser.uid == BOOTSTRAP_ADMIN_UID) {
                val adminData = mapOf(
                    "userId" to fbUser.uid,
                    "name" to "CampusCare Admin",
                    "email" to (fbUser.email ?: trimmedEmail),
                    "phone" to "",
                    "role" to Role.ADMIN.name,
                    "approvalStatus" to ApprovalStatus.APPROVED.name,
                    "createdAt" to Timestamp.now(),
                )
                userRef.set(adminData).await()
                val idToken = fbUser.getIdToken(false).await().token.orEmpty()
                return UserSession(
                    token = idToken,
                    userId = fbUser.uid,
                    name = "CampusCare Admin",
                    email = fbUser.email ?: trimmedEmail,
                    role = Role.ADMIN,
                )
            }
            auth.signOut()
            error("User profile not found in Firestore")
        }

        val role = if (fbUser.uid == BOOTSTRAP_ADMIN_UID) Role.ADMIN else parseRole(profileSnap.getString("role"))
        val approvalStatus = if (fbUser.uid == BOOTSTRAP_ADMIN_UID) {
            ApprovalStatus.APPROVED
        } else {
            parseApprovalStatus(profileSnap.getString("approvalStatus"), role)
        }

        if (role != Role.ADMIN) {
            when (approvalStatus) {
                ApprovalStatus.PENDING -> {
                    auth.signOut()
                    error("Your account is pending admin approval. Please wait for approval.")
                }
                ApprovalStatus.REJECTED -> {
                    auth.signOut()
                    error("Your account request was rejected by admin.")
                }
                ApprovalStatus.APPROVED -> Unit
            }
        }

        val name = profileSnap.getString("name")?.takeIf { it.isNotBlank() }
            ?: fbUser.displayName?.takeIf { it.isNotBlank() }
            ?: trimmedEmail.substringBefore("@")
        val resolvedEmail = profileSnap.getString("email")?.takeIf { it.isNotBlank() }
            ?: fbUser.email
            ?: trimmedEmail
        val idToken = fbUser.getIdToken(false).await().token.orEmpty()

        return UserSession(
            token = idToken,
            userId = fbUser.uid,
            name = name,
            email = resolvedEmail,
            role = role,
        )
    }

    override suspend fun getAllUsers(): List<UserAccount> {
        val snapshot = db.collection("users").get().await()
        return snapshot.documents.map { doc ->
            val role = parseRole(doc.getString("role"))
            UserAccount(
                userId = doc.getString("userId") ?: doc.id,
                name = doc.getString("name").orEmpty(),
                email = doc.getString("email").orEmpty(),
                phone = doc.getString("phone").orEmpty(),
                studentId = doc.getString("studentId"),
                department = doc.getString("department"),
                role = role,
                approvalStatus = parseApprovalStatus(doc.getString("approvalStatus"), role),
                createdAt = formatTimestamp(doc.get("createdAt")),
            )
        }.sortedByDescending { it.createdAt }
    }

    override suspend fun updateUserApproval(userId: String, status: ApprovalStatus) {
        val userRef = db.collection("users").document(userId)
        userRef.update("approvalStatus", status.name).await()
        if (status == ApprovalStatus.APPROVED) {
            val snap = userRef.get().await()
            if (snap.getString("role") == Role.STAFF.name) {
                db.collection("staff").document(userId).set(
                    mapOf(
                        "userId" to userId,
                        "name" to snap.getString("name").orEmpty(),
                        "email" to snap.getString("email").orEmpty(),
                        "department" to (snap.getString("department") ?: "General"),
                        "phone" to snap.getString("phone").orEmpty(),
                    ),
                ).await()
            }
        }
    }

    override suspend fun createStaffByAdmin(
        name: String,
        email: String,
        phone: String,
        department: String,
        password: String,
    ) {
        val defaultApp = FirebaseApp.getInstance()
        val secondaryApp = FirebaseApp.getApps(defaultApp.applicationContext)
            .firstOrNull { it.name == "secondary-admin-helper" }
            ?: FirebaseApp.initializeApp(
                defaultApp.applicationContext,
                defaultApp.options,
                "secondary-admin-helper",
            )
        val secondaryAuth = FirebaseAuth.getInstance(secondaryApp)
        try {
            val result = secondaryAuth.createUserWithEmailAndPassword(email.trim(), password).await()
            val fbUser = result.user ?: error("Failed to create staff user")
            runCatching {
                val updates = UserProfileChangeRequest.Builder()
                    .setDisplayName(name.trim())
                    .build()
                fbUser.updateProfile(updates).await()
            }
            val uid = fbUser.uid
            val deptList = department
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .ifEmpty { listOf("General") }
            val deptJoined = deptList.joinToString(", ")
            db.collection("users").document(uid).set(
                hashMapOf<String, Any?>(
                    "userId" to uid,
                    "name" to name.trim(),
                    "email" to email.trim(),
                    "phone" to phone.trim(),
                    "studentId" to null,
                    "department" to deptJoined,
                    "departments" to deptList,
                    "role" to Role.STAFF.name,
                    "approvalStatus" to ApprovalStatus.APPROVED.name,
                    "createdByAdmin" to true,
                    "fcmToken" to null,
                    "createdAt" to Timestamp.now(),
                ),
            ).await()
            db.collection("staff").document(uid).set(
                mapOf(
                    "userId" to uid,
                    "name" to name.trim(),
                    "email" to email.trim(),
                    "department" to deptJoined,
                    "departments" to deptList,
                    "phone" to phone.trim(),
                ),
            ).await()
        } finally {
            runCatching { secondaryAuth.signOut() }
        }
    }

    override suspend fun updateDeviceToken(fcmToken: String?) {
        val uid = auth.currentUser?.uid ?: return
        db.collection("users").document(uid).update("fcmToken", fcmToken).await()
    }

    override suspend fun logout() {
        runCatching { updateDeviceToken(null) }
        auth.signOut()
    }

    override suspend fun uploadImage(bytes: ByteArray, fileName: String, mimeType: String): String {
        require(bytes.isNotEmpty()) { "Selected image is empty" }
        require(bytes.size <= 5 * 1024 * 1024) { "Image size must not exceed 5 MB" }

        val ext = when (mimeType) {
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> "jpg"
        }
        val path = "complaints/${UUID.randomUUID()}.$ext"
        val ref = storage.reference.child(path)
        val metadata = StorageMetadata.Builder()
            .setContentType(mimeType.ifBlank { "image/jpeg" })
            .build()

        ref.putBytes(bytes, metadata).await()
        return ref.downloadUrl.await().toString()
    }

    override suspend fun submitComplaint(
        category: String,
        title: String,
        description: String,
        location: String,
        imageUrl: String?,
    ): String {
        val uid = auth.currentUser?.uid ?: error("You must be logged in to submit a complaint")
        val normalizedCategory = ComplaintCategory.fromValue(category)?.displayName ?: category.trim()

        val docRef = db.collection("complaints").document()
        val data = hashMapOf<String, Any?>(
            "complaintId" to docRef.id,
            "userId" to uid,
            "category" to normalizedCategory,
            "title" to title.trim(),
            "description" to description.trim(),
            "location" to location.trim(),
            "imageUrl" to imageUrl?.takeIf { it.isNotBlank() },
            "status" to ComplaintStatus.PENDING.name,
            "assignedStaff" to null,
            "assignedStaffPhone" to null,
            "createdAt" to Timestamp.now(),
        )
        docRef.set(data).await()
        return docRef.id
    }

    override suspend fun getMyComplaints(status: ComplaintStatus?): List<Complaint> {
        val uid = auth.currentUser?.uid ?: error("Not authenticated")
        val studentName = resolveUserName(uid, mutableMapOf())
        val snapshot = db.collection("complaints")
            .whereEqualTo("userId", uid)
            .get()
            .await()

        return snapshot.documents
            .map { it.toComplaint(studentName) }
            .filter { status == null || it.status == status }
            .sortedByDescending { it.createdAt }
    }

    override suspend fun getAssignedComplaints(staffName: String): List<Complaint> {
        val target = staffName.trim().lowercase()
        if (target.isEmpty()) return emptyList()
        return getAllComplaints().filter {
            (it.assignedStaff ?: "").trim().lowercase() == target
        }
    }

    override suspend fun getComplaintDetail(id: String): ComplaintDetail {
        val snap = db.collection("complaints").document(id).get().await()
        if (!snap.exists()) error("Complaint '$id' not found")

        val ownerId = snap.getString("userId").orEmpty()
        val studentName = resolveUserName(ownerId, mutableMapOf())

        val updatesSnap = db.collection("complaintUpdates")
            .whereEqualTo("complaintId", id)
            .get()
            .await()

        val updates = updatesSnap.documents.map { doc ->
            ComplaintUpdate(
                updateId = doc.getString("updateId") ?: doc.id,
                status = parseStatus(doc.getString("status")),
                remarks = doc.getString("remarks").orEmpty(),
                updatedAt = formatTimestamp(doc.get("updatedAt")),
            )
        }.sortedByDescending { it.updatedAt }

        return ComplaintDetail(
            complaintId = snap.getString("complaintId") ?: snap.id,
            userId = ownerId,
            studentName = studentName,
            category = snap.getString("category") ?: "Other",
            title = snap.getString("title").orEmpty(),
            description = snap.getString("description").orEmpty(),
            imageUrl = snap.getString("imageUrl"),
            location = snap.getString("location").orEmpty(),
            status = parseStatus(snap.getString("status")),
            assignedStaff = snap.getString("assignedStaff"),
            createdAt = formatTimestamp(snap.get("createdAt")),
            updates = updates,
        )
    }

    override suspend fun getAllComplaints(
        category: String?,
        status: ComplaintStatus?,
        query: String?,
    ): List<Complaint> {
        val snapshot = db.collection("complaints").get().await()

        val nameCache = mutableMapOf<String, String?>()
        val all = snapshot.documents.map { doc ->
            val userId = doc.getString("userId").orEmpty()
            val studentName = resolveUserName(userId, nameCache)
            doc.toComplaint(studentName)
        }.sortedByDescending { it.createdAt }

        val categoryNeedle = category?.trim()?.lowercase()?.takeIf { it.isNotEmpty() }
        val textNeedle = query?.trim()?.lowercase()?.takeIf { it.isNotEmpty() }

        return all.filter { item ->
            (categoryNeedle == null || item.category.lowercase() == categoryNeedle) &&
                (status == null || item.status == status) &&
                (textNeedle == null ||
                    item.title.lowercase().contains(textNeedle) ||
                    item.location.lowercase().contains(textNeedle) ||
                    item.category.lowercase().contains(textNeedle) ||
                    (item.studentName?.lowercase()?.contains(textNeedle) == true))
        }
    }

    override suspend fun updateStatus(id: String, status: ComplaintStatus, remarks: String) {
        val adminId = auth.currentUser?.uid ?: error("Not authenticated")
        val complaintRef = db.collection("complaints").document(id)
        val complaintSnap = complaintRef.get().await()
        if (!complaintSnap.exists()) error("Complaint '$id' not found")

        val ownerId = complaintSnap.getString("userId").orEmpty()
        val complaintTitle = complaintSnap.getString("title")?.trim()?.ifEmpty { null } ?: "Your complaint"
        val complaintLocation = complaintSnap.getString("location")?.trim()?.ifEmpty { null }
        val now = Timestamp.now()

        val batch = db.batch()
        batch.update(complaintRef, "status", status.name)

        val updateRef = db.collection("complaintUpdates").document()
        batch.set(
            updateRef,
            mapOf(
                "updateId" to updateRef.id,
                "complaintId" to id,
                "adminId" to adminId,
                "status" to status.name,
                "remarks" to remarks.trim(),
                "updatedAt" to now,
            ),
        )

        if (ownerId.isNotBlank()) {
            val notifRef = db.collection("notifications").document()
            batch.set(
                notifRef,
                hashMapOf<String, Any?>(
                    "notificationId" to notifRef.id,
                    "userId" to ownerId,
                    "complaintId" to id,
                    "title" to complaintTitle,
                    "status" to status.name,
                    "location" to complaintLocation,
                    "message" to "\"$complaintTitle\" — Status: ${status.label}",
                    "isRead" to false,
                    "createdAt" to now,
                ),
            )
        }

        batch.commit().await()
    }

    override suspend fun assignStaff(id: String, staffName: String, staffPhone: String?) {
        val complaintRef = db.collection("complaints").document(id)
        val complaintSnap = runCatching { complaintRef.get().await() }.getOrNull()
        val complaintTitle = complaintSnap?.getString("title")?.trim()?.ifEmpty { null } ?: "New Complaint"
        val complaintLocation = complaintSnap?.getString("location")?.trim()?.ifEmpty { null }

        complaintRef.update(
            mapOf(
                "assignedStaff" to staffName.trim(),
                "assignedStaffPhone" to staffPhone?.trim(),
            ),
        ).await()

        runCatching {
            val staffSnap = db.collection("staff").get().await()
            val match = staffSnap.documents.firstOrNull {
                it.getString("name")?.trim()?.equals(staffName.trim(), ignoreCase = true) == true
            }
            val staffUid = match?.getString("userId") ?: match?.id
            if (!staffUid.isNullOrBlank()) {
                val msg = if (!complaintLocation.isNullOrBlank()) {
                    "Assigned to you: \"$complaintTitle\" • Location: $complaintLocation"
                } else {
                    "Assigned to you: \"$complaintTitle\""
                }
                val notifRef = db.collection("notifications").document()
                notifRef.set(
                    hashMapOf<String, Any?>(
                        "notificationId" to notifRef.id,
                        "userId" to staffUid,
                        "complaintId" to id,
                        "title" to complaintTitle,
                        "location" to complaintLocation,
                        "message" to msg,
                        "isRead" to false,
                        "createdAt" to Timestamp.now(),
                    ),
                ).await()
            }
        }
    }

    override suspend fun getStaff(): List<StaffMember> {
        return runCatching {
            val byName = linkedMapOf<String, StaffMember>()
            val snapshot = db.collection("staff").get().await()
            snapshot.documents.forEach { doc ->
                val name = doc.getString("name").orEmpty()
                if (name.isNotBlank()) {
                    byName[name.lowercase()] = StaffMember(
                        name = name,
                        department = doc.getString("department") ?: "General",
                        phone = doc.getString("phone").orEmpty(),
                    )
                }
            }
            runCatching {
                val usersSnap = db.collection("users").get().await()
                usersSnap.documents.forEach { doc ->
                    if (doc.getString("role") == Role.STAFF.name &&
                        doc.getString("approvalStatus") == ApprovalStatus.APPROVED.name
                    ) {
                        val name = doc.getString("name").orEmpty()
                        if (name.isNotBlank() && !byName.containsKey(name.lowercase())) {
                            byName[name.lowercase()] = StaffMember(
                                name = name,
                                department = doc.getString("department") ?: "General",
                                phone = doc.getString("phone").orEmpty(),
                            )
                        }
                    }
                }
            }
            byName.values.toList()
        }.getOrElse { emptyList() }
    }

    override suspend fun getReportSummary(): ReportSummary {
        val snapshot = db.collection("complaints").get().await()
        val byCategory = linkedMapOf<String, Int>()
        runCatching {
            db.collection("categories").get().await().documents.forEach { cDoc ->
                val cName = cDoc.getString("name")?.trim().orEmpty()
                if (cName.isNotEmpty()) byCategory[cName] = 0
            }
        }

        var pending = 0
        var inProgress = 0
        var resolved = 0

        snapshot.documents.forEach { doc ->
            when (parseStatus(doc.getString("status"))) {
                ComplaintStatus.PENDING -> pending++
                ComplaintStatus.IN_PROGRESS -> inProgress++
                ComplaintStatus.RESOLVED -> resolved++
            }
            val cat = doc.getString("category")?.trim().orEmpty().ifEmpty { "Other" }
            byCategory[cat] = (byCategory[cat] ?: 0) + 1
        }

        return ReportSummary(
            total = snapshot.size(),
            pending = pending,
            inProgress = inProgress,
            resolved = resolved,
            byCategory = byCategory,
        )
    }

    override suspend fun getCategories(): List<CategoryItem> {
        val snapshot = db.collection("categories").get().await()
        return snapshot.documents.mapNotNull { doc ->
            val name = doc.getString("name")?.trim().orEmpty()
            if (name.isEmpty()) return@mapNotNull null
            CategoryItem(
                categoryId = doc.getString("categoryId") ?: doc.id,
                name = name,
                locationType = doc.getString("locationType") ?: "TEXT",
            )
        }.sortedBy { it.name.lowercase() }
    }

    override suspend fun createCategory(name: String, locationType: String) {
        val ref = db.collection("categories").document()
        ref.set(
            mapOf(
                "categoryId" to ref.id,
                "name" to name.trim(),
                "locationType" to locationType,
                "createdAt" to Timestamp.now(),
            ),
        ).await()
    }

    override suspend fun updateCategory(categoryId: String, name: String, locationType: String) {
        db.collection("categories").document(categoryId).update(
            mapOf(
                "name" to name.trim(),
                "locationType" to locationType,
            ),
        ).await()
    }

    override suspend fun deleteCategory(categoryId: String) {
        db.collection("categories").document(categoryId).delete().await()
    }

    override suspend fun getRooms(): List<RoomItem> {
        val snapshot = db.collection("rooms").get().await()
        return snapshot.documents.mapNotNull { doc ->
            val name = doc.getString("name")?.trim().orEmpty()
            if (name.isEmpty()) return@mapNotNull null
            RoomItem(
                roomId = doc.getString("roomId") ?: doc.id,
                type = doc.getString("type") ?: "CLASSROOM",
                name = name,
                building = doc.getString("building")?.takeIf { it.isNotBlank() },
                gender = doc.getString("gender")?.takeIf { it.isNotBlank() },
            )
        }.sortedBy { it.name.lowercase() }
    }

    override suspend fun createRoom(type: String, name: String, building: String?, gender: String?) {
        val ref = db.collection("rooms").document()
        ref.set(
            hashMapOf<String, Any?>(
                "roomId" to ref.id,
                "type" to type,
                "name" to name.trim(),
                "building" to building?.trim()?.ifBlank { null },
                "gender" to if (type == "WASHROOM") (gender ?: "Male") else null,
                "createdAt" to Timestamp.now(),
            ),
        ).await()
    }

    override suspend fun updateRoom(
        roomId: String,
        type: String,
        name: String,
        building: String?,
        gender: String?,
    ) {
        db.collection("rooms").document(roomId).update(
            hashMapOf<String, Any?>(
                "type" to type,
                "name" to name.trim(),
                "building" to building?.trim()?.ifBlank { null },
                "gender" to if (type == "WASHROOM") (gender ?: "Male") else null,
            ),
        ).await()
    }

    override suspend fun deleteRoom(roomId: String) {
        db.collection("rooms").document(roomId).delete().await()
    }

    override suspend fun getDepartments(type: String?): List<DepartmentItem> {
        val snapshot = db.collection("departments").get().await()
        return snapshot.documents.mapNotNull { doc ->
            val name = doc.getString("name")?.trim().orEmpty()
            val deptType = doc.getString("type") ?: "STUDENT"
            if (name.isEmpty()) return@mapNotNull null
            if (type != null && !deptType.equals(type, ignoreCase = true)) return@mapNotNull null
            DepartmentItem(
                departmentId = doc.getString("departmentId") ?: doc.id,
                name = name,
                type = deptType,
            )
        }.sortedBy { it.name.lowercase() }
    }

    override suspend fun createDepartment(name: String, type: String) {
        val ref = db.collection("departments").document()
        ref.set(
            mapOf(
                "departmentId" to ref.id,
                "name" to name.trim(),
                "type" to type,
                "createdAt" to Timestamp.now(),
            ),
        ).await()
    }

    override suspend fun updateDepartment(departmentId: String, name: String, type: String) {
        db.collection("departments").document(departmentId).update(
            mapOf(
                "name" to name.trim(),
                "type" to type,
            ),
        ).await()
    }

    override suspend fun deleteDepartment(departmentId: String) {
        db.collection("departments").document(departmentId).delete().await()
    }

    override suspend fun createStudentByAdmin(
        name: String,
        email: String,
        phone: String,
        studentId: String,
        department: String,
        password: String,
    ) {
        val defaultApp = FirebaseApp.getInstance()
        val secondaryApp = FirebaseApp.getApps(defaultApp.applicationContext)
            .firstOrNull { it.name == "secondary-admin-helper" }
            ?: FirebaseApp.initializeApp(
                defaultApp.applicationContext,
                defaultApp.options,
                "secondary-admin-helper",
            )
        val secondaryAuth = FirebaseAuth.getInstance(secondaryApp)
        try {
            val result = secondaryAuth.createUserWithEmailAndPassword(email.trim(), password).await()
            val fbUser = result.user ?: error("Failed to create student user")
            runCatching {
                val updates = UserProfileChangeRequest.Builder()
                    .setDisplayName(name.trim())
                    .build()
                fbUser.updateProfile(updates).await()
            }
            val uid = fbUser.uid
            val dept = department.trim().ifBlank { "General" }
            db.collection("users").document(uid).set(
                hashMapOf<String, Any?>(
                    "userId" to uid,
                    "name" to name.trim(),
                    "email" to email.trim(),
                    "phone" to phone.trim(),
                    "studentId" to studentId.trim(),
                    "department" to dept,
                    "departments" to listOf(dept),
                    "role" to Role.STUDENT.name,
                    "approvalStatus" to ApprovalStatus.APPROVED.name,
                    "createdByAdmin" to true,
                    "fcmToken" to null,
                    "createdAt" to Timestamp.now(),
                ),
            ).await()
        } finally {
            runCatching { secondaryAuth.signOut() }
        }
    }

    override suspend fun updateStudentByAdmin(
        userId: String,
        name: String,
        phone: String,
        studentId: String,
        department: String,
    ) {
        val dept = department.trim().ifBlank { "General" }
        db.collection("users").document(userId).update(
            mapOf(
                "name" to name.trim(),
                "phone" to phone.trim(),
                "studentId" to studentId.trim(),
                "department" to dept,
                "departments" to listOf(dept),
            ),
        ).await()
    }

    override suspend fun updateStaffByAdmin(
        userId: String,
        name: String,
        email: String,
        phone: String,
        department: String,
    ) {
        val deptList = department
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .ifEmpty { listOf("General") }
        val deptJoined = deptList.joinToString(", ")

        db.collection("staff").document(userId).set(
            mapOf(
                "userId" to userId,
                "name" to name.trim(),
                "email" to email.trim(),
                "department" to deptJoined,
                "departments" to deptList,
                "phone" to phone.trim(),
            ),
        ).await()

        runCatching {
            val userRef = db.collection("users").document(userId)
            if (userRef.get().await().exists()) {
                userRef.update(
                    mapOf(
                        "name" to name.trim(),
                        "phone" to phone.trim(),
                        "department" to deptJoined,
                        "departments" to deptList,
                    ),
                ).await()
            }
        }
    }

    override suspend fun deleteUserByAdmin(userId: String) {
        db.collection("users").document(userId).delete().await()
        runCatching { db.collection("staff").document(userId).delete().await() }
    }

    override suspend fun getMyNotifications(): List<NotificationItem> {
        val uid = auth.currentUser?.uid ?: return emptyList()
        val snapshot = db.collection("notifications")
            .whereEqualTo("userId", uid)
            .get()
            .await()
        return snapshot.documents.map { doc ->
            NotificationItem(
                notificationId = doc.getString("notificationId") ?: doc.id,
                complaintId = doc.getString("complaintId").orEmpty(),
                title = doc.getString("title")?.takeIf { it.isNotBlank() } ?: "CampusCare Update",
                message = doc.getString("message").orEmpty(),
                location = doc.getString("location")?.takeIf { it.isNotBlank() },
                status = doc.getString("status")?.takeIf { it.isNotBlank() },
                isRead = doc.getBoolean("isRead") ?: false,
                createdAt = formatTimestamp(doc.get("createdAt")),
            )
        }.sortedByDescending { it.createdAt }
    }

    override fun observeMaintenanceConfig(): Flow<MaintenanceConfig> = callbackFlow {
        val registration = db.collection("appConfig")
            .document("maintenance")
            .addSnapshotListener { snap, error ->
                if (error != null) return@addSnapshotListener
                trySend(snap.toMaintenanceConfig())
            }
        awaitClose { registration.remove() }
    }

    override suspend fun getMaintenanceConfig(): MaintenanceConfig {
        val snap = db.collection("appConfig").document("maintenance").get().await()
        return snap.toMaintenanceConfig()
    }

    override suspend fun updateMaintenanceConfig(config: MaintenanceConfig) {
        db.collection("appConfig").document("maintenance").set(
            mapOf(
                "enabled" to config.enabled,
                "title" to config.title.trim().ifBlank { "Under Maintenance" },
                "message" to config.message.trim().ifBlank {
                    "CampusCare is currently undergoing scheduled maintenance. Please check back shortly."
                },
                "estimatedTime" to config.estimatedTime.trim(),
                "updatedAt" to Timestamp.now(),
            ),
        ).await()
    }

    private fun DocumentSnapshot?.toMaintenanceConfig(): MaintenanceConfig {
        if (this == null || !exists()) return MaintenanceConfig()
        return MaintenanceConfig(
            enabled = getBoolean("enabled") ?: false,
            title = getString("title")?.takeIf { it.isNotBlank() } ?: "Under Maintenance",
            message = getString("message")?.takeIf { it.isNotBlank() }
                ?: "CampusCare is currently undergoing scheduled maintenance. Please check back shortly.",
            estimatedTime = getString("estimatedTime").orEmpty(),
        )
    }

    private suspend fun resolveUserName(userId: String, cache: MutableMap<String, String?>): String? {
        if (userId.isBlank()) return null
        if (cache.containsKey(userId)) return cache[userId]
        val name = runCatching {
            db.collection("users").document(userId).get().await().getString("name")
        }.getOrNull()
        cache[userId] = name
        return name
    }

    private fun DocumentSnapshot.toComplaint(studentName: String?): Complaint =
        Complaint(
            complaintId = getString("complaintId") ?: id,
            userId = getString("userId").orEmpty(),
            studentName = studentName,
            category = getString("category") ?: "Other",
            location = getString("location").orEmpty(),
            title = getString("title").orEmpty(),
            status = parseStatus(getString("status")),
            assignedStaff = getString("assignedStaff"),
            createdAt = formatTimestamp(get("createdAt")),
        )

    private fun parseStatus(raw: String?): ComplaintStatus =
        ComplaintStatus.entries.firstOrNull { it.name == raw } ?: ComplaintStatus.PENDING

    private fun parseRole(raw: String?): Role =
        Role.entries.firstOrNull { it.name == raw } ?: Role.STUDENT

    private fun parseApprovalStatus(raw: String?, role: Role): ApprovalStatus =
        ApprovalStatus.entries.firstOrNull { it.name == raw }
            ?: if (role == Role.ADMIN) ApprovalStatus.APPROVED else ApprovalStatus.PENDING

    private fun formatTimestamp(value: Any?): String {
        val date: Date = when (value) {
            is Timestamp -> value.toDate()
            is Date -> value
            is String -> return value
            else -> Date()
        }
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(date)
    }
}
