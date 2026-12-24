package app.adust.campus_care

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
import app.adust.campus_care.domain.usecase.UploadImageUseCase
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CampusCareUseCasesTest {

    private class FakeAuthRepository : AuthRepository {
        var lastLoginEmail: String? = null
        override fun getSavedSession(): UserSession? = null
        override suspend fun register(name: String, email: String, phone: String, password: String): Result<Unit> =
            Result.success(Unit)

        override suspend fun login(email: String, password: String): Result<UserSession> {
            lastLoginEmail = email
            return Result.success(
                UserSession(token = "jwt-123", userId = "u1", name = "Rahim", email = email, role = Role.STUDENT),
            )
        }

        override suspend fun syncDeviceToken(fcmToken: String): Result<Unit> = Result.success(Unit)
        override suspend fun logout() {}
    }

    private class FakeComplaintRepository : ComplaintRepository {
        var lastCategory: String? = null
        override suspend fun uploadImage(bytes: ByteArray, fileName: String, mimeType: String): Result<String> =
            Result.success("https://storage.example.com/$fileName")

        override suspend fun submitComplaint(
            category: String,
            title: String,
            description: String,
            location: String,
            imageUrl: String?,
        ): Result<String> {
            lastCategory = category
            return Result.success("c1023")
        }

        override suspend fun getMyComplaints(status: ComplaintStatus?): Result<List<Complaint>> =
            Result.success(emptyList())

        override suspend fun getComplaintDetail(id: String): Result<ComplaintDetail> =
            Result.failure(UnsupportedOperationException())

        override suspend fun getAllComplaints(
            category: String?,
            status: ComplaintStatus?,
            query: String?,
        ): Result<List<Complaint>> = Result.success(emptyList())

        override suspend fun updateStatus(id: String, status: ComplaintStatus, remarks: String): Result<Unit> =
            Result.success(Unit)

        override suspend fun assignStaff(id: String, staffName: String, staffPhone: String?): Result<Unit> =
            Result.success(Unit)

        override suspend fun getStaff(): Result<List<StaffMember>> = Result.success(emptyList())
        override suspend fun getReportSummary(): Result<ReportSummary> =
            Result.success(ReportSummary(0, 0, 0, 0, emptyMap()))
    }

    @Test
    fun loginRejectsShortPassword() = runTest {
        val useCase = LoginUseCase(FakeAuthRepository())
        val result = useCase("rahim@campus.edu", "12345")
        assertTrue(result.isFailure)
    }

    @Test
    fun loginSucceedsWithValidInput() = runTest {
        val repo = FakeAuthRepository()
        val useCase = LoginUseCase(repo)
        val result = useCase("rahim@campus.edu", "password123")
        assertTrue(result.isSuccess)
        assertEquals("rahim@campus.edu", repo.lastLoginEmail)
    }

    @Test
    fun registerRejectsBlankName() = runTest {
        val useCase = RegisterUseCase(FakeAuthRepository())
        val result = useCase("", "rahim@campus.edu", "01700000000", "password123")
        assertTrue(result.isFailure)
    }

    @Test
    fun submitComplaintRejectsInvalidCategory() = runTest {
        val useCase = SubmitComplaintUseCase(FakeComplaintRepository())
        val result = useCase("Invalid", "Fan broken", "Does not spin", "301", null)
        assertTrue(result.isFailure)
    }

    @Test
    fun submitComplaintNormalizesCategory() = runTest {
        val repo = FakeComplaintRepository()
        val useCase = SubmitComplaintUseCase(repo)
        val result = useCase("electrical", "Fan broken", "Does not spin", "301", null)
        assertTrue(result.isSuccess)
        assertEquals("Electrical", repo.lastCategory)
        assertEquals("c1023", result.getOrNull())
    }

    @Test
    fun uploadImageRejectsOversizedOrUnsupportedFile() = runTest {
        val useCase = UploadImageUseCase(FakeComplaintRepository())
        val badMime = useCase(byteArrayOf(1, 2, 3), "doc.pdf", "application/pdf")
        assertTrue(badMime.isFailure)

        val tooBig = useCase(ByteArray(UploadImageUseCase.MAX_IMAGE_BYTES + 1), "big.jpg", "image/jpeg")
        assertTrue(tooBig.isFailure)

        val ok = useCase(byteArrayOf(1, 2, 3), "photo.jpg", "image/jpeg")
        assertTrue(ok.isSuccess)
    }
}
