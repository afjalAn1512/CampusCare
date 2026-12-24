package com.campuscare

import com.campuscare.dto.CreateComplaintRequest
import com.campuscare.dto.UpdateStatusRequest
import com.campuscare.model.ComplaintDocument
import com.campuscare.model.ComplaintStatus
import com.campuscare.model.ComplaintUpdateDocument
import com.campuscare.model.NotificationDocument
import com.campuscare.model.Role
import com.campuscare.model.UserDocument
import com.campuscare.repository.ComplaintRepository
import com.campuscare.repository.ComplaintUpdateRepository
import com.campuscare.repository.NotificationRepository
import com.campuscare.repository.UserRepository
import com.campuscare.security.JwtUtil
import com.fasterxml.jackson.databind.ObjectMapper
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.time.Instant

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ComplaintApiTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @Autowired
    lateinit var objectMapper: ObjectMapper

    @Autowired
    lateinit var jwtUtil: JwtUtil

    @MockitoBean
    lateinit var userRepository: UserRepository

    @MockitoBean
    lateinit var complaintRepository: ComplaintRepository

    @MockitoBean
    lateinit var complaintUpdateRepository: ComplaintUpdateRepository

    @MockitoBean
    lateinit var notificationRepository: NotificationRepository

    @Test
    fun `unauthenticated request returns 401`() {
        mockMvc.perform(get("/api/complaints/my"))
            .andExpect(status().isUnauthorized)
            .andExpect(jsonPath("$.status").value(401))
    }

    @Test
    fun `submit complaint returns 201 for student`() {
        val studentToken = jwtUtil.generateToken("student-1", Role.STUDENT)
        val saved = ComplaintDocument(
            complaintId = "c1023",
            userId = "student-1",
            category = "Electrical",
            title = "Fan not working",
            description = "Room 301 fan is not working",
            location = "301",
            status = ComplaintStatus.PENDING,
            createdAt = Instant.parse("2026-01-01T10:00:00Z"),
        )
        whenever(complaintRepository.save(any())).thenReturn(saved)

        val request = CreateComplaintRequest(
            category = "Electrical",
            title = "Fan not working",
            description = "Room 301 fan is not working",
            location = "301",
            imageUrl = null,
        )

        mockMvc.perform(
            post("/api/complaints")
                .header("Authorization", "Bearer $studentToken")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)),
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.complaintId").value("c1023"))
            .andExpect(jsonPath("$.status").value("PENDING"))
    }

    @Test
    fun `submit complaint with invalid category returns 400`() {
        val studentToken = jwtUtil.generateToken("student-1", Role.STUDENT)
        val request = CreateComplaintRequest(
            category = "InvalidCategory",
            title = "Broken item",
            description = "Details",
            location = "101",
        )

        mockMvc.perform(
            post("/api/complaints")
                .header("Authorization", "Bearer $studentToken")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)),
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.status").value(400))
    }

    @Test
    fun `student accessing admin reports endpoint returns 403`() {
        val studentToken = jwtUtil.generateToken("student-1", Role.STUDENT)

        mockMvc.perform(
            get("/api/reports/summary")
                .header("Authorization", "Bearer $studentToken"),
        )
            .andExpect(status().isForbidden)
    }

    @Test
    fun `student cannot view another students complaint detail`() {
        val studentToken = jwtUtil.generateToken("student-2", Role.STUDENT)
        whenever(complaintRepository.findById("c1023")).thenReturn(
            ComplaintDocument(
                complaintId = "c1023",
                userId = "student-1",
                category = "Electrical",
                title = "Fan not working",
                description = "Desc",
                location = "301",
            ),
        )

        mockMvc.perform(
            get("/api/complaints/c1023")
                .header("Authorization", "Bearer $studentToken"),
        )
            .andExpect(status().isForbidden)
    }

    @Test
    fun `admin updating complaint status records update and notification`() {
        val adminToken = jwtUtil.generateToken("admin-1", Role.ADMIN)
        whenever(complaintRepository.findById("c1023")).thenReturn(
            ComplaintDocument(
                complaintId = "c1023",
                userId = "student-1",
                category = "Electrical",
                title = "Fan not working",
                description = "Desc",
                location = "301",
            ),
        )
        whenever(complaintUpdateRepository.save(any())).thenAnswer { it.arguments[0] as ComplaintUpdateDocument }
        whenever(notificationRepository.save(any())).thenAnswer { it.arguments[0] as NotificationDocument }
        whenever(userRepository.findById("student-1")).thenReturn(
            UserDocument(userId = "student-1", name = "Rahim", email = "rahim@campus.edu", role = Role.STUDENT),
        )

        val request = UpdateStatusRequest(status = ComplaintStatus.IN_PROGRESS, remarks = "Electrician assigned")

        mockMvc.perform(
            patch("/api/complaints/c1023/status")
                .header("Authorization", "Bearer $adminToken")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)),
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.complaintId").value("c1023"))
            .andExpect(jsonPath("$.status").value("IN_PROGRESS"))

        verify(complaintRepository).updateStatus("c1023", ComplaintStatus.IN_PROGRESS)
        verify(complaintUpdateRepository).save(any())
        verify(notificationRepository).save(any())
    }

    @Test
    fun `admin report summary returns counts by status and category`() {
        val adminToken = jwtUtil.generateToken("admin-1", Role.ADMIN)
        whenever(complaintRepository.findAll()).thenReturn(
            listOf(
                ComplaintDocument(complaintId = "1", userId = "s1", category = "Electrical", status = ComplaintStatus.PENDING),
                ComplaintDocument(complaintId = "2", userId = "s1", category = "Electrical", status = ComplaintStatus.IN_PROGRESS),
                ComplaintDocument(complaintId = "3", userId = "s2", category = "Internet", status = ComplaintStatus.RESOLVED),
            ),
        )

        mockMvc.perform(
            get("/api/reports/summary")
                .header("Authorization", "Bearer $adminToken"),
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.total").value(3))
            .andExpect(jsonPath("$.pending").value(1))
            .andExpect(jsonPath("$.inProgress").value(1))
            .andExpect(jsonPath("$.resolved").value(1))
            .andExpect(jsonPath("$.byCategory.Electrical").value(2))
            .andExpect(jsonPath("$.byCategory.Internet").value(1))
    }
}
