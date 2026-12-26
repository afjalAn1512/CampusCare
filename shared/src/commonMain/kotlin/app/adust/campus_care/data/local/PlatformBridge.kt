package app.adust.campus_care.data.local

import androidx.compose.runtime.Composable
import app.adust.campus_care.domain.model.Role
import app.adust.campus_care.domain.model.UserSession

data class PickedImage(
    val bytes: ByteArray,
    val fileName: String,
    val mimeType: String,
)

interface TokenStorage {
    fun saveSession(session: UserSession)
    fun loadSession(): UserSession?
    fun clearSession()
}

expect fun createTokenStorage(): TokenStorage
expect fun defaultApiBaseUrl(): String
expect fun currentFcmToken(): String?
expect fun launchImagePicker(onPicked: (PickedImage?) -> Unit)
@Composable
expect fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit)

internal fun parseRoleOrDefault(value: String?): Role =
    Role.entries.firstOrNull { it.name == value } ?: Role.STUDENT
