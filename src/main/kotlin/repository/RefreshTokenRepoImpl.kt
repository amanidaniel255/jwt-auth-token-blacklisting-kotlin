package com.example.repository

import com.example.database.RefreshTokensTable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.greater
import org.jetbrains.exposed.v1.jdbc.andWhere
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.update
import java.util.UUID
import kotlin.time.Clock
import kotlin.time.Instant

class RefreshTokenRepoImpl: RefreshTokenRepo {
    override suspend fun findByValidHash(tokenHash: String): RefreshTokenRecord? = withContext(Dispatchers.IO) {
        transaction {
            RefreshTokensTable
                .selectAll()
                .where { RefreshTokensTable.tokenHash eq tokenHash }
                .andWhere { RefreshTokensTable.revoked eq false }
                .andWhere { RefreshTokensTable.expiresAt greater Clock.System.now() }
                .map {
                    RefreshTokenRecord(
                        id = it[RefreshTokensTable.id].value,
                        userId = it[RefreshTokensTable.userId].value,
                        expiresAt = it[RefreshTokensTable.expiresAt]
                    )
                }
                .singleOrNull()
        }
    }

    override suspend fun create(userId: UUID, tokenHash: String, expiresAt: Instant) = withContext(Dispatchers.IO) {
        transaction {
            val insertedRow = RefreshTokensTable.insert {
                it[RefreshTokensTable.userId] = userId
                it[RefreshTokensTable.tokenHash] = tokenHash
                it[RefreshTokensTable.expiresAt] = expiresAt
                it[RefreshTokensTable.createdAt] = Clock.System.now()
                it[RefreshTokensTable.updatedAt] = Clock.System.now()
            }
            Unit
        }
    }

    override suspend fun revokeByHash(tokenHash: String): Boolean = withContext(Dispatchers.IO) {
        transaction {
            val updatedRow = RefreshTokensTable.update({ RefreshTokensTable.tokenHash eq tokenHash }) {
                it[RefreshTokensTable.revoked] = true
                it[RefreshTokensTable.updatedAt] = Clock.System.now()
            }
            updatedRow > 0
        }
    }

    override suspend fun revokeAllForUser(userId: UUID): Boolean = withContext(Dispatchers.IO) {
        transaction {
            val updatedRow = RefreshTokensTable.update({ RefreshTokensTable.userId eq userId }) {
                it[RefreshTokensTable.revoked] = true
                it[RefreshTokensTable.updatedAt] = Clock.System.now()
            }
            updatedRow > 0
        }
    }
}