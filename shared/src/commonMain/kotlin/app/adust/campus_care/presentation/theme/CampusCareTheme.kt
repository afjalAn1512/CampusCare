package app.adust.campus_care.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import app.adust.campus_care.domain.model.ComplaintStatus

object CampusColors {
    val Primary = Color(0xFF1E88E5)
    val PrimaryLight = Color(0xFFE3F2FD)
    val Secondary = Color(0xFF43A047)
    val Pending = Color(0xFFFB8C00)
    val PendingBg = Color(0xFFFFF3E0)
    val InProgress = Color(0xFF1E88E5)
    val InProgressBg = Color(0xFFE3F2FD)
    val Resolved = Color(0xFF43A047)
    val ResolvedBg = Color(0xFFE8F5E9)
    val Background = Color(0xFFF5F7FA)
    val Surface = Color(0xFFFFFFFF)
    val TextPrimary = Color(0xFF212121)
    val TextMuted = Color(0xFF616161)
    val Error = Color(0xFFD32F2F)
    val ErrorBg = Color(0xFFFFEBEE)
}

fun ComplaintStatus.badgeColors(): Pair<Color, Color> = when (this) {
    ComplaintStatus.PENDING -> CampusColors.PendingBg to CampusColors.Pending
    ComplaintStatus.IN_PROGRESS -> CampusColors.InProgressBg to CampusColors.InProgress
    ComplaintStatus.RESOLVED -> CampusColors.ResolvedBg to CampusColors.Resolved
}

private val LightColorScheme = lightColorScheme(
    primary = CampusColors.Primary,
    onPrimary = Color.White,
    primaryContainer = CampusColors.PrimaryLight,
    secondary = CampusColors.Secondary,
    onSecondary = Color.White,
    background = CampusColors.Background,
    onBackground = CampusColors.TextPrimary,
    surface = CampusColors.Surface,
    onSurface = CampusColors.TextPrimary,
    error = CampusColors.Error,
)

@Composable
fun CampusCareTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        content = content,
    )
}
