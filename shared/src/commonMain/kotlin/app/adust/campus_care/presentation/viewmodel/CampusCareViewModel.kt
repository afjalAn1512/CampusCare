package app.adust.campus_care.presentation.viewmodel

import app.adust.campus_care.data.local.PickedImage
import app.adust.campus_care.domain.model.ApprovalStatus
import app.adust.campus_care.domain.model.CategoryItem
import app.adust.campus_care.domain.model.Complaint
import app.adust.campus_care.domain.model.ComplaintDetail
import app.adust.campus_care.domain.model.ComplaintStatus
import app.adust.campus_care.domain.model.DepartmentItem
import app.adust.campus_care.domain.model.MaintenanceConfig
import app.adust.campus_care.domain.model.NotificationItem
import app.adust.campus_care.domain.model.ReportSummary
import app.adust.campus_care.domain.model.Role
import app.adust.campus_care.domain.model.RoomItem
import app.adust.campus_care.domain.model.StaffMember
import app.adust.campus_care.domain.model.UserAccount
import app.adust.campus_care.domain.model.UserSession
import app.adust.campus_care.domain.repository.AuthRepository
import app.adust.campus_care.domain.repository.ComplaintRepository
import app.adust.campus_care.domain.usecase.LoginUseCase
import app.adust.campus_care.domain.usecase.RegisterUseCase
import app.adust.campus_care.domain.usecase.SubmitComplaintUseCase
import app.adust.campus_care.domain.usecase.UpdateComplaintStatusUseCase
import app.adust.campus_care.domain.usecase.UploadImageUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AppUiState(
    val session: UserSession? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val myComplaints: List<Complaint> = emptyList(),
    val assignedComplaints: List<Complaint> = emptyList(),
    val adminComplaints: List<Complaint> = emptyList(),
    val userAccounts: List<UserAccount> = emptyList(),
    val selectedDetail: ComplaintDetail? = null,
    val staffList: List<StaffMember> = emptyList(),
    val categories: List<CategoryItem> = emptyList(),
    val rooms: List<RoomItem> = emptyList(),
    val departments: List<DepartmentItem> = emptyList(),
    val notifications: List<NotificationItem> = emptyList(),
    val maintenance: MaintenanceConfig = MaintenanceConfig(),
    val reportSummary: ReportSummary? = null,
    val uploadedImageUrl: String? = null,
    val isUploadingImage: Boolean = false,
)

class CampusCareViewModel(
    private val authRepository: AuthRepository,
    private val complaintRepository: ComplaintRepository,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main),
) {
    private val loginUseCase = LoginUseCase(authRepository)
    private val registerUseCase = RegisterUseCase(authRepository)
    private val submitComplaintUseCase = SubmitComplaintUseCase(complaintRepository)
    private val uploadImageUseCase = UploadImageUseCase(complaintRepository)
    private val updateStatusUseCase = UpdateComplaintStatusUseCase(complaintRepository)

    private val _state = MutableStateFlow(AppUiState(session = authRepository.getSavedSession()))
    val state: StateFlow<AppUiState> = _state.asStateFlow()

    init {
        scope.launch {
            runCatching {
                complaintRepository.observeMaintenanceConfig().collect { config ->
                    _state.update { it.copy(maintenance = config) }
                }
            }
        }
    }

    fun refreshMaintenance() {
        scope.launch {
            complaintRepository.getMaintenanceConfig().onSuccess { config ->
                _state.update { it.copy(maintenance = config) }
            }
        }
    }

    fun updateMaintenance(config: MaintenanceConfig) {
        scope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            complaintRepository.updateMaintenanceConfig(config)
                .onSuccess {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            maintenance = config,
                            successMessage = if (config.enabled) "Maintenance Mode enabled" else "Maintenance Mode disabled",
                        )
                    }
                }
                .onFailure { err ->
                    _state.update { it.copy(isLoading = false, errorMessage = err.message ?: "Failed to update maintenance mode") }
                }
        }
    }

    fun clearMessages() {
        _state.update { it.copy(errorMessage = null, successMessage = null) }
    }

    fun clearUploadedImage() {
        _state.update { it.copy(uploadedImageUrl = null) }
    }

    fun login(email: String, password: String, onSuccess: (Role) -> Unit) {
        scope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            loginUseCase(email, password)
                .onSuccess { session ->
                    _state.update { it.copy(isLoading = false, session = session) }
                    onSuccess(session.role)
                }
                .onFailure { err ->
                    _state.update { it.copy(isLoading = false, errorMessage = err.message ?: "Login failed") }
                }
        }
    }

    fun register(
        name: String,
        email: String,
        phone: String,
        password: String,
        role: Role = Role.STUDENT,
        studentId: String? = null,
        department: String? = null,
        onSuccess: () -> Unit,
    ) {
        scope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            registerUseCase(name, email, phone, password, role, studentId, department)
                .onSuccess {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Account created! Please wait for Admin approval before logging in.",
                        )
                    }
                    onSuccess()
                }
                .onFailure { err ->
                    _state.update { it.copy(isLoading = false, errorMessage = err.message ?: "Registration failed") }
                }
        }
    }

    fun loadUserAccounts() {
        scope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            authRepository.getAllUsers()
                .onSuccess { list ->
                    _state.update { it.copy(isLoading = false, userAccounts = list) }
                }
                .onFailure { err ->
                    _state.update { it.copy(isLoading = false, errorMessage = err.message ?: "Failed to load users") }
                }
        }
    }

    fun updateUserApproval(userId: String, status: ApprovalStatus) {
        scope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            authRepository.updateUserApproval(userId, status)
                .onSuccess {
                    _state.update { it.copy(isLoading = false, successMessage = "Account ${status.label}") }
                    loadUserAccounts()
                    loadStaff()
                }
                .onFailure { err ->
                    _state.update { it.copy(isLoading = false, errorMessage = err.message ?: "Approval update failed") }
                }
        }
    }

    fun createStaffByAdmin(
        name: String,
        email: String,
        phone: String,
        department: String,
        password: String,
        onSuccess: () -> Unit,
    ) {
        scope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            authRepository.createStaffByAdmin(name, email, phone, department, password)
                .onSuccess {
                    _state.update { it.copy(isLoading = false, successMessage = "Staff account created & approved!") }
                    loadUserAccounts()
                    loadStaff()
                    onSuccess()
                }
                .onFailure { err ->
                    _state.update { it.copy(isLoading = false, errorMessage = err.message ?: "Failed to create staff") }
                }
        }
    }

    fun loadAssignedComplaints() {
        val staffName = _state.value.session?.name ?: return
        scope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            complaintRepository.getAssignedComplaints(staffName)
                .onSuccess { list ->
                    _state.update { it.copy(isLoading = false, assignedComplaints = list) }
                }
                .onFailure { err ->
                    _state.update { it.copy(isLoading = false, errorMessage = err.message ?: "Failed to load assigned tasks") }
                }
        }
    }

    fun logout(onComplete: () -> Unit) {
        scope.launch {
            authRepository.logout()
            _state.value = AppUiState(session = null)
            onComplete()
        }
    }

    fun loadMyComplaints(status: ComplaintStatus? = null) {
        scope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            complaintRepository.getMyComplaints(status)
                .onSuccess { list ->
                    _state.update { it.copy(isLoading = false, myComplaints = list) }
                }
                .onFailure { err ->
                    _state.update { it.copy(isLoading = false, errorMessage = err.message ?: "Failed to load complaints") }
                }
        }
    }

    fun uploadImage(picked: PickedImage) {
        scope.launch {
            _state.update { it.copy(isUploadingImage = true, errorMessage = null) }
            uploadImageUseCase(picked.bytes, picked.fileName, picked.mimeType)
                .onSuccess { url ->
                    _state.update {
                        it.copy(
                            isUploadingImage = false,
                            uploadedImageUrl = url,
                            successMessage = "Image uploaded",
                        )
                    }
                }
                .onFailure { err ->
                    _state.update { it.copy(isUploadingImage = false, errorMessage = err.message ?: "Image upload failed") }
                }
        }
    }

    fun submitComplaint(
        category: String,
        title: String,
        description: String,
        location: String,
        onSubmitted: () -> Unit,
    ) {
        scope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            submitComplaintUseCase(
                category = category,
                title = title,
                description = description,
                location = location,
                imageUrl = _state.value.uploadedImageUrl,
            )
                .onSuccess {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            uploadedImageUrl = null,
                            successMessage = "Complaint submitted successfully!",
                        )
                    }
                    onSubmitted()
                }
                .onFailure { err ->
                    _state.update { it.copy(isLoading = false, errorMessage = err.message ?: "Submission failed") }
                }
        }
    }

    fun loadComplaintDetail(id: String) {
        scope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            complaintRepository.getComplaintDetail(id)
                .onSuccess { detail ->
                    _state.update { it.copy(isLoading = false, selectedDetail = detail) }
                }
                .onFailure { err ->
                    _state.update { it.copy(isLoading = false, errorMessage = err.message ?: "Failed to load detail") }
                }
        }
    }

    fun loadAdminDashboard() {
        scope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            val summaryResult = complaintRepository.getReportSummary()
            val listResult = complaintRepository.getAllComplaints()
            _state.update { current ->
                current.copy(
                    isLoading = false,
                    reportSummary = summaryResult.getOrElse { current.reportSummary },
                    adminComplaints = listResult.getOrElse { current.adminComplaints },
                    errorMessage = summaryResult.exceptionOrNull()?.message
                        ?: listResult.exceptionOrNull()?.message,
                )
            }
        }
    }

    fun loadAllComplaints(category: String? = null, status: ComplaintStatus? = null, query: String? = null) {
        scope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            complaintRepository.getAllComplaints(category, status, query)
                .onSuccess { list ->
                    _state.update { it.copy(isLoading = false, adminComplaints = list) }
                }
                .onFailure { err ->
                    _state.update { it.copy(isLoading = false, errorMessage = err.message ?: "Failed to load complaints") }
                }
        }
    }

    fun loadStaff() {
        scope.launch {
            complaintRepository.getStaff().onSuccess { staff ->
                _state.update { it.copy(staffList = staff) }
            }
        }
    }

    fun loadCatalog() {
        scope.launch {
            complaintRepository.getCategories().onSuccess { cats ->
                _state.update { it.copy(categories = cats) }
            }
            complaintRepository.getRooms().onSuccess { rms ->
                _state.update { it.copy(rooms = rms) }
            }
        }
    }

    fun loadDepartments() {
        scope.launch {
            complaintRepository.getDepartments().onSuccess { depts ->
                _state.update { it.copy(departments = depts) }
            }
        }
    }

    fun createCategory(name: String, locationType: String, onDone: () -> Unit) {
        scope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            complaintRepository.createCategory(name, locationType)
                .onSuccess {
                    _state.update { it.copy(isLoading = false, successMessage = "Category created") }
                    loadCatalog()
                    onDone()
                }
                .onFailure { err ->
                    _state.update { it.copy(isLoading = false, errorMessage = err.message ?: "Failed to create category") }
                }
        }
    }

    fun updateCategory(categoryId: String, name: String, locationType: String, onDone: () -> Unit) {
        scope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            complaintRepository.updateCategory(categoryId, name, locationType)
                .onSuccess {
                    _state.update { it.copy(isLoading = false, successMessage = "Category updated") }
                    loadCatalog()
                    onDone()
                }
                .onFailure { err ->
                    _state.update { it.copy(isLoading = false, errorMessage = err.message ?: "Failed to update category") }
                }
        }
    }

    fun deleteCategory(categoryId: String) {
        scope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            complaintRepository.deleteCategory(categoryId)
                .onSuccess {
                    _state.update { it.copy(isLoading = false, successMessage = "Category deleted") }
                    loadCatalog()
                }
                .onFailure { err ->
                    _state.update { it.copy(isLoading = false, errorMessage = err.message ?: "Failed to delete category") }
                }
        }
    }

    fun createRoom(type: String, name: String, building: String?, gender: String?, onDone: () -> Unit) {
        scope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            complaintRepository.createRoom(type, name, building, gender)
                .onSuccess {
                    _state.update { it.copy(isLoading = false, successMessage = "Location added") }
                    loadCatalog()
                    onDone()
                }
                .onFailure { err ->
                    _state.update { it.copy(isLoading = false, errorMessage = err.message ?: "Failed to add location") }
                }
        }
    }

    fun updateRoom(roomId: String, type: String, name: String, building: String?, gender: String?, onDone: () -> Unit) {
        scope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            complaintRepository.updateRoom(roomId, type, name, building, gender)
                .onSuccess {
                    _state.update { it.copy(isLoading = false, successMessage = "Location updated") }
                    loadCatalog()
                    onDone()
                }
                .onFailure { err ->
                    _state.update { it.copy(isLoading = false, errorMessage = err.message ?: "Failed to update location") }
                }
        }
    }

    fun deleteRoom(roomId: String) {
        scope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            complaintRepository.deleteRoom(roomId)
                .onSuccess {
                    _state.update { it.copy(isLoading = false, successMessage = "Location deleted") }
                    loadCatalog()
                }
                .onFailure { err ->
                    _state.update { it.copy(isLoading = false, errorMessage = err.message ?: "Failed to delete location") }
                }
        }
    }

    fun createDepartment(name: String, type: String, onDone: () -> Unit) {
        scope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            complaintRepository.createDepartment(name, type)
                .onSuccess {
                    _state.update { it.copy(isLoading = false, successMessage = "Department added") }
                    loadDepartments()
                    onDone()
                }
                .onFailure { err ->
                    _state.update { it.copy(isLoading = false, errorMessage = err.message ?: "Failed to add department") }
                }
        }
    }

    fun updateDepartment(departmentId: String, name: String, type: String, onDone: () -> Unit) {
        scope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            complaintRepository.updateDepartment(departmentId, name, type)
                .onSuccess {
                    _state.update { it.copy(isLoading = false, successMessage = "Department updated") }
                    loadDepartments()
                    onDone()
                }
                .onFailure { err ->
                    _state.update { it.copy(isLoading = false, errorMessage = err.message ?: "Failed to update department") }
                }
        }
    }

    fun deleteDepartment(departmentId: String) {
        scope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            complaintRepository.deleteDepartment(departmentId)
                .onSuccess {
                    _state.update { it.copy(isLoading = false, successMessage = "Department deleted") }
                    loadDepartments()
                }
                .onFailure { err ->
                    _state.update { it.copy(isLoading = false, errorMessage = err.message ?: "Failed to delete department") }
                }
        }
    }

    fun createStudentByAdmin(
        name: String,
        email: String,
        phone: String,
        studentId: String,
        department: String,
        password: String,
        onDone: () -> Unit,
    ) {
        scope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            authRepository.createStudentByAdmin(name, email, phone, studentId, department, password)
                .onSuccess {
                    _state.update { it.copy(isLoading = false, successMessage = "Student account created!") }
                    loadUserAccounts()
                    onDone()
                }
                .onFailure { err ->
                    _state.update { it.copy(isLoading = false, errorMessage = err.message ?: "Failed to create student") }
                }
        }
    }

    fun updateStudentByAdmin(
        userId: String,
        name: String,
        phone: String,
        studentId: String,
        department: String,
        onDone: () -> Unit,
    ) {
        scope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            authRepository.updateStudentByAdmin(userId, name, phone, studentId, department)
                .onSuccess {
                    _state.update { it.copy(isLoading = false, successMessage = "Student updated!") }
                    loadUserAccounts()
                    onDone()
                }
                .onFailure { err ->
                    _state.update { it.copy(isLoading = false, errorMessage = err.message ?: "Failed to update student") }
                }
        }
    }

    fun updateStaffByAdmin(
        userId: String,
        name: String,
        email: String,
        phone: String,
        department: String,
        onDone: () -> Unit,
    ) {
        scope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            authRepository.updateStaffByAdmin(userId, name, email, phone, department)
                .onSuccess {
                    _state.update { it.copy(isLoading = false, successMessage = "Staff updated!") }
                    loadUserAccounts()
                    loadStaff()
                    onDone()
                }
                .onFailure { err ->
                    _state.update { it.copy(isLoading = false, errorMessage = err.message ?: "Failed to update staff") }
                }
        }
    }

    fun deleteUserByAdmin(userId: String) {
        scope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            authRepository.deleteUserByAdmin(userId)
                .onSuccess {
                    _state.update { it.copy(isLoading = false, successMessage = "Account deleted") }
                    loadUserAccounts()
                    loadStaff()
                }
                .onFailure { err ->
                    _state.update { it.copy(isLoading = false, errorMessage = err.message ?: "Failed to delete account") }
                }
        }
    }

    fun loadMyNotifications() {
        scope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            complaintRepository.getMyNotifications()
                .onSuccess { list ->
                    _state.update { it.copy(isLoading = false, notifications = list) }
                }
                .onFailure { err ->
                    _state.update { it.copy(isLoading = false, errorMessage = err.message ?: "Failed to load notifications") }
                }
        }
    }

    fun updateComplaintStatus(id: String, status: ComplaintStatus, remarks: String) {
        scope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            updateStatusUseCase(id, status, remarks)
                .onSuccess {
                    _state.update { it.copy(isLoading = false, successMessage = "Status updated") }
                    loadComplaintDetail(id)
                }
                .onFailure { err ->
                    _state.update { it.copy(isLoading = false, errorMessage = err.message ?: "Update failed") }
                }
        }
    }

    fun assignStaff(id: String, staffName: String, staffPhone: String?) {
        scope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            complaintRepository.assignStaff(id, staffName, staffPhone)
                .onSuccess {
                    _state.update { it.copy(isLoading = false, successMessage = "Assigned $staffName") }
                    loadComplaintDetail(id)
                }
                .onFailure { err ->
                    _state.update { it.copy(isLoading = false, errorMessage = err.message ?: "Assign failed") }
                }
        }
    }
}
