package app.adust.campus_care.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.adust.campus_care.domain.model.ComplaintCategory
import app.adust.campus_care.domain.model.ComplaintStatus
import app.adust.campus_care.presentation.components.ComplaintCard
import app.adust.campus_care.presentation.components.MessageBanner
import app.adust.campus_care.presentation.components.StatSummaryCard
import app.adust.campus_care.presentation.components.StatusBadge
import app.adust.campus_care.presentation.theme.CampusColors
import app.adust.campus_care.presentation.viewmodel.AppUiState
import coil3.compose.AsyncImage

@Composable
fun AdminDashboardScreen(
    state: AppUiState,
    onLoad: () -> Unit,
    onOpenComplaints: () -> Unit,
    onOpenDetail: (String) -> Unit,
) {
    LaunchedEffect(Unit) { onLoad() }

    val summary = state.reportSummary
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("Admin Dashboard", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }

        state.errorMessage?.let { msg -> item { MessageBanner(msg, isError = true) } }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatSummaryCard(
                    label = "Total",
                    count = summary?.total ?: 0,
                    accent = CampusColors.TextPrimary,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenComplaints,
                )
                StatSummaryCard(
                    label = "Pending",
                    count = summary?.pending ?: 0,
                    accent = CampusColors.Pending,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenComplaints,
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatSummaryCard(
                    label = "In Progress",
                    count = summary?.inProgress ?: 0,
                    accent = CampusColors.InProgress,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenComplaints,
                )
                StatSummaryCard(
                    label = "Resolved",
                    count = summary?.resolved ?: 0,
                    accent = CampusColors.Resolved,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenComplaints,
                )
            }
        }

        item {
            Text("Recent Complaints", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }

        if (state.isLoading && state.adminComplaints.isEmpty()) {
            item { CircularProgressIndicator() }
        } else if (state.adminComplaints.isEmpty()) {
            item { Text("No complaints yet.", color = CampusColors.TextMuted) }
        } else {
            items(state.adminComplaints.take(5), key = { it.complaintId }) { c ->
                ComplaintCard(complaint = c, showStudent = true, onClick = { onOpenDetail(c.complaintId) })
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminAllComplaintsScreen(
    state: AppUiState,
    onSearch: (category: String?, status: ComplaintStatus?, query: String?) -> Unit,
    onOpenDetail: (String) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf<ComplaintStatus?>(null) }
    var selectedCategory by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(query, selectedStatus, selectedCategory) {
        onSearch(selectedCategory, selectedStatus, query.takeIf { it.isNotBlank() })
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text("All Complaints", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Search by room, title, student...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = selectedStatus == null,
                    onClick = { selectedStatus = null },
                    label = { Text("All") },
                )
                ComplaintStatus.entries.forEach { st ->
                    FilterChip(
                        selected = selectedStatus == st,
                        onClick = { selectedStatus = st },
                        label = { Text(st.label) },
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text("All Categories") },
                )
                ComplaintCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat.displayName,
                        onClick = { selectedCategory = cat.displayName },
                        label = { Text(cat.displayName) },
                    )
                }
            }
        }

        if (state.isLoading) {
            item { CircularProgressIndicator() }
        } else if (state.adminComplaints.isEmpty()) {
            item { Text("No complaints match filters.", color = CampusColors.TextMuted) }
        } else {
            items(state.adminComplaints, key = { it.complaintId }) { c ->
                ComplaintCard(complaint = c, showStudent = true, onClick = { onOpenDetail(c.complaintId) })
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminManageComplaintScreen(
    complaintId: String,
    state: AppUiState,
    showAssignStaff: Boolean = true,
    onLoad: (String) -> Unit,
    onUpdateStatus: (String, ComplaintStatus, String) -> Unit,
    onAssignStaff: (String, String, String?) -> Unit,
    onBack: () -> Unit,
) {
    LaunchedEffect(complaintId) { onLoad(complaintId) }

    val detail = state.selectedDetail
    var selectedStatus by remember(detail?.status) { mutableStateOf(detail?.status ?: ComplaintStatus.PENDING) }
    var remarks by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedButton(onClick = onBack) { Text("← Back") }

        state.errorMessage?.let { MessageBanner(it, isError = true) }
        state.successMessage?.let { MessageBanner(it, isError = false) }

        if (state.isLoading && detail == null) {
            CircularProgressIndicator()
            return
        }
        if (detail == null) {
            Text("Complaint not found.", color = CampusColors.Error)
            return
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = detail.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            StatusBadge(detail.status)
        }

        detail.imageUrl?.let { url ->
            AsyncImage(
                model = url,
                contentDescription = "Complaint image",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(10.dp)),
            )
        }

        Card(colors = CardDefaults.cardColors(containerColor = CampusColors.Surface)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Student: ${detail.studentName ?: detail.userId}")
                Text("Category: ${detail.category} • Room ${detail.location}")
                Text("Assigned Staff: ${detail.assignedStaff ?: "Unassigned"}")
                Spacer(Modifier.height(4.dp))
                Text(detail.description)
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = CampusColors.Surface)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Update Status", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ComplaintStatus.entries.forEach { st ->
                        FilterChip(
                            selected = selectedStatus == st,
                            onClick = { selectedStatus = st },
                            label = { Text(st.label) },
                        )
                    }
                }
                OutlinedTextField(
                    value = remarks,
                    onValueChange = { remarks = it },
                    label = { Text("Remarks") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    onClick = {
                        onUpdateStatus(complaintId, selectedStatus, remarks)
                        remarks = ""
                    },
                    enabled = !state.isLoading,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Save Status Update")
                }

                if (showAssignStaff && detail.status != ComplaintStatus.RESOLVED) {
                    HorizontalDivider()

                    var showAllStaff by remember { mutableStateOf(false) }
                    val catNeedle = detail.category.trim().lowercase()
                    val matchingStaff = if (showAllStaff) {
                        state.staffList
                    } else {
                        state.staffList.filter { staff ->
                            staff.department
                                .split(",")
                                .map { it.trim().lowercase() }
                                .any { it == catNeedle }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Assign Staff (${if (showAllStaff) "All" else detail.category})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        OutlinedButton(onClick = { showAllStaff = !showAllStaff }) {
                            Text(if (showAllStaff) detail.category else "Show All")
                        }
                    }
                    if (matchingStaff.isEmpty()) {
                        Text(
                            text = "No staff found for ${detail.category}.",
                            color = CampusColors.TextMuted,
                        )
                    } else {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            matchingStaff.forEach { staff ->
                                FilterChip(
                                    selected = detail.assignedStaff == staff.name,
                                    onClick = { onAssignStaff(complaintId, staff.name, staff.phone) },
                                    label = { Text("${staff.name} (${staff.department})") },
                                )
                            }
                        }
                    }
                }
            }
        }

        Text("Timeline", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        detail.updates.forEach { u ->
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = CampusColors.Surface)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    StatusBadge(u.status)
                    if (u.remarks.isNotBlank()) Text(u.remarks)
                    Text(u.updatedAt.take(16), style = MaterialTheme.typography.labelSmall, color = CampusColors.TextMuted)
                }
            }
        }
    }
}

@Composable
fun AdminReportsScreen(
    state: AppUiState,
    onLoad: () -> Unit,
) {
    LaunchedEffect(Unit) { onLoad() }
    val summary = state.reportSummary

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Reports", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

        if (state.isLoading && summary == null) {
            CircularProgressIndicator()
            return
        }
        if (summary == null) {
            Text(state.errorMessage ?: "No report data.", color = CampusColors.TextMuted)
            return
        }

        Card(colors = CardDefaults.cardColors(containerColor = CampusColors.Surface)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("By Category", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                val maxVal = (summary.byCategory.values.maxOrNull() ?: 1).coerceAtLeast(1)
                ComplaintCategory.entries.forEach { cat ->
                    val count = summary.byCategory[cat.displayName] ?: 0
                    val fraction = count.toFloat() / maxVal.toFloat()
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(cat.displayName, style = MaterialTheme.typography.bodyMedium)
                            Text(count.toString(), fontWeight = FontWeight.SemiBold)
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(CampusColors.Background),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fraction.coerceIn(0f, 1f))
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(CampusColors.Primary),
                            )
                        }
                    }
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = CampusColors.Surface)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Status Summary (Total: ${summary.total})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("Pending: ${summary.pending}", color = CampusColors.Pending, fontWeight = FontWeight.Medium)
                Text("In Progress: ${summary.inProgress}", color = CampusColors.InProgress, fontWeight = FontWeight.Medium)
                Text("Resolved: ${summary.resolved}", color = CampusColors.Resolved, fontWeight = FontWeight.Medium)
            }
        }
    }
}
