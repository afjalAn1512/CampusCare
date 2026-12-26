package app.adust.campus_care.domain.usecase

import app.adust.campus_care.domain.model.ComplaintCategory
import app.adust.campus_care.domain.model.ComplaintStatus
import app.adust.campus_care.domain.model.Role
import app.adust.campus_care.domain.model.UserSession
import app.adust.campus_care.domain.repository.AuthRepository
import app.adust.campus_care.domain.repository.ComplaintRepository

class LoginUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String): Result<UserSession> {
        if (email.isBlank() || !email.contains("@")) {
            return Result.failure(IllegalArgumentException("Enter a valid email address"))
        }
        if (password.length < 8) {
            return Result.failure(IllegalArgumentException("Password must be at least 8 characters"))
        }
        return authRepository.login(email.trim(), password)
    }
}

class RegisterUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(
        name: String,
        email: String,
        phone: String,
        password: String,
        role: Role = Role.STUDENT,
        studentId: String? = null,
        department: String? = null,
    ): Result<Unit> {
        if (name.isBlank()) return Result.failure(IllegalArgumentException("Name is required"))
        if (email.isBlank() || !email.contains("@")) {
            return Result.failure(IllegalArgumentException("Enter a valid email address"))
        }
        if (phone.isBlank()) return Result.failure(IllegalArgumentException("Phone number is required"))
        if (password.length < 8) {
            return Result.failure(IllegalArgumentException("Password must be at least 8 characters"))
        }
        return authRepository.registerWithRole(
            name = name.trim(),
            email = email.trim(),
            phone = phone.trim(),
            password = password,
            role = role,
            studentId = studentId?.trim()?.ifBlank { null },
            department = department?.trim()?.ifBlank { null },
        )
    }
}

class SubmitComplaintUseCase(private val complaintRepository: ComplaintRepository) {
    suspend operator fun invoke(
        category: String,
        title: String,
        description: String,
        location: String,
        imageUrl: String?,
    ): Result<String> {
        if (category.isBlank()) {
            return Result.failure(IllegalArgumentException("Select a valid category"))
        }
        val resolvedCategory = ComplaintCategory.fromValue(category)?.displayName ?: category.trim()
        if (title.isBlank()) return Result.failure(IllegalArgumentException("Title is required"))
        if (location.isBlank()) return Result.failure(IllegalArgumentException("Room number / location is required"))
        if (description.isBlank()) return Result.failure(IllegalArgumentException("Description is required"))

        return complaintRepository.submitComplaint(
            category = resolvedCategory,
            title = title.trim(),
            description = description.trim(),
            location = location.trim(),
            imageUrl = imageUrl,
        )
    }
}

class UploadImageUseCase(private val complaintRepository: ComplaintRepository) {
    companion object {
        const val MAX_IMAGE_BYTES = 5 * 1024 * 1024
        private val ALLOWED_MIMES = setOf("image/jpeg", "image/png", "image/webp")
    }

    suspend operator fun invoke(bytes: ByteArray, fileName: String, mimeType: String): Result<String> {
        if (bytes.isEmpty()) return Result.failure(IllegalArgumentException("Selected image is empty"))
        if (bytes.size > MAX_IMAGE_BYTES) {
            return Result.failure(IllegalArgumentException("Image size must not exceed 5 MB"))
        }
        if (mimeType !in ALLOWED_MIMES) {
            return Result.failure(IllegalArgumentException("Only JPEG, PNG, or WEBP images are supported"))
        }
        return complaintRepository.uploadImage(bytes, fileName, mimeType)
    }
}

class UpdateComplaintStatusUseCase(private val complaintRepository: ComplaintRepository) {
    suspend operator fun invoke(id: String, status: ComplaintStatus, remarks: String): Result<Unit> =
        complaintRepository.updateStatus(id, status, remarks.trim())
}
