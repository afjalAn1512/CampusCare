package app.adust.campus_care.presentation.viewmodel

import app.adust.campus_care.data.local.PickedImage
import app.adust.campus_care.domain.model.Complaint
import app.adust.campus_care.domain.model.ComplaintDetail
import app.adust.campus_care.domain.model.ComplaintStatus
import app.adust.campus_care.domain.model.ReportSummary
import app.adust.campus_care.domain.model.Role
import app.adust.campus_care.domain.model.StaffMember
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
    val adminComplaints: List<Complaint> = emptyList(),
    val selectedDetail: ComplaintDetail? = null,
    val staffList: List<StaffMember> = emptyList(),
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

    fun register(name: String, email: String, phone: String, password: String, onSuccess: () -> Unit) {
        scope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            registerUseCase(name, email, phone, password)
                .onSuccess {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Registration successful! Please log in.",
                        )
                    }
                    onSuccess()
                }
                .onFailure { err ->
                    _state.update { it.copy(isLoading = false, errorMessage = err.message ?: "Registration failed") }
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
