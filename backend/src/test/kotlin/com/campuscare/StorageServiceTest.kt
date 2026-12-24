package com.campuscare

import com.campuscare.exception.BadRequestException
import com.campuscare.service.StorageService
import com.google.firebase.cloud.StorageClient
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.springframework.beans.factory.ObjectProvider
import org.springframework.mock.web.MockMultipartFile

class StorageServiceTest {

    private val storageClientProvider: ObjectProvider<StorageClient> = mock()
    private val storageService = StorageService(storageClientProvider)

    @Test
    fun `rejects non-image mime type`() {
        val file = MockMultipartFile("file", "script.txt", "text/plain", "hello".toByteArray())
        assertThrows(BadRequestException::class.java) {
            storageService.uploadImage(file)
        }
    }

    @Test
    fun `rejects file larger than 5MB`() {
        val oversized = ByteArray(5 * 1024 * 1024 + 1)
        val file = MockMultipartFile("file", "huge.jpg", "image/jpeg", oversized)
        assertThrows(BadRequestException::class.java) {
            storageService.uploadImage(file)
        }
    }
}
