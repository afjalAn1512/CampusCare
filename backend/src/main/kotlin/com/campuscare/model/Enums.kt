package com.campuscare.model

enum class Role {
    STUDENT,
    ADMIN,
}

enum class ComplaintStatus {
    PENDING,
    IN_PROGRESS,
    RESOLVED,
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
