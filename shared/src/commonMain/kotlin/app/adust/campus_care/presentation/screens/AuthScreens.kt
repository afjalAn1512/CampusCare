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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import app.adust.campus_care.domain.model.Role
import app.adust.campus_care.presentation.components.DropdownOptionItem
import app.adust.campus_care.presentation.components.MessageBanner
import app.adust.campus_care.presentation.components.MultiSearchableDropdownField
import app.adust.campus_care.presentation.components.SearchableDropdownField
import app.adust.campus_care.presentation.theme.CampusColors
import app.adust.campus_care.presentation.viewmodel.AppUiState
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(800)
        onFinished()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CampusColors.Primary),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "CampusCare",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
            )
            Text(
                text = "Campus Complaint Management",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f),
            )
        }
    }
}

@Composable
fun LoginScreen(
    state: AppUiState,
    onLogin: (String, String) -> Unit,
    onNavigateToRegister: () -> Unit,
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CampusColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "CampusCare",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = CampusColors.Primary,
        )
        Text(
            text = "Sign in to continue",
            style = MaterialTheme.typography.bodyMedium,
            color = CampusColors.TextMuted,
        )
        Spacer(Modifier.height(24.dp))

        state.errorMessage?.let {
            MessageBanner(it, isError = true)
            Spacer(Modifier.height(12.dp))
        }
        state.successMessage?.let {
            MessageBanner(it, isError = false)
            Spacer(Modifier.height(12.dp))
        }

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(20.dp))

        Button(
            onClick = { onLogin(email, password) },
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp)
            } else {
                Text("Login")
            }
        }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onNavigateToRegister) {
            Text("Don't have an account? Register")
        }
    }
}

@Composable
fun RegisterScreen(
    state: AppUiState,
    onLoadDepartments: () -> Unit = {},
    onRegister: (
        name: String,
        email: String,
        phone: String,
        password: String,
        role: Role,
        studentId: String?,
        department: String?,
    ) -> Unit,
    onNavigateToLogin: () -> Unit,
) {
    var selectedRole by remember { mutableStateOf(Role.STUDENT) }
    var studentId by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("") }
    var staffDepartments by remember { mutableStateOf<List<String>>(emptyList()) }
    var localError by remember { mutableStateOf<String?>(null) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { onLoadDepartments() }

    val roleKey = if (selectedRole == Role.STUDENT) "STUDENT" else "STAFF"
    val departmentOptions = state.departments
        .filter { it.type.equals(roleKey, ignoreCase = true) }
        .map {
            DropdownOptionItem(
                value = it.name,
                label = it.name,
                subtitle = if (selectedRole == Role.STUDENT) "Student Department" else "Staff Department",
            )
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CampusColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Create Account",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = CampusColors.Primary,
        )
        Text(
            text = "Admin approval is required before login",
            style = MaterialTheme.typography.bodySmall,
            color = CampusColors.TextMuted,
        )
        Spacer(Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FilterChip(
                selected = selectedRole == Role.STUDENT,
                onClick = {
                    selectedRole = Role.STUDENT
                    department = ""
                    staffDepartments = emptyList()
                },
                label = { Text("Student") },
            )
            FilterChip(
                selected = selectedRole == Role.STAFF,
                onClick = {
                    selectedRole = Role.STAFF
                    department = ""
                    staffDepartments = emptyList()
                },
                label = { Text("Staff") },
            )
        }
        Spacer(Modifier.height(12.dp))

        (localError ?: state.errorMessage)?.let {
            MessageBanner(it, isError = true)
            Spacer(Modifier.height(12.dp))
        }

        if (selectedRole == Role.STUDENT) {
            OutlinedTextField(
                value = studentId,
                onValueChange = {
                    studentId = it
                    localError = null
                },
                label = { Text("Student ID") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(12.dp))
        }

        if (selectedRole == Role.STAFF) {
            MultiSearchableDropdownField(
                label = "Departments (Select one or more)",
                placeholder = "Select Staff Departments...",
                values = staffDepartments,
                options = departmentOptions,
                onChange = {
                    staffDepartments = it
                    localError = null
                },
                emptyText = "No staff departments in Firebase yet.",
            )
        } else {
            SearchableDropdownField(
                label = "Department",
                placeholder = "Select Department...",
                value = department,
                options = departmentOptions,
                onSelect = {
                    department = it.value
                    localError = null
                },
                emptyText = "No student departments in Firebase yet.",
            )
        }
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Full Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Phone Number") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password (min 8 chars)") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(20.dp))

        Button(
            onClick = {
                if (selectedRole == Role.STUDENT && studentId.isBlank()) {
                    localError = "Student ID is required"
                    return@Button
                }
                if (selectedRole == Role.STAFF && staffDepartments.isEmpty()) {
                    localError = "Select at least one department"
                    return@Button
                }
                localError = null
                onRegister(
                    name,
                    email,
                    phone,
                    password,
                    selectedRole,
                    if (selectedRole == Role.STUDENT) studentId.trim() else null,
                    if (selectedRole == Role.STAFF) staffDepartments.joinToString(", ") else department,
                )
            },
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp)
            } else {
                Text("Register (${if (selectedRole == Role.STAFF) "Staff" else "Student"})")
            }
        }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onNavigateToLogin) {
            Text("Already approved? Login")
        }
    }
}
