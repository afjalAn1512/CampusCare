package app.adust.campus_care.data.local

import androidx.compose.runtime.Composable
import app.adust.campus_care.domain.model.UserSession
import platform.Foundation.NSUserDefaults

private class IosTokenStorage : TokenStorage {
    private val defaults = NSUserDefaults.standardUserDefaults

    override fun saveSession(session: UserSession) {
        defaults.setObject(session.token, forKey = "cc_token")
        defaults.setObject(session.userId, forKey = "cc_userId")
        defaults.setObject(session.name, forKey = "cc_name")
        defaults.setObject(session.email, forKey = "cc_email")
        defaults.setObject(session.role.name, forKey = "cc_role")
    }

    override fun loadSession(): UserSession? {
        val token = defaults.stringForKey("cc_token") ?: return null
        val userId = defaults.stringForKey("cc_userId") ?: return null
        val name = defaults.stringForKey("cc_name") ?: ""
        val email = defaults.stringForKey("cc_email") ?: ""
        val role = parseRoleOrDefault(defaults.stringForKey("cc_role"))
        return UserSession(token = token, userId = userId, name = name, email = email, role = role)
    }

    override fun clearSession() {
        defaults.removeObjectForKey("cc_token")
        defaults.removeObjectForKey("cc_userId")
        defaults.removeObjectForKey("cc_name")
        defaults.removeObjectForKey("cc_email")
        defaults.removeObjectForKey("cc_role")
    }
}

actual fun createTokenStorage(): TokenStorage = IosTokenStorage()

actual fun defaultApiBaseUrl(): String = "http://localhost:8080/api"

actual fun currentFcmToken(): String? = null

actual fun launchImagePicker(onPicked: (PickedImage?) -> Unit) {
    // Hook into SwiftUI PhotosPicker / PHPickerViewController on macOS/iOS host.
    onPicked(null)
}

@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) = Unit
