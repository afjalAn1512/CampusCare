package app.adust.campus_care.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import app.adust.campus_care.domain.model.UserSession

object AndroidPlatformBridge {
    private var appContext: Context? = null
    private var fcmToken: String? = null
    private var imagePickerLauncher: (((PickedImage?) -> Unit) -> Unit)? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    fun registerImagePicker(launcher: (((PickedImage?) -> Unit) -> Unit)) {
        imagePickerLauncher = launcher
    }

    fun onFcmTokenUpdated(token: String) {
        fcmToken = token
    }

    fun getFcmToken(): String? = fcmToken

    fun getPrefs(): SharedPreferences? =
        appContext?.getSharedPreferences("campuscare_session", Context.MODE_PRIVATE)

    fun launchPicker(onPicked: (PickedImage?) -> Unit) {
        val launcher = imagePickerLauncher
        if (launcher != null) {
            launcher(onPicked)
        } else {
            onPicked(null)
        }
    }
}

private class AndroidTokenStorage : TokenStorage {
    private var inMemoryFallback: UserSession? = null

    override fun saveSession(session: UserSession) {
        inMemoryFallback = session
        AndroidPlatformBridge.getPrefs()?.edit()?.apply {
            putString("token", session.token)
            putString("userId", session.userId)
            putString("name", session.name)
            putString("email", session.email)
            putString("role", session.role.name)
            apply()
        }
    }

    override fun loadSession(): UserSession? {
        val prefs = AndroidPlatformBridge.getPrefs() ?: return inMemoryFallback
        val token = prefs.getString("token", null) ?: return null
        val userId = prefs.getString("userId", null) ?: return null
        val name = prefs.getString("name", "") ?: ""
        val email = prefs.getString("email", "") ?: ""
        val role = parseRoleOrDefault(prefs.getString("role", null))
        return UserSession(token = token, userId = userId, name = name, email = email, role = role)
    }

    override fun clearSession() {
        inMemoryFallback = null
        AndroidPlatformBridge.getPrefs()?.edit()?.clear()?.apply()
    }
}

actual fun createTokenStorage(): TokenStorage = AndroidTokenStorage()

actual fun defaultApiBaseUrl(): String = "http://10.0.2.2:8080/api"

actual fun currentFcmToken(): String? = AndroidPlatformBridge.getFcmToken()

actual fun launchImagePicker(onPicked: (PickedImage?) -> Unit) {
    AndroidPlatformBridge.launchPicker(onPicked)
}

@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) {
    BackHandler(enabled = enabled, onBack = onBack)
}
