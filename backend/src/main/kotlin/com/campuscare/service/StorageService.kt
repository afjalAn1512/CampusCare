package com.campuscare.service

import com.campuscare.dto.UploadResponse
import com.campuscare.exception.BadRequestException
import com.google.firebase.cloud.StorageClient
import org.springframework.beans.factory.ObjectProvider
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.UUID

@Service
class StorageService(
    private val storageClientProvider: ObjectProvider<StorageClient>,
) {
    companion object {
        private const val MAX_FILE_SIZE_BYTES = 5L * 1024 * 1024
        private val ALLOWED_MIME_TYPES = setOf("image/jpeg", "image/png", "image/webp")
    }

    fun uploadImage(file: MultipartFile): UploadResponse {
        if (file.isEmpty) {
            throw BadRequestException("Uploaded file is empty")
        }
        if (file.size > MAX_FILE_SIZE_BYTES) {
            throw BadRequestException("Image size must not exceed 5 MB")
        }
        val contentType = file.contentType ?: ""
        if (contentType !in ALLOWED_MIME_TYPES) {
            throw BadRequestException("Unsupported image type '$contentType'. Allowed: JPEG, PNG, WEBP")
        }

        val storageClient = storageClientProvider.ifAvailable
            ?: throw IllegalStateException("Firebase Storage is not configured")

        val ext = when (contentType) {
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> "jpg"
        }
        val objectName = "complaints/${UUID.randomUUID()}.$ext"
        val bucket = storageClient.bucket()
        bucket.create(objectName, file.bytes, contentType)

        val encodedPath = URLEncoder.encode(objectName, StandardCharsets.UTF_8)
        val imageUrl = "https://firebasestorage.googleapis.com/v0/b/${bucket.name}/o/$encodedPath?alt=media"
        return UploadResponse(imageUrl = imageUrl)
    }
}
