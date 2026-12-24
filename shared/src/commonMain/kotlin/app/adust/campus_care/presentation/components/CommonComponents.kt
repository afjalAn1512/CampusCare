package app.adust.campus_care.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.adust.campus_care.domain.model.Complaint
import app.adust.campus_care.domain.model.ComplaintStatus
import app.adust.campus_care.presentation.theme.CampusColors
import app.adust.campus_care.presentation.theme.badgeColors

@Composable
fun StatusBadge(status: ComplaintStatus) {
    val (bg, fg) = status.badgeColors()
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = status.label,
            color = fg,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
fun MessageBanner(message: String, isError: Boolean) {
    val bg = if (isError) CampusColors.ErrorBg else CampusColors.ResolvedBg
    val fg = if (isError) CampusColors.Error else CampusColors.Resolved
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .padding(12.dp),
    ) {
        Text(text = message, color = fg, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun ComplaintCard(
    complaint: Complaint,
    showStudent: Boolean = false,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = CampusColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = complaint.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                StatusBadge(complaint.status)
            }
            Text(
                text = buildString {
                    append(complaint.category)
                    append(" • Room ")
                    append(complaint.location)
                    if (showStudent && !complaint.studentName.isNullOrBlank()) {
                        append(" • ")
                        append(complaint.studentName)
                    }
                },
                style = MaterialTheme.typography.bodySmall,
                color = CampusColors.TextMuted,
            )
            Text(
                text = complaint.createdAt.take(10),
                style = MaterialTheme.typography.labelSmall,
                color = CampusColors.TextMuted,
            )
        }
    }
}

@Composable
fun StatSummaryCard(
    label: String,
    count: Int,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    Card(
        modifier = modifier.let { m -> if (onClick != null) m.clickable(onClick = onClick) else m },
        colors = CardDefaults.cardColors(containerColor = CampusColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = CampusColors.TextMuted)
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = accent,
            )
        }
    }
}
