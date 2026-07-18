package com.example.database

import org.jetbrains.exposed.v1.core.dao.id.java.UUIDTable
import org.jetbrains.exposed.v1.datetime.timestamp
import kotlin.time.Clock

object RefreshTokensTable: UUIDTable("refresh_tokens") {
    val tokenHash = varchar("token_hash", 255)
    val revoked = bool("revoked").default(false)
    val userId = reference("user_id", UserTable)
    val expiresAt = timestamp("expires_at")
    val createdAt = timestamp("created_at").default(Clock.System.now())
    val updatedAt = timestamp("updated_at").default(Clock.System.now())
}