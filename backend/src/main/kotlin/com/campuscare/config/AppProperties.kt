package com.campuscare.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "app")
data class AppProperties(
    val firebase: FirebaseProps = FirebaseProps(),
    val jwt: JwtProps = JwtProps(),
    val cors: CorsProps = CorsProps(),
) {
    data class FirebaseProps(
        val enabled: Boolean = true,
        val credentialsPath: String = "",
        val storageBucket: String = "",
        val apiKey: String = "",
    )

    data class JwtProps(
        val secret: String = "",
        val expirationMs: Long = 86_400_000L,
    )

    data class CorsProps(
        val allowedOrigins: String = "http://localhost:5173",
    )
}
