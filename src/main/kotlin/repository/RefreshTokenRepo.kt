package com.example.repository

import java.util.UUID
import kotlin.time.Instant

data class RefreshTokenRecord(
    val id: UUID,
    val userId: UUID,
    val expiresAt: Instant
)

interface RefreshTokenRepo {
    suspend fun findByValidHash(tokenHash: String): RefreshTokenRecord?
    suspend fun create(userId: UUID, tokenHash: String, expiresAt: Instant)
    suspend fun revokeByHash(tokenHash: String): Boolean
    suspend fun revokeAllForUser(userId: UUID): Boolean
}