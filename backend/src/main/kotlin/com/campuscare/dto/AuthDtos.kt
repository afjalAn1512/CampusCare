package com.campuscare.dto

import com.campuscare.model.Role
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class RegisterRequest(
    @field:NotBlank(message = "Name is required")
    val name: String,
    @field:NotBlank(message = "Email is required")
    @field:Email(message = "Invalid email format")
    val email: String,
    @field:NotBlank(message = "Phone is required")
    val phone: String,
    @field:NotBlank(message = "Password is required")
    @field:Size(min = 8, message = "Password must be at least 8 characters")
    val password: String,
)

data class RegisterResponse(
    val userId: String,
    val name: String,
    val email: String,
    val role: Role,
)

data class LoginRequest(
    val email: String? = null,
    val password: String? = null,
    val idToken: String? = null,
)

data class LoginResponse(
    val token: String,
    val role: Role,
    val userId: String,
)

data class DeviceTokenRequest(
    @field:NotBlank(message = "Device token is required")
    val fcmToken: String,
)
