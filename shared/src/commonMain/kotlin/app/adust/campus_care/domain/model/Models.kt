package app.adust.campus_care.domain.model

enum class Role {
    STUDENT,
    ADMIN,
}

enum class ComplaintStatus(val label: String) {
    PENDING("Pending"),
    IN_PROGRESS("In Progress"),
    RESOLVED("Resolved"),
}

enum class ComplaintCategory(val displayName: String) {
    ELECTRICAL("Electrical"),
    INTERNET("Internet"),
    CLASSROOM("Classroom"),
    WASHROOM("Washroom"),
    LABORATORY("Laboratory"),
    OTHER("Other"),
    ;

    companion object {
        fun fromValue(value: String): ComplaintCategory? =
            entries.firstOrNull {
                it.displayName.equals(value.trim(), ignoreCase = true) ||
                    it.name.equals(value.trim(), ignoreCase = true)
            }
    }
}

data class UserSession(
    val token: String,
    val userId: String,
    val name: String,
    val email: String,
    val role: Role,
)

data class Complaint(
    val complaintId: String,
    val userId: String,
    val studentName: String?,
    val category: String,
    val location: String,
    val title: String,
    val status: ComplaintStatus,
    val assignedStaff: String?,
    val createdAt: String,
)

data class ComplaintUpdate(
    val updateId: String,
    val status: ComplaintStatus,
    val remarks: String,
    val updatedAt: String,
)

data class ComplaintDetail(
    val complaintId: String,
    val userId: String,
    val studentName: String?,
    val category: String,
    val title: String,
    val description: String,
    val imageUrl: String?,
    val location: String,
    val status: ComplaintStatus,
    val assignedStaff: String?,
    val createdAt: String,
    val updates: List<ComplaintUpdate>,
)

data class StaffMember(
    val name: String,
    val department: String,
    val phone: String,
)

data class ReportSummary(
    val total: Int,
    val pending: Int,
    val inProgress: Int,
    val resolved: Int,
    val byCategory: Map<String, Int>,
)
