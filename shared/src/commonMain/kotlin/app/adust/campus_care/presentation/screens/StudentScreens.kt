package app.adust.campus_care.presentation.screens

import androidx.compose.foundation.layout.Arrangement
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
import app.adust.campus_care.data.local.PickedImage
import app.adust.campus_care.data.local.launchImagePicker
import app.adust.campus_care.domain.model.ComplaintCategory
import app.adust.campus_care.domain.model.ComplaintStatus
import app.adust.campus_care.presentation.components.ComplaintCard
import app.adust.campus_care.presentation.components.DropdownOptionItem
import app.adust.campus_care.presentation.components.MessageBanner
import app.adust.campus_care.presentation.components.SearchableDropdownField
import app.adust.campus_care.presentation.components.StatusBadge
import app.adust.campus_care.presentation.theme.CampusColors
import app.adust.campus_care.presentation.viewmodel.AppUiState
import coil3.compose.AsyncImage

@Composable
fun StudentHomeScreen(
    state: AppUiState,
    onLoad: () -> Unit,
    onOpenSubmit: () -> Unit,
    onOpenDetail: (String) -> Unit,
) {
    LaunchedEffect(Unit) { onLoad() }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = "Welcome, ${state.session?.name ?: "Student"}",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onOpenSubmit,
                modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
                Text("+ Submit Complaint")
            }
        }

        state.errorMessage?.let { msg ->
            item { MessageBanner(msg, isError = true) }
        }
        state.successMessage?.let { msg ->
            item { MessageBanner(msg, isError = false) }
        }

        item {
            Text(
                text = "Recent Complaints",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }

        if (state.isLoading && state.myComplaints.isEmpty()) {
            item { CircularProgressIndicator() }
        } else if (state.myComplaints.isEmpty()) {
            item {
                Text(
                    text = "You have not submitted any complaints yet.",
                    color = CampusColors.TextMuted,
                )
            }
        } else {
            items(state.myComplaints.take(5), key = { it.complaintId }) { complaint ->
                ComplaintCard(complaint = complaint, onClick = { onOpenDetail(complaint.complaintId) })
            }
        }
    }
}

@Composable
fun SubmitComplaintScreen(
    state: AppUiState,
    onLoadCatalog: () -> Unit = {},
    onPickImage: (PickedImage) -> Unit,
    onSubmit: (category: String, title: String, description: String, location: String) -> Unit,
    onBack: () -> Unit,
) {
    var selectedCategory by remember { mutableStateOf("") }
    var washroomGender by remember { mutableStateOf("Male") }
    var roomNumber by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { onLoadCatalog() }

    val categoryOptions = state.categories.map {
        DropdownOptionItem(value = it.name, label = it.name, subtitle = it.locationType)
    }
    val selectedCatObj = state.categories.firstOrNull { it.name.equals(selectedCategory, ignoreCase = true) }
    val locationType = selectedCatObj?.locationType ?: when {
        selectedCategory.contains("washroom", ignoreCase = true) -> "WASHROOM"
        selectedCategory.contains("lab", ignoreCase = true) -> "LAB"
        selectedCategory.contains("electrical", ignoreCase = true) -> "ELECTRICAL"
        selectedCategory.contains("internet", ignoreCase = true) -> "INTERNET"
        selectedCategory.contains("classroom", ignoreCase = true) -> "CLASSROOM"
        else -> "TEXT"
    }

    val roomOptions = if (locationType == "WASHROOM") {
        state.rooms
            .filter { it.type == "WASHROOM" && (it.gender ?: "Male").equals(washroomGender, ignoreCase = true) }
            .map { r ->
                val formatted = "Washroom ($washroomGender) ${r.name}${if (!r.building.isNullOrBlank()) " - ${r.building}" else ""}"
                DropdownOptionItem(
                    value = formatted,
                    label = r.name,
                    subtitle = "$washroomGender${if (!r.building.isNullOrBlank()) " • ${r.building}" else ""}",
                )
            }
    } else {
        val typed = state.rooms.filter { it.type.equals(locationType, ignoreCase = true) }
        val pool = if (typed.isNotEmpty()) typed else state.rooms.filter { it.type != "WASHROOM" }
        pool.map { r ->
            val formatted = if (!r.building.isNullOrBlank()) "${r.name} (${r.building})" else r.name
            DropdownOptionItem(
                value = formatted,
                label = r.name,
                subtitle = listOfNotNull(r.type, r.building).joinToString(" • "),
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Submit Complaint",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )

        state.errorMessage?.let { MessageBanner(it, isError = true) }

        SearchableDropdownField(
            label = "Category",
            placeholder = "Select Category...",
            value = selectedCategory,
            options = categoryOptions,
            onSelect = {
                selectedCategory = it.value
                roomNumber = ""
            },
            emptyText = "No categories in Firebase yet.",
        )

        if (locationType == "WASHROOM") {
            Text("Washroom Gender", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("Male", "Female").forEach { g ->
                    FilterChip(
                        selected = washroomGender == g,
                        onClick = {
                            washroomGender = g
                            roomNumber = ""
                        },
                        label = { Text(g) },
                    )
                }
            }
            if (roomOptions.isNotEmpty()) {
                SearchableDropdownField(
                    label = "$washroomGender Washroom Number",
                    placeholder = "Select Washroom Number...",
                    value = roomNumber,
                    options = roomOptions,
                    onSelect = { roomNumber = it.value },
                    emptyText = "No $washroomGender washrooms added yet.",
                )
            } else {
                OutlinedTextField(
                    value = roomNumber,
                    onValueChange = { roomNumber = it },
                    label = { Text("$washroomGender Washroom Number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        } else if (locationType != "TEXT" && roomOptions.isNotEmpty()) {
            SearchableDropdownField(
                label = if (locationType == "CLASSROOM") "Classroom / Room" else "Location / Room",
                placeholder = "Select Room / Location...",
                value = roomNumber,
                options = roomOptions,
                onSelect = { roomNumber = it.value },
                emptyText = "No rooms found.",
            )
        } else {
            OutlinedTextField(
                value = roomNumber,
                onValueChange = { roomNumber = it },
                label = { Text("Room Number / Location (e.g. 301)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Title (e.g. Fan not working)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedButton(
            onClick = {
                launchImagePicker { picked ->
                    if (picked != null) onPickImage(picked)
                }
            },
            enabled = !state.isUploadingImage,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                when {
                    state.isUploadingImage -> "Uploading image..."
                    state.uploadedImageUrl != null -> "Change Photo (Uploaded)"
                    else -> "Upload Photo (Optional, max 5 MB)"
                },
            )
        }

        state.uploadedImageUrl?.let { url ->
            AsyncImage(
                model = url,
                contentDescription = "Uploaded complaint photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(10.dp)),
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) {
                Text("Cancel")
            }
            Button(
                onClick = { onSubmit(selectedCategory, title, description, roomNumber) },
                enabled = !state.isLoading && !state.isUploadingImage,
                modifier = Modifier.weight(1f),
            ) {
                Text(if (state.isLoading) "Submitting..." else "Submit")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MyComplaintsScreen(
    state: AppUiState,
    onFilterChange: (ComplaintStatus?) -> Unit,
    onOpenDetail: (String) -> Unit,
) {
    var selectedStatus by remember { mutableStateOf<ComplaintStatus?>(null) }

    LaunchedEffect(selectedStatus) {
        onFilterChange(selectedStatus)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("My Complaints", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
        }

        if (state.isLoading) {
            item { CircularProgressIndicator() }
        } else if (state.myComplaints.isEmpty()) {
            item { Text("No complaints found.", color = CampusColors.TextMuted) }
        } else {
            items(state.myComplaints, key = { it.complaintId }) { complaint ->
                ComplaintCard(complaint = complaint, onClick = { onOpenDetail(complaint.complaintId) })
            }
        }
    }
}

@Composable
fun ComplaintDetailScreen(
    complaintId: String,
    state: AppUiState,
    onLoad: (String) -> Unit,
    onBack: () -> Unit,
) {
    LaunchedEffect(complaintId) { onLoad(complaintId) }

    val detail = state.selectedDetail
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedButton(onClick = onBack) { Text("← Back") }

        if (state.isLoading && detail == null) {
            CircularProgressIndicator()
            return
        }

        if (detail == null) {
            Text(state.errorMessage ?: "Complaint not found.", color = CampusColors.Error)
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
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(12.dp)),
            )
        }

        Card(colors = CardDefaults.cardColors(containerColor = CampusColors.Surface)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Category: ${detail.category}", style = MaterialTheme.typography.bodyMedium)
                Text("Room / Location: ${detail.location}", style = MaterialTheme.typography.bodyMedium)
                detail.assignedStaff?.let {
                    Text("Assigned Staff: $it", style = MaterialTheme.typography.bodyMedium)
                }
                Spacer(Modifier.height(4.dp))
                Text(detail.description, style = MaterialTheme.typography.bodyMedium)
            }
        }

        Text("Status Timeline", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        if (detail.updates.isEmpty()) {
            Text("Submitted — awaiting admin review.", color = CampusColors.TextMuted)
        } else {
            detail.updates.forEach { update ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CampusColors.Surface),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        StatusBadge(update.status)
                        if (update.remarks.isNotBlank()) {
                            Text(update.remarks, style = MaterialTheme.typography.bodyMedium)
                        }
                        Text(update.updatedAt.take(16), style = MaterialTheme.typography.labelSmall, color = CampusColors.TextMuted)
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsScreen(
    state: AppUiState,
    onLoad: () -> Unit,
    onOpenDetail: (String) -> Unit,
) {
    LaunchedEffect(Unit) { onLoad() }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text("Notifications", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
        if (state.isLoading && state.notifications.isEmpty()) {
            item { CircularProgressIndicator() }
        } else if (state.notifications.isEmpty()) {
            item {
                Text("No notifications yet.", color = CampusColors.TextMuted)
            }
        } else {
            items(state.notifications, key = { it.notificationId }) { n ->
                Card(
                    onClick = { if (n.complaintId.isNotBlank()) onOpenDetail(n.complaintId) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CampusColors.Surface),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = n.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = CampusColors.Primary,
                                modifier = Modifier.weight(1f),
                            )
                            n.status?.let { raw ->
                                ComplaintStatus.entries.firstOrNull { it.name == raw }?.let { st ->
                                    StatusBadge(st)
                                }
                            }
                        }
                        if (!n.location.isNullOrBlank()) {
                            Text(
                                text = "Location: ${n.location}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = CampusColors.TextPrimary,
                            )
                        }
                        Text(
                            text = n.message,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = n.createdAt.take(16).replace("T", " "),
                            style = MaterialTheme.typography.labelSmall,
                            color = CampusColors.TextMuted,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(
    state: AppUiState,
    onLogout: () -> Unit,
) {
    val session = state.session
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Profile", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CampusColors.Surface),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Name: ${session?.name ?: "-"}", style = MaterialTheme.typography.bodyLarge)
                Text("Email: ${session?.email ?: "-"}", style = MaterialTheme.typography.bodyMedium)
                Text("Role: ${session?.role?.name ?: "-"}", style = MaterialTheme.typography.bodyMedium, color = CampusColors.Primary)
            }
        }
        Button(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
            Text("Logout")
        }
    }
}
