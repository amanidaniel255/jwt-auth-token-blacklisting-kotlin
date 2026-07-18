package com.example.repository

import com.example.model.VerificationTokenType
import java.util.UUID
import kotlin.time.Instant

data class VerificationTokenRecord(
    val id: UUID,
    val userId: UUID,
    val tokenType: VerificationTokenType
)

interface VerificationTokenRepo {
    suspend fun create(userId: UUID, tokenHash: String, tokenType: VerificationTokenType, expiresAt: Instant)
    suspend fun findByValidHashAndType(tokenType: VerificationTokenType, tokenHash: String): VerificationTokenRecord?
    suspend fun markTokenUsed(id: UUID): Boolean

}