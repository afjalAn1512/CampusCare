package com.campuscare.security

import com.campuscare.config.AppProperties
import com.campuscare.model.Role
import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.stereotype.Component
import java.nio.charset.StandardCharsets
import java.util.Date
import javax.crypto.SecretKey

@Component
class JwtUtil(
    private val appProperties: AppProperties,
) {
    private fun signingKey(): SecretKey {
        val raw = appProperties.jwt.secret.toByteArray(StandardCharsets.UTF_8)
        require(raw.size >= 32) {
            "JWT_SECRET must be at least 32 bytes long for HS256 signing."
        }
        return Keys.hmacShaKeyFor(raw)
    }

    fun generateToken(userId: String, role: Role): String {
        val now = Date()
        val expiry = Date(now.time + appProperties.jwt.expirationMs)
        return Jwts.builder()
            .subject(userId)
            .claim("role", role.name)
            .issuedAt(now)
            .expiration(expiry)
            .signWith(signingKey())
            .compact()
    }

    fun parseClaims(token: String): Claims =
        Jwts.parser()
            .verifyWith(signingKey())
            .build()
            .parseSignedClaims(token)
            .payload

    fun isValid(token: String): Boolean =
        try {
            parseClaims(token)
            true
        } catch (_: Exception) {
            false
        }
}
