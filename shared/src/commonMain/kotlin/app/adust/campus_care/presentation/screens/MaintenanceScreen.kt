package app.adust.campus_care.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.adust.campus_care.domain.model.MaintenanceConfig
import app.adust.campus_care.presentation.components.MessageBanner
import app.adust.campus_care.presentation.theme.CampusColors
import app.adust.campus_care.presentation.viewmodel.AppUiState

@Composable
fun MaintenanceScreen(
    config: MaintenanceConfig,
    onRetry: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1E3A5F))
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(text = "🛠️", fontSize = 52.sp)
                Text(
                    text = config.title.ifBlank { "Under Maintenance" },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E3A5F),
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = config.message.ifBlank {
                        "CampusCare is currently undergoing scheduled maintenance. Please check back shortly."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = CampusColors.TextMuted,
                    textAlign = TextAlign.Center,
                )
                if (config.estimatedTime.isNotBlank()) {
                    Surface(
                        color = Color(0xFFFEF3C7),
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Text(
                            text = "Estimated Return: ${config.estimatedTime}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF92400E),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = onRetry,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Text("Check Again")
                }
            }
        }
    }
}

@Composable
fun AdminMaintenanceScreen(
    state: AppUiState,
    onRefresh: () -> Unit,
    onSave: (MaintenanceConfig) -> Unit,
) {
    var enabled by remember(state.maintenance.enabled) { mutableStateOf(state.maintenance.enabled) }
    var title by remember(state.maintenance.title) { mutableStateOf(state.maintenance.title) }
    var message by remember(state.maintenance.message) { mutableStateOf(state.maintenance.message) }
    var estimatedTime by remember(state.maintenance.estimatedTime) { mutableStateOf(state.maintenance.estimatedTime) }

    LaunchedEffect(Unit) { onRefresh() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CampusColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        state.errorMessage?.let { MessageBanner(it, isError = true) }
        state.successMessage?.let { MessageBanner(it, isError = false) }

        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Maintenance Mode", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (enabled) "ACTIVE — Students & Staff are blocked" else "OFF — App is live",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (enabled) Color(0xFFDC2626) else Color(0xFF16A34A),
                        )
                    }
                    Switch(checked = enabled, onCheckedChange = { enabled = it })
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Message") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = estimatedTime,
                    onValueChange = { estimatedTime = it },
                    label = { Text("Estimated Return Time (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Button(
                    onClick = {
                        onSave(
                            MaintenanceConfig(
                                enabled = enabled,
                                title = title,
                                message = message,
                                estimatedTime = estimatedTime,
                            ),
                        )
                    },
                    enabled = !state.isLoading,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Text(if (state.isLoading) "Saving..." else "Save Maintenance Settings")
                }
            }
        }
    }
}
