package com.leap.apm.collector.security

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.auth0.jwt.exceptions.JWTVerificationException
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component

/**
 * Simple HMAC-based verifier keeps the service stateless; rotation is handled via env secrets in each deployment.
 */
@Component
class JwtTokenProvider(
    @Value("\${security.jwt.secret}")
    private val secret: String,
    @Value("\${security.jwt.issuer:collector}")
    private val issuer: String
) {
    private val algorithm by lazy { Algorithm.HMAC512(secret) }

    fun parse(token: String): AuthenticatedUser? {
        return try {
            val verifier = JWT.require(algorithm).withIssuer(issuer).build()
            val decoded = verifier.verify(token)
            val subject = decoded.subject ?: return null
            val roles = decoded.getClaim("roles").asArray(String::class.java)?.toSet().orEmpty()
            AuthenticatedUser(subject, roles)
        } catch (_: JWTVerificationException) {
            null
        }
    }
}

data class AuthenticatedUser(val username: String, val roles: Set<String>)
