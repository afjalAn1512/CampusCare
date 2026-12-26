package app.adust.campus_care.presentation.screens

import androidx.compose.foundation.background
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import app.adust.campus_care.domain.model.ApprovalStatus
import app.adust.campus_care.domain.model.Role
import app.adust.campus_care.presentation.components.DropdownOptionItem
import app.adust.campus_care.presentation.components.MessageBanner
import app.adust.campus_care.presentation.components.MultiSearchableDropdownField
import app.adust.campus_care.presentation.components.SearchableDropdownField
import app.adust.campus_care.presentation.theme.CampusColors
import app.adust.campus_care.presentation.viewmodel.AppUiState

private val LOCATION_TYPE_OPTIONS = listOf(
    DropdownOptionItem("CLASSROOM", "Classroom Dropdown", "Select from dynamic Classrooms"),
    DropdownOptionItem("WASHROOM", "Washroom (Male/Female + #)", "Select Gender & Washroom #"),
    DropdownOptionItem("LAB", "Lab Dropdown", "Select from dynamic Labs"),
    DropdownOptionItem("ELECTRICAL", "Electrical Dropdown", "Electrical / Room locations"),
    DropdownOptionItem("INTERNET", "Internet Dropdown", "Internet / Wi-Fi locations"),
    DropdownOptionItem("TEXT", "Custom Text Input", "Manual text entry"),
)

private val ROOM_TYPE_OPTIONS = listOf(
    DropdownOptionItem("CLASSROOM", "Classroom", "Lecture rooms & halls"),
    DropdownOptionItem("WASHROOM", "Washroom", "Male / Female washroom"),
    DropdownOptionItem("LAB", "Lab", "Computer & science labs"),
    DropdownOptionItem("ELECTRICAL", "Electrical", "Electrical panel / area"),
    DropdownOptionItem("INTERNET", "Internet", "Wi-Fi zone / floor"),
    DropdownOptionItem("OTHER", "Other", "General campus location"),
)

// ─── 1. Admin Categories (Add / Edit / Delete / List) ─────────────────────────

@Composable
fun AdminCategoriesScreen(
    state: AppUiState,
    onLoad: () -> Unit,
    onCreate: (name: String, locationType: String, onDone: () -> Unit) -> Unit,
    onUpdate: (id: String, name: String, locationType: String, onDone: () -> Unit) -> Unit,
    onDelete: (id: String) -> Unit,
) {
    var editingId by remember { mutableStateOf<String?>(null) }
    var name by remember { mutableStateOf("") }
    var locationType by remember { mutableStateOf("CLASSROOM") }

    LaunchedEffect(Unit) { onLoad() }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(CampusColors.Background).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            state.errorMessage?.let { MessageBanner(it, isError = true) }
            state.successMessage?.let { MessageBanner(it, isError = false) }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (editingId != null) "Edit Category" else "Add Category",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Category Name (e.g., Classroom, Washroom, Lab)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    SearchableDropdownField(
                        label = "Location Type",
                        placeholder = "Select Location Type",
                        value = locationType,
                        options = LOCATION_TYPE_OPTIONS,
                        onSelect = { locationType = it.value },
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                val id = editingId
                                if (id != null) {
                                    onUpdate(id, name, locationType) {
                                        editingId = null
                                        name = ""
                                    }
                                } else {
                                    onCreate(name, locationType) { name = "" }
                                }
                            },
                            enabled = !state.isLoading && name.isNotBlank(),
                        ) {
                            Text(if (editingId != null) "Update" else "+ Add")
                        }
                        if (editingId != null) {
                            OutlinedButton(onClick = { editingId = null; name = "" }) {
                                Text("Cancel")
                            }
                        }
                    }
                }
            }
        }

        if (state.categories.isEmpty()) {
            item { Text("No categories in Firebase yet.", color = CampusColors.TextMuted) }
        } else {
            items(state.categories, key = { it.categoryId }) { cat ->
                Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(cat.name, fontWeight = FontWeight.Bold)
                            Text("Type: ${cat.locationType}", style = MaterialTheme.typography.bodySmall, color = CampusColors.TextMuted)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(onClick = {
                                editingId = cat.categoryId
                                name = cat.name
                                locationType = cat.locationType
                            }) { Text("Edit") }
                            OutlinedButton(onClick = { onDelete(cat.categoryId) }) {
                                Text("Delete", color = Color(0xFFDC2626))
                            }
                        }
                    }
                }
            }
        }
    }
}

// ─── 2. Admin Rooms & Washrooms (Add / Edit / Delete / List) ──────────────────

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminRoomsScreen(
    state: AppUiState,
    onLoad: () -> Unit,
    onCreate: (type: String, name: String, building: String?, gender: String?, onDone: () -> Unit) -> Unit,
    onUpdate: (id: String, type: String, name: String, building: String?, gender: String?, onDone: () -> Unit) -> Unit,
    onDelete: (id: String) -> Unit,
) {
    var filterType by remember { mutableStateOf("") }
    var editingId by remember { mutableStateOf<String?>(null) }
    var type by remember { mutableStateOf("CLASSROOM") }
    var gender by remember { mutableStateOf("Male") }
    var name by remember { mutableStateOf("") }
    var building by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { onLoad() }

    val filtered = state.rooms.filter { filterType.isEmpty() || it.type == filterType }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(CampusColors.Background).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            state.errorMessage?.let { MessageBanner(it, isError = true) }
            state.successMessage?.let { MessageBanner(it, isError = false) }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (editingId != null) "Edit Location" else "Add Room / Lab / Washroom",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    SearchableDropdownField(
                        label = "Location Type",
                        placeholder = "Select Type",
                        value = type,
                        options = ROOM_TYPE_OPTIONS,
                        onSelect = { type = it.value },
                    )
                    if (type == "WASHROOM") {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf("Male", "Female").forEach { g ->
                                FilterChip(
                                    selected = gender == g,
                                    onClick = { gender = g },
                                    label = { Text(g) },
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(if (type == "WASHROOM") "Washroom Number (e.g. #1)" else "Room / Lab Name (e.g. Room 301)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = building,
                        onValueChange = { building = it },
                        label = { Text("Building / Floor (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                val id = editingId
                                val g = if (type == "WASHROOM") gender else null
                                if (id != null) {
                                    onUpdate(id, type, name, building.ifBlank { null }, g) {
                                        editingId = null; name = ""; building = ""
                                    }
                                } else {
                                    onCreate(type, name, building.ifBlank { null }, g) {
                                        name = ""; building = ""
                                    }
                                }
                            },
                            enabled = !state.isLoading && name.isNotBlank(),
                        ) {
                            Text(if (editingId != null) "Update" else "+ Add")
                        }
                        if (editingId != null) {
                            OutlinedButton(onClick = { editingId = null; name = ""; building = "" }) {
                                Text("Cancel")
                            }
                        }
                    }
                }
            }
        }

        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("" to "All", "CLASSROOM" to "Classroom", "WASHROOM" to "Washroom", "LAB" to "Lab", "ELECTRICAL" to "Electrical", "INTERNET" to "Internet").forEach { (k, label) ->
                    FilterChip(
                        selected = filterType == k,
                        onClick = { filterType = k },
                        label = { Text(label) },
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item { Text("No locations found.", color = CampusColors.TextMuted) }
        } else {
            items(filtered, key = { it.roomId }) { room ->
                Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(room.name, fontWeight = FontWeight.Bold)
                            Text(
                                text = listOfNotNull(room.type, room.gender, room.building).joinToString(" • "),
                                style = MaterialTheme.typography.bodySmall,
                                color = CampusColors.TextMuted,
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(onClick = {
                                editingId = room.roomId
                                type = room.type
                                name = room.name
                                building = room.building ?: ""
                                gender = room.gender ?: "Male"
                            }) { Text("Edit") }
                            OutlinedButton(onClick = { onDelete(room.roomId) }) {
                                Text("Delete", color = Color(0xFFDC2626))
                            }
                        }
                    }
                }
            }
        }
    }
}

// ─── 3. Admin Departments (Add / Edit / Delete / List) ────────────────────────

@Composable
fun AdminDepartmentsScreen(
    state: AppUiState,
    onLoad: () -> Unit,
    onCreate: (name: String, type: String, onDone: () -> Unit) -> Unit,
    onUpdate: (id: String, name: String, type: String, onDone: () -> Unit) -> Unit,
    onDelete: (id: String) -> Unit,
) {
    var filter by remember { mutableStateOf("") }
    var editingId by remember { mutableStateOf<String?>(null) }
    var type by remember { mutableStateOf("STUDENT") }
    var name by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { onLoad() }

    val filtered = state.departments.filter { filter.isEmpty() || it.type == filter }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(CampusColors.Background).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            state.errorMessage?.let { MessageBanner(it, isError = true) }
            state.successMessage?.let { MessageBanner(it, isError = false) }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (editingId != null) "Edit Department" else "Add Department",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = type == "STUDENT", onClick = { type = "STUDENT" }, label = { Text("Student") })
                        FilterChip(selected = type == "STAFF", onClick = { type = "STAFF" }, label = { Text("Staff") })
                    }
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Department Name (e.g., CSE, Electrical)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                val id = editingId
                                if (id != null) {
                                    onUpdate(id, name, type) { editingId = null; name = "" }
                                } else {
                                    onCreate(name, type) { name = "" }
                                }
                            },
                            enabled = !state.isLoading && name.isNotBlank(),
                        ) { Text(if (editingId != null) "Update" else "+ Add") }
                        if (editingId != null) {
                            OutlinedButton(onClick = { editingId = null; name = "" }) { Text("Cancel") }
                        }
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("" to "All", "STUDENT" to "Student", "STAFF" to "Staff").forEach { (k, label) ->
                    FilterChip(selected = filter == k, onClick = { filter = k }, label = { Text(label) })
                }
            }
        }

        if (filtered.isEmpty()) {
            item { Text("No departments found.", color = CampusColors.TextMuted) }
        } else {
            items(filtered, key = { it.departmentId }) { dept ->
                Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(dept.name, fontWeight = FontWeight.Bold)
                            Text(dept.type, style = MaterialTheme.typography.bodySmall, color = CampusColors.Primary)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(onClick = {
                                editingId = dept.departmentId
                                name = dept.name
                                type = dept.type
                            }) { Text("Edit") }
                            OutlinedButton(onClick = { onDelete(dept.departmentId) }) {
                                Text("Delete", color = Color(0xFFDC2626))
                            }
                        }
                    }
                }
            }
        }
    }
}

// ─── 4. Admin Students (Add / Edit / Delete / Approve / List) ─────────────────

@Composable
fun AdminStudentsScreen(
    state: AppUiState,
    onLoad: () -> Unit,
    onCreate: (name: String, email: String, phone: String, studentId: String, department: String, password: String, onDone: () -> Unit) -> Unit,
    onUpdate: (userId: String, name: String, phone: String, studentId: String, department: String, onDone: () -> Unit) -> Unit,
    onUpdateApproval: (userId: String, status: ApprovalStatus) -> Unit,
    onDelete: (userId: String) -> Unit,
) {
    var search by remember { mutableStateOf("") }
    var showForm by remember { mutableStateOf(false) }
    var editingUserId by remember { mutableStateOf<String?>(null) }
    var name by remember { mutableStateOf("") }
    var studentId by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { onLoad() }

    val studentDeptOptions = state.departments
        .filter { it.type.equals("STUDENT", ignoreCase = true) }
        .map { DropdownOptionItem(it.name, it.name, "Student Department") }

    val students = state.userAccounts
        .filter { it.role == Role.STUDENT }
        .filter { s ->
            val q = search.trim().lowercase()
            q.isEmpty() ||
                s.name.lowercase().contains(q) ||
                (s.studentId?.lowercase()?.contains(q) == true) ||
                s.email.lowercase().contains(q) ||
                (s.department?.lowercase()?.contains(q) == true)
        }

    fun resetForm() {
        editingUserId = null; name = ""; studentId = ""; department = ""; email = ""; phone = ""; password = ""; showForm = false
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(CampusColors.Background).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Students (${students.size})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Button(onClick = { if (showForm) resetForm() else { editingUserId = null; showForm = true } }) {
                    Text(if (showForm) "Cancel" else "+ Student")
                }
            }
        }

        item {
            state.errorMessage?.let { MessageBanner(it, isError = true) }
            state.successMessage?.let { MessageBanner(it, isError = false) }
        }

        if (showForm) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(if (editingUserId != null) "Edit Student" else "Add Student (Auto-Approved)", fontWeight = FontWeight.Bold)
                        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = studentId, onValueChange = { studentId = it }, label = { Text("Student ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        SearchableDropdownField(
                            label = "Department",
                            placeholder = "Select Student Department...",
                            value = department,
                            options = studentDeptOptions,
                            onSelect = { department = it.value },
                            emptyText = "Add student departments in Departments menu.",
                        )
                        if (editingUserId == null) {
                            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        }
                        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        if (editingUserId == null) {
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text("Password (min 8 chars)") },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        Button(
                            onClick = {
                                val id = editingUserId
                                if (id != null) {
                                    onUpdate(id, name, phone, studentId, department) { resetForm() }
                                } else {
                                    onCreate(name, email, phone, studentId, department, password) { resetForm() }
                                }
                            },
                            enabled = !state.isLoading && name.isNotBlank() && studentId.isNotBlank() &&
                                (editingUserId != null || (email.isNotBlank() && password.length >= 8)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(if (editingUserId != null) "Update Student" else "Create Student")
                        }
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                label = { Text("Search students by name, ID, dept...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (state.isLoading && students.isEmpty()) {
            item { CircularProgressIndicator() }
        } else if (students.isEmpty()) {
            item { Text("No students found.", color = CampusColors.TextMuted) }
        } else {
            items(students, key = { it.userId }) { s ->
                Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(s.name.ifBlank { s.email }, fontWeight = FontWeight.Bold)
                        Text(
                            text = buildString {
                                if (!s.studentId.isNullOrBlank()) append("ID: ${s.studentId} • ")
                                if (!s.department.isNullOrBlank()) append("${s.department} • ")
                                append(s.email)
                                if (s.phone.isNotBlank()) append(" • ${s.phone}")
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = CampusColors.TextMuted,
                        )
                        Text("Status: ${s.approvalStatus.label}", style = MaterialTheme.typography.labelMedium, color = CampusColors.Primary)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (s.approvalStatus != ApprovalStatus.APPROVED) {
                                Button(
                                    onClick = { onUpdateApproval(s.userId, ApprovalStatus.APPROVED) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                                ) { Text("Approve") }
                            }
                            OutlinedButton(onClick = {
                                editingUserId = s.userId
                                name = s.name
                                studentId = s.studentId ?: ""
                                department = s.department ?: ""
                                email = s.email
                                phone = s.phone
                                showForm = true
                            }) { Text("Edit") }
                            OutlinedButton(onClick = { onDelete(s.userId) }) {
                                Text("Delete", color = Color(0xFFDC2626))
                            }
                        }
                    }
                }
            }
        }
    }
}

// ─── 5. Admin Staff (Add / Edit / Delete / List) ──────────────────────────────

@Composable
fun AdminStaffScreen(
    state: AppUiState,
    onLoad: () -> Unit,
    onCreate: (name: String, email: String, phone: String, department: String, password: String, onDone: () -> Unit) -> Unit,
    onUpdate: (userId: String, name: String, email: String, phone: String, department: String, onDone: () -> Unit) -> Unit,
    onDelete: (userId: String) -> Unit,
) {
    var showForm by remember { mutableStateOf(false) }
    var editingUserId by remember { mutableStateOf<String?>(null) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var selectedDepts by remember { mutableStateOf<List<String>>(emptyList()) }
    var password by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { onLoad() }

    val deptOptions = state.departments
        .filter { it.type.equals("STAFF", ignoreCase = true) }
        .map { DropdownOptionItem(it.name, it.name, "Staff Department") }
        .ifEmpty { state.categories.map { DropdownOptionItem(it.name, it.name, "Category") } }

    val staffAccounts = state.userAccounts.filter { it.role == Role.STAFF }

    fun resetForm() {
        editingUserId = null; name = ""; email = ""; phone = ""; selectedDepts = emptyList(); password = ""; showForm = false
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(CampusColors.Background).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Staff (${staffAccounts.size})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Button(onClick = { if (showForm) resetForm() else { editingUserId = null; showForm = true } }) {
                    Text(if (showForm) "Cancel" else "+ Staff")
                }
            }
        }

        item {
            state.errorMessage?.let { MessageBanner(it, isError = true) }
            state.successMessage?.let { MessageBanner(it, isError = false) }
        }

        if (showForm) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(if (editingUserId != null) "Edit Staff" else "Create Staff (Auto-Approved)", fontWeight = FontWeight.Bold)
                        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        if (editingUserId == null) {
                            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        }
                        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        MultiSearchableDropdownField(
                            label = "Departments",
                            placeholder = "Select Staff Departments...",
                            values = selectedDepts,
                            options = deptOptions,
                            onChange = { selectedDepts = it },
                        )
                        if (editingUserId == null) {
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text("Password (min 8 chars)") },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        Button(
                            onClick = {
                                val id = editingUserId
                                val joined = selectedDepts.joinToString(", ")
                                if (id != null) {
                                    onUpdate(id, name, email, phone, joined) { resetForm() }
                                } else {
                                    onCreate(name, email, phone, joined, password) { resetForm() }
                                }
                            },
                            enabled = !state.isLoading && name.isNotBlank() && selectedDepts.isNotEmpty() &&
                                (editingUserId != null || (email.isNotBlank() && password.length >= 8)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(if (editingUserId != null) "Update Staff" else "Create Staff")
                        }
                    }
                }
            }
        }

        if (staffAccounts.isEmpty()) {
            item { Text("No staff added in Firebase yet.", color = CampusColors.TextMuted) }
        } else {
            items(staffAccounts, key = { it.userId }) { s ->
                Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(s.name.ifBlank { s.email }, fontWeight = FontWeight.Bold)
                        Text(
                            text = buildString {
                                if (!s.department.isNullOrBlank()) append("${s.department} • ")
                                append(s.email)
                                if (s.phone.isNotBlank()) append(" • ${s.phone}")
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = CampusColors.TextMuted,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(onClick = {
                                editingUserId = s.userId
                                name = s.name
                                email = s.email
                                phone = s.phone
                                selectedDepts = (s.department ?: "").split(",").map { it.trim() }.filter { it.isNotEmpty() }
                                showForm = true
                            }) { Text("Edit") }
                            OutlinedButton(onClick = { onDelete(s.userId) }) {
                                Text("Delete", color = Color(0xFFDC2626))
                            }
                        }
                    }
                }
            }
        }
    }
}
