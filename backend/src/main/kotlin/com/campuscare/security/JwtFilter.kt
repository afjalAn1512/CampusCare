package com.campuscare.security

import com.campuscare.model.Role
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpHeaders
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

data class AuthPrincipal(
    val userId: String,
    val role: Role,
)

@Component
class JwtFilter(
    private val jwtUtil: JwtUtil,
) : OncePerRequestFilter() {

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain,
    ) {
        val header = request.getHeader(HttpHeaders.AUTHORIZATION)
        if (!header.isNullOrBlank() && header.startsWith("Bearer ")) {
            val token = header.substring(7).trim()
            try {
                val claims = jwtUtil.parseClaims(token)
                val userId = claims.subject
                val roleStr = claims["role"] as? String
                if (!userId.isNullOrBlank() && !roleStr.isNullOrBlank()) {
                    val role = Role.valueOf(roleStr)
                    val principal = AuthPrincipal(userId = userId, role = role)
                    val authority = SimpleGrantedAuthority("ROLE_${role.name}")
                    val authentication = UsernamePasswordAuthenticationToken(
                        principal,
                        null,
                        listOf(authority),
                    )
                    SecurityContextHolder.getContext().authentication = authentication
                }
            } catch (_: Exception) {
                SecurityContextHolder.clearContext()
            }
        }
        filterChain.doFilter(request, response)
    }
}
