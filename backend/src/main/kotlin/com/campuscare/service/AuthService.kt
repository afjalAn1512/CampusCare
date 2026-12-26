package com.campuscare.service

import com.campuscare.config.AppProperties
import com.campuscare.dto.LoginRequest
import com.campuscare.dto.LoginResponse
import com.campuscare.dto.RegisterRequest
import com.campuscare.dto.RegisterResponse
import com.campuscare.exception.BadRequestException
import com.campuscare.exception.UnauthorizedException
import com.campuscare.model.Role
import com.campuscare.model.UserDocument
import com.campuscare.repository.DevCredentialStore
import com.campuscare.repository.UserRepository
import com.campuscare.security.JwtUtil
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserRecord
import org.springframework.beans.factory.ObjectProvider
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import java.time.Instant
import java.util.UUID

@Service
class AuthService(
    private val userRepository: UserRepository,
    private val jwtUtil: JwtUtil,
    private val appProperties: AppProperties,
    private val firebaseAuthProvider: ObjectProvider<FirebaseAuth>,
    private val devCredentialStoreProvider: ObjectProvider<DevCredentialStore>,
) {
    private val restClient: RestClient = RestClient.create()

    fun register(request: RegisterRequest): RegisterResponse {
        val devStore = devCredentialStoreProvider.ifAvailable
        if (devStore != null) {
            val uid = "dev-student-${UUID.randomUUID().toString().take(8)}"
            devStore.register(request.email, uid, request.password)
            val userDoc = UserDocument(
                userId = uid,
                name = request.name.trim(),
                email = request.email.trim(),
                phone = request.phone.trim(),
                role = Role.STUDENT,
                createdAt = Instant.now(),
            )
            userRepository.save(userDoc)
            return RegisterResponse(
                userId = userDoc.userId,
                name = userDoc.name,
                email = userDoc.email,
                role = userDoc.role,
            )
        }

        val firebaseAuth = firebaseAuthProvider.ifAvailable
            ?: throw IllegalStateException("FirebaseAuth is not configured")

        val createRequest = UserRecord.CreateRequest()
            .setEmail(request.email.trim())
            .setPassword(request.password)
            .setDisplayName(request.name.trim())

        val userRecord = try {
            firebaseAuth.createUser(createRequest)
        } catch (ex: Exception) {
            throw BadRequestException("Registration failed: ${ex.message}")
        }

        // Security rule: self-registration ALWAYS creates a STUDENT; ADMIN must be assigned manually.
        val userDoc = UserDocument(
            userId = userRecord.uid,
            name = request.name.trim(),
            email = request.email.trim(),
            phone = request.phone.trim(),
            role = Role.STUDENT,
            createdAt = Instant.now(),
        )
        userRepository.save(userDoc)

        return RegisterResponse(
            userId = userDoc.userId,
            name = userDoc.name,
            email = userDoc.email,
            role = userDoc.role,
        )
    }

    fun login(request: LoginRequest): LoginResponse {
        val devStore = devCredentialStoreProvider.ifAvailable
        val uid = when {
            devStore != null && !request.email.isNullOrBlank() && !request.password.isNullOrBlank() ->
                devStore.verify(request.email, request.password)
                    ?: throw UnauthorizedException("Invalid email or password")
            !request.idToken.isNullOrBlank() -> verifyFirebaseIdToken(request.idToken)
            !request.email.isNullOrBlank() && !request.password.isNullOrBlank() ->
                signInWithEmailAndPassword(request.email.trim(), request.password)
            else -> throw BadRequestException("Provide either email and password, or idToken")
        }

        val user = userRepository.findById(uid)
            ?: throw UnauthorizedException("User profile not found")

        val token = jwtUtil.generateToken(user.userId, user.role)
        return LoginResponse(
            token = token,
            role = user.role,
            userId = user.userId,
        )
    }

    fun updateDeviceToken(userId: String, fcmToken: String) {
        userRepository.updateFcmToken(userId, fcmToken)
    }

    fun clearDeviceToken(userId: String) {
        userRepository.updateFcmToken(userId, null)
    }

    private fun verifyFirebaseIdToken(idToken: String): String {
        val firebaseAuth = firebaseAuthProvider.ifAvailable
            ?: throw IllegalStateException("FirebaseAuth is not configured")
        return try {
            firebaseAuth.verifyIdToken(idToken).uid
        } catch (_: Exception) {
            throw UnauthorizedException("Invalid Firebase ID token")
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun signInWithEmailAndPassword(email: String, password: String): String {
        val apiKey = appProperties.firebase.apiKey.trim()
        if (apiKey.isEmpty()) {
            throw IllegalStateException("FIREBASE_API_KEY is not configured for email/password login")
        }

        val url = "https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=$apiKey"
        val body = mapOf(
            "email" to email,
            "password" to password,
            "returnSecureToken" to true,
        )

        return try {
            val response = restClient.post()
                .uri(url)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(Map::class.java) as? Map<String, Any>
            response?.get("localId") as? String
                ?: throw UnauthorizedException("Invalid email or password")
        } catch (ex: UnauthorizedException) {
            throw ex
        } catch (_: Exception) {
            throw UnauthorizedException("Invalid email or password")
        }
    }
}
