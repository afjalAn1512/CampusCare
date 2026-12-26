package app.adust.campus_care

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import app.adust.campus_care.data.local.AndroidPlatformBridge
import app.adust.campus_care.data.local.PickedImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : ComponentActivity() {

    private var pendingImageCallback: ((PickedImage?) -> Unit)? = null
    private var notificationListener: ListenerRegistration? = null
    private var authStateListener: FirebaseAuth.AuthStateListener? = null

    private val pickMediaLauncher = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        val callback = pendingImageCallback
        pendingImageCallback = null
        if (uri == null || callback == null) {
            callback?.invoke(null)
            return@registerForActivityResult
        }

        val mimeType = contentResolver.getType(uri) ?: "image/jpeg"
        val bytes = contentResolver.openInputStream(uri)?.use { it.readBytes() }
        if (bytes != null) {
            val ext = when (mimeType) {
                "image/png" -> "png"
                "image/webp" -> "webp"
                else -> "jpg"
            }
            callback(PickedImage(bytes = bytes, fileName = "complaint.$ext", mimeType = mimeType))
        } else {
            callback(null)
        }
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { /* Permission result handled by system */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        CampusCareNotificationHelper.ensureChannel(this)
        AndroidPlatformBridge.init(applicationContext)
        AndroidPlatformBridge.registerImagePicker { onPicked ->
            pendingImageCallback = onPicked
            pickMediaLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
            )
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        runCatching {
            FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
                if (!token.isNullOrBlank()) {
                    AndroidPlatformBridge.onFcmTokenUpdated(token)
                    CampusCareNotificationHelper.syncFcmTokenToFirestore(token)
                }
            }
        }

        setupRealtimeNotificationListener()

        setContent {
            App()
        }
    }

    private fun setupRealtimeNotificationListener() {
        val auth = runCatching { FirebaseAuth.getInstance() }.getOrNull() ?: return
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            notificationListener?.remove()
            notificationListener = null

            val uid = firebaseAuth.currentUser?.uid ?: return@AuthStateListener
            AndroidPlatformBridge.getFcmToken()?.let { token ->
                CampusCareNotificationHelper.syncFcmTokenToFirestore(token)
            }

            val prefs = getSharedPreferences("campuscare_notified_ids", Context.MODE_PRIVATE)
            notificationListener = FirebaseFirestore.getInstance()
                .collection("notifications")
                .whereEqualTo("userId", uid)
                .addSnapshotListener { snapshots, error ->
                    if (error != null || snapshots == null) return@addSnapshotListener
                    val shownIds = prefs.getStringSet("ids", emptySet())?.toMutableSet() ?: mutableSetOf()
                    var updated = false

                    for (change in snapshots.documentChanges) {
                        if (change.type == DocumentChange.Type.ADDED) {
                            val doc = change.document
                            val isRead = doc.getBoolean("isRead") ?: false
                            if (!isRead && doc.id !in shownIds) {
                                val rawTitle = doc.getString("title")?.takeIf { it.isNotBlank() }
                                    ?: "CampusCare Update"
                                val rawStatus = doc.getString("status")?.takeIf { it.isNotBlank() }
                                val rawLocation = doc.getString("location")?.takeIf { it.isNotBlank() }
                                val statusLabel = when (rawStatus) {
                                    "RESOLVED" -> "Resolved"
                                    "IN_PROGRESS" -> "In Progress"
                                    "PENDING" -> "Pending"
                                    else -> rawStatus
                                }
                                val notifTitle = if (statusLabel != null) "$rawTitle ($statusLabel)" else rawTitle
                                val message = doc.getString("message") ?: buildString {
                                    append(rawTitle)
                                    if (rawLocation != null) append(" • Location: $rawLocation")
                                    if (statusLabel != null) append(" — Status: $statusLabel")
                                }
                                CampusCareNotificationHelper.showNotification(
                                    context = applicationContext,
                                    title = notifTitle,
                                    body = message,
                                    notificationId = doc.id.hashCode(),
                                )
                                shownIds.add(doc.id)
                                updated = true
                            }
                        }
                    }

                    if (updated) {
                        prefs.edit().putStringSet("ids", shownIds).apply()
                    }
                }
        }
        authStateListener = listener
        auth.addAuthStateListener(listener)
    }

    override fun onDestroy() {
        notificationListener?.remove()
        notificationListener = null
        authStateListener?.let { l ->
            runCatching { FirebaseAuth.getInstance().removeAuthStateListener(l) }
        }
        super.onDestroy()
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
