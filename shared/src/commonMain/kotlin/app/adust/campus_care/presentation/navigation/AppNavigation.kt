package app.adust.campus_care.presentation.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import app.adust.campus_care.domain.model.Role
import app.adust.campus_care.presentation.screens.AdminAllComplaintsScreen
import app.adust.campus_care.presentation.screens.AdminDashboardScreen
import app.adust.campus_care.presentation.screens.AdminManageComplaintScreen
import app.adust.campus_care.presentation.screens.AdminReportsScreen
import app.adust.campus_care.presentation.screens.ComplaintDetailScreen
import app.adust.campus_care.presentation.screens.LoginScreen
import app.adust.campus_care.presentation.screens.MyComplaintsScreen
import app.adust.campus_care.presentation.screens.NotificationsScreen
import app.adust.campus_care.presentation.screens.ProfileScreen
import app.adust.campus_care.presentation.screens.RegisterScreen
import app.adust.campus_care.presentation.screens.SplashScreen
import app.adust.campus_care.presentation.screens.StudentHomeScreen
import app.adust.campus_care.presentation.screens.SubmitComplaintScreen
import app.adust.campus_care.presentation.viewmodel.CampusCareViewModel

sealed interface AppRoute {
    data object Splash : AppRoute
    data object Login : AppRoute
    data object Register : AppRoute

    // Student routes
    data object StudentHome : AppRoute
    data object SubmitComplaint : AppRoute
    data object MyComplaints : AppRoute
    data class StudentDetail(val id: String) : AppRoute
    data object Notifications : AppRoute
    data object StudentProfile : AppRoute

    // Admin routes
    data object AdminDashboard : AppRoute
    data object AdminComplaints : AppRoute
    data class AdminManage(val id: String) : AppRoute
    data object AdminReports : AppRoute
    data object AdminProfile : AppRoute
}

@Composable
fun AppNavigation(viewModel: CampusCareViewModel) {
    val state by viewModel.state.collectAsState()
    var route by remember { mutableStateOf<AppRoute>(AppRoute.Splash) }

    val showStudentBar = route is AppRoute.StudentHome ||
        route is AppRoute.MyComplaints ||
        route is AppRoute.Notifications ||
        route is AppRoute.StudentProfile

    val showAdminBar = route is AppRoute.AdminDashboard ||
        route is AppRoute.AdminComplaints ||
        route is AppRoute.AdminReports ||
        route is AppRoute.AdminProfile

    Scaffold(
        bottomBar = {
            when {
                showStudentBar -> {
                    NavigationBar {
                        NavigationBarItem(
                            selected = route is AppRoute.StudentHome,
                            onClick = { viewModel.clearMessages(); route = AppRoute.StudentHome },
                            icon = { Text("🏠") },
                            label = { Text("Home") },
                        )
                        NavigationBarItem(
                            selected = route is AppRoute.MyComplaints,
                            onClick = { viewModel.clearMessages(); route = AppRoute.MyComplaints },
                            icon = { Text("📋") },
                            label = { Text("Complaints") },
                        )
                        NavigationBarItem(
                            selected = route is AppRoute.Notifications,
                            onClick = { viewModel.clearMessages(); route = AppRoute.Notifications },
                            icon = { Text("🔔") },
                            label = { Text("Alerts") },
                        )
                        NavigationBarItem(
                            selected = route is AppRoute.StudentProfile,
                            onClick = { viewModel.clearMessages(); route = AppRoute.StudentProfile },
                            icon = { Text("👤") },
                            label = { Text("Profile") },
                        )
                    }
                }
                showAdminBar -> {
                    NavigationBar {
                        NavigationBarItem(
                            selected = route is AppRoute.AdminDashboard,
                            onClick = { viewModel.clearMessages(); route = AppRoute.AdminDashboard },
                            icon = { Text("📊") },
                            label = { Text("Dashboard") },
                        )
                        NavigationBarItem(
                            selected = route is AppRoute.AdminComplaints,
                            onClick = { viewModel.clearMessages(); route = AppRoute.AdminComplaints },
                            icon = { Text("📋") },
                            label = { Text("Complaints") },
                        )
                        NavigationBarItem(
                            selected = route is AppRoute.AdminReports,
                            onClick = { viewModel.clearMessages(); route = AppRoute.AdminReports },
                            icon = { Text("📈") },
                            label = { Text("Reports") },
                        )
                        NavigationBarItem(
                            selected = route is AppRoute.AdminProfile,
                            onClick = { viewModel.clearMessages(); route = AppRoute.AdminProfile },
                            icon = { Text("👤") },
                            label = { Text("Profile") },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (val current = route) {
                AppRoute.Splash -> SplashScreen(
                    onFinished = {
                        route = when (state.session?.role) {
                            Role.ADMIN -> AppRoute.AdminDashboard
                            Role.STUDENT -> AppRoute.StudentHome
                            null -> AppRoute.Login
                        }
                    },
                )

                AppRoute.Login -> LoginScreen(
                    state = state,
                    onLogin = { email, password ->
                        viewModel.login(email, password) { role ->
                            route = if (role == Role.ADMIN) AppRoute.AdminDashboard else AppRoute.StudentHome
                        }
                    },
                    onNavigateToRegister = {
                        viewModel.clearMessages()
                        route = AppRoute.Register
                    },
                )

                AppRoute.Register -> RegisterScreen(
                    state = state,
                    onRegister = { name, email, phone, password ->
                        viewModel.register(name, email, phone, password) {
                            route = AppRoute.Login
                        }
                    },
                    onNavigateToLogin = {
                        viewModel.clearMessages()
                        route = AppRoute.Login
                    },
                )

                AppRoute.StudentHome -> StudentHomeScreen(
                    state = state,
                    onLoad = { viewModel.loadMyComplaints() },
                    onOpenSubmit = {
                        viewModel.clearMessages()
                        viewModel.clearUploadedImage()
                        route = AppRoute.SubmitComplaint
                    },
                    onOpenDetail = { id -> route = AppRoute.StudentDetail(id) },
                )

                AppRoute.SubmitComplaint -> SubmitComplaintScreen(
                    state = state,
                    onPickImage = { picked -> viewModel.uploadImage(picked) },
                    onSubmit = { cat, title, desc, loc ->
                        viewModel.submitComplaint(cat, title, desc, loc) {
                            route = AppRoute.StudentHome
                        }
                    },
                    onBack = { route = AppRoute.StudentHome },
                )

                AppRoute.MyComplaints -> MyComplaintsScreen(
                    state = state,
                    onFilterChange = { st -> viewModel.loadMyComplaints(st) },
                    onOpenDetail = { id -> route = AppRoute.StudentDetail(id) },
                )

                is AppRoute.StudentDetail -> ComplaintDetailScreen(
                    complaintId = current.id,
                    state = state,
                    onLoad = { viewModel.loadComplaintDetail(it) },
                    onBack = { route = AppRoute.MyComplaints },
                )

                AppRoute.Notifications -> NotificationsScreen(
                    state = state,
                    onLoad = { viewModel.loadMyComplaints() },
                    onOpenDetail = { id -> route = AppRoute.StudentDetail(id) },
                )

                AppRoute.StudentProfile -> ProfileScreen(
                    state = state,
                    onLogout = { viewModel.logout { route = AppRoute.Login } },
                )

                AppRoute.AdminDashboard -> AdminDashboardScreen(
                    state = state,
                    onLoad = { viewModel.loadAdminDashboard() },
                    onOpenComplaints = { route = AppRoute.AdminComplaints },
                    onOpenDetail = { id -> route = AppRoute.AdminManage(id) },
                )

                AppRoute.AdminComplaints -> AdminAllComplaintsScreen(
                    state = state,
                    onSearch = { cat, st, q -> viewModel.loadAllComplaints(cat, st, q) },
                    onOpenDetail = { id -> route = AppRoute.AdminManage(id) },
                )

                is AppRoute.AdminManage -> AdminManageComplaintScreen(
                    complaintId = current.id,
                    state = state,
                    onLoad = { id ->
                        viewModel.loadComplaintDetail(id)
                        viewModel.loadStaff()
                    },
                    onUpdateStatus = { id, st, rem -> viewModel.updateComplaintStatus(id, st, rem) },
                    onAssignStaff = { id, name, phone -> viewModel.assignStaff(id, name, phone) },
                    onBack = { route = AppRoute.AdminComplaints },
                )

                AppRoute.AdminReports -> AdminReportsScreen(
                    state = state,
                    onLoad = { viewModel.loadAdminDashboard() },
                )

                AppRoute.AdminProfile -> ProfileScreen(
                    state = state,
                    onLogout = { viewModel.logout { route = AppRoute.Login } },
                )
            }
        }
    }
}
