package com.example.database

import org.jetbrains.exposed.v1.core.dao.id.java.UUIDTable
import org.jetbrains.exposed.v1.datetime.timestamp
import kotlin.time.Clock

object VerificationTokensTable: UUIDTable("verification_tokens") {
    val tokenHash = varchar("token_hash", 255)
    val userId = reference("user_id", UserTable)
    val type = varchar("type", 50)
    val isUsed = bool("is_used").default(false)
    val expiresAt = timestamp("expires_at")
    val createdAt = timestamp("created_at").default(Clock.System.now())
    val updatedAt = timestamp("updated_at").default(Clock.System.now())
}