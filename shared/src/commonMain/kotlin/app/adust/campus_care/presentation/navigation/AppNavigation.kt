package app.adust.campus_care.presentation.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.adust.campus_care.data.local.PlatformBackHandler
import app.adust.campus_care.domain.model.Role
import app.adust.campus_care.presentation.screens.AdminAllComplaintsScreen
import app.adust.campus_care.presentation.screens.AdminCategoriesScreen
import app.adust.campus_care.presentation.screens.AdminDashboardScreen
import app.adust.campus_care.presentation.screens.AdminDepartmentsScreen
import app.adust.campus_care.presentation.screens.AdminMaintenanceScreen
import app.adust.campus_care.presentation.screens.AdminManageComplaintScreen
import app.adust.campus_care.presentation.screens.AdminReportsScreen
import app.adust.campus_care.presentation.screens.AdminRoomsScreen
import app.adust.campus_care.presentation.screens.AdminStaffScreen
import app.adust.campus_care.presentation.screens.AdminStudentsScreen
import app.adust.campus_care.presentation.screens.AdminUsersApprovalScreen
import app.adust.campus_care.presentation.screens.ComplaintDetailScreen
import app.adust.campus_care.presentation.screens.LoginScreen
import app.adust.campus_care.presentation.screens.MaintenanceScreen
import app.adust.campus_care.presentation.screens.MyComplaintsScreen
import app.adust.campus_care.presentation.screens.NotificationsScreen
import app.adust.campus_care.presentation.screens.ProfileScreen
import app.adust.campus_care.presentation.screens.RegisterScreen
import app.adust.campus_care.presentation.screens.SplashScreen
import app.adust.campus_care.presentation.screens.StaffHomeScreen
import app.adust.campus_care.presentation.screens.StudentHomeScreen
import app.adust.campus_care.presentation.screens.SubmitComplaintScreen
import app.adust.campus_care.presentation.theme.CampusColors
import app.adust.campus_care.presentation.viewmodel.CampusCareViewModel
import kotlinx.coroutines.launch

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

    // Staff routes
    data object StaffHome : AppRoute
    data object StaffSubmitComplaint : AppRoute
    data object StaffNotifications : AppRoute
    data class StaffManage(val id: String) : AppRoute
    data object StaffProfile : AppRoute

    // Admin routes
    data object AdminDashboard : AppRoute
    data object AdminComplaints : AppRoute
    data object AdminCategories : AppRoute
    data object AdminRooms : AppRoute
    data object AdminDepartments : AppRoute
    data object AdminStaff : AppRoute
    data object AdminStudents : AppRoute
    data object AdminUsers : AppRoute
    data object AdminMaintenance : AppRoute
    data class AdminManage(val id: String) : AppRoute
    data object AdminReports : AppRoute
    data object AdminProfile : AppRoute
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(viewModel: CampusCareViewModel) {
    val state by viewModel.state.collectAsState()
    var route by remember {
        mutableStateOf<AppRoute>(
            when (state.session?.role) {
                Role.ADMIN -> AppRoute.AdminDashboard
                Role.STAFF -> AppRoute.StaffHome
                Role.STUDENT -> AppRoute.StudentHome
                null -> AppRoute.Login
            },
        )
    }

    if (state.maintenance.enabled && state.session?.role != Role.ADMIN) {
        MaintenanceScreen(
            config = state.maintenance,
            onRetry = { viewModel.refreshMaintenance() },
        )
        return
    }

    val showStudentBar = route is AppRoute.StudentHome ||
        route is AppRoute.MyComplaints ||
        route is AppRoute.Notifications ||
        route is AppRoute.StudentProfile

    val showStaffBar = route is AppRoute.StaffHome ||
        route is AppRoute.StaffNotifications ||
        route is AppRoute.StaffProfile

    val isAdminRoute = route is AppRoute.AdminDashboard ||
        route is AppRoute.AdminComplaints ||
        route is AppRoute.AdminCategories ||
        route is AppRoute.AdminRooms ||
        route is AppRoute.AdminDepartments ||
        route is AppRoute.AdminStaff ||
        route is AppRoute.AdminStudents ||
        route is AppRoute.AdminUsers ||
        route is AppRoute.AdminMaintenance ||
        route is AppRoute.AdminReports ||
        route is AppRoute.AdminProfile ||
        route is AppRoute.AdminManage

    val adminTitle = when (route) {
        AppRoute.AdminDashboard -> "Admin Dashboard"
        AppRoute.AdminComplaints -> "All Complaints"
        AppRoute.AdminCategories -> "Categories"
        AppRoute.AdminRooms -> "Rooms & Washrooms"
        AppRoute.AdminDepartments -> "Departments"
        AppRoute.AdminStaff -> "Staff"
        AppRoute.AdminStudents -> "Students"
        AppRoute.AdminUsers -> "Account Approvals"
        AppRoute.AdminMaintenance -> "Maintenance Mode"
        AppRoute.AdminReports -> "Reports"
        AppRoute.AdminProfile -> "Admin Profile"
        is AppRoute.AdminManage -> "Manage Complaint"
        else -> "CampusCare"
    }

    val renderContent: @Composable (onOpenDrawer: (() -> Unit)?) -> Unit = { onOpenDrawer ->
        Scaffold(
            topBar = {
                if (isAdminRoute && onOpenDrawer != null) {
                    TopAppBar(
                        title = { Text(adminTitle, fontWeight = FontWeight.Bold) },
                        navigationIcon = {
                            IconButton(onClick = onOpenDrawer) {
                                Text("☰", style = MaterialTheme.typography.titleLarge, color = Color.White)
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = CampusColors.Primary,
                            titleContentColor = Color.White,
                        ),
                    )
                }
            },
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
                    showStaffBar -> {
                        NavigationBar {
                            NavigationBarItem(
                                selected = route is AppRoute.StaffHome,
                                onClick = { viewModel.clearMessages(); route = AppRoute.StaffHome },
                                icon = { Text("🔧") },
                                label = { Text("Assigned") },
                            )
                            NavigationBarItem(
                                selected = route is AppRoute.StaffNotifications,
                                onClick = { viewModel.clearMessages(); route = AppRoute.StaffNotifications },
                                icon = { Text("🔔") },
                                label = { Text("Alerts") },
                            )
                            NavigationBarItem(
                                selected = route is AppRoute.StaffProfile,
                                onClick = { viewModel.clearMessages(); route = AppRoute.StaffProfile },
                                icon = { Text("👤") },
                                label = { Text("Profile") },
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                Column {
                    if (isAdminRoute && state.maintenance.enabled) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFFEF3C7))
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                        ) {
                            Text(
                                text = "⚠️ Maintenance Mode is ACTIVE (Students & Staff are blocked)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF92400E),
                            )
                        }
                    }
                    Box(modifier = Modifier.weight(1f)) {
                when (val current = route) {
                    AppRoute.Splash -> SplashScreen(
                        onFinished = {
                            route = when (state.session?.role) {
                                Role.ADMIN -> AppRoute.AdminDashboard
                                Role.STAFF -> AppRoute.StaffHome
                                Role.STUDENT -> AppRoute.StudentHome
                                null -> AppRoute.Login
                            }
                        },
                    )

                    AppRoute.Login -> LoginScreen(
                        state = state,
                        onLogin = { email, password ->
                            viewModel.login(email, password) { role ->
                                route = when (role) {
                                    Role.ADMIN -> AppRoute.AdminDashboard
                                    Role.STAFF -> AppRoute.StaffHome
                                    Role.STUDENT -> AppRoute.StudentHome
                                }
                            }
                        },
                        onNavigateToRegister = {
                            viewModel.clearMessages()
                            route = AppRoute.Register
                        },
                    )

                    AppRoute.Register -> RegisterScreen(
                        state = state,
                        onLoadDepartments = { viewModel.loadDepartments() },
                        onRegister = { name, email, phone, password, role, studentId, department ->
                            viewModel.register(name, email, phone, password, role, studentId, department) {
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
                        onLoadCatalog = { viewModel.loadCatalog() },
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
                        onLoad = { viewModel.loadMyNotifications() },
                        onOpenDetail = { id -> route = AppRoute.StudentDetail(id) },
                    )

                    AppRoute.StudentProfile -> ProfileScreen(
                        state = state,
                        onLogout = { viewModel.logout { route = AppRoute.Login } },
                    )

                    AppRoute.StaffHome -> StaffHomeScreen(
                        state = state,
                        onLoad = {
                            viewModel.loadAssignedComplaints()
                            viewModel.loadMyComplaints()
                        },
                        onOpenSubmit = {
                            viewModel.clearMessages()
                            viewModel.clearUploadedImage()
                            route = AppRoute.StaffSubmitComplaint
                        },
                        onOpenDetail = { id -> route = AppRoute.StaffManage(id) },
                    )

                    AppRoute.StaffSubmitComplaint -> SubmitComplaintScreen(
                        state = state,
                        onLoadCatalog = { viewModel.loadCatalog() },
                        onPickImage = { picked -> viewModel.uploadImage(picked) },
                        onSubmit = { cat, title, desc, loc ->
                            viewModel.submitComplaint(cat, title, desc, loc) {
                                route = AppRoute.StaffHome
                            }
                        },
                        onBack = { route = AppRoute.StaffHome },
                    )

                    AppRoute.StaffNotifications -> NotificationsScreen(
                        state = state,
                        onLoad = { viewModel.loadMyNotifications() },
                        onOpenDetail = { id -> route = AppRoute.StaffManage(id) },
                    )

                    is AppRoute.StaffManage -> AdminManageComplaintScreen(
                        complaintId = current.id,
                        state = state,
                        showAssignStaff = false,
                        onLoad = { id -> viewModel.loadComplaintDetail(id) },
                        onUpdateStatus = { id, st, rem -> viewModel.updateComplaintStatus(id, st, rem) },
                        onAssignStaff = { _, _, _ -> },
                        onBack = { route = AppRoute.StaffHome },
                    )

                    AppRoute.StaffProfile -> ProfileScreen(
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

                    AppRoute.AdminCategories -> AdminCategoriesScreen(
                        state = state,
                        onLoad = { viewModel.loadCatalog() },
                        onCreate = { n, lt, done -> viewModel.createCategory(n, lt, done) },
                        onUpdate = { id, n, lt, done -> viewModel.updateCategory(id, n, lt, done) },
                        onDelete = { id -> viewModel.deleteCategory(id) },
                    )

                    AppRoute.AdminRooms -> AdminRoomsScreen(
                        state = state,
                        onLoad = { viewModel.loadCatalog() },
                        onCreate = { t, n, b, g, done -> viewModel.createRoom(t, n, b, g, done) },
                        onUpdate = { id, t, n, b, g, done -> viewModel.updateRoom(id, t, n, b, g, done) },
                        onDelete = { id -> viewModel.deleteRoom(id) },
                    )

                    AppRoute.AdminDepartments -> AdminDepartmentsScreen(
                        state = state,
                        onLoad = { viewModel.loadDepartments() },
                        onCreate = { n, t, done -> viewModel.createDepartment(n, t, done) },
                        onUpdate = { id, n, t, done -> viewModel.updateDepartment(id, n, t, done) },
                        onDelete = { id -> viewModel.deleteDepartment(id) },
                    )

                    AppRoute.AdminStaff -> AdminStaffScreen(
                        state = state,
                        onLoad = {
                            viewModel.loadUserAccounts()
                            viewModel.loadDepartments()
                            viewModel.loadCatalog()
                        },
                        onCreate = { n, e, p, d, pw, done -> viewModel.createStaffByAdmin(n, e, p, d, pw, done) },
                        onUpdate = { id, n, e, p, d, done -> viewModel.updateStaffByAdmin(id, n, e, p, d, done) },
                        onDelete = { id -> viewModel.deleteUserByAdmin(id) },
                    )

                    AppRoute.AdminStudents -> AdminStudentsScreen(
                        state = state,
                        onLoad = {
                            viewModel.loadUserAccounts()
                            viewModel.loadDepartments()
                        },
                        onCreate = { n, e, p, sid, d, pw, done -> viewModel.createStudentByAdmin(n, e, p, sid, d, pw, done) },
                        onUpdate = { id, n, p, sid, d, done -> viewModel.updateStudentByAdmin(id, n, p, sid, d, done) },
                        onUpdateApproval = { uid, st -> viewModel.updateUserApproval(uid, st) },
                        onDelete = { id -> viewModel.deleteUserByAdmin(id) },
                    )

                    AppRoute.AdminUsers -> AdminUsersApprovalScreen(
                        state = state,
                        onLoad = {
                            viewModel.loadUserAccounts()
                            viewModel.loadStaff()
                        },
                        onUpdateApproval = { uid, st -> viewModel.updateUserApproval(uid, st) },
                        onCreateStaff = { name, email, phone, dept, pass, onDone ->
                            viewModel.createStaffByAdmin(name, email, phone, dept, pass, onDone)
                        },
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

                    AppRoute.AdminMaintenance -> AdminMaintenanceScreen(
                        state = state,
                        onRefresh = { viewModel.refreshMaintenance() },
                        onSave = { cfg -> viewModel.updateMaintenance(cfg) },
                    )

                    AppRoute.AdminProfile -> ProfileScreen(
                        state = state,
                        onLogout = { viewModel.logout { route = AppRoute.Login } },
                    )
                }
                    }
                }
            }
        }
    }

    val parentRoute: AppRoute? = when (route) {
        AppRoute.Register -> AppRoute.Login
        AppRoute.SubmitComplaint,
        AppRoute.MyComplaints,
        AppRoute.Notifications,
        AppRoute.StudentProfile -> AppRoute.StudentHome
        is AppRoute.StudentDetail -> AppRoute.MyComplaints
        AppRoute.StaffSubmitComplaint,
        AppRoute.StaffNotifications,
        AppRoute.StaffProfile -> AppRoute.StaffHome
        is AppRoute.StaffManage -> AppRoute.StaffHome
        is AppRoute.AdminManage -> AppRoute.AdminComplaints
        AppRoute.AdminComplaints,
        AppRoute.AdminCategories,
        AppRoute.AdminRooms,
        AppRoute.AdminDepartments,
        AppRoute.AdminStaff,
        AppRoute.AdminStudents,
        AppRoute.AdminUsers,
        AppRoute.AdminMaintenance,
        AppRoute.AdminReports,
        AppRoute.AdminProfile -> AppRoute.AdminDashboard
        AppRoute.Splash,
        AppRoute.Login,
        AppRoute.StudentHome,
        AppRoute.StaffHome,
        AppRoute.AdminDashboard -> null
    }

    PlatformBackHandler(enabled = parentRoute != null) {
        parentRoute?.let { target ->
            viewModel.clearMessages()
            route = target
        }
    }

    if (isAdminRoute) {
        val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
        val coroutineScope = rememberCoroutineScope()

        PlatformBackHandler(enabled = drawerState.isOpen) {
            coroutineScope.launch { drawerState.close() }
        }

        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = drawerState.isOpen,
            drawerContent = {
                ModalDrawerSheet(modifier = Modifier.width(230.dp)) {
                    ColumnDrawerContent(
                        current = route,
                        adminEmail = state.session?.email ?: "admin@campus.edu",
                        onSelect = { target ->
                            viewModel.clearMessages()
                            route = target
                            coroutineScope.launch { drawerState.close() }
                        },
                        onLogout = {
                            coroutineScope.launch { drawerState.close() }
                            viewModel.logout { route = AppRoute.Login }
                        },
                    )
                }
            },
        ) {
            renderContent { coroutineScope.launch { drawerState.open() } }
        }
    } else {
        renderContent(null)
    }
}

@Composable
private fun ColumnDrawerContent(
    current: AppRoute,
    adminEmail: String,
    onSelect: (AppRoute) -> Unit,
    onLogout: () -> Unit,
) {
    androidx.compose.foundation.layout.Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(vertical = 12.dp, horizontal = 6.dp),
    ) {
        Text(
            text = "CampusCare",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = CampusColors.Primary,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
        Text(
            text = adminEmail,
            style = MaterialTheme.typography.labelSmall,
            color = CampusColors.TextMuted,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        )
        Spacer(Modifier.height(6.dp))
        HorizontalDivider()
        Spacer(Modifier.height(6.dp))

        val items = listOf(
            Triple(AppRoute.AdminDashboard, "📊", "Dashboard"),
            Triple(AppRoute.AdminComplaints, "📋", "Complaints"),
            Triple(AppRoute.AdminCategories, "🏷️", "Categories"),
            Triple(AppRoute.AdminRooms, "🚪", "Rooms"),
            Triple(AppRoute.AdminDepartments, "🏛️", "Depts"),
            Triple(AppRoute.AdminStaff, "🔧", "Staff"),
            Triple(AppRoute.AdminStudents, "🎓", "Students"),
            Triple(AppRoute.AdminUsers, "✅", "Approvals"),
            Triple(AppRoute.AdminMaintenance, "🛠️", "Maint."),
            Triple(AppRoute.AdminReports, "📈", "Reports"),
            Triple(AppRoute.AdminProfile, "👤", "Profile"),
        )

        items.forEach { (target, icon, label) ->
            NavigationDrawerItem(
                label = {
                    Text(
                        text = "$icon $label",
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                    )
                },
                selected = current == target,
                onClick = { onSelect(target) },
            )
        }

        Spacer(Modifier.height(6.dp))
        HorizontalDivider()
        Spacer(Modifier.height(6.dp))

        NavigationDrawerItem(
            label = {
                Text(
                    text = "🚪 Logout",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFDC2626),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            },
            selected = false,
            onClick = onLogout,
        )
    }
}
