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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import app.adust.campus_care.domain.model.ApprovalStatus
import app.adust.campus_care.domain.model.ComplaintCategory
import app.adust.campus_care.domain.model.Role
import app.adust.campus_care.presentation.components.ComplaintCard
import app.adust.campus_care.presentation.components.DropdownOptionItem
import app.adust.campus_care.presentation.components.MessageBanner
import app.adust.campus_care.presentation.components.MultiSearchableDropdownField
import app.adust.campus_care.presentation.theme.CampusColors
import app.adust.campus_care.presentation.viewmodel.AppUiState

private enum class UserFilterTab { PENDING, STAFF, APPROVED, ALL }

@Composable
fun AdminUsersApprovalScreen(
    state: AppUiState,
    onLoad: () -> Unit,
    onUpdateApproval: (userId: String, status: ApprovalStatus) -> Unit,
    onCreateStaff: (name: String, email: String, phone: String, department: String, password: String, onDone: () -> Unit) -> Unit,
) {
    var filter by remember { mutableStateOf(UserFilterTab.ALL) }
    var showCreateForm by remember { mutableStateOf(false) }
    var staffName by remember { mutableStateOf("") }
    var staffEmail by remember { mutableStateOf("") }
    var staffPhone by remember { mutableStateOf("") }
    var staffDepts by remember { mutableStateOf<List<String>>(emptyList()) }
    var staffPassword by remember { mutableStateOf("") }

    val staffDeptOptions = state.departments
        .filter { it.type.equals("STAFF", ignoreCase = true) }
        .map { DropdownOptionItem(it.name, it.name, "Staff Department") }
        .ifEmpty {
            state.categories.map { DropdownOptionItem(it.name, it.name, "Category") }
                .ifEmpty { ComplaintCategory.entries.map { DropdownOptionItem(it.displayName, it.displayName) } }
        }

    LaunchedEffect(Unit) { onLoad() }

    val filtered = state.userAccounts
        .filter { it.role != Role.ADMIN }
        .filter {
            when (filter) {
                UserFilterTab.PENDING -> it.approvalStatus == ApprovalStatus.PENDING
                UserFilterTab.STAFF -> it.role == Role.STAFF
                UserFilterTab.APPROVED -> it.approvalStatus == ApprovalStatus.APPROVED
                UserFilterTab.ALL -> true
            }
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CampusColors.Background)
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Staff & Approvals",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = CampusColors.Primary,
            )
            Button(onClick = { showCreateForm = !showCreateForm }) {
                Text(if (showCreateForm) "Cancel" else "+ Staff")
            }
        }
        Spacer(Modifier.height(10.dp))

        if (showCreateForm) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Create Staff (Auto-Approved)", fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = staffName,
                        onValueChange = { staffName = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = staffEmail,
                        onValueChange = { staffEmail = it },
                        label = { Text("Email") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = staffPhone,
                        onValueChange = { staffPhone = it },
                        label = { Text("Phone") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    MultiSearchableDropdownField(
                        label = "Departments",
                        placeholder = "Select Staff Departments...",
                        values = staffDepts,
                        options = staffDeptOptions,
                        onChange = { staffDepts = it },
                    )
                    OutlinedTextField(
                        value = staffPassword,
                        onValueChange = { staffPassword = it },
                        label = { Text("Password (min 8 chars)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        onClick = {
                            onCreateStaff(staffName, staffEmail, staffPhone, staffDepts.joinToString(", "), staffPassword) {
                                staffName = ""
                                staffEmail = ""
                                staffPhone = ""
                                staffDepts = emptyList()
                                staffPassword = ""
                                showCreateForm = false
                                filter = UserFilterTab.STAFF
                            }
                        },
                        enabled = !state.isLoading && staffName.isNotBlank() && staffEmail.isNotBlank() && staffDepts.isNotEmpty() && staffPassword.length >= 8,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Create & Approve Staff")
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(
                selected = filter == UserFilterTab.ALL,
                onClick = { filter = UserFilterTab.ALL },
                label = { Text("All") },
            )
            FilterChip(
                selected = filter == UserFilterTab.PENDING,
                onClick = { filter = UserFilterTab.PENDING },
                label = { Text("Pending") },
            )
            FilterChip(
                selected = filter == UserFilterTab.STAFF,
                onClick = { filter = UserFilterTab.STAFF },
                label = { Text("Staff") },
            )
            FilterChip(
                selected = filter == UserFilterTab.APPROVED,
                onClick = { filter = UserFilterTab.APPROVED },
                label = { Text("Approved") },
            )
        }
        Spacer(Modifier.height(10.dp))

        state.errorMessage?.let {
            MessageBanner(it, isError = true)
            Spacer(Modifier.height(8.dp))
        }
        state.successMessage?.let {
            MessageBanner(it, isError = false)
            Spacer(Modifier.height(8.dp))
        }

        if (state.isLoading && state.userAccounts.isEmpty()) {
            CircularProgressIndicator()
        } else if (filtered.isEmpty()) {
            Text("No accounts in this category.", color = CampusColors.TextMuted)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filtered, key = { it.userId }) { user ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "${user.name} (${user.role.name})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = buildString {
                                    append(user.email)
                                    if (!user.studentId.isNullOrBlank()) append(" • ID: ${user.studentId}")
                                    if (user.phone.isNotBlank()) append(" • ${user.phone}")
                                    if (!user.department.isNullOrBlank()) append(" • ${user.department}")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = CampusColors.TextMuted,
                            )
                            Text(
                                text = "Status: ${user.approvalStatus.label}",
                                style = MaterialTheme.typography.labelMedium,
                                color = CampusColors.Primary,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (user.approvalStatus != ApprovalStatus.APPROVED) {
                                    Button(
                                        onClick = { onUpdateApproval(user.userId, ApprovalStatus.APPROVED) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                                    ) {
                                        Text("Approve")
                                    }
                                }
                                if (user.approvalStatus != ApprovalStatus.REJECTED) {
                                    OutlinedButton(
                                        onClick = { onUpdateApproval(user.userId, ApprovalStatus.REJECTED) },
                                    ) {
                                        Text("Reject", color = Color(0xFFDC2626))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StaffHomeScreen(
    state: AppUiState,
    onLoad: () -> Unit,
    onOpenSubmit: () -> Unit,
    onOpenDetail: (String) -> Unit,
) {
    var showMine by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { onLoad() }

    val items = if (showMine) state.myComplaints else state.assignedComplaints

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CampusColors.Background)
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "Staff Panel",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = CampusColors.Primary,
                )
                Text(
                    text = state.session?.name ?: "Staff",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CampusColors.TextMuted,
                )
            }
            Button(onClick = onOpenSubmit) {
                Text("+ Complaint")
            }
        }
        Spacer(Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = !showMine,
                onClick = { showMine = false },
                label = { Text("Assigned (${state.assignedComplaints.size})") },
            )
            FilterChip(
                selected = showMine,
                onClick = { showMine = true },
                label = { Text("My Submitted (${state.myComplaints.size})") },
            )
        }
        Spacer(Modifier.height(10.dp))

        state.errorMessage?.let {
            MessageBanner(it, isError = true)
            Spacer(Modifier.height(8.dp))
        }
        state.successMessage?.let {
            MessageBanner(it, isError = false)
            Spacer(Modifier.height(8.dp))
        }

        if (state.isLoading && items.isEmpty()) {
            CircularProgressIndicator()
        } else if (items.isEmpty()) {
            Text(
                text = if (showMine) "You haven't submitted any complaints yet." else "No complaints assigned to you yet.",
                color = CampusColors.TextMuted,
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(items, key = { it.complaintId }) { item ->
                    ComplaintCard(complaint = item, onClick = { onOpenDetail(item.complaintId) })
                }
            }
        }
    }
}
