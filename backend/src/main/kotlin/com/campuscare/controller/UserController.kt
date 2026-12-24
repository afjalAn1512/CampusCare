package com.campuscare.controller

import com.campuscare.dto.DeviceTokenRequest
import com.campuscare.security.AuthPrincipal
import com.campuscare.service.AuthService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/users")
class UserController(
    private val authService: AuthService,
) {
    @PostMapping("/device-token")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun saveDeviceToken(
        @AuthenticationPrincipal principal: AuthPrincipal,
        @Valid @RequestBody request: DeviceTokenRequest,
    ) {
        authService.updateDeviceToken(principal.userId, request.fcmToken)
    }

    @DeleteMapping("/device-token")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun clearDeviceToken(@AuthenticationPrincipal principal: AuthPrincipal) {
        authService.clearDeviceToken(principal.userId)
    }
}
