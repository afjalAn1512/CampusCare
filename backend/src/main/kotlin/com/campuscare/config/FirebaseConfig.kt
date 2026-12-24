package com.campuscare.config

import com.google.auth.oauth2.GoogleCredentials
import com.google.cloud.firestore.Firestore
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.cloud.FirestoreClient
import com.google.firebase.cloud.StorageClient
import com.google.firebase.messaging.FirebaseMessaging
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.io.File
import java.io.FileInputStream

@Configuration
@ConditionalOnProperty(name = ["app.firebase.enabled"], havingValue = "true", matchIfMissing = true)
class FirebaseConfig(
    private val appProperties: AppProperties,
) {

    @Bean
    fun firebaseApp(): FirebaseApp {
        FirebaseApp.getApps().firstOrNull()?.let { return it }

        val credsPath = appProperties.firebase.credentialsPath.trim()
        val credentials = if (credsPath.isNotEmpty()) {
            val file = File(credsPath)
            require(file.exists()) {
                "Firebase credentials file not found at '$credsPath'. Set FIREBASE_CREDENTIALS in backend/.env."
            }
            FileInputStream(file).use { GoogleCredentials.fromStream(it) }
        } else {
            GoogleCredentials.getApplicationDefault()
        }

        val optionsBuilder = FirebaseOptions.builder()
            .setCredentials(credentials)

        val bucket = appProperties.firebase.storageBucket.trim()
        if (bucket.isNotEmpty()) {
            optionsBuilder.setStorageBucket(bucket)
        }

        return FirebaseApp.initializeApp(optionsBuilder.build())
    }

    @Bean
    fun firestore(firebaseApp: FirebaseApp): Firestore =
        FirestoreClient.getFirestore(firebaseApp)

    @Bean
    fun firebaseAuth(firebaseApp: FirebaseApp): FirebaseAuth =
        FirebaseAuth.getInstance(firebaseApp)

    @Bean
    fun firebaseMessaging(firebaseApp: FirebaseApp): FirebaseMessaging =
        FirebaseMessaging.getInstance(firebaseApp)

    @Bean
    fun storageClient(firebaseApp: FirebaseApp): StorageClient =
        StorageClient.getInstance(firebaseApp)
}
